package com.alifba.alifba.presenation.activities.sky

import android.app.Application
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CollectionsBookmark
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alifba.alifba.presenation.activities.ScenePictures
import com.alifba.alifba.presenation.activities.firstPictures
import com.alifba.alifba.presenation.activities.laterPictures
import com.alifba.alifba.presenation.activities.CloseButton
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.books.TapHand
import com.alifba.alifba.presenation.activities.books.WordTimes
import com.alifba.alifba.presenation.activities.books.parseWords
import com.alifba.alifba.presenation.activities.journey.JourneyAchievements
import com.alifba.alifba.presenation.activities.journey.JourneyAudio
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.alifba.alifba.presenation.activities.journey.journeyDisabled
import com.alifba.alifba.presenation.activities.playground.PlaygroundProgress
import com.alifba.alifba.presenation.activities.playground.PlaygroundStore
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
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

// The night sky, in the Wonder section: a long night panorama (desert and a caravan camp, a little town with lit
// windows, a calm sea), panned by hand or with the arrows at its edges, with a faint field of twinkling stars. Each
// wonder is a twinkling glow in the sky. Tapping one centres it, a navy veil falls over the sky and its interaction is
// played in place over it, with its prompt in the dialog; once done the veil lifts, the glow turns into a small gold
// star and its card opens. With no tap for a while, the sky slides to the nearest glow not found yet and it twinkles
// brighter. Once every wonder is found, "Help the caravan" opens the finale (SkyFinale.kt). No mascot (the Activities
// screens never show it). iOS: SkyScreen.swift.

internal val skyNavy = Color(0xFF0B1530)
private val hintLight = Color(0xFFFFE7A3)
private val readingHighlight = Color(0xFFFFE08A)
/** Eases out with a small overshoot: the pops */
internal val popEasing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

/** Each wonder's glow height, as a share of the screen's height, by its order (1-based, round the list) */
private val GLOW_HEIGHTS = listOf(0.22f, 0.16f, 0.30f, 0.12f, 0.24f, 0.18f, 0.28f, 0.14f, 0.26f)
private fun glowY(order: Int) = GLOW_HEIGHTS[Math.floorMod(order - 1, GLOW_HEIGHTS.size)]

/** A newly found wonder's gold star flying into My wonders, as in Voyage */
private const val FLY_TO_ALBUM_MS = 850

/** The screen's width and height, and the panorama's width, in pixels */
private data class SkySize(val w: Float, val h: Float, val cw: Float) {
    val maxPan get() = (cw - w).coerceAtLeast(0f)
}

/** Lays its content out [width] by [height] (the whole panorama) and slides it left by [pan] pixels */
private fun Modifier.street(width: Dp, height: Dp, pan: () -> Float) = layout { measurable, constraints ->
    val placeable = measurable.measure(Constraints.fixed(width.roundToPx(), height.roundToPx()))
    layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(-pan().roundToInt(), 0) }
}

/** One faint star over the sky band: where (a share of the panorama's width, a share of the screen's height), its radius in dp, and its twinkle (seconds a cycle, and its phase in radians) */
private class FieldStar(val x: Float, val y: Float, val r: Float, val period: Float, val phase: Float)

/** The 60 faint stars, from the seeded generator both apps share (seed 1), each drawn x, y, radius, period, phase */
private val FIELD_STARS = SkyRandom(1).let { rnd ->
    List(60) { FieldStar(rnd.next(), 0.03f + 0.65f * rnd.next(), 1f + rnd.next(), 2f + 2f * rnd.next(), 2 * PI.toFloat() * rnd.next()) }
}

@Composable
fun SkyScreen(activityId: String, alifbaFont: FontFamily, isTablet: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { PlaygroundStore(context) }
    var sky by remember(activityId) { mutableStateOf<Sky?>(null) }
    var failed by remember(activityId) { mutableStateOf(false) }
    var progress by remember(activityId) { mutableStateOf(PlaygroundProgress()) }
    var intro by remember { mutableStateOf(false) }
    /** How far along the panorama the screen is, in pixels */
    val pan = remember { Animatable(0f) }
    var dims by remember { mutableStateOf(SkySize(1f, 1f, 1f)) }
    /** The wonder whose interaction is being played over the sky, and whether its veil is lifting */
    var playing by remember { mutableStateOf<String?>(null) }
    var leaving by remember { mutableStateOf(false) }
    val veil = remember { Animatable(0f) }
    val focusJob = remember { arrayOfNulls<Job>(1) }
    /** The wonder whose card is open, and whether it has only just been found */
    var card by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var myWonders by remember { mutableStateOf(false) }
    /** The glow being hinted: it twinkles brighter */
    var hint by remember { mutableStateOf<String?>(null) }
    /** A wonder just found: its gold star pops */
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
    var finale by remember { mutableStateOf(false) }
    var celebrate by remember { mutableStateOf(false) }
    var askRestart by remember { mutableStateOf(false) }
    var lastTouch by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var lastPointer by remember { mutableStateOf<Offset?>(null) }
    val words = remember { mutableStateMapOf<String, WordTimes>() }
    var lit by remember { mutableStateOf<Pair<String, Int>?>(null) }
    /** Seconds since the screen opened, for everything that twinkles; read only while drawing */
    val time = remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { time.floatValue = (it - start) / 1_000_000_000f }
    }

    LaunchedEffect(activityId) {
        JourneySounds.load(context)
        val loaded = try {
            FirebaseFirestore.getInstance().collection("activities").document(activityId).get().await().data?.let { Sky.fromFirestore(activityId, it) }
        } catch (e: Exception) {
            Log.w("Sky", "Couldn't load activities/$activityId", e)
            null
        }
        if (loaded == null) { failed = true; return@LaunchedEffect }
        // Its pictures first, behind the spinner, so the place comes up whole
        ScenePictures.ready(context, loaded.firstPictures)
        progress = store.load(activityId, loaded.wonders.map { it.id }, loaded.badgeId)
        sky = loaded
        ScenePictures.fetchAhead(context, loaded.laterPictures)
        // The intro, the first time only
        if (!store.introSeen(activityId) && progress.found.isEmpty() && !progress.finaleDone && loaded.introLines.isNotEmpty()) intro = true
    }

    val audio = remember(sky) { sky?.let { a -> JourneyAudio(context, scope, a.storagePath, a.version) { a.url(it) } } }
    DisposableEffect(audio) { onDispose { audio?.stop() } }
    // Every clip's word timings, kept beside the clips for offline
    LaunchedEffect(audio) {
        val a = sky ?: return@LaunchedEffect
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
    /** Says a clip and waits for its end (straight away, with nothing to hear) */
    suspend fun sayAndWait(path: String?) {
        val player = audio
        if (path.isNullOrEmpty() || player == null) return
        val over = CompletableDeferred<Unit>()
        player.play(listOf(path), first = 1) { over.complete(Unit) }
        over.await()
    }
    LaunchedEffect(intro, sky) { if (intro) say(sky?.introClip?.audio) }

    fun save(p: PlaygroundProgress) {
        progress = p
        val id = sky?.id ?: return
        scope.launch { store.save(id, p) }
    }

    /** Where the panorama is with [w]'s glow in the middle of the screen */
    fun centreOn(w: SkyWonder) = (w.position * dims.cw - dims.w / 2).coerceIn(0f, dims.maxPan)

    /** Slides the panorama; a finger on it stops the slide without stopping what was waiting for it */
    suspend fun panTo(target: Float, spec: AnimationSpec<Float>) {
        try {
            pan.animateTo(target.coerceIn(0f, dims.maxPan), spec)
        } catch (e: CancellationException) {
            currentCoroutineContext().ensureActive()
        }
    }

    fun openCard(id: String, fresh: Boolean) {
        val w = sky?.wonder(id) ?: return
        card = id to fresh
        say(w.clip("title"), w.clip("text"), w.clip("ayahArabic"), w.clip("ayahMeaning"))
    }

    /** The star flies from the middle of the screen into My wonders, the Twinkle plays and the button pops */
    fun flyToAlbum() {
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

    /** A card closed: a fresh one ("Add to my wonders") sends its star into My wonders; one opened again just closes */
    fun closeCard() {
        val fresh = card?.second == true
        card = null
        audio?.stop()
        if (fresh) flyToAlbum()
    }

    /** A glow tapped: a found wonder opens its card again; one not found yet is centred and played over the veil */
    fun tapWonder(id: String) {
        val a = sky ?: return
        val w = a.wonder(id) ?: return
        if (playing != null || finale || toAlbum) return
        // During the intro, a tap on a wonder closes the intro first
        if (intro) { intro = false; audio?.stop(); store.markIntroSeen(a.id) }
        lastTouch = System.currentTimeMillis()
        hint = null
        JourneySounds.play(JourneyEffect.Click)
        if (id in progress.found) { openCard(id, fresh = false); return }
        focusJob[0]?.cancel()
        leaving = false
        playing = id
        focusJob[0] = scope.launch {
            launch { panTo(centreOn(w), tween(500, easing = FastOutSlowInEasing)) }
            veil.snapTo(0f)
            veil.animateTo(1f, tween(300))
        }
        say(w.clip("prompt"))
    }

    /** The X: the veil lifts and nothing is kept */
    fun leaveFocus() {
        if (playing == null || leaving) return
        leaving = true
        audio?.stop()
        focusJob[0]?.cancel()
        focusJob[0] = scope.launch {
            veil.animateTo(0f, tween(300))
            playing = null
            leaving = false
        }
    }

    /** The interaction done: a moment for its success to show, then the veil lifts as the glow turns gold, and the card opens */
    fun succeeded(id: String) {
        focusJob[0] = scope.launch {
            delay(700)
            if (playing != id || leaving) return@launch
            leaving = true
            hint = null
            if (id !in progress.found) save(progress.copy(found = progress.found + id))
            justFound = id
            JourneySounds.play(JourneyEffect.Twinkle)
            launch { pop.snapTo(0.4f); pop.animateTo(1f, tween(500, easing = popEasing)) }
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

    fun openFinale() {
        audio?.stop()
        hint = null
        finale = true
    }

    /** Leaving the finale before its end: nothing is kept */
    fun leaveFinale() {
        finale = false
        audio?.stop()
        lastTouch = System.currentTimeMillis()
    }

    /** Done after the outro: the finale is kept, and the badge is given the first time */
    fun finishFinale() {
        val a = sky ?: return
        finale = false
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

    // After a quiet spell, the panorama slides to the nearest glow not found yet and it twinkles brighter
    LaunchedEffect(sky) {
        while (true) {
            delay(1000)
            val a = sky ?: continue
            val quiet = System.currentTimeMillis() - lastTouch >= a.hintAfterSeconds * 1000L
            val overlay = intro || playing != null || card != null || toAlbum || myWonders || finale || celebrate || askRestart
            if (!quiet || hint != null || overlay) continue
            val middle = pan.value + dims.w / 2
            val w = a.wonders.filter { it.id !in progress.found }.minByOrNull { abs(it.position * dims.cw - middle) } ?: continue
            hint = w.id
            scope.launch { panTo(centreOn(w), tween(500, easing = FastOutSlowInEasing)) }
        }
    }

    BackHandler {
        when {
            celebrate -> Unit
            askRestart -> askRestart = false
            card != null -> closeCard()
            playing != null -> leaveFocus()
            myWonders -> myWonders = false
            else -> { audio?.stop(); onClose() }
        }
    }

    Box(
        Modifier.fillMaxSize().background(skyNavy).onGloballyPositioned { screenAt = it.positionInRoot() }.pointerInput(Unit) {
            // Any touch puts the hint away and starts its wait again
            trackTouches { lastPointer = it; lastTouch = System.currentTimeMillis(); hint = null }
        }
    ) {
        val a = sky
        if (a == null) {
            if (failed) Text(SafariCopy.UNAVAILABLE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White, modifier = Modifier.align(Alignment.Center))
            else CircularProgressIndicator(color = Color.White, modifier = Modifier.align(Alignment.Center))
            CloseButton(isTablet = isTablet, onClose = onClose, modifier = Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp))
            return@Box
        }
        val beat by rememberInfiniteTransition(label = "skyBeat").animateFloat(0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "skyBeatT")
        val allFound = a.wonders.all { it.id in progress.found }
        val focused = playing?.let { a.wonder(it) }
        val busy = intro || focused != null || card != null || toAlbum || myWonders || finale || celebrate || askRestart

        // ---- the panorama ----
        BoxWithConstraints(
            Modifier.fillMaxSize().pointerInput(Unit) {
                // Dragging pans it, and a fling carries on and slows
                val tracker = VelocityTracker()
                detectHorizontalDragGestures(
                    onDragStart = { tracker.resetTracking(); scope.launch { pan.stop() } },
                    onDragEnd = { val v = tracker.calculateVelocity().x; scope.launch { pan.animateDecay(-v, exponentialDecay(frictionMultiplier = 3f)) } },
                    onDragCancel = { tracker.resetTracking() }
                ) { change, amount ->
                    tracker.addPosition(change.uptimeMillis, change.position)
                    change.consume()
                    scope.launch { pan.snapTo(pan.value - amount) }
                }
            }
        ) {
            val H = maxHeight
            val u = H
            val aspect = a.widthScreens * 16f / 9f
            val cityW = H * aspect
            val wpx = constraints.maxWidth.toFloat()
            val hpx = constraints.maxHeight.toFloat()
            val cwpx = hpx * aspect
            LaunchedEffect(wpx, hpx, cwpx) {
                dims = SkySize(wpx, hpx, cwpx)
                pan.updateBounds(0f, dims.maxPan)
                if (pan.value > dims.maxPan) pan.snapTo(dims.maxPan)
            }
            val panNow = pan.value

            Box(Modifier.fillMaxSize().street(cityW, H) { pan.value }) {
                AsyncImage(a.url(a.panorama), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
                // The faint star field over the sky band, each star twinkling on its own cycle
                Canvas(Modifier.fillMaxSize()) {
                    val t = time.floatValue
                    val left = pan.value
                    for (s in FIELD_STARS) {
                        val x = s.x * size.width
                        if (x < left - 10f || x > left + wpx + 10f) continue
                        val twinkle = 0.6f + 0.3f * sin(2 * PI.toFloat() * t / s.period + s.phase)
                        drawCircle(Color.White.copy(alpha = twinkle), s.r * density, Offset(x, s.y * size.height))
                    }
                }
                // The town's lit windows, glowing softly
                AsyncImage(
                    a.art("town_lights_on"), contentDescription = null, contentScale = ContentScale.Fit, alignment = Alignment.BottomCenter,
                    modifier = Modifier.offset(cityW * 0.5f - u * 0.45f, u * 0.80f - u * 0.3f).size(u * 0.9f, u * 0.3f)
                        .graphicsLayer { alpha = 0.925f + 0.075f * sin(2 * PI.toFloat() * time.floatValue / 3f) }
                )
                // The wonders: a twinkling glow until found, then a small gold star
                a.wonders.forEachIndexed { i, w ->
                    val cx = cityW * w.position
                    val cy = u * glowY(w.order)
                    val found = w.id in progress.found
                    val hinted = hint == w.id && !found
                    if (hinted) Box(
                        Modifier.offset(cx - u * 0.1f, cy - u * 0.1f).size(u * 0.2f)
                            .drawBehind { drawCircle(Brush.radialGradient(listOf(hintLight.copy(alpha = 0.9f), hintLight.copy(alpha = 0f)), center, size.minDimension / 2)) }
                    )
                    if (!found) AsyncImage(
                        a.art("glow"), contentDescription = null, contentScale = ContentScale.Fit,
                        modifier = Modifier.offset(cx - u * 0.08f, cy - u * 0.08f).size(u * 0.16f).graphicsLayer {
                            val k = sin(2 * PI.toFloat() * time.floatValue / 2.2f + i * 0.7f)
                            val s = if (hinted) 1.35f + 0.1f * k else 1f + 0.1f * k
                            scaleX = s
                            scaleY = s
                            alpha = if (hinted) 1f else 0.85f + 0.15f * k
                        }
                    ) else AsyncImage(
                        a.art("star_gold"), contentDescription = null, contentScale = ContentScale.Fit,
                        modifier = Modifier.offset(cx - u * 0.04f, cy - u * 0.04f).size(u * 0.08f).graphicsLayer {
                            val k = sin(2 * PI.toFloat() * time.floatValue / 3f + i * 0.7f)
                            val s = (1f + 0.05f * k) * (if (justFound == w.id) pop.value else 1f)
                            scaleX = s
                            scaleY = s
                        }
                    )
                    Box(
                        Modifier.offset(cx - u * 0.1f, cy - u * 0.1f).size(u * 0.2f)
                            .semantics(mergeDescendants = true) { contentDescription = w.title }
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClickLabel = w.title) { tapWonder(w.id) }
                    )
                    if (hinted) TapHand(Modifier.offset(cx + u * 0.05f, cy + u * 0.02f))
                }
            }

            // ---- the arrows at the edges, while there's more sky that way ----
            if (focused == null) {
                if (panNow > 1f) Arrow(Modifier.align(Alignment.CenterStart), Icons.AutoMirrored.Rounded.KeyboardArrowLeft) {
                    scope.launch { panTo(pan.value - 0.8f * wpx, tween(450)) }
                }
                if (panNow < dims.maxPan - 1f) Arrow(Modifier.align(Alignment.CenterEnd), Icons.AutoMirrored.Rounded.KeyboardArrowRight) {
                    scope.launch { panTo(pan.value + 0.8f * wpx, tween(450)) }
                }
            }
        }

        // ---- a wonder being played: the navy veil over the sky, and its interaction over the veil ----
        if (focused != null) {
            Box(
                Modifier.fillMaxSize().graphicsLayer { alpha = veil.value }.background(skyNavy.copy(alpha = 0.55f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
            )
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = veil.value }) {
                key(focused.id) { SkyPlay(focused, a::art, alifbaFont, isTablet, play = { say(it) }) { succeeded(focused.id) } }
            }
        }

        // ---- the bars ----
        // Top, as in Voyage: back at the left (drawn further down, over the cards and panels: see CheckpointBack),
        // then the line of wonders found, start again, how many, and close
        val round = if (isTablet) 56.dp else 44.dp
        val leftInset = with(LocalDensity.current) { WindowInsets.safeDrawing.getLeft(this, LayoutDirection.Ltr).toDp() }
        Row(
            Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.End))
                .padding(start = maxOf(leftInset + 8.dp, BACK_EDGE + round + 10.dp), end = 16.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FoundLine(a.wonders.map { it.id in progress.found }, Modifier.weight(1f).height(round))
            Spacer(Modifier.width(10.dp))
            RoundIcon(isTablet, SafariCopy.RESTART, { Icon(Icons.Rounded.Replay, null, tint = activityInk, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)) }) {
                lastTouch = System.currentTimeMillis()
                askRestart = true
            }
            Spacer(Modifier.width(10.dp))
            Text(
                SkyCopy.found(progress.found.count { id -> a.wonders.any { it.id == id } }, a.wonders.size), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                color = Color.White, maxLines = 1, modifier = Modifier.shadow(3.dp, CircleShape).background(safariGold, CircleShape).padding(horizontal = 14.dp, vertical = 7.dp)
            )
            Spacer(Modifier.width(10.dp))
            CloseButton(isTablet = isTablet, onClose = { audio?.stop(); onClose() })
        }
        // Bottom right: my wonders (hidden while a wonder is played over the sky). Its centre is where a found star
        // lands, and it pops when one does
        if (focused == null) Row(
            Modifier.align(Alignment.BottomEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(end = 16.dp, bottom = 12.dp)
                .onGloballyPositioned { albumAt = it.boundsInRoot().center }
                .scale(albumPop.value)
                .shadow(4.dp, CircleShape).clip(CircleShape).background(Color.White)
                .clickable(onClickLabel = SkyCopy.MY_WONDERS) {
                    if (toAlbum) return@clickable
                    JourneySounds.play(JourneyEffect.Click); lastTouch = System.currentTimeMillis(); myWonders = true
                }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.CollectionsBookmark, null, tint = safariGold, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(6.dp))
            Text(SkyCopy.MY_WONDERS, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = activityInk)
        }
        // Every wonder found, the finale not done yet: the way to it (it never starts by itself)
        if (allFound && !progress.finaleDone && !busy) GoldPill(SkyCopy.HELP_CARAVAN, alifbaFont, beat, Modifier.align(Alignment.BottomCenter)) { openFinale() }

        // ---- the dialog: the intro, or a wonder's prompt ----
        val dialog: Pair<List<String>, String?>? = when {
            intro -> a.introLines to a.introClip?.audio
            focused != null -> listOf(focused.interaction.prompt) to focused.clip("prompt")
            else -> null
        }
        dialog?.let { (lines, clip) ->
            SkyDialog(lines, litWord(clip), alifbaFont, isTablet, tapHint = intro, modifier = Modifier.align(Alignment.TopCenter)) {
                when {
                    intro -> { intro = false; audio?.stop(); store.markIntroSeen(a.id); lastTouch = System.currentTimeMillis() }
                    // Tapping a prompt says it again
                    focused != null -> say(focused.clip("prompt"))
                }
            }
        }

        // ---- my wonders: all of them, faint until found ----
        if (myWonders) MyWonders(a, progress.found, alifbaFont, isTablet, onOpen = { id -> myWonders = false; openCard(id, fresh = false) }) { myWonders = false }

        // ---- a wonder's card ----
        card?.let { (id, fresh) ->
            a.wonder(id)?.let { w ->
                FindCard(
                    theme = CardTheme.NIGHT, title = w.title,
                    tags = listOfNotNull(w.ayah?.takeIf { it.ref.isNotBlank() }?.let { CardTag(it.ref, Icons.AutoMirrored.Rounded.MenuBook) }),
                    blocks = listOfNotNull(
                        CardBlock.Read(w.text, w.clip("text").orEmpty()),
                        w.ayah?.let { s -> CardBlock.Say(s.arabic, s.transliteration, s.meaning, listOfNotNull(w.clip("ayahArabic"), w.clip("ayahMeaning"))) }
                    ),
                    alifbaFont = alifbaFont, from = lastPointer, progress = { audio?.progress() }, play = { clips -> say(*clips.toTypedArray()) },
                    action = if (fresh) CardAction(SkyCopy.ADD, Icons.Rounded.CollectionsBookmark) { closeCard() }
                        else CardAction(SkyCopy.CLOSE, Icons.Rounded.Close) { closeCard() },
                    onClose = { closeCard() }
                ) { m -> AsyncImage(a.art("star_gold"), contentDescription = null, contentScale = ContentScale.Fit, modifier = m) }
            }
        }

        // ---- a newly found wonder's gold star flying from the middle of the screen into My wonders ----
        if (flying) FlyingStar(a.art("star_gold"), { flight.value }, to = albumAt?.let { it - screenAt })

        // ---- back: one checkpoint back, as the journeys' back; it never leaves the activity (the X does) ----
        // The checkpoints: the intro -> the sky -> a wonder played over the veil (and its card, and My wonders, over
        // the sky). The finale draws its own (SkyFinale.kt). Greyed out on the intro: nothing is before it.
        val canGoBack = when {
            toAlbum -> true
            intro -> false
            card != null || focused != null || myWonders -> true
            else -> a.introLines.isNotEmpty()
        }
        CheckpointBack(isTablet, canGoBack) {
            when {
                // The star on its way to My wonders: nothing
                toAlbum -> Unit
                // A card closes as its X does (a fresh one's star still flies)
                card != null -> closeCard()
                // A wonder being played: left, nothing kept (nothing while its veil is already lifting)
                focused != null -> leaveFocus()
                myWonders -> myWonders = false
                // The sky, nothing open: the intro again, as a replay (nothing is reset)
                !intro && a.introLines.isNotEmpty() -> { hint = null; lastTouch = System.currentTimeMillis(); intro = true }
            }
        }

        // Start again: every wonder hides again, back to the panorama's start, and the intro plays again; the badge stays
        if (askRestart) SafariConfirm(alifbaFont, onKeep = { askRestart = false }, body = SkyCopy.RESTART_BODY, icon = Icons.Rounded.Replay, theme = CardTheme.NIGHT) {
            askRestart = false
            audio?.stop()
            focusJob[0]?.cancel()
            stopFlight()
            card = null; playing = null; leaving = false; myWonders = false; hint = null; justFound = null; finale = false
            scope.launch { veil.snapTo(0f); pan.snapTo(0f) }
            save(progress.copy(found = emptySet(), finaleDone = false))
            lastTouch = System.currentTimeMillis()
            if (a.introLines.isNotEmpty()) intro = true
        }

        // ---- the finale: a scene of its own over everything ----
        if (finale) SkyFinaleScene(
            a, alifbaFont, isTablet,
            say = { clips -> say(*clips.toTypedArray()) },
            sayAndWait = { sayAndWait(it) },
            litWord = { litWord(it) },
            onLeave = { leaveFinale() },
            onFinish = { finishFinale() }
        )

        if (celebrate) SafariBadge(a.badgeId, a.badgeLabel, alifbaFont) { celebrate = false }
    }
}

/** The dialog at the top: [lines] with the word being said lit up; tapping it calls [onTap] */
@Composable
internal fun SkyDialog(lines: List<String>, word: Int?, alifbaFont: FontFamily, isTablet: Boolean, tapHint: Boolean, modifier: Modifier, onTap: () -> Unit) {
    Column(
        modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(top = if (isTablet) 78.dp else 62.dp, start = 80.dp, end = 80.dp)
            .widthIn(max = 560.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Color.White)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onTap() }
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Text(skyLitLines(lines, word), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 21.sp, color = activityInk)
        if (tapHint) Text(SafariCopy.TAP, fontFamily = alifbaFont, fontSize = 13.sp, color = activityInk.copy(alpha = 0.6f), textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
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
 * wonder, evenly spaced, gold once that wonder is found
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
internal fun CheckpointBack(isTablet: Boolean, enabled: Boolean, onBack: () -> Unit) {
    Box(
        Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)).padding(start = BACK_EDGE, top = 10.dp)
            .size(if (isTablet) 56.dp else 44.dp).shadow(4.dp, CircleShape).clip(CircleShape).background(if (enabled) Color.White else journeyDisabled)
            .clickable(enabled = enabled, onClickLabel = SafariCopy.BACK) { JourneySounds.play(JourneyEffect.Click); onBack() },
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = SafariCopy.BACK, tint = if (enabled) activityInk else Color.White, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp))
    }
}

/** A white arrow at the panorama's edge: there's more sky that way */
@Composable
private fun Arrow(modifier: Modifier, icon: ImageVector, onClick: () -> Unit) {
    Box(
        modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 12.dp).size(44.dp).shadow(4.dp, CircleShape).clip(CircleShape).background(Color.White)
            .clickable { JourneySounds.play(JourneyEffect.Click); onClick() },
        contentAlignment = Alignment.Center
    ) { Icon(icon, contentDescription = null, tint = activityInk, modifier = Modifier.size(30.dp)) }
}

/** A gold pill at the bottom middle ("Help the caravan"), breathing with [beat] */
@Composable
private fun GoldPill(text: String, alifbaFont: FontFamily, beat: Float, modifier: Modifier, onClick: () -> Unit) {
    Text(
        text, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color.White,
        modifier = modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(bottom = 14.dp).scale(1f + 0.05f * beat)
            .shadow(6.dp, CircleShape).clip(CircleShape).background(safariGold).border(3.dp, Color.White, CircleShape)
            .clickable { JourneySounds.play(JourneyEffect.Click); onClick() }
            .padding(horizontal = 22.dp, vertical = 12.dp)
    )
}

/** Every wonder in its order: a gold star and its title once found, a faint glow and a grey title until then. Tapping a found one opens its card. */
@Composable
private fun MyWonders(a: Sky, found: Set<String>, alifbaFont: FontFamily, isTablet: Boolean, onOpen: (String) -> Unit, onClose: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0x991F2A44)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClose() }, contentAlignment = Alignment.Center) {
        val columns = a.wonders.size.coerceIn(1, 6)
        val rows = (a.wonders.size + columns - 1) / columns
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
                Text(SkyCopy.MY_WONDERS, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = activityInk, modifier = Modifier.weight(1f))
                Box(
                    Modifier.size(32.dp).clip(CircleShape).background(activityInk).clickable(onClickLabel = SafariCopy.CLOSE) { JourneySounds.play(JourneyEffect.Click); onClose() },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.Close, contentDescription = SafariCopy.CLOSE, tint = Color.White, modifier = Modifier.size(18.dp)) }
            }
            Spacer(Modifier.size(10.dp))
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(gap)) {
                a.wonders.chunked(columns).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        row.forEach { w ->
                            val got = w.id in found
                            Column(
                                Modifier.size(cellW, cellH).clip(RoundedCornerShape(14.dp))
                                    .background(if (got) Color.White else Color(0xFFF0EEE8))
                                    .border(if (got) 2.dp else 1.5.dp, if (got) safariGold else Color(0xFFC9C5BC), RoundedCornerShape(14.dp))
                                    .clickable(enabled = got, onClickLabel = w.title) { JourneySounds.play(JourneyEffect.Click); onOpen(w.id) }
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                            ) {
                                AsyncImage(
                                    a.art(if (got) "star_gold" else "glow"), contentDescription = null, contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(minOf(cellH * 0.55f, cellW * 0.7f)).alpha(if (got) 1f else 0.3f)
                                )
                                Text(
                                    w.title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = if (isTablet) 13.sp else 11.sp, lineHeight = if (isTablet) 15.sp else 13.sp,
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
internal fun skyLitLines(lines: List<String>, word: Int?): AnnotatedString = buildAnnotatedString {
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
