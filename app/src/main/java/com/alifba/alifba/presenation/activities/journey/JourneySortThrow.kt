package com.alifba.alifba.presenation.activities.journey

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

// The "sort" and "throw" steps. iOS: JourneySortThrow.swift, with the same numbers and timings.

// ---------------------------------------------------------------------------------------------
// sort
// ---------------------------------------------------------------------------------------------

/** Layout and feel numbers for sort, the same on iOS (SortLayout). */
internal object SortLayout {
    val GAP = 12.dp
    val CARD_WIDTH = 170.dp
    /** The pile of cards is never wider than this share of the panel */
    const val CARD_WIDTH_SHARE = 0.3f
    val CARD_HEIGHT = 84.dp
    const val CARD_HEIGHT_SHARE = 0.62f
    val BIN_MAX_WIDTH = 230.dp
    /** Extra room round a bin that still counts as dropping in it */
    val BIN_SLOP = 16.dp
    val CORNER = 18.dp
    /** How far a bin jumps sideways when it turns a card away */
    const val SHAKE = 8f
    /** Wrong drops of one card before the hint hand shows where it goes */
    const val WRONG_BEFORE_HINT = 2
    /** The idle wiggle: how far the top card lifts and turns, in scale and degrees */
    const val WIGGLE_SCALE = 1.06f
    const val WIGGLE_DEGREES = 3f
}

private val binColours = listOf(Color(0xFF4A7FE0), Color(0xFFB07A4A), Color(0xFF2B3A67), Color(0xFF9A958C))

/** A bin's place in the panel, in dp: its centre and size. */
private class BinAt(val bin: JourneySortBin, val index: Int, val x: Dp, val y: Dp, val width: Dp, val height: Dp)

/**
 * "sort": a pile of cards in the middle, bins either side. The child drags the top card to the
 * bin it belongs in. Right: it drops in and its words are listed there. Wrong: the bin gives a
 * small shake and the card bounces back to the pile. It sits in the panel between the title and
 * the dialog, so it can't run under either.
 */
@Composable
internal fun SortStep(
    step: JourneyStep.Sort,
    placed: List<JourneyPlaced>,
    alifbaFont: FontFamily,
    onSort: (cardId: String, binId: String?) -> Boolean
) {
    val hint = rememberIdleHint()
    val scope = rememberCoroutineScope()
    val pops = remember(step.id) { step.bins.associate { it.id to Pop() } }
    val shakes = remember(step.id) { step.bins.associate { it.id to Animatable(0f) } }
    /** Sorted cards whose drop animation has finished */
    val gone = remember(step.id) { mutableStateListOf<String>() }
    /** Wrong drops of the card now on top of the pile, as (card id, count) */
    var wrong by remember(step.id) { mutableStateOf("" to 0) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        val cardW = minOf(SortLayout.CARD_WIDTH, w * SortLayout.CARD_WIDTH_SHARE)
        val cardH = minOf(SortLayout.CARD_HEIGHT, h * SortLayout.CARD_HEIGHT_SHARE)
        val binW = minOf((w - cardW - SortLayout.GAP * 2) / 2, SortLayout.BIN_MAX_WIDTH)
        // The first half of the bins stack on the left, the rest on the right
        val leftCount = (step.bins.size + 1) / 2
        val spots = step.bins.mapIndexed { i, bin ->
            val onLeft = i < leftCount
            val inColumn = if (onLeft) leftCount else step.bins.size - leftCount
            val row = if (onLeft) i else i - leftCount
            val binH = (h - SortLayout.GAP * (inColumn - 1)) / inColumn
            val x = if (onLeft) w / 2 - cardW / 2 - SortLayout.GAP - binW / 2 else w / 2 + cardW / 2 + SortLayout.GAP + binW / 2
            BinAt(bin, i, x, binH / 2 + (binH + SortLayout.GAP) * row, binW, binH)
        }
        val left = step.left(placed)
        val density = LocalDensity.current

        spots.forEach { spot ->
            BinView(spot, step.inBin(placed, spot.bin.id), pops.getValue(spot.bin.id).scale.value, shakes.getValue(spot.bin.id).value, alifbaFont)
        }

        // The pile: up to two blank cards under the top one show there are more to come
        val under = (left.size - 1).coerceIn(0, 2)
        for (i in under downTo 1) {
            Box(
                modifier = Modifier
                    .offset(x = w / 2 - cardW / 2 + 5.dp * i, y = h / 2 - cardH / 2 + 5.dp * i)
                    .size(cardW, cardH)
                    .shadow(2.dp, RoundedCornerShape(SortLayout.CORNER))
                    .background(Color(0xFFF1F3F7), RoundedCornerShape(SortLayout.CORNER))
            )
        }

        // The top card, and any sorted card still on its way into a bin
        step.deck.filter { it.id !in gone && (it.id == left.firstOrNull()?.id || placed.any { p -> p.item == it.id }) }.forEach { card ->
            key(card.id) {
                SortCard(
                    card = card,
                    homeX = w / 2, homeY = h / 2, width = cardW, height = cardH,
                    alifbaFont = alifbaFont,
                    onTouch = hint::poke,
                    binAt = { centre ->
                        with(density) {
                            spots.firstOrNull { spot ->
                                abs(centre.x - spot.x.toPx()) <= (spot.width / 2 + SortLayout.BIN_SLOP).toPx() &&
                                    abs(centre.y - spot.y.toPx()) <= (spot.height / 2 + SortLayout.BIN_SLOP).toPx()
                            }
                        }
                    },
                    wiggle = hint.visible && card.id == left.firstOrNull()?.id,
                    onDrop = { spot -> onSort(card.id, spot?.bin?.id) },
                    onAccepted = { spot -> scope.launch { pops[spot.bin.id]?.play() } },
                    onRefused = { spot ->
                        wrong = card.id to (if (wrong.first == card.id) wrong.second + 1 else 1)
                        scope.launch {
                            shakes[spot.bin.id]?.let {
                                it.snapTo(SortLayout.SHAKE)
                                it.animateTo(0f, spring(dampingRatio = 0.25f, stiffness = 600f))
                            }
                        }
                    },
                    onGone = { gone += card.id }
                )
            }
        }

        // After a short wait the top card only lifts and wiggles. The hand carries it to where it
        // belongs, giving the answer away, only after a long wait or two wrong tries with this card.
        left.firstOrNull()?.let { card ->
            if (hint.long || (wrong.first == card.id && wrong.second >= SortLayout.WRONG_BEFORE_HINT)) {
                spots.firstOrNull { it.bin.id == card.bin }?.let { TravelHint(w / 2, h / 2, it.x, it.y) }
            }
        }
    }
}

@Composable
private fun BoxScope.BinView(spot: BinAt, cards: List<JourneySortCard>, pop: Float, shake: Float, alifbaFont: FontFamily) {
    val colour = binColours[spot.index % binColours.size]
    val shape = RoundedCornerShape(SortLayout.CORNER)
    Column(
        modifier = Modifier
            .offset(x = spot.x - spot.width / 2 + shake.dp, y = spot.y - spot.height / 2)
            .size(spot.width, spot.height)
            .scale(pop)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.88f), shape)
            .border(3.dp, colour, shape),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = spot.bin.label,
            fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White,
            maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().background(colour).padding(horizontal = 8.dp, vertical = 4.dp)
        )
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            cards.forEach { card ->
                Text(
                    text = card.label,
                    fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = interactionInk,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * One card, resting on the pile at ([homeX], [homeY]). Let go over a bin that takes it and it
 * drops in and fades; anywhere else and it bounces back to the pile.
 */
@Composable
private fun BoxScope.SortCard(
    card: JourneySortCard,
    homeX: Dp, homeY: Dp, width: Dp, height: Dp,
    alifbaFont: FontFamily,
    onTouch: () -> Unit,
    binAt: (centre: Offset) -> BinAt?,
    wiggle: Boolean,
    onDrop: (BinAt?) -> Boolean,
    onAccepted: (BinAt) -> Unit,
    onRefused: (BinAt) -> Unit,
    onGone: () -> Unit
) {
    val feedback = rememberStepFeedback()
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val offset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val scale = remember { Animatable(0.85f) }
    val alpha = remember { Animatable(1f) }
    var lifted by remember { mutableStateOf(false) }
    var dropped by remember { mutableStateOf(false) }
    val currentBinAt by rememberUpdatedState(binAt)
    val currentOnDrop by rememberUpdatedState(onDrop)
    val bounceHome = spring<Offset>(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow)

    // Idle: the card lifts a little and rocks from side to side, to say "pick me up"
    val rock by rememberInfiniteTransition(label = "cardWiggle").animateFloat(
        initialValue = -1f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(260), RepeatMode.Reverse), label = "cardWiggleTurn"
    )
    val wiggling = wiggle && !lifted && !dropped

    // A new top card pops up onto the pile
    LaunchedEffect(Unit) { scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)) }

    Box(
        modifier = Modifier
            .zIndex(if (lifted || dropped) 10f else 2f)
            .offset(x = homeX - width / 2, y = homeY - height / 2)
            .offset { IntOffset(offset.value.x.roundToInt(), offset.value.y.roundToInt()) }
            .size(width, height)
            .graphicsLayer {
                this.alpha = alpha.value
                val lift = if (wiggling) SortLayout.WIGGLE_SCALE else 1f
                scaleX = scale.value * lift
                scaleY = scale.value * lift
                rotationZ = if (wiggling) rock * SortLayout.WIGGLE_DEGREES else 0f
            }
            .shadow(if (lifted) 10.dp else 4.dp, RoundedCornerShape(SortLayout.CORNER))
            .background(Color.White, RoundedCornerShape(SortLayout.CORNER))
            .border(2.dp, interactionGold, RoundedCornerShape(SortLayout.CORNER))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = {
                        onTouch()
                        if (dropped) return@detectDragGestures
                        lifted = true
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        scope.launch { scale.animateTo(DragLayout.LIFT_SCALE, spring(stiffness = Spring.StiffnessMedium)) }
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        if (!dropped) scope.launch { offset.snapTo(offset.value + amount) }
                    },
                    onDragCancel = {
                        lifted = false
                        scope.launch { scale.animateTo(1f) }
                        scope.launch { offset.animateTo(Offset.Zero, bounceHome) }
                    },
                    onDragEnd = {
                        onTouch()
                        if (dropped) return@detectDragGestures
                        val home = with(density) { Offset(homeX.toPx(), homeY.toPx()) }
                        val spot = currentBinAt(home + offset.value)
                        val taken = currentOnDrop(spot)
                        scope.launch {
                            if (taken && spot != null) {
                                dropped = true
                                feedback.play(JourneyEffect.Click)
                                onAccepted(spot)
                                launch { scale.animateTo(DragLayout.SNAP_SCALE, tween(180)) }
                                val to = with(density) { Offset(spot.x.toPx(), spot.y.toPx()) } - home
                                offset.animateTo(to, spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium))
                                alpha.animateTo(0f, tween(120))
                                onGone()
                            } else {
                                if (spot != null) {
                                    feedback.play(JourneyEffect.Thud)
                                    onRefused(spot)
                                }
                                launch { scale.animateTo(1f) }
                                offset.animateTo(Offset.Zero, bounceHome)
                                lifted = false
                            }
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = card.label,
            fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = interactionInk,
            maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 10.dp)
        )
    }
}

// ---------------------------------------------------------------------------------------------
// throw
// ---------------------------------------------------------------------------------------------

/** Layout and feel numbers for throw, the same on iOS (ThrowLayout). */
internal object ThrowLayout {
    /** A flick must travel at least this far upward to count as a throw */
    val MIN_FLICK = 24.dp
    /** cos(75 degrees): how far off the pillar's direction a flick may point */
    const val TOLERANCE_COS = 0.26f
    const val FLIGHT_MS = 420
    /** Pause after a pebble lands before the next one can be thrown */
    const val REST_MS = 160L
    /** Nothing is placed above this (below the safe area): the progress bar and top buttons sit there. The title is hidden. */
    val TOP_CLEAR = 56.dp
    /** Nothing is placed in this much of the bottom (above the safe area): the one-line dialog and the arrow */
    val BOTTOM_CLEAR = 80.dp
    /** A large pillar's height when there is room, and the least it may be */
    val PILLAR_MAX = 160.dp
    val PILLAR_MIN = 120.dp
    /** Width of a pillar against its height */
    const val PILLAR_ASPECT = 0.34f
    /** Room kept under the pillars for the pebbles */
    val PILE_ROOM = 44.dp
    val PEBBLE = 26.dp
    /** Degrees a pillar rocks when it is hit */
    const val ROCK = 4f

    /** Small is three quarters of large, so it is still [PILLAR_MIN] tall when large is [PILLAR_MAX] */
    fun sizeFactor(size: String): Float = when (size) {
        "small" -> 0.75f
        "medium" -> 0.875f
        else -> 1f
    }
}

/** A pillar's place on screen, in dp: its centre and size. */
private class PillarAt(val target: JourneyThrowTarget, val x: Dp, val y: Dp, val width: Dp, val height: Dp)

/**
 * "throw": the jamarat. Stone pillars stand at their anchors. Pebbles wait under the pillar
 * whose turn it is; the child flicks upward and one arcs to it, lands with a puff, the pillar
 * rocks, and the callout floats up. When a pillar has had its pebbles the pile moves to the next.
 *
 * What counts as a throw: any drag that ends at least [ThrowLayout.MIN_FLICK] higher than it
 * started and points within 75 degrees of the pillar. Where the finger starts doesn't matter.
 * Anything else just gives the pebble a wobble; nothing is lost and there is no way to miss.
 */
@Composable
internal fun ThrowStep(
    step: JourneyStep.Throw,
    placed: List<JourneyPlaced>,
    topInset: Dp,
    bottomInset: Dp,
    alifbaFont: FontFamily,
    onThrow: (targetId: String) -> Boolean
) {
    val feedback = rememberStepFeedback()
    val hint = rememberIdleHint()
    val scope = rememberCoroutineScope()
    val flight = remember { Animatable(0f) }   // 0 at the pile, 1 at the pillar
    val puff = remember { Animatable(1f) }     // 0 -> 1 as the puff spreads and fades; 1 = not showing
    val callout = remember { Animatable(1f) }  // same, for the floating words
    val wobble = remember { Animatable(0f) }
    val rocks = remember(step.id) { step.targets.associate { it.id to Animatable(0f) } }
    var flying by remember { mutableStateOf(false) }
    /** Pebbles that have landed and counted: restarts the chips flying off the pillar */
    var chips by remember { mutableStateOf(0) }
    /** The pillar the pebble in the air was thrown at; the puff and callout show there */
    var aimedAt by remember { mutableStateOf<String?>(null) }
    val currentOnThrow by rememberUpdatedState(onThrow)

    InteractionScene { width, height ->
        val frame = SceneFrame(width, height)
        // While throwing, the title is hidden and the dialog is one line, so the pillars get more room
        val top = topInset + ThrowLayout.TOP_CLEAR
        val bottom = height - bottomInset - ThrowLayout.BOTTOM_CLEAR
        val tallest = (bottom - top - ThrowLayout.PILE_ROOM).coerceIn(ThrowLayout.PILLAR_MIN, ThrowLayout.PILLAR_MAX)
        val spots = step.targets.map { target ->
            val h = tallest * ThrowLayout.sizeFactor(target.size)
            val lowest = maxOf(top + h / 2, bottom - ThrowLayout.PILE_ROOM - h / 2)
            PillarAt(target, frame.x(target.anchor), frame.y(target.anchor).coerceIn(top + h / 2, lowest), h * ThrowLayout.PILLAR_ASPECT, h)
        }
        val current = step.current(placed)
        val currentSpot = spots.firstOrNull { it.target.id == current?.id }
        // The pile slides along to wait under the pillar whose turn it is
        val pileX by animateDpAsState(currentSpot?.x ?: spots.last().x, spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow), label = "pile")
        val pileY = bottom - ThrowLayout.PEBBLE / 2 - 4.dp
        val density = LocalDensity.current
        val latestSpot by rememberUpdatedState(currentSpot)
        val latestPile by rememberUpdatedState(with(density) { Offset(pileX.toPx(), pileY.toPx()) })

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(step.id) {
                    val minFlick = ThrowLayout.MIN_FLICK.toPx()
                    var moved = Offset.Zero
                    detectDragGestures(
                        onDragStart = { hint.poke(); moved = Offset.Zero },
                        onDrag = { _, delta -> moved += delta },
                        onDragEnd = {
                            hint.poke()
                            val spot = latestSpot
                            if (flying || spot == null) return@detectDragGestures
                            val toPillar = Offset(spot.x.toPx(), spot.y.toPx()) - latestPile
                            val length = hypot(moved.x, moved.y)
                            val reach = hypot(toPillar.x, toPillar.y)
                            val aim = if (length == 0f || reach == 0f) 0f else (moved.x * toPillar.x + moved.y * toPillar.y) / (length * reach)
                            if (moved.y < -minFlick && aim > ThrowLayout.TOLERANCE_COS) {
                                flying = true
                                aimedAt = spot.target.id
                                scope.launch {
                                    flight.snapTo(0f)
                                    flight.animateTo(1f, tween(ThrowLayout.FLIGHT_MS, easing = LinearEasing))
                                    if (currentOnThrow(spot.target.id)) {
                                        feedback.play(JourneyEffect.Knock)
                                        chips++
                                        launch { puff.snapTo(0f); puff.animateTo(1f, tween(380)) }
                                        launch { callout.snapTo(0f); callout.animateTo(1f, tween(900)) }
                                        launch {
                                            rocks[spot.target.id]?.let {
                                                it.snapTo(ThrowLayout.ROCK)
                                                it.animateTo(0f, spring(dampingRatio = 0.3f, stiffness = Spring.StiffnessMedium))
                                            }
                                        }
                                    }
                                    delay(ThrowLayout.REST_MS)
                                    flight.snapTo(0f)
                                    flying = false
                                }
                            } else if (length > minFlick / 2) {
                                // Not a throw: the pebble shakes its head, nothing is lost
                                scope.launch {
                                    wobble.snapTo(1f)
                                    wobble.animateTo(0f, tween(300))
                                }
                            }
                        }
                    )
                }
        ) {
            // Pillars, each with its name and how many pebbles it has had
            spots.forEach { spot ->
                val hits = step.hits(placed, spot.target)
                val full = hits >= spot.target.count
                val isCurrent = spot.target.id == current?.id
                Box(
                    modifier = Modifier
                        .offset(x = spot.x - spot.width / 2, y = spot.y - spot.height / 2)
                        .size(spot.width, spot.height),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCurrent) GlowRing(size = spot.height * 0.9f)
                    Canvas(
                        Modifier
                            .fillMaxSize()
                            .alpha(if (isCurrent || full) 1f else 0.6f)
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(0.5f, 1f)
                                rotationZ = rocks.getValue(spot.target.id).value
                            }
                    ) { drawNamedSprite(spot.target.sprite.ifEmpty { "pillar_large" }, Rect(Offset.Zero, size)) }
                    if (full) {
                        Icon(
                            Icons.Rounded.Check, contentDescription = null, tint = Color.White,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = (-10).dp)
                                .size(26.dp)
                                .shadow(3.dp, CircleShape)
                                .background(interactionGold, CircleShape)
                                .padding(3.dp)
                        )
                    }
                }
                // Name and pebble dots sit beside the pillar, on the side with more room
                val onLeft = spot.target.anchor.x > 0.6f
                Column(
                    horizontalAlignment = if (onLeft) Alignment.End else Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .offset(x = if (onLeft) spot.x - spot.width / 2 - 8.dp - 130.dp else spot.x + spot.width / 2 + 8.dp, y = spot.y - 20.dp)
                        .size(130.dp, 44.dp)
                ) {
                    if (spot.target.label.isNotEmpty()) PieceLabel(spot.target.label, alifbaFont)
                    if (!full && isCurrent) {
                        if (spot.target.count <= 7) StepDots(done = hits, total = spot.target.count)
                        else PieceLabel("$hits / ${spot.target.count}", alifbaFont)
                    }
                }
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val from = Offset(pileX.toPx(), pileY.toPx())
                val r = ThrowLayout.PEBBLE.toPx() / 2
                if (current != null) {
                    // The pile of pebbles waiting to be thrown
                    listOf(-2.2f to 0.1f, -1.1f to 0.4f, 1.2f to 0.4f, 2.3f to 0.1f).forEach { (dx, dy) ->
                        val pr = r * 0.8f
                        drawPictureOr("hajj_pebble", JourneySprite.Pebble, Rect(Offset(from.x + dx * pr - pr, from.y + dy * pr - pr), Size(pr * 2, pr * 2)))
                    }
                }
                val aimed = spots.firstOrNull { it.target.id == aimedAt }
                if (current != null || flying) {
                    // The pebble in hand, or in the air on its arc
                    val t = if (flying) flight.value else 0f
                    val to = if (flying && aimed != null) Offset(aimed.x.toPx(), (aimed.y - aimed.height * 0.15f).toPx()) else from
                    val arc = 36.dp.toPx() * 4f * t * (1f - t)
                    val p = Offset(from.x + (to.x - from.x) * t + wobble.value * 8.dp.toPx(), from.y + (to.y - from.y) * t - arc)
                    val pr = r * (1f - 0.3f * t)
                    drawPictureOr("hajj_pebble", JourneySprite.Pebble, Rect(Offset(p.x - pr, p.y - pr), Size(pr * 2, pr * 2)))
                }
                // The puff where it lands
                if (puff.value < 1f && aimed != null) {
                    val at = Offset(aimed.x.toPx(), (aimed.y - aimed.height * 0.15f).toPx())
                    drawCircle(Color.White.copy(alpha = 0.8f * (1f - puff.value)), 10.dp.toPx() + 30.dp.toPx() * puff.value, at)
                }
            }

            // Chips fly off where the pebble hit
            spots.firstOrNull { it.target.id == aimedAt }?.let { EffectBurst(JourneyEffect.Knock, it.x, it.y - it.height * 0.15f, chips) }

            // The callout, floating up from the pillar and fading
            spots.firstOrNull { it.target.id == aimedAt }?.let { aimed ->
                if (callout.value < 1f && step.callout.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .offset(x = aimed.x - 90.dp, y = aimed.y - aimed.height / 2 - 26.dp - 30.dp * callout.value)
                            .size(180.dp, 30.dp)
                            .alpha(1f - callout.value),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = step.callout,
                            fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = interactionInk,
                            maxLines = 1,
                            modifier = Modifier.background(Color.White.copy(alpha = 0.92f), CircleShape).padding(horizontal = 14.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (hint.visible && !flying && currentSpot != null) TravelHint(pileX, pileY, currentSpot.x, currentSpot.y)
        }
    }
}
