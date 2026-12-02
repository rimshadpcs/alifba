package com.alifba.alifba.presenation.stories
import com.alifba.alifba.utils.PremiumAccess
import android.app.Activity
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.People
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import com.alifba.alifba.ui_components.widgets.AuthTheme
import com.alifba.alifba.ui_components.widgets.DotLottieView
import com.alifba.alifba.ui_components.widgets.LessonButtonKind
import com.alifba.alifba.ui_components.widgets.LessonPrimaryButton
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.alifba.alifba.BuildConfig
import androidx.datastore.preferences.core.stringPreferencesKey
import com.alifba.alifba.features.authentication.dataStore
import kotlinx.coroutines.flow.firstOrNull
import com.alifba.alifba.R
import com.alifba.alifba.presenation.SubscriptionViewModel
import com.alifba.alifba.ui_components.dialogs.ParentGate
import com.alifba.alifba.ui_components.theme.darkBlue
import com.alifba.alifba.ui_components.theme.darkPink
import com.alifba.alifba.ui_components.theme.darkPurple
import com.alifba.alifba.ui_components.theme.navyBlue
import com.alifba.alifba.ui_components.theme.sage
import com.alifba.alifba.service.SubscriptionTrialReminderReceiver
import com.alifba.alifba.utils.requestNotificationPermission
import com.alifba.alifba.utils.shouldAskNotifications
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await

// Pieces of the retired RevenueCatPaywall that the discount paywalls still use.
internal enum class TimelineMarker {
    CHECK,
    BELL,
    SUBSCRIPTION
}

private val PaywallGold = Color(0xFFFFC93C)

/**
 * The child the paywalls speak to: the current profile's name for a signed-in parent (this
 * device's active profile, as ProfileViewModel picks it), else the name typed during onboarding
 * (the paywall right after onboarding comes before sign-up).
 */
@Suppress("UNCHECKED_CAST")
internal suspend fun loadPaywallChildName(context: android.content.Context): String? {
    val prefs = context.dataStore.data.firstOrNull()
    val onboardingName = prefs?.get(stringPreferencesKey("onboarding_child_name"))?.trim()?.takeIf { it.isNotEmpty() }
    val uid = prefs?.get(stringPreferencesKey("user_id"))?.takeIf { it.isNotBlank() }
        ?: com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
        ?: return onboardingName
    return try {
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        val userDoc = db.collection("users").document(uid).get().await()
        val profiles = (userDoc.get("profiles") as? List<Map<String, Any>>).orEmpty()
        if (profiles.isEmpty()) return onboardingName
        val activeId = prefs?.get(stringPreferencesKey("device_id"))?.let { deviceId ->
            db.collection("users").document(uid).collection("devices").document(deviceId)
                .get().await().getString("activeProfileId")
        }
        val profile = profiles.firstOrNull { it["profileId"] == activeId }
            ?: profiles.getOrNull((userDoc.getLong("activeProfileIndex") ?: 0L).toInt())
            ?: profiles.first()
        (profile["childName"] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: onboardingName
    } catch (e: Exception) {
        onboardingName
    }
}

/** Free-trial length of the annual plan, in days, if the store product has one */
internal fun annualTrialDays(annual: Package): Int? {
    val period = annual.product.defaultOption?.freePhase?.billingPeriod ?: return null
    val days = when (period.unit) {
        com.revenuecat.purchases.models.Period.Unit.DAY -> period.value
        com.revenuecat.purchases.models.Period.Unit.WEEK -> period.value * 7
        com.revenuecat.purchases.models.Period.Unit.MONTH -> period.value * 30
        com.revenuecat.purchases.models.Period.Unit.YEAR -> period.value * 365
        else -> return null
    }
    return days.takeIf { it > 0 }
}

private data class PaywallReview(val title: String, val quote: String, val name: String)

private val paywallReviews = listOf(
    PaywallReview(
        "Worth it for our family",
        "The quizzes are actually fun! My daughter doesn't even realise she's being tested. She just wants to earn the next badge.",
        "Aisha M."
    ),
    PaywallReview(
        "We chose Premium and love it",
        "The gamification is spot on. My son was so proud when he unlocked his first collectible badge.",
        "Yusra"
    ),
    PaywallReview(
        "A good deal to learn more",
        "We use it for car rides instead of videos. The stories keep them quiet and engaged.",
        "Amana"
    )
)

/** Swipeable parent reviews with page dots */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun PaywallTestimonials(modifier: Modifier = Modifier) {
    val k = LessonTheme.scale()
    val pagerState = rememberPagerState(pageCount = { paywallReviews.size })
    val shape = RoundedCornerShape(LessonTheme.radius)
    val context = LocalContext.current
    // "Remove animations" in the system settings: no auto-advance
    val reduceMotion = remember {
        android.provider.Settings.Global.getFloat(
            context.contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    }
    // Set once the parent swipes; from then on the cards stay where they put them
    var userSwiped by remember { mutableStateOf(false) }
    LaunchedEffect(pagerState) {
        pagerState.interactionSource.interactions.collect { interaction ->
            if (interaction is androidx.compose.foundation.interaction.DragInteraction.Start) userSwiped = true
        }
    }
    // Slides to the next review every 5 seconds, wrapping round, until the parent swipes. Stops
    // when the paywall leaves the screen.
    LaunchedEffect(userSwiped, reduceMotion) {
        if (userSwiped || reduceMotion) return@LaunchedEffect
        while (true) {
            delay(5_000)
            pagerState.animateScrollToPage(
                page = (pagerState.currentPage + 1) % paywallReviews.size,
                animationSpec = tween(durationMillis = 600)
            )
        }
    }

    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height((148 * k).dp)
        ) { page ->
            val review = paywallReviews[page]
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White, shape)
                    .border(2.dp, LessonTheme.line, shape)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(5) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = PaywallGold,
                            modifier = Modifier.size((16 * k).dp)
                        )
                    }
                }
                Text(
                    text = "\"${review.title}\"",
                    style = LessonTheme.answer().copy(fontSize = (17 * k).sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = review.quote,
                    style = LessonTheme.answer().copy(
                        fontSize = (14 * k).sp,
                        fontWeight = FontWeight.Normal,
                        color = LessonTheme.ink.copy(alpha = 0.85f)
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = review.name,
                    style = LessonTheme.answer().copy(fontSize = (13 * k).sp, color = AuthTheme.secondaryText)
                )
            }
        }

        Row(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(paywallReviews.size) { index ->
                val selected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .size(width = if (selected) 22.dp else 8.dp, height = 8.dp)
                        .background(if (selected) LessonTheme.primary else Color(0xFFD9DEEA), CircleShape)
                )
            }
        }
    }
}

/** Today / Day N / Day M side by side, joined by a line: blue into the reminder, gold into the plan */
@Composable
internal fun PaywallTrialRow(
    steps: List<Triple<String, String, TimelineMarker>>,
    modifier: Modifier = Modifier,
    title: String = "How your free trial works"
) {
    val k = LessonTheme.scale()
    val iconSize = (34 * k).dp
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = title, style = LessonTheme.answer().copy(fontSize = (19 * k).sp))
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(iconSize)
            ) {
                val third = size.width / 3f
                val y = size.height / 2f
                val stroke = 3.dp.toPx()
                drawLine(LessonTheme.primary, Offset(third / 2f, y), Offset(third * 1.5f, y), stroke)
                drawLine(PaywallGold, Offset(third * 1.5f, y), Offset(third * 2.5f, y), stroke)
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                steps.forEach { (title, detail, marker) ->
                    PaywallTrialStep(title, detail, marker, iconSize, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
internal fun PaywallTrialStep(title: String, detail: String, marker: TimelineMarker, iconSize: Dp, modifier: Modifier) {
    val k = LessonTheme.scale()
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .background(
                    when (marker) {
                        TimelineMarker.CHECK -> LessonTheme.primary
                        TimelineMarker.BELL -> Color.White
                        TimelineMarker.SUBSCRIPTION -> PaywallGold
                    },
                    CircleShape
                )
                .then(if (marker == TimelineMarker.BELL) Modifier.border(2.5.dp, LessonTheme.primary, CircleShape) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            when (marker) {
                TimelineMarker.CHECK -> Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(iconSize * 0.5f))
                TimelineMarker.BELL -> Icon(Icons.Outlined.Notifications, null, tint = LessonTheme.primary, modifier = Modifier.size(iconSize * 0.5f))
                TimelineMarker.SUBSCRIPTION -> Icon(
                    painter = painterResource(id = R.drawable.ic_crown_filled),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(iconSize * 0.52f)
                )
            }
        }
        Text(
            text = title,
            style = LessonTheme.answer().copy(fontSize = (16 * k).sp),
            modifier = Modifier.padding(top = 6.dp)
        )
        Text(
            text = detail,
            style = LessonTheme.answer().copy(
                fontSize = (13 * k).sp,
                fontWeight = FontWeight.Normal,
                color = AuthTheme.secondaryText,
                textAlign = TextAlign.Center
            ),
            maxLines = 2
        )
    }
}


private fun scaledDp(base: Int, scale: Float) = (base * scale).dp

private fun scaledSp(base: Int, scale: Float) = (base * scale).sp

private fun timelineItemGap(scale: Float) = if (scale > 1f) 10.dp else scaledDp(8, scale)
