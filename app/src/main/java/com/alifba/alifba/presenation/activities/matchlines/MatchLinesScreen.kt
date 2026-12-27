package com.alifba.alifba.presenation.activities.matchlines

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.alifba.alifba.R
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
import com.alifba.alifba.presenation.activities.play.playBackground
import com.alifba.alifba.presenation.activities.play.drawPlayGlow
import com.alifba.alifba.presenation.activities.play.playImageRequest
import com.alifba.alifba.presenation.activities.play.preloadImages
import com.alifba.alifba.presenation.activities.safari.CardTheme
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

// The "draw the line" game screen: any games/{id} of type "match-lines" plays here (see MatchLinesModels.kt). Landscape,
// full screen, opened from a hub card of type "match-lines". The story player's look (style guide section 15, "Journeys
// and Play"), sharing the memory game's pieces (play/PlayKit.kt): the text box, the celebration, the end card. Names on
// the left, signs on the right, the middle left empty for the lines. No mascot (house rule for every Activities screen).
// Voice: the intro once, and the clues. Sounds: three bundled effects and the memory game's fanfare. Both follow the
// app's sound setting (SoundEffectManager), as every activity's voice and effects do. iOS: MatchLinesScreen.swift.

/** Layout numbers, in dp. iOS uses the same names and values (LinesLayout), in points. */
internal object LinesLayout {
    /** Gap round the play area, inside the top bar and the dialog */
    val AREA_PAD = 8.dp
    /** The middle share of the play area's width, left empty for the lines */
    const val MIDDLE_SHARE = 0.34f
    /** Gap between the cards in a column: a share of the card height, never under MIN_GAP dp */
    const val GAP_SHARE = 0.14f
    const val MIN_GAP = 8f
    /** Widest a card may be against its height, the same for both columns so they look alike */
    const val NAME_MAX_ASPECT = 2.6f
    const val SIGN_MAX_ASPECT = 2.6f
    val CARD_CORNER = 14.dp
    /** The name card's border, in the pair's colour */
    val NAME_BORDER = 4.dp
    /** The sign card's sticker: a square on its left, filling its height less this inset (a share of the height) all round */
    const val STICKER_INSET = 0.08f
    /** The lines: their width and the dots at their ends */
    val LINE_WIDTH = 5.dp
    val LINE_DOT = 4.5.dp
    /** A drop counts on a card this far outside it too */
    val DROP_SLOP = 10.dp
    /** A joined line takes the pair's colour when it is at least this dark; otherwise the ink */
    const val DARK_ENOUGH = 0.4f
}

/** Timings, in ms. The same on iOS (LinesTiming). */
internal object LinesTiming {
    /** A wrong (or dropped) line shrinking back to its card, eased */
    const val SHRINK_MS = 300
    /** The soft gold glow of joined cards fading in */
    const val GLOW_MS = 250
    /** A clue's name card glow: one breath in and out */
    const val CLUE_PULSE_MS = 1200
    /** From a round's last join to the slide (or the finish) */
    const val ROUND_PAUSE_MS = 800L
    /** The round sliding out to the left as the next slides in from the right */
    const val SLIDE_MS = 450
    /** From the celebration (and the fanfare) to the end card */
    const val END_CARD_AFTER_MS = 1400L
}

/** Wrong tries from the same card, in a round, before its pair's clue comes by itself */
internal const val WRONG_TRIES_FOR_CLUE = 2

/** The words on the game's own pill and button. The same on iOS. */
internal object LinesCopy {
    fun round(n: Int, of: Int) = "Round $n / $of"
    const val CLUE = "Give me a clue"
}

/** The game's sound effects, bundled in res/raw. The same files on iOS. */
private object LinesSound {
    val SNAP = R.raw.match_snap
    val SHRINK = R.raw.match_shrink
    val ROUND = R.raw.match_round
    /** The finish: the memory game's fanfare */
    val FINISH = R.raw.memory_fanfare
    val ALL = listOf(SNAP, SHRINK, ROUND, FINISH)
}

/** The size of every card in the round, worked out once from the play area */
internal data class LinesFit(val cardHeight: Float, val nameWidth: Float, val signWidth: Float, val gap: Float, val columnWidth: Float)

/**
 * Card sizes for [n] cards a column in a play area of [width] x [height] (dp). Each column has (1 - MIDDLE_SHARE) / 2 of
 * the width. The cards' height fills the column's height with gaps of max(MIN_GAP, GAP_SHARE x height): the smaller of
 * the two answers (gap at its minimum, gap as a share) is the one that fits. Their widths are the column's width, but
 * no wider than NAME_MAX_ASPECT (name cards) or SIGN_MAX_ASPECT (sign cards) times the height. iOS: fitLines.
 */
internal fun fitLines(width: Float, height: Float, n: Int): LinesFit {
    val column = width * (1f - LinesLayout.MIDDLE_SHARE) / 2f
    val h = max(1f, min((height - LinesLayout.MIN_GAP * (n - 1)) / n, height / (n + LinesLayout.GAP_SHARE * (n - 1))))
    return LinesFit(
        cardHeight = h,
        nameWidth = min(column, h * LinesLayout.NAME_MAX_ASPECT),
        signWidth = min(column, h * LinesLayout.SIGN_MAX_ASPECT),
        gap = max(LinesLayout.MIN_GAP, h * LinesLayout.GAP_SHARE),
        columnWidth = column
    )
}

/** One card's place in the play area, in px: its pair, its column, its box, and its inner edge's centre (where lines start) */
internal data class LinesSpot(val pairId: String, val left: Boolean, val box: Rect) {
    val anchor: Offset get() = if (left) Offset(box.right, box.center.y) else Offset(box.left, box.center.y)
}

/** A line being drawn, or shrinking back: from a card's inner edge to [to] (px) */
internal data class LinesDrag(val pairId: String, val left: Boolean, val from: Offset, val to: Offset)

/** One deal: the rounds, where play is, and what has been joined. Fresh on every open and "Play again". */
@Stable
internal class LinesPlay(val deal: List<LinesRound>, val dealId: Int) {
    var round by mutableIntStateOf(0)
    /** Pairs joined in the current round */
    val joined = mutableStateListOf<String>()
    /** Wrong tries this round, by the card the drag started from ("L:id" / "R:id") */
    val wrongs = mutableMapOf<String, Int>()
    /** A round is over (the pause, the slide): no drags, no clues */
    var between by mutableStateOf(false)
    /** The round sliding out, while the next slides in */
    var outgoing by mutableStateOf<Int?>(null)
    var finishing by mutableStateOf(false)
    val current: LinesRound get() = deal[round]
}

/** What the dialog says, and the clip that says it; [key] is new for every line */
internal data class LinesLine(val key: Int, val text: String, val clip: String?)

@Composable
fun MatchLinesScreen(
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
    val store = remember { MatchLinesStore(context) }
    val theme = CardTheme.JOURNEY
    val sounds = remember { PlaySoundPool(context, LinesSound.ALL) }
    var game by remember(gameId) { mutableStateOf<MatchLinesGame?>(null) }
    var failed by remember(gameId) { mutableStateOf(false) }
    var audio by remember(gameId) { mutableStateOf<JourneyAudio?>(null) }
    var play by remember(gameId) { mutableStateOf<LinesPlay?>(null) }
    var deals by remember { mutableIntStateOf(0) }
    var line by remember { mutableStateOf<LinesLine?>(null) }
    var lines by remember { mutableIntStateOf(0) }
    /** The pair whose clue is current: its name card glows until it's joined or another clue replaces it */
    var clueId by remember { mutableStateOf<String?>(null) }
    var lastClue by remember { mutableStateOf<String?>(null) }
    /** The hint timer starts once the intro is over; [hintKey] restarts it (every join, every clue) */
    var introDone by remember { mutableStateOf(false) }
    var hintKey by remember { mutableIntStateOf(0) }
    var drag by remember { mutableStateOf<LinesDrag?>(null) }
    var retreat by remember { mutableStateOf<LinesDrag?>(null) }
    val retreatT = remember { Animatable(0f) }
    val retreatJob = remember { arrayOfNulls<Job>(1) }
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
            FirebaseFirestore.getInstance().collection("games").document(gameId).get().await().data?.let { MatchLinesGame.fromFirestore(gameId, it) }
        } catch (e: Exception) {
            Log.w("MatchLines", "Couldn't load games/$gameId", e)
            null
        }
        if (loaded == null) { failed = true; return@LaunchedEffect }
        if (loaded.premium && !isPremium) { onPaywall(); return@LaunchedEffect }
        val player = JourneyAudio(context, scope, loaded.storagePath, loaded.version) { loaded.url(it) }
        player.prefetch(loaded.allClips)
        audio = player
        // The name cards' picture in before the first round (the spinner shows till then)
        preloadImages(context, listOf(loaded.art(loaded.nameCard)))
        game = loaded
        play = LinesPlay(LinesDeck.deal(loaded), ++deals)
        // The intro, once, on open: shown and said. The hint timer waits for it to end (or be cut short by a clue).
        if (loaded.intro.isNotBlank()) line = LinesLine(++lines, loaded.intro, loaded.introAudio)
        player.play(listOfNotNull(loaded.introAudio), first = 1) { introDone = true }
    }

    fun later(block: suspend () -> Unit) {
        jobs.removeAll { it.isCompleted }
        jobs += scope.launch { block() }
    }

    /**
     * A clue: for [pairId] if given (and not joined yet), otherwise one of the round's pairs not joined yet, a different
     * one from the last clue when more than one is left. Says its clip (cutting off the intro or the last clue), shows
     * its text, and makes its name card glow. Restarts the hint timer.
     */
    fun giveClue(pairId: String? = null) {
        val p = play ?: return
        val g = game ?: return
        if (p.between || p.finishing) return
        val open = p.current.left.filter { it !in p.joined }
        if (open.isEmpty()) return
        val id = pairId?.takeIf { it in open } ?: run {
            val choices = if (open.size > 1) open.filter { it != lastClue } else open
            choices[Random.Default.nextInt(choices.size)]
        }
        val pair = g.pair(id) ?: return
        clueId = id
        lastClue = id
        line = LinesLine(++lines, pair.clue, pair.clueAudio)
        if (pair.clueAudio != null) audio?.play(pair.clueAudio) else audio?.stop()
        hintKey++
    }

    // The hint timer: a clue by itself after hintAfterSeconds with no joins and no clues, from when the round starts and
    // the intro has ended
    LaunchedEffect(hintKey, introDone, play?.dealId, play?.round, play?.between, play?.finishing) {
        val p = play ?: return@LaunchedEffect
        val g = game ?: return@LaunchedEffect
        if (!introDone || p.between || p.finishing) return@LaunchedEffect
        delay(g.hintAfterSeconds * 1000L)
        giveClue()
    }

    fun shrinkBack(from: LinesDrag) {
        retreatJob[0]?.cancel()
        retreat = from
        retreatJob[0] = scope.launch {
            retreatT.snapTo(0f)
            retreatT.animateTo(1f, tween(LinesTiming.SHRINK_MS, easing = FastOutSlowInEasing))
            retreat = null
        }
    }

    /** The round's last pair is joined: the round sound, a pause, then the next round slides in, or the finish */
    fun roundDone(p: LinesPlay, g: MatchLinesGame) {
        sounds.play(LinesSound.ROUND)
        p.between = true
        val last = p.round >= p.deal.lastIndex
        if (last) p.finishing = true
        later {
            delay(LinesTiming.ROUND_PAUSE_MS)
            if (last) {
                celebrating = true
                sounds.play(LinesSound.FINISH)
                store.recordCompleted(g.id, g.title)
                delay(LinesTiming.END_CARD_AFTER_MS)
                endCard = true
                return@later
            }
            p.outgoing = p.round
            p.round++
            p.joined.clear()
            p.wrongs.clear()
            line = null
            clueId = null
            slide.snapTo(0f)
            slide.animateTo(1f, tween(LinesTiming.SLIDE_MS, easing = FastOutSlowInEasing))
            p.outgoing = null
            p.between = false
        }
    }

    /** A line let go at [at]: joined, wrong (shrinks back, counted), or nowhere (shrinks back) */
    fun drop(d: LinesDrag, target: LinesSpot?) {
        val p = play ?: return
        val g = game ?: return
        drag = null
        when {
            target == null || target.left == d.left || target.pairId in p.joined -> shrinkBack(d)
            target.pairId == d.pairId -> {
                p.joined += d.pairId
                sounds.play(LinesSound.SNAP)
                // That pair's clue, if showing, ends
                if (clueId == d.pairId) {
                    clueId = null
                    line = null
                    audio?.stop()
                }
                hintKey++
                if (p.joined.size == p.current.left.size) roundDone(p, g)
            }
            else -> {
                sounds.play(LinesSound.SHRINK)
                shrinkBack(d)
                val key = (if (d.left) "L:" else "R:") + d.pairId
                val tries = (p.wrongs[key] ?: 0) + 1
                if (tries >= WRONG_TRIES_FOR_CLUE) {
                    p.wrongs[key] = 0
                    giveClue(d.pairId)
                } else p.wrongs[key] = tries
            }
        }
    }

    fun playAgain() {
        val g = game ?: return
        jobs.forEach { it.cancel() }
        jobs.clear()
        audio?.stop()
        line = null
        clueId = null
        lastClue = null
        drag = null
        retreat = null
        celebrating = false
        endCard = false
        // No intro this time: the hint timer starts with the new round
        introDone = true
        play = LinesPlay(LinesDeck.deal(g), ++deals)
    }

    PlayScaled {
        Box(Modifier.fillMaxSize().background(playBackground(theme))) {
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                PlayRoundsTopBar(
                    play?.takeIf { game != null }?.let { LinesCopy.round(it.round + 1, it.deal.size) }, theme, alifbaFont,
                    LinesCopy.CLUE, onHint = if (game != null) ({ giveClue() }) else null, onClose = onClose
                )
                // The play area: between the top bar and the dialog's reserved room
                Box(
                    Modifier.weight(1f).fillMaxWidth().padding(horizontal = PlayLayout.SIDE, vertical = LinesLayout.AREA_PAD),
                    contentAlignment = Alignment.Center
                ) {
                    val g = game
                    val p = play
                    when {
                        failed -> Text(PlayCopy.UNAVAILABLE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = theme.ink)
                        g == null || p == null -> CircularProgressIndicator(color = theme.ink)
                        else -> key(p.dealId) {
                            PlayArea(
                                g, p, theme, alifbaFont, clueId, drag, retreat, retreatT.value, slide.value,
                                onStart = { spot ->
                                    if (p.between || p.finishing || spot.pairId in p.joined || drag != null) false
                                    else { drag = LinesDrag(spot.pairId, spot.left, spot.anchor, spot.anchor); true }
                                },
                                onMove = { at -> drag = drag?.copy(to = at) },
                                onEnd = { target -> drag?.let { drop(it, target) } }
                            )
                            if (celebrating) PlayCelebration(Modifier.fillMaxSize())
                        }
                    }
                }
                Box(
                    Modifier.fillMaxWidth().height(PlayLayout.DIALOG_RESERVED).padding(horizontal = PlayLayout.SIDE),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    line?.let { l ->
                        key(l.key) { PlayDialog(l.text, theme, alifbaFont) { l.clip?.let { audio?.play(it) } } }
                    }
                }
                Spacer(Modifier.height(PlayLayout.BOTTOM))
            }
            val g = game
            if (endCard && g != null) PlayEndCard(theme, alifbaFont, g.title, onPlayAgain = ::playAgain, onClose = onClose, gameId = g.id)
        }
    }
}

/**
 * The round: name cards on the left, sign cards on the right, the lines between them, and the line being drawn. A drag
 * starts on any card not joined yet and follows the finger; it is let go over a card or anywhere. While a round slides
 * out ([slide] 0 to 1), it is drawn moving left beside the next one coming in from the right.
 */
@Composable
private fun PlayArea(
    game: MatchLinesGame, play: LinesPlay, theme: CardTheme, alifbaFont: FontFamily, clueId: String?,
    drag: LinesDrag?, retreat: LinesDrag?, retreatT: Float, slide: Float,
    onStart: (LinesSpot) -> Boolean, onMove: (Offset) -> Unit, onEnd: (LinesSpot?) -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val fit = remember(maxWidth, maxHeight, game.pairsPerRound) { fitLines(maxWidth.value, maxHeight.value, game.pairsPerRound) }
        val density = LocalDensity.current
        val areaWidthPx = with(density) { maxWidth.toPx() }
        val context = LocalContext.current
        val nameCard = remember(game) { playImageRequest(context, game.art(game.nameCard)) }
        val spots = remember(fit, play.round, density) { spotsFor(play.current, fit, maxWidth.value, maxHeight.value, density.density) }
        val slop = with(density) { LinesLayout.DROP_SLOP.toPx() }
        val currentSpots by rememberUpdatedState(spots)
        val start by rememberUpdatedState(onStart)
        val move by rememberUpdatedState(onMove)
        val end by rememberUpdatedState(onEnd)

        // The round sliding out to the left, all its lines drawn
        val outgoing = play.outgoing
        if (outgoing != null) {
            val round = play.deal[outgoing]
            RoundView(
                game, round, spotsFor(round, fit, maxWidth.value, maxHeight.value, density.density), fit, round.left.toSet(), null, nameCard, theme, alifbaFont,
                Modifier.graphicsLayer { translationX = -slide * areaWidthPx * SLIDE_DISTANCE }
            )
        }
        RoundView(
            game, play.current, spots, fit, play.joined.toSet(), clueId, nameCard, theme, alifbaFont,
            Modifier
                .graphicsLayer { translationX = if (outgoing != null) (1f - slide) * areaWidthPx * SLIDE_DISTANCE else 0f }
                .pointerInput(play.dealId) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val spot = currentSpots.firstOrNull { it.box.contains(down.position) } ?: return@awaitEachGesture
                        if (!start(spot)) return@awaitEachGesture
                        // One drag at a time: only this finger is followed
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null) { end(null); return@awaitEachGesture }
                            if (!change.pressed) {
                                val at = change.position
                                end(currentSpots.firstOrNull { it.box.inflate(slop).contains(at) })
                                return@awaitEachGesture
                            }
                            change.consume()
                            move(change.position)
                        }
                    }
                }
        )
        // The line being drawn, and one shrinking back to its card
        Canvas(Modifier.fillMaxSize()) {
            drag?.let { drawLine(it.from, it.to, theme.ink) }
            retreat?.let { drawLine(it.from, lerp(it.to, it.from, retreatT), theme.ink) }
        }
    }
}

/** How far a sliding round travels, in play-area widths (a little more than one, so it's fully gone) */
private const val SLIDE_DISTANCE = 1.15f

/** Where each card of [round] stands, in px: the columns centred in their thirds, the cards centred down each column */
private fun spotsFor(round: LinesRound, fit: LinesFit, width: Float, height: Float, density: Float): List<LinesSpot> {
    val n = round.left.size
    val top = (height - (n * fit.cardHeight + (n - 1) * fit.gap)) / 2f
    val nameX = (fit.columnWidth - fit.nameWidth) / 2f
    val signX = width - fit.columnWidth + (fit.columnWidth - fit.signWidth) / 2f
    fun box(x: Float, w: Float, i: Int): Rect {
        val y = top + i * (fit.cardHeight + fit.gap)
        return Rect(x * density, y * density, (x + w) * density, (y + fit.cardHeight) * density)
    }
    return round.left.mapIndexed { i, id -> LinesSpot(id, true, box(nameX, fit.nameWidth, i)) } +
        round.right.mapIndexed { i, id -> LinesSpot(id, false, box(signX, fit.signWidth, i)) }
}

/** A rounded line with a dot at each end */
private fun DrawScope.drawLine(from: Offset, to: Offset, colour: Color) {
    drawLine(colour, from, to, strokeWidth = LinesLayout.LINE_WIDTH.toPx(), cap = StrokeCap.Round)
    drawCircle(colour, LinesLayout.LINE_DOT.toPx(), from)
    drawCircle(colour, LinesLayout.LINE_DOT.toPx(), to)
}

/** One round's cards and its joined lines */
@Composable
private fun RoundView(
    game: MatchLinesGame, round: LinesRound, spots: List<LinesSpot>, fit: LinesFit, joined: Set<String>, clueId: String?,
    nameCard: ImageRequest, theme: CardTheme, alifbaFont: FontFamily, modifier: Modifier
) {
    val density = LocalDensity.current
    Box(modifier.fillMaxSize()) {
        spots.forEach { spot ->
            val pair = game.pair(spot.pairId) ?: return@forEach
            val x = with(density) { spot.box.left.toDp() }
            val y = with(density) { spot.box.top.toDp() }
            val w = with(density) { spot.box.width.toDp() }
            val h = with(density) { spot.box.height.toDp() }
            key(spot.left, spot.pairId) {
                if (spot.left) NameCard(pair, w, h, spot.pairId in joined, clueId == spot.pairId && spot.pairId !in joined, nameCard, theme, alifbaFont, Modifier.offset(x, y))
                else SignCard(pair, w, h, spot.pairId in joined, theme, alifbaFont, Modifier.offset(x, y))
            }
        }
        // The joined lines, between the two cards' inner edges
        Canvas(Modifier.fillMaxSize()) {
            joined.forEach { id ->
                val from = spots.firstOrNull { it.left && it.pairId == id } ?: return@forEach
                val to = spots.firstOrNull { !it.left && it.pairId == id } ?: return@forEach
                val colour = game.pair(id)?.colour?.takeIf { it.luminance() < LinesLayout.DARK_ENOUGH } ?: theme.ink
                drawLine(from.anchor, to.anchor, colour)
            }
        }
    }
}

/**
 * A name card: the name card picture stretched to fill, a border in the pair's colour, the English name (bold, one line,
 * shrinking to fit) and the Arabic under it, smaller, right to left. Text only: no prophet is ever shown. A soft gold
 * glow once joined; a gentle pulsing glow while its clue is the current one.
 */
@Composable
private fun NameCard(
    pair: LinePair, width: Dp, height: Dp, joined: Boolean, clue: Boolean, picture: ImageRequest,
    theme: CardTheme, alifbaFont: FontFamily, modifier: Modifier
) {
    val shape = RoundedCornerShape(LinesLayout.CARD_CORNER)
    val glow by animateFloatAsState(if (joined) 1f else 0f, tween(LinesTiming.GLOW_MS), label = "nameGlow")
    val pulse = if (clue) {
        val p by rememberInfiniteTransition(label = "cluePulse").animateFloat(
            0.35f, 1f, infiniteRepeatable(tween(LinesTiming.CLUE_PULSE_MS / 2, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "cluePulseValue"
        )
        p
    } else 0f
    Box(
        modifier
            .size(width, height)
            .drawBehind { drawPlayGlow(LinesLayout.CARD_CORNER, max(glow, pulse)) }
            .shadow(3.dp, shape)
            .clip(shape)
            .background(theme.photo)
    ) {
        AsyncImage(model = picture, contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
        Column(
            Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = height * 0.08f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val nameSize = with(LocalDensity.current) { (height * 0.34f).coerceAtMost(24.dp).toSp() }
            val arabicSize = with(LocalDensity.current) { (height * 0.24f).coerceAtMost(18.dp).toSp() }
            PlayFitText(pair.text, nameSize, minSize = 9.sp, maxLines = 1, color = theme.ink, fontFamily = alifbaFont, textAlign = TextAlign.Center)
            if (pair.textAr.isNotBlank()) PlayFitText(
                pair.textAr, arabicSize, minSize = 8.sp, maxLines = 1, color = theme.ink, fontFamily = null, textAlign = TextAlign.Center,
                fontWeight = FontWeight.Normal, style = TextStyle(textDirection = TextDirection.Rtl)
            )
        }
        Box(Modifier.fillMaxSize().border(LinesLayout.NAME_BORDER, pair.colour, shape))
    }
}

/**
 * A sign card: white, the sticker drawn in a square on its left, filling the card's height less a small inset, and its
 * label to the right (one or two lines, shrinking to fit, left-aligned)
 */
@Composable
private fun SignCard(pair: LinePair, width: Dp, height: Dp, joined: Boolean, theme: CardTheme, alifbaFont: FontFamily, modifier: Modifier) {
    val shape = RoundedCornerShape(LinesLayout.CARD_CORNER)
    val glow by animateFloatAsState(if (joined) 1f else 0f, tween(LinesTiming.GLOW_MS), label = "signGlow")
    val inset = height * LinesLayout.STICKER_INSET
    Box(
        modifier
            .size(width, height)
            .drawBehind { drawPlayGlow(LinesLayout.CARD_CORNER, glow) }
            .shadow(3.dp, shape)
            .clip(shape)
            .background(Color.White)
    ) {
        Row(Modifier.fillMaxSize().padding(inset), verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(height - inset * 2)) { drawNamedSprite(pair.art, Rect(Offset.Zero, size)) }
            Spacer(Modifier.width(inset))
            Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                val labelSize = with(LocalDensity.current) { (height * 0.26f).coerceAtMost(17.dp).toSp() }
                PlayFitText(pair.label, labelSize, minSize = 8.sp, maxLines = 2, color = theme.ink, fontFamily = alifbaFont, textAlign = TextAlign.Start)
            }
        }
        Box(Modifier.fillMaxSize().border(1.5.dp, theme.ring, shape))
    }
}
