package com.alifba.alifba.presenation.activities.memory

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.alifba.alifba.presenation.activities.CloseButton
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.journey.journeyGold
import com.alifba.alifba.presenation.activities.play.PlayCelebration
import com.alifba.alifba.presenation.activities.play.PlayCopy
import com.alifba.alifba.presenation.activities.play.PlayDialog
import com.alifba.alifba.presenation.activities.play.PlayEndCard
import com.alifba.alifba.presenation.activities.play.PlayFitText
import com.alifba.alifba.presenation.activities.play.PlayLayout
import com.alifba.alifba.presenation.activities.play.PlayRoundButton
import com.alifba.alifba.presenation.activities.play.PlayScaled
import com.alifba.alifba.presenation.activities.play.playBackground
import com.alifba.alifba.presenation.activities.play.playGlow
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

// The memory game screen: any games/{id} of type "memory" plays here (see MemoryModels.kt). Landscape, full screen,
// opened from a hub card of type "memory". The story player's look (docs/activities-style-guide.md, section 15:
// "Journeys and Play"): a warm background, the white ringed text box at the bottom, the end card with the gold star.
// No mascot (house rule for every Activities screen). No voice: the only sounds are the four bundled effects
// (MemorySounds), under the top bar's sound toggle. iOS: MemoryScreen.swift, with the same numbers.

/** Layout numbers, in dp. iOS uses the same names and values (MemoryLayout), in points. */
internal object MemoryLayout {
    val SIDE = 16.dp
    val TOP = 8.dp
    val BOTTOM = 6.dp
    /** The top bar's height: the close button's */
    val BAR = 44.dp
    /** Gap round the grid's space, inside the top bar and the dialog */
    val GRID_PAD = 8.dp
    /** Room kept at the bottom for the dialog (two lines), whether it shows or not, so the grid never moves under it */
    val DIALOG_RESERVED = PlayLayout.DIALOG_RESERVED
    /** Cards: portrait 2:3 when the width limits them (a little taller than 3:4, so the picture and its name have room),
     * widening at most to square when the height does */
    const val CARD_ASPECT = 2f / 3f
    /** Gap between cards: a share of the card's width, never under MIN_GAP dp */
    const val GAP_SHARE = 0.04f
    const val MIN_GAP = 6f
    /** Corner radius as a share of the card's width */
    const val CORNER_SHARE = 0.12f
    /** Face up: the picture's share of the card's height; the name has the rest */
    const val ART_SHARE = 0.75f
}

/** Timings, in ms. The same on iOS (MemoryTiming). */
internal object MemoryTiming {
    /** A card's whole flip, either way; the face swaps half-way, at 90 degrees */
    const val FLIP_MS = 300
    /** Two cards that don't match stay up this long once turned, then flip back */
    const val MISMATCH_HOLD_MS = 1000L
    /** A match's bounce: up to BOUNCE_SCALE in this long, then a spring back to exactly 1 */
    const val BOUNCE_UP_MS = 120
    const val BOUNCE_SCALE = 1.12f
    const val BOUNCE_DAMPING = 0.45f
    const val BOUNCE_STIFFNESS = 380f
    /** The gold ring's fade in */
    const val GLOW_MS = 250
    /** From the last match (its bounce starting) to the celebration */
    const val FINISH_AFTER_MS = 800L
    /** From the done line showing to the end card */
    const val END_CARD_AFTER_MS = 1400L
    /** The end card's stars: the first pops this long after the card, then one every STAR_GAP_MS */
    const val STAR_FIRST_MS = 450L
    const val STAR_GAP_MS = 300L
}

/** The words on the game's own pills and buttons. The same on iOS. */
internal object MemoryCopy {
    const val MOVES = "Moves"
    fun movesDone(moves: Int) = "Moves: $moves"
}

/** The ring that stays round a matched card */
internal val memoryGlow = playGlow

/** One card size, worked out once from the space for the whole grid: every card is exactly this */
internal data class GridFit(val cardWidth: Float, val cardHeight: Float, val gap: Float)

/**
 * One card size for the whole grid, from the space [width] x [height] (dp). With the gap g = max(MIN_GAP, GAP_SHARE x
 * card width): hByRows = (H - g(rows-1)) / rows, wByCols = (W - g(cols-1)) / cols, card height h = min(hByRows,
 * wByCols / CARD_ASPECT (2:3)), card width w = min(wByCols, h). So cards are 2:3 portrait when the width limits them and widen at
 * most to square when the height does. The gap depends on the width, so it is solved by refining a few times from
 * MIN_GAP; the size returned is the one worked out with the gap returned, so the grid always fits. iOS: fitGrid.
 */
internal fun fitGrid(width: Float, height: Float, columns: Int, rows: Int): GridFit {
    var g = MemoryLayout.MIN_GAP
    var w = 1f
    var h = 1f
    repeat(GAP_PASSES) {
        val hByRows = (height - g * (rows - 1)) / rows
        val wByCols = (width - g * (columns - 1)) / columns
        h = max(1f, min(hByRows, wByCols / MemoryLayout.CARD_ASPECT))
        w = max(1f, min(wByCols, h))
        val next = max(MemoryLayout.MIN_GAP, w * MemoryLayout.GAP_SHARE)
        // The last pass keeps the gap its sizes were worked out with
        if (it < GAP_PASSES - 1) g = next
    }
    return GridFit(w, h, g)
}

/** Passes to settle the gap (it converges within two or three) */
private const val GAP_PASSES = 4

/** One deal: the deck in its grid places and what has happened to each card. Fresh on every open and "Play again". */
@Stable
internal class MemoryRound(val deck: List<String>, val deal: Int) {
    val up = mutableStateListOf<Boolean>().apply { repeat(deck.size) { add(false) } }
    val matched = mutableStateListOf<Boolean>().apply { repeat(deck.size) { add(false) } }
    /** Goes up each time a card is matched, which starts its bounce */
    val bounces = mutableStateListOf<Int>().apply { repeat(deck.size) { add(0) } }
    var moves by mutableIntStateOf(0)
    var found by mutableIntStateOf(0)
    /** The first card of the move under way, if one is up */
    var first: Int? = null
    /** Two cards that don't match are showing: taps wait */
    var busy = false
    /** The last pair is found: taps are over */
    var finishing by mutableStateOf(false)
}

/** What the dialog says; [key] is new for every line, so each one grows in afresh */
internal data class MemoryLine(val key: Int, val text: String)

@Composable
fun MemoryScreen(
    gameId: String,
    alifbaFont: FontFamily,
    isPremium: Boolean,
    /** The game is premium and the child isn't: the caller closes this and shows the paywall */
    onPaywall: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { MemoryStore(context) }
    val theme = CardTheme.JOURNEY
    var game by remember(gameId) { mutableStateOf<MemoryGame?>(null) }
    var failed by remember(gameId) { mutableStateOf(false) }
    var round by remember(gameId) { mutableStateOf<MemoryRound?>(null) }
    var deals by remember { mutableIntStateOf(0) }
    var line by remember { mutableStateOf<MemoryLine?>(null) }
    var lines by remember { mutableIntStateOf(0) }
    var celebrating by remember { mutableStateOf(false) }
    var endCard by remember { mutableStateOf(false) }
    // The delays under way (flip backs, the finish), cancelled by "Play again"
    val jobs = remember { mutableListOf<Job>() }
    // The game's sound effects: the device's value at once, then the signed-in user's saved one if it differs
    var soundOn by remember { mutableStateOf(store.soundOn()) }
    val sounds = remember { MemorySounds(context) }
    sounds.enabled = soundOn
    LaunchedEffect(Unit) { store.serverSoundOn()?.let { if (it != soundOn) soundOn = it } }

    BackHandler { onClose() }
    DisposableEffect(Unit) {
        onDispose { sounds.release() }
    }

    fun toggleSound() {
        soundOn = !soundOn
        sounds.enabled = soundOn
        store.setSoundOn(soundOn)
    }

    LaunchedEffect(gameId) {
        val loaded = try {
            FirebaseFirestore.getInstance().collection("games").document(gameId).get().await().data?.let { MemoryGame.fromFirestore(gameId, it) }
        } catch (e: Exception) {
            Log.w("Memory", "Couldn't load games/$gameId", e)
            null
        }
        if (loaded == null) { failed = true; return@LaunchedEffect }
        if (loaded.premium && !isPremium) { onPaywall(); return@LaunchedEffect }
        // Every picture in before the first deal (the spinner shows till then), so no card is ever blank when it turns
        preloadImages(context, (listOf(loaded.cardBack) + loaded.pairs.map { it.art }).map(loaded::art))
        game = loaded
        round = MemoryRound(MemoryDeck.deal(loaded), ++deals)
        // The intro, the first time this game opens on this device. It stays until the first match replaces it.
        if (!store.introSeen(gameId) && loaded.intro.isNotBlank()) {
            store.markIntroSeen(gameId)
            line = MemoryLine(++lines, loaded.intro)
        }
    }

    fun later(block: suspend () -> Unit) {
        jobs.removeAll { it.isCompleted }
        jobs += scope.launch { block() }
    }

    fun onCard(i: Int) {
        val r = round ?: return
        val g = game ?: return
        if (r.busy || r.finishing || r.up[i]) return
        r.up[i] = true
        sounds.play(MemoryEffect.Flip)
        val first = r.first
        if (first == null) { r.first = i; return }
        // The second card of the move
        r.first = null
        r.moves++
        if (r.deck[first] == r.deck[i]) {
            r.found++
            val last = r.found == g.pairs.size
            if (last) r.finishing = true
            val pair = g.pair(r.deck[i]) ?: return
            later {
                delay(MemoryTiming.FLIP_MS.toLong())
                r.matched[first] = true
                r.matched[i] = true
                r.bounces[first]++
                r.bounces[i]++
                sounds.play(MemoryEffect.Chime)
                // The fact stays on the dialog until the next match (or the done line) replaces it. A game without facts
                // (Hajj journey, Ramadan nights) shows no dialog at all: a blank line hides it rather than showing it empty.
                line = pair.fact.takeIf { it.isNotBlank() }?.let { MemoryLine(++lines, it) }
                if (!last) return@later
                delay(MemoryTiming.FINISH_AFTER_MS)
                celebrating = true
                sounds.play(MemoryEffect.Fanfare)
                store.recordFinish(g.id, g.title, g.starsFor(r.moves), r.moves)
                line = g.doneText.takeIf { it.isNotBlank() }?.let { MemoryLine(++lines, it) }
                delay(MemoryTiming.END_CARD_AFTER_MS)
                endCard = true
            }
        } else {
            r.busy = true
            later {
                delay(MemoryTiming.FLIP_MS + MemoryTiming.MISMATCH_HOLD_MS)
                sounds.play(MemoryEffect.Whoosh)
                r.up[first] = false
                r.up[i] = false
                r.busy = false
            }
        }
    }

    fun playAgain() {
        val g = game ?: return
        jobs.forEach { it.cancel() }
        jobs.clear()
        line = null
        celebrating = false
        endCard = false
        round = MemoryRound(MemoryDeck.deal(g), ++deals)
    }

    // On a tablet everything is drawn bigger by one factor, as in the story player (journeyScale)
    PlayScaled {
        Box(Modifier.fillMaxSize().background(playBackground(theme))) {
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                TopBar(game, round, theme, alifbaFont, soundOn, ::toggleSound, onClose)
                // The grid's space: between the top bar and the dialog's reserved room
                Box(
                    Modifier.weight(1f).fillMaxWidth().padding(horizontal = MemoryLayout.SIDE, vertical = MemoryLayout.GRID_PAD),
                    contentAlignment = Alignment.Center
                ) {
                    val g = game
                    val r = round
                    when {
                        failed -> Text(PlayCopy.UNAVAILABLE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = theme.ink)
                        g == null || r == null -> CircularProgressIndicator(color = theme.ink)
                        else -> key(r.deal) {
                            MemoryGrid(g, r, theme, alifbaFont, ::onCard)
                            if (celebrating) PlayCelebration(Modifier.fillMaxSize())
                        }
                    }
                }
                Box(
                    Modifier.fillMaxWidth().height(MemoryLayout.DIALOG_RESERVED).padding(horizontal = MemoryLayout.SIDE),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    line?.let { l ->
                        key(l.key) {
                            PlayDialog(l.text, theme, alifbaFont)
                        }
                    }
                }
                Spacer(Modifier.height(MemoryLayout.BOTTOM))
            }

            val g = game
            val r = round
            if (endCard && g != null && r != null) {
                PlayEndCard(theme, alifbaFont, g.title, onPlayAgain = ::playAgain, onClose = onClose, gameId = g.id) {
                    MemoryEndBody(theme, alifbaFont, g.doneText, g.starsFor(r.moves), r.moves)
                }
            }
        }
    }
}

/** The title on the left; the moves and pairs pills; the sound toggle; the close button at the top right. No back button. */
@Composable
private fun TopBar(
    game: MemoryGame?, round: MemoryRound?, theme: CardTheme, alifbaFont: FontFamily,
    soundOn: Boolean, onToggleSound: () -> Unit, onClose: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(start = MemoryLayout.SIDE, end = MemoryLayout.SIDE, top = MemoryLayout.TOP).height(MemoryLayout.BAR),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            game?.title.orEmpty(), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = theme.ink,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
        )
        if (game != null && round != null) {
            Spacer(Modifier.width(12.dp))
            Pill("${MemoryCopy.MOVES} ${round.moves}", theme, alifbaFont)
            Spacer(Modifier.width(8.dp))
            Pill("${round.found} / ${game.pairs.size}", theme, alifbaFont)
            Spacer(Modifier.width(12.dp))
        }
        // Sound on/off, just left of the close button: the effects in every memory game, saved per user
        PlayRoundButton(
            if (soundOn) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
            if (soundOn) "Turn sound off" else "Turn sound on", theme, onToggleSound
        )
        Spacer(Modifier.width(10.dp))
        CloseButton(isTablet = false, onClose = onClose, clickSound = false)
    }
}

@Composable
private fun Pill(text: String, theme: CardTheme, alifbaFont: FontFamily) {
    Text(
        text, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = theme.ink, maxLines = 1,
        modifier = Modifier
            .shadow(2.dp, CircleShape)
            .background(Color.White, CircleShape)
            .border(2.dp, theme.ring, CircleShape)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    )
}

/** The cards, every one the same size, centred in the space they are given */
@Composable
private fun MemoryGrid(game: MemoryGame, round: MemoryRound, theme: CardTheme, alifbaFont: FontFamily, onCard: (Int) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // Worked out once from the space; nothing but the match bounce ever changes a card's size
        val fit = remember(maxWidth, maxHeight, game.columns, game.rows) { fitGrid(maxWidth.value, maxHeight.value, game.columns, game.rows) }
        val cardWidth = fit.cardWidth.dp
        val cardHeight = fit.cardHeight.dp
        val gap = fit.gap.dp
        val context = LocalContext.current
        // The same requests the preload ran, so every picture comes straight from the memory cache
        val requests = remember(game) {
            (listOf(game.cardBack) + game.pairs.map { it.art }).distinct().associateWith { playImageRequest(context, game.art(it)) }
        }
        val back = requests.getValue(game.cardBack)
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            for (row in 0 until game.rows) {
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    for (col in 0 until game.columns) {
                        val i = row * game.columns + col
                        val pair = game.pair(round.deck[i])
                        MemoryCard(
                            width = cardWidth, height = cardHeight,
                            faceUp = round.up[i], matched = round.matched[i], bounce = round.bounces[i],
                            back = back, art = pair?.let { requests[it.art] }, name = pair?.name.orEmpty(),
                            theme = theme, alifbaFont = alifbaFont, onTap = { onCard(i) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * One card, exactly [width] x [height] face down and face up. It turns about its upright axis over
 * [MemoryTiming.FLIP_MS], the face swapping at 90 degrees, with some camera distance so it looks 3D. Face down: the
 * card back filling it (cropped), with a thin white border. Face up: white, the pair's square picture fitted in the top
 * [MemoryLayout.ART_SHARE], its name under it on one line, shrinking to fit. Matched: a bounce and a gold ring that stays.
 */
@Composable
private fun MemoryCard(
    width: Dp, height: Dp, faceUp: Boolean, matched: Boolean, bounce: Int,
    back: ImageRequest, art: ImageRequest?, name: String, theme: CardTheme, alifbaFont: FontFamily, onTap: () -> Unit
) {
    val turn by animateFloatAsState(
        targetValue = if (faceUp) 180f else 0f,
        animationSpec = tween(MemoryTiming.FLIP_MS, easing = FastOutSlowInEasing),
        label = "memoryFlip"
    )
    val pop = remember { Animatable(1f) }
    LaunchedEffect(bounce) {
        if (bounce == 0) return@LaunchedEffect
        pop.animateTo(MemoryTiming.BOUNCE_SCALE, tween(MemoryTiming.BOUNCE_UP_MS, easing = FastOutSlowInEasing))
        pop.animateTo(1f, spring(dampingRatio = MemoryTiming.BOUNCE_DAMPING, stiffness = MemoryTiming.BOUNCE_STIFFNESS))
        // Exactly the card's own size again
        pop.snapTo(1f)
    }
    val glow by animateFloatAsState(if (matched) 1f else 0f, tween(MemoryTiming.GLOW_MS), label = "memoryGlow")
    val corner = width * MemoryLayout.CORNER_SHARE
    val shape = RoundedCornerShape(corner)
    Box(
        Modifier
            .size(width, height)
            .graphicsLayer {
                // 0..90: the back turning away; 90..180: the face turning in (drawn from -90 to 0, so it's not mirrored)
                rotationY = if (turn <= 90f) turn else turn - 180f
                cameraDistance = 12f * density
                scaleX = pop.value
                scaleY = pop.value
            }
            .drawBehind {
                // The gold glow round a matched card, outside its edge
                if (glow > 0f) {
                    val r = corner.toPx()
                    for ((spread, alpha) in listOf(7.dp to 0.18f, 4.dp to 0.32f)) {
                        val e = spread.toPx()
                        drawRoundRect(
                            memoryGlow.copy(alpha = alpha * glow), Offset(-e, -e), Size(size.width + e * 2, size.height + e * 2),
                            CornerRadius(r + e)
                        )
                    }
                }
            }
            .shadow(3.dp, shape)
            .clip(shape)
            .background(Color.White)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onTap)
    ) {
        // Both faces are composed and laid out from the deal on, so the face's picture is loaded, decoded and its name
        // fitted before it ever turns: the flip only swaps which one is seen (at 90 degrees), read while drawing.
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = if (turn > 90f) 1f else 0f }) {
            Column(Modifier.fillMaxSize().padding(width * 0.06f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().weight(MemoryLayout.ART_SHARE), contentAlignment = Alignment.Center) {
                    AsyncImage(model = art, contentDescription = name, contentScale = ContentScale.Fit, modifier = Modifier.aspectRatio(1f))
                }
                Box(Modifier.fillMaxWidth().weight(1f - MemoryLayout.ART_SHARE), contentAlignment = Alignment.Center) {
                    val nameSize = with(LocalDensity.current) { (height * (1f - MemoryLayout.ART_SHARE) * 0.5f).coerceAtMost(18.dp).toSp() }
                    PlayFitText(name, nameSize, minSize = 7.sp, maxLines = 1, color = activityInk, fontFamily = alifbaFont, textAlign = TextAlign.Center)
                }
            }
            Box(Modifier.fillMaxSize().border(1.5.dp, theme.ring, shape))
        }
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = if (turn > 90f) 0f else 1f }.background(theme.photo)) {
            AsyncImage(model = back, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().border(2.dp, Color.White, shape))
        }
        if (glow > 0f) Box(Modifier.fillMaxSize().border(3.dp, memoryGlow.copy(alpha = glow), shape))
    }
}

/** The memory game's part of the end card: the done line, 1 to 3 big stars popping in one by one (silently: the
 *  fanfare has just played; the ones not earned are faint outlines), and "Moves: N" */
@Composable
private fun MemoryEndBody(theme: CardTheme, alifbaFont: FontFamily, doneText: String, stars: Int, moves: Int) {
    val pops = remember { List(3) { Animatable(0f) } }
    LaunchedEffect(Unit) {
        delay(MemoryTiming.STAR_FIRST_MS)
        for (i in 0 until stars.coerceIn(1, 3)) {
            launch { pops[i].animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 300f)) }
            delay(MemoryTiming.STAR_GAP_MS)
        }
    }
    if (doneText.isNotBlank()) {
        Text(doneText, fontFamily = alifbaFont, fontSize = 17.sp, lineHeight = 22.sp, color = activityInk, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        for (i in 0 until 3) {
            Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.StarBorder, contentDescription = null, tint = theme.ring, modifier = Modifier.size(52.dp))
                if (i < stars) Icon(
                    Icons.Rounded.Star, contentDescription = null, tint = journeyGold,
                    modifier = Modifier.size(56.dp).graphicsLayer {
                        val s = pops[i].value
                        scaleX = s
                        scaleY = s
                        rotationZ = -25f * (1f - s)
                        alpha = s.coerceIn(0f, 1f)
                    }
                )
            }
        }
    }
    Spacer(Modifier.height(4.dp))
    Text(MemoryCopy.movesDone(moves), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = theme.ink)
    Spacer(Modifier.height(12.dp))
}
