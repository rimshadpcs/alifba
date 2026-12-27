package com.alifba.alifba.presenation.garden

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

/**
 * The garden's pictures, exported from the playable mock (garden-mock/export.mjs), the same files as
 * the iOS app's Features/Garden/Art. garden_art.json says how big each one is, in garden points, and
 * where its foot (the point that stands on the grass) sits inside the picture. iOS: GardenArt.swift.
 */
class GardenPicture(val bitmap: Bitmap, val w: Float, val h: Float, val footX: Float, val footY: Float, val sways: Boolean) {
    private val box = RectF(-footX, -footY, w - footX, h - footY)

    /** Whether any of it shows when it stands at ([x], [y]) and the screen covers left, top, right, bottom */
    fun shows(x: Float, y: Float, left: Float, top: Float, right: Float, bottom: Float): Boolean {
        val side = maxOf(footX, w - footX) + 8
        return x + side > left && x - side < right && y + h - footY > top && y - footY < bottom
    }

    /** Draws it standing at the canvas's (0, 0), in garden points. */
    fun draw(canvas: Canvas, paint: Paint) = canvas.drawBitmap(bitmap, null, box, paint)
}

class GardenArt(context: Context) {
    private val assets = context.applicationContext.assets
    private val index = JSONObject(assets.open("garden/garden_art.json").bufferedReader().use { it.readText() })
    private val ready = ConcurrentHashMap<String, GardenPicture>()

    val width = index.getJSONObject("world").getDouble("w").toFloat()
    val height = index.getJSONObject("world").getDouble("h").toFloat()
    /** The front hedge is only the bottom of the garden, from here down */
    val frontTop = index.getJSONObject("front").getDouble("y").toFloat()
    val ground: Bitmap by lazy { bitmap("ground") }
    val front: Bitmap by lazy { bitmap("front") }

    val allThings: List<String> get() = index.getJSONObject("things").keys().asSequence().toList()
    val allAnimals: List<String> get() = index.getJSONObject("moving").keys().asSequence().toList()

    /** Reads these on every core, off the main thread, so the garden opens quickly and never stops to load */
    suspend fun load(things: Collection<String>, animals: Collection<String>, wilted: Collection<String> = emptyList()) = withContext(Dispatchers.Default) {
        (things.toSet().map { async { thing(it) } } + wilted.toSet().map { async { thing(it, wilted = true) } } + animals.toSet().map { async { steps(it) } } + async { ground } + async { front }).awaitAll()
    }

    fun thing(name: String, wilted: Boolean = false): GardenPicture? {
        val file = if (wilted) "${name}_dry" else name
        return ready[file] ?: index.getJSONObject(if (wilted) "wilted" else "things").optJSONObject(name)?.let { picture(file, it) }
    }

    private val movements = ConcurrentHashMap<String, List<GardenPicture>>()

    /** Every step of an animal's movement */
    fun steps(name: String): List<GardenPicture> = movements[name] ?: run {
        val list = index.getJSONObject("moving").optJSONArray(name)
        (0 until (list?.length() ?: 0)).map { i -> picture("${name}_$i", list!!.getJSONObject(i)) }.also { movements[name] = it }
    }

    private fun picture(file: String, size: JSONObject): GardenPicture = GardenPicture(
        bitmap(file),
        size.getDouble("w").toFloat(), size.getDouble("h").toFloat(),
        size.getDouble("ax").toFloat(), size.getDouble("ay").toFloat(),
        size.optInt("sway") == 1
    ).also { ready[file] = it }

    private fun bitmap(name: String): Bitmap {
        val options = BitmapFactory.Options()
        // Kept in graphics memory where the system allows it: quicker to draw and not counted as app memory
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) options.inPreferredConfig = Bitmap.Config.HARDWARE
        // Android 7 has no such memory: the ground is the one big picture, so it takes half the space there
        else if (name == "ground") options.inPreferredConfig = Bitmap.Config.RGB_565
        return assets.open("garden/garden_$name.webp").use { requireNotNull(BitmapFactory.decodeStream(it, null, options)) { "garden_$name.webp can't be read" } }
    }
}
