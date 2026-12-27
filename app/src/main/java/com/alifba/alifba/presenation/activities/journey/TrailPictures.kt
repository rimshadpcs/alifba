package com.alifba.alifba.presenation.activities.journey

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin

// The Prophets' trail's pictures (content/activities/prophets/trail), bundled as "trail_{name}", and the Seerah's
// (content/activities/seerah/redraw), bundled as "seerah_{name}". A sprite that has one is
// drawn as its picture wherever the sprite is used: dragged, tapped, carrying the child along a walk or standing beside
// it, in every journey. When a picture is missing, the sprite's drawing is used as before. iOS: TrailPictures.swift.

/** The bundled picture drawn in place of a sprite's drawing */
internal val trailPictures: Map<JourneySprite, String> = mapOf(
    JourneySprite.Ant to "trail_ant", JourneySprite.AntNest to "trail_ant_nest", JourneySprite.Ark to "trail_ark",
    JourneySprite.ArkFrame to "trail_ark_frame", JourneySprite.ArmourFrame to "trail_armour_frame",
    JourneySprite.BasketMarker to "trail_basket_marker", JourneySprite.BedouinTent to "trail_bedouin_tent",
    JourneySprite.BirdFlock to "trail_bird_flock", JourneySprite.CamelCaravan to "trail_camel_caravan",
    JourneySprite.ClayBird to "trail_clay_bird", JourneySprite.ClayCup to "trail_clay_cup",
    JourneySprite.Cradle to "trail_cradle", JourneySprite.DateBasket to "trail_date_basket",
    JourneySprite.ElevenStars to "trail_eleven_stars", JourneySprite.Footsteps to "trail_footsteps",
    JourneySprite.GrainSack to "trail_grain_sack", JourneySprite.Hill to "trail_hill",
    JourneySprite.IronRing to "trail_iron_ring", JourneySprite.KaabaFrame to "trail_kaaba_frame",
    JourneySprite.KaabaStone to "trail_kaaba_stone", JourneySprite.Lantern to "trail_lantern",
    JourneySprite.LeafName to "trail_leaf_name", JourneySprite.MakkanHouse to "trail_makkan_house",
    JourneySprite.Moon to "trail_moon", JourneySprite.PairBirds to "trail_pair_birds",
    JourneySprite.PairCamels to "trail_pair_camels", JourneySprite.PairElephants to "trail_pair_elephants",
    JourneySprite.PairLions to "trail_pair_lions", JourneySprite.PairSheep to "trail_pair_sheep",
    JourneySprite.Palace to "trail_palace", JourneySprite.PalmTree to "trail_palm_tree",
    JourneySprite.PeopleMarker to "trail_people_marker", JourneySprite.Pond to "trail_pond",
    JourneySprite.QuranStand to "trail_quran_stand", JourneySprite.RockHill to "trail_rock_hill",
    JourneySprite.RockHomes to "trail_rock_homes", JourneySprite.RoundTree to "trail_round_tree",
    JourneySprite.ScaleWeight to "trail_scale_weight", JourneySprite.ScaleWeightHollow to "trail_scale_weight_hollow",
    JourneySprite.SheCamel to "trail_she_camel", JourneySprite.Sheep to "trail_sheep",
    JourneySprite.SkyStar to "trail_sky_star", JourneySprite.SmallBoat to "trail_small_boat",
    JourneySprite.SpiceSack to "trail_spice_sack", JourneySprite.Spring to "trail_spring",
    JourneySprite.Staff to "trail_staff", JourneySprite.StarPiece to "trail_star_piece",
    JourneySprite.Storehouse to "trail_storehouse", JourneySprite.Sun to "trail_sun",
    JourneySprite.TallPillars to "trail_tall_pillars", JourneySprite.Tower to "trail_tower",
    JourneySprite.TrailSign to "trail_trail_sign", JourneySprite.TribeBanner to "trail_tribe_banner",
    JourneySprite.WaterBucket to "trail_water_bucket", JourneySprite.Whale to "trail_whale",
    JourneySprite.WoodPlank to "trail_wood_plank",
    // The Seerah's
    JourneySprite.RiverBoat to "seerah_river_boat", JourneySprite.RiverDock to "seerah_river_dock", JourneySprite.Kaaba to "seerah_kaaba",
    JourneySprite.ClothBundle to "seerah_cloth_bundle", JourneySprite.MessageLight to "seerah_message_light", JourneySprite.ThreeLamps to "seerah_three_lamps",
    JourneySprite.Cave to "seerah_cave", JourneySprite.FoodBundle to "seerah_food_bundle", JourneySprite.KindHome to "seerah_kind_home",
    JourneySprite.MudBrick to "seerah_mud_brick", JourneySprite.PalmTrunk to "seerah_palm_trunk",
    JourneySprite.PrayerFajr to "seerah_prayer_fajr", JourneySprite.PrayerDhuhr to "seerah_prayer_dhuhr", JourneySprite.PrayerAsr to "seerah_prayer_asr",
    JourneySprite.PrayerMaghrib to "seerah_prayer_maghrib", JourneySprite.PrayerIsha to "seerah_prayer_isha",
    // The wind that carries the child is the wind's own sticker
    JourneySprite.StickerWind to "sticker_wind"
)

/** The toys' parts are all drawn on a card this many units square */
private const val CARD = 512f

/**
 * [drawDragToy]'s toy made of its pictures; false (with nothing drawn) when it has none or one is missing. Every part
 * is drawn on a card as big as the toy, so most are simply laid over each other; [put] places the rest by their middle
 * and size, as shares of [box].
 */
internal fun DrawScope.drawToyPictures(toy: String, got: Int, wanted: Int, share: Float, box: Rect): Boolean {
    val w = box.width
    val h = box.height
    fun parts(vararg names: String): List<ImageBitmap>? =
        names.map { SpriteImages.file("trail_$it") ?: return null }
    fun put(image: ImageBitmap, x: Float = 0.5f, y: Float = 0.5f, size: Float = 1f, alpha: Float = 1f) {
        if (alpha > 0f) drawFitted(image, Rect(Offset(box.left + w * (x - size / 2f), box.top + h * (y - size / 2f)), Size(w * size, h * size)), alpha.coerceAtMost(1f))
    }
    val full = share.coerceIn(0f, 1f)
    /** How far the last piece has come, 0 to 1: 0 until it is dropped */
    val last = if (got >= wanted) (share * wanted - (wanted - 1)).coerceIn(0f, 1f) else 0f
    when (toy) {
        "scales" -> {
            val (stand, beam, hub, goods, pan, weight) = Six(parts("scales_stand", "scales_beam", "scales_hub", "scales_pan_goods", "scales_pan", "scale_weight") ?: return false)
            // The left end hangs low until the weights balance the goods
            val tilt = (1f - share) * 0.26f
            val leftX = 256f - 152f * cos(tilt)
            val leftY = 104f + 152f * sin(tilt) + 12f * cos(tilt)
            val rightX = 256f + 152f * cos(tilt)
            val rightY = 104f - 152f * sin(tilt) + 12f * cos(tilt)
            put(stand)
            // A pan hangs from its hook, which is 196 above the middle of its card
            put(goods, leftX / CARD, (leftY + 196f) / CARD)
            repeat(got) { k -> put(weight, (rightX + (k - (got - 1) / 2f) * 44f) / CARD, (rightY + 134.8f) / CARD, 0.2f) }
            put(pan, rightX / CARD, (rightY + 196f) / CARD)
            rotate(-Math.toDegrees(tilt.toDouble()).toFloat(), Offset(box.left + w * 0.5f, box.top + h * 104f / CARD)) { put(beam) }
            put(hub)
        }
        "chain" -> {
            val (frame, armour, ring) = parts("armour_frame", "armour_done", "iron_ring") ?: return false
            // The shirt turns to steel; as the last ring goes in, the rings become part of it
            put(frame, alpha = 1f - last)
            put(armour, alpha = full)
            val rows = (wanted + 2) / 3
            repeat(got) { k -> put(ring, 0.36f + 0.14f * (k % 3), 0.5f + 0.15f * (k / 3) - 0.075f * (rows - 1), 0.2f, 1f - last) }
        }
        "anthill" -> {
            val (nest, ant) = parts("ant_nest", "ant") ?: return false
            put(nest)
            // The ant that has just been dropped walks in from the left and goes in at the door
            val along = share * wanted - (got - 1)
            if (got > 0 && along < 0.98f) {
                val t = along.coerceIn(0f, 1f)
                val x = -0.3f + 0.8f * t
                val y = 0.86f - 0.2f * t
                rotate(sin(t * 40f) * 4f, Offset(box.left + w * x, box.top + h * y)) { put(ant, x, y, 0.3f * (1f - 0.35f * t), (1f - t) * 6f) }
            }
        }
        "camel_drink" -> {
            val (camel, trough, half, water) = parts("she_camel", "trough", "trough_half", "trough_full") ?: return false
            put(camel, 0.39f, 0.5f, 0.8f)
            put(trough, 0.77f, 0.76f, 0.48f)
            put(half, 0.77f, 0.76f, 0.48f, full * 2f)
            put(water, 0.77f, 0.76f, 0.48f, full * 2f - 1f)
        }
        "storehouse_fill" -> {
            val (house, grain) = parts("storehouse_open", "grain") ?: return false
            put(house)
            // The grain rises inside the doorway
            if (full > 0f) {
                fun x(v: Float) = box.left + w * v / CARD
                fun y(v: Float) = box.top + h * v / CARD
                val door = Path().apply {
                    moveTo(x(174f), y(471f)); lineTo(x(174f), y(330f))
                    quadraticBezierTo(x(174f), y(246f), x(256f), y(246f))
                    quadraticBezierTo(x(338f), y(246f), x(338f), y(330f))
                    lineTo(x(338f), y(471f)); close()
                }
                clipPath(door) { put(grain, y = 0.5f + 0.32f * (1f - full)) }
            }
        }
        "cup_fill" -> {
            val (spring, empty, cup, stream) = parts("spring", "cup_empty", "clay_cup", "cup_stream") ?: return false
            put(spring, 0.31f, 0.42f, 0.74f)
            put(empty, 0.76f, 0.72f, 0.5f)
            put(cup, 0.76f, 0.72f, 0.5f, full)
            // While it fills, a stream runs from the spring into the cup
            if (full > 0f && full < 1f) put(stream)
        }
        "star_rise" -> {
            val (sky, star) = parts("eleven_stars", "star_piece") ?: return false
            put(sky)
            if (full > 0f) {
                val y = 1.02f - 0.52f * full
                drawCircle(Color(0xFFFFF1B8).copy(alpha = 0.28f * full), w * 150f / CARD * full, Offset(box.left + w * 0.5f, box.top + h * y))
                put(star, 0.5f, y, 0.24f + 0.2f * full)
            }
        }
        "kaaba_build" -> {
            // Eight pictures of the walls going up; with the last stone, the cloth, the band and the door
            val row = (got * 8 / wanted.coerceAtLeast(1)).coerceIn(0, 8)
            val (walls, done) = parts(if (row == 0) "kaaba_frame" else "kaaba_$row", "kaaba_done") ?: return false
            put(walls)
            put(done, alpha = last)
        }
        else -> return false
    }
    return true
}

/** Six pictures taken out of a list by name */
private class Six(private val all: List<ImageBitmap>) {
    operator fun component1() = all[0]
    operator fun component2() = all[1]
    operator fun component3() = all[2]
    operator fun component4() = all[3]
    operator fun component5() = all[4]
    operator fun component6() = all[5]
}

/**
 * [drawMasjidBuild]'s masjid made of its pictures; false (with nothing drawn) when one is missing. They are all cards as
 * big as the building (800 x 500), laid over each other; every brick delivered uncovers its own piece of the wall.
 */
internal fun DrawScope.drawMasjidPictures(bricks: Int, ofBricks: Int, trunks: Int, ofTrunks: Int, box: Rect): Boolean {
    val art = listOf("shade", "ghost", "walls", "lit", "trunk", "roof").map { SpriteImages.file("seerah_masjid_$it") ?: return false }
    fun part(x: Float, y: Float, w: Float, h: Float) = Rect(Offset(box.left + box.width * x, box.top + box.height * y), Size(box.width * w, box.height * h))
    drawFitted(art[0], box)
    if (bricks < ofBricks || trunks < ofTrunks) drawFitted(art[1], box)
    // The wall: two bricks to a course, from the ground up
    val courses = (maxOf(ofBricks, 1) + 1) / 2
    val course = 0.56f / courses
    val laid = minOf(bricks, ofBricks)
    if (laid > 0) {
        val open = Path().apply { for (i in 0 until laid) addRect(part(if (i % 2 == 0) 0.1f else 0.5f, 0.92f - course * (i / 2 + 1), 0.4f, course)) }
        clipPath(open) { drawFitted(art[2], box) }
    }
    if (bricks >= ofBricks) drawFitted(art[3], box)
    for (i in 0 until minOf(trunks, ofTrunks)) {
        val x = 0.1125f + if (ofTrunks > 1) 0.71f * i / (ofTrunks - 1) else 0.355f
        drawFitted(art[4], part(x, 0.272f, 0.0775f, 0.656f))
    }
    if (trunks >= ofTrunks) drawFitted(art[5], box)
    return true
}
