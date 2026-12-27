package com.alifba.alifba.presenation.activities.journey

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform

// The painted lands of the Prophets' trail (content/activities/prophets/scenes/redraw) and of the Seerah river
// (content/activities/seerah/redraw): each stop's land in three layers, bundled as "land_{name}_{sky|far|front}". The app
// draws the way, its signposts and the walker, or the river, its docks and the boat, over them. When a picture
// is missing, the land is drawn in code as before (see [drawRiverside]). iOS: LandPictures.swift, the same numbers.

/** The pictures are painted on a screen this many units wide, whose top is 0; tablets see a little above and below it */
private const val SCREEN = 1920f
/** The far and front layers start this far left of the screen, so the land is already there while the child walks in */
private const val LEFT = -600f
/** Where each layer ends: the sky starts at [SKY_TOP]; the others are trimmed above, so they are placed by their foot */
private const val SKY_TOP = -200f
private const val FAR_FOOT = 600f
private const val FRONT_FOOT = 1280f
/** The ground covers everything from here down */
private const val GROUND_FROM = 580f

/** How far the land slides on a walk, where the two lands meet, how softly, and how fast the far hills go (see JourneySail.kt) */
private const val WALK_GAP = 0.72f
private const val MEET = DOCK_FROM + WALK_GAP / 2f
private const val MEET_BLEND = 0.09f
private const val FAR_SPEED = 0.5f

/** One land's pictures, and the colours that carry its sky and ground on past them on a very tall screen */
internal class LandPicture(val sky: ImageBitmap, val far: ImageBitmap, val front: ImageBitmap) {
    val above: Color = Color(sky.asAndroidBitmap().getPixel(sky.width / 2, 0))
    val below: Color = Color(front.asAndroidBitmap().getPixel(front.width / 2, front.height - 1))
}

/** The painted lands in memory: only the last few, because each is about 19 MB once unpacked. */
internal object LandPictures {
    /** The land just left, the one the child is in and the next one */
    private const val KEEP = 3
    val names = setOf(
        "garden", "heights", "shore", "dunes", "rocks", "city", "dusk", "makkah", "pasture", "homestead", "nile", "spring", "madyan",
        "egypt", "tur", "steppe", "highland", "antvalley", "ridge", "starfield", "coast", "courtyard", "olive", "palmgrove", "calm"
    )
    /** The Seerah's: their horizon is higher and they keep clear of the river, so a trail can't use them */
    val rivers = setOf("valley", "night", "desert", "mountain", "green", "oasis", "plain")
    private val lands = object : LinkedHashMap<String, LandPicture>(8, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, LandPicture>?): Boolean = size > KEEP
    }

    /**
     * The pictures of the land called [name], unpacking them if need be; null when it has none. Safe to call from any
     * thread: the unpacking is outside the lock, so drawing one land never waits for the next one.
     */
    fun get(name: String): LandPicture? {
        if (name !in names && name !in rivers) return null
        synchronized(lands) { lands[name] }?.let { return it }
        val land = LandPicture(
            sky = SpriteImages.read("land_${name}_sky") ?: return null,
            far = SpriteImages.read("land_${name}_far") ?: return null,
            front = SpriteImages.read("land_${name}_front") ?: return null
        )
        return synchronized(lands) { lands.getOrPut(name) { land } }
    }

    fun clear() = synchronized(lands) { lands.clear() }
}

/**
 * The painted land of a stop, the whole screen: its sky, its far hills and its ground. On a walk from [fromLand] to
 * [land] the sky stands still and changes from one to the other, the far hills go by at half speed, and the ground slides
 * by [slide] screen widths, one land melting into the next where they meet. False, with nothing drawn, when either land
 * has no pictures. [moving]: a walk or sail, which can also go from a land into more of the same.
 */
internal fun DrawScope.drawLandPictures(imageTop: Float, slide: Float, fromLand: String, land: String, trail: Boolean, moving: Boolean): Boolean {
    if ((land in LandPictures.rivers) == trail || (fromLand in LandPictures.rivers) == trail) return false
    val here = LandPictures.get(land) ?: return false
    val before = if (fromLand == land) here else LandPictures.get(fromLand) ?: return false
    val k = size.width / SCREEN

    /** [image] with its left edge [left] units from the screen's and its foot at [foot]; [mirrored], it goes left from there */
    fun put(image: ImageBitmap, left: Float, foot: Float, alpha: Float = 1f, mirrored: Boolean = false) {
        if (alpha <= 0f) return
        withTransform({
            translate(left * k, imageTop + (foot - image.height) * k)
            scale(if (mirrored) -k else k, k, Offset.Zero)
        }) { drawImage(image, alpha = alpha.coerceAtMost(1f)) }
    }
    fun sky(of: LandPicture, alpha: Float) {
        if (alpha <= 0f) return
        val top = imageTop + SKY_TOP * k
        if (top > 0f) drawRect(of.above, size = Size(size.width, top + 1f), alpha = alpha.coerceAtMost(1f))
        put(of.sky, 0f, SKY_TOP + of.sky.height, alpha)
    }
    /** The far hills, [shift] screen widths to the right. Past either end they carry on as their own mirror image. */
    fun far(of: LandPicture, shift: Float, alpha: Float) {
        val left = LEFT + shift * SCREEN
        val right = left + of.far.width
        put(of.far, left, FAR_FOOT, alpha)
        if (left > 0f) put(of.far, left + 1f, FAR_FOOT, alpha, mirrored = true)
        if (right < SCREEN) put(of.far, right + of.far.width - 1f, FAR_FOOT, alpha, mirrored = true)
    }
    fun front(of: LandPicture, shift: Float) {
        val foot = imageTop + FRONT_FOOT * k
        if (foot < size.height) drawRect(of.below, Offset(0f, foot - 1f), Size(size.width, size.height - foot + 1f))
        put(of.front, LEFT + shift * SCREEN, FRONT_FOOT)
    }

    if (before === here && !moving) {
        sky(here, 1f)
        far(here, 0f, 1f)
        front(here, 0f)
        return true
    }
    val t = (slide / WALK_GAP).coerceIn(0f, 1f)
    sky(before, 1f)
    sky(here, t)
    far(before, -slide * FAR_SPEED, 2f - 2f * t)
    far(here, (WALK_GAP - slide) * FAR_SPEED, 2f * t)
    val meet = (MEET - slide) * size.width
    val blend = MEET_BLEND * size.width
    if (meet + blend <= 0f) {
        front(here, WALK_GAP - slide)
        return true
    }
    // Under both, so nothing shows through the ground where they melt into each other
    val ground = imageTop + GROUND_FROM * k
    drawRect(here.below, Offset(0f, ground), Size(size.width, (size.height - ground).coerceAtLeast(0f)))
    /** Draws [content] between [from] and [to] across the screen, fading as [fade] says */
    fun faded(from: Float, to: Float, fade: Brush, content: () -> Unit) {
        val area = Rect(from.coerceIn(0f, size.width), 0f, to.coerceIn(0f, size.width), size.height)
        if (area.width <= 0f) return
        val canvas = drawContext.canvas
        canvas.saveLayer(area, Paint())
        canvas.clipRect(area)
        content()
        drawRect(fade, area.topLeft, area.size, blendMode = BlendMode.DstIn)
        canvas.restore()
    }
    faded(0f, meet + blend, Brush.horizontalGradient(listOf(Color.White, Color.Transparent), startX = meet + blend / 2f, endX = meet + blend)) { front(before, -slide) }
    faded(meet - blend, size.width, Brush.horizontalGradient(listOf(Color.Transparent, Color.White), startX = meet - blend, endX = meet + blend)) { front(here, WALK_GAP - slide) }
    return true
}
