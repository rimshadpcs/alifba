package com.alifba.alifba.presenation.write

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.alifba.alifba.R
import com.alifba.alifba.ui_components.dialogs.ParentGate
import com.alifba.alifba.ui_components.widgets.LessonCircleButton
import com.alifba.alifba.ui_components.widgets.LessonPrimaryButton
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/*
 * The "First words" review chest, the end of unit 9 and of the whole Write tab: the garden's balloon for a progress bar, an elephant that crosses a river on the words of a sentence, the balloon
 * that flies the cat past every letter to the last chest, the end of everything, and a page to keep. Its other questions are pages of the lessons (WriteWhichStep, WriteSoundFitsStep,
 * WriteBubblesStep, WriteJoinWholeStep). The plan: iosApp/write-letters/shapes/words_chest.py. iOS: WriteFirstReview.swift.
 */

private fun ease(t: Float): Float { val x = t.coerceIn(0f, 1f); return x * x * (3 - 2 * x) }
/** 0 to 1 with a little overshoot */
private fun bounce(t: Float): Float { val x = t.coerceIn(0f, 1f) - 1; return 1 + 3.2f * x * x * x + 2.2f * x * x }
private fun blend(a: Float, b: Float, t: Float) = a + (b - a) * t
/** Its middle at [p] on the stage, this big in the stage's own numbers */
private fun Modifier.standing(t: WriteStageAt, p: Offset, w: Float, h: Float) = offset(t.x(p.x - w / 2), t.y(p.y - h / 2)).size((w * t.s).dp, (h * t.s).dp)

// ---- The balloon

private var balloon: ImageBitmap? = null
/** The one that flies over the garden once this chest is open */
@Composable
internal fun rememberBalloon(): ImageBitmap? {
    val context = LocalContext.current.applicationContext
    return remember { balloon ?: runCatching { context.assets.open("garden/garden_balloon.webp").use { BitmapFactory.decodeStream(it) }.asImageBitmap() }.getOrNull()?.also { balloon = it } }
}

/** [at]: the middle of its basket's floor. [tall] in pixels. [art]: with it, the cat looks out over the basket's edge. */
internal fun DrawScope.writeBalloon(image: ImageBitmap, at: Offset, tall: Float, turn: Float = 0f, art: WriteArt? = null) {
    val s = tall / image.height; val corner = Offset(-image.width / 2f, -image.height.toFloat())
    withTransform({ translate(at.x, at.y); rotate(turn, Offset.Zero); scale(s, s, Offset.Zero) }) {
        drawImage(image, corner)
        if (art != null) {
            val u = image.height / 351f
            art.paint(this, WriteCel.art("kitty_box", 0f, -18 * u, 1.05f * u), 0f)
            clipRect(corner.x, -54 * u, -corner.x, 0f) { drawImage(image, corner) }
        }
    }
}

/** The lesson's top bar for this chest: each question gives the balloon more air */
@Composable
fun WriteBalloonHeader(done: Int, showBack: Boolean, onBack: () -> Unit, onClose: () -> Unit) {
    val k = LessonTheme.scale(); val image = rememberBalloon(); val gone by animateFloatAsState(done.toFloat(), spring(0.6f, 80f), label = "balloon")
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        LessonCircleButton(iconRes = R.drawable.backarrow, contentDescription = "Previous Segment", hidden = !showBack, onClick = onBack)
        Canvas(Modifier.weight(1f).padding(horizontal = 12.dp).height((44 * k).dp).semantics { contentDescription = "$done questions done" }) {
            // The plan's own numbers: a bar 196 wide, with the balloon standing on it
            val s = min(size.width / 196, size.height / 42); val y = size.height - 5 * s; val x = 14 * s + gone * (size.width - 43 * s) / 6
            drawLine(LessonTheme.line, Offset(4 * s, y), Offset(size.width - 4 * s, y), 6 * s, StrokeCap.Round)
            drawLine(WriteTheme.gold, Offset(4 * s, y), Offset(max(4 * s, x), y), 6 * s, StrokeCap.Round)
            if (image != null) writeBalloon(image, Offset(x, y - s), (24 + gone * 2.6f) * s)
        }
        LessonCircleButton(iconRes = R.drawable.close, contentDescription = "Cancel Session", onClick = onClose)
    }
}

// ---- Hop to the house!

/** Three words, tapped in order from the right. Each becomes a stone in the river, and the elephant hops on: then into the house, onto it, or under a ladder. */
class WriteHopPlay(page: WriteFirstPage, calm: Boolean) : WritePlay(WriteFirstHunt(page), calm) {
    /** A place to stand, and how big the elephant is there */
    private class Spot(val at: Offset, val size: Float)

    val says = page.says
    private var now = 0
    /** How many words lie in the river, and the seconds since each fell in */
    var on = 0; private set
    val laid = floatArrayOf(0f, 0f, 0f)
    val red = floatArrayOf(0f, 0f, 0f)
    private var came = 0f
    /** Seconds since it got there, or -1 */
    private var home = -1f
    private var from = Spot(Offset.Zero, 1f)
    private val way = ArrayDeque<Spot>()
    /** Seconds into this hop, and since the last landing */
    private var hop = 0f
    private var landed = 9f

    val trip get() = says[min(now, says.lastIndex)]
    fun stone(i: Int) = Offset(floatArrayOf(240f, 148f, 56f)[i], h - if (i == 1) 218 else 230)
    /** The tiles never lie in the sentence's own order */
    fun tile(i: Int) = Offset(floatArrayOf(240f, 147f, 54f)[ORDERS[now % ORDERS.size][i]], h - 67)
    private val start get() = Spot(Offset(264f, h - 104), 0.82f)
    private val ground get() = h - 291
    private val end get() = when (trip.picture) { "on" -> Spot(Offset(74f, ground - 82), 0.72f); "under" -> Spot(Offset(76f, ground), 0.57f); else -> Spot(Offset(70f, ground + 4), 0.66f) }

    override fun begin() { from = start }
    override fun step(dt: Float) {
        came += dt; landed += dt
        for (i in 0..2) { red[i] = max(0f, red[i] - dt); if (i < on) laid[i] += dt }
        // A quick finger can lay all three at once: it hops after them, a little faster
        way.firstOrNull()?.let { to ->
            hop += dt * (if (way.size > 2) 1.4f else 1f)
            if (hop >= HOP) {
                from = to; way.removeFirst(); hop = 0f; landed = 0f
                if (way.isEmpty() && on == 3) arrive() else tell(Event.Sound(WriteSounds.Effect.Snap))
            }
        }
        if (home >= 0) { home += dt; if (home > STAY && count < says.size) next() }
    }

    private fun arrive() {
        home = 0f; count++; tell(Event.Right("", from.at + Offset(0f, -34f))); tell(Event.Sound(WriteSounds.Effect.Done)); tell(Event.Say(listOf(trip.clip, trip.meansClip)))
        if (count == says.size) finish(4.8f)
    }
    private fun next() { now++; on = 0; laid.fill(0f); red.fill(0f); home = -1f; came = 0f; from = start; tell(Event.Say(listOf(trip.clip))) }

    override fun down(p: Offset) {
        // It is there: a tap goes straight on to the next trip
        if (home > 0.9f && count < says.size) { next(); return }
        (on..2).firstOrNull { abs(p.x - tile(it).x) < 47 && abs(p.y - tile(it).y) < 40 }?.let(::choose)
    }
    override fun choose(id: Int) {
        if (home >= 0 || id < on || id > 2) return
        if (id != on) { red[id] = 0.7f; tell(Event.Wrong); return }
        laid[id] = 0f; on++; way.addLast(Spot(stone(id) + Offset(0f, 12f), 0.9f)); if (on == 3) way.addLast(end)
        tell(Event.Touch); tell(Event.Sound(WriteSounds.Effect.Pop)); tell(Event.Say(listOf(trip.words[id].clip.orEmpty())))
    }
    override fun hint(): Pair<Offset, Offset>? = if (home >= 0 || on > 2) null else (tile(on) + Offset(10f, 16f)).let { it to it }

    override fun tags() = emptyList<WriteTag>()
    override fun cels() = buildList {
        add(WriteCel.art("sun_top")); add(WriteCel.art("river_low", 0f, h))
        add(WriteCel.art("home_" + trip.picture, if (trip.picture == "under") 76f else 70f, ground, if (trip.picture == "under") 0.86f else 1.08f))
        for (i in 0 until on) {
            val p = stone(i); val t = laid[i]
            if (!calm && t < 0.7f) add(WriteCel(WriteCel.Shape.Art("river_ring"), p.x, p.y + 40, 1 + 0.5f * t, 1 + 0.5f * t, alpha = 0.8f * (1 - t / 0.7f)))
            add(WriteCel.art("stone", p.x, p.y + 5 * max(0f, 1 - t / 0.25f), bounce(t / 0.35f)))
        }
        val to = way.firstOrNull(); val t = if (to == null) 0f else min(1f, hop / HOP)
        val at = if (to == null) from.at else from.at + (to.at - from.at) * t; val big = if (to == null) from.size else blend(from.size, to.size, t)
        // It springs off, and lands with a little squash. A new trip: it walks in from the right.
        val dip = if (to != null || landed > 0.3f || calm) 0f else 0.14f * sin(landed / 0.3f * PI.toFloat()); val walk = 130 * (1 - ease(came / 0.6f)); val step = if (walk > 1) abs(sin(came * 16)) * 4 else 0f
        add(WriteCel(WriteCel.Shape.Art("elephant"), at.x + walk, at.y - sin(t * PI.toFloat()) * 58 - step, big * (1 + dip), big * (1 - dip), if (to == null) 0f else -7 * sin(t * PI.toFloat() * 2)))
    }

    companion object { const val HOP = 0.46f; const val STAY = 4.8f; private val ORDERS = listOf(intArrayOf(1, 0, 2), intArrayOf(2, 1, 0), intArrayOf(0, 2, 1)) }
}

@Composable
fun WriteHopStep(page: WriteFirstPage, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val calm = rememberCalm(); val play = remember { WriteHopPlay(page, calm) }; val clock = remember { mutableFloatStateOf(0f) }
    val trip by remember { derivedStateOf { clock.floatValue.let { play.trip } } }; val count by remember { derivedStateOf { clock.floatValue.let { play.count } } }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy((6 * k).dp)) {
        WriteGameHeader(page.title, "Hear it", trip.clip, "$count of ${play.says.size} trips", page.big)
        WriteStageView(play, clock, true, page.line, Modifier.weight(1f), onDone, play.says.firstOrNull()?.clip.orEmpty()) { t ->
            // Reading the clock draws this again with the game
            clock.floatValue
            val s = t.s; val words = play.trip.words
            fun Modifier.dashes(corner: Float) = drawBehind {
                val c = CornerRadius(corner * s * density); drawRoundRect(Color.White.copy(alpha = 0.33f), cornerRadius = c)
                drawRoundRect(Color.White, cornerRadius = c, style = Stroke(2.8f * s * density, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8 * s * density, 7 * s * density))))
            }
            for (i in 0..2) key("stone$i") {
                val place = Modifier.standing(t, play.stone(i) + Offset(0f, 22f), 84f, 44f)
                if (i < play.on) Box(place.graphicsLayer { scaleX = bounce(play.laid[i] / 0.35f); scaleY = scaleX }.padding(horizontal = (4 * s).dp).clearAndSetSemantics { }, contentAlignment = Alignment.Center) { WriteFirstLine(words[i].word(), 27 * s, Modifier.fillMaxWidth().offset(y = (3 * s).dp)) }
                else Box(place.dashes(20f))
                if (i < play.on) Box(Modifier.standing(t, play.tile(i), 86f, 58f).dashes(18f))
            }
            for (i in play.on..2) key("word$i") {
                val shape = RoundedCornerShape((18 * s).dp); val shake = if (play.red[i] > 0) 6 * sin(play.red[i] * 38) else 0f
                Box(
                    Modifier.standing(t, play.tile(i) + Offset(shake, 0f), 86f, 58f).drawBehind { drawRoundRect(LessonTheme.lineEdge, Offset(0f, 5 * s * density), size, CornerRadius(18 * s * density)) }
                        .background(Color.White, shape).border((2.5f * s).dp, if (play.red[i] > 0) LessonTheme.wrong else LessonTheme.line, shape)
                        .clearAndSetSemantics { contentDescription = words[i].say.orEmpty(); onClick { play.choose(i); true } }.padding(horizontal = (6 * s).dp),
                    contentAlignment = Alignment.Center
                ) { WriteFirstLine(words[i].word(), 29 * s, Modifier.fillMaxWidth()) }
            }
        }
    }
}

// ---- Up, up, up!

/**
 * The balloon goes up one screen with each tap: past the letters, the marks and their words, to the chest on its cloud. Taps are never lost, so there is no waiting.
 * [sky]: what it flies past, a screen each, and last the words around the chest. Places are the plan's, on a stage 500 tall.
 */
class WriteUpPlay(sky: List<List<String>>, calm: Boolean) : WritePlay(WriteFirstHunt(WriteFirstPage("up")), calm) {
    class Thing(val text: String, val level: Int, val x: Float, val y: Float)
    val things: List<Thing> = sky.flatMapIndexed { level, list ->
        list.mapIndexed { i, text ->
            val (x, y) = when (level) {
                // From the bottom up, and each row from the right
                0 -> floatArrayOf(272f, 230f, 64f, 22f)[i % 4] to 440f - 54 * (i / 4)
                1 -> if (i < 6) (if (i % 2 == 0) 254f else 40f) to 420f - 96 * (i / 2) else (if (i == 6) 194f else 100f) to 140f
                2 -> if (i < 6) (if (i % 2 == 0) 250f else 44f) to 420f - 96 * (i / 2) else (if (i == 6) 198f else 96f) to 140f
                else -> listOf(48f to 120f, 250f to 146f, 150f to 100f, 256f to 232f, 212f to 186f)[i % 5]
            }
            Thing(text, level, x, y)
        }
    }

    /** How many screens up it is, and where this rise began and goes to */
    var up = 0f; private set
    private var from = 0f
    private var rise = -1f
    private var there = false
    /** Seconds since the chest was tapped, or -1 */
    var open = -1f; private set

    val u get() = h / 500
    fun y(t: Thing) = (t.y + (up - t.level) * 500) * u
    /** A light climbs with it, from the bottom of each screen to the top */
    fun lit(t: Thing) = t.level > 2 || up > t.level + 0.02f && y(t) > blend(h * 1.05f, h * 0.3f, (up - t.level) / 0.55f)
    val evening get() = ease(up - (TOP - 1))
    private val sway get() = if (calm || up <= 0) 0f else 1f
    val basket: Offset get() = Offset(blend(147f, 86f, evening), blend(478f, blend(408f, 420f, evening), ease(up / 0.35f)) * u + 3 * sway * sin(clock * 2))
    val tall get() = blend(156f, 250f, evening) * u
    val turn get() = 3 * sway * sin(clock * 1.5f)
    val chest get() = Offset(218f, (384 + (up - TOP) * 500) * u)

    override fun begin() {}
    override fun step(dt: Float) {
        if (rise >= 0) {
            rise += dt; val time = if (calm) 2f else 1.7f; up = blend(from, count.toFloat(), ease(rise / time))
            if (rise >= time) rise = -1f
        }
        if (!there && up > TOP - 0.06f) { there = true; tell(Event.Say(listOf("last-chest"))) }
        if (open >= 0) {
            val was = open; open += dt
            if (was < SHAKE && open >= SHAKE) { tell(Event.Right("", chest + Offset(0f, -46f))); tell(Event.Sound(WriteSounds.Effect.Done)) }
        }
    }
    override fun down(p: Offset) { choose(0) }
    override fun choose(id: Int) {
        if (count < TOP) {
            from = up; rise = 0f; count++; tell(Event.Touch); tell(Event.Sound(WriteSounds.Effect.Pop)); tell(Event.Say(listOf(listOf("last-letters", "last-marks", "last-words")[count - 1])))
        } else if (there && open < 0) { open = 0f; tell(Event.Touch); tell(Event.Sound(WriteSounds.Effect.Snap)); finish(SHAKE + 1.5f) }
    }
    override val learning get() = open < 0
    override val patience get() = if (count == 0) 1.6f else 2.6f
    override fun hint(): Pair<Offset, Offset>? = if (rise >= 0) null else (if (count < TOP) basket + Offset(20f, -tall * 0.55f) else chest + Offset(14f, -34f)).let { it to it }

    override fun tags() = emptyList<WriteTag>()
    override fun cels() = buildList {
        fun puff(x: Float, y: Float, level: Float, s: Float, alpha: Float = 0.8f) { val at = (y + (up - level) * 500) * u; if (at > -120 && at < h + 80) add(WriteCel.art("puff", x, at, s, alpha = alpha)) }
        if (up < 1.2f) add(WriteCel.art("uphill_low", 0f, h + up * h))
        puff(56f, 90f, 0f, 0.5f); puff(240f, 60f, 0f, 0.6f); puff(150f, 30f, 1f, 0.7f); puff(-40f, 260f, 1f, 0.9f); puff(330f, 180f, 1f, 0.9f); puff(70f, 40f, 2f, 0.6f); puff(262f, 10f, 2f, 0.7f); puff(340f, 330f, 2f, 1f); puff(-60f, 380f, 2f, 1f)
        if (up > TOP - 1) {
            add(WriteCel.art("stars", 0f, (up - TOP) * h, 1f, alpha = evening)); add(WriteCel.art("stars", 294f, (up - TOP) * h, 1f, alpha = evening)); add(WriteCel.art("stars", -294f, (up - TOP) * h, 1f, alpha = evening))
            val l = TOP.toFloat(); puff(60f, 480f, l, 1.1f, 0.9f); puff(240f, 496f, l, 1.2f, 0.9f); puff(-90f, 490f, l, 1.3f, 0.9f); puff(390f, 486f, l, 1.3f, 0.9f); puff(150f, 502f, l, 1.2f, 1f); puff(218f, 396f, l, 0.95f, 1f)
            if (open < 0) for ((i, g) in listOf(Triple(166f, -96f, 1f), Triple(274f, -88f, 0.9f), Triple(256f, -112f, 0.7f)).withIndex()) add(WriteCel.art("glint", g.first, chest.y + g.second * u, g.third * (if (calm) 1f else 0.8f + 0.3f * sin(clock * 3 + i * 2))))
        }
    }

    companion object { const val TOP = 3; const val SHAKE = 0.6f }
}

@Composable
fun WriteUpStep(sky: List<List<String>>, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val calm = rememberCalm(); val context = LocalContext.current; val art = remember { WriteArt.get(context) }; val image = rememberBalloon()
    val play = remember { WriteUpPlay(sky, calm) }; val clock = remember { mutableFloatStateOf(0f) }
    val count by remember { derivedStateOf { clock.floatValue.let { play.count } } }; val top by remember { derivedStateOf { clock.floatValue.let { play.up > WriteUpPlay.TOP - 0.4f } } }; val opened by remember { derivedStateOf { clock.floatValue.let { play.open >= WriteUpPlay.SHAKE } } }
    WriteDarkBar(top)
    Box(Modifier.fillMaxSize()) {
        // The day turns to evening. Not clipped: it runs on past the page to every edge of the screen.
        Canvas(Modifier.fillMaxSize()) {
            val e = clock.floatValue.let { play.evening }; val day = Color(0xFFCDE9F8); val past = 600.dp.toPx()
            drawRect(Brush.verticalGradient(0f to lerp(day, Color(0xFF28387A), e), 0.36f to lerp(day, Color(0xFF28387A), e), 0.88f to lerp(day, Color(0xFF7FA9E6), e), 1f to day, startY = 0f, endY = size.height), Offset(-past, -past), Size(size.width + past * 2, size.height + past * 2))
        }
        WriteStageView(play, clock, false, "last-up", Modifier.fillMaxSize(), onDone) { t ->
            for ((i, thing) in play.things.withIndex()) key(i) { Passed(play, thing, clock, t) }
            Canvas(Modifier.fillMaxSize()) {
                clock.floatValue
                val z = t.s * density; val at = play.basket
                if (image != null) writeBalloon(image, Offset(t.x(at.x).toPx(), t.y(at.y).toPx()), play.tall * z, play.turn, art)
            }
            val high by remember { derivedStateOf { clock.floatValue.let { play.up > WriteUpPlay.TOP - 1.2f } } }
            if (high) Image(painterResource(if (opened) R.drawable.write_chest_open else R.drawable.write_chest), null, Modifier.offset(t.x(218f - 58), 0.dp).size((116 * t.s).dp, (100 * t.s).dp).graphicsLayer {
                clock.floatValue
                transformOrigin = TransformOrigin(0.5f, 1f); translationY = t.y(play.chest.y - 100).toPx(); val o = play.open
                if (o in 0f..WriteUpPlay.SHAKE) { rotationZ = 5 * sin(o * 34); scaleY = 1 - 0.06f * sin(o / WriteUpPlay.SHAKE * PI.toFloat()) } else if (o > 0) { val b = 1 + 0.16f * max(0f, 1 - (o - WriteUpPlay.SHAKE) / 0.35f); scaleX = b; scaleY = b }
            }, alignment = Alignment.BottomCenter, contentScale = ContentScale.Fit)
            Box(Modifier.fillMaxSize().clearAndSetSemantics { contentDescription = if (count < WriteUpPlay.TOP) "The balloon. Tap to fly up." else "The last chest. Tap it to open."; onClick { play.choose(0); true } })
        }
        Column(Modifier.fillMaxWidth().padding(top = (30 * k).dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((10 * k).dp)) {
            val ink = if (top) Color.White else LessonTheme.ink
            Text(if (top) "The last chest!" else "Up, up, up!", style = writeBold(30 * k, ink))
            if (top) Text("Tap it to open", style = writeBold(18 * k, Color(0xFFC9D4FF))) else Rounds(count, WriteUpPlay.TOP, k)
        }
    }
}

/** A letter on its star, or a word: pale until the balloon has flown past it */
@Composable
private fun Passed(play: WriteUpPlay, thing: WriteUpPlay.Thing, clock: androidx.compose.runtime.MutableFloatState, t: WriteStageAt) {
    val seen by remember { derivedStateOf { clock.floatValue.let { play.y(thing) > -150 && play.y(thing) < play.h + 60 } } }
    if (!seen) return
    val lit by remember { derivedStateOf { clock.floatValue.let { play.lit(thing) } } }; val pop by animateFloatAsState(if (lit) 1f else 0.88f, spring(0.35f, 420f), label = "lit")
    val s = t.s; val word = thing.level > 1; val r = if (word) 40f else if (thing.level == 1) 25f else 18f; val tall = if (word) 22f else r
    Box(
        Modifier.offset(t.x(thing.x - r), 0.dp).size((r * 2 * s).dp, (tall * 2 * s).dp).graphicsLayer { clock.floatValue; translationY = t.y(play.y(thing) - tall).toPx(); scaleX = pop; scaleY = pop }.clearAndSetSemantics { }
            .then(if (thing.level > 2) Modifier else Modifier.drawBehind {
                val c = CornerRadius(tall * s * density); val glow = 3.5f * s * density
                if (lit) drawRoundRect(Color(0xCCFFE9A6), Offset(-glow, -glow), Size(size.width + glow * 2, size.height + glow * 2), CornerRadius(c.x + glow))
                drawRoundRect(if (lit) Color(0xFFFFD04F) else Color.White.copy(alpha = 0.6f), cornerRadius = c)
            }),
        contentAlignment = Alignment.Center
    ) {
        if (word) WriteFirstLine(AnnotatedString(thing.text, SpanStyle(if (thing.level > 2) Color(0xFFFFE08A) else LessonTheme.ink.copy(alpha = if (lit) 1f else 0.4f))), 26 * s, Modifier.width((72 * s).dp))
        else WriteDiscLetter(thing.text, "", (if (r > 20) 30f else 23f) * s, (if (r > 20) 19.5f else 14f) * s, LessonTheme.ink, Modifier.graphicsLayer { alpha = if (lit) 1f else 0.4f })
    }
}

// ---- The end of everything, and a page to keep

/** Every letter, every mark and every word is done: the last chest, then a page to keep. [ink]: what the finger drew in this lesson. */
@Composable
fun WriteAllDoneScreen(book: WriteBook, unit: WriteUnit, again: Boolean, ink: Map<Int, List<List<Offset>>>, onDone: () -> Unit) {
    var keep by remember { mutableStateOf(false) }
    if (keep) { WriteKeepPage(book, unit, ink, onDone); return }
    val rows = remember { unit.review.lastOrNull()?.read.orEmpty().map { it.map(book::word) } }; val image = rememberBalloon(); val calm = rememberCalm(); val context = LocalContext.current; val art = remember { WriteArt.get(context) }
    val pop = remember { Animatable(0f) }; val lift = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { WriteSounds.say("last-done"); pop.animateTo(1f, spring(0.5f, 260f)) }
    if (!calm) LaunchedEffect(Unit) { var first = 0L; while (true) androidx.compose.runtime.withFrameNanos { if (first == 0L) first = it; lift.floatValue = (it - first) / 1e9f } }
    EndPage("You did it all!", "You can read and write Arabic", { keep = true }) { k ->
        Box(Modifier.size((300 * k).dp, (210 * k).dp), contentAlignment = Alignment.BottomCenter) {
            WriteBurst(Modifier.fillMaxSize(), 160 * k)
            Image(painterResource(R.drawable.write_chest_open), null, Modifier.size((164 * k).dp).graphicsLayer { transformOrigin = TransformOrigin(0.5f, 1f); scaleX = 1.04f - 0.04f * pop.value; scaleY = 0.94f + 0.06f * pop.value }, alignment = Alignment.BottomCenter, contentScale = ContentScale.Fit)
            Canvas(Modifier.fillMaxSize()) {
                val z = k * density; val v = pop.value; val t = lift.floatValue
                art.paint(this, WriteCel.art("kitty_up", 50 * z, size.height - 4 * z, 0.8f * z * (0.3f + 0.7f * v)), 0f)
                if (image != null) writeBalloon(image, Offset((206 + 40 * v) * z, size.height - (18 + 26 * v + 5 * sin(t * 1.8f)) * z), 112 * z * (0.3f + 0.7f * v), 5 + 2 * sin(t * 1.3f))
            }
        }
        // From the right
        Column(Modifier.fillMaxWidth()) {
            for (row in rows) Row(Modifier.fillMaxWidth()) { for (w in row.reversed()) Box(Modifier.weight(1f).height((41 * k).dp), contentAlignment = Alignment.Center) { WriteArabic(w.text, 27 * k, WriteTheme.amber) } }
        }
        Row(horizontalArrangement = Arrangement.spacedBy((10 * k).dp)) {
            Stat("${book.spots.count { it !is WriteSpot.Review }}", "lessons", LessonTheme.primary, k); Stat("${book.letters.size}", "letters", LessonTheme.correct, k)
            Stat(if (again) "★" else "+${WriteProgress.REVIEW_XP}", if (again) "practised" else "XP", WriteTheme.amber, k)
        }
    }
}

/** The word they just wrote, in their own hand, with the balloon over it. Sharing it asks for a grown-up first. */
@Composable
private fun WriteKeepPage(book: WriteBook, unit: WriteUnit, ink: Map<Int, List<List<Offset>>>, onDone: () -> Unit) {
    val context = LocalContext.current; val scope = rememberCoroutineScope(); val image = rememberBalloon(); val art = remember { WriteArt.get(context) }; val write = remember { unit.review.firstNotNullOfOrNull { it.page?.write?.firstOrNull() } }
    var gate by remember { mutableStateOf(false) }; val shown = remember { Animatable(0f) }; val layer = rememberGraphicsLayer(); val sky = Color(0xFFEAF4FC)
    LaunchedEffect(Unit) { WriteSounds.say("last-keep"); shown.animateTo(1f, spring(0.6f, 130f)) }
    Box(Modifier.fillMaxSize().background(sky), contentAlignment = Alignment.TopCenter) {
        BoxWithConstraints(Modifier.statusBarsPadding().navigationBarsPadding().widthIn(max = writePageWidth()).fillMaxHeight()) {
            // Everything shrinks together on a short phone, so both buttons always show
            val k = min(LessonTheme.scale(), (maxHeight.value - 170) / 510); val shape = RoundedCornerShape((12 * k).dp)
            Column(Modifier.fillMaxSize().padding(horizontal = LessonTheme.margin).padding(bottom = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Show someone!", Modifier.padding(top = (24 * k).dp, bottom = (14 * k).dp), style = writeBold(31 * k).copy(textAlign = TextAlign.Center))
                Box(Modifier.graphicsLayer { val v = shown.value; rotationZ = 6 - 8 * v; scaleX = 0.7f + 0.3f * v; scaleY = scaleX; alpha = v.coerceIn(0f, 1f) }) {
                    // This much is what is shared, with its own background and standing straight
                    Box(Modifier.drawWithContent { layer.record { this@drawWithContent.drawContent() }; drawLayer(layer) }.background(sky).padding((18 * k).dp), contentAlignment = Alignment.TopCenter) {
                        Column(
                            Modifier.width((310 * k).dp).shadow(8.dp, shape).background(Color(0xFFFFFDF4), shape).border(1.5.dp, Color(0xFFEFE6CB), shape).padding(top = (22 * k).dp, bottom = (16 * k).dp),
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((8 * k).dp)
                        ) {
                            Canvas(Modifier.size((270 * k).dp, (170 * k).dp).clip(RoundedCornerShape((20 * k).dp)).background(Color(0xFFCDE9F8))) {
                                val z = k * density
                                art.paint(this, WriteCel.art("puff", 48 * z, 70 * z, 0.45f * z), 0f); art.paint(this, WriteCel.art("puff", 230 * z, 112 * z, 0.5f * z), 0f)
                                if (image != null) writeBalloon(image, Offset(135 * z, 163 * z), 156 * z, 3f, art)
                            }
                            Text("I can read and\nwrite Arabic!", style = writeBold(24 * k).copy(textAlign = TextAlign.Center, lineHeight = androidx.compose.ui.unit.TextUnit(29 * k, androidx.compose.ui.unit.TextUnitType.Sp)))
                            if (write != null) Canvas(Modifier.size((230 * k).dp, (128 * k).dp).semantics { contentDescription = book.word(write.word).text }) { ownWord(write, ink) }
                            Text("${book.spots.count { it !is WriteSpot.Review }} lessons, ${book.letters.size} letters", style = writeBold(17 * k, WriteTheme.soft))
                        }
                        Box(Modifier.offset(y = (-12 * k).dp).graphicsLayer { rotationZ = 3f }.size((88 * k).dp, (26 * k).dp).background(Color(0xCCF6DE94)))
                    }
                }
                Spacer(Modifier.weight(1f))
                val button = RoundedCornerShape(20.dp)
                Box(Modifier.fillMaxWidth().height(58.dp).writeCard(button).writeTap("Share with a grown-up") { SoundEffectManager.tapHaptic(); WriteSounds.stop(); gate = true }, contentAlignment = Alignment.Center) { Text("Share with a grown-up", style = writeBold(19f, LessonTheme.primary)) }
                Spacer(Modifier.height(12.dp))
                LessonPrimaryButton("Continue", onClick = onDone)
            }
        }
    if (gate) { BackHandler { gate = false }; ParentGate(onVerified = { gate = false; scope.launch { delay(150); runCatching { sharePage(context, layer.toImageBitmap().asAndroidBitmap()) } } }, onDismiss = { gate = false }) }
    }
}

private fun DrawScope.ownWord(word: WriteFirstWrite, ink: Map<Int, List<List<Offset>>>) {
    val blue = Color(0xFF3E5BDB); val fit = WriteFit(word.pen.first().box, size, 6 * density)
    // The marks that were put on for them
    for (s in word.last.firstOrNull()?.faint.orEmpty()) WriteLine(s).let { writeStroke(it, it.length, fit, blue) }
    for (shape in word.pen + word.last.map { it.pen }) writeOwn(shape, ink[shape.id].orEmpty(), fit, 0f, blue)
}

/** Its own class, so it never clashes with a library's. The manifest gives it the cache's "shared" folder and nothing else. */
class WriteShareProvider : FileProvider()

/** To whichever app the grown-up picks */
private suspend fun sharePage(context: Context, picture: Bitmap) {
    val file = withContext(Dispatchers.IO) {
        val still = if (picture.config == Bitmap.Config.HARDWARE) picture.copy(Bitmap.Config.ARGB_8888, false) else picture
        File(File(context.cacheDir, "shared").apply { mkdirs() }, "alifba-my-writing.png").also { f -> f.outputStream().use { still.compress(Bitmap.CompressFormat.PNG, 100, it) } }
    }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.share", file)
    val send = Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION).apply { clipData = android.content.ClipData.newRawUri(null, uri) }
    context.startActivity(Intent.createChooser(send, "Share this page"))
}
