package com.alifba.alifba.presenation.paywall

import com.revenuecat.purchases.Package
import com.revenuecat.purchases.models.Period
import java.text.NumberFormat
import java.util.Calendar
import java.util.Currency
import java.util.Locale
import kotlin.math.roundToInt

/** The skip link on every paywall, and on the Why Alifba page before it */
internal const val PaywallSkipText = "Continue with limited features"

/** Phones before Android 12L can't draw the heart hands, so they get a heart instead of an empty box */
private val heartHands: String by lazy { if (android.graphics.Paint().hasGlyph("🫶")) "🫶" else "💛" }

/** The paywall buttons' words with two happy hands at the end. TalkBack should get the plain words instead. */
internal fun cheer(title: String): String = "$title $heartHands🙌"

/** Where the paywall was opened from; picks the banner and the title */
enum class PaywallVariant(val analyticsName: String) {
    Onboarding("onboarding"),
    AddProfile("add_profile"),
    Lessons("lessons"),
    Stories("stories"),
    Games("games"),
    /** A locked letter in the Write tab */
    Letters("letters");

    val isTrigger: Boolean get() = this != Onboarding

    /** Title as (plain text before, highlighted text, plain text after) */
    fun title(name: PaywallName): Triple<String, String, String> = when (this) {
        Onboarding -> Triple("${name.possessive(sentenceStart = true)} path is ", "ready", "")
        AddProfile -> Triple("A path for ", "every child", "")
        Lessons -> Triple("Keep ${name.possessive(sentenceStart = false)} ", "path going", "")
        Stories -> Triple("Listen to ", "every story", "")
        Games -> Triple("Play ", "every activity", "")
        Letters -> Triple("Write ", "all 28 letters", "")
    }

    val subtitle: String
        get() = when (this) {
            Onboarding -> "Every lesson, audio story and mini game."
            AddProfile -> "Every child, plus every lesson, story and game."
            Lessons -> "Unlock every lesson, story and mini game."
            Stories -> "Every story, plus all lessons and mini games."
            Games -> "Every activity, plus all lessons and stories."
            Letters -> "Every letter, plus all lessons, stories and games."
        }
}

/** The active child's name, or "your child" when there isn't one */
data class PaywallName(val name: String?) {
    fun possessive(sentenceStart: Boolean): String {
        val n = name?.trim()?.takeIf { it.isNotEmpty() }
        return when {
            n != null -> if (n.endsWith("s", ignoreCase = true)) "$n'" else "$n's"
            sentenceStart -> "Your child's"
            else -> "your child's"
        }
    }
}

enum class PaywallPlan(val analyticsName: String) { Monthly("monthly"), Yearly("yearly"), Lifetime("lifetime") }

/** One store price: the store's own string plus the numbers to derive per-month and savings */
data class PaywallPrice(val formatted: String, val amountMicros: Long, val currencyCode: String)

/**
 * Everything the paywall shows, worked out from the RevenueCat offering. [trialDays] is the
 * yearly plan's free trial and is non-null only when this user can actually claim it.
 */
data class PaywallOffer(
    val monthly: PaywallPrice?,
    val yearly: PaywallPrice?,
    val lifetime: PaywallPrice?,
    val trialDays: Int?
) {
    val plans: List<PaywallPlan>
        get() = listOfNotNull(
            monthly?.let { PaywallPlan.Monthly },
            yearly?.let { PaywallPlan.Yearly },
            lifetime?.let { PaywallPlan.Lifetime }
        )

    val defaultPlan: PaywallPlan? get() = if (yearly != null) PaywallPlan.Yearly else plans.firstOrNull()

    val trialEligible: Boolean get() = yearly != null && trialDays != null

    /** "SAVE n%" against twelve months of the monthly plan; null when it isn't a saving */
    val savePercent: Int?
        get() {
            val m = monthly ?: return null
            val y = yearly ?: return null
            if (m.amountMicros <= 0 || m.currencyCode != y.currencyCode) return null
            val pct = ((1.0 - y.amountMicros.toDouble() / (12.0 * m.amountMicros)) * 100).roundToInt()
            return pct.takeIf { it >= 1 }
        }

    /** Twelve months of monthly, to cross out beside the yearly price; null when yearly saves nothing */
    val yearlyFullPrice: String?
        get() {
            if (savePercent == null) return null
            val m = monthly ?: return null
            return formatMoney(m.amountMicros * 12 / 1_000_000.0, m.currencyCode)
        }

    /** The big word on the picture for [plan]: FREE! while the free week can be claimed */
    fun sticker(plan: PaywallPlan): Pair<String, String> = when (plan) {
        PaywallPlan.Yearly -> trialDays?.let { "FREE!" to "TRY $it DAYS" }
            ?: ("BEST\nVALUE" to (savePercent?.let { "SAVE $it%" } ?: "ONE YEAR"))
        PaywallPlan.Monthly -> "START\nTODAY" to "CANCEL ANYTIME"
        PaywallPlan.Lifetime -> "YOURS\nFOREVER" to "PAY ONCE"
    }

    /** The yearly price spread over 12 months, in the store's currency */
    val yearlyPerMonth: String?
        get() = yearly?.let { formatMoney(it.amountMicros / 12.0 / 1_000_000.0, it.currencyCode) }

    /** "£0.00" in the yearly plan's currency */
    val zeroPrice: String?
        get() = yearly?.let { formatMoney(0.0, it.currencyCode) }

    companion object {
        fun from(monthly: Package?, yearly: Package?, lifetime: Package?, yearlyTrialDays: Int?) = PaywallOffer(
            monthly = monthly?.toPrice(),
            yearly = yearly?.toPrice(),
            lifetime = lifetime?.toPrice(),
            trialDays = yearlyTrialDays
        )

        private fun Package.toPrice() = PaywallPrice(
            formatted = product.price.formatted,
            amountMicros = product.price.amountMicros,
            currencyCode = product.price.currencyCode
        )
    }
}

internal fun formatMoney(amount: Double, currencyCode: String): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.getDefault())
    runCatching { Currency.getInstance(currencyCode) }.getOrNull()?.let {
        formatter.currency = it
        formatter.maximumFractionDigits = it.defaultFractionDigits.coerceAtLeast(0)
        formatter.minimumFractionDigits = it.defaultFractionDigits.coerceAtLeast(0)
    }
    return formatter.format(amount)
}

/** Length in days of a store free phase */
internal fun Period.toDays(): Int? = when (unit) {
    Period.Unit.DAY -> value
    Period.Unit.WEEK -> value * 7
    Period.Unit.MONTH -> value * 30
    Period.Unit.YEAR -> value * 365
    else -> null
}?.takeIf { it > 0 }

/** Today + [days], as the locale's short day and month ("6 Dec") */
internal fun trialEndDate(days: Int, locale: Locale = Locale.getDefault()): String {
    val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, days) }
    val pattern = android.text.format.DateFormat.getBestDateTimePattern(locale, "dMMM")
    return java.text.SimpleDateFormat(pattern, locale).format(cal.time)
}
