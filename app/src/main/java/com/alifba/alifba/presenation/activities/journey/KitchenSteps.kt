package com.alifba.alifba.presenation.activities.journey

import android.content.Context
import android.content.res.Resources
import android.graphics.BitmapFactory
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

// The Sunnah kitchen's steps: stir, chop, pour, cook and serve. Hands are never drawn: only the
// tool moves (the spoon, the knife, the jug). iOS has the same views in KitchenSteps.swift.

/** A journey drawn as the Sunnah kitchen: its scenes are the kitchen's */
internal const val KITCHEN_VARIANT = "kitchen"

private val kitchenWall = Color(0xFFF6E7CF)
private val kitchenCounter = Color(0xFFC98F5A)
private val kitchenCounterEdge = Color(0xFFA9703F)
private val kitchenBoard = Color(0xFFE2B47A)
private val kitchenBoardEdge = Color(0xFFB98545)

/** How big a second liquid's pool is, on top of what an earlier pour left in the same dish */
private const val ON_TOP = 0.7f

/** How long a pour takes once the jug is tipped over the target, and how much longer honey takes */
private const val POUR_MS = 1600L
private const val HONEY_FACTOR = 2.2f

/** What each thing poured looks like */
private fun liquidColour(from: String): Color = when (from) {
    "milk" -> Color(0xFFF8F4EA)
    "broth" -> Color(0xFFD9A35A)
    "olive-oil" -> Color(0xFFC9B43A)
    "vinegar" -> Color(0xFFB4553F)
    "honey" -> Color(0xFFE8A22E)
    else -> Color(0xFF8EC5F0)
}

/** The sprite a pour fills: its "to" */
internal fun pourTargetSprite(to: String): String = when (to) {
    "dish" -> "small_dish"
    "bread" -> "food_bread"
    else -> to
}

/** The warm wall and wooden counter under the kitchen's scene image, so the screen is never empty while it loads. */
@Composable
internal fun KitchenScenePlaceholder() {
    Canvas(Modifier.fillMaxSize()) {
        drawRect(kitchenWall)
        val top = size.height * 0.62f
        drawRect(kitchenCounterEdge, Offset(0f, top), Size(size.width, 14.dp.toPx()))
        drawRect(kitchenCounter, Offset(0f, top + 14.dp.toPx()), Size(size.width, size.height - top))
    }
}

/**
 * The pictures bundled with the app (res/drawable-nodpi), drawn in place of a drawn sprite. Food,
 * dishes and recipe cards keep their own names; the kitchen's other things are kept as
 * "kitchen_{name}" and the Hajj and Umrah things as "hajj_{name}" (content/activities/hajj/sprites),
 * so they can't clash with another picture. The Prophets' trail's stickers keep their own names. The
 * same names as iOS's KitchenArt.
 */
internal object SpriteImages {
    private var resources: Resources? = null
    private var pkg = ""
    private val cache = HashMap<String, ImageBitmap?>()
    private val kitchenThings = setOf(
        "plate", "pot", "bowl", "cup", "small_dish", "basket", "oven", "guest_table", "honey_dipper",
        "door_room", "door_blue", "door_green", "door_red", "spoon_marker", "chopping_board", "knife", "trunk"
    )
    private val hajjThings = setOf(
        "miqat_marker", "wash_area", "masjid_small", "water_jug", "nail_clippers", "izar", "rida", "ihram_sandals",
        "long_dress", "headscarf", "simple_shoes", "black_stone", "maqam_ibrahim", "hijr_ismail", "hill_safa", "hill_marwah",
        "green_lights", "zamzam_well", "tent", "tents", "prayer_mats", "rest_place", "jabal_rahmah", "masjid_namirah",
        "sermon_scroll", "dua_family", "dua_heart", "dua_door", "dua_book", "star", "pebble", "rock", "pouch",
        "meat_portion", "basket_house", "basket_heart", "basket_hands", "scissors"
    )
    /** The Prophets' trail's 25 stickers, also the cards of "Prophets and their signs" and "Prophets in order" */
    private val prophetStickers = listOf(
        "tree", "star_mountain", "ark", "wind", "she_camel", "cool_fire", "lantern", "kaaba", "dish", "family_tree", "well",
        "spring", "scales", "staff", "two_stars", "hourglass", "armour", "crown", "lamp", "bright_star", "whale", "mihrab",
        "scroll", "cradle", "quran"
    ).mapTo(HashSet()) { "sticker_$it" }

    fun init(context: Context) {
        if (resources != null) return
        resources = context.applicationContext.resources
        pkg = context.applicationContext.packageName
    }

    fun resourceName(name: String): String? = when {
        name.startsWith("food_") || name.startsWith("dish_") || name.startsWith("recipe_") -> name
        name in kitchenThings -> "kitchen_$name"
        name in hajjThings -> "hajj_$name"
        name in prophetStickers -> name
        name.startsWith("pillar_") -> "hajj_pillar"
        else -> null
    }

    fun get(name: String): ImageBitmap? = resourceName(name)?.let { file(it) }

    /** The bundled picture called [file], or null when there is none. */
    fun file(file: String): ImageBitmap? {
        val res = resources ?: return null
        return cache.getOrPut(file) {
            val id = res.getIdentifier(file, "drawable", pkg)
            if (id == 0) null else runCatching { BitmapFactory.decodeResource(res, id)?.asImageBitmap() }.getOrNull()
        }
    }

    /** [file] unpacked afresh and not kept, for pictures too big to keep (see LandPictures) */
    fun read(file: String): ImageBitmap? {
        val res = resources ?: return null
        val id = res.getIdentifier(file, "drawable", pkg)
        return if (id == 0) null else runCatching { BitmapFactory.decodeResource(res, id)?.asImageBitmap() }.getOrNull()
    }
}

/** Draws the bundled picture [file] to fit [box], or [sprite]'s drawing when there is no such picture. */
internal fun DrawScope.drawPictureOr(file: String, sprite: JourneySprite, box: Rect) {
    SpriteImages.file(file)?.let { drawFitted(it, box) } ?: drawSprite(sprite, box)
}

/** Draws [image] as large as fits in [box], keeping its shape, centred. */
internal fun DrawScope.drawFitted(image: ImageBitmap, box: Rect, alpha: Float = 1f) {
    val k = minOf(box.width / image.width, box.height / image.height)
    val w = image.width * k
    val h = image.height * k
    drawImage(
        image,
        dstOffset = IntOffset((box.center.x - w / 2).roundToInt(), (box.center.y - h / 2).roundToInt()),
        dstSize = IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1)),
        alpha = alpha
    )
}

/** The room a kitchen step has: under the top buttons, above the one-line dialog */
internal class KitchenRoom(width: Dp, height: Dp, topInset: Dp, bottomInset: Dp) {
    val top = topInset + ThrowLayout.TOP_CLEAR
    val bottom = height - bottomInset - ThrowLayout.BOTTOM_CLEAR
    val cx = width / 2
    val cy = (top + bottom) / 2
    val tall = bottom - top
}

/** A chopping board's top face and front edge, as shares of its width */
internal const val BOARD_FACE = 0.16f
internal const val BOARD_THICK = 0.045f

/**
 * A chopping board lying flat on the counter, its top face's back edge at the top of [box] (which is the board's width
 * wide and BOARD_FACE + BOARD_THICK of it tall): one solid slab, its top face narrower at the back with rounded
 * corners and a little grain, its front edge straight down from the face's front corners, a light line where they
 * meet, a hanging hole near its right end, and a soft shadow where it sits on the counter. iOS: drawFlatBoard.
 */
internal fun DrawScope.drawFlatBoard(box: Rect) {
    val w = box.width
    val face = w * BOARD_FACE
    val thick = w * BOARD_THICK
    val inset = w * 0.06f
    val round = w * 0.025f
    val cx = box.center.x
    val front = box.top + face
    // Its shadow on the counter, soft at the edges
    for ((grow, alpha) in listOf(0.9f to 0.06f, 0.5f to 0.08f, 0.2f to 0.1f)) {
        drawRoundRect(Color(0xFF3C1E0A).copy(alpha = alpha), Offset(box.left + w * 0.01f - thick * grow, front + thick * 0.45f - thick * grow * 0.3f),
            Size(w * 0.98f + 2 * thick * grow, thick * (0.9f + grow * 0.6f)), CornerRadius(thick))
    }
    // The front edge, then the top face over it
    drawRoundRect(kitchenBoardEdge, Offset(box.left, front - round), Size(w, thick + round), CornerRadius(round))
    drawPath(roundedTrapezoid(cx, box.top, front, w / 2 - inset, w / 2, round), kitchenBoard)
    drawLine(Color(0xFFF0CC96), Offset(box.left + round, front), Offset(box.right - round, front), strokeWidth = 1.5f * density)
    for ((f, alpha) in listOf(0.3f to 0.16f, 0.55f to 0.13f, 0.78f to 0.1f)) {
        val y = box.top + face * f
        val dx = inset * (1 - f)
        drawLine(kitchenBoardEdge.copy(alpha = alpha), Offset(box.left + dx + w * 0.08f, y), Offset(box.right - dx - w * 0.12f, y), strokeWidth = 1.2f * density)
    }
    val hole = Offset(box.right - w * 0.075f, box.top + face * 0.45f)
    val r = w * 0.018f
    drawOval(Color(0xFF8F6434), Offset(hole.x - r, hole.y - r * 0.7f), Size(2 * r, 1.4f * r))
    drawOval(Color(0xFF6E4A24), Offset(hole.x - r * 0.75f, hole.y - r * 0.6f), Size(1.5f * r, 0.95f * r))
}

/**
 * Where a food's body ends in its picture, as shares of it: how far down its foot is (the pictures have a shadow drawn
 * further down, which is cut off on the board), and its left and right sides, for its own shadow on the board.
 * Measured from the bundled pictures. iOS: foodFoot.
 */
internal fun foodFoot(sprite: String): Triple<Float, Float, Float> = when (sprite) {
    "food_cucumber" -> Triple(0.724f, 0.138f, 0.88f)
    "food_bread" -> Triple(0.818f, 0.13f, 0.867f)
    "food_gourd" -> Triple(0.885f, 0.294f, 0.703f)
    "food_onion" -> Triple(0.812f, 0.299f, 0.698f)
    else -> Triple(0.85f, 0.2f, 0.8f)
}

/** A pot standing on the stove, at the foot of the room: where each is. iOS: PotOnStove. */
private class PotOnStove(room: KitchenRoom, width: Dp) {
    val pot = minOf(room.tall * 0.72f, width * 0.36f)
    val stoveWidth = pot * 1.25f
    val stoveHeight = pot * 0.36f
    val stoveTop = room.bottom - stoveHeight
    val potTop = stoveTop - pot * 0.93f
    val potLeft = room.cx - pot / 2
    val stoveLeft = room.cx - stoveWidth / 2
}

/**
 * The stove: a dark cooker with a grate on top, two gold knobs and a little oven window, and
 * flames under the pot that flicker with [flicker] (0 to 1, repeating). iOS: drawStove.
 */
internal fun DrawScope.drawStove(box: Rect, flicker: Float) {
    val w = box.width
    val h = box.height
    // Flames first, so the grate and the pot sit over them
    for (k in 0 until 5) {
        val x = box.left + w * (0.3f + 0.1f * k)
        val lift = h * (0.16f + 0.06f * kotlin.math.sin((flicker + k * 0.21f) * 2 * PI.toFloat()))
        val flame = androidx.compose.ui.graphics.Path().apply {
            moveTo(x - w * 0.03f, box.top + h * 0.06f)
            quadraticBezierTo(x - w * 0.02f, box.top - lift * 0.5f, x, box.top - lift)
            quadraticBezierTo(x + w * 0.02f, box.top - lift * 0.5f, x + w * 0.03f, box.top + h * 0.06f)
            close()
        }
        drawPath(flame, Color(0xFFFF8A3C))
        drawCircle(Color(0xFF6FA8FF), w * 0.016f, Offset(x, box.top + h * 0.02f))
    }
    drawRoundRect(Color(0xFF4A5262), Offset(box.left, box.top + h * 0.08f), Size(w, h * 0.92f), CornerRadius(h * 0.12f))
    drawRoundRect(Color(0xFF2E3440), Offset(box.left - w * 0.02f, box.top), Size(w * 1.04f, h * 0.14f), CornerRadius(h * 0.06f))
    for (k in 0 until 6) {
        val x = box.left + w * (0.12f + 0.152f * k)
        drawLine(Color(0xFF7A8496), Offset(x, box.top + h * 0.01f), Offset(x, box.top + h * 0.13f), strokeWidth = w * 0.012f)
    }
    drawRoundRect(Color(0xFF2E3440), Offset(box.left + w * 0.3f, box.top + h * 0.36f), Size(w * 0.4f, h * 0.42f), CornerRadius(h * 0.08f))
    drawRoundRect(Color(0xFFFFB36B).copy(alpha = 0.35f + 0.15f * flicker), Offset(box.left + w * 0.33f, box.top + h * 0.4f), Size(w * 0.34f, h * 0.34f), CornerRadius(h * 0.06f))
    for (x in listOf(0.14f, 0.86f)) {
        drawCircle(Color(0xFFE8B33A), h * 0.1f, Offset(box.left + w * x, box.top + h * 0.5f))
        drawCircle(Color(0xFF8A6A2A), h * 0.035f, Offset(box.left + w * x, box.top + h * 0.5f))
    }
}

@Composable
private fun Sprite(name: String, modifier: Modifier) {
    Canvas(modifier) { drawNamedSprite(name, Rect(Offset.Zero, size)) }
}

// ---------------------------------------------------------------------------------------------
// stir
// ---------------------------------------------------------------------------------------------

/**
 * "trace" with a marker, round a pot: the pot stands in the middle and the spoon goes round inside
 * it as the finger goes round, either way. Each full circle counts one.
 */
@Composable
internal fun StirStep(step: JourneyStep.TraceLoop, count: Int, topInset: Dp, bottomInset: Dp, alifbaFont: FontFamily, onLap: () -> Unit) {
    val feedback = rememberStepFeedback()
    val hint = rememberIdleHint()
    val scope = rememberCoroutineScope()
    val pop = remember { Pop() }
    var lap by remember { mutableFloatStateOf(0f) }
    var turned by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    val currentOnLap by rememberUpdatedState(onLap)
    val done = count >= step.repeat
    val currentDone by rememberUpdatedState(done)
    val anyWay = step.direction == "any"
    val flicker by rememberInfiniteTransition(label = "stove").animateFloat(0f, 1f, infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart), label = "stoveFlicker")

    InteractionScene { width, height ->
        val room = KitchenRoom(width, height, topInset, bottomInset)
        val place = PotOnStove(room, width)
        val pot = place.pot
        val potTop = place.potTop
        // The spoon goes round the pot's mouth: an ellipse near its top
        val mouthY = potTop + pot * 0.3f
        val rx = pot * 0.3f
        val ry = rx * 0.32f
        val density = LocalDensity.current
        val cxPx = with(density) { room.cx.toPx() }
        val cyPx = with(density) { mouthY.toPx() }
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(cxPx, cyPx) {
                    fun angleOf(p: Offset): Float? {
                        val dx = p.x - cxPx
                        val dy = (p.y - cyPx) * 2.2f
                        return if (hypot(dx, dy) < 18.dp.toPx()) null else atan2(dy, dx)
                    }
                    var last: Float? = null
                    detectDragGestures(
                        onDragStart = { hint.poke(); dragging = true; last = angleOf(it) },
                        onDragEnd = { dragging = false; last = null },
                        onDragCancel = { dragging = false; last = null },
                        onDrag = { change, _ ->
                            val angle = angleOf(change.position)
                            val previous = last
                            last = angle
                            if (angle == null || previous == null || currentDone) return@detectDragGestures
                            var delta = angle - previous
                            if (delta > PI) delta -= (2 * PI).toFloat()
                            if (delta < -PI) delta += (2 * PI).toFloat()
                            // Stirring counts either way round; otherwise only anticlockwise (a falling angle)
                            val counted = if (anyWay) delta else -delta.coerceAtMost(0f)
                            lap += counted
                            turned += delta
                            if (abs(lap) >= (2 * PI).toFloat()) {
                                lap = 0f
                                feedback.play(JourneyEffect.Click)
                                scope.launch { pop.play() }
                                currentOnLap()
                            }
                        }
                    )
                }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawStove(Rect(Offset(place.stoveLeft.toPx(), place.stoveTop.toPx()), Size(place.stoveWidth.toPx(), place.stoveHeight.toPx())), flicker)
                val potBox = Rect(Offset((room.cx - pot / 2).toPx(), potTop.toPx()), Size(pot.toPx(), pot.toPx()))
                drawNamedSprite("pot", potBox)
                // What went into the pot, going round with the spoon
                translate(potBox.left, potBox.top) { drawContents("pot", step.contents, potBox.size) }
                // The food going round with the spoon
                val c = Offset(cxPx, cyPx)
                for (k in 0 until 3) {
                    val a = turned * 0.8f + k * 2.1f
                    drawArc(
                        Color.White.copy(alpha = 0.45f), Math.toDegrees(a.toDouble()).toFloat(), 70f, false,
                        Offset(c.x - rx.toPx() * (0.4f + k * 0.2f), c.y - ry.toPx() * (0.4f + k * 0.2f)),
                        Size(rx.toPx() * (0.8f + k * 0.4f), ry.toPx() * (0.8f + k * 0.4f)),
                        style = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                // The path to follow
                drawOval(
                    interactionGold.copy(alpha = 0.8f), Offset(c.x - rx.toPx(), c.y - ry.toPx()), Size(rx.toPx() * 2, ry.toPx() * 2),
                    style = Stroke(4.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 14.dp.toPx())))
                )
            }
            // The spoon, standing in the pot at the angle the finger has reached
            val a = turned
            val spoon = pot * 0.42f
            Sprite(
                step.marker,
                Modifier
                    .offset(x = room.cx + rx * cos(a) - spoon / 2, y = mouthY + ry * sin(a) - spoon * 0.85f)
                    .size(spoon)
                    .scale(pop.scale.value)
                    .rotate(12f * cos(a))
            )
            if (hint.visible && !dragging && !done) {
                val turn by rememberInfiniteTransition(label = "stirHint").animateFloat(
                    0f, (2 * PI).toFloat(), infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart), label = "stirHintAngle"
                )
                HintHandIcon(Modifier.offset(x = room.cx + rx * 1.4f * cos(-turn) - 24.dp, y = mouthY + ry * 2f * sin(-turn) - 24.dp))
            }
        }
        InteractionCounter(count, step.repeat, alifbaFont)
    }
}

// ---------------------------------------------------------------------------------------------
// chop
// ---------------------------------------------------------------------------------------------

/** The colours of what flies off a cut: crumbs, seeds or drops, by the food */
private fun cutBits(sprite: String): List<Color> = when (sprite) {
    "food_cucumber" -> listOf(Color(0xFF7DBE5A), Color(0xFFDDF0B8), Color(0xFFB8E0F0))
    "food_bread" -> listOf(Color(0xFFE3B97A), Color(0xFFF4DDB0), Color(0xFFC98F5A))
    "food_gourd" -> listOf(Color(0xFFF2A65A), Color(0xFFFFD9A0), Color(0xFF8CC06A))
    "food_onion" -> listOf(Color(0xFFE9D3EC), Color(0xFFFFFFFF), Color(0xFFC9A6D9))
    else -> listOf(Color(0xFFF2D38A), Color(0xFFFFFFFF))
}

/**
 * "chop": the item lies on a chopping board, with a dashed line where the next cut goes; the cuts go from its right end
 * leftwards, as a cook slices. A chef's knife waits over it, its tip resting on the board left of the cut and its
 * handle up to the right. Dragging down on the board presses the knife
 * down through the food with the finger, and a cut line grows as it goes. At the bottom the cut is made: a crunch, a
 * little buzz, bits fly from the cut, and the slice hops away to the right. Let go too soon and the knife springs back
 * up. iOS: ChopStep.
 */
@Composable
internal fun ChopStep(step: JourneyStep.Chop, count: Int, topInset: Dp, bottomInset: Dp, alifbaFont: FontFamily, onCut: () -> Unit) {
    val feedback = rememberStepFeedback()
    val hint = rememberIdleHint()
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    val currentOnCut by rememberUpdatedState(onCut)
    val done = count >= step.swipes
    val currentDone by rememberUpdatedState(done)
    val sprite = step.sprite.ifEmpty { "food_${step.item}" }
    /** How far the knife is pressed down through the next cut, 0 (up) to 1 (through) */
    val press = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    /** The newest slice hopping away from the rest, 0 to 1; and the bits flying from its cut */
    val fresh = remember { Animatable(1f) }
    val burst = remember { Animatable(1f) }
    /** When every cut is made, the pieces give a little hop together */
    val cheer = remember { Animatable(0f) }
    LaunchedEffect(count) {
        if (count == 0) return@LaunchedEffect
        launch { burst.snapTo(0f); burst.animateTo(1f, tween(650, easing = LinearEasing)) }
        fresh.snapTo(0f)
        fresh.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 260f))
        if (count >= step.swipes) { cheer.snapTo(0f); cheer.animateTo(1f, tween(700)) }
    }
    /**
     * Where cut [k] (1 = the first) is, as a share of the food's picture from its left: spread evenly over the food's
     * own body (its picture leaves room either side), so every piece is the same width
     */
    fun cutAt(k: Int): Float {
        val (_, left, right) = foodFoot(sprite)
        return right - (right - left) * k.toFloat() / (step.swipes + 1)
    }

    InteractionScene { width, height ->
        val room = KitchenRoom(width, height, topInset, bottomInset)
        // The board lies flat on the counter top (whose back edge, against the wall, is 57.4 % down the counter scene,
        // drawn the screen's width wide and centred), seen from the front and a little above, as big as the counter's
        // depth allows
        val counter = height / 2 + width * (9f / 16f) * (0.574f - 0.5f)
        val boardW = minOf(width * 0.6f, room.tall * 1.8f, (room.bottom + 10.dp - counter - 4.dp) / (BOARD_FACE + BOARD_THICK))
        val boardH = boardW * (BOARD_FACE + BOARD_THICK)
        val boardTop = maxOf(counter + 4.dp, room.bottom - boardH - room.tall * 0.04f)
        // The food sits on the board's top face, its foot towards the front
        val item = minOf(boardW * 0.7f, room.tall * 0.75f)
        val itemLeft = room.cx - item / 2
        val foot = foodFoot(sprite)
        val footY = boardTop + boardW * BOARD_FACE * 0.72f
        val itemTop = footY - item * foot.first
        val density = LocalDensity.current
        val pressPx = with(density) { (item * 0.5f).toPx() }
        val next = (count + 1).coerceAtMost(step.swipes)
        // The slices already cut have moved apart to the right, and the rest of the food a little to the left
        val spreadDp = 8.dp * count / 2
        val cutX = itemLeft + item * cutAt(next) - spreadDp
        // The knife: its tip left of the cut, its angle from up (raised) to down (through the food)
        val tipX by androidx.compose.animation.core.animateDpAsState(cutX - item * KNIFE_TIP_BACK, tween(260, easing = FastOutSlowInEasing), label = "knifeX")
        val tipY = footY
        val angle = KNIFE_DOWN + (knifeUp(step.sprite) - KNIFE_DOWN) * (if (done) 1f else 1f - press.value)
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(pressPx) {
                    var travel = 0f
                    var counted = false
                    detectDragGestures(
                        onDragStart = { hint.poke(); travel = 0f; counted = currentDone },
                        onDragEnd = {
                            hint.poke()
                            // Let go before the bottom: the knife springs back up
                            if (!counted) scope.launch { press.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = 400f)) }
                        },
                        onDragCancel = { scope.launch { press.animateTo(0f) } },
                        onDrag = { change, amount ->
                            change.consume()
                            if (counted) return@detectDragGestures
                            // The knife follows the finger down (a little up again if it goes back up)
                            travel = (travel + amount.y).coerceAtLeast(0f)
                            val k = (travel / pressPx).coerceIn(0f, 1f)
                            scope.launch { press.snapTo(k) }
                            if (k >= 1f) {
                                counted = true
                                feedback.play(JourneyEffect.Knock)
                                haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                currentOnCut()
                                // The knife lifts again, ready for the next cut
                                scope.launch { delay(120); press.animateTo(0f, tween(260, easing = FastOutSlowInEasing)) }
                            }
                        }
                    )
                }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawFlatBoard(Rect(Offset((room.cx - boardW / 2).toPx(), boardTop.toPx()), Size(boardW.toPx(), boardH.toPx())))
                // The food in (count + 1) pieces, from the left: the rest still to cut, then the slices, the newest first.
                // The newest slice hops a little away and settles; when every cut is made they all hop together.
                val itemBox = Rect(Offset(itemLeft.toPx(), itemTop.toPx()), Size(item.toPx(), item.toPx()))
                val edges = listOf(0f) + (count downTo 1).map { cutAt(it) } + 1f
                val gap = 8.dp.toPx()
                val gaps = (0 until count).map { if (it == 0) gap * fresh.value else gap }
                val spread = gaps.sum()
                val hop = sin(PI.toFloat() * fresh.value.coerceIn(0f, 1f))
                val together = sin(PI.toFloat() * cheer.value)
                val footPx = itemBox.top + itemBox.height * foot.first
                // Each piece's own shadow on the board, which stays put as the piece hops
                val bodyLeft = itemBox.left + itemBox.width * foot.second
                val bodyRight = itemBox.left + itemBox.width * foot.third
                for (k in 0 until edges.size - 1) {
                    val shift = gaps.take(k).sum() - spread / 2
                    clipRect(itemBox.left + itemBox.width * edges[k] + shift, footPx - itemBox.height * 0.1f, itemBox.left + itemBox.width * edges[k + 1] + shift, footPx + itemBox.height * 0.1f) {
                        drawOval(Color(0xFF462808).copy(alpha = 0.22f), Offset(bodyLeft + shift - itemBox.width * 0.02f, footPx - itemBox.height * 0.028f),
                            Size(bodyRight - bodyLeft + itemBox.width * 0.04f, itemBox.height * 0.06f))
                    }
                }
                for (k in 0 until edges.size - 1) {
                    val from = itemBox.left + itemBox.width * edges[k]
                    val to = itemBox.left + itemBox.width * edges[k + 1]
                    val shift = gaps.take(k).sum() - spread / 2
                    val newest = k == 1 && count > 0
                    val lift = (if (newest) 10.dp.toPx() * hop else 0f) + 8.dp.toPx() * together * (if (k % 2 == 0) 1f else 0.6f)
                    translate(left = shift, top = -lift) {
                        rotate(if (newest) 7f * hop else 0f, pivot = Offset((from + to) / 2, footPx)) {
                            // Cut off below its foot: the picture's own shadow isn't drawn on the board
                            clipRect(from, itemBox.top - 20f, to, footPx + 1f) { drawNamedSprite(sprite, itemBox) }
                        }
                    }
                }
                if (!done) {
                    // Where the next cut goes: a dashed line down the food, and the cut growing as the knife presses
                    val x = cutX.toPx()
                    val top = itemBox.top + itemBox.height * 0.18f
                    val bottom = tipY.toPx()
                    drawLine(Color.White.copy(alpha = 0.9f), Offset(x, top), Offset(x, bottom), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 7.dp.toPx())))
                    if (press.value > 0f) drawLine(Color(0x99503018), Offset(x, top), Offset(x, top + (bottom - top) * press.value), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
                }
                // Bits flying from the cut just made, falling as they go
                if (count > 0 && burst.value < 1f) {
                    val colours = cutBits(sprite)
                    val cx = itemBox.left + itemBox.width * cutAt(count) - spread / 2
                    val cy = itemBox.top + itemBox.height * 0.45f
                    val t = burst.value
                    for (n in 0 until 12) {
                        val a = (n * 137.5f + count * 40f) * PI.toFloat() / 180f
                        val v = (0.6f + (n % 4) * 0.25f) * item.toPx() * 0.45f
                        val px = cx + cos(a) * v * t
                        val py = cy - abs(sin(a)) * v * t * 0.8f + item.toPx() * 0.9f * t * t
                        drawCircle(colours[n % colours.size].copy(alpha = 1f - t), radius = (3f + (n % 3) * 1.6f) * density.density, center = Offset(px, py))
                    }
                }
            }
            Canvas(Modifier.fillMaxSize()) { drawChefKnife(Offset(tipX.toPx(), tipY.toPx()), item.toPx(), angle) }
            if (hint.visible && !done) {
                val drop by rememberInfiniteTransition(label = "chopHint").animateFloat(0f, 1f, infiniteRepeatable(tween(1100), RepeatMode.Restart), label = "chopHintY")
                HintHandIcon(Modifier.offset(x = cutX - 24.dp, y = itemTop - 10.dp + item * 0.7f * drop))
            }
        }
        InteractionCounter(count, step.swipes, alifbaFont)
    }
}

/** The chop's knife: how far left of the cut its tip rests, how low (in the item's picture), and its angle up and down */
private const val KNIFE_TIP_BACK = 0.3f
private const val KNIFE_DOWN = -24f
/** Raised, the blade clears the item at the cut: higher over the tall ones (the gourd, the onion) */
private fun knifeUp(sprite: String): Float = if (sprite == "food_gourd" || sprite == "food_onion") -60f else -50f

/**
 * A chef's knife seen from the side: its tip at [tip], the edge running to the right along [angle]
 * (degrees, negative tips the handle up), the blade above the edge and the wooden handle beyond it.
 * [item] is the size of the food it cuts. iOS: drawChefKnife.
 */
internal fun DrawScope.drawChefKnife(tip: Offset, item: Float, angle: Float) {
    val blade = item * 0.6f
    val depth = item * 0.13f
    val handle = item * 0.36f
    val thick = item * 0.085f
    rotate(angle, pivot = tip) {
        translate(tip.x, tip.y) {
            val shape = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, 0f)
                lineTo(blade, 0f)
                lineTo(blade, -depth)
                lineTo(blade * 0.25f, -depth * 0.95f)
                quadraticBezierTo(blade * 0.05f, -depth * 0.7f, 0f, 0f)
                close()
            }
            drawPath(shape, Color(0xFFDCE4EE))
            drawPath(shape, Color(0xFF9AA6B8), style = Stroke(item * 0.008f))
            drawLine(Color.White.copy(alpha = 0.7f), Offset(blade * 0.2f, -depth * 0.25f), Offset(blade * 0.95f, -depth * 0.25f), strokeWidth = item * 0.012f)
            // The bolster, the handle and its rivets
            drawRoundRect(Color(0xFF8A94A6), Offset(blade - 1f, -depth * 1.05f), Size(item * 0.035f, depth * 1.1f), CornerRadius(item * 0.01f))
            val hx = blade + item * 0.03f
            drawRoundRect(Color(0xFF5E3A26), Offset(hx, -depth * 0.5f - thick / 2), Size(handle, thick), CornerRadius(thick / 2))
            for (f in listOf(0.25f, 0.5f, 0.75f)) drawCircle(Color(0xFFE3BE7E), thick * 0.16f, Offset(hx + handle * f, -depth * 0.5f))
        }
    }
}

// ---------------------------------------------------------------------------------------------
// pour
// ---------------------------------------------------------------------------------------------

/** How far the container tips while it pours, and where its mouth is, as fractions of its picture */
private const val POUR_TILT = -60f
private fun mouthOf(sprite: String): Offset = when (sprite) {
    "food_olive_oil", "food_vinegar" -> Offset(0.5f, 0.2f)
    "food_honey" -> Offset(0.5f, 0.33f)
    // A sack: its open top
    "food_barley", "food_lentils", "food_salt" -> Offset(0.5f, 0.42f)
    // The cooking pot: the left of its rim
    "pot" -> Offset(0.2f, 0.32f)
    // Jugs: the spout at the top left
    else -> Offset(0.29f, 0.25f)
}

/**
 * Where the poured thing goes in each target, as fractions of its picture. A cup fills from the
 * bottom up inside its sides; a bowl, pot or dish fills at its rim; bread is drizzled on top.
 */
private sealed interface PourInto {
    /** Tapered sides from the rim (top, left to right) down to the base */
    data class Glass(val top: Float, val bottom: Float, val topLeft: Float, val topRight: Float, val bottomLeft: Float, val bottomRight: Float) : PourInto
    /** A rim seen at an angle: the surface grows inside it */
    data class Rim(val cx: Float, val cy: Float, val rx: Float, val ry: Float) : PourInto
    /** A puddle spreading on top */
    data class Spread(val cx: Float, val cy: Float, val rx: Float, val ry: Float) : PourInto
}

private fun pourInto(to: String): PourInto = when (to) {
    "cup" -> PourInto.Glass(0.38f, 0.83f, 0.35f, 0.65f, 0.38f, 0.62f)
    "bowl" -> PourInto.Rim(0.5f, 0.49f, 0.31f, 0.07f)
    "pot" -> PourInto.Rim(0.5f, 0.31f, 0.29f, 0.06f)
    "dish" -> PourInto.Rim(0.5f, 0.63f, 0.23f, 0.06f)
    else -> PourInto.Spread(0.5f, 0.55f, 0.3f, 0.17f)
}

/** The rim's height in the target, as a fraction of its picture: the mouth pours from just above it */
private fun rimOf(into: PourInto): Float = when (into) {
    is PourInto.Glass -> into.top
    is PourInto.Rim -> into.cy - into.ry
    is PourInto.Spread -> into.cy - into.ry
}

/** A bottle or jar pours from higher than a jug, so its body stays clear of a low dish: by this share of its size */
private fun liftOf(sprite: String): Float = when (sprite) {
    "food_olive_oil", "food_vinegar" -> 0.32f
    "food_honey" -> 0.3f
    // The pot is wide: held a touch higher, leaning on the bowl's rim as it pours
    "pot" -> 0.06f
    else -> 0f
}

/** A low target (a dish, bread) is drawn bigger, and set lower, so it reads at the size of a cup */
/** Where the bread's body ends in its picture (its shadow is drawn further down): it lies on a plate from there. iOS: breadFoot. */
private const val BREAD_FOOT = 0.818f
private fun growOf(to: String): Float = when (to) { "dish" -> 1.5f; "bread" -> 1.2f; else -> 1f }
private fun dropOf(to: String): Float = if (to == "dish") 0.25f else 0f

/** Where the stream lands in the target at [fill], as fractions of its picture */
private fun landing(into: PourInto, fill: Float): Offset = when (into) {
    is PourInto.Glass -> Offset(0.5f, into.bottom - (into.bottom - into.top - 0.04f) * fill)
    is PourInto.Rim -> Offset(into.cx, into.cy)
    is PourInto.Spread -> Offset(into.cx, into.cy)
}

/** Draws what has been poured into the target, filling [box] as its picture does. */
/** How long a bottle or sack takes to tip in what it holds, honey longer; and a piece to drop in */
private const val TIP_IN_MS = 1100
private const val DRIZZLE_MS = 1700
private const val DROP_IN_MS = 450

/**
 * A pot, bowl, dish or cup as a drag target in the kitchen: its picture with what is in it. What
 * is dragged to it goes in as it really would: a bottle or jar appears over it, tips, and pours
 * (honey in a thin wavy drizzle), a sack tips its grains in, a piece drops in; then the bottle or
 * sack is gone and only what it held is left. [held] is what earlier steps put in, [added] the
 * sprites dragged to it in this step. iOS: VesselTarget.
 */
@Composable
internal fun VesselTarget(sprite: String, vessel: String, held: List<String>, added: List<String>, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(1f) }
    var seen by remember { mutableStateOf(added.size) }
    val newest = added.lastOrNull()
    val kind = newest?.let(::kitchenContent)
    LaunchedEffect(added.size) {
        if (added.size > seen && kind != null) {
            progress.snapTo(0f)
            val ms = when { kind.startsWith("piece:") -> DROP_IN_MS; kind == "liquid:honey" -> DRIZZLE_MS; else -> TIP_IN_MS }
            seen = added.size
            progress.animateTo(1f, tween(ms, easing = LinearEasing))
        } else seen = added.size
    }
    val p = progress.value
    val pouring = kind != null && !kind.startsWith("piece:")
    // A bottle or sack: in while it tips (the first fifth), pouring, then back and gone (the last fifth)
    val lastFill = when { kind == null -> 1f; pouring -> ((p - 0.2f) / 0.6f).coerceIn(0f, 1f); else -> p }
    Canvas(modifier.fillMaxSize()) {
        drawNamedSprite(sprite, Rect(Offset.Zero, size))
        drawContents(vessel, held + added.map(::kitchenContent), size, lastFill)
        if (pouring && p < 1f && newest != null) drawTippingIn(newest, kind!!, vessel, p, size)
    }
}

/** The bottle, jar or sack over the target at [p] of its tip-in: tilting, pouring its stream or grains to the middle of the rim, tilting back and fading */
private fun DrawScope.drawTippingIn(sprite: String, content: String, vessel: String, p: Float, box: Size) {
    val into = pourInto(vessel)
    val rim = when (into) {
        is PourInto.Rim -> Offset(into.cx * box.width, into.cy * box.height)
        is PourInto.Spread -> Offset(into.cx * box.width, into.cy * box.height)
        is PourInto.Glass -> Offset(0.5f * box.width, into.top * box.height)
    }
    val c = box.width * 0.5f
    val centre = Offset(rim.x + box.width * 0.24f, rim.y - box.width * 0.5f)
    val tip = when { p < 0.2f -> p / 0.2f; p > 0.8f -> (1f - p) / 0.2f; else -> 1f }
    val angle = -70f * tip
    val alpha = if (p > 0.8f) ((1f - p) / 0.2f).coerceIn(0f, 1f) else (p / 0.08f).coerceIn(0f, 1f)
    val m = mouthOf(sprite)
    val rad = Math.toRadians(angle.toDouble())
    val rx = (m.x - 0.5f) * c
    val ry = (m.y - 0.5f) * c
    val mouth = Offset(centre.x + (rx * cos(rad) - ry * sin(rad)).toFloat(), centre.y + (rx * sin(rad) + ry * cos(rad)).toFloat())
    if (p in 0.2f..0.8f) {
        val colour = contentColour(content)
        if (content.startsWith("grains:")) {
            // Grains tumbling down in a little stream
            for (k in 0 until 8) {
                val f = ((p * 6f + k / 8f) % 1f)
                val x = mouth.x + (rim.x - mouth.x) * f + kotlin.math.sin(k * 1.7f) * box.width * 0.01f
                val y = mouth.y + (rim.y - mouth.y) * f
                drawOval(colour, Offset(x - box.width * 0.012f, y - box.width * 0.008f), Size(box.width * 0.024f, box.width * 0.016f))
            }
        } else {
            val honey = content == "liquid:honey"
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(mouth.x, mouth.y)
                if (honey) {
                    // A thin ribbon that sways as it falls
                    val steps = 12
                    for (k in 1..steps) {
                        val f = k / steps.toFloat()
                        val sway = kotlin.math.sin(f * 9f + p * 30f) * box.width * 0.025f * f
                        lineTo(mouth.x + (rim.x - mouth.x) * f + sway, mouth.y + (rim.y - mouth.y) * f)
                    }
                } else quadraticBezierTo(rim.x, (mouth.y + rim.y) / 2, rim.x, rim.y)
            }
            val thick = box.width * (if (honey) 0.018f else 0.035f)
            drawPath(path, colour, style = Stroke(thick, cap = StrokeCap.Round))
            drawPath(path, Color.White.copy(alpha = 0.3f), style = Stroke(thick * 0.3f, cap = StrokeCap.Round))
        }
    }
    rotate(angle, pivot = centre) {
        val image = SpriteImages.get(sprite)
        val r = Rect(Offset(centre.x - c / 2, centre.y - c / 2), Size(c, c))
        if (image != null) {
            drawImage(image, dstOffset = androidx.compose.ui.unit.IntOffset(r.left.roundToInt(), r.top.roundToInt()), dstSize = androidx.compose.ui.unit.IntSize(c.roundToInt(), c.roundToInt()), alpha = alpha)
        } else drawNamedSprite(sprite, r)
    }
}

// ---------------------------------------------------------------------------------------------
// What is in a pot, bowl, dish or cup
// ---------------------------------------------------------------------------------------------

/**
 * What a food becomes once it is in a pot, bowl, dish or cup, by its sprite: a liquid poured in
 * ("liquid:milk"), grains tipped out of their sack ("grains:lentils"), or a piece dropped in
 * ("piece:food_meat"). The bottle, jar or sack itself never goes in. iOS: kitchenContent.
 */
internal fun kitchenContent(sprite: String): String = when (sprite) {
    "food_milk" -> "liquid:milk"
    "food_water" -> "liquid:water"
    "food_broth" -> "liquid:broth"
    "food_honey" -> "liquid:honey"
    "food_olive_oil" -> "liquid:olive-oil"
    "food_vinegar" -> "liquid:vinegar"
    "food_barley" -> "grains:barley"
    "food_lentils" -> "grains:lentils"
    "food_salt" -> "grains:salt"
    else -> "piece:$sprite"
}

/** The things in the kitchen that hold what is put in them, by their pour name; a drag target is one when its id or picture matches. iOS: vesselOf. */
internal fun vesselOf(id: String, sprite: String): String? = listOf("pot", "bowl", "dish", "cup").firstOrNull { it == id || pourTargetSprite(it) == sprite }

/** The colour of a content in its target */
private fun contentColour(content: String): Color {
    val name = content.substringAfter(':')
    return when {
        content.startsWith("grains:") -> grainColour(name)
        else -> liquidColour(name)
    }
}

private fun grainColour(name: String): Color = when (name) {
    "lentils" -> Color(0xFFE8843A)
    "salt" -> Color(0xFFF4F4F2)
    else -> Color(0xFFE3C27A)
}

private fun grainDot(name: String): Color = when (name) {
    "lentils" -> Color(0xFFF7B26A)
    "salt" -> Color(0xFFD9DEE6)
    else -> Color(0xFFC9A55A)
}

/**
 * What is in a target (its pour name [to]), in the order it went in, drawn in its picture of
 * [box]. The first liquid or grains fill it; a later liquid is a smaller pool on top (water mixes
 * in and lightens what is there); later grains scatter over it; pieces sit in it at the rim, on
 * top of everything. The last content is [lastFill] of the way in: a liquid or grains still
 * filling, a piece still falling. iOS: drawContents.
 */
internal fun DrawScope.drawContents(to: String, contents: List<String>, box: Size, lastFill: Float = 1f, all: Float = 1f, drop: Float = 0.6f) {
    if (contents.isEmpty() || all <= 0f) return
    val into = pourInto(to)
    var under: Color? = null
    contents.forEachIndexed { i, content ->
        if (content.startsWith("piece:")) return@forEachIndexed
        val fill = (if (i == contents.lastIndex) lastFill else 1f) * all
        val name = content.substringAfter(':')
        val colour = contentColour(content)
        val below = under
        if (content.startsWith("grains:")) drawGrains(into, name, fill, scattered = below != null, box = box)
        else when {
            below == null -> drawPoured(into, fill, colour, box)
            name == "water" -> drawPoured(into, fill, withWater(below), box)
            name == "honey" -> drawDrizzle(into, fill, colour, box)
            else -> drawPoured(into, fill * ON_TOP, colour, box)
        }
        under = if (below != null && name == "water") withWater(below) else colour
    }
    val pieces = contents.withIndex().filter { it.value.startsWith("piece:") }
    if (pieces.isEmpty()) return
    // Pieces sit in the target's mouth, side by side, the newest falling into place
    val (cx, cy, rx) = when (into) {
        is PourInto.Rim -> Triple(into.cx, into.cy, into.rx)
        is PourInto.Spread -> Triple(into.cx, into.cy, into.rx)
        is PourInto.Glass -> Triple(0.5f, into.top + 0.05f, (into.topRight - into.topLeft) / 2)
    }
    val n = pieces.size
    val piece = box.width * (if (n <= 2) 0.4f else 0.32f)
    val spread = box.width * rx * 1.2f
    // They sink into it: cut off at the front of the rim, as if inside
    val ry = when (into) { is PourInto.Rim -> into.ry; is PourInto.Spread -> into.ry; is PourInto.Glass -> 0.04f }
    val mouthArea = androidx.compose.ui.graphics.Path().apply {
        addOval(Rect(Offset((cx - rx) * box.width, (cy - ry) * box.height), Size(rx * 2 * box.width, ry * 2 * box.height)))
        addRect(Rect(0f, -box.height, box.width, cy * box.height))
    }
    clipPath(mouthArea) {
        pieces.forEachIndexed { k, (i, content) ->
            val falling = maxOf(if (i == contents.lastIndex) 1f - lastFill else 0f, 1f - all)
            val x = box.width * cx + (if (n == 1) 0f else (k - (n - 1) / 2f) * spread / (n - 1).coerceAtLeast(1))
            val y = box.height * cy - piece * 0.12f - (if (k % 2 == 1) piece * 0.08f else 0f) - falling * box.height * drop
            drawNamedSprite(content.substringAfter(':'), Rect(Offset(x - piece / 2, y - piece / 2), Size(piece, piece)))
        }
    }
}

/** Honey on top of something: a thin ribbon zigzagging over the surface, [fill] of it drizzled so far */
private fun DrawScope.drawDrizzle(into: PourInto, fill: Float, colour: Color, box: Size) {
    if (fill <= 0f) return
    val (cx, cy, rx, ry) = when (into) {
        is PourInto.Rim -> listOf(into.cx, into.cy, into.rx, into.ry)
        is PourInto.Spread -> listOf(into.cx, into.cy, into.rx, into.ry)
        is PourInto.Glass -> listOf(0.5f, into.top + 0.05f, (into.topRight - into.topLeft) / 2, 0.04f)
    }
    val ribbon = androidx.compose.ui.graphics.Path().apply {
        for (j in 0..24) {
            val q = j / 24f * fill
            val x = (cx - rx * 0.6f + rx * 1.2f * q) * box.width
            val y = (cy + ry * 0.45f * kotlin.math.sin(q * PI.toFloat() * 4)) * box.height
            if (j == 0) moveTo(x, y) else lineTo(x, y)
        }
    }
    drawPath(ribbon, colour, style = Stroke(box.width * 0.022f, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
}

/** The colour of what is in a pot, seen from above: its top liquid or grains (water mixed in), broth when there is nothing to go by */
/**
 * What water does to what is already there: it thins it, a little lighter but the same colour (lentils and water make an
 * orange soup, broth and water a golden one), never mixing in water's own blue, which turned soups a cement grey.
 * iOS: withWater.
 */
private fun withWater(below: Color): Color = androidx.compose.ui.graphics.lerp(below, Color.White, 0.15f)

internal fun contentsColour(contents: List<String>): Color {
    var top: Color? = null
    for (content in contents) {
        if (content.startsWith("piece:") || content == "liquid:honey" && top != null) continue
        val colour = contentColour(content)
        val below = top
        top = if (below != null && content == "liquid:water") withWater(below) else colour
    }
    return top ?: liquidColour("broth")
}

/** Grains tipped in: a heap inside the rim with a grainy top, or, over a liquid already there, grains scattered on it */
private fun DrawScope.drawGrains(into: PourInto, name: String, fill: Float, scattered: Boolean, box: Size) {
    if (fill <= 0f) return
    val (cx, cy, rx, ry) = when (into) {
        is PourInto.Rim -> listOf(into.cx, into.cy, into.rx, into.ry)
        is PourInto.Spread -> listOf(into.cx, into.cy, into.rx, into.ry)
        is PourInto.Glass -> listOf(0.5f, into.top + 0.05f, (into.topRight - into.topLeft) / 2, 0.04f)
    }
    val w = box.width
    val h = box.height
    val k = 0.5f + 0.5f * fill
    val y = cy + ry * 0.9f * (1f - fill)
    if (!scattered) drawOval(grainColour(name), Offset((cx - rx * k) * w, (y - ry * k) * h), Size(rx * k * 2 * w, ry * k * 2 * h))
    val dots = if (scattered) 10 else 18
    for (d in 0 until dots) {
        // Fixed places spread over the surface, so the grains don't jump about
        val a = d * 2.39996f
        val r = kotlin.math.sqrt((d + 0.5f) / dots)
        if (d.toFloat() / dots > fill) break
        val px = (cx + rx * k * 0.85f * r * kotlin.math.cos(a)) * w
        val py = (y + ry * k * 0.75f * r * kotlin.math.sin(a)) * h
        drawOval(if (scattered) grainColour(name) else grainDot(name), Offset(px - w * 0.012f, py - w * 0.007f), Size(w * 0.024f, w * 0.014f))
    }
}

private fun DrawScope.drawPoured(into: PourInto, fill: Float, colour: Color, box: Size) {
    if (fill <= 0f) return
    val w = box.width
    val h = box.height
    when (into) {
        is PourInto.Glass -> {
            // The liquid inside the sides, from the base up to its level, with a lighter surface
            val level = into.bottom - (into.bottom - into.top - 0.04f) * fill
            fun leftAt(y: Float) = into.bottomLeft + (into.topLeft - into.bottomLeft) * (into.bottom - y) / (into.bottom - into.top)
            fun rightAt(y: Float) = into.bottomRight + (into.topRight - into.bottomRight) * (into.bottom - y) / (into.bottom - into.top)
            val body = androidx.compose.ui.graphics.Path().apply {
                moveTo(leftAt(level) * w, level * h)
                lineTo(rightAt(level) * w, level * h)
                lineTo(into.bottomRight * w, (into.bottom - 0.01f) * h)
                lineTo(into.bottomLeft * w, (into.bottom - 0.01f) * h)
                close()
            }
            drawPath(body, colour.copy(alpha = 0.85f))
            val sw = (rightAt(level) - leftAt(level)) * w
            drawOval(colour.copy(alpha = 0.95f), Offset(leftAt(level) * w, level * h - sw * 0.09f), Size(sw, sw * 0.18f))
            drawOval(Color.White.copy(alpha = 0.4f), Offset(leftAt(level) * w + sw * 0.15f, level * h - sw * 0.05f), Size(sw * 0.3f, sw * 0.06f))
        }
        is PourInto.Rim -> {
            // The surface rises to the rim: small and low at first, filling the rim when full
            val k = 0.5f + 0.5f * fill
            val cy = into.cy + into.ry * 0.9f * (1f - fill)
            drawOval(colour.copy(alpha = 0.95f), Offset((into.cx - into.rx * k) * w, (cy - into.ry * k) * h), Size(into.rx * k * 2 * w, into.ry * k * 2 * h))
            drawOval(Color.White.copy(alpha = 0.35f), Offset((into.cx - into.rx * k * 0.5f) * w, (cy - into.ry * k * 0.5f) * h), Size(into.rx * k * 0.5f * w, into.ry * k * 0.4f * h))
        }
        is PourInto.Spread -> {
            // A glossy puddle that spreads, with a few drips over the edge
            drawOval(colour.copy(alpha = 0.9f), Offset((into.cx - into.rx * fill) * w, (into.cy - into.ry * fill) * h), Size(into.rx * fill * 2 * w, into.ry * fill * 2 * h))
            for (k in 0 until 3) {
                val x = (into.cx + (k - 1) * into.rx * 0.6f * fill) * w
                drawOval(colour.copy(alpha = 0.9f), Offset(x - 0.02f * w, (into.cy + into.ry * 0.7f * fill) * h), Size(0.04f * w, 0.1f * h * fill))
            }
            drawOval(Color.White.copy(alpha = 0.35f), Offset((into.cx - into.rx * 0.5f * fill) * w, (into.cy - into.ry * 0.6f * fill) * h), Size(into.rx * 0.6f * fill * w, into.ry * 0.3f * fill * h))
        }
    }
}

/**
 * "pour": the container stands to the right of what it fills. Dragged near it, it settles above the
 * target and tips over; a stream falls from its mouth into the target, which fills (a cup from the
 * bottom up, a bowl or pot at its rim, bread under a spreading drizzle). Then it goes back. Honey is slow.
 */
@Composable
internal fun PourStep(step: JourneyStep.Pour, done: Boolean, topInset: Dp, bottomInset: Dp, onFull: () -> Unit) {
    val feedback = rememberStepFeedback()
    val hint = rememberIdleHint()
    val currentOnFull by rememberUpdatedState(onFull)
    var drag by remember { mutableStateOf(Offset.Zero) }
    var dragging by remember { mutableStateOf(false) }
    /** The container has been brought to the target: it stays in place and pours until the target is full */
    var pouring by remember { mutableStateOf(false) }
    var fill by remember { mutableFloatStateOf(if (done) 1f else 0f) }
    // From the pot, the soup pours in its own colour
    val fromPot = step.from == "pot"
    val colour = if (fromPot) contentsColour(step.fromContents) else liquidColour(step.from)
    val into = remember(step.to) { pourInto(step.to) }
    val sprite = step.fromSprite.ifEmpty { "food_water" }
    val pourMs = if (step.slow) (POUR_MS * HONEY_FACTOR).toLong() else POUR_MS
    val tilt by androidx.compose.animation.core.animateFloatAsState(if (pouring) POUR_TILT else 0f, tween(320), label = "pourTilt")
    val glide = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    InteractionScene { width, height ->
        val room = KitchenRoom(width, height, topInset, bottomInset)
        val base = minOf(room.tall * 0.8f, width * 0.3f)
        val target = base * growOf(step.to)
        val targetX = room.cx - width * 0.06f
        val targetTop = room.bottom - target + target * dropOf(step.to)
        val jug = base * 0.9f
        // The jug, bottle or pot stands on the counter beside the target, on the same line, until it is picked up
        val home = Offset(minOf(targetX + target / 2 + jug * 0.62f, width - jug / 2 - 10.dp).value, (room.bottom - jug / 2).value)
        // Where the container pours from: its mouth, once tipped, comes over the target's middle
        val mouth = mouthOf(sprite)
        val rad = Math.toRadians(POUR_TILT.toDouble())
        val rx = (mouth.x - 0.5f) * jug.value
        val ry = (mouth.y - 0.5f) * jug.value
        val tippedX = (rx * kotlin.math.cos(rad) - ry * kotlin.math.sin(rad)).toFloat()
        val tippedY = (rx * kotlin.math.sin(rad) + ry * kotlin.math.cos(rad)).toFloat()
        val land = landing(into, fill)
        val pourAt = Offset(targetX.value - tippedX, targetTop.value + target.value * (rimOf(into) - 0.1f) - tippedY - jug.value * liftOf(sprite))
        val density = LocalDensity.current
        val free = Offset(home.x + with(density) { drag.x.toDp().value }, home.y + with(density) { drag.y.toDp().value })
        // While pouring the container glides to its place over the target; otherwise it follows the finger
        val at = if (pouring || glide.value > 0f) Offset(free.x + (pourAt.x - free.x) * glide.value, free.y + (pourAt.y - free.y) * glide.value) else free
        val near = !done && !pouring && kotlin.math.hypot(free.x - pourAt.x, free.y - pourAt.y) < target.value * 0.55f

        LaunchedEffect(near) { if (near) pouring = true }
        LaunchedEffect(pouring) {
            if (!pouring) return@LaunchedEffect
            glide.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
            feedback.play(JourneyEffect.Pour)
            while (fill < 1f) {
                delay(40)
                fill = (fill + 40f / pourMs).coerceAtMost(1f)
            }
            delay(150)
            drag = Offset.Zero
            // Finish before letting go of "pouring": changing it restarts this effect, which cancels whatever
            // is still running in it, so the glide home runs in its own scope
            currentOnFull()
            scope.launch { glide.animateTo(0f, tween(380, easing = FastOutSlowInEasing)) }
            pouring = false
        }

        Box(Modifier.fillMaxSize()) {
            // What is filled, and what is in it
            Canvas(Modifier.offset(x = targetX - target / 2, y = targetTop).size(target)) {
                if (step.to == "bread") {
                    // The bread lies on a plate, its foot on the plate's middle, not on the counter with its shadow under it
                    val t = size.width
                    drawNamedSprite("plate", Rect(Offset(-0.125f * t, -0.06f * t), Size(1.25f * t, 1.25f * t)))
                    clipRect(-t, -t, 2 * t, BREAD_FOOT * t + 1f) { drawNamedSprite(pourTargetSprite(step.to), Rect(Offset.Zero, size)) }
                } else drawNamedSprite(pourTargetSprite(step.to), Rect(Offset.Zero, size))
                // What is already in it stays (earlier pours, the bread pieces), and this pour goes in with it.
                // Poured from the pot, everything cooked in it comes into the bowl.
                if (fromPot) {
                    drawContents(step.to, step.before, size)
                    drawContents(step.to, step.fromContents.filterNot { it.startsWith("piece:") }, size, all = fill)
                    // The pieces (the gourd, the meat) only show in the bowl: they slip in over the second half of the pour
                    drawContents(step.to, step.fromContents.filter { it.startsWith("piece:") }, size, all = ((fill - 0.5f) / 0.5f).coerceIn(0f, 1f), drop = 0.12f)
                } else drawContents(step.to, step.before + "liquid:${step.from}", size, lastFill = fill)
            }
            // The stream: straight down from the tipped mouth to where it lands
            if (pouring && glide.value >= 1f && fill < 1f) Canvas(Modifier.fillMaxSize()) {
                val top = Offset((at.x + tippedX).dp.toPx(), (at.y + tippedY).dp.toPx())
                val bottomY = (targetTop + target * land.y).toPx()
                val x = (targetX + target * (land.x - 0.5f)).toPx()
                val wobble = 2.dp.toPx() * kotlin.math.sin(fill * 60f)
                val thick = (if (step.slow) 9 else 7).dp.toPx()
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(top.x, top.y)
                    quadraticBezierTo(x + wobble, (top.y + bottomY) / 2, x, bottomY)
                }
                drawPath(path, colour, style = Stroke(thick, cap = StrokeCap.Round))
                drawPath(path, Color.White.copy(alpha = 0.35f), style = Stroke(thick * 0.3f, cap = StrokeCap.Round))
                // A little splash where it lands
                drawOval(colour, Offset(x - thick * 1.4f, bottomY - thick * 0.4f), Size(thick * 2.8f, thick * 0.8f))
            }
            Canvas(
                Modifier
                    .offset(x = at.x.dp - jug / 2, y = at.y.dp - jug / 2)
                    .size(jug)
                    .graphicsLayer { rotationZ = tilt }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { hint.poke(); dragging = true },
                            onDragEnd = { dragging = false; if (!pouring) drag = Offset.Zero },
                            onDragCancel = { dragging = false; if (!pouring) drag = Offset.Zero },
                            onDrag = { change, amount -> change.consume(); if (!pouring) drag += amount }
                        )
                    }
            ) {
                drawNamedSprite(sprite, Rect(Offset.Zero, size))
                // The tipped pot shows its soup going down as it pours out; the pieces are in the bowl, not left hanging in the pot
                if (fromPot) drawContents("pot", step.fromContents.filterNot { it.startsWith("piece:") }, size, all = 1f - fill * 0.75f)
            }
            if (hint.visible && !dragging && !done && !pouring) {
                val t by rememberInfiniteTransition(label = "pourHint").animateFloat(0f, 1f, infiniteRepeatable(tween(1600), RepeatMode.Restart), label = "pourHintT")
                HintHandIcon(Modifier.offset(x = (home.x + (pourAt.x - home.x) * t).dp - 24.dp, y = (home.y + (pourAt.y - home.y) * t).dp - 24.dp))
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// cook
// ---------------------------------------------------------------------------------------------

/** "cook": the pot bubbles (or the oven glows) for the step's seconds, with a ring filling beside it. Nothing to do but watch. */
@Composable
internal fun CookStep(step: JourneyStep.Cook, done: Boolean, topInset: Dp, bottomInset: Dp, onCooked: () -> Unit) {
    val feedback = rememberStepFeedback()
    val currentOnCooked by rememberUpdatedState(onCooked)
    val progress = remember { Animatable(if (done) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (done) return@LaunchedEffect
        progress.animateTo(1f, tween(step.seconds * 1000, easing = LinearEasing))
        feedback.play(JourneyEffect.Sparkle)
        currentOnCooked()
    }
    val bubble by rememberInfiniteTransition(label = "cook").animateFloat(0f, 1f, infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart), label = "cookBubble")
    InteractionScene { width, height ->
        val room = KitchenRoom(width, height, topInset, bottomInset)
        val oven = step.vessel == "oven"
        // A pot cooks on the stove; the oven stands on its own
        val place = PotOnStove(room, width)
        val size = if (oven) minOf(room.tall * 0.95f, width * 0.42f) else place.pot
        val left = room.cx - size / 2
        val top = if (oven) room.cy - size / 2 else place.potTop
        if (!oven) Canvas(Modifier.fillMaxSize()) {
            drawStove(Rect(Offset(place.stoveLeft.toPx(), place.stoveTop.toPx()), Size(place.stoveWidth.toPx(), place.stoveHeight.toPx())), bubble)
        }
        Canvas(Modifier.offset(x = left, y = top).size(size)) {
            drawNamedSprite(step.vessel, Rect(Offset.Zero, this.size))
            if (!oven) drawContents("pot", step.contents, this.size)
            val cooking = progress.value < 1f
            if (oven) {
                // The window glows warmer as it roasts
                val glow = 0.25f + 0.35f * progress.value + 0.1f * sin(bubble * 2 * PI.toFloat())
                drawRoundRect(Color(0xFFFF9A3C).copy(alpha = glow.coerceIn(0f, 1f)), Offset(this.size.width * 0.22f, this.size.height * 0.38f), Size(this.size.width * 0.56f, this.size.height * 0.34f), CornerRadius(14.dp.toPx()))
            } else if (cooking || done) {
                // Bubbles rise from the pot and steam curls up
                for (k in 0 until 6) {
                    val t = (bubble + k / 6f) % 1f
                    val x = this.size.width * (0.3f + 0.4f * ((k * 37) % 10) / 10f)
                    val y = this.size.height * (0.32f - 0.1f * t)
                    drawCircle(Color.White.copy(alpha = 0.8f * (1f - t)), (5 + 6 * t).dp.toPx(), Offset(x, y), style = Stroke(2.dp.toPx()))
                }
                for (k in 0 until 3) {
                    val t = (bubble + k / 3f) % 1f
                    drawCircle(Color.White.copy(alpha = 0.35f * (1f - t)), (14 + 16 * t).dp.toPx(), Offset(this.size.width * (0.38f + 0.12f * k), this.size.height * (0.18f - 0.16f * t)))
                }
            }
        }
        // The ring: how long is left
        val ring = 56.dp
        Canvas(Modifier.offset(x = left + size - ring * 0.4f, y = top).size(ring).shadow(4.dp, CircleShape).background(Color.White, CircleShape)) {
            val inset = 7.dp.toPx()
            drawArc(journeyDisabled.copy(alpha = 0.5f), 0f, 360f, false, Offset(inset, inset), Size(this.size.width - inset * 2, this.size.height - inset * 2), style = Stroke(6.dp.toPx()))
            drawArc(interactionGold, -90f, 360f * progress.value, false, Offset(inset, inset), Size(this.size.width - inset * 2, this.size.height - inset * 2), style = Stroke(6.dp.toPx(), cap = StrokeCap.Round))
            if (progress.value >= 1f) {
                val c = center
                drawLine(interactionGold, c + Offset(-9.dp.toPx(), 0f), c + Offset(-2.dp.toPx(), 7.dp.toPx()), 4.dp.toPx(), StrokeCap.Round)
                drawLine(interactionGold, c + Offset(-2.dp.toPx(), 7.dp.toPx()), c + Offset(10.dp.toPx(), -7.dp.toPx()), 4.dp.toPx(), StrokeCap.Round)
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// serve
// ---------------------------------------------------------------------------------------------

/** The word that floats up as the bite is taken */
internal const val KITCHEN_BISMILLAH = "Bismillah"

/**
 * "serve": the finished dish comes out with a bounce. "Bismillah" waits above it; tapping the dish
 * takes a bite: a little bite comes out of it, with sparkles.
 */
@Composable
internal fun ServeStep(step: JourneyStep.Serve, done: Boolean, topInset: Dp, bottomInset: Dp, alifbaFont: FontFamily, onBite: () -> Unit) {
    val feedback = rememberStepFeedback()
    val hint = rememberIdleHint()
    val scope = rememberCoroutineScope()
    val enter = remember { Animatable(if (done) 1f else 0f) }
    val sparkle = remember { Animatable(if (done) 1f else 0f) }
    var bitten by remember { mutableStateOf(done) }
    LaunchedEffect(Unit) { enter.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)) }
    InteractionScene { width, height ->
        val room = KitchenRoom(width, height, topInset, bottomInset)
        val dish = minOf(room.tall * 0.8f, width * 0.36f)
        val left = room.cx - dish / 2
        val top = room.cy - dish / 2 + room.tall * 0.08f
        Box(Modifier.fillMaxSize()) {
            Canvas(
                Modifier
                    .offset(x = left, y = top)
                    .size(dish)
                    .scale(enter.value)
                    .clickable(enabled = !bitten, interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        bitten = true
                        hint.poke()
                        feedback.play(JourneyEffect.Sparkle)
                        scope.launch { sparkle.animateTo(1f, tween(900)) }
                        onBite()
                    }
            ) {
                drawNamedSprite(step.dish, Rect(Offset.Zero, size))
                if (bitten) {
                    // Sparkles round the dish: it was delicious
                    for (k in 0 until 8) {
                        val a = k * PI.toFloat() / 4f
                        val r = size.width * (0.45f + 0.15f * sparkle.value)
                        drawCircle(interactionGold.copy(alpha = 1f - sparkle.value * 0.6f), (4 + 3 * (k % 2)).dp.toPx(), center + Offset(r * cos(a), r * sin(a)))
                    }
                }
            }
            // "Bismillah", in gold over the dish
            Text(
                KITCHEN_BISMILLAH, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = room.top - 8.dp)
                    .offset(y = if (bitten) (-10).dp * sparkle.value else 0.dp)
                    .scale(enter.value)
                    .shadow(4.dp, CircleShape)
                    .background(interactionGold, CircleShape)
                    .padding(horizontal = 18.dp, vertical = 6.dp)
            )
            if (hint.visible && !bitten) HintHandIcon(Modifier.offset(x = room.cx + dish * 0.2f - 24.dp, y = top + dish * 0.5f - 24.dp))
        }
    }
}
