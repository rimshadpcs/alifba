package com.alifba.alifba.presenation.write

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * A koi in the stream. In dp; [face] -1 swims left, 1 right. [leap]: seconds into its jump out of the water once caught, or -1.
 * [blush]: seconds left of a wrong koi's wriggle.
 */
private data class WriteKoi(
    val id: Int, val find: WriteFind, val lane: Int, val face: Int, val x: Float, val y: Float, val speed: Float,
    val age: Float = 0f, val blush: Float = 0f, val leap: Float = -1f, val from: Offset = Offset.Zero, val red: Boolean = false
)

private const val LEAP = 0.95f
/** The right letter, then look-alikes, so one to catch is never far away */
private val koiOrder = listOf(0, 1, 0, 2, 3, 0, 1, 2, 0, 3)

/**
 * Koi with letters on their sides swim left and right in three lanes; the child catches three (five in a joining lesson) with the right letter or mark. A caught koi
 * leaps out of the water and a water lily opens on the surface. No clock and no losing: a wrong koi wriggles and swims on.
 * Plan: iosApp/write-letters/shapes/swim.py. iOS: WriteKoiStep.swift.
 */
@Composable
fun WriteKoiStep(hunt: WriteHunt, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val calm = rememberCalm(); val scope = rememberCoroutineScope()
    val done by rememberUpdatedState(onDone)
    var fish by remember { mutableStateOf(emptyList<WriteKoi>()) }
    var bursts by remember { mutableStateOf(emptyList<Pair<Int, Offset>>()) }
    var splashes by remember { mutableStateOf(emptyList<Triple<Int, Float, Float>>()) }
    var count by remember { mutableIntStateOf(0) }
    var clock by remember { mutableFloatStateOf(0f) }
    // A little mark is small to find, so its koi are bigger
    val need = hunt.koi; val marked = hunt !is WriteHunt.Letter; val text = if (hunt is WriteHunt.Join) 24 else if (marked) 28 else 24; val long = (if (marked) 150 else 124) * k
    val blooms = (0 until need).map { i -> animateFloatAsState(if (count > i) 1f else 0f, if (calm) tween(250) else spring(0.45f, 260f), label = "lily$i").value }

    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy((6 * k).dp)) {
        WriteHuntHeader(hunt, "Catch every", "$count of $need caught")
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val w = maxWidth.value; val h = maxHeight.value
            val stream = WriteStream.place(w, h, k)
            fun lanes() = stream.lanes
            fun tap(p: Offset) {
                if (count >= need) return
                val hit = fish.filter { it.leap < 0 && abs(it.x - p.x) < long * 0.5f && abs(it.y - p.y) < long * 0.3f }.minByOrNull { abs(it.x - p.x) + abs(it.y - p.y) } ?: return
                if (!hit.find.right) {
                    if (hit.blush == 0f) { fish = fish.map { if (it.id == hit.id) it.copy(blush = 0.6f, red = true) else it }; SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Miss) }
                    return
                }
                fish = fish.map { if (it.id == hit.id) it.copy(leap = 0f, from = Offset(it.x, it.y)) else it }
                count++
                SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Pop); WriteSounds.say(hit.find.clip)
                val b = hit.id to Offset(hit.x, hit.y); bursts = bursts + b
                val last = count == need
                scope.launch { delay(650); bursts = bursts - b; if (last) { delay(700); done() } }
            }
            LaunchedEffect(w, h) {
                var made = (fish.maxOfOrNull { it.id } ?: -1) + 1
                // The top and bottom lanes swim left, the middle one right, each at its own pace
                val pace = listOf(44f, 58f, 36f).map { it * k * (if (calm) 0.7f else 1f) }
                fun spawn(lane: Int, x: Float) = WriteKoi(made, hunt.find(made++, koiOrder), lane, if (lane == 1) 1 else -1, x, lanes()[lane], pace[lane] * (0.9f + Random.nextFloat() * 0.2f))
                if (made == 0) {
                    WriteSounds.say(hunt.clip("catch"))
                    fish = (0..2).flatMap { lane -> listOf(0.22f, 0.72f).map { f -> spawn(lane, w * (if (lane == 1) f - 0.1f else f + 0.1f)) } }
                }
                var last = 0L
                while (true) withFrameNanos { now ->
                    val dt = if (last == 0L) 0f else ((now - last) / 1e9f).coerceAtMost(0.05f)
                    last = now; clock += dt
                    var all = fish.mapNotNull { f ->
                        if (f.leap >= 0) {
                            val t = f.leap + dt
                            if (f.leap < LEAP * 0.8f && t >= LEAP * 0.8f) splashes = splashes + Triple(f.id, f.from.x + f.face * 80 * k * 0.8f, 0f)
                            if (t >= LEAP) null else f.copy(leap = t, age = f.age + dt)
                        } else {
                            val fast = if (f.red && f.blush == 0f) 1.4f else 1f
                            f.copy(x = f.x + f.face * f.speed * fast * dt * (if (f.blush > 0) 0.3f else 1f), y = lanes()[f.lane], age = f.age + dt, blush = max(0f, f.blush - dt))
                        }
                    }.filter { it.leap >= 0 || if (it.face > 0) it.x < w + long else it.x > -long }
                    // A new koi comes in at each lane's start once the last one has swum far enough
                    if (count < need) for (lane in 0..2) {
                        val start = if (lane == 1) -long / 2 else w + long / 2
                        val near = all.filter { it.lane == lane && it.leap < 0 }.minOfOrNull { abs(it.x - start) } ?: Float.MAX_VALUE
                        if (near > max(long + 87 * k, w * 0.48f)) all = all + spawn(lane, start)
                    }
                    fish = all
                    if (splashes.isNotEmpty()) splashes = splashes.map { it.copy(third = it.third + dt) }.filter { it.third < 0.6f }
                }
            }
            Box(Modifier.fillMaxSize().pointerInput(w, h) { awaitEachGesture { val d = awaitFirstDown(); d.consume(); tap(Offset(d.position.x / density, d.position.y / density)) } }) {
                Canvas(Modifier.fillMaxSize()) { WriteStream.draw(this, stream, blooms, if (calm) 0f else clock, splashes.map { it.second to it.third }) }
                for (f in fish) key(f.id) { Koi(f, marked, text, stream, long, k, calm) { tap(Offset(f.x, f.y)) } }
                for ((id, at) in bursts) key("burst$id") { WriteBurst(Modifier.offset((at.x - 90 * k).dp, (at.y - 90 * k).dp).size((180 * k).dp), 74 * k) }
            }
        }
    }
}

/** [marked]: its letter has a little mark, so both are drawn larger, on a bigger white disc */
@Composable
private fun Koi(f: WriteKoi, marked: Boolean, text: Int, stream: WriteStream.Place, long: Float, k: Float, calm: Boolean, onClick: () -> Unit) {
    // Where it is, and how it is turned: a caught koi arcs up out of the water, nose first, and dives back
    var x = f.x; var y = f.y; var turn = 0f
    if (f.leap >= 0) {
        val t = f.leap / LEAP; val peak = stream.surface - 56 * k; val back = stream.surface + 36 * k
        x = f.from.x + f.face * 80 * k * t
        y = if (t < 0.5f) f.from.y + (peak - f.from.y) * (1 - (1 - t * 2) * (1 - t * 2)) else peak + (back - peak) * ((t - 0.5f) * 2) * ((t - 0.5f) * 2)
        turn = -f.face * 38f * (1 - 2 * t)
    } else if (f.blush > 0) turn = 9f * sin(f.blush * 30)
    val tall = long * 0.6f; val u = long / 124f
    val ring = when { f.leap >= 0 -> LessonTheme.correct; f.blush > 0 -> LessonTheme.wrong; else -> Color.White }
    Box(
        Modifier.size(long.dp, tall.dp)
            .graphicsLayer {
                translationX = (x - long / 2) * density; translationY = (y - tall / 2) * density; rotationZ = turn
                alpha = if (f.leap >= 0) min(1f, (1 - f.leap / LEAP) * 4) else 1f
            }
            .semantics { contentDescription = "Koi ${f.find.letter}${f.find.mark}"; onClick { onClick(); true } }
            .drawBehind { WriteStream.koi(this, f.id, f.face, u * density, if (calm) 0f else sin(f.age * 8 + f.id) * 9f) },
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.offset((-f.face * 6 * u).dp, (-0.5f * u).dp).size(((if (marked) 46 else 38) * u).dp).background(Color.White, RoundedCornerShape(50)).border((3 * u).dp, ring, RoundedCornerShape(50)), contentAlignment = Alignment.Center) {
            WriteDiscLetter(f.find.letter, f.find.mark, text * u, (if (marked) 20 else 16) * u, f.find.tint)
        }
    }
}

/** The stream under the koi, and the koi themselves, drawn in code (the plan: iosApp/write-letters/shapes/swim.py). iOS: WriteStream in WriteKoiStep.swift. */
internal object WriteStream {
    /** [surface]: the water line, [lanes]: where the koi swim, [bed]: the top of the sand; all in dp */
    data class Place(val w: Float, val h: Float, val k: Float, val surface: Float, val bed: Float, val lanes: List<Float>)
    fun place(w: Float, h: Float, k: Float): Place {
        val surface = max(64 * k, h * 0.13f); val bed = h - 30 * k
        return Place(w, h, k, surface, bed, listOf(0.2f, 0.5f, 0.8f).map { surface + (bed - surface) * it })
    }

    private val pad = Color(0xFF7DBE6A); private val padEdge = Color(0xFF5E9E50); private val bud = Color(0xFFF4A9C0)
    private val petal = Color(0xFFFBD0DE); private val petalEdge = Color(0xFFE592AE); private val gold = Color(0xFFFFD866)
    private val lilies = listOf(0.2f, 0.8f, 0.5f); private val fiveLilies = listOf(0.12f, 0.88f, 0.5f, 0.31f, 0.69f)

    fun draw(d: DrawScope, p: Place, blooms: List<Float>, clock: Float, splashes: List<Pair<Float, Float>>) = with(d) {
        val u = p.k * density; val sy = p.surface * density; val w = size.width
        drawRect(Color(0xFFDDF0FB), size = Size(w, sy))
        val water = Path().apply {
            moveTo(0f, sy); var x = 0f; val wave = 74 * u
            while (x < w) { quadraticTo(x + wave / 4, sy - 8 * u, x + wave / 2, sy); quadraticTo(x + wave * 3 / 4, sy + 8 * u, x + wave, sy); x += wave }
            lineTo(w, size.height); lineTo(0f, size.height); close()
        }
        drawPath(water, Brush.verticalGradient(listOf(Color(0xFF9AD3EE), Color(0xFF5FA9D6)), sy, size.height))
        // Light lines drifting with the current
        for ((i, ly) in p.lanes.withIndex()) {
            val shift = ((clock * 18 * (if (i == 1) 1 else -1)) % 32) * u
            var x = -32 * u + shift
            while (x < w) { drawLine(Color.White.copy(alpha = 0.16f), Offset(x, (ly + 36 * p.k) * density), Offset(x + 14 * u, (ly + 36 * p.k) * density), 2 * u, StrokeCap.Round); x += 32 * u }
        }
        val bed = p.bed * density
        drawPath(Path().apply { moveTo(0f, bed); quadraticTo(w / 2, bed - 14 * u, w, bed); lineTo(w, size.height); lineTo(0f, size.height); close() }, Color(0xFFF1DFB4))
        for ((fx, r, c) in listOf(Triple(0.24f, 10f, 0xFFD8CDB4), Triple(0.4f, 7f, 0xFFC9BFA6), Triple(0.64f, 12f, 0xFFD8CDB4), Triple(0.8f, 8f, 0xFFC9BFA6)))
            drawOval(Color(c), Offset(w * fx - r * u, bed + 10 * u - r * 0.6f * u), Size(r * 2 * u, r * 1.2f * u))
        // Waterweed, swaying
        for ((fx, phase) in listOf(0.08f to 0f, 0.14f to 1.3f, 0.9f to 2.2f)) {
            val x = w * fx; val sway = sin(clock * 1.4f + phase) * 8 * u
            drawPath(Path().apply { moveTo(x, bed + 14 * u); quadraticTo(x - 10 * u + sway / 2, bed - 30 * u, x + 4 * u + sway, bed - 60 * u); quadraticTo(x + 14 * u + sway, bed - 90 * u, x + sway * 1.4f, bed - 120 * u) }, Color(0xFF6DB36A), style = Stroke(7 * u, cap = StrokeCap.Round))
        }
        // Lily pads on the surface: one opens for each koi caught
        (if (blooms.size > 3) fiveLilies else lilies).forEachIndexed { i, fx ->
            val c = Offset(w * fx, sy - 1 * u); val b = blooms.getOrElse(i) { 0f }
            drawOval(pad, Offset(c.x - 24 * u, c.y - 7 * u), Size(48 * u, 14 * u)); drawOval(padEdge, Offset(c.x - 24 * u, c.y - 7 * u), Size(48 * u, 14 * u), style = Stroke(2 * u))
            val kb = 1 - b.coerceIn(0f, 1f)
            if (kb > 0) drawOval(bud, Offset(c.x - 5 * u * kb, c.y - 16 * u * kb), Size(10 * u * kb, 16 * u * kb))
            if (b > 0) withTransform({ scale(b, b, Offset(c.x, c.y - 4 * u)) }) {
                for (a in listOf(-60f, -30f, 0f, 30f, 60f)) rotate(a, Offset(c.x, c.y - 4 * u)) {
                    val tl = Offset(c.x - 5 * u, c.y - 24 * u); val sz = Size(10 * u, 21 * u)
                    drawOval(petal, tl, sz); drawOval(petalEdge, tl, sz, style = Stroke(1.5f * u))
                }
                drawCircle(gold, 4.5f * u, Offset(c.x, c.y - 5 * u))
            }
        }
        // Where a caught koi dives back in
        for ((x, age) in splashes) {
            val a = age / 0.6f; val cx = x * density
            for ((dx, dy) in listOf(-30f to -10f, -18f to -24f, 0f to -30f, 18f to -24f, 30f to -10f)) {
                val c = Offset(cx + dx * u * (1 + a * 0.6f), sy + (dy * (1 - a) + 30 * a * a) * u)
                drawOval(Color.White.copy(alpha = 1 - a), Offset(c.x - 4 * u, c.y - 6 * u), Size(8 * u, 12 * u))
            }
            drawOval(Color.White.copy(alpha = 0.9f * (1 - a)), Offset(cx - (20 + 30 * a) * u, sy - 4 * u), Size((40 + 60 * a) * u, 8 * u), style = Stroke(2.5f * u))
        }
    }

    private val looks = listOf(Color(0xFFFFFFFF) to Color(0xFFF08A3C), Color(0xFFFFF4E6) to Color(0xFFE85D4A))
    private val fin = Color(0xFFD9702A)

    /** One koi in a 124 x 74 box, [u] px a unit, facing left (or right when [face] is 1); [wag]: the tail's turn in degrees */
    fun koi(d: DrawScope, id: Int, face: Int, u: Float, wag: Float) = with(d) {
        val (body, patch) = looks[id % looks.size]
        val o = Offset(size.width / 2, size.height / 2)
        fun p(x: Float, y: Float) = Offset(o.x + x * u, o.y + y * u)
        fun path(vararg pts: Pair<Char, FloatArray>) = Path().apply {
            for ((c, a) in pts) when (c) { 'M' -> p(a[0], a[1]).let { moveTo(it.x, it.y) }; 'L' -> p(a[0], a[1]).let { lineTo(it.x, it.y) }
                'Q' -> { val q = p(a[0], a[1]); val e = p(a[2], a[3]); quadraticTo(q.x, q.y, e.x, e.y) }; else -> close() }
        }
        withTransform({ scale(-face.toFloat(), 1f, o) }) {
            rotate(wag, p(40f, 0f)) {
                val tail = path('M' to floatArrayOf(40f, 0f), 'L' to floatArrayOf(66f, -20f), 'Q' to floatArrayOf(60f, 0f, 66f, 20f), 'Z' to floatArrayOf())
                drawPath(tail, patch); drawPath(tail, fin, style = Stroke(2 * u))
            }
            val top = path('M' to floatArrayOf(-10f, -20f), 'Q' to floatArrayOf(6f, -36f, 22f, -20f), 'Z' to floatArrayOf())
            drawPath(top, patch); drawPath(top, fin, style = Stroke(2 * u))
            drawOval(body, p(-46f, -23f), Size(92 * u, 46 * u)); drawOval(Color(0xFFE7A877), p(-46f, -23f), Size(92 * u, 46 * u), style = Stroke(2.5f * u))
            drawPath(path('M' to floatArrayOf(-22f, -21f), 'Q' to floatArrayOf(-6f, -8f, -18f, 6f), 'Q' to floatArrayOf(-32f, 0f, -40f, -10f), 'Q' to floatArrayOf(-34f, -18f, -22f, -21f), 'Z' to floatArrayOf()), patch)
            drawPath(path('M' to floatArrayOf(18f, -20f), 'Q' to floatArrayOf(30f, -6f, 40f, -10f), 'Q' to floatArrayOf(36f, -18f, 28f, -22f), 'Z' to floatArrayOf()), patch)
            val belly = path('M' to floatArrayOf(-8f, 18f), 'Q' to floatArrayOf(0f, 30f, 10f, 20f), 'Z' to floatArrayOf())
            drawPath(belly, patch); drawPath(belly, fin, style = Stroke(1.5f * u))
            drawCircle(Color(0xFF2E3350), 3.6f * u, p(-32f, -5f)); drawCircle(Color.White, 1.2f * u, p(-33f, -6.2f))
            drawPath(path('M' to floatArrayOf(-42f, 6f), 'Q' to floatArrayOf(-38f, 9f, -34f, 6f)), Color(0xFF2E3350), style = Stroke(2 * u, cap = StrokeCap.Round))
            drawCircle(Color(0xFFF9B9C8).copy(alpha = 0.8f), 3.4f * u, p(-27f, 4f))
        }
    }
}
