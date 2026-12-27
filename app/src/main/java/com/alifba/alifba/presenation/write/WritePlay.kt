package com.alifba.alifba.presenation.write

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/*
 * The rules of the five play pages that take turns with the bubbles and the koi: a lantern at a dark pond, a hungry frog, a basket under falling apples, a garage, and rain
 * clouds. Each is one letter to find three times among its look-alikes, with a hand movement of its own. No clock and no losing. The numbers are the plan's
 * (iosApp/write-letters/shapes/plays.py): the stage is 294 wide and h tall, y 0 at its top. The page that draws them is WritePlayStep.kt. iOS: WritePlay.swift.
 */

/**
 * A game a lesson can have. Each letter lists its two (content/write/build.py), and each joining lesson its one (joins.py). [verb] is over the page, [counted] beside the count, [cheer] the sheet's title once all
 * three are found, [sky] the page's sky, behind the header too. [catches]: it can open with "Catch every baa!" and end with "You caught every baa!"; the others open with the
 * letter's name and end with "You found every baa!".
 */
@Serializable
enum class WritePlayKind(val verb: String, val counted: String, val cheer: String, val sky: Long, val catches: Boolean) {
    @SerialName("bubbles") Bubbles("Pop every", "popped", "Pop, pop, pop!", 0xFFDDF0FB, false),
    @SerialName("koi") Koi("Catch every", "caught", "Splash, splash, splash!", 0xFFDDF0FB, true),
    @SerialName("lantern") Lantern("Catch every", "caught", "Glow, glow, glow!", 0xFF1D2756, true),
    @SerialName("frog") Frog("Catch every", "caught", "Yum, yum, yum!", 0xFFDDF0FB, true),
    @SerialName("basket") Basket("Catch every", "caught", "Plop, plop, plop!", 0xFFDDF0FB, true),
    @SerialName("cars") Cars("Park every", "parked", "Beep, beep, beep!", 0xFFDDF0FB, false),
    @SerialName("clouds") Clouds("Find every", "found", "Drip, drip, drip!", 0xFFC6E6F8, false),
    @SerialName("bells") Bells("Ring every", "rung", "Ding, dong, ding!", 0xFFE4F2FB, false);

    val dark get() = this == Lantern
    /** The lines it opens and ends with, after the letter's number */
    val opens get() = if (this == Bubbles) "pop" else if (this == Bells) "ring" else if (catches) "catch" else "name"
    val closes get() = if (this == Bells) "rung" else if (catches) "caught" else "found"
}

/** One thing to draw, in the order it is painted. [clip]: seen only inside this box. */
class WriteCel(val shape: Shape, val x: Float = 0f, val y: Float = 0f, val sx: Float = 1f, val sy: Float = 1f, val turn: Float = 0f, val alpha: Float = 1f, val clip: Rect? = null) {
    sealed interface Shape {
        class Art(val name: String) : Shape
        class Dot(val r: Float, val colour: Long) : Shape
        /** To [to] by way of a bend, this wide */
        class Line(val bend: Offset, val to: Offset, val width: Float, val colour: Long) : Shape
        /** A picture seen only inside a soft round light this big */
        class Lit(val name: String, val r: Float) : Shape
    }

    companion object {
        fun art(name: String, x: Float = 0f, y: Float = 0f, s: Float = 1f, turn: Float = 0f, alpha: Float = 1f, clip: Rect? = null) = WriteCel(Shape.Art(name), x, y, s, s, turn, alpha, clip)
        fun dot(x: Float, y: Float, r: Float, colour: Long, alpha: Float = 1f) = WriteCel(Shape.Dot(r, colour), x, y, alpha = alpha)
        fun line(from: Offset, bend: Offset, to: Offset, width: Float, colour: Long, alpha: Float = 1f) = WriteCel(Shape.Line(bend, to, width, colour), from.x, from.y, alpha = alpha)
    }
}

/** The round tag with a letter on it; [ring] 1 is found, -1 is not this one. [plain]: no disc behind it. */
data class WriteTag(val id: Int, val letter: String, val x: Float, val y: Float, val r: Float = 18f, val ring: Int = 0, val alpha: Float = 1f, val plain: Boolean = false)

/** [hx], [hy]: where it belongs, or where it set off from. [t]: seconds in this mode; [age]: since it came. [red]: seconds left of its red ring. */
class WritePlayItem(val id: Int, val find: WriteFind) {
    enum class Mode { Coming, Live, Held, Won, No, Out }
    var x = 0f; var y = 0f; var hx = 0f; var hy = 0f; var vx = 0f; var vy = 0f
    var mode = Mode.Live; var t = 0f; var age = 0f; var slot = 0; var red = 0f
    val at get() = Offset(x, y)
    fun become(m: Mode) { mode = m; t = 0f }
}

/** [calm]: animations are off on this phone, so everything goes slower */
abstract class WritePlay(val hunt: WriteHunt, val calm: Boolean) {
    sealed interface Event {
        /** [clip]: the line to say; [at]: where it was found */
        data class Right(val clip: String, val at: Offset) : Event
        data object Wrong : Event
        data object Touch : Event
        data class Sound(val effect: WriteSounds.Effect) : Event
        /** Lines to say one after another */
        data class Say(val clips: List<String>) : Event
        data object Done : Event
    }

    /** The stage's height, and how far the screen goes past its sides */
    var h = 460f; private set
    var left = 0f; private set
    var right = WIDTH; private set
    var clock = 0f; private set
    var items = listOf<WritePlayItem>()
    var count = 0
    private var events = listOf<Event>()
    /** Seconds since a finger was last down */
    private var idle = 0f
    private var touched = false; private var began = false; private var made = 0; private var rights = 0; private var wrongs = 0; private var ending = -1f

    // What each game fills in
    protected abstract fun begin()
    protected abstract fun step(dt: Float)
    protected abstract fun down(p: Offset)
    protected open fun move(p: Offset) {}
    protected open fun up(p: Offset) {}
    /** Straight to one of them, for TalkBack */
    abstract fun choose(id: Int)
    abstract fun cels(): List<WriteCel>
    abstract fun tags(): List<WriteTag>
    /** Drawn over everything but the hand */
    open fun top(): List<WriteCel> = emptyList()
    /** Where a hand shows what to do: a drag from one place to the other, or a tap when they are the same */
    abstract fun hint(): Pair<Offset, Offset>?
    /** The hand still helps, and after this many seconds of no finger */
    protected open val learning get() = count == 0
    protected open val patience get() = if (touched) 6f else 1.4f

    // What the page calls
    fun fit(h: Float, left: Float, right: Float) { this.h = h; this.left = left; this.right = right; if (!began) { began = true; begin() } }
    fun tick(dt: Float) {
        idle += dt; step(dt)
        if (ending >= 0) { ending -= dt; if (ending < 0) { tell(Event.Done); ending = -1f } }
        clock += dt
    }
    fun press(p: Offset) { idle = 0f; touched = true; down(p) }
    fun drag(p: Offset) { idle = 0f; move(p) }
    fun lift(p: Offset) { idle = 0f; up(p) }
    /** What happened since the page last looked */
    fun take() = events.also { events = emptyList() }
    /** The hand and how clearly it shows: soon at first, later once they have tried, and not at all after the first find */
    val hand: Pair<Offset, Float>? get() {
        val wait = patience
        if (!learning || idle <= wait) return null
        val (a, b) = hint() ?: return null
        val t = (idle - wait) % 2.4f / 2.4f
        return a + (b - a) * ease((t - 0.2f) / 0.5f) + Offset(0f, if (a == b) 5 * sin(t * PI.toFloat() * 4) else 0f) to min(1f, min(t / 0.12f, (1 - t) / 0.15f))
    }

    // Shared bits
    protected fun tell(e: Event) { events = events + e }
    protected fun finish(seconds: Float) { ending = seconds }
    protected fun fresh(right: Boolean) = WritePlayItem(made++, if (right) hunt.right(rights++) else hunt.wrong(wrongs++))
    protected fun at(id: Int?) = items.firstOrNull { it.id == id }
    protected val rightOnes get() = items.count { it.find.right && (it.mode == WritePlayItem.Mode.Live || it.mode == WritePlayItem.Mode.Coming || it.mode == WritePlayItem.Mode.Held) }

    companion object {
        const val NEED = 3
        const val WIDTH = 294f
        fun make(kind: WritePlayKind, hunt: WriteHunt, calm: Boolean): WritePlay = when (kind) {
            WritePlayKind.Frog -> WriteFrogPlay(hunt, calm)
            WritePlayKind.Basket -> WriteBasketPlay(hunt, calm)
            WritePlayKind.Cars -> WriteCarsPlay(hunt, calm)
            WritePlayKind.Clouds -> WriteCloudsPlay(hunt, calm)
            WritePlayKind.Bells -> WriteBellsPlay(hunt, calm)
            WritePlayKind.Lantern, WritePlayKind.Bubbles, WritePlayKind.Koi -> WriteLanternPlay(hunt, calm)
        }
    }
}

private typealias Mode = WritePlayItem.Mode
private const val TURN = PI.toFloat()
private fun ease(t: Float): Float { val x = t.coerceIn(0f, 1f); return x * x * (3 - 2 * x) }
/** 0 to 1 with a little overshoot */
private fun spring(t: Float): Float { val x = t.coerceIn(0f, 1f) - 1; return 1 + 3.2f * x * x * x + 2.2f * x * x }
private fun mix(a: Float, b: Float, t: Float) = a + (b - a) * t
private fun mix(a: Offset, b: Offset, t: Float) = a + (b - a) * t
private fun near(a: Offset, b: Offset) = (a - b).getDistance()
private fun between(a: Float, b: Float) = a + (b - a) * Random.nextFloat()

// ---- A lantern at a dark pond

class WriteLanternPlay(hunt: WriteHunt, calm: Boolean) : WritePlay(hunt, calm) {
    var lamp = Offset.Zero; private set
    private var goal = Offset.Zero
    private var cells = listOf<Offset>()
    private var pressed: Int? = null
    private var start = Offset.Zero
    private var inJar = 0
    /** How far the full jar's light has spread */
    private var glow = 0f
    private val jar get() = Offset(48f, h - 62)

    override fun begin() {
        lamp = Offset(150f, h - 84); goal = lamp
        val rows = max(3, ((h - 110) / 68).toInt()); val tall = (h - 110) / rows
        val all = (0 until rows).flatMap { r -> (0..2).map { c -> Offset(52f + c * 95, 52 + tall * (r + 0.5f)) }.filter { it.x > 60 || it.y < h - 150 } }
        val free = all.filter { near(it, lamp) > APART }.shuffled().toMutableList()
        items = List(7) { i ->
            // The right ones start out in the dark, so there is something to look for
            val c = free.removeAt(if (i < NEED) max(0, free.indexOfFirst { near(it, lamp) > LIGHT + 16 }) else 0)
            fresh(i < NEED).apply { hx = c.x + between(-8f, 8f); hy = c.y + between(-7f, 7f); x = hx; y = hy; age = between(0f, 6f) }
        }
        cells = free
    }

    /** 0 is a dim dot in the dark, 1 is in the light */
    fun lit(f: WritePlayItem): Float = when (f.mode) {
        Mode.Won -> 1f
        Mode.Out -> 0f
        else -> max(((LIGHT - near(lamp, f.at)) / 26).coerceIn(0f, 1f), ease((glow * 300 - near(jar, f.at)) / 40))
    }

    /** Out of the lantern's way, and still on the stage */
    private fun aside(p: Offset): Offset {
        val d = near(p, lamp)
        if (d >= APART || inJar >= NEED) return p
        val a = if (d < 1) Offset(0f, -1f) else (p - lamp) / d; val q = lamp + a * APART
        // Pressed against an edge it slips round to the lantern's other side
        return Offset(if (q.x < 26 || q.x > 268) lamp.x - a.x * APART else q.x, if (q.y < 40 || q.y > h - 24) lamp.y - a.y * APART else q.y)
    }

    override fun step(dt: Float) {
        lamp = mix(lamp, goal, min(1f, dt * 14))
        val sway = if (calm) 0.4f else 1f
        for (f in items) {
            f.age += dt; f.t += dt
            when (f.mode) {
                Mode.Won -> {
                    val t = ease(f.t / FLY); f.x = mix(f.hx, jar.x, t); f.y = mix(f.hy, jar.y - 16, t) - sin(t * TURN) * 40
                    if (f.t >= FLY) { inJar++; if (inJar == NEED) { tell(Event.Sound(WriteSounds.Effect.Done)); finish(1.7f) } }
                }
                Mode.Out -> {
                    // Off to another place in the dark
                    val t = min(1f, dt * 3); f.x = mix(f.x, f.hx, t); f.y = mix(f.y, f.hy, t)
                    if (f.t > 1.3f) f.mode = Mode.Live
                }
                else -> {
                    val to = aside(Offset(f.hx + 7 * sway * sin(f.age * 1.1f), f.hy + 5 * sway * sin(f.age * 1.7f))); val t = min(1f, dt * 5); f.x = mix(f.x, to.x, t); f.y = mix(f.y, to.y, t)
                    if (f.red > 0) {
                        f.red -= dt
                        if (f.red <= 0) { cells.lastOrNull()?.let { c -> cells = listOf(Offset(f.hx, f.hy)) + cells.dropLast(1); f.hx = c.x; f.hy = c.y }; f.become(Mode.Out) }
                    }
                }
            }
        }
        items = items.filterNot { it.mode == Mode.Won && it.t >= FLY }
        if (inJar == NEED) glow = min(1f, glow + dt / 0.8f)
    }

    override fun down(p: Offset) {
        start = p
        pressed = items.filter { it.mode == Mode.Live && lit(it) > 0.5f && near(p, it.at) < 38 }.minByOrNull { near(p, it.at) }?.id
        if (pressed == null) carry(p)
    }
    override fun move(p: Offset) { if (pressed != null && near(start, p) < 12) return; pressed = null; carry(p) }
    override fun up(p: Offset) { pressed?.let(::choose); pressed = null }
    private fun carry(p: Offset) { goal = Offset(p.x.coerceIn(18f, 276f), p.y.coerceIn(24f, h - 24)) }

    override fun choose(id: Int) {
        val f = at(id) ?: return
        if (count >= NEED || f.mode != Mode.Live || f.red > 0) return
        if (!f.find.right) { f.red = 0.7f; tell(Event.Wrong); return }
        f.become(Mode.Won); f.hx = f.x; f.hy = f.y; count++; tell(Event.Right(f.find.clip, f.at))
    }

    override fun hint(): Pair<Offset, Offset>? {
        items.firstOrNull { it.find.right && it.mode == Mode.Live && lit(it) > 0.8f }?.let { f -> return Offset(f.x, f.y + 10).let { it to it } }
        val f = items.firstOrNull { it.find.right && it.mode == Mode.Live } ?: return null
        return lamp + Offset(0f, 14f) to mix(lamp, f.at, 0.7f) + Offset(0f, 14f)
    }

    private fun small(f: WritePlayItem) = if (f.mode == Mode.Won) 1 - 0.6f * ease(f.t / FLY) else 1f
    override fun cels() = buildList {
        add(WriteCel.art("night_low", 0f, h)); add(WriteCel.art("stars_top")); add(WriteCel(WriteCel.Shape.Lit("day_low", LIGHT + 6), lamp.x, lamp.y))
        if (glow > 0) add(WriteCel(WriteCel.Shape.Lit("day_low", 300 * ease(glow)), jar.x, jar.y))
        for (f in items) {
            val l = lit(f)
            if (l < 1) { add(WriteCel.dot(f.x, f.y, 9f, 0xFFFFE27A, 0.16f * (1 - l))); add(WriteCel.dot(f.x, f.y, 3.2f, 0xFFFFE27A, (0.55f + 0.35f * sin(f.age * 2.6f)) * (1 - l))) }
            if (l > 0) add(WriteCel.art("firefly", f.x, f.y, small(f), alpha = l))
        }
        add(WriteCel.art("jar_low", 0f, h))
        for (i in 0 until inJar) {
            val a = clock * 1.3f + i * 2.1f; val x = jar.x + 10 * cos(a); val y = jar.y + 6 + 13 * sin(a * 0.8f + i)
            add(WriteCel.dot(x, y, 13f, 0xFFFFE27A, 0.45f)); add(WriteCel.dot(x, y, 5.5f, 0xFFFFE27A))
        }
        if (inJar < NEED) add(WriteCel.art("lantern", lamp.x, lamp.y, turn = (goal.x - lamp.x) * 0.25f))
    }
    override fun tags() = items.map { f -> WriteTag(f.id, f.find.letter, f.x, f.y + 3, 18 * small(f), if (f.mode == Mode.Won) 1 else if (f.red > 0) -1 else 0, lit(f)) }

    private companion object {
        const val LIGHT = 100f; const val FLY = 0.9f
        /** A firefly keeps this far from the lantern, so neither hides the other */
        const val APART = 52f
    }
}

// ---- A hungry frog

/** Tap a dragonfly and the tongue shoots out to it by itself */
class WriteFrogPlay(hunt: WriteHunt, calm: Boolean) : WritePlay(hunt, calm) {
    private enum class Tongue { None, Out, Home }
    private var tongue = Tongue.None
    private var tip = Offset.Zero; private var from = Offset.Zero; private var t = 0f
    /** The dragonfly it is on its way to, and one tapped meanwhile */
    private var target: Int? = null; private var next: Int? = null
    private var held: WriteFind? = null
    private var shake = 0f; private var gulp = 0f; private var party = -1f
    /** Seconds since each lily opened, or -1 */
    private val opened = floatArrayOf(-1f, -1f, -1f)
    /** Seconds each place has been without a dragonfly */
    private val empty = FloatArray(5)
    private val mouth get() = Offset(147f, h - 100)

    private fun home(s: Int) = Offset(places[s].first, 60 + places[s].second * (h - 278))
    fun tagSpot(d: WritePlayItem) = Offset(d.x, d.y + 23)

    override fun begin() {
        tip = mouth
        items = listOf(true, true, false, false, false).shuffled().mapIndexed { s, right -> fresh(right).apply { val p = home(s); slot = s; x = p.x; y = p.y; age = between(0f, 5f) } }
    }

    override fun step(dt: Float) {
        shake = max(0f, shake - dt); gulp = max(0f, gulp - dt)
        for (i in opened.indices) if (opened[i] >= 0) opened[i] += dt
        // The croak waits until the letter's name has been said
        if (party >= 0) { if (party < 0.4f && party + dt >= 0.4f) tell(Event.Sound(WriteSounds.Effect.Croak)); party += dt }
        val sway = if (calm) 0.4f else 1f
        for (d in items) {
            d.age += dt; d.t += dt; d.red = max(0f, d.red - dt)
            val to = home(d.slot) + Offset(11 * sway * sin(d.age * 0.9f), 5 * sway * sin(d.age * 1.7f))
            when (d.mode) {
                Mode.Out -> { d.x += (if (d.slot % 2 == 0) -1 else 1) * 150 * dt; d.y -= 70 * dt }
                Mode.Coming -> { d.x = mix(d.hx, to.x, ease(d.t / 0.9f)); d.y = to.y; if (d.t > 0.9f) d.mode = Mode.Live }
                else -> { d.x = to.x; d.y = to.y }
            }
        }
        items = items.filterNot { it.mode == Mode.Out && (it.x < left - 60 || it.x > right + 60 || it.y < -60) }
        if (count < NEED) for (s in empty.indices) {
            if (items.any { it.slot == s && it.mode != Mode.Out }) continue
            empty[s] += dt
            if (empty[s] <= 0.7f) continue
            empty[s] = 0f
            items = items + fresh(rightOnes == 0 || (rightOnes < 2 && Random.nextBoolean())).apply { slot = s; mode = Mode.Coming; hx = if (places[s].first < 147) left - 50 else right + 50; x = hx; y = home(s).y }
        }
        when (tongue) {
            Tongue.None -> { tip = mouth; next?.let { next = null; choose(it) } }
            Tongue.Out -> {
                // It follows the dragonfly, so it never misses
                val d = at(target)
                if (d == null || d.mode == Mode.Out) pull(null) else {
                    t += dt; val k = ease(t / (OUT * if (calm) 1.6f else 1f)); tip = mix(mouth, tagSpot(d), k)
                    if (k >= 1) { if (d.find.right) catchIt(d) else { d.red = 0.6f; shake = 0.5f; tell(Event.Wrong); pull(null) } }
                }
            }
            Tongue.Home -> {
                t += dt; tip = mix(from, mouth, ease(t / BACK))
                if (t >= BACK) {
                    tongue = Tongue.None
                    if (held != null) {
                        held = null; gulp = 0.45f; opened[count - 1] = 0f; tell(Event.Sound(WriteSounds.Effect.Snap))
                        if (count == NEED) { party = 0f; finish(1.8f); items.forEach { it.mode = Mode.Out } }
                    }
                }
            }
        }
    }

    private fun catchIt(d: WritePlayItem) { count++; tell(Event.Right(d.find.clip, tagSpot(d))); d.become(Mode.Out); empty[d.slot] = 0f; pull(d.find) }
    private fun pull(find: WriteFind?) { held = find; from = tip; t = 0f; target = null; tongue = Tongue.Home }

    override fun down(p: Offset) {
        items.filter { it.mode != Mode.Out }.map { it to min(near(p, tagSpot(it)), near(p, Offset(it.x + (if (places[it.slot].first < 147) 18 else -18), it.y - 6))) }
            .filter { it.second < 40 }.minByOrNull { it.second }?.let { choose(it.first.id) }
    }
    override fun choose(id: Int) {
        val d = at(id) ?: return
        if (count >= NEED || d.mode == Mode.Out) return
        if (tongue != Tongue.None) { next = id; return }
        target = id; t = 0f; tip = mouth; tongue = Tongue.Out
    }

    override fun hint(): Pair<Offset, Offset>? {
        val d = items.firstOrNull { it.find.right && it.mode == Mode.Live }
        return if (tongue != Tongue.None || d == null) null else (tagSpot(d) + Offset(0f, 12f)).let { it to it }
    }

    override fun cels() = buildList {
        add(WriteCel.art("frogpond_low", 0f, h))
        listOf(Offset(40f, h - 76), Offset(250f, h - 80), Offset(70f, h - 28)).forEachIndexed { i, p -> if (opened[i] >= 0) add(WriteCel.art("lily", p.x, p.y, spring(opened[i] / 0.5f))) }
        for (d in items) {
            val f = if (places[d.slot].first < 147) 1f else -1f; val flap = if (calm) 1f else 0.78f + 0.22f * sin(d.age * 34)
            if (d.mode != Mode.Out) add(WriteCel.line(Offset(d.x, d.y - 4), d.at, Offset(d.x, d.y + 6), 2f, 0xFF8A91B0))
            add(WriteCel(WriteCel.Shape.Art("wings"), d.x, d.y - 14 + 14 * flap, f, flap)); add(WriteCel(WriteCel.Shape.Art("dragon_${d.id % 4}"), d.x, d.y, f, 1f))
        }
        val up = tongue != Tongue.None; val k = if (gulp > 0) sin(gulp / 0.45f * TURN) * 0.1f else 0f; val hop = if (party >= 0 && !calm) abs(sin(party * 7)) * 9 * max(0f, 1 - party) else 0f
        add(WriteCel(WriteCel.Shape.Art(if (up) "frog_open" else if (party >= 0) "frog_full" else "frog"), 147 + (if (shake > 0) 6 * sin(shake * 38) else 0f), h - 78 - hop, 1 + k, 1 - k))
        if (up) { add(WriteCel.line(mouth, (mouth + tip) / 2f + Offset(if (tip.x < 147) -12f else 12f, 0f), tip, 10f, 0xFFF0708C)); add(WriteCel.dot(tip.x, tip.y, 9f, 0xFFF0708C)) }
    }
    override fun tags() = buildList {
        for (d in items) if (d.mode != Mode.Out) tagSpot(d).let { add(WriteTag(d.id, d.find.letter, it.x, it.y, ring = if (d.red > 0) -1 else 0)) }
        held?.let { add(WriteTag(-1, it.letter, tip.x, tip.y - 8, ring = 1)) }
        if (party >= 0) {
            val letter = hunt.find(0, listOf(0)).letter
            listOf(88f, 147f, 206f).forEachIndexed { i, x -> val s = spring((party - i * 0.12f) / 0.35f); if (s > 0) add(WriteTag(-2 - i, letter, x, h - (if (i == 1) 232 else 212) + 30 * (1 - s), 18 * max(0.05f, s), 1)) }
        }
    }

    private companion object {
        const val OUT = 0.2f; const val BACK = 0.3f
        val places = listOf(62f to 0f, 222f to 0.15f, 138f to 0.5f, 236f to 0.86f, 56f to 1f)
    }
}

// ---- A basket under falling apples

class WriteBasketPlay(hunt: WriteHunt, calm: Boolean) : WritePlay(hunt, calm) {
    private var bx = 147f; private var goal = 147f; private var wait = 0.2f; private var dip = 0f
    private var last = listOf(2); private var run = 0
    private val rim get() = h - 94
    private val sag get() = if (dip > 0) 6 * sin(dip / 0.3f * TURN) else 0f

    override fun begin() { grow(false, 1); items[0].mode = Mode.Live; items[0].y = 120f; wait = 0.5f }

    private fun grow(right: Boolean, lane: Int? = null) {
        val l = lane ?: lanes.indices.filter { it !in last }.random()
        last = listOf(last.last(), l); run = if (right) 0 else run + 1
        items = items + fresh(right).apply { x = lanes[l] + between(-8f, 8f); y = 50f; mode = Mode.Coming; vy = between(58f, 70f) * (if (calm) 0.7f else 1f) }
    }

    override fun step(dt: Float) {
        bx = mix(bx, goal, min(1f, dt * 16)); dip = max(0f, dip - dt); wait -= dt
        if (count < NEED && wait <= 0 && items.count { it.mode == Mode.Coming || it.mode == Mode.Live } < 3) { grow(rightOnes == 0 && (run >= 1 || Random.nextBoolean()) || run >= 2); wait = if (calm) 2.6f else 2f }
        for (a in items) {
            a.t += dt; a.age += dt; a.red = max(0f, a.red - dt)
            when (a.mode) {
                Mode.Coming -> if (a.t > 0.8f) a.become(Mode.Live)
                Mode.Live -> {
                    val before = a.y; a.y += a.vy * dt; val line = rim - 34
                    if (before < line && a.y >= line && abs(a.x - bx) < 52 && count < NEED) {
                        dip = 0.3f
                        if (a.find.right) {
                            a.become(Mode.Won); a.hx = a.x - bx; a.hy = a.y - rim; a.slot = count++; tell(Event.Right(a.find.clip, a.at))
                            if (count == NEED) { tell(Event.Sound(WriteSounds.Effect.Done)); finish(1.3f) }
                        } else { a.become(Mode.No); a.red = 1f; a.vx = if (a.x < bx) -95f else 95f; a.vy = -170f; tell(Event.Wrong) }
                    } else if (a.y >= h - 46) { a.become(Mode.Out); a.vx = if (a.x < 147) -46f else 46f }
                }
                Mode.Won -> { val k = ease(a.t / 0.2f); val p = pile[a.slot]; a.x = bx + mix(a.hx, p.x, k); a.y = rim + mix(a.hy, p.y, k) + sag }
                Mode.No -> { a.x += a.vx * dt; a.vy += 430 * dt; a.y += a.vy * dt; if (a.y >= h - 46) a.become(Mode.Out) }
                Mode.Out -> { a.x += a.vx * dt; a.y = h - 46 }
                Mode.Held -> Unit
            }
            // The basket is full: what is still in the air fades away
            if (count == NEED && (a.mode == Mode.Live || a.mode == Mode.Coming)) a.become(Mode.Held)
        }
        items = items.filterNot { (it.mode == Mode.Out && it.t > 1) || (it.mode == Mode.Held && it.t > FADE) }
    }

    override fun down(p: Offset) { goal = p.x.coerceIn(64f, 230f) }
    override fun move(p: Offset) = down(p)
    override fun choose(id: Int) { at(id)?.let { down(it.at) } }
    override fun hint() = Offset(bx, rim + 20) to Offset(if (bx < 147) bx + 90 else bx - 90, rim + 20)

    private fun gone(a: WritePlayItem) = if (a.mode == Mode.Held) 1 - min(1f, a.t / FADE) else 1 - ease((a.t - 0.4f) / 0.6f)
    /** An apple keeps its colour from the branch to the basket, and no colour gives the letter away */
    private fun apple(a: WritePlayItem): WriteCel {
        val name = listOf("apple_red", "apple_green", "apple_yellow")[a.id % 3]
        return when (a.mode) {
            Mode.Coming -> WriteCel.art(name, a.x, a.y, 0.4f + 0.6f * spring(a.t / 0.6f), if (calm) 0f else 9 * sin(a.t * 14))
            Mode.Won -> WriteCel.art(name, a.x, a.y, turn = listOf(-10f, 10f, 0f)[a.slot] * ease(a.t / 0.2f))
            Mode.No -> WriteCel.art(name, a.x, a.y, turn = a.t * a.vx * 1.6f)
            Mode.Out -> WriteCel.art(name, a.x, a.y, turn = a.t * a.vx * 1.6f, alpha = gone(a))
            Mode.Held -> WriteCel.art(name, a.x, a.y, alpha = gone(a))
            else -> WriteCel.art(name, a.x, a.y)
        }
    }
    override fun cels() = buildList {
        add(WriteCel.art("orchard_low", 0f, h))
        items.filter { it.mode == Mode.Coming }.mapTo(this, ::apple)
        add(WriteCel.art("leaves_top"))
        val falling = items.filter { it.mode == Mode.Live }
        if (!calm) for (a in falling) for (d in listOf(-12f, 0f, 12f)) { val x = a.x + d; add(WriteCel.line(Offset(x, a.y - 48), Offset(x, a.y - 56), Offset(x, a.y - 64), 4f, 0xFFFFFFFF, 0.8f * ease((a.y - 100) / 24))) }
        items.filter { it.mode == Mode.Live || it.mode == Mode.Held }.mapTo(this, ::apple)
        add(WriteCel.art("basket_back", bx, rim + sag)); items.filter { it.mode == Mode.Won }.mapTo(this, ::apple); add(WriteCel.art("basket_front", bx, rim + sag))
        items.filter { it.mode == Mode.No || it.mode == Mode.Out }.mapTo(this, ::apple)
    }
    override fun tags() = items.map { a -> WriteTag(a.id, a.find.letter, a.x, a.y, 17f, if (a.mode == Mode.Won) 1 else if (a.red > 0) -1 else 0, if (a.mode == Mode.Coming) ease((a.t - 0.3f) / 0.4f) else if (a.mode == Mode.Out || a.mode == Mode.Held) gone(a) else 1f) }

    private companion object {
        const val FADE = 0.25f
        val pile = listOf(Offset(-28f, -34f), Offset(28f, -34f), Offset(0f, -52f))
        val lanes = listOf(44f, 96f, 147f, 198f, 250f)
    }
}

// ---- A garage

class WriteCarsPlay(hunt: WriteHunt, calm: Boolean) : WritePlay(hunt, calm) {
    private var run = 0
    /** Seconds since each door began to roll up, or -1; and what is left of a shut door's rattle */
    private val doors = floatArrayOf(-1f, -1f, -1f)
    private var rattle = 0f
    var pressed = 0f; private set
    /** They have sent a car on themselves */
    private var sent = false
    private val road get() = h - 154
    /** Drive away. A tap on the car itself, or on the door, parks it. */
    val button get() = Offset(147f, h - 60)
    private fun bay(i: Int) = 62f + 85 * min(i, 2)
    /** The car by the garage now, or nearly */
    private val front get() = items.firstOrNull { it.mode == Mode.Live }

    override fun begin() { arrive(true, 210f); arrive(false, 350f) }
    private fun arrive(right: Boolean, at: Float) { run = if (right) 0 else run + 1; items = items + fresh(right).apply { x = at; y = road } }

    override fun step(dt: Float) {
        rattle = max(0f, rattle - dt); pressed = max(0f, pressed - dt)
        for (i in doors.indices) if (doors[i] >= 0) doors[i] += dt
        val pace = if (calm) 95f else 190f; var ahead: Float? = null
        for (c in items) {
            c.age += dt; c.red = max(0f, c.red - dt); c.y = road
            when (c.mode) {
                Mode.Live -> {
                    val first = ahead == null; val stop = max(if (first) bay(count) else 0f, (ahead ?: -999f) + 134)
                    if (c.x > stop) c.x = max(stop, c.x - min(pace, (c.x - stop) * 4 + 26) * dt) else if (first) c.t += dt
                    // Nobody opened: it drives on
                    if (first && c.t > STAY && count < NEED) c.become(Mode.Out)
                    ahead = c.x
                }
                Mode.Out -> { c.t += dt; c.x -= min(190f, 60 + c.t * 220) * dt; if (c.x > bay(count) - 128) ahead = c.x }
                Mode.Won -> {
                    // Beep, beep: in its place, once its name has been said
                    if (c.t < PARK && c.t + dt >= PARK) tell(Event.Sound(WriteSounds.Effect.Beep))
                    c.t += dt; c.x = mix(c.x, bay(c.slot), min(1f, dt * 8))
                    // The next one waits until it is off the road
                    if (c.t < PARK * 0.8f) ahead = c.x
                }
                else -> Unit
            }
        }
        items = items.filterNot { it.mode == Mode.Out && it.x < left - 66 }
        if (count < NEED && items.count { it.mode == Mode.Live } < 2) arrive(run >= 2 || (rightOnes == 0 && Random.nextBoolean()), max(right + 64, (items.maxOfOrNull { it.x } ?: 0f) + 134))
    }

    /** Not this letter: the car at the front drives on, and nothing is wrong. A right one comes round again. */
    fun driveAway() {
        if (count >= NEED) return
        pressed = 0.16f; tell(Event.Touch)
        val c = front
        if (c == null || c.x - bay(count) >= 70) return
        c.become(Mode.Out); sent = true; tell(Event.Sound(WriteSounds.Effect.Beep))
    }

    fun open() {
        if (count >= NEED) return
        tell(Event.Touch)
        val c = front
        if (c == null || c.x - bay(count) >= 70) { rattle = 0.4f; return }
        if (!c.find.right) { c.red = 1.2f; c.mode = Mode.Out; c.t = -0.35f; rattle = 0.4f; tell(Event.Wrong); tell(Event.Sound(WriteSounds.Effect.Beep)); return }
        c.become(Mode.Won); c.slot = count; doors[count] = 0f
        count++; tell(Event.Right(c.find.clip, Offset(c.x, road)))
        if (count == NEED) finish(2.2f)
    }
    override fun down(p: Offset) {
        if (abs(p.x - button.x) < 90 && abs(p.y - button.y) < 36) return driveAway()
        val onDoor = abs(p.x - bay(count)) < 42 && p.y > h - 372 && p.y < h - 256
        val onCar = front?.let { abs(p.x - it.x) < 60 && abs(p.y - road) < 48 } ?: false
        if (onDoor || onCar) open()
    }
    override fun choose(id: Int) { if (front?.id == id) open() }
    /** The first wrong car shows what the button is for */
    override val learning get() = count == 0 || !sent
    override val patience get() = if (count > 0) 3f else super.patience
    override fun hint(): Pair<Offset, Offset>? {
        val c = front
        if (c == null || c.x - bay(count) >= 20 || (if (c.find.right) count > 0 else sent)) return null
        return (if (c.find.right) Offset(c.x + 24, road + 22) else button + Offset(40f, 8f)).let { it to it }
    }

    private fun parked(c: WritePlayItem) = ease((c.t - 0.3f) / (PARK - 0.3f))
    override fun cels() = buildList {
        add(WriteCel.art("street_low", 0f, h))
        for (i in 0..2) {
            val x = bay(i)
            // Inside, once it has driven in
            items.firstOrNull { it.mode == Mode.Won && it.slot == i }?.let { c -> val k = parked(c); if (k > 0.55f) add(WriteCel.art("back_${c.id % 5}", x, h - 276 + 26 * (1 - (k - 0.55f) / 0.45f), alpha = min(1f, (k - 0.55f) / 0.2f))) }
            val up = if (doors[i] < 0) 0f else 76 * ease(doors[i] / 0.45f); val shiver = if (i == count && rattle > 0) 2.4f * sin(rattle * 60) else 0f
            add(WriteCel.art("garage_door", x + shiver, h - 352 - up, clip = Rect(Offset(x - 34, h - 352), Size(68f, 92f))))
        }
        for (c in items) {
            if (c.mode == Mode.Won) {
                val k = parked(c); if (k < 0.7f) { val s = 1 - 0.5f * k; add(WriteCel(WriteCel.Shape.Art("car_${c.id % 5}"), c.x, mix(road, h - 262, k), s * (1 - 0.5f * k), s, alpha = min(1f, (0.7f - k) / 0.2f))) }
            } else { val still = c.mode == Mode.Live && c.t > 0; add(WriteCel.art("car_${c.id % 5}", c.x + (if (c.red > 0.85f) 3 * sin(c.red * 60) else 0f), road + (if (still || calm) 0f else 1.2f * sin(c.age * 22)))) }
        }
    }
    override fun tags() = items.map { c ->
        if (c.mode != Mode.Won) WriteTag(c.id, c.find.letter, c.x, road + 3, 17f, if (c.red > 0) -1 else 0)
        else parked(c).let { k -> WriteTag(c.id, c.find.letter, c.x, mix(road + 3, h - 283, k), mix(17f, 13f, k), 1) }
    }

    private companion object { const val STAY = 6f; const val PARK = 1.2f }
}

// ---- Rain clouds

class WriteCloudsPlay(hunt: WriteHunt, calm: Boolean) : WritePlay(hunt, calm) {
    private var held: Int? = null
    /** The finger, and how far from the cloud's middle it took hold: the cloud slides under it, so it lands on the pot they point at */
    private var finger = Offset.Zero; private var grip = Offset.Zero
    private val goal get() = Offset((finger.x + grip.x).coerceIn(left, right), max(20f, finger.y + grip.y))
    /** Seconds since the rain reached each pot, or -1 */
    private val grown = floatArrayOf(-1f, -1f, -1f)
    private var taken = setOf<Int>()
    private val empty = FloatArray(4)
    private var bow = -1f
    /** Lower than this, a cloud is over the flowers */
    val low get() = h - 268

    private fun lane(s: Int) = Offset(lanes[s] + 24 * sin(clock * (if (calm) 0.2f else 0.42f)), 52 + s * (h - 316) / 3)

    override fun begin() { items = listOf(true, true, false, false).shuffled().mapIndexed { s, right -> fresh(right).apply { slot = s; x = lane(s).x; y = lane(s).y } } }

    override fun step(dt: Float) {
        for (i in grown.indices) if (grown[i] >= 0) grown[i] += dt
        if (bow >= 0) bow += dt
        for (c in items) {
            c.t += dt; c.age += dt; c.red = max(0f, c.red - dt)
            when (c.mode) {
                Mode.Held -> { val k = min(1f, dt * 20); grip *= max(0f, 1 - dt * 5); c.x = mix(c.x, goal.x, k); c.y = mix(c.y, goal.y, k) }
                Mode.Won -> {
                    val k = ease(c.t / 0.25f); c.x = mix(c.hx, pots[c.slot], k); c.y = mix(c.hy, h - 236, k)
                    if (c.t > 0.5f && grown[c.slot] < 0) grown[c.slot] = 0f
                    if (c.t >= RAIN && count == NEED && bow < 0 && items.none { it.mode == Mode.Won && it.t < RAIN }) { bow = 0f; tell(Event.Sound(WriteSounds.Effect.Done)); finish(1.6f) }
                }
                Mode.No -> if (c.red <= 0) c.become(Mode.Live)
                Mode.Coming -> { val to = lane(c.slot); c.x = mix(c.hx, to.x, ease(c.t / 0.9f)); c.y = to.y; if (c.t > 0.9f) c.mode = Mode.Live }
                else -> { val to = lane(c.slot); val k = min(1f, dt * 4); c.x = mix(c.x, to.x, k); c.y = mix(c.y, to.y, k) }
            }
        }
        items = items.filterNot { it.mode == Mode.Won && it.t > RAIN + 0.4f }
        // Pulled right down to the flowers: no need to let go
        at(held)?.let { if (it.y > h - 226) drop(it) }
        if (count >= NEED) return
        for (s in empty.indices) {
            if (items.any { it.slot == s && it.mode != Mode.Won }) continue
            empty[s] += dt
            if (empty[s] <= 0.6f) continue
            empty[s] = 0f
            items = items + fresh(rightOnes == 0 || (rightOnes < 2 && Random.nextBoolean())).apply { slot = s; mode = Mode.Coming; hx = if (s % 2 == 0) left - 70 else right + 70; x = hx; y = lane(s).y }
        }
    }

    override fun down(p: Offset) {
        if (held != null || count >= NEED) return
        val c = items.filter { (it.mode == Mode.Live || it.mode == Mode.Coming) && abs(it.x - p.x) < 58 && abs(it.y - p.y) < 42 }.minByOrNull { near(p, it.at) } ?: return
        held = c.id; finger = p; grip = c.at - p; c.mode = Mode.Held
        // On top of the others while it is carried
        items = items - c + c; tell(Event.Touch)
    }
    override fun move(p: Offset) { finger = p }
    override fun up(p: Offset) { val c = at(held); held = null; if (c != null) { if (max(c.y, goal.y) > low) drop(c) else c.mode = Mode.Live } }
    override fun choose(id: Int) { val c = at(id) ?: return; if (held == null && count < NEED && c.mode == Mode.Live) drop(c, c.x) }

    private fun drop(c: WritePlayItem, over: Float = finger.x) {
        held = null
        if (!c.find.right) { c.become(Mode.No); c.red = 0.7f; tell(Event.Wrong); return }
        val pot = pots.indices.filter { it !in taken }.minBy { abs(pots[it] - over) }
        taken = taken + pot; empty[c.slot] = 0f
        c.become(Mode.Won); c.hx = c.x; c.hy = c.y; c.slot = pot
        count++; tell(Event.Right(c.find.clip, c.at)); tell(Event.Sound(WriteSounds.Effect.Rain))
    }

    override fun hint(): Pair<Offset, Offset>? {
        val c = items.firstOrNull { it.find.right && it.mode == Mode.Live }
        if (held != null || c == null) return null
        return c.at + Offset(6f, 18f) to Offset(pots.minBy { abs(it - c.x) } + 6, h - 200)
    }

    private fun shaken(c: WritePlayItem) = c.x + if (c.mode == Mode.No) 6 * sin(c.red * 38) else 0f
    private fun fade(c: WritePlayItem) = if (c.mode == Mode.Won) 1 - ease((c.t - RAIN) / 0.4f) else 1f
    override fun cels() = buildList {
        add(WriteCel.art("sun_top"))
        if (bow >= 0) add(WriteCel.art("rainbow_low", 0f, h, alpha = ease(bow / 0.9f)))
        add(WriteCel.art("hill_low", 0f, h))
        pots.forEachIndexed { i, x ->
            val g = if (grown[i] < 0) 0f else min(1f, grown[i] / 1.1f)
            if (g < 0.3f) add(WriteCel.art("sprout", x, h - 72, alpha = 1 - g / 0.3f))
            if (g > 0) add(WriteCel.art("flower_$i", x, h - 72, 0.12f + 0.88f * spring(g)))
            add(WriteCel.art("pot", x, h - 72))
        }
        for (c in items) {
            val fade = fade(c); val wet = if (c.mode == Mode.Won) ease(c.t / 0.4f) else 0f
            if (c.mode == Mode.Won && c.t > 0.25f) for (n in 0 until 11) {
                val fall = (c.t * (if (calm) 1f else 1.9f) + n * 0.37f) % 1; val x = c.x - 32 + (n * 23) % 66; val y = c.y + 28 + 84 * fall
                add(WriteCel.line(Offset(x, y), Offset(x - 2, y + 6), Offset(x - 4, y + 12), 4.2f, 0xFF5FA9D6, min(1f, (1 - fall) * 3) * min(1f, fall * 5) * fade * min(1f, (c.t - 0.25f) * 4)))
            }
            val x = shaken(c); val s = if (c.mode == Mode.Held) 1.08f else 1f
            add(WriteCel.art(if (c.red > 0) "cloud_no" else "cloud", x, c.y, s, alpha = fade)); if (wet > 0) add(WriteCel.art("cloud_wet", x, c.y, s, alpha = wet * fade))
        }
    }
    override fun tags() = items.map { c -> WriteTag(c.id, c.find.letter, shaken(c), c.y - 4, if (c.mode == Mode.Held) 19.5f else 18f, if (c.mode == Mode.Won) 1 else if (c.red > 0) -1 else 0, fade(c), c.mode != Mode.Won && c.red <= 0) }

    private companion object {
        const val RAIN = 2f
        val pots = listOf(56f, 147f, 238f)
        val lanes = listOf(80f, 212f, 84f, 214f)
    }
}

// ---- The long sounds' review: leaves to feed, then who comes out

/** Leaves on a branch, some short and some long, over a short and a long caterpillar. She stays quiet until one is eaten, so the child reads it. A wrong leaf swings back. */
class WriteFeedPlay(hunt: WriteHunt.Sounds, calm: Boolean) : WritePlay(hunt, calm) {
    private val all = hunt.pop.size
    private var held: Int? = null; private var grip = Offset.Zero; private var start = Offset.Zero
    /** Tapped, not dragged: the caterpillar tapped next gets it */
    var picked: Int? = null; private set
    /** Seconds each caterpillar goes on chewing: the short one, the long one */
    private val chew = floatArrayOf(0f, 0f); private var eaten = 0; private var full = -1f

    fun mouth(long: Boolean) = Offset(if (long) 138f else 42f, h - 92)
    private fun home(slot: Int) = Offset(listOf(52f, 147f, 242f)[slot % 3], 26 + (h - 164) * (if (slot < 3) 0.27f else 0.66f) + listOf(0f, 10f, -4f)[slot % 3])

    override fun begin() {
        items = (0 until all).shuffled().mapIndexed { slot, n -> WritePlayItem(n, hunt.find(n, emptyList())).apply { this.slot = slot; val p = home(slot); x = p.x; y = p.y; age = between(0f, 6f) } }
    }

    override fun step(dt: Float) {
        for (i in chew.indices) chew[i] = max(0f, chew[i] - dt)
        for (f in items) {
            f.age += dt; f.t += dt; f.red = max(0f, f.red - dt)
            if (f.mode == Mode.Won) {
                val to = mouth(f.find.right); val p = mix(Offset(f.hx, f.hy), to, ease(f.t / BITE)); f.x = p.x; f.y = p.y
                if (f.t >= BITE) { eaten++; chew[if (f.find.right) 1 else 0] = 0.8f; tell(Event.Right(f.find.clip, to)); if (eaten == all) full = 0f }
            } else if (f.mode == Mode.Live) { val p = mix(f.at, home(f.slot), min(1f, dt * 9)); f.x = p.x; f.y = p.y }
        }
        items = items.filterNot { it.mode == Mode.Won && it.t >= BITE }
        // Once the last sound has been said
        if (full >= 0) { if (full < 1.5f && full + dt >= 1.5f) { tell(Event.Sound(WriteSounds.Effect.Done)); finish(1.1f) }; full += dt }
    }

    /** Which caterpillar is here: the long one, the short one, or neither */
    private fun eater(p: Offset): Boolean? = if (p.y > h - 185) p.x > 98 else null

    override fun down(p: Offset) {
        start = p
        val f = items.filter { it.mode == Mode.Live && near(p, it.at) < 48 }.minByOrNull { near(p, it.at) }
        if (f != null) { f.mode = Mode.Held; held = f.id; grip = f.at - p; items = items - f + f; tell(Event.Touch); return }
        val id = picked ?: return; val long = eater(p) ?: return
        picked = null; give(id, long)
    }
    override fun move(p: Offset) { val f = at(held) ?: return; f.x = (p.x + grip.x).coerceIn(left + 20, right - 20); f.y = (p.y + grip.y).coerceIn(30f, h - 20) }
    override fun up(p: Offset) {
        val f = at(held) ?: return
        held = null; f.mode = Mode.Live
        if (near(start, p) < 10) { picked = if (picked == f.id) null else f.id; return }
        picked = null
        eater(f.at)?.let { give(f.id, it) }
    }
    fun give(id: Int, long: Boolean) {
        val f = at(id) ?: return
        if (f.mode != Mode.Live) return
        if (f.find.right != long) { f.red = 0.7f; tell(Event.Wrong); return }
        f.become(Mode.Won); f.hx = f.x; f.hy = f.y; count++
    }
    /** TalkBack takes a leaf, then gives it to one of them */
    override fun choose(id: Int) { picked = id }
    fun feed(long: Boolean) { val id = picked ?: return; picked = null; give(id, long) }

    override fun hint(): Pair<Offset, Offset>? {
        val f = items.firstOrNull { it.slot == 4 && it.mode == Mode.Live } ?: return null
        return Offset(f.x, f.y + 12) to mouth(f.find.right) + Offset(8f, 6f)
    }

    fun size(f: WritePlayItem) = if (f.mode == Mode.Won) 1 - 0.75f * ease(f.t / BITE) else if (f.mode == Mode.Held || f.id == picked) 1.12f else 1f
    fun turn(f: WritePlayItem) = if (f.mode == Mode.Live) (if (calm) 1 else 3) * sin(f.age * 1.3f) + (if (f.red > 0) 14 * sin(f.red * 26) * f.red else 0f) else 0f

    override fun tags() = emptyList<WriteTag>()
    override fun cels() = buildList {
        add(WriteCel.art("meadow_low", 0f, h))
        for (slot in 0 until all) {
            val p = home(slot); val top = Offset(p.x, 18f); val end = Offset(p.x, p.y - 50)
            add(WriteCel.line(top, top, end, 3.5f, 0xFF5E9E50))
            if (items.none { it.slot == slot && it.mode == Mode.Live && near(p, it.at) < 14 }) add(WriteCel.dot(end.x, end.y, 4f, 0xFF5E9E50))
        }
        add(WriteCel.art("twig_top"))
        for ((i, name) in listOf("cat_short", "cat_long").withIndex()) {
            val bob = if (chew[i] > 0) sin(chew[i] * 26) * 0.07f else 0f
            add(WriteCel(WriteCel.Shape.Art(name), if (i == 0) 46f else 142f, h - 98, 0.95f * (1 - bob * 0.4f), 0.95f * (1 + bob)))
        }
    }

    private companion object { const val BITE = 0.32f }
}

/** The caterpillar is full and has wrapped itself up. Three taps: it wobbles, it cracks, it opens, and the butterfly flies down to the chest. */
class WriteOutPlay(hunt: WriteHunt, calm: Boolean) : WritePlay(hunt, calm) {
    /** Seconds since it opened, or -1 */
    var open = -1f; private set
    private var shake = 0f

    override fun begin() {}
    override fun step(dt: Float) {
        shake = max(0f, shake - dt)
        if (open < 0) return
        if (open < LAND && open + dt >= LAND) { tell(Event.Sound(WriteSounds.Effect.Snap)); tell(Event.Touch); finish(1.4f) }
        open += dt
    }
    override fun down(p: Offset) = tap()
    fun tap() {
        if (open >= 0 || shake >= 0.3f) return
        count++; shake = 0.65f
        // No line to say: only the pop and the sparkle
        tell(Event.Right("", Offset(147f, 160f)))
        if (count == NEED) { open = 0f; tell(Event.Sound(WriteSounds.Effect.Done)) }
    }
    override fun choose(id: Int) = tap()
    override fun hint() = Offset(158f, 196f).let { it to it }

    override fun tags() = emptyList<WriteTag>()
    override fun cels() = buildList {
        val sway = (if (calm) 0.8f else 2.2f) * sin(clock * 1.5f) + (if (shake > 0) 15 * shake * sin(shake * 30) else 0f)
        add(WriteCel.art("garden_low", 0f, h)); add(WriteCel.art("bough_top"))
        if (open >= 0) add(WriteCel.art("wrap_half", 147f, 50f, 1.35f, sway * 0.5f)) else {
            add(WriteCel.art("wrap", 147f, 50f, 1.35f, sway))
            if (count > 1) add(WriteCel.art("wrap_crack", 147f, 50f, 1.35f, sway))
        }
    }

    /** In front of the chest */
    override fun top(): List<WriteCel> {
        if (open < 0) return emptyList()
        val t = ease((open - HOVER) / (LAND - HOVER)); val from = Offset(147f, 212f); val bend = Offset(330f, h * 0.5f); val to = Offset(147f, h - 157)
        val p = mix(mix(from, bend, t), mix(bend, to, t), t) + Offset(0f, if (t < 1) 5 * sin(open * 4) * (1 - t) else 0f)
        val k = mix(1.05f, 0.62f, t) * max(0f, spring(open / 0.55f)); val beat = 0.74f + 0.26f * cos(open * (if (calm) 3 else if (t < 1) 13 else 4)); val turn = if (t > 0 && t < 1) 16 * sin(t * 2 * TURN) else 0f
        return listOf(WriteCel(WriteCel.Shape.Art("fly_wing"), p.x, p.y, k * beat, k, turn), WriteCel(WriteCel.Shape.Art("fly_wing"), p.x, p.y, -k * beat, k, turn), WriteCel.art("fly_body", p.x, p.y, k, turn))
    }
    /** The chest comes up as it opens, and dips when the butterfly lands */
    val chest get() = if (open < 0) 0f else ease(open / 0.5f)
    val dip get() = if (open > LAND) 1 - 0.09f * max(0f, sin((open - LAND) * 14)) * max(0f, 1 - (open - LAND) * 2) else 1f

    private companion object { const val HOVER = 1.3f; const val LAND = 3.3f }
}

// ---- Bells on a frame

/** Four bells, each with a letter. The ones with a doubled mark swing and ring; then a new letter is on them. */
class WriteBellsPlay(hunt: WriteHunt, calm: Boolean) : WritePlay(hunt, calm) {
    /** An "n" floating out of a bell */
    class Note(val id: Int, val at: Offset, val size: Float, val alpha: Float)
    private var next = 0

    private val beams get() = listOf(60f, 60 + max(150f, (h - 168) / 2))
    private fun hook(s: Int) = Offset(if (s % 2 == 0) 82f else 212f, beams[s / 2] + 12)

    override fun begin() { items = listOf(true, true, false, false).shuffled().mapIndexed { s, right -> fresh(right).apply { slot = s; t = 1f; age = s.toFloat() } } }

    override fun step(dt: Float) {
        for (b in items) { b.t += dt; b.age += dt; b.red = max(0f, b.red - dt) }
        if (count >= NEED) return
        // Another letter on the same bell; there is always one left to ring
        for (b in items) if (b.mode == Mode.Won && b.t > SWING) {
            next++
            val new = fresh(rightOnes == 0 || next % 2 == 0).apply { slot = b.slot; age = b.age }
            items = items.map { if (it.id == b.id) new else it }
        }
    }

    override fun down(p: Offset) { items.firstOrNull { val a = hook(it.slot); abs(p.x - a.x) < 58 && p.y > a.y - 14 && p.y < a.y + 104 }?.let { choose(it.id) } }
    override fun choose(id: Int) {
        val b = at(id) ?: return
        if (count >= NEED || b.mode != Mode.Live || b.red > 0) return
        if (!b.find.right) { b.red = 0.7f; tell(Event.Wrong); return }
        b.become(Mode.Won); count++
        tell(Event.Right(b.find.clip, hook(b.slot) + Offset(0f, 46f))); tell(Event.Sound(WriteSounds.Effect.Bell))
        if (count == NEED) finish(2.3f)
    }
    override fun hint(): Pair<Offset, Offset>? {
        val b = items.firstOrNull { it.find.right && it.mode == Mode.Live } ?: return null
        val p = hook(b.slot) + Offset(12f, 62f); return p to p
    }

    /** Which way a bell hangs just now */
    private fun turn(b: WritePlayItem) = if (b.mode == Mode.Won) (if (calm) 5 else 15) * sin(b.t * 10.5f) * max(0f, 1 - b.t / SWING) else if (b.red > 0) 3 * sin(b.red * 50) else if (calm) 0f else 0.8f * sin(b.age * 1.2f)
    override fun cels() = buildList {
        add(WriteCel.art("belltop")); add(WriteCel.art("bellhill_low", 0f, h))
        for (x in listOf(23f, 271f)) add(WriteCel.line(Offset(x, 51f), Offset(x, 51f), Offset(x, h - 63), 14f, 0xFFA46C3A))
        for (y in beams) add(WriteCel.art("beam", 0f, y))
        for (b in items) {
            val a = hook(b.slot); val t = turn(b)
            if (b.mode == Mode.Won) add(WriteCel.art("bell_waves", a.x, a.y, 0.98f, alpha = ((SWING - b.t) * 2).coerceIn(0f, 1f)))
            add(WriteCel.art("clapper_${b.slot}", a.x, a.y, 0.98f, turn = t * 1.35f)); add(WriteCel.art("bell_${b.slot}", a.x, a.y, 0.98f, turn = t))
        }
    }
    override fun tags() = items.map { b ->
        val a = hook(b.slot); val t = turn(b) * TURN / 180
        WriteTag(b.id, b.find.letter, a.x - 45 * sin(t), a.y + 45 * cos(t), 17 * if (b.mode == Mode.Won) 1f else spring(b.t / 0.35f), if (b.mode == Mode.Won) 1 else if (b.red > 0) -1 else 0)
    }
    val notes get() = items.filter { it.mode == Mode.Won && it.t < SWING }.flatMap { b ->
        (0 until 3).mapNotNull { n ->
            val t = (b.t - n * 0.28f) / 1.2f; val a = hook(b.slot)
            if (t <= 0 || t >= 1) null else Note(b.id * 3 + n, Offset(a.x + 44 + n % 2 * 16, a.y + 78 + 40 * t), 20f + n * 4, min(1f, t * 6) * (1 - t))
        }
    }

    private companion object { const val SWING = 1.9f }
}
