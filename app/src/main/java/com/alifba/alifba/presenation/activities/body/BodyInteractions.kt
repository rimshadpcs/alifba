package com.alifba.alifba.presenation.activities.body

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeMute
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.books.TapHand
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.alifba.alifba.presenation.activities.safari.safariGold
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

// My amazing body's nine interactions. Each is drawn either in the x-ray bubble (a round window over the explorer's
// clothes, the only place organs are shown), in place over the veiled room, or full screen over the veil; under the top
// bar and the dialog. Places are pixels worked out from the room's fit (BodyGeom); sizes are shares of the room's
// height rh. Pictures come from the body's art (art/{name}.webp). Each shows its success, then calls [onDone] (the
// screen waits a moment more before the veil lifts). iOS: BodyInteractions.swift.

/** The x-ray bubble's glass, and the x-ray glass's */
private val xrayBlue = Color(0xFF1E3358).copy(alpha = 0.85f)
private val printInk = Color(0xFF7A2E3B)
private val warmGlow = Color(0xFFFFD27A)
/** Eases out with a small overshoot: the pops */
internal val bodyPop = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)
internal val bodyEaseOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)
private val easeOut = bodyEaseOut

/** The x-ray bubble, across, as a share of rh */
private const val BUBBLE = 0.62f

/**
 * The room on a screen [w] by [h] pixels: the room picture fitted 16:9 and centred (rx, ry, rw, rh), and the
 * explorer's box (0.39 rh by 0.78 rh, its bottom at 0.95 rh, in the room's middle).
 */
internal class BodyGeom(val w: Float, val h: Float) {
    val rh = min(w / 16f, h / 9f) * 9f
    val rw = rh * 16f / 9f
    val rx = (w - rw) / 2
    val ry = (h - rh) / 2
    val boxW = 0.39f * rh
    val boxH = 0.78f * rh
    val boxLeft = rx + 0.5f * rw - boxW / 2
    val boxTop = ry + 0.95f * rh - boxH
    /** A point of the explorer's box, by shares of it */
    fun inBox(x: Float, y: Float) = Offset(boxLeft + x * boxW, boxTop + y * boxH)
    /** A part's marker, by its spot */
    fun spot(name: String) = BODY_SPOTS[name]?.let { inBox(it.x, it.y) } ?: inBox(0.5f, 0.5f)
    /** A point of the room, by shares of its picture */
    fun room(x: Float, y: Float) = Offset(rx + x * rw, ry + y * rh)
}

/** The night falling (the sleep part): how dark the room is (0 to 1), and the bed sliding up with the explorer tucked in */
internal class BodyNight {
    var p by mutableFloatStateOf(0f)
    val bed = Animatable(0f)
}

/**
 * The interaction for [part]. [promptDone] completes when its prompt has been said; [play] says one of the body's clips,
 * and [sfx] plays a sound effect (bird, bell or drum) from the left (true) or the right. [progress] is told how far
 * along the game is (0 to 1; the screen keeps the highest), and 1 when it succeeds.
 */
@Composable
internal fun BodyPlay(
    part: BodyPart, body: Body, g: BodyGeom, night: BodyNight, promptDone: CompletableDeferred<Unit>,
    alifbaFont: FontFamily, isTablet: Boolean, play: (String?) -> Unit, sfx: (String, Boolean) -> Unit,
    progress: (Float) -> Unit, onDone: () -> Unit
) {
    var finished by remember { mutableStateOf(false) }
    val currentOnDone by rememberUpdatedState(onDone)
    val currentProgress by rememberUpdatedState(progress)
    val report: (Float) -> Unit = { currentProgress(it.coerceIn(0f, 1f)) }
    val done = { if (!finished) { finished = true; currentProgress(1f); currentOnDone() } }
    val x = part.interaction
    Box(Modifier.fillMaxSize()) {
        when (x.type) {
            "rhythm" -> Rhythm(x, body, g, alifbaFont, report, done)
            "breathe" -> Breathe(x, body, g, alifbaFont, report, done)
            "fingerprint" -> Fingerprint(part, body, g, alifbaFont, play, report, done)
            "colours" -> Colours(part, body, g, alifbaFont, isTablet, play, report, done)
            "where-sound" -> WhereSound(x, body, g, promptDone, sfx, report, done)
            "memory" -> Memory(x, body, g, alifbaFont, report, done)
            "xray" -> Xray(body, g, report, done)
            "plate" -> Plate(part, body, g, alifbaFont, play, report, done)
            "night" -> Night(body, g, night, report, done)
            // An interaction this build doesn't know: nothing to do, so the part is found
            else -> LaunchedEffect(Unit) { done() }
        }
    }
}

// ---- shared pieces ----

/** The seeded generator both apps share: next = (s × 1103515245 + 12345) mod 2^31, as a share of 2^31 */
internal class BodyRandom(seed: Long) {
    private var s = Math.floorMod(seed, 2147483648L)
    fun next(): Float {
        s = (s * 1103515245L + 12345L) % 2147483648L
        return (s / 2147483648.0).toFloat()
    }
}

/** Lays its content out [w] by [h] pixels, centred on ([cx], [cy]) pixels of the parent */
internal fun Modifier.centred(cx: Float, cy: Float, w: Float, h: Float = w) = layout { measurable, constraints ->
    val p = measurable.measure(Constraints.fixed(w.roundToInt().coerceAtLeast(0), h.roundToInt().coerceAtLeast(0)))
    layout(constraints.maxWidth, constraints.maxHeight) { p.place((cx - w / 2).roundToInt(), (cy - h / 2).roundToInt()) }
}

/** Lays its content out at its own size with its point ([ax], [ay]) (shares of that size) at ([x], [y]) pixels of the parent */
internal fun Modifier.anchorAt(x: Float, y: Float, ax: Float = 0.5f, ay: Float = 0.5f) = layout { measurable, constraints ->
    val p = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
    layout(constraints.maxWidth, constraints.maxHeight) { p.place((x - p.width * ax).roundToInt(), (y - p.height * ay).roundToInt()) }
}

/** A tap: a touch that moves less than 12 dp before it lifts; [onTap] is given where it went down */
private suspend fun PointerInputScope.detectBodyTaps(onTap: (Offset) -> Unit) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        if (awaitBodyTap(down)) onTap(down.position)
    }
}

private suspend fun AwaitPointerEventScope.awaitBodyTap(down: PointerInputChange): Boolean {
    val limit = 12.dp.toPx()
    while (true) {
        val c = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: return false
        if ((c.position - down.position).getDistance() >= limit) return false
        if (!c.pressed) return true
    }
}

/** Seconds since it was first composed, every frame; read it only while drawing */
@Composable
internal fun rememberBodyClock(): FloatState {
    val t = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { t.floatValue = (it - start) / 1_000_000_000f }
    }
    return t
}

/** A 4-point sparkle [r] from its middle to each point, with a soft glow */
internal fun DrawScope.drawBodySparkle(c: Offset, r: Float, color: Color, alpha: Float) {
    if (r <= 0f || alpha <= 0f) return
    val i = r * 0.28f
    val star = Path().apply {
        moveTo(c.x, c.y - r); lineTo(c.x + i, c.y - i); lineTo(c.x + r, c.y); lineTo(c.x + i, c.y + i)
        lineTo(c.x, c.y + r); lineTo(c.x - i, c.y + i); lineTo(c.x - r, c.y); lineTo(c.x - i, c.y - i); close()
    }
    drawCircle(color.copy(alpha = 0.25f * alpha.coerceAtMost(1f)), r * 0.9f, c)
    drawPath(star, color.copy(alpha = alpha.coerceAtMost(1f)))
}

/** A soft glow round [c], [r] across */
private fun DrawScope.drawHalo(c: Offset, r: Float, color: Color, alpha: Float) {
    if (r <= 0f || alpha <= 0f) return
    drawCircle(Brush.radialGradient(listOf(color.copy(alpha = alpha.coerceAtMost(1f)), color.copy(alpha = 0f)), c, r), r, c)
}

/** A gold pill at the top, under the dialog: how far along */
@Composable
private fun TopPill(text: String, alifbaFont: FontFamily, isTablet: Boolean) {
    Box(Modifier.fillMaxSize()) {
        Text(
            text, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White, maxLines = 1,
            modifier = Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.safeDrawing).padding(top = if (isTablet) 150.dp else 124.dp)
                .shadow(3.dp, CircleShape).background(safariGold, CircleShape).padding(horizontal = 14.dp, vertical = 5.dp)
        )
    }
}

/** A white label in a pill */
@Composable
private fun Label(text: String, alifbaFont: FontFamily, modifier: Modifier, size: Int = 16) {
    Text(
        text, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = size.sp, color = activityInk, maxLines = 1, textAlign = TextAlign.Center,
        modifier = modifier.shadow(3.dp, CircleShape).background(Color.White, CircleShape).padding(horizontal = 14.dp, vertical = 5.dp)
    )
}

/** Where the x-ray bubble sits for a part at [spot]: centred on it, kept on the screen */
private fun bubbleCentre(g: BodyGeom, spot: Offset): Offset {
    val r = BUBBLE * g.rh / 2
    return Offset(spot.x.coerceIn(r, max(r, g.w - r)), spot.y.coerceIn(r, max(r, g.h - r)))
}

/** The x-ray bubble round [c]: the dark-blue glass, [content] clipped to it (laid out in the bubble's own box), and its ring */
@Composable
private fun XrayBubble(body: Body, g: BodyGeom, c: Offset, content: @Composable BoxScope.() -> Unit) {
    val d = BUBBLE * g.rh
    Box(Modifier.centred(c.x, c.y, d).clip(CircleShape).background(xrayBlue)) { content() }
    AsyncImage(body.art("xray_bubble"), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.centred(c.x, c.y, d))
}

// ---- 1. rhythm: a heart in the bubble beats "ba-dum"; each tap sends a ring of light out of it, gold when in time ----
private class Ring(val born: Float, val gold: Boolean)

/** The beat's length, and when its two pulses start, in seconds */
private const val BEAT = 0.8f
private const val DUM = 0.18f

/** The heart's size at [t]: each pulse grows it 1 → 1.15 over 120 ms and back over 120 ms */
private fun heartScale(t: Float): Float {
    val ph = t % BEAT
    fun pulse(s: Float): Float {
        val d = ph - s
        return when {
            d < 0f -> 0f
            d < 0.12f -> d / 0.12f
            d < 0.24f -> 1f - (d - 0.12f) / 0.12f
            else -> 0f
        }
    }
    return 1f + 0.15f * max(pulse(0f), pulse(DUM))
}

/** A tap at [t] is in time within 0.15 s of a pulse's start */
private fun onBeat(t: Float): Boolean {
    val ph = t % BEAT
    return minOf(abs(ph), abs(ph - DUM), abs(ph - BEAT)) <= 0.15f
}

@Composable
private fun Rhythm(x: BodyInteraction, body: Body, g: BodyGeom, alifbaFont: FontFamily, progress: (Float) -> Unit, done: () -> Unit) {
    val beats = x.beats.coerceAtLeast(1)
    val clock = rememberBodyClock()
    var taps by remember { mutableIntStateOf(0) }
    val rings = remember { mutableStateListOf<Ring>() }
    val c = bubbleCentre(g, g.spot("chest-left"))
    val r = BUBBLE * g.rh / 2
    val gap = with(LocalDensity.current) { 8.dp.toPx() }
    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {
            // Each touch anywhere, the moment it lands
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                if (taps >= beats) return@awaitEachGesture
                val t = clock.floatValue
                rings += Ring(t, onBeat(t))
                JourneySounds.play(JourneyEffect.Click)
                taps += 1
                progress(taps.toFloat() / beats)
                if (taps == beats) done()
            }
        }
    ) {
        XrayBubble(body, g, c) {
            AsyncImage(
                body.art("heart"), contentDescription = null, contentScale = ContentScale.Fit,
                modifier = Modifier.centred(r, r, 0.3f * g.rh).graphicsLayer { val k = heartScale(clock.floatValue); scaleX = k; scaleY = k }
            )
            // The rings of light, 0.3 → 0.6 rh across over 0.5 s, fading
            Canvas(Modifier.fillMaxSize()) {
                val t = clock.floatValue
                for (ring in rings) {
                    val age = t - ring.born
                    if (age < 0f || age > 0.5f) continue
                    val k = age / 0.5f
                    drawCircle((if (ring.gold) safariGold else Color.White).copy(alpha = 1f - k), (0.3f + 0.3f * k) * g.rh / 2, center, style = Stroke(4.dp.toPx()))
                }
            }
        }
        // How many taps, under the bubble
        Text(
            "$taps / $beats", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White, maxLines = 1,
            modifier = Modifier.anchorAt(c.x, c.y + r + gap, 0.5f, 0f).shadow(3.dp, CircleShape).background(safariGold, CircleShape).padding(horizontal = 14.dp, vertical = 5.dp)
        )
    }
}

// ---- 2. breathe: press and hold, the lungs in the bubble fill; let go, they empty; `cycles` breaths ----
private const val LUNGS_EMPTY = 0.75f
private const val LUNGS_FULL = 1.1f

@Composable
private fun Breathe(x: BodyInteraction, body: Body, g: BodyGeom, alifbaFont: FontFamily, progress: (Float) -> Unit, done: () -> Unit) {
    val cycles = x.cycles.coerceAtLeast(1)
    val scope = rememberCoroutineScope()
    val lungs = remember { Animatable(LUNGS_EMPTY) }
    var holding by remember { mutableStateOf(false) }
    var exhaling by remember { mutableStateOf(false) }
    var counted by remember { mutableIntStateOf(0) }
    val job = remember { arrayOfNulls<Job>(1) }
    val c = bubbleCentre(g, g.spot("chest"))
    val r = BUBBLE * g.rh / 2
    val gap = with(LocalDensity.current) { 8.dp.toPx() }
    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                if (counted >= cycles) return@awaitEachGesture
                // Breathe in: they fill to 1.1 over 3 s, easing out, from wherever they are
                job[0]?.cancel()
                holding = true
                exhaling = false
                job[0] = scope.launch { lungs.animateTo(LUNGS_FULL, tween(3000, easing = easeOut)) }
                waitForUpOrCancellation()
                holding = false
                // A breath counts if they had filled past 60%
                if ((lungs.value - LUNGS_EMPTY) / (LUNGS_FULL - LUNGS_EMPTY) > 0.6f) { counted += 1; progress(counted.toFloat() / cycles) }
                val last = counted >= cycles
                job[0]?.cancel()
                exhaling = true
                job[0] = scope.launch {
                    lungs.animateTo(LUNGS_EMPTY, tween(2500, easing = FastOutSlowInEasing))
                    exhaling = false
                    // The last breath out finished
                    if (last) done()
                }
            }
        }
    ) {
        XrayBubble(body, g, c) {
            AsyncImage(
                body.art("lungs"), contentDescription = null, contentScale = ContentScale.Fit,
                modifier = Modifier.centred(r, r, 0.34f * g.rh).graphicsLayer { scaleX = lungs.value; scaleY = lungs.value }
            )
        }
        if (holding || exhaling) Label(if (holding) BodyCopy.BREATHE_IN else BodyCopy.BREATHE_OUT, alifbaFont, Modifier.anchorAt(c.x, c.y - r - gap, 0.5f, 1f), 18)
        // One dot for each breath, under the bubble
        Row(Modifier.anchorAt(c.x, c.y + r + gap, 0.5f, 0f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(cycles) { i ->
                Box(Modifier.size(14.dp).background(if (i < counted) safariGold else Color.White.copy(alpha = 0.5f), CircleShape).border(2.dp, Color.White, CircleShape))
            }
        }
    }
}

// ---- 3. fingerprint: press and hold on the glowing pad; a print of the child's own draws itself round the finger ----
private const val LOOPS = 14

/** A print's pattern, from a seed of where and when the finger went down: whorl, loop or arch, its wobble and tilt */
private class PrintPattern(seed: Long) {
    val kind: Int
    val waves: Int
    val amp: Float
    val phase: Float
    val tilt: Float
    val side: Float
    init {
        val rnd = BodyRandom(seed)
        kind = (rnd.next() * 3).toInt().coerceAtMost(2)
        waves = 3 + (rnd.next() * 5).toInt().coerceAtMost(4)
        amp = 0.03f + 0.04f * rnd.next()
        phase = 2 * PI.toFloat() * rnd.next()
        tilt = (rnd.next() - 0.5f) * 0.5f
        side = if (rnd.next() < 0.5f) -1f else 1f
    }
}

/** The print round [c]: [LOOPS] nested wobbly ellipses, drawn as far as [progress] (0 to 1) */
private fun DrawScope.drawPrint(c: Offset, rh: Float, pat: PrintPattern, progress: Float, width: Float) {
    val shown = progress * LOOPS
    val steps = 72
    for (i in 0 until LOOPS) {
        val frac = (shown - i).coerceIn(0f, 1f)
        if (frac <= 0f) break
        val t = i / (LOOPS - 1f)
        val r = (0.012f + (0.15f - 0.012f) * t) * rh
        // Whorls are upright ellipses (1 × 1.2); loops (0.9 × 1.25) nest off to one side; arches (1.35 × 0.6) stack upward
        val a: Float
        val b: Float
        val ox: Float
        val oy: Float
        when (pat.kind) {
            0 -> { a = 1f; b = 1.2f; ox = 0f; oy = 0f }
            1 -> { a = 0.9f; b = 1.25f; ox = pat.side * r * 0.3f; oy = 0f }
            else -> { a = 1.35f; b = 0.6f; ox = 0f; oy = -r * 0.35f }
        }
        val n = (steps * frac).roundToInt().coerceAtLeast(1)
        val path = Path()
        val ct = cos(pat.tilt)
        val st = sin(pat.tilt)
        for (k in 0..n) {
            val th = 2 * PI.toFloat() * k / steps
            val wob = 1f + pat.amp * sin(pat.waves * th + pat.phase + i * 0.5f)
            val px = ox + a * r * wob * cos(th)
            val py = oy + b * r * wob * sin(th)
            val q = Offset(c.x + px * ct - py * st, c.y + px * st + py * ct)
            if (k == 0) path.moveTo(q.x, q.y) else path.lineTo(q.x, q.y)
        }
        drawPath(path, printInk, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun Fingerprint(part: BodyPart, body: Body, g: BodyGeom, alifbaFont: FontFamily, play: (String?) -> Unit, progress: (Float) -> Unit, done: () -> Unit) {
    val scope = rememberCoroutineScope()
    val clock = rememberBodyClock()
    val pc = Offset(g.w / 2, g.h / 2)
    val padR = 0.18f * g.rh
    var centre by remember { mutableStateOf<Offset?>(null) }
    var pattern by remember { mutableStateOf<PrintPattern?>(null) }
    val drawn = remember { Animatable(0f) }
    var complete by remember { mutableStateOf(false) }
    val glow = remember { Animatable(0f) }
    val gap = with(LocalDensity.current) { 10.dp.toPx() }
    // How far the print has drawn itself; complete is 1
    val currentProgress by rememberUpdatedState(progress)
    LaunchedEffect(Unit) { snapshotFlow { if (complete) 1f else drawn.value }.collect { currentProgress(it) } }
    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                if (complete || (down.position - pc).getDistance() > padR) return@awaitEachGesture
                // The first press sets where the print is (kept inside the pad) and its pattern
                if (centre == null) {
                    val off = down.position - pc
                    val lim = 0.04f * g.rh
                    val dd = off.getDistance()
                    centre = if (dd > lim && dd > 0f) pc + off * (lim / dd) else down.position
                    val seed = ((down.position.x * 10).toLong() * 73856093L) xor ((down.position.y * 10).toLong() * 19349663L) xor System.currentTimeMillis()
                    pattern = PrintPattern(seed)
                }
                // It draws while held, over 2.5 s in all; lifting pauses it
                val j = scope.launch {
                    drawn.animateTo(1f, tween(((1f - drawn.value) * 2500).roundToInt().coerceAtLeast(1), easing = LinearEasing))
                    complete = true
                    JourneySounds.play(JourneyEffect.Twinkle)
                    play(part.clip("done"))
                    launch { glow.animateTo(1f, tween(400)) }
                    delay(1800)
                    done()
                }
                waitForUpOrCancellation()
                if (!complete) j.cancel()
            }
        }
    ) {
        // The pad's glow, breathing
        Canvas(Modifier.fillMaxSize()) { drawHalo(pc, padR * 1.4f, warmGlow, 0.45f + 0.2f * sin(2 * PI.toFloat() * clock.floatValue / 1.6f)) }
        AsyncImage(body.art("fingerprint_pad"), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.centred(pc.x, pc.y, 2 * padR))
        Canvas(Modifier.fillMaxSize()) {
            val c = centre ?: return@Canvas
            val pat = pattern ?: return@Canvas
            clipPath(Path().apply { addOval(androidx.compose.ui.geometry.Rect(pc, 0.17f * g.rh)) }) {
                if (glow.value > 0f) drawHalo(c, 0.2f * g.rh, warmGlow, 0.9f * glow.value)
                drawPrint(c, g.rh, pat, drawn.value, 2.dp.toPx())
            }
        }
        if (centre == null) TapHand(Modifier.anchorAt(pc.x + 0.04f * g.rh, pc.y + 0.02f * g.rh, 0f, 0f))
        if (complete) Text(
            part.interaction.doneLine, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = printInk, textAlign = TextAlign.Center,
            modifier = Modifier.anchorAt(pc.x, pc.y + padR + gap, 0.5f, 0f).graphicsLayer { scaleX = glow.value; scaleY = glow.value }
                .shadow(4.dp, RoundedCornerShape(18.dp)).background(Color.White, RoundedCornerShape(18.dp)).padding(horizontal = 18.dp, vertical = 6.dp)
        )
    }
}

// ---- 4. colours: tap the explorer's eyes, then tap the colours in a bright scene, each saying its name ----
/** Where each colour is in the colour scene, as shares of the picture */
private val COLOUR_SPOTS = mapOf(
    "red" to Offset(0.16f, 0.62f), "orange" to Offset(0.32f, 0.36f), "yellow" to Offset(0.52f, 0.14f), "green" to Offset(0.72f, 0.56f),
    "blue" to Offset(0.86f, 0.30f), "purple" to Offset(0.42f, 0.78f), "pink" to Offset(0.62f, 0.80f), "brown" to Offset(0.24f, 0.86f)
)

@Composable
private fun Colours(part: BodyPart, body: Body, g: BodyGeom, alifbaFont: FontFamily, isTablet: Boolean, play: (String?) -> Unit, progress: (Float) -> Unit, done: () -> Unit) {
    val x = part.interaction
    val tappable = x.colours.filter { it in COLOUR_SPOTS }
    val count = x.count.coerceIn(1, tappable.size.coerceAtLeast(1))
    val scope = rememberCoroutineScope()
    val clock = rememberBodyClock()
    var scene by remember { mutableStateOf(false) }
    val found = remember { mutableStateListOf<String>() }
    val pops = remember { mutableStateMapOf<String, Animatable<Float, AnimationVector1D>>() }
    val gap = with(LocalDensity.current) { 4.dp.toPx() }
    if (tappable.isEmpty()) { LaunchedEffect(Unit) { done() }; return }
    // The eyes are one step, then each colour found is one
    fun report() = progress(((if (scene) 1 else 0) + found.size).toFloat() / (count + 1))
    if (!scene) {
        // First the eyes: their marker pulses until they're tapped
        val eyes = g.spot("eyes")
        Box(
            Modifier.fillMaxSize().pointerInput(Unit) {
                detectBodyTaps { p ->
                    if ((p - eyes).getDistance() <= 0.1f * g.rh) { JourneySounds.play(JourneyEffect.Click); scene = true; report() }
                }
            }
        ) {
            AsyncImage(
                body.art("marker"), contentDescription = null, contentScale = ContentScale.Fit,
                modifier = Modifier.centred(eyes.x, eyes.y, 0.07f * g.rh).graphicsLayer {
                    val k = 1.25f + 0.25f * (0.5f + 0.5f * sin(2 * PI.toFloat() * clock.floatValue / 1.8f))
                    scaleX = k
                    scaleY = k
                }
            )
            TapHand(Modifier.anchorAt(eyes.x + 0.03f * g.rh, eyes.y + 0.01f * g.rh, 0f, 0f))
        }
        return
    }
    // The scene fills the screen (it is 16:9, cut to cover)
    val s = max(g.w / 16f, g.h / 9f)
    val dw = 16f * s
    val dh = 9f * s
    val left = (g.w - dw) / 2
    val top = (g.h - dh) / 2
    fun at(name: String): Offset = COLOUR_SPOTS.getValue(name).let { Offset(left + it.x * dw, top + it.y * dh) }
    val reach = 0.09f * g.rh
    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {
            detectBodyTaps { p ->
                val name = tappable.minByOrNull { (p - at(it)).getDistance() }?.takeIf { (p - at(it)).getDistance() <= reach } ?: return@detectBodyTaps
                JourneySounds.play(JourneyEffect.Click)
                play(part.clip("colour_$name"))
                if (name in found || found.size >= count) return@detectBodyTaps
                found += name
                report()
                val a = Animatable(0f)
                pops[name] = a
                scope.launch { a.animateTo(1f, tween(350, easing = bodyPop)) }
                if (found.size >= count) done()
            }
        }
    ) {
        AsyncImage(body.art("colour_scene"), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.centred(g.w / 2, g.h / 2, dw, dh))
        found.forEach { name ->
            val c = at(name)
            val k = pops[name]?.value ?: 1f
            Box(Modifier.centred(c.x, c.y, 2 * reach).graphicsLayer { scaleX = k; scaleY = k }.border(4.dp, Color.White, CircleShape))
            Label(
                name.replaceFirstChar { it.uppercase() }, alifbaFont,
                Modifier.anchorAt(c.x, c.y - reach - gap, 0.5f, 1f).graphicsLayer { scaleX = k; scaleY = k; transformOrigin = TransformOrigin(0.5f, 1f) }, 17
            )
        }
        TopPill("${found.size} / $count", alifbaFont, isTablet)
    }
}

// ---- 5. where-sound: a sound from the left or the right; tap that side ----
/** Each round's side (true: left) and sound, round the lists */
private val SOUND_SIDES = listOf(true, false, false, true, false, true, true, false)
private val SOUND_NAMES = listOf("bird", "bell", "drum")

@Composable
private fun WhereSound(x: BodyInteraction, body: Body, g: BodyGeom, promptDone: CompletableDeferred<Unit>, sfx: (String, Boolean) -> Unit, progress: (Float) -> Unit, done: () -> Unit) {
    val rounds = x.rounds.coerceAtLeast(1)
    val scope = rememberCoroutineScope()
    val clock = rememberBodyClock()
    var round by remember { mutableIntStateOf(0) }
    /** A sound is waiting for its side to be tapped */
    var live by remember { mutableStateOf(false) }
    /** The cue for a phone with one speaker: that side's speaker wiggles and its waves move */
    var cue by remember { mutableStateOf(false) }
    var shown by remember { mutableStateOf(false) }
    val pop = remember { Animatable(0f) }
    val cueJob = remember { arrayOfNulls<Job>(1) }
    val left = SOUND_SIDES[round % SOUND_SIDES.size]
    val sound = SOUND_NAMES[round % SOUND_NAMES.size]
    fun playRound() {
        sfx(sound, left)
        cueJob[0]?.cancel()
        if (!cue) cueJob[0] = scope.launch { delay(1200); cue = true }
    }
    LaunchedEffect(round) {
        if (round >= rounds) return@LaunchedEffect
        // The first sound once the prompt has been said
        if (round == 0) promptDone.await()
        cue = false
        shown = false
        pop.snapTo(0f)
        live = true
        playRound()
    }
    fun tap(onLeft: Boolean) {
        if (!live) return
        if (onLeft == left) {
            live = false
            cueJob[0]?.cancel()
            shown = true
            JourneySounds.play(JourneyEffect.Click)
            // Correct rounds out of rounds
            progress((round + 1).toFloat() / rounds)
            scope.launch {
                launch { pop.animateTo(1f, tween(350, easing = bodyPop)) }
                delay(1000)
                if (round + 1 >= rounds) done() else round += 1
            }
        } else {
            // Not that side: the cue shows at once, and it can be tried again
            JourneySounds.play(JourneyEffect.Thud)
            cueJob[0]?.cancel()
            cue = true
        }
    }
    val top = g.ry + 0.30f * g.rh
    val bottom = g.ry + 0.94f * g.rh
    val density = LocalDensity.current
    val speaker = 0.16f * g.rh
    Box(Modifier.fillMaxSize()) {
        for (side in listOf(true, false)) {
            val l = if (side) 0.04f * g.w else 0.53f * g.w
            val r = if (side) 0.47f * g.w else 0.96f * g.w
            val cx = (l + r) / 2
            val sy = top + 0.18f * g.rh
            val active = cue && live && side == left
            // The cue's side is brighter
            Box(
                Modifier.centred(cx, (top + bottom) / 2, r - l, bottom - top).clip(RoundedCornerShape(28.dp)).background(if (active) Color.White else Color.White.copy(alpha = 0.7f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { tap(side) }
            )
            // The sound waves, on the outer side of the speaker: faint, moving outwards during the cue
            Canvas(Modifier.fillMaxSize()) {
                val dir = if (side) -1f else 1f
                val o = Offset(cx + dir * speaker * 0.3f, sy)
                for (k in 0 until 3) {
                    val ph = if (active) ((clock.floatValue * 1.5f - k / 3f) % 1f + 1f) % 1f else 0f
                    val rad = speaker * (0.35f + 0.22f * k + (if (active) 0.1f * ph else 0f))
                    val a = if (active) 0.9f * (1f - ph) else 0.25f
                    drawArc(
                        activityInk.copy(alpha = a), startAngle = if (side) 135f else -45f, sweepAngle = 90f, useCenter = false,
                        topLeft = o - Offset(rad, rad), size = Size(2 * rad, 2 * rad), style = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
            Icon(
                Icons.AutoMirrored.Rounded.VolumeMute, contentDescription = null, tint = activityInk,
                modifier = Modifier.centred(cx, sy, speaker).graphicsLayer {
                    scaleX = if (side) -1f else 1f
                    rotationZ = if (active) 8f * sin(2 * PI.toFloat() * clock.floatValue * 3f) else 0f
                }
            )
            if (shown && side == left) AsyncImage(
                body.art("sound_$sound"), contentDescription = null, contentScale = ContentScale.Fit,
                modifier = Modifier.centred(cx, top + 0.45f * g.rh, 0.3f * g.rh).graphicsLayer { scaleX = pop.value; scaleY = pop.value }
            )
        }
        // Hear it again
        val replay = with(density) { 56.dp.toPx() }
        Box(
            Modifier.centred(g.w / 2, (top + bottom) / 2, replay).shadow(4.dp, CircleShape).clip(CircleShape).background(safariGold)
                .clickable { if (live) { JourneySounds.play(JourneyEffect.Click); playRound() } },
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Rounded.Replay, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp)) }
    }
}

// ---- 6. memory: look at the things, they hide under cups, then find each one ----
private val MEMORY_ITEMS = listOf("apple", "key", "ball")
private val MEMORY_ASK = listOf("ball", "apple", "key")
private val MEMORY_X = listOf(0.3f, 0.5f, 0.7f)
private val tableBrown = Color(0xFFB9855A)

@Composable
private fun Memory(x: BodyInteraction, body: Body, g: BodyGeom, alifbaFont: FontFamily, progress: (Float) -> Unit, done: () -> Unit) {
    val names = MEMORY_ITEMS.take(x.memoryItems.coerceIn(1, MEMORY_ITEMS.size))
    val ask = MEMORY_ASK.filter { it in names }
    val scope = rememberCoroutineScope()
    /** 3, 2, 1 while looking; 0 once the cups are down */
    var countdown by remember { mutableIntStateOf(3) }
    val lower = remember { Animatable(0f) }
    val lifts = remember { List(names.size) { Animatable(0f) } }
    var asking by remember { mutableIntStateOf(-1) }
    val revealed = remember { mutableStateListOf<Int>() }
    var busy by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        for (n in 3 downTo 1) { countdown = n; delay(1000) }
        countdown = 0
        lower.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
        asking = 0
    }
    val y = g.ry + 0.62f * g.rh
    val item = 0.18f * g.rh
    val cup = 0.24f * g.rh
    val table = y + item / 2
    val rest = table - cup / 2
    fun cupY(i: Int) = rest - (1f - lower.value) * 0.4f * g.rh - lifts[i].value * 0.22f * g.rh
    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {
            detectBodyTaps { p ->
                if (asking !in ask.indices || busy) return@detectBodyTaps
                val i = names.indices.firstOrNull { abs(p.x - MEMORY_X[it] * g.w) <= 0.13f * g.rh && abs(p.y - rest) <= 0.18f * g.rh } ?: return@detectBodyTaps
                if (i in revealed) return@detectBodyTaps
                if (names[i] == ask[asking]) {
                    // The right cup lifts and stays up
                    revealed += i
                    JourneySounds.play(JourneyEffect.Click)
                    // Things found out of things to find
                    progress((asking + 1).toFloat() / ask.size)
                    scope.launch { lifts[i].animateTo(1f, tween(300, easing = FastOutSlowInEasing)) }
                    if (asking + 1 >= ask.size) { asking = ask.size; done() } else asking += 1
                } else {
                    // A wrong cup lifts to show what's there for a second, then lowers
                    busy = true
                    scope.launch {
                        lifts[i].animateTo(1f, tween(250))
                        JourneySounds.play(JourneyEffect.Thud)
                        delay(1000)
                        lifts[i].animateTo(0f, tween(250))
                        busy = false
                    }
                }
            }
        }
    ) {
        // The table
        Box(Modifier.centred(g.w / 2, table + 0.01f * g.rh, 0.7f * g.w, 0.02f * g.rh).background(tableBrown, RoundedCornerShape(50)))
        names.forEachIndexed { i, n ->
            val cx = MEMORY_X[i] * g.w
            AsyncImage(body.art("memory_$n"), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.centred(cx, y, item))
            if (countdown == 0) AsyncImage(
                body.art("cup"), contentDescription = null, contentScale = ContentScale.Fit,
                modifier = Modifier.centred(cx, cupY(i), cup).graphicsLayer { alpha = lower.value.coerceIn(0f, 1f) }
            )
        }
        // At ry + 0.32 rh: "Look!" and the countdown, then the thing to find
        Box(Modifier.fillMaxSize()) {
            Row(
                Modifier.anchorAt(g.w / 2, g.ry + 0.32f * g.rh)
                    .shadow(4.dp, RoundedCornerShape(18.dp)).background(Color.White, RoundedCornerShape(18.dp)).padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (countdown > 0) {
                    Text(BodyCopy.LOOK, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = activityInk)
                    Spacer(Modifier.width(10.dp))
                    Text("$countdown", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = safariGold)
                } else ask.getOrNull(asking)?.let { n ->
                    val side = with(LocalDensity.current) { (0.12f * g.rh).toDp() }
                    AsyncImage(body.art("memory_$n"), contentDescription = n, contentScale = ContentScale.Fit, modifier = Modifier.size(side))
                    Spacer(Modifier.width(10.dp))
                    Text(BodyCopy.WHERE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = activityInk)
                }
            }
        }
    }
}

// ---- 7. xray: drag the x-ray glass over the explorer; inside it, a friendly skeleton waves ----
@Composable
private fun Xray(body: Body, g: BodyGeom, progress: (Float) -> Unit, done: () -> Unit) {
    val clock = rememberBodyClock()
    val start = g.room(0.15f, 0.8f)
    var glass by remember { mutableStateOf(start) }
    var touched by remember { mutableStateOf(false) }
    /** The head, the chest and the legs, once each has been under the glass for 0.3 s */
    val seen = remember { mutableStateListOf<Int>() }
    val held = remember { FloatArray(3) }
    val lens = 0.14f * g.rh
    val half = 0.17f * g.rh
    /** How far the glass is from zone [z] of the explorer's box (head 0–0.3, chest 0.3–0.6, legs 0.6–1 of its height); 0 inside */
    fun gapTo(z: Int, p: Offset): Float {
        val top = g.boxTop + g.boxH * floatArrayOf(0f, 0.3f, 0.6f)[z]
        val bottom = g.boxTop + g.boxH * floatArrayOf(0.3f, 0.6f, 1f)[z]
        val dx = maxOf(g.boxLeft - p.x, 0f, p.x - (g.boxLeft + g.boxW))
        val dy = maxOf(top - p.y, 0f, p.y - bottom)
        return Offset(dx, dy).getDistance()
    }
    /** From the glass's start to the explorer's box: the distance the approach is measured against */
    val reach = remember(g) { (0 until 3).minOf { gapTo(it, start) }.coerceAtLeast(1f) }
    LaunchedEffect(Unit) {
        var last = withFrameNanos { it }
        while (seen.size < 3) {
            val now = withFrameNanos { it }
            val dt = (now - last) / 1_000_000_000f
            last = now
            val share = (glass.y - g.boxTop) / g.boxH
            val zone = when {
                glass.x < g.boxLeft || glass.x > g.boxLeft + g.boxW || share < 0f || share > 1f -> -1
                share < 0.3f -> 0
                share < 0.6f -> 1
                else -> 2
            }
            for (z in 0 until 3) {
                if (z != zone) { held[z] = 0f; continue }
                held[z] += dt
                if (held[z] >= 0.3f && z !in seen) { seen += z; JourneySounds.play(JourneyEffect.Click) }
            }
            // Each zone seen is one unit of three; the zone being looked at counts by its time under the glass (half a unit
            // on arrival, the rest over its 0.3 s), and before that, how near the glass has come to the nearest unseen zone
            // (up to half a unit). Scaled to 0.9: it only reaches 1 when done.
            if (seen.size < 3) {
                val unseen = (0 until 3).filter { it !in seen }
                val partial = if (zone in unseen) 0.5f + 0.5f * (held[zone] / 0.3f).coerceIn(0f, 1f)
                else 0.5f * (1f - unseen.minOf { gapTo(it, glass) } / reach).coerceIn(0f, 1f)
                progress(0.9f * (seen.size + partial) / 3f)
            }
        }
        done()
    }
    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {
            // A drag anywhere moves the glass: on it, it keeps its hold; elsewhere it jumps under the finger. It stays on the screen
            awaitEachGesture {
                val down = awaitFirstDown()
                if ((down.position - glass).getDistance() > half) {
                    glass = Offset(down.position.x.coerceIn(half, size.width - half), down.position.y.coerceIn(half, size.height - half))
                }
                down.consume()
                touched = true
                drag(down.id) { change ->
                    // Read the movement before consuming it: a consumed change reports no movement
                    val d = change.positionChange()
                    change.consume()
                    glass = Offset((glass.x + d.x).coerceIn(half, size.width - half), (glass.y + d.y).coerceIn(half, size.height - half))
                }
            }
        }
    ) {
        // Inside the glass only: the dark-blue glass, and the skeleton in the explorer's own box, standing still, arms down
        Box(Modifier.centred(glass.x, glass.y, 2 * lens).clip(CircleShape).background(xrayBlue)) {
            AsyncImage(
                body.art("skeleton_2"), contentDescription = null, contentScale = ContentScale.Fit,
                modifier = Modifier.centred(g.boxLeft + g.boxW / 2 - (glass.x - lens), g.boxTop + g.boxH / 2 - (glass.y - lens), g.boxW, g.boxH)
            )
        }
        AsyncImage(body.art("xray_glass"), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.centred(glass.x, glass.y, 0.34f * g.rh))
        if (!touched) TapHand(Modifier.anchorAt(glass.x + 0.06f * g.rh, glass.y + 0.04f * g.rh, 0f, 0f))
    }
}

// ---- 8. plate: a third food, a third drink, a third left for air ----
@Composable
private fun Plate(part: BodyPart, body: Body, g: BodyGeom, alifbaFont: FontFamily, play: (String?) -> Unit, progress: (Float) -> Unit, done: () -> Unit) {
    val x = part.interaction
    val items = x.plateItems.ifEmpty { listOf("dates", "bread", "fruit", "water") }
    val scope = rememberCoroutineScope()
    val clock = rememberBodyClock()
    val pc = Offset(g.w / 2, g.ry + 0.5f * g.rh)
    val plateR = 0.3f * g.rh
    val third = 0.2f * g.rh
    val size = 0.14f * g.rh
    val step = 0.18f * g.rh
    val trayY = g.ry + 0.925f * g.rh
    fun trayAt(i: Int) = Offset(pc.x + (i - (items.size - 1) / 2f) * step, trayY)
    /** Each item's drag away from its place on the tray, and where on the plate the placed ones are */
    val offs = remember { mutableStateListOf(*Array(items.size) { Offset.Zero }) }
    val placed = remember { mutableStateMapOf<Int, Offset>() }
    var dragging by remember { mutableIntStateOf(-1) }
    var full by remember { mutableStateOf(false) }
    val fullJob = remember { arrayOfNulls<Job>(1) }
    var finished by remember { mutableStateOf(false) }
    val wind = remember { Animatable(0f) }
    val gap = with(LocalDensity.current) { 4.dp.toPx() }
    fun springBack(i: Int) {
        val from = offs[i]
        scope.launch { animate(Offset.VectorConverter, from, Offset.Zero, animationSpec = tween(300, easing = FastOutSlowInEasing)) { v, _ -> offs[i] = v } }
    }
    fun tooFull(i: Int) {
        springBack(i)
        play(part.clip("full"))
        fullJob[0]?.cancel()
        full = true
        fullJob[0] = scope.launch { delay(1500); full = false }
    }
    fun drop(i: Int) {
        val p = trayAt(i) + offs[i]
        val water = items[i] == "water"
        if ((p - pc).getDistance() > plateR) { springBack(i); return }
        val sector = when {
            p.x < pc.x - third / 2 -> 0
            p.x < pc.x + third / 2 -> 1
            else -> 2
        }
        val foods = placed.keys.count { items[it] != "water" }
        when {
            sector == 2 -> tooFull(i)
            (sector == 0 && water) || (sector == 1 && !water) -> { springBack(i); JourneySounds.play(JourneyEffect.Thud) }
            sector == 0 && foods >= 2 -> tooFull(i)
            sector == 1 && placed.keys.any { items[it] == "water" } -> tooFull(i)
            else -> {
                placed[i] = if (water) pc else Offset(pc.x - third, pc.y + (if (foods == 0) -0.08f else 0.08f) * g.rh)
                offs[i] = Offset.Zero
                JourneySounds.play(JourneyEffect.Click)
                val hasFood = placed.keys.any { items[it] != "water" }
                val hasDrink = "water" !in items || placed.keys.any { items[it] == "water" }
                // Items needed: one food, and the water when there is some; full is one of each
                val needed = 1 + (if ("water" in items) 1 else 0)
                val have = (if (hasFood) 1 else 0) + (if ("water" in items && hasDrink) 1 else 0)
                progress(have.toFloat() / needed)
                if (hasFood && hasDrink && !finished) {
                    // The air third shimmers with soft wind for a second
                    finished = true
                    scope.launch { wind.animateTo(1f, tween(1000, easing = LinearEasing)); done() }
                }
            }
        }
    }
    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown()
                if (finished) return@awaitEachGesture
                val i = items.indices.firstOrNull { it !in placed && (down.position - trayAt(it)).getDistance() <= 0.09f * g.rh } ?: return@awaitEachGesture
                down.consume()
                dragging = i
                drag(down.id) { change ->
                    // Read the movement before consuming it: a consumed change reports no movement
                    val d = change.positionChange()
                    change.consume()
                    offs[i] = offs[i] + d
                }
                dragging = -1
                drop(i)
            }
        }
    ) {
        AsyncImage(body.art("plate"), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.centred(pc.x, pc.y, 2 * plateR))
        // The wind in the air third
        if (wind.value > 0f) Canvas(Modifier.fillMaxSize()) {
            val a = sin(PI.toFloat() * wind.value)
            val t = clock.floatValue
            for (k in -1..1) {
                val path = Path()
                val y0 = pc.y + k * 0.08f * g.rh
                var first = true
                var xx = pc.x + 0.12f * g.rh
                while (xx <= pc.x + 0.28f * g.rh) {
                    val yy = y0 + 0.012f * g.rh * sin((xx - pc.x) / (0.03f * g.rh) + t * 8f + k)
                    if (first) path.moveTo(xx, yy) else path.lineTo(xx, yy)
                    first = false
                    xx += 0.005f * g.rh
                }
                drawPath(path, Color.White.copy(alpha = 0.9f * a), style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
            }
        }
        // The thirds' names, under the plate
        listOf(BodyCopy.FOOD to -third, BodyCopy.DRINK to 0f, BodyCopy.AIR to third).forEach { (label, dx) ->
            Text(
                label, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = activityInk, maxLines = 1,
                modifier = Modifier.anchorAt(pc.x + dx, pc.y + plateR + gap, 0.5f, 0f).background(Color.White.copy(alpha = 0.85f), CircleShape).padding(horizontal = 10.dp, vertical = 1.dp)
            )
        }
        // The tray
        Box(Modifier.centred(pc.x, trayY, items.size * step + 0.04f * g.rh, 0.17f * g.rh).background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(18.dp)))
        // The food and the drink: on the plate once placed, on the tray (or under the finger) until then; the one dragged on top
        val order = items.indices.sortedBy { if (it == dragging) 1 else 0 }
        order.forEach { i ->
            val at = placed[i] ?: (trayAt(i) + offs[i])
            AsyncImage(body.art("food_${items[i]}"), contentDescription = items[i], contentScale = ContentScale.Fit, modifier = Modifier.centred(at.x, at.y, size))
        }
        if (full) Label(x.fullLine, alifbaFont, Modifier.anchorAt(pc.x + third, pc.y, 0.5f, 0.5f), 17)
    }
}

// ---- 9. night: drag the moon up; the room darkens, stars come out, and the explorer tucks into bed ----
@Composable
private fun Night(body: Body, g: BodyGeom, night: BodyNight, progress: (Float) -> Unit, done: () -> Unit) {
    val scope = rememberCoroutineScope()
    val clock = rememberBodyClock()
    /** The moon's height, as a share of the room from its top: 0.85 at the start, 0.15 at the top; and where it is across, in pixels */
    var share by remember { mutableFloatStateOf(0.85f) }
    var mx by remember { mutableFloatStateOf(g.rx + 0.1f * g.rw) }
    val half = 0.08f * g.rh
    var touched by remember { mutableStateOf(false) }
    var asleep by remember { mutableStateOf(false) }
    fun sleep() {
        asleep = true
        progress(1f)
        scope.launch {
            // It snaps to the top, the bed slides up and the explorer settles in; success 1.5 s later
            launch { animate(share, 0.15f, animationSpec = tween(300)) { v, _ -> share = v; night.p = ((0.85f - v) / 0.7f).coerceIn(0f, 1f) } }
            night.bed.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
            delay(1500)
            done()
        }
    }
    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {
            // A drag anywhere moves the moon with the finger; only how high it is counts
            awaitEachGesture {
                val down = awaitFirstDown()
                if (asleep) return@awaitEachGesture
                down.consume()
                touched = true
                drag(down.id) { change ->
                    // Read the movement before consuming it: a consumed change reports no movement
                    val d = change.positionChange()
                    change.consume()
                    if (asleep) return@drag
                    mx = (mx + d.x).coerceIn(half, size.width - half)
                    share = (share + d.y / g.rh).coerceIn(0.15f, 0.85f)
                    val p = ((0.85f - share) / 0.7f).coerceIn(0f, 1f)
                    night.p = p
                    // The moon's way up toward the sleep height (p 0.9): 0 to 0.9 until asleep, then 1
                    if (p >= 0.9f) sleep() else progress(p)
                }
            }
        }
    ) {
        val my = g.ry + share * g.rh
        AsyncImage(
            body.art("moon"), contentDescription = null, contentScale = ContentScale.Fit,
            modifier = Modifier.centred(mx, my, 0.16f * g.rh).graphicsLayer {
                val k = if (touched) 1f else 1f + 0.08f * sin(2 * PI.toFloat() * clock.floatValue / 1.2f)
                scaleX = k
                scaleY = k
            }
        )
        if (!touched) TapHand(Modifier.anchorAt(mx + 0.05f * g.rh, my + 0.02f * g.rh, 0f, 0f))
    }
}

/** The small stars that come out as the room darkens: where (shares of the room's width and of its top half) and how big (a share of rh), from the shared generator (seed 9) */
internal val NIGHT_STARS: List<Triple<Float, Float, Float>> = BodyRandom(9).let { rnd ->
    List(30) { Triple(rnd.next(), 0.04f + 0.4f * rnd.next(), 0.004f + 0.005f * rnd.next()) }
}

/** The "z z z" floating up from a sleeping explorer's head, round its cycle */
internal fun zzzRise(t: Float, k: Int): Float = ((t / 2.4f + k / 3f) % 1f)
