package com.alifba.alifba.presenation.garden

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/** One moving picture, this moment: [picture] is an animal's movement and [step] which picture of it */
class GardenSprite(
    val picture: String,
    val step: Int,
    val x: Float,
    val y: Float,
    /** How high above the ground it is */
    val lift: Float = 0f,
    val layer: Layer = Layer.Ground,
    val flip: Boolean = false,
    val scale: Float = 1f,
    val alpha: Float = 1f,
    val angle: Float = 0f,
    /** Flattens it after turning, for fish seen from above */
    val squash: Float = 1f,
    /** Half the width of the soft shadow under it */
    val shadow: Float = 0f,
    /** Drawn just after things that stand at this y */
    val sort: Float = y
) { enum class Layer { Water, Ground, Air } }

/** A petal, star, heart, seed, drop or puff of smoke */
class GardenBit(
    val shape: Shape, val color: Int, var x: Float, var y: Float, var vx: Float, var vy: Float,
    val gravity: Float = 90f, var turn: Float = 0f, val spin: Float = 0f, val life: Float = 1.3f
) {
    enum class Shape { Petal, Star, Heart, Seed, Drop, Smoke }
    var age = 0f
}

/**
 * Everything that moves by itself in the garden: the kitten, the guests, the pond friends, the balloon, petals and
 * splashes. It only works out where each one is and which picture it shows; MyGardenView draws them. Moved over from
 * the playable mock (garden-mock/game.js). iOS: MyGardenLife.swift.
 *
 * [calm] is the system's "remove animations": guests are there but keep still.
 */
class MyGardenLife(private val ground: MyGardenGround, private val calm: Boolean) {
    private companion object {
        const val TAU = (PI * 2).toFloat()
        const val HALF_TURN = PI.toFloat()
        val onFoot = setOf("squirrel", "squirrel2", "rabbit")
        val birdSeats = setOf("rock", "stump", "bench", "boat", "hollowlog", "hay", "well", "picnictable", "trough", "tent")
        val stars = listOf(0xFFFFF6C8.toInt(), 0xFFFFFFFF.toInt(), 0xFFF6D365.toInt())
        val water = listOf(0xFFE2F6F9.toInt(), 0xFFC9EDF2.toInt(), 0xFFBFE6F2.toInt())
        val pads = listOf(Triple(926f, 1173f, true), Triple(1169f, 1058f, false))
    }

    private val table = ground.table
    var time = 0f; private set
    val bits = ArrayList<GardenBit>()
    /** Where the child's things are, for guests to sit on */
    var placed: Map<String, GardenSpot> = emptyMap()
    private var dying = false
    private var smoke = 1f
    private var push = 0f

    private val flyers = ArrayList<Flyer>()
    private val runners = ArrayList<Runner>()
    private val kitten = Kitten()
    private var ducks: Ducks? = null
    private val fish = ArrayList<Fish>()
    private var frog: Frog? = null
    private var balloon: Balloon? = null
    private val little = ArrayList<Little>()

    val swingAngle get() = if (calm) 0f else sin(time * 1.7f) * (0.035f + push * 0.42f)

    private fun r(a: Float, b: Float) = a + Random.nextFloat() * (b - a)
    private fun chance(p: Float) = Random.nextFloat() < p

    // ---- who is here ----

    private class Flyer(val kind: String, var x: Float, var y: Float, var tx: Float, var ty: Float, val phase: Float) {
        var z = 80f; var height = 56f; var vx = 0f; var vy = 0f; var wait = 0f; var rush = 0f; var spin = 0f
        var on: String? = null
        var leaving = false; var gone = false; var resting = false; var flip = false
        val isBee = kind.startsWith("bee")
        val isBird = kind == "bird" || kind == "hoopoe"
        val sit = if (kind == "bird") 9f else 13f
    }

    private class Runner(val kind: String, var x: Float, var y: Float, var wait: Float, val phase: Float, var flip: Boolean, var alpha: Float) {
        var tx = x; var ty = y; var running = false; var step = 0f; var rush = 0f; var hops = 0
        var fading = false; var leaving = false; var gone = false
    }

    private enum class Pose { Nap, Sit, Walk }
    private class Kitten {
        var x = MyGardenGround.BED_X; var y = MyGardenGround.BED_Y + 1; var tx = 0f; var ty = 0f
        var pose = Pose.Nap; var wait = 6f; var step = 0f; var rush = 0f; var flip = false; var hops = 0
    }

    private enum class Swim { Arriving, Pond, Home, Leaving }
    private class Ducks(var x: Float, var y: Float, var mode: Swim, val trail: ArrayDeque<GardenSpot>) { var tx = x; var ty = y; var stream = 3f; var rush = 0f }
    private class Fish(val kind: String, var x: Float, var y: Float, var tx: Float, var ty: Float, var dash: Float, var phase: Float) { var angle = 1f }
    private class Frog { var x = pads[0].first; var y = pads[0].second; var z = 0f; var wait = 4f; var t = 0f; var from: GardenSpot? = null; var to = GardenSpot(0f, 0f) }
    private class Balloon { var x = MyGardenGround.MIDDLE_X - 200; var y = 840f; var z = 250f; var up = 0f }
    /** The ladybird on the rock and the snail on the stump, for a few seconds after a tap */
    private class Little(val picture: String, val on: String, val length: Float) { var t = 0f }

    /** [settled]: the child has just opened the garden, so guests are already about. Otherwise they come and go. */
    fun show(guests: List<String>, owned: Set<String>, dying: Boolean, settled: Boolean) {
        this.dying = dying
        showFlyers(guests.filter { it !in onFoot && it != "ducks" }, settled)
        showRunners(guests.filter { it in onFoot }, settled)
        showDucks("ducks" in guests, settled)
        for (kind in listOf("koi", "koi2")) if (kind in owned && fish.none { it.kind == kind }) {
            val at = if (settled) inPond(0.6f) else GardenSpot(MyGardenGround.POND_X + 20, MyGardenGround.POND_Y - MyGardenGround.POND_RY * 0.7f)
            val to = inPond()
            fish += Fish(kind, at.x, at.y, to.x, to.y, if (settled) 0f else 1.2f, r(0f, 9f))
        }
        if ("frog" in owned && frog == null) frog = Frog()
        if ("balloon" in owned && balloon == null) balloon = Balloon()
    }

    /** No guests and nothing that lives here because it was earned, for another child's garden */
    fun empty() {
        dying = false
        flyers.clear()
        runners.clear()
        fish.clear()
        little.clear()
        ducks = null
        frog = null
        balloon = null
        placed = emptyMap()
    }

    /** The hedge is home: guests come out of it and go back into it */
    private fun hedge(a: Float = r(0f, TAU), reach: Float = 1.12f): GardenSpot {
        val e = MyGardenGround.edge(a) * reach
        return GardenSpot(MyGardenGround.MIDDLE_X + cos(a) * MyGardenGround.LAWN_X * e, MyGardenGround.MIDDLE_Y + sin(a) * MyGardenGround.LAWN_Y * e)
    }

    private fun inPond(reach: Float = 0.72f): GardenSpot {
        val a = r(0f, TAU)
        val d = sqrt(Random.nextFloat()) * reach
        return GardenSpot(MyGardenGround.POND_X + cos(a) * d * MyGardenGround.POND_RX, MyGardenGround.POND_Y + 4 + sin(a) * d * MyGardenGround.POND_RY)
    }

    private fun showFlyers(want: List<String>, settled: Boolean) {
        for (f in flyers) {
            val go = f.kind !in want
            if (go && !f.leaving) { val h = hedge(); f.tx = h.x; f.ty = h.y; f.on = null; f.height = 80f; f.rush = 9f } else if (!go && f.leaving) f.wait = 0f
            f.leaving = go
        }
        for (kind in want) if (flyers.none { it.kind == kind }) {
            val a = table.guests.indexOfFirst { it.kind == kind } * 2.1f + 0.6f
            val x = MyGardenGround.MIDDLE_X + cos(a) * 228
            val y = MyGardenGround.MIDDLE_Y + sin(a) * 300
            val from = if (settled) GardenSpot(x, y) else hedge()
            flyers += Flyer(kind, from.x, from.y, x + if (settled) r(-80f, 80f) else 0f, y + if (settled) r(-80f, 80f) else 0f, r(0f, 9f))
        }
    }

    // ---- on foot: squirrels, the rabbit and the kitten only go where the way is clear of water and buildings ----

    private fun clear(x: Float, y: Float, to: GardenSpot): Boolean {
        val n = ceil(hypot(to.x - x, to.y - y) / 18).toInt()
        for (i in 1..n) {
            val a = x + (to.x - x) * i / n
            val b = y + (to.y - y) * i / n
            if (ground.shore(a, b) < 16 || ground.toBuilding(a, b) < 4) return false
        }
        return true
    }

    private fun way(x: Float, y: Float, far: Boolean = false): GardenSpot? {
        repeat(40) {
            val a = r(0f, TAU)
            val d = (if (far) 160 else 60) + r(0f, 260f)
            val p = ground.place("mushroom", x + cos(a) * d, y + sin(a) * d * 0.8f)
            if (hypot(p.x - x, p.y - y) > 50 && clear(x, y, p)) return p
        }
        return null
    }

    private fun wayHome(x: Float, y: Float) = (0 until 48).map { hedge(it / 48f * TAU, 1.04f) }.sortedBy { hypot(it.x - x, it.y - y) }.firstOrNull { clear(x, y, it) }

    private fun showRunners(want: List<String>, settled: Boolean) {
        for (f in runners) {
            val go = f.kind !in want
            if (go && !f.leaving) {
                val h = wayHome(f.x, f.y)
                if (h != null) { f.tx = h.x; f.ty = h.y } else f.fading = true
                f.running = true
                f.rush = 9f
            }
            f.leaving = go
            if (!go) f.fading = false
        }
        for (kind in want) if (runners.none { it.kind == kind }) {
            val (x, y) = when (kind) { "squirrel" -> 1344f to 720f; "rabbit" -> 1356f to 1308f; else -> 672f to 1212f }
            val f = Runner(kind, x, y, r(1f, 4f), r(0f, 9f), kind != "squirrel", if (settled) 1f else 0f)
            if (!settled) wayHome(x, y)?.let { f.x = it.x; f.y = it.y; f.running = true }
            runners += f
        }
    }

    private fun stepRunners(dt: Float) {
        for (f in runners) {
            f.alpha += ((if (f.fading) 0f else 1f) - f.alpha) * min(1f, dt * 3)
            f.rush = max(0f, f.rush - dt)
            if (f.running) {
                val d = hypot(f.tx - f.x, f.ty - f.y)
                val v = (if (f.rush > 0) 190 else 105) * dt * if (f.kind == "rabbit") 0.85f else 1f
                if (d <= v + 1) {
                    f.x = f.tx; f.y = f.ty; f.running = false
                    f.wait = if (f.hops > 0) 0.25f else r(2.5f, 7.5f)
                    f.hops = max(0, f.hops - 1)
                    if (f.leaving) f.gone = true
                } else {
                    f.x += (f.tx - f.x) / d * v
                    f.y += (f.ty - f.y) / d * v
                    if (abs(f.tx - f.x) > 4) f.flip = f.tx < f.x
                    f.step += dt * if (f.rush > 0) 21 else 14
                }
            } else if (!calm) {
                f.wait -= dt
                if (f.wait <= 0 && !f.leaving) {
                    val w = way(f.x, f.y)
                    if (w != null) {
                        f.tx = w.x; f.ty = w.y; f.running = true
                        if (f.hops == 0 && chance(0.6f)) f.hops = Random.nextInt(1, 3)
                    } else f.wait = 1f
                }
            }
            if (f.fading && f.alpha < 0.05f || calm && f.leaving) f.gone = true
        }
        runners.removeAll { it.gone }
    }

    /** The kitten lives here for good: naps on its cushion, wanders, and chases butterflies */
    private fun stepKitten(dt: Float) {
        val f = kitten
        val bed = GardenSpot(MyGardenGround.BED_X, MyGardenGround.BED_Y + 1)
        f.rush = max(0f, f.rush - dt)
        if (f.pose == Pose.Walk) {
            val d = hypot(f.tx - f.x, f.ty - f.y)
            val v = (if (f.rush > 0) 150 else 52) * dt
            if (d <= v + 1) {
                f.x = f.tx; f.y = f.ty
                val home = hypot(f.x - bed.x, f.y - bed.y) < 6
                f.pose = if (home) Pose.Nap else Pose.Sit
                f.wait = if (home) r(9f, 18f) else r(2.5f, 6.5f)
                if (home) f.flip = false
            } else {
                f.x += (f.tx - f.x) / d * v
                f.y += (f.ty - f.y) / d * v
                if (abs(f.tx - f.x) > 4) f.flip = f.tx < f.x
                f.step += dt * if (f.rush > 0) 19 else 8
            }
            return
        }
        if (calm) return
        f.wait -= dt
        if (f.wait > 0) return
        if (dying && f.pose == Pose.Nap) { f.wait = 2f; return }
        var to: GardenSpot? = null
        if (f.pose != Pose.Nap && (f.hops > 3 || dying) && clear(f.x, f.y, bed)) {
            to = bed
            f.hops = 0
        } else if (!dying && chance(0.6f)) {
            flyers.firstOrNull { !it.isBee && !it.isBird && !it.leaving && hypot(it.x - f.x, it.y - f.y) < 330 }?.let { b ->
                val p = ground.place("mushroom", b.x, b.y)
                if (clear(f.x, f.y, p)) { to = p; f.rush = 3f; b.rush = 2f; b.wait = 0f }
            }
        }
        val w = to ?: way(f.x, f.y)
        if (w != null) { f.tx = w.x; f.ty = w.y; f.pose = Pose.Walk; f.hops++ } else f.wait = 2f
    }

    // ---- on the water: the duck family comes down the stream and swims in a line ----

    private fun showDucks(want: Boolean, settled: Boolean) {
        val f = ducks
        if (want && f == null) {
            val x = if (settled) MyGardenGround.POND_X - 40 else table.stream[3][0]
            val y = if (settled) MyGardenGround.POND_Y + 20 else table.stream[3][1]
            ducks = Ducks(x, y, if (settled) Swim.Pond else Swim.Arriving, ArrayDeque(List(90) { GardenSpot(x - if (settled) it * 1.6f else 0f, y - if (settled) 0f else it * 1.6f) }))
        } else if (f != null) {
            if (!want && f.mode != Swim.Leaving) f.mode = Swim.Home else if (want && (f.mode == Swim.Home || f.mode == Swim.Leaving)) f.mode = Swim.Arriving
        }
    }

    private fun stepDucks(dt: Float) {
        val f = ducks ?: return
        val stream = table.stream
        val end = stream.lastIndex
        f.rush = max(0f, f.rush - dt)
        val speed = when { f.mode == Swim.Home || f.mode == Swim.Leaving -> 95f; f.mode == Swim.Arriving -> 60f; f.rush > 0 -> 58f; else -> 24f }
        if (calm && f.mode == Swim.Home) { ducks = null; return }
        if (f.mode == Swim.Arriving || f.mode == Swim.Leaving) {
            val q = stream[f.stream.roundToInt().coerceIn(0, end)]
            f.tx = q[0]; f.ty = q[1]
            if (hypot(f.tx - f.x, f.ty - f.y) < 8) {
                f.stream += if (f.mode == Swim.Arriving) 1 else -1
                if (f.stream > end) f.mode = Swim.Pond
                if (f.stream < 0) { ducks = null; return }
            }
        } else if (f.mode == Swim.Home) {
            f.tx = stream[end][0]; f.ty = stream[end][1]
            if (hypot(f.x - f.tx, f.y - f.ty) < 24) { f.mode = Swim.Leaving; f.stream = end.toFloat() }
        } else if (hypot(f.tx - f.x, f.ty - f.y) < 10) { val p = inPond(0.62f); f.tx = p.x; f.ty = p.y }
        val d = hypot(f.tx - f.x, f.ty - f.y)
        if (d > 1 && !(calm && f.mode == Swim.Pond)) {
            val v = min(speed * dt, d)
            f.x += (f.tx - f.x) / d * v
            f.y += (f.ty - f.y) / d * v
        }
        if (hypot(f.trail[0].x - f.x, f.trail[0].y - f.y) > 1.6f) { f.trail.addFirst(GardenSpot(f.x, f.y)); while (f.trail.size > 90) f.trail.removeLast() }
    }

    private fun ducklings(): List<GardenSpot> {
        val f = ducks ?: return emptyList()
        return listOf(0, 20, 35, 50, 65).mapIndexed { i, n ->
            val p = if (i == 0) GardenSpot(f.x, f.y) else f.trail[min(n, f.trail.lastIndex)]
            GardenSpot(p.x, p.y + if (i == 0) 0 else 2, p.x < f.trail[min(n + 7, f.trail.lastIndex)].x)
        }
    }

    private fun stepFish(dt: Float) {
        for (f in fish) {
            f.dash = max(0f, f.dash - dt)
            if (hypot(f.tx - f.x, (f.ty - f.y) * 1.5f) < 16) { val to = inPond(); f.tx = to.x; f.ty = to.y }
            var turn = atan2((f.ty - f.y) * 1.5f, f.tx - f.x) - f.angle
            turn = atan2(sin(turn), cos(turn))
            f.angle += turn.coerceIn(-1.5f, 1.5f) * dt * if (f.dash > 0) 4f else 1.3f
            val s = if (calm) 0f else if (f.dash > 0) 78f else 17 + 6 * sin(time * 0.7f + f.phase)
            f.x += cos(f.angle) * s * dt
            f.y += sin(f.angle) * s * dt / 1.5f
            if (!calm) f.phase += dt * if (f.dash > 0) 11f else 2.8f
            val e = hypot((f.x - MyGardenGround.POND_X) / MyGardenGround.POND_RX, (f.y - MyGardenGround.POND_Y - 4) / MyGardenGround.POND_RY)
            if (e > 0.8f) {
                f.x = MyGardenGround.POND_X + (f.x - MyGardenGround.POND_X) * 0.8f / e
                f.y = MyGardenGround.POND_Y + 4 + (f.y - MyGardenGround.POND_Y - 4) * 0.8f / e
            }
        }
    }

    private fun stepFrog(dt: Float) {
        val f = frog ?: return
        val from = f.from
        if (from != null) {
            f.t += dt / 0.62f
            val u = min(1f, f.t)
            f.x = from.x + (f.to.x - from.x) * u
            f.y = from.y + (f.to.y - from.y) * u
            f.z = sin(u * HALF_TURN) * 46
            if (u >= 1) { f.from = null; f.z = 0f; f.wait = r(6f, 15f); burst(GardenBit.Shape.Drop, f.x, f.y, water, 7, 20f, 6f, up = 40f, life = 0.5f) }
        } else if (!calm) { f.wait -= dt; if (f.wait <= 0) hopFrog() }
    }

    private fun hopFrog() {
        val f = frog ?: return
        if (f.from != null) return
        val lily = placed["waterlily"]?.let { GardenSpot(it.x + if (it.flip) 16 else -16, it.y + 5) }
        val to = (pads.map { GardenSpot(it.first, it.second - 2) } + listOfNotNull(lily)).filter { hypot(it.x - f.x, it.y - f.y) > 20 }.randomOrNull() ?: return
        if (calm) { f.x = to.x; f.y = to.y } else { f.from = GardenSpot(f.x, f.y); f.to = to; f.t = 0f }
    }

    // ---- in the air ----

    private fun visit(f: Flyer, kind: String, at: GardenSpot) {
        f.on = kind
        f.tx = at.x + r(-18f, 18f)
        f.ty = at.y + 3
        f.height = (table.perch[kind] ?: 40f) + if (f.isBee) 12f else if (f.isBird) f.sit else 4f
        f.wait = (if (f.isBird) 4f else 2.4f) + r(0f, 3f)
    }

    private fun stepFlyers(dt: Float) {
        for (f in flyers) {
            val d = hypot(f.tx - f.x, f.ty - f.y)
            f.rush = max(0f, f.rush - dt)
            if (f.leaving && (d < 26 || calm)) { f.gone = true; continue }
            if (d < 14) {
                f.wait -= dt
                f.vx *= 0.9f
                f.vy *= 0.9f
                if (f.wait <= 0 && !calm) {
                    val seat = if (chance(0.8f)) placed.entries.filter { (if (f.isBird) it.key in birdSeats else it.key in table.petals) && it.key != f.on }.randomOrNull() else null
                    if (seat != null) visit(f, seat.key, seat.value) else {
                        var to = GardenSpot(r(130f, MyGardenGround.WIDTH - 130), r(200f, MyGardenGround.HEIGHT - 140))
                        if (f.isBird) to = ground.place("rock", to.x, to.y)
                        f.on = null; f.tx = to.x; f.ty = to.y
                        f.height = if (f.isBird) f.sit else r(50f, 90f)
                        f.wait = if (f.isBird) 4f else 0.3f
                    }
                }
            } else if (calm) { f.x = f.tx; f.y = f.ty } else {
                val speed = (if (f.isBee) 74 else if (f.isBird) 95 else 50) * if (f.leaving) 4f else if (f.rush > 0) 1.9f else 1f
                f.vx += ((f.tx - f.x) / d * speed + cos(time * 2.1f + f.phase) * 24 - f.vx) * dt * 2
                f.vy += ((f.ty - f.y) / d * speed + sin(time * 1.7f + f.phase * 2) * 20 - f.vy) * dt * 2
            }
            f.x += f.vx * dt
            f.y += f.vy * dt
            f.z += ((if (d > 60) f.height + 26 else f.height) - f.z) * dt * 1.6f
            f.resting = d < 14 && !f.isBee && (!f.isBird || f.z < f.height + 5)
            f.spin = max(0f, f.spin - dt * 1.5f)
            if (abs(f.vx) > 5) f.flip = f.vx < 0
        }
        flyers.removeAll { it.gone }
    }

    // ---- petals and splashes ----

    fun burst(shape: GardenBit.Shape, x: Float, y: Float, colors: List<Int>, count: Int = 16, width: Float = 50f, height: Float = 24f, up: Float = 60f, gravity: Float = 90f, wind: Float = 0f, life: Float = 1.3f) {
        if (colors.isEmpty()) return
        repeat(if (calm) (count + 3) / 4 else count) { i ->
            val a = r(0f, TAU)
            val s = r(30f, 100f)
            bits += GardenBit(shape, colors[i % colors.size], x + r(-0.5f, 0.5f) * width, y + r(-0.5f, 0.5f) * height, cos(a) * s * 0.7f + wind, sin(a) * s - up, gravity, a, r(-3f, 3f), life * r(0.7f, 1.3f))
        }
    }

    fun petals(kind: String) = table.petals[kind].orEmpty().map { android.graphics.Color.parseColor(it) }

    private fun puff(n: Int = 0) {
        val home = table.buildings.first()
        bits += GardenBit(GardenBit.Shape.Smoke, 0xFFF7F5EE.toInt(), home.x + 50 + r(-4f, 4f), home.y - 194 - n * 7, 5f, -17f - n * 4, gravity = -2f, life = 3.2f)
    }

    fun step(dt: Float) {
        time += dt
        stepFlyers(dt)
        stepRunners(dt)
        stepKitten(dt)
        stepDucks(dt)
        stepFish(dt)
        stepFrog(dt)
        push = max(0f, push - dt * 0.21f)
        balloon?.takeIf { !calm }?.let { b ->
            b.x = MyGardenGround.MIDDLE_X + sin(time * 0.045f) * MyGardenGround.LAWN_X * 0.72f
            b.y = MyGardenGround.MIDDLE_Y - 60 + sin(time * 0.031f + 1) * MyGardenGround.LAWN_Y * 0.42f
            b.up = max(0f, b.up - dt * 0.25f)
            b.z = 250 + sin(time * 0.5f) * 10 + sin(b.up * HALF_TURN) * 120
        }
        for (b in bits) {
            b.age += dt
            b.vy += b.gravity * dt
            b.vx *= 0.985f
            b.vy *= 0.985f
            b.x += b.vx * dt
            b.y += b.vy * dt
            b.turn += b.spin * dt
        }
        bits.removeAll { it.age >= it.life }
        for (l in little) l.t += dt / l.length
        little.removeAll { it.t >= 1 || it.on !in placed }
        smoke -= dt
        if (smoke < 0 && !calm) { smoke = r(0.9f, 1.6f); puff() }
    }

    // ---- what to draw ----

    fun sprites(out: MutableList<GardenSprite>) {
        out.clear()
        fun cycle(t: Float, of: Int) = ((floor(t).toInt() % of) + of) % of

        out += GardenSprite("cushion", 0, MyGardenGround.BED_X, MyGardenGround.BED_Y, sort = MyGardenGround.BED_Y - 4)
        val k = kitten
        val nap = k.pose == Pose.Nap
        out += GardenSprite(
            when (k.pose) { Pose.Nap -> "kitten_nap"; Pose.Walk -> "kitten_walk"; Pose.Sit -> "kitten_sit" },
            when (k.pose) { Pose.Nap -> 0; Pose.Walk -> cycle(k.step / TAU * 8, 8); Pose.Sit -> if (calm) 0 else cycle(time * 1.2f, 2) },
            k.x, k.y, if (nap) 6f else 0f, flip = k.flip, scale = 1.15f, shadow = if (nap) 0f else 21f
        )
        for (f in runners) {
            val rabbit = f.kind == "rabbit"
            val hop = f.step / 5.5f % 1
            val nibble = !calm && sin((time * 1.3f + f.phase) * 0.7f) > 0.3f && sin((time * 1.3f + f.phase) * 2.3f) > 0.3f
            out += GardenSprite(
                if (rabbit) (if (f.running) "rabbit_hop" else "rabbit_sit") else if (f.running) "squirrel_run" else "squirrel_sit",
                if (rabbit) (if (f.running) min(4, (hop * 5).toInt()) else 0) else if (f.running) cycle(f.step / TAU * 6, 6) else if (nibble) 1 else 0,
                f.x, f.y, if (!f.running) 0f else if (rabbit) sin(hop * HALF_TURN) * 15 else abs(sin(f.step / 2)) * 9, flip = f.flip, scale = 1.15f, alpha = f.alpha, shadow = 20f
            )
        }
        ducklings().forEachIndexed { i, d -> out += GardenSprite(if (i == 0) "duck" else "duckling", 0, d.x, d.y, if (calm) 0f else sin(time * 2.2f + i), flip = d.flip, scale = 1.05f) }
        for (f in fish) out += GardenSprite(f.kind + "_swim", cycle(f.phase / TAU * 8, 8), f.x, f.y, layer = GardenSprite.Layer.Water, alpha = if (f.dash > 0) 1f else 0.88f, angle = f.angle, squash = 0.66f)
        frog?.let { f ->
            for (p in pads) out += GardenSprite("lilypad", 0, p.first, p.second, layer = GardenSprite.Layer.Water, flip = p.third)
            out += GardenSprite(if (f.from != null) "frog_hop" else if (time % 4.3f < 0.14f) "frog_blink" else "frog_sit", 0, f.x, f.y, f.z, scale = 1.12f, sort = f.y + 14)
        }
        for (f in flyers) {
            val name: String
            val step: Int
            if (f.isBee) {
                val flap = 0.65f + 0.35f * sin(time * 46 + f.phase)
                name = "bee_fly"; step = if (flap < 0.47f) 0 else if (flap < 0.82f) 1 else 2
            } else if (f.isBird) {
                val w = 0.15f + 0.95f * sin(time * (if (f.kind == "bird") 19 else 11) + f.phase)
                val rest = f.resting || calm
                name = f.kind + if (rest) "_rest" else "_fly"; step = if (rest || w > 0.75f) 0 else if (w > 0.2f) 1 else if (w > -0.4f) 2 else 3
            } else {
                val flap = if (f.resting) 0.55f + 0.42f * sin(time * 2.6f + f.phase) else 0.58f + 0.42f * sin(time * 15 + f.phase)
                name = "butterfly_" + f.kind; step = if (calm || flap >= 0.86f) 3 else if (flap < 0.29f) 0 else if (flap < 0.57f) 1 else 2
            }
            val bob = if (calm) 0f else if (f.isBird && f.resting) max(0f, sin(time * 2 + f.phase) - 0.9f) * 12 else sin(time * (if (f.isBee) 5 else 3) + f.phase) * if (f.resting) 1 else 4
            out += GardenSprite(name, step, f.x, f.y, f.z + bob, GardenSprite.Layer.Air, f.flip, angle = -f.spin * TAU, shadow = 11f)
        }
        balloon?.let { b -> out += GardenSprite("balloon", -1, b.x, b.y, b.z, GardenSprite.Layer.Air, angle = if (calm) 0f else sin(time * 0.6f) * 0.035f, shadow = 44f) }
        for (l in little) {
            val at = placed[l.on] ?: continue
            val side = if (at.flip) -1 else 1
            if (l.picture == "ladybird") {
                val u = if (l.t < 0.5f) l.t * 2 else 2 - l.t * 2
                val a = HALF_TURN * (1.08f + 0.46f * u)
                if (u > 0.04f) out += GardenSprite(l.picture, 0, at.x + side * cos(a) * 50, at.y, 12 - sin(a) * 42, flip = (l.t > 0.5f) != at.flip, scale = 1.25f, angle = side * (a + HALF_TURN / 2), sort = at.y + 1)
            } else out += GardenSprite(l.picture, 0, at.x - 20 + l.t * 40, at.y, 38f, alpha = min(1f, min(l.t * 8, (1 - l.t) * 8)).coerceAtLeast(0f), sort = at.y + 1)
        }
    }

    // ---- taps ----

    /** Says hello to whoever is at ([x], [y]), if anyone, and returns who it was */
    fun greet(x: Float, y: Float): String? {
        balloon?.let { if (hypot(it.x - x, it.y - it.z - 104 - y) < 74) { it.up = 1f; return "balloon" } }
        flyers.firstOrNull { hypot(it.x - x, it.y - it.z - y) < 32 }?.let { f ->
            f.spin = if (calm) 0f else 1f; f.rush = 2f; f.wait = 0f; f.on = null
            f.tx = r(130f, MyGardenGround.WIDTH - 130); f.ty = r(200f, MyGardenGround.HEIGHT - 140)
            return f.kind
        }
        if (hypot(kitten.x - x, kitten.y - 16 - y) < 34) {
            burst(GardenBit.Shape.Heart, kitten.x, kitten.y - 40, listOf(0xFFEE7F92.toInt(), 0xFFF7B1BD.toInt()), 7, 36f, 8f, up = 50f, gravity = -6f, life = 1.6f)
            if (kitten.pose == Pose.Nap) { kitten.pose = Pose.Sit; kitten.wait = 3f }
            return "kitten"
        }
        if (ducklings().withIndex().any { (i, d) -> hypot(d.x - x, d.y - 10 - y) < if (i == 0) 28 else 18 }) {
            ducks?.let { it.rush = 3f; if (it.mode == Swim.Pond) { val p = inPond(0.62f); it.tx = p.x; it.ty = p.y } }
            return "ducks"
        }
        runners.firstOrNull { hypot(it.x - x, it.y - 18 - y) < 32 && !it.leaving }?.let { f ->
            if (!calm) way(f.x, f.y, far = true)?.let { f.tx = it.x; f.ty = it.y; f.running = true; f.rush = 2.5f; f.hops = 2 }
            return f.kind
        }
        frog?.let { if (hypot(it.x - x, it.y - 14 - it.z - y) < 26) { hopFrog(); return "frog" } }
        return null
    }

    /** A fish at ([x], [y]); things floating on the pond come first */
    fun greetFish(x: Float, y: Float): String? {
        val f = fish.firstOrNull { hypot(it.x - x, (it.y - y) * 1.3f) < 30 } ?: return null
        val to = inPond()
        f.dash = 1.3f; f.tx = to.x; f.ty = to.y
        splash(f.x, f.y, 10)
        return f.kind
    }

    fun splash(x: Float, y: Float, n: Int = 14, up: Float = 50f) = burst(GardenBit.Shape.Drop, x, y, water, n, 50f, 12f, up = up, life = 0.8f)

    /** What a thing does when it is tapped */
    fun surprise(kind: String, s: GardenSpot, dry: Boolean) {
        val w = table.size[kind]?.get(0) ?: 60f
        val h = table.size[kind]?.get(1) ?: 60f
        fun small(picture: String, length: Float) { if (!calm && little.none { it.on == kind }) little += Little(picture, kind, length) }
        when {
            kind == "treehouse" -> { push = 1f; burst(GardenBit.Shape.Petal, s.x, s.y - 250, listOf(0xFF7FB45F.toInt(), 0xFFA0CF78.toInt(), 0xFF63984E.toInt()), 12, 230f, 90f, up = 10f, gravity = 40f, life = 2.2f) }
            kind == "cabin" -> if (!calm) repeat(5) { puff(it) }
            kind == "rock" -> small("ladybird", 5f)
            kind == "stump" -> small("snail", 7f)
            kind == "lantern" -> Unit
            kind in table.wet -> splash(s.x, s.y - 6)
            dry -> return
            kind in setOf("fountain", "well", "birdbath", "basin", "jug") -> splash(s.x, s.y - h * 0.55f, 18, 80f)
            kind == "dandelion" -> burst(GardenBit.Shape.Seed, s.x, s.y - 64, listOf(0xFFFFFFFF.toInt()), 34, 96f, 40f, up = 34f, gravity = -5f, wind = 46f, life = 3.6f)
            kind.startsWith("pot") || kind == "boatpot" || kind == "barrow" -> burst(GardenBit.Shape.Petal, s.x, s.y - 46, listOf(0xFFF7B6CD.toInt(), 0xFFFBD962.toInt(), 0xFFB09CE4.toInt()), 14)
            kind in table.items -> burst(GardenBit.Shape.Star, s.x, s.y - h * 0.5f, stars, 14, w, 50f, up = 40f, gravity = 10f, life = 1.1f)
            else -> burst(GardenBit.Shape.Petal, s.x, s.y - h * 0.5f, petals(kind).ifEmpty { stars }, 16, 80f, wind = 8f)
        }
        // The nearest guest comes to look
        if (calm || kind == "treehouse" || kind == "cabin") return
        val bees = kind == "hive" || kind == "honey"
        val f = flyers.filter { !it.leaving && (!bees || it.isBee) }.minByOrNull { hypot(it.x - s.x, it.y - s.y) } ?: return
        visit(f, kind, s)
        f.rush = 3f
        f.wait = 5f
    }
}
