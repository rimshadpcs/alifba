package com.alifba.alifba.presenation.activities.sky

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.books.TapHand
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.alifba.alifba.presenation.activities.safari.safariGold
import com.alifba.alifba.presenation.activities.safari.safariGreen
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// The night sky's nine interactions, each played in place over the veiled sky, in screen space under the top bar and the
// dialog. Places are shares of the screen's width (x) and height u (y); sizes are shares of u. Pictures come from the
// sky's art (art/{name}.webp); sparkles, beams, lines and trails are drawn here. Each shows its success, then calls
// [onDone] (the screen waits a moment more before the veil lifts). iOS: SkyInteractions.swift.

private val ink = Color(0xFF2B2B33)
private val beamYellow = Color(0xFFFFE27A)
private val warmGlow = Color(0xFFFFD27A)
private val marsRed = Color(0xFFFF9A7A)

/** The share of the telescope lens picture that is glass: the close-ups are clipped to it */
private const val LENS_GLASS = 0.84f
/** The lights-off veil: drawn over the screen's 0.55 veil, it makes it 0.80 (0.25 deeper) */
private const val EXTRA_VEIL = 0.25f / 0.45f

/** The interaction for [wonder]: [art] gives a picture's address by its name, [play] says a clip of the sky's */
@Composable
internal fun SkyPlay(wonder: SkyWonder, art: (String) -> String, alifbaFont: FontFamily, isTablet: Boolean, play: (String?) -> Unit, onDone: () -> Unit) {
    var finished by remember { mutableStateOf(false) }
    val currentOnDone by rememberUpdatedState(onDone)
    val done = { if (!finished) { finished = true; currentOnDone() } }
    val x = wonder.interaction
    Box(Modifier.fillMaxSize()) {
        when (x.type) {
            "tap-light" -> TapLight(x, alifbaFont, isTablet, done)
            "reveal-moon" -> RevealMoon(art, done)
            "tap-glow" -> TapGlow(x, art, done)
            "time-spin" -> TimeSpin(art, done)
            "connect" -> Connect(x, alifbaFont, done)
            "tap-label" -> TapLabel(wonder, art, alifbaFont, play, done)
            "telescope" -> Telescope(x, art, alifbaFont, done)
            "catch" -> Catch(art, done)
            "lights-off" -> LightsOff(art, done)
            // An interaction this build doesn't know: nothing to do, so the wonder is found
            else -> LaunchedEffect(Unit) { done() }
        }
    }
}

// ---- shared pieces ----

/** The seeded generator both apps share: next = (s × 1103515245 + 12345) mod 2^31, as a share of 2^31 */
internal class SkyRandom(seed: Long) {
    private var s = seed
    fun next(): Float {
        s = (s * 1103515245L + 12345L) % 2147483648L
        return (s / 2147483648.0).toFloat()
    }
}

/** A tap: a touch that moves less than 12 dp before it lifts; [onTap] is given where it went down */
internal suspend fun PointerInputScope.detectSkyTaps(onTap: (Offset) -> Unit) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        if (awaitSkyTap(down)) onTap(down.position)
    }
}

/** Follows [down] until it lifts: true if it moved less than 12 dp all the while */
internal suspend fun AwaitPointerEventScope.awaitSkyTap(down: PointerInputChange): Boolean {
    val limit = 12.dp.toPx()
    while (true) {
        val c = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: return false
        if ((c.position - down.position).getDistance() >= limit) return false
        if (!c.pressed) return true
    }
}

/** Seconds since it was first composed, every frame; read it only while drawing */
@Composable
private fun rememberClock(): FloatState {
    val t = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { t.floatValue = (it - start) / 1_000_000_000f }
    }
    return t
}

/** A picture centred on ([cx], [cy]), [w] by [h], fitted */
@Composable
private fun Pic(url: String, cx: Dp, cy: Dp, w: Dp, h: Dp, modifier: Modifier = Modifier, scale: ContentScale = ContentScale.Fit) {
    AsyncImage(url, contentDescription = null, contentScale = scale, modifier = Modifier.offset(cx - w / 2, cy - h / 2).size(w, h).then(modifier))
}

/** Lays its content out at its own size with its point ([ax], [ay]) (shares of that size) at ([x], [y]) pixels of the parent */
private fun Modifier.anchorAt(x: Float, y: Float, ax: Float = 0.5f, ay: Float = 0.5f) = layout { measurable, constraints ->
    val p = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
    layout(constraints.maxWidth, constraints.maxHeight) { p.place((x - p.width * ax).roundToInt(), (y - p.height * ay).roundToInt()) }
}

/** A white ring breathing round something to tap */
@Composable
private fun PulseRing(cx: Dp, cy: Dp, d: Dp) {
    val k by rememberInfiniteTransition(label = "skyRing").animateFloat(0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "skyRingT")
    Box(
        Modifier.offset(cx - d / 2, cy - d / 2).size(d)
            .graphicsLayer { scaleX = 0.9f + 0.2f * k; scaleY = 0.9f + 0.2f * k; alpha = 0.9f - 0.5f * k }
            .border(3.dp, Color.White, CircleShape)
    )
}

/** A 4-point sparkle [r] from its middle to each point, with a soft glow */
internal fun DrawScope.drawSparkle(c: Offset, r: Float, color: Color, alpha: Float) {
    if (r <= 0f || alpha <= 0f) return
    val i = r * 0.28f
    val star = Path().apply {
        moveTo(c.x, c.y - r); lineTo(c.x + i, c.y - i); lineTo(c.x + r, c.y); lineTo(c.x + i, c.y + i)
        lineTo(c.x, c.y + r); lineTo(c.x - i, c.y + i); lineTo(c.x - r, c.y); lineTo(c.x - i, c.y - i); close()
    }
    drawCircle(color.copy(alpha = 0.25f * alpha.coerceAtMost(1f)), r * 0.9f, c)
    drawPath(star, color.copy(alpha = alpha.coerceAtMost(1f)))
}

/** A soft warm (or white) glow round [c], [r] across */
private fun DrawScope.drawHalo(c: Offset, r: Float, color: Color, alpha: Float) {
    if (r <= 0f || alpha <= 0f) return
    drawCircle(Brush.radialGradient(listOf(color.copy(alpha = alpha.coerceAtMost(1f)), color.copy(alpha = 0f)), c, r), r, c)
}

/** A green tick in a circle */
@Composable
private fun Tick(modifier: Modifier = Modifier) {
    Box(modifier.size(20.dp).background(safariGreen, CircleShape).border(2.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
    }
}

/** The star points of a shape to join, as shares of its box; a shape this build doesn't know goes evenly round a circle */
internal fun shapePoints(id: String, n: Int): List<Offset> = when (id) {
    "plough" -> listOf(Offset(0.10f, 0.55f), Offset(0.25f, 0.50f), Offset(0.38f, 0.55f), Offset(0.50f, 0.62f), Offset(0.55f, 0.82f), Offset(0.78f, 0.85f), Offset(0.80f, 0.62f))
    "belt" -> listOf(Offset(0.25f, 0.60f), Offset(0.50f, 0.50f), Offset(0.75f, 0.40f))
    "thurayya" -> listOf(Offset(0.35f, 0.40f), Offset(0.48f, 0.32f), Offset(0.60f, 0.42f), Offset(0.66f, 0.60f), Offset(0.52f, 0.55f), Offset(0.40f, 0.58f))
    else -> {
        val count = n.coerceAtLeast(2)
        List(count) { k ->
            val a = -PI.toFloat() / 2 + 2 * PI.toFloat() * k / count
            Offset(0.5f + 0.35f * cos(a), 0.5f + 0.35f * sin(a))
        }
    }
}

// ---- 1. tap-light: each tap on the dark sky lights a star, until count are lit; then they all twinkle together ----
private class LitStar(val at: Offset, val born: Float) {
    val pop = Animatable(0f)
}

@Composable
private fun TapLight(x: SkyInteraction, alifbaFont: FontFamily, isTablet: Boolean, done: () -> Unit) {
    val count = x.count.coerceAtLeast(1)
    val scope = rememberCoroutineScope()
    val clock = rememberClock()
    val stars = remember { mutableStateListOf<LitStar>() }
    val flash = remember { Animatable(0f) }
    BoxWithConstraints(
        Modifier.fillMaxSize().pointerInput(Unit) {
            detectSkyTaps { p ->
                if (stars.size >= count) return@detectSkyTaps
                val s = LitStar(p, clock.floatValue)
                stars += s
                JourneySounds.play(JourneyEffect.Click)
                scope.launch { s.pop.animateTo(1.3f, tween(180)); s.pop.animateTo(1f, tween(120)) }
                // Every star lit: they all twinkle together, brighter
                if (stars.size == count) scope.launch { flash.animateTo(1f, tween(600)); done() }
            }
        }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val u = size.height
            val t = clock.floatValue
            val f = sin(PI.toFloat() * flash.value)
            stars.forEachIndexed { i, s ->
                val twinkle = 0.5f + 0.5f * sin(2 * PI.toFloat() * (t - s.born) / 1.6f + i * 1.3f)
                val k = s.pop.value * (1f + 0.5f * f)
                drawSparkle(s.at, 0.0175f * u * k, Color.White, (0.65f + 0.35f * twinkle) * (1f - f) + f)
            }
        }
        // How many are lit, under the dialog
        Text(
            "${stars.size} / $count", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White, maxLines = 1,
            modifier = Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.safeDrawing).padding(top = if (isTablet) 150.dp else 124.dp)
                .shadow(3.dp, CircleShape).background(safariGold, CircleShape).padding(horizontal = 14.dp, vertical = 5.dp)
        )
    }
}

// ---- 2. reveal-moon: tap the moon; the sun slides in, its light reaches the moon, and the moon's light the Earth ----
@Composable
private fun RevealMoon(art: (String) -> String, done: () -> Unit) {
    val scope = rememberCoroutineScope()
    var tapped by remember { mutableStateOf(false) }
    val sun = remember { Animatable(0f) }
    val beam = remember { Animatable(0f) }
    val shine = remember { Animatable(0f) }
    val earth = remember { Animatable(0f) }
    val beam2 = remember { Animatable(0f) }
    fun start() {
        if (tapped) return
        tapped = true
        JourneySounds.play(JourneyEffect.Click)
        // Sun 0–0.7 s, its beam 0.7–1.5 s, then the moon's glow with the Earth rising 1.5–2.1 s, the moon's beam 2.1–2.9 s, success at 3.9 s
        scope.launch {
            sun.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
            beam.animateTo(1f, tween(800))
            launch { shine.animateTo(1f, tween(400)) }
            earth.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
            beam2.animateTo(1f, tween(800))
            delay(1000)
            done()
        }
    }
    BoxWithConstraints(
        Modifier.fillMaxSize().pointerInput(Unit) {
            detectSkyTaps { p ->
                val moon = Offset(0.62f * size.width, 0.36f * size.height)
                if ((p - moon).getDistance() <= 0.15f * size.height) start()
            }
        }
    ) {
        val W = maxWidth
        val u = maxHeight
        val moonX = W * 0.62f
        val moonY = u * 0.36f
        // The sun slides in from off the left; the Earth rises from below
        val sunX = -(u * 0.2f) + (W * 0.12f + u * 0.2f) * sun.value
        val sunY = u * 0.42f
        val earthX = W * 0.84f
        val earthY = u * 0.82f + u * 0.3f * (1f - earth.value)
        Canvas(Modifier.fillMaxSize()) {
            val up = size.height
            val sc = Offset(sunX.toPx(), sunY.toPx())
            val mc = Offset(moonX.toPx(), moonY.toPx())
            val ec = Offset(earthX.toPx(), 0.82f * up)
            if (sun.value > 0f) drawHalo(sc, 0.26f * up, warmGlow, 0.7f)
            if (beam.value > 0f) drawLine(beamYellow.copy(alpha = 0.45f), sc, sc + (mc - sc) * beam.value, strokeWidth = 0.06f * up, cap = StrokeCap.Round)
            if (shine.value > 0f) drawHalo(mc, 0.2f * up, Color.White, 0.8f * shine.value)
            if (beam2.value > 0f) drawLine(beamYellow.copy(alpha = 0.3f), mc, mc + (ec - mc) * beam2.value, strokeWidth = 0.04f * up, cap = StrokeCap.Round)
        }
        if (sun.value > 0f) Pic(art("sun"), sunX, sunY, u * 0.26f, u * 0.26f)
        Pic(art("moon"), moonX, moonY, u * 0.22f, u * 0.22f)
        if (earth.value > 0f) Pic(art("earth"), earthX, earthY, u * 0.18f, u * 0.18f)
        if (!tapped) {
            PulseRing(moonX, moonY, u * 0.28f)
            TapHand(Modifier.offset(moonX + u * 0.06f, moonY + u * 0.04f))
        }
    }
}

// ---- 3. tap-glow: tap each traveller on the horizon; it glows and a dotted line links it up to its guiding star ----
@Composable
private fun TapGlow(x: SkyInteraction, art: (String) -> String, done: () -> Unit) {
    val n = x.targets.size
    if (n == 0) { LaunchedEffect(Unit) { done() }; return }
    val scope = rememberCoroutineScope()
    val tapped = remember { mutableStateListOf<Int>() }
    val glows = remember { List(n) { Animatable(0f) } }
    val lines = remember { List(n) { Animatable(0f) } }
    val lit = remember { List(n) { Animatable(0f) } }
    val pops = remember { List(n) { Animatable(1f) } }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val W = maxWidth
        val u = maxHeight
        Canvas(Modifier.fillMaxSize()) {
            val up = size.height
            val step = 0.03f * up
            for (i in 0 until n) {
                val cx = size.width * (i + 1f) / (n + 1)
                drawHalo(Offset(cx, 0.8f * up), 0.16f * up, warmGlow, 0.8f * glows[i].value)
                // Gold dots every 0.03u, from the top of the traveller (0.7u) up to its star (0.24u)
                val from = 0.7f * up
                val shown = (from - 0.24f * up) * lines[i].value
                if (lines[i].value > 0f) {
                    var d = 0f
                    while (d <= shown) { drawCircle(safariGold, 0.007f * up, Offset(cx, from - d)); d += step }
                }
            }
        }
        x.targets.forEachIndexed { i, target ->
            val cx = W * ((i + 1f) / (n + 1))
            Pic(art("star_bright"), cx, u * 0.2f, u * 0.06f, u * 0.06f, Modifier.graphicsLayer { alpha = 0.35f + 0.65f * lit[i].value; scaleX = pops[i].value; scaleY = pops[i].value })
            Pic(art(target), cx, u * 0.8f, u * 0.2f, u * 0.2f)
            if (i !in tapped) {
                PulseRing(cx, u * 0.8f, u * 0.24f)
                Box(
                    Modifier.offset(cx - u * 0.1f, u * 0.7f).size(u * 0.2f)
                        .pointerInput(Unit) {
                            detectSkyTaps {
                                if (i in tapped) return@detectSkyTaps
                                tapped += i
                                JourneySounds.play(JourneyEffect.Click)
                                scope.launch {
                                    launch { glows[i].animateTo(1f, tween(300)) }
                                    lines[i].animateTo(1f, tween(600, easing = LinearEasing))
                                    // The guiding star brightens with a pop
                                    launch { lit[i].animateTo(1f, tween(250)) }
                                    pops[i].animateTo(1.4f, tween(150))
                                    pops[i].animateTo(1f, tween(250))
                                }
                                // Every one linked: success 1.2 s after the last tap
                                if (tapped.size == n) scope.launch { delay(1200); done() }
                            }
                        }
                )
            }
        }
    }
}

// ---- 4. time-spin: turn the clock and the stars wheel round the Pole Star, which stays still; tap it ----
private class SpinStar(val r: Float, val a0: Float, val dot: Float)

/** The 24 stars round the Pole Star, from the shared generator (seed 4), each drawn: distance (a share of u), angle, radius in dp */
private val SPIN_STARS = SkyRandom(4).let { rnd ->
    List(24) { SpinStar(0.07f + 0.29f * rnd.next(), 2 * PI.toFloat() * rnd.next(), 2f + 2f * rnd.next()) }
}

@Composable
private fun TimeSpin(art: (String) -> String, done: () -> Unit) {
    val scope = rememberCoroutineScope()
    /** The hand's turn, in radians (clockwise), and how far it has turned in all, either way */
    var turn by remember { mutableFloatStateOf(0f) }
    var travel by remember { mutableFloatStateOf(0f) }
    var touched by remember { mutableStateOf(false) }
    var wrong by remember { mutableIntStateOf(0) }
    var solved by remember { mutableStateOf(false) }
    val shine = remember { Animatable(0f) }
    val shakes = remember { List(SPIN_STARS.size) { Animatable(0f) } }
    val beat by rememberInfiniteTransition(label = "skySpin").animateFloat(0f, 1f, infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "skySpinT")
    BoxWithConstraints(
        Modifier.fillMaxSize().pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val up = size.height.toFloat()
                val dial = Offset(0.86f * size.width, 0.72f * up)
                if ((down.position - dial).getDistance() <= 0.15f * up) {
                    // Round the dial: the hand follows the finger's angle about the dial's middle
                    touched = true
                    var prev = atan2(down.position.y - dial.y, down.position.x - dial.x)
                    drag(down.id) { change ->
                        change.consume()
                        val p = change.position
                        val a = atan2(p.y - dial.y, p.x - dial.x)
                        var d = a - prev
                        if (d > PI.toFloat()) d -= 2 * PI.toFloat()
                        if (d < -PI.toFloat()) d += 2 * PI.toFloat()
                        prev = a
                        if (!solved) { turn += d; travel += abs(d) }
                    }
                    return@awaitEachGesture
                }
                if (!awaitSkyTap(down)) return@awaitEachGesture
                // Taps count once the hand has turned a quarter turn in all
                if (solved || travel < PI.toFloat() / 2) return@awaitEachGesture
                val p = down.position
                val o = Offset(0.42f * size.width, 0.45f * up)
                if ((p - o).getDistance() <= 0.06f * up) {
                    solved = true
                    JourneySounds.play(JourneyEffect.Twinkle)
                    scope.launch { shine.animateTo(1f, tween(500)) }
                    done()
                    return@awaitEachGesture
                }
                val rot = -0.5f * turn
                var best = -1
                var bestD = 0.05f * up
                SPIN_STARS.forEachIndexed { i, s ->
                    val d = (p - (o + Offset(cos(s.a0 + rot), sin(s.a0 + rot)) * (s.r * up))).getDistance()
                    if (d <= bestD) { bestD = d; best = i }
                }
                if (best < 0) return@awaitEachGesture
                JourneySounds.play(JourneyEffect.Thud)
                wrong += 1
                val shake = shakes[best]
                scope.launch { for (v in listOf(-1f, 1f, -0.7f, 0.5f, 0f)) shake.animateTo(v, tween(60)) }
            }
        }
    ) {
        val W = maxWidth
        val u = maxHeight
        val ox = W * 0.42f
        val oy = u * 0.45f
        val dx = W * 0.86f
        val dy = u * 0.72f
        Canvas(Modifier.fillMaxSize()) {
            val up = size.height
            val o = Offset(0.42f * size.width, 0.45f * up)
            // The round sky: a navy disc behind the stars
            drawCircle(skyNavy.copy(alpha = 0.45f), 0.40f * up, o)
            val rot = -0.5f * turn
            val sweep = (rot * 180f / PI.toFloat()).coerceIn(-360f, 360f)
            SPIN_STARS.forEachIndexed { i, s ->
                val r = s.r * up
                // Its trail: the arc from where it started to where it is now
                if (abs(sweep) > 0.5f) drawArc(
                    Color.White.copy(alpha = 0.25f), startAngle = s.a0 * 180f / PI.toFloat(), sweepAngle = sweep, useCenter = false,
                    topLeft = o - Offset(r, r), size = Size(2 * r, 2 * r), style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round)
                )
                val c = o + Offset(cos(s.a0 + rot), sin(s.a0 + rot)) * r + Offset(shakes[i].value * 0.012f * up, 0f)
                drawCircle(Color.White, s.dot.dp.toPx(), c)
            }
            // After two wrong taps, the Pole Star pulses softly
            if (wrong >= 2 && !solved) drawHalo(o, 0.06f * up, Color.White, 0.5f * beat)
            // Found: it shines with rays
            if (shine.value > 0f) for (k in 0 until 8) {
                val a = k * PI.toFloat() / 4
                val dir = Offset(cos(a), sin(a))
                drawLine(Color.White.copy(alpha = 0.9f * shine.value), o + dir * (0.035f * up), o + dir * ((0.035f + 0.05f * shine.value) * up), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            }
        }
        Pic(art("star_bright"), ox, oy, u * 0.05f, u * 0.05f, Modifier.graphicsLayer {
            val k = (1f + 0.4f * shine.value) * (if (wrong >= 2 && !solved) 1f + 0.2f * beat else 1f)
            scaleX = k
            scaleY = k
        })
        // The clock: drag round it to make the night pass; its hand starts pointing up
        Pic(art("clock_dial"), dx, dy, u * 0.22f, u * 0.22f)
        Canvas(Modifier.fillMaxSize()) {
            val up = size.height
            val d = Offset(0.86f * size.width, 0.72f * up)
            val a = -PI.toFloat() / 2 + turn
            drawLine(ink, d, d + Offset(cos(a), sin(a)) * (0.075f * up), strokeWidth = 0.012f * up, cap = StrokeCap.Round)
            drawCircle(ink, 0.012f * up, d)
        }
        if (!touched) TapHand(Modifier.offset(dx + u * 0.04f, dy + u * 0.02f))
    }
}

// ---- 5. connect: drag from numbered star to numbered star; each shape's label appears once it's joined ----
@Composable
private fun Connect(x: SkyInteraction, alifbaFont: FontFamily, done: () -> Unit) {
    val shapes = x.shapes
    if (shapes.isEmpty()) { LaunchedEffect(Unit) { done() }; return }
    val scope = rememberCoroutineScope()
    var si by remember { mutableIntStateOf(0) }
    /** How many lines of this shape are drawn */
    var joined by remember { mutableIntStateOf(0) }
    var labelShown by remember { mutableStateOf(false) }
    val fade = remember { Animatable(0f) }
    /** The line being dragged: its end (pixels); a wrong one shrinks back from where it was let go */
    var finger by remember { mutableStateOf<Offset?>(null) }
    var retractFrom by remember { mutableStateOf<Offset?>(null) }
    val retract = remember { Animatable(0f) }
    val beat by rememberInfiniteTransition(label = "skyJoin").animateFloat(0f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "skyJoinT")
    LaunchedEffect(si) { fade.snapTo(0f); fade.animateTo(1f, tween(400)) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wpx = constraints.maxWidth.toFloat()
        val hpx = constraints.maxHeight.toFloat()
        val shape = shapes[si]
        val pts = remember(si) { shapePoints(shape.id, shape.points) }
        val side = 0.7f * hpx
        val left = 0.5f * wpx - side / 2
        val top = 0.48f * hpx - side / 2
        fun at(k: Int) = Offset(left + pts[k].x * side, top + pts[k].y * side)
        Box(
            Modifier.fillMaxSize().graphicsLayer { alpha = fade.value }.pointerInput(si, wpx, hpx) {
                val reach = 0.06f * hpx
                awaitEachGesture {
                    val down = awaitFirstDown()
                    if (labelShown || joined >= pts.size - 1 || (down.position - at(joined)).getDistance() > reach) return@awaitEachGesture
                    down.consume()
                    retractFrom = null
                    finger = down.position
                    drag(down.id) { c -> finger = c.position; c.consume() }
                    val end = finger ?: return@awaitEachGesture
                    finger = null
                    if ((end - at(joined + 1)).getDistance() <= reach) {
                        joined += 1
                        JourneySounds.play(JourneyEffect.Click)
                        if (joined == pts.size - 1) {
                            // The shape is whole: its label, then 1.2 s later the next shape (or, after the last, success)
                            labelShown = true
                            JourneySounds.play(JourneyEffect.Twinkle)
                            scope.launch {
                                delay(1200)
                                if (si + 1 < shapes.size) { si += 1; joined = 0; labelShown = false } else done()
                            }
                        }
                    } else {
                        retractFrom = end
                        scope.launch { retract.snapTo(1f); retract.animateTo(0f, tween(200)); retractFrom = null }
                    }
                }
            }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val lineW = 4.dp.toPx()
                fun goldLine(a: Offset, b: Offset) {
                    drawLine(safariGold.copy(alpha = 0.3f), a, b, strokeWidth = lineW * 3, cap = StrokeCap.Round)
                    drawLine(safariGold, a, b, strokeWidth = lineW, cap = StrokeCap.Round)
                }
                for (k in 0 until joined) goldLine(at(k), at(k + 1))
                finger?.let { goldLine(at(joined), it) }
                retractFrom?.let { f -> val s = at(joined); goldLine(s, s + (f - s) * retract.value) }
                // The stars; the next one to start from pulses
                for (k in pts.indices) {
                    val next = !labelShown && k == joined
                    drawSparkle(at(k), 0.0175f * size.height * (if (next) 1f + 0.4f * beat else 1f), Color.White, 1f)
                }
            }
            for (k in pts.indices) Text(
                "${k + 1}", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White,
                modifier = Modifier.anchorAt(at(k).x + 0.03f * hpx, at(k).y - 0.03f * hpx)
            )
            if (labelShown) Text(
                shape.label, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White, maxLines = 1,
                modifier = Modifier.anchorAt(0.5f * wpx, top + side + 0.04f * hpx, 0.5f, 0f)
                    .shadow(4.dp, CircleShape).background(safariGold, CircleShape).padding(horizontal = 14.dp, vertical = 5.dp)
            )
            // One dot for each shape, at 0.95u
            Row(Modifier.anchorAt(0.5f * wpx, 0.95f * hpx), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                shapes.indices.forEach { j ->
                    val got = j < si || (j == si && labelShown)
                    Box(Modifier.size(10.dp).background(if (got) safariGold else Color.White.copy(alpha = 0.4f), CircleShape))
                }
            }
        }
    }
}

// ---- 6. tap-label: tap each bright star; its English name, its Arabic name and its meaning pop up above it ----
@Composable
private fun TapLabel(wonder: SkyWonder, art: (String) -> String, alifbaFont: FontFamily, play: (String?) -> Unit, done: () -> Unit) {
    val stars = wonder.interaction.stars
    if (stars.isEmpty()) { LaunchedEffect(Unit) { done() }; return }
    val n = stars.size
    val scope = rememberCoroutineScope()
    val tapped = remember { mutableStateListOf<Int>() }
    val pops = remember { List(n) { Animatable(0f) } }
    val beat by rememberInfiniteTransition(label = "skyLabel").animateFloat(0f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "skyLabelT")
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val W = maxWidth
        val u = maxHeight
        val wpx = constraints.maxWidth.toFloat()
        val hpx = constraints.maxHeight.toFloat()
        stars.forEachIndexed { i, s ->
            val fx = (i + 1f) / (n + 1)
            val fy = if (i % 2 == 0) 0.32f else 0.5f
            val on = i in tapped
            Pic(art("star_bright"), W * fx, u * fy, u * 0.07f, u * 0.07f, Modifier.graphicsLayer {
                val k = if (on) 1f else 1f + 0.2f * beat
                scaleX = k
                scaleY = k
            })
            Box(
                Modifier.offset(W * fx - u * 0.07f, u * fy - u * 0.07f).size(u * 0.14f).pointerInput(Unit) {
                    detectSkyTaps {
                        JourneySounds.play(JourneyEffect.Click)
                        play(wonder.clip("star_$i"))
                        if (i in tapped) return@detectSkyTaps
                        tapped += i
                        scope.launch { pops[i].animateTo(1f, tween(350, easing = popEasing)) }
                        if (tapped.size == n) scope.launch { delay(1500); done() }
                    }
                }
            )
            // Its label, its top 0.05u under the star (above it, it can slide under the prompt on a phone); labels stay
            if (on) Column(
                Modifier.anchorAt(fx * wpx, fy * hpx + 0.05f * hpx, 0.5f, 0f)
                    .graphicsLayer { scaleX = pops[i].value; scaleY = pops[i].value; transformOrigin = TransformOrigin(0.5f, 0f) }
                    .shadow(6.dp, RoundedCornerShape(14.dp)).background(Color.White, RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(s.name, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = activityInk, textAlign = TextAlign.Center)
                Text(s.arabic, fontSize = 22.sp, color = activityInk, textAlign = TextAlign.Center, style = TextStyle(textDirection = TextDirection.Rtl))
                Text(s.meaning, fontFamily = alifbaFont, fontSize = 14.sp, color = activityInk.copy(alpha = 0.7f), textAlign = TextAlign.Center)
            }
        }
    }
}

// ---- 7. telescope: drag the lens over the bright dots; a planet held under it a moment is seen close up and named ----
@Composable
private fun Telescope(x: SkyInteraction, art: (String) -> String, alifbaFont: FontFamily, done: () -> Unit) {
    val planets = x.planets
    val n = planets.size
    if (n == 0) { LaunchedEffect(Unit) { done() }; return }
    /** The lens's middle, in pixels, once the screen is measured */
    var lens by remember { mutableStateOf<Offset?>(null) }
    var area by remember { mutableStateOf(Size.Zero) }
    var touched by remember { mutableStateOf(false) }
    val seen = remember { mutableStateListOf<Int>() }
    val held = remember { FloatArray(n) }
    fun dot(i: Int, s: Size) = Offset(s.width * (i + 1f) / (n + 1), s.height * (if (i % 2 == 0) 0.30f else 0.52f))
    // A planet held within 0.12u of the lens's middle for 0.6 s is seen; all seen is success
    LaunchedEffect(Unit) {
        var last = withFrameNanos { it }
        while (seen.size < n) {
            val now = withFrameNanos { it }
            val dt = (now - last) / 1_000_000_000f
            last = now
            val l = lens ?: continue
            for (i in 0 until n) {
                if (i in seen) continue
                if ((dot(i, area) - l).getDistance() <= 0.12f * area.height) {
                    held[i] += dt
                    if (held[i] >= 0.6f) { seen += i; JourneySounds.play(JourneyEffect.Click) }
                } else held[i] = 0f
            }
        }
        done()
    }
    BoxWithConstraints(
        Modifier.fillMaxSize().pointerInput(Unit) {
            // A drag anywhere moves the lens: on the lens it keeps its hold, elsewhere the lens jumps under the finger;
            // it stays on the screen
            awaitEachGesture {
                val down = awaitFirstDown()
                val l = lens ?: return@awaitEachGesture
                val r = 0.16f * size.height
                if ((down.position - l).getDistance() > r) {
                    lens = Offset(down.position.x.coerceIn(r, size.width - r), down.position.y.coerceIn(r, size.height - r))
                }
                down.consume()
                touched = true
                drag(down.id) { change ->
                    // Read the movement before consuming it: a consumed change reports no movement
                    val d = change.positionChange()
                    change.consume()
                    val from = lens ?: return@drag
                    lens = Offset((from.x + d.x).coerceIn(r, size.width - r), (from.y + d.y).coerceIn(r, size.height - r))
                }
            }
        }
    ) {
        val wpx = constraints.maxWidth.toFloat()
        val hpx = constraints.maxHeight.toFloat()
        val screen = Size(wpx, hpx)
        LaunchedEffect(wpx, hpx) {
            area = screen
            if (lens == null) lens = Offset(0.18f * wpx, 0.78f * hpx)
        }
        val l = lens ?: Offset(0.18f * wpx, 0.78f * hpx)
        val density = LocalDensity.current
        // The bright dots: Mars a little red
        Canvas(Modifier.fillMaxSize()) {
            planets.forEachIndexed { i, p ->
                val c = dot(i, size)
                val col = if (p == "mars") marsRed else Color.White
                drawHalo(c, 0.02f * size.height, col, 0.6f)
                drawCircle(col, 0.0075f * size.height, c)
            }
        }
        with(density) {
            // Close up, inside the lens's glass (a 0.13u circle)
            val glass = 0.13f * hpx
            Box(Modifier.offset((l.x - glass).toDp(), (l.y - glass).toDp()).size((2 * glass).toDp()).clip(CircleShape)) {
                planets.forEachIndexed { i, p ->
                    val c = dot(i, screen)
                    if ((c - l).getDistance() <= 0.12f * hpx) AsyncImage(
                        art("planet_$p"), contentDescription = null, contentScale = ContentScale.Fit,
                        modifier = Modifier.offset((c.x - (l.x - glass) - 0.08f * hpx).toDp(), (c.y - (l.y - glass) - 0.08f * hpx).toDp()).size((0.16f * hpx).toDp())
                    )
                }
            }
            AsyncImage(
                art("telescope_lens"), contentDescription = null, contentScale = ContentScale.Fit,
                modifier = Modifier.offset((l.x - 0.16f * hpx).toDp(), (l.y - 0.16f * hpx).toDp()).size((0.32f * hpx).toDp())
            )
            if (!touched) TapHand(Modifier.offset((l.x + 0.06f * hpx).toDp(), (l.y + 0.04f * hpx).toDp()))
        }
        // Each planet seen: its name and a tick under its dot
        seen.forEach { i ->
            val c = dot(i, screen)
            Row(
                Modifier.anchorAt(c.x, c.y + 0.03f * hpx, 0.5f, 0f).shadow(3.dp, CircleShape).background(Color.White, CircleShape).padding(start = 12.dp, end = 4.dp, top = 3.dp, bottom = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(planets[i].replaceFirstChar { it.uppercase() }, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ink)
                Spacer(Modifier.width(6.dp))
                Tick()
            }
        }
    }
}

// ---- 8. catch: a shooting star streaks across; tap it while it moves (another comes if it's missed) ----
/** Where each shooting star starts and ends (shares of the screen's width and height), in turn */
private val CATCH_PATHS = listOf(
    Offset(0.15f, 0.12f) to Offset(0.75f, 0.55f),
    Offset(0.85f, 0.10f) to Offset(0.30f, 0.50f),
    Offset(0.20f, 0.30f) to Offset(0.80f, 0.20f)
)

@Composable
private fun Catch(art: (String) -> String, done: () -> Unit) {
    val scope = rememberCoroutineScope()
    var path by remember { mutableIntStateOf(0) }
    val p = remember { Animatable(0f) }
    var moving by remember { mutableStateOf(false) }
    var shown by remember { mutableStateOf(false) }
    var caught by remember { mutableStateOf(false) }
    val burst = remember { Animatable(0f) }
    fun ends(s: Size): Pair<Offset, Offset> {
        val (a, b) = CATCH_PATHS[path]
        return Offset(a.x * s.width, a.y * s.height) to Offset(b.x * s.width, b.y * s.height)
    }
    // After 1.2 s, a shooting star slow enough for small fingers (3.5 s across, a second slower after each miss, up
    // to 5.5 s), and another 1.5 s after one gets away; caught, it stops. iOS: the same
    LaunchedEffect(caught) {
        if (caught) return@LaunchedEffect
        delay(1200)
        var k = 0
        while (true) {
            path = k % CATCH_PATHS.size
            p.snapTo(0f)
            shown = true
            moving = true
            p.animateTo(1f, tween(minOf(3500 + 1000 * k, 5500), easing = LinearEasing))
            moving = false
            shown = false
            delay(1500)
            k += 1
        }
    }
    BoxWithConstraints(
        Modifier.fillMaxSize().pointerInput(Unit) {
            // Caught the moment a finger lands (not when it lifts, by then the star has moved on): within 0.18u of its
            // head, or anywhere along its tail
            awaitEachGesture {
                val down = awaitFirstDown()
                if (!moving || caught) return@awaitEachGesture
                val t = down.position
                val s = Size(size.width.toFloat(), size.height.toFloat())
                val (from, to) = ends(s)
                val d = to - from
                val dir = d / d.getDistance()
                val head = from + d * p.value
                val tail = head - dir * (0.2f * s.height)
                val along = ((t - tail).x * dir.x + (t - tail).y * dir.y).coerceIn(0f, 0.2f * s.height)
                val onTail = (t - (tail + dir * along)).getDistance() <= 0.1f * s.height
                if ((t - head).getDistance() <= 0.18f * s.height || onTail) {
                    down.consume()
                    caught = true
                    moving = false
                    JourneySounds.play(JourneyEffect.Twinkle)
                    scope.launch { p.stop(); burst.animateTo(1f, tween(600)) }
                    done()
                }
            }
        }
    ) {
        val wpx = constraints.maxWidth.toFloat()
        val hpx = constraints.maxHeight.toFloat()
        val density = LocalDensity.current
        val len = 0.2f * hpx
        val thick = 0.08f * hpx
        if (shown || caught) with(density) {
            AsyncImage(
                art("shooting_star"), contentDescription = null, contentScale = ContentScale.Fit,
                modifier = Modifier.size(len.toDp(), thick.toDp()).graphicsLayer {
                    // Its head (the picture's right end) leads along the path; it fades over the last 20% of its run
                    val (from, to) = ends(Size(wpx, hpx))
                    val d = to - from
                    val dir = d / d.getDistance()
                    val head = from + d * p.value
                    val centre = head - dir * (len / 2)
                    translationX = centre.x - len / 2
                    translationY = centre.y - thick / 2
                    rotationZ = atan2(dir.y, dir.x) * 180f / PI.toFloat()
                    alpha = if (caught || p.value < 0.8f) 1f else ((1f - p.value) / 0.2f).coerceIn(0f, 1f)
                }
            )
        }
        // Caught: sparkles burst from its head
        if (caught && burst.value < 1f) Canvas(Modifier.fillMaxSize()) {
            val (from, to) = ends(size)
            val head = from + (to - from) * p.value
            val b = burst.value
            for (k in 0 until 8) {
                val a = k * PI.toFloat() / 4
                drawSparkle(head + Offset(cos(a), sin(a)) * (0.12f * size.height * b), 0.015f * size.height, Color.White, 1f - b)
            }
        }
    }
}

// ---- 9. lights-off: tap the town's lights; they go out, the sky darkens, and the Milky Way appears ----
@Composable
private fun LightsOff(art: (String) -> String, done: () -> Unit) {
    val scope = rememberCoroutineScope()
    var tapped by remember { mutableStateOf(false) }
    val off = remember { Animatable(0f) }
    val deepen = remember { Animatable(0f) }
    val milky = remember { Animatable(0f) }
    BoxWithConstraints(
        Modifier.fillMaxSize().pointerInput(Unit) {
            detectSkyTaps { p ->
                if (tapped) return@detectSkyTaps
                // The town's box (0.6W by 0.2W, standing on 0.95u) and 0.05u round it
                val w = size.width.toFloat()
                val u = size.height.toFloat()
                val m = 0.05f * u
                val bottom = 0.95f * u
                if (p.x < 0.2f * w - m || p.x > 0.8f * w + m || p.y < bottom - 0.2f * w - m || p.y > bottom + m) return@detectSkyTaps
                tapped = true
                JourneySounds.play(JourneyEffect.Click)
                // The crossfade and the deeper veil 0–0.6 s, the Milky Way 0.6–2.6 s, success at 3.0 s
                scope.launch {
                    coroutineScope {
                        launch { off.animateTo(1f, tween(600)) }
                        deepen.animateTo(1f, tween(600))
                    }
                    milky.animateTo(1f, tween(2000))
                    delay(400)
                    done()
                }
            }
        }
    ) {
        val W = maxWidth
        val u = maxHeight
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = deepen.value }.background(skyNavy.copy(alpha = EXTRA_VEIL)))
        if (milky.value > 0f) AsyncImage(
            art("milky_way"), contentDescription = null, contentScale = ContentScale.FillBounds,
            modifier = Modifier.offset(W * 0.5f - W * 0.6f, u * 0.35f - u * 0.25f).size(W * 1.2f, u * 0.5f).graphicsLayer { rotationZ = -20f; alpha = milky.value }
        )
        // The town, 0.6 of the width across (its picture is three times wider than tall), standing on 0.95u
        val tw = W * 0.6f
        val th = tw / 3
        val tx = W * 0.5f
        val ty = u * 0.95f - th / 2
        Pic(art("town_lights_on"), tx, ty, tw, th, Modifier.graphicsLayer { alpha = 1f - off.value })
        if (off.value > 0f) Pic(art("town_lights_off"), tx, ty, tw, th, Modifier.graphicsLayer { alpha = off.value })
        if (!tapped) {
            PulseRing(tx, ty, th)
            TapHand(Modifier.offset(tx + tw * 0.12f, ty - th * 0.1f))
        }
    }
}
