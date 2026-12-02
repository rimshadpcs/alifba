package com.alifba.alifba.presenation.paywall

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import com.alifba.alifba.BuildConfig
import com.alifba.alifba.presenation.SubscriptionViewModel
import com.alifba.alifba.service.SubscriptionTrialReminderReceiver
import com.alifba.alifba.utils.PremiumAccess
import com.posthog.PostHog
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.Offerings
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PackageType
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesError
import com.revenuecat.purchases.interfaces.PurchaseCallback
import com.revenuecat.purchases.interfaces.ReceiveCustomerInfoCallback
import com.revenuecat.purchases.interfaces.ReceiveOfferingsCallback
import com.revenuecat.purchases.models.StoreTransaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/** DEBUG-only switch for checking the not-eligible state: set true to show Yearly without its trial */
object PaywallDebug {
    var forceNotEligible = false

    val active get() = BuildConfig.DEBUG
}

data class PaywallUiState(
    val loading: Boolean = true,
    val offer: PaywallOffer? = null,
    val selected: PaywallPlan? = null,
    val loadError: String? = null,
    val message: String? = null,
    val purchasing: Boolean = false,
    val restoring: Boolean = false
)

/** Offerings, eligibility, purchase and restore for [Paywall] */
class PaywallViewModel : ViewModel() {
    private val _state = MutableStateFlow(PaywallUiState())
    val state: StateFlow<PaywallUiState> = _state

    private var packages: Map<PaywallPlan, Package> = emptyMap()
    lateinit var variant: PaywallVariant

    fun load() {
        _state.update { it.copy(loading = true, loadError = null) }
        Purchases.sharedInstance.getOfferings(object : ReceiveOfferingsCallback {
            override fun onReceived(offerings: Offerings) {
                val current = offerings.current
                val available = current?.availablePackages.orEmpty()
                val monthly = available.firstOrNull { it.packageType == PackageType.MONTHLY }
                val yearly = available.firstOrNull { it.packageType == PackageType.ANNUAL }
                val lifetime = available.firstOrNull { it.packageType == PackageType.LIFETIME }
                if (monthly == null && yearly == null && lifetime == null) {
                    _state.update { it.copy(loading = false, loadError = "No plans available right now.") }
                    return
                }
                packages = buildMap {
                    monthly?.let { put(PaywallPlan.Monthly, it) }
                    yearly?.let { put(PaywallPlan.Yearly, it) }
                    lifetime?.let { put(PaywallPlan.Lifetime, it) }
                }
                // Play only lists offers this account can still claim, so a free phase on the
                // default option means the user is eligible for the trial.
                val trial = yearly?.product?.defaultOption?.freePhase?.billingPeriod?.toDays()
                    ?.takeUnless { PaywallDebug.active && PaywallDebug.forceNotEligible }
                val offer = PaywallOffer.from(monthly, yearly, lifetime, trial)
                _state.update { it.copy(loading = false, offer = offer, selected = it.selected ?: offer.defaultPlan) }
            }

            override fun onError(error: PurchasesError) {
                _state.update { it.copy(loading = false, loadError = "Couldn't load the plans. Check your connection and try again.") }
            }
        })
    }

    fun select(plan: PaywallPlan) {
        if (_state.value.selected == plan) return
        _state.update { it.copy(selected = plan, message = null) }
        track("plan_selected", plan)
    }

    fun clearMessage() = _state.update { it.copy(message = null) }

    fun restore(subscription: SubscriptionViewModel, onPurchased: () -> Unit) {
        if (_state.value.restoring || _state.value.purchasing) return
        _state.update { it.copy(restoring = true, message = null) }
        Purchases.sharedInstance.restorePurchases(object : ReceiveCustomerInfoCallback {
            override fun onReceived(customerInfo: CustomerInfo) {
                val isPro = PremiumAccess.isPremium(customerInfo)
                subscription.setPremium(isPro)
                _state.update {
                    it.copy(restoring = false, message = if (isPro) null else "No active subscription found.")
                }
                if (isPro) onPurchased()
            }

            override fun onError(error: PurchasesError) {
                _state.update { it.copy(restoring = false, message = error.message.ifBlank { "Restore failed. Please try again." }) }
            }
        })
    }

    fun purchase(
        activity: Activity,
        context: Context,
        subscription: SubscriptionViewModel,
        onPurchased: () -> Unit
    ) {
        val plan = _state.value.selected ?: return
        val pkg = packages[plan] ?: return
        if (_state.value.purchasing || !subscription.tryBeginPurchase()) return
        _state.update { it.copy(purchasing = true, message = null) }
        track("purchase_started", plan)

        fun finish() {
            _state.update { it.copy(purchasing = false) }
            subscription.endPurchase()
        }

        // Fresh check against RevenueCat first, so a purchase made a moment ago on another
        // screen is never bought twice
        Purchases.sharedInstance.getCustomerInfo(object : ReceiveCustomerInfoCallback {
            override fun onReceived(info: CustomerInfo) {
                if (PremiumAccess.isPremium(info)) {
                    finish()
                    subscription.setPremium(true)
                    track("purchase_succeeded", plan, mapOf("already_premium" to true))
                    onPurchased()
                    return
                }
                val params = if (plan == PaywallPlan.Monthly) {
                    // Monthly never comes with a trial: buy the plain base plan even if the store
                    // still has a free-trial offer on it
                    pkg.product.subscriptionOptions?.basePlan?.let { base ->
                        PurchaseParams.Builder(activity, base)
                            .presentedOfferingContext(pkg.presentedOfferingContext)
                            .build()
                    } ?: PurchaseParams.Builder(activity, pkg).build()
                } else {
                    PurchaseParams.Builder(activity, pkg).build()
                }
                Purchases.sharedInstance.purchase(params, object : PurchaseCallback {
                    override fun onCompleted(storeTransaction: StoreTransaction, customerInfo: CustomerInfo) {
                        finish()
                        val isPro = PremiumAccess.isPremium(customerInfo)
                        subscription.setPremium(isPro)
                        if (!isPro) {
                            track("purchase_failed", plan, mapOf("error" to "no_entitlement"))
                            _state.update { it.copy(message = "Purchase didn't unlock Premium. Try Restore.") }
                            return
                        }
                        SubscriptionTrialReminderReceiver.cancelDiscountReminder(context)
                        val trialDays = if (plan == PaywallPlan.Yearly) {
                            pkg.product.defaultOption?.freePhase?.billingPeriod?.toDays()
                        } else {
                            null
                        }
                        if (trialDays != null) {
                            SubscriptionTrialReminderReceiver.scheduleAnnualReminder(context, trialDays)
                        } else {
                            SubscriptionTrialReminderReceiver.cancelAll(context)
                        }
                        track("purchase_succeeded", plan)
                        onPurchased()
                    }

                    override fun onError(error: PurchasesError, userCancelled: Boolean) {
                        finish()
                        track(
                            "purchase_failed", plan,
                            mapOf("error" to (error.message.ifBlank { error.code.name }), "cancelled" to userCancelled)
                        )
                        if (!userCancelled) {
                            _state.update { it.copy(message = error.message.ifBlank { "Purchase failed. Please try again." }) }
                        }
                    }
                })
            }

            override fun onError(error: PurchasesError) {
                // Couldn't check the current subscription: don't risk a double charge
                finish()
                track("purchase_failed", plan, mapOf("error" to "customer_info: ${error.message}"))
                _state.update { it.copy(message = "Couldn't check your subscription. Please try again.") }
            }
        })
    }

    fun track(event: String, plan: PaywallPlan? = _state.value.selected, extra: Map<String, Any> = emptyMap()) {
        try {
            val props = mutableMapOf<String, Any>("variant" to variant.analyticsName)
            plan?.let { props["plan"] = it.analyticsName }
            props.putAll(extra)
            PostHog.capture(event = event, properties = props)
            if (BuildConfig.DEBUG) Log.d("Paywall", "$event $props")
        } catch (e: Exception) {
            Log.e("Paywall", "PostHog capture failed: ${e.message}")
        }
    }
}
