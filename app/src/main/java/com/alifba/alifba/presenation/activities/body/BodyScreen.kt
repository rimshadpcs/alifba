package com.alifba.alifba.presenation.activities.body

import android.app.Application
import android.media.MediaPlayer
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alifba.alifba.presenation.activities.ScenePictures
import com.alifba.alifba.presenation.activities.firstPictures
import com.alifba.alifba.presenation.activities.laterPictures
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
import com.alifba.alifba.presenation.activities.journey.journeyDisabled
import com.alifba.alifba.presenation.activities.safari.BACK_EDGE
import com.alifba.alifba.presenation.activities.safari.CardAction
import com.alifba.alifba.presenation.activities.safari.CardBlock
import com.alifba.alifba.presenation.activities.safari.CardTag
import com.alifba.alifba.presenation.activities.safari.CardTheme
import com.alifba.alifba.presenation.activities.safari.FindCard
import com.alifba.alifba.presenation.activities.safari.RoundIcon
import com.alifba.alifba.presenation.activities.safari.SafariBadge
import com.alifba.alifba.presenation.activities.safari.SafariConfirm
import com.alifba.alifba.presenation.activities.safari.SafariCopy
import com.alifba.alifba.presenation.activities.safari.safariBlue
import com.alifba.alifba.presenation.activities.safari.safariGold
import com.alifba.alifba.presenation.activities.safari.trackTouches
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// My amazing body, in the Wonder section: a bright room (fitted 16:9, as the treasure room is) with the child's chosen
// explorer standing in its middle, swaying gently and blinking, and a pulsing marker on each of nine parts. Tapping one
// veils the room and plays its interaction (BodyInteractions.kt), with its prompt in the dialog; once done the veil
// lifts, the marker turns into a small gold star and its card opens. With no tap for a while, the first part not found
// yet pulses brighter. Once every part is found: the explorer hops and sparkles, the finale's lines, its ayah, the dua
// to say, the outro, the badge. First open: the intro, its ayah, then the explorer is chosen (BodyChooser.kt). No mascot
// (the Activities screens never show it); the only face is the explorer's. iOS: BodyScreen.swift.

/** The room's colours carried past the picture's edges: the wall above 0.80 rh, the floor below */
private val roomWall = Color(0xFFFCE9EC)
private val roomFloor = Color(0xFFF6D3DA)
private val veilColour = Color(0xFF2A1F3D)
private val nightNavy = Color(0xFF0E1A3A)
private val hintLight = Color(0xFFFFE7A3)
private val readingHighlight = Color(0xFFFFE08A)

/** The sounds the where-sound part plays, kept on the device ahead of time */
private val BODY_SOUNDS = listOf("bird", "bell", "drum")

/** A newly found part's gold star flying into My wonders, as in Voyage */
private const val FLY_TO_ALBUM_MS = 850

/** The finale, in turn: its lines in the dialog, its ayah's card, the dua to say in its panel, then the outro */
private enum class Finale { NONE, TEXT, AYAH, STEPS, OUTRO }

@Composable
fun BodyScreen(activityId: String, alifbaFont: FontFamily, isTablet: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { BodyStore(context) }
    var body by remember(activityId) { mutableStateOf<Body?>(null) }
    var failed by remember(activityId) { mutableStateOf(false) }
    var progress by remember(activityId) { mutableStateOf(BodyProgress()) }
    /** The first open: 1 while the intro's lines show, 2 while its ayah's card does */
    var intro by remember { mutableIntStateOf(0) }
    var chooser by remember { mutableStateOf(false) }
    /** The chooser's second step (the skin tones) is showing; and whether it was opened from the room with the person button */
    var chooserSkin by remember { mutableStateOf(false) }
    var chooserFromRoom by remember { mutableStateOf(false) }
    /** The intro is playing straight after the explorer was chosen, in this run: back from its text returns to the skin step */
    var introFromChooser by remember { mutableStateOf(false) }
    /** The part whose interaction is being played over the room, and whether its veil is lifting */
    var playing by remember { mutableStateOf<String?>(null) }
    var leaving by remember { mutableStateOf(false) }
    /** How far along the part being played is, 0 to 1; it only goes up during one play */
    var gameProgress by remember { mutableFloatStateOf(0f) }
    val veil = remember { Animatable(0f) }
    val focusJob = remember { arrayOfNulls<Job>(1) }
    /** Completes once the part being played has said its prompt */
    var promptOver by remember { mutableStateOf(CompletableDeferred<Unit>()) }
    /** The part whose card is open, and whether it has only just been found */
    var card by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var myWonders by remember { mutableStateOf(false) }
    /** The marker being hinted: it pulses brighter */
    var hint by remember { mutableStateOf<String?>(null) }
    /** A part just found: its gold star pops */
    var justFound by remember { mutableStateOf<String?>(null) }
    val pop = remember { Animatable(1f) }
    /** A fresh card's gold star on its way into My wonders: drawn while [flying]; [toAlbum] lasts from the card closing until the button has popped */
    var flying by remember { mutableStateOf(false) }
    var toAlbum by remember { mutableStateOf(false) }
    val flight = remember { Animatable(0f) }
    val albumPop = remember { Animatable(1f) }
    val flyJob = remember { arrayOfNulls<Job>(1) }
    /** The screen's top left and the My wonders button's centre, in the root's pixels: where the star lands */
    var screenAt by remember { mutableStateOf(Offset.Zero) }
    var albumAt by remember { mutableStateOf<Offset?>(null) }
    var finale by remember { mutableStateOf(Finale.NONE) }
    var finaleRun by remember { mutableIntStateOf(0) }
    /** The explorer's finale wave over 1.6 s, 0 to 1: two hops in the first 0.8 s, and sparkles throughout */
    val wave = remember { Animatable(0f) }
    var celebrate by remember { mutableStateOf(false) }
    var askRestart by remember { mutableStateOf(false) }
    // The intro plays once the explorer is chosen (the first time, and after starting again)
    var introAfterChoosing by remember { mutableStateOf(false) }
    var lastTouch by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var lastPointer by remember { mutableStateOf<Offset?>(null) }
    val words = remember { mutableStateMapOf<String, WordTimes>() }
    var lit by remember { mutableStateOf<Pair<String, Int>?>(null) }
    val night = remember { BodyNight() }
    val sfxPlayer = remember { arrayOfNulls<MediaPlayer>(1) }
    /** Seconds since the screen opened, for everything that sways, blinks and pulses; read only while drawing */
    val time = remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { time.floatValue = (it - start) / 1_000_000_000f }
    }

    LaunchedEffect(activityId) {
        JourneySounds.load(context)
        val loaded = try {
            FirebaseFirestore.getInstance().collection("activities").document(activityId).get().await().data?.let { Body.fromFirestore(activityId, it) }
        } catch (e: Exception) {
            Log.w("Body", "Couldn't load activities/$activityId", e)
            null
        }
        if (loaded == null) { failed = true; return@LaunchedEffect }
        // Its pictures first, behind the spinner, so the place comes up whole
        ScenePictures.ready(context, loaded.firstPictures)
        progress = store.load(activityId)
        body = loaded
        ScenePictures.fetchAhead(context, loaded.laterPictures)
        // The explorer first, while there's none; then the intro, the first time only, just before the first touch
        val wantsIntro = !store.introSeen(activityId) && progress.found.isEmpty() && !progress.finaleDone && loaded.introLines.isNotEmpty()
        if (progress.character == null) { introAfterChoosing = wantsIntro; chooserSkin = false; chooserFromRoom = false; chooser = true }
        else if (wantsIntro) intro = 1
    }

    val audio = remember(body) { body?.let { a -> JourneyAudio(context, scope, a.storagePath, a.version) { a.url(it) } } }
    DisposableEffect(audio) { onDispose { audio?.stop() } }
    DisposableEffect(Unit) { onDispose { sfxPlayer[0]?.release(); sfxPlayer[0] = null } }
    // Every clip's word timings, kept beside the clips for offline; and the sound effects, ready before they're needed
    LaunchedEffect(audio) {
        val a = body ?: return@LaunchedEffect
        val player = audio ?: return@LaunchedEffect
        player.prefetch(BODY_SOUNDS.map { "audio/sfx_$it.mp3" })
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
    // The intro's lines, then its ayah
    LaunchedEffect(intro, body) {
        val a = body ?: return@LaunchedEffect
        when (intro) {
            1 -> say(a.introClip("text"))
            2 -> say(a.introClip("ayahArabic"), a.introClip("ayahMeaning"))
        }
    }
    LaunchedEffect(finale, finaleRun) {
        val a = body ?: return@LaunchedEffect
        if (finale == Finale.AYAH) say(a.finale.clip("ayahArabic"), a.finale.clip("ayahMeaning"))
    }

    /** A sound effect (audio/sfx_{name}.mp3) from one side only: fully left or fully right */
    fun sfx(name: String, left: Boolean) {
        val player = audio ?: return
        if (!SoundEffectManager.isSoundEnabled) return
        scope.launch {
            val file = player.file("audio/sfx_$name.mp3") ?: return@launch
            try {
                sfxPlayer[0]?.release()
                val mp = MediaPlayer()
                sfxPlayer[0] = mp
                mp.setDataSource(file.path)
                mp.setVolume(if (left) 1f else 0f, if (left) 0f else 1f)
                mp.setOnCompletionListener { p -> if (sfxPlayer[0] === p) sfxPlayer[0] = null; p.release() }
                mp.prepare()
                mp.start()
            } catch (e: Exception) {
                Log.w("Body", "Couldn't play sfx_$name", e)
            }
        }
    }

    fun save(p: BodyProgress) {
        progress = p
        val id = body?.id ?: return
        scope.launch { store.save(id, p) }
    }

    /** The night (from the sleep part) lifts: the room brightens and the bed goes */
    fun liftNight() {
        if (night.p <= 0f && night.bed.value <= 0f) return
        scope.launch {
            launch { animate(night.p, 0f, animationSpec = tween(600)) { v, _ -> night.p = v } }
            night.bed.animateTo(0f, tween(600))
        }
    }

    fun openCard(id: String, fresh: Boolean) {
        val p = body?.part(id) ?: return
        card = id to fresh
        say(p.clip("title"), p.clip("text"), p.clip("ayahArabic"), p.clip("ayahMeaning"), p.clip("try"))
    }

    fun startFinale() {
        val a = body ?: return
        hint = null
        finaleRun += 1
        finale = Finale.TEXT
        say(a.finale.clip("text"))
        scope.launch { wave.snapTo(0f); wave.animateTo(1f, tween(1600, easing = LinearEasing)); wave.snapTo(0f) }
    }

    /** After a card: once every part is found (and the finale not done), the finale begins */
    fun afterCard() {
        val a = body ?: return
        if (finale != Finale.NONE || progress.finaleDone || !a.parts.all { it.id in progress.found }) return
        scope.launch {
            delay(500)
            if (finale == Finale.NONE && card == null && playing == null && !toAlbum) startFinale()
        }
    }

    /**
     * The star flies from the middle of the screen into My wonders, the Twinkle plays and the button pops; then
     * [landed]. Stopped part way (starting again), [landed] never runs.
     */
    fun flyToAlbum(landed: () -> Unit) {
        flyJob[0]?.cancel()
        flying = true
        toAlbum = true
        flyJob[0] = scope.launch {
            val me = coroutineContext[Job]
            try {
                flight.snapTo(0f)
                flight.animateTo(1f, tween(FLY_TO_ALBUM_MS, easing = FastOutSlowInEasing))
                flying = false
                JourneySounds.play(JourneyEffect.Twinkle)
                albumPop.animateTo(1.25f, tween(130))
                albumPop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
            } finally {
                // Only the flight still under way clears the flags (a stopped one has already)
                if (flyJob[0] === me) { flying = false; toAlbum = false; flyJob[0] = null }
            }
            landed()
        }
    }

    /** Starting again mid-flight: the star goes and the button is back to its size */
    fun stopFlight() {
        flyJob[0]?.cancel()
        flyJob[0] = null
        flying = false
        toAlbum = false
        scope.launch { flight.snapTo(0f); albumPop.snapTo(1f) }
    }

    /**
     * A card closed. A fresh one ("Add to my wonders") sends its star into My wonders first, and the night lifts and the
     * finale check runs once it has landed; one opened again goes straight on.
     */
    fun closeCard() {
        val fresh = card?.second == true
        card = null
        audio?.stop()
        lastTouch = System.currentTimeMillis()
        if (fresh) flyToAlbum { liftNight(); afterCard() }
        else { liftNight(); afterCard() }
    }

    /** The intro over: it's kept as heard, and the explorer is chosen if there's none yet */
    fun finishIntro() {
        val a = body ?: return
        intro = 0
        introFromChooser = false
        audio?.stop()
        store.markIntroSeen(a.id)
        lastTouch = System.currentTimeMillis()
        if (progress.character == null) { chooserSkin = false; chooserFromRoom = false; chooser = true }
    }

    /** A marker tapped: a found part opens its card again; one not found yet is played over the veil */
    fun tapMarker(id: String) {
        val a = body ?: return
        val p = a.part(id) ?: return
        if (playing != null || finale != Finale.NONE || chooser || intro != 0 || toAlbum) return
        lastTouch = System.currentTimeMillis()
        hint = null
        JourneySounds.play(JourneyEffect.Click)
        if (id in progress.found) { openCard(id, fresh = false); return }
        focusJob[0]?.cancel()
        leaving = false
        gameProgress = 0f
        playing = id
        focusJob[0] = scope.launch {
            veil.snapTo(0f)
            veil.animateTo(1f, tween(300))
        }
        val over = CompletableDeferred<Unit>()
        promptOver = over
        val clip = p.clip("prompt")
        val player = audio
        if (clip == null || player == null) over.complete(Unit) else player.play(listOf(clip), first = 1) { over.complete(Unit) }
    }

    /** The X: the veil lifts and nothing is kept */
    fun leaveFocus() {
        if (playing == null || leaving) return
        leaving = true
        audio?.stop()
        sfxPlayer[0]?.release()
        sfxPlayer[0] = null
        liftNight()
        focusJob[0]?.cancel()
        focusJob[0] = scope.launch {
            veil.animateTo(0f, tween(300))
            playing = null
            leaving = false
        }
    }

    /** The interaction done: a moment for its success to show, then the veil lifts as the marker turns gold, and the card opens */
    fun succeeded(id: String) {
        focusJob[0] = scope.launch {
            delay(700)
            if (playing != id || leaving) return@launch
            leaving = true
            hint = null
            if (id !in progress.found) save(progress.copy(found = progress.found + id))
            justFound = id
            JourneySounds.play(JourneyEffect.Twinkle)
            launch { pop.snapTo(0.4f); pop.animateTo(1f, tween(500, easing = bodyPop)) }
            launch {
                veil.animateTo(0f, tween(300))
                playing = null
                leaving = false
            }
            // The card, 0.5 s after the veil starts lifting
            delay(500)
            openCard(id, fresh = true)
        }
    }

    fun openChooser() {
        if (intro != 0 || finale != Finale.NONE || playing != null || toAlbum) return
        card = null
        myWonders = false
        hint = null
        audio?.stop()
        chooserSkin = false
        chooserFromRoom = true
        chooser = true
    }

    /** Leaving the finale before its end: nothing is kept, and "Say the dua" brings it back */
    fun leaveFinale() {
        finale = Finale.NONE
        audio?.stop()
        lastTouch = System.currentTimeMillis()
    }

    /** Done after the outro: the finale is kept, and the badge is given the first time */
    fun finishFinale() {
        val a = body ?: return
        if (finale != Finale.OUTRO) return
        finale = Finale.NONE
        audio?.stop()
        lastTouch = System.currentTimeMillis()
        var p = progress.copy(finaleDone = true)
        if (p.badge != a.badgeId && a.badgeId.isNotEmpty()) {
            p = p.copy(badge = a.badgeId)
            celebrate = true
            scope.launch { (context.applicationContext as? Application)?.let { JourneyAchievements(it).award(listOf(a.badgeId), a.title) } }
        }
        save(p)
    }

    // After a quiet spell with nothing over the room, the first part not found yet pulses brighter
    LaunchedEffect(body) {
        while (true) {
            delay(1000)
            val a = body ?: continue
            val quiet = System.currentTimeMillis() - lastTouch >= a.hintAfterSeconds * 1000L
            val overlay = intro != 0 || chooser || playing != null || card != null || toAlbum || myWonders || finale != Finale.NONE || celebrate || askRestart || progress.character == null
            if (!quiet || hint != null || overlay) continue
            hint = a.parts.firstOrNull { it.id !in progress.found }?.id
        }
    }

    BackHandler {
        when {
            celebrate -> Unit
            askRestart -> askRestart = false
            card != null -> closeCard()
            intro == 2 -> finishIntro()
            playing != null -> leaveFocus()
            myWonders -> myWonders = false
            finale == Finale.OUTRO -> finishFinale()
            finale != Finale.NONE -> leaveFinale()
            else -> { audio?.stop(); onClose() }
        }
    }

    Box(
        Modifier.fillMaxSize().background(roomWall).onGloballyPositioned { screenAt = it.positionInRoot() }.pointerInput(Unit) {
            // Any touch puts the hint away and starts its wait again
            trackTouches { lastPointer = it; lastTouch = System.currentTimeMillis(); hint = null }
        }
    ) {
        val a = body
        if (a == null) {
            if (failed) Text(SafariCopy.UNAVAILABLE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = activityInk, modifier = Modifier.align(Alignment.Center))
            else CircularProgressIndicator(color = activityInk, modifier = Modifier.align(Alignment.Center))
            CloseButton(isTablet = isTablet, onClose = onClose, modifier = Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp))
            return@Box
        }
        val beat by rememberInfiniteTransition(label = "bodyBeat").animateFloat(0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "bodyBeatT")
        val allFound = a.parts.all { it.id in progress.found }
        val focused = playing?.let { a.part(it) }
        val character = progress.character
        val busy = intro != 0 || chooser || focused != null || card != null || toAlbum || myWonders || finale != Finale.NONE || celebrate || askRestart

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wpx = constraints.maxWidth.toFloat()
            val hpx = constraints.maxHeight.toFloat()
            val g = remember(wpx, hpx) { BodyGeom(wpx, hpx) }
            val rh = g.rh

            // ---- the room: its picture fitted 16:9, its wall and floor carried on to the screen's edges ----
            Canvas(Modifier.fillMaxSize()) {
                val floor = g.ry + 0.80f * rh
                drawRect(roomWall, Offset.Zero, Size(size.width, floor))
                drawRect(roomFloor, Offset(0f, floor), Size(size.width, size.height - floor))
            }
            AsyncImage(a.url("scenes/room.webp"), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.centred(g.rx + g.rw / 2, g.ry + rh / 2, g.rw, rh))
            // The night (the sleep part): the room darkens and small stars come out
            if (night.p > 0f) Canvas(Modifier.fillMaxSize()) {
                val p = night.p
                drawRect(nightNavy.copy(alpha = 0.6f * p))
                val t = time.floatValue
                NIGHT_STARS.forEachIndexed { i, (sx, sy, sr) ->
                    val twinkle = 0.75f + 0.25f * sin(2 * PI.toFloat() * t / 2.2f + i * 1.3f)
                    drawBodySparkle(Offset(g.rx + sx * g.rw, g.ry + sy * rh), sr * rh * 2.2f, Color.White, p * twinkle)
                }
            }

            // ---- the explorer: the skin tinted with the chosen tone, the clothes and face over it; it sways and blinks.
            // At bedtime it lies down in the bed: the bed (frame, sheet, pillow) slides up behind it, it turns a quarter
            // turn to lie with its head on the pillow, and the blanket comes over it. The bed is 1.0 x 0.5 of the room's
            // height, its bottom on the feet line; lying, the explorer's centre is at (0.442, 0.5) of the bed and its
            // head at the pillow (0.185, 0.5). iOS: roomFrame in BodyScreen.swift.
            if (character != null) {
                val tone = parseTone(character.skinTone) ?: Color.White
                val feet = g.boxTop + g.boxH
                val bedCx = g.boxLeft + g.boxW / 2
                // night.bed already eases (FastOutSlowIn, 600 ms) on the way in and out
                val lie = night.bed.value.coerceIn(0f, 1f)
                if (night.bed.value > 0f) AsyncImage(
                    a.art("bed_2"), contentDescription = null, contentScale = ContentScale.FillBounds,
                    modifier = Modifier.centred(bedCx, feet - 0.25f * rh, 1.0f * rh, 0.5f * rh)
                        .graphicsLayer { translationY = (1f - lie) * 0.4f * rh; alpha = lie }
                )
                Box(
                    Modifier.centred(g.boxLeft + g.boxW / 2, g.boxTop + g.boxH / 2, g.boxW, g.boxH).graphicsLayer {
                        val t = time.floatValue
                        val k = night.bed.value.coerceIn(0f, 1f)
                        // About the feet: a quarter turn to the left puts the head at the bed's head, and this moves it
                        // onto the pillow (the box's centre to (0.442, 0.5) of the bed)
                        transformOrigin = TransformOrigin(0.5f, 1f)
                        rotationZ = 1.5f * sin(2 * PI.toFloat() * t / 3.6f) * (1f - k) - 90f * k
                        translationX = 0.332f * rh * k
                        // Two hops of 0.4 s each, in the wave's first half
                        translationY = -0.25f * rh * k - 0.05f * rh * abs(sin(2 * PI.toFloat() * (wave.value * 2f).coerceAtMost(1f)))
                    }
                ) {
                    ExplorerArt(a, character.kind, character.skinTone, Modifier.fillMaxSize())
                    // A blink every 4 s for 140 ms (and eyes shut while asleep): the skin tone over the eyes
                    Canvas(Modifier.fillMaxSize()) {
                        val shut = time.floatValue % 4f < 0.14f || night.bed.value > 0.5f
                        if (shut) for (ex in listOf(0.44f, 0.56f)) {
                            drawOval(tone, topLeft = Offset(ex * size.width - 0.015f * rh, 0.165f * size.height - 0.01f * rh), size = Size(0.03f * rh, 0.02f * rh))
                        }
                    }
                }
                // Tucked in: the blanket comes over the lying explorer, and "z z z" floats up from the head on the pillow
                if (night.bed.value > 0f) {
                    AsyncImage(
                        a.art("bed_blanket_2"), contentDescription = null, contentScale = ContentScale.FillBounds,
                        modifier = Modifier.centred(bedCx, feet - 0.25f * rh, 1.0f * rh, 0.5f * rh)
                            .graphicsLayer { alpha = ((night.bed.value - 0.6f) / 0.4f).coerceIn(0f, 1f) }
                    )
                    val standing = g.inBox(0.62f, 0.02f)
                    val head = Offset(
                        standing.x + (bedCx - 0.315f * rh + 0.04f * rh - standing.x) * lie,
                        standing.y + (feet - 0.25f * rh - 0.1f * rh - standing.y) * lie
                    )
                    for (k in 0 until 3) Text(
                        "z", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = (16 + 5 * k).sp, color = Color.White,
                        modifier = Modifier.anchorAt(head.x, head.y, 0f, 1f).graphicsLayer {
                            val r = zzzRise(time.floatValue, k)
                            translationX = r * 0.08f * rh
                            translationY = -r * 0.2f * rh
                            alpha = night.bed.value.coerceIn(0f, 1f) * (1f - r)
                        }
                    )
                }
                // The finale's wave: sparkles round the explorer as it hops
                if (wave.value > 0f) Canvas(Modifier.fillMaxSize()) {
                    val c = g.inBox(0.5f, 0.45f)
                    val w = wave.value
                    for (k in 0 until 8) {
                        val ang = k * PI.toFloat() / 4 + w * 0.6f
                        val rad = (0.28f + 0.14f * w) * rh
                        drawBodySparkle(c + Offset(cos(ang), sin(ang)) * rad, 0.025f * rh, safariGold, sin(PI.toFloat() * w))
                    }
                }

                // ---- the markers: pulsing until found, then a small gold star ----
                a.parts.forEachIndexed { i, part ->
                    // Not while the explorer lies in bed: the spots are on the standing explorer
                    if (night.bed.value > 0f) return@forEachIndexed
                    val c = g.spot(part.spot)
                    val found = part.id in progress.found
                    val hinted = hint == part.id && !found
                    if (hinted) Box(
                        Modifier.centred(c.x, c.y, 0.2f * rh)
                            .drawBehind { drawCircle(Brush.radialGradient(listOf(hintLight.copy(alpha = 0.9f), hintLight.copy(alpha = 0f)), center, size.minDimension / 2)) }
                    )
                    if (!found) AsyncImage(
                        a.art("marker"), contentDescription = null, contentScale = ContentScale.Fit,
                        modifier = Modifier.centred(c.x, c.y, 0.07f * rh).graphicsLayer {
                            val k = 0.5f + 0.5f * sin(2 * PI.toFloat() * time.floatValue / 1.8f + i * 0.7f)
                            val s = if (hinted) 1.25f + 0.25f * k else 0.9f + 0.2f * k
                            scaleX = s
                            scaleY = s
                        }
                    ) else AsyncImage(
                        a.art("star_gold"), contentDescription = null, contentScale = ContentScale.Fit,
                        modifier = Modifier.centred(c.x, c.y, 0.05f * rh).graphicsLayer {
                            val s = if (justFound == part.id) pop.value else 1f
                            scaleX = s
                            scaleY = s
                        }
                    )
                    Box(
                        Modifier.centred(c.x, c.y, 0.1f * rh)
                            .semantics(mergeDescendants = true) { contentDescription = part.title }
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClickLabel = part.title) { tapMarker(part.id) }
                    )
                    if (hinted) TapHand(Modifier.anchorAt(c.x + 0.03f * rh, c.y + 0.01f * rh, 0f, 0f))
                }
            }

            // ---- a part being played: the veil over the room, and its interaction over the veil ----
            if (focused != null) {
                Box(
                    Modifier.fillMaxSize().graphicsLayer { alpha = veil.value }.background(veilColour.copy(alpha = 0.5f))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                )
                Box(Modifier.fillMaxSize().graphicsLayer { alpha = veil.value }) {
                    key(focused.id) {
                        BodyPlay(
                            focused, a, g, night, promptOver, alifbaFont, isTablet,
                            play = { say(it) }, sfx = { n, left -> sfx(n, left) },
                            progress = { f -> if (playing == focused.id && f > gameProgress) gameProgress = f.coerceIn(0f, 1f) }
                        ) { succeeded(focused.id) }
                    }
                }
            }
        }

        // ---- the bars ----
        // Top, as in Voyage, one layout whether or not a part is played: back at the left (drawn further down, over the
        // cards and panels: see CheckpointBack), then the line, change the explorer (not while a part is played), start
        // again, how many wonders, and close. With no part played the line shows the parts found; while a part is
        // played, how far along its game is.
        val round = if (isTablet) 56.dp else 44.dp
        val leftInset = with(LocalDensity.current) { WindowInsets.safeDrawing.getLeft(this, LayoutDirection.Ltr).toDp() }
        Row(
            Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.End))
                .padding(start = maxOf(leftInset + 8.dp, BACK_EDGE + round + 10.dp), end = 16.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // The parts found, fading out as a part's veil comes down; its game's progress fading in over it
            Box(Modifier.weight(1f).height(round), contentAlignment = Alignment.CenterStart) {
                FoundLine(a.parts.map { it.id in progress.found }, Modifier.fillMaxSize().graphicsLayer { alpha = if (focused != null) 1f - veil.value else 1f })
                if (focused != null) key(focused.id) {
                    val shown by animateFloatAsState(gameProgress, tween(350, easing = bodyEaseOut), label = "bodyGameProgress")
                    BoxWithConstraints(
                        Modifier.fillMaxWidth().height(10.dp).graphicsLayer { alpha = veil.value }
                            .shadow(3.dp, CircleShape).clip(CircleShape).background(Color.White.copy(alpha = 0.85f))
                    ) {
                        val p = shown.coerceIn(0f, 1f)
                        if (p > 0f) Box(Modifier.fillMaxHeight().width(maxOf(maxWidth * p, 10.dp).coerceAtMost(maxWidth)).clip(CircleShape).background(safariGold))
                    }
                }
            }
            Spacer(Modifier.width(10.dp))
            // Change the explorer: hidden while a part is played
            if (focused == null) {
                RoundIcon(isTablet, BodyCopy.CHOOSE, { Icon(Icons.Rounded.Person, null, tint = activityInk, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)) }) {
                    lastTouch = System.currentTimeMillis()
                    openChooser()
                }
                Spacer(Modifier.width(10.dp))
            }
            RoundIcon(isTablet, SafariCopy.RESTART, { Icon(Icons.Rounded.Replay, null, tint = activityInk, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)) }) {
                lastTouch = System.currentTimeMillis()
                askRestart = true
            }
            Spacer(Modifier.width(10.dp))
            Text(
                BodyCopy.found(progress.found.count { id -> a.parts.any { it.id == id } }, a.parts.size), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                color = Color.White, maxLines = 1, modifier = Modifier.shadow(3.dp, CircleShape).background(safariGold, CircleShape).padding(horizontal = 14.dp, vertical = 7.dp)
            )
            Spacer(Modifier.width(10.dp))
            CloseButton(isTablet = isTablet, onClose = { audio?.stop(); onClose() })
        }
        // Bottom right: my wonders (hidden while a part is played). Its centre is where a found star lands, and it pops
        // when one does
        if (focused == null) Row(
            Modifier.align(Alignment.BottomEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(end = 16.dp, bottom = 12.dp)
                .onGloballyPositioned { albumAt = it.boundsInRoot().center }
                .scale(albumPop.value)
                .shadow(4.dp, CircleShape).clip(CircleShape).background(Color.White)
                .clickable(onClickLabel = BodyCopy.MY_WONDERS) {
                    if (toAlbum) return@clickable
                    JourneySounds.play(JourneyEffect.Click); lastTouch = System.currentTimeMillis(); myWonders = true
                }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.CollectionsBookmark, null, tint = safariGold, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(6.dp))
            Text(BodyCopy.MY_WONDERS, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = activityInk)
        }
        // Every part found but the dua not said yet (the finale left): the way back to it
        if (allFound && !progress.finaleDone && !busy) Text(
            BodyCopy.SAY_DUA, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color.White,
            modifier = Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.safeDrawing).padding(bottom = 14.dp).scale(1f + 0.05f * beat)
                .shadow(6.dp, CircleShape).clip(CircleShape).background(safariGold).border(3.dp, Color.White, CircleShape)
                .clickable { JourneySounds.play(JourneyEffect.Click); audio?.stop(); hint = null; finaleRun += 1; finale = Finale.STEPS }
                .padding(horizontal = 22.dp, vertical = 12.dp)
        )

        // ---- the dialog: the intro, a part's prompt, the finale's lines ----
        val dialog: Pair<List<String>, String?>? = when {
            intro == 1 -> a.introLines to a.introClip("text")
            finale == Finale.TEXT -> a.finale.lines to a.finale.clip("text")
            focused != null -> listOf(focused.interaction.prompt) to focused.clip("prompt")
            else -> null
        }
        dialog?.let { (lines, clip) ->
            BodyDialog(lines, litWord(clip), alifbaFont, isTablet, tapHint = intro == 1 || finale == Finale.TEXT, modifier = Modifier.align(Alignment.TopCenter)) {
                when {
                    intro == 1 -> { audio?.stop(); if (a.introAyah != null) intro = 2 else finishIntro() }
                    finale == Finale.TEXT -> finale = Finale.AYAH
                    // Tapping a prompt says it again
                    focused != null -> say(focused.clip("prompt"))
                }
            }
        }

        // ---- my wonders: all of them, faint until found ----
        if (myWonders) MyWonders(a, progress.found, alifbaFont, isTablet, onOpen = { id -> myWonders = false; openCard(id, fresh = false) }) { myWonders = false }

        // ---- the finale's dua, in a panel; at its end the outro, staying until Done ----
        if (finale == Finale.STEPS || finale == Finale.OUTRO) {
            val book = remember(a) { Book(a.id, a.version, a.premium, a.storagePath, a.title, "", "", a.badgeId, a.badgeLabel, emptyList(), emptyList()) }
            val stage = remember(finaleRun) { PageStage(0, 0) }
            val dua = remember(a) { BookInteraction.WuduThenSay("", emptyList(), listOf(SayLine(a.finale.say.arabic, a.finale.say.transliteration, a.finale.say.meaning)), a.finale.outro) }
            val clipOf = { name: String -> a.finale.clip(when (name) { "say_1_arabic" -> "sayArabic"; "say_1_meaning" -> "sayMeaning"; else -> name }) }
            BoxWithConstraints(Modifier.fillMaxSize().background(Color(0x991F2A44)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}, contentAlignment = Alignment.Center) {
                val textSize = (maxHeight.value * 0.05f).coerceIn(16f, 24f).sp
                Box(
                    Modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp).widthIn(max = 620.dp).heightIn(max = maxHeight - 32.dp)
                        .shadow(12.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Color.White).border(3.dp, safariGold, RoundedCornerShape(26.dp))
                ) {
                    WuduPanel(
                        book, dua, stage, textSize, alifbaFont,
                        litWord = { name -> litWord(clipOf(name)) },
                        say = { names -> say(*names.map { clipOf(it) }.toTypedArray()) },
                        onDoors = { finale = Finale.OUTRO }
                    )
                    if (finale == Finale.OUTRO) Text(
                        BodyCopy.DONE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color.White,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp).shadow(4.dp, CircleShape).clip(CircleShape).background(safariGold)
                            .clickable { JourneySounds.play(JourneyEffect.Click); finishFinale() }.padding(horizontal = 28.dp, vertical = 9.dp)
                    )
                    Box(
                        Modifier.align(Alignment.TopEnd).padding(10.dp).size(36.dp).clip(CircleShape).background(activityInk)
                            .clickable(onClickLabel = SafariCopy.CLOSE) {
                                JourneySounds.play(JourneyEffect.Click)
                                if (finale == Finale.OUTRO) finishFinale() else leaveFinale()
                            },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Close, contentDescription = SafariCopy.CLOSE, tint = Color.White, modifier = Modifier.size(20.dp)) }
                }
            }
        }

        // ---- the ayah cards: the intro's and the finale's, each with one Say block and Next ----
        val ayahCard: BodyAyah? = when {
            intro == 2 -> a.introAyah
            finale == Finale.AYAH -> a.finale.ayah
            else -> null
        }
        ayahCard?.let { ay ->
            val clips = if (intro == 2) listOfNotNull(a.introClip("ayahArabic"), a.introClip("ayahMeaning"))
                else listOfNotNull(a.finale.clip("ayahArabic"), a.finale.clip("ayahMeaning"))
            val next = { if (intro == 2) finishIntro() else { audio?.stop(); finale = Finale.STEPS } }
            key(intro, finale) {
                FindCard(
                    theme = CardTheme.BODY, title = ay.ref, tags = emptyList(),
                    blocks = listOf(CardBlock.Say(ay.arabic, ay.transliteration, ay.meaning, clips)),
                    alifbaFont = alifbaFont, from = null, progress = { audio?.progress() }, play = { c -> say(*c.toTypedArray()) },
                    action = CardAction(BodyCopy.NEXT, Icons.AutoMirrored.Rounded.ArrowForward) { next() },
                    onClose = { if (intro == 2) finishIntro() else leaveFinale() }
                ) { m ->
                    // The intro's sticker: a book in the body's ink; the finale's: the gold star
                    if (intro == 2) Box(m, contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = CardTheme.BODY.ink, modifier = Modifier.fillMaxSize(0.75f))
                    } else AsyncImage(a.art("star_gold"), contentDescription = null, contentScale = ContentScale.Fit, modifier = m)
                }
            }
        }

        // ---- a part's card ----
        card?.let { (id, fresh) ->
            a.part(id)?.let { p ->
                FindCard(
                    theme = CardTheme.BODY, title = p.title,
                    tags = listOfNotNull(p.ayah?.takeIf { it.ref.isNotBlank() }?.let { CardTag(it.ref, Icons.AutoMirrored.Rounded.MenuBook) }),
                    blocks = listOfNotNull(
                        CardBlock.Read(p.text, p.clip("text").orEmpty()),
                        p.ayah?.let { s -> CardBlock.Say(s.arabic, s.transliteration, s.meaning, listOfNotNull(p.clip("ayahArabic"), p.clip("ayahMeaning"))) },
                        p.tryNow.takeIf { it.isNotBlank() }?.let { CardBlock.Tip(BodyCopy.TRY, it, p.clip("try").orEmpty()) }
                    ),
                    alifbaFont = alifbaFont, from = lastPointer, progress = { audio?.progress() }, play = { clips -> say(*clips.toTypedArray()) },
                    action = if (fresh) CardAction(BodyCopy.ADD, Icons.Rounded.CollectionsBookmark) { closeCard() }
                        else CardAction(BodyCopy.CLOSE, Icons.Rounded.Close) { closeCard() },
                    onClose = { closeCard() }
                ) { m -> AsyncImage(a.art("star_gold"), contentDescription = null, contentScale = ContentScale.Fit, modifier = m) }
            }
        }

        // ---- a newly found part's gold star flying from the middle of the screen into My wonders ----
        if (flying) FlyingStar(a.art("star_gold"), { flight.value }, to = albumAt?.let { it - screenAt })

        // ---- choosing the explorer ----
        if (chooser) BodyChooser(
            a, character, alifbaFont, isTablet,
            say = { say(it) }, litWord = { litWord(it) },
            skinStep = chooserSkin, onSkinStep = { chooserSkin = it },
            onSave = { c ->
                save(progress.copy(character = c)); chooser = false; audio?.stop(); lastTouch = System.currentTimeMillis()
                // The intro, when it's waiting for the explorer (the first time, and after starting again)
                if (introAfterChoosing) { introAfterChoosing = false; if (a.introLines.isNotEmpty()) { introFromChooser = true; intro = 1 } }
            },
            onClose = {
                audio?.stop()
                // Closed with an explorer kept: a waiting intro is dropped too (as on iOS), so it can't play on a later change
                if (character != null) { chooser = false; introAfterChoosing = false; lastTouch = System.currentTimeMillis() } else onClose()
            }
        )

        // ---- back: one checkpoint back, as the journeys' back; it never leaves the activity (the X does) ----
        // The checkpoints: the chooser's kind step -> its skin step -> the intro's text -> its ayah -> the room -> a part
        // played -> the finale's text -> its ayah -> the dua -> the outro (and a card, and My wonders, over the room).
        // Greyed out at the very beginning: the chooser's kind step with no explorer yet (or opened from the intro
        // that came first), and the intro's text unless it came straight after choosing.
        val canGoBack = when {
            toAlbum -> true
            chooser -> chooserSkin || chooserFromRoom
            card != null -> true
            intro == 2 -> true
            intro == 1 -> introFromChooser
            focused != null || myWonders || finale != Finale.NONE -> true
            else -> a.introLines.isNotEmpty()
        }
        CheckpointBack(isTablet, canGoBack) {
            when {
                // The star on its way to My wonders: nothing
                toAlbum -> Unit
                // The skin step: back to the kind step, the kind still picked
                chooser && chooserSkin -> chooserSkin = false
                // The kind step, opened from the room: closed, back to the room
                chooser -> if (chooserFromRoom) { chooser = false; audio?.stop(); lastTouch = System.currentTimeMillis() }
                // A card closes as its X does (a fresh one's star still flies)
                card != null -> closeCard()
                // The intro's ayah: its text again
                intro == 2 -> intro = 1
                // The intro's text, straight after choosing: the chooser's skin step again with that explorer and tone
                // picked, and the intro waits for the choosing again
                intro == 1 -> if (introFromChooser) {
                    intro = 0
                    introFromChooser = false
                    audio?.stop()
                    introAfterChoosing = true
                    chooserFromRoom = false
                    chooserSkin = true
                    chooser = true
                }
                // A part being played: left, nothing kept (nothing while its veil is already lifting)
                focused != null -> leaveFocus()
                myWonders -> myWonders = false
                // The finale, a stage back; from its text it is left, and "Say the dua" comes back
                finale == Finale.OUTRO -> { audio?.stop(); finaleRun += 1; finale = Finale.STEPS }
                finale == Finale.STEPS -> { audio?.stop(); finale = Finale.AYAH }
                finale == Finale.AYAH -> { finale = Finale.TEXT; say(a.finale.clip("text")) }
                finale == Finale.TEXT -> leaveFinale()
                // The room, nothing open: the intro's last part again (its ayah if it has one), as a replay; nothing is
                // reset, and Next goes back to the room
                a.introLines.isNotEmpty() -> {
                    hint = null
                    audio?.stop()
                    lastTouch = System.currentTimeMillis()
                    introFromChooser = false
                    intro = if (a.introAyah != null) 2 else 1
                }
            }
        }

        // Start again: every part hides again, the explorer is chosen again (boy or girl, and the skin colour), then
        // the intro plays again before the first touch; the badge stays
        if (askRestart) SafariConfirm(alifbaFont, onKeep = { askRestart = false }, body = BodyCopy.RESTART_BODY, icon = Icons.Rounded.Replay, theme = CardTheme.BODY) {
            askRestart = false
            audio?.stop()
            focusJob[0]?.cancel()
            stopFlight()
            card = null; playing = null; leaving = false; myWonders = false; hint = null; justFound = null; finale = Finale.NONE
            night.p = 0f
            scope.launch { veil.snapTo(0f); night.bed.snapTo(0f); wave.snapTo(0f) }
            save(progress.copy(character = null, found = emptySet(), finaleDone = false))
            lastTouch = System.currentTimeMillis()
            intro = 0
            introFromChooser = false
            introAfterChoosing = a.introLines.isNotEmpty()
            chooserSkin = false
            chooserFromRoom = false
            chooser = true
        }

        if (celebrate) SafariBadge(a.badgeId, a.badgeLabel, alifbaFont) { celebrate = false }
    }
}

/**
 * A found star flying into the My wonders button, [t] 0 to 1 (as Voyage's sticker): from the middle of the screen to [to]
 * (the button's centre, in this screen's pixels; a guess at the bottom right until it has been measured), shrinking
 * from 120 dp to 44 dp, lifted on an arc of 90 dp and turning 18 degrees.
 */
@Composable
private fun FlyingStar(model: Any?, t: () -> Float, to: Offset?) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val star = with(density) { 120.dp.toPx() }
        val lift = with(density) { 90.dp.toPx() }
        val start = Offset(constraints.maxWidth / 2f, constraints.maxHeight / 2f)
        val end = to ?: with(density) { Offset(constraints.maxWidth - 90.dp.toPx(), constraints.maxHeight - 34.dp.toPx()) }
        AsyncImage(
            model, contentDescription = null, contentScale = ContentScale.Fit,
            modifier = Modifier.size(120.dp).graphicsLayer {
                val k = t()
                val s = 1f + (44f / 120f - 1f) * k
                translationX = start.x + (end.x - start.x) * k - star / 2
                translationY = start.y + (end.y - start.y) * k - lift * sin(k * PI.toFloat()) - star / 2
                scaleX = s
                scaleY = s
                rotationZ = 18f * k
            }
        )
    }
}

/**
 * The line along the top (as Voyage's route line): a white track, gold up to how many are found, and one dot per
 * part, evenly spaced, gold once that part is found
 */
@Composable
private fun FoundLine(found: List<Boolean>, modifier: Modifier) {
    Canvas(modifier) {
        val y = size.height / 2
        val left = 8.dp.toPx()
        val right = size.width - 8.dp.toPx()
        val w = right - left
        val share = if (found.isEmpty()) 0f else found.count { it } / found.size.toFloat()
        drawLine(Color.White.copy(alpha = 0.85f), Offset(left, y), Offset(right, y), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
        if (share > 0f) drawLine(safariGold, Offset(left, y), Offset(left + w * share, y), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
        found.forEachIndexed { i, got ->
            val c = Offset(left + w * (i + 0.5f) / found.size, y)
            drawCircle(Color.White, 8.dp.toPx(), c)
            drawCircle(if (got) safariGold else safariBlue, 6.dp.toPx(), c)
        }
    }
}

/**
 * The back button at the top left, as the journeys' (one checkpoint back; it never leaves the activity): white with the
 * ink arrow, or greyed out with a white arrow and not tappable when nothing is before where the child is. Plays the click.
 */
@Composable
private fun CheckpointBack(isTablet: Boolean, enabled: Boolean, onBack: () -> Unit) {
    Box(
        Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)).padding(start = BACK_EDGE, top = 10.dp)
            .size(if (isTablet) 56.dp else 44.dp).shadow(4.dp, CircleShape).clip(CircleShape).background(if (enabled) Color.White else journeyDisabled)
            .clickable(enabled = enabled, onClickLabel = SafariCopy.BACK) { JourneySounds.play(JourneyEffect.Click); onBack() },
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = SafariCopy.BACK, tint = if (enabled) activityInk else Color.White, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp))
    }
}

/** The dialog at the top: [lines] with the word being said lit up; tapping it calls [onTap] */
@Composable
private fun BodyDialog(lines: List<String>, word: Int?, alifbaFont: FontFamily, isTablet: Boolean, tapHint: Boolean, modifier: Modifier, onTap: () -> Unit) {
    Column(
        modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(top = if (isTablet) 78.dp else 62.dp, start = 80.dp, end = 80.dp)
            .widthIn(max = 560.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Color.White)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onTap() }
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Text(bodyLitLines(lines, word), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 21.sp, color = activityInk)
        if (tapHint) Text(SafariCopy.TAP, fontFamily = alifbaFont, fontSize = 13.sp, color = activityInk.copy(alpha = 0.6f), textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
    }
}

/** Every part in its order: a gold star and its title once found, a faint marker and a grey title until then. Tapping a found one opens its card. */
@Composable
private fun MyWonders(a: Body, found: Set<String>, alifbaFont: FontFamily, isTablet: Boolean, onOpen: (String) -> Unit, onClose: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0x991F2A44)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClose() }, contentAlignment = Alignment.Center) {
        val columns = a.parts.size.coerceIn(1, 5)
        val rows = (a.parts.size + columns - 1) / columns
        val panelW = minOf(maxWidth - 32.dp, 820.dp)
        val panelH = minOf(maxHeight - 32.dp, 560.dp)
        val gap = 8.dp
        val cellW = (panelW - 32.dp - gap * (columns - 1)) / columns
        val cellH = minOf(cellW * 1.2f, maxOf((panelH - 70.dp - gap * (rows - 1)) / rows, 70.dp))
        Column(
            Modifier.size(panelW, panelH).shadow(12.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Color(0xFFFFFBF2))
                .border(3.dp, safariGold, RoundedCornerShape(26.dp)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(BodyCopy.MY_WONDERS, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = activityInk, modifier = Modifier.weight(1f))
                Box(
                    Modifier.size(32.dp).clip(CircleShape).background(activityInk).clickable(onClickLabel = SafariCopy.CLOSE) { JourneySounds.play(JourneyEffect.Click); onClose() },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.Close, contentDescription = SafariCopy.CLOSE, tint = Color.White, modifier = Modifier.size(18.dp)) }
            }
            Spacer(Modifier.size(10.dp))
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(gap)) {
                a.parts.chunked(columns).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        row.forEach { p ->
                            val got = p.id in found
                            Column(
                                Modifier.size(cellW, cellH).clip(RoundedCornerShape(14.dp))
                                    .background(if (got) Color.White else Color(0xFFF0EEE8))
                                    .border(if (got) 2.dp else 1.5.dp, if (got) safariGold else Color(0xFFC9C5BC), RoundedCornerShape(14.dp))
                                    .clickable(enabled = got, onClickLabel = p.title) { JourneySounds.play(JourneyEffect.Click); onOpen(p.id) }
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                            ) {
                                AsyncImage(
                                    a.art(if (got) "star_gold" else "marker"), contentDescription = null, contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(minOf(cellH * 0.55f, cellW * 0.7f)).alpha(if (got) 1f else 0.3f)
                                )
                                Text(
                                    p.title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = if (isTablet) 13.sp else 11.sp, lineHeight = if (isTablet) 15.sp else 13.sp,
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

/** The lines as one paragraph, with the word being said lit up */
internal fun bodyLitLines(lines: List<String>, word: Int?): AnnotatedString = buildAnnotatedString {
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
