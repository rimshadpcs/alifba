package com.alifba.alifba.presenation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alifba.alifba.features.authentication.DataStoreManager
import com.alifba.alifba.service.DiscountNotificationScheduler
import com.alifba.alifba.service.SubscriptionTrialReminderReceiver
import com.onesignal.OneSignal
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscriptionViewModel @Inject constructor(
    private val dataStoreManager: DataStoreManager,
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    val isPremium: StateFlow<Boolean> = dataStoreManager.isPremium
    val discountExpiryTimestamp: StateFlow<Long> = dataStoreManager.discountExpiryTimestamp
    val hasSeenDownsellModal: StateFlow<Boolean> = dataStoreManager.hasSeenDownsellModal
    val standardPaywallSkipCount: StateFlow<Int> = dataStoreManager.standardPaywallSkipCount
    val lastUntimedDiscountAt: StateFlow<Long> = dataStoreManager.lastUntimedDiscountAt

    // Shared across every paywall screen (RevenueCatPaywall, DiscountPaywall) so a purchase
    // started on one screen blocks a purchase from starting on a different screen while the
    // first is still resolving — each paywall's own local `isPurchasing` only guards against
    // double-taps on itself, not against two independently-instantiated paywalls.
    private val _isPurchaseInFlight = MutableStateFlow(false)
    val isPurchaseInFlight: StateFlow<Boolean> = _isPurchaseInFlight

    fun tryBeginPurchase(): Boolean {
        if (_isPurchaseInFlight.value) return false
        _isPurchaseInFlight.value = true
        return true
    }

    fun endPurchase() {
        _isPurchaseInFlight.value = false
    }

    // This is the one place "the user is now premium" gets recorded no matter which paywall
    // or restore path got them there (RevenueCatPaywall, DiscountPaywall,
    // AnnualDiscount35Paywall, restore purchases), so it's also the right single place to
    // cancel any still-pending signup discount notifications.
    fun setPremium(enabled: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setPremium(enabled)
        }
        // Lets a future OneSignal Journey skip users who've already converted, the same way
        // the local discount-notification sequence already self-cancels below.
        OneSignal.User.addTag("is_premium", enabled.toString())
        if (enabled) {
            DiscountNotificationScheduler.cancelAll(appContext)
        }
    }

    fun setDiscountExpiry(timestamp: Long) {
        viewModelScope.launch {
            dataStoreManager.setDiscountExpiryTimestamp(timestamp)
        }
    }

    fun setHasSeenDownsellModal(seen: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setHasSeenDownsellModal(seen)
        }
    }

    fun incrementStandardSkipCount() {
        viewModelScope.launch {
            dataStoreManager.incrementStandardSkipCount()
        }
    }

    /**
     * Called when the discount screen appears. Starts the one 24-hour gift window the first
     * time only, and schedules its "ends soon" push 2 hours before the end; later appearances
     * never restart it. The screen, the Home gift button and the push all count down to this
     * one saved deadline. Returns it. Matches iOS DownsellManager.startDiscountTimerIfNeeded.
     */
    suspend fun startGiftDeadlineIfNeeded(): Long {
        val (deadline, started) = dataStoreManager.startDiscountDeadlineIfNeeded(GIFT_WINDOW_MS)
        if (started) {
            val reminderAt = deadline - 2 * 60 * 60 * 1000L
            if (reminderAt > System.currentTimeMillis()) {
                SubscriptionTrialReminderReceiver.scheduleDiscountReminder(appContext, reminderAt)
            }
        }
        return deadline
    }

    /**
     * Records that a standard paywall was closed without a purchase and returns whether the
     * discount paywall should follow it. One rule for every paywall entry point, matching iOS
     * (DownsellManager.recordStandardPaywallSkip):
     *  - never for premium users, and at most once per app session,
     *  - the first time ever: the 24-hour gift (the screen starts its deadline),
     *  - never while that gift is running (the Home gift button already shows it),
     *  - once it has ended: the plain discount, no timer, on every 3rd skip, at most once a week.
     * The skip itself is always counted, even when no discount follows.
     */
    fun recordStandardPaywallSkip(): Boolean {
        val now = System.currentTimeMillis()
        val deadline = discountExpiryTimestamp.value
        val skipCountAfter = standardPaywallSkipCount.value + 1
        incrementStandardSkipCount()

        if (isPremium.value || discountShownThisSession) return false

        if (deadline != 0L) {
            if (deadline > now) return false
            if (skipCountAfter % 3 != 0) return false
            if (now - lastUntimedDiscountAt.value < UNTIMED_OFFER_GAP_MS) return false
            viewModelScope.launch { dataStoreManager.setLastUntimedDiscountAt(now) }
        }

        discountShownThisSession = true
        return true
    }

    /**
     * A skip on the post-sign-up step (Why Alifba's "Not now", or closing the paywall after it).
     * It's counted, and if the gift has never been shown it's queued for the next app launch.
     * A skipped paywall elsewhere before then shows the gift straight away instead
     * (recordStandardPaywallSkip), which cancels this. Matches iOS DownsellManager.recordPostSignupSkip.
     */
    fun recordPostSignupSkip() {
        incrementStandardSkipCount()
        if (discountExpiryTimestamp.value != 0L) return
        giftQueuedThisSession = true
        viewModelScope.launch { dataStoreManager.setGiftOnNextLaunch(true) }
    }

    /**
     * Called once per launch from Home: true when the gift queued by a post-sign-up skip should
     * open now. Clears the queue either way. Matches iOS DownsellManager.takeGiftForThisLaunch.
     */
    suspend fun takeGiftForThisLaunch(): Boolean {
        if (giftQueuedThisSession) return false
        val take = dataStoreManager.takeGiftOnNextLaunch()
        if (!take || discountShownThisSession) return false
        discountShownThisSession = true
        return true
    }

    fun togglePremium() {
        viewModelScope.launch {
            val current = isPremium.value
            dataStoreManager.setPremium(!current)
        }
    }

    private companion object {
        const val GIFT_WINDOW_MS = 24 * 60 * 60 * 1000L
        const val UNTIMED_OFFER_GAP_MS = 7 * 24 * 60 * 60 * 1000L

        // Process-wide (not per-ViewModel — each nav entry gets its own instance), so the
        // "once per app session" cap holds no matter which screen the skip came from.
        @Volatile
        var discountShownThisSession = false

        // Process-wide too: the gift queued by a post-sign-up skip never opens in the same
        // session as that skip
        @Volatile
        var giftQueuedThisSession = false
    }
}
