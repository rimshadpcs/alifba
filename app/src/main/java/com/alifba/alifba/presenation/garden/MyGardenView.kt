package com.alifba.alifba.presenation.garden

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * The garden as the child sees it: where they are looking, what they carry, and everything drawn. Positions are garden
 * points (MyGardenGround), and touches come in as dp from the top left. MyGardenCanvas shows it. iOS: MyGardenScene.swift.
 */
class MyGardenView(val art: GardenArt, val ground: MyGardenGround, private val calm: Boolean) {
    val life = MyGardenLife(ground, calm)
    private val table = ground.table

    /** Tapped something while looking around; null for the grass */
    var onTap: (String?) -> Unit = {}
    /** Picked something up while decorating; null when nothing is picked */
    var onPick: (String?) -> Unit = {}
    var onMoved: (String, GardenSpot) -> Unit = { _, _ -> }
    /** Held something down until it lifted, to carry it somewhere else */
    var onLift: (String) -> Unit = {}

    private var width = 0f
    private var height = 0f
    /** The height of what covers the bottom, so the last of the lawn can still be scrolled into view */
    var bottomCover = 0f; set(value) { if (field != value) { field = value; clampEye() } }
    /** While the garden is being read nothing can be moved, so an old copy is never saved over a newer one */
    var locked = false
    var decorating = false; set(value) { field = value; if (!value) pick(null) }

    private class Thing(val kind: String, var spot: GardenSpot, val phase: Float) { var popped = -9f; var shaken = -9f; var blown = -9f; var wetAt = 0f; var grows = -9f }
    private val things = ArrayList<Thing>()
    private val buildings = table.buildings.map { Thing(it.kind, GardenSpot(it.x, it.y), 0f) }
    /** Everything that stands on the grass, back to front */
    private var standing: List<Thing> = buildings.sortedBy { it.spot.y }
    private var dry = emptySet<String>()
    private var lampLit = true

    companion object {
        /** Where the child looks first. The still picture shown before the garden is ready stands in the same place. */
        const val FIRST_X = 961f
        const val FIRST_Y = 1080f
        fun firstZoom(width: Float, height: Float) = if (min(width, height) >= 600) 1.1f else 0.84f
    }

    private var eyeX = FIRST_X
    private var eyeY = FIRST_Y
    private var zoom = 0.84f
    private var placedEye = false
    private var goal: FloatArray? = null
    private var glideX = 0f
    private var glideY = 0f
    private var straw = 0f
    private var parched = false
    var picked: String? = null; private set
    private class Held(val thing: Thing, var x: Float, var y: Float, val gripX: Float, val gripY: Float, val lifted: Boolean = false)
    private var held: Held? = null

    // ---- what is in it ----

    /** Shows this garden as it is now; [growing]: things that are new grow in, from the pond outwards */
    fun show(placed: Map<String, GardenSpot>, dry: Set<String>, lampLit: Boolean, growing: Boolean = false) {
        this.dry = dry
        this.lampLit = lampLit
        things.removeAll { it.kind !in placed }
        for ((kind, spot) in placed) things.firstOrNull { it.kind == kind }?.let { it.spot = spot } ?: things.add(Thing(kind, spot, Random.nextFloat() * 9).also {
            if (growing && !calm) it.grows = life.time + hypot(spot.x - MyGardenGround.POND_X, (spot.y - MyGardenGround.POND_Y) * 0.8f) / 900
        })
        life.placed = placed
        sort()
    }

    private var welcome: (() -> Unit)? = null
    private var guestsAt = -9f

    /** The guests of this garden. When the child's things are still growing in ([waiting]), they come just after. */
    fun welcome(guests: List<String>, owned: Set<String>, dying: Boolean, waiting: Boolean) {
        if (waiting && !calm) guestsAt = life.time + 0.7f
        welcome = { life.show(guests, owned, dying, settled = true) }
        greet()
    }

    private fun greet() { if (life.time >= guestsAt) { welcome?.invoke(); welcome = null } }

    /** Only the garden itself, for another child */
    fun empty() {
        welcome = null
        show(emptyMap(), emptySet(), true)
        set(parched = false, settled = true)
        life.empty()
    }

    private fun sort() { standing = (things + buildings).sortedBy { it.spot.y } }
    private fun thing(kind: String) = things.firstOrNull { it.kind == kind }

    fun set(parched: Boolean, settled: Boolean) {
        this.parched = parched
        if (settled) straw = if (parched) 1f else 0f
    }

    fun isDry(kind: String) = kind in dry
    fun pop(kind: String) { if (!calm) thing(kind)?.popped = life.time }

    fun sparkle(kind: String) {
        val s = thing(kind)?.spot ?: return
        life.burst(GardenBit.Shape.Star, s.x, s.y - 34, listOf(0xFFFFF6C8.toInt(), 0xFFFFFFFF.toInt(), 0xFFF6D365.toInt()), 22, 100f, 60f, up = 40f, gravity = 10f, life = 1.1f)
        life.burst(GardenBit.Shape.Petal, s.x, s.y - 50, life.petals(kind), 18, 100f)
    }

    // ---- rain that brings the dry plants back one by one ----

    private class Rain(val began: Float, val length: Float, val done: () -> Unit) { val drops = Array(110) { floatArrayOf(Random.nextFloat(), Random.nextFloat(), 0.7f + Random.nextFloat() * 0.6f) } }
    private var rain: Rain? = null
    private val lines = FloatArray(110 * 4)

    fun pour(done: () -> Unit) {
        rain = Rain(life.time, if (calm) 0.1f else 3.4f, done)
        parched = false
        for (t in things) if (t.kind in dry) t.wetAt = life.time + if (calm) 0f else 0.9f + Random.nextFloat() * 1.5f
    }

    private fun stepRain() {
        val r = rain ?: return
        for (t in things) if (t.wetAt > 0 && t.wetAt <= life.time) {
            t.wetAt = 0f
            dry = dry - t.kind
            pop(t.kind)
            life.burst(GardenBit.Shape.Drop, t.spot.x, t.spot.y - 20, listOf(0xFFBFE6F2.toInt(), 0xFFE6F7FB.toInt()), 5, 60f, up = 70f, life = 0.6f)
        }
        if (life.time - r.began > r.length + 0.2f && things.none { it.wetAt > 0 }) { rain = null; r.done() }
    }

    // ---- looking around ----

    private val smallest get() = max(width / MyGardenGround.WIDTH, height / MyGardenGround.HEIGHT)
    private fun hold(z: Float) = z.coerceIn(smallest, max(1.6f, smallest))
    private fun holdX(x: Float, z: Float) = x.coerceIn(width / 2 / z, max(width / 2 / z, MyGardenGround.WIDTH - width / 2 / z))
    private fun holdY(y: Float, z: Float) = y.coerceIn(height / 2 / z, max(height / 2 / z, MyGardenGround.HEIGHT - height / 2 / z + bottomCover / z))
    private fun clampEye() { if (width > 0) { zoom = hold(zoom); eyeX = holdX(eyeX, zoom); eyeY = holdY(eyeY, zoom) } }

    private fun resize(w: Float, h: Float) {
        if (w == width && h == height) return
        width = w
        height = h
        if (!placedEye) { placedEye = true; zoom = firstZoom(w, h) }
        clampEye()
    }

    private fun gardenX(x: Float) = eyeX + (x - width / 2) / zoom
    private fun gardenY(y: Float) = eyeY + (y - height / 2) / zoom
    /** The middle of what the child can see */
    val middle get() = GardenSpot(gardenX(width / 2), gardenY((height - bottomCover) / 2 + 30))

    fun look(x: Float, y: Float, z: Float = zoom) {
        val to = hold(z)
        glideX = 0f
        glideY = 0f
        val g = floatArrayOf(holdX(x, to), holdY(y + bottomCover / 2 / to, to), to)
        if (calm) { eyeX = g[0]; eyeY = g[1]; zoom = g[2] } else goal = g
    }

    /** Moves a thing out from under a card or the top buttons */
    fun reveal(kind: String) {
        val s = standing.firstOrNull { it.kind == kind }?.spot ?: return
        val tall = art.thing(kind)?.footY ?: 60f
        val foot = (s.y - eyeY) * zoom + height / 2
        if (foot > height - bottomCover - 24 || foot - tall * zoom < 110) look(s.x, s.y - tall * 0.4f)
    }

    // ---- touch ----

    private fun hit(x: Float, y: Float, withBuildings: Boolean): Thing? = standing.lastOrNull { t ->
        val p = art.thing(t.kind)
        if (p == null || !withBuildings && t in buildings) return@lastOrNull false
        val a = (x - t.spot.x) * (if (t.spot.flip) -1 else 1) + p.footX
        val b = y - t.spot.y + p.footY
        val edge = min(p.w, p.h) * 0.1f
        a > edge && a < p.w - edge && b > edge && b < p.h - edge * 0.3f
    }

    fun tap(atX: Float, atY: Float) {
        val x = gardenX(atX)
        val y = gardenY(atY)
        if (decorating) { pick(hit(x, y, false)?.kind); return }
        life.greet(x, y)?.let { onTap(it); return }
        val t = hit(x, y, true)
        if (t == null || t.kind == "waterlily") life.greetFish(x, y)?.let { onTap(it); return }
        if (t != null) {
            life.surprise(t.kind, t.spot, t.kind in dry)
            t.shaken = life.time
            if (t.kind == "dandelion" && t.kind !in dry && !calm) t.blown = life.time
        }
        onTap(t?.kind)
    }

    fun pick(kind: String?) { if (kind != picked) { picked = kind; onPick(kind) } }

    fun dragStarted(atX: Float, atY: Float) {
        goal = null
        glideX = 0f
        glideY = 0f
        if (!decorating) return
        val t = hit(gardenX(atX), gardenY(atY), false) ?: return
        pick(t.kind)
        held = Held(t, atX, atY, t.spot.x - gardenX(atX), t.spot.y - gardenY(atY))
    }

    /** A finger held still on a placed thing lifts it, decorating or not; it then follows the finger */
    fun holdStarted(atX: Float, atY: Float): Boolean {
        if (locked || held != null) return false
        val t = hit(gardenX(atX), gardenY(atY), false) ?: return false
        goal = null
        glideX = 0f
        glideY = 0f
        if (decorating) pick(t.kind)
        t.popped = -9f
        held = Held(t, atX, atY, t.spot.x - gardenX(atX), t.spot.y - gardenY(atY), lifted = true)
        onLift(t.kind)
        return true
    }

    fun holdMoved(toX: Float, toY: Float) {
        val h = held ?: return
        h.x = toX
        h.y = toY
        carry(h)
    }

    fun dragged(toX: Float, toY: Float, dx: Float, dy: Float) {
        val h = held
        if (h != null) { h.x = toX; h.y = toY; carry(h); return }
        eyeX -= dx / zoom
        eyeY -= dy / zoom
        clampEye()
    }

    private fun carry(h: Held) {
        val p = ground.place(h.thing.kind, gardenX(h.x) + h.gripX, gardenY(h.y) + h.gripY)
        h.thing.spot = GardenSpot(round(p.x), round(p.y), h.thing.spot.flip)
        life.placed = life.placed + (h.thing.kind to h.thing.spot)
        sort()
    }

    fun dragEnded(speedX: Float, speedY: Float) {
        val h = held
        held = null
        if (h != null) { pop(h.thing.kind); onMoved(h.thing.kind, h.thing.spot) } else if (!calm) { glideX = speedX; glideY = speedY }
    }

    /** Two fingers: keeps the same grass under them */
    fun pinched(x: Float, y: Float, dx: Float, dy: Float, by: Float) {
        goal = null
        glideX = 0f
        glideY = 0f
        val gx = gardenX(x - dx)
        val gy = gardenY(y - dy)
        zoom = hold(zoom * by)
        eyeX = gx - (x - width / 2) / zoom
        eyeY = gy - (y - height / 2) / zoom
        clampEye()
    }

    // ---- every frame ----

    fun step(dt: Float) {
        if (width <= 0) return
        val g = goal
        if (g != null) {
            val k = 1 - 0.004f.pow(dt)
            eyeX += (g[0] - eyeX) * k
            eyeY += (g[1] - eyeY) * k
            zoom += (g[2] - zoom) * k
            if (abs(g[0] - eyeX) + abs(g[1] - eyeY) < 0.6f) goal = null
        } else if (abs(glideX) + abs(glideY) > 6) {
            eyeX -= glideX * dt / zoom
            eyeY -= glideY * dt / zoom
            val q = 0.03f.pow(dt)
            glideX *= q
            glideY *= q
            clampEye()
        }
        // Carrying something to the edge scrolls the garden along
        held?.let { h ->
            val s = 340 * dt / zoom
            val low = height - bottomCover
            val x = if (h.x < 46) -s else if (h.x > width - 46) s else 0f
            val y = if (h.y < 110) -s else if (h.y > low - 46) s else 0f
            if (x != 0f || y != 0f) { eyeX += x; eyeY += y; clampEye(); carry(h) }
        }
        straw += ((if (parched) 1f else 0f) - straw) * if (calm) 1f else min(1f, dt * 1.5f)
        life.step(dt)
        greet()
        stepRain()
    }

    private val paint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val plain = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3f; color = 0xFFFFFDF0.toInt(); pathEffect = DashPathEffect(floatArrayOf(9f, 7f), 0f) }
    private val falling = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFDFF3FB.toInt(); strokeCap = Paint.Cap.ROUND }
    private val glint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF2FCFD.toInt(); style = Paint.Style.STROKE; strokeWidth = 1.8f; strokeCap = Paint.Cap.ROUND }
    private val whole = RectF(0f, 0f, MyGardenGround.WIDTH, MyGardenGround.HEIGHT)
    private val front = RectF(0f, art.frontTop, MyGardenGround.WIDTH, MyGardenGround.HEIGHT)
    private val box = RectF()
    private val sprites = ArrayList<GardenSprite>()

    private fun disc(middle: Int, half: Int, edge: Int) = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).also {
        Canvas(it).drawCircle(32f, 32f, 32f, Paint().apply { shader = RadialGradient(32f, 32f, 32f, intArrayOf(middle, half, edge), floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP) })
    }
    private val shade = disc(0xFF264A28.toInt(), 0xB0264A28.toInt(), 0x00264A28)
    /** Made the first time the garden needs water */
    private val strawSheet: Bitmap by lazy {
        val k = 0.25f
        Bitmap.createBitmap((MyGardenGround.WIDTH * k).toInt(), (MyGardenGround.HEIGHT * k).toInt(), Bitmap.Config.ARGB_8888).also {
            val c = Canvas(it)
            c.scale(k, k)
            c.drawRect(whole, Paint().apply {
                shader = RadialGradient(MyGardenGround.MIDDLE_X, MyGardenGround.MIDDLE_Y, 1104f, intArrayOf(0xFFE3C474.toInt(), 0xFFDCC078.toInt(), 0x00DCC078), floatArrayOf(0.1f, 0.8f, 1f), Shader.TileMode.CLAMP)
            })
            // Not over the water
            val out = Paint(Paint.ANTI_ALIAS_FLAG).apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR) }
            for (p in table.stream) c.drawCircle(p[0], p[1], p[2], out)
            c.drawOval(MyGardenGround.POND_X - MyGardenGround.POND_RX, MyGardenGround.POND_Y - MyGardenGround.POND_RY, MyGardenGround.POND_X + MyGardenGround.POND_RX, MyGardenGround.POND_Y + MyGardenGround.POND_RY, out)
        }
    }
    /** Light moving on the water: x, y, half width, when */
    private val glints = buildList {
        repeat(26) {
            val a = Random.nextFloat() * 2 * PI.toFloat()
            val d = sqrt(Random.nextFloat()) * 0.78f
            add(floatArrayOf(MyGardenGround.POND_X + cos(a) * d * MyGardenGround.POND_RX, MyGardenGround.POND_Y + sin(a) * d * MyGardenGround.POND_RY, 8 + Random.nextFloat() * 12, Random.nextFloat() * 9))
        }
        for (i in 3 until 85 step 7) add(floatArrayOf(table.stream[i][0] + Random.nextFloat() * 24 - 12, table.stream[i][1], 6 + Random.nextFloat() * 8, Random.nextFloat() * 9))
    }.filter { ground.shore(it[0], it[1]) < -10 }
    private val curve = Path()

    private var left = 0f
    private var top = 0f
    private var right = 0f
    private var bottom = 0f
    private fun sees(x: Float, y: Float, reach: Float) = x + reach > left && x - reach < right && y + reach > top && y - reach < bottom

    /** [density]: pixels in a dp */
    fun draw(c: Canvas, w: Float, h: Float, density: Float) {
        resize(w / density, h / density)
        val scale = zoom * density
        left = eyeX - width / 2 / zoom
        right = eyeX + width / 2 / zoom
        top = eyeY - height / 2 / zoom
        bottom = eyeY + height / 2 / zoom
        c.drawColor(0xFF4A7B4E.toInt())
        c.save()
        c.scale(scale, scale)
        c.translate(-left, -top)
        c.drawBitmap(art.ground, null, whole, paint)
        for (g in glints) if (sees(g[0], g[1], 30f)) {
            glint.alpha = if (calm) 70 else ((0.5f + 0.5f * sin(life.time * 1.3f + g[3])) * 0.6f * 255).toInt()
            curve.rewind()
            curve.moveTo(g[0] - g[2], g[1])
            curve.quadTo(g[0], g[1] - 2.5f, g[0] + g[2], g[1])
            c.drawPath(curve, glint)
        }

        life.sprites(sprites)
        for (s in sprites) if (s.layer == GardenSprite.Layer.Water) sprite(c, s)
        for (s in sprites) if (s.layer == GardenSprite.Layer.Air) shadow(c, s)
        // Walkers and things on the grass, back to front
        val walkers = sprites.filter { it.layer == GardenSprite.Layer.Ground }.sortedBy { it.sort }
        var next = 0
        for (t in standing) {
            while (next < walkers.size && walkers[next].sort < t.spot.y) { shadow(c, walkers[next]); sprite(c, walkers[next++]) }
            thing(c, t)
        }
        while (next < walkers.size) { shadow(c, walkers[next]); sprite(c, walkers[next++]) }
        if (bottom > art.frontTop) c.drawBitmap(art.front, null, front, paint)

        if (straw > 0.01f) { paint.alpha = (straw * 0.27f * 255).toInt(); c.drawBitmap(strawSheet, null, whole, paint); paint.alpha = 255 }
        for (s in sprites) if (s.layer == GardenSprite.Layer.Air) sprite(c, s)
        for (b in life.bits) if (sees(b.x, b.y, 20f)) bit(c, b)
        c.restore()
        drawRain(c, w, h, density)
    }

    /** Guests fade in the first time; the kitten is always there */
    private fun alpha(s: GardenSprite) = if (calm || s.picture.startsWith("kitten") || s.picture == "cushion") s.alpha else s.alpha * ((life.time - guestsAt) / 0.4f).coerceIn(0f, 1f)

    private fun shadow(c: Canvas, s: GardenSprite) {
        if (s.shadow <= 0 || !sees(s.x, s.y, s.shadow)) return
        paint.alpha = (0.28f * alpha(s) * 255).toInt()
        box.set(s.x - 2 - s.shadow, s.y - s.shadow * 0.33f, s.x - 2 + s.shadow, s.y + s.shadow * 0.33f)
        c.drawBitmap(shade, null, box, paint)
        paint.alpha = 255
    }

    private fun sprite(c: Canvas, s: GardenSprite) {
        val p = (if (s.step < 0) art.thing(s.picture) else art.steps(s.picture).getOrNull(s.step)) ?: return
        if (!sees(s.x, s.y - s.lift, max(p.w, p.h) * s.scale + 8)) return
        c.save()
        c.translate(s.x, s.y - s.lift)
        c.scale((if (s.flip) -1 else 1) * s.scale, s.scale * s.squash)
        if (s.angle != 0f) c.rotate(s.angle * 180 / PI.toFloat())
        paint.alpha = (alpha(s) * 255).toInt().coerceIn(0, 255)
        p.draw(c, paint)
        paint.alpha = 255
        c.restore()
    }

    private fun thing(c: Canvas, t: Thing) {
        val thirsty = t.kind in dry
        val time = life.time
        val name = if (thirsty) t.kind else if (t.kind == "lantern" && !lampLit) "lantern_off" else if (t.kind == "dandelion" && time - t.blown < 7) "dandelion_blown" else t.kind
        val p = art.thing(name, thirsty) ?: return
        if (!p.shows(t.spot.x, t.spot.y, left, top, right, bottom)) return
        if (t.kind == picked && decorating) {
            box.set(t.spot.x - p.w * 0.43f, t.spot.y - 42, t.spot.x + p.w * 0.43f, t.spot.y + 18)
            c.drawOval(box, ring)
        }
        val u = (time - t.popped) / 0.6f - 1
        val g = max(-1f, (time - t.grows) / 0.45f - 1)
        val k = if (g < 0) max(0.001f, 1 + 2.7f * g * g * g + 1.7f * g * g) else if (u < 0) max(0.2f, 0.35f + 0.65f * (1 + 2.9f * u * u * u + 1.9f * u * u)) else 1f
        val lift = held?.let { if (it.thing === t && it.lifted) 1.1f else 1f } ?: 1f
        val shake = (time - t.shaken).let { if (it < 0.8f && !calm) sin(it * 26) * (0.8f - it) * 0.1f else 0f }
        c.save()
        c.translate(t.spot.x, t.spot.y - if (held?.thing === t) 8 else 0)
        c.scale((if (t.spot.flip) -k else k) * lift, k * lift)
        if (!calm) {
            if (t.kind in table.wet) { c.translate(0f, sin(time * 1.4f + t.phase) * 1.6f); if (t.kind != "waterlily") c.rotate(sin(time * 1.1f + t.phase) * (1 + shake * 30)) }
            else if (p.sways) c.skew(sin(time * 1.25f + t.phase) * 0.018f + shake, 0f) else if (shake != 0f && t !in buildings) c.skew(shake, 0f)
        }
        p.draw(c, paint)
        if (t.kind == "treehouse") art.steps("swing").firstOrNull()?.let { rope ->
            c.translate(112f, -182f)
            c.rotate(life.swingAngle * 180 / PI.toFloat())
            c.translate(0f, 62f)
            rope.draw(c, paint)
        }
        c.restore()
    }

    private fun drawRain(c: Canvas, w: Float, h: Float, density: Float) {
        val r = rain ?: return
        val t = life.time - r.began
        val k = min(1f, min(t * 2, max(0f, (r.length - t) * 1.6f)))
        if (k <= 0 || calm) return
        plain.color = 0xFF35557A.toInt()
        plain.alpha = (k * 0.16f * 255).toInt()
        c.drawRect(0f, 0f, w, h, plain)
        for ((i, d) in r.drops.withIndex()) {
            val y = ((d[1] + t * 1.5f * d[2]) % 1.1f - 0.05f) * h
            val x = d[0] * (w + 60 * density) - y / h * 26 * density
            lines[i * 4] = x
            lines[i * 4 + 1] = y
            lines[i * 4 + 2] = x - 3 * d[2] * density
            lines[i * 4 + 3] = y + 17 * d[2] * density
        }
        falling.strokeWidth = 1.8f * density
        falling.alpha = (k * 0.6f * 255).toInt()
        c.drawLines(lines, falling)
    }

    // ---- petals, stars, hearts, drops and smoke ----

    private fun leaf(length: Float, half: Float, from: Float) = Path().apply { moveTo(from, 0f); quadTo(from + length * 0.45f, -half, from + length, 0f); quadTo(from + length * 0.45f, half, from, 0f) }
    private val petal = leaf(9.5f, 3.2f, -4.7f)
    private val ray = leaf(9f, 2.2f, 0f)
    private val heart = Path().apply { val s = 5f; moveTo(0f, s * 1.1f); cubicTo(-s * 2, -s * 0.2f, -s * 0.9f, -s * 1.5f, 0f, -s * 0.45f); cubicTo(s * 0.9f, -s * 1.5f, s * 2, -s * 0.2f, 0f, s * 1.1f) }

    private fun bit(c: Canvas, b: GardenBit) {
        val left = 1 - b.age / b.life
        plain.color = b.color
        plain.alpha = ((if (b.shape == GardenBit.Shape.Smoke) min(0.5f, b.age) * left else min(1f, left * 2)) * 255).toInt().coerceIn(0, 255)
        c.save()
        c.translate(b.x, b.y)
        when (b.shape) {
            GardenBit.Shape.Petal, GardenBit.Shape.Drop -> { c.rotate(b.turn * 57.3f); c.drawPath(petal, plain) }
            GardenBit.Shape.Star -> { val s = sin(left * PI.toFloat()); c.scale(s, s); c.rotate(b.turn * 11); repeat(4) { c.drawPath(ray, plain); c.rotate(90f) } }
            GardenBit.Shape.Heart -> c.drawPath(heart, plain)
            GardenBit.Shape.Smoke -> c.drawCircle(sin(b.age * 1.5f) * 4, 0f, 5 + b.age * 5, plain)
            GardenBit.Shape.Seed -> {
                c.rotate(sin(b.age * 3 + b.turn) * 23)
                plain.strokeWidth = 0.8f
                c.drawLine(0f, 6f, 0f, 0f, plain)
                for (i in -2..2) c.drawLine(0f, 0f, i * 2.4f, -5f + abs(i), plain)
            }
        }
        c.restore()
    }
}
