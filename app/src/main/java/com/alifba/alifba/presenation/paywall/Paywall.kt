package com.alifba.alifba.presenation.paywall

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
 * trial) or a details card for the picked plan, and a pinned footer. [variant] picks the banner, the copy and the skip link. Prices and the trial come from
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
                    onRestore = { gated(GatedAction.Restore) }
                )
                Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                    Spacer(Modifier.height(if (variant.isTrigger) 22.dp else 18.dp))
                    PlanSection(
                        variant = variant,
                        state = state,
                        onSelect = vm::select,
                        onRetry = vm::load
                    )
                    val offer = state.offer
                    val plan = state.selected
                    if (offer != null && plan != null) {
                        Spacer(Modifier.height(22.dp))
                        if (plan == PaywallPlan.Yearly && offer.trialDays != null) {
                            TrialTimeline(offer, Modifier.padding(horizontal = 12.dp))
                        } else {
                            PlanDetails(
                                plan = plan,
                                offer = offer,
                                onSwitchToYearly = { vm.select(PaywallPlan.Yearly) },
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
            PaywallFooter(
                variant = variant,
                state = state,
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
private fun PaywallHeader(variant: PaywallVariant, name: PaywallName, onRestore: () -> Unit) {
    val (before, highlight, after) = variant.title(name)
    val title = buildAnnotatedString {
        append(before)
        withStyle(SpanStyle(color = PW.blue)) { append(highlight) }
        append(after)
    }
    if (variant == PaywallVariant.Onboarding) {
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
    } else {
        when (variant) {
            PaywallVariant.AddProfile -> AddProfileBanner()
            PaywallVariant.Lessons -> LessonsBanner()
            PaywallVariant.Stories -> StoriesBanner()
            else -> GamesBanner()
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
    onSelect: (PaywallPlan) -> Unit,
    onRetry: () -> Unit
) {
    val offer = state.offer
    when {
        offer != null -> Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(PaywallPlan.Yearly, PaywallPlan.Monthly, PaywallPlan.Lifetime)
                .filter { it in offer.plans }
                .forEach { plan ->
                    PlanRow(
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
    var tag: String? = null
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
            tag = offer.savePercent?.let { "SAVE $it%" }
        }
        PaywallPlan.Lifetime -> {
            name = "Lifetime"; price = offer.lifetime?.formatted.orEmpty(); period = "one time"
            note = if (variant == PaywallVariant.AddProfile) "Every child included" else "Pay once, yours forever"
        }
    }
    val border = if (selected) PW.blue else PW.line
    val edge = if (selected) PW.blueEdge else PW.line
    val face = if (selected) PW.sky else Color.White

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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(name, style = pwText(18.sp), maxLines = 1)
                tag?.let {
                    Text(
                        it,
                        style = pwText(12.sp, color = PW.goldInk).copy(letterSpacing = 0.04.em),
                        maxLines = 1,
                        modifier = Modifier
                            .background(PW.gold, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            ShrinkToFitText(note, pwText(14.sp, color = if (plan == PaywallPlan.Yearly) PW.greenText else PW.muted))
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(price, style = pwText(21.sp), maxLines = 1)
            Text(period, style = pwText(13.sp, color = if (selected) PW.blueDeep else PW.muted), maxLines = 1)
        }
    }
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
private fun ShrinkToFitText(text: String, style: TextStyle) {
    var size by remember(text) { mutableStateOf(style.fontSize) }
    Text(
        text = text,
        style = style.copy(fontSize = size),
        maxLines = 1,
        softWrap = false,
        onTextLayout = { result: TextLayoutResult ->
            if (result.didOverflowWidth && size.value > 12f) size = (size.value * 0.92f).sp
        }
    )
}

// ---------------------------------------------------------------------------------------------
// How your free week works: three steps side by side, only while yearly with a trial is picked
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
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "HOW YOUR FREE ${if (trial == 7) "WEEK" else "TRIAL"} WORKS",
            style = pwText(14.sp, color = PW.greenText, align = TextAlign.Center).copy(letterSpacing = 0.07.em),
            modifier = Modifier.semantics { heading() }
        )
        Box(Modifier.fillMaxWidth()) {
            // Lines between the circle centres (1/6, 3/6 and 5/6 of the width), stopping short of each circle
            Canvas(Modifier.matchParentSize()) {
                val w = size.width
                val gap = 24.dp.toPx()
                val h = 3.dp.toPx()
                val y = 17.dp.toPx() - h / 2f
                fun segment(colors: List<Color>, from: Float, to: Float) {
                    if (to <= from) return
                    drawRoundRect(
                        Brush.horizontalGradient(colors, startX = from, endX = to),
                        topLeft = Offset(from, y),
                        size = Size(to - from, h),
                        cornerRadius = CornerRadius(h / 2f)
                    )
                }
                segment(listOf(PW.green, PW.blue), w / 6f + gap, w / 2f - gap)
                segment(listOf(PW.blue, PW.gold), w / 2f + gap, w * 5f / 6f - gap)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                steps.forEach { step ->
                    Column(
                        modifier = Modifier.weight(1f).semantics(mergeDescendants = true) {},
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(Modifier.size(34.dp).background(step.color, CircleShape), contentAlignment = Alignment.Center) {
                            step.icon()
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            ShrinkToFitText(step.title, pwText(16.sp, align = TextAlign.Center))
                            Text(step.detail, style = pwText(14.sp, FontWeight.Normal, PW.body, 1.35f, TextAlign.Center))
                        }
                    }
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
                "Full access to every lesson, audio story and mini game. ${offer.yearly?.formatted.orEmpty()} today and each year."
            )
            PaywallPlan.Monthly -> {
                DetailsHeading(
                    "Monthly plan",
                    "Full access to every lesson, audio story and mini game. ${offer.monthly?.formatted.orEmpty()} today and each month."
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
                DetailsHeading("Lifetime", "Every lesson, audio story and mini game, for good.")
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
            LessonPrimaryButton(
                kind = if (offer == null) LessonButtonKind.Disabled else LessonButtonKind.Yellow,
                height = 62.dp,
                onClick = onCta,
                modifier = Modifier.semantics { contentDescription = listOfNotNull(ctaTitle, ctaSub).joinToString(". ") }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    ShrinkToFitText(ctaTitle, pwText(21.sp, color = Color(0xFF141414), align = TextAlign.Center))
                    ctaSub?.let { ShrinkToFitText(it, pwText(13.sp, FontWeight.Normal, Color(0xFF4A3A10), align = TextAlign.Center)) }
                }
            }
            Text(
                variant.skipText,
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
