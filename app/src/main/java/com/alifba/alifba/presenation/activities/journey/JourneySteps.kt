package com.alifba.alifba.presenation.activities.journey

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// The views for the step types built so far: explore, say and stamp, plus the drawn placeholder
// scene. (The trace loop is in JourneyInteractionCircle.kt.) iOS: JourneySteps.swift, with the
// same sizes, timings and colours.

// Style guide palette (docs/activities-style-guide.md)
internal val sceneSky = Color(0xFFD6ECF8)
internal val sceneSand = Color(0xFFF6E7C1)
internal val sceneSandDark = Color(0xFFEAD7A6)
internal val sceneNight = Color(0xFF2B3A67)
internal val sceneKaaba = Color(0xFF1F1F24)
internal val sceneKaabaLit = Color(0xFF2E2E36)
internal val sceneSun = Color(0xFFF6C445)

/** How long a said phrase stays up, with its tick, before the next one comes in */
internal const val SAY_HOLD_MS = 900L
/** Size of a hotspot's dot. Its hit area is [MIN_HIT]. */
internal val HOTSPOT_DOT = 30.dp
internal val STAMP_SIZE = 120.dp
internal val STAMP_SIZE_COMPACT = 96.dp

// ---------------------------------------------------------------------------------------------
// Placeholder scene
// ---------------------------------------------------------------------------------------------

/**
 * Drawn in place of a stop's scene until its image is in Storage: sky, calm sand ground from 60 %
 * down (so the bottom third is quiet behind the dialog), a sun at the top-right where the light
 * comes from, and a Kaaba where the tawaf stops need one. Muzdalifah, the night stop, gets a
 * night sky and a moon. Follows the style guide: flat, rounded, no outlines, no text.
 */
@Composable
internal fun ScenePlaceholder(stop: JourneyStop) {
    val night = stop.id == "muzdalifah"
    val kaaba = stop.steps.asSequence().filterIsInstance<JourneyStep.TraceLoop>().firstOrNull()?.let { stop.place(it.around) }
    Canvas(modifier = Modifier.fillMaxSize()) {
        // The scene image is as wide as the screen and centred vertically (see SceneFrame)
        val imageHeight = size.width * 9f / 16f
        val top = (size.height - imageHeight) / 2f
        fun at(x: Float, y: Float) = Offset(size.width * x, top + imageHeight * y)

        drawRect(if (night) sceneNight else sceneSky)
        // Sun or moon, top-right
        drawCircle(if (night) Color.White else sceneSun, imageHeight * 0.055f, at(0.86f, 0.2f))
        if (night) {
            drawCircle(sceneNight, imageHeight * 0.05f, at(0.845f, 0.185f))
            listOf(0.1f to 0.16f, 0.24f to 0.3f, 0.4f to 0.14f, 0.55f to 0.26f, 0.7f to 0.12f, 0.93f to 0.36f).forEach { (x, y) ->
                drawCircle(Color.White, imageHeight * 0.006f, at(x, y))
            }
        }
        // Ground: a low rounded rise, then flat sand down to the bottom of the screen
        val ground = at(0f, 0.6f).y
        drawOval(sceneSandDark, Offset(-size.width * 0.1f, ground - imageHeight * 0.05f), Size(size.width * 1.2f, imageHeight * 0.2f))
        drawRect(sceneSand, Offset(0f, ground + imageHeight * 0.03f), Size(size.width, size.height - ground))

        kaaba?.let { anchor ->
            // Black cube with its lit face on the right, a gold band and a gold door
            val side = imageHeight * 0.2f
            val c = at(anchor.x, anchor.y)
            val left = c.x - side / 2
            val t = c.y - side / 2
            val corner = CornerRadius(side * 0.06f)
            drawRoundRect(sceneKaaba, Offset(left, t), Size(side, side), corner)
            drawRoundRect(sceneKaabaLit, Offset(left + side * 0.76f, t), Size(side * 0.24f, side), corner)
            drawRect(interactionGold, Offset(left, t + side * 0.2f), Size(side, side * 0.12f))
            drawRoundRect(interactionGold, Offset(left + side * 0.4f, t + side * 0.56f), Size(side * 0.22f, side * 0.44f), CornerRadius(side * 0.04f))
        }
    }
}

// ---------------------------------------------------------------------------------------------
// explore
// ---------------------------------------------------------------------------------------------

/**
 * "explore": a glowing gold spot at each hotspot's anchor. Tapping one opens its text in the
 * dialog and turns it into a white tick, so the child can see which are left. The hint hand
 * points at the next unopened spot after a while.
 */
@Composable
internal fun ExploreStep(step: JourneyStep.Explore, seen: List<String>, selected: String?, onHotspot: (String) -> Unit) {
    val feedback = rememberStepFeedback()
    val hint = rememberIdleHint()
    val scope = rememberCoroutineScope()

    InteractionScene { width, height ->
        val frame = SceneFrame(width, height)
        step.hotspots.forEach { spot ->
            val isSeen = spot.id in seen
            val pop = remember(spot.id) { Pop() }
            val x = frame.x(spot.anchor)
            val y = frame.y(spot.anchor)
            Box(
                modifier = Modifier
                    .offset(x = x - MIN_HIT / 2, y = y - MIN_HIT / 2)
                    .size(MIN_HIT)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClickLabel = spot.label
                    ) {
                        hint.poke()
                        feedback.play()
                        scope.launch { pop.play() }
                        onHotspot(spot.id)
                    },
                contentAlignment = Alignment.Center
            ) {
                if (!isSeen) GlowRing(size = 48.dp, color = interactionGold)
                Box(
                    modifier = Modifier
                        .size(HOTSPOT_DOT)
                        .scale(pop.scale.value)
                        .shadow(3.dp, CircleShape)
                        .background(if (isSeen) Color.White else interactionGold, CircleShape)
                        .border(3.dp, if (spot.id == selected) interactionGold else Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSeen) Icon(Icons.Rounded.Check, contentDescription = null, tint = interactionGold, modifier = Modifier.size(20.dp))
                }
            }
        }

        step.hotspots.firstOrNull { it.id !in seen }?.let { next ->
            if (hint.visible) HintHand(HintGesture.Tap, frame.x(next.anchor), frame.y(next.anchor))
        }
    }
}

// ---------------------------------------------------------------------------------------------
// say
// ---------------------------------------------------------------------------------------------

/**
 * "say": one phrase card at a time, in order: Arabic, how to read it, what it means. Tapping the
 * card says it (its recording plays when there is one), ticks it, and after [SAY_HOLD_MS] brings
 * in the next. The last phrase stays up, ticked.
 */
@Composable
internal fun SayStep(step: JourneyStep.Say, count: Int, compact: Boolean, alifbaFont: FontFamily, onPhrase: (Int) -> Unit) {
    val feedback = rememberStepFeedback()
    val hint = rememberIdleHint()
    val scope = rememberCoroutineScope()
    val pop = remember { Pop() }
    val last = step.phrases.lastIndex
    /** The phrase on the card. It trails [count] for a moment so the tick can be seen. */
    var shown by remember { mutableIntStateOf(minOf(count, last)) }
    val fade = remember { Animatable(1f) }
    LaunchedEffect(count) {
        if (count > shown && count <= last) {
            delay(SAY_HOLD_MS)
            fade.animateTo(0f, tween(150))
            shown = count
            fade.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
        }
    }

    val phrase = step.phrases[shown]
    val said = shown < count
    val shape = RoundedCornerShape(24.dp)
    Box(contentAlignment = Alignment.BottomEnd) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .alpha(fade.value)
                .scale(pop.scale.value)
                .shadow(6.dp, shape)
                .clip(shape)
                .background(Color.White)
                .clickable(enabled = !said, interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    hint.poke()
                    feedback.play()
                    scope.launch { pop.play() }
                    onPhrase(shown)
                }
                .padding(horizontal = 20.dp, vertical = if (compact) 10.dp else 16.dp)
        ) {
            // Arabic reads right to left whatever the phone's language is
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = phrase.arabic,
                    fontSize = if (compact || phrase.arabic.length > 45) 22.sp else 28.sp,
                    lineHeight = if (compact || phrase.arabic.length > 45) 34.sp else 42.sp,
                    color = journeyInk, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(phrase.transliteration, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 20.sp, color = journeyBlue, textAlign = TextAlign.Center)
            Text(phrase.meaning, fontFamily = alifbaFont, fontSize = 15.sp, lineHeight = 19.sp, color = journeyInk, textAlign = TextAlign.Center)
            if (step.phrases.size > 1) {
                Spacer(Modifier.height(8.dp))
                StepDots(done = count, total = step.phrases.size)
            }
        }
        // Corner badge: a speaker while the phrase is waiting to be said, a tick once it has been
        Box(
            modifier = Modifier
                .offset(x = 10.dp, y = 10.dp)
                .size(44.dp)
                .alpha(fade.value)
                .shadow(4.dp, CircleShape)
                .background(interactionGold, CircleShape)
                .border(3.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (said) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp)
            )
        }
        if (hint.visible && !said) HintHandIcon(Modifier.align(Alignment.Center).offset(x = 60.dp, y = 30.dp))
    }
}

// ---------------------------------------------------------------------------------------------
// stamp
// ---------------------------------------------------------------------------------------------

/**
 * "stamp": a stamp waiting to be pressed. Before: a pale disc with a dashed-looking gold ring and
 * a glow. Pressing it stamps it gold with one squash-and-settle, a ring that spreads and fades,
 * and the success haptic. It happens once; after that the stamp just sits there.
 */
@Composable
internal fun StampStep(pressed: Boolean, compact: Boolean, alifbaFont: FontFamily, onPress: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val hint = rememberIdleHint()
    val scope = rememberCoroutineScope()
    val pop = remember { Pop() }
    /** 0 -> 1 as the ring spreads and fades; 1 = not showing */
    val ring = remember { Animatable(1f) }
    val size = if (compact) STAMP_SIZE_COMPACT else STAMP_SIZE

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size * 1.5f)) {
            if (!pressed) GlowRing(size = size * 1.15f, color = interactionGold)
            if (ring.value < 1f) {
                Box(
                    Modifier
                        .size(size)
                        .scale(1f + 0.5f * ring.value)
                        .alpha(1f - ring.value)
                        .border(6.dp, interactionGold, CircleShape)
                )
            }
            Box(
                modifier = Modifier
                    .size(size)
                    .scale(pop.scale.value)
                    .shadow(if (pressed) 8.dp else 3.dp, CircleShape)
                    .background(if (pressed) interactionGold else Color.White, CircleShape)
                    .border(5.dp, if (pressed) Color.White else interactionGold, CircleShape)
                    .clip(CircleShape)
                    .clickable(enabled = !pressed, interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        hint.poke()
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        SoundEffectManager.playClickSound()
                        scope.launch { pop.play() }
                        scope.launch {
                            ring.snapTo(0f)
                            ring.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
                        }
                        onPress()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Star, contentDescription = null,
                    tint = if (pressed) Color.White else interactionGold.copy(alpha = 0.45f),
                    modifier = Modifier.size(size * 0.54f)
                )
            }
            if (hint.visible && !pressed) HintHandIcon(Modifier.align(Alignment.Center).offset(x = 34.dp, y = 34.dp))
        }
        if (pressed) {
            Text(
                text = JourneyCopy.STAMP_EARNED,
                fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = journeyInk,
                modifier = Modifier.shadow(4.dp, CircleShape).background(Color.White, CircleShape).padding(horizontal = 18.dp, vertical = 6.dp)
            )
        }
    }
}
