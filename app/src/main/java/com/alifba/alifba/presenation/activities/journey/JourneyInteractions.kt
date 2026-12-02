package com.alifba.alifba.presenation.activities.journey

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.delay

// Shared by the step views: colours, step feedback, the pop, the idle hint hand, the counter and
// the glow. iOS has the same helpers in JourneyInteractions.swift.

internal val interactionInk = Color(0xFF1F2A44)
internal val interactionBlue = Color(0xFF4A7FE0)
internal val interactionGold = Color(0xFFE8B33A)
internal val interactionWater = Color(0xFF7FA6EE)

/** Smallest hit area any interaction may use */
internal val MIN_HIT = 64.dp

/** How long the child can do nothing before the hint hand appears */
internal const val IDLE_HINT_MS = 6_000L

/** How long before a hint that gives the answer away may show ([IdleHint.long]) */
internal const val LONG_IDLE_MS = 12_000L

/** Haptic tap and the action's sound: played on every step that counts (and, softly, on a "not this one"). */
fun interface StepFeedback {
    fun play(effect: JourneyEffect)

    fun play() = play(JourneyEffect.Click)
}

@Composable
internal fun rememberStepFeedback(): StepFeedback {
    val haptics = LocalHapticFeedback.current
    val context = androidx.compose.ui.platform.LocalContext.current
    return remember(haptics) {
        JourneySounds.load(context)
        StepFeedback { effect ->
            // A "not this one" gets the lightest tap; everything else the usual one
            haptics.performHapticFeedback(if (effect == JourneyEffect.Thud) HapticFeedbackType.TextHandleMove else HapticFeedbackType.LongPress)
            JourneySounds.play(effect)
        }
    }
}

/** A quick scale-up-and-settle, for the visual pop on a step. Use [scale] on the thing that pops. */
@Stable
internal class Pop {
    val scale = Animatable(1f)

    suspend fun play() {
        scale.snapTo(1.25f)
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
    }
}

/** Shows the hint hand once the child has done nothing for [IDLE_HINT_MS]. Call [poke] on any touch. */
@Stable
internal class IdleHint {
    private var pokes by mutableIntStateOf(0)
    var visible by mutableStateOf(false)
        private set

    /** True once the child has done nothing for [LONG_IDLE_MS] */
    var long by mutableStateOf(false)
        private set

    fun poke() {
        pokes++
    }

    @Composable
    fun Run() {
        LaunchedEffect(pokes) {
            visible = false
            long = false
            delay(IDLE_HINT_MS)
            visible = true
            delay(LONG_IDLE_MS - IDLE_HINT_MS)
            long = true
        }
    }
}

@Composable
internal fun rememberIdleHint(): IdleHint = remember { IdleHint() }.also { it.Run() }

/** The hint's pointer icon on its white disc. Position and animate it with [modifier]. */
@Composable
internal fun HintHandIcon(modifier: Modifier = Modifier) {
    Icon(
        imageVector = Icons.Rounded.TouchApp,
        contentDescription = null,
        tint = interactionInk,
        modifier = modifier
            .size(48.dp)
            .shadow(3.dp, CircleShape)
            .background(Color.White, CircleShape)
            .padding(8.dp)
    )
}

/** The hint hand sliding from one point to another, over and over: shows a drag, swipe or flick. */
@Composable
internal fun BoxScope.TravelHint(fromX: Dp, fromY: Dp, toX: Dp, toY: Dp) {
    val t by rememberInfiniteTransition(label = "travelHint").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Restart),
        label = "travelHintT"
    )
    HintHandIcon(
        Modifier.offset(
            x = fromX + (toX - fromX) * t - 10.dp,
            y = fromY + (toY - fromY) * t - 8.dp
        )
    )
}

/** What the hint hand demonstrates */
internal enum class HintGesture { Tap, Hold }

/**
 * The animated hint: a simple pointer icon acting out the gesture, placed just below-right of
 * [centerX], [centerY] so it points at the target without covering it.
 */
@Composable
internal fun BoxScope.HintHand(gesture: HintGesture, centerX: Dp, centerY: Dp) {
    val transition = rememberInfiniteTransition(label = "hintHand")
    // Tap: quick repeated presses. Hold: press and stay down.
    val press by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(if (gesture == HintGesture.Tap) 550 else 1500),
            if (gesture == HintGesture.Tap) RepeatMode.Reverse else RepeatMode.Restart
        ),
        label = "hintPress"
    )
    val pressed = if (gesture == HintGesture.Tap) press else minOf(press * 4f, 1f)
    Icon(
        imageVector = Icons.Rounded.TouchApp,
        contentDescription = null,
        tint = interactionInk,
        modifier = Modifier
            .offset(x = centerX + 14.dp, y = centerY + 16.dp - 10.dp * pressed)
            .size(48.dp)
            .scale(1f - 0.12f * pressed)
            .shadow(3.dp, CircleShape)
            .background(Color.White, CircleShape)
            .padding(8.dp)
    )
}

/** "3 / 7", top-right under the close button. Only shown when the step repeats. */
@Composable
internal fun BoxScope.InteractionCounter(count: Int, repeat: Int, alifbaFont: FontFamily) {
    if (repeat <= 1) return
    Text(
        text = "$count / $repeat",
        fontFamily = alifbaFont,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = interactionInk,
        modifier = Modifier
            .align(Alignment.TopEnd)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(top = 62.dp, end = 16.dp)
            .shadow(4.dp, CircleShape)
            .background(Color.White, CircleShape)
            .padding(horizontal = 18.dp, vertical = 6.dp)
    )
}

/** A soft pulsing disc behind a target, to show where to touch. */
@Composable
internal fun GlowRing(size: Dp, modifier: Modifier = Modifier, color: Color = Color.White) {
    val pulse by rememberInfiniteTransition(label = "glow").animateFloat(
        initialValue = 0.92f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "glowScale"
    )
    Box(modifier = modifier.size(size).scale(pulse).background(color.copy(alpha = 0.5f), CircleShape))
}

/** Small filled or empty dots, for steps inside a single interaction (the three snips). */
@Composable
internal fun StepDots(done: Int, total: Int, modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.Row(
        modifier = modifier,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
    ) {
        repeat(total) { i ->
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .background(if (i < done) interactionGold else Color.White, CircleShape)
                    .border(1.5.dp, interactionInk.copy(alpha = 0.25f), CircleShape)
            )
        }
    }
}

/** Lays a step view out over the whole screen and gives it the screen's size. */
@Composable
internal fun InteractionScene(content: @Composable BoxScope.(width: Dp, height: Dp) -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        content(maxWidth, maxHeight)
    }
}

/**
 * Where the 16:9 scene image sits on a screen of [width] x [height]: as wide as the screen and
 * centred vertically. Phones wider than 16:9 lose a little off the top and bottom; taller screens
 * (tablets) show the placeholder's sky above it and ground below. Anchors are fractions of the image.
 */
internal class SceneFrame(private val width: Dp, height: Dp) {
    private val imageHeight = width * 9f / 16f
    private val top = (height - imageHeight) / 2

    fun x(anchor: JourneyAnchor): Dp = width * anchor.x
    fun y(anchor: JourneyAnchor): Dp = top + imageHeight * anchor.y
}
