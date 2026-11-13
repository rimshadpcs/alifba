package com.alifba.alifba.presenation.activities.journey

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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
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
    val CELL_WIDTH = 80.dp
    val CELL_HEIGHT = 68.dp
    val PIECE = 52.dp
    /** How close to a spot target a piece must be let go */
    val SNAP_RADIUS = 78.dp
    /** Extra room round a figure or sprite target that still counts */
    val TARGET_SLOP = 22.dp
    val SPRITE_TARGET = 88.dp
    val SPOT_TARGET = 72.dp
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
internal fun band(height: Dp): Pair<Dp, Dp> {
    val bottom = height - maxOf(DragLayout.BOTTOM_CLEAR, height * DragLayout.BOTTOM_SHARE)
    return DragLayout.TOP_CLEAR to maxOf(bottom, DragLayout.TOP_CLEAR + DragLayout.CELL_HEIGHT * 2)
}

/** Tray cell centres for [count] kinds of item: columns of two or three at the left edge. */
private fun trayCells(count: Int, leftInset: Dp, height: Dp): List<Pair<Dp, Dp>> {
    val (top, bottom) = band(height)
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
    onDrop: (itemId: String, targetId: String?) -> Boolean
) {
    val hint = rememberIdleHint()
    val currentPlaced by rememberUpdatedState(placed)

    InteractionScene { width, height ->
        val frame = SceneFrame(width, height)
        val (top, bottom) = band(height)
        val imageHeight = width * 9f / 16f

        // Targets, at their anchors but kept inside the free band
        val spots = step.targets.map { target ->
            val x = frame.x(target.anchor)
            when {
                target.figure.isNotEmpty() -> {
                    val h = minOf(imageHeight * DragLayout.FIGURE_SHARE, bottom - top + 36.dp)
                    Spot(target.id, x, frame.y(target.anchor).coerceIn(top + h / 2 - 18.dp, maxOf(top + h / 2 - 18.dp, bottom - h / 2 + 18.dp)), h / 2, h, round = false)
                }
                else -> {
                    val size = if (target.sprite.isNotEmpty() || target.id == "pouch") DragLayout.SPRITE_TARGET else DragLayout.SPOT_TARGET
                    Spot(target.id, x, frame.y(target.anchor).coerceIn(top + size / 2, bottom - size / 2), size, size, round = true)
                }
            }
        }
        val pops = remember(step.id) { step.targets.associate { it.id to Pop() } }
        val scope = rememberCoroutineScope()

        step.targets.forEachIndexed { i, target ->
            val spot = spots[i]
            val (got, wanted) = step.progress(placed, target)
            TargetView(target, spot, got, wanted, pops.getValue(target.id), alifbaFont)
        }

        // Pieces: a tray of kinds at the left edge, or scattered over the ground when there are many
        val total = step.items.sumOf { it.count }
        val pieces = remember(step.id, width, height, leftInset) {
            if (total > DragLayout.TRAY_MAX) scatter(step, width, top, bottom) else {
                val cells = trayCells(step.items.size, leftInset, height)
                step.items.flatMapIndexed { i, item ->
                    // Copies of one kind sit in a small pile
                    (0 until item.count).map { c -> PieceAt("${item.id}#$c", item.id, cells[i].first + 7.dp * c, cells[i].second - 5.dp * c) }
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
                    label = item.label.takeIf { total <= DragLayout.TRAY_MAX && piece.key.endsWith("#0") },
                    alifbaFont = alifbaFont,
                    onTouch = hint::poke,
                    spotAt = { centre -> with(density) { spotUnder(centre, spots) { it.toPx() } } },
                    onDrop = { spot -> onDrop(item.id, spot?.id) },
                    onAccepted = { spot -> scope.launch { pops[spot.id]?.play() } },
                    // A single copy that is still wanted somewhere comes back for the next target
                    comesBack = { item.count == 1 && step.isWanted(currentPlaced, item.id) }
                )
            }
        }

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
private fun BoxScope.TargetView(target: JourneyDragTarget, spot: Spot, got: Int, wanted: Int, pop: Pop, alifbaFont: FontFamily) {
    val full = got >= wanted
    Box(
        modifier = Modifier
            .offset(x = spot.x - spot.width / 2, y = spot.y - spot.height / 2)
            .size(spot.width, spot.height)
            .scale(pop.scale.value),
        contentAlignment = Alignment.Center
    ) {
        when {
            target.figure.isNotEmpty() -> Canvas(Modifier.fillMaxSize()) { drawFigure(target.figure, emptySet(), Rect(Offset.Zero, size)) }
            target.sprite.isNotEmpty() || target.id == "pouch" ->
                Canvas(Modifier.fillMaxSize()) { drawNamedSprite(target.sprite.ifEmpty { target.id }, Rect(Offset.Zero, size)) }
            else -> {
                // A marked spot in the scene: a soft gold glow until it has what it needs
                if (!full) GlowRing(size = spot.width * 0.8f, color = interactionGold)
                Box(Modifier.size(spot.width * 0.5f).background(Color.White.copy(alpha = 0.55f), CircleShape))
            }
        }
        if (full) {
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
        if (target.label.isNotEmpty()) PieceLabel(target.label, alifbaFont)
        if (wanted > 1 && !full) {
            if (wanted <= 4) StepDots(done = got, total = wanted, modifier = Modifier.padding(top = 3.dp))
            else PieceLabel("$got / $wanted", alifbaFont)
        }
    }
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
    onTouch: () -> Unit,
    spotAt: (centre: Offset) -> Spot?,
    onDrop: (Spot?) -> Boolean,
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
    var gone by remember { mutableStateOf(false) }
    var lifted by remember { mutableStateOf(false) }
    val currentSpotAt by rememberUpdatedState(spotAt)
    val currentOnDrop by rememberUpdatedState(onDrop)
    val currentComesBack by rememberUpdatedState(comesBack)
    if (gone) return

    val size = DragLayout.PIECE * spriteScale(sprite)
    val bounceHome = spring<Offset>(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .zIndex(if (lifted) 10f else 1f)
            .offset(x = homeX - DragLayout.CELL_WIDTH / 2, y = homeY - MIN_HIT / 2)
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
                            if (taken && spot != null) {
                                feedback.play()
                                onAccepted(spot)
                                launch { scale.animateTo(DragLayout.SNAP_SCALE, tween(180)) }
                                val to = with(density) { Offset(spot.x.toPx(), spot.y.toPx()) } - home
                                offset.animateTo(to, spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium))
                                alpha.animateTo(0f, tween(120))
                                lifted = false
                                if (currentComesBack()) {
                                    offset.snapTo(Offset.Zero)
                                    alpha.snapTo(1f)
                                    scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
                                } else {
                                    gone = true
                                }
                            } else {
                                launch { scale.animateTo(1f) }
                                offset.animateTo(Offset.Zero, bounceHome)
                                lifted = false
                            }
                        }
                    }
                )
            }
    ) {
        Box(modifier = Modifier.size(MIN_HIT), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(size).scale(scale.value)) { drawNamedSprite(sprite, Rect(Offset.Zero, this.size)) }
        }
        if (label != null && !lifted) PieceLabel(label, alifbaFont)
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
                    onAccepted = { scope.launch { pop.play() } },
                    comesBack = { false }
                )
            }
        }

        if (hint.visible && !step.isDone(placed)) {
            step.items.withIndex().firstOrNull { (_, item) -> item.correct && placed.none { it.item == item.id } }?.let { (i, _) ->
                TravelHint(cells[i].first, cells[i].second, figure.x, figure.y)
            }
        }
    }
}
