package com.alifba.alifba.presenation.activities.journey

import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import coil.request.ImageRequest
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.foundation.Image
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import kotlin.math.atan2
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.geometry.Rect
import androidx.compose.foundation.layout.width
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.RepeatMode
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
import com.alifba.alifba.ui_components.widgets.BadgeRays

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
/** How long a said phrase stays once its recording has finished */
internal const val SAY_AFTER_AUDIO_MS = 350L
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
internal fun ScenePlaceholder(stop: JourneyStop, nightJourney: Boolean = false, riverside: Boolean = false, trail: Boolean = false, step: JourneyStep? = null, diorama: Boolean = false) {
    val night = nightJourney || stop.id == "muzdalifah"
    val kaaba = stop.steps.asSequence().filterIsInstance<JourneyStep.TraceLoop>().firstOrNull()?.let { stop.place(it.around) }
    Canvas(modifier = Modifier.fillMaxSize()) {
        // The scene image is as wide as the screen and centred vertically (see SceneFrame)
        val imageHeight = size.width * 9f / 16f
        val top = (size.height - imageHeight) / 2f
        fun at(x: Float, y: Float) = Offset(size.width * x, top + imageHeight * y)

        // The Seerah journey: a green riverside instead of sky and sand
        if (riverside) {
            // The same river in every step, with the boat moored at the near dock. A sail step
            // draws the riverside itself, so that it can slide.
            drawRiverside(top, imageHeight, slide = 0f, boatAt = if (step is JourneyStep.Sail || step is JourneyStep.Walk) null else DOCK_FROM, land = stop.land, trail = trail, diorama = diorama)
            return@Canvas
        }

        // The sky of the stop's time of day: a low sun on the left at dawn, a low orange one on the right at sunset
        val time = if (night) "night" else stop.sky
        val sky = when (time) {
            "night" -> sceneNight
            "dawn" -> Color(0xFFFBE0CC)
            "sunset" -> Color(0xFFF6C49A)
            else -> sceneSky
        }
        drawRect(sky)
        when (time) {
            "dawn" -> drawCircle(Color(0xFFF9A65A), imageHeight * 0.06f, at(0.16f, 0.46f))
            "sunset" -> drawCircle(Color(0xFFF08A4B), imageHeight * 0.065f, at(0.84f, 0.48f))
            else -> drawCircle(if (night) Color.White else sceneSun, imageHeight * 0.055f, at(0.86f, 0.2f))
        }
        if (night) {
            drawCircle(sceneNight, imageHeight * 0.05f, at(0.845f, 0.185f))
            listOf(0.1f to 0.16f, 0.24f to 0.3f, 0.4f to 0.14f, 0.55f to 0.26f, 0.7f to 0.12f, 0.93f to 0.36f).forEach { (x, y) ->
                drawCircle(Color.White, imageHeight * 0.006f, at(x, y))
            }
        }
        // Ground: a low rounded rise, then flat sand down to the bottom of the screen
        val ground = at(0f, 0.6f).y
        // Far hills along the horizon, in the sand's colour faded toward the sky
        listOf(Triple(0.1f, 0.36f, 0.2f), Triple(0.4f, 0.28f, 0.13f), Triple(0.66f, 0.4f, 0.22f), Triple(0.95f, 0.3f, 0.15f)).forEach { (cx, w, h) ->
            val topLeft = Offset(size.width * (cx - w / 2f), ground - imageHeight * h)
            val hill = Size(size.width * w, imageHeight * h * 2f)
            drawOval(sceneSandDark, topLeft, hill)
            drawOval(sky.copy(alpha = 0.5f), topLeft, hill)
        }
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
 * "explore": a lit lantern hangs at each spot. Tapping one puts it out and the thing it was
 * marking appears in its place (the miqat sign, the washing area, the masjid) with its name, and
 * its text shows in the dialog. Found things stay, and can be tapped again to hear about them.
 * A spot with no sprite (older content) shows a ticked dot instead.
 *
 * With view "top" the floor round the Kaaba is drawn from above and the spots are placed round
 * it, by how far their anchors are from [kaaba]'s.
 */
/** Where the sand's ground line is in a scene with a sky (Hajj, Umrah), and from how far down a thing counts as standing on the ground */
internal const val GROUND_LINE = 0.66f
private const val GROUND_THINGS_FROM = 0.42f

/** How long the clay bird takes to fly away */
private const val FLY_AWAY_MS = 2200

/** How long the sea takes to split apart */
private const val SEA_SPLIT_MS = 1600

@Composable
internal fun ExploreStep(
    step: JourneyStep.Explore,
    seen: List<String>,
    selected: String?,
    kaaba: JourneyAnchor,
    blackStone: JourneyAnchor,
    alifbaFont: FontFamily,
    onHotspot: (String) -> Unit,
    /** A scene with sand below a sky (Hajj, Umrah): a found thing that belongs on the ground stands on it, with its foot at this height of the scene. 0: things stay at their anchors. */
    groundY: Float = 0f
) {
    val feedback = rememberStepFeedback()
    val hint = rememberIdleHint()
    val scope = rememberCoroutineScope()
    val top = step.view == "top"
    // The sea across the scene, whole until its spot is tapped, then split apart
    val sea = step.effect == "sea_split"
    val split = remember(step.id) { Animatable(if (seen.isNotEmpty()) 1f else 0f) }
    // The thing at the spot flies up and away once it has been tapped (the clay bird)
    val flies = step.effect == "fly_away"
    val flown = remember(step.id) { Animatable(if (seen.isNotEmpty()) 1f else 0f) }
    // The thing at the spot is washed under falling water once it has been tapped (the cucumber in the Sunnah kitchen).
    // It is drawn larger, as the one thing on the counter.
    val washes = step.effect == "wash"
    val washed = remember(step.id) { Animatable(if (seen.isNotEmpty()) 1f else 0f) }
    val big = if (washes) WASH_SCALE else 1f
    val sway by rememberInfiniteTransition(label = "lantern").animateFloat(
        initialValue = -1f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "lanternSway"
    )

    InteractionScene { width, height ->
        val frame = SceneFrame(width, height)
        val (bandTop, bandBottom) = band(height)
        val middleX = width / 2
        val middleY = (bandTop + bandBottom) / 2
        if (top) {
            Canvas(Modifier.fillMaxSize()) {
                val side = (bandBottom - bandTop).toPx() * EXPLORE_KAABA_SHARE
                val start = atan2((frame.y(blackStone) - frame.y(kaaba)).value, (frame.x(blackStone) - frame.x(kaaba)).value)
                drawMataf(Offset(middleX.toPx(), middleY.toPx()), side, side * 0.9f, start)
            }
        }
        // Seen from above, a spot sits as far from the Kaaba in the middle as its anchor is from the Kaaba's
        fun place(spot: JourneyHotspot): Pair<Dp, Dp> =
            if (top) (middleX + frame.x(spot.anchor) - frame.x(kaaba)) to (middleY + frame.y(spot.anchor) - frame.y(kaaba))
            else frame.x(spot.anchor) to frame.y(spot.anchor)

        if (sea) step.hotspots.firstOrNull()?.let { staff ->
            Canvas(Modifier.fillMaxSize()) { drawSea(split.value, frame.y(staff.anchor).toPx(), size.width * 9f / 16f) }
        }

        step.hotspots.forEach { spot ->
            val isSeen = spot.id in seen
            val pop = remember(spot.id) { Pop() }
            val (x, anchorY) = place(spot)
            // A found thing on the ground (not one up in the air, like the green lights) stands on the sand
            val grounded = groundY > 0f && !top && isSeen && spot.sprite.isNotEmpty() && spot.anchor.y >= GROUND_THINGS_FROM
            val y = if (grounded) frame.y(JourneyAnchor(spot.anchor.x, groundY)) - EXPLORE_THING * 0.44f else anchorY
            val size = if ((isSeen || sea || spot.shown) && spot.sprite.isNotEmpty()) EXPLORE_THING * big else MIN_HIT
            Box(
                modifier = Modifier
                    .offset(x = x - size / 2, y = y - size / 2)
                    .size(size)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClickLabel = spot.label
                    ) {
                        hint.poke()
                        if (sea && split.value < 1f) {
                            // The sea opens first; the spot's text shows once the path is dry
                            if (!split.isRunning) {
                                feedback.play(JourneyEffect.Pour)
                                scope.launch { pop.play() }
                                scope.launch {
                                    split.animateTo(1f, tween(SEA_SPLIT_MS))
                                    onHotspot(spot.id)
                                }
                            }
                            return@clickable
                        }
                        feedback.play(JourneyEffect.Twinkle)
                        scope.launch { pop.play() }
                        if (flies && flown.value == 0f) scope.launch { flown.animateTo(1f, tween(FLY_AWAY_MS, easing = FastOutSlowInEasing)) }
                        if (washes && washed.value == 0f) {
                            feedback.play(JourneyEffect.Pour)
                            scope.launch { washed.animateTo(1f, tween(WASH_MS, easing = LinearEasing)) }
                        }
                        onHotspot(spot.id)
                    },
                contentAlignment = Alignment.Center
            ) {
                when {
                    // The sea step asks for the staff by name, so the staff itself stands there, glowing, in place of a lantern
                    !isSeen && (sea || spot.shown) && spot.sprite.isNotEmpty() -> {
                        GlowRing(size = 64.dp, color = lanternGlow)
                        Canvas(Modifier.size(EXPLORE_THING * big * 0.88f).scale(pop.scale.value)) { drawNamedSprite(spot.sprite, Rect(Offset.Zero, this.size)) }
                    }
                    // Not found yet: a lit lantern, swaying a little
                    !isSeen -> {
                        GlowRing(size = 54.dp, color = lanternGlow)
                        Canvas(
                            Modifier.size(EXPLORE_LANTERN).graphicsLayer {
                                rotationZ = sway * 4f
                                transformOrigin = TransformOrigin(0.5f, 0f)
                                scaleX = pop.scale.value
                                scaleY = pop.scale.value
                            }
                        ) { drawSprite(JourneySprite.Lantern, Rect(Offset.Zero, this.size)) }
                    }
                    // Found: the thing itself
                    spot.sprite.isNotEmpty() -> {
                        if (spot.id == selected) Box(Modifier.size(size).background(Color.White.copy(alpha = 0.35f), CircleShape))
                        // A soft shadow under a thing that stands on the ground
                        if (grounded) Box(Modifier.offset(y = size * 0.42f).size(size * 0.8f, size * 0.13f).background(Color.Black.copy(alpha = 0.13f), RoundedCornerShape(50)))
                        Canvas(
                            Modifier.size(size * 0.88f).scale(pop.scale.value).graphicsLayer {
                                if (flies) {
                                    // Up and to the right, smaller and fainter, until it is gone
                                    translationX = (width * 0.42f).toPx() * flown.value
                                    translationY = -(height * 0.5f).toPx() * flown.value
                                    rotationZ = -18f * flown.value
                                    scaleX = 1f - 0.5f * flown.value
                                    scaleY = 1f - 0.5f * flown.value
                                    alpha = (1f - flown.value * flown.value).coerceIn(0f, 1f)
                                }
                            }
                        ) { drawNamedSprite(spot.sprite, Rect(Offset.Zero, this.size)) }
                        if (washes && isSeen) Canvas(Modifier.requiredSize(size * 1.3f)) { drawWash(washed.value, this.size) }
                    }
                    else -> Box(
                        modifier = Modifier
                            .size(HOTSPOT_DOT)
                            .scale(pop.scale.value)
                            .shadow(3.dp, CircleShape)
                            .background(Color.White, CircleShape)
                            .border(3.dp, if (spot.id == selected) interactionGold else Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Check, contentDescription = null, tint = interactionGold, modifier = Modifier.size(20.dp)) }
                }
            }
            // A found thing carries its name
            if (isSeen && spot.sprite.isNotEmpty()) {
                Box(
                    modifier = Modifier.offset(x = x - 80.dp, y = y + EXPLORE_THING * big / 2 - 4.dp).width(160.dp),
                    contentAlignment = Alignment.Center
                ) { PieceLabel(spot.label, alifbaFont) }
            }
        }

        step.hotspots.firstOrNull { it.id !in seen }?.let { next ->
            if (hint.visible) place(next).let { (x, y) -> HintHand(HintGesture.Tap, x, y) }
        }
    }
}

/** How much larger a thing to wash is drawn, and how long the washing lasts. iOS: washScale, washSeconds. */
internal const val WASH_SCALE = 2.2f
internal const val WASH_MS = 1800

/**
 * Water washing the thing in [area]: drops falling on it while [t] runs 0 to 1, splashes and
 * bubbles where they land, then a clean sparkle. iOS: drawWash.
 */
internal fun DrawScope.drawWash(t: Float, area: Size) {
    val w = area.width
    val h = area.height
    val water = Color(0xFF8EC5F0)
    if (t < 0.85f) {
        for (k in 0 until 12) {
            val phase = (t * 4f + k / 12f) % 1f
            val x = w * (0.22f + 0.56f * ((k * 7) % 12) / 11f)
            val y = h * (0.02f + 0.5f * phase)
            drawLine(water.copy(alpha = 0.9f), Offset(x, y), Offset(x, y + h * 0.06f), strokeWidth = w * 0.022f, cap = StrokeCap.Round)
        }
        for (k in 0 until 6) {
            val r = w * (0.025f + 0.015f * ((k + (t * 10).toInt()) % 3))
            drawCircle(Color.White.copy(alpha = 0.75f), r, Offset(w * (0.28f + 0.09f * k), h * (0.56f + 0.05f * ((k % 2)))), style = Stroke(w * 0.008f))
        }
    }
    if (t > 0.7f) {
        val a = ((t - 0.7f) / 0.3f).coerceIn(0f, 1f)
        for ((x, y) in listOf(0.3f to 0.4f, 0.62f to 0.36f, 0.5f to 0.6f, 0.75f to 0.55f)) {
            val c = Offset(w * x, h * y)
            val r = w * 0.05f * a
            drawLine(Color.White, c - Offset(r, 0f), c + Offset(r, 0f), strokeWidth = w * 0.012f, cap = StrokeCap.Round)
            drawLine(Color.White, c - Offset(0f, r), c + Offset(0f, r), strokeWidth = w * 0.012f, cap = StrokeCap.Round)
        }
    }
}

/** The lantern at a spot not yet found, the thing it turns into, and the Kaaba's size when seen from above (a share of the free band) */
private val EXPLORE_LANTERN = 52.dp
private val EXPLORE_THING = 76.dp
private const val EXPLORE_KAABA_SHARE = 0.34f
private val lanternGlow = Color(0xFFF6C445)

// ---------------------------------------------------------------------------------------------
// say
// ---------------------------------------------------------------------------------------------

/**
 * "say": one phrase card at a time, in order: Arabic, how to read it, what it means. Tapping the
 * card says it (its recording plays when there is one), ticks it, and after [SAY_HOLD_MS] brings
 * in the next. The last phrase stays up, ticked.
 */
@Composable
internal fun SayStep(step: JourneyStep.Say, count: Int, speaking: Boolean, compact: Boolean, alifbaFont: FontFamily, onPhrase: (Int) -> Unit, onMore: () -> Unit = {}) {
    val feedback = rememberStepFeedback()
    val hint = rememberIdleHint()
    val scope = rememberCoroutineScope()
    val pop = remember { Pop() }
    val last = step.phrases.lastIndex
    /** The phrase on the card. It trails [count] for a moment so the tick can be seen. */
    var shown by remember { mutableIntStateOf(minOf(count, last)) }
    val fade = remember { Animatable(1f) }
    /** True once the card has been held for its recording, so the wait after it is short */
    var heard by remember { mutableStateOf(false) }
    LaunchedEffect(count, speaking) {
        if (count > shown && count <= last) {
            // The card stays until the phrase's recording has finished
            if (speaking) {
                heard = true
                return@LaunchedEffect
            }
            delay(if (heard) SAY_AFTER_AUDIO_MS else SAY_HOLD_MS)
            heard = false
            fade.animateTo(0f, tween(150))
            shown = count
            fade.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
        }
    }

    /** The phrases behind the link under the card ("See the full dua") are on the card in place of its own */
    var showMore by remember { mutableStateOf(false) }
    val phrase = if (showMore) step.more.first() else step.phrases[shown]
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
            if (step.more.isNotEmpty()) {
                Text(
                    if (showMore) SAY_LESS else step.moreLabel.ifEmpty { SAY_MORE }, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White, maxLines = 1,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clip(CircleShape)
                        .background(journeyBlue)
                        .clickable {
                            feedback.play()
                            showMore = !showMore
                            if (showMore) onMore()
                        }
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )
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

/** The link under a say card that opens its extra phrases, when the content gives it no words, and the link that closes them */
internal const val SAY_MORE = "See the full dua"
internal const val SAY_LESS = "Show less"

// ---------------------------------------------------------------------------------------------
// stamp
// ---------------------------------------------------------------------------------------------

/**
 * "stamp": a stamp waiting to be pressed. Before: a pale disc with a dashed-looking gold ring and
 * a glow. Pressing it stamps it gold with one squash-and-settle, a ring that spreads and fades,
 * and the success haptic. It happens once; after that the stamp just sits there.
 */
@Composable
internal fun StampStep(pressed: Boolean, imageUrl: String, compact: Boolean, alifbaFont: FontFamily, onPress: () -> Unit) {
    // The stamp's own picture, once it has loaded; until then (or with none) a gold star stands in
    // Asked for at its own size: without that the loader waits to be drawn before it starts, and
    // the picture is not drawn until it has loaded, so it would never arrive
    val artContext = androidx.compose.ui.platform.LocalContext.current
    val art = rememberAsyncImagePainter(
        remember(imageUrl) { ImageRequest.Builder(artContext).data(imageUrl).size(coil.size.Size.ORIGINAL).build() }
    )
    val hasArt = art.state is AsyncImagePainter.State.Success
    val stampFeedback = rememberStepFeedback()
    val stampContext = androidx.compose.ui.platform.LocalContext.current
    val haptics = LocalHapticFeedback.current
    val hint = rememberIdleHint()
    val scope = rememberCoroutineScope()
    val pop = remember { Pop() }
    /** 0 -> 1 as the ring spreads and fades; 1 = not showing */
    val ring = remember { Animatable(1f) }
    val size = (if (compact) STAMP_SIZE_COMPACT else STAMP_SIZE) * (if (hasArt) 1.25f else 1f)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size * 1.5f)) {
            if (!pressed) GlowRing(size = size * 1.15f, color = interactionGold)
            // Once pressed, the sun beams turn behind the stamp, as on every badge the child earns
            else BadgeRays(Modifier.requiredSize(size * 1.6f))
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
                    .then(
                        if (hasArt) Modifier else Modifier
                            .shadow(if (pressed) 8.dp else 3.dp, CircleShape)
                            .background(if (pressed) interactionGold else Color.White, CircleShape)
                            .border(5.dp, if (pressed) Color.White else interactionGold, CircleShape)
                            .clip(CircleShape)
                    )
                    .clickable(enabled = !pressed, interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        hint.poke()
                        // The thump of the stamp, then the same cheer as for a new badge
                        stampFeedback.play(JourneyEffect.Stamp)
                        JourneySounds.playCheer(stampContext)
                        scope.launch { pop.play() }
                        scope.launch {
                            ring.snapTo(0f)
                            ring.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
                        }
                        onPress()
                    },
                contentAlignment = Alignment.Center
            ) {
                // The picture is always in the tree, or it would never start loading; it is
                // invisible until it has arrived. Pale and grey until pressed, then full colour.
                Image(
                    painter = art, contentDescription = null,
                    alpha = if (!hasArt) 0f else if (pressed) 1f else 0.55f,
                    colorFilter = if (pressed) null else ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }),
                    modifier = Modifier.fillMaxSize()
                )
                if (!hasArt) {
                    Icon(
                        Icons.Rounded.Star, contentDescription = null,
                        tint = if (pressed) Color.White else interactionGold.copy(alpha = 0.45f),
                        modifier = Modifier.size(size * 0.54f)
                    )
                }
            }
            if (hint.visible && !pressed) HintHandIcon(Modifier.align(Alignment.Center).offset(x = 34.dp, y = 34.dp))
        }
    }
}

/**
 * The trail, its signposts and the walker, drawn over a stop's scene picture. The picture shows
 * only the land, so the way is always in the same place as in the walk step.
 */
@Composable
internal fun TrailOverScene(stop: JourneyStop, step: JourneyStep?) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val imageHeight = size.width * 9f / 16f
        val top = (size.height - imageHeight) / 2f
        drawRiverside(top, imageHeight, slide = 0f, boatAt = if (step is JourneyStep.Sail || step is JourneyStep.Walk) null else DOCK_FROM, land = stop.land, trail = true, over = true)
    }
}
