package com.alifba.alifba.presenation.write

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/** What floats or swims by. [mark]: the little mark on it, if any, in its own colour, [tint]. [clip]: said when it is found. */
data class WriteFind(val letter: String, val mark: String, val tint: Color, val clip: String, val right: Boolean)

/** What to pop or catch: one letter among its look-alikes, or any letter with this mark */
sealed interface WriteHunt {
    val name: String
    val look: String?
    fun clip(line: String): String
    /** What its button says beside "Find every" */
    val button get() = name.lowercase()
    /** Two letters need a bigger tag */
    val wide get() = false
    /** How many koi to catch: a joined letter has more shapes to spot */
    val koi get() = 3
    /** The nth to come. [order]: for a letter, 0 is the right one and 1 to 3 its look-alikes; a mark's lesson has its own list. */
    fun find(n: Int, order: List<Int>): WriteFind
    /** The nth right one, and the nth that isn't: a play page (WritePlay) says which it wants next */
    fun right(n: Int): WriteFind
    fun wrong(n: Int): WriteFind

    class Letter(val letter: WriteLetter) : WriteHunt {
        override val name get() = letter.name
        override val look get() = letter.look
        override fun clip(line: String) = letter.clip(line)
        override fun find(n: Int, order: List<Int>): WriteFind {
            val which = order[n % order.size]
            return WriteFind(if (which == 0) letter.letter else letter.lookalikes[(which - 1) % letter.lookalikes.size], "", LessonTheme.ink, letter.letterClip, which == 0)
        }
        override fun right(n: Int) = find(0, listOf(0))
        override fun wrong(n: Int) = find(n, listOf(1, 2, 3))
    }

    class Mark(val book: WriteBook, val mark: WriteMark, override val look: String, val pop: List<WriteMarkPop>) : WriteHunt {
        override val name get() = mark.name
        override fun clip(line: String) = mark.clip(line)
        override fun find(n: Int, order: List<Int>): WriteFind {
            val next = pop[n % pop.size]; val l = book.letter(next.letter)
            return WriteFind(l.letter, next.mark, book.marks.firstOrNull { it.mark == next.mark }?.tint ?: LessonTheme.ink, mark.clip(l), next.mark == mark.mark)
        }
        private val sides = pop.indices.partition { pop[it].mark == mark.mark }
        override fun right(n: Int) = find(sides.first[n % sides.first.size], emptyList())
        override fun wrong(n: Int) = find(sides.second[n % sides.second.size], emptyList())
    }

    class Join(val book: WriteBook, val hero: WriteLetter, override val look: String, val pop: List<WriteForm>) : WriteHunt {
        override val name get() = hero.name
        override val koi get() = 5
        override fun clip(line: String) = hero.clip(line)
        override fun find(n: Int, order: List<Int>): WriteFind {
            val next = pop[n % pop.size]
            return WriteFind(next.text(book), "", LessonTheme.ink, book.letter(next.letter).letterClip, next.letter == hero.order)
        }
        // Each shape in turn, so three of them show the letter at the start, in the middle and at the end
        private val sides = pop.indices.partition { pop[it].letter == hero.order }
        override fun right(n: Int) = find(sides.first[n % sides.first.size], emptyList())
        override fun wrong(n: Int) = find(sides.second[n % sides.second.size], emptyList())
    }

    class Sound(val book: WriteBook, val lesson: WriteSoundLesson) : WriteHunt {
        override val name get() = lesson.name.lowercase()
        override val button get() = lesson.say
        override val wide get() = true
        override val look get() = lesson.look
        override fun clip(line: String) = lesson.clip(line)
        override fun find(n: Int, order: List<Int>): WriteFind {
            val next = lesson.pop[n % lesson.pop.size]
            return WriteFind(next.text(book), "", LessonTheme.ink, next.clip(book), next.long == lesson.long)
        }
        private val sides = lesson.pop.indices.partition { lesson.pop[it].long == lesson.long }
        override fun right(n: Int) = find(sides.first[n % sides.first.size], emptyList())
        override fun wrong(n: Int) = find(sides.second[n % sides.second.size], emptyList())
    }

    /** Any sound with a long letter, among short ones */
    class Sounds(val book: WriteBook, override val look: String, val pop: List<WriteSound>) : WriteHunt {
        override val name get() = "long sound"
        override val wide get() = true
        override fun clip(line: String) = "long-$line"
        override fun find(n: Int, order: List<Int>): WriteFind {
            val next = pop[n % pop.size]
            return WriteFind(next.text(book), "", LessonTheme.ink, next.clip(book), next.long != null)
        }
        private val sides = pop.indices.partition { pop[it].long != null }
        override fun right(n: Int) = find(sides.first[n % sides.first.size], emptyList())
        override fun wrong(n: Int) = find(sides.second[n % sides.second.size], emptyList())
    }
}

/** Any letter with Shadda, or with a doubled mark */
class WriteDoubleHunt(val book: WriteBook, val lesson: WriteDoubleLesson) : WriteHunt {
    override val name get() = lesson.name
    override val button get() = lesson.button.say
    override val wide get() = true
    override val look get() = lesson.look
    override fun clip(line: String) = if (line == "name") lesson.button.clip else lesson.clip(line)
    override fun find(n: Int, order: List<Int>): WriteFind {
        val next = lesson.pop[n % lesson.pop.size]
        return WriteFind(next.text(book), "", LessonTheme.ink, next.clip(book), lesson.wants(next))
    }
    private val sides = lesson.pop.indices.partition { lesson.wants(lesson.pop[it]) }
    override fun right(n: Int) = find(sides.first[n % sides.first.size], emptyList())
    override fun wrong(n: Int) = find(sides.second[n % sides.second.size], emptyList())
}

/** A little word, or tied Taa: a game page of unit 9 */
class WriteFirstHunt(val page: WriteFirstPage) : WriteHunt {
    override val name get() = page.button?.say.orEmpty()
    override val wide get() = true
    override val look get() = page.big.ifEmpty { null }
    /** A bubbles page says its own line first */
    override fun clip(line: String) = if (line == "pop") page.line else page.button?.clip.orEmpty()
    override fun find(n: Int, order: List<Int>): WriteFind { val next = page.pop[n % page.pop.size]; return WriteFind(next.bare, "", LessonTheme.ink, next.clip.orEmpty(), next.right == true) }
    private val sides = page.pop.indices.partition { page.pop[it].right == true }
    override fun right(n: Int) = find(sides.first[n % sides.first.size], emptyList())
    override fun wrong(n: Int) = find(sides.second[n % sides.second.size], emptyList())
}

/** Beside "Pop every" and "Catch every" */

@Composable
fun WriteHuntSign(hunt: WriteHunt, k: Float, modifier: Modifier = Modifier, tint: Color = LessonTheme.primary) = Box(modifier.padding(start = (10 * k).dp)) {
    when (hunt) {
        is WriteHunt.Letter -> WriteArabic(hunt.letter.letter, 44 * k, tint)
        is WriteHunt.Join -> WriteArabic(hunt.hero.letter, 44 * k, tint)
        is WriteHunt.Sound -> WriteArabic(hunt.lesson.badge(hunt.book, Color(0xFFA3A9C6), tint), 46 * k)
        is WriteHunt.Sounds -> Text("long", style = writeBold(24 * k, tint))
        is WriteFirstHunt -> hunt.page.hero?.let { WriteArabic(it.bare, 44 * k, tint) }
        is WriteDoubleHunt -> WriteSignRing(hunt.book, hunt.lesson.sign, Modifier.size((56 * k).dp).semantics { contentDescription = hunt.name })
        is WriteHunt.Mark -> WriteMarkRing(hunt.mark, Modifier.size((56 * k).dp).semantics { contentDescription = hunt.name })
    }
}

/** In dp. [blush]: seconds left of a wrong bubble's blush. */
private data class WriteBubble(val id: Int, val find: WriteFind, val x: Float, val y: Float, val vx: Float, val vy: Float, val sway: Float, val age: Float = 0f, val blush: Float = 0f)

private const val NEED = 3
/** The right letter, then look-alikes, so one to pop is never far away */
private val order = listOf(0, 1, 2, 0, 1, 0, 3, 2, 0, 3)

/** A ring spreading on the pond where a bubble left the water. In dp; [age] in seconds. */
private data class WriteRipple(val id: Int, val x: Float, val age: Float = 0f)

/**
 * Bubbles with letters in them rise out of a garden pond; the child pops three with the right one, and each pop opens a water
 * lily. No clock and no losing: a wrong bubble blushes and floats on. iOS: WriteBubblesStep.swift.
 */
@Composable
fun WriteBubblesStep(hunt: WriteHunt, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val context = LocalContext.current; val calm = rememberCalm(); val scope = rememberCoroutineScope()
    val done by rememberUpdatedState(onDone)
    var bubbles by remember { mutableStateOf(emptyList<WriteBubble>()) }
    var popped by remember { mutableStateOf(emptyList<Pair<WriteBubble, Offset>>()) }
    var ripples by remember { mutableStateOf(emptyList<WriteRipple>()) }
    var count by remember { mutableIntStateOf(0) }
    // Whole words need more room than letters
    val words = hunt is WriteFirstHunt; val side = (if (words) 98 else 86) * k
    val blooms = (0 until NEED).map { i -> animateFloatAsState(if (count > i) 1f else 0f, if (calm) tween(250) else spring(0.45f, 260f), label = "bloom$i").value }

    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy((6 * k).dp)) {
        WriteHuntHeader(hunt, "Pop every", "$count of $NEED popped")
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val w = maxWidth.value; val h = maxHeight.value
            val pond = WritePond.place(w, h)
            fun step(b: WriteBubble, all: List<WriteBubble>, dt: Float): WriteBubble {
                val age = b.age + dt; val edge = side / 2 + 4
                var x = b.x + (b.vx + sin(age * 2 + b.sway) * 34 * k) * dt; var vx = b.vx
                if (x < edge) { x = edge; vx = abs(vx) }
                if (x > w - edge) { x = w - edge; vx = -abs(vx) }
                val y = b.y - b.vy * dt * (if (b.blush > 0) 0.35f else 1f)
                // A pair that touch drift apart, faster the more one covers the other, so no letter or mark stays hidden
                if (age > 0.5f) for (o in all) if (o.id != b.id) {
                    val deep = 1 - hypot(o.x - x, o.y - y) / (side * 0.96f)
                    if (deep > 0) x += (if (x < o.x) -1 else 1) * (46 + 220 * deep) * k * dt
                }
                return b.copy(x = x, y = y, vx = vx, age = age, blush = max(0f, b.blush - dt))
            }
            fun tap(p: Offset) {
                if (count >= NEED) return
                val hit = bubbles.map { it to (Offset(it.x, it.y) - p).getDistance() }.filter { it.second < side * 0.62f }.minByOrNull { it.second }?.first ?: return
                if (!hit.find.right) {
                    if (hit.blush == 0f) { bubbles = bubbles.map { if (it.id == hit.id) it.copy(blush = 0.5f) else it }; SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Miss) }
                    return
                }
                bubbles = bubbles.filter { it.id != hit.id }
                count++
                SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Pop); WriteSounds.say(hit.find.clip)
                val gone = hit to Offset(hit.x, hit.y)
                popped = popped + gone
                val last = count == NEED
                scope.launch { delay(850); popped = popped - gone; if (last) { delay(50); done() } }
            }
            LaunchedEffect(w, h) {
                var made = (bubbles.maxOfOrNull { it.id } ?: -1) + 1
                fun blow(): WriteBubble {
                    // Out of the open water, between the lily pads
                    val x = pond.x(70f + Random.nextFloat() * 150f)
                    return WriteBubble(made, hunt.find(made++, order), x, pond.y(WritePond.WATER), (Random.nextFloat() - 0.5f) * 170 * k, (44 + Random.nextFloat() * 18) * k * (if (calm) 0.7f else 1f), Random.nextFloat() * 6)
                }
                if (made == 0) {
                    WriteSounds.say(hunt.clip("pop"))
                    // A few are already in the air
                    val start = mutableListOf<WriteBubble>()
                    for (i in 4 downTo 0) { var b = blow(); repeat(((0.6f + i * 1.2f) * 30).toInt()) { b = step(b, start, 1 / 30f) }; start += b }
                    bubbles = start
                }
                var next = 0.7f; var last = 0L
                while (true) withFrameNanos { now ->
                    val dt = if (last == 0L) 0f else ((now - last) / 1e9f).coerceAtMost(0.05f)
                    last = now; next -= dt
                    var all = bubbles
                    if (next <= 0 && count < NEED) { val b = blow(); all = all + b; if (!calm) ripples = ripples + WriteRipple(b.id, b.x); next = 1.2f }
                    bubbles = all.map { step(it, all, dt) }.filter { it.y > -side * 0.2f }
                    if (ripples.isNotEmpty()) ripples = ripples.map { it.copy(age = it.age + dt) }.filter { it.age < WritePond.RIPPLE }
                }
            }
            Box(Modifier.fillMaxSize().pointerInput(w, h) { awaitEachGesture { val d = awaitFirstDown(); d.consume(); tap(Offset(d.position.x / density, d.position.y / density)) } }) {
                Canvas(Modifier.fillMaxSize()) { WritePond.draw(this, pond, blooms, ripples.map { it.x to it.age }) }
                for (b in bubbles) key(b.id) { Bubble(b, side, k, words) { tap(Offset(b.x, b.y)) } }
                for ((b, at) in popped) key("pop${b.id}") {
                    Box(Modifier.offset((at.x - 90 * k).dp, (at.y - 90 * k).dp).size((180 * k).dp), contentAlignment = Alignment.Center) {
                        WriteBurst(Modifier.fillMaxSize(), 74 * k)
                        WriteArabic(b.find.letter + b.find.mark, (if (words) 40 else 52) * k, LessonTheme.correct)
                    }
                }
            }
        }
    }
}

@Composable
private fun Bubble(b: WriteBubble, side: Float, k: Float, word: Boolean, onClick: () -> Unit) {
    val red = b.blush > 0
    Box(
        Modifier.size(side.dp)
            .graphicsLayer {
                translationX = (b.x - side / 2 + if (red) 6 * sin(b.blush * 40) else 0f) * density; translationY = (b.y - side / 2) * density
                val grow = min(1f, 0.25f + b.age * 1.6f); scaleX = grow; scaleY = grow
                alpha = ((b.y + side * 0.2f) / (side * 0.7f)).coerceIn(0f, 1f)
            }
            .semantics { contentDescription = "Bubble ${b.find.letter}${b.find.mark}"; onClick { onClick(); true } }
            .drawBehind {
                val r = size.width / 2
                drawCircle(Brush.radialGradient(if (red) listOf(Color(0xFFFFF1F2), Color(0xFFFBC4C7)) else listOf(Color(0xFFF4FCFF), Color(0xFFB9E4F8)), Offset(size.width * 0.34f, size.height * 0.3f), size.width * 0.72f), r)
                drawCircle(if (red) LessonTheme.wrong else Color.White, r, style = Stroke(2.5.dp.toPx()))
                val c = center + Offset(-size.width * 0.25f, -size.height * 0.29f); val glint = Size(size.width * 0.2f, size.height * 0.11f)
                rotate(-38f, c) { drawOval(Color.White.copy(alpha = 0.9f), Offset(c.x - glint.width / 2, c.y - glint.height / 2), glint) }
            },
        contentAlignment = Alignment.Center
    ) {
        if (word) WriteFirstLine(androidx.compose.ui.text.AnnotatedString(b.find.letter, androidx.compose.ui.text.SpanStyle(LessonTheme.ink)), 31 * k, Modifier.width((side * 0.84f).dp))
        else WriteMarked(b.find.letter, b.find.mark, (if (SHADDA in b.find.letter) 34 else if (b.find.mark.isEmpty()) 42 else 38) * k, b.find.tint)
    }
}

/**
 * The garden pond at the foot of the bubbles page, drawn in a 294 x 210 box (the plan in iosApp/write-letters/shapes/pond.py)
 * scaled to fit and set on the bottom edge; the grass runs the full width. iOS: WritePond in WriteBubblesStep.swift.
 */
internal object WritePond {
    const val WATER = 128f
    const val RIPPLE = 1.1f
    /** Where the 294 x 210 box sits, in dp */
    data class Place(val w: Float, val left: Float, val top: Float, val s: Float) {
        fun x(u: Float) = left + u * s
        fun y(u: Float) = top + u * s
    }
    fun place(w: Float, h: Float): Place { val s = min(w / 294f, h * 0.42f / 210f); return Place(w, (w - 294 * s) / 2, h - 210 * s, s) }

    private val grass = Color(0xFF9CCB7E); private val rim = Color(0xFF6FB4DC); private val rimEdge = Color(0xFF5A9CC6); private val water = Color(0xFF8ACAEB)
    private val pad = Color(0xFF7DBE6A); private val padEdge = Color(0xFF5E9E50); private val bud = Color(0xFFF4A9C0); private val budEdge = Color(0xFFD97E9B)
    private val petal = Color(0xFFFBD0DE); private val petalEdge = Color(0xFFE592AE); private val gold = Color(0xFFFFD866)
    private val lilies = listOf(Triple(64f, 128f, 30f) to -40f, Triple(222f, 140f, 27f) to 200f, Triple(140f, 164f, 22f) to -80f)

    fun draw(d: DrawScope, p: Place, blooms: List<Float>, ripples: List<Pair<Float, Float>>) = with(d) {
        val u = p.s * density
        fun o(x: Float, y: Float) = Offset(p.x(x) * density, p.y(y) * density)
        fun oval(cx: Float, cy: Float, rx: Float, ry: Float, c: Color, stroke: Float = 0f) {
            val tl = o(cx - rx, cy - ry); val sz = Size(rx * 2 * u, ry * 2 * u)
            if (stroke > 0) drawOval(c, tl, sz, style = Stroke(stroke * u)) else drawOval(c, tl, sz)
        }
        // Grass, across the whole width
        val top = p.y(70f) * density
        drawPath(Path().apply { moveTo(0f, top); quadraticTo(size.width / 2, p.y(50f) * density, size.width, top); lineTo(size.width, size.height); lineTo(0f, size.height); close() }, grass)
        // and past the page, to the sides of a tablet and under the navigation bar
        val far = 600 * density; val low = size.height - top + 80 * density
        drawRect(grass, Offset(-far, top), Size(far + 1, low)); drawRect(grass, Offset(size.width - 1, top), Size(far, low)); drawRect(grass, Offset(0f, size.height - 1), Size(size.width, 80 * density + 1))
        oval(147f, 136f, 142f, 58f, rim); oval(147f, 136f, 142f, 58f, rimEdge, 3f); oval(147f, 128f, 128f, 44f, water)
        for ((x, y, w) in listOf(Triple(60f, 126f, 28f), Triple(180f, 150f, 28f), Triple(118f, 108f, 24f)))
            drawPath(Path().apply { moveTo(o(x, y).x, o(x, y).y); quadraticTo(o(x + w / 2, y - 6).x, o(x + w / 2, y - 6).y, o(x + w, y).x, o(x + w, y).y) }, Color.White.copy(alpha = 0.7f), style = Stroke(2.5f * u, cap = StrokeCap.Round))
        for ((x, age) in ripples) {
            val a = age / RIPPLE; val cx = (x - p.left) / p.s
            for ((r0, grow, alpha) in listOf(Triple(10f, 30f, 0.9f), Triple(4f, 18f, 0.6f))) { val r = r0 + grow * a; oval(cx, WATER + 14, r, r * 0.32f, Color.White.copy(alpha = alpha * (1 - a)), 2.5f) }
        }
        lilies.forEachIndexed { i, (l, turn) ->
            val (x, y, r) = l; val b = blooms.getOrElse(i) { 0f }
            // A round pad with a notch, seen from the side
            val c = o(x, y)
            withTransform({ translate(c.x, c.y); scale(1f, 0.45f, Offset.Zero) }) {
                val rr = r * u
                drawArc(pad, turn + 16, 328f, true, Offset(-rr, -rr), Size(rr * 2, rr * 2))
                drawArc(padEdge, turn + 16, 328f, true, Offset(-rr, -rr), Size(rr * 2, rr * 2), style = Stroke(2.5f * u))
            }
            val fx = x + 2; val fy = y - 2
            // The bud shrinks away as the flower opens over it
            if (b < 1f) { val k = 1 - b.coerceIn(0f, 1f); oval(fx, fy - 8, 6 * k, 10 * k, bud); oval(fx, fy - 8, 6 * k, 10 * k, budEdge, 1.5f * k) }
            if (b > 0f) {
                val pivot = o(fx, fy - 2)
                withTransform({ scale(b, b, pivot) }) {
                    for (a in listOf(-60f, -30f, 0f, 30f, 60f)) rotate(a, pivot) {
                        val tl = o(fx - 5.5f, fy - 24f); val sz = Size(11 * u, 24 * u)
                        drawOval(petal, tl, sz); drawOval(petalEdge, tl, sz, style = Stroke(1.5f * u))
                    }
                    drawCircle(gold, 5 * u, o(fx, fy - 3))
                }
            }
        }
        for ((x, bend, tip) in listOf(Triple(246f, 4f, 22f), Triple(258f, -3f, 30f), Triple(268f, 6f, 40f))) {
            drawPath(Path().apply { moveTo(o(x, 96f).x, o(x, 96f).y); quadraticTo(o(x + bend, 40f).x, o(x + bend, 40f).y, o(x + bend * 1.4f, tip).x, o(x + bend * 1.4f, tip).y) }, padEdge, style = Stroke(3.5f * u, cap = StrokeCap.Round))
            drawRoundRect(Color(0xFF9B6B43), o(x + bend * 1.4f - 4, tip), Size(8 * u, 22 * u), CornerRadius(4 * u))
        }
        for ((x, y, r) in listOf(Triple(22f, 96f, 11f), Triple(40f, 92f, 7f), Triple(278f, 108f, 10f), Triple(6f, 150f, 9f), Triple(288f, 170f, 8f))) {
            oval(x, y, r, r * 0.62f, Color(0xFFC9C6BC)); oval(x, y, r, r * 0.62f, Color(0xFFA9A69C), 1.5f)
        }
        for ((x, y, c) in listOf(Triple(14f, 196f, 0xFFB79BE3), Triple(34f, 202f, 0xFFF6D35B), Triple(262f, 198f, 0xFFF6D35B), Triple(280f, 192f, 0xFFB79BE3), Triple(150f, 204f, 0xFFF49BB6))) {
            drawCircle(Color(c), 6 * u, o(x, y)); drawCircle(gold, 2.4f * u, o(x, y))
        }
    }
}
