package com.alifba.alifba.presenation.write

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.alifba.alifba.ui_components.widgets.LessonTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/*
 * The games of unit 9, "First words": fish for the garden's cat, words that go home to the sun or the moon, and a train of two words. They stand on WritePlay's stage, 294 wide and h tall, with
 * their numbers from the plan (iosApp/write-letters/shapes/words.py). iOS: WriteFirstPlay.swift.
 */

private typealias Fish = WritePlayItem.Mode
private const val TURN = PI.toFloat()
private fun ease(t: Float): Float { val x = t.coerceIn(0f, 1f); return x * x * (3 - 2 * x) }
/** 0 to 1 with a little overshoot */
private fun bounce(t: Float): Float { val x = t.coerceIn(0f, 1f) - 1; return 1 + 3.2f * x * x * x + 2.2f * x * x }
private fun blend(a: Float, b: Float, t: Float) = a + (b - a) * t
private fun far(a: Offset, b: Offset) = (a - b).getDistance()

/** The page of any of them */
@Composable
fun WriteFirstGame(page: WriteFirstPage, onDone: () -> Unit) {
    val calm = rememberCalm()
    when (page.game) {
        "home" -> WriteHomeStep(page, onDone)
        "lantern" -> WriteFoundStep(page, remember { WriteLanternPlay(WriteFirstHunt(page), calm) }, "found", true, onDone)
        else -> WriteFoundStep(page, remember { WriteFishPlay(WriteFirstHunt(page), calm) }, "fed", false, onDone)
    }
}

/** Three of one thing to find: the fish, and the lantern of WritePlay */
@Composable
private fun WriteFoundStep(page: WriteFirstPage, play: WritePlay, counted: String, dark: Boolean, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val clock = remember { mutableFloatStateOf(0f) }; val count by remember { derivedStateOf { clock.floatValue.let { play.count } } }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy((6 * k).dp)) {
        WriteHuntHeader(play.hunt, page.title, "$count of ${WritePlay.NEED} $counted", dark)
        WriteStageView(play, clock, dark, page.line, Modifier.weight(1f), onDone)
    }
}

/** A game's title, the button that says what to go by, how many so far, and what to do */
@Composable
internal fun WriteGameHeader(title: String, button: String, clip: String, count: String, look: String) {
    val k = LessonTheme.scale()
    Column(Modifier.padding(horizontal = LessonTheme.margin), verticalArrangement = Arrangement.spacedBy((6 * k).dp)) {
        Row(Modifier.fillMaxWidth().height((60 * k).dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, Modifier.weight(1f), style = writeBold(26 * k), maxLines = 1); WriteSoundButton(button, clip)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy((8 * k).dp), verticalAlignment = Alignment.CenterVertically) {
            Text(count, Modifier.background(LessonTheme.sky, RoundedCornerShape((12 * k).dp)).padding(horizontal = (12 * k).dp, vertical = (5 * k).dp), style = writeBold(16 * k, LessonTheme.primaryEdge), maxLines = 1)
            Spacer(Modifier.weight(1f))
            Text(look, Modifier.background(Color.White, RoundedCornerShape((14 * k).dp)).border(2.dp, LessonTheme.line, RoundedCornerShape((14 * k).dp)).padding(horizontal = (10 * k).dp, vertical = (5 * k).dp), style = writeBold(14 * k))
        }
    }
}

// ---- Fish for the cat

/** Four fish in a pond. Tap one with the right letter and it hops into the bowl; another swims in. */
class WriteFishPlay(hunt: WriteHunt, calm: Boolean) : WritePlay(hunt, calm) {
    private var next = 0
    /** Seconds since a fish last landed in the bowl, or -1 */
    private var fed = -1f

    private val bowl get() = Offset(150f, h - 72)
    private fun lane(s: Int) = Offset(floatArrayOf(72f, 214f, 66f, 222f)[s], 70 + s * (h - 312) / 3)
    /** Which way it looks: 1 is left, as it is drawn */
    private fun face(s: Int) = if (s == 0 || s == 3) 1f else -1f

    override fun begin() { items = listOf(false, true, false, true).shuffled().mapIndexed { s, right -> fresh(right).apply { slot = s; age = s * 1.7f; x = lane(s).x; y = lane(s).y } } }

    override fun step(dt: Float) {
        if (fed >= 0) fed += dt
        for (i in items.indices) {
            val f = items[i]; val to = lane(f.slot); val sway = if (calm) 4f else 11f
            f.t += dt; f.age += dt; f.red = max(0f, f.red - dt)
            when (f.mode) {
                Fish.Won -> {
                    val t = min(1f, f.t / HOP); f.x = blend(f.hx, bowl.x, t); f.y = blend(f.hy, bowl.y - 4, t) - sin(t * TURN) * 76
                    if (f.t >= HOP) {
                        f.become(Fish.Out); fed = 0f; tell(Event.Sound(WriteSounds.Effect.Snap))
                        if (count == NEED) { tell(Event.Sound(WriteSounds.Effect.Done)); finish(1.8f) }
                    }
                }
                // Another swims in from the side it looks away from; there is always one left to feed
                Fish.Out -> if (f.t > 0.35f && count < NEED) {
                    next++
                    val n = fresh(rightOnes == 0 || next % 2 == 0).apply { slot = f.slot; age = f.age; mode = Fish.Coming; hx = if (face(f.slot) > 0) right + 60 else left - 60; x = hx; y = to.y }
                    items = items.toMutableList().also { it[i] = n }
                }
                Fish.Coming -> { f.x = blend(f.hx, to.x + sway * sin(f.age), ease(f.t / 0.9f)); f.y = to.y; if (f.t > 0.9f) f.mode = Fish.Live }
                else -> { f.x = to.x + sway * sin(f.age); f.y = to.y + 4 * sin(f.age * 1.6f) }
            }
        }
    }

    private val swims get() = items.filter { it.mode == Fish.Live || it.mode == Fish.Coming }
    override fun down(p: Offset) { swims.filter { far(p, it.at) < 56 }.minByOrNull { far(p, it.at) }?.let { choose(it.id) } }
    override fun choose(id: Int) {
        val f = swims.firstOrNull { it.id == id } ?: return
        if (count >= NEED || f.red > 0) return
        if (!f.find.right) { f.red = 0.7f; tell(Event.Wrong); return }
        f.become(Fish.Won); f.hx = f.x; f.hy = f.y; count++; tell(Event.Right(f.find.clip, f.at))
    }
    override fun hint() = items.firstOrNull { it.find.right && it.mode == Fish.Live }?.let { f -> Offset(f.x + 10, f.y + 14).let { it to it } }

    private fun shake(f: WritePlayItem) = if (f.red > 0) 6 * sin(f.red * 38) else 0f
    private fun fish(f: WritePlayItem): WriteCel {
        // Nose first out of the water, and down into the bowl
        val won = f.mode == Fish.Won; val t = if (won) min(1f, f.t / HOP) else 0f; val look = face(f.slot); val s = 0.95f - 0.1f * t
        return WriteCel(WriteCel.Shape.Art("fish"), f.x + shake(f), f.y, s * look, s, if (won) look * (34 - 68 * t) else 0f)
    }
    override fun cels() = buildList {
        add(WriteCel.art("catpond_low", 0f, h))
        for (f in swims) add(fish(f))
        add(WriteCel.art("bowl_back", bowl.x, bowl.y))
        for (f in items) if (f.mode == Fish.Won) add(fish(f))
        add(WriteCel.art("bowl", bowl.x, bowl.y))
        // The cat bounces as it eats
        val yum = fed >= 0 && fed < 1.3f; val bob = if (yum) abs(sin(fed * 9)) * 5 * (1 - fed / 1.3f) else 0f
        add(WriteCel.art(if (yum || (count == NEED && fed >= 0)) "kitty_yum" else if (items.any { it.mode == Fish.Won }) "kitty_up" else "kitty", 56f, h - 28 - bob, 1.02f))
    }
    override fun tags() = items.filter { it.mode != Fish.Out }.map { f -> WriteTag(f.id, f.find.letter, f.x + 5 * face(f.slot) + shake(f), f.y, 20f, if (f.mode == Fish.Won) 1 else if (f.red > 0) -1 else 0) }

    companion object { const val HOP = 0.75f }
}

// ---- Sun or moon?

/** Day on the left and night on the right. A word waits below; it goes home to the sun if its Laam is quiet, and to the moon if you can hear it. */
class WriteHomePlay(page: WriteFirstPage, calm: Boolean) : WritePlay(WriteFirstHunt(page), calm) {
    val words = page.pop
    private var now = 0
    var spot = Offset.Zero; private set
    private var held = false
    var red = 0f; private set
    /** Seconds since this word went home, or -1; and since it came */
    var home = -1f; private set
    private var came = 0f
    /** The last word in each home: 0 is the sun's, 1 the moon's */
    val homes = arrayOfNulls<WriteFirstItem>(2)
    private var grip = Offset.Zero
    private var start = Offset.Zero

    val word get() = words[min(now, words.lastIndex)]
    fun cloud(side: Int) = Offset(if (side == 0) 74f else 221f, 176f)
    private val rest get() = Offset(147f, h - 158)
    private val side get() = if (word.right == true) 0 else 1

    override fun begin() { spot = rest }
    override fun step(dt: Float) {
        came += dt; red = max(0f, red - dt)
        if (home >= 0) {
            home += dt; spot += (cloud(side) - spot) * min(1f, dt * 14)
            if (home > 0.4f) homes[side] = word
            if (home > 1.7f && count < words.size) { now++; home = -1f; came = 0f; spot = rest; tell(Event.Say(listOf(word.clip.orEmpty()))) }
        } else if (!held) spot += (rest - spot) * min(1f, dt * 9)
    }

    override fun down(p: Offset) {
        start = p
        if (home < 0 && abs(p.x - spot.x) < 76 && abs(p.y - spot.y) < 52) { held = true; grip = spot - p; tell(Event.Touch) }
    }
    override fun move(p: Offset) { if (held) spot = Offset((p.x + grip.x).coerceIn(left + 40, right - 40), (p.y + grip.y).coerceIn(40f, h - 40)) }
    override fun up(p: Offset) {
        val was = held; held = false
        if (home >= 0) return
        if (was && far(start, p) < 10) { tell(Event.Say(listOf(word.clip.orEmpty()))); return }
        // Let go high enough, or a tap on one side of the sky
        val at = if (was) spot else p
        if (at.y < h - 212) put(if (at.x < 147) 0 else 1)
    }
    fun put(to: Int) {
        if (home >= 0 || count >= words.size) return
        if (to != side) { red = 0.7f; tell(Event.Wrong); tell(Event.Say(listOf("again", word.clip.orEmpty()))); return }
        home = 0f; count++; tell(Event.Right(word.clip.orEmpty(), cloud(to)))
        if (count == words.size) { tell(Event.Sound(WriteSounds.Effect.Done)); finish(2.2f) }
    }
    override fun choose(id: Int) {}
    override val learning get() = count < 2
    override fun hint(): Pair<Offset, Offset>? = if (home >= 0 || held) null else rest + Offset(6f, 18f) to cloud(side) + Offset(6f, 40f)

    val shake get() = if (red > 0) 6 * sin(red * 38) else 0f
    val grow get() = if (home >= 0) blend(1.12f, 0.8f, ease(home / 0.35f)) else (if (held) 1.18f else 1.12f) * bounce(came / 0.4f)
    override fun tags() = emptyList<WriteTag>()
    override fun cels(): List<WriteCel> {
        fun glad(s: Int) = if (home >= 0 && side == s) 1 + 0.14f * sin(min(1f, home / 0.6f) * TURN) else 1f
        return listOf(WriteCel.art("daynight_low", 0f, h), WriteCel.art("sun", 70f, 62f, 0.94f * glad(0), if (calm) 0f else clock * 5), WriteCel.art("moon", 226f, 62f, 1.06f * glad(1)))
    }
}

/** The plan's cloud, wide enough for a word: -86 to 84 across, -56 to 24 down */
private val cloud by lazy { WriteArt.Piece("M-58 24 C-72 23 -82 13 -82 1 C-82 -11 -73 -21 -60 -22 C-60 -38 -46 -52 -30 -52 C-22 -52 -15 -48 -12 -40 C-7 -47 1 -51 10 -51 C22 -51 32 -43 34 -32 C46 -34 60 -29 66 -18 C74 -4 70 16 56 24 Z", Color.White, null, 3f).path }

/** Its middle at [p] on the stage, this big in the stage's own numbers */
private fun Modifier.standing(t: WriteStageAt, p: Offset, w: Float, h: Float) = offset(t.x(p.x - w / 2), t.y(p.y - h / 2)).size((w * t.s).dp, (h * t.s).dp)

@Composable
private fun WriteCloud(word: String, size: Float, t: WriteStageAt, edge: Color, modifier: Modifier) = Box(modifier, contentAlignment = Alignment.Center) {
    Canvas(Modifier.fillMaxSize()) {
        val s = t.s * size * density
        withTransform({ translate(this@Canvas.size.width / 2, this@Canvas.size.height / 2); scale(s, s, Offset.Zero) }) { drawPath(cloud, Color.White); drawPath(cloud, edge, style = Stroke(3f, join = StrokeJoin.Round)) }
    }
    if (word.isNotEmpty()) WriteArabic(word, 27 * t.s, LessonTheme.ink, Modifier.graphicsLayer { scaleX = size; scaleY = size })
}

@Composable
private fun WriteHomeStep(page: WriteFirstPage, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val calm = rememberCalm(); val play = remember { WriteHomePlay(page, calm) }; val clock = remember { mutableFloatStateOf(0f) }
    val word by remember { derivedStateOf { clock.floatValue.let { play.word } } }; val count by remember { derivedStateOf { clock.floatValue.let { play.count } } }
    val green = LessonTheme.correct; val plain = Color(0xFFC3D3EA)
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy((6 * k).dp)) {
        WriteGameHeader(page.title, word.say.orEmpty(), word.clip.orEmpty(), "$count of ${play.words.size} home", page.big)
        WriteStageView(play, clock, true, page.line, Modifier.weight(1f), onDone, play.words.firstOrNull()?.clip.orEmpty()) { t ->
            // Reading the clock draws this again with the game
            clock.floatValue
            for (side in 0..1) key(side) {
                val home = play.homes[side]
                WriteCloud(home?.bare.orEmpty(), 0.8f, t, if (home == null) plain else green, Modifier.standing(t, play.cloud(side), 170f, 130f).graphicsLayer { alpha = if (home == null) 0.72f else 1f }
                    .clearAndSetSemantics { contentDescription = if (side == 0) "The sun’s home" else "The moon’s home"; onClick { play.put(side); true } })
            }
            if (play.home < 0.4f) WriteCloud(play.word.bare, play.grow, t, if (play.red > 0) LessonTheme.wrong else if (play.home >= 0) green else plain,
                Modifier.standing(t, Offset(play.spot.x + play.shake, play.spot.y), 170f, 130f).clearAndSetSemantics { contentDescription = play.word.say.orEmpty() })
        }
    }
}

// ---- The word train

/** Two wagons and two words: the first word on the right, the next behind the engine, and off it goes */
class WriteTrainPlay(page: WriteFirstPage, calm: Boolean) : WritePlay(WriteFirstHunt(page), calm) {
    val says = page.says
    private var now = 0
    /** Which words are on: the first one's wagon stands on the right */
    val on = booleanArrayOf(false, false)
    var held: Int? = null; private set
    private var spot = Offset.Zero
    val red = floatArrayOf(0f, 0f)
    /** Seconds since it was full, or -1; and since it rolled in */
    var full = -1f; private set
    private var came = 0f
    private var grip = Offset.Zero
    private var start = Offset.Zero

    val sentence get() = says[min(now, says.lastIndex)]
    /** How far along the rails it is */
    private val along: Float get() = if (full > GO) ((full - GO) / (GONE - GO)).let { -520 * it * it } else if (came < 0.9f && now > 0) 330 * (1 - ease(came / 0.9f)) else 0f
    private val rail get() = h - 184
    fun wagon(i: Int) = Offset((if (i == 0) 246 else 142) + along, rail - 33)
    /** The words lie the wrong way round on every other train */
    private fun slot(i: Int) = if ((i == 0) == (now % 2 == 0)) 209f else 87f
    fun bed(i: Int) = Offset(slot(i), h - 66)
    fun tile(i: Int) = if (held == i) spot else bed(i) + Offset(if (red[i] > 0) 6 * sin(red[i] * 38) else 0f, 0f)

    override fun begin() {}
    override fun step(dt: Float) {
        came += dt
        for (i in red.indices) red[i] = max(0f, red[i] - dt)
        if (full < 0) return
        full += dt
        if (full >= GONE && count < says.size) { now++; full = -1f; came = 0f; on.fill(false); tell(Event.Say(listOf(sentence.clip))) }
    }

    override fun down(p: Offset) {
        start = p
        if (full >= 0) return
        val i = (0..1).firstOrNull { !on[it] && abs(p.x - tile(it).x) < 60 && abs(p.y - tile(it).y) < 42 } ?: return
        val a = tile(i); held = i; spot = a; grip = a - p; tell(Event.Touch)
    }
    override fun move(p: Offset) { if (held != null) spot = Offset((p.x + grip.x).coerceIn(left + 30, right - 30), (p.y + grip.y).coerceIn(30f, h - 20)) }
    override fun up(p: Offset) {
        val i = held ?: return
        held = null
        if (far(start, p) < 10) { choose(i); return }
        if (spot.y < rail + 44) put(i, if (abs(spot.x - wagon(0).x) < abs(spot.x - wagon(1).x)) 0 else 1)
    }
    /** A tap puts it in the next wagon, from the right */
    override fun choose(id: Int) { if (full < 0 && id in on.indices && !on[id]) put(id, if (on[0]) 1 else 0) }

    private fun put(i: Int, wagon: Int) {
        if (i != wagon) { red[i] = 0.7f; tell(Event.Wrong); return }
        on[i] = true; val at = wagon(i)
        if (!on[0] || !on[1]) { tell(Event.Right(sentence.words[i].clip.orEmpty(), at)); return }
        full = 0f; count++
        tell(Event.Right("", at)); tell(Event.Say(listOf(sentence.clip, sentence.meansClip))); tell(Event.Sound(WriteSounds.Effect.Done))
        if (count == says.size) finish(4.6f)
    }
    override fun hint(): Pair<Offset, Offset>? {
        if (full >= 0 || held != null) return null
        val i = on.indexOfFirst { !it }; return if (i < 0) null else tile(i) + Offset(10f, 16f) to wagon(i) + Offset(8f, 20f)
    }

    override fun tags() = emptyList<WriteTag>()
    override fun cels() = buildList {
        add(WriteCel.art("sun_top")); add(WriteCel.art("trainland_low", 0f, h))
        val bob = if (full >= 0 && !calm) sin(full * 26) * 1.2f else 0f; val x = along
        if (full >= 0) for (n in 0 until 7) { val t = (full * 1.1f + n / 7f) % 1; add(WriteCel.dot(25 + x + 60 * t, rail - 92 - 84 * t, 6 + 13 * t, 0xFFFFFFFF, (1 - t) * min(1f, full * 3))) }
        add(WriteCel.art("engine", x, rail + bob)); add(WriteCel.art("wagon_0", 98 + x, rail - bob)); add(WriteCel.art("wagon_1", 200 + x, rail + bob))
    }

    companion object { const val GO = 1.5f; const val GONE = 3.1f }
}

@Composable
internal fun WriteTrainStep(page: WriteFirstPage, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val calm = rememberCalm(); val play = remember { WriteTrainPlay(page, calm) }; val clock = remember { mutableFloatStateOf(0f) }
    val sentence by remember { derivedStateOf { clock.floatValue.let { play.sentence } } }; val count by remember { derivedStateOf { clock.floatValue.let { play.count } } }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy((6 * k).dp)) {
        WriteGameHeader(page.title, "Hear it", sentence.clip, "$count of ${play.says.size} trains", page.big)
        WriteStageView(play, clock, true, page.line, Modifier.weight(1f), onDone, play.says.firstOrNull()?.clip.orEmpty()) { t ->
            // Reading the clock draws this again with the game
            clock.floatValue
            val s = t.s
            fun Modifier.dashes(corner: Float, on: Float, off: Float, face: Float) = drawBehind {
                val c = CornerRadius(corner * s * density); drawRoundRect(Color.White.copy(alpha = face), cornerRadius = c)
                drawRoundRect(Color.White, cornerRadius = c, style = Stroke(2.5f * s * density, pathEffect = PathEffect.dashPathEffect(floatArrayOf(on * s * density, off * s * density))))
            }
            for (i in 0..1) key("wagon$i") {
                // What is in a wagon: its word, or a dashed place for it
                val there = play.on[i]; val place = Modifier.standing(t, play.wagon(i), if (i == 0) 80f else 76f, 48f).clearAndSetSemantics { }
                if (there) Box(place.background(Color.White, RoundedCornerShape((8 * s).dp)).padding(horizontal = (3 * s).dp), contentAlignment = Alignment.Center) { WriteFirstLine(play.sentence.words[i].word(), 28 * s, Modifier.fillMaxWidth()) }
                else Box(place.dashes(8f, 7f, 6f, 0.4f))
                if (play.full < 0 && (play.held == i || there)) Box(Modifier.standing(t, play.bed(i), 106f, 62f).dashes(18f, 8f, 7f, 0.27f))
            }
            for (i in 0..1) if (!play.on[i]) key("word$i") {
                val shape = RoundedCornerShape((18 * s).dp); val mine = play.held == i
                Box(
                    Modifier.zIndex(if (mine) 2f else 1f).standing(t, play.tile(i), 106f, 62f).graphicsLayer { scaleX = if (mine) 1.08f else 1f; scaleY = scaleX }
                        .drawBehind { drawRoundRect(LessonTheme.lineEdge, Offset(0f, 5 * s * density), size, CornerRadius(18 * s * density)) }
                        .background(Color.White, shape).border((2.5f * s).dp, if (play.red[i] > 0) LessonTheme.wrong else if (mine) LessonTheme.primary else LessonTheme.line, shape)
                        .clearAndSetSemantics { contentDescription = play.sentence.words[i].say.orEmpty(); onClick { play.choose(i); true } }.padding(horizontal = (6 * s).dp),
                    contentAlignment = Alignment.Center
                ) { WriteFirstLine(play.sentence.words[i].word(), 32 * s, Modifier.fillMaxWidth()) }
            }
        }
    }
}
