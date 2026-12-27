package com.alifba.alifba.presenation.garden

import android.graphics.BlendMode
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

/**
 * QA build only: a finished garden with everything moving, and how smoothly this device draws it.
 * adb shell am start -n com.alifba.alifba.qa/com.alifba.alifba.presenation.garden.GardenSpeedTestActivity
 * iOS: GardenSpeedTest.swift.
 */
class GardenSpeedTestActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GardenSpeedTest() }
    }
}

private const val PART_SECONDS = 8f
private val parts = listOf("Day", "Evening", "Evening + rain")

private class Thing(val picture: GardenPicture, val x: Float, val y: Float, val flip: Boolean, val phase: Float)

/** Walks, swims or flies between random places in its area. */
private class Animal(val steps: List<GardenPicture>, val step: Float, val area: FloatArray, val seconds: Float, val layer: Float?) {
    private var fromX = Random.nextFloat() * (area[2] - area[0]) + area[0]
    private var fromY = Random.nextFloat() * (area[3] - area[1]) + area[1]
    private var toX = fromX
    private var toY = fromY
    private var began = -seconds
    var x = fromX; var y = fromY; var flip = false

    fun move(t: Float) {
        if (t - began >= seconds) {
            fromX = toX; fromY = toY; began = t
            toX = Random.nextFloat() * (area[2] - area[0]) + area[0]
            toY = Random.nextFloat() * (area[3] - area[1]) + area[1]
            flip = toX < fromX
        }
        val u = (t - began) / seconds
        x = fromX + (toX - fromX) * u
        y = fromY + (toY - fromY) * u
    }

    fun picture(t: Float) = steps[(t / step).toInt() % steps.size]
}

private class SpeedGarden(activity: ComponentActivity, val art: GardenArt, private val began: Long) {
    val things: List<Thing>
    val animals: List<Animal>

    init {
        val full = JSONObject(activity.assets.open("garden/garden_full.json").bufferedReader().use { it.readText() })
        val list = full.getJSONArray("things")
        things = (0 until list.length()).mapNotNull { i ->
            val o = list.getJSONObject(i)
            art.thing(o.getString("k"))?.let { Thing(it, o.getDouble("x").toFloat(), o.getDouble("y").toFloat(), o.getBoolean("f"), (i % 9) * 0.7f) }
        }.sortedBy { it.y }
        val p = full.getJSONObject("pond")
        val px = p.getDouble("x").toFloat(); val py = p.getDouble("y").toFloat(); val rx = p.getDouble("rx").toFloat(); val ry = p.getDouble("ry").toFloat()
        val pond = floatArrayOf(px - rx * 0.6f, py - ry * 0.5f, px + rx * 0.6f, py + ry * 0.5f)
        val lawn = floatArrayOf(200f, 300f, art.width - 200f, art.height - 300f)
        fun animal(name: String, step: Float, area: FloatArray, seconds: Float, layer: Float?) = Animal(art.steps(name), step, area, seconds, layer)
        animals = listOf("bee_fly", "bee_fly", "butterfly_blue", "butterfly_pink", "butterfly_yellow", "butterfly_violet", "bird_fly", "hoopoe_fly")
            .map { animal(it, if (it == "bee_fly") 0.03f else 0.07f, lawn, 5f, 1e6f) } +
            listOf("squirrel_run" to 3f, "squirrel_run" to 3.4f, "rabbit_hop" to 3.6f, "kitten_walk" to 6f).map { animal(it.first, 0.07f, lawn, it.second, null) } +
            listOf("koi_swim", "koi2_swim").map { animal(it, 0.12f, pond, 7f, -1f) } +
            listOf("duck", "duckling", "duckling", "duckling", "duckling").map { animal(it, 1f, pond, 6.5f, null) }
    }

    val loadSeconds = (SystemClock.elapsedRealtime() - began) / 1000f
}

@Composable
private fun ComponentActivity.GardenSpeedTest() {
    var garden by remember { mutableStateOf<SpeedGarden?>(null) }
    var report by remember { mutableStateOf("Loading…") }
    var now by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        val made = withContext(Dispatchers.Default) {
            val began = SystemClock.elapsedRealtime()
            val art = GardenArt(this@GardenSpeedTest)
            art.load(art.allThings, art.allAnimals)
            SpeedGarden(this@GardenSpeedTest, art, began)
        }
        garden = made
        val frames = List(parts.size) { mutableListOf<Long>() }
        val lines = mutableListOf<String>()
        val head = "%d things, loaded in %.1f s".format(made.things.size, made.loadSeconds)
        // The first second and a half puts the pictures in graphics memory
        var first = 0L
        var last = 0L
        while (lines.size < parts.size) {
            withFrameNanos { time ->
                if (first == 0L) first = time + 1_500_000_000L
                now = time - first
                val gap = time - last
                last = time
                if (time < first) return@withFrameNanos
                val t = (time - first) / 1e9f
                val part = (t / PART_SECONDS).toInt()
                if (part > lines.size || part >= parts.size) {
                    val all = frames[lines.size]
                    lines += "%s: %.0f fps, %.1f%% late, worst %.0f ms".format(
                        parts[lines.size], all.size / (all.sum() / 1e9), all.count { it > 1.5e9 / 60 } * 100.0 / all.size.coerceAtLeast(1), (all.maxOrNull() ?: 0L) / 1e6
                    )
                    report = (listOf(head) + lines + if (lines.size == parts.size) listOf("Done") else emptyList()).joinToString("\n")
                    Log.i("GARDEN-SPEED", report.replace("\n", " | "))
                }
                if (part < parts.size && t - part * PART_SECONDS > 0.3f) frames[part] += gap
            }
        }
        // Keeps moving after the result, so it can be looked at
        while (true) withFrameNanos { now = it - first }
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF33603F))) {
        garden?.let { g -> GardenPicture(g) { now / 1e9f } }
        Text(
            report, fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = Color(0xFF2F3350),
            modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp).fillMaxWidth().background(Color(0xEBFFFFFF), RoundedCornerShape(16.dp)).padding(14.dp)
        )
    }
}

@Composable
private fun GardenPicture(g: SpeedGarden, seconds: () -> Float) {
    val paint = remember { Paint(Paint.FILTER_BITMAP_FLAG) }
    val dark = remember { Paint().apply { color = 0x80121C4E.toInt() } }
    val drop = remember { Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x99DFF3FB.toInt(); strokeWidth = 4f; strokeCap = Paint.Cap.ROUND } }
    val glow = remember {
        Paint().apply {
            shader = RadialGradient(0f, 0f, 20f, 0xFFFFFFB4.toInt(), 0x00F0F06E, Shader.TileMode.CLAMP)
            if (android.os.Build.VERSION.SDK_INT >= 29) blendMode = BlendMode.PLUS else xfermode = PorterDuffXfermode(PorterDuff.Mode.ADD)
        }
    }
    val whole = remember { android.graphics.RectF(0f, 0f, g.art.width, g.art.height) }
    val front = remember { android.graphics.RectF(0f, g.art.frontTop, g.art.width, g.art.height) }

    val flying = remember { g.animals.filter { it.layer == 1e6f } }
    val swimming = remember { g.animals.filter { it.layer == -1f } }
    val walking = remember { g.animals.filter { it.layer == null }.toMutableList() }

    Canvas(Modifier.fillMaxSize()) {
        val t = max(0f, seconds())
        val part = (t / PART_SECONDS).toInt()
        val w = size.width; val h = size.height
        val fit = max(w / g.art.width, h / g.art.height)
        val near = 0.9f * density
        // A slow walk round the whole garden, zooming out to see all of it and back in
        val zoom = fit + (near - fit).coerceAtLeast(0f) * (0.5f + 0.5f * cos(t * 0.8f))
        val halfW = w / 2 / zoom; val halfH = h / 2 / zoom
        val x = (g.art.width / 2 + cos(t * 0.5f) * 560).coerceIn(halfW, g.art.width - halfW)
        val y = (g.art.height / 2 + sin(t * 0.5f) * 620).coerceIn(halfH, g.art.height - halfH)
        drawIntoCanvas { compose ->
            val c = compose.nativeCanvas
            c.save()
            c.scale(zoom, zoom)
            c.translate(halfW - x, halfH - y)
            c.drawBitmap(g.art.ground, null, whole, paint)
            g.animals.forEach { it.move(t) }

            fun animal(a: Animal) {
                c.save(); c.translate(a.x, a.y); if (a.flip) c.scale(-1f, 1f)
                a.picture(t).draw(c, paint); c.restore()
            }
            swimming.forEach { animal(it) }
            walking.sortBy { it.y }
            var next = 0
            val left = x - halfW; val top = y - halfH; val right = x + halfW; val bottom = y + halfH
            for (thing in g.things) {
                if (!thing.picture.shows(thing.x, thing.y, left, top, right, bottom)) continue
                while (next < walking.size && walking[next].y < thing.y) animal(walking[next++])
                c.save()
                c.translate(thing.x, thing.y)
                if (thing.flip) c.scale(-1f, 1f)
                if (thing.picture.sways) c.skew(sin(t * 1.25f + thing.phase) * 0.018f, 0f)
                thing.picture.draw(c, paint)
                c.restore()
            }
            while (next < walking.size) animal(walking[next++])
            c.drawBitmap(g.art.front, null, front, paint)
            flying.forEach { animal(it) }

            if (part >= 1) {
                c.drawRect(whole, dark)
                for (i in 0 until 46) {
                    c.save()
                    c.translate(120f + (i * 397) % (g.art.width - 240) + sin(t * 0.4f + i) * 34, 200f + (i * 631) % (g.art.height - 360) + cos(t * 0.33f + i) * 22)
                    glow.alpha = (max(0f, sin(t * 1.3f + i * 5)) * 255).toInt()
                    c.drawCircle(0f, 0f, 20f, glow)
                    c.restore()
                }
            }
            c.restore()
            if (part >= 2) for (i in 0 until 150) {
                val dy = ((i * 0.618f + t * (1.2f + (i % 5) * 0.12f)) % 1.1f - 0.05f) * h
                val dx = (i * 97 % 1000) / 1000f * w
                c.drawLine(dx, dy, dx - 6, dy + 44, drop)
            }
        }
    }
}
