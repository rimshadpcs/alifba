package com.alifba.alifba.presenation.activities.treasure

import android.app.Application
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Replay
import com.alifba.alifba.presenation.activities.ScenePictures
import com.alifba.alifba.presenation.activities.firstPictures
import com.alifba.alifba.presenation.activities.laterPictures
import com.alifba.alifba.presenation.activities.safari.RoundIcon
import com.alifba.alifba.presenation.activities.safari.SafariConfirm
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alifba.alifba.presenation.activities.CloseButton
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.books.Book
import com.alifba.alifba.presenation.activities.books.BookInteraction
import com.alifba.alifba.presenation.activities.books.PageStage
import com.alifba.alifba.presenation.activities.books.SayLine
import com.alifba.alifba.presenation.activities.books.TapHand
import com.alifba.alifba.presenation.activities.books.WordTimes
import com.alifba.alifba.presenation.activities.books.WuduPanel
import com.alifba.alifba.presenation.activities.books.parseWords
import com.alifba.alifba.presenation.activities.journey.JourneyAchievements
import com.alifba.alifba.presenation.activities.journey.JourneyAudio
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.alifba.alifba.presenation.activities.playground.PlaygroundProgress
import com.alifba.alifba.presenation.activities.playground.PlaygroundStore
import com.alifba.alifba.presenation.activities.safari.CardAction
import com.alifba.alifba.presenation.activities.safari.CardBlock
import com.alifba.alifba.presenation.activities.safari.CardTag
import com.alifba.alifba.presenation.activities.safari.CardTheme
import com.alifba.alifba.presenation.activities.safari.FindCard
import com.alifba.alifba.presenation.activities.safari.SafariBadge
import com.alifba.alifba.presenation.activities.safari.SafariCopy
import com.alifba.alifba.presenation.activities.safari.safariGold
import com.alifba.alifba.presenation.activities.safari.trackTouches
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlin.math.hypot
import kotlin.math.sin

// Amazing Quran, the Wonder section's treasure room: a calm, softly lit room, a closed Mushaf on its wooden rehal on a
// small table in the middle, and round it a glowing gem at each spot (the shelves, the window, the lamp...). Tapping
// a gem plays its interaction in a panel, with its prompt in the dialog; once done, its fact card opens (title, lines,
// a ref, words to say), and the gem turns gold. "My facts" shows all fifteen. With no tap for a while, the nearest gem
// not found yet pulses brighter. Once every gem is found: the room glows, the finale's lines, the words to say, the
// outro, then the badge. No mascot (the Activities screens never show it). iOS: TreasureScreen.swift.

private object TreasureCopy {
    fun found(n: Int, of: Int) = "$n / $of facts"
    const val MY_FACTS = "My facts"
    const val ADD = "Add to my facts"
    const val CLOSE = "Close"
    const val SAY_DUA = "Say the dua"
    const val RESTART_BODY = "All the gems will hide their facts again. Your badge is safe."
    const val DONE = "Done"
}

/** The finale, in turn: its lines in the dialog, the words to say in their panel, then the outro */
private enum class Finale { NONE, TEXT, STEPS, OUTRO }

private val warmLight = Color(0xFFFFE9A8)
private val readingHighlight = Color(0xFFFFE08A)
private val roomWall = Color(0xFFF6EAD6)
private val roomFloor = Color(0xFFCD9E6C)
private val roomWallLow = Color(0xFFEEDEC4)
private val roomBoard = Color(0xFFB88858)
private val roomLine = Color(0xFF2B2B33)

/**
 * The room picture's bands carried past its edges to the screen's, so the room runs end to end on
 * any screen: the lower wall, the line along the floor's edge, and the floor with its boards. The
 * numbers are rows of room.webp (1080 high), from content/activities/amazing-quran/placeholders.py.
 */
private fun DrawScope.drawRoomBands(ry: Float, rh: Float) {
    val u = rh / 1080f
    drawRect(roomWallLow, Offset(0f, ry + 560 * u), Size(size.width, 270 * u))
    val floorTop = ry + 830 * u
    drawRect(roomFloor, Offset(0f, floorTop), Size(size.width, size.height - floorTop))
    var y = ry + 860 * u
    while (y < size.height) {
        drawLine(roomBoard, Offset(0f, y), Offset(size.width, y), 3 * u)
        y += 48 * u
    }
    drawLine(roomLine, Offset(0f, floorTop), Offset(size.width, floorTop), 5 * u)
    // The lantern's cord, up to the top of a taller screen
    if (ry > 0f) drawLine(roomLine, Offset(size.width / 2, 0f), Offset(size.width / 2, ry + u), 5 * u)
}

@Composable
fun TreasureScreen(activityId: String, alifbaFont: FontFamily, isTablet: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { PlaygroundStore(context) }
    var room by remember(activityId) { mutableStateOf<TreasureRoom?>(null) }
    var failed by remember(activityId) { mutableStateOf(false) }
    var progress by remember(activityId) { mutableStateOf(PlaygroundProgress()) }
    var intro by remember { mutableStateOf(false) }
    /** The gem whose interaction is being played */
    var playing by remember { mutableStateOf<String?>(null) }
    /** The gem whose card is open, and whether it has only just been found */
    var card by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var myFacts by remember { mutableStateOf(false) }
    /** The gem being hinted: it pulses brighter */
    var hint by remember { mutableStateOf<String?>(null) }
    /** A gem just found: it turns gold with a pop */
    var justFound by remember { mutableStateOf<String?>(null) }
    val pop = remember { Animatable(1f) }
    var finale by remember { mutableStateOf(Finale.NONE) }
    var finaleRun by remember { mutableIntStateOf(0) }
    val glowAll = remember { Animatable(0f) }
    var celebrate by remember { mutableStateOf(false) }
    var askRestart by remember { mutableStateOf(false) }
    var lastTouch by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var lastPointer by remember { mutableStateOf<Offset?>(null) }
    /** The spot of the last gem tapped (shares of the room picture): the hint picks the gem nearest it */
    var lastSpot by remember { mutableStateOf(0.5f to 0.5f) }
    val words = remember { mutableStateMapOf<String, WordTimes>() }
    var lit by remember { mutableStateOf<Pair<String, Int>?>(null) }

    LaunchedEffect(activityId) {
        JourneySounds.load(context)
        val loaded = try {
            FirebaseFirestore.getInstance().collection("activities").document(activityId).get().await().data?.let { TreasureRoom.fromFirestore(activityId, it) }
        } catch (e: Exception) {
            Log.w("Treasure", "Couldn't load activities/$activityId", e)
            null
        }
        if (loaded == null) { failed = true; return@LaunchedEffect }
        // Its pictures first, behind the spinner, so the place comes up whole
        ScenePictures.ready(context, loaded.firstPictures)
        progress = store.load(activityId, loaded.gems.map { it.id }, loaded.badgeId)
        room = loaded
        ScenePictures.fetchAhead(context, loaded.laterPictures)
        // The intro, the first time only
        if (!store.introSeen(activityId) && progress.found.isEmpty() && !progress.finaleDone && loaded.introLines.isNotEmpty()) intro = true
    }

    val audio = remember(room) { room?.let { a -> JourneyAudio(context, scope, a.storagePath, a.version) { a.url(it) } } }
    DisposableEffect(audio) { onDispose { audio?.stop() } }
    // Every clip's word timings, kept beside the clips for offline
    LaunchedEffect(audio) {
        val a = room ?: return@LaunchedEffect
        val player = audio ?: return@LaunchedEffect
        for ((clip, path) in a.timedClips) withContext(Dispatchers.IO) { player.file(path)?.readText()?.let(::parseWords) }?.let { words[clip] = it }
    }
    // Follow the voice: the word being said now
    LaunchedEffect(audio) {
        while (true) {
            lit = audio?.seconds()?.let { (path, secs) -> words[path]?.let { w -> path to w.words.indexOfLast { it.start <= secs + 0.04f }.coerceAtLeast(0) } }
            delay(50)
        }
    }
    fun litWord(path: String?): Int? = lit?.takeIf { path != null && it.first == path }?.second
    fun say(vararg paths: String?) {
        val clips = paths.filterNotNull().filter { it.isNotEmpty() }
        if (clips.isEmpty()) audio?.stop() else audio?.play(clips)
    }
    LaunchedEffect(intro, room) { if (intro) say(room?.introClip?.audio) }

    fun save(p: PlaygroundProgress) {
        progress = p
        val id = room?.id ?: return
        scope.launch { store.save(id, p) }
    }

    fun openCard(id: String, fresh: Boolean) {
        val g = room?.gem(id) ?: return
        card = id to fresh
        say(g.clip("title"), g.clip("fact"), g.clip("sayArabic"), g.clip("sayMeaning"))
    }

    /** A gem tapped: a found one opens its card again; one not found yet plays its interaction */
    fun tapGem(id: String) {
        val g = room?.gem(id) ?: return
        lastTouch = System.currentTimeMillis()
        TREASURE_SPOTS[g.spot]?.let { lastSpot = it }
        if (hint == id) hint = null
        JourneySounds.play(JourneyEffect.Click)
        if (id in progress.found) { openCard(id, fresh = false); return }
        playing = id
        say(g.clip("prompt"))
    }

    /** The interaction done: the gem is kept and turns gold, and its card opens */
    fun found(id: String) {
        playing = null
        hint = null
        JourneySounds.play(JourneyEffect.Twinkle)
        if (id !in progress.found) save(progress.copy(found = progress.found + id))
        justFound = id
        scope.launch { pop.snapTo(0.4f); pop.animateTo(1f, tween(500)) }
        openCard(id, fresh = true)
    }

    /** After a card: once every gem is found, the finale begins */
    fun afterCard() {
        val a = room ?: return
        if (finale != Finale.NONE || progress.finaleDone || !a.gems.all { it.id in progress.found }) return
        scope.launch {
            delay(500)
            finaleRun += 1
            finale = Finale.TEXT
            launch { glowAll.animateTo(0.6f, tween(900)) }
            say(a.finale.clips["text"]?.audio)
        }
    }

    /** Done after the dua: the panel closes, the finale is kept, and the badge is given the first time */
    fun finishFinale() {
        val a = room ?: return
        if (finale != Finale.OUTRO) return
        finale = Finale.NONE
        audio?.stop()
        scope.launch { glowAll.animateTo(0f, tween(1200)) }
        val first = progress.badge != a.badgeId
        save(progress.copy(finaleDone = true, badge = a.badgeId))
        if (first && a.badgeId.isNotEmpty()) {
            celebrate = true
            scope.launch { (context.applicationContext as? Application)?.let { JourneyAchievements(it).award(listOf(a.badgeId), a.title) } }
        }
    }

    // After a quiet spell, the nearest gem not found yet pulses brighter
    LaunchedEffect(room) {
        while (true) {
            delay(1000)
            val a = room ?: continue
            val quiet = System.currentTimeMillis() - lastTouch >= a.hintAfterSeconds * 1000L
            if (!quiet || hint != null || intro || playing != null || card != null || myFacts || finale != Finale.NONE || celebrate || askRestart) continue
            // The nearest to the last gem tapped (the middle of the room, before any)
            hint = a.gems.filter { it.id !in progress.found }.minByOrNull { g ->
                val (x, y) = TREASURE_SPOTS[g.spot] ?: (0.5f to 0.5f)
                hypot(x - lastSpot.first, y - lastSpot.second)
            }?.id
        }
    }

    BackHandler {
        when {
            celebrate -> Unit
            askRestart -> askRestart = false
            card != null -> { card = null; audio?.stop(); afterCard() }
            playing != null -> { playing = null; audio?.stop() }
            myFacts -> myFacts = false
            finale == Finale.OUTRO -> finishFinale()
            finale == Finale.STEPS || finale == Finale.TEXT -> { finale = Finale.NONE; audio?.stop(); scope.launch { glowAll.animateTo(0f) } }
            else -> onClose()
        }
    }

    Box(Modifier.fillMaxSize().background(roomWall).pointerInput(Unit) { trackTouches { lastPointer = it; lastTouch = System.currentTimeMillis() } }) {
        val a = room
        if (a == null) {
            if (failed) Text(SafariCopy.UNAVAILABLE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = activityInk, modifier = Modifier.align(Alignment.Center))
            else CircularProgressIndicator(color = activityInk, modifier = Modifier.align(Alignment.Center))
            CloseButton(isTablet = isTablet, onClose = onClose, modifier = Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp))
            return@Box
        }
        val beat by rememberInfiniteTransition(label = "trBeat").animateFloat(0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "trBeatT")
        val bob by rememberInfiniteTransition(label = "trBob").animateFloat(0f, (2 * Math.PI).toFloat(), infiniteRepeatable(tween(3200)), label = "trBobT")
        val allFound = a.gems.all { it.id in progress.found }

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val W = maxWidth
            val H = maxHeight
            // The room picture fits the screen; past its edges the wall and the floor run on to the screen's
            val scale = minOf(W.value / 16f, H.value / 9f)
            val rw = (16f * scale).dp
            val rh = (9f * scale).dp
            val rx = (W - rw) / 2
            val ry = (H - rh) / 2
            fun at(x: Float, y: Float) = (rx + rw * x) to (ry + rh * y)
            Canvas(Modifier.fillMaxSize()) { drawRoomBands(ry.toPx(), rh.toPx()) }
            AsyncImage(a.art("room"), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.offset(rx, ry).size(rw, rh))
            // The Mushaf on its rehal, in the middle
            val (mx, my) = at(0.5f, 0.86f)
            AsyncImage(a.art("mushaf"), contentDescription = a.title, contentScale = ContentScale.Fit, modifier = Modifier.offset(mx - rh * 0.2f, my - rh * 0.5f).size(rh * 0.4f, rh * 0.5f))
            // The finale: the whole room is lit with a soft, even warm light
            if (glowAll.value > 0f) Box(Modifier.fillMaxSize().alpha(glowAll.value * (0.55f + 0.25f * beat)).background(warmLight.copy(alpha = 0.3f)))
            // The gems, gently floating; gold once found; the hinted one pulses brighter
            a.gems.forEachIndexed { i, g ->
                val (sx, sy) = TREASURE_SPOTS[g.spot] ?: return@forEachIndexed
                val (gx, gy) = at(sx, sy)
                val size = rh * 0.085f
                val got = g.id in progress.found
                val hinted = hint == g.id
                val float = (sin(bob + i * 0.8f) * 4f).dp
                val k = (if (hinted) 1.15f + 0.2f * beat else 1f) * (if (justFound == g.id) pop.value else 1f)
                Box(
                    Modifier.offset(gx - size, gy - size + float).size(size * 2)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClickLabel = g.title) { tapGem(g.id) },
                    contentAlignment = Alignment.Center
                ) {
                    if (hinted) Box(Modifier.size(size * 1.7f).scale(0.9f + 0.25f * beat).alpha(0.55f).background(warmLight, CircleShape))
                    AsyncImage(a.art(if (got) "gem_gold" else "gem"), contentDescription = g.title, contentScale = ContentScale.Fit, modifier = Modifier.size(size).scale(k))
                    if (hinted) TapHand(Modifier.align(Alignment.BottomEnd))
                }
            }
        }

        // ---- the bars ----
        // Top right: start again, how many facts are found, and close
        Row(Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(top = 10.dp, end = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundIcon(isTablet, SafariCopy.RESTART, { Icon(Icons.Rounded.Replay, null, tint = activityInk, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)) }) {
                lastTouch = System.currentTimeMillis()
                askRestart = true
            }
            Spacer(Modifier.width(10.dp))
            Text(
                TreasureCopy.found(progress.found.count { id -> a.gems.any { it.id == id } }, a.gems.size), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                color = Color.White, maxLines = 1, modifier = Modifier.shadow(3.dp, CircleShape).background(safariGold, CircleShape).padding(horizontal = 14.dp, vertical = 7.dp)
            )
            Spacer(Modifier.width(10.dp))
            CloseButton(isTablet = isTablet, onClose = { audio?.stop(); onClose() })
        }
        // Bottom right: my facts
        Row(
            Modifier.align(Alignment.BottomEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(end = 16.dp, bottom = 12.dp)
                .shadow(4.dp, CircleShape).clip(CircleShape).background(Color.White)
                .clickable(onClickLabel = TreasureCopy.MY_FACTS) { JourneySounds.play(JourneyEffect.Click); lastTouch = System.currentTimeMillis(); myFacts = true }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.CollectionsBookmark, null, tint = safariGold, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(6.dp))
            Text(TreasureCopy.MY_FACTS, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = activityInk)
        }
        // Every gem found but the dua not said yet (its panel closed): the way back to it
        if (allFound && !progress.finaleDone && finale == Finale.NONE && card == null && playing == null && !myFacts) {
            Text(
                TreasureCopy.SAY_DUA, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color.White,
                modifier = Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.safeDrawing).padding(bottom = 14.dp).scale(1f + 0.05f * beat)
                    .shadow(6.dp, CircleShape).clip(CircleShape).background(safariGold).border(3.dp, Color.White, CircleShape)
                    .clickable { JourneySounds.play(JourneyEffect.Click); audio?.stop(); finaleRun += 1; finale = Finale.STEPS; scope.launch { glowAll.animateTo(0.6f, tween(600)) } }
                    .padding(horizontal = 22.dp, vertical = 12.dp)
            )
        }

        // ---- a gem's interaction, in a panel under the dialog ----
        playing?.let { id ->
            a.gem(id)?.let { g ->
                Box(Modifier.fillMaxSize().background(Color(0x661F2A44)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {})
                Box(
                    Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp, top = if (isTablet) 150.dp else 120.dp)
                        .widthIn(max = 820.dp).fillMaxSize()
                        .shadow(12.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Color(0xFFFFFBF2)).border(3.dp, safariGold, RoundedCornerShape(26.dp))
                ) {
                    key(id) { GemInteraction(g, a::art, alifbaFont, isTablet) { found(id) } }
                    Box(
                        Modifier.align(Alignment.TopEnd).padding(10.dp).size(36.dp).clip(CircleShape).background(activityInk)
                            .clickable(onClickLabel = SafariCopy.CLOSE) { JourneySounds.play(JourneyEffect.Click); playing = null; audio?.stop() },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Close, contentDescription = SafariCopy.CLOSE, tint = Color.White, modifier = Modifier.size(20.dp)) }
                }
            }
        }

        // ---- the dialog: the intro, a gem's prompt, the finale's lines, the outro ----
        val playingGem = playing?.let { a.gem(it) }
        val dialog: Pair<List<String>, String?>? = when {
            intro -> a.introLines to a.introClip?.audio
            finale == Finale.TEXT -> a.finale.lines to a.finale.clips["text"]?.audio
            playingGem != null -> listOf(playingGem.interaction.prompt) to playingGem.clip("prompt")
            else -> null
        }
        dialog?.let { (lines, clip) ->
            Column(
                Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.safeDrawing).padding(top = if (isTablet) 78.dp else 62.dp, start = 80.dp, end = 80.dp)
                    .widthIn(max = 560.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Color.White)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        when {
                            intro -> { intro = false; audio?.stop(); store.markIntroSeen(a.id); lastTouch = System.currentTimeMillis() }
                            finale == Finale.TEXT -> finale = Finale.STEPS
                            // Tapping the prompt says it again
                            playingGem != null -> say(playingGem.clip("prompt"))
                        }
                    }
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(litLines(lines, litWord(clip)), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 21.sp, color = activityInk)
                if (intro || finale == Finale.TEXT) Text(SafariCopy.TAP, fontFamily = alifbaFont, fontSize = 13.sp, color = activityInk.copy(alpha = 0.6f), textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
            }
        }

        // ---- my facts: all fifteen, grey until found ----
        if (myFacts) MyFacts(a, progress.found, alifbaFont, isTablet, onOpen = { id -> myFacts = false; openCard(id, fresh = false) }) { myFacts = false }

        // ---- the finale's words to say, in a panel; at their end the outro, then the badge ----
        // It stays open through the outro, so the dua can be read to the end; Done (or close) finishes
        if (finale == Finale.STEPS || finale == Finale.OUTRO) {
            val book = remember(a) { Book(a.id, a.version, a.premium, a.storagePath, a.title, "", "", a.badgeId, a.badgeLabel, emptyList(), emptyList()) }
            val stage = remember(finaleRun) { PageStage(0, 0) }
            val words2 = remember(a) { BookInteraction.WuduThenSay("", emptyList(), listOf(SayLine(a.finale.say.arabic, a.finale.say.transliteration, a.finale.say.meaning)), a.finale.outro) }
            val clipOf = { name: String -> a.finale.clips[when (name) { "say_1_arabic" -> "sayArabic"; "say_1_meaning" -> "sayMeaning"; else -> name }]?.audio }
            BoxWithConstraints(Modifier.fillMaxSize().background(Color(0x991F2A44)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}, contentAlignment = Alignment.Center) {
                val textSize = (maxHeight.value * 0.05f).coerceIn(16f, 24f).sp
                Box(
                    Modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp).widthIn(max = 620.dp).heightIn(max = maxHeight - 32.dp)
                        .shadow(12.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Color.White).border(3.dp, safariGold, RoundedCornerShape(26.dp))
                ) {
                    WuduPanel(
                        book, words2, stage, textSize, alifbaFont,
                        litWord = { name -> litWord(clipOf(name)) },
                        say = { names -> say(*names.map { clipOf(it) }.toTypedArray()) },
                        onDoors = { finale = Finale.OUTRO }
                    )
                    if (finale == Finale.OUTRO) Text(
                        TreasureCopy.DONE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color.White,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp).shadow(4.dp, CircleShape).clip(CircleShape).background(safariGold)
                            .clickable { JourneySounds.play(JourneyEffect.Click); finishFinale() }.padding(horizontal = 28.dp, vertical = 9.dp)
                    )
                    Box(
                        Modifier.align(Alignment.TopEnd).padding(10.dp).size(36.dp).clip(CircleShape).background(activityInk)
                            .clickable(onClickLabel = SafariCopy.CLOSE) {
                                JourneySounds.play(JourneyEffect.Click)
                                if (finale == Finale.OUTRO) finishFinale()
                                else { finale = Finale.NONE; audio?.stop(); scope.launch { glowAll.animateTo(0f) } }
                            },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Close, contentDescription = SafariCopy.CLOSE, tint = Color.White, modifier = Modifier.size(20.dp)) }
                }
            }
        }
        // The outro (the panel says it): the room glows brighter, and the panel stays until Done
        LaunchedEffect(finale) { if (finale == Finale.OUTRO) glowAll.animateTo(1f, tween(900)) }

        // ---- a gem's fact card ----
        card?.let { (id, fresh) ->
            a.gem(id)?.let { g ->
                FindCard(
                    theme = CardTheme.TREASURE, title = g.title, tags = listOfNotNull(g.ref?.let { CardTag(it, Icons.AutoMirrored.Rounded.MenuBook) }),
                    blocks = listOfNotNull(
                        CardBlock.Read(g.fact, g.clip("fact").orEmpty()),
                        g.say?.let { s -> CardBlock.Say(s.arabic, s.transliteration, s.meaning, listOfNotNull(g.clip("sayArabic"), g.clip("sayMeaning"))) }
                    ),
                    alifbaFont = alifbaFont, from = lastPointer, progress = { audio?.progress() }, play = { clips -> say(*clips.toTypedArray()) },
                    action = if (fresh) CardAction(TreasureCopy.ADD, Icons.Rounded.CollectionsBookmark) { card = null; audio?.stop(); afterCard() }
                        else CardAction(TreasureCopy.CLOSE, Icons.Rounded.Close) { card = null; audio?.stop(); afterCard() },
                    onClose = { card = null; audio?.stop(); afterCard() }
                ) { m -> AsyncImage(a.art("gem_gold"), contentDescription = null, contentScale = ContentScale.Fit, modifier = m) }
            }
        }

        // Start again: every gem hides its fact again and the intro plays again; the badge stays
        if (askRestart) SafariConfirm(alifbaFont, onKeep = { askRestart = false }, body = TreasureCopy.RESTART_BODY, icon = Icons.Rounded.Replay, theme = CardTheme.TREASURE) {
            askRestart = false
            audio?.stop()
            card = null; playing = null; myFacts = false; hint = null; justFound = null; finale = Finale.NONE
            save(progress.copy(found = emptySet(), finaleDone = false))
            scope.launch { glowAll.snapTo(0f) }
            lastSpot = 0.5f to 0.5f
            lastTouch = System.currentTimeMillis()
            if (a.introLines.isNotEmpty()) intro = true
        }

        if (celebrate) SafariBadge(a.badgeId, a.badgeLabel, alifbaFont) { celebrate = false }
    }
}

/** All fifteen facts as cards in a grid: a gold gem and the title once found, a grey outline until then. Tapping a found one opens it. */
@Composable
private fun MyFacts(a: TreasureRoom, found: Set<String>, alifbaFont: FontFamily, isTablet: Boolean, onOpen: (String) -> Unit, onClose: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0x991F2A44)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClose() }, contentAlignment = Alignment.Center) {
        val columns = 5
        val rows = (a.gems.size + columns - 1) / columns
        val panelW = minOf(maxWidth - 32.dp, 820.dp)
        val panelH = minOf(maxHeight - 32.dp, 560.dp)
        val gap = 8.dp
        val cellW = (panelW - 32.dp - gap * (columns - 1)) / columns
        val cellH = (panelH - 70.dp - gap * (rows - 1)) / rows
        Column(
            Modifier.size(panelW, panelH).shadow(12.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Color(0xFFFFFBF2))
                .border(3.dp, safariGold, RoundedCornerShape(26.dp)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(TreasureCopy.MY_FACTS, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = activityInk, modifier = Modifier.weight(1f))
                Box(
                    Modifier.size(32.dp).clip(CircleShape).background(activityInk).clickable(onClickLabel = SafariCopy.CLOSE) { JourneySounds.play(JourneyEffect.Click); onClose() },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.Close, contentDescription = SafariCopy.CLOSE, tint = Color.White, modifier = Modifier.size(18.dp)) }
            }
            Spacer(Modifier.size(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                a.gems.chunked(columns).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        row.forEach { g ->
                            val got = g.id in found
                            Column(
                                Modifier.size(cellW, cellH).clip(RoundedCornerShape(14.dp))
                                    .background(if (got) Color.White else Color(0xFFF0EEE8))
                                    .border(if (got) 2.dp else 1.5.dp, if (got) safariGold else Color(0xFFC9C5BC), RoundedCornerShape(14.dp))
                                    .clickable(enabled = got, onClickLabel = g.title) { JourneySounds.play(JourneyEffect.Click); onOpen(g.id) }
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                            ) {
                                AsyncImage(a.art(if (got) "gem_gold" else "gem"), contentDescription = null, contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(minOf(cellH * 0.45f, cellW * 0.5f)).alpha(if (got) 1f else 0.35f))
                                Text(
                                    if (got) g.title else "?", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = if (isTablet) 13.sp else 11.sp, lineHeight = if (isTablet) 15.sp else 13.sp,
                                    color = if (got) activityInk else activityInk.copy(alpha = 0.4f), textAlign = TextAlign.Center, maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun litLines(lines: List<String>, word: Int?): AnnotatedString = buildAnnotatedString {
    var index = 0
    lines.forEachIndexed { li, line ->
        if (li > 0) append(" ")
        line.split(Regex("\\s+")).filter { it.isNotEmpty() }.forEachIndexed { wi, w ->
            if (wi > 0) append(" ")
            if (index == word) withStyle(SpanStyle(background = readingHighlight)) { append(w) } else append(w)
            index++
        }
    }
}
