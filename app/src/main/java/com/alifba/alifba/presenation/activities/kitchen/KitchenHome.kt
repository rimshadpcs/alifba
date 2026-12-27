package com.alifba.alifba.presenation.activities.kitchen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.alifba.alifba.presenation.activities.journey.HintHandIcon
import com.alifba.alifba.presenation.activities.journey.drawStove
import com.alifba.alifba.presenation.activities.safari.ZooArt
import com.alifba.alifba.presenation.activities.safari.safariBlue
import com.alifba.alifba.presenation.activities.safari.safariGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

// The kitchen home: the room itself is the recipe book. Each recipe lives in the thing it is made
// with (the fruit basket, the stove, the bread basket, the cupboard, the oven, the door); tapping it
// opens it and its recipes come out. The dishes cooked so far stand on the shelf on the wall, which
// fills up and gets a decoration with each badge. Now and then someone knocks at the door, asking
// for a dish. Rumi, the kitten from the garden, sleeps by the oven. iOS has the same in KitchenHome.swift.

/** The things in the room a recipe can live in (the content's "place") */
internal object KitchenPlace {
    const val DOOR = "door"
    const val CUPBOARD = "cupboard"
    const val STOVE = "stove"
    const val OVEN = "oven"
    const val FRUIT = "fruit"
    const val BREAD = "bread"

    fun label(place: String): String = when (place) {
        DOOR -> "The door"
        CUPBOARD -> "The cupboard"
        STOVE -> "The stove"
        OVEN -> "The oven"
        FRUIT -> "The fruit basket"
        BREAD -> "The bread basket"
        else -> ""
    }
}

/** How long after coming home the next recipe is invited: a little longer after cooking, while the dish pops onto the shelf */
private const val INVITE_AFTER_MS = 900L
private const val INVITE_AFTER_COOKED_MS = 2200L
/** How long the cat stays awake after a tap */
private const val CAT_AWAKE_MS = 2500L

private val homeWall = Color(0xFFF6E7CF)
private val homeTile = Color(0xFFEBD9BC)
private val homeTileStar = Color(0x557FA6C9)
private val homeFloor = Color(0xFFC98F5A)
private val homeFloorEdge = Color(0xFF8A5A34)
private val homeFloorLine = Color(0x55A9703F)
private val shelfWood = Color(0xFF9A6A3E)
private val shelfDark = Color(0xFF7A5030)

/**
 * Where everything in the room is, for a screen of [width] by [height] with the top bar's [top]
 * cleared and [side] kept clear at the left and right (the notch). The things on the floor stand
 * in a row, door to bread basket, spread evenly across the width and shrunk together when they
 * don't fit. iOS: HomeLayout.
 */
private class HomeLayout(val width: Dp, height: Dp, top: Dp, side: Dp) {
    val roomTop = top
    val bottom = height - 6.dp
    val tall = bottom - roomTop
    /** Where things stand: their feet are on this line */
    val floor = bottom - tall * 0.05f
    /** The floor's top edge */
    val floorTop = floor - tall * 0.06f

    private val left = maxOf(12.dp, side + 8.dp)
    private val unit0 = minOf(tall, width * 0.45f)
    /** How wide each thing's picture really is, as a part of its box: door, cupboard, stove, oven, cat, fruit, bread */
    private val looks = listOf(0.84f * 0.62f, 0.56f * 0.68f, 0.4f * 1.1f, 0.56f * 0.75f, 0.26f * 0.85f, 0.34f * 0.75f, 0.34f * 0.78f)
    private val avail = width - left * 2
    private val fit = minOf(1f, (avail - 10.dp * (looks.size - 1)) / (unit0 * looks.sum()))
    /** The size everything is scaled from */
    val unit = unit0 * fit
    private val gap = (avail - unit * looks.sum()) / (looks.size - 1)
    private val centres = run {
        var x = left
        looks.map { w -> val c = x + unit * w / 2; x += unit * w + gap; c }
    }

    val door = unit * 0.84f
    val doorX = centres[0]
    val cupboard = unit * 0.56f
    val cupboardX = centres[1]
    val stoveWidth = unit * 0.4f
    val stoveHeight = stoveWidth * 0.3f
    val pot = stoveWidth * 0.82f
    val stoveX = centres[2]
    val oven = unit * 0.56f
    val ovenX = centres[3]
    val cat = unit * 0.26f
    val catX = centres[4]
    val basket = unit * 0.34f
    val fruitX = centres[5]
    val breadX = centres[6]

    /** The shelf: two rows on the wall, right of the door and above the cupboard and the oven, with room for the lantern at its end */
    val shelfLeft = doorX + door * 0.31f + 16.dp
    private val wallTop = roomTop + tall * 0.03f
    private val wallBottom = maxOf(floor - maxOf(cupboard, oven) * 0.93f - 12.dp, wallTop + 70.dp)
    /** A row's height: what the wall leaves, but no taller than suits the dishes on a big screen */
    val row = minOf((wallBottom - wallTop) / 2, unit * 0.22f)
    /** On a tall screen the shelf sits in the middle of the free wall */
    val shelfTop = wallTop + (wallBottom - wallTop - row * 2) / 2
    val shelfBottom = shelfTop + row * 2
    val shelfRight = width - left - row * 0.9f

    /** The middle and the top of [place]'s picture, for the bubble over the next recipe */
    fun placeTop(place: String): Pair<Dp, Dp> = when (place) {
        KitchenPlace.DOOR -> doorX to floor - door * 0.93f
        KitchenPlace.CUPBOARD -> cupboardX to floor - cupboard * 0.85f
        KitchenPlace.STOVE -> stoveX to floor - stoveHeight - pot * 0.85f
        KitchenPlace.OVEN -> ovenX to floor - oven * 0.88f
        KitchenPlace.FRUIT -> fruitX to floor - basket * 0.75f
        else -> breadX to floor - basket * 0.75f
    }
}

/** One of the room's things: where it stands, how big it is, and its picture. */
private data class HomeThing(val place: String, val x: Dp, val size: Dp, val sprite: String, val openSprite: String = sprite)

/**
 * The kitchen home. [onOpen] starts a recipe; [onSay] plays a clip (the knock); [knocked] are the
 * recipes already knocked for on this visit, and [onKnocked] adds one. [catAwake] keeps the cat up
 * while a badge is shown.
 */
@Composable
internal fun KitchenHome(
    kitchen: Kitchen,
    progress: KitchenProgress,
    justCooked: String,
    topClear: Dp,
    sideClear: Dp,
    isTablet: Boolean,
    alifbaFont: FontFamily,
    knocked: Set<String>,
    catAwake: Boolean,
    onKnocked: (String) -> Unit,
    onSay: (List<String>) -> Unit,
    onOpen: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var openPlace by remember { mutableStateOf("") }
    var catTapped by remember { mutableStateOf(false) }
    val doorShake = remember { Animatable(0f) }
    /** Counts the taps on anything that isn't the next recipe: each one makes the next place jump */
    var nudges by remember { mutableIntStateOf(0) }
    val currentOnSay by rememberUpdatedState(onSay)
    val currentOnKnocked by rememberUpdatedState(onKnocked)

    val cooked = progress.cooked.toSet()
    val byPlace = kitchen.recipes.groupBy { it.place }
    /**
     * The recipes are cooked in order, one at a time: [next] is the first not cooked yet, and only
     * its place (and its space on the shelf) starts it. Once all are cooked, every place opens.
     */
    val next = kitchen.recipes.firstOrNull { it.id !in cooked }
    val badges = kitchen.badges.map { it.id in progress.badges }

    // Coming home: the next recipe is invited, with a knock at the door first when someone asks for it
    LaunchedEffect(next?.id) {
        val recipe = next ?: return@LaunchedEffect
        delay(if (justCooked.isNotEmpty()) INVITE_AFTER_COOKED_MS else INVITE_AFTER_MS)
        if (recipe.knock.isNotEmpty() && recipe.id !in knocked) {
            currentOnKnocked(recipe.id)
            JourneySounds.play(JourneyEffect.Knock)
            launch {
                repeat(2) {
                    doorShake.animateTo(1f, tween(70))
                    doorShake.animateTo(-1f, tween(110))
                    doorShake.animateTo(0f, tween(70))
                    delay(120)
                }
            }
            delay(300)
            JourneySounds.play(JourneyEffect.Knock)
            delay(400)
            currentOnSay(listOf(recipe.knockAudio, recipe.inviteAudio))
        } else {
            currentOnSay(listOf(recipe.inviteAudio))
        }
    }
    LaunchedEffect(catTapped) { if (catTapped) { delay(CAT_AWAKE_MS); catTapped = false } }

    val twinkle by rememberInfiniteTransition(label = "home").animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart), label = "homeTwinkle")

    /** Not that one yet: the next place jumps and the invitation is said again */
    fun nudge() {
        val recipe = next ?: return
        JourneySounds.play(JourneyEffect.Click)
        nudges += 1
        currentOnSay(listOf(recipe.inviteAudio))
    }

    fun open(place: String) {
        if (next != null) {
            if (next.place == place) { JourneySounds.play(JourneyEffect.Click); onOpen(next.id) } else nudge()
            return
        }
        JourneySounds.play(JourneyEffect.Click)
        val recipes = byPlace[place].orEmpty()
        if (recipes.size == 1) onOpen(recipes.first().id) else openPlace = place
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val l = HomeLayout(maxWidth, maxHeight, topClear, sideClear)

        // The room: the tiled wall and the wooden floor
        Canvas(Modifier.fillMaxSize()) {
            drawRect(homeWall)
            val tile = 44.dp.toPx()
            var y = 0f
            var r = 0
            while (y < l.floorTop.toPx()) {
                var x = 0f
                var c = 0
                while (x < size.width) {
                    if ((r + c) % 2 == 1) drawRoundRect(homeTile, Offset(x + 1.5f, y + 1.5f), Size(tile - 3f, tile - 3f), CornerRadius(4.dp.toPx()))
                    val star = Path().apply {
                        moveTo(x + tile / 2, y + tile * 0.32f); lineTo(x + tile * 0.68f, y + tile / 2)
                        lineTo(x + tile / 2, y + tile * 0.68f); lineTo(x + tile * 0.32f, y + tile / 2); close()
                    }
                    drawPath(star, homeTileStar)
                    x += tile; c++
                }
                y += tile; r++
            }
            val ft = l.floorTop.toPx()
            drawRect(homeFloorEdge, Offset(0f, ft), Size(size.width, 8.dp.toPx()))
            drawRect(homeFloor, Offset(0f, ft + 8.dp.toPx()), Size(size.width, size.height - ft))
            for (k in 1..6) {
                val ly = ft + 8.dp.toPx() + k * 16.dp.toPx()
                drawLine(homeFloorLine, Offset(0f, ly), Offset(size.width, ly + 4.dp.toPx()), strokeWidth = 2.dp.toPx())
            }
        }

        Shelf(kitchen, l, cooked, next?.id, badges, justCooked, twinkle, alifbaFont) { recipe ->
            // A cooked dish can be made again; of the rest, only the next one
            if (recipe.id in cooked || recipe.id == next?.id) { JourneySounds.play(JourneyEffect.Click); onOpen(recipe.id) } else nudge()
        }

        val things = listOf(
            HomeThing(KitchenPlace.DOOR, l.doorX, l.door, "kitchen_door_green"),
            HomeThing(KitchenPlace.CUPBOARD, l.cupboardX, l.cupboard, "kitchen_cupboard", "kitchen_cupboard_open"),
            HomeThing(KitchenPlace.OVEN, l.ovenX, l.oven, "kitchen_oven"),
            HomeThing(KitchenPlace.FRUIT, l.fruitX, l.basket, "kitchen_fruit_basket"),
            HomeThing(KitchenPlace.BREAD, l.breadX, l.basket, "kitchen_bread_basket")
        )
        for (thing in things) {
            val recipes = byPlace[thing.place].orEmpty()
            if (recipes.isEmpty() && thing.place != KitchenPlace.DOOR) continue
            val isNext = next?.place == thing.place
            PlaceView(
                thing, l, recipes, cooked, progress.currentRecipe, isNext = isNext, dim = next != null && !isNext,
                nudges = if (isNext) nudges else 0, isOpen = openPlace == thing.place, twinkle = twinkle, alifbaFont = alifbaFont,
                shake = if (thing.place == KitchenPlace.DOOR) doorShake.value else 0f
            ) { open(thing.place) }
        }

        // The stove, with its pot steaming
        val stoveRecipes = byPlace[KitchenPlace.STOVE].orEmpty()
        if (stoveRecipes.isNotEmpty()) {
            val isNext = next?.place == KitchenPlace.STOVE
            StoveView(l, stoveRecipes, cooked, progress.currentRecipe, isNext, dim = next != null && !isNext, nudges = if (isNext) nudges else 0, twinkle, alifbaFont) { open(KitchenPlace.STOVE) }
        }

        // The cat, asleep by the oven unless something has woken it
        val awake = catAwake || catTapped
        Box(
            Modifier
                .offset(x = l.catX - l.cat / 2, y = l.floor - l.cat * 0.92f)
                .size(l.cat)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    if (!catTapped) { JourneySounds.play(JourneyEffect.Click); catTapped = true }
                }
        ) { HomeArt(if (awake) "kitchen_cat_awake" else "kitchen_cat_sleep", Modifier.fillMaxSize()) }

        // Over the next place: a bubble with the dish to make, and a hand bobbing to show where to tap
        next?.let { recipe ->
            val (x, top) = l.placeTop(recipe.place)
            val dish = if (isTablet) 72.dp else 52.dp
            val bob = 6.dp * sin(twinkle * 4 * PI.toFloat())
            Box(
                Modifier
                    .offset(x = x - dish / 2 - 8.dp, y = top - dish - 26.dp + bob)
                    .shadow(6.dp, RoundedCornerShape(18.dp))
                    .background(Color.White, RoundedCornerShape(18.dp))
                    .border(2.dp, safariGold, RoundedCornerShape(18.dp))
                    .clickable { JourneySounds.play(JourneyEffect.Click); onOpen(recipe.id) }
                    .padding(8.dp)
            ) { HomeArt(recipe.dish, Modifier.size(dish)) }
            HintHandIcon(Modifier.offset(x = x + dish * 0.2f, y = top - 30.dp + bob))
        }

        // An opened place: its recipes come out on cards
        if (openPlace.isNotEmpty()) {
            Box(
                Modifier.fillMaxSize().background(Color(0x991F2A44)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { openPlace = "" },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = topClear)) {
                    Text(KitchenPlace.label(openPlace), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White,
                        modifier = Modifier.padding(bottom = 10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
                        for (recipe in byPlace[openPlace].orEmpty()) {
                            RecipeCard(recipe, cooked = recipe.id in cooked, underWay = progress.currentRecipe == recipe.id, fresh = false, isTablet = isTablet, alifbaFont = alifbaFont) {
                                openPlace = ""
                                onOpen(recipe.id)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** How faint the places not cooked from yet are */
private const val DIM_ALPHA = 0.5f

/** The next place jumps each time something else is tapped, to show where to go */
@Composable
private fun NudgeJump(nudges: Int, bounce: Animatable<Float, *>) {
    LaunchedEffect(nudges) {
        if (nudges == 0) return@LaunchedEffect
        bounce.animateTo(1.18f, tween(140))
        bounce.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
    }
}

/** A bundled picture by name; as a flat shadow when [silhouette], for a dish not cooked yet. */
@Composable
private fun HomeArt(name: String, modifier: Modifier, silhouette: Boolean = false) {
    val context = LocalContext.current
    val id = remember(name) { context.resources.getIdentifier(name, "drawable", context.packageName) }
    if (id == 0) { ZooArt(name, modifier); return }
    Image(
        painterResource(id), contentDescription = null, contentScale = ContentScale.Fit, modifier = modifier,
        colorFilter = if (silhouette) ColorFilter.tint(Color(0xFF8A6A4A)) else null,
        alpha = if (silhouette) 0.28f else 1f
    )
}

/** A thing in the room that opens to its recipes. It bounces when tapped, twinkles when it holds the next dish, and has a gold tick once all of its dishes are cooked. */
@Composable
private fun PlaceView(
    thing: HomeThing, l: HomeLayout, recipes: List<KitchenRecipe>, cooked: Set<String>, current: String, isNext: Boolean, dim: Boolean,
    nudges: Int, isOpen: Boolean, twinkle: Float, alifbaFont: FontFamily, shake: Float, onTap: () -> Unit
) {
    val bounce = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    NudgeJump(nudges, bounce)
    val wiggle = if (isNext && twinkle < 0.2f) 3f * sin(twinkle / 0.2f * 4 * PI.toFloat()) else 0f
    val top = l.floor - thing.size * 0.93f
    Box(
        Modifier
            .offset(x = thing.x - thing.size / 2, y = top)
            .size(thing.size)
            .graphicsLayer {
                transformOrigin = TransformOrigin(0.5f, 0.92f)
                rotationZ = wiggle + shake * 4f
                scaleX = bounce.value; scaleY = bounce.value
                alpha = if (dim) DIM_ALPHA else 1f
            }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                // A faint place doesn't bounce: the next one jumps instead
                if (!dim) scope.launch { bounce.snapTo(1.08f); bounce.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy)) }
                onTap()
            }
    ) {
        HomeArt(if (isOpen) thing.openSprite else thing.sprite, Modifier.fillMaxSize())
        if (isNext) Sparkles(twinkle, Modifier.fillMaxSize())
    }
    PlaceMarks(thing.x, top + thing.size * 0.08f, recipes, cooked, current, alifbaFont)
}

/** Above a place: a gold tick once all its dishes are cooked, or "Carry on" when one of them is under way. */
@Composable
private fun PlaceMarks(x: Dp, top: Dp, recipes: List<KitchenRecipe>, cooked: Set<String>, current: String, alifbaFont: FontFamily) {
    if (recipes.isEmpty()) return
    if (recipes.any { it.id == current }) {
        Text(KitchenCopy.CARRY_ON, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.White, maxLines = 1,
            modifier = Modifier.offset(x = x - 34.dp, y = top - 12.dp).background(safariBlue, CircleShape).padding(horizontal = 8.dp, vertical = 2.dp))
    } else if (recipes.all { it.id in cooked }) {
        Box(
            Modifier.offset(x = x - 14.dp, y = top - 14.dp).size(28.dp).shadow(3.dp, CircleShape).background(safariGold, CircleShape).border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Rounded.Check, contentDescription = "Cooked", tint = Color.White, modifier = Modifier.size(18.dp)) }
    }
}

/** Little gold stars that come and go round the place holding the next dish */
@Composable
private fun Sparkles(t: Float, modifier: Modifier) {
    Canvas(modifier) {
        for (k in 0 until 4) {
            val p = (t + k / 4f) % 1f
            val a = (1f - kotlin.math.abs(p * 2 - 1f)).coerceIn(0f, 1f)
            val x = size.width * (0.18f + 0.64f * ((k * 37) % 10) / 10f)
            val y = size.height * (0.12f + 0.3f * ((k * 53) % 10) / 10f) - p * size.height * 0.08f
            val r = size.minDimension * 0.035f
            val star = Path().apply {
                moveTo(x, y - r * 2); quadraticBezierTo(x, y, x + r * 2, y); quadraticBezierTo(x, y, x, y + r * 2)
                quadraticBezierTo(x, y, x - r * 2, y); quadraticBezierTo(x, y, x, y - r * 2); close()
            }
            drawPath(star, safariGold.copy(alpha = a))
        }
    }
}

/** The stove with a pot on it, steaming gently. Opens to the stove's recipes. */
@Composable
private fun StoveView(l: HomeLayout, recipes: List<KitchenRecipe>, cooked: Set<String>, current: String, isNext: Boolean, dim: Boolean, nudges: Int, twinkle: Float, alifbaFont: FontFamily, onTap: () -> Unit) {
    val bounce = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    NudgeJump(nudges, bounce)
    val flicker by rememberInfiniteTransition(label = "homeStove").animateFloat(0f, 1f, infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart), label = "homeFlicker")
    val wiggle = if (isNext && twinkle < 0.2f) 3f * sin(twinkle / 0.2f * 4 * PI.toFloat()) else 0f
    val boxWidth = l.stoveWidth * 1.1f
    val boxHeight = l.stoveHeight + l.pot * 1.05f
    val top = l.floor - boxHeight
    Box(
        Modifier
            .offset(x = l.stoveX - boxWidth / 2, y = top)
            .size(boxWidth, boxHeight)
            .graphicsLayer {
                transformOrigin = TransformOrigin(0.5f, 1f)
                rotationZ = wiggle
                scaleX = bounce.value; scaleY = bounce.value
                alpha = if (dim) DIM_ALPHA else 1f
            }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                // A faint place doesn't bounce: the next one jumps instead
                if (!dim) scope.launch { bounce.snapTo(1.08f); bounce.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy)) }
                onTap()
            }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = l.stoveWidth.toPx()
            val sh = l.stoveHeight.toPx()
            val left = (size.width - sw) / 2
            drawStove(Rect(Offset(left, size.height - sh), Size(sw, sh)), flicker)
            // Steam curling up from the pot
            val p = l.pot.toPx()
            for (k in 0 until 3) {
                val s = (twinkle * 2 + k / 3f) % 1f
                drawCircle(Color.White.copy(alpha = 0.45f * (1f - s)), p * (0.06f + 0.08f * s), Offset(size.width * (0.4f + 0.1f * k), size.height - sh - p * (0.85f + 0.35f * s)))
            }
        }
        HomeArt("kitchen_pot", Modifier.offset(x = (boxWidth - l.pot) / 2, y = boxHeight - l.stoveHeight - l.pot * 0.93f).size(l.pot))
        if (isNext) Sparkles(twinkle, Modifier.fillMaxSize())
    }
    PlaceMarks(l.stoveX, top + l.pot * 0.1f, recipes, cooked, current, alifbaFont)
}

/**
 * The shelf on the wall: a space for every dish, showing its shadow until it is cooked. A dish just
 * cooked pops into place. Each badge earned adds a decoration: a lantern, a plant, then bunting.
 */
@Composable
private fun Shelf(kitchen: Kitchen, l: HomeLayout, cooked: Set<String>, nextId: String?, badges: List<Boolean>, justCooked: String, twinkle: Float, alifbaFont: FontFamily, onTap: (KitchenRecipe) -> Unit) {
    val recipes = kitchen.recipes
    val perRow = (recipes.size + 1) / 2
    val slot = (l.shelfRight - l.shelfLeft) / perRow
    val dish = minOf(l.row * 1.05f, slot * 0.92f)
    // The planks and their brackets
    Canvas(Modifier.fillMaxSize()) {
        for (r in 0 until 2) {
            val y = (l.shelfTop + l.row * (r + 1)).toPx()
            val left = l.shelfLeft.toPx() - 10.dp.toPx()
            val right = l.shelfRight.toPx() + 10.dp.toPx()
            drawRoundRect(shelfWood, Offset(left, y - 2.dp.toPx()), Size(right - left, 9.dp.toPx()), CornerRadius(3.dp.toPx()))
            for (bx in listOf(left + 22.dp.toPx(), right - 22.dp.toPx())) {
                val bracket = Path().apply { moveTo(bx - 8.dp.toPx(), y + 7.dp.toPx()); lineTo(bx + 8.dp.toPx(), y + 7.dp.toPx()); lineTo(bx, y + 20.dp.toPx()); close() }
                drawPath(bracket, shelfDark)
            }
        }
    }
    recipes.forEachIndexed { i, recipe ->
        val r = i / perRow
        val c = i % perRow
        val inRow = if (r == 0) perRow else recipes.size - perRow
        val rowLeft = l.shelfLeft + (l.shelfRight - l.shelfLeft - slot * inRow) / 2
        val x = rowLeft + slot * c + slot / 2
        val bottom = l.shelfTop + l.row * (r + 1) - 1.dp
        val done = recipe.id in cooked
        val pop = remember(recipe.id) { Animatable(1f) }
        LaunchedEffect(justCooked) {
            if (justCooked != recipe.id) return@LaunchedEffect
            delay(400)
            JourneySounds.play(JourneyEffect.Sparkle)
            pop.snapTo(1.35f)
            pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
        val isNext = recipe.id == nextId
        // The next space glows gold, pulsing gently
        if (isNext) Canvas(Modifier.offset(x = x - dish / 2, y = bottom - dish).size(dish)) {
            val glow = 0.25f + 0.2f * sin(twinkle * 4 * PI.toFloat())
            drawCircle(safariGold.copy(alpha = glow), size.minDimension * 0.5f, center.copy(y = size.height * 0.62f))
        }
        Box(
            Modifier
                .offset(x = x - dish / 2, y = bottom - dish)
                .size(dish)
                .graphicsLayer { transformOrigin = TransformOrigin(0.5f, 1f); scaleX = pop.value; scaleY = pop.value }
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onTap(recipe) }
        ) { HomeArt(recipe.dish, Modifier.fillMaxSize(), silhouette = !done) }
        // Its number, on the plank: gold when cooked or next, faint for the ones to come
        val badge = 18.dp
        Box(
            Modifier
                .offset(x = x - badge / 2, y = bottom - badge * 0.25f)
                .size(badge)
                .background(if (done || isNext) safariGold else Color(0xFFD9C2A0), CircleShape)
                .border(1.5.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("${i + 1}", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 11.sp, lineHeight = 11.sp, color = Color.White, maxLines = 1)
        }
    }
    // The badges' decorations: a lantern hanging by the shelf, a plant at the end of the lower shelf, then bunting under it
    val deco = l.row * 1.5f
    if (badges.getOrNull(0) == true) HomeArt("kitchen_lantern", Modifier.offset(x = l.shelfRight + 10.dp + l.row * 0.45f - deco / 2, y = maxOf(l.roomTop - deco * 0.05f, l.shelfTop - l.row * 0.3f)).size(deco))
    if (badges.getOrNull(1) == true) {
        val plant = minOf(l.row * 0.95f, slot * 0.6f)
        HomeArt("kitchen_plant", Modifier.offset(x = l.shelfRight - plant * 0.55f, y = l.shelfTop + l.row * 2 - plant).size(plant))
    }
    if (badges.getOrNull(2) == true) Canvas(Modifier.fillMaxSize()) {
        val left = l.shelfLeft.toPx()
        val right = l.shelfRight.toPx()
        val y = (l.shelfTop + l.row * 2).toPx() + 8.dp.toPx()
        val sag = 10.dp.toPx()
        val colours = listOf(Color(0xFFE86A7A), Color(0xFFF2B93A), Color(0xFF4FA45E), Color(0xFF5E8AD9))
        val flags = 11
        fun at(f: Float) = Offset(left + (right - left) * f, y + sag * 4 * f * (1 - f))
        drawPath(Path().apply { moveTo(left, y); quadraticBezierTo((left + right) / 2, y + sag * 2, right, y) }, shelfDark, style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
        val half = (right - left) / flags * 0.36f
        for (k in 0 until flags) {
            val c = at((k + 0.5f) / flags)
            drawPath(Path().apply { moveTo(c.x - half, c.y); lineTo(c.x + half, c.y); lineTo(c.x, c.y + half * 2.2f); close() }, colours[k % colours.size])
        }
    }
}
