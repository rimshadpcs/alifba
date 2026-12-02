package com.alifba.alifba.presenation.activities.journey

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// The "tap" and "hold" steps. iOS: JourneyTapHold.swift, with the same numbers and timings.

/** Layout and feel numbers for tap and hold, the same on iOS (TapHoldLayout). */
internal object TapHoldLayout {
    val TENT = 84.dp
    val STAR = 60.dp
    /** How far a lit star swells and shrinks as it twinkles */
    const val TWINKLE = 0.1f
    /** The well beside the cup, and how far its centre is from the cup's */
    val WELL = 150.dp
    val WELL_AWAY = 150.dp
    val CUP_WIDTH = 72.dp
    val CUP_HEIGHT = 84.dp
    /** Seconds of holding to fill or empty the cup */
    const val HOLD_SECONDS = 1.8f
    /** How often the water sound repeats while holding */
    const val POUR_EVERY_MS = 560L
    /** Degrees the cup tips while it is drunk from */
    const val DRINK_TILT = -28f
}

// ---------------------------------------------------------------------------------------------
// tap
// ---------------------------------------------------------------------------------------------

/**
 * "tap": things in the scene that change when tapped. With sprite "tent" each spot is a folded
 * bundle that springs up into a tent; tapping a tent again lights (or puts out) its lamp. With
 * sprite "star" each spot is a pale star that lights up gold and twinkles; tapping it again makes
 * it sparkle. Only the first tap of each spot counts towards the step.
 */
@Composable
internal fun TapStep(
    step: JourneyStep.Tap,
    seen: List<String>,
    topInset: Dp,
    bottomInset: Dp,
    onTap: (String) -> Unit
) {
    val feedback = rememberStepFeedback()
    val hint = rememberIdleHint()
    val scope = rememberCoroutineScope()
    val stars = step.sprite == "star"
    val pops = remember(step.id) { step.spots.associate { it.id to Pop() } }
    /** Tents whose lamp is lit */
    val lit = remember(step.id) { mutableStateListOf<String>() }
    var sparkle by remember(step.id) { mutableStateOf("" to 0) }
    val twinkle by rememberInfiniteTransition(label = "twinkle").animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "twinkleT"
    )

    InteractionScene { width, height ->
        val frame = SceneFrame(width, height)
        // The title is hidden for this step, so spots can sit high in the scene (stars in the sky)
        val top = topInset + ThrowLayout.TOP_CLEAR
        val bottom = height - bottomInset - ThrowLayout.BOTTOM_CLEAR
        val size = if (stars) TapHoldLayout.STAR else TapHoldLayout.TENT
        val hit = maxOf(size, MIN_HIT)
        val places = step.spots.map { spot ->
            Triple(spot, frame.x(spot.anchor), frame.y(spot.anchor).coerceIn(top + size / 2, maxOf(top + size / 2, bottom - size / 2)))
        }

        places.forEachIndexed { i, (spot, x, y) ->
            val on = spot.id in seen
            Box(
                modifier = Modifier
                    .offset(x = x - hit / 2, y = y - hit / 2)
                    .size(hit)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        hint.poke()
                        scope.launch { pops[spot.id]?.play() }
                        when {
                            !on -> {
                                feedback.play(if (stars) JourneyEffect.Twinkle else JourneyEffect.Cloth)
                                if (stars) sparkle = spot.id to sparkle.second + 1
                                onTap(spot.id)
                            }
                            stars -> {
                                feedback.play(JourneyEffect.Twinkle)
                                sparkle = spot.id to sparkle.second + 1
                            }
                            else -> {
                                // A tent that is up: its lamp goes on, or off again
                                feedback.play(JourneyEffect.Click)
                                if (spot.id in lit) lit.remove(spot.id) else lit.add(spot.id)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (!on) GlowRing(size = size * 0.75f, color = if (stars) Color.White else interactionGold)
                if (!stars && spot.id in lit) GlowRing(size = size * 0.5f, color = Color(0xFFF6C445))
                // Lit stars twinkle, each a little out of step with the next
                val swell = if (stars && on) 1f + TapHoldLayout.TWINKLE * (if (i % 2 == 0) twinkle else 1f - twinkle) else 1f
                Canvas(
                    Modifier.size(size).graphicsLayer {
                        val s = (pops[spot.id]?.scale?.value ?: 1f) * swell
                        scaleX = s
                        scaleY = s
                    }
                ) {
                    val (sprite, picture) = when {
                        stars -> if (on) JourneySprite.Star to "hajj_star" else JourneySprite.StarDim to "hajj_star_dim"
                        !on -> JourneySprite.TentFolded to "hajj_tent_folded"
                        spot.id in lit -> JourneySprite.TentLit to "hajj_tent_lit"
                        else -> JourneySprite.Tent to "hajj_tent"
                    }
                    drawPictureOr(picture, sprite, Rect(Offset.Zero, this.size))
                }
            }
        }

        places.firstOrNull { it.first.id == sparkle.first }?.let { (_, x, y) -> EffectBurst(JourneyEffect.Sparkle, x, y, sparkle.second) }

        if (hint.visible) {
            places.firstOrNull { it.first.id !in seen }?.let { (_, x, y) -> HintHand(HintGesture.Tap, x, y) }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// hold
// ---------------------------------------------------------------------------------------------

/**
 * "hold": the cup of Zamzam. With action "fill" it stands under a tap: while a finger is held on
 * it water runs and the cup fills. With action "drink" it starts full: while held it tips and
 * empties. Letting go pauses; nothing is lost. When it is full (or empty) the step is done.
 */
@Composable
internal fun HoldStep(step: JourneyStep.Hold, done: Boolean, onHeld: () -> Unit) {
    val feedback = rememberStepFeedback()
    val hint = rememberIdleHint()
    val pop = remember { Pop() }
    val drink = step.isDrink
    /** How full the cup is, 0 to 1 */
    var level by remember { mutableFloatStateOf(if (drink != done) 1f else 0f) }
    var pressed by remember { mutableStateOf(false) }
    var splash by remember { mutableStateOf(0) }
    val currentOnHeld by rememberUpdatedState(onHeld)
    val currentDone by rememberUpdatedState(done)
    val tilt by animateFloatAsState(if (drink && pressed && !done) TapHoldLayout.DRINK_TILT else 0f, tween(180), label = "cupTilt")

    // The cup fills (or empties) for as long as it is held
    LaunchedEffect(pressed) {
        if (!pressed || currentDone) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val step = (now - last) / 1_000_000_000f / TapHoldLayout.HOLD_SECONDS
            last = now
            level = (level + if (drink) -step else step).coerceIn(0f, 1f)
            if (level == (if (drink) 0f else 1f)) {
                feedback.play(JourneyEffect.Click)
                splash++
                launch { pop.play() }
                currentOnHeld()
                break
            }
        }
    }
    // The sound of water, for as long as it runs
    LaunchedEffect(pressed, done) {
        while (pressed && !done) {
            JourneySounds.play(JourneyEffect.Pour)
            delay(TapHoldLayout.POUR_EVERY_MS)
        }
    }

    InteractionScene { width, height ->
        val frame = SceneFrame(width, height)
        val (top, bottom) = band(height)
        val x = frame.x(step.anchor)
        // Room above the cup for the tap it fills from
        // The cup and the well stand on the sand: their feet are on the ground line of the scene, not at the anchor's height
        val groundLine = (height - width * 9f / 16f) / 2 + width * 9f / 16f * GROUND_LINE
        val y = (groundLine - TapHoldLayout.CUP_HEIGHT / 2).coerceIn(top + TapHoldLayout.CUP_HEIGHT / 2 + 34.dp, maxOf(top + TapHoldLayout.CUP_HEIGHT / 2 + 34.dp, bottom - TapHoldLayout.CUP_HEIGHT / 2))
        // A soft shadow under each, so they sit on the ground
        listOf(x - TapHoldLayout.WELL_AWAY to TapHoldLayout.WELL * 0.9f, x to TapHoldLayout.CUP_WIDTH * 1.1f).forEach { (cx, w) ->
            Box(Modifier.offset(x = cx - w / 2, y = y + TapHoldLayout.CUP_HEIGHT / 2 - 7.dp).size(w, 14.dp).background(Color.Black.copy(alpha = 0.13f), RoundedCornerShape(50)))
        }
        val cupTop = y - TapHoldLayout.CUP_HEIGHT / 2

        // The well of Zamzam stands beside the cup; when filling, a stone spout runs from it to
        // over the cup
        val wellX = x - TapHoldLayout.WELL_AWAY
        Canvas(Modifier.offset(x = wellX - TapHoldLayout.WELL / 2, y = y + TapHoldLayout.CUP_HEIGHT / 2 - TapHoldLayout.WELL).size(TapHoldLayout.WELL)) {
            drawPictureOr("hajj_zamzam_well", JourneySprite.ZamzamWell, Rect(Offset.Zero, size))
        }
        if (!drink) {
            Canvas(Modifier.offset(x = wellX, y = cupTop - 40.dp).size(TapHoldLayout.WELL_AWAY - 31.dp, 16.dp)) {
                drawRoundRect(Color(0xFF9A958C), Offset.Zero, size, CornerRadius(8.dp.toPx()))
            }
            // The spout's end, and the water running from it while the cup is held
            Canvas(Modifier.offset(x = x - 40.dp, y = cupTop - 40.dp).size(80.dp, 40.dp + TapHoldLayout.CUP_HEIGHT)) {
                val stone = Color(0xFF9A958C)
                drawRoundRect(stone, Offset(0f, 0f), Size(size.width * 0.62f, 16.dp.toPx()), CornerRadius(8.dp.toPx()))
                drawRoundRect(stone, Offset(size.width * 0.5f - 9.dp.toPx(), 0f), Size(18.dp.toPx(), 30.dp.toPx()), CornerRadius(6.dp.toPx()))
                if (pressed && !done) {
                    // From the spout down to the water in the cup
                    val to = 40.dp.toPx() + TapHoldLayout.CUP_HEIGHT.toPx() * (0.9f - 0.78f * level)
                    drawRoundRect(Color(0xFF7FA6EE), Offset(size.width * 0.5f - 4.dp.toPx(), 28.dp.toPx()), Size(8.dp.toPx(), to - 28.dp.toPx()), CornerRadius(4.dp.toPx()))
                }
            }
        }

        Box(
            modifier = Modifier
                .offset(x = x - 80.dp, y = y - 80.dp)
                .size(160.dp)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown()
                        hint.poke()
                        pressed = true
                        waitForUpOrCancellation()
                        pressed = false
                        hint.poke()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (!done && !pressed) GlowRing(size = 96.dp, color = interactionGold)
            Canvas(
                Modifier.size(TapHoldLayout.CUP_WIDTH, TapHoldLayout.CUP_HEIGHT).graphicsLayer {
                    scaleX = pop.scale.value
                    scaleY = pop.scale.value
                    rotationZ = tilt
                }
            ) { drawCup(level) }
        }

        EffectBurst(JourneyEffect.Pour, x, cupTop + 10.dp, splash)

        if (hint.visible && !pressed && !done) HintHand(HintGesture.Hold, x, y)
    }
}
