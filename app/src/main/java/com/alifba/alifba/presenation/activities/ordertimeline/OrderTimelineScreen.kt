package com.alifba.alifba.presenation.activities.ordertimeline

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alifba.alifba.R
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.journey.JourneyAudio
import com.alifba.alifba.presenation.activities.journey.SpriteImages
import com.alifba.alifba.presenation.activities.journey.drawNamedSprite
import com.alifba.alifba.presenation.activities.play.PlayCelebration
import com.alifba.alifba.presenation.activities.play.PlayCopy
import com.alifba.alifba.presenation.activities.play.PlayDialog
import com.alifba.alifba.presenation.activities.play.PlayEndCard
import com.alifba.alifba.presenation.activities.play.PlayFitText
import com.alifba.alifba.presenation.activities.play.PlayLayout
import com.alifba.alifba.presenation.activities.play.PlayRoundsTopBar
import com.alifba.alifba.presenation.activities.play.PlayScaled
import com.alifba.alifba.presenation.activities.play.PlaySoundPool
import com.alifba.alifba.presenation.activities.play.drawPlayGlow
import com.alifba.alifba.presenation.activities.play.playBackground
import com.alifba.alifba.presenation.activities.safari.CardTheme
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

// The "put in order" game screen: any games/{id} of type "order-timeline" plays here (see OrderTimelineModels.kt).
// Landscape, full screen, opened from a hub card of type "order-timeline". The story player's look (style guide section
// 15, "Journeys and Play"), sharing the other Play games' pieces (play/PlayKit.kt): the top bar, the text box, the
// celebration, the end card, the effects. Upper half: a dotted trail with a slot per card, earliest at the left; lower
// part: the tray of shuffled cards. No mascot (house rule for every Activities screen). Voice: the intro once, the hints,
// the done line. Sounds: match-lines' snap, slide-back and round sounds and the memory game's fanfare. Both follow the
// app's sound setting (SoundEffectManager), as every activity's voice and effects do. iOS: OrderTimelineScreen.swift.

/** Layout numbers, in dp. iOS uses the same names and values (OrderLayout), in points. */
internal object OrderLayout {
    /** Gap round the play area, inside the top bar and the dialog */
    val AREA_PAD = 8.dp
    /** Cards are 3:4 portrait */
    const val CARD_ASPECT = 0.75f
    /** Gap between the trail's row and the tray's: a share of the card height, never under MIN_ROW_GAP dp */
    const val ROW_GAP_SHARE = 0.2f
    const val MIN_ROW_GAP = 16f
    /** Least gap between cards side by side, dp */
    const val MIN_COL_GAP = 12f
    /** Room at each end of the trail for "First" and "Last", dp */
    const val LABEL_ROOM = 56f
    val CARD_CORNER = 14.dp
    /** The card's border, in its colour */
    val CARD_BORDER = 4.dp
    /** The card's column, top to bottom: the sticker's square, the English name, the Arabic */
    const val STICKER_SHARE = 0.6f
    const val NAME_SHARE = 0.22f
    const val ARABIC_SHARE = 0.18f
    /** A slot takes a card whose box comes within half a card of it: centres within 1.5 cards each way */
    const val DROP_REACH = 1.5f
    /** A card being dragged: lifted a little */
    const val LIFT_SCALE = 1.05f
    /** The dotted trail: how far it waves up and down, over what length, and its dots */
    val PATH_WAVE = 5.dp
    val PATH_WAVELENGTH = 160.dp
    val PATH_DOT = 3.2.dp
    val PATH_STEP = 13.dp
    /** The slots' dashed outline: its width, dash and gap, and its ink at rest */
    val SLOT_STROKE = 2.dp
    val SLOT_DASH = 8.dp
    val SLOT_DASH_GAP = 6.dp
    const val SLOT_INK = 0.4f
    const val SLOT_FILL = 0.45f
}

/** Timings, in ms. The same on iOS (OrderTiming). */
internal object OrderTiming {
    /** A right card snapping into its slot, eased */
    const val SNAP_MS = 200
    /** A card sliding back to its place in the tray, eased */
    const val BACK_MS = 350
    /** Lifting a card as it's picked up */
    const val LIFT_MS = 120
    /** The soft gold glow of a placed card fading in */
    const val GLOW_MS = 250
    /** The hint card's glow: one breath in and out */
    const val HINT_PULSE_MS = 1200
    /** The next empty slot's outline: one breath in and out */
    const val SLOT_PULSE_MS = 1400
    /** From a round's last placement to the slide (or the finish) */
    const val ROUND_PAUSE_MS = 800L
    /** The round sliding out to the left as the next slides in from the right */
    const val SLIDE_MS = 450
    /** From the celebration (the fanfare, the done line) to the end card */
    const val END_CARD_AFTER_MS = 1400L
}

/** Wrong cards in a row (at the next slot) before the hint comes by itself; a right one starts the count again */
internal const val WRONG_IN_A_ROW_FOR_HINT = 2

/** The words on the game's own pill, button and trail. The same on iOS. */
internal object OrderCopy {
    fun round(n: Int, of: Int) = "Round $n / $of"
    const val HINT = "Give me a hint"
    const val FIRST = "First"
    const val LAST = "Last"
}

/** The game's sound effects: match-lines' bundled ones and the memory game's fanfare */
private object OrderSound {
    val SNAP = R.raw.match_snap
    val BACK = R.raw.match_shrink
    val ROUND = R.raw.match_round
    val FINISH = R.raw.memory_fanfare
    val ALL = listOf(SNAP, BACK, ROUND, FINISH)
}

/** One size for every card, in the tray and in the slots, and where the rows and places are (dp, in the play area) */
internal data class OrderFit(
    val cardWidth: Float, val cardHeight: Float, val rowGap: Float,
    /** The slots' and the tray places' left edges (the tray stands under the trail, place for place) */
    val columnsX: List<Float>,
    val trailTop: Float, val trayTop: Float
) {
    val trailMiddle: Float get() = trailTop + cardHeight / 2f
}

/**
 * The largest 3:4 card for which both rows (the trail's slots, the tray) fit the play area of [width] x [height] (dp):
 * two cards high with a gap of max(MIN_ROW_GAP, ROW_GAP_SHARE x height) between, and [n] across with at least
 * MIN_COL_GAP between and LABEL_ROOM at each end for "First" and "Last". The places are spread evenly over the width
 * between the labels (each in the middle of its share), and both rows are centred down the height. iOS: fitOrder.
 */
internal fun fitOrder(width: Float, height: Float, n: Int): OrderFit {
    var h = max(1f, min((height - OrderLayout.MIN_ROW_GAP) / 2f, height / (2f + OrderLayout.ROW_GAP_SHARE)))
    var w = h * OrderLayout.CARD_ASPECT
    val wByWidth = (width - 2 * OrderLayout.LABEL_ROOM - (n - 1) * OrderLayout.MIN_COL_GAP) / n
    if (w > wByWidth) {
        w = max(1f, wByWidth)
        h = w / OrderLayout.CARD_ASPECT
    }
    val rowGap = max(OrderLayout.MIN_ROW_GAP, h * OrderLayout.ROW_GAP_SHARE)
    val top = (height - (2 * h + rowGap)) / 2f
    val share = (width - 2 * OrderLayout.LABEL_ROOM) / n
    return OrderFit(
        cardWidth = w, cardHeight = h, rowGap = rowGap,
        columnsX = List(n) { OrderLayout.LABEL_ROOM + share * (it + 0.5f) - w / 2f },
        trailTop = top, trayTop = top + h + rowGap
    )
}

/** One deal: the rounds, where play is, and what has been placed. Fresh on every open and "Play again". */
@Stable
internal class OrderPlay(val deal: List<OrderRound>, val dealId: Int) {
    var round by mutableIntStateOf(0)
    /** The cards placed this round, slot by slot from the left */
    val placed = mutableStateListOf<String>()
    var wrongInARow = 0
    /** A round is over (the pause, the slide): no drags, no hints */
    var between by mutableStateOf(false)
    /** The round sliding out, while the next slides in */
    var outgoing by mutableStateOf<Int?>(null)
    var finishing by mutableStateOf(false)
    val current: OrderRound get() = deal[round]
    /** The card that belongs in the next empty slot: the earliest one left in the tray */
    val next: String? get() = current.order.getOrNull(placed.size)
}

/** What the dialog says, and the clip that says it; [key] is new for every line */
internal data class OrderLine(val key: Int, val text: String, val clip: String?)

@Composable
fun OrderTimelineScreen(
    gameId: String,
    alifbaFont: FontFamily,
    isPremium: Boolean,
    /** The game is premium and the child isn't: the caller closes this and shows the paywall */
    onPaywall: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    SpriteImages.init(context) // the stickers are bundled pictures
    val scope = rememberCoroutineScope()
    val store = remember { OrderTimelineStore(context) }
    val theme = CardTheme.JOURNEY
    val sounds = remember { PlaySoundPool(context, OrderSound.ALL) }
    var game by remember(gameId) { mutableStateOf<OrderTimelineGame?>(null) }
    var failed by remember(gameId) { mutableStateOf(false) }
    var audio by remember(gameId) { mutableStateOf<JourneyAudio?>(null) }
    var play by remember(gameId) { mutableStateOf<OrderPlay?>(null) }
    var deals by remember { mutableIntStateOf(0) }
    var line by remember { mutableStateOf<OrderLine?>(null) }
    var lines by remember { mutableIntStateOf(0) }
    /** The card whose hint is current: it glows until it's placed or the round ends */
    var hintId by remember { mutableStateOf<String?>(null) }
    /** The hint timer starts once the intro is over; [hintKey] restarts it (every right placement, every hint) */
    var introDone by remember { mutableStateOf(false) }
    var hintKey by remember { mutableIntStateOf(0) }
    val slide = remember { Animatable(0f) }
    var celebrating by remember { mutableStateOf(false) }
    var endCard by remember { mutableStateOf(false) }
    // The delays under way (the round pause and slide, the finish), cancelled by "Play again"
    val jobs = remember { mutableListOf<Job>() }

    BackHandler { onClose() }
    DisposableEffect(Unit) {
        onDispose {
            audio?.stop()
            sounds.release()
        }
    }

    LaunchedEffect(gameId) {
        val loaded = try {
            FirebaseFirestore.getInstance().collection("games").document(gameId).get().await().data?.let { OrderTimelineGame.fromFirestore(gameId, it) }
        } catch (e: Exception) {
            Log.w("OrderTimeline", "Couldn't load games/$gameId", e)
            null
        }
        if (loaded == null) { failed = true; return@LaunchedEffect }
        if (loaded.premium && !isPremium) { onPaywall(); return@LaunchedEffect }
        val player = JourneyAudio(context, scope, loaded.storagePath, loaded.version) { loaded.url(it) }
        player.prefetch(loaded.allClips)
        audio = player
        game = loaded
        play = OrderPlay(OrderDeck.deal(loaded), ++deals)
        // The intro, once, on open: shown and said. The hint timer waits for it to end (or be cut short by a hint).
        if (loaded.intro.isNotBlank()) line = OrderLine(++lines, loaded.intro, loaded.introAudio)
        player.play(listOfNotNull(loaded.introAudio), first = 1) { introDone = true }
    }

    fun later(block: suspend () -> Unit) {
        jobs.removeAll { it.isCompleted }
        jobs += scope.launch { block() }
    }

    /** Says a clip, cutting off whatever is playing; with no clip, just stops it. Never two clips at once. */
    fun say(clip: String?) {
        if (clip != null) audio?.play(clip) else audio?.stop()
    }

    /** The hint for the next slot's card: it glows, its hint shows and is said. Restarts the hint timer. */
    fun giveHint() {
        val p = play ?: return
        val g = game ?: return
        if (p.between || p.finishing) return
        val card = p.next?.let(g::card) ?: return
        hintId = card.id
        line = OrderLine(++lines, card.hint, card.hintAudio)
        say(card.hintAudio)
        hintKey++
    }

    // The hint timer: a hint by itself after hintAfterSeconds without a right placement or a hint, from when the round
    // starts and the intro has ended; paused between rounds and in the finish
    LaunchedEffect(hintKey, introDone, play?.dealId, play?.round, play?.between, play?.finishing) {
        val p = play ?: return@LaunchedEffect
        val g = game ?: return@LaunchedEffect
        if (!introDone || p.between || p.finishing) return@LaunchedEffect
        delay(g.hintAfterSeconds * 1000L)
        giveHint()
    }

    /** The round's slots are all filled: the round sound, a pause, then the next round slides in, or the finish */
    fun roundDone(p: OrderPlay, g: OrderTimelineGame) {
        sounds.play(OrderSound.ROUND)
        p.between = true
        hintId = null
        val last = p.round >= p.deal.lastIndex
        if (last) p.finishing = true
        later {
            delay(OrderTiming.ROUND_PAUSE_MS)
            if (last) {
                celebrating = true
                sounds.play(OrderSound.FINISH)
                store.recordCompleted(g.id, g.title)
                line = OrderLine(++lines, g.doneText, g.doneAudio)
                say(g.doneAudio)
                delay(OrderTiming.END_CARD_AFTER_MS)
                endCard = true
                return@later
            }
            p.outgoing = p.round
            p.round++
            p.placed.clear()
            p.wrongInARow = 0
            line = null
            slide.snapTo(0f)
            slide.animateTo(1f, tween(OrderTiming.SLIDE_MS, easing = FastOutSlowInEasing))
            p.outgoing = null
            p.between = false
        }
    }

    /** The right card went into the next slot */
    fun placed(id: String) {
        val p = play ?: return
        val g = game ?: return
        p.placed += id
        p.wrongInARow = 0
        sounds.play(OrderSound.SNAP)
        // A hint showing for it ends
        if (hintId == id) {
            hintId = null
            line = null
            audio?.stop()
        }
        hintKey++
        if (p.placed.size == p.current.order.size) roundDone(p, g)
    }

    /** A wrong card was dropped on the next slot: it slides back; two in a row bring the hint */
    fun wrong() {
        val p = play ?: return
        sounds.play(OrderSound.BACK)
        p.wrongInARow++
        if (p.wrongInARow >= WRONG_IN_A_ROW_FOR_HINT) {
            p.wrongInARow = 0
            giveHint()
        }
    }

    fun playAgain() {
        val g = game ?: return
        jobs.forEach { it.cancel() }
        jobs.clear()
        audio?.stop()
        line = null
        hintId = null
        celebrating = false
        endCard = false
        // No intro this time: the hint timer starts with the new round
        introDone = true
        play = OrderPlay(OrderDeck.deal(g), ++deals)
    }

    PlayScaled {
        Box(Modifier.fillMaxSize().background(playBackground(theme))) {
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                PlayRoundsTopBar(
                    play?.takeIf { game != null }?.let { OrderCopy.round(it.round + 1, it.deal.size) }, theme, alifbaFont,
                    OrderCopy.HINT, onHint = if (game != null) ({ giveHint() }) else null, onClose = onClose
                )
                // The play area: between the top bar and the dialog's reserved room
                Box(
                    Modifier.weight(1f).fillMaxWidth().padding(horizontal = PlayLayout.SIDE, vertical = OrderLayout.AREA_PAD),
                    contentAlignment = Alignment.Center
                ) {
                    val g = game
                    val p = play
                    when {
                        failed -> Text(PlayCopy.UNAVAILABLE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = theme.ink)
                        g == null || p == null -> CircularProgressIndicator(color = theme.ink)
                        else -> key(p.dealId) {
                            OrderArea(g, p, theme, alifbaFont, hintId, slide.value, onPlaced = ::placed, onWrong = ::wrong)
                            if (celebrating) PlayCelebration(Modifier.fillMaxSize())
                        }
                    }
                }
                Box(
                    Modifier.fillMaxWidth().height(PlayLayout.DIALOG_RESERVED).padding(horizontal = PlayLayout.SIDE),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    line?.let { l -> key(l.key) { PlayDialog(l.text, theme, alifbaFont) { l.clip?.let { audio?.play(it) } } } }
                }
                Spacer(Modifier.height(PlayLayout.BOTTOM))
            }
            val g = game
            if (endCard && g != null) {
                PlayEndCard(theme, alifbaFont, g.title, onPlayAgain = ::playAgain, onClose = onClose, gameId = g.id) {
                    if (g.doneText.isNotBlank()) {
                        Text(g.doneText, fontFamily = alifbaFont, fontSize = 17.sp, lineHeight = 22.sp, color = activityInk, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

/** How far a sliding round travels, in play-area widths (a little more than one, so it's fully gone) */
private const val SLIDE_DISTANCE = 1.15f

/**
 * The round: the trail and its slots above, the tray below, and the cards. A tray card can be dragged (one finger, one
 * card at a time), lifted a little; let go near the next empty slot it snaps in if it's the right one and slides back if
 * not; let go anywhere else it slides back. Placed cards stay put. While a round slides out ([slide] 0 to 1), it is
 * drawn moving left beside the next one coming in from the right.
 */
@Composable
private fun OrderArea(
    game: OrderTimelineGame, play: OrderPlay, theme: CardTheme, alifbaFont: FontFamily, hintId: String?, slide: Float,
    onPlaced: (String) -> Unit, onWrong: () -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val n = play.current.order.size
        val fit = remember(maxWidth, maxHeight, n) { fitOrder(maxWidth.value, maxHeight.value, n) }
        val density = LocalDensity.current.density
        val areaWidthPx = maxWidth.value * density
        val scope = rememberCoroutineScope()
        val round = play.current
        val cardSize = Size(fit.cardWidth * density, fit.cardHeight * density)
        fun slotAt(k: Int) = Offset(fit.columnsX[k] * density, fit.trailTop * density)
        fun trayAt(i: Int) = Offset(fit.columnsX[i] * density, fit.trayTop * density)
        // Where each card of this round stands (its top-left, px): its tray place, or its slot once placed
        val places = remember(play.round, fit) {
            round.tray.mapIndexed { i, id ->
                val k = play.placed.indexOf(id)
                id to Animatable(if (k >= 0) slotAt(k) else trayAt(i), Offset.VectorConverter)
            }.toMap()
        }
        var dragId by remember { mutableStateOf<String?>(null) }
        var dragAt by remember { mutableStateOf(Offset.Zero) }
        val grab = remember { arrayOf(Offset.Zero) }

        fun start(at: Offset): Boolean {
            if (play.between || play.finishing || dragId != null) return false
            val id = round.tray.reversed().firstOrNull { it !in play.placed && Rect(places.getValue(it).value, cardSize).contains(at) } ?: return false
            val place = places.getValue(id)
            grab[0] = at - place.value
            dragAt = place.value
            dragId = id
            scope.launch { place.stop() }
            return true
        }

        fun end() {
            val id = dragId ?: return
            val place = places.getValue(id)
            val at = dragAt
            scope.launch {
                place.snapTo(at)
                dragId = null
                val centre = at + Offset(cardSize.width / 2f, cardSize.height / 2f)
                // The nearest slot within reach (half a card from its edge)
                val slot = (0 until n).map { k -> k to (slotAt(k) + Offset(cardSize.width / 2f, cardSize.height / 2f)) }
                    .filter { (_, c) -> abs(c.x - centre.x) <= cardSize.width * OrderLayout.DROP_REACH && abs(c.y - centre.y) <= cardSize.height * OrderLayout.DROP_REACH }
                    .minByOrNull { (_, c) -> (c - centre).getDistance() }?.first
                val home = trayAt(round.tray.indexOf(id))
                // Only the leftmost empty slot takes a card
                if (slot != null && slot == play.placed.size && !play.between && !play.finishing) {
                    if (id == round.order[slot]) {
                        onPlaced(id)
                        place.animateTo(slotAt(slot), tween(OrderTiming.SNAP_MS, easing = FastOutSlowInEasing))
                    } else {
                        onWrong()
                        place.animateTo(home, tween(OrderTiming.BACK_MS, easing = FastOutSlowInEasing))
                    }
                } else place.animateTo(home, tween(OrderTiming.BACK_MS, easing = FastOutSlowInEasing))
            }
        }

        val onStart by rememberUpdatedState<(Offset) -> Boolean> { start(it) }
        val onMove by rememberUpdatedState<(Offset) -> Unit> { dragAt = it - grab[0] }
        val onEnd by rememberUpdatedState<() -> Unit> { end() }

        val slotPulse by rememberInfiniteTransition(label = "slotPulse").animateFloat(
            0f, 1f, infiniteRepeatable(tween(OrderTiming.SLOT_PULSE_MS / 2, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "slotPulseValue"
        )

        // The round sliding out to the left, every card in its slot
        val outgoing = play.outgoing
        if (outgoing != null) {
            val old = play.deal[outgoing]
            Box(Modifier.fillMaxSize().graphicsLayer { translationX = -slide * areaWidthPx * SLIDE_DISTANCE }) {
                Trail(fit, n, pulseSlot = null, pulse = 0f, theme, alifbaFont)
                old.order.forEachIndexed { k, id ->
                    val card = game.card(id) ?: return@forEachIndexed
                    val at = slotAt(k)
                    OrderCardView(
                        card, fit.cardWidth.dp, fit.cardHeight.dp, placed = true, hint = false, lifted = false, theme, alifbaFont,
                        Modifier.offset { IntOffset(at.x.roundToInt(), at.y.roundToInt()) }
                    )
                }
            }
        }
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { translationX = if (outgoing != null) (1f - slide) * areaWidthPx * SLIDE_DISTANCE else 0f }
                .pointerInput(play.dealId) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (!onStart(down.position)) return@awaitEachGesture
                        // One drag at a time: only this finger is followed
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || !change.pressed) { onEnd(); return@awaitEachGesture }
                            change.consume()
                            onMove(change.position)
                        }
                    }
                }
        ) {
            val pulseSlot = play.placed.size.takeIf { it < n && !play.between }
            Trail(fit, n, pulseSlot, slotPulse, theme, alifbaFont)
            // The card being dragged is drawn last, over the others
            round.tray.sortedBy { it == dragId }.forEach { id ->
                val card = game.card(id) ?: return@forEach
                val place = places.getValue(id)
                key(id) {
                    OrderCardView(
                        card, fit.cardWidth.dp, fit.cardHeight.dp, placed = id in play.placed, hint = id == hintId && id !in play.placed,
                        lifted = id == dragId, theme, alifbaFont,
                        Modifier.offset {
                            val at = if (id == dragId) dragAt else place.value
                            IntOffset(at.x.roundToInt(), at.y.roundToInt())
                        }
                    )
                }
            }
        }
    }
}

/**
 * The trail, drawn in code: a gentle dotted path (soft round dots in the ring colour, slightly wavy) across the width
 * through the slots' middle; a slot per card (a faint card-sized fill with a dashed outline in the ink at 40%, the next
 * empty one [pulseSlot] breathing brighter); "First" at the left end and "Last" at the right.
 */
@Composable
private fun Trail(fit: OrderFit, n: Int, pulseSlot: Int?, pulse: Float, theme: CardTheme, alifbaFont: FontFamily) {
    Canvas(Modifier.fillMaxSize()) {
        val middle = fit.trailMiddle.dp.toPx()
        val wave = OrderLayout.PATH_WAVE.toPx()
        val wavelength = OrderLayout.PATH_WAVELENGTH.toPx()
        val step = OrderLayout.PATH_STEP.toPx()
        var x = step / 2f
        while (x < size.width) {
            drawCircle(theme.ring, OrderLayout.PATH_DOT.toPx(), Offset(x, middle + wave * sin(2f * PI.toFloat() * x / wavelength)))
            x += step
        }
        val slotSize = Size(fit.cardWidth.dp.toPx(), fit.cardHeight.dp.toPx())
        val corner = CornerRadius(OrderLayout.CARD_CORNER.toPx())
        val dashes = PathEffect.dashPathEffect(floatArrayOf(OrderLayout.SLOT_DASH.toPx(), OrderLayout.SLOT_DASH_GAP.toPx()))
        for (k in 0 until n) {
            val topLeft = Offset(fit.columnsX[k].dp.toPx(), fit.trailTop.dp.toPx())
            val lit = if (k == pulseSlot) pulse else 0f
            drawRoundRect(Color.White.copy(alpha = OrderLayout.SLOT_FILL), topLeft, slotSize, corner)
            drawRoundRect(
                theme.ink.copy(alpha = OrderLayout.SLOT_INK + (1f - OrderLayout.SLOT_INK) * 0.6f * lit), topLeft, slotSize, corner,
                style = Stroke(width = OrderLayout.SLOT_STROKE.toPx() * (1f + 0.4f * lit), pathEffect = dashes)
            )
        }
    }
    val labelTop = (fit.trailMiddle - 10f).dp
    Text(
        OrderCopy.FIRST, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = theme.ink, maxLines = 1, textAlign = TextAlign.Center,
        modifier = Modifier.offset(x = 0.dp, y = labelTop).width(OrderLayout.LABEL_ROOM.dp)
    )
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Text(
            OrderCopy.LAST, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = theme.ink, maxLines = 1, textAlign = TextAlign.Center,
            modifier = Modifier.offset(x = maxWidth - OrderLayout.LABEL_ROOM.dp, y = labelTop).width(OrderLayout.LABEL_ROOM.dp)
        )
    }
}

/**
 * A card, the same in the tray and in a slot: white, a border in its colour, the sticker drawn in a square in its top
 * part, the English name (bold, one line, shrinking to fit) and the Arabic under it, smaller, right to left. Text and
 * sticker only: no prophet is ever shown. A soft gold glow once placed; a gentle pulsing glow while its hint is current;
 * lifted a little while dragged.
 */
@Composable
private fun OrderCardView(
    card: OrderCard, width: Dp, height: Dp, placed: Boolean, hint: Boolean, lifted: Boolean,
    theme: CardTheme, alifbaFont: FontFamily, modifier: Modifier
) {
    val shape = RoundedCornerShape(OrderLayout.CARD_CORNER)
    val glow by animateFloatAsState(if (placed) 1f else 0f, tween(OrderTiming.GLOW_MS), label = "orderGlow")
    val lift by animateFloatAsState(if (lifted) OrderLayout.LIFT_SCALE else 1f, tween(OrderTiming.LIFT_MS), label = "orderLift")
    val pulse = if (hint) {
        val p by rememberInfiniteTransition(label = "hintPulse").animateFloat(
            0.35f, 1f, infiniteRepeatable(tween(OrderTiming.HINT_PULSE_MS / 2, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "hintPulseValue"
        )
        p
    } else 0f
    Box(
        modifier
            .size(width, height)
            .graphicsLayer {
                scaleX = lift
                scaleY = lift
            }
            .drawBehind { drawPlayGlow(OrderLayout.CARD_CORNER, max(glow, pulse)) }
            .shadow(if (lifted) 12.dp else 3.dp, shape)
            .clip(shape)
            .background(Color.White)
    ) {
        Column(Modifier.fillMaxSize().padding(width * 0.06f), horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(Modifier.weight(OrderLayout.STICKER_SHARE).aspectRatio(1f, matchHeightConstraintsFirst = true)) {
                drawNamedSprite(card.art, Rect(Offset.Zero, size))
            }
            Box(Modifier.weight(OrderLayout.NAME_SHARE).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val nameSize = with(LocalDensity.current) { (height * 0.13f).coerceAtMost(20.dp).toSp() }
                PlayFitText(card.name, nameSize, minSize = 8.sp, maxLines = 1, color = theme.ink, fontFamily = alifbaFont, textAlign = TextAlign.Center)
            }
            Box(Modifier.weight(OrderLayout.ARABIC_SHARE).fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (card.nameAr.isNotBlank()) {
                    val arabicSize = with(LocalDensity.current) { (height * 0.105f).coerceAtMost(16.dp).toSp() }
                    PlayFitText(
                        card.nameAr, arabicSize, minSize = 7.sp, maxLines = 1, color = theme.ink, fontFamily = null, textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Normal, style = TextStyle(textDirection = TextDirection.Rtl)
                    )
                }
            }
        }
        Box(Modifier.fillMaxSize().border(OrderLayout.CARD_BORDER, card.colour, shape))
    }
}
