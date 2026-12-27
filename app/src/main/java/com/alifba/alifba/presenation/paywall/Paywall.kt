package com.alifba.alifba.presenation.paywall

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.key
import androidx.compose.foundation.layout.offset
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.ui.semantics.heading
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alifba.alifba.presenation.SubscriptionViewModel
import com.alifba.alifba.presenation.stories.loadPaywallChildName
import com.alifba.alifba.service.SubscriptionTrialReminderReceiver
import com.alifba.alifba.ui_components.dialogs.ParentGate
import com.alifba.alifba.presenation.stories.DiscountPaywall
import com.alifba.alifba.ui_components.widgets.LessonButtonKind
import com.alifba.alifba.ui_components.widgets.LessonPrimaryButton
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.utils.requestNotificationPermission
import com.alifba.alifba.utils.shouldAskNotifications
import com.posthog.PostHog

// Paywall colours from the design handoff
internal object PW {
    val page = Color(0xFFF7F8FC)
    val ink = Color(0xFF2F3350)
    val body = Color(0xFF3E4360)
    val muted = Color(0xFF5B6078)
    val blue = Color(0xFF5B7BF5)
    val blueEdge = Color(0xFF3E5BD6)
    val blueDeep = Color(0xFF2F48B8)
    val sky = Color(0xFFEEF2FF)
    val line = Color(0xFFE3E6EF)
    val gold = Color(0xFFFFC93C)
    val goldInk = Color(0xFF5A3D00)
    val green = Color(0xFF21B35B)
    val greenText = Color(0xFF178A45)
    val link = Color(0xFF3E5BD6)
    val error = Color(0xFFA32A30)
}

internal fun pwText(size: TextUnit, weight: FontWeight = FontWeight.Bold, color: Color = PW.ink, lineHeight: Float = 1.25f, align: TextAlign? = null) =
    TextStyle(
        fontFamily = LessonTheme.font,
        fontWeight = weight,
        fontSize = size,
        lineHeight = lineHeight.em,
        color = color,
        textAlign = align ?: TextAlign.Unspecified
    )

private const val TERMS_URL = "https://alifba.xyz/terms-of-service"
private const val PRIVACY_URL = "https://alifba.xyz/privacy-policy"

private enum class GatedAction { Purchase, Restore, Terms, Privacy }

/**
 * The one paywall: banner, title, a list of plans, then the free-week timeline (yearly with a
 * trial) or a details card for the picked plan, and a pinned footer. [variant] picks the banner and the copy. Prices and the trial come from
 * the RevenueCat offering. Every time it opens, the grown-up gate comes first (App Store
 * guideline 1.3), so buying, restoring and the links are all behind it. While the 24-hour gift
 * runs, it shows the 20% gift instead of full price.
 *
 * [onPurchased] fires after a purchase or restore that unlocks Premium; the caller closes the
 * paywall and opens whatever the child tapped. [onDismiss] fires on the skip link or back.
 * [onGateCancelled] fires on backing out of the gate: not a skip, so no skip is counted and no
 * discount follows (defaults to [onDismiss]). [alreadyGated]: the caller has just shown the gate.
 * [legacySource] keeps the old `viewed_paywall` event going for existing dashboards.
 */
@Composable
fun Paywall(
    variant: PaywallVariant,
    legacySource: String,
    onPurchased: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    alreadyGated: Boolean = false,
    onGateCancelled: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val vm: PaywallViewModel = viewModel(key = "paywall_${variant.name}")
    vm.variant = variant
    val subscription: SubscriptionViewModel = hiltViewModel()
    val state by vm.state.collectAsState()
    var childName by remember { mutableStateOf<String?>(null) }
    var gateVerified by rememberSaveable { mutableStateOf(alreadyGated) }
    // While the 24-hour gift runs, every paywall shows the 20% gift instead of full price
    val showGiftInstead = remember {
        subscription.discountExpiryTimestamp.value > System.currentTimeMillis()
    }
    var showNotificationRationale by remember { mutableStateOf(false) }
    var askedNotifications by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.load()
        vm.track("paywall_viewed", plan = null)
        try {
            PostHog.capture(event = "viewed_paywall", properties = mapOf("source" to legacySource))
        } catch (e: Exception) {
            Log.e("Paywall", "PostHog capture failed: ${e.message}")
        }
        childName = loadPaywallChildName(context)
    }

    if (!gateVerified) {
        // The parent gate first, every time; the offering loads underneath meanwhile
        ParentGate(
            onVerified = { gateVerified = true },
            onDismiss = { (onGateCancelled ?: onDismiss)() }
        )
        return
    }
    if (showGiftInstead) {
        DiscountPaywall(onClose = onDismiss, onSuccess = onPurchased, alreadyGated = true)
        return
    }

    val busy = state.purchasing || state.restoring
    BackHandler {
        if (!busy) {
            vm.track("paywall_dismissed")
            onDismiss()
        }
    }

    fun startPurchase() {
        if (activity != null) vm.purchase(activity, context, subscription, onPurchased)
    }

    fun run(action: GatedAction) {
        when (action) {
            GatedAction.Purchase -> {
                if (state.selected == PaywallPlan.Yearly && !askedNotifications && context.shouldAskNotifications()) {
                    askedNotifications = true
                    showNotificationRationale = true
                } else {
                    startPurchase()
                }
            }
            GatedAction.Restore -> vm.restore(subscription, onPurchased)
            GatedAction.Terms -> openUrl(context, TERMS_URL)
            GatedAction.Privacy -> openUrl(context, PRIVACY_URL)
        }
    }

    // Already behind the gate shown on open
    fun gated(action: GatedAction) {
        if (busy) return
        run(action)
    }

    // The plans and the rest rise into place once loaded, after the sticker has popped in
    val revealed = state.offer != null
    var ctaLit by remember { mutableStateOf(false) }
    val calm = reduceMotion()
    LaunchedEffect(revealed) { if (revealed) { kotlinx.coroutines.delay(if (calm) 0L else 1000L); ctaLit = true } }

    Box(modifier = modifier.fillMaxSize().background(PW.page)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // The banner runs the full width (edge to edge on tablets); the plans keep to a column
                PaywallHeader(
                    variant = variant,
                    name = PaywallName(childName),
                    sticker = state.offer?.let { o -> state.selected?.let { o.sticker(it) } },
                    onRestore = { gated(GatedAction.Restore) }
                )
                Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                    Spacer(Modifier.height(if (variant.isTrigger) 22.dp else 18.dp))
                    PlanSection(
                        variant = variant,
                        state = state,
                        revealed = revealed,
                        onSelect = vm::select,
                        onRetry = vm::load
                    )
                    val offer = state.offer
                    val plan = state.selected
                    if (offer != null && plan != null) {
                        Spacer(Modifier.height(22.dp))
                        if (plan == PaywallPlan.Yearly && offer.trialDays != null) {
                            TrialTimeline(offer, Modifier.padding(horizontal = 16.dp).paywallRise(revealed, 750))
                        } else {
                            PlanDetails(
                                plan = plan,
                                offer = offer,
                                onSwitchToYearly = { vm.select(PaywallPlan.Yearly) },
                                modifier = Modifier.padding(horizontal = 20.dp).paywallRise(revealed, 750)
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
            PaywallFooter(
                variant = variant,
                state = state,
                ctaLit = ctaLit,
                onCta = { gated(GatedAction.Purchase) },
                onSkip = {
                    if (!busy) {
                        vm.track("paywall_dismissed")
                        onDismiss()
                    }
                },
                onRestore = { gated(GatedAction.Restore) },
                onTerms = { gated(GatedAction.Terms) },
                onPrivacy = { gated(GatedAction.Privacy) }
            )
        }

        if (busy) PaywallProcessingOverlay()

        if (showNotificationRationale) {
            val proceed = {
                showNotificationRationale = false
                startPurchase()
            }
            AlertDialog(
                onDismissRequest = proceed,
                title = { Text("Enable notifications") },
                text = { Text("Allow notifications so we can remind you before your free trial ends.") },
                confirmButton = {
                    TextButton(onClick = {
                        requestNotificationPermission(context)
                        proceed()
                    }) { Text("Allow") }
                },
                dismissButton = { TextButton(onClick = proceed) { Text("Not now") } }
            )
        }
    }
}

private fun openUrl(context: android.content.Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        Log.e("Paywall", "Couldn't open $url", e)
    }
}

// ---------------------------------------------------------------------------------------------
// Header: banner + title + subtitle
// ---------------------------------------------------------------------------------------------

@Composable
private fun PaywallHeader(variant: PaywallVariant, name: PaywallName, sticker: Pair<String, String>?, onRestore: () -> Unit) {
    // The big word in the picture's corner; pops in again when another plan is picked
    @Composable
    fun BoxScope.Sticker() {
        if (sticker != null) {
            key(sticker) {
                PaywallSticker(
                    word = sticker.first,
                    tag = sticker.second,
                    size = if (variant == PaywallVariant.Onboarding) 40.sp else 46.sp,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = if (variant == PaywallVariant.Onboarding) 6.dp else 12.dp)
                )
            }
        }
    }
    val (before, highlight, after) = variant.title(name)
    val title = buildAnnotatedString {
        append(before)
        withStyle(SpanStyle(color = PW.blue)) { append(highlight) }
        append(after)
    }
    if (variant == PaywallVariant.Onboarding) Box {
        OnboardingBanner(
            title = {
                Column(
                    modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(title, style = pwText(27.sp, align = TextAlign.Center, lineHeight = 1.15f))
                    Text(variant.subtitle, style = pwText(15.sp, FontWeight.Normal, align = TextAlign.Center))
                }
            },
            onRestore = onRestore
        )
        Sticker()
    } else {
        Box {
            when (variant) {
                PaywallVariant.AddProfile -> AddProfileBanner()
                PaywallVariant.Lessons -> LessonsBanner()
                PaywallVariant.Stories -> StoriesBanner()
                PaywallVariant.Letters -> LettersBanner()
                else -> GamesBanner()
            }
            Sticker()
        }
        Column(
            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = pwText(27.sp, align = TextAlign.Center, lineHeight = 1.15f))
            Text(variant.subtitle, style = pwText(15.sp, FontWeight.Normal, PW.body, 1.35f, TextAlign.Center))
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Plan list: one row per plan, yearly first
// ---------------------------------------------------------------------------------------------

@Composable
private fun PlanSection(
    variant: PaywallVariant,
    state: PaywallUiState,
    revealed: Boolean,
    onSelect: (PaywallPlan) -> Unit,
    onRetry: () -> Unit
) {
    val offer = state.offer
    when {
        offer != null -> Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 10.dp)
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            listOf(PaywallPlan.Yearly, PaywallPlan.Monthly, PaywallPlan.Lifetime)
                .filter { it in offer.plans }
                .forEachIndexed { index, plan ->
                    PlanRow(
                        modifier = Modifier.paywallRise(revealed, 350 + index * 100),
                        plan = plan,
                        offer = offer,
                        variant = variant,
                        selected = state.selected == plan,
                        onClick = { onSelect(plan) }
                    )
                }
        }
        state.loading -> Box(Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PW.blue)
        }
        else -> Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(state.loadError ?: "Couldn't load the plans.", style = pwText(15.sp, FontWeight.Normal, PW.body, align = TextAlign.Center))
            Text(
                "Try again",
                style = pwText(16.sp, color = PW.link),
                modifier = Modifier.heightIn(min = 44.dp).clickable(onClick = onRetry).padding(8.dp)
            )
        }
    }
}

/** Radio, name (with the SAVE tag on yearly) and a one-line note on the left; price and period on the right */
@Composable
private fun PlanRow(
    modifier: Modifier = Modifier,
    plan: PaywallPlan,
    offer: PaywallOffer,
    variant: PaywallVariant,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val name: String
    val price: String
    val period: String
    val note: String
    when (plan) {
        PaywallPlan.Monthly -> {
            name = "Monthly"; price = offer.monthly?.formatted.orEmpty(); period = "per month"
            note = "Cancel anytime"
        }
        PaywallPlan.Yearly -> {
            name = "Yearly"; price = offer.yearly?.formatted.orEmpty(); period = "per year"
            val perMonth = offer.yearlyPerMonth?.let { "$it/month" }
            note = offer.trialDays?.let { days -> perMonth?.let { "$days days free, then $it" } ?: "$days days free" }
                ?: perMonth ?: "Billed once a year"
        }
        PaywallPlan.Lifetime -> {
            name = "Lifetime"; price = offer.lifetime?.formatted.orEmpty(); period = "one time"
            note = if (variant == PaywallVariant.AddProfile) "Every child included" else "Pay once, yours forever"
        }
    }
    val border = if (selected) PW.blue else PW.line
    val edge = if (selected) PW.blueEdge else PW.line
    val face = if (selected) PW.sky else Color.White

    Box(modifier) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
            .drawBehind {
                drawRoundRect(edge, topLeft = Offset(0f, 4.dp.toPx()), size = size, cornerRadius = CornerRadius(20.dp.toPx()))
            }
            .background(face, shape)
            .border(2.dp, border, shape)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            )
            .heightIn(min = 70.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PlanRadio(selected)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(name, style = pwText(18.sp), maxLines = 1)
            ShrinkToFitText(note, pwText(14.sp, color = if (plan == PaywallPlan.Yearly) PW.greenText else PW.muted))
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // Yearly against twelve months of monthly
                if (plan == PaywallPlan.Yearly) offer.yearlyFullPrice?.let {
                    Text(it, style = pwText(14.sp, color = PW.muted).copy(textDecoration = TextDecoration.LineThrough), maxLines = 1, modifier = Modifier.padding(bottom = 2.dp))
                }
                Text(price, style = pwText(21.sp), maxLines = 1)
            }
            Text(period, style = pwText(13.sp, color = if (selected) PW.blueDeep else PW.muted), maxLines = 1)
        }
    }
    // Labels on the card's top edge: the free days and the saving on yearly, "PAY ONCE" on lifetime
    Row(Modifier.fillMaxWidth().padding(horizontal = 52.dp).offset(y = (-11).dp)) {
        when (plan) {
            PaywallPlan.Yearly -> {
                offer.trialDays?.let { PlanBadge("$it DAYS FREE", PW.gold, Color(0xFF3A2C00), Color(0xFF16171D)) }
                Spacer(Modifier.weight(1f))
                offer.savePercent?.let { PlanBadge("SAVE $it%", Color(0xFF21B35B), Color.White, Color(0xFF157A3C)) }
            }
            PaywallPlan.Lifetime -> PlanBadge("PAY ONCE", Color(0xFFFFE3EC), Color(0xFFA3264F), Color(0xFFA3264F))
            PaywallPlan.Monthly -> Unit
        }
    }
    }
}

@Composable
private fun PlanBadge(text: String, fill: Color, ink: Color, edge: Color) {
    val shape = RoundedCornerShape(9.dp)
    Text(
        text,
        style = pwText(12.sp, color = ink).copy(letterSpacing = 0.05.em),
        maxLines = 1,
        modifier = Modifier.background(fill, shape).border(2.dp, edge, shape).padding(horizontal = 9.dp, vertical = 3.dp)
    )
}

@Composable
private fun PlanRadio(selected: Boolean) {
    if (selected) {
        Box(Modifier.size(28.dp).background(PW.blue, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
    } else {
        Box(Modifier.size(28.dp).background(Color.White, CircleShape).border(2.dp, Color(0xFFCDD2E0), CircleShape))
    }
}

/** One line of text that shrinks its font rather than wrapping or clipping (long local prices) */
@Composable
internal fun ShrinkToFitText(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    var size by remember(text) { mutableStateOf(style.fontSize) }
    Text(
        text = text,
        modifier = modifier,
        style = style.copy(fontSize = size),
        maxLines = 1,
        softWrap = false,
        onTextLayout = { result: TextLayoutResult ->
            if (result.didOverflowWidth && size.value > 12f) size = (size.value * 0.92f).sp
        }
    )
}

// ---------------------------------------------------------------------------------------------
// How your free week works: three steps in a white card, only while yearly with a trial is picked
// ---------------------------------------------------------------------------------------------

private class TrialStep(val color: Color, val title: String, val detail: String, val icon: @Composable () -> Unit)

@Composable
private fun TrialTimeline(offer: PaywallOffer, modifier: Modifier = Modifier) {
    val trial = offer.trialDays ?: return
    val reminder = SubscriptionTrialReminderReceiver.trialReminderDay(trial)
    val iconSize = Modifier.size(18.dp)
    val steps = listOf(
        TrialStep(PW.green, "Today", "Everything unlocked, free") {
            Icon(Icons.Filled.LockOpen, contentDescription = null, tint = Color.White, modifier = iconSize)
        },
        TrialStep(PW.blue, "Day $reminder", "We'll send a reminder") {
            Icon(Icons.Filled.Notifications, contentDescription = null, tint = Color.White, modifier = iconSize)
        },
        TrialStep(PW.gold, "Day $trial · ${trialEndDate(trial)}", "${offer.yearly?.formatted.orEmpty()}/year, cancel before") {
            CrownIcon(Color.White, Modifier.size(17.dp))
        }
    )
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
            .drawBehind { drawRoundRect(PW.line, topLeft = Offset(0f, 4.dp.toPx()), size = size, cornerRadius = CornerRadius(20.dp.toPx())) }
            .background(Color.White, shape)
            .border(2.dp, PW.line, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "How your free ${if (trial == 7) "week" else "trial"} works",
            style = pwText(17.sp),
            modifier = Modifier.semantics { heading() }
        )
        steps.forEach { step ->
            Row(
                modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(Modifier.size(32.dp).background(step.color, CircleShape), contentAlignment = Alignment.Center) {
                    step.icon()
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(step.title, style = pwText(16.sp))
                    Text(step.detail, style = pwText(14.sp, FontWeight.Normal, PW.body, 1.35f))
                }
            }
        }
    }
}

@Composable
internal fun CrownIcon(color: Color, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val s = size.width / 24f
        val path = Path().apply {
            moveTo(3f * s, 8f * s)
            lineTo(7.5f * s, 12f * s)
            lineTo(12f * s, 5f * s)
            lineTo(16.5f * s, 12f * s)
            lineTo(21f * s, 8f * s)
            lineTo(19f * s, 19f * s)
            lineTo(5f * s, 19f * s)
            close()
        }
        drawPath(path, color)
    }
}

// ---------------------------------------------------------------------------------------------
// Plan details: monthly, lifetime, or yearly without a trial (yearly with a trial gets the timeline)
// ---------------------------------------------------------------------------------------------

@Composable
private fun PlanDetails(
    plan: PaywallPlan,
    offer: PaywallOffer,
    onSwitchToYearly: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
            .drawBehind {
                drawRoundRect(PW.line, topLeft = Offset(0f, 4.dp.toPx()), size = size, cornerRadius = CornerRadius(22.dp.toPx()))
            }
            .background(Color.White, shape)
            .border(2.dp, PW.line, shape)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (plan) {
            PaywallPlan.Yearly -> DetailsHeading(
                "Yearly plan",
                "Full access to Arabic writing and every lesson, audio story and mini game. ${offer.yearly?.formatted.orEmpty()} today and each year."
            )
            PaywallPlan.Monthly -> {
                DetailsHeading(
                    "Monthly plan",
                    "Full access to Arabic writing and every lesson, audio story and mini game. ${offer.monthly?.formatted.orEmpty()} today and each month."
                )
                if (offer.yearly != null && offer.yearlyPerMonth != null) {
                    val perMonth = offer.yearlyPerMonth
                    val tip = offer.trialDays?.let { "Yearly is $perMonth/month and starts with $it days free." }
                        ?: "Yearly is $perMonth/month."
                    val tipShape = RoundedCornerShape(16.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                            .background(Color(0xFFFFF6DE), tipShape)
                            .border(2.dp, Color(0xFFF3DFA6), tipShape)
                            .clickable(onClick = onSwitchToYearly)
                            .semantics { contentDescription = "Switch to the yearly plan. $tip" }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = Color(0xFFE9A81A), modifier = Modifier.size(22.dp))
                        Text(tip, style = pwText(14.sp, color = PW.goldInk, lineHeight = 1.35f), modifier = Modifier.weight(1f))
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF7A5200), modifier = Modifier.size(22.dp))
                    }
                }
            }
            PaywallPlan.Lifetime -> {
                DetailsHeading("Lifetime", "Arabic writing and every lesson, audio story and mini game, for good.")
                listOf("One payment", "Every child", "Forever, including new content").forEach { line ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(26.dp).background(PW.green, CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                        Text(line, style = pwText(16.sp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailsHeading(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = pwText(17.sp))
        Text(body, style = pwText(15.sp, FontWeight.Normal, PW.body, 1.4f))
    }
}

// ---------------------------------------------------------------------------------------------
// Footer
// ---------------------------------------------------------------------------------------------

@Composable
private fun PaywallFooter(
    variant: PaywallVariant,
    state: PaywallUiState,
    ctaLit: Boolean,
    onCta: () -> Unit,
    onSkip: () -> Unit,
    onRestore: () -> Unit,
    onTerms: () -> Unit,
    onPrivacy: () -> Unit
) {
    val offer = state.offer
    val plan = state.selected
    val trialOn = plan == PaywallPlan.Yearly && offer?.trialDays != null

    val (ctaTitle, ctaSub) = when {
        offer == null || plan == null -> "Loading plans…" to null
        plan == PaywallPlan.Yearly && trialOn ->
            "Start for ${offer.zeroPrice} today" to "${offer.trialDays} days free, then ${offer.yearly?.formatted}/year"
        plan == PaywallPlan.Yearly -> "Subscribe for ${offer.yearly?.formatted}/year" to null
        plan == PaywallPlan.Monthly -> "Subscribe for ${offer.monthly?.formatted}/month" to null
        else -> "Buy once for ${offer.lifetime?.formatted}" to null
    }
    val finePrint = when {
        plan == PaywallPlan.Lifetime -> "One-time payment · No subscription"
        trialOn -> "No payment now · Cancel anytime"
        else -> "Billed today · Cancel anytime"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                val r = 28.dp.toPx()
                drawRoundRect(Color.Black.copy(alpha = 0.05f), topLeft = Offset(0f, -4.dp.toPx()), size = Size(size.width, size.height + r), cornerRadius = CornerRadius(r))
                drawRoundRect(Color.White, size = Size(size.width, size.height + r), cornerRadius = CornerRadius(r))
            }
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            state.message?.let {
                Text(it, style = pwText(14.sp, FontWeight.Normal, PW.error, align = TextAlign.Center), modifier = Modifier.padding(bottom = 8.dp))
            }
            val ctaInk = if (offer == null || !ctaLit) PW.muted else Color.White
            LessonPrimaryButton(
                // Grey until the page has risen into place, then blue
                kind = if (offer == null || !ctaLit) LessonButtonKind.Disabled else LessonButtonKind.Primary,
                height = 62.dp,
                onClick = onCta,
                modifier = Modifier.semantics { contentDescription = listOfNotNull(ctaTitle, ctaSub).joinToString(". ") }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    ShrinkToFitText(if (offer == null || plan == null) ctaTitle else cheer(ctaTitle), pwText(21.sp, color = ctaInk, align = TextAlign.Center))
                    ctaSub?.let { ShrinkToFitText(it, pwText(13.sp, FontWeight.Normal, ctaInk.copy(alpha = 0.9f), align = TextAlign.Center)) }
                }
            }
            Text(
                PaywallSkipText,
                style = pwText(16.sp, color = PW.body, align = TextAlign.Center),
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .padding(top = 4.dp)
                    .clickable(onClick = onSkip)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
            val linkStyle = TextLinkStyles(SpanStyle(color = PW.link, textDecoration = TextDecoration.Underline))
            val fine = buildAnnotatedString {
                append(finePrint)
                if (variant.isTrigger) {
                    append(" · ")
                    withLink(LinkAnnotation.Clickable("restore", linkStyle) { onRestore() }) { append("Restore") }
                }
                append(" · ")
                withLink(LinkAnnotation.Clickable("terms", linkStyle) { onTerms() }) { append("Terms") }
                append(" · ")
                withLink(LinkAnnotation.Clickable("privacy", linkStyle) { onPrivacy() }) { append("Privacy") }
            }
            Text(fine, style = pwText(13.sp, FontWeight.Normal, PW.muted, 1.35f, TextAlign.Center))
        }
    }
}

@Composable
private fun PaywallProcessingOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
            .clickable(enabled = true, onClick = {}),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            CircularProgressIndicator(color = Color.White)
            Text("Processing…", style = pwText(16.sp, color = Color.White))
        }
    }
}
