package com.alifba.alifba.presenation.activities.journey

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * The "sail" step: the Seerah river. It is one river all the way: the same river is drawn in
 * every step of the journey (see [drawRiverside]), with the boat moored at the near dock. In this
 * step the child drags the boat along it to the next dock, and a badge on the boat counts the age
 * up from the step's fromAge to its toAge. When the boat arrives, the whole riverside slides to
 * the left until that dock is where the first one was, so the boat is at the start again and
 * the next dock is ahead: the journey carries on down the same river.
 *
 * How it counts, the same on iOS (JourneySail.swift), and the same idea as the sa'i line:
 * - Each drag event adds how far the finger moved to the right, as a share of the way between
 *   the docks. The boat follows the river's bends by itself.
 * - Only movement toward the next dock counts. Movement the other way adds nothing and, once it
 *   adds up to [SAIL_WRONG_WAY] of the way, shows a gentle arrow.
 * - It doesn't matter where on the screen the finger is, and it needn't be one unbroken drag.
 * - Reaching the dock: a splash, the slide, then the step is done.
 */
private const val SAIL_WRONG_WAY = 0.15f
/** How long the splash plays before the riverside slides, and how long the slide takes */
private const val SPLASH_MS = 450L
private const val SLIDE_MS = 1100
private val riverWater = Color(0xFF7FA6EE)
private val riverLight = Color(0xFFB7CEF6)

/** Where the boat is moored across the screen, and how far on the next dock is. The riverside repeats every [DOCK_GAP], so sliding it by one gap brings it back to the same picture. */
internal const val DOCK_FROM = 0.14f
private const val DOCK_GAP = 0.72f
/** Where the river runs down the scene image, how far it swings and how wide it is, as shares of the image's height */
private const val RIVER_Y = 0.4f
private const val RIVER_SWING = 0.03f
private const val RIVER_WIDTH = 0.11f
/** How wide a trail is, as a share of the image's height */
private const val TRAIL_WIDTH = 0.075f
/** The boat and a dock, as shares of the scene image's height */
private const val BOAT_SIZE = 0.2f
private const val DOCK_SIZE = 0.13f
/** The walker's footsteps on a trail, as a share of the scene image's height */
private const val FOOT_SIZE = 0.13f
private val trailEdge = Color(0x2E5E3D22)
private val trailSand = Color(0xFFF4E7C6)

/** How far down the scene image the middle of the river is, [x] along it (in screen widths from the first dock's screen). One bend per dock gap. */
private fun riverY(x: Float): Float = RIVER_Y + RIVER_SWING * sin((x - DOCK_FROM) / DOCK_GAP * 2f * PI.toFloat())

/** In a diorama the ground is the lower half of the picture: the way runs this much lower, and things in the sky travel this far above it */
private const val DIORAMA_WAY = 0.2f
private const val DIORAMA_HORIZON = 0.5f
/** A river journey seen from the side keeps its river where it always was, with the near bank's room below it: only the top of the picture is sky */
private const val RIVER_HORIZON = 0.3f
private const val AIR_LIFT = 0.3f
/** How far down the picture the way is at [x]: the river or track, lower in a [diorama], and lifted into the sky for travel through the [air]. */
private fun wayY(x: Float, diorama: Boolean, air: Boolean = false): Float =
    riverY(x) + (if (diorama) DIORAMA_WAY else 0f) - (if (air) AIR_LIFT else 0f)

/** How the child travels on a walk step with a mode: what moves, and whether it goes by "water" or through the "air". The same table on iOS. */
internal class Travel(val sprite: JourneySprite, val way: String) {
    val air: Boolean get() = way == "air"
}
internal fun travelOf(mode: String): Travel? = when (mode) {
    "ark" -> Travel(JourneySprite.Ark, "water")
    "basket" -> Travel(JourneySprite.BasketMarker, "water")
    "whale" -> Travel(JourneySprite.Whale, "water")
    "wind" -> Travel(JourneySprite.StickerWind, "air")
    "star" -> Travel(JourneySprite.SkyStar, "air")
    "birds" -> Travel(JourneySprite.BirdFlock, "air")
    // On the track itself, in place of the walker
    "lantern" -> Travel(JourneySprite.Lantern, "")
    "caravan" -> Travel(JourneySprite.CamelCaravan, "")
    else -> null
}

/**
 * [ages] is the age the badge counts from and to, or null for no badge. [trail] makes it the walk
 * step: a dotted trail in place of the river, signposts for docks and footsteps for the boat.
 * [land] is the land of the stop the boat is sailing to, and [fromLand] the land it is leaving (the same one, for a sail within a stop).
 */
@Composable
internal fun SailStep(
    ages: Pair<Int, Int>?, trail: Boolean, done: Boolean, land: String, fromLand: String, alifbaFont: FontFamily, onArrive: () -> Unit,
    /** The side view in layers, and how the child travels in place of walking (see [travelOf]) */
    diorama: Boolean = false, mode: String = ""
) {
    val travel = travelOf(mode)
    val air = travel?.air == true
    // Travel that keeps to the ground goes over sand where the journey has a river
    val way = travel?.way?.let { if (it.isEmpty() && !trail) "sand" else it }.orEmpty()
    val feedback = rememberStepFeedback()
    val hint = rememberIdleHint()
    val scope = rememberCoroutineScope()
    /** How far the boat is from its dock to the next, 0 to 1 */
    var sailed by remember { mutableFloatStateOf(if (done) 1f else 0f) }
    var arrived by remember { mutableStateOf(done) }
    /** How far the riverside has slid to the left, in screen widths: 0, then one dock gap after arriving */
    val slide = remember { Animatable(if (done) DOCK_GAP else 0f) }
    var wrongWay by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
    var splash by remember { mutableIntStateOf(0) }
    val currentOnArrive by rememberUpdatedState(onArrive)

    LaunchedEffect(wrongWay) {
        if (wrongWay) {
            delay(1500)
            wrongWay = false
        }
    }

    InteractionScene { width, height ->
        // The scene image is as wide as the screen and centred vertically (see SceneFrame)
        val imageHeight = width * 9f / 16f
        val imageTop = (height - imageHeight) / 2
        // Places along the river, in screen widths; on screen they sit [slide] further left
        val to = DOCK_FROM + DOCK_GAP
        val at = DOCK_FROM + DOCK_GAP * sailed
        fun x(f: Float): Dp = width * (f - slide.value)
        fun y(f: Float): Dp = imageTop + imageHeight * wayY(f, diorama && trail, air)
        val boat = imageHeight * BOAT_SIZE
        val density = LocalDensity.current
        val span = with(density) { (width * DOCK_GAP).toPx() }.coerceAtLeast(1f)
        val age = ages?.let { (from, to) -> from + ((to - from) * sailed).toInt() }
        // An ark, basket or whale is as big as the boat and sits on the water; a star or the wind is a little bigger than the walker
        val marker = when {
            travel != null -> if (travel.way == "water") boat else imageHeight * FOOT_SIZE * 1.25f
            trail -> imageHeight * FOOT_SIZE
            else -> boat
        }
        val markerUp = when {
            travel != null -> if (travel.way == "water") marker * 0.72f else marker / 2
            trail -> marker / 2
            else -> marker * 0.72f
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(span) {
                    var backward = 0f
                    detectDragGestures(
                        onDragStart = { hint.poke(); dragging = true; backward = 0f },
                        onDragEnd = { dragging = false; hint.poke() },
                        onDragCancel = { dragging = false; hint.poke() },
                        onDrag = { _, delta ->
                            if (arrived) return@detectDragGestures
                            val move = delta.x / span
                            if (move > 0f) {
                                backward = 0f
                                wrongWay = false
                                sailed = (sailed + move).coerceAtMost(1f)
                                if (sailed >= 1f) {
                                    arrived = true
                                    splash += 1
                                    feedback.play(if (trail) JourneyEffect.Twinkle else JourneyEffect.Pour)
                                    scope.launch {
                                        delay(SPLASH_MS)
                                        // The riverside slides left: this dock becomes the start
                                        slide.animateTo(DOCK_GAP, tween(SLIDE_MS, easing = FastOutSlowInEasing))
                                        currentOnArrive()
                                    }
                                }
                            } else {
                                backward -= move
                                if (backward > SAIL_WRONG_WAY) wrongWay = true
                            }
                        }
                    )
                }
        ) {
            // The riverside itself, so it can slide, and the way sailed so far in gold
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRiverside(imageTop.toPx(), imageHeight.toPx(), slide.value, boatAt = null, land = land, fromLand = fromLand, trail = trail, diorama = diorama, way = way, moving = true)
                if (sailed > 0f) {
                    val wake = Path().apply {
                        val steps = 40
                        for (i in 0..steps) {
                            val f = DOCK_FROM + (at - DOCK_FROM) * i / steps
                            if (i == 0) moveTo(x(f).toPx(), y(f).toPx()) else lineTo(x(f).toPx(), y(f).toPx())
                        }
                    }
                    drawPath(wake, interactionGold, style = Stroke(5.dp.toPx(), cap = StrokeCap.Round))
                }
            }

            // The boat, drawn exactly as the scene draws it moored, with the age above it
            SpriteView(travel?.sprite ?: if (trail) JourneySprite.Footsteps else JourneySprite.RiverBoat, marker, marker, Modifier.offset(x = x(at) - marker / 2, y = y(at) - markerUp))
            if (ages != null) Box(
                modifier = Modifier.offset(x = x(at) - 80.dp, y = y(at) - boat * 0.72f - 30.dp).width(160.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (arrived || ages.first == ages.second) "Age ${ages.second}" else "Age $age → ${ages.second}",
                    fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = interactionInk, maxLines = 1,
                    modifier = Modifier
                        .shadow(3.dp, CircleShape)
                        .background(Color.White, CircleShape)
                        .border(2.dp, interactionGold, CircleShape)
                        .padding(horizontal = 12.dp, vertical = 3.dp)
                )
            }

            EffectBurst(if (trail) JourneyEffect.Twinkle else JourneyEffect.Pour, x(to), y(to), splash)

            // Wrong way: a gentle arrow pointing downstream
            if (wrongWay && !arrived) {
                val middle = DOCK_FROM + DOCK_GAP / 2
                Icon(
                    Icons.Rounded.ArrowUpward, contentDescription = "Go the other way", tint = interactionBlue,
                    modifier = Modifier
                        .offset(x = x(middle) - 30.dp, y = y(middle) + imageHeight * RIVER_WIDTH / 2 + 8.dp)
                        .size(60.dp)
                        .shadow(4.dp, CircleShape)
                        .background(Color.White, CircleShape)
                        .rotate(90f)
                )
            }

            // Idle hint: the hand slides from the boat to the next dock
            if (hint.visible && !dragging && !arrived) TravelHint(x(at), y(at), x(to), y(to))
        }
    }
}

// ---------------------------------------------------------------------------------------------
// The riverside: the Seerah journey's stand-in scene
// ---------------------------------------------------------------------------------------------

private val riverSandBank = Color(0xFFDCCB95)
private val riverGreenBank = Color(0xFF9CCB7E)
private val nightShade = Color(0xFF1F2A52)
/** How far either side of the place where the land changes the two lands blend, in screen widths */
private const val LAND_BLEND = 0.09f

/** Something standing on the far bank: x as a share of a stretch, y (its foot) and size as shares of the scene image's height */
private class RiverDecor(val sprite: JourneySprite, val x: Float, val y: Float, val size: Float)

/**
 * The land the river runs through at a stop: its ground, the broad patches on it, the strip at
 * the water's edge, its tufts and rocks, its flowers (none on dry land), how dark the night is,
 * and what stands on the far bank. A stop names its land in the content ("land"); the same
 * lands, colours and places as iOS.
 */
private class RiverLand(
    val ground: Color, val patch: Color, val bank: Color, val blade: Color, val rock: Color, val rockLight: Color,
    val flower: Color? = null, val shade: Float = 0f, val decor: List<RiverDecor> = emptyList(),
    /** The colour of a trail's track across this land */
    val track: Color = trailSand,
    /** The sky over it in a diorama. Null: day, dusk or night by how dark the land is. */
    val sky: Color? = null
)

private val valleyDecor = listOf(
    RiverDecor(JourneySprite.RockHill, 0.3f, 0.27f, 0.2f), RiverDecor(JourneySprite.MakkanHouse, 0.56f, 0.26f, 0.13f),
    RiverDecor(JourneySprite.MakkanHouse, 0.68f, 0.27f, 0.1f), RiverDecor(JourneySprite.RockHill, 0.9f, 0.26f, 0.15f)
)
/** Grass and flowers: a journey that names no land */
private val landMeadow = RiverLand(Color(0xFFA8D88A), Color(0xFF97CD7A), riverSandBank, Color(0xFF5FAE57), Color(0xFFA7ADB5), Color(0xFFC6CBD2), flower = Color(0xFFF6C445))
/** Makkah: sand, rocky hills and flat-roofed houses, green only at the water's edge */
private val landValley = RiverLand(Color(0xFFE6CF9C), Color(0xFFD9BE85), riverGreenBank, Color(0xFF8FA65A), Color(0xFF9A958C), Color(0xFFB8B3AA), decor = valleyDecor)
/** Makkah by night */
private val landNight = RiverLand(Color(0xFFE6CF9C), Color(0xFFD9BE85), riverGreenBank, Color(0xFF8FA65A), Color(0xFF9A958C), Color(0xFFB8B3AA), shade = 0.45f, decor = valleyDecor)
/** Open desert: pale dunes and tents */
private val landDesert = RiverLand(
    Color(0xFFF0DFB4), Color(0xFFF7EBCB), riverGreenBank, Color(0xFFA89A5A), Color(0xFFC9A56A), Color(0xFFD9B77E),
    decor = listOf(RiverDecor(JourneySprite.BedouinTent, 0.32f, 0.27f, 0.13f), RiverDecor(JourneySprite.BedouinTent, 0.45f, 0.26f, 0.09f), RiverDecor(JourneySprite.RockHill, 0.84f, 0.26f, 0.12f))
)
/** The mountain of the cave: darker rock and a cave mouth */
private val landMountain = RiverLand(
    Color(0xFFCDBE9E), Color(0xFFB9AA8C), riverGreenBank, Color(0xFF7F8F56), Color(0xFF7F7A72), Color(0xFF9A958C),
    decor = listOf(RiverDecor(JourneySprite.RockHill, 0.16f, 0.27f, 0.2f), RiverDecor(JourneySprite.Cave, 0.5f, 0.28f, 0.24f), RiverDecor(JourneySprite.RockHill, 0.82f, 0.27f, 0.18f))
)
/** Green country: deep grass, trees and pink flowers */
private val landGreen = RiverLand(
    Color(0xFF9BD27C), Color(0xFF86C46A), riverSandBank, Color(0xFF4E9E4A), Color(0xFFA7ADB5), Color(0xFFC6CBD2), flower = Color(0xFFF4978E),
    decor = listOf(RiverDecor(JourneySprite.RoundTree, 0.2f, 0.27f, 0.17f), RiverDecor(JourneySprite.RoundTree, 0.34f, 0.25f, 0.13f), RiverDecor(JourneySprite.RoundTree, 0.62f, 0.27f, 0.16f), RiverDecor(JourneySprite.RoundTree, 0.88f, 0.26f, 0.14f))
)
/** An oasis town: date palms, gardens and a house */
private val landOasis = RiverLand(
    Color(0xFFE3D7A0), Color(0xFFB9D98C), riverGreenBank, Color(0xFF5FAE57), Color(0xFFC9A56A), Color(0xFFD9B77E),
    decor = listOf(RiverDecor(JourneySprite.PalmTree, 0.16f, 0.27f, 0.2f), RiverDecor(JourneySprite.PalmTree, 0.3f, 0.26f, 0.16f), RiverDecor(JourneySprite.MakkanHouse, 0.52f, 0.26f, 0.12f), RiverDecor(JourneySprite.PalmTree, 0.7f, 0.27f, 0.19f), RiverDecor(JourneySprite.PalmTree, 0.9f, 0.26f, 0.15f))
)
/** A wide sandy plain with a hill and pilgrims' tents */
private val landPlain = RiverLand(
    Color(0xFFEBD9AC), Color(0xFFF3E6C4), riverGreenBank, Color(0xFFA89A5A), Color(0xFF9A958C), Color(0xFFB8B3AA),
    decor = listOf(RiverDecor(JourneySprite.Tents, 0.2f, 0.27f, 0.13f), RiverDecor(JourneySprite.RockHill, 0.5f, 0.27f, 0.22f), RiverDecor(JourneySprite.Tents, 0.8f, 0.27f, 0.13f))
)

// The Prophets' trail: every stop has a land of its own
/** Adam: a lush garden, fruit trees, a pool and pink blossom */
private val landGarden = RiverLand(
    Color(0xFF8FD07A), Color(0xFF7BC267), riverGreenBank, Color(0xFF3F934A), Color(0xFFA7ADB5), Color(0xFFC6CBD2), flower = Color(0xFFF28FB1), track = Color(0xFFF6EBCB),
    decor = listOf(RiverDecor(JourneySprite.RoundTree, 0.14f, 0.27f, 0.18f), RiverDecor(JourneySprite.Pond, 0.36f, 0.26f, 0.12f), RiverDecor(JourneySprite.RoundTree, 0.56f, 0.27f, 0.2f), RiverDecor(JourneySprite.RoundTree, 0.72f, 0.25f, 0.13f), RiverDecor(JourneySprite.RoundTree, 0.9f, 0.27f, 0.16f))
)
/** Idris: cool grey high ground under an early evening sky, with a star over the peak */
private val landHeights = RiverLand(
    Color(0xFFBFC7D3), Color(0xFFAEB8C8), riverGreenBank, Color(0xFF6F8A6B), Color(0xFF6F7787), Color(0xFF8C94A3), shade = 0.16f, track = Color(0xFFE6E3DA),
    decor = listOf(RiverDecor(JourneySprite.RockHill, 0.14f, 0.27f, 0.2f), RiverDecor(JourneySprite.Hill, 0.5f, 0.28f, 0.24f), RiverDecor(JourneySprite.Star, 0.5f, 0.07f, 0.06f), RiverDecor(JourneySprite.RockHill, 0.84f, 0.27f, 0.17f))
)
/** Nuh: wet ground with pools of water, the ark and its planks */
private val landShore = RiverLand(
    Color(0xFF9ED3C0), Color(0xFF8CC4E0), riverGreenBank, Color(0xFF3F8F7A), Color(0xFF8A6A4A), Color(0xFFA8845E), sky = Color(0xFFB9CBDD), track = Color(0xFFEADFBF),
    decor = listOf(RiverDecor(JourneySprite.WoodPlank, 0.16f, 0.26f, 0.09f), RiverDecor(JourneySprite.Ark, 0.48f, 0.28f, 0.24f), RiverDecor(JourneySprite.Pond, 0.76f, 0.26f, 0.12f), RiverDecor(JourneySprite.WoodPlank, 0.92f, 0.27f, 0.08f))
)
/** Hud: orange sand and the tall pillars of Iram */
private val landDunes = RiverLand(
    Color(0xFFF2C98A), Color(0xFFF8DCAB), riverGreenBank, Color(0xFFB58A45), Color(0xFFD09A55), Color(0xFFE0B273), sky = Color(0xFFFCE6C8), track = Color(0xFFFBEBCF),
    decor = listOf(RiverDecor(JourneySprite.TallPillars, 0.18f, 0.27f, 0.22f), RiverDecor(JourneySprite.Tower, 0.5f, 0.27f, 0.2f), RiverDecor(JourneySprite.TallPillars, 0.82f, 0.27f, 0.17f))
)
/** Salih: red rock country, homes cut into the rock, and the she-camel */
private val landRocks = RiverLand(
    Color(0xFFDCA583), Color(0xFFCB8E6B), riverGreenBank, Color(0xFF8E8A4E), Color(0xFFA8644A), Color(0xFFC27E62), sky = Color(0xFFF9DDC8), track = Color(0xFFF3E0C6),
    decor = listOf(RiverDecor(JourneySprite.RockHomes, 0.22f, 0.27f, 0.22f), RiverDecor(JourneySprite.SheCamel, 0.54f, 0.27f, 0.14f), RiverDecor(JourneySprite.RockHomes, 0.84f, 0.27f, 0.17f))
)
/** Ibrahim: a mud-brick town with its tower */
private val landCity = RiverLand(
    Color(0xFFE2CFA6), Color(0xFFD2BC8E), riverGreenBank, Color(0xFF8FA65A), Color(0xFFB08A62), Color(0xFFC9A57C), track = Color(0xFFF2E5C6),
    decor = listOf(RiverDecor(JourneySprite.Tower, 0.16f, 0.27f, 0.21f), RiverDecor(JourneySprite.MakkanHouse, 0.4f, 0.26f, 0.13f), RiverDecor(JourneySprite.MakkanHouse, 0.54f, 0.27f, 0.1f), RiverDecor(JourneySprite.PalmTree, 0.76f, 0.27f, 0.17f), RiverDecor(JourneySprite.MakkanHouse, 0.92f, 0.26f, 0.11f))
)
/** Lut: a town at night with the hills beyond it */
private val landDusk = RiverLand(
    Color(0xFFC4B3BE), Color(0xFFB3A1AE), riverGreenBank, Color(0xFF7F8F6A), Color(0xFF8B7F8C), Color(0xFFA699A8), shade = 0.42f, track = Color(0xFFE9DDD3),
    decor = listOf(RiverDecor(JourneySprite.MakkanHouse, 0.14f, 0.26f, 0.13f), RiverDecor(JourneySprite.MakkanHouse, 0.28f, 0.27f, 0.1f), RiverDecor(JourneySprite.Lantern, 0.44f, 0.26f, 0.08f), RiverDecor(JourneySprite.RockHill, 0.72f, 0.27f, 0.2f), RiverDecor(JourneySprite.RockHill, 0.9f, 0.26f, 0.15f))
)
/** Ismail: the dry valley of Makkah, the Kaaba and the well of Zamzam */
private val landMakkah = RiverLand(
    Color(0xFFEBD5A2), Color(0xFFDEC38B), riverGreenBank, Color(0xFF8FA65A), Color(0xFF9A958C), Color(0xFFB8B3AA), track = Color(0xFFF7EBCB),
    decor = listOf(RiverDecor(JourneySprite.RockHill, 0.12f, 0.27f, 0.2f), RiverDecor(JourneySprite.ZamzamWell, 0.68f, 0.26f, 0.1f), RiverDecor(JourneySprite.RockHill, 0.9f, 0.27f, 0.16f))
)
/** Ishaq: green pasture, the family tent and the flock */
private val landPasture = RiverLand(
    Color(0xFFB5D889), Color(0xFFA3CC78), riverGreenBank, Color(0xFF5C9F4B), Color(0xFFA7ADB5), Color(0xFFC6CBD2), flower = Color(0xFFF6C445), track = Color(0xFFF4E7C6),
    decor = listOf(RiverDecor(JourneySprite.BedouinTent, 0.2f, 0.27f, 0.16f), RiverDecor(JourneySprite.PairSheep, 0.48f, 0.26f, 0.12f), RiverDecor(JourneySprite.RoundTree, 0.72f, 0.27f, 0.17f), RiverDecor(JourneySprite.Sheep, 0.9f, 0.26f, 0.08f))
)
/** Ya'qub: olive-green farmland, a well and the family tent */
private val landHomestead = RiverLand(
    Color(0xFFCBD59C), Color(0xFFB8C587), riverGreenBank, Color(0xFF6E8F45), Color(0xFFA39A7C), Color(0xFFBDB596), track = Color(0xFFF1E6C4),
    decor = listOf(RiverDecor(JourneySprite.RoundTree, 0.14f, 0.27f, 0.16f), RiverDecor(JourneySprite.ZamzamWell, 0.4f, 0.26f, 0.11f), RiverDecor(JourneySprite.BedouinTent, 0.64f, 0.27f, 0.15f), RiverDecor(JourneySprite.RoundTree, 0.88f, 0.26f, 0.14f))
)
/** Yusuf: golden fields of grain, palms and the storehouse */
private val landNile = RiverLand(
    Color(0xFFEBD58C), Color(0xFFDDBF62), riverGreenBank, Color(0xFFC49A2E), Color(0xFFB9925A), Color(0xFFD2AE78), track = Color(0xFFFAF0D2),
    decor = listOf(RiverDecor(JourneySprite.PalmTree, 0.12f, 0.27f, 0.2f), RiverDecor(JourneySprite.Storehouse, 0.44f, 0.27f, 0.2f), RiverDecor(JourneySprite.GrainSack, 0.62f, 0.26f, 0.08f), RiverDecor(JourneySprite.GrainSack, 0.7f, 0.27f, 0.07f), RiverDecor(JourneySprite.PalmTree, 0.88f, 0.27f, 0.17f))
)

// The Prophets' trail, chapter 3
/** Ayyub: soft green country, a tree and a lone tent */
private val landSpring = RiverLand(
    Color(0xFFC3DDA0), Color(0xFFB0D08C), riverGreenBank, Color(0xFF5C9F4B), Color(0xFFA7ADB5), Color(0xFFC6CBD2), flower = Color(0xFFFFFFFF), track = Color(0xFFF5EBCD),
    decor = listOf(RiverDecor(JourneySprite.RockHill, 0.14f, 0.27f, 0.16f), RiverDecor(JourneySprite.RoundTree, 0.38f, 0.27f, 0.19f), RiverDecor(JourneySprite.BedouinTent, 0.62f, 0.27f, 0.15f), RiverDecor(JourneySprite.RoundTree, 0.76f, 0.26f, 0.13f), RiverDecor(JourneySprite.RockHill, 0.9f, 0.27f, 0.15f))
)
/** Shu'ayb: the market town of Madyan, houses, palms and goods for sale */
private val landMadyan = RiverLand(
    Color(0xFFE8D2B0), Color(0xFFDBC09A), riverGreenBank, Color(0xFFA89A5A), Color(0xFFB08A62), Color(0xFFC9A57C), track = Color(0xFFF6EAD2),
    decor = listOf(RiverDecor(JourneySprite.MakkanHouse, 0.12f, 0.27f, 0.13f), RiverDecor(JourneySprite.PalmTree, 0.24f, 0.27f, 0.17f), RiverDecor(JourneySprite.DateBasket, 0.4f, 0.26f, 0.09f), RiverDecor(JourneySprite.SpiceSack, 0.5f, 0.27f, 0.09f), RiverDecor(JourneySprite.DateBasket, 0.6f, 0.26f, 0.09f), RiverDecor(JourneySprite.PalmTree, 0.76f, 0.27f, 0.17f), RiverDecor(JourneySprite.MakkanHouse, 0.9f, 0.27f, 0.13f))
)
/** Musa: the pale sand of Egypt, palms, and the palace far off */
private val landEgypt = RiverLand(
    Color(0xFFF0DDA6), Color(0xFFE4CC8C), riverGreenBank, Color(0xFFA89A5A), Color(0xFFC9A56A), Color(0xFFD9B77E), track = Color(0xFFFBF1D6),
    decor = listOf(RiverDecor(JourneySprite.PalmTree, 0.12f, 0.27f, 0.2f), RiverDecor(JourneySprite.Palace, 0.4f, 0.27f, 0.2f), RiverDecor(JourneySprite.PalmTree, 0.64f, 0.27f, 0.17f), RiverDecor(JourneySprite.PalmTree, 0.76f, 0.26f, 0.2f), RiverDecor(JourneySprite.PalmTree, 0.9f, 0.27f, 0.16f))
)
/** Harun: brown-grey country under the mountain, with the people's tents */
private val landTur = RiverLand(
    Color(0xFFC9B8A0), Color(0xFFB8A58C), riverGreenBank, Color(0xFF7F8F56), Color(0xFF7F7468), Color(0xFF9A8E80), track = Color(0xFFEDE3D0),
    decor = listOf(RiverDecor(JourneySprite.RockHill, 0.14f, 0.27f, 0.18f), RiverDecor(JourneySprite.BedouinTent, 0.3f, 0.27f, 0.11f), RiverDecor(JourneySprite.RockHill, 0.52f, 0.28f, 0.26f), RiverDecor(JourneySprite.BedouinTent, 0.74f, 0.27f, 0.11f), RiverDecor(JourneySprite.RockHill, 0.88f, 0.27f, 0.19f))
)
/** Dhul-Kifl: quiet khaki hills with purple flowers */
private val landSteppe = RiverLand(
    Color(0xFFD6CFA3), Color(0xFFC6BE8E), riverGreenBank, Color(0xFF8A8F4E), Color(0xFFA39A7C), Color(0xFFBDB596), flower = Color(0xFFC58BD0), track = Color(0xFFF2EBCF),
    decor = listOf(RiverDecor(JourneySprite.RockHill, 0.16f, 0.27f, 0.16f), RiverDecor(JourneySprite.RoundTree, 0.36f, 0.27f, 0.18f), RiverDecor(JourneySprite.MakkanHouse, 0.5f, 0.26f, 0.11f), RiverDecor(JourneySprite.RockHill, 0.66f, 0.27f, 0.17f), RiverDecor(JourneySprite.RoundTree, 0.84f, 0.26f, 0.14f))
)
/** Dawud: cool green hills, mountains and birds */
private val landHighland = RiverLand(
    Color(0xFFA9D4A0), Color(0xFF96C68E), riverGreenBank, Color(0xFF4E9E6A), Color(0xFFA7ADB5), Color(0xFFC6CBD2), flower = Color(0xFFFFFFFF), track = Color(0xFFF4EBCF),
    decor = listOf(RiverDecor(JourneySprite.RockHill, 0.12f, 0.27f, 0.21f), RiverDecor(JourneySprite.RockHill, 0.32f, 0.27f, 0.17f), RiverDecor(JourneySprite.BirdFlock, 0.6f, 0.14f, 0.1f), RiverDecor(JourneySprite.RoundTree, 0.78f, 0.27f, 0.18f), RiverDecor(JourneySprite.RoundTree, 0.9f, 0.26f, 0.14f))
)
/** Sulayman: a warm valley dotted with ant hills */
private val landAntvalley = RiverLand(
    Color(0xFFE3C99A), Color(0xFFD4B67F), riverGreenBank, Color(0xFF8FA65A), Color(0xFFB08A62), Color(0xFFC9A57C), track = Color(0xFFF7ECD2),
    decor = listOf(RiverDecor(JourneySprite.RockHill, 0.1f, 0.27f, 0.16f), RiverDecor(JourneySprite.AntNest, 0.28f, 0.27f, 0.1f), RiverDecor(JourneySprite.AntNest, 0.38f, 0.26f, 0.07f), RiverDecor(JourneySprite.PalmTree, 0.52f, 0.27f, 0.19f), RiverDecor(JourneySprite.AntNest, 0.68f, 0.27f, 0.09f), RiverDecor(JourneySprite.RockHill, 0.9f, 0.27f, 0.17f))
)

// The Prophets' trail, chapter 4
/** Ilyas: tan hill country with a few houses and trees */
private val landRidge = RiverLand(
    Color(0xFFD9C8A8), Color(0xFFC9B692), riverGreenBank, Color(0xFF8FA65A), Color(0xFFA39480), Color(0xFFBDAE98), track = Color(0xFFF3E8D2),
    decor = listOf(RiverDecor(JourneySprite.RockHill, 0.14f, 0.27f, 0.19f), RiverDecor(JourneySprite.RoundTree, 0.34f, 0.27f, 0.16f), RiverDecor(JourneySprite.MakkanHouse, 0.52f, 0.26f, 0.12f), RiverDecor(JourneySprite.MakkanHouse, 0.64f, 0.27f, 0.1f), RiverDecor(JourneySprite.RockHill, 0.86f, 0.27f, 0.18f))
)
/** Al-Yasa': lavender hills at dusk under the first stars */
private val landStarfield = RiverLand(
    Color(0xFFB7B9D6), Color(0xFFA6A8C8), riverGreenBank, Color(0xFF6F7F6A), Color(0xFF7F819E), Color(0xFF9A9CB6), shade = 0.22f, track = Color(0xFFE9E6EE),
    decor = listOf(RiverDecor(JourneySprite.RockHill, 0.16f, 0.27f, 0.18f), RiverDecor(JourneySprite.Star, 0.4f, 0.1f, 0.05f), RiverDecor(JourneySprite.Star, 0.6f, 0.07f, 0.06f), RiverDecor(JourneySprite.Star, 0.76f, 0.12f, 0.05f), RiverDecor(JourneySprite.RoundTree, 0.88f, 0.27f, 0.15f))
)
/** Yunus: a sandy coast with pools of sea water, a boat and a palm */
private val landCoast = RiverLand(
    Color(0xFFE9DDB8), Color(0xFFA9CDEA), riverGreenBank, Color(0xFFA89A5A), Color(0xFFC9A56A), Color(0xFFD9B77E), track = Color(0xFFFBF3DA),
    decor = listOf(RiverDecor(JourneySprite.SmallBoat, 0.24f, 0.27f, 0.14f), RiverDecor(JourneySprite.PalmTree, 0.52f, 0.27f, 0.19f), RiverDecor(JourneySprite.Pond, 0.74f, 0.26f, 0.12f), RiverDecor(JourneySprite.PalmTree, 0.9f, 0.27f, 0.15f))
)
/** Zakariyya: a pale stone courtyard with trees and lamps */
private val landCourtyard = RiverLand(
    Color(0xFFDCD3C4), Color(0xFFCFC4B2), riverGreenBank, Color(0xFF7F8F6A), Color(0xFFA39A8C), Color(0xFFBDB4A6), track = Color(0xFFF4EEE2),
    decor = listOf(RiverDecor(JourneySprite.RoundTree, 0.14f, 0.27f, 0.17f), RiverDecor(JourneySprite.MakkanHouse, 0.36f, 0.27f, 0.13f), RiverDecor(JourneySprite.Lantern, 0.5f, 0.26f, 0.08f), RiverDecor(JourneySprite.MakkanHouse, 0.64f, 0.27f, 0.13f), RiverDecor(JourneySprite.RoundTree, 0.86f, 0.27f, 0.17f))
)
/** Yahya: an olive grove by a stream, white flowers */
private val landOlive = RiverLand(
    Color(0xFFBFD0A0), Color(0xFFAEC28C), riverGreenBank, Color(0xFF5C8F4B), Color(0xFFA7ADB5), Color(0xFFC6CBD2), flower = Color(0xFFFFFFFF), track = Color(0xFFF4EDD0),
    decor = listOf(RiverDecor(JourneySprite.RoundTree, 0.14f, 0.27f, 0.17f), RiverDecor(JourneySprite.RoundTree, 0.3f, 0.25f, 0.13f), RiverDecor(JourneySprite.Pond, 0.5f, 0.26f, 0.12f), RiverDecor(JourneySprite.RoundTree, 0.7f, 0.27f, 0.18f), RiverDecor(JourneySprite.RoundTree, 0.88f, 0.26f, 0.14f))
)
/** 'Isa: date palms and a little stream */
private val landPalmgrove = RiverLand(
    Color(0xFFE6D9A8), Color(0xFFC9DDA0), riverGreenBank, Color(0xFF5FAE57), Color(0xFFC9A56A), Color(0xFFD9B77E), track = Color(0xFFFAF2D6),
    decor = listOf(RiverDecor(JourneySprite.PalmTree, 0.14f, 0.27f, 0.2f), RiverDecor(JourneySprite.Pond, 0.34f, 0.26f, 0.11f), RiverDecor(JourneySprite.PalmTree, 0.52f, 0.27f, 0.22f), RiverDecor(JourneySprite.PalmTree, 0.7f, 0.26f, 0.16f), RiverDecor(JourneySprite.PalmTree, 0.88f, 0.27f, 0.19f))
)
/** Muhammad (peace be upon him): a calm, soft green country with palms and far hills */
private val landCalm = RiverLand(
    Color(0xFFDDE7C4), Color(0xFFCADBB0), riverGreenBank, Color(0xFF6FA45B), Color(0xFFA7ADB5), Color(0xFFC6CBD2), flower = Color(0xFFFFFFFF), track = Color(0xFFF8F2DC),
    decor = listOf(RiverDecor(JourneySprite.PalmTree, 0.12f, 0.27f, 0.19f), RiverDecor(JourneySprite.RockHill, 0.36f, 0.27f, 0.16f), RiverDecor(JourneySprite.RockHill, 0.62f, 0.27f, 0.2f), RiverDecor(JourneySprite.PalmTree, 0.84f, 0.27f, 0.18f))
)

private fun riverLand(name: String): RiverLand = when (name) {
    "ridge" -> landRidge
    "starfield" -> landStarfield
    "coast" -> landCoast
    "courtyard" -> landCourtyard
    "olive" -> landOlive
    "palmgrove" -> landPalmgrove
    "calm" -> landCalm
    "spring" -> landSpring
    "madyan" -> landMadyan
    "egypt" -> landEgypt
    "tur" -> landTur
    "steppe" -> landSteppe
    "highland" -> landHighland
    "antvalley" -> landAntvalley
    "garden" -> landGarden
    "heights" -> landHeights
    "shore" -> landShore
    "dunes" -> landDunes
    "rocks" -> landRocks
    "city" -> landCity
    "dusk" -> landDusk
    "makkah" -> landMakkah
    "pasture" -> landPasture
    "homestead" -> landHomestead
    "nile" -> landNile
    "valley" -> landValley
    "night" -> landNight
    "desert" -> landDesert
    "mountain" -> landMountain
    "green" -> landGreen
    "oasis" -> landOasis
    "plain" -> landPlain
    else -> landMeadow
}

/**
 * What lies on one stretch of the riverside, from one dock to the next: x as a share of that
 * stretch, y as a share of the scene image's height. Every stretch is the same, so the riverside
 * can slide by one stretch and look unchanged. The same lists as iOS.
 */
private val meadows = listOf(Triple(0.2f, 0.7f, 0.6f), Triple(0.72f, 0.84f, 0.7f), Triple(0.5f, 0.05f, 0.8f))
private val rocks = listOf(
    Triple(0.07f, 0.13f, 0.06f), Triple(0.36f, 0.07f, 0.045f), Triple(0.7f, 0.12f, 0.055f),
    Triple(0.2f, 0.64f, 0.05f), Triple(0.52f, 0.68f, 0.04f), Triple(0.84f, 0.62f, 0.06f),
    Triple(0.1f, 0.88f, 0.055f), Triple(0.62f, 0.92f, 0.05f)
)
private val tufts = listOf(
    0.2f to 0.1f, 0.54f to 0.15f, 0.9f to 0.08f, 0.05f to 0.64f, 0.36f to 0.62f, 0.7f to 0.72f,
    0.28f to 0.84f, 0.46f to 0.92f, 0.86f to 0.86f
)
private val flowers = listOf(0.26f to 0.16f, 0.6f to 0.06f, 0.14f to 0.72f, 0.58f to 0.6f, 0.9f to 0.76f, 0.4f to 0.95f)

/**
 * A riverside filling the whole screen, with no sky: the ground of the stop's [land], broad
 * patches, rocks, tufts, flowers where the land has them, and what stands on its far bank. The
 * river winds across it in the same place in every step, clear of the dialog, with a dock where
 * the boat is moored and another one dock gap further on. [slide] is how far the riverside has
 * moved to the left, in screen widths. The boat is drawn moored at [boatAt] (a place across the
 * screen), or left out when that is null (a sail step draws it moving). The scene image starts at
 * [imageTop] and is [imageHeight] tall.
 *
 * When the boat is sailing in from another land, [fromLand] is that land: it lies to the left of
 * the point midway between the two docks, and the two blend there, so the child sails out of one
 * country into the next and the slide leaves the old one behind.
 */
internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRiverside(
    imageTop: Float, imageHeight: Float, slide: Float, boatAt: Float?, land: String = "", fromLand: String = land, trail: Boolean = false, over: Boolean = false,
    /** Seen from the side: a sky and far hills above, the ground and the way in the lower half */
    diorama: Boolean = false,
    /** How the stretch being travelled is drawn: "water" in place of the track, "air" for a faint path through the sky, or empty */
    way: String = "",
    /** A step that travels from [fromLand] to [land], even when they are the same */
    moving: Boolean = false
) {
    val here = riverLand(land)
    val before = riverLand(fromLand)
    /** Where the land changes, along the river */
    val change = DOCK_FROM + DOCK_GAP / 2
    fun landAt(wx: Float): RiverLand = if (wx < change) before else here
    fun at(x: Float, y: Float) = Offset(size.width * (x - slide), imageTop + imageHeight * y)
    /** Calls [draw] with where a thing at [x] of a stretch is, for every stretch that can be on screen */
    fun everyStretch(x: Float, draw: (Float) -> Unit) = (-1..2).forEach { draw(DOCK_FROM + DOCK_GAP * (it + x)) }
    /** Fills the screen with [a] left of the change and [b] right of it, blended across it */
    fun wash(a: Color, b: Color) {
        if (a == b) return drawRect(b)
        val p1 = (change - slide - LAND_BLEND).coerceIn(0f, 1f)
        val p2 = (change - slide + LAND_BLEND).coerceIn(0f, 1f)
        drawRect(Brush.horizontalGradient(0f to a, p1 to a, p2 to b, 1f to b))
    }

    // Over a scene picture ([over]) only the way itself is drawn: the picture is the land
    /** Where a thing on the ground is in a diorama: the ground is the lower half of the picture */
    // A trail's horizon is half-way down and its track below that; a river's is higher, and the river stays where it was
    val horizonAt = if (trail) DIORAMA_HORIZON else RIVER_HORIZON
    fun ground(y: Float): Float = if (diorama) horizonAt + y * (1f - horizonAt) else y
    /** Nothing lies on the way itself in a diorama */
    fun onWay(y: Float): Boolean = diorama && if (trail) y in 0.08f..0.32f else y in 0.03f..0.36f
    val horizon = imageTop + imageHeight * horizonAt
    // A painted land (see LandPictures.kt) stands in for everything drawn here but the way, its signposts and the walker, or the river, its docks and the boat
    val bare = over || (diorama && drawLandPictures(imageTop, slide, fromLand, land, trail, moving))
    if (!bare) {
        if (diorama) {
            drawDioramaSky(imageTop, imageHeight, slide, horizon, before, here)
            clipRect(top = horizon) { wash(before.ground, here.ground) }
        } else wash(before.ground, here.ground)
    }
    // Broad soft patches: darker meadow, paler dunes
    if (!bare) meadows.forEach { (x, y, w) ->
        everyStretch(x) { wx ->
            val c = at(wx, ground(y))
            val width = size.width * DOCK_GAP * w
            drawOval(landAt(wx).patch, Offset(c.x - width / 2, c.y - imageHeight * 0.11f), Size(width, imageHeight * 0.22f))
        }
    }
    val path = Path().apply {
        for (i in 0..64) {
            val x = slide - 0.05f + 1.1f * i / 64f
            val p = at(x, wayY(x, diorama && trail))
            if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
        }
    }
    if (trail && way == "water") {
        // Travel by water: the stretch is water from bank to bank, a little wider than the track
        drawPath(path, riverSandBank, style = Stroke(imageHeight * (RIVER_WIDTH + 0.03f)))
        drawPath(path, riverWater, style = Stroke(imageHeight * RIVER_WIDTH))
        drawPath(path, riverLight, style = Stroke(imageHeight * 0.012f))
    } else if (trail || way == "sand") {
        // A trail in place of the river: a worn sandy track with a dotted line down its middle
        val dot = imageHeight * 0.02f
        drawPath(path, trailEdge, style = Stroke(imageHeight * (TRAIL_WIDTH + 0.02f), cap = StrokeCap.Round))
        val track = Stroke(imageHeight * TRAIL_WIDTH, cap = StrokeCap.Round)
        drawPath(path, here.track, style = track)
        // The track takes the colour of the land it crosses
        val trackChange = size.width * (change - slide)
        if (before.track != here.track && trackChange > 0f) clipRect(right = trackChange) { drawPath(path, before.track, style = track) }
        // A night picture: the track is as dark as the land round it
        if (bare && here.shade > 0f) clipRect(left = if (before === here) 0f else trackChange.coerceIn(0f, size.width)) { drawPath(path, nightShade.copy(alpha = here.shade), style = track) }
        if (bare && before !== here && before.shade > 0f && trackChange > 0f) clipRect(right = trackChange) { drawPath(path, nightShade.copy(alpha = before.shade), style = track) }
        drawPath(path, Color(0xFFB07A4A), style = Stroke(dot * 0.6f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dot, dot * 1.6f))))
        if (way == "air") {
            // Travel through the sky: a faint dotted path above the track
            val above = Path().apply {
                for (i in 0..64) {
                    val x = slide - 0.05f + 1.1f * i / 64f
                    val p = at(x, wayY(x, diorama && trail, air = true))
                    if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                }
            }
            drawPath(above, Color.White.copy(alpha = 0.75f), style = Stroke(dot * 0.7f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dot * 0.2f, dot * 2.2f))))
        }
    } else {
        val bank = Stroke(imageHeight * (RIVER_WIDTH + 0.035f))
        val changeAt = size.width * (change - slide)
        if (bare) {
            // Over a painted land: a bank, a line of wet sand, deep water at the edges, light on the middle and a few glints
            val soft = size.width * LAND_BLEND
            /** Draws the bank's width in [a] left of the change and [b] right of it, melting as the painted lands do */
            fun across(a: Color, b: Color) =
                if (before === here) drawPath(path, b, style = bank)
                else drawPath(path, Brush.horizontalGradient(listOf(a, b), startX = changeAt - soft, endX = changeAt + soft), style = bank)
            /** A line along the river, [lift] of the picture's height above its middle; a dashed one lies still on the water as the riverside slides */
            fun water(color: Long, width: Float, lift: Float = 0f, alpha: Float = 1f, dash: FloatArray? = null, phase: Float = 0f) =
                translate(top = -imageHeight * lift) {
                    drawPath(
                        path, Color(color), alpha = alpha,
                        style = Stroke(
                            imageHeight * width, cap = if (dash == null) StrokeCap.Butt else StrokeCap.Round,
                            pathEffect = dash?.let { d -> PathEffect.dashPathEffect(FloatArray(d.size) { d[it] * imageHeight }, phase * imageHeight) }
                        )
                    )
                }
            across(before.bank, here.bank)
            water(0xFFEAD9AE, RIVER_WIDTH + 0.012f)
            water(0xFF4A9CD6, RIVER_WIDTH)
            water(0xFF63B4E6, RIVER_WIDTH - 0.016f, lift = -0.004f)
            water(0xFF86CBF0, 0.042f, lift = 0.010f)
            val along = slide * size.width / imageHeight
            water(0xFFFFFFFF, 0.0055f, lift = 0.027f, alpha = 0.75f, dash = floatArrayOf(0.05f, 0.13f, 0.025f, 0.235f), phase = along)
            water(0xFFFFFFFF, 0.0055f, lift = -0.012f, alpha = 0.6f, dash = floatArrayOf(0.03f, 0.21f, 0.06f, 0.14f), phase = along + 0.17f)
            water(0xFFD5EEFA, 0.005f, lift = -0.036f, alpha = 0.7f, dash = floatArrayOf(0.04f, 0.29f, 0.03f, 0.08f), phase = along + 0.3f)
            // A night picture: the river is as dark as the land round it
            if (before.shade > 0f || here.shade > 0f) across(nightShade.copy(alpha = before.shade), nightShade.copy(alpha = here.shade))
        } else {
            drawPath(path, here.bank, style = bank)
            if (before.bank != here.bank && changeAt > 0f) clipRect(right = changeAt) { drawPath(path, before.bank, style = bank) }
            drawPath(path, riverWater, style = Stroke(imageHeight * RIVER_WIDTH))
            drawPath(path, riverLight, style = Stroke(imageHeight * 0.012f))
        }
    }
    // A dock on the far bank at the start of every stretch
    val dock = imageHeight * DOCK_SIZE
    everyStretch(0f) { wx ->
        val p = at(wx, wayY(wx, diorama && trail))
        // On a trail, and where the caravan crosses the sand, a signpost stands beside the track instead
        if (trail || way == "sand") drawSprite(JourneySprite.TrailSign, Rect(Offset(p.x - dock / 2, p.y - imageHeight * TRAIL_WIDTH / 2 - dock), Size(dock, dock)))
        else drawSprite(JourneySprite.RiverDock, Rect(Offset(p.x - dock / 2, p.y - imageHeight * RIVER_WIDTH / 2 - dock * 0.62f), Size(dock, dock)))
    }
    if (boatAt != null) {
        val p = at(boatAt + slide, wayY(boatAt + slide, diorama && trail))
        if (trail) {
            val foot = imageHeight * FOOT_SIZE
            drawSprite(JourneySprite.Footsteps, Rect(Offset(p.x - foot / 2, p.y - foot / 2), Size(foot, foot)))
        } else {
            val boat = imageHeight * BOAT_SIZE
            drawSprite(JourneySprite.RiverBoat, Rect(Offset(p.x - boat / 2, p.y - boat * 0.72f), Size(boat, boat)))
        }
    }
    if (bare) return
    rocks.forEach { (x, y, s) ->
        if (onWay(y)) return@forEach
        everyStretch(x) { wx ->
            val c = at(wx, ground(y))
            val w = imageHeight * s
            drawOval(landAt(wx).rock, Offset(c.x - w / 2, c.y - w * 0.32f), Size(w, w * 0.64f))
            drawOval(landAt(wx).rockLight, Offset(c.x - w * 0.3f, c.y - w * 0.3f), Size(w * 0.5f, w * 0.3f))
        }
    }
    tufts.forEach { (x, y) ->
        if (onWay(y)) return@forEach
        everyStretch(x) { wx ->
            val c = at(wx, ground(y))
            val u = imageHeight * 0.022f
            listOf(-1f, 0f, 1f).forEach { k ->
                drawPath(Path().apply {
                    moveTo(c.x + (k - 0.35f) * u, c.y)
                    lineTo(c.x + k * u * 1.5f, c.y - u * (if (k == 0f) 1.9f else 1.4f))
                    lineTo(c.x + (k + 0.35f) * u, c.y)
                    close()
                }, landAt(wx).blade)
            }
        }
    }
    flowers.forEach { (x, y) ->
        if (onWay(y)) return@forEach
        everyStretch(x) { wx ->
            landAt(wx).flower?.let { petal ->
                drawCircle(Color.White, imageHeight * 0.011f, at(wx, ground(y)))
                drawCircle(petal, imageHeight * 0.005f, at(wx, ground(y)))
            }
        }
    }
    // What stands on the far bank, each land's own on its side of the change
    setOf(before, here).forEach { country ->
        country.decor.forEach { d ->
            everyStretch(d.x) { wx ->
                if (landAt(wx) === country) {
                    val s = imageHeight * d.size
                    // In a diorama the far bank is the horizon: things stand along it
                    val foot = at(wx, if (diorama) d.y + horizonAt - 0.25f else d.y)
                    drawSprite(d.sprite, Rect(Offset(foot.x - s / 2, foot.y - s), Size(s, s)))
                }
            }
        }
    }
    // Night over it all
    // In a diorama the sky is already the night's own colour: only the ground is darkened
    if (before.shade > 0f || here.shade > 0f) {
        if (diorama) clipRect(top = horizon) { wash(nightShade.copy(alpha = before.shade), nightShade.copy(alpha = here.shade)) }
        else wash(nightShade.copy(alpha = before.shade), nightShade.copy(alpha = here.shade))
    }
}

// ---------------------------------------------------------------------------------------------
// Musa's river and sea: stand-in shapes until the scene art shows them
// ---------------------------------------------------------------------------------------------

private val seaDeep = Color(0xFF4A7FE0)
private val seaWall = Color(0xFF3767C4)
private val seaFoam = Color(0xFFDCE8FB)
private val seaBed = Color(0xFFE8C690)

/** A river from [a] to [b], [width] wide, for a trace line that follows one: a sandy bank, the water and a pale streak. The same on iOS. */
internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRiverBetween(a: Offset, b: Offset, width: Float) {
    val from = a - (b - a) * 0.08f
    val to = b + (b - a) * 0.04f
    drawLine(riverSandBank, from, to, strokeWidth = width * 1.3f, cap = StrokeCap.Round)
    drawLine(riverWater, from, to, strokeWidth = width, cap = StrokeCap.Round)
    val up = Offset(0f, -width * 0.2f)
    drawLine(riverLight, from + up, to + up, strokeWidth = width * 0.08f, cap = StrokeCap.Round)
}

/**
 * The sea lying across the scene, with a shore at each side. [split] opens it: 0 is whole water,
 * 1 is two walls of water standing apart with a dry path between them at height [pathY]. Each
 * wall is a darker band with foam along its far edge. The same on iOS.
 */
internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSea(split: Float, pathY: Float, imageHeight: Float) {
    // The sea fills the whole screen, over the land and the sky, with a strip of shore down each side
    val shore = size.width * SEA_SHORE
    drawRect(seaDeep)
    listOf(0.2f to 0.1f, 0.5f to 0.06f, 0.76f to 0.14f, 0.34f to 0.26f, 0.64f to 0.3f, 0.22f to 0.74f, 0.5f to 0.86f, 0.74f to 0.78f, 0.38f to 0.94f).forEach { (fx, fy) ->
        val at = Offset(size.width * fx, size.height * fy)
        drawLine(riverWater, at, at + Offset(imageHeight * 0.07f, 0f), strokeWidth = imageHeight * 0.012f, cap = StrokeCap.Round)
    }
    if (split > 0f) {
        val gap = imageHeight * 0.1f * split
        val wall = imageHeight * 0.055f * split
        val foam = imageHeight * 0.016f
        drawRect(seaFoam, Offset(0f, pathY - gap - wall - foam), Size(size.width, (gap + wall + foam) * 2f))
        drawRect(seaWall, Offset(0f, pathY - gap - wall), Size(size.width, (gap + wall) * 2f))
        drawRect(seaBed, Offset(0f, pathY - gap), Size(size.width, gap * 2f))
    }
    // The shores, the same sand as the dry path, so the path runs from one to the other
    drawRect(seaBed, Offset.Zero, Size(shore, size.height))
    drawRect(seaBed, Offset(size.width - shore, 0f), Size(shore, size.height))
    drawRect(seaFoam, Offset(shore, 0f), Size(imageHeight * 0.012f, size.height))
    drawRect(seaFoam, Offset(size.width - shore - imageHeight * 0.012f, 0f), Size(imageHeight * 0.012f, size.height))
    if (split > 0f) drawRect(seaBed, Offset(0f, pathY - imageHeight * 0.1f * split), Size(size.width, imageHeight * 0.2f * split))
}

/** How wide the shore down each side of the sea is, as a share of the screen */
private const val SEA_SHORE = 0.1f

// ---------------------------------------------------------------------------------------------
// The diorama: a trail seen from the side, in layers
// ---------------------------------------------------------------------------------------------

private val skyDay = Color(0xFFD6ECF8)
private val skyDusk = Color(0xFF8E90C4)
private val skyNight = Color(0xFF27376B)
private val skySun = Color(0xFFF6C445)
private val skyMoon = Color(0xFFFFF6DC)
/** How far a far hill moves for every step the ground moves, and how far apart they stand, in screen widths: one dock gap brings them back to the same picture */
private const val HILL_SPEED = 0.5f
private const val HILL_GAP = DOCK_GAP * HILL_SPEED

private fun skyOf(land: RiverLand): Color = land.sky ?: when {
    land.shade >= 0.35f -> skyNight
    land.shade > 0f -> skyDusk
    else -> skyDay
}

/**
 * The back layers of a diorama, above [horizon]: the sky of the land (day, dusk or night, with a
 * sun and clouds or a moon and stars), which stay still, and two rows of far hills in the land's
 * own colour faded toward the sky, which move at half the ground's speed as the riverside slides
 * by [slide]. Leaving [before] for [here], the sky and hills change colour as the slide goes. The
 * same on iOS.
 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawDioramaSky(
    imageTop: Float, imageHeight: Float, slide: Float, horizon: Float, before: RiverLand, here: RiverLand
) {
    val t = if (before === here) 1f else (slide / DOCK_GAP).coerceIn(0f, 1f)
    fun at(x: Float, y: Float) = Offset(size.width * x, imageTop + imageHeight * y)
    drawRect(skyOf(before))
    if (t > 0f) drawRect(skyOf(here).copy(alpha = t))
    // Sun and clouds by day; a moon and stars at dusk and by night. Each fades with its land.
    (if (before === here) listOf(here to 1f) else listOf(before to 1f - t, here to t)).forEach { (land, alpha) ->
        if (alpha <= 0f) return@forEach
        if (land.shade > 0f) {
            listOf(0.08f to 0.12f, 0.2f to 0.26f, 0.34f to 0.08f, 0.48f to 0.2f, 0.62f to 0.1f, 0.74f to 0.28f, 0.93f to 0.3f).forEach { (x, y) ->
                drawCircle(skyMoon.copy(alpha = alpha), imageHeight * 0.006f, at(x, y))
            }
            drawCircle(skyMoon.copy(alpha = alpha), imageHeight * 0.05f, at(0.86f, 0.14f))
            drawCircle(skyOf(land).copy(alpha = alpha), imageHeight * 0.045f, at(0.875f, 0.125f))
        } else {
            drawCircle(skySun.copy(alpha = alpha * 0.3f), imageHeight * 0.085f, at(0.86f, 0.14f))
            drawCircle(skySun.copy(alpha = alpha), imageHeight * 0.055f, at(0.86f, 0.14f))
            listOf(0.16f to 0.12f, 0.52f to 0.2f).forEach { (x, y) ->
                val c = at(x, y)
                val u = imageHeight * 0.03f
                listOf(-1.4f to 0.2f, 0f to -0.3f, 1.4f to 0.2f).forEach { (dx, dy) -> drawCircle(Color.White.copy(alpha = alpha * 0.9f), u * (if (dx == 0f) 1.3f else 1f), Offset(c.x + dx * u, c.y + dy * u)) }
                drawRoundRect(Color.White.copy(alpha = alpha * 0.9f), Offset(c.x - u * 2.3f, c.y + u * 0.1f), Size(u * 4.6f, u * 1.1f), androidx.compose.ui.geometry.CornerRadius(u * 0.55f))
            }
        }
    }
    val sky = if (t < 0.5f) skyOf(before) else skyOf(here)
    fun hill(cx: Float, w: Float, h: Float, fade: Float) {
        val topLeft = Offset(cx - w / 2f, horizon - h / 2f)
        drawOval(before.ground, topLeft, Size(w, h))
        if (before !== here && t > 0f) drawOval(here.ground.copy(alpha = t), topLeft, Size(w, h))
        drawOval(sky.copy(alpha = fade), topLeft, Size(w, h))
    }
    clipRect(bottom = horizon + 1f) {
        val shift = (slide * HILL_SPEED) % HILL_GAP
        // The far row, paler, then the near row
        (-1..4).forEach { k -> hill(size.width * (k * HILL_GAP + HILL_GAP / 2f - shift), size.width * 0.3f, imageHeight * 0.3f, 0.62f) }
        (-1..4).forEach { k -> hill(size.width * (k * HILL_GAP - shift), size.width * 0.42f, imageHeight * 0.46f, 0.38f) }
    }
}
