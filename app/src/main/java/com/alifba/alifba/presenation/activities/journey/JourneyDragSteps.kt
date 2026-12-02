package com.alifba.alifba.presenation.activities.journey

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.graphics.Path
import kotlin.math.sin
import kotlin.math.PI
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.roundToInt

// The "drag" and "dress" steps: pieces the child carries with a finger to targets in the scene.
// iOS: JourneyDragSteps.swift, with the same layout numbers, springs and timings.
//
// Feel (game-feel skill, kept gentle for children): a piece lifts a little when picked up; let go
// near a target that takes it and it snaps in with a soft settle, a pop on the target, a haptic
// and a sound; let go anywhere else and it bounces back home. Nothing can be lost or failed.

/** Layout and feel numbers shared by drag and dress, the same on iOS (DragLayout). */
internal object DragLayout {
    /** Nothing is placed above this: the progress bar and title sit there */
    val TOP_CLEAR = 100.dp
    /** Nothing is placed in the bottom of the screen: at least this much, or [BOTTOM_SHARE] of the height */
    val BOTTOM_CLEAR = 150.dp
    const val BOTTOM_SHARE = 0.36f
    /** A tray cell: one kind of item, with its label */
    val CELL_WIDTH = 92.dp
    /** Tall enough for a piece and its label, so a label never runs into the piece below */
    val CELL_HEIGHT = 76.dp
    /** A label sits this far under its piece's centre */
    val LABEL_DROP = 28.dp
    val PIECE = 52.dp
    /** How close to a spot target a piece must be let go */
    val SNAP_RADIUS = 78.dp
    /** Extra room round a figure or sprite target that still counts */
    val TARGET_SLOP = 22.dp
    val SPRITE_TARGET = 88.dp
    val SPOT_TARGET = 72.dp
    /** How far a backdrop reaches past the centres of the outermost targets */
    val BACKDROP_MARGIN = 14.dp
    /** A building step: the yard starts this far down the scene image (just below the river) and stops this far above the bottom of the screen */
    const val YARD_TOP = 0.49f
    val YARD_BOTTOM = 92.dp
    /** Seen from the side: how far down the scene image a building's foot is, on the far bank above the river */
    const val BANK_FOOT = 0.54f
    /** The building's height, at least and at most, and how wide it is for its height */
    val BUILD_MIN = 84.dp
    val BUILD_MAX = 150.dp
    const val BUILD_WIDE = 1.6f
    /** Where across the screen the first stack of building pieces waits */
    const val YARD_STACKS = 0.3f
    /** The "rows" layout: how far down the free band the row of targets and the row of pieces sit */
    const val ROW_TARGETS = 0.26f
    const val ROW_PIECES = 0.82f
    /** A figure is this share of the scene image's height, if the band allows */
    const val FIGURE_SHARE = 0.4f
    /** More copies than this are scattered over the ground instead of sitting in the tray */
    const val TRAY_MAX = 6
    const val LIFT_SCALE = 1.12f
    const val SNAP_SCALE = 0.6f
}

/** A target's place on screen, in dp: its centre and the box it is drawn in. */
private class Spot(val id: String, val x: Dp, val y: Dp, val width: Dp, val height: Dp, val round: Boolean)

/** One draggable thing: a copy of an item, and where it rests. */
private class PieceAt(val key: String, val itemId: String, val x: Dp, val y: Dp)

/** The free band between the title and the dialog, top and bottom in dp. */
internal fun band(height: Dp, roomy: Boolean = false): Pair<Dp, Dp> {
    // A roomy step (the Sunnah kitchen) hides the title and keeps the dialog to one line, so it has the throw step's room
    if (roomy) return ThrowLayout.TOP_CLEAR to height - ThrowLayout.BOTTOM_CLEAR
    val bottom = height - maxOf(DragLayout.BOTTOM_CLEAR, height * DragLayout.BOTTOM_SHARE)
    return DragLayout.TOP_CLEAR to maxOf(bottom, DragLayout.TOP_CLEAR + DragLayout.CELL_HEIGHT * 2)
}

/** Tray cell centres for [count] kinds of item: columns of two or three at the left edge. */
private fun trayCells(count: Int, leftInset: Dp, height: Dp, roomy: Boolean = false): List<Pair<Dp, Dp>> {
    val (top, bottom) = band(height, roomy)
    val rows = ((bottom - top) / DragLayout.CELL_HEIGHT).toInt().coerceIn(2, 3)
    val used = minOf(rows, count)
    val firstY = top + (bottom - top - DragLayout.CELL_HEIGHT * used) / 2 + DragLayout.CELL_HEIGHT / 2
    return (0 until count).map { i ->
        (leftInset + JourneyLayout.SIDE + DragLayout.CELL_WIDTH / 2 + DragLayout.CELL_WIDTH * (i / rows)) to
            (firstY + DragLayout.CELL_HEIGHT * (i % rows))
    }
}

// ---------------------------------------------------------------------------------------------
// drag
// ---------------------------------------------------------------------------------------------

@Composable
internal fun DragStep(
    step: JourneyStep.Drag,
    placed: List<JourneyPlaced>,
    leftInset: Dp,
    alifbaFont: FontFamily,
    onDrop: (itemId: String, targetId: String?) -> Boolean,
    /** The journey is seen from the side: a building stands on the far bank, up from the river, in place of the yard below it */
    diorama: Boolean = false,
    /** The Sunnah kitchen: the step has the room the title and a tall dialog would take, for big things like a door */
    roomy: Boolean = false,
    /** The Sunnah kitchen's counter: ingredients wait in a woven basket (see [KitchenBasketLayout]) */
    basket: Boolean = false,
    /** The Sunnah kitchen, anywhere: finished dishes wait on a wooden serving tray, if one fits beside the target */
    tray: Boolean = false
) {
    val hint = rememberIdleHint()
    val currentPlaced by rememberUpdatedState(placed)

    InteractionScene { width, height ->
        val frame = SceneFrame(width, height)
        val (top, bottom) = band(height, roomy)
        val imageHeight = width * 9f / 16f
        // A building step: the masjid goes up on the near bank, below the river, and takes every
        // piece wherever on it the piece is dropped. The pieces wait in stacks beside it.
        val building = step.backdrop == BUILD_MASJID
        // Every item is the same picture (name leaves): each carries its name on it, and a filled spot shows the leaf it took
        val named = step.items.size > 1 && step.items.map { it.sprite }.distinct().size == 1
        val yardBelow = (height - imageHeight) / 2 + imageHeight * DragLayout.YARD_TOP
        // Seen from the side, the building's foot is on the far bank, just above the river, and it goes up from there
        val bankFoot = (height - imageHeight) / 2 + imageHeight * DragLayout.BANK_FOOT
        val buildHeight = (if (diorama) bankFoot - top - 6.dp else height - DragLayout.YARD_BOTTOM - yardBelow).coerceIn(DragLayout.BUILD_MIN, DragLayout.BUILD_MAX)
        val yardTop = if (diorama) bankFoot - buildHeight else yardBelow
        val buildWidth = buildHeight * DragLayout.BUILD_WIDE
        val buildX = width * (if (step.targets.isEmpty()) 0.5f else step.targets.map { it.anchor.x }.average().toFloat())
        val buildY = yardTop + buildHeight / 2
        val stacks = if (building) step.items.indices.map { i -> (width * DragLayout.YARD_STACKS + DragLayout.CELL_WIDTH * i) to buildY } else null

        // The flood: the target floats on rising water, a little higher with every piece it takes
        val flood = step.backdrop == FLOOD
        val floodShare = if (!flood) 0f else step.targets.firstOrNull()?.let { step.progress(placed, it) }?.let { (got, wanted) -> if (wanted > 0) got.toFloat() / wanted else 0f } ?: 0f
        val rise by animateDpAsState(
            targetValue = (bottom - top) * FLOOD_RISE * floodShare,
            animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessLow), label = "floodRise"
        )

        // Targets, at their anchors but kept inside the free band
        val spots = step.targets.map { target ->
            val x = frame.x(target.anchor)
            when {
                building -> Spot(target.id, buildX, buildY, buildWidth, buildHeight, round = false)
                target.figure.isNotEmpty() -> {
                    val h = minOf(imageHeight * DragLayout.FIGURE_SHARE, bottom - top + 36.dp)
                    Spot(target.id, x, frame.y(target.anchor).coerceIn(top + h / 2 - 18.dp, maxOf(top + h / 2 - 18.dp, bottom - h / 2 + 18.dp)), h / 2, h, round = false)
                }
                else -> {
                    // Big things (a door, the oven, a pot) are drawn bigger than a small one, never past the free band
                    val size = if (target.sprite.isNotEmpty() || target.id == "pouch") minOf(DragLayout.SPRITE_TARGET * targetScale(target.sprite), bottom - top) else DragLayout.SPOT_TARGET
                    // In rows, every target is on one line near the top of the band
                    val y = if (step.inRows) top + (bottom - top) * DragLayout.ROW_TARGETS else frame.y(target.anchor)
                    Spot(target.id, x, y.coerceIn(top + size / 2, bottom - size / 2) - rise, size, size, round = true)
                }
            }
        }
        val pops = remember(step.id) { step.targets.associate { it.id to Pop() } }
        val scope = rememberCoroutineScope()
        /** The last thing delivered: its effect, where, and a count that restarts the burst */
        var burst by remember(step.id) { mutableStateOf(Triple(JourneyEffect.Click, "", 0)) }

        if (building) {
            val walls = step.targets.getOrNull(0)?.let { step.progress(placed, it) } ?: (0 to 0)
            val pillars = step.targets.getOrNull(1)?.let { step.progress(placed, it) } ?: (0 to 0)
            Canvas(
                Modifier
                    .offset(x = buildX - buildWidth / 2, y = yardTop)
                    .size(buildWidth, buildHeight)
                    .scale(pops.values.maxOfOrNull { it.scale.value } ?: 1f)
            ) { drawMasjidBuild(walls.first, walls.second, pillars.first, pillars.second, Rect(Offset.Zero, size)) }
        }
        // Branches: every target is joined to the nearest target to its left, so the targets read as a tree
        else if (step.backdrop == BRANCHES) {
            Canvas(Modifier.fillMaxSize()) {
                spots.forEach { spot ->
                    val parent = spots.filter { it.x < spot.x - 1.dp }.minByOrNull { hypot((it.x - spot.x).toPx(), (it.y - spot.y).toPx()) } ?: return@forEach
                    drawLine(Color(0xFF8F5F36), Offset(parent.x.toPx(), parent.y.toPx()), Offset(spot.x.toPx(), spot.y.toPx()), strokeWidth = 10.dp.toPx(), cap = StrokeCap.Round)
                }
            }
        }
        // A toy target draws itself: nothing stands behind it
        else if (step.backdrop in DRAG_TOYS) Unit
        // The flood water behind the target
        else if (flood) {
            spots.firstOrNull()?.let { FloodWater(it, front = false) }
        }
        // What the targets stand on: stretched so that the outermost targets are its corners
        else if (step.backdrop.isNotEmpty() && spots.isNotEmpty()) {
            val left = spots.minOf { it.x }
            val right = spots.maxOf { it.x }
            val up = spots.minOf { it.y }
            val down = spots.maxOf { it.y }
            Canvas(
                Modifier
                    .offset(x = left - DragLayout.BACKDROP_MARGIN, y = up - DragLayout.BACKDROP_MARGIN)
                    .size(right - left + DragLayout.BACKDROP_MARGIN * 2, down - up + DragLayout.BACKDROP_MARGIN * 2)
            ) { drawNamedSprite(step.backdrop, Rect(Offset.Zero, size)) }
        }

        step.targets.forEachIndexed { i, target ->
            val spot = spots[i]
            val (got, wanted) = step.progress(placed, target)
            val filledWith = if (named && got >= wanted) step.items.firstOrNull { item -> placed.any { it.target == target.id && it.item == item.id } } else null
            // An empty spot for a named piece hints at the name it is waiting for
            val hint = if (named && target.accepts.size == 1) step.items.firstOrNull { it.id == target.accepts.first() } else null
            // What has been put on a pictured target stays on it (dates on the plate, bread in the bowl)
            val onIt = placed.filter { it.target == target.id }.mapNotNull { p -> step.items.firstOrNull { it.id == p.item }?.sprite }
            if (!building) TargetView(target, spot, got, wanted, pops.getValue(target.id), alifbaFont, filledWith, hint, toy = step.backdrop.takeIf { it in DRAG_TOYS }.orEmpty(), onIt = onIt)
        }
        // The flood water in front of the target, so that it sits in the water
        if (flood) spots.firstOrNull()?.let { FloodWater(it, front = true) }

        // Pieces: a tray of kinds at the left edge, or scattered over the ground when there are many
        val total = step.items.sumOf { it.count }
        // In the kitchen, ingredients wait in a basket on the counter beside the target, on the same line; finished
        // dishes wait on a serving tray (on the counter beside the target, or on the floor in another room)
        val held = (basket || tray) && !step.inRows && !building && total <= DragLayout.TRAY_MAX && spots.isNotEmpty()
        val ingredients = step.items.all { inBasket(it.sprite) }
        val basketAt = if (!held || (ingredients && !basket) || (!ingredients && !tray)) null else KitchenBasketLayout(
            step.items.size, leftInset + JourneyLayout.SIDE,
            bottom = if (basket) spots.maxOf { it.y + it.height / 2 }.coerceAtMost(bottom) else bottom,
            roomRight = spots.minOf { it.x - it.width / 2 } - 20.dp, height = height, tray = !ingredients
        ).takeIf { !it.tray || it.fits }
        if (basketAt != null) Canvas(Modifier.fillMaxSize()) { if (basketAt.tray) drawTray(basketAt) else drawBasketBack(basketAt) }
        val pieces = remember(step.id, width, height, leftInset, basketAt?.slot) {
            if (basketAt != null) step.items.flatMapIndexed { i, item ->
                val (x, y) = basketAt.slot(i, item.sprite)
                (0 until item.count).map { c -> PieceAt("${item.id}#$c", item.id, x, y) }
            } else if (step.inRows) {
                // One row of pieces under the row of targets, spread over the same width. Each
                // piece starts half a row along from its own target, so it is never right under it.
                val n = step.items.size
                val left = spots.minOf { it.x }
                val right = spots.maxOf { it.x }
                step.items.mapIndexed { i, item ->
                    val slot = (i + n / 2) % n
                    val x = if (n == 1) (left + right) / 2 else left + (right - left) * slot / (n - 1)
                    PieceAt("${item.id}#0", item.id, x, top + (bottom - top) * DragLayout.ROW_PIECES)
                }
            } else if (total > DragLayout.TRAY_MAX && !building) scatter(step, width, top, bottom) else {
                val cells = stacks ?: trayCells(step.items.size, leftInset, height, roomy)
                step.items.flatMapIndexed { i, item ->
                    // Copies of one kind sit exactly on top of each other, so they look like one
                    // piece; a badge says how many are left
                    (0 until item.count).map { c -> PieceAt("${item.id}#$c", item.id, cells[i].first, cells[i].second) }
                }
            }
        }
        val density = LocalDensity.current
        pieces.forEach { piece ->
            val item = step.items.first { it.id == piece.itemId }
            key(piece.key) {
                Piece(
                    homeX = piece.x, homeY = piece.y,
                    sprite = item.sprite,
                    // Every copy in the tray carries the label, so it stays while any copy is left; in the basket, the name is on a tag
                    label = item.label.takeIf { (total <= DragLayout.TRAY_MAX || building) && basketAt == null },
                    pieceSize = basketAt?.piece,
                    labelOn = named,
                    alifbaFont = alifbaFont,
                    onTouch = hint::poke,
                    spotAt = { centre ->
                        val under = with(density) { spotUnder(centre, spots) { it.toPx() } }
                        // Anywhere on the building will do: the piece goes to the part that wants it
                        if (building && under != null) spots.firstOrNull { step.accepts(currentPlaced, item.id, it.id) } ?: under else under
                    },
                    onDrop = { spot -> onDrop(item.id, spot?.id) },
                    // A target that draws what is put on it (the dates on the plate, the bowl on Grandma's table) shows this
                    // piece itself as soon as it is taken, so the piece goes at once rather than ghost beside it
                    shownOn = { spot -> !building && !named && step.backdrop !in DRAG_TOYS && step.targets.firstOrNull { it.id == spot.id }?.figure?.isEmpty() == true },
                    onAccepted = { spot ->
                        burst = Triple(effectFor(item.sprite), spot.id, burst.third + 1)
                        scope.launch { pops[spot.id]?.play() }
                    },
                    // A single copy that is still wanted somewhere comes back for the next target
                    comesBack = { item.count == 1 && step.isWanted(currentPlaced, item.id) }
                )
            }
        }

        if (basketAt != null) {
            // The basket's front, over the things resting in it; on it (or under the tray), a name tag for each kind still there
            if (!basketAt.tray) Canvas(Modifier.fillMaxSize().zIndex(2f)) { drawBasketFront(basketAt) }
            val staggered = step.items.any { it.label.length * 7.2f + 16f > basketAt.slot.value - 4f }
            step.items.forEachIndexed { i, item ->
                if (item.label.isEmpty() || placed.count { it.item == item.id } >= item.count) return@forEachIndexed
                Box(
                    Modifier.zIndex(2f).offset(x = basketAt.slot(i, item.sprite).first - 60.dp, y = basketAt.tagY(i, staggered) - 10.dp).width(120.dp),
                    contentAlignment = Alignment.Center
                ) { PieceLabel(item.label, alifbaFont) }
            }
        }

        // How many copies are left of a kind that has several in the tray
        if ((total <= DragLayout.TRAY_MAX || building) && !step.inRows) {
            val cells = basketAt?.let { b -> step.items.mapIndexed { i, item -> b.slot(i, item.sprite).let { (x, y) -> (x + b.piece * 0.12f) to (y - b.piece * 0.1f) } } }
                ?: stacks ?: trayCells(step.items.size, leftInset, height, roomy)
            step.items.forEachIndexed { i, item ->
                val left = item.count - placed.count { it.item == item.id }
                if (item.count > 1 && left > 1) {
                    Text(
                        text = "$left",
                        fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .zIndex(5f)
                            .offset(x = cells[i].first + 14.dp, y = cells[i].second - 32.dp)
                            .size(22.dp)
                            .shadow(2.dp, CircleShape)
                            .background(interactionInk, CircleShape)
                    )
                }
            }
        }

        spots.firstOrNull { it.id == burst.second }?.let { EffectBurst(burst.first, it.x, it.y, burst.third) }

        // Idle hint: the hand carries the next wanted item to a target that takes it
        if (hint.visible && !step.isDone(placed)) {
            pieces.firstNotNullOfOrNull { piece ->
                spots.firstOrNull { step.accepts(placed, piece.itemId, it.id) }?.let { piece to it }
            }?.let { (piece, spot) -> TravelHint(piece.x, piece.y, spot.x, spot.y) }
        }
    }
}

/** Many copies (the pebbles and rocks): two loose rows across the left two thirds of the ground. */
private fun scatter(step: JourneyStep.Drag, width: Dp, top: Dp, bottom: Dp): List<PieceAt> {
    val all = step.items.flatMap { item -> (0 until item.count).map { "${item.id}#$it" to item.id } }
    val n = all.size
    // Deal them out in a fixed mixed-up order, so the kinds are mingled the same way every time
    var stride = 5
    while (gcd(stride, n) != 1) stride++
    val columns = ceil(n / 2f).toInt()
    val jitter = listOf(-6 to 4, 5 to -7, 0 to 6, -4 to -3, 7 to 2, -2 to -6)
    return (0 until n).map { slot ->
        val (key, itemId) = all[(slot * stride) % n]
        val column = slot / 2
        val row = slot % 2
        val (jx, jy) = jitter[slot % jitter.size]
        val x = width * (0.1f + 0.56f * (column + 0.5f) / columns) + jx.dp
        val y = top + (bottom - top) * (if (row == 0) 0.28f else 0.74f) + jy.dp
        PieceAt(key, itemId, x, y)
    }
}

private fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)

/** The target a piece centred at [centre] (px) would land on, nearest first. */
private fun spotUnder(centre: Offset, spots: List<Spot>, px: (Dp) -> Float): Spot? =
    spots.filter { spot ->
        val dx = centre.x - px(spot.x)
        val dy = centre.y - px(spot.y)
        if (spot.round) hypot(dx, dy) <= px(DragLayout.SNAP_RADIUS)
        else kotlin.math.abs(dx) <= px(spot.width / 2 + DragLayout.TARGET_SLOP) && kotlin.math.abs(dy) <= px(spot.height / 2 + DragLayout.TARGET_SLOP)
    }.minByOrNull { hypot(centre.x - px(it.x), centre.y - px(it.y)) }

/** A target: its figure, sprite or marked spot, then its label, then how much it has. */
@Composable
private fun BoxScope.TargetView(target: JourneyDragTarget, spot: Spot, got: Int, wanted: Int, pop: Pop, alifbaFont: FontFamily, filledWith: JourneyDragItem? = null, hint: JourneyDragItem? = null,
    /** The target is a toy that changes with every piece it takes (see [drawDragToy]); empty for a plain target */
    toy: String = "",
    /** The sprites of the pieces put on it so far, drawn on a pictured target */
    onIt: List<String> = emptyList()
) {
    val full = got >= wanted
    // How full the toy is, eased as each piece arrives. The scales settle with a little bounce.
    val share by animateFloatAsState(
        targetValue = if (wanted > 0) got.toFloat() / wanted else 0f,
        animationSpec = if (toy == "scales") spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessLow) else tween(TOY_MS),
        label = "toyShare"
    )
    Box(
        modifier = Modifier
            .offset(x = spot.x - spot.width / 2, y = spot.y - spot.height / 2)
            .size(spot.width, spot.height)
            .scale(pop.scale.value),
        contentAlignment = Alignment.Center
    ) {
        when {
            toy.isNotEmpty() -> Canvas(Modifier.requiredSize(spot.width * TOY_SCALE)) { drawDragToy(toy, got, wanted, share, Rect(Offset.Zero, size)) }
            target.figure.isNotEmpty() -> Canvas(Modifier.fillMaxSize()) { drawFigure(target.figure, emptySet(), Rect(Offset.Zero, size)) }
            // A kitchen pot, bowl or dish: what goes in is poured, tipped or dropped in, not put in whole
            target.pourTo.isNotEmpty() -> VesselTarget(target.sprite.ifEmpty { target.id }, target.pourTo, target.holds, onIt)
            target.sprite.isNotEmpty() || target.id == "pouch" ->
                Canvas(Modifier.fillMaxSize()) {
                    drawNamedSprite(target.sprite.ifEmpty { target.id }, Rect(Offset.Zero, size))
                    drawPiecesOn(onIt, size)
                }
            // A spot filled by a named piece shows that piece, with its name on it
            filledWith != null -> Box(contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(spot.width * 1.1f)) { drawNamedSprite(filledWith.sprite, Rect(Offset.Zero, size)) }
                NameOn(filledWith.label, alifbaFont)
            }
            // An empty spot for a named piece: a faint copy of the piece with its name in light text
            hint != null -> Box(contentAlignment = Alignment.Center) {
                GlowRing(size = spot.width * 0.8f, color = interactionGold)
                Canvas(Modifier.size(spot.width * 1.1f).alpha(0.3f)) { drawNamedSprite(hint.sprite, Rect(Offset.Zero, size)) }
                Text(hint.label, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f), maxLines = 1, textAlign = TextAlign.Center)
            }
            // A marked spot that has taken a thing (the bowl on Grandma's table): the thing stays there, its base on the spot
            onIt.isNotEmpty() -> {
                val thing = spot.width * 1.3f
                Canvas(Modifier.requiredSize(thing).offset(y = -thing * 0.36f)) { drawNamedSprite(onIt.last(), Rect(Offset.Zero, size)) }
            }
            else -> {
                // A marked spot in the scene: a soft gold glow until it has what it needs
                if (!full) GlowRing(size = spot.width * 0.8f, color = interactionGold)
                Box(Modifier.size(spot.width * 0.5f).background(Color.White.copy(alpha = 0.55f), CircleShape))
            }
        }
        if (full && filledWith == null) {
            Icon(
                Icons.Rounded.Check, contentDescription = null, tint = Color.White,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(26.dp)
                    .shadow(3.dp, CircleShape)
                    .background(interactionGold, CircleShape)
                    .padding(3.dp)
            )
        }
    }
    // Label and progress sit under the target
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .offset(x = spot.x - 80.dp, y = spot.y + spot.height / 2 + 2.dp)
            .width(160.dp)
    ) {
        // A spot that shows the named piece it took no longer needs its own label
        if (target.label.isNotEmpty() && filledWith == null) PieceLabel(target.label, alifbaFont)
        if (wanted > 1 && !full) {
            if (wanted <= 4) StepDots(done = got, total = wanted, modifier = Modifier.padding(top = 3.dp))
            else PieceLabel("$got / $wanted", alifbaFont)
        }
    }
}

/** A name written on a piece (a name leaf). */
@Composable
private fun NameOn(text: String, alifbaFont: FontFamily) {
    Text(text, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White, maxLines = 1, textAlign = TextAlign.Center)
}

@Composable
internal fun PieceLabel(text: String, alifbaFont: FontFamily) {
    Text(
        text = text,
        fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = interactionInk,
        maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
        modifier = Modifier
            .wrapContentWidth()
            .background(Color.White.copy(alpha = 0.9f), CircleShape)
            .padding(horizontal = 8.dp, vertical = 1.dp)
    )
}

/**
 * One draggable piece, resting at ([homeX], [homeY]). It follows the finger; when let go it asks
 * [spotAt] what is under it and [onDrop] whether that takes it. Taken: it snaps in, shrinks and
 * fades, and either stays gone or, if [comesBack], pops up at home again. Not taken: it bounces home.
 */
@Composable
private fun BoxScope.Piece(
    homeX: Dp,
    homeY: Dp,
    sprite: String,
    label: String?,
    alifbaFont: FontFamily,
    /** The label is written on the piece itself, not under it */
    labelOn: Boolean = false,
    /** Drawn this big, in place of the usual size (the kitchen's basket) */
    pieceSize: Dp? = null,
    onTouch: () -> Unit,
    spotAt: (centre: Offset) -> Spot?,
    onDrop: (Spot?) -> Boolean,
    /** The target draws the piece itself once it has it: the piece goes at once */
    shownOn: (Spot) -> Boolean = { false },
    onAccepted: (Spot) -> Unit,
    comesBack: () -> Boolean
) {
    val feedback = rememberStepFeedback()
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val offset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val scale = remember { Animatable(1f) }
    val alpha = remember { Animatable(1f) }
    /** The tool at work: degrees it is turned, and how far it is squeezed (1 = not at all) */
    val turn = remember { Animatable(0f) }
    val squeeze = remember { Animatable(1f) }
    val effect = effectFor(sprite)
    var gone by remember { mutableStateOf(false) }
    var lifted by remember { mutableStateOf(false) }
    val currentSpotAt by rememberUpdatedState(spotAt)
    val currentOnDrop by rememberUpdatedState(onDrop)
    val currentComesBack by rememberUpdatedState(comesBack)
    if (gone) return

    val size = pieceSize ?: (DragLayout.PIECE * spriteScale(sprite))
    // A big piece is as big to touch
    val hit = maxOf(MIN_HIT, size * 0.8f)
    val bounceHome = spring<Offset>(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .zIndex(if (lifted) 10f else 1f)
            .offset(x = homeX - DragLayout.CELL_WIDTH / 2, y = homeY - hit / 2)
            .offset { IntOffset(offset.value.x.roundToInt(), offset.value.y.roundToInt()) }
            .width(DragLayout.CELL_WIDTH)
            .graphicsLayer { this.alpha = alpha.value }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = {
                        onTouch()
                        lifted = true
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        scope.launch { scale.animateTo(DragLayout.LIFT_SCALE, spring(stiffness = Spring.StiffnessMedium)) }
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        scope.launch { offset.snapTo(offset.value + amount) }
                    },
                    onDragCancel = {
                        lifted = false
                        scope.launch { scale.animateTo(1f) }
                        scope.launch { offset.animateTo(Offset.Zero, bounceHome) }
                    },
                    onDragEnd = {
                        onTouch()
                        val home = with(density) { Offset(homeX.toPx(), homeY.toPx()) }
                        val spot = currentSpotAt(home + offset.value)
                        val taken = currentOnDrop(spot)
                        scope.launch {
                            if (taken && spot != null && shownOn(spot)) {
                                // The target shows it now: it goes at once (or is back home for the next target)
                                feedback.play(effect)
                                onAccepted(spot)
                                alpha.snapTo(0f)
                                lifted = false
                                if (currentComesBack()) {
                                    offset.snapTo(Offset.Zero)
                                    scale.snapTo(0.6f)
                                    alpha.snapTo(1f)
                                    scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
                                } else gone = true
                            } else if (taken && spot != null) {
                                feedback.play(effect)
                                onAccepted(spot)
                                // A tool stays full size and does its work on the target; anything else shrinks in
                                val works = effect == JourneyEffect.Snip || effect == JourneyEffect.Clip || effect == JourneyEffect.Pour
                                launch { scale.animateTo(if (works) 1f else DragLayout.SNAP_SCALE, tween(180)) }
                                val to = with(density) { Offset(spot.x.toPx(), spot.y.toPx()) } - home
                                offset.animateTo(to, spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium))
                                when (effect) {
                                    // Two snips: the scissors rock open and shut
                                    JourneyEffect.Snip -> repeat(2) {
                                        turn.animateTo(-18f, tween(65))
                                        turn.animateTo(14f, tween(65))
                                    }
                                    // Two squeezes of the clippers
                                    JourneyEffect.Clip -> repeat(2) {
                                        squeeze.animateTo(0.65f, tween(60))
                                        squeeze.animateTo(1f, tween(80))
                                    }
                                    // The jug or cup tips over, pours, and comes back up
                                    JourneyEffect.Pour -> {
                                        turn.animateTo(-55f, tween(140))
                                        kotlinx.coroutines.delay(300)
                                    }
                                    else -> Unit
                                }
                                alpha.animateTo(0f, tween(120))
                                turn.snapTo(0f)
                                squeeze.snapTo(1f)
                                lifted = false
                                if (currentComesBack()) {
                                    offset.snapTo(Offset.Zero)
                                    alpha.snapTo(1f)
                                    scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
                                } else {
                                    gone = true
                                }
                            } else {
                                // Dropped on a target that won't take it: a soft "not this one"
                                if (spot != null) feedback.play(JourneyEffect.Thud)
                                launch { scale.animateTo(1f) }
                                offset.animateTo(Offset.Zero, bounceHome)
                                lifted = false
                            }
                        }
                    }
                )
            }
    ) {
        Box(modifier = Modifier.size(hit), contentAlignment = Alignment.Center) {
            Canvas(
                Modifier.requiredSize(size).graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value * squeeze.value
                    rotationZ = turn.value
                }
            ) { drawNamedSprite(sprite, Rect(Offset.Zero, this.size)) }
            if (labelOn && label != null) NameOn(label, alifbaFont)
        }
        // Tucked up close under the piece, inside the cell
        if (label != null && !lifted && !labelOn) Box(Modifier.offset(y = DragLayout.LABEL_DROP - MIN_HIT / 2)) { PieceLabel(label, alifbaFont) }
    }
}

// ---------------------------------------------------------------------------------------------
// dress
// ---------------------------------------------------------------------------------------------

/**
 * "dress": the figure stands right of centre; the things to try are in the tray on the left.
 * Dragging a correct item onto the figure puts it on (the figure is redrawn wearing it);
 * a wrong one bounces back and its tip shows in the dialog.
 */
@Composable
internal fun DressStep(
    step: JourneyStep.Dress,
    placed: List<JourneyPlaced>,
    leftInset: Dp,
    alifbaFont: FontFamily,
    onDress: (itemId: String) -> Boolean
) {
    val hint = rememberIdleHint()
    val scope = rememberCoroutineScope()
    val pop = remember(step.id) { Pop() }
    val worn = step.worn(placed)
    var swish by remember(step.id) { mutableStateOf(0) }

    InteractionScene { width, height ->
        val (top, bottom) = band(height)
        val imageHeight = width * 9f / 16f
        val figureHeight = minOf(imageHeight * DragLayout.FIGURE_SHARE, bottom - top + 36.dp)
        val figure = Spot("figure", width * 0.64f, (top + bottom) / 2, figureHeight / 2, figureHeight, round = false)

        Canvas(
            Modifier
                .offset(x = figure.x - figure.width / 2, y = figure.y - figure.height / 2)
                .size(figure.width, figure.height)
                .scale(pop.scale.value)
        ) { drawFigure(step.figure, worn, Rect(Offset.Zero, size)) }

        val cells = remember(step.id, width, height, leftInset) { trayCells(step.items.size, leftInset, height) }
        val density = LocalDensity.current
        step.items.forEachIndexed { i, item ->
            key(item.id) {
                Piece(
                    homeX = cells[i].first, homeY = cells[i].second,
                    sprite = item.sprite,
                    label = item.label,
                    alifbaFont = alifbaFont,
                    onTouch = hint::poke,
                    spotAt = { centre ->
                        with(density) { spotUnder(centre, listOf(figure)) { it.toPx() } }?.let {
                            // A correct item flies to its own place on the figure
                            val (fx, fy) = figureSlot(item.slot)
                            Spot("figure", figure.x + figure.width * (fx - 0.5f), figure.y + figure.height * (fy - 0.5f), figure.width, figure.height, round = false)
                        }
                    },
                    onDrop = { spot -> spot != null && onDress(item.id) },
                    onAccepted = { swish++; scope.launch { pop.play() } },
                    comesBack = { false }
                )
            }
        }

        EffectBurst(JourneyEffect.Cloth, figure.x, figure.y, swish)

        if (hint.visible && !step.isDone(placed)) {
            step.items.withIndex().firstOrNull { (_, item) -> item.correct && placed.none { it.item == item.id } }?.let { (i, _) ->
                TravelHint(cells[i].first, cells[i].second, figure.x, figure.y)
            }
        }
    }
}

/** How long a toy takes to take in a piece, and how much bigger than a plain target it is drawn */
private const val TOY_MS = 700
private const val TOY_SCALE = 1.7f

/** How far the flood lifts its target by the time it is full, as a share of the free band */
private const val FLOOD_RISE = 0.2f

/**
 * Flood water from a waterline across [spot] down to the bottom of the screen, with waves that
 * roll. The back sheet is paler and higher; the [front] one is deeper, lower and rolls the other
 * way, so the target sits between them, in the water. The same on iOS.
 */
@Composable
private fun FloodWater(spot: Spot, front: Boolean) {
    val wave by rememberInfiniteTransition(label = "flood").animateFloat(
        initialValue = 0f, targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "floodWave"
    )
    Canvas(Modifier.fillMaxSize()) {
        val line = (spot.y + spot.height * (if (front) 0.34f else 0.2f)).toPx()
        val swell = 5.dp.toPx()
        val water = Path().apply {
            moveTo(0f, size.height)
            lineTo(0f, line)
            var x = 0f
            while (x <= size.width + 12f) {
                lineTo(x, line + swell * sin(x / size.width * 6f * PI.toFloat() + if (front) wave else -wave))
                x += 12f
            }
            lineTo(size.width, size.height)
            close()
        }
        drawPath(water, if (front) Color(0xFF4A7FE0).copy(alpha = 0.88f) else Color(0xFF7FA6EE))
    }
}

/**
 * The pieces put on a pictured target, sitting on it side by side across its middle, a little
 * overlapped when there are many. iOS: drawPiecesOn.
 */
internal fun DrawScope.drawPiecesOn(sprites: List<String>, area: Size) {
    if (sprites.isEmpty()) return
    val n = sprites.size
    val piece = area.width * (if (n <= 2) 0.42f else 0.34f)
    val step = minOf(piece * 0.62f, area.width * 0.7f / maxOf(n - 1, 1))
    sprites.forEachIndexed { i, sprite ->
        val x = area.width / 2 + (i - (n - 1) / 2f) * step
        // Alternate pieces sit a little higher, so a pile looks piled
        val y = area.height * 0.5f - if (i % 2 == 1) piece * 0.12f else 0f
        drawNamedSprite(sprite, Rect(Offset(x - piece / 2, y - piece / 2), Size(piece, piece)))
    }
}

/** How much bigger than usual a pictured drag target is drawn, by its sprite: big things in the Sunnah kitchen. iOS: targetScale. */
internal fun targetScale(sprite: String): Float = when {
    sprite.startsWith("door_") -> 3f
    sprite == "oven" -> 2.8f
    sprite == "guest_table" -> 3.4f
    sprite in setOf("pot", "basket", "bowl", "plate", "small_dish") -> 1.8f
    else -> 1f
}
