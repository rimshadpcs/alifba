package com.alifba.alifba.presenation.activities.books

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.alifba.alifba.presenation.activities.safari.cardButtonInk
import com.alifba.alifba.presenation.activities.safari.safariGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

// A book page's interactions, drawn into the reader. iOS: BookInteractions.swift.
//   popup          tap the picture and its parts rise up off the page, springy, one after another
//   door           tap the closed door and its two halves swing open in 3D onto the warm scene behind (artOpen), with
//                  a soft chime; the page turns only once it's open
//   wudu-then-say  on the words page: tap the eight wudu steps in order, each filling with water and read out; then
//                  the words of the shahadah, a tap to reveal each line; then every door in the picture swings open
//                  together with the outro
//   slider         drag the handle (the first part) along its track: "orbit", the sun and the moon each going round
//                  their own dashed loop, side by side, never touching; "arc", the sun crossing the sky from sunrise
//                  to sunset as the sky changes colour, then the moon and stars fading in
//   reveal         glowing spots on the picture; a tap plays the spot's effect and reveals its part: "rain" (drops fall
//                  from the cloud, then the plants grow up), "pop" (the part springs out) or "spread" (the colour spreads
//                  out in a widening circle). The page turns once every spot is revealed.
//   say            on the words page, like the end of wudu-then-say: the words to say, a tap per line, then the outro
// And the quiz after the last page: one question at a time, big answer buttons, the explanation after each answer. A
// wrong answer can be tried once more; after that the right one is shown, and the quiz goes on.

private const val DOOR_MS = 1000
private const val SWING = 104f
private val waterBlue = Color(0xFF5BA8E0)
private val rightGreen = Color(0xFF6FB45A)
private val wrongRed = Color(0xFFE0604A)

/** What has happened on one page: its door opened, its parts popped up, how far through the wudu the child is */
internal class PageStage(parts: Int, steps: Int, spots: Int = 0) {
    val open = Animatable(0f)
    var opened by mutableStateOf(false)
    val parts = List(parts) { Animatable(0f) }
    /** The wudu panel is showing (after the page has been read, or when asked for) */
    var wuduShown by mutableStateOf(false)
    /** How many wudu steps are done */
    var step by mutableIntStateOf(0)
    val fills = List(steps) { Animatable(0f) }
    /** How many lines of the shahadah are revealed */
    var said by mutableIntStateOf(0)
    /** The wudu, the shahadah and the doors are done: the page may turn */
    var wuduDone by mutableStateOf(false)
    /** A slider's place: the orbit's angle in radians, or how far across the sky the sun is (0 to 1); NaN until moved */
    var slide by mutableFloatStateOf(Float.NaN)
    /** The slider has been moved, so its hint goes */
    var slid by mutableStateOf(false)
    /** How far the orbit has been turned in all, for a sparkle after a whole lap; and whether that (or nightfall) has played */
    var turned = 0f
    var celebrated = false
    /** Each reveal spot: tapped, and its effect from 0 to 1 */
    val tapped = List(spots) { mutableStateOf(false) }
    val reveals = List(spots) { Animatable(0f) }
    val allRevealed: Boolean get() = tapped.all { it.value }
}

/** Where a slider's parts go, as fractions of the picture (the placeholders and the art are drawn to match) */
internal object Tracks {
    // orbit: the handle's loop on the left, the other part's on the right
    const val SUN_X = 0.29f; const val SUN_Y = 0.5f; const val SUN_R = 0.18f; const val SUN_SIZE = 0.16f
    const val MOON_X = 0.74f; const val MOON_Y = 0.5f; const val MOON_R = 0.15f; const val MOON_SIZE = 0.12f
    /** The orbit starts with the sun at the top of its loop; the moon goes round twice as fast */
    const val ORBIT_START = (-PI / 2).toFloat()
    // arc: half an ellipse from the left horizon to the right
    const val ARC_X = 0.5f; const val ARC_Y = 0.8f; const val ARC_RX = 0.4f; const val ARC_RY = 0.6f; const val ARC_SIZE = 0.16f
    const val ARC_START = 0.08f

    fun sun(a: Float) = Offset(SUN_X + SUN_R * cos(a), SUN_Y + SUN_R * sin(a))
    fun moon(a: Float) = Offset(MOON_X + MOON_R * cos(2 * a), MOON_Y + MOON_R * sin(2 * a))
    fun arc(t: Float) = Offset(ARC_X - ARC_RX * cos(PI.toFloat() * t), ARC_Y - ARC_RY * sin(PI.toFloat() * t))

    /** The sky at `t` across the arc, top and bottom: dawn, day, sunset, night */
    private val skies = listOf(
        0f to (Color(0xFF8FB8E8) to Color(0xFFFFC79A)),
        0.3f to (Color(0xFF5AAEEA) to Color(0xFFBDE6FF)),
        0.7f to (Color(0xFF6BB2E6) to Color(0xFFCFEBFF)),
        0.88f to (Color(0xFF6C5B9E) to Color(0xFFFF9E6B)),
        1f to (Color(0xFF121A3D) to Color(0xFF2E3B73))
    )

    fun sky(t: Float): Pair<Color, Color> {
        val i = skies.indexOfLast { it.first <= t }.coerceIn(0, skies.size - 2)
        val (t0, a) = skies[i]
        val (t1, b) = skies[i + 1]
        val k = ((t - t0) / (t1 - t0)).coerceIn(0f, 1f)
        return lerp(a.first, b.first, k) to lerp(a.second, b.second, k)
    }

    /** How dark it is: 0 by day, 1 once the sun has set */
    fun night(t: Float): Float {
        val k = ((t - 0.8f) / 0.2f).coerceIn(0f, 1f)
        return k * k * (3 - 2 * k)
    }
}

/** The arched doorway in a box `w` by `h`: straight sides and a half-circle top */
internal fun archPath(w: Float, h: Float, dx: Float = 0f, dy: Float = 0f): Path = Path().apply {
    moveTo(dx, dy + h)
    lineTo(dx, dy + w / 2)
    arcTo(Rect(dx, dy, dx + w, dy + w), 180f, 180f, false)
    lineTo(dx + w, dy + h)
    close()
}

/**
 * The picture on the left page, square: a popup's parts rising off it, or a door (or every door) swinging open onto
 * artOpen. [ready] says the page has been read (or the child reads alone), so its interaction may start; [onDoors]
 * opens the doors, also called by the wudu panel at its end.
 */
@Composable
internal fun ArtStage(book: Book, page: BookPage, stage: PageStage, side: Dp, ready: Boolean, alifbaFont: FontFamily, onDoors: () -> Unit) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val it = page.interaction
    val sidePx = with(density) { side.toPx() }
    val slider = it as? BookInteraction.Slider
    // Dragging the slider: the orbit follows the finger round the sun's loop; the arc follows it across
    fun slideTo(o: Offset, start: Boolean) {
        val s = slider ?: return
        stage.slid = true
        if (s.track == "orbit") {
            val target = atan2(o.y / sidePx - Tracks.SUN_Y, o.x / sidePx - Tracks.SUN_X)
            val now = stage.slide.takeUnless { v -> v.isNaN() } ?: Tracks.ORBIT_START
            var delta = (target - now) % (2 * PI.toFloat())
            if (delta > PI) delta -= 2 * PI.toFloat() else if (delta < -PI) delta += 2 * PI.toFloat()
            stage.slide = now + delta
            if (!start) stage.turned += abs(delta)
            if (!stage.celebrated && stage.turned >= 2 * PI) { stage.celebrated = true; JourneySounds.play(JourneyEffect.Sparkle) }
        } else {
            val t = ((o.x / sidePx - 0.1f) / 0.8f).coerceIn(0f, 1f)
            stage.slide = t
            if (!stage.celebrated && t >= 0.97f) { stage.celebrated = true; JourneySounds.play(JourneyEffect.Twinkle) }
        }
    }
    val drag = if (slider != null && ready) Modifier.pointerInput(slider, stage) {
        detectDragGestures(onDragStart = { o -> slideTo(o, start = true) }) { change, _ -> change.consume(); slideTo(change.position, start = false) }
    } else Modifier
    Box(Modifier.size(side).clip(RoundedCornerShape(10.dp)).then(drag)) {
        val k = stage.open.value
        val hasDoors = (it is BookInteraction.Door || it is BookInteraction.WuduThenSay) && page.artOpen != null && page.doors.isNotEmpty()
        if (slider?.track == "arc") {
            ArcSky(book, page, slider, stage, side)
        } else if (hasDoors && (stage.opened || k > 0f)) {
            // Behind: the scene with the doors open
            AsyncImage(book.url(page.artOpen!!), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
            // The rest of the closed picture fades as the doors swing
            if (k < 1f) AsyncImage(
                book.url(page.art), contentDescription = null, contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    alpha = 1f - k
                    clip = true
                    shape = GenericShape { size, _ ->
                        addRect(Rect(0f, 0f, size.width, size.height))
                        page.doors.forEach { d -> addPath(archPath(d.w * size.width, d.h * size.height, d.x * size.width, d.y * size.height)) }
                        fillType = PathFillType.EvenOdd
                    }
                }
            )
            // Each door's two halves, cut out of the closed picture, swinging open on their hinges
            if (k < 1f) page.doors.forEach { d ->
                for (half in listOf(-1, 1)) {
                    val leafX = (d.x + if (half > 0) d.w / 2 else 0f) * sidePx
                    val leafY = d.y * sidePx
                    val leafW = d.w / 2 * sidePx
                    val leafH = d.h * sidePx
                    Box(
                        Modifier.offset(with(density) { leafX.toDp() }, with(density) { leafY.toDp() }).size(with(density) { leafW.toDp() }, with(density) { leafH.toDp() })
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(if (half < 0) 0f else 1f, 0.5f)
                                rotationY = -half * SWING * k
                                cameraDistance = 10f * density.density
                                clip = true
                                shape = GenericShape { _, _ -> addPath(archPath(d.w * sidePx, d.h * sidePx, if (half > 0) -leafW else 0f, 0f)) }
                            }
                    ) {
                        AsyncImage(
                            book.url(page.art), contentDescription = null, contentScale = ContentScale.FillBounds,
                            modifier = Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).requiredSize(side)
                                .offset(with(density) { (-leafX).toDp() }, with(density) { (-leafY).toDp() })
                        )
                        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f * k)))
                    }
                }
            }
        } else {
            AsyncImage(book.url(page.art), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
        }
        if (slider?.track == "orbit") OrbitParts(book, page, slider, stage, side, ready)
        if (it is BookInteraction.Reveal) RevealParts(book, it, stage)
        // A popup's parts, rising off the page from their bottom edge, one after another
        if (it is BookInteraction.Popup) it.parts.forEachIndexed { i, part ->
            val p = stage.parts.getOrNull(i)?.value ?: 0f
            if (p > 0f) AsyncImage(
                book.partUrl(part), contentDescription = null, contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    rotationX = 70f * (1f - p)
                    scaleY = 0.25f + 0.75f * p
                    alpha = (p * 3f).coerceIn(0f, 1f)
                    cameraDistance = 10f * density.density
                }
            )
        }
        // Tapping the picture: the parts pop up (again), or the door opens
        if (it is BookInteraction.Popup || it is BookInteraction.Door) Box(
            Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, enabled = ready) {
                when (it) {
                    is BookInteraction.Popup -> {
                        JourneySounds.play(JourneyEffect.Sparkle)
                        stage.parts.forEachIndexed { i, a ->
                            scope.launch { a.snapTo(0f); delay(i * 160L); a.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 210f)) }
                        }
                    }
                    is BookInteraction.Door -> if (!stage.opened) onDoors()
                    else -> {}
                }
            }
        )
        // A reveal's glowing spots, until each is tapped
        if (it is BookInteraction.Reveal) it.spots.forEachIndexed { i, spot ->
            if (stage.tapped.getOrNull(i)?.value != false) return@forEachIndexed
            val r = side * 0.085f
            Box(
                Modifier.offset(side * spot.x - r, side * spot.y - r).size(r * 2)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, enabled = ready) {
                        stage.tapped[i].value = true
                        JourneySounds.play(if (it.effect == "rain") JourneyEffect.Pour else JourneyEffect.Sparkle)
                        scope.launch {
                            val a = stage.reveals[i]
                            when (it.effect) {
                                "rain" -> a.animateTo(1f, tween(1800, easing = LinearEasing))
                                "pop" -> a.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 220f))
                                else -> a.animateTo(1f, tween(1000, easing = FastOutSlowInEasing))
                            }
                        }
                        if (stage.allRevealed) scope.launch { delay(900); JourneySounds.play(JourneyEffect.Twinkle) }
                    }
            ) { GlowSpot(bright = ready) }
        }
        // The hint: the prompt, and a tapping hand where to tap (or drag), until it's been done
        val waiting = ready && when (it) {
            is BookInteraction.Popup -> stage.parts.all { a -> a.value == 0f }
            is BookInteraction.Door -> !stage.opened
            is BookInteraction.Slider -> !stage.slid
            is BookInteraction.Reveal -> !stage.allRevealed
            else -> false
        }
        if (waiting) {
            val target = if (it is BookInteraction.Door) page.doors.firstOrNull() else null
            val next = (it as? BookInteraction.Reveal)?.spots?.getOrNull(stage.tapped.indexOfFirst { t -> !t.value })
            val handle = slider?.let { s -> if (s.track == "orbit") Tracks.sun(Tracks.ORBIT_START) else Tracks.arc(Tracks.ARC_START) }
            val hx = target?.let { d -> d.x + d.w / 2 } ?: next?.x ?: handle?.x ?: 0.5f
            val hy = target?.let { d -> d.y + d.h * 0.55f } ?: next?.let { n -> n.y + 0.06f } ?: handle?.let { h -> h.y + 0.05f } ?: 0.5f
            TapHand(Modifier.offset(side * hx - 26.dp, side * hy - 26.dp))
            Text(
                it?.prompt.orEmpty(), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = activityInk, textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.BottomCenter).padding(10.dp).shadow(3.dp, CircleShape).background(Color.White, CircleShape).padding(horizontal = 14.dp, vertical = 7.dp)
            )
        }
    }
}

/** A tapping hand, pressing gently, to show where to tap */
@Composable
internal fun TapHand(modifier: Modifier = Modifier) {
    val beat = rememberInfiniteTransition(label = "hand")
    val k by beat.animateFloat(0f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "handPress")
    Box(modifier.size(52.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(52.dp).scale(0.7f + 0.5f * k).background(Color.White.copy(alpha = 0.45f * (1f - k)), CircleShape))
        Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = activityInk, modifier = Modifier.size(34.dp).offset(y = (6 * k).dp))
    }
}

/** A soft glowing spot to tap, breathing gently */
@Composable
private fun GlowSpot(bright: Boolean) {
    val beat = rememberInfiniteTransition(label = "glow")
    val k by beat.animateFloat(0.82f, 1.08f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "glowPulse")
    Box(
        Modifier.fillMaxSize().scale(k).alpha(if (bright) 1f else 0.55f).drawBehind {
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF6CF), Color(0xFFFFE08A).copy(alpha = 0.75f), Color(0xFFFFE08A).copy(alpha = 0f))))
            drawCircle(Color.White.copy(alpha = 0.9f), radius = size.minDimension * 0.3f, style = Stroke(3.dp.toPx()))
        }
    )
}

/** A slider part's sprite, centred on `at` (fractions of the picture), `size` of the picture wide */
@Composable
private fun Sprite(url: String, at: Offset, size: Float, side: Dp, modifier: Modifier = Modifier) {
    AsyncImage(url, contentDescription = null, contentScale = ContentScale.Fit, modifier = modifier.offset(side * (at.x - size / 2), side * (at.y - size / 2)).size(side * size))
}

/** The orbit: each loop dashed, the sun on the left one (the handle, in a gold ring) and the moon on the right */
@Composable
private fun OrbitParts(book: Book, page: BookPage, it: BookInteraction.Slider, stage: PageStage, side: Dp, ready: Boolean) {
    val a = stage.slide.takeUnless { v -> v.isNaN() } ?: Tracks.ORBIT_START
    Canvas(Modifier.fillMaxSize()) {
        val dash = PathEffect.dashPathEffect(floatArrayOf(12.dp.toPx(), 9.dp.toPx()))
        val line = Stroke(3.dp.toPx(), pathEffect = dash, cap = StrokeCap.Round)
        drawCircle(Color.White.copy(alpha = 0.55f), Tracks.SUN_R * size.width, Offset(Tracks.SUN_X * size.width, Tracks.SUN_Y * size.height), style = line)
        drawCircle(Color.White.copy(alpha = 0.55f), Tracks.MOON_R * size.width, Offset(Tracks.MOON_X * size.width, Tracks.MOON_Y * size.height), style = line)
    }
    val sun = Tracks.sun(a)
    if (ready) Box(
        Modifier.offset(side * (sun.x - Tracks.SUN_SIZE * 0.62f), side * (sun.y - Tracks.SUN_SIZE * 0.62f)).size(side * Tracks.SUN_SIZE * 1.24f)
            .border(3.dp, safariGold.copy(alpha = 0.85f), CircleShape)
    )
    Sprite(book.sliderUrl(page.id, it.parts[0]), sun, Tracks.SUN_SIZE, side)
    it.parts.getOrNull(1)?.let { Sprite(book.sliderUrl(page.id, it), Tracks.moon(a), Tracks.MOON_SIZE, side) }
}

/**
 * The arc: the sky drawn behind the picture (the land, with a clear sky), its colour going from dawn to day to sunset
 * to night as the sun (the handle) crosses it, setting behind the hills; then the night pictures (the moon, the stars)
 * fade in over it all.
 */
@Composable
private fun ArcSky(book: Book, page: BookPage, it: BookInteraction.Slider, stage: PageStage, side: Dp) {
    val t = stage.slide.takeUnless { v -> v.isNaN() } ?: Tracks.ARC_START
    val (top, bottom) = Tracks.sky(t)
    val night = Tracks.night(t)
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(top, bottom))))
    Sprite(book.sliderUrl(page.id, it.parts[0]), Tracks.arc(t), Tracks.ARC_SIZE, side)
    AsyncImage(book.url(page.art), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
    Box(Modifier.fillMaxSize().background(Color(0xFF0B1240).copy(alpha = 0.4f * night)))
    if (night > 0f) it.parts.drop(1).forEach { part ->
        AsyncImage(book.sliderUrl(page.id, part), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize().alpha(night))
    }
}

/** A reveal's parts, each playing its effect from its spot once tapped; and the rain, falling from each cloud tapped */
@Composable
private fun RevealParts(book: Book, it: BookInteraction.Reveal, stage: PageStage) {
    it.spots.forEachIndexed { i, spot ->
        val v = stage.reveals.getOrNull(i)?.value ?: 0f
        if (v <= 0f) return@forEachIndexed
        val url = book.revealUrl(spot.reveals)
        when (it.effect) {
            // The plants grow up from the ground once the rain has started
            "rain" -> {
                val g = ((v - 0.35f) / 0.65f).coerceIn(0f, 1f)
                val eased = 1f - (1f - g) * (1f - g)
                if (g > 0f) AsyncImage(
                    url, contentDescription = null, contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize().graphicsLayer {
                        clip = true
                        shape = GenericShape { size, _ -> addRect(Rect(0f, size.height * 0.9f * (1f - eased), size.width, size.height)) }
                    }
                )
            }
            // The part springs out from its spot
            "pop" -> AsyncImage(
                url, contentDescription = null, contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    transformOrigin = TransformOrigin(spot.x, spot.y)
                    scaleX = v; scaleY = v
                    alpha = (v * 3f).coerceIn(0f, 1f)
                }
            )
            // The colour spreads out from its spot in a widening circle
            else -> AsyncImage(
                url, contentDescription = null, contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    clip = true
                    shape = GenericShape { size, _ -> addOval(Rect(Offset(spot.x * size.width, spot.y * size.height), size.width * 1.45f * v)) }
                }
            )
        }
    }
    if (it.effect == "rain") Canvas(Modifier.fillMaxSize()) {
        it.spots.forEachIndexed { i, spot ->
            val v = stage.reveals.getOrNull(i)?.value ?: 0f
            if (v <= 0f || v >= 1f) return@forEachIndexed
            val from = (spot.y + 0.06f) * size.height
            val to = 0.8f * size.height
            for (n in 0 until 12) {
                val p = v * 1.7f - (n % 4) * 0.1f - (n / 4) * 0.22f
                if (p !in 0f..1f) continue
                val x = (spot.x + ((n * 37) % 11 - 5) / 5f * 0.07f) * size.width
                val y = from + p * (to - from)
                drawLine(waterBlue.copy(alpha = 1f - p * p), Offset(x, y), Offset(x - 2.dp.toPx(), y + 16.dp.toPx()), strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
            }
        }
    }
}

/** Swings the door (or every door) of a page open, with a soft chime */
internal suspend fun swingOpen(stage: PageStage) {
    if (stage.opened) return
    stage.opened = true
    JourneySounds.play(JourneyEffect.Twinkle)
    stage.open.snapTo(0f)
    stage.open.animateTo(1f, tween(DOOR_MS, easing = FastOutSlowInEasing))
}

/**
 * The wudu page's panel, on the words page: the steps in order, each filling with water and read out; then the
 * shahadah, a tap to reveal each line, its Arabic, how to say it and what it means; then the outro, as every door in the
 * picture swings open. [say] plays clips and lights them up with [lit].
 */
@Composable
internal fun WuduPanel(
    book: Book, it: BookInteraction.WuduThenSay, stage: PageStage, textSize: TextUnit, alifbaFont: FontFamily,
    litWord: (String) -> Int?, say: (List<String>) -> Unit, onDoors: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val wobble = remember { Animatable(0f) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 46.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        val stepsDone = stage.step >= it.steps.size
        if (!stepsDone) {
            Text(it.prompt, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = textSize * 0.8f, color = activityInk, textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            // The steps, four to a row, in order: the next one has a ring and the hand
            it.steps.chunked(4).forEachIndexed { r, row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                    row.forEachIndexed { c, s ->
                        val i = r * 4 + c
                        val fill = stage.fills.getOrNull(i)?.value ?: 0f
                        val next = i == stage.step
                        Box(
                            Modifier.weight(1f).aspectRatio(1f)
                                .graphicsLayer { if (next) translationX = sin(wobble.value * 18f) * 10f * (1f - wobble.value) }
                                .shadow(2.dp, RoundedCornerShape(14.dp)).clip(RoundedCornerShape(14.dp)).background(Color.White)
                                .border(if (next) 3.dp else 1.5.dp, if (next) safariGold else Color(0xFFE3D4B4), RoundedCornerShape(14.dp))
                                .clickable {
                                    if (i == stage.step) {
                                        JourneySounds.play(JourneyEffect.Pour)
                                        stage.step = i + 1
                                        scope.launch { stage.fills[i].animateTo(1f, tween(700, easing = FastOutSlowInEasing)) }
                                        say(listOf("wudu_${s.id}"))
                                    } else if (i > stage.step) scope.launch {
                                        JourneySounds.play(JourneyEffect.Click)
                                        wobble.snapTo(0f); wobble.animateTo(1f, tween(500))
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            // The water rising in the tile
                            Box(Modifier.fillMaxWidth().fillMaxHeight(fill).align(Alignment.BottomCenter).background(waterBlue.copy(alpha = 0.35f)))
                            AsyncImage(book.wuduUrl(s.id), contentDescription = s.label, modifier = Modifier.fillMaxSize().padding(8.dp))
                            Text(
                                "${i + 1}", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.White,
                                modifier = Modifier.align(Alignment.TopStart).padding(4.dp).background(if (i < stage.step) waterBlue else activityInk.copy(alpha = 0.6f), CircleShape).padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                            if (next) TapHand(Modifier.align(Alignment.BottomEnd).offset(x = 10.dp, y = 10.dp).scale(0.7f))
                        }
                    }
                }
            }
            // The step just done, read out
            val last = it.steps.getOrNull(stage.step - 1)
            if (last != null) Text(
                litLine(last.label, litWord("wudu_${last.id}")), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = textSize * 0.85f, color = activityInk,
                textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp)
            )
        } else {
            // The shahadah: a tap to reveal each line, in order
            it.say.forEachIndexed { i, line ->
                val shown = i < stage.said
                val next = i == stage.said
                Column(
                    Modifier.fillMaxWidth().padding(bottom = 10.dp).shadow(2.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
                        .background(if (shown) Color(0xFFFFF6DC) else Color.White)
                        .border(2.dp, if (shown) Color(0xFFF2D38A) else if (next) safariGold else Color(0xFFE3D4B4), RoundedCornerShape(16.dp))
                        .clickable(enabled = next || shown) {
                            if (next) { stage.said = i + 1; JourneySounds.play(JourneyEffect.Sparkle) }
                            say(listOf("say_${i + 1}_arabic", "say_${i + 1}_meaning"))
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (shown) {
                        Text(line.arabic, fontSize = textSize * 1.05f, lineHeight = textSize * 1.6f, color = activityInk, textAlign = TextAlign.Center, style = TextStyle(textDirection = TextDirection.Rtl), modifier = Modifier.fillMaxWidth())
                        Text(line.transliteration, fontFamily = alifbaFont, fontStyle = FontStyle.Italic, fontSize = textSize * 0.7f, color = Color(0xFF3E8E4F), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 2.dp))
                        Text(litLine(line.meaning, litWord("say_${i + 1}_meaning")), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = textSize * 0.72f, color = activityInk, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 2.dp))
                    } else Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 44.dp)) {
                        Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = if (next) safariGold else Color(0xFFBDB5A6), modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (next) "Tap to say it" else "…", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = textSize * 0.75f, color = if (next) activityInk else Color(0xFFBDB5A6))
                    }
                }
            }
            // Then every door opens, with the outro
            if (stage.said >= it.say.size) {
                LaunchedEffect(Unit) {
                    delay(500)
                    onDoors()
                    say(listOf("outro"))
                    stage.wuduDone = true
                }
                Text(
                    litLine(it.outro, litWord("outro")), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = textSize * 0.85f, color = activityInk,
                    textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

/** One line, with the word being said lit up */
internal fun litLine(text: String, word: Int?) = androidx.compose.ui.text.buildAnnotatedString {
    text.split(Regex("\\s+")).filter { w -> w.isNotEmpty() }.forEachIndexed { i, w ->
        if (i > 0) append(" ")
        if (i == word) pushStyle(androidx.compose.ui.text.SpanStyle(background = Color(0xFFFFE08A)))
        append(w)
        if (i == word) pop()
    }
}

/**
 * The quiz after the last page: one question at a time, with big answer buttons. A right answer goes green and its
 * explanation follows; a wrong one shakes and may be tried once more, after which the right one is shown and the quiz
 * goes on. [onDone] gets, for each question, whether it was right the first time.
 */
@Composable
internal fun QuizPage(
    book: Book, textSize: TextUnit, alifbaFont: FontFamily, readToMe: Boolean, active: Boolean,
    litWord: (String) -> Int?, say: (List<String>) -> Unit, onDone: (List<Boolean>) -> Unit
) {
    val scope = rememberCoroutineScope()
    var q by remember { mutableIntStateOf(0) }
    var tries by remember { mutableIntStateOf(0) }
    var wrong by remember { mutableStateOf<Int?>(null) }
    var settled by remember { mutableStateOf(false) }
    val results = remember { mutableStateListOf<Boolean>() }
    val shake = remember { Animatable(0f) }
    val question = book.quiz.getOrNull(q) ?: return
    // "Read to me" reads each question out, once the page has settled
    LaunchedEffect(q, active) { if (readToMe && active) say(listOf("quiz_${q + 1}_question")) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, top = 18.dp, bottom = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "Question ${q + 1} of ${book.quiz.size}", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = activityInk,
            modifier = Modifier.background(Color(0xFFEDE3CC), CircleShape).padding(horizontal = 12.dp, vertical = 4.dp)
        )
        Text(
            litLine(question.question, litWord("quiz_${q + 1}_question")), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = textSize, lineHeight = textSize * 1.3f,
            color = activityInk, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 10.dp, bottom = 12.dp).clickable { say(listOf("quiz_${q + 1}_question")) }
        )
        // The answers in a shuffled order, the same for the whole question, so the right one isn't always first
        val order = remember(q) { question.options.indices.shuffled() }
        order.forEach { i ->
            val option = question.options[i]
            val right = settled && i == question.answer
            val isWrong = wrong == i
            Row(
                Modifier.fillMaxWidth().padding(bottom = 8.dp).heightIn(min = 52.dp)
                    .graphicsLayer { if (isWrong) translationX = sin(shake.value * 20f) * 12f * (1f - shake.value) }
                    .shadow(if (right) 4.dp else 2.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp))
                    .background(if (right) rightGreen else if (isWrong) wrongRed.copy(alpha = 0.15f) else Color.White)
                    .border(2.dp, if (right) rightGreen else if (isWrong) wrongRed else Color(0xFFE3D4B4), RoundedCornerShape(26.dp))
                    .clickable(enabled = !settled && wrong != i) {
                        if (i == question.answer) {
                            JourneySounds.play(JourneyEffect.Sparkle)
                            results += tries == 0
                            settled = true
                            say(listOf("quiz_${q + 1}_explain"))
                        } else {
                            JourneySounds.play(JourneyEffect.Thud)
                            wrong = i
                            tries += 1
                            scope.launch { shake.snapTo(0f); shake.animateTo(1f, tween(500)) }
                            // A second wrong answer: show the right one, and go on
                            if (tries >= 2) { results += false; settled = true; say(listOf("quiz_${q + 1}_explain")) }
                        }
                    }
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(option, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = textSize * 0.9f, color = if (right) Color.White else activityInk, modifier = Modifier.weight(1f))
                if (right) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }
        if (!settled && wrong != null) Text("Try again!", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = wrongRed)
        if (settled) {
            Text(
                litLine(question.explain, litWord("quiz_${q + 1}_explain")), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = textSize * 0.8f, color = activityInk,
                textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 6.dp)
            )
            Row(
                Modifier.heightIn(min = 48.dp).shadow(3.dp, CircleShape).clip(CircleShape).background(safariGold)
                    .clickable {
                        JourneySounds.play(JourneyEffect.Click)
                        if (q + 1 < book.quiz.size) { q += 1; tries = 0; wrong = null; settled = false } else onDone(results.toList())
                    }
                    .padding(horizontal = 24.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (q + 1 < book.quiz.size) "Next question" else "Finish", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = cardButtonInk)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = cardButtonInk, modifier = Modifier.size(20.dp))
            }
        }
    }
}
