package com.alifba.alifba.presenation.activities.journey

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt

// Simple drawn shapes used by the interactions until the final sprite art arrives. Every sprite is
// drawn inside a box from fractions of its width and height, and iOS's JourneySprites.swift uses
// the same numbers, so the two platforms match. To swap one for real art, replace its drawing here.

enum class JourneySprite {
    Cloth, Sandals, Jacket, Perfume, Bag, Meat, Basket, Pouch, Pebble, Pillar, Hill, RockHill,
    Tent, TentLit, TentFolded, Star, StarDim, ZamzamWell,
    Lantern, MiqatMarker, WashArea, MasjidSmall, BlackStone, MaqamIbrahim, HijrIsmail, GreenLights, Tents, PrayerMats, RestPlace, JabalRahmah, MasjidNamirah, SermonScroll,
    WaterJug, NailClippers, Scissors, ZamzamCup, Cap, LongDress, Headscarf, Shoes, Gloves, Rida, DuaFamily, DuaHeart, DuaDoor, DuaBook, BasketHouse, BasketHeart, BasketHands,
    // The Seerah journey
    Sheep, BedouinTent, ClothBundle, SpiceSack, DateBasket, CamelCaravan, TribeBanner, SmallBoat, RiverBoat, RiverDock, MudBrick, PalmTrunk, PrayerFajr, PrayerDhuhr, PrayerAsr, PrayerMaghrib, PrayerIsha, Cloak,
    Kaaba, BirdFlock, MakkanHouse, MessageLight, ThreeLamps, Cave, FoodBundle, KindHome, QuranStand,
    PalmTree, RoundTree,
    // The Prophets' trail
    StickerTree, StickerStarMountain, StickerArk, StickerWind, StickerSheCamel, WoodPlank, ArkFrame, Ark, PairCamels, PairSheep, PairLions, PairBirds, PairElephants, WaterBucket, SheCamel, TrailSign, Footsteps, Pond, TallPillars, Tower, RockHomes,
    StickerCoolFire, StickerLantern, StickerKaaba, StickerDish, StickerFamilyTree, StickerWell, KaabaStone, KaabaFrame, DishMeat, DishBread, DishWater, GuestTable, LeafName, GrainSack, Storehouse, Moon, ElevenStars, SkyStar, Sun,
    StickerSpring, StickerScales, StickerStaff, StickerTwoStars, StickerHourglass, StickerArmour, StickerCrown, ClayCup, ScaleWeight, ScaleWeightHollow, BalanceScale, BasketMarker, IronRing, ArmourFrame, Ant, AntNest, Palace, Staff, Spring,
    StickerLamp, StickerBrightStar, StickerWhale, StickerMihrab, StickerScroll, StickerCradle, StickerQuran, StarPiece, Whale, Cradle, ClayBird,
    PeopleMarker,
    ZooCamel, ZooSheCamel, ZooElephant, ZooHorse, ZooSnake, ZooCow, ZooRam, ZooSheep, ZooDonkey, ZooBee, ZooAnt, ZooSpider, ZooFly, ZooGnat, ZooLocust, ZooHoopoe, ZooCrow, ZooAbabil, ZooQuail, ZooDog, ZooWolf, ZooTermite, ZooStickerCamel, ZooStickerSheCamel, ZooStickerElephant, ZooStickerHorse, ZooStickerSnake, ZooStickerCow, ZooStickerRam, ZooStickerSheep, ZooStickerDonkey, ZooStickerBee, ZooStickerAnt, ZooStickerSpider, ZooStickerFly, ZooStickerGnat, ZooStickerLocust, ZooStickerHoopoe, ZooStickerCrow, ZooStickerAbabil, ZooStickerQuail, ZooStickerDog, ZooStickerWolf, ZooStickerTermite, CoverDune, CoverRock, CoverPalm, CoverHay, CoverFence, CoverBush, CoverFlower, CoverGrass, CoverBranch, CoverLeaf, CoverCloud, CoverTree, CoverCave, CoverLog, ZooTrough, ZooLetter
}

private val spriteWood = Color(0xFFB07A4A)
private val spriteWoodDark = Color(0xFF8F5F36)
private val spriteStone = Color(0xFFA7ADB5)
private val spriteStoneDark = Color(0xFF8D939B)
private val spritePebble = Color(0xFF8B7B6B)
private val spritePebbleLight = Color(0xFFA99A8A)
private val spriteSand = Color(0xFFD9B77E)
private val spriteSandDark = Color(0xFFC9A56A)
private val spriteFold = Color(0xFFD5D9E0)
private val spriteMeat = Color(0xFFD9534F)
private val spriteMeatLight = Color(0xFFE98A7E)
private val spritePurple = Color(0xFF9B7BD6)

/** A sprite drawn at a fixed size. */
@Composable
internal fun SpriteView(sprite: JourneySprite, width: Dp, height: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width, height)) { drawSprite(sprite, Rect(Offset.Zero, size)) }
}

/** Draws [sprite] to fill [box]: its bundled picture when it has one (see [trailPictures]), else its drawing. */
internal fun DrawScope.drawSprite(sprite: JourneySprite, box: Rect) {
    // The cloak's corners are where its box's are, so it is stretched; every other picture keeps its shape
    if (sprite == JourneySprite.Cloak) SpriteImages.file("seerah_cloak")?.let {
        return drawImage(
            it, dstOffset = IntOffset(box.left.roundToInt(), box.top.roundToInt()),
            dstSize = IntSize(box.width.roundToInt().coerceAtLeast(1), box.height.roundToInt().coerceAtLeast(1))
        )
    }
    trailPictures[sprite]?.let { SpriteImages.file(it) }?.let { return drawFitted(it, box) }
    val w = box.width
    val h = box.height
    fun at(x: Float, y: Float) = Offset(box.left + w * x, box.top + h * y)
    fun rect(x: Float, y: Float, rw: Float, rh: Float, color: Color, corner: Float = 0f) =
        drawRoundRect(color, at(x, y), Size(w * rw, h * rh), CornerRadius(minOf(w, h) * corner))
    fun oval(x: Float, y: Float, rw: Float, rh: Float, color: Color) = drawOval(color, at(x, y), Size(w * rw, h * rh))
    fun poly(color: Color, vararg points: Pair<Float, Float>) = drawPath(
        Path().apply {
            points.forEachIndexed { i, (x, y) -> at(x, y).let { if (i == 0) moveTo(it.x, it.y) else lineTo(it.x, it.y) } }
            close()
        },
        color
    )

    // The Quran zoo's drawings are in their own file: one function can only be so big
    if (sprite.name.startsWith("Zoo") || sprite.name.startsWith("Cover")) return drawZooSprite(sprite, box)
    when (sprite) {
        // A cloak held taut by its four corners: a dark hem, the cloth, two woven bands and two folds. Nothing lies on it.
        JourneySprite.Cloak -> {
            poly(Color(0xFF8E3B30), 0.03f to 0.05f, 0.5f to 0.12f, 0.97f to 0.05f, 0.9f to 0.5f, 0.97f to 0.95f, 0.5f to 0.88f, 0.03f to 0.95f, 0.1f to 0.5f)
            poly(Color(0xFFB8503F), 0.09f to 0.12f, 0.5f to 0.18f, 0.91f to 0.12f, 0.85f to 0.5f, 0.91f to 0.88f, 0.5f to 0.82f, 0.09f to 0.88f, 0.15f to 0.5f)
            poly(Color(0xFFE3C078), 0.17f to 0.22f, 0.5f to 0.26f, 0.83f to 0.22f, 0.83f to 0.26f, 0.5f to 0.3f, 0.17f to 0.26f)
            poly(Color(0xFFE3C078), 0.17f to 0.74f, 0.5f to 0.7f, 0.83f to 0.74f, 0.83f to 0.78f, 0.5f to 0.74f, 0.17f to 0.78f)
            poly(Color(0xFFC96250), 0.3f to 0.36f, 0.33f to 0.36f, 0.37f to 0.64f, 0.34f to 0.64f)
            poly(Color(0xFFC96250), 0.63f to 0.36f, 0.66f to 0.36f, 0.7f to 0.64f, 0.67f to 0.64f)
        }
        // The Kaaba from the side: a black cube with its gold band and door, on a pale floor
        JourneySprite.Kaaba -> {
            rect(0.1f, 0.85f, 0.8f, 0.07f, Color(0xFFD5D9E0), 0.03f)
            rect(0.16f, 0.18f, 0.68f, 0.7f, Color(0xFF1E1E26), 0.03f)
            rect(0.16f, 0.18f, 0.68f, 0.08f, Color(0xFF2F303C), 0.03f)
            rect(0.16f, 0.36f, 0.68f, 0.07f, Color(0xFFE8B33A))
            rect(0.56f, 0.55f, 0.17f, 0.33f, Color(0xFFE8B33A), 0.02f)
            rect(0.59f, 0.59f, 0.11f, 0.29f, Color(0xFFC9962A), 0.02f)
        }
        // A flock of small birds flying over a cloud
        JourneySprite.BirdFlock -> {
            oval(0.12f, 0.62f, 0.34f, 0.24f, Color(0xFFFFFFFF))
            oval(0.32f, 0.54f, 0.4f, 0.32f, Color(0xFFFFFFFF))
            oval(0.56f, 0.64f, 0.32f, 0.22f, Color(0xFFFFFFFF))
            rect(0.16f, 0.72f, 0.68f, 0.14f, Color(0xFFFFFFFF), 0.07f)
            poly(Color(0xFF2B3A67), 0.37f to 0.135f, 0.442f to 0.119f, 0.5f to 0.187f, 0.558f to 0.119f, 0.63f to 0.135f, 0.5f to 0.252f)
            poly(Color(0xFF2B3A67), 0.13f to 0.285f, 0.191f to 0.272f, 0.24f to 0.329f, 0.289f to 0.272f, 0.35f to 0.285f, 0.24f to 0.384f)
            poly(Color(0xFF2B3A67), 0.66f to 0.275f, 0.721f to 0.262f, 0.77f to 0.319f, 0.82f to 0.262f, 0.88f to 0.275f, 0.77f to 0.374f)
            poly(Color(0xFF2B3A67), 0.31f to 0.425f, 0.36f to 0.414f, 0.4f to 0.461f, 0.441f to 0.414f, 0.49f to 0.425f, 0.4f to 0.506f)
            poly(Color(0xFF2B3A67), 0.54f to 0.455f, 0.59f to 0.444f, 0.63f to 0.491f, 0.67f to 0.444f, 0.72f to 0.455f, 0.63f to 0.536f)
        }
        // A small flat-roofed house of old Makkah with two lit windows
        JourneySprite.MakkanHouse -> {
            rect(0.16f, 0.36f, 0.68f, 0.54f, Color(0xFFC8A06A), 0.03f)
            rect(0.11f, 0.28f, 0.78f, 0.11f, Color(0xFFA9824F), 0.03f)
            rect(0.42f, 0.58f, 0.16f, 0.32f, Color(0xFF8F5F36), 0.07f)
            rect(0.23f, 0.47f, 0.13f, 0.17f, Color(0xFFF6C445), 0.03f)
            rect(0.64f, 0.47f, 0.13f, 0.17f, Color(0xFFF6C445), 0.03f)
            rect(0.08f, 0.88f, 0.84f, 0.05f, Color(0xFFA9824F), 0.02f)
        }
        // A light spreading out: a pale glow, eight rays and a bright middle
        JourneySprite.MessageLight -> {
            oval(0.04f, 0.04f, 0.92f, 0.92f, Color(0xFFFFF3C4))
            poly(Color(0xFFF6C445), 0.765f to 0.446f, 0.97f to 0.5f, 0.765f to 0.554f)
            poly(Color(0xFFF6C445), 0.725f to 0.649f, 0.832f to 0.832f, 0.649f to 0.725f)
            poly(Color(0xFFF6C445), 0.554f to 0.765f, 0.5f to 0.97f, 0.446f to 0.765f)
            poly(Color(0xFFF6C445), 0.351f to 0.725f, 0.168f to 0.832f, 0.275f to 0.649f)
            poly(Color(0xFFF6C445), 0.235f to 0.554f, 0.03f to 0.5f, 0.235f to 0.446f)
            poly(Color(0xFFF6C445), 0.275f to 0.351f, 0.168f to 0.168f, 0.351f to 0.275f)
            poly(Color(0xFFF6C445), 0.446f to 0.235f, 0.5f to 0.03f, 0.554f to 0.235f)
            poly(Color(0xFFF6C445), 0.649f to 0.275f, 0.832f to 0.168f, 0.725f to 0.351f)
            oval(0.28f, 0.28f, 0.44f, 0.44f, Color(0xFFF6C445))
            oval(0.38f, 0.38f, 0.24f, 0.24f, Color(0xFFFFFFFF))
        }
        // Three small oil lamps burning side by side
        JourneySprite.ThreeLamps -> {
            oval(0.05f, 0.2f, 0.26f, 0.4f, Color(0xFFFFF3C4))
            oval(0.13f, 0.26f, 0.1f, 0.28f, Color(0xFFF6C445))
            oval(0.155f, 0.38f, 0.05f, 0.13f, Color(0xFFFFFFFF))
            poly(Color(0xFFB07A4A), 0.05f to 0.56f, 0.31f to 0.56f, 0.25f to 0.74f, 0.11f to 0.74f)
            rect(0.13f, 0.74f, 0.1f, 0.06f, Color(0xFF8F5F36), 0.02f)
            oval(0.37f, 0.2f, 0.26f, 0.4f, Color(0xFFFFF3C4))
            oval(0.45f, 0.26f, 0.1f, 0.28f, Color(0xFFF6C445))
            oval(0.475f, 0.38f, 0.05f, 0.13f, Color(0xFFFFFFFF))
            poly(Color(0xFFB07A4A), 0.37f to 0.56f, 0.63f to 0.56f, 0.57f to 0.74f, 0.43f to 0.74f)
            rect(0.45f, 0.74f, 0.1f, 0.06f, Color(0xFF8F5F36), 0.02f)
            oval(0.69f, 0.2f, 0.26f, 0.4f, Color(0xFFFFF3C4))
            oval(0.77f, 0.26f, 0.1f, 0.28f, Color(0xFFF6C445))
            oval(0.795f, 0.38f, 0.05f, 0.13f, Color(0xFFFFFFFF))
            poly(Color(0xFFB07A4A), 0.69f to 0.56f, 0.95f to 0.56f, 0.89f to 0.74f, 0.75f to 0.74f)
            rect(0.77f, 0.74f, 0.1f, 0.06f, Color(0xFF8F5F36), 0.02f)
        }
        // A plain cave: a grey rocky hill, shaded on its left, with a dark opening
        JourneySprite.Cave -> {
            poly(Color(0xFF9A958C), 0f to 0.92f, 0.06f to 0.6f, 0.18f to 0.36f, 0.34f to 0.18f, 0.52f to 0.1f, 0.7f to 0.2f, 0.86f to 0.42f, 0.96f to 0.66f, 1f to 0.92f)
            poly(Color(0xFF7F7A72), 0f to 0.92f, 0.06f to 0.6f, 0.18f to 0.36f, 0.34f to 0.18f, 0.3f to 0.5f, 0.2f to 0.92f)
            poly(Color(0xFFB8B3AA), 0.52f to 0.1f, 0.7f to 0.2f, 0.8f to 0.36f, 0.64f to 0.34f)
            oval(0.36f, 0.44f, 0.32f, 0.48f, Color(0xFF2A2D37))
            rect(0.36f, 0.68f, 0.32f, 0.24f, Color(0xFF2A2D37))
            oval(0.74f, 0.78f, 0.15f, 0.13f, Color(0xFF7F7A72))
            rect(0f, 0.9f, 1f, 0.06f, Color(0xFFC9A56A), 0.03f)
        }
        // A cloth bundle of food, knotted on top and tied round with a torn strip of belt
        JourneySprite.FoodBundle -> {
            poly(Color(0xFFD8C7A6), 0.44f to 0.36f, 0.28f to 0.14f, 0.5f to 0.26f)
            poly(Color(0xFFD8C7A6), 0.56f to 0.36f, 0.72f to 0.14f, 0.5f to 0.26f)
            oval(0.14f, 0.32f, 0.72f, 0.56f, Color(0xFFE9DCC3))
            oval(0.22f, 0.62f, 0.56f, 0.24f, Color(0xFFD8C7A6))
            oval(0.42f, 0.26f, 0.16f, 0.14f, Color(0xFFC9B48C))
            rect(0.15f, 0.52f, 0.7f, 0.1f, Color(0xFFD9534F))
            poly(Color(0xFFD9534F), 0.82f to 0.52f, 0.97f to 0.47f, 0.92f to 0.56f, 0.98f to 0.63f, 0.82f to 0.62f)
            rect(0.15f, 0.56f, 0.7f, 0.02f, Color(0xFFF6C445))
        }
        // A heart over a little house: kindness at home
        JourneySprite.KindHome -> {
            oval(0.35f, 0.04f, 0.15f, 0.15f, Color(0xFFE98A7E))
            oval(0.5f, 0.04f, 0.15f, 0.15f, Color(0xFFE98A7E))
            poly(Color(0xFFE98A7E), 0.356f to 0.138f, 0.644f to 0.138f, 0.5f to 0.317f)
            rect(0.26f, 0.58f, 0.48f, 0.32f, Color(0xFFFFF6DD), 0.03f)
            poly(Color(0xFFD9534F), 0.17f to 0.6f, 0.5f to 0.39f, 0.83f to 0.6f)
            rect(0.44f, 0.7f, 0.12f, 0.2f, Color(0xFFB07A4A), 0.03f)
        }
        // An open Quran glowing on its wooden stand
        JourneySprite.QuranStand -> {
            oval(0.08f, 0.02f, 0.84f, 0.66f, Color(0xFFFFF3C4))
            poly(Color(0xFF8F5F36), 0.22f to 0.58f, 0.31f to 0.58f, 0.75f to 0.93f, 0.66f to 0.93f)
            poly(Color(0xFFB07A4A), 0.78f to 0.58f, 0.69f to 0.58f, 0.25f to 0.93f, 0.34f to 0.93f)
            poly(Color(0xFF2E8B57), 0.1f to 0.24f, 0.5f to 0.34f, 0.9f to 0.24f, 0.9f to 0.6f, 0.5f to 0.69f, 0.1f to 0.6f)
            poly(Color(0xFFFFF6DD), 0.15f to 0.23f, 0.5f to 0.32f, 0.5f to 0.63f, 0.15f to 0.54f)
            poly(Color(0xFFFFF6DD), 0.85f to 0.23f, 0.5f to 0.32f, 0.5f to 0.63f, 0.85f to 0.54f)
            rect(0.22f, 0.37f, 0.2f, 0.025f, Color(0xFFD5D9E0))
            rect(0.22f, 0.44f, 0.2f, 0.025f, Color(0xFFD5D9E0))
            rect(0.58f, 0.37f, 0.2f, 0.025f, Color(0xFFD5D9E0))
            rect(0.58f, 0.44f, 0.2f, 0.025f, Color(0xFFD5D9E0))
            rect(0.485f, 0.32f, 0.03f, 0.4f, Color(0xFFE8B33A))
        }
        // A date palm: a ringed trunk, five fronds and a cluster of dates
        JourneySprite.PalmTree -> {
            poly(Color(0xFFB07A4A), 0.45f to 0.96f, 0.56f to 0.96f, 0.55f to 0.36f, 0.48f to 0.36f)
            rect(0.46f, 0.56f, 0.09f, 0.03f, Color(0xFF8F5F36))
            rect(0.455f, 0.74f, 0.1f, 0.03f, Color(0xFF8F5F36))
            oval(0.04f, 0.22f, 0.48f, 0.2f, Color(0xFF3FA45B))
            oval(0.5f, 0.22f, 0.48f, 0.2f, Color(0xFF3FA45B))
            oval(0.16f, 0.06f, 0.36f, 0.26f, Color(0xFF4CB868))
            oval(0.5f, 0.06f, 0.36f, 0.26f, Color(0xFF4CB868))
            oval(0.32f, 0.02f, 0.38f, 0.3f, Color(0xFF3FA45B))
            oval(0.43f, 0.34f, 0.08f, 0.08f, Color(0xFF7A4526))
            oval(0.5f, 0.35f, 0.08f, 0.08f, Color(0xFF7A4526))
        }
        // A leafy tree: a short trunk under a round crown
        JourneySprite.RoundTree -> {
            rect(0.44f, 0.58f, 0.12f, 0.38f, Color(0xFF8F5F36), 0.03f)
            oval(0.1f, 0.24f, 0.5f, 0.44f, Color(0xFF4CA85A))
            oval(0.42f, 0.24f, 0.48f, 0.44f, Color(0xFF4CA85A))
            oval(0.24f, 0.06f, 0.52f, 0.48f, Color(0xFF4CA85A))
            oval(0.32f, 0.13f, 0.26f, 0.2f, Color(0xFF6BC074))
        }
        // Sticker for Adam: a tree in a gold ring
        JourneySprite.StickerTree -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.463f, 0.55f, 0.074f, 0.236f, Color(0xFF8F5F36), 0.019f)
            oval(0.252f, 0.339f, 0.31f, 0.273f, Color(0xFF4CA85A))
            oval(0.45f, 0.339f, 0.298f, 0.273f, Color(0xFF4CA85A))
            oval(0.339f, 0.227f, 0.322f, 0.298f, Color(0xFF4CA85A))
            oval(0.388f, 0.271f, 0.161f, 0.124f, Color(0xFF6BC074))
        }
        // Sticker for Idris: a star over a high place, in a gold ring
        JourneySprite.StickerStarMountain -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            poly(Color(0xFF9A958C), 0.25f to 0.9f, 0.28f to 0.75f, 0.33f to 0.65f, 0.38f to 0.6f, 0.43f to 0.5f, 0.5f to 0.45f, 0.56f to 0.48f, 0.61f to 0.57f, 0.67f to 0.63f, 0.72f to 0.76f, 0.75f to 0.9f)
            poly(Color(0xFF7F7A72), 0.25f to 0.9f, 0.28f to 0.75f, 0.33f to 0.65f, 0.38f to 0.6f, 0.43f to 0.5f, 0.5f to 0.45f, 0.47f to 0.6f, 0.4f to 0.71f, 0.35f to 0.9f)
            poly(Color(0xFFB8B3AA), 0.5f to 0.45f, 0.56f to 0.48f, 0.61f to 0.57f, 0.55f to 0.61f, 0.51f to 0.55f)
            poly(Color(0xFF8C877E), 0.61f to 0.57f, 0.67f to 0.63f, 0.65f to 0.71f, 0.59f to 0.68f)
            oval(0.58f, 0.8f, 0.1f, 0.1f, Color(0xFF7F7A72))
            poly(Color(0xFFF6C445), 0.5f to 0.14f, 0.531f to 0.234f, 0.63f to 0.239f, 0.552f to 0.296f, 0.578f to 0.392f, 0.5f to 0.338f, 0.422f to 0.392f, 0.448f to 0.296f, 0.37f to 0.239f, 0.469f to 0.234f)
        }
        // Sticker for Nuh: the ark in a gold ring
        JourneySprite.StickerArk -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.376f, 0.289f, 0.248f, 0.186f, Color(0xFFC8A06A), 0.012f)
            poly(Color(0xFF8F5F36), 0.339f to 0.314f, 0.5f to 0.227f, 0.661f to 0.314f)
            rect(0.426f, 0.351f, 0.05f, 0.062f, Color(0xFF7A4526), 0.006f)
            rect(0.525f, 0.351f, 0.05f, 0.062f, Color(0xFF7A4526), 0.006f)
            poly(Color(0xFFB07A4A), 0.209f to 0.463f, 0.791f to 0.463f, 0.711f to 0.736f, 0.289f to 0.736f)
            rect(0.202f, 0.438f, 0.595f, 0.05f, Color(0xFF8F5F36), 0.019f)
            rect(0.252f, 0.55f, 0.496f, 0.012f, Color(0xFF8F5F36))
            rect(0.277f, 0.636f, 0.446f, 0.012f, Color(0xFF8F5F36))
        }
        // Sticker for Hud: the strong wind in a gold ring
        JourneySprite.StickerWind -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.224f, 0.342f, 0.392f, 0.056f, Color(0xFF9CCBF0), 0.028f)
            oval(0.546f, 0.272f, 0.14f, 0.14f, Color(0xFF9CCBF0))
            oval(0.581f, 0.307f, 0.07f, 0.07f, Color(0xFFFFFFFF))
            rect(0.294f, 0.482f, 0.434f, 0.056f, Color(0xFF7FA6EE), 0.028f)
            oval(0.658f, 0.468f, 0.14f, 0.14f, Color(0xFF7FA6EE))
            oval(0.693f, 0.503f, 0.07f, 0.07f, Color(0xFFFFFFFF))
            rect(0.21f, 0.622f, 0.322f, 0.056f, Color(0xFFB7CEF6), 0.028f)
            oval(0.462f, 0.608f, 0.14f, 0.14f, Color(0xFFB7CEF6))
            oval(0.497f, 0.643f, 0.07f, 0.07f, Color(0xFFFFFFFF))
        }
        // Sticker for Salih: the she-camel in a gold ring
        JourneySprite.StickerSheCamel -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            poly(Color(0xFFC9A56A), 0.262f to 0.474f, 0.223f to 0.592f, 0.239f to 0.599f, 0.282f to 0.493f)
            rect(0.355f, 0.54f, 0.036f, 0.224f, Color(0xFFB8935A), 0.013f)
            rect(0.566f, 0.54f, 0.036f, 0.224f, Color(0xFFB8935A), 0.013f)
            poly(Color(0xFFD9B77E), 0.572f to 0.513f, 0.612f to 0.434f, 0.671f to 0.282f, 0.737f to 0.302f, 0.698f to 0.474f, 0.645f to 0.579f)
            oval(0.249f, 0.434f, 0.409f, 0.178f, Color(0xFFD9B77E))
            oval(0.341f, 0.302f, 0.198f, 0.238f, Color(0xFFD9B77E))
            rect(0.302f, 0.553f, 0.04f, 0.224f, Color(0xFFD9B77E), 0.013f)
            rect(0.513f, 0.553f, 0.04f, 0.224f, Color(0xFFD9B77E), 0.013f)
            rect(0.292f, 0.751f, 0.059f, 0.033f, Color(0xFFB8935A), 0.013f)
            rect(0.503f, 0.751f, 0.059f, 0.033f, Color(0xFFB8935A), 0.013f)
            oval(0.652f, 0.223f, 0.119f, 0.092f, Color(0xFFD9B77E))
            oval(0.718f, 0.249f, 0.079f, 0.059f, Color(0xFFD9B77E))
            oval(0.662f, 0.203f, 0.03f, 0.05f, Color(0xFFC9A56A))
            oval(0.718f, 0.253f, 0.018f, 0.018f, Color(0xFF2B3A67))
        }
        // A wooden plank with grain lines and two nails
        JourneySprite.WoodPlank -> {
            rect(0.05f, 0.36f, 0.9f, 0.26f, Color(0xFFB07A4A), 0.03f)
            rect(0.05f, 0.36f, 0.9f, 0.06f, Color(0xFFC8A06A), 0.03f)
            rect(0.14f, 0.48f, 0.3f, 0.02f, Color(0xFF8F5F36))
            rect(0.52f, 0.53f, 0.34f, 0.02f, Color(0xFF8F5F36))
            oval(0.1f, 0.455f, 0.04f, 0.04f, Color(0xFF5E3D22))
            oval(0.86f, 0.455f, 0.04f, 0.04f, Color(0xFF5E3D22))
        }
        // The ark before its planks: a pale hull with its ribs showing
        JourneySprite.ArkFrame -> {
            poly(Color(0xFFEADBB8), 0.03f to 0.44f, 0.97f to 0.44f, 0.84f to 0.88f, 0.16f to 0.88f)
            rect(0.02f, 0.4f, 0.96f, 0.06f, Color(0xFFC8A06A), 0.03f)
            rect(0.16f, 0.84f, 0.68f, 0.05f, Color(0xFFB07A4A), 0.02f)
            rect(0.2f, 0.46f, 0.03f, 0.4f, Color(0xFFC8A06A))
            rect(0.35f, 0.46f, 0.03f, 0.4f, Color(0xFFC8A06A))
            rect(0.5f, 0.46f, 0.03f, 0.4f, Color(0xFFC8A06A))
            rect(0.65f, 0.46f, 0.03f, 0.4f, Color(0xFFC8A06A))
            rect(0.8f, 0.46f, 0.03f, 0.4f, Color(0xFFC8A06A))
        }
        // The ark: a wooden hull with a cabin, no sail
        JourneySprite.Ark -> {
            rect(0.3f, 0.16f, 0.4f, 0.3f, Color(0xFFC8A06A), 0.02f)
            poly(Color(0xFF8F5F36), 0.24f to 0.2f, 0.5f to 0.06f, 0.76f to 0.2f)
            rect(0.38f, 0.26f, 0.08f, 0.1f, Color(0xFF7A4526), 0.01f)
            rect(0.54f, 0.26f, 0.08f, 0.1f, Color(0xFF7A4526), 0.01f)
            poly(Color(0xFFB07A4A), 0.03f to 0.44f, 0.97f to 0.44f, 0.84f to 0.88f, 0.16f to 0.88f)
            rect(0.02f, 0.4f, 0.96f, 0.08f, Color(0xFF8F5F36), 0.03f)
            rect(0.1f, 0.58f, 0.8f, 0.02f, Color(0xFF8F5F36))
            rect(0.14f, 0.72f, 0.72f, 0.02f, Color(0xFF8F5F36))
        }
        // Two camels
        JourneySprite.PairCamels -> {
            poly(Color(0xFFC9A56A), 0.105f to 0.345f, 0.068f to 0.457f, 0.084f to 0.463f, 0.124f to 0.364f)
            rect(0.192f, 0.407f, 0.034f, 0.211f, Color(0xFFB8935A), 0.012f)
            rect(0.391f, 0.407f, 0.034f, 0.211f, Color(0xFFB8935A), 0.012f)
            poly(Color(0xFFD9B77E), 0.397f to 0.382f, 0.434f to 0.308f, 0.49f to 0.165f, 0.552f to 0.184f, 0.515f to 0.345f, 0.465f to 0.444f)
            oval(0.093f, 0.308f, 0.384f, 0.167f, Color(0xFFD9B77E))
            oval(0.18f, 0.184f, 0.186f, 0.223f, Color(0xFFD9B77E))
            rect(0.143f, 0.42f, 0.037f, 0.211f, Color(0xFFD9B77E), 0.012f)
            rect(0.341f, 0.42f, 0.037f, 0.211f, Color(0xFFD9B77E), 0.012f)
            rect(0.133f, 0.606f, 0.056f, 0.031f, Color(0xFFB8935A), 0.012f)
            rect(0.332f, 0.606f, 0.056f, 0.031f, Color(0xFFB8935A), 0.012f)
            oval(0.471f, 0.11f, 0.112f, 0.087f, Color(0xFFD9B77E))
            oval(0.533f, 0.134f, 0.074f, 0.056f, Color(0xFFD9B77E))
            oval(0.48f, 0.091f, 0.028f, 0.046f, Color(0xFFC9A56A))
            oval(0.533f, 0.138f, 0.017f, 0.017f, Color(0xFF2B3A67))
            poly(Color(0xFFC9A56A), 0.419f to 0.582f, 0.377f to 0.708f, 0.394f to 0.715f, 0.44f to 0.603f)
            rect(0.517f, 0.652f, 0.038f, 0.238f, Color(0xFFB8935A), 0.014f)
            rect(0.741f, 0.652f, 0.038f, 0.238f, Color(0xFFB8935A), 0.014f)
            poly(Color(0xFFD9B77E), 0.748f to 0.624f, 0.79f to 0.54f, 0.853f to 0.379f, 0.923f to 0.4f, 0.881f to 0.582f, 0.825f to 0.694f)
            oval(0.405f, 0.54f, 0.434f, 0.189f, Color(0xFFD9B77E))
            oval(0.503f, 0.4f, 0.21f, 0.252f, Color(0xFFD9B77E))
            rect(0.461f, 0.666f, 0.042f, 0.238f, Color(0xFFD9B77E), 0.014f)
            rect(0.685f, 0.666f, 0.042f, 0.238f, Color(0xFFD9B77E), 0.014f)
            rect(0.451f, 0.876f, 0.063f, 0.035f, Color(0xFFB8935A), 0.014f)
            rect(0.674f, 0.876f, 0.063f, 0.035f, Color(0xFFB8935A), 0.014f)
            oval(0.832f, 0.316f, 0.126f, 0.098f, Color(0xFFD9B77E))
            oval(0.902f, 0.344f, 0.084f, 0.063f, Color(0xFFD9B77E))
            oval(0.843f, 0.295f, 0.032f, 0.052f, Color(0xFFC9A56A))
            oval(0.902f, 0.348f, 0.02f, 0.02f, Color(0xFF2B3A67))
        }
        // Two sheep
        JourneySprite.PairSheep -> {
            rect(0.223f, 0.444f, 0.043f, 0.161f, Color(0xFF2A2D37), 0.019f)
            rect(0.372f, 0.444f, 0.043f, 0.161f, Color(0xFF2A2D37), 0.019f)
            rect(0.161f, 0.457f, 0.046f, 0.174f, Color(0xFF3B3F4C), 0.019f)
            rect(0.322f, 0.457f, 0.046f, 0.174f, Color(0xFF3B3F4C), 0.019f)
            oval(0.037f, 0.308f, 0.087f, 0.081f, Color(0xFFFFFFFF))
            oval(0.087f, 0.283f, 0.384f, 0.248f, Color(0xFFE3E6EC))
            oval(0.074f, 0.246f, 0.161f, 0.174f, Color(0xFFFFFFFF))
            oval(0.161f, 0.184f, 0.174f, 0.174f, Color(0xFFFFFFFF))
            oval(0.273f, 0.184f, 0.174f, 0.174f, Color(0xFFFFFFFF))
            oval(0.347f, 0.246f, 0.149f, 0.161f, Color(0xFFFFFFFF))
            oval(0.112f, 0.246f, 0.347f, 0.211f, Color(0xFFFFFFFF))
            oval(0.124f, 0.37f, 0.124f, 0.112f, Color(0xFFE3E6EC))
            oval(0.248f, 0.382f, 0.124f, 0.112f, Color(0xFFE3E6EC))
            oval(0.434f, 0.246f, 0.124f, 0.167f, Color(0xFF3B3F4C))
            oval(0.397f, 0.271f, 0.068f, 0.043f, Color(0xFF3B3F4C))
            oval(0.422f, 0.196f, 0.118f, 0.087f, Color(0xFFFFFFFF))
            oval(0.505f, 0.302f, 0.022f, 0.022f, Color(0xFFFFFFFF))
            rect(0.552f, 0.694f, 0.049f, 0.182f, Color(0xFF2A2D37), 0.021f)
            rect(0.72f, 0.694f, 0.049f, 0.182f, Color(0xFF2A2D37), 0.021f)
            rect(0.482f, 0.708f, 0.052f, 0.196f, Color(0xFF3B3F4C), 0.021f)
            rect(0.664f, 0.708f, 0.052f, 0.196f, Color(0xFF3B3F4C), 0.021f)
            oval(0.342f, 0.54f, 0.098f, 0.091f, Color(0xFFFFFFFF))
            oval(0.398f, 0.512f, 0.434f, 0.28f, Color(0xFFE3E6EC))
            oval(0.384f, 0.47f, 0.182f, 0.196f, Color(0xFFFFFFFF))
            oval(0.482f, 0.4f, 0.196f, 0.196f, Color(0xFFFFFFFF))
            oval(0.608f, 0.4f, 0.196f, 0.196f, Color(0xFFFFFFFF))
            oval(0.692f, 0.47f, 0.168f, 0.182f, Color(0xFFFFFFFF))
            oval(0.426f, 0.47f, 0.392f, 0.238f, Color(0xFFFFFFFF))
            oval(0.44f, 0.61f, 0.14f, 0.126f, Color(0xFFE3E6EC))
            oval(0.58f, 0.624f, 0.14f, 0.126f, Color(0xFFE3E6EC))
            oval(0.79f, 0.47f, 0.14f, 0.189f, Color(0xFF3B3F4C))
            oval(0.748f, 0.498f, 0.077f, 0.049f, Color(0xFF3B3F4C))
            oval(0.776f, 0.414f, 0.133f, 0.098f, Color(0xFFFFFFFF))
            oval(0.87f, 0.533f, 0.025f, 0.025f, Color(0xFFFFFFFF))
        }
        // A lioness and a lion: she has no mane, he has a dark one
        JourneySprite.PairLions -> {
            poly(Color(0xFFCFA04C), 0.124f to 0.36f, 0.062f to 0.31f, 0.043f to 0.236f, 0.062f to 0.23f, 0.084f to 0.298f, 0.143f to 0.335f)
            oval(0.025f, 0.18f, 0.053f, 0.068f, Color(0xFF8A4B1A))
            rect(0.149f, 0.422f, 0.05f, 0.186f, Color(0xFFCFA04C), 0.019f)
            rect(0.347f, 0.422f, 0.05f, 0.186f, Color(0xFFCFA04C), 0.019f)
            oval(0.112f, 0.298f, 0.322f, 0.186f, Color(0xFFE3B766))
            oval(0.31f, 0.286f, 0.136f, 0.198f, Color(0xFFE3B766))
            oval(0.167f, 0.403f, 0.211f, 0.068f, Color(0xFFF1D9A0))
            rect(0.192f, 0.434f, 0.05f, 0.186f, Color(0xFFE3B766), 0.019f)
            rect(0.391f, 0.434f, 0.05f, 0.186f, Color(0xFFE3B766), 0.019f)
            oval(0.186f, 0.596f, 0.068f, 0.037f, Color(0xFFF1D9A0))
            oval(0.384f, 0.596f, 0.068f, 0.037f, Color(0xFFF1D9A0))
            oval(0.335f, 0.236f, 0.124f, 0.149f, Color(0xFFE3B766))
            oval(0.372f, 0.155f, 0.053f, 0.053f, Color(0xFFCFA04C))
            oval(0.48f, 0.155f, 0.053f, 0.053f, Color(0xFFCFA04C))
            oval(0.372f, 0.18f, 0.161f, 0.161f, Color(0xFFE3B766))
            oval(0.415f, 0.258f, 0.074f, 0.068f, Color(0xFFF6E6B8))
            poly(Color(0xFF5E3D22), 0.437f to 0.267f, 0.468f to 0.267f, 0.453f to 0.289f)
            oval(0.406f, 0.227f, 0.019f, 0.022f, Color(0xFF2A2D37))
            oval(0.48f, 0.227f, 0.019f, 0.022f, Color(0xFF2A2D37))
            poly(Color(0xFFC48F35), 0.424f to 0.61f, 0.352f to 0.552f, 0.33f to 0.466f, 0.352f to 0.459f, 0.377f to 0.538f, 0.446f to 0.581f)
            oval(0.309f, 0.401f, 0.061f, 0.079f, Color(0xFF8A4B1A))
            rect(0.453f, 0.682f, 0.058f, 0.216f, Color(0xFFC48F35), 0.022f)
            rect(0.683f, 0.682f, 0.058f, 0.216f, Color(0xFFC48F35), 0.022f)
            oval(0.41f, 0.538f, 0.374f, 0.216f, Color(0xFFD9A441))
            oval(0.64f, 0.524f, 0.158f, 0.23f, Color(0xFFD9A441))
            oval(0.474f, 0.66f, 0.245f, 0.079f, Color(0xFFEBCB7E))
            rect(0.503f, 0.696f, 0.058f, 0.216f, Color(0xFFD9A441), 0.022f)
            rect(0.734f, 0.696f, 0.058f, 0.216f, Color(0xFFD9A441), 0.022f)
            oval(0.496f, 0.884f, 0.079f, 0.043f, Color(0xFFEBCB7E))
            oval(0.726f, 0.884f, 0.079f, 0.043f, Color(0xFFEBCB7E))
            oval(0.633f, 0.322f, 0.331f, 0.389f, Color(0xFF8A4B1A))
            oval(0.662f, 0.358f, 0.274f, 0.317f, Color(0xFFA8641F))
            oval(0.712f, 0.372f, 0.061f, 0.061f, Color(0xFFC48F35))
            oval(0.838f, 0.372f, 0.061f, 0.061f, Color(0xFFC48F35))
            oval(0.712f, 0.401f, 0.187f, 0.187f, Color(0xFFE3B556))
            oval(0.762f, 0.491f, 0.086f, 0.079f, Color(0xFFF6E6B8))
            poly(Color(0xFF5E3D22), 0.788f to 0.502f, 0.824f to 0.502f, 0.806f to 0.527f)
            oval(0.752f, 0.455f, 0.022f, 0.025f, Color(0xFF2A2D37))
            oval(0.838f, 0.455f, 0.022f, 0.025f, Color(0xFF2A2D37))
        }
        // Two doves
        JourneySprite.PairBirds -> {
            poly(Color(0xFFC6CBD2), 0.174f to 0.37f, 0.037f to 0.32f, 0.062f to 0.444f)
            rect(0.26f, 0.482f, 0.012f, 0.099f, Color(0xFFF28C38))
            rect(0.31f, 0.482f, 0.012f, 0.099f, Color(0xFFF28C38))
            oval(0.136f, 0.296f, 0.31f, 0.211f, Color(0xFFE9EEF5))
            oval(0.174f, 0.32f, 0.198f, 0.136f, Color(0xFFC6CBD2))
            oval(0.36f, 0.221f, 0.136f, 0.136f, Color(0xFFE9EEF5))
            poly(Color(0xFFF28C38), 0.484f to 0.271f, 0.546f to 0.292f, 0.484f to 0.314f)
            oval(0.428f, 0.265f, 0.019f, 0.019f, Color(0xFF2A2D37))
            poly(Color(0xFFC6CBD2), 0.496f to 0.61f, 0.342f to 0.554f, 0.37f to 0.694f)
            rect(0.594f, 0.736f, 0.014f, 0.112f, Color(0xFFF28C38))
            rect(0.65f, 0.736f, 0.014f, 0.112f, Color(0xFFF28C38))
            oval(0.454f, 0.526f, 0.35f, 0.238f, Color(0xFFE9EEF5))
            oval(0.496f, 0.554f, 0.224f, 0.154f, Color(0xFFC6CBD2))
            oval(0.706f, 0.442f, 0.154f, 0.154f, Color(0xFFE9EEF5))
            poly(Color(0xFFF28C38), 0.846f to 0.498f, 0.916f to 0.522f, 0.846f to 0.547f)
            oval(0.783f, 0.491f, 0.021f, 0.021f, Color(0xFF2A2D37))
        }
        // Two elephants
        JourneySprite.PairElephants -> {
            rect(0.081f, 0.308f, 0.019f, 0.136f, Color(0xFF8A939E), 0.006f)
            rect(0.136f, 0.432f, 0.068f, 0.198f, Color(0xFF8A939E), 0.019f)
            rect(0.31f, 0.432f, 0.068f, 0.198f, Color(0xFF8A939E), 0.019f)
            oval(0.087f, 0.234f, 0.36f, 0.273f, Color(0xFF9AA3AE))
            rect(0.186f, 0.444f, 0.068f, 0.198f, Color(0xFF9AA3AE), 0.019f)
            rect(0.36f, 0.444f, 0.068f, 0.198f, Color(0xFF9AA3AE), 0.019f)
            oval(0.36f, 0.196f, 0.186f, 0.211f, Color(0xFF9AA3AE))
            oval(0.31f, 0.209f, 0.124f, 0.186f, Color(0xFFB4BCC6))
            poly(Color(0xFF9AA3AE), 0.496f to 0.308f, 0.558f to 0.32f, 0.564f to 0.519f, 0.527f to 0.556f, 0.49f to 0.525f, 0.521f to 0.494f, 0.515f to 0.382f)
            poly(Color(0xFFFFFFFF), 0.459f to 0.37f, 0.515f to 0.432f, 0.471f to 0.413f)
            oval(0.471f, 0.271f, 0.019f, 0.019f, Color(0xFF2A2D37))
            rect(0.391f, 0.54f, 0.021f, 0.154f, Color(0xFF8A939E), 0.007f)
            rect(0.454f, 0.68f, 0.077f, 0.224f, Color(0xFF8A939E), 0.021f)
            rect(0.65f, 0.68f, 0.077f, 0.224f, Color(0xFF8A939E), 0.021f)
            oval(0.398f, 0.456f, 0.406f, 0.308f, Color(0xFF9AA3AE))
            rect(0.51f, 0.694f, 0.077f, 0.224f, Color(0xFF9AA3AE), 0.021f)
            rect(0.706f, 0.694f, 0.077f, 0.224f, Color(0xFF9AA3AE), 0.021f)
            oval(0.706f, 0.414f, 0.21f, 0.238f, Color(0xFF9AA3AE))
            oval(0.65f, 0.428f, 0.14f, 0.21f, Color(0xFFB4BCC6))
            poly(Color(0xFF9AA3AE), 0.86f to 0.54f, 0.93f to 0.554f, 0.937f to 0.778f, 0.895f to 0.82f, 0.853f to 0.785f, 0.888f to 0.75f, 0.881f to 0.624f)
            poly(Color(0xFFFFFFFF), 0.818f to 0.61f, 0.881f to 0.68f, 0.832f to 0.659f)
            oval(0.832f, 0.498f, 0.021f, 0.021f, Color(0xFF2A2D37))
        }
        // A wooden bucket full of water
        JourneySprite.WaterBucket -> {
            poly(Color(0xFFB07A4A), 0.2f to 0.34f, 0.8f to 0.34f, 0.71f to 0.9f, 0.29f to 0.9f)
            rect(0.23f, 0.5f, 0.54f, 0.05f, Color(0xFF8F5F36))
            rect(0.27f, 0.74f, 0.46f, 0.05f, Color(0xFF8F5F36))
            oval(0.2f, 0.24f, 0.6f, 0.2f, Color(0xFF8F5F36))
            oval(0.24f, 0.27f, 0.52f, 0.14f, Color(0xFF7FA6EE))
            oval(0.34f, 0.3f, 0.2f, 0.05f, Color(0xFFB7CEF6))
        }
        // The she-camel: a camel with no saddle
        JourneySprite.SheCamel -> {
            poly(Color(0xFFC9A56A), 0.17f to 0.46f, 0.11f to 0.64f, 0.135f to 0.65f, 0.2f to 0.49f)
            rect(0.31f, 0.56f, 0.055f, 0.34f, Color(0xFFB8935A), 0.02f)
            rect(0.63f, 0.56f, 0.055f, 0.34f, Color(0xFFB8935A), 0.02f)
            poly(Color(0xFFD9B77E), 0.64f to 0.52f, 0.7f to 0.4f, 0.79f to 0.17f, 0.89f to 0.2f, 0.83f to 0.46f, 0.75f to 0.62f)
            oval(0.15f, 0.4f, 0.62f, 0.27f, Color(0xFFD9B77E))
            oval(0.29f, 0.2f, 0.3f, 0.36f, Color(0xFFD9B77E))
            rect(0.23f, 0.58f, 0.06f, 0.34f, Color(0xFFD9B77E), 0.02f)
            rect(0.55f, 0.58f, 0.06f, 0.34f, Color(0xFFD9B77E), 0.02f)
            rect(0.215f, 0.88f, 0.09f, 0.05f, Color(0xFFB8935A), 0.02f)
            rect(0.535f, 0.88f, 0.09f, 0.05f, Color(0xFFB8935A), 0.02f)
            oval(0.76f, 0.08f, 0.18f, 0.14f, Color(0xFFD9B77E))
            oval(0.86f, 0.12f, 0.12f, 0.09f, Color(0xFFD9B77E))
            oval(0.775f, 0.05f, 0.045f, 0.075f, Color(0xFFC9A56A))
            oval(0.86f, 0.125f, 0.028f, 0.028f, Color(0xFF2B3A67))
        }
        // A wooden signpost pointing along the trail
        JourneySprite.TrailSign -> {
            rect(0.44f, 0.2f, 0.1f, 0.74f, Color(0xFF8F5F36), 0.03f)
            poly(Color(0xFFB07A4A), 0.16f to 0.14f, 0.7f to 0.14f, 0.9f to 0.3f, 0.7f to 0.46f, 0.16f to 0.46f)
            rect(0.24f, 0.28f, 0.4f, 0.04f, Color(0xFF8F5F36))
        }
        // The walker on the trail: a pair of sandals stepping forward, on a white disc with a gold ring
        JourneySprite.Footsteps -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.08f, 0.08f, 0.84f, 0.84f, Color(0xFFFFFFFF))
            rect(0.36f, 0.25f, 0.46f, 0.21f, Color(0xFF6E4526), 0.105f)
            rect(0.375f, 0.265f, 0.43f, 0.18f, Color(0xFFC28A55), 0.09f)
            rect(0.39f, 0.28f, 0.14f, 0.15f, Color(0xFFB07A4A), 0.07f)
            poly(Color(0xFF3F7FD6), 0.72f to 0.355f, 0.53f to 0.25f, 0.49f to 0.28f, 0.66f to 0.355f)
            poly(Color(0xFF3F7FD6), 0.72f to 0.355f, 0.53f to 0.46f, 0.49f to 0.43f, 0.66f to 0.355f)
            oval(0.69f, 0.33f, 0.05f, 0.05f, Color(0xFF2F5FB0))
            rect(0.17f, 0.55f, 0.46f, 0.21f, Color(0xFF6E4526), 0.105f)
            rect(0.185f, 0.565f, 0.43f, 0.18f, Color(0xFFC28A55), 0.09f)
            rect(0.2f, 0.58f, 0.14f, 0.15f, Color(0xFFB07A4A), 0.07f)
            poly(Color(0xFF3F7FD6), 0.53f to 0.655f, 0.34f to 0.55f, 0.3f to 0.58f, 0.47f to 0.655f)
            poly(Color(0xFF3F7FD6), 0.53f to 0.655f, 0.34f to 0.76f, 0.3f to 0.73f, 0.47f to 0.655f)
            oval(0.5f, 0.63f, 0.05f, 0.05f, Color(0xFF2F5FB0))
        }
        // A pool of water with a sandy edge and reeds
        JourneySprite.Pond -> {
            oval(0.04f, 0.36f, 0.92f, 0.5f, Color(0xFFDCCB95))
            oval(0.1f, 0.4f, 0.8f, 0.4f, Color(0xFF7FA6EE))
            oval(0.22f, 0.48f, 0.3f, 0.08f, Color(0xFFB7CEF6))
            rect(0.78f, 0.22f, 0.03f, 0.3f, Color(0xFF5FAE57), 0.01f)
            rect(0.84f, 0.28f, 0.03f, 0.24f, Color(0xFF5FAE57), 0.01f)
            oval(0.765f, 0.16f, 0.06f, 0.12f, Color(0xFF7A4526))
        }
        // Three tall stone pillars on one base
        JourneySprite.TallPillars -> {
            rect(0.06f, 0.86f, 0.88f, 0.08f, Color(0xFFC8A06A), 0.02f)
            rect(0.14f, 0.14f, 0.14f, 0.74f, Color(0xFFE3C9A0), 0.02f)
            rect(0.11f, 0.08f, 0.2f, 0.08f, Color(0xFFC8A06A), 0.02f)
            rect(0.24f, 0.16f, 0.04f, 0.7f, Color(0xFFD0B080))
            rect(0.43f, 0.14f, 0.14f, 0.74f, Color(0xFFE3C9A0), 0.02f)
            rect(0.4f, 0.08f, 0.2f, 0.08f, Color(0xFFC8A06A), 0.02f)
            rect(0.53f, 0.16f, 0.04f, 0.7f, Color(0xFFD0B080))
            rect(0.72f, 0.14f, 0.14f, 0.74f, Color(0xFFE3C9A0), 0.02f)
            rect(0.69f, 0.08f, 0.2f, 0.08f, Color(0xFFC8A06A), 0.02f)
            rect(0.82f, 0.16f, 0.04f, 0.7f, Color(0xFFD0B080))
        }
        // A tall tower on a rise, with a notched top
        JourneySprite.Tower -> {
            oval(0.1f, 0.78f, 0.8f, 0.2f, Color(0xFFC9A56A))
            poly(Color(0xFFD9B77E), 0.32f to 0.86f, 0.38f to 0.2f, 0.62f to 0.2f, 0.68f to 0.86f)
            poly(Color(0xFFC8A06A), 0.54f to 0.2f, 0.62f to 0.2f, 0.68f to 0.86f, 0.58f to 0.86f)
            rect(0.32f, 0.1f, 0.08f, 0.12f, Color(0xFFD9B77E))
            rect(0.46f, 0.1f, 0.08f, 0.12f, Color(0xFFD9B77E))
            rect(0.6f, 0.1f, 0.08f, 0.12f, Color(0xFFC8A06A))
            rect(0.45f, 0.4f, 0.1f, 0.16f, Color(0xFF7A4526), 0.04f)
        }
        // Homes carved into a cliff: a rock face with doorways and windows cut into it
        JourneySprite.RockHomes -> {
            poly(Color(0xFFB58E6A), 0f to 0.94f, 0.04f to 0.3f, 0.2f to 0.14f, 0.46f to 0.08f, 0.74f to 0.16f, 0.94f to 0.34f, 1f to 0.94f)
            poly(Color(0xFF9E7755), 0f to 0.94f, 0.04f to 0.3f, 0.2f to 0.14f, 0.24f to 0.5f, 0.14f to 0.94f)
            rect(0.3f, 0.36f, 0.4f, 0.05f, Color(0xFFD2AC86))
            poly(Color(0xFF5E3D22), 0.42f to 0.94f, 0.42f to 0.6f, 0.5f to 0.5f, 0.58f to 0.6f, 0.58f to 0.94f)
            rect(0.26f, 0.62f, 0.09f, 0.14f, Color(0xFF5E3D22), 0.02f)
            rect(0.66f, 0.62f, 0.09f, 0.14f, Color(0xFF5E3D22), 0.02f)
            rect(0.32f, 0.44f, 0.36f, 0.03f, Color(0xFF9E7755))
        }
        // Sticker for Ibrahim: the fire that turned cool, a blue flame, in a gold ring
        JourneySprite.StickerCoolFire -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.289f, 0.661f, 0.422f, 0.062f, Color(0xFF8F5F36), 0.025f)
            poly(Color(0xFFB07A4A), 0.314f to 0.748f, 0.364f to 0.698f, 0.686f to 0.624f, 0.711f to 0.674f)
            poly(Color(0xFF8F5F36), 0.686f to 0.748f, 0.636f to 0.698f, 0.314f to 0.624f, 0.289f to 0.674f)
            poly(Color(0xFF4A7FE0), 0.5f to 0.227f, 0.636f to 0.438f, 0.661f to 0.562f, 0.587f to 0.674f, 0.413f to 0.674f, 0.339f to 0.562f, 0.376f to 0.426f, 0.438f to 0.376f)
            poly(Color(0xFF7FA6EE), 0.5f to 0.351f, 0.593f to 0.5f, 0.599f to 0.587f, 0.55f to 0.661f, 0.45f to 0.661f, 0.401f to 0.587f, 0.426f to 0.488f)
            poly(Color(0xFFDCE8FA), 0.5f to 0.475f, 0.55f to 0.574f, 0.531f to 0.649f, 0.469f to 0.649f, 0.45f to 0.574f)
            oval(0.277f, 0.376f, 0.037f, 0.037f, Color(0xFFB7CEF6))
            oval(0.686f, 0.339f, 0.031f, 0.031f, Color(0xFFB7CEF6))
            oval(0.649f, 0.252f, 0.025f, 0.025f, Color(0xFFDCE8FA))
        }
        // Sticker for Lut: a lantern at night, in a gold ring
        JourneySprite.StickerLantern -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.475f, 0.215f, 0.05f, 0.087f, Color(0xFF2B3A67), 0.012f)
            poly(Color(0xFF2B3A67), 0.364f to 0.388f, 0.5f to 0.277f, 0.636f to 0.388f)
            rect(0.376f, 0.376f, 0.248f, 0.31f, Color(0xFFF6C445), 0.031f)
            oval(0.45f, 0.45f, 0.099f, 0.161f, Color(0xFFFFFFFF))
            rect(0.376f, 0.376f, 0.025f, 0.31f, Color(0xFF2B3A67))
            rect(0.599f, 0.376f, 0.025f, 0.31f, Color(0xFF2B3A67))
            rect(0.351f, 0.674f, 0.298f, 0.05f, Color(0xFF2B3A67), 0.012f)
        }
        // Sticker for Ismail: the Kaaba, in a gold ring
        JourneySprite.StickerKaaba -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.252f, 0.717f, 0.496f, 0.043f, Color(0xFFD5D9E0), 0.019f)
            rect(0.289f, 0.302f, 0.422f, 0.434f, Color(0xFF1E1E26), 0.019f)
            rect(0.289f, 0.302f, 0.422f, 0.05f, Color(0xFF2F303C), 0.019f)
            rect(0.289f, 0.413f, 0.422f, 0.043f, Color(0xFFE8B33A))
            rect(0.537f, 0.531f, 0.105f, 0.205f, Color(0xFFE8B33A), 0.012f)
            rect(0.556f, 0.556f, 0.068f, 0.18f, Color(0xFFC9962A), 0.012f)
        }
        // Sticker for Ishaq: a dish for guests, in a gold ring
        JourneySprite.StickerDish -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            oval(0.227f, 0.5f, 0.546f, 0.223f, Color(0xFFC6CBD2))
            oval(0.252f, 0.5f, 0.496f, 0.186f, Color(0xFFF4F6FA))
            oval(0.339f, 0.376f, 0.322f, 0.223f, Color(0xFF8A4B1A))
            oval(0.364f, 0.388f, 0.273f, 0.161f, Color(0xFFA8641F))
            oval(0.413f, 0.413f, 0.099f, 0.05f, Color(0xFFC98A45))
            rect(0.624f, 0.45f, 0.099f, 0.031f, Color(0xFFF4F6FA), 0.012f)
            oval(0.705f, 0.432f, 0.043f, 0.043f, Color(0xFFF4F6FA))
            oval(0.705f, 0.463f, 0.043f, 0.043f, Color(0xFFF4F6FA))
        }
        // Sticker for Ya'qub: the family tree, in a gold ring
        JourneySprite.StickerFamilyTree -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            poly(Color(0xFF8F5F36), 0.463f to 0.785f, 0.537f to 0.785f, 0.525f to 0.512f, 0.475f to 0.512f)
            poly(Color(0xFF8F5F36), 0.5f to 0.574f, 0.339f to 0.438f, 0.364f to 0.413f, 0.525f to 0.537f)
            poly(Color(0xFF8F5F36), 0.5f to 0.574f, 0.661f to 0.438f, 0.636f to 0.413f, 0.475f to 0.537f)
            poly(Color(0xFF8F5F36), 0.481f to 0.525f, 0.481f to 0.326f, 0.519f to 0.326f, 0.519f to 0.525f)
            oval(0.24f, 0.339f, 0.149f, 0.112f, Color(0xFF3FA45B))
            oval(0.612f, 0.339f, 0.149f, 0.112f, Color(0xFF3FA45B))
            oval(0.426f, 0.227f, 0.149f, 0.112f, Color(0xFF4CB868))
            oval(0.314f, 0.463f, 0.149f, 0.112f, Color(0xFF4CB868))
            oval(0.537f, 0.463f, 0.149f, 0.112f, Color(0xFF3FA45B))
        }
        // Sticker for Yusuf: the well, in a gold ring
        JourneySprite.StickerWell -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.314f, 0.277f, 0.043f, 0.223f, Color(0xFF8F5F36), 0.012f)
            rect(0.643f, 0.277f, 0.043f, 0.223f, Color(0xFF8F5F36), 0.012f)
            rect(0.277f, 0.252f, 0.446f, 0.043f, Color(0xFFB07A4A), 0.019f)
            rect(0.494f, 0.295f, 0.012f, 0.124f, Color(0xFF5E3D22))
            poly(Color(0xFF8D939B), 0.463f to 0.413f, 0.537f to 0.413f, 0.525f to 0.475f, 0.475f to 0.475f)
            rect(0.314f, 0.5f, 0.372f, 0.248f, Color(0xFF9AA3AE), 0.031f)
            rect(0.314f, 0.574f, 0.372f, 0.012f, Color(0xFF8A939E))
            rect(0.314f, 0.661f, 0.372f, 0.012f, Color(0xFF8A939E))
            rect(0.426f, 0.512f, 0.012f, 0.062f, Color(0xFF8A939E))
            rect(0.562f, 0.587f, 0.012f, 0.074f, Color(0xFF8A939E))
            rect(0.388f, 0.674f, 0.012f, 0.074f, Color(0xFF8A939E))
            oval(0.283f, 0.45f, 0.434f, 0.112f, Color(0xFFB4BCC6))
            oval(0.333f, 0.469f, 0.335f, 0.068f, Color(0xFF2A2D37))
        }
        // A grey building stone, lighter on top
        JourneySprite.KaabaStone -> {
            rect(0.1f, 0.3f, 0.8f, 0.44f, Color(0xFF8D939B), 0.06f)
            rect(0.1f, 0.3f, 0.8f, 0.14f, Color(0xFFA7ADB5), 0.06f)
            rect(0.3f, 0.5f, 0.2f, 0.02f, Color(0xFF7F858D))
            rect(0.56f, 0.6f, 0.18f, 0.02f, Color(0xFF7F858D))
        }
        // The Kaaba before its stones: a pale outline of the cube, its band and its door
        JourneySprite.KaabaFrame -> {
            rect(0.1f, 0.85f, 0.8f, 0.07f, Color(0xFFD5D9E0), 0.03f)
            rect(0.16f, 0.18f, 0.68f, 0.7f, Color(0xFFC6CBD2), 0.03f)
            rect(0.16f, 0.36f, 0.68f, 0.07f, Color(0xFFE9EEF5))
            rect(0.56f, 0.55f, 0.17f, 0.33f, Color(0xFFE9EEF5), 0.02f)
            rect(0.16f, 0.5f, 0.68f, 0.012f, Color(0xFFB4BCC6))
            rect(0.16f, 0.62f, 0.68f, 0.012f, Color(0xFFB4BCC6))
            rect(0.16f, 0.74f, 0.68f, 0.012f, Color(0xFFB4BCC6))
        }
        // A plate of roasted meat
        JourneySprite.DishMeat -> {
            oval(0.06f, 0.5f, 0.88f, 0.36f, Color(0xFFC6CBD2))
            oval(0.1f, 0.5f, 0.8f, 0.3f, Color(0xFFF4F6FA))
            oval(0.24f, 0.3f, 0.52f, 0.36f, Color(0xFF8A4B1A))
            oval(0.28f, 0.32f, 0.44f, 0.26f, Color(0xFFA8641F))
            oval(0.36f, 0.36f, 0.16f, 0.08f, Color(0xFFC98A45))
            rect(0.7f, 0.42f, 0.16f, 0.05f, Color(0xFFF4F6FA), 0.02f)
            oval(0.83f, 0.39f, 0.07f, 0.07f, Color(0xFFF4F6FA))
            oval(0.83f, 0.44f, 0.07f, 0.07f, Color(0xFFF4F6FA))
        }
        // A plate of flatbread
        JourneySprite.DishBread -> {
            oval(0.06f, 0.56f, 0.88f, 0.32f, Color(0xFFC6CBD2))
            oval(0.1f, 0.56f, 0.8f, 0.26f, Color(0xFFF4F6FA))
            oval(0.16f, 0.44f, 0.68f, 0.3f, Color(0xFFC99A55))
            oval(0.16f, 0.38f, 0.68f, 0.3f, Color(0xFFE3C078))
            oval(0.2f, 0.3f, 0.6f, 0.28f, Color(0xFFC99A55))
            oval(0.2f, 0.26f, 0.6f, 0.28f, Color(0xFFEBCB7E))
            oval(0.34f, 0.32f, 0.07f, 0.05f, Color(0xFFC99A55))
            oval(0.52f, 0.36f, 0.07f, 0.05f, Color(0xFFC99A55))
            oval(0.44f, 0.44f, 0.07f, 0.05f, Color(0xFFC99A55))
        }
        // A clay cup of water
        JourneySprite.DishWater -> {
            poly(Color(0xFFC8A06A), 0.26f to 0.3f, 0.74f to 0.3f, 0.66f to 0.88f, 0.34f to 0.88f)
            rect(0.3f, 0.48f, 0.4f, 0.05f, Color(0xFFA9824F))
            oval(0.26f, 0.22f, 0.48f, 0.16f, Color(0xFFA9824F))
            oval(0.3f, 0.25f, 0.4f, 0.1f, Color(0xFF7FA6EE))
            oval(0.38f, 0.27f, 0.14f, 0.04f, Color(0xFFB7CEF6))
        }
        // A low round table with a cloth, laid for guests
        JourneySprite.GuestTable -> {
            rect(0.14f, 0.56f, 0.08f, 0.34f, Color(0xFF8F5F36), 0.03f)
            rect(0.78f, 0.56f, 0.08f, 0.34f, Color(0xFF8F5F36), 0.03f)
            oval(0.04f, 0.34f, 0.92f, 0.3f, Color(0xFF8F5F36))
            oval(0.04f, 0.3f, 0.92f, 0.3f, Color(0xFFB07A4A))
            oval(0.14f, 0.33f, 0.72f, 0.22f, Color(0xFFD9534F))
            oval(0.2f, 0.35f, 0.6f, 0.17f, Color(0xFFF7C9C0))
        }
        // A wide green leaf with room for a name on it
        JourneySprite.LeafName -> {
            poly(Color(0xFF2E8B57), 0.02f to 0.5f, 0.14f to 0.3f, 0.4f to 0.2f, 0.7f to 0.24f, 0.98f to 0.5f, 0.7f to 0.76f, 0.4f to 0.8f, 0.14f to 0.7f)
            poly(Color(0xFF3FA45B), 0.06f to 0.5f, 0.17f to 0.34f, 0.4f to 0.25f, 0.68f to 0.29f, 0.92f to 0.5f, 0.68f to 0.71f, 0.4f to 0.75f, 0.17f to 0.66f)
        }
        // A tied sack of grain
        JourneySprite.GrainSack -> {
            oval(0.16f, 0.3f, 0.68f, 0.62f, Color(0xFFC9A56A))
            oval(0.18f, 0.28f, 0.64f, 0.6f, Color(0xFFD9B77E))
            poly(Color(0xFFD9B77E), 0.36f to 0.3f, 0.3f to 0.12f, 0.5f to 0.18f, 0.7f to 0.12f, 0.64f to 0.3f)
            rect(0.36f, 0.26f, 0.28f, 0.06f, Color(0xFF8F5F36), 0.03f)
            oval(0.42f, 0.5f, 0.07f, 0.12f, Color(0xFFE8B33A))
            oval(0.51f, 0.5f, 0.07f, 0.12f, Color(0xFFE8B33A))
            oval(0.465f, 0.42f, 0.07f, 0.12f, Color(0xFFE8B33A))
            rect(0.49f, 0.58f, 0.02f, 0.16f, Color(0xFFC9962A))
        }
        // A storehouse for grain: mud walls, a domed roof and a wide doorway with grain inside
        JourneySprite.Storehouse -> {
            oval(0.14f, 0.08f, 0.72f, 0.56f, Color(0xFFA9824F))
            rect(0.08f, 0.36f, 0.84f, 0.56f, Color(0xFFC8A06A), 0.03f)
            rect(0.04f, 0.32f, 0.92f, 0.08f, Color(0xFFA9824F), 0.03f)
            poly(Color(0xFF5E3D22), 0.34f to 0.92f, 0.34f to 0.6f, 0.5f to 0.48f, 0.66f to 0.6f, 0.66f to 0.92f)
            oval(0.38f, 0.76f, 0.24f, 0.2f, Color(0xFFE8B33A))
            rect(0.16f, 0.52f, 0.1f, 0.12f, Color(0xFF5E3D22), 0.02f)
            rect(0.74f, 0.52f, 0.1f, 0.12f, Color(0xFF5E3D22), 0.02f)
            rect(0.06f, 0.9f, 0.88f, 0.05f, Color(0xFFA9824F), 0.02f)
        }
        // A crescent moon and two small stars on a round patch of night sky
        JourneySprite.Moon -> {
            oval(0f, 0f, 1f, 1f, Color(0xFFFFFFFF))
            oval(0.045f, 0.045f, 0.91f, 0.91f, Color(0xFF27376B))
            oval(0.2f, 0.22f, 0.56f, 0.56f, Color(0xFFFFF3C4))
            oval(0.36f, 0.17f, 0.5f, 0.5f, Color(0xFF27376B))
            poly(Color(0xFFFFF6DC), 0.7f to 0.55f, 0.717f to 0.596f, 0.767f to 0.598f, 0.728f to 0.629f, 0.741f to 0.677f, 0.7f to 0.649f, 0.659f to 0.677f, 0.672f to 0.629f, 0.633f to 0.598f, 0.683f to 0.596f)
            poly(Color(0xFFFFF6DC), 0.6f to 0.25f, 0.612f to 0.283f, 0.648f to 0.285f, 0.62f to 0.306f, 0.629f to 0.34f, 0.6f to 0.321f, 0.571f to 0.34f, 0.58f to 0.306f, 0.552f to 0.285f, 0.588f to 0.283f)
        }
        // Eleven gold stars on a round patch of night sky
        JourneySprite.ElevenStars -> {
            oval(0f, 0f, 1f, 1f, Color(0xFFFFFFFF))
            oval(0.045f, 0.045f, 0.91f, 0.91f, Color(0xFF27376B))
            poly(Color(0xFFF6C445), 0.234f to 0.173f, 0.252f to 0.223f, 0.305f to 0.225f, 0.264f to 0.258f, 0.278f to 0.309f, 0.234f to 0.279f, 0.19f to 0.309f, 0.204f to 0.258f, 0.162f to 0.225f, 0.215f to 0.223f)
            poly(Color(0xFFF6C445), 0.419f to 0.092f, 0.437f to 0.142f, 0.49f to 0.144f, 0.449f to 0.177f, 0.463f to 0.228f, 0.419f to 0.198f, 0.375f to 0.228f, 0.389f to 0.177f, 0.347f to 0.144f, 0.4f to 0.142f)
            poly(Color(0xFFF6C445), 0.618f to 0.155f, 0.637f to 0.205f, 0.69f to 0.207f, 0.648f to 0.24f, 0.662f to 0.291f, 0.618f to 0.261f, 0.574f to 0.291f, 0.588f to 0.24f, 0.547f to 0.207f, 0.6f to 0.205f)
            poly(Color(0xFFF6C445), 0.785f to 0.191f, 0.803f to 0.241f, 0.856f to 0.243f, 0.815f to 0.276f, 0.829f to 0.327f, 0.785f to 0.297f, 0.741f to 0.327f, 0.755f to 0.276f, 0.714f to 0.243f, 0.766f to 0.241f)
            poly(Color(0xFFF6C445), 0.3f to 0.416f, 0.319f to 0.466f, 0.372f to 0.468f, 0.33f to 0.501f, 0.344f to 0.552f, 0.3f to 0.522f, 0.256f to 0.552f, 0.27f to 0.501f, 0.229f to 0.468f, 0.282f to 0.466f)
            poly(Color(0xFFF6C445), 0.507f to 0.337f, 0.532f to 0.403f, 0.603f to 0.406f, 0.547f to 0.45f, 0.566f to 0.518f, 0.507f to 0.479f, 0.449f to 0.518f, 0.467f to 0.45f, 0.412f to 0.406f, 0.483f to 0.403f)
            poly(Color(0xFFF6C445), 0.704f to 0.416f, 0.722f to 0.466f, 0.775f to 0.468f, 0.733f to 0.501f, 0.748f to 0.552f, 0.704f to 0.522f, 0.659f to 0.552f, 0.674f to 0.501f, 0.632f to 0.468f, 0.685f to 0.466f)
            poly(Color(0xFFF6C445), 0.215f to 0.668f, 0.234f to 0.718f, 0.286f to 0.72f, 0.245f to 0.753f, 0.259f to 0.804f, 0.215f to 0.774f, 0.171f to 0.804f, 0.185f to 0.753f, 0.144f to 0.72f, 0.197f to 0.718f)
            poly(Color(0xFFF6C445), 0.411f to 0.659f, 0.43f to 0.709f, 0.483f to 0.711f, 0.441f to 0.744f, 0.455f to 0.795f, 0.411f to 0.765f, 0.367f to 0.795f, 0.381f to 0.744f, 0.34f to 0.711f, 0.393f to 0.709f)
            poly(Color(0xFFF6C445), 0.596f to 0.686f, 0.615f to 0.736f, 0.668f to 0.738f, 0.626f to 0.771f, 0.64f to 0.822f, 0.596f to 0.793f, 0.552f to 0.822f, 0.566f to 0.771f, 0.525f to 0.738f, 0.578f to 0.736f)
            poly(Color(0xFFF6C445), 0.781f to 0.659f, 0.8f to 0.709f, 0.853f to 0.711f, 0.811f to 0.744f, 0.825f to 0.795f, 0.781f to 0.765f, 0.737f to 0.795f, 0.751f to 0.744f, 0.71f to 0.711f, 0.763f to 0.709f)
        }
        // One bright star on a round patch of night sky
        JourneySprite.SkyStar -> {
            oval(0f, 0f, 1f, 1f, Color(0xFFFFFFFF))
            oval(0.045f, 0.045f, 0.91f, 0.91f, Color(0xFF27376B))
            poly(Color(0xFFF6C445), 0.5f to 0.22f, 0.574f to 0.418f, 0.785f to 0.427f, 0.62f to 0.559f, 0.676f to 0.763f, 0.5f to 0.646f, 0.324f to 0.763f, 0.38f to 0.559f, 0.215f to 0.427f, 0.426f to 0.418f)
            poly(Color(0xFFFFF6DC), 0.24f to 0.255f, 0.251f to 0.285f, 0.283f to 0.286f, 0.258f to 0.306f, 0.266f to 0.336f, 0.24f to 0.319f, 0.214f to 0.336f, 0.222f to 0.306f, 0.197f to 0.286f, 0.229f to 0.285f)
            poly(Color(0xFFFFF6DC), 0.78f to 0.655f, 0.791f to 0.685f, 0.823f to 0.686f, 0.798f to 0.706f, 0.806f to 0.736f, 0.78f to 0.719f, 0.754f to 0.736f, 0.762f to 0.706f, 0.737f to 0.686f, 0.769f to 0.685f)
        }
        // The sun with its rays on a round patch of blue sky
        JourneySprite.Sun -> {
            oval(0f, 0f, 1f, 1f, Color(0xFFFFFFFF))
            oval(0.045f, 0.045f, 0.91f, 0.91f, Color(0xFF8CC4F0))
            poly(Color(0xFFF59A23), 0.74f to 0.55f, 0.9f to 0.5f, 0.74f to 0.45f)
            poly(Color(0xFFF59A23), 0.634f to 0.705f, 0.783f to 0.783f, 0.705f to 0.634f)
            poly(Color(0xFFF59A23), 0.45f to 0.74f, 0.5f to 0.9f, 0.55f to 0.74f)
            poly(Color(0xFFF59A23), 0.295f to 0.634f, 0.217f to 0.783f, 0.366f to 0.705f)
            poly(Color(0xFFF59A23), 0.26f to 0.45f, 0.1f to 0.5f, 0.26f to 0.55f)
            poly(Color(0xFFF59A23), 0.366f to 0.295f, 0.217f to 0.217f, 0.295f to 0.366f)
            poly(Color(0xFFF59A23), 0.55f to 0.26f, 0.5f to 0.1f, 0.45f to 0.26f)
            poly(Color(0xFFF59A23), 0.705f to 0.366f, 0.783f to 0.217f, 0.634f to 0.295f)
            oval(0.29f, 0.29f, 0.42f, 0.42f, Color(0xFFF59A23))
            oval(0.32f, 0.32f, 0.36f, 0.36f, Color(0xFFF6C445))
        }
        // Sticker for Ayyub: the healing spring, in a gold ring
        JourneySprite.StickerSpring -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            oval(0.252f, 0.562f, 0.496f, 0.186f, Color(0xFF7FA6EE))
            oval(0.314f, 0.587f, 0.372f, 0.124f, Color(0xFFB7CEF6))
            poly(Color(0xFF7FA6EE), 0.463f to 0.624f, 0.426f to 0.376f, 0.5f to 0.264f, 0.574f to 0.376f, 0.537f to 0.624f)
            poly(Color(0xFFDCE8FA), 0.481f to 0.612f, 0.463f to 0.413f, 0.5f to 0.339f, 0.537f to 0.413f, 0.519f to 0.612f)
            oval(0.314f, 0.413f, 0.05f, 0.062f, Color(0xFF7FA6EE))
            oval(0.636f, 0.376f, 0.05f, 0.062f, Color(0xFF7FA6EE))
            oval(0.364f, 0.314f, 0.037f, 0.05f, Color(0xFFB7CEF6))
        }
        // Sticker for Shu'ayb: the fair scales, in a gold ring
        JourneySprite.StickerScales -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.481f, 0.302f, 0.037f, 0.384f, Color(0xFF8F5F36), 0.012f)
            rect(0.376f, 0.686f, 0.248f, 0.05f, Color(0xFF8F5F36), 0.019f)
            rect(0.264f, 0.314f, 0.471f, 0.031f, Color(0xFFB07A4A), 0.012f)
            oval(0.463f, 0.264f, 0.074f, 0.074f, Color(0xFFE8B33A))
            poly(Color(0xFF6E4526), 0.295f to 0.345f, 0.308f to 0.345f, 0.252f to 0.5f, 0.24f to 0.5f)
            poly(Color(0xFF6E4526), 0.308f to 0.345f, 0.32f to 0.345f, 0.376f to 0.5f, 0.364f to 0.5f)
            oval(0.215f, 0.488f, 0.186f, 0.074f, Color(0xFFE8B33A))
            poly(Color(0xFF6E4526), 0.68f to 0.345f, 0.692f to 0.345f, 0.636f to 0.5f, 0.624f to 0.5f)
            poly(Color(0xFF6E4526), 0.692f to 0.345f, 0.705f to 0.345f, 0.76f to 0.5f, 0.748f to 0.5f)
            oval(0.599f, 0.488f, 0.186f, 0.074f, Color(0xFFE8B33A))
        }
        // Sticker for Musa: the staff, in a gold ring
        JourneySprite.StickerStaff -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            poly(Color(0xFF8F5F36), 0.351f to 0.748f, 0.401f to 0.773f, 0.636f to 0.277f, 0.587f to 0.252f)
            oval(0.562f, 0.215f, 0.099f, 0.099f, Color(0xFF6E4526))
            poly(Color(0xFFB07A4A), 0.438f to 0.574f, 0.481f to 0.599f, 0.5f to 0.562f, 0.457f to 0.537f)
        }
        // Sticker for Harun: two stars together, in a gold ring
        JourneySprite.StickerTwoStars -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            poly(Color(0xFFF6C445), 0.37f to 0.277f, 0.407f to 0.388f, 0.525f to 0.395f, 0.432f to 0.463f, 0.463f to 0.578f, 0.37f to 0.512f, 0.277f to 0.578f, 0.308f to 0.463f, 0.215f to 0.395f, 0.333f to 0.388f)
            poly(Color(0xFFF6C445), 0.63f to 0.401f, 0.667f to 0.512f, 0.785f to 0.519f, 0.692f to 0.587f, 0.723f to 0.702f, 0.63f to 0.636f, 0.537f to 0.702f, 0.568f to 0.587f, 0.475f to 0.519f, 0.593f to 0.512f)
        }
        // Sticker for Dhul-Kifl: the hourglass, in a gold ring
        JourneySprite.StickerHourglass -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.339f, 0.252f, 0.322f, 0.05f, Color(0xFF8F5F36), 0.019f)
            rect(0.339f, 0.698f, 0.322f, 0.05f, Color(0xFF8F5F36), 0.019f)
            poly(Color(0xFFDCE8FA), 0.376f to 0.302f, 0.624f to 0.302f, 0.525f to 0.5f, 0.624f to 0.698f, 0.376f to 0.698f, 0.475f to 0.5f)
            poly(Color(0xFFE8B33A), 0.426f to 0.376f, 0.574f to 0.376f, 0.512f to 0.488f, 0.488f to 0.488f)
            poly(Color(0xFFE8B33A), 0.401f to 0.698f, 0.599f to 0.698f, 0.5f to 0.574f)
            rect(0.494f, 0.488f, 0.012f, 0.099f, Color(0xFFE8B33A))
        }
        // Sticker for Dawud: the iron armour, in a gold ring
        JourneySprite.StickerArmour -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            poly(Color(0xFF8D939B), 0.376f to 0.289f, 0.45f to 0.289f, 0.5f to 0.339f, 0.55f to 0.289f, 0.624f to 0.289f, 0.76f to 0.413f, 0.686f to 0.5f, 0.636f to 0.463f, 0.636f to 0.736f, 0.364f to 0.736f, 0.364f to 0.463f, 0.314f to 0.5f, 0.24f to 0.413f)
            oval(0.395f, 0.413f, 0.05f, 0.037f, Color(0xFFB4BCC6))
            oval(0.475f, 0.413f, 0.05f, 0.037f, Color(0xFFB4BCC6))
            oval(0.556f, 0.413f, 0.05f, 0.037f, Color(0xFFB4BCC6))
            oval(0.395f, 0.488f, 0.05f, 0.037f, Color(0xFFB4BCC6))
            oval(0.475f, 0.488f, 0.05f, 0.037f, Color(0xFFB4BCC6))
            oval(0.556f, 0.488f, 0.05f, 0.037f, Color(0xFFB4BCC6))
            oval(0.395f, 0.562f, 0.05f, 0.037f, Color(0xFFB4BCC6))
            oval(0.475f, 0.562f, 0.05f, 0.037f, Color(0xFFB4BCC6))
            oval(0.556f, 0.562f, 0.05f, 0.037f, Color(0xFFB4BCC6))
            oval(0.395f, 0.636f, 0.05f, 0.037f, Color(0xFFB4BCC6))
            oval(0.475f, 0.636f, 0.05f, 0.037f, Color(0xFFB4BCC6))
            oval(0.556f, 0.636f, 0.05f, 0.037f, Color(0xFFB4BCC6))
        }
        // Sticker for Sulayman: the crown, in a gold ring
        JourneySprite.StickerCrown -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            poly(Color(0xFFE8B33A), 0.264f to 0.649f, 0.264f to 0.376f, 0.376f to 0.5f, 0.5f to 0.314f, 0.624f to 0.5f, 0.736f to 0.376f, 0.736f to 0.649f)
            rect(0.264f, 0.624f, 0.471f, 0.074f, Color(0xFFC9962B), 0.019f)
            oval(0.233f, 0.326f, 0.062f, 0.062f, Color(0xFFE8B33A))
            oval(0.469f, 0.264f, 0.062f, 0.062f, Color(0xFFE8B33A))
            oval(0.705f, 0.326f, 0.062f, 0.062f, Color(0xFFE8B33A))
            oval(0.463f, 0.636f, 0.074f, 0.05f, Color(0xFFD9534F))
            oval(0.326f, 0.643f, 0.05f, 0.037f, Color(0xFF4A7FE0))
            oval(0.624f, 0.643f, 0.05f, 0.037f, Color(0xFF4A7FE0))
        }
        // A clay cup with a handle, water in it
        JourneySprite.ClayCup -> {
            poly(Color(0xFFA9824F), 0.72f to 0.4f, 0.88f to 0.4f, 0.88f to 0.68f, 0.7f to 0.68f, 0.7f to 0.61f, 0.81f to 0.61f, 0.81f to 0.47f, 0.72f to 0.47f)
            poly(Color(0xFFC8A06A), 0.26f to 0.3f, 0.74f to 0.3f, 0.66f to 0.88f, 0.34f to 0.88f)
            rect(0.3f, 0.48f, 0.4f, 0.05f, Color(0xFFA9824F))
            oval(0.26f, 0.22f, 0.48f, 0.16f, Color(0xFFA9824F))
            oval(0.3f, 0.25f, 0.4f, 0.1f, Color(0xFF7FA6EE))
            oval(0.38f, 0.27f, 0.14f, 0.04f, Color(0xFFB7CEF6))
        }
        // A solid iron weight with a ring on top
        JourneySprite.ScaleWeight -> {
            poly(Color(0xFF6B7280), 0.26f to 0.9f, 0.74f to 0.9f, 0.64f to 0.42f, 0.36f to 0.42f)
            poly(Color(0xFF8D939B), 0.32f to 0.86f, 0.5f to 0.86f, 0.48f to 0.46f, 0.4f to 0.46f)
            rect(0.42f, 0.28f, 0.16f, 0.16f, Color(0xFF6B7280), 0.04f)
            oval(0.38f, 0.12f, 0.24f, 0.2f, Color(0xFF6B7280))
            oval(0.44f, 0.17f, 0.12f, 0.1f, Color(0xFFA7ADB5))
        }
        // A trick weight: pale, with a hole showing it is hollow
        JourneySprite.ScaleWeightHollow -> {
            poly(Color(0xFFB4BCC6), 0.26f to 0.9f, 0.74f to 0.9f, 0.64f to 0.42f, 0.36f to 0.42f)
            poly(Color(0xFFD5D9E0), 0.32f to 0.86f, 0.5f to 0.86f, 0.48f to 0.46f, 0.4f to 0.46f)
            rect(0.42f, 0.28f, 0.16f, 0.16f, Color(0xFFB4BCC6), 0.04f)
            oval(0.38f, 0.12f, 0.24f, 0.2f, Color(0xFFB4BCC6))
            oval(0.44f, 0.17f, 0.12f, 0.1f, Color(0xFFE9EEF5))
            oval(0.4f, 0.58f, 0.2f, 0.22f, Color(0xFF4A4F5A))
            poly(Color(0xFF4A4F5A), 0.5f to 0.58f, 0.56f to 0.46f, 0.59f to 0.47f, 0.54f to 0.6f)
        }
        // A balance: a post, a beam and two gold pans
        JourneySprite.BalanceScale -> {
            rect(0.47f, 0.18f, 0.06f, 0.62f, Color(0xFF8F5F36), 0.02f)
            rect(0.3f, 0.8f, 0.4f, 0.08f, Color(0xFF8F5F36), 0.03f)
            rect(0.12f, 0.2f, 0.76f, 0.05f, Color(0xFFB07A4A), 0.02f)
            oval(0.44f, 0.12f, 0.12f, 0.12f, Color(0xFFE8B33A))
            poly(Color(0xFF6E4526), 0.17f to 0.25f, 0.19f to 0.25f, 0.1f to 0.5f, 0.08f to 0.5f)
            poly(Color(0xFF6E4526), 0.19f to 0.25f, 0.21f to 0.25f, 0.3f to 0.5f, 0.28f to 0.5f)
            oval(0.04f, 0.48f, 0.3f, 0.12f, Color(0xFFE8B33A))
            poly(Color(0xFF6E4526), 0.79f to 0.25f, 0.81f to 0.25f, 0.72f to 0.5f, 0.7f to 0.5f)
            poly(Color(0xFF6E4526), 0.81f to 0.25f, 0.83f to 0.25f, 0.92f to 0.5f, 0.9f to 0.5f)
            oval(0.66f, 0.48f, 0.3f, 0.12f, Color(0xFFE8B33A))
        }
        // A woven basket with a cloth over it, floating
        JourneySprite.BasketMarker -> {
            oval(0.1f, 0.5f, 0.8f, 0.4f, Color(0xFFB07A4A))
            rect(0.1f, 0.46f, 0.8f, 0.24f, Color(0xFFB07A4A))
            oval(0.1f, 0.34f, 0.8f, 0.26f, Color(0xFF8F5F36))
            oval(0.16f, 0.36f, 0.68f, 0.2f, Color(0xFFF4F6FA))
            oval(0.24f, 0.38f, 0.4f, 0.12f, Color(0xFFDCE8FA))
            rect(0.14f, 0.62f, 0.72f, 0.02f, Color(0xFF96603A))
            rect(0.14f, 0.72f, 0.72f, 0.02f, Color(0xFF96603A))
            rect(0.14f, 0.8f, 0.72f, 0.02f, Color(0xFF96603A))
        }
        // One iron ring of chain armour
        JourneySprite.IronRing -> {
            oval(0.12f, 0.12f, 0.76f, 0.76f, Color(0xFF6B7280))
            oval(0.16f, 0.16f, 0.68f, 0.68f, Color(0xFFA7ADB5))
            oval(0.28f, 0.28f, 0.44f, 0.44f, Color(0xFF6B7280))
            oval(0.31f, 0.31f, 0.38f, 0.38f, Color(0xFFF4F6FA))
        }
        // The armour before its rings: a pale outline of a mail shirt
        JourneySprite.ArmourFrame -> {
            poly(Color(0xFFC6CBD2), 0.3f to 0.16f, 0.42f to 0.16f, 0.5f to 0.24f, 0.58f to 0.16f, 0.7f to 0.16f, 0.92f to 0.36f, 0.8f to 0.5f, 0.72f to 0.44f, 0.72f to 0.88f, 0.28f to 0.88f, 0.28f to 0.44f, 0.2f to 0.5f, 0.08f to 0.36f)
            poly(Color(0xFFE9EEF5), 0.33f to 0.22f, 0.42f to 0.22f, 0.5f to 0.3f, 0.58f to 0.22f, 0.67f to 0.22f, 0.84f to 0.37f, 0.79f to 0.43f, 0.67f to 0.36f, 0.67f to 0.83f, 0.33f to 0.83f, 0.33f to 0.36f, 0.21f to 0.43f, 0.16f to 0.37f)
        }
        // An ant, seen from the side
        JourneySprite.Ant -> {
            poly(Color(0xFF3A2A22), 0.4f to 0.6f, 0.43f to 0.6f, 0.36f to 0.84f, 0.33f to 0.84f)
            poly(Color(0xFF3A2A22), 0.47f to 0.6f, 0.5f to 0.6f, 0.5f to 0.86f, 0.47f to 0.86f)
            poly(Color(0xFF3A2A22), 0.56f to 0.6f, 0.59f to 0.6f, 0.68f to 0.84f, 0.65f to 0.84f)
            poly(Color(0xFF3A2A22), 0.16f to 0.44f, 0.19f to 0.43f, 0.12f to 0.22f, 0.09f to 0.24f)
            poly(Color(0xFF3A2A22), 0.24f to 0.42f, 0.27f to 0.43f, 0.3f to 0.22f, 0.27f to 0.21f)
            oval(0.08f, 0.4f, 0.26f, 0.24f, Color(0xFF3A2A22))
            oval(0.32f, 0.44f, 0.22f, 0.18f, Color(0xFF3A2A22))
            oval(0.52f, 0.34f, 0.38f, 0.32f, Color(0xFF3A2A22))
            oval(0.13f, 0.46f, 0.06f, 0.06f, Color(0xFFFFFFFF))
        }
        // An ant hill with its dark doorway
        JourneySprite.AntNest -> {
            poly(Color(0xFFB58A45), 0.06f to 0.9f, 0.3f to 0.42f, 0.5f to 0.28f, 0.7f to 0.42f, 0.94f to 0.9f)
            poly(Color(0xFFD09A55), 0.5f to 0.28f, 0.7f to 0.42f, 0.94f to 0.9f, 0.6f to 0.9f)
            oval(0.4f, 0.5f, 0.2f, 0.16f, Color(0xFF3A2A22))
            oval(0.2f, 0.8f, 0.05f, 0.04f, Color(0xFF8F5F36))
            oval(0.74f, 0.76f, 0.05f, 0.04f, Color(0xFF8F5F36))
            oval(0.3f, 0.68f, 0.04f, 0.03f, Color(0xFF8F5F36))
        }
        // A palace: two towers with red roofs, a wide wall and a tall door
        JourneySprite.Palace -> {
            rect(0.1f, 0.4f, 0.8f, 0.5f, Color(0xFFD8B98A), 0.02f)
            rect(0.5f, 0.4f, 0.4f, 0.5f, Color(0xFFBFA070), 0.02f)
            rect(0.06f, 0.22f, 0.2f, 0.68f, Color(0xFFD8B98A), 0.02f)
            rect(0.74f, 0.22f, 0.2f, 0.68f, Color(0xFFBFA070), 0.02f)
            poly(Color(0xFFB5533C), 0.04f to 0.22f, 0.16f to 0.06f, 0.28f to 0.22f)
            poly(Color(0xFFB5533C), 0.72f to 0.22f, 0.84f to 0.06f, 0.96f to 0.22f)
            rect(0.3f, 0.3f, 0.4f, 0.12f, Color(0xFFBFA070), 0.02f)
            rect(0.42f, 0.58f, 0.16f, 0.32f, Color(0xFF6E4526), 0.08f)
            rect(0.3f, 0.5f, 0.06f, 0.1f, Color(0xFF6E4526), 0.03f)
            rect(0.64f, 0.5f, 0.06f, 0.1f, Color(0xFF6E4526), 0.03f)
        }
        // A wooden staff
        JourneySprite.Staff -> {
            poly(Color(0xFF8F5F36), 0.26f to 0.9f, 0.34f to 0.94f, 0.72f to 0.14f, 0.64f to 0.1f)
            oval(0.6f, 0.04f, 0.16f, 0.16f, Color(0xFF6E4526))
            poly(Color(0xFFB07A4A), 0.4f to 0.62f, 0.47f to 0.66f, 0.5f to 0.6f, 0.43f to 0.56f)
        }
        // Water welling up from the ground into a pool
        JourneySprite.Spring -> {
            oval(0.1f, 0.6f, 0.8f, 0.3f, Color(0xFF7FA6EE))
            oval(0.2f, 0.64f, 0.6f, 0.2f, Color(0xFFB7CEF6))
            poly(Color(0xFF7FA6EE), 0.44f to 0.7f, 0.38f to 0.3f, 0.5f to 0.12f, 0.62f to 0.3f, 0.56f to 0.7f)
            poly(Color(0xFFDCE8FA), 0.47f to 0.68f, 0.44f to 0.36f, 0.5f to 0.24f, 0.56f to 0.36f, 0.53f to 0.68f)
            oval(0.2f, 0.36f, 0.08f, 0.1f, Color(0xFF7FA6EE))
            oval(0.72f, 0.3f, 0.08f, 0.1f, Color(0xFF7FA6EE))
            oval(0.28f, 0.2f, 0.06f, 0.08f, Color(0xFFB7CEF6))
        }
        // Sticker for Ilyas: a lit lamp, in a gold ring
        JourneySprite.StickerLamp -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            oval(0.215f, 0.5f, 0.124f, 0.124f, Color(0xFF8F5F36))
            oval(0.246f, 0.531f, 0.062f, 0.062f, Color(0xFFFFFFFF))
            poly(Color(0xFFB07A4A), 0.277f to 0.537f, 0.624f to 0.537f, 0.574f to 0.686f, 0.351f to 0.686f)
            poly(Color(0xFFB07A4A), 0.574f to 0.55f, 0.748f to 0.475f, 0.773f to 0.525f, 0.612f to 0.636f)
            rect(0.376f, 0.686f, 0.174f, 0.037f, Color(0xFF8F5F36), 0.012f)
            oval(0.698f, 0.302f, 0.099f, 0.186f, Color(0xFFF6C445))
            oval(0.729f, 0.364f, 0.043f, 0.093f, Color(0xFFFFFFFF))
        }
        // Sticker for Al-Yasa': a bright star, in a gold ring
        JourneySprite.StickerBrightStar -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            poly(Color(0xFFF6C445), 0.5f to 0.252f, 0.56f to 0.431f, 0.748f to 0.44f, 0.599f to 0.55f, 0.649f to 0.733f, 0.5f to 0.629f, 0.351f to 0.733f, 0.401f to 0.55f, 0.252f to 0.44f, 0.44f to 0.431f)
            oval(0.457f, 0.469f, 0.087f, 0.087f, Color(0xFFFFF6DC))
        }
        // Sticker for Yunus: the whale, in a gold ring
        JourneySprite.StickerWhale -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            poly(Color(0xFF2F4F9E), 0.624f to 0.512f, 0.711f to 0.364f, 0.748f to 0.401f, 0.791f to 0.364f, 0.798f to 0.475f, 0.711f to 0.587f)
            oval(0.215f, 0.401f, 0.484f, 0.273f, Color(0xFF2F4F9E))
            oval(0.264f, 0.55f, 0.347f, 0.112f, Color(0xFFDCE8FB))
            oval(0.302f, 0.488f, 0.031f, 0.031f, Color(0xFFFFFFFF))
            poly(Color(0xFFB7CEF6), 0.413f to 0.401f, 0.364f to 0.264f, 0.395f to 0.252f, 0.438f to 0.376f)
            poly(Color(0xFFB7CEF6), 0.438f to 0.388f, 0.488f to 0.252f, 0.519f to 0.264f, 0.463f to 0.401f)
        }
        // Sticker for Zakariyya: the mihrab, in a gold ring
        JourneySprite.StickerMihrab -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            oval(0.302f, 0.24f, 0.397f, 0.322f, Color(0xFFD8B98A))
            rect(0.302f, 0.388f, 0.397f, 0.36f, Color(0xFFD8B98A), 0.012f)
            oval(0.376f, 0.326f, 0.248f, 0.26f, Color(0xFF5E7FB5))
            rect(0.376f, 0.45f, 0.248f, 0.298f, Color(0xFF5E7FB5))
            rect(0.264f, 0.736f, 0.471f, 0.037f, Color(0xFFBFA070), 0.012f)
            rect(0.497f, 0.339f, 0.007f, 0.124f, Color(0xFF8F5F36))
            oval(0.463f, 0.45f, 0.074f, 0.112f, Color(0xFFF6C445))
            oval(0.481f, 0.475f, 0.037f, 0.056f, Color(0xFFFFFFFF))
        }
        // Sticker for Yahya: the scroll, in a gold ring
        JourneySprite.StickerScroll -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.314f, 0.314f, 0.372f, 0.372f, Color(0xFFF4E7C6), 0.012f)
            rect(0.277f, 0.277f, 0.446f, 0.062f, Color(0xFFC9A56A), 0.031f)
            rect(0.277f, 0.661f, 0.446f, 0.062f, Color(0xFFC9A56A), 0.031f)
            rect(0.376f, 0.401f, 0.248f, 0.019f, Color(0xFFB07A4A), 0.006f)
            rect(0.376f, 0.463f, 0.248f, 0.019f, Color(0xFFB07A4A), 0.006f)
            rect(0.376f, 0.525f, 0.248f, 0.019f, Color(0xFFB07A4A), 0.006f)
            rect(0.376f, 0.587f, 0.248f, 0.019f, Color(0xFFB07A4A), 0.006f)
        }
        // Sticker for 'Isa: the cradle, in a gold ring. The cradle is empty: a blanket only
        JourneySprite.StickerCradle -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            poly(Color(0xFF8F5F36), 0.24f to 0.711f, 0.289f to 0.674f, 0.711f to 0.674f, 0.76f to 0.711f, 0.723f to 0.748f, 0.5f to 0.711f, 0.277f to 0.748f)
            poly(Color(0xFFB07A4A), 0.289f to 0.5f, 0.289f to 0.302f, 0.463f to 0.475f)
            rect(0.289f, 0.463f, 0.422f, 0.223f, Color(0xFFB07A4A), 0.037f)
            rect(0.289f, 0.463f, 0.422f, 0.062f, Color(0xFFC28A55), 0.025f)
            oval(0.351f, 0.413f, 0.322f, 0.124f, Color(0xFFF4F6FA))
            oval(0.388f, 0.426f, 0.248f, 0.074f, Color(0xFFDCE8FA))
        }
        // Sticker for Muhammad (peace be upon him): the open Quran, in a gold ring
        JourneySprite.StickerQuran -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            oval(0.24f, 0.202f, 0.521f, 0.409f, Color(0xFFFFF3C4))
            poly(Color(0xFF8F5F36), 0.326f to 0.55f, 0.382f to 0.55f, 0.655f to 0.767f, 0.599f to 0.767f)
            poly(Color(0xFFB07A4A), 0.674f to 0.55f, 0.618f to 0.55f, 0.345f to 0.767f, 0.401f to 0.767f)
            poly(Color(0xFF2E8B57), 0.252f to 0.339f, 0.5f to 0.401f, 0.748f to 0.339f, 0.748f to 0.562f, 0.5f to 0.618f, 0.252f to 0.562f)
            poly(Color(0xFFFFF6DD), 0.283f to 0.333f, 0.5f to 0.388f, 0.5f to 0.581f, 0.283f to 0.525f)
            poly(Color(0xFFFFF6DD), 0.717f to 0.333f, 0.5f to 0.388f, 0.5f to 0.581f, 0.717f to 0.525f)
            rect(0.326f, 0.419f, 0.124f, 0.015f, Color(0xFFD5D9E0))
            rect(0.326f, 0.463f, 0.124f, 0.015f, Color(0xFFD5D9E0))
            rect(0.55f, 0.419f, 0.124f, 0.015f, Color(0xFFD5D9E0))
            rect(0.55f, 0.463f, 0.124f, 0.015f, Color(0xFFD5D9E0))
            rect(0.491f, 0.388f, 0.019f, 0.248f, Color(0xFFE8B33A))
        }
        // A gold star to place in the sky
        JourneySprite.StarPiece -> {
            poly(Color(0xFFF6C445), 0.5f to 0.05f, 0.608f to 0.374f, 0.95f to 0.392f, 0.68f to 0.59f, 0.77f to 0.923f, 0.5f to 0.734f, 0.23f to 0.923f, 0.32f to 0.59f, 0.05f to 0.392f, 0.392f to 0.374f)
            oval(0.4f, 0.3f, 0.1f, 0.08f, Color(0xFFFFF6DC))
        }
        // A whale with its spout, facing right, the way it swims
        JourneySprite.Whale -> {
            poly(Color(0xFF2F4F9E), 0.3f to 0.52f, 0.16f to 0.28f, 0.1f to 0.34f, 0.03f to 0.28f, 0.02f to 0.46f, 0.16f to 0.64f)
            oval(0.18f, 0.34f, 0.78f, 0.44f, Color(0xFF2F4F9E))
            oval(0.32f, 0.58f, 0.56f, 0.18f, Color(0xFFDCE8FB))
            oval(0.77f, 0.48f, 0.05f, 0.05f, Color(0xFFFFFFFF))
            poly(Color(0xFFB7CEF6), 0.64f to 0.34f, 0.72f to 0.12f, 0.67f to 0.1f, 0.6f to 0.3f)
            poly(Color(0xFFB7CEF6), 0.6f to 0.32f, 0.52f to 0.1f, 0.47f to 0.12f, 0.56f to 0.34f)
        }
        // A wooden cradle with a blanket. Nobody is drawn in it
        JourneySprite.Cradle -> {
            poly(Color(0xFF8F5F36), 0.08f to 0.84f, 0.16f to 0.78f, 0.84f to 0.78f, 0.92f to 0.84f, 0.86f to 0.9f, 0.5f to 0.84f, 0.14f to 0.9f)
            poly(Color(0xFFB07A4A), 0.16f to 0.5f, 0.16f to 0.18f, 0.44f to 0.46f)
            rect(0.16f, 0.44f, 0.68f, 0.36f, Color(0xFFB07A4A), 0.06f)
            rect(0.16f, 0.44f, 0.68f, 0.1f, Color(0xFFC28A55), 0.04f)
            oval(0.26f, 0.36f, 0.52f, 0.2f, Color(0xFFF4F6FA))
            oval(0.32f, 0.38f, 0.4f, 0.12f, Color(0xFFDCE8FA))
        }
        // A small bird made of clay
        JourneySprite.ClayBird -> {
            poly(Color(0xFFB07A4A), 0.26f to 0.52f, 0.06f to 0.36f, 0.1f to 0.56f)
            oval(0.2f, 0.4f, 0.5f, 0.34f, Color(0xFFC28A55))
            oval(0.56f, 0.26f, 0.26f, 0.24f, Color(0xFFC28A55))
            poly(Color(0xFF8F5F36), 0.8f to 0.34f, 0.95f to 0.4f, 0.8f to 0.44f)
            poly(Color(0xFFA9824F), 0.3f to 0.5f, 0.5f to 0.44f, 0.58f to 0.62f, 0.34f to 0.68f)
            oval(0.68f, 0.33f, 0.045f, 0.045f, Color(0xFF3A2A22))
            rect(0.4f, 0.72f, 0.03f, 0.14f, Color(0xFF8F5F36))
            rect(0.5f, 0.72f, 0.03f, 0.14f, Color(0xFF8F5F36))
        }
        // The people who cross the sea: three small walkers in robes and head cloths, with no faces. None of them is a prophet
        JourneySprite.PeopleMarker -> {
            poly(Color(0xFF6F9A82), 0.14f to 0.84f, 0.188f to 0.48f, 0.332f to 0.48f, 0.38f to 0.84f)
            poly(Color(0xFF8FB8A0), 0.159f to 0.84f, 0.198f to 0.48f, 0.289f to 0.48f, 0.308f to 0.84f)
            oval(0.188f, 0.348f, 0.144f, 0.144f, Color(0xFFE8C9A0))
            poly(Color(0xFF6F9A82), 0.178f to 0.42f, 0.26f to 0.324f, 0.342f to 0.42f, 0.332f to 0.456f, 0.188f to 0.456f)
            poly(Color(0xFFA9824F), 0.62f to 0.84f, 0.668f to 0.48f, 0.812f to 0.48f, 0.86f to 0.84f)
            poly(Color(0xFFC9A56A), 0.639f to 0.84f, 0.678f to 0.48f, 0.769f to 0.48f, 0.788f to 0.84f)
            oval(0.668f, 0.348f, 0.144f, 0.144f, Color(0xFFE8C9A0))
            poly(Color(0xFFA9824F), 0.658f to 0.42f, 0.74f to 0.324f, 0.822f to 0.42f, 0.812f to 0.456f, 0.668f to 0.456f)
            poly(Color(0xFF4A7FE0), 0.35f to 0.9f, 0.41f to 0.45f, 0.59f to 0.45f, 0.65f to 0.9f)
            poly(Color(0xFF7FA6EE), 0.374f to 0.9f, 0.422f to 0.45f, 0.536f to 0.45f, 0.56f to 0.9f)
            oval(0.41f, 0.285f, 0.18f, 0.18f, Color(0xFFE8C9A0))
            poly(Color(0xFF4A7FE0), 0.398f to 0.375f, 0.5f to 0.255f, 0.602f to 0.375f, 0.59f to 0.42f, 0.41f to 0.42f)
        }
        // A woolly sheep facing right: dark legs and face, white tufts over a shaded underside, a tail and an eye
        JourneySprite.Sheep -> {
            rect(0.36f, 0.62f, 0.07f, 0.26f, Color(0xFF2A2D37), 0.03f)
            rect(0.6f, 0.62f, 0.07f, 0.26f, Color(0xFF2A2D37), 0.03f)
            rect(0.26f, 0.64f, 0.075f, 0.28f, Color(0xFF3B3F4C), 0.03f)
            rect(0.52f, 0.64f, 0.075f, 0.28f, Color(0xFF3B3F4C), 0.03f)
            oval(0.06f, 0.4f, 0.14f, 0.13f, Color(0xFFFFFFFF))
            oval(0.14f, 0.36f, 0.62f, 0.4f, Color(0xFFE3E6EC))
            oval(0.12f, 0.3f, 0.26f, 0.28f, Color(0xFFFFFFFF))
            oval(0.26f, 0.2f, 0.28f, 0.28f, Color(0xFFFFFFFF))
            oval(0.44f, 0.2f, 0.28f, 0.28f, Color(0xFFFFFFFF))
            oval(0.56f, 0.3f, 0.24f, 0.26f, Color(0xFFFFFFFF))
            oval(0.18f, 0.3f, 0.56f, 0.34f, Color(0xFFFFFFFF))
            oval(0.2f, 0.5f, 0.2f, 0.18f, Color(0xFFE3E6EC))
            oval(0.4f, 0.52f, 0.2f, 0.18f, Color(0xFFE3E6EC))
            oval(0.7f, 0.3f, 0.2f, 0.27f, Color(0xFF3B3F4C))
            oval(0.64f, 0.34f, 0.11f, 0.07f, Color(0xFF3B3F4C))
            oval(0.68f, 0.22f, 0.19f, 0.14f, Color(0xFFFFFFFF))
            oval(0.815f, 0.39f, 0.035f, 0.035f, Color(0xFFFFFFFF))
        }
        // A low desert tent with a dark doorway
        JourneySprite.BedouinTent -> {
            poly(Color(0xFFC9A56A), 0.06f to 0.86f, 0.3f to 0.3f, 0.7f to 0.3f, 0.94f to 0.86f)
            rect(0.28f, 0.26f, 0.44f, 0.08f, Color(0xFFD9534F), 0.03f)
            poly(Color(0xFF8F5F36), 0.42f to 0.86f, 0.5f to 0.5f, 0.58f to 0.86f)
        }
        // A bundle of cloth tied with a white band
        JourneySprite.ClothBundle -> {
            rect(0.14f, 0.3f, 0.72f, 0.5f, Color(0xFF9B7BD6), 0.14f)
            rect(0.14f, 0.5f, 0.72f, 0.06f, Color(0xFFFFFFFF))
            rect(0.46f, 0.3f, 0.08f, 0.5f, Color(0xFFFFFFFF))
        }
        // An open sack heaped with spice
        JourneySprite.SpiceSack -> {
            oval(0.3f, 0.16f, 0.4f, 0.2f, Color(0xFFF28C38))
            oval(0.18f, 0.3f, 0.64f, 0.6f, Color(0xFFD9B77E))
            rect(0.3f, 0.26f, 0.4f, 0.08f, Color(0xFFC9A56A), 0.03f)
        }
        // A woven basket of dates
        JourneySprite.DateBasket -> {
            oval(0.24f, 0.28f, 0.2f, 0.26f, Color(0xFF7A4526))
            oval(0.4f, 0.22f, 0.2f, 0.26f, Color(0xFF7A4526))
            oval(0.56f, 0.28f, 0.2f, 0.26f, Color(0xFF7A4526))
            poly(Color(0xFFB07A4A), 0.12f to 0.46f, 0.88f to 0.46f, 0.76f to 0.88f, 0.24f to 0.88f)
            rect(0.1f, 0.42f, 0.8f, 0.08f, Color(0xFF8F5F36), 0.04f)
        }
        // A one-humped camel facing right, with a red saddle blanket, gold band and tassels
        JourneySprite.CamelCaravan -> {
            poly(Color(0xFFC9A56A), 0.17f to 0.46f, 0.11f to 0.64f, 0.135f to 0.65f, 0.2f to 0.49f)
            rect(0.31f, 0.56f, 0.055f, 0.34f, Color(0xFFB8935A), 0.02f)
            rect(0.63f, 0.56f, 0.055f, 0.34f, Color(0xFFB8935A), 0.02f)
            poly(Color(0xFFD9B77E), 0.64f to 0.52f, 0.7f to 0.4f, 0.79f to 0.17f, 0.89f to 0.2f, 0.83f to 0.46f, 0.75f to 0.62f)
            oval(0.15f, 0.4f, 0.62f, 0.27f, Color(0xFFD9B77E))
            oval(0.29f, 0.2f, 0.3f, 0.36f, Color(0xFFD9B77E))
            rect(0.23f, 0.58f, 0.06f, 0.34f, Color(0xFFD9B77E), 0.02f)
            rect(0.55f, 0.58f, 0.06f, 0.34f, Color(0xFFD9B77E), 0.02f)
            rect(0.215f, 0.88f, 0.09f, 0.05f, Color(0xFFB8935A), 0.02f)
            rect(0.535f, 0.88f, 0.09f, 0.05f, Color(0xFFB8935A), 0.02f)
            oval(0.76f, 0.08f, 0.18f, 0.14f, Color(0xFFD9B77E))
            oval(0.86f, 0.12f, 0.12f, 0.09f, Color(0xFFD9B77E))
            oval(0.775f, 0.05f, 0.045f, 0.075f, Color(0xFFC9A56A))
            oval(0.86f, 0.125f, 0.028f, 0.028f, Color(0xFF2B3A67))
            poly(Color(0xFFD9534F), 0.3f to 0.33f, 0.58f to 0.33f, 0.6f to 0.52f, 0.28f to 0.52f)
            rect(0.285f, 0.4f, 0.31f, 0.035f, Color(0xFFF6C445))
            oval(0.3f, 0.51f, 0.04f, 0.05f, Color(0xFFF6C445))
            oval(0.42f, 0.51f, 0.04f, 0.05f, Color(0xFFF6C445))
            oval(0.54f, 0.51f, 0.04f, 0.05f, Color(0xFFF6C445))
        }
        // A banner on a pole
        JourneySprite.TribeBanner -> {
            rect(0.2f, 0.1f, 0.07f, 0.82f, Color(0xFFB07A4A), 0.03f)
            poly(Color(0xFF3FA45B), 0.27f to 0.14f, 0.86f to 0.26f, 0.27f to 0.5f)
        }
        // A small wooden boat with one sail
        JourneySprite.SmallBoat -> {
            poly(Color(0xFFB07A4A), 0.08f to 0.56f, 0.92f to 0.56f, 0.76f to 0.84f, 0.24f to 0.84f)
            rect(0.06f, 0.52f, 0.88f, 0.08f, Color(0xFF8F5F36), 0.04f)
            rect(0.47f, 0.1f, 0.05f, 0.44f, Color(0xFF8F5F36))
            poly(Color(0xFFFFFFFF), 0.54f to 0.12f, 0.84f to 0.48f, 0.54f to 0.48f)
        }
        // The river boat: the small boat with a second sail
        JourneySprite.RiverBoat -> {
            poly(Color(0xFFB07A4A), 0.08f to 0.56f, 0.92f to 0.56f, 0.76f to 0.84f, 0.24f to 0.84f)
            rect(0.06f, 0.52f, 0.88f, 0.08f, Color(0xFF8F5F36), 0.04f)
            rect(0.47f, 0.1f, 0.05f, 0.44f, Color(0xFF8F5F36))
            poly(Color(0xFFFFFFFF), 0.54f to 0.12f, 0.84f to 0.48f, 0.54f to 0.48f)
            poly(Color(0xFFD5D9E0), 0.45f to 0.2f, 0.45f to 0.48f, 0.2f to 0.48f)
        }
        // A wooden dock: planks on two posts
        JourneySprite.RiverDock -> {
            rect(0.16f, 0.3f, 0.1f, 0.6f, Color(0xFF8F5F36), 0.03f)
            rect(0.74f, 0.3f, 0.1f, 0.6f, Color(0xFF8F5F36), 0.03f)
            rect(0.08f, 0.3f, 0.84f, 0.16f, Color(0xFFB07A4A), 0.04f)
        }
        // A mud brick, lighter on top
        JourneySprite.MudBrick -> {
            rect(0.1f, 0.3f, 0.8f, 0.42f, Color(0xFFC9A56A), 0.08f)
            rect(0.1f, 0.3f, 0.8f, 0.14f, Color(0xFFD9B77E), 0.08f)
        }
        // A palm trunk with three rings
        JourneySprite.PalmTrunk -> {
            rect(0.4f, 0.06f, 0.2f, 0.88f, Color(0xFFB07A4A), 0.06f)
            rect(0.4f, 0.26f, 0.2f, 0.04f, Color(0xFF8F5F36))
            rect(0.4f, 0.48f, 0.2f, 0.04f, Color(0xFF8F5F36))
            rect(0.4f, 0.7f, 0.2f, 0.04f, Color(0xFF8F5F36))
        }
        // Fajr: the sun just rising in a dawn sky
        JourneySprite.PrayerFajr -> {
            rect(0.08f, 0.08f, 0.84f, 0.84f, Color(0xFF7F8FD9), 0.2f)
            oval(0.38f, 0.5f, 0.24f, 0.24f, Color(0xFFF6C445))
            rect(0.08f, 0.66f, 0.84f, 0.26f, Color(0xFFC9A56A), 0.12f)
        }
        // Dhuhr: the sun high in a bright sky
        JourneySprite.PrayerDhuhr -> {
            rect(0.08f, 0.08f, 0.84f, 0.84f, Color(0xFF9CCBF0), 0.2f)
            rect(0.08f, 0.66f, 0.84f, 0.26f, Color(0xFFC9A56A), 0.12f)
            oval(0.36f, 0.16f, 0.28f, 0.28f, Color(0xFFF6C445))
        }
        // Asr: the sun partway down the afternoon sky
        JourneySprite.PrayerAsr -> {
            rect(0.08f, 0.08f, 0.84f, 0.84f, Color(0xFFB9D7F2), 0.2f)
            rect(0.08f, 0.66f, 0.84f, 0.26f, Color(0xFFC9A56A), 0.12f)
            oval(0.58f, 0.32f, 0.26f, 0.26f, Color(0xFFF6C445))
        }
        // Maghrib: the sun setting in an orange sky
        JourneySprite.PrayerMaghrib -> {
            rect(0.08f, 0.08f, 0.84f, 0.84f, Color(0xFFF28C38), 0.2f)
            oval(0.36f, 0.5f, 0.28f, 0.28f, Color(0xFFD9534F))
            rect(0.08f, 0.66f, 0.84f, 0.26f, Color(0xFFC9A56A), 0.12f)
        }
        // Isha: a crescent and stars in a night sky
        JourneySprite.PrayerIsha -> {
            rect(0.08f, 0.08f, 0.84f, 0.84f, Color(0xFF2B3A67), 0.2f)
            rect(0.08f, 0.66f, 0.84f, 0.26f, Color(0xFFC9A56A), 0.12f)
            oval(0.36f, 0.2f, 0.3f, 0.3f, Color(0xFFF6C445))
            oval(0.45f, 0.16f, 0.26f, 0.26f, Color(0xFF2B3A67))
            oval(0.2f, 0.24f, 0.05f, 0.05f, Color(0xFFFFFFFF))
            oval(0.72f, 0.44f, 0.05f, 0.05f, Color(0xFFFFFFFF))
            oval(0.24f, 0.5f, 0.04f, 0.04f, Color(0xFFFFFFFF))
        }
        // A folded white cloth with two fold lines
        JourneySprite.Cloth -> {
            rect(0.1f, 0.22f, 0.8f, 0.56f, Color.White, 0.12f)
            rect(0.1f, 0.4f, 0.8f, 0.04f, spriteFold)
            rect(0.1f, 0.58f, 0.8f, 0.04f, spriteFold)
        }
        // Two soles side by side, each with a strap
        JourneySprite.Sandals -> {
            rect(0.14f, 0.12f, 0.3f, 0.76f, spriteWood, 0.15f)
            rect(0.56f, 0.12f, 0.3f, 0.76f, spriteWood, 0.15f)
            rect(0.14f, 0.34f, 0.3f, 0.1f, spriteWoodDark)
            rect(0.56f, 0.34f, 0.3f, 0.1f, spriteWoodDark)
        }
        // A blue jacket: body, two sleeves, and a zip
        JourneySprite.Jacket -> {
            poly(Color(0xFF3A66B8), 0.3f to 0.16f, 0.04f to 0.52f, 0.2f to 0.62f, 0.34f to 0.4f)
            poly(Color(0xFF3A66B8), 0.7f to 0.16f, 0.96f to 0.52f, 0.8f to 0.62f, 0.66f to 0.4f)
            rect(0.28f, 0.14f, 0.44f, 0.72f, Color(0xFF4A7FE0), 0.08f)
            rect(0.485f, 0.14f, 0.03f, 0.72f, Color.White)
        }
        // A perfume bottle: purple body, neck, gold cap
        JourneySprite.Perfume -> {
            rect(0.26f, 0.38f, 0.48f, 0.5f, spritePurple, 0.12f)
            rect(0.42f, 0.26f, 0.16f, 0.14f, spriteFold)
            rect(0.36f, 0.12f, 0.28f, 0.16f, Color(0xFFE8B33A), 0.06f)
            rect(0.34f, 0.48f, 0.08f, 0.26f, Color.White.copy(alpha = 0.55f), 0.04f)
        }
        // A travel bag: handle, body, darker flap
        JourneySprite.Bag -> {
            drawOval(spriteWoodDark, at(0.3f, 0.06f), Size(w * 0.4f, h * 0.4f), style = Stroke(minOf(w, h) * 0.07f))
            rect(0.08f, 0.28f, 0.84f, 0.62f, spriteWood, 0.14f)
            rect(0.08f, 0.28f, 0.84f, 0.2f, spriteWoodDark, 0.14f)
            rect(0.45f, 0.42f, 0.1f, 0.12f, Color(0xFFE8B33A), 0.03f)
        }
        // A portion of meat with a bone end
        JourneySprite.Meat -> {
            oval(0.1f, 0.2f, 0.7f, 0.6f, spriteMeat)
            oval(0.22f, 0.32f, 0.36f, 0.3f, spriteMeatLight)
            rect(0.7f, 0.44f, 0.2f, 0.12f, Color.White, 0.05f)
            oval(0.84f, 0.36f, 0.14f, 0.14f, Color.White)
            oval(0.84f, 0.5f, 0.14f, 0.14f, Color.White)
        }
        // A woven basket with a rim
        JourneySprite.Basket -> {
            poly(spriteWood, 0.08f to 0.3f, 0.92f to 0.3f, 0.78f to 0.92f, 0.22f to 0.92f)
            rect(0.2f, 0.5f, 0.6f, 0.05f, spriteWoodDark)
            rect(0.23f, 0.7f, 0.54f, 0.05f, spriteWoodDark)
            rect(0.04f, 0.22f, 0.92f, 0.14f, spriteWoodDark, 0.06f)
        }
        // A small drawstring pouch
        JourneySprite.Pouch -> {
            oval(0.1f, 0.3f, 0.8f, 0.66f, spriteWood)
            poly(spriteWood, 0.34f to 0.36f, 0.66f to 0.36f, 0.74f to 0.08f, 0.26f to 0.08f)
            rect(0.3f, 0.28f, 0.4f, 0.09f, spriteWoodDark, 0.04f)
        }
        // A small rounded stone with a highlight
        JourneySprite.Pebble -> {
            oval(0f, 0.06f, 1f, 0.88f, spritePebble)
            oval(0.22f, 0.2f, 0.34f, 0.28f, spritePebbleLight)
        }
        // A tall stone pillar on a base, shaded down its left side
        JourneySprite.Pillar -> {
            rect(0.18f, 0f, 0.64f, 0.94f, spriteStone, 0.16f)
            rect(0.18f, 0f, 0.22f, 0.94f, spriteStoneDark, 0.16f)
            rect(0f, 0.86f, 1f, 0.14f, spriteStoneDark, 0.05f)
        }
        // A rounded hill: the top half of an oval, shaded on its left
        JourneySprite.Hill -> {
            drawArc(spriteSand, 180f, 180f, true, at(0f, 0f), Size(w, h * 2))
            drawArc(spriteSandDark, 180f, 70f, true, at(0f, 0f), Size(w, h * 2))
        }
        // A small rocky hill (Safa, Marwah): grey stone, shaded on its left, with a lit face near the top
        JourneySprite.RockHill -> {
            poly(Color(0xFF9A958C), 0f to 1f, 0.06f to 0.7f, 0.16f to 0.5f, 0.26f to 0.4f, 0.36f to 0.2f, 0.5f to 0.1f, 0.62f to 0.16f, 0.72f to 0.34f, 0.84f to 0.46f, 0.94f to 0.72f, 1f to 1f)
            poly(Color(0xFF7F7A72), 0f to 1f, 0.06f to 0.7f, 0.16f to 0.5f, 0.26f to 0.4f, 0.36f to 0.2f, 0.5f to 0.1f, 0.44f to 0.4f, 0.3f to 0.62f, 0.2f to 1f)
            poly(Color(0xFFB8B3AA), 0.5f to 0.1f, 0.62f to 0.16f, 0.72f to 0.34f, 0.6f to 0.42f, 0.52f to 0.3f)
            poly(Color(0xFF8C877E), 0.72f to 0.34f, 0.84f to 0.46f, 0.8f to 0.62f, 0.68f to 0.56f)
            oval(0.66f, 0.8f, 0.2f, 0.2f, Color(0xFF7F7A72))
        }
        // A lit lantern: handle, pointed cap, glowing glass with its frame, a flame, and a base
        JourneySprite.Lantern -> {
            rect(0.46f, 0.04f, 0.08f, 0.14f, Color(0xFF2B3A67), 0.02f)
            poly(Color(0xFF2B3A67), 0.28f to 0.32f, 0.5f to 0.14f, 0.72f to 0.32f)
            rect(0.3f, 0.3f, 0.4f, 0.5f, Color(0xFFF6C445), 0.05f)
            oval(0.42f, 0.42f, 0.16f, 0.26f, Color.White)
            rect(0.3f, 0.3f, 0.05f, 0.5f, Color(0xFF2B3A67))
            rect(0.65f, 0.3f, 0.05f, 0.5f, Color(0xFF2B3A67))
            rect(0.26f, 0.78f, 0.48f, 0.1f, Color(0xFF2B3A67), 0.03f)
        }
        // The miqat: a boundary sign on a post (no words on it)
        JourneySprite.MiqatMarker -> {
            oval(0.3f, 0.84f, 0.4f, 0.1f, Color(0xFFD9B77E))
            rect(0.46f, 0.4f, 0.08f, 0.5f, Color(0xFF8F5F36))
            rect(0.14f, 0.1f, 0.72f, 0.38f, Color(0xFF4A7FE0), 0.06f)
            rect(0.2f, 0.16f, 0.6f, 0.26f, Color.White, 0.04f)
            rect(0.26f, 0.23f, 0.48f, 0.04f, Color(0xFFD5D9E0))
            rect(0.26f, 0.31f, 0.34f, 0.04f, Color(0xFFD5D9E0))
        }
        // A washing area: a wall with two running taps over a trough of water
        JourneySprite.WashArea -> {
            rect(0.1f, 0.18f, 0.8f, 0.52f, Color(0xFFD5D9E0), 0.06f)
            rect(0.26f, 0.32f, 0.07f, 0.12f, Color(0xFF9A958C), 0.02f)
            rect(0.62f, 0.32f, 0.07f, 0.12f, Color(0xFF9A958C), 0.02f)
            rect(0.28f, 0.44f, 0.03f, 0.24f, Color(0xFF7FA6EE))
            rect(0.64f, 0.44f, 0.03f, 0.24f, Color(0xFF7FA6EE))
            rect(0.06f, 0.66f, 0.88f, 0.16f, Color(0xFF4A7FE0), 0.05f)
            rect(0.1f, 0.69f, 0.8f, 0.05f, Color(0xFF7FA6EE), 0.02f)
        }
        // A small masjid: a white hall with a green dome, a minaret and an arched door
        JourneySprite.MasjidSmall -> {
            rect(0.8f, 0.2f, 0.1f, 0.7f, Color.White, 0.02f)
            poly(Color(0xFFE8B33A), 0.79f to 0.2f, 0.85f to 0.07f, 0.91f to 0.2f)
            poly(Color(0xFF8FD694), 0.24f to 0.5f, 0.247f to 0.438f, 0.269f to 0.38f, 0.304f to 0.33f, 0.35f to 0.292f, 0.403f to 0.268f, 0.46f to 0.26f, 0.517f to 0.268f, 0.57f to 0.292f, 0.616f to 0.33f, 0.651f to 0.38f, 0.673f to 0.438f, 0.68f to 0.5f)
            oval(0.44f, 0.2f, 0.04f, 0.07f, Color(0xFFE8B33A))
            rect(0.16f, 0.5f, 0.6f, 0.4f, Color.White, 0.03f)
            rect(0.4f, 0.66f, 0.12f, 0.24f, Color(0xFF2B3A67), 0.06f)
            rect(0.22f, 0.6f, 0.08f, 0.12f, Color(0xFF7FA6EE), 0.04f)
            rect(0.62f, 0.6f, 0.08f, 0.12f, Color(0xFF7FA6EE), 0.04f)
        }
        // The Black Stone in its silver frame
        JourneySprite.BlackStone -> {
            oval(0.1f, 0.16f, 0.8f, 0.68f, Color(0xFFD5D9E0))
            oval(0.18f, 0.24f, 0.64f, 0.52f, Color(0xFFB9BEC6))
            oval(0.3f, 0.35f, 0.4f, 0.3f, Color(0xFF1F1F24))
            oval(0.37f, 0.4f, 0.1f, 0.07f, Color(0xFF4A4A55))
        }
        // Maqam Ibrahim: the stone in its gold and glass case on a stone base
        JourneySprite.MaqamIbrahim -> {
            rect(0.26f, 0.78f, 0.48f, 0.12f, Color(0xFFD5D9E0), 0.03f)
            poly(Color(0xFFE8B33A), 0.3f to 0.44f, 0.307f to 0.368f, 0.327f to 0.3f, 0.359f to 0.242f, 0.4f to 0.198f, 0.448f to 0.17f, 0.5f to 0.16f, 0.552f to 0.17f, 0.6f to 0.198f, 0.641f to 0.242f, 0.673f to 0.3f, 0.693f to 0.368f, 0.7f to 0.44f)
            rect(0.3f, 0.42f, 0.4f, 0.38f, Color(0xFFE8B33A))
            oval(0.47f, 0.08f, 0.06f, 0.1f, Color(0xFFE8B33A))
            rect(0.36f, 0.46f, 0.28f, 0.3f, Color(0xFFFFF3C4), 0.03f)
            rect(0.49f, 0.46f, 0.02f, 0.3f, Color(0xFFE8B33A))
            oval(0.4f, 0.64f, 0.2f, 0.09f, Color(0xFF9A958C))
        }
        // Hijr Isma'il: a low curved white wall, open at the front
        JourneySprite.HijrIsmail -> {
            poly(Color.White, 0.06f to 0.82f, 0.075f to 0.675f, 0.119f to 0.54f, 0.189f to 0.424f, 0.28f to 0.335f, 0.386f to 0.279f, 0.5f to 0.26f, 0.614f to 0.279f, 0.72f to 0.335f, 0.811f to 0.424f, 0.881f to 0.54f, 0.925f to 0.675f, 0.94f to 0.82f, 0.82f to 0.82f, 0.809f to 0.716f, 0.777f to 0.62f, 0.726f to 0.537f, 0.66f to 0.474f, 0.583f to 0.434f, 0.5f to 0.42f, 0.417f to 0.434f, 0.34f to 0.474f, 0.274f to 0.537f, 0.223f to 0.62f, 0.191f to 0.716f, 0.18f to 0.82f)
            poly(Color(0xFFE4E7EC), 0.5f to 0.26f, 0.557f to 0.265f, 0.614f to 0.279f, 0.668f to 0.303f, 0.72f to 0.335f, 0.768f to 0.376f, 0.811f to 0.424f, 0.849f to 0.479f, 0.881f to 0.54f, 0.907f to 0.606f, 0.925f to 0.675f, 0.936f to 0.747f, 0.94f to 0.82f, 0.82f to 0.82f, 0.817f to 0.768f, 0.809f to 0.716f, 0.796f to 0.667f, 0.777f to 0.62f, 0.754f to 0.576f, 0.726f to 0.537f, 0.695f to 0.503f, 0.66f to 0.474f, 0.622f to 0.45f, 0.583f to 0.434f, 0.542f to 0.423f, 0.5f to 0.42f)
            rect(0.06f, 0.8f, 0.12f, 0.08f, Color(0xFFD5D9E0), 0.02f)
            rect(0.82f, 0.8f, 0.12f, 0.08f, Color(0xFFD5D9E0), 0.02f)
        }
        // The green lights of the walkway: two lamps on posts, glowing
        JourneySprite.GreenLights -> {
            oval(0.14f, 0.06f, 0.32f, 0.32f, Color(0xFFCFF3D2))
            oval(0.54f, 0.06f, 0.32f, 0.32f, Color(0xFFCFF3D2))
            rect(0.275f, 0.3f, 0.05f, 0.6f, Color(0xFF6B7A6E))
            rect(0.675f, 0.3f, 0.05f, 0.6f, Color(0xFF6B7A6E))
            oval(0.2f, 0.12f, 0.2f, 0.2f, Color(0xFF4CC45A))
            oval(0.6f, 0.12f, 0.2f, 0.2f, Color(0xFF4CC45A))
            rect(0.18f, 0.86f, 0.64f, 0.05f, Color(0xFF8FD694), 0.02f)
        }
        // A cluster of white tents: two behind, one in front with its door
        JourneySprite.Tents -> {
            poly(Color.White, 0.26f to 0.26f, 0.48f to 0.72f, 0.04f to 0.72f)
            poly(Color(0xFFE4E7EC), 0.26f to 0.26f, 0.48f to 0.72f, 0.33f to 0.72f)
            poly(Color.White, 0.74f to 0.26f, 0.96f to 0.72f, 0.52f to 0.72f)
            poly(Color(0xFFE4E7EC), 0.74f to 0.26f, 0.96f to 0.72f, 0.81f to 0.72f)
            poly(Color.White, 0.5f to 0.36f, 0.84f to 0.94f, 0.16f to 0.94f)
            poly(Color(0xFFE4E7EC), 0.5f to 0.36f, 0.84f to 0.94f, 0.62f to 0.94f)
            poly(Color(0xFF2B3A67), 0.5f to 0.62f, 0.58f to 0.94f, 0.42f to 0.94f)
        }
        // Three prayer mats laid in a row, each with its arch
        JourneySprite.PrayerMats -> {
            rect(0.06f, 0.24f, 0.26f, 0.56f, Color(0xFF4A7FE0), 0.03f)
            rect(0.11f, 0.34f, 0.16f, 0.36f, Color(0xFF7FA6EE), 0.08f)
            rect(0.37f, 0.24f, 0.26f, 0.56f, Color(0xFF4CC45A), 0.03f)
            rect(0.42f, 0.34f, 0.16f, 0.36f, Color(0xFF8FD694), 0.08f)
            rect(0.68f, 0.24f, 0.26f, 0.56f, Color(0xFFB07A4A), 0.03f)
            rect(0.73f, 0.34f, 0.16f, 0.36f, Color(0xFFD9B77E), 0.08f)
        }
        // A place to rest: a sleeping mat with a pillow and a blanket
        JourneySprite.RestPlace -> {
            rect(0.08f, 0.46f, 0.84f, 0.34f, Color(0xFFB07A4A), 0.05f)
            rect(0.4f, 0.46f, 0.52f, 0.34f, Color(0xFF4A7FE0), 0.05f)
            rect(0.4f, 0.46f, 0.08f, 0.34f, Color(0xFF7FA6EE))
            rect(0.13f, 0.52f, 0.2f, 0.22f, Color.White, 0.07f)
        }
        // Jabal ar-Rahmah: a rocky hill with the white pillar on top
        JourneySprite.JabalRahmah -> {
            rect(0.455f, 0.02f, 0.09f, 0.3f, Color.White, 0.01f)
            poly(Color(0xFF9A958C), 0f to 1f, 0.06f to 0.766f, 0.16f to 0.61f, 0.26f to 0.532f, 0.36f to 0.376f, 0.5f to 0.298f, 0.62f to 0.345f, 0.72f to 0.485f, 0.84f to 0.579f, 0.94f to 0.782f, 1f to 1f)
            poly(Color(0xFF7F7A72), 0f to 1f, 0.06f to 0.766f, 0.16f to 0.61f, 0.26f to 0.532f, 0.36f to 0.376f, 0.5f to 0.298f, 0.44f to 0.532f, 0.3f to 0.704f, 0.2f to 1f)
        }
        // Masjid Namirah: a wide white masjid with two minarets and three domes
        JourneySprite.MasjidNamirah -> {
            rect(0.08f, 0.14f, 0.08f, 0.74f, Color.White, 0.02f)
            rect(0.84f, 0.14f, 0.08f, 0.74f, Color.White, 0.02f)
            poly(Color(0xFFE8B33A), 0.07f to 0.14f, 0.12f to 0.04f, 0.17f to 0.14f)
            poly(Color(0xFFE8B33A), 0.83f to 0.14f, 0.88f to 0.04f, 0.93f to 0.14f)
            poly(Color(0xFFD9B77E), 0.36f to 0.52f, 0.365f to 0.473f, 0.379f to 0.43f, 0.401f to 0.393f, 0.43f to 0.364f, 0.464f to 0.346f, 0.5f to 0.34f, 0.536f to 0.346f, 0.57f to 0.364f, 0.599f to 0.393f, 0.621f to 0.43f, 0.635f to 0.473f, 0.64f to 0.52f)
            poly(Color(0xFFD9B77E), 0.21f to 0.52f, 0.213f to 0.492f, 0.222f to 0.465f, 0.236f to 0.442f, 0.255f to 0.425f, 0.277f to 0.414f, 0.3f to 0.41f, 0.323f to 0.414f, 0.345f to 0.425f, 0.364f to 0.442f, 0.378f to 0.465f, 0.387f to 0.492f, 0.39f to 0.52f)
            poly(Color(0xFFD9B77E), 0.61f to 0.52f, 0.613f to 0.492f, 0.622f to 0.465f, 0.636f to 0.442f, 0.655f to 0.425f, 0.677f to 0.414f, 0.7f to 0.41f, 0.723f to 0.414f, 0.745f to 0.425f, 0.764f to 0.442f, 0.778f to 0.465f, 0.787f to 0.492f, 0.79f to 0.52f)
            rect(0.16f, 0.5f, 0.68f, 0.38f, Color.White, 0.02f)
            rect(0.26f, 0.66f, 0.08f, 0.22f, Color(0xFF2B3A67), 0.04f)
            rect(0.46f, 0.66f, 0.08f, 0.22f, Color(0xFF2B3A67), 0.04f)
            rect(0.66f, 0.66f, 0.08f, 0.22f, Color(0xFF2B3A67), 0.04f)
        }
        // The Farewell Sermon: an open scroll, with lines standing for its words
        JourneySprite.SermonScroll -> {
            rect(0.14f, 0.2f, 0.72f, 0.6f, Color(0xFFFFF6DD), 0.02f)
            rect(0.08f, 0.14f, 0.84f, 0.1f, Color(0xFFD9B77E), 0.05f)
            rect(0.08f, 0.76f, 0.84f, 0.1f, Color(0xFFD9B77E), 0.05f)
            rect(0.24f, 0.34f, 0.52f, 0.04f, Color(0xFF8F5F36))
            rect(0.24f, 0.44f, 0.52f, 0.04f, Color(0xFF8F5F36))
            rect(0.24f, 0.54f, 0.52f, 0.04f, Color(0xFF8F5F36))
            rect(0.24f, 0.64f, 0.34f, 0.04f, Color(0xFF8F5F36))
        }
        // The well of Zamzam: a round stone wall with a dark mouth (no water showing), under a plain wooden frame
        JourneySprite.ZamzamWell -> {
            rect(0.12f, 0.1f, 0.06f, 0.5f, Color(0xFFB07A4A))
            rect(0.82f, 0.1f, 0.06f, 0.5f, Color(0xFFB07A4A))
            rect(0.06f, 0.05f, 0.88f, 0.09f, Color(0xFF8F5F36), 0.03f)
            rect(0.1f, 0.58f, 0.8f, 0.38f, Color(0xFF9A958C), 0.06f)
            rect(0.1f, 0.74f, 0.8f, 0.02f, Color(0xFF7F7A72))
            rect(0.1f, 0.86f, 0.8f, 0.02f, Color(0xFF7F7A72))
            rect(0.3f, 0.62f, 0.02f, 0.12f, Color(0xFF7F7A72))
            rect(0.62f, 0.62f, 0.02f, 0.12f, Color(0xFF7F7A72))
            rect(0.46f, 0.76f, 0.02f, 0.1f, Color(0xFF7F7A72))
            oval(0.05f, 0.48f, 0.9f, 0.2f, Color(0xFFB8B3AA))
            oval(0.13f, 0.52f, 0.74f, 0.12f, Color(0xFF5E5A54))
        }
        // A pitched white tent with its door flap dark
        JourneySprite.Tent -> {
            rect(0.485f, 0.02f, 0.03f, 0.12f, Color(0xFFB07A4A))
            poly(Color.White, 0.5f to 0.1f, 0.96f to 0.9f, 0.04f to 0.9f)
            poly(Color(0xFFE4E7EC), 0.5f to 0.1f, 0.96f to 0.9f, 0.64f to 0.9f)
            poly(Color(0xFF2B3A67), 0.5f to 0.44f, 0.62f to 0.9f, 0.38f to 0.9f)
        }
        // The same tent with a lamp lit inside: the doorway glows
        JourneySprite.TentLit -> {
            rect(0.485f, 0.02f, 0.03f, 0.12f, Color(0xFFB07A4A))
            poly(Color.White, 0.5f to 0.1f, 0.96f to 0.9f, 0.04f to 0.9f)
            poly(Color(0xFFE4E7EC), 0.5f to 0.1f, 0.96f to 0.9f, 0.64f to 0.9f)
            poly(Color(0xFFF6C445), 0.5f to 0.44f, 0.62f to 0.9f, 0.38f to 0.9f)
        }
        // A tent not yet put up: a folded white bundle tied to its pole
        JourneySprite.TentFolded -> {
            rect(0.08f, 0.5f, 0.84f, 0.07f, Color(0xFFB07A4A), 0.03f)
            rect(0.2f, 0.58f, 0.6f, 0.28f, Color.White, 0.08f)
            rect(0.2f, 0.7f, 0.6f, 0.04f, Color(0xFFD5D9E0))
        }
        // A lit star
        JourneySprite.Star -> {
            poly(Color(0xFFF6C445), 0.5f to 0.06f, 0.612f to 0.366f, 0.937f to 0.378f, 0.681f to 0.579f, 0.77f to 0.892f, 0.5f to 0.71f, 0.23f to 0.892f, 0.319f to 0.579f, 0.063f to 0.378f, 0.388f to 0.366f)
        }
        // A star not yet lit: pale and small against the night
        JourneySprite.StarDim -> {
            poly(Color(0xFF8C9AC4), 0.5f to 0.244f, 0.567f to 0.428f, 0.762f to 0.435f, 0.609f to 0.555f, 0.662f to 0.743f, 0.5f to 0.634f, 0.338f to 0.743f, 0.391f to 0.555f, 0.238f to 0.435f, 0.433f to 0.428f)
        }
        // A water jug: handle, body with water showing, neck and rim
        JourneySprite.WaterJug -> {
            poly(Color(0xFF3A66B8), 0.66f to 0.36f, 0.92f to 0.36f, 0.92f to 0.72f, 0.66f to 0.72f, 0.66f to 0.64f, 0.84f to 0.64f, 0.84f to 0.44f, 0.66f to 0.44f)
            rect(0.2f, 0.3f, 0.52f, 0.6f, Color(0xFF7FA6EE), 0.14f)
            rect(0.2f, 0.56f, 0.52f, 0.34f, Color(0xFF4A7FE0), 0.14f)
            rect(0.2f, 0.56f, 0.52f, 0.1f, Color(0xFF4A7FE0))
            rect(0.32f, 0.14f, 0.28f, 0.2f, Color(0xFF7FA6EE), 0.04f)
            rect(0.27f, 0.09f, 0.38f, 0.08f, Color(0xFF3A66B8), 0.03f)
            rect(0.28f, 0.38f, 0.07f, 0.14f, Color.White, 0.03f)
        }
        // Nail clippers: a flat base, a raised lever, the pivot pin and the cutting jaw
        JourneySprite.NailClippers -> {
            poly(Color(0xFFD5D9E0), 0.1f to 0.56f, 0.92f to 0.52f, 0.94f to 0.64f, 0.1f to 0.68f)
            poly(Color(0xFF9AA1AC), 0.22f to 0.5f, 0.9f to 0.24f, 0.95f to 0.35f, 0.26f to 0.6f)
            rect(0.04f, 0.5f, 0.1f, 0.22f, Color(0xFF9AA1AC), 0.03f)
            oval(0.2f, 0.48f, 0.13f, 0.13f, Color(0xFF2B3A67))
        }
        // Scissors: two crossed blades, a pivot, and two blue ring handles
        JourneySprite.Scissors -> {
            poly(Color(0xFFD5D9E0), 0.47f to 0.52f, 0.2f to 0.06f, 0.3f to 0.03f, 0.57f to 0.47f)
            poly(Color(0xFF9AA1AC), 0.53f to 0.52f, 0.8f to 0.06f, 0.7f to 0.03f, 0.43f to 0.47f)
            oval(0.5f, 0.54f, 0.36f, 0.4f, Color(0xFF4A7FE0))
            oval(0.59f, 0.63f, 0.18f, 0.22f, Color.White)
            oval(0.14f, 0.54f, 0.36f, 0.4f, Color(0xFF4A7FE0))
            oval(0.23f, 0.63f, 0.18f, 0.22f, Color.White)
            oval(0.45f, 0.43f, 0.1f, 0.1f, Color(0xFF2B3A67))
        }
        // A cup of Zamzam water: handle, a tapered glass, the water, the rim
        JourneySprite.ZamzamCup -> {
            poly(Color(0xFFD5D9E0), 0.68f to 0.28f, 0.94f to 0.28f, 0.94f to 0.66f, 0.68f to 0.66f, 0.68f to 0.58f, 0.86f to 0.58f, 0.86f to 0.36f, 0.68f to 0.36f)
            poly(Color(0xFFEAF2FB), 0.16f to 0.14f, 0.74f to 0.14f, 0.66f to 0.92f, 0.24f to 0.92f)
            poly(Color(0xFF7FA6EE), 0.19f to 0.4f, 0.71f to 0.4f, 0.66f to 0.92f, 0.24f to 0.92f)
            rect(0.14f, 0.1f, 0.62f, 0.07f, Color(0xFFD5D9E0), 0.03f)
            rect(0.28f, 0.48f, 0.06f, 0.3f, Color.White, 0.03f)
        }
        // A cap: a rounded crown with a button on top, and a brim
        JourneySprite.Cap -> {
            poly(Color(0xFF4A7FE0), 0.12f to 0.6f, 0.128f to 0.511f, 0.152f to 0.426f, 0.19f to 0.351f, 0.24f to 0.287f, 0.301f to 0.24f, 0.369f to 0.21f, 0.44f to 0.2f, 0.511f to 0.21f, 0.579f to 0.24f, 0.64f to 0.287f, 0.69f to 0.351f, 0.728f to 0.426f, 0.752f to 0.511f, 0.76f to 0.6f)
            oval(0.4f, 0.16f, 0.08f, 0.08f, Color(0xFF3A66B8))
            rect(0.1f, 0.56f, 0.86f, 0.1f, Color(0xFF3A66B8), 0.05f)
        }
        // A long, loose dress with sleeves and a hem band
        JourneySprite.LongDress -> {
            poly(Color(0xFF3A66B8), 0.32f to 0.14f, 0.08f to 0.5f, 0.2f to 0.57f, 0.38f to 0.34f)
            poly(Color(0xFF3A66B8), 0.68f to 0.14f, 0.92f to 0.5f, 0.8f to 0.57f, 0.62f to 0.34f)
            poly(Color(0xFF4A7FE0), 0.38f to 0.08f, 0.62f to 0.08f, 0.7f to 0.22f, 0.9f to 0.92f, 0.1f to 0.92f, 0.3f to 0.22f)
            poly(Color(0xFF3A66B8), 0.125f to 0.84f, 0.875f to 0.84f, 0.9f to 0.92f, 0.1f to 0.92f)
            poly(Color(0xFF7FA6EE), 0.42f to 0.08f, 0.58f to 0.08f, 0.5f to 0.18f)
        }
        // A headscarf folded into a triangle, with its fold showing
        JourneySprite.Headscarf -> {
            poly(Color(0xFF2B3A67), 0.06f to 0.2f, 0.94f to 0.2f, 0.5f to 0.9f)
            poly(Color(0xFF4A5A8C), 0.06f to 0.2f, 0.94f to 0.2f, 0.5f to 0.44f)
        }
        // A pair of plain flat shoes seen from above
        JourneySprite.Shoes -> {
            oval(0.12f, 0.1f, 0.32f, 0.8f, Color(0xFF2B3A67))
            oval(0.56f, 0.1f, 0.32f, 0.8f, Color(0xFF2B3A67))
            oval(0.18f, 0.4f, 0.2f, 0.42f, Color(0xFF4A5A8C))
            oval(0.62f, 0.4f, 0.2f, 0.42f, Color(0xFF4A5A8C))
        }
        // A glove: four fingers, a thumb, the palm and a cuff
        JourneySprite.Gloves -> {
            rect(0.28f, 0.14f, 0.095f, 0.4f, Color(0xFFB07A4A), 0.045f)
            rect(0.39f, 0.06f, 0.095f, 0.46f, Color(0xFFB07A4A), 0.045f)
            rect(0.5f, 0.08f, 0.095f, 0.44f, Color(0xFFB07A4A), 0.045f)
            rect(0.61f, 0.16f, 0.095f, 0.38f, Color(0xFFB07A4A), 0.045f)
            poly(Color(0xFFB07A4A), 0.12f to 0.5f, 0.2f to 0.42f, 0.34f to 0.56f, 0.3f to 0.72f)
            rect(0.28f, 0.4f, 0.425f, 0.48f, Color(0xFFB07A4A), 0.08f)
            rect(0.26f, 0.8f, 0.465f, 0.12f, Color(0xFF8F5F36), 0.03f)
        }
        // The upper ihram cloth: white, folded, with one corner turned back
        JourneySprite.Rida -> {
            rect(0.1f, 0.22f, 0.8f, 0.56f, Color.White, 0.12f)
            rect(0.1f, 0.4f, 0.8f, 0.04f, Color(0xFFD5D9E0))
            poly(Color(0xFFD5D9E0), 0.56f to 0.22f, 0.8f to 0.22f, 0.9f to 0.32f, 0.9f to 0.5f)
        }
        // A dua for family: a white bubble with three faceless figures
        JourneySprite.DuaFamily -> {
            oval(0.03f, 0.03f, 0.94f, 0.94f, Color.White)
            oval(0.2f, 0.4f, 0.16f, 0.16f, Color(0xFF4A7FE0))
            rect(0.17f, 0.56f, 0.22f, 0.24f, Color(0xFF4A7FE0), 0.08f)
            oval(0.64f, 0.4f, 0.16f, 0.16f, Color(0xFF2B3A67))
            rect(0.61f, 0.56f, 0.22f, 0.24f, Color(0xFF2B3A67), 0.08f)
            oval(0.4f, 0.22f, 0.2f, 0.2f, Color(0xFFE8B33A))
            rect(0.36f, 0.42f, 0.28f, 0.38f, Color(0xFFE8B33A), 0.1f)
        }
        // A dua for forgiveness: a white bubble with a heart
        JourneySprite.DuaHeart -> {
            oval(0.03f, 0.03f, 0.94f, 0.94f, Color.White)
            oval(0.23f, 0.257f, 0.27f, 0.27f, Color(0xFFE98A7E))
            oval(0.5f, 0.257f, 0.27f, 0.27f, Color(0xFFE98A7E))
            poly(Color(0xFFE98A7E), 0.241f to 0.432f, 0.759f to 0.432f, 0.5f to 0.756f)
        }
        // A dua for Jannah: a white bubble with a golden arched door standing open
        JourneySprite.DuaDoor -> {
            oval(0.03f, 0.03f, 0.94f, 0.94f, Color.White)
            poly(Color(0xFFE8B33A), 0.3f to 0.82f, 0.3f to 0.42f, 0.305f to 0.371f, 0.32f to 0.325f, 0.344f to 0.283f, 0.375f to 0.248f, 0.413f to 0.222f, 0.455f to 0.206f, 0.5f to 0.2f, 0.545f to 0.206f, 0.587f to 0.222f, 0.625f to 0.248f, 0.656f to 0.283f, 0.68f to 0.325f, 0.695f to 0.371f, 0.7f to 0.42f, 0.7f to 0.82f)
            poly(Color(0xFFA8D88A), 0.36f to 0.82f, 0.36f to 0.44f, 0.364f to 0.404f, 0.374f to 0.371f, 0.391f to 0.34f, 0.413f to 0.315f, 0.439f to 0.296f, 0.469f to 0.284f, 0.5f to 0.28f, 0.531f to 0.284f, 0.561f to 0.296f, 0.587f to 0.315f, 0.609f to 0.34f, 0.626f to 0.371f, 0.636f to 0.404f, 0.64f to 0.44f, 0.64f to 0.82f)
            poly(Color(0xFFC9962A), 0.36f to 0.32f, 0.5f to 0.38f, 0.5f to 0.86f, 0.36f to 0.82f)
            oval(0.44f, 0.58f, 0.05f, 0.05f, Color.White)
        }
        // A dua for knowledge: a white bubble with an open book
        JourneySprite.DuaBook -> {
            oval(0.03f, 0.03f, 0.94f, 0.94f, Color.White)
            poly(Color(0xFF4A7FE0), 0.14f to 0.3f, 0.5f to 0.38f, 0.86f to 0.3f, 0.86f to 0.74f, 0.5f to 0.8f, 0.14f to 0.74f)
            poly(Color(0xFFFFF6DD), 0.19f to 0.3f, 0.5f to 0.36f, 0.5f to 0.74f, 0.19f to 0.68f)
            poly(Color(0xFFFFF6DD), 0.81f to 0.3f, 0.5f to 0.36f, 0.5f to 0.74f, 0.81f to 0.68f)
            rect(0.25f, 0.44f, 0.19f, 0.03f, Color(0xFFD5D9E0))
            rect(0.25f, 0.53f, 0.19f, 0.03f, Color(0xFFD5D9E0))
            rect(0.56f, 0.44f, 0.19f, 0.03f, Color(0xFFD5D9E0))
            rect(0.56f, 0.53f, 0.19f, 0.03f, Color(0xFFD5D9E0))
        }
        // A basket marked with a house: for family
        JourneySprite.BasketHouse -> {
            poly(Color(0xFFB07A4A), 0.08f to 0.3f, 0.92f to 0.3f, 0.78f to 0.92f, 0.22f to 0.92f)
            rect(0.04f, 0.22f, 0.92f, 0.14f, Color(0xFF8F5F36), 0.06f)
            poly(Color.White, 0.5f to 0.42f, 0.68f to 0.58f, 0.32f to 0.58f)
            rect(0.37f, 0.58f, 0.26f, 0.2f, Color.White, 0.02f)
        }
        // A basket marked with a heart: for friends
        JourneySprite.BasketHeart -> {
            poly(Color(0xFFB07A4A), 0.08f to 0.3f, 0.92f to 0.3f, 0.78f to 0.92f, 0.22f to 0.92f)
            rect(0.04f, 0.22f, 0.92f, 0.14f, Color(0xFF8F5F36), 0.06f)
            oval(0.35f, 0.485f, 0.15f, 0.15f, Color(0xFFE98A7E))
            oval(0.5f, 0.485f, 0.15f, 0.15f, Color(0xFFE98A7E))
            poly(Color(0xFFE98A7E), 0.356f to 0.583f, 0.644f to 0.583f, 0.5f to 0.762f)
        }
        // A basket marked with two open hands: for people in need
        JourneySprite.BasketHands -> {
            poly(Color(0xFFB07A4A), 0.08f to 0.3f, 0.92f to 0.3f, 0.78f to 0.92f, 0.22f to 0.92f)
            rect(0.04f, 0.22f, 0.92f, 0.14f, Color(0xFF8F5F36), 0.06f)
            oval(0.3f, 0.5f, 0.18f, 0.26f, Color.White)
            oval(0.52f, 0.5f, 0.18f, 0.26f, Color.White)
            rect(0.3f, 0.66f, 0.4f, 0.1f, Color.White, 0.04f)
        }
        else -> Unit
    }
}

/**
 * A cup with a handle, [fill] full of water (0 to 1). The glass tapers towards its base, so the
 * water's top edge is narrower lower down.
 */
internal fun DrawScope.drawCup(fill: Float) {
    val w = size.width
    val h = size.height
    val top = h * 0.06f
    val bottom = h * 0.94f
    // Glass: wide at the top (x 0.05-0.75), narrower at the base (x 0.15-0.65)
    fun leftAt(y: Float) = w * (0.05f + 0.1f * (y - top) / (bottom - top))
    fun rightAt(y: Float) = w * (0.75f - 0.1f * (y - top) / (bottom - top))
    fun glass(fromY: Float) = Path().apply {
        moveTo(leftAt(fromY), fromY); lineTo(rightAt(fromY), fromY); lineTo(rightAt(bottom), bottom); lineTo(leftAt(bottom), bottom); close()
    }
    // Handle first, so the glass covers its inner half
    drawOval(interactionBlue, Offset(w * 0.56f, h * 0.24f), Size(w * 0.4f, h * 0.44f), style = Stroke(w * 0.07f))
    drawPath(glass(top), Color.White)
    if (fill > 0f) drawPath(glass(bottom - (bottom - top) * 0.9f * fill), interactionWater)
    drawPath(glass(top), interactionBlue, style = Stroke(w * 0.06f))
}

// ---------------------------------------------------------------------------------------------
// Placeholders by asset name (docs/activities-style-guide.md, section 7)
// ---------------------------------------------------------------------------------------------

private val figureSkin = Color(0xFFE3C99A)
private val figureManBody = Color(0xFFC9C5BD)
private val figureWomanBody = Color(0xFF7FA6EE)
private val figureDress = Color(0xFF4A7FE0)
private val figureScarf = Color(0xFF2B3A67)
private val tokenColours = listOf(Color(0xFF4A7FE0), Color(0xFFA8D88A), Color(0xFF2B3A67), Color(0xFF9A958C), Color(0xFFB07A4A))

/** How big a named sprite is drawn, against the usual piece size. Pebbles are small, rocks big. */
internal fun spriteScale(name: String): Float = when (name) {
    "pebble" -> 0.62f
    "leaf_name" -> 1.35f
    "rock" -> 1.15f
    else -> 1f
}

/**
 * Draws the placeholder for the sprite called [name] to fill [box]. Names with a drawing of
 * their own use it; every other name gets a plain token (a white rounded tile with a coloured
 * disc, the colour picked from the name so it is the same on iOS). Real art replaces these.
 */
internal fun DrawScope.drawNamedSprite(name: String, box: Rect) {
    // The Sunnah kitchen's things are bundled pictures, not drawings
    SpriteImages.get(name)?.let { return drawFitted(it, box) }
    val drawn = when (name) {
        "izar" -> JourneySprite.Cloth
        "ihram_sandals" -> JourneySprite.Sandals
        "shirt" -> JourneySprite.Jacket
        "perfume" -> JourneySprite.Perfume
        "meat_portion" -> JourneySprite.Meat
        "pouch" -> JourneySprite.Pouch
        "pebble", "rock" -> JourneySprite.Pebble
        "pillar_small", "pillar_medium", "pillar_large" -> JourneySprite.Pillar
        "lantern" -> JourneySprite.Lantern
        "miqat_marker" -> JourneySprite.MiqatMarker
        "wash_area" -> JourneySprite.WashArea
        "masjid_small" -> JourneySprite.MasjidSmall
        "black_stone" -> JourneySprite.BlackStone
        "maqam_ibrahim" -> JourneySprite.MaqamIbrahim
        "hijr_ismail" -> JourneySprite.HijrIsmail
        "hill_safa" -> JourneySprite.RockHill
        "mountain" -> JourneySprite.RockHill
        "hill_marwah" -> JourneySprite.RockHill
        "green_lights" -> JourneySprite.GreenLights
        "tents" -> JourneySprite.Tents
        "prayer_mats" -> JourneySprite.PrayerMats
        "rest_place" -> JourneySprite.RestPlace
        "jabal_rahmah" -> JourneySprite.JabalRahmah
        "masjid_namirah" -> JourneySprite.MasjidNamirah
        "sermon_scroll" -> JourneySprite.SermonScroll
        "tent" -> JourneySprite.Tent
        "zamzam_well" -> JourneySprite.ZamzamWell
        "star" -> JourneySprite.Star
        "water_jug" -> JourneySprite.WaterJug
        "nail_clippers" -> JourneySprite.NailClippers
        "scissors" -> JourneySprite.Scissors
        "zamzam_cup" -> JourneySprite.ZamzamCup
        "cap" -> JourneySprite.Cap
        "long_dress" -> JourneySprite.LongDress
        "headscarf" -> JourneySprite.Headscarf
        "simple_shoes" -> JourneySprite.Shoes
        "gloves" -> JourneySprite.Gloves
        "rida" -> JourneySprite.Rida
        "dua_family" -> JourneySprite.DuaFamily
        "dua_heart" -> JourneySprite.DuaHeart
        "dua_door" -> JourneySprite.DuaDoor
        "dua_book" -> JourneySprite.DuaBook
        "basket_house" -> JourneySprite.BasketHouse
        "basket_heart" -> JourneySprite.BasketHeart
        "basket_hands" -> JourneySprite.BasketHands
        "cloak" -> JourneySprite.Cloak
        "zoo_camel" -> JourneySprite.ZooCamel
        "zoo_she_camel" -> JourneySprite.ZooSheCamel
        "zoo_elephant" -> JourneySprite.ZooElephant
        "zoo_horse" -> JourneySprite.ZooHorse
        "zoo_snake" -> JourneySprite.ZooSnake
        "zoo_cow" -> JourneySprite.ZooCow
        "zoo_ram" -> JourneySprite.ZooRam
        "zoo_sheep" -> JourneySprite.ZooSheep
        "zoo_donkey" -> JourneySprite.ZooDonkey
        "zoo_bee" -> JourneySprite.ZooBee
        "zoo_ant" -> JourneySprite.ZooAnt
        "zoo_spider" -> JourneySprite.ZooSpider
        "zoo_fly" -> JourneySprite.ZooFly
        "zoo_gnat" -> JourneySprite.ZooGnat
        "zoo_locust" -> JourneySprite.ZooLocust
        "zoo_hoopoe" -> JourneySprite.ZooHoopoe
        "zoo_crow" -> JourneySprite.ZooCrow
        "zoo_ababil" -> JourneySprite.ZooAbabil
        "zoo_quail" -> JourneySprite.ZooQuail
        "zoo_dog" -> JourneySprite.ZooDog
        "zoo_wolf" -> JourneySprite.ZooWolf
        "zoo_termite" -> JourneySprite.ZooTermite
        "sticker_camel" -> JourneySprite.ZooStickerCamel
        "sticker_she_camel_zoo" -> JourneySprite.ZooStickerSheCamel
        "sticker_elephant" -> JourneySprite.ZooStickerElephant
        "sticker_horse" -> JourneySprite.ZooStickerHorse
        "sticker_snake" -> JourneySprite.ZooStickerSnake
        "sticker_cow" -> JourneySprite.ZooStickerCow
        "sticker_ram" -> JourneySprite.ZooStickerRam
        "sticker_sheep" -> JourneySprite.ZooStickerSheep
        "sticker_donkey" -> JourneySprite.ZooStickerDonkey
        "sticker_bee" -> JourneySprite.ZooStickerBee
        "sticker_ant" -> JourneySprite.ZooStickerAnt
        "sticker_spider" -> JourneySprite.ZooStickerSpider
        "sticker_fly" -> JourneySprite.ZooStickerFly
        "sticker_gnat" -> JourneySprite.ZooStickerGnat
        "sticker_locust" -> JourneySprite.ZooStickerLocust
        "sticker_hoopoe" -> JourneySprite.ZooStickerHoopoe
        "sticker_crow" -> JourneySprite.ZooStickerCrow
        "sticker_ababil" -> JourneySprite.ZooStickerAbabil
        "sticker_quail" -> JourneySprite.ZooStickerQuail
        "sticker_dog" -> JourneySprite.ZooStickerDog
        "sticker_wolf" -> JourneySprite.ZooStickerWolf
        "sticker_termite" -> JourneySprite.ZooStickerTermite
        "cover_dune" -> JourneySprite.CoverDune
        "cover_rock" -> JourneySprite.CoverRock
        "cover_palm" -> JourneySprite.CoverPalm
        "cover_hay" -> JourneySprite.CoverHay
        "cover_fence" -> JourneySprite.CoverFence
        "cover_bush" -> JourneySprite.CoverBush
        "cover_flower" -> JourneySprite.CoverFlower
        "cover_grass" -> JourneySprite.CoverGrass
        "cover_branch" -> JourneySprite.CoverBranch
        "cover_leaf" -> JourneySprite.CoverLeaf
        "cover_cloud" -> JourneySprite.CoverCloud
        "cover_tree" -> JourneySprite.CoverTree
        "cover_cave" -> JourneySprite.CoverCave
        "cover_log" -> JourneySprite.CoverLog
        "zoo_trough" -> JourneySprite.ZooTrough
        "zoo_letter" -> JourneySprite.ZooLetter
        "people_marker" -> JourneySprite.PeopleMarker
        "sticker_lamp" -> JourneySprite.StickerLamp
        "sticker_bright_star" -> JourneySprite.StickerBrightStar
        "sticker_whale" -> JourneySprite.StickerWhale
        "sticker_mihrab" -> JourneySprite.StickerMihrab
        "sticker_scroll" -> JourneySprite.StickerScroll
        "sticker_cradle" -> JourneySprite.StickerCradle
        "sticker_quran" -> JourneySprite.StickerQuran
        "star_piece" -> JourneySprite.StarPiece
        "whale" -> JourneySprite.Whale
        "cradle" -> JourneySprite.Cradle
        "clay_bird" -> JourneySprite.ClayBird
        "sticker_spring" -> JourneySprite.StickerSpring
        "sticker_scales" -> JourneySprite.StickerScales
        "sticker_staff" -> JourneySprite.StickerStaff
        "sticker_two_stars" -> JourneySprite.StickerTwoStars
        "sticker_hourglass" -> JourneySprite.StickerHourglass
        "sticker_armour" -> JourneySprite.StickerArmour
        "sticker_crown" -> JourneySprite.StickerCrown
        "clay_cup" -> JourneySprite.ClayCup
        "scale_weight" -> JourneySprite.ScaleWeight
        "scale_weight_hollow" -> JourneySprite.ScaleWeightHollow
        "balance_scale" -> JourneySprite.BalanceScale
        "basket_marker" -> JourneySprite.BasketMarker
        "iron_ring" -> JourneySprite.IronRing
        "armour_frame" -> JourneySprite.ArmourFrame
        "ant" -> JourneySprite.Ant
        "ant_nest" -> JourneySprite.AntNest
        "palace" -> JourneySprite.Palace
        "staff" -> JourneySprite.Staff
        "spring" -> JourneySprite.Spring
        "sticker_cool_fire" -> JourneySprite.StickerCoolFire
        "sticker_lantern" -> JourneySprite.StickerLantern
        "sticker_kaaba" -> JourneySprite.StickerKaaba
        "sticker_dish" -> JourneySprite.StickerDish
        "sticker_family_tree" -> JourneySprite.StickerFamilyTree
        "sticker_well" -> JourneySprite.StickerWell
        "kaaba_stone" -> JourneySprite.KaabaStone
        "kaaba_frame" -> JourneySprite.KaabaFrame
        "dish_meat" -> JourneySprite.DishMeat
        "dish_bread" -> JourneySprite.DishBread
        "dish_water" -> JourneySprite.DishWater
        "guest_table" -> JourneySprite.GuestTable
        "leaf_name" -> JourneySprite.LeafName
        "grain_sack" -> JourneySprite.GrainSack
        "storehouse" -> JourneySprite.Storehouse
        "moon" -> JourneySprite.Moon
        "eleven_stars" -> JourneySprite.ElevenStars
        "sun" -> JourneySprite.Sun
        "sky_star" -> JourneySprite.SkyStar
        "lantern_marker" -> JourneySprite.Lantern
        "sticker_tree" -> JourneySprite.StickerTree
        "sticker_star_mountain" -> JourneySprite.StickerStarMountain
        "sticker_ark" -> JourneySprite.StickerArk
        "sticker_wind" -> JourneySprite.StickerWind
        "sticker_she_camel" -> JourneySprite.StickerSheCamel
        "wood_plank" -> JourneySprite.WoodPlank
        "ark_frame" -> JourneySprite.ArkFrame
        "ark" -> JourneySprite.Ark
        "pair_camels" -> JourneySprite.PairCamels
        "pair_sheep" -> JourneySprite.PairSheep
        "pair_lions" -> JourneySprite.PairLions
        "pair_birds" -> JourneySprite.PairBirds
        "pair_elephants" -> JourneySprite.PairElephants
        "water_bucket" -> JourneySprite.WaterBucket
        "she_camel" -> JourneySprite.SheCamel
        "trail_sign" -> JourneySprite.TrailSign
        "footsteps" -> JourneySprite.Footsteps
        "pond" -> JourneySprite.Pond
        "tall_pillars" -> JourneySprite.TallPillars
        "tower" -> JourneySprite.Tower
        "rock_homes" -> JourneySprite.RockHomes
        "palm_tree" -> JourneySprite.PalmTree
        "round_tree" -> JourneySprite.RoundTree
        "kaaba" -> JourneySprite.Kaaba
        "bird_flock" -> JourneySprite.BirdFlock
        "makkan_house" -> JourneySprite.MakkanHouse
        "message_light" -> JourneySprite.MessageLight
        "three_lamps" -> JourneySprite.ThreeLamps
        "cave" -> JourneySprite.Cave
        "food_bundle" -> JourneySprite.FoodBundle
        "kind_home" -> JourneySprite.KindHome
        "quran_stand" -> JourneySprite.QuranStand
        "sheep" -> JourneySprite.Sheep
        "bedouin_tent" -> JourneySprite.BedouinTent
        "cloth_bundle" -> JourneySprite.ClothBundle
        "spice_sack" -> JourneySprite.SpiceSack
        "date_basket" -> JourneySprite.DateBasket
        "camel_caravan" -> JourneySprite.CamelCaravan
        "tribe_banner" -> JourneySprite.TribeBanner
        "small_boat" -> JourneySprite.SmallBoat
        "river_boat" -> JourneySprite.RiverBoat
        "river_dock" -> JourneySprite.RiverDock
        "mud_brick" -> JourneySprite.MudBrick
        "palm_trunk" -> JourneySprite.PalmTrunk
        "prayer_fajr" -> JourneySprite.PrayerFajr
        "prayer_dhuhr" -> JourneySprite.PrayerDhuhr
        "prayer_asr" -> JourneySprite.PrayerAsr
        "prayer_maghrib" -> JourneySprite.PrayerMaghrib
        "prayer_isha" -> JourneySprite.PrayerIsha
        else -> null
    }
    if (drawn != null) return drawSprite(drawn, box)
    val w = box.width
    val h = box.height
    drawRoundRect(Color.White, Offset(box.left + w * 0.08f, box.top + h * 0.08f), Size(w * 0.84f, h * 0.84f), CornerRadius(minOf(w, h) * 0.2f))
    val colour = tokenColours[name.sumOf { it.code } % tokenColours.size]
    drawCircle(colour, minOf(w, h) * 0.24f, box.center)
    drawCircle(Color.White.copy(alpha = 0.35f), minOf(w, h) * 0.08f, Offset(box.center.x + w * 0.08f, box.center.y - h * 0.08f))
}

/** Where a dress slot's item sits on a figure, as fractions of the figure's box. */
internal fun figureSlot(slot: String): Pair<Float, Float> = when (slot) {
    "head" -> 0.5f to 0.14f
    "shoulders" -> 0.5f to 0.38f
    "body" -> 0.5f to 0.55f
    "waist" -> 0.5f to 0.68f
    "feet" -> 0.5f to 0.95f
    else -> 0.5f to 0.5f
}

/**
 * Draws the placeholder figure called [name] ("man", "woman", "man_ihram", "woman_ihram") in
 * [box], which is twice as tall as it is wide, wearing the dress slots in [worn]. Faceless: a
 * rounded head and body, nothing on the face. The "_ihram" figures come fully dressed.
 */
internal fun DrawScope.drawFigure(name: String, worn: Set<String>, box: Rect) {
    val woman = name.startsWith("woman")
    val on = if (name.endsWith("_ihram")) (if (woman) setOf("body", "head", "feet") else setOf("waist", "shoulders", "feet")) else worn
    // The bundled pictures: the figure, then what it wears laid over it, each the figure's size
    val who = if (woman) "woman" else "man"
    SpriteImages.file("hajj_figure_$who")?.let { figure ->
        drawFitted(figure, box)
        listOf("feet", "waist", "body", "shoulders", "head").filter { it in on }.forEach { slot ->
            SpriteImages.file("hajj_wear_${who}_$slot")?.let { drawFitted(it, box) }
        }
        return
    }
    val w = box.width
    val h = box.height
    fun at(x: Float, y: Float) = Offset(box.left + w * x, box.top + h * y)
    fun rect(x: Float, y: Float, rw: Float, rh: Float, color: Color, corner: Float = 0.5f) =
        drawRoundRect(color, at(x, y), Size(w * rw, h * rh), CornerRadius(minOf(w * rw, h * rh) * corner))
    val body = if (woman) figureWomanBody else figureManBody

    // Legs and feet
    rect(0.33f, 0.7f, 0.14f, 0.27f, figureSkin)
    rect(0.53f, 0.7f, 0.14f, 0.27f, figureSkin)
    if ("feet" in on) {
        val shoe = if (woman) figureScarf else spriteWood
        rect(0.27f, 0.94f, 0.22f, 0.05f, shoe)
        rect(0.51f, 0.94f, 0.22f, 0.05f, shoe)
    }
    // Arms, then the body over them
    rect(0.1f, 0.3f, 0.16f, 0.32f, body)
    rect(0.74f, 0.3f, 0.16f, 0.32f, body)
    rect(0.24f, 0.27f, 0.52f, 0.48f, body, corner = 0.3f)
    if ("waist" in on) {
        // Izar: white wrap from the waist down, one fold line
        rect(0.2f, 0.5f, 0.6f, 0.38f, Color.White, corner = 0.18f)
        rect(0.2f, 0.56f, 0.6f, 0.015f, spriteFold, corner = 0f)
    }
    if ("body" in on) {
        // Long dress: covers arms and body down to the ankles
        rect(0.1f, 0.3f, 0.16f, 0.32f, figureDress)
        rect(0.74f, 0.3f, 0.16f, 0.32f, figureDress)
        rect(0.2f, 0.27f, 0.6f, 0.66f, figureDress, corner = 0.22f)
    }
    if ("shoulders" in on) {
        // Rida: white drape over shoulders and upper arms
        rect(0.08f, 0.27f, 0.84f, 0.24f, Color.White, corner = 0.35f)
        rect(0.08f, 0.44f, 0.84f, 0.015f, spriteFold, corner = 0f)
    }
    // Head; a headscarf goes round it and down to the shoulders, leaving the face area blank
    val head = at(0.5f, 0.14f)
    if ("head" in on) {
        drawCircle(figureScarf, w * 0.27f, head)
        rect(0.24f, 0.18f, 0.52f, 0.16f, figureScarf, corner = 0.4f)
        drawCircle(figureSkin, w * 0.17f, Offset(head.x, head.y + w * 0.02f))
    } else {
        drawCircle(figureSkin, w * 0.22f, head)
    }
}

/** The backdrop name that makes a drag step a building step: the masjid goes up as its pieces are delivered */
internal const val BUILD_MASJID = "masjid_build"
/** The backdrop name that joins a drag step's targets with branches, each to the nearest target on its left */
internal const val BRANCHES = "family_branches"
/** A drag step's backdrop: flood water under the target, which floats higher with every piece it takes */
internal const val FLOOD = "flood"

/**
 * The first masjid going up, to fill [box]: a pale outline of the whole building, then a mud-brick
 * wall that rises half a course for every one of [bricks] (of [ofBricks]), a palm-trunk pillar for
 * each of [trunks] (of [ofTrunks]), lit arched windows once the walls are whole, and a roof of
 * palm thatch and fronds once the pillars are up. The same numbers as iOS.
 */
internal fun DrawScope.drawMasjidBuild(bricks: Int, ofBricks: Int, trunks: Int, ofTrunks: Int, box: Rect) {
    // Made of its bundled pictures when they are all there; the shapes below are for when one is missing
    if (drawMasjidPictures(bricks, ofBricks, trunks, ofTrunks, box)) return
    val w = box.width
    val h = box.height
    fun rect(x: Float, y: Float, rw: Float, rh: Float, color: Color, corner: Float = 0f) =
        drawRoundRect(color, Offset(box.left + w * x, box.top + h * y), Size(w * rw, h * rh), CornerRadius(h * corner))
    fun oval(x: Float, y: Float, rw: Float, rh: Float, color: Color) = drawOval(color, Offset(box.left + w * x, box.top + h * y), Size(w * rw, h * rh))
    fun poly(color: Color, vararg points: Pair<Float, Float>) = drawPath(
        Path().apply {
            points.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(box.left + w * x, box.top + h * y) else lineTo(box.left + w * x, box.top + h * y) }
            close()
        },
        color
    )
    /** A pointed arch standing on the bottom of its box */
    fun arch(x: Float, y: Float, aw: Float, ah: Float, color: Color) =
        poly(color, x to y + ah, x to y + ah * 0.35f, x + aw / 2 to y, x + aw to y + ah * 0.35f, x + aw to y + ah)
    val ghost = Color.White.copy(alpha = 0.4f)

    oval(0.02f, 0.88f, 0.96f, 0.12f, Color.Black.copy(alpha = 0.12f))
    rect(0.1f, 0.36f, 0.8f, 0.56f, ghost, 0.02f)
    // The wall: two bricks to a course, from the ground up
    val courses = (maxOf(ofBricks, 1) + 1) / 2
    val course = 0.56f / courses
    for (i in 0 until minOf(bricks, ofBricks)) {
        val row = i / 2
        val x = if (i % 2 == 0) 0.1f else 0.5f
        val y = 0.92f - course * (row + 1)
        rect(x, y, 0.4f, course, Color(0xFFC8A06A))
        rect(x, y, 0.4f, course * 0.2f, Color(0xFFD9B77E))
        val joint = if (row % 2 == 0) 0.13f else 0.2f
        rect(x + joint, y, 0.008f, course, Color(0xFFA9824F))
        rect(x + joint + 0.14f, y, 0.008f, course, Color(0xFFA9824F))
    }
    arch(0.43f, 0.54f, 0.14f, 0.38f, if (bricks > 0) Color(0xFF7A4526) else ghost)
    if (bricks >= ofBricks) {
        arch(0.19f, 0.48f, 0.1f, 0.22f, Color(0xFFF6C445))
        arch(0.71f, 0.48f, 0.1f, 0.22f, Color(0xFFF6C445))
    }
    for (i in 0 until ofTrunks) {
        val x = 0.12f + if (ofTrunks > 1) 0.71f * i / (ofTrunks - 1) else 0.355f
        if (i < trunks) {
            rect(x, 0.3f, 0.05f, 0.62f, Color(0xFFB07A4A), 0.02f)
            listOf(0.44f, 0.6f, 0.76f).forEach { rect(x, it, 0.05f, 0.02f, Color(0xFF8F5F36)) }
        } else rect(x, 0.3f, 0.05f, 0.62f, ghost, 0.02f)
    }
    if (trunks >= ofTrunks) {
        for (k in 0..5) oval(0.05f + 0.15f * k, 0.11f, 0.17f, 0.14f, if (k % 2 == 0) Color(0xFF3FA45B) else Color(0xFF4CB868))
        poly(Color(0xFFC9A56A), 0.02f to 0.36f, 0.1f to 0.2f, 0.9f to 0.2f, 0.98f to 0.36f)
        rect(0.06f, 0.32f, 0.88f, 0.04f, Color(0xFFA9824F))
    } else poly(ghost, 0.02f to 0.36f, 0.1f to 0.2f, 0.9f to 0.2f, 0.98f to 0.36f)
}

// ---------------------------------------------------------------------------------------------
// Toys: a drag step's target that changes with every piece it takes
// ---------------------------------------------------------------------------------------------

/** The drag backdrops that make the step's target a toy, drawn by [drawDragToy] in place of its sprite */
internal val DRAG_TOYS = setOf("scales", "chain", "anthill", "kaaba_build", "camel_drink", "storehouse_fill", "cup_fill", "star_rise")

/**
 * A toy target in [box]. [got] of [wanted] pieces are in; [share] is the same as a fraction, eased
 * as each piece arrives, so the toy moves.
 * - "scales": a balance with goods in its left pan. It hangs down on the left and comes level as the weights go into the right pan.
 * - "chain": a mail shirt. Each ring links to the last across its chest, and the shirt turns from pale to steel.
 * - "anthill": an ant hill. Each ant walks in from the left, shrinking, and goes in at the door.
 * - "kaaba_build": the Kaaba goes up a row of stones at a time; with the last row its black cloth, gold band and door appear.
 * - "camel_drink": the she-camel beside a trough, which fills with water a bucket at a time.
 * - "storehouse_fill": the storehouse, with the grain rising in its doorway.
 * - "cup_fill": the spring, with a stream running into a cup that fills.
 * - "star_rise": the patch of night sky; the new star rises into it and glows.
 * The same on iOS (drawDragToy).
 */
internal fun DrawScope.drawDragToy(toy: String, got: Int, wanted: Int, share: Float, box: Rect) {
    // Made of its bundled pictures when they are all there; the shapes below are for when one is missing
    if (drawToyPictures(toy, got, wanted, share, box)) return
    val w = box.width
    val h = box.height
    fun p(x: Float, y: Float) = Offset(box.left + w * x, box.top + h * y)
    fun oval(x: Float, y: Float, rw: Float, rh: Float, color: Color) = drawOval(color, p(x, y), Size(w * rw, h * rh))
    fun rect(x: Float, y: Float, rw: Float, rh: Float, color: Color, corner: Float = 0f) =
        drawRoundRect(color, p(x, y), Size(w * rw, h * rh), CornerRadius(w * corner))
    fun poly(color: Color, vararg points: Pair<Float, Float>) = drawPath(
        Path().apply { points.forEachIndexed { i, (x, y) -> p(x, y).let { if (i == 0) moveTo(it.x, it.y) else lineTo(it.x, it.y) } }; close() }, color
    )
    val wood = Color(0xFF8F5F36)
    val gold = Color(0xFFE8B33A)
    val dark = Color(0xFF3A2A22)
    when (toy) {
        "scales" -> {
            rect(0.3f, 0.86f, 0.4f, 0.07f, wood, 0.03f)
            rect(0.47f, 0.2f, 0.06f, 0.68f, wood, 0.02f)
            // The left end hangs low until the weights balance the goods
            val tilt = (1f - share) * 0.26f
            val pivot = p(0.5f, 0.22f)
            val arm = w * 0.36f
            val left = pivot + Offset(-arm * kotlin.math.cos(tilt), arm * kotlin.math.sin(tilt))
            val right = pivot + Offset(arm * kotlin.math.cos(tilt), -arm * kotlin.math.sin(tilt))
            drawLine(Color(0xFFB07A4A), left, right, strokeWidth = h * 0.05f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawCircle(gold, w * 0.06f, pivot)
            listOf(left to true, right to false).forEach { (end, goods) ->
                val drop = h * 0.3f
                val pan = w * 0.3f
                listOf(-1f, 1f).forEach { side -> drawLine(Color(0xFF6E4526), end, end + Offset(side * pan * 0.42f, drop), strokeWidth = w * 0.012f) }
                if (goods) {
                    drawOval(Color(0xFFC9A56A), Offset(end.x - w * 0.1f, end.y + drop - h * 0.19f), Size(w * 0.2f, h * 0.21f))
                    drawOval(Color(0xFFD9B77E), Offset(end.x - w * 0.09f, end.y + drop - h * 0.19f), Size(w * 0.18f, h * 0.19f))
                } else repeat(got) { k ->
                    val cx = end.x + (k - (got - 1) / 2f) * w * 0.085f
                    drawRoundRect(Color(0xFF6B7280), Offset(cx - w * 0.035f, end.y + drop - h * 0.12f), Size(w * 0.07f, h * 0.13f), CornerRadius(w * 0.015f))
                    drawCircle(Color(0xFF6B7280), w * 0.022f, Offset(cx, end.y + drop - h * 0.135f))
                }
                drawOval(gold, Offset(end.x - pan / 2f, end.y + drop - h * 0.03f), Size(pan, h * 0.1f))
            }
        }
        "chain" -> {
            val shirt = arrayOf(0.3f to 0.16f, 0.42f to 0.16f, 0.5f to 0.24f, 0.58f to 0.16f, 0.7f to 0.16f, 0.92f to 0.36f, 0.8f to 0.5f, 0.72f to 0.44f, 0.72f to 0.88f, 0.28f to 0.88f, 0.28f to 0.44f, 0.2f to 0.5f, 0.08f to 0.36f)
            poly(Color(0xFFD5D9E0), *shirt)
            poly(Color(0xFF8D939B).copy(alpha = share.coerceIn(0f, 1f)), *shirt)
            // The rings, three to a row, each overlapping the last so they read as linked
            val rows = (wanted + 2) / 3
            repeat(got) { k ->
                val centre = p(0.36f + 0.14f * (k % 3), 0.5f + 0.15f * (k / 3) - 0.075f * (rows - 1))
                drawCircle(Color(0xFF4A4F5A), w * 0.085f, centre, style = Stroke(w * 0.034f))
                drawCircle(Color(0xFFB4BCC6), w * 0.085f, centre, style = Stroke(w * 0.012f))
            }
        }
        "anthill" -> {
            poly(Color(0xFFB58A45), 0.06f to 0.92f, 0.3f to 0.46f, 0.5f to 0.32f, 0.7f to 0.46f, 0.94f to 0.92f)
            poly(Color(0xFFD09A55), 0.5f to 0.32f, 0.7f to 0.46f, 0.94f to 0.92f, 0.6f to 0.92f)
            oval(0.41f, 0.56f, 0.18f, 0.16f, dark)
            // The ant that has just been dropped walks in from the left and goes in at the door
            val along = share * wanted - (got - 1)
            if (got > 0 && along < 0.98f) {
                val t = along.coerceIn(0f, 1f)
                val at = p(-0.3f + 0.8f * t, 0.9f - 0.26f * t)
                val u = w * 0.05f * (1f - 0.45f * t)
                val step = kotlin.math.sin(t * 40f) * u * 0.5f
                listOf(-1f, 0f, 1f).forEach { leg -> drawLine(dark, Offset(at.x + leg * u * 0.8f, at.y), Offset(at.x + leg * u * 0.8f + step * (if (leg == 0f) -1f else 1f), at.y + u * 1.1f), strokeWidth = u * 0.22f) }
                drawOval(dark, Offset(at.x - u * 2.2f, at.y - u * 0.8f), Size(u * 1.9f, u * 1.5f))
                drawOval(dark, Offset(at.x - u * 0.6f, at.y - u * 0.55f), Size(u * 1.2f, u * 1.1f))
                drawOval(dark, Offset(at.x + u * 0.5f, at.y - u * 0.7f), Size(u * 1.4f, u * 1.3f))
            }
        }
        "camel_drink" -> {
            drawSprite(JourneySprite.SheCamel, Rect(p(0f, 0.02f), Size(w * 0.74f, h * 0.74f)))
            rect(0.56f, 0.72f, 0.42f, 0.2f, wood, 0.03f)
            rect(0.59f, 0.75f, 0.36f, 0.14f, Color(0xFF5E3D22), 0.02f)
            val level = 0.14f * share.coerceIn(0f, 1f)
            if (level > 0f) {
                rect(0.59f, 0.89f - level, 0.36f, level, Color(0xFF7FA6EE), 0.02f)
                rect(0.63f, 0.895f - level, 0.12f, 0.012f, Color(0xFFB7CEF6), 0.006f)
            }
        }
        "storehouse_fill" -> {
            drawSprite(JourneySprite.Storehouse, box)
            poly(Color(0xFF5E3D22), 0.34f to 0.92f, 0.34f to 0.6f, 0.5f to 0.48f, 0.66f to 0.6f, 0.66f to 0.92f)
            val level = 0.32f * share.coerceIn(0f, 1f)
            if (level > 0f) {
                oval(0.35f, 0.92f - level - 0.04f, 0.3f, 0.08f, gold)
                rect(0.35f, 0.92f - level, 0.3f, level, gold)
                oval(0.4f, 0.92f - level - 0.02f, 0.1f, 0.03f, Color(0xFFF6D77A))
            }
        }
        "cup_fill" -> {
            drawSprite(JourneySprite.Spring, Rect(p(0f, 0.04f), Size(w * 0.62f, h * 0.62f)))
            val full = share.coerceIn(0f, 1f)
            // While it fills, a stream runs from the spring into the cup
            if (full > 0f && full < 1f) drawLine(Color(0xFF7FA6EE), p(0.36f, 0.34f), p(0.74f, 0.58f), strokeWidth = w * 0.035f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            poly(Color(0xFFA9824F), 0.54f to 0.5f, 0.92f to 0.5f, 0.85f to 0.94f, 0.61f to 0.94f)
            poly(Color(0xFFC8A06A), 0.57f to 0.53f, 0.89f to 0.53f, 0.83f to 0.91f, 0.63f to 0.91f)
            val level = 0.34f * full
            if (level > 0f) {
                rect(0.64f, 0.9f - level, 0.18f, level, Color(0xFF7FA6EE))
                oval(0.62f, 0.9f - level - 0.025f, 0.22f, 0.05f, Color(0xFFB7CEF6))
            }
        }
        "star_rise" -> {
            drawSprite(JourneySprite.ElevenStars, box)
            val up = share.coerceIn(0f, 1f)
            if (up > 0f) {
                val centre = p(0.5f, 1.05f - 0.55f * up)
                val r = w * (0.1f + 0.1f * up)
                drawCircle(Color(0xFFFFF6DC).copy(alpha = 0.45f * up), r * 1.7f, centre)
                drawSprite(JourneySprite.Star, Rect(Offset(centre.x - r, centre.y - r), Size(r * 2f, r * 2f)))
            }
        }
        "kaaba_build" -> {
            val rows = wanted.coerceAtLeast(1)
            val top = 0.14f
            val tall = 0.74f
            rect(0.1f, 0.87f, 0.8f, 0.06f, Color(0xFFD5D9E0), 0.03f)
            rect(0.16f, top, 0.68f, tall, Color(0xFFE9EEF5), 0.02f)
            val row = tall / rows
            repeat(got.coerceAtMost(rows)) { k ->
                val y = top + tall - (k + 1) * row
                rect(0.16f, y, 0.68f, row, Color(0xFF8D939B))
                rect(0.16f, y, 0.68f, row * 0.28f, Color(0xFFA7ADB5))
                // Joints, staggered row by row
                val shift = if (k % 2 == 0) 0f else 0.085f
                listOf(0.17f, 0.34f, 0.51f).forEach { x -> rect(0.16f + x + shift, y, 0.008f, row, Color(0xFF7F858D)) }
            }
            // With the last row, the cloth, the band and the door
            val cloth = ((share - (rows - 1f) / rows) * rows).coerceIn(0f, 1f)
            if (got >= rows && cloth > 0f) {
                rect(0.16f, top, 0.68f, tall, Color(0xFF232733).copy(alpha = cloth), 0.02f)
                rect(0.16f, top + tall * 0.24f, 0.68f, tall * 0.1f, gold.copy(alpha = cloth))
                rect(0.56f, top + tall * 0.55f, 0.17f, tall * 0.45f, gold.copy(alpha = cloth), 0.02f)
            }
        }
    }
}
