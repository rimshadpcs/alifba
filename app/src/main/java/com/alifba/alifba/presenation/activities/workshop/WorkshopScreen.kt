package com.alifba.alifba.presenation.activities.workshop

import android.app.Application
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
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
import com.alifba.alifba.presenation.activities.safari.CardAction
import com.alifba.alifba.presenation.activities.safari.CardBlock
import com.alifba.alifba.presenation.activities.safari.CardTag
import com.alifba.alifba.presenation.activities.safari.CardTheme
import com.alifba.alifba.presenation.activities.safari.FindCard
import com.alifba.alifba.presenation.activities.safari.RoundIcon
import com.alifba.alifba.presenation.activities.safari.SafariBadge
import com.alifba.alifba.presenation.activities.safari.SafariConfirm
import com.alifba.alifba.presenation.activities.safari.SafariCopy
import com.alifba.alifba.presenation.activities.safari.safariGold
import com.alifba.alifba.presenation.activities.safari.trackTouches
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// Muslim discoverers, the Wonder section's workshop: one long city street by a river, panned by hand (or with the
// arrows at its edges). Each discoverer stands on the pavement by their empty plot. Tapping it zooms their mini-game
// out of the plot, with its prompt in the dialog; once won, scaffolding goes up, their building rises from the ground,
// they hop, and their card opens (their story, what we still use today, something to try at home). Finished buildings
// come alive (a light beam, a clock's song, a glider circling...), townsfolk walk between them and boats sail the
// river. Once every building stands, the night tour: night falls, and each name is dragged onto what they built,
// lighting its lanterns; then the outro and the badge. With no tap for a while, the street slides to the nearest empty
// plot and it glows. No mascot (the Activities screens never show it). iOS: WorkshopScreen.swift.

internal object WorkshopCopy {
    fun found(n: Int, of: Int) = "$n / $of discoveries"
    const val MY_DISCOVERERS = "My discoverers"
    const val ADD = "Add to my discoverers"
    const val CLOSE = "Close"
    const val LIGHT_UP = "Light up the city"
    const val DONE = "Done"
    const val LAUNCH = "Launch"
    const val WAIT = "Wait"
    const val LOOK_AGAIN = "Look again: which one stayed freshest?"
    const val STILL_USED = "Still used today"
    const val TRY_AT_HOME = "Try at home"
    const val RESTART_BODY = "All the buildings will be taken down to try again. Your badge is safe."
}

/** The night tour, in turn: night falls with its prompt, each building's question, then the outro */
private enum class Tour { OFF, NIGHT, ASK, OUTRO }

/** The screen's width and height, and the street's width, in pixels */
private data class StreetSize(val w: Float, val h: Float, val cw: Float) {
    val maxPan get() = (cw - w).coerceAtLeast(0f)
}

private val hintLight = Color(0xFFFFE7A3)
private val readingHighlight = Color(0xFFFFE08A)
private val nightBlue = Color(0xFF0E1A3A)
private val lampLight = Color(0xFFFFD27A)
private val lantern = Color(0xFFFFE066)
private val dustBrown = Color(0xFFC9A97E)
private val ink = Color(0xFF2B2B33)

/** Lays its content out [width] by [height] (the whole street) and slides it left by [pan] pixels */
private fun Modifier.street(width: Dp, height: Dp, pan: () -> Float) = layout { measurable, constraints ->
    val placeable = measurable.measure(Constraints.fixed(width.roundToPx(), height.roundToPx()))
    layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(-pan().roundToInt(), 0) }
}

@Composable
fun WorkshopScreen(activityId: String, alifbaFont: FontFamily, isTablet: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { WorkshopStore(context) }
    var workshop by remember(activityId) { mutableStateOf<Workshop?>(null) }
    var failed by remember(activityId) { mutableStateOf(false) }
    var progress by remember(activityId) { mutableStateOf(WorkshopProgress()) }
    var intro by remember { mutableStateOf(false) }
    /** How far along the street the screen is, in pixels */
    val pan = remember { Animatable(0f) }
    var dims by remember { mutableStateOf(StreetSize(1f, 1f, 1f)) }
    var rootOffset by remember { mutableStateOf(Offset.Zero) }
    /** The discoverer whose game is being played */
    var playing by remember { mutableStateOf<String?>(null) }
    /** The game panel zooming out of its plot: where the plot is, where the panel is (both in the root) */
    val zoom = remember { Animatable(0f) }
    var zoomFrom by remember { mutableStateOf<Offset?>(null) }
    var panelRect by remember { mutableStateOf(Rect.Zero) }
    /** The discoverer whose card is open, and whether their building has only just been built */
    var card by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var myDiscoverers by remember { mutableStateOf(false) }
    /** The building going up: the scaffold, the building rising, the dust */
    var raising by remember { mutableStateOf<String?>(null) }
    val scaffold = remember { Animatable(0f) }
    val rise = remember { Animatable(0f) }
    val dust = remember { Animatable(0f) }
    /** A building just finished: a sparkle at its top, and its discoverer hops */
    var justDone by remember { mutableStateOf<String?>(null) }
    val hop = remember { Animatable(0f) }
    val sparkle = remember { Animatable(0f) }
    /** The plot being hinted: it glows */
    var hint by remember { mutableStateOf<String?>(null) }
    /** The last building has just gone up: the night tour starts once its card closes */
    var tourNext by remember { mutableStateOf(false) }
    var tour by remember { mutableStateOf(Tour.OFF) }
    var tourAt by remember { mutableIntStateOf(0) }
    val litIds = remember { mutableStateListOf<String>() }
    val dark = remember { Animatable(0f) }
    val tourJob = remember { arrayOfNulls<Job>(1) }
    /** The right name flying into its building, from where it was let go (screen pixels) */
    var flyName by remember { mutableStateOf<String?>(null) }
    var flyFrom by remember { mutableStateOf(Offset.Zero) }
    val fly = remember { Animatable(0f) }
    var celebrate by remember { mutableStateOf(false) }
    var askRestart by remember { mutableStateOf(false) }
    var lastTouch by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var lastPointer by remember { mutableStateOf<Offset?>(null) }
    val words = remember { mutableStateMapOf<String, WordTimes>() }
    var lit by remember { mutableStateOf<Pair<String, Int>?>(null) }
    /** Seconds since the screen opened, for everything that lives in the city; read only while drawing */
    val time = remember { mutableFloatStateOf(0f) }
    val notes = rememberTextMeasurer()

    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { time.floatValue = (it - start) / 1_000_000_000f }
    }

    LaunchedEffect(activityId) {
        JourneySounds.load(context)
        val loaded = try {
            FirebaseFirestore.getInstance().collection("activities").document(activityId).get().await().data?.let { Workshop.fromFirestore(activityId, it) }
        } catch (e: Exception) {
            Log.w("Workshop", "Couldn't load activities/$activityId", e)
            null
        }
        if (loaded == null) { failed = true; return@LaunchedEffect }
        // Its pictures first, behind the spinner, so the place comes up whole
        ScenePictures.ready(context, loaded.firstPictures)
        progress = store.load(activityId)
        workshop = loaded
        ScenePictures.fetchAhead(context, loaded.laterPictures)
        // The intro, the first time only
        if (!store.introSeen(activityId) && progress.done.isEmpty() && !progress.finaleDone && loaded.introLines.isNotEmpty()) intro = true
    }

    val audio = remember(workshop) { workshop?.let { a -> JourneyAudio(context, scope, a.storagePath, a.version) { a.url(it) } } }
    DisposableEffect(audio) { onDispose { audio?.stop() } }
    // Every clip's word timings, kept beside the clips for offline
    LaunchedEffect(audio) {
        val a = workshop ?: return@LaunchedEffect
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
    LaunchedEffect(intro, workshop) { if (intro) say(workshop?.introClip?.audio) }

    fun save(p: WorkshopProgress) {
        progress = p
        val id = workshop?.id ?: return
        scope.launch { store.save(id, p) }
    }

    /** Where the street is with [d]'s building in the middle of the screen */
    fun centreOn(d: WorkshopDiscoverer) = (d.building.x * dims.cw - dims.w / 2).coerceIn(0f, dims.maxPan)

    /** Slides the street; a finger on it stops the slide without stopping what was waiting for it */
    suspend fun panTo(target: Float, spec: AnimationSpec<Float>) {
        try {
            pan.animateTo(target.coerceIn(0f, dims.maxPan), spec)
        } catch (e: CancellationException) {
            currentCoroutineContext().ensureActive()
        }
    }

    fun openCard(id: String, fresh: Boolean) {
        val d = workshop?.discoverer(id) ?: return
        card = id to fresh
        say(d.clip("story"), d.clip("today"), d.clip("tryTitle"), d.clip("trySteps"), d.clip("trySafety"))
    }

    fun startTour() {
        val a = workshop ?: return
        if (tour != Tour.OFF || progress.finaleDone) return
        hint = null
        litIds.clear()
        tourAt = 0
        tour = Tour.NIGHT
        tourJob[0] = scope.launch {
            // Night falls while the prompt is said; then the first building's question
            coroutineScope {
                launch { dark.animateTo(1f, tween(1500)) }
                sayAndWait(a.finale.clips["prompt"]?.audio)
            }
            tourAt = 0
            tour = Tour.ASK
            say(a.discoverers[0].clip("ask"))
            panTo(centreOn(a.discoverers[0]), tween(600))
        }
    }

    /** The night fades; the lanterns go out once it has */
    fun endNight() {
        scope.launch {
            dark.animateTo(0f, tween(1000))
            if (tour == Tour.OFF) litIds.clear()
        }
    }

    /** Leaving the tour before its outro: nothing is kept, and it starts from the first building next time */
    fun leaveTour() {
        tourJob[0]?.cancel()
        tour = Tour.OFF
        flyName = null
        audio?.stop()
        endNight()
    }

    /** Done after the outro: the tour is kept, and the badge is given the first time */
    fun finishTour() {
        val a = workshop ?: return
        if (tour != Tour.OUTRO) return
        tourJob[0]?.cancel()
        tour = Tour.OFF
        audio?.stop()
        endNight()
        var p = progress.copy(finaleDone = true)
        if (p.badge != a.badgeId && a.badgeId.isNotEmpty()) {
            p = p.copy(badge = a.badgeId)
            celebrate = true
            scope.launch { (context.applicationContext as? Application)?.let { JourneyAchievements(it).award(listOf(a.badgeId), a.title) } }
        }
        save(p)
    }

    /** The right name for this building, flying in from [from] (screen pixels): its lanterns light, then the next */
    fun rightName(from: Offset) {
        val a = workshop ?: return
        if (tour != Tour.ASK || flyName != null) return
        val d = a.discoverers[tourAt]
        flyName = d.name
        flyFrom = from
        tourJob[0] = scope.launch {
            fly.snapTo(0f)
            fly.animateTo(1f, tween(350))
            flyName = null
            litIds += d.id
            JourneySounds.play(JourneyEffect.Twinkle)
            delay(700)
            val next = tourAt + 1
            if (next < a.discoverers.size) {
                tourAt = next
                say(a.discoverers[next].clip("ask"))
                panTo(centreOn(a.discoverers[next]), tween(600))
            } else {
                // The outro: the whole city glows, and the street slides slowly to its middle
                tour = Tour.OUTRO
                litIds.clear()
                litIds.addAll(a.discoverers.map { it.id })
                say(a.finale.clips["outro"]?.audio)
                panTo(dims.cw / 2 - dims.w / 2, tween(2500))
            }
        }
    }

    fun closeCard() {
        card = null
        audio?.stop()
        if (tourNext) {
            tourNext = false
            scope.launch {
                delay(600)
                if (card == null && playing == null && tour == Tour.OFF) startTour()
            }
        }
    }

    /** A discoverer tapped: one whose building stands opens their card; one with an empty plot zooms out their game */
    fun tapDiscoverer(id: String) {
        val d = workshop?.discoverer(id) ?: return
        if (tour != Tour.OFF || raising != null) return
        lastTouch = System.currentTimeMillis()
        hint = null
        JourneySounds.play(JourneyEffect.Click)
        if (id in progress.done) { openCard(id, fresh = false); return }
        zoomFrom = rootOffset + Offset(d.building.x * dims.cw - pan.value, 0.72f * dims.h)
        playing = id
        scope.launch { zoom.snapTo(0f); zoom.animateTo(1f, tween(350)) }
        say(d.clip("prompt"))
    }

    fun closeGame() {
        playing = null
        audio?.stop()
    }

    /** The game won: a moment for its success to show, then the building goes up, the discoverer hops, and the card opens */
    fun finished(id: String) {
        val a = workshop ?: return
        val d = a.discoverer(id) ?: return
        scope.launch {
            delay(700)
            if (playing != id) return@launch
            playing = null
            hint = null
            audio?.stop()
            raising = id
            scaffold.snapTo(0f); rise.snapTo(0f); dust.snapTo(0f)
            // The plot into view, if it isn't
            val bx = d.building.x * dims.cw
            if (bx - 0.24f * dims.h < pan.value || bx + 0.24f * dims.h > pan.value + dims.w) panTo(centreOn(d), tween(500, easing = FastOutSlowInEasing))
            scaffold.animateTo(1f, tween(200))
            coroutineScope {
                launch { rise.animateTo(1f, tween(1200)) }
                launch { dust.animateTo(1f, tween(1200)) }
            }
            // Built: it's kept, its discoverer hops and a sparkle bursts, while the scaffold and the plot fade
            val p = progress.copy(done = progress.done + id)
            save(p)
            if (a.discoverers.all { it.id in p.done } && !p.finaleDone) tourNext = true
            justDone = id
            JourneySounds.play(JourneyEffect.Twinkle)
            launch { sparkle.snapTo(0f); sparkle.animateTo(1f, tween(800)) }
            launch { repeat(2) { hop.animateTo(1f, tween(130)); hop.animateTo(0f, tween(130)) } }
            scaffold.animateTo(0f, tween(300))
            raising = null
            openCard(id, fresh = true)
        }
    }

    // After a quiet spell, the street slides to the nearest empty plot and it glows
    LaunchedEffect(workshop) {
        while (true) {
            delay(1000)
            val a = workshop ?: continue
            val quiet = System.currentTimeMillis() - lastTouch >= a.hintAfterSeconds * 1000L
            val overlay = intro || playing != null || card != null || myDiscoverers || tour != Tour.OFF || celebrate || askRestart || raising != null
            if (!quiet || hint != null || overlay) continue
            val middle = pan.value + dims.w / 2
            val d = a.discoverers.filter { it.id !in progress.done }.minByOrNull { abs(it.building.x * dims.cw - middle) } ?: continue
            hint = d.id
            scope.launch { panTo(centreOn(d), tween(500, easing = FastOutSlowInEasing)) }
        }
    }

    BackHandler {
        when {
            celebrate -> Unit
            askRestart -> askRestart = false
            card != null -> closeCard()
            playing != null -> closeGame()
            tour == Tour.OUTRO -> finishTour()
            tour != Tour.OFF -> leaveTour()
            myDiscoverers -> myDiscoverers = false
            else -> onClose()
        }
    }

    Box(
        Modifier.fillMaxSize().background(Color(0xFFCFE6F5)).onGloballyPositioned { rootOffset = it.boundsInRoot().topLeft }.pointerInput(Unit) {
            // Any touch puts the hint away and starts its wait again
            trackTouches { lastPointer = it; lastTouch = System.currentTimeMillis(); hint = null }
        }
    ) {
        val a = workshop
        if (a == null) {
            if (failed) Text(SafariCopy.UNAVAILABLE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = activityInk, modifier = Modifier.align(Alignment.Center))
            else CircularProgressIndicator(color = activityInk, modifier = Modifier.align(Alignment.Center))
            CloseButton(isTablet = isTablet, onClose = onClose, modifier = Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp))
            return@Box
        }
        val beat by rememberInfiniteTransition(label = "wsBeat").animateFloat(0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "wsBeatT")
        val allBuilt = a.discoverers.all { it.id in progress.done }
        val busy = intro || playing != null || card != null || myDiscoverers || tour != Tour.OFF || celebrate || askRestart || raising != null

        // ---- the street ----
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
            val W = maxWidth
            val H = maxHeight
            val u = H
            val cityW = H * a.cityAspect
            val wpx = constraints.maxWidth.toFloat()
            val hpx = constraints.maxHeight.toFloat()
            val cwpx = hpx * a.cityAspect
            LaunchedEffect(wpx, hpx, cwpx) {
                dims = StreetSize(wpx, hpx, cwpx)
                pan.updateBounds(0f, dims.maxPan)
                if (pan.value > dims.maxPan) pan.snapTo(dims.maxPan)
            }
            val panNow = pan.value
            /** On screen, or near enough to be drawn */
            fun seen(d: WorkshopDiscoverer) = (d.building.x * cwpx - panNow).let { it > -0.8f * hpx && it < wpx + 0.8f * hpx }
            val shown = a.discoverers.withIndex().filter { seen(it.value) }
            val doneCount = a.discoverers.count { it.id in progress.done }
            val bw = u * 0.48f
            val bh = u * 0.56f
            val btop = u * 0.81f - bh

            Box(Modifier.fillMaxSize().street(cityW, H) { pan.value }) {
                AsyncImage(a.url(a.cityScene), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
                // Boats on the river: one once three buildings stand, a second (half a crossing behind) once seven do
                val boats = (if (doneCount >= 3) 1 else 0) + (if (doneCount >= 7) 1 else 0)
                for (k in 0 until boats) {
                    val boatH = u * 0.07f
                    val boatW = boatH * 2
                    AsyncImage(
                        a.art("boat"), contentDescription = null, contentScale = ContentScale.Fit, alignment = Alignment.BottomCenter,
                        modifier = Modifier.offset(0.dp, u * 0.60f - boatH).size(boatW, boatH).graphicsLayer {
                            val p = (time.floatValue / 90f + k * 0.5f) % 1f
                            translationX = p * (cwpx + boatW.toPx()) - boatW.toPx()
                        }
                    )
                }
                // The plots and buildings, each with its life
                shown.forEach { (i, d) ->
                    val bx = cityW * d.building.x
                    val built = d.id in progress.done
                    val rising = raising == d.id
                    if (hint == d.id) Box(
                        Modifier.offset(bx - u * 0.26675f, u * 0.795f - u * 0.26675f).size(u * 0.5335f).scale(0.9f + 0.25f * beat).alpha(0.55f).background(hintLight, CircleShape)
                    )
                    if (built && d.building.life == "windows") WindowsGlow(bx, btop, bw, bh, time)
                    // The plot, fading with the scaffold once the building has risen
                    if (!built || rising) AsyncImage(
                        a.art("plot"), contentDescription = null, contentScale = ContentScale.Fit, alignment = Alignment.BottomCenter,
                        modifier = Modifier.offset(bx - u * 0.23f, u * 0.62f).size(u * 0.46f, u * 0.20f).alpha(if (rising && rise.value >= 1f) scaffold.value else 1f)
                    )
                    if (built || rising) AsyncImage(
                        a.art(d.building.art), contentDescription = null, contentScale = ContentScale.Fit, alignment = Alignment.BottomCenter,
                        modifier = Modifier.offset(bx - bw / 2, btop).size(bw, bh).drawWithContent {
                            // Rising: shown from the bottom up
                            val k = if (rising && !built) rise.value else 1f
                            clipRect(top = size.height * (1f - k)) { this@drawWithContent.drawContent() }
                        }
                    )
                    if (rising && scaffold.value > 0f) AsyncImage(
                        a.art("scaffold"), contentDescription = null, contentScale = ContentScale.Fit, alignment = Alignment.BottomCenter,
                        modifier = Modifier.offset(bx - u * 0.25f, u * 0.81f - u * 0.58f).size(u * 0.50f, u * 0.58f).alpha(scaffold.value)
                    )
                    if (built) BuildingLife(d.building.life, i, bx, btop, bw, bh, u, time, a::art, notes)
                    // Dust bursting at its base as it rises
                    if (rising && dust.value > 0f && dust.value < 1f) Canvas(Modifier.offset(bx - bw / 2, btop).size(bw, bh)) {
                        val t = dust.value
                        val up = u.toPx()
                        for (k in 0 until 4) {
                            val c = Offset(size.width / 2 + (-1.5f + k) * 0.13f * up, size.height)
                            drawCircle(dustBrown.copy(alpha = 0.75f * (1 - t)), (0.05f + 0.07f * t) * up / 2, c)
                        }
                    }
                    // Just finished: a gold sparkle bursts at its top
                    val st = sparkle.value
                    if (justDone == d.id && st > 0f && st < 1f) for (k in 0 until 8) {
                        val ang = k * PI.toFloat() / 4f
                        val r = u * 0.14f * st
                        Icon(
                            Icons.Rounded.Star, contentDescription = null, tint = safariGold,
                            modifier = Modifier.offset(bx + r * cos(ang) - 11.dp, u * 0.27f + r * sin(ang) - 11.dp).size(22.dp).alpha(1f - st)
                        )
                    }
                }
                // Townsfolk walking the pavement between the first and last buildings standing
                val builtXs = a.discoverers.filter { it.id in progress.done }.map { it.building.x * cwpx }
                val walkers = minOf(builtXs.size, 6)
                if (walkers > 0) {
                    var lo = builtXs.min()
                    var hi = builtXs.max()
                    if (hi - lo < 1f) { lo -= 0.4f * hpx; hi += 0.4f * hpx }
                    val span = hi - lo
                    for (k in 0 until walkers) {
                        val s = u * 0.10f
                        AsyncImage(
                            a.art("townsfolk_${k % 3 + 1}"), contentDescription = null, contentScale = ContentScale.Fit, alignment = Alignment.BottomCenter,
                            modifier = Modifier.offset(0.dp, u * 0.92f - s).size(s).graphicsLayer {
                                val t = time.floatValue
                                val p = (t * 0.08f * hpx + 2 * span * ((k * 0.37f) % 1f)) % (2 * span)
                                val right = p < span
                                val x = if (right) lo + p else hi - (p - span)
                                translationX = x - s.toPx() / 2
                                translationY = sin(2 * PI.toFloat() * t / 0.5f + k) * 0.006f * hpx
                                scaleX = if (right) 1f else -1f
                                val onScreen = x - pan.value
                                alpha = if (onScreen > -s.toPx() && onScreen < wpx + s.toPx()) 1f else 0f
                            }
                        )
                    }
                }
                // The discoverers on the pavement, each with their plot or building one thing to tap
                shown.forEach { (i, d) ->
                    val bx = cityW * d.building.x
                    val built = d.id in progress.done
                    val cw = u * 0.15f
                    val ch = u * 0.26f
                    val hopping = justDone == d.id
                    AsyncImage(
                        a.art(d.sprite), contentDescription = null, contentScale = ContentScale.Fit, alignment = Alignment.BottomCenter,
                        modifier = Modifier.offset(bx - u * 0.17f - cw / 2, u * 0.97f - ch).size(cw, ch).graphicsLayer {
                            val t = time.floatValue
                            // Swaying gently; once built, a quick wave now and then
                            val local = (t + i * 0.9f) % 7f
                            val wave = if (built && local < 0.8f) 6f * sin(local / 0.8f * 4 * PI.toFloat()) else 0f
                            transformOrigin = TransformOrigin(0.5f, 1f)
                            rotationZ = 2f * sin(2 * PI.toFloat() * t / 3.2f + i * 0.7f) + wave
                            translationY = if (hopping) -0.12f * ch.toPx() * hop.value else 0f
                        }
                    )
                    val top = if (built) u * 0.25f else u * 0.62f
                    Box(
                        Modifier.offset(bx - u * 0.245f, top).size(u * 0.485f, u * 0.97f - top)
                            .semantics(mergeDescendants = true) { contentDescription = d.name }
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClickLabel = d.name) { tapDiscoverer(d.id) }
                    )
                    if (hint == d.id) TapHand(Modifier.offset(bx + u * 0.1f - 26.dp, u * 0.78f - 26.dp))
                }
            }

            // ---- night, its stars, and the lanterns lit ----
            if (dark.value > 0f) {
                val bright = if (tour == Tour.OUTRO) 1.4f else 1f
                Canvas(Modifier.fillMaxSize()) {
                    drawRect(nightBlue.copy(alpha = 0.55f * dark.value))
                    val t = time.floatValue
                    for (k in 0 until 30) {
                        val c = Offset(((k * 0.618034f) % 1f) * size.width, ((k * 0.381966f + (k % 3) * 0.13f) % 1f) * 0.40f * size.height)
                        val twinkle = (0.5f + 0.5f * sin(t * 2f + k)) * dark.value
                        drawCircle(Color.White.copy(alpha = twinkle), (1.5f + (k % 5) * 0.5f) * bright * density, c)
                    }
                }
                // Above the night, fading with it: the lanterns lit, and the building being asked about
                Box(Modifier.fillMaxSize().street(cityW, H) { pan.value }.alpha(dark.value)) {
                    shown.forEach { (_, d) ->
                        val bx = cityW * d.building.x
                        if (d.id in litIds) Canvas(Modifier.offset(bx - bw / 2, btop).size(bw, bh)) {
                            val r = size.maxDimension * 0.6f
                            drawCircle(Brush.radialGradient(listOf(lampLight.copy(alpha = 0.55f), lampLight.copy(alpha = 0f)), center, r), r, center)
                            for (k in 1..3) {
                                val dot = Offset(size.width * 0.25f * k, 0f)
                                drawCircle(lantern.copy(alpha = 0.3f), 0.018f * u.toPx(), dot)
                                drawCircle(lantern, 0.009f * u.toPx(), dot)
                            }
                        }
                        // The building being asked about: a soft white outline, breathing once a second
                        if (tour == Tour.ASK && a.discoverers.getOrNull(tourAt)?.id == d.id) Box(
                            Modifier.offset(bx - bw / 2, btop).size(bw, bh).graphicsLayer { alpha = 0.45f + 0.35f * sin(2 * PI.toFloat() * time.floatValue) }
                                .border(3.dp, Color.White, RoundedCornerShape(14.dp))
                        )
                    }
                }
            }

            // ---- the arrows at the edges, while there's more street that way ----
            if (panNow > 1f) Arrow(Modifier.align(Alignment.CenterStart), Icons.AutoMirrored.Rounded.KeyboardArrowLeft) {
                scope.launch { panTo(pan.value - 0.8f * wpx, tween(450)) }
            }
            if (panNow < dims.maxPan - 1f) Arrow(Modifier.align(Alignment.CenterEnd), Icons.AutoMirrored.Rounded.KeyboardArrowRight) {
                scope.launch { panTo(pan.value + 0.8f * wpx, tween(450)) }
            }

            // ---- the night tour's three names, and the right one flying in ----
            val pw = minOf(W * 0.28f, 230.dp)
            if (tour == Tour.ASK && flyName == null) {
                val n = a.discoverers.size
                val right = a.discoverers[tourAt]
                val wrong = listOf(1, 2).map { a.discoverers[(tourAt + it) % n] }.filter { it.id != right.id }.distinctBy { it.id }
                val names = wrong.toMutableList().apply { add((tourAt % 3).coerceAtMost(size), right) }
                val gap = 14.dp
                val shakes = remember(tourAt) { List(3) { Animatable(0f) } }
                names.forEachIndexed { j, d ->
                    val cx = W / 2 + (pw + gap) * (j - (names.size - 1) / 2f)
                    val cy = H - 56.dp
                    key(tourAt, d.id) {
                        val isRight = d.id == right.id
                        DragPiece(cx, cy, pw, 46.dp,
                            onTap = {
                                if (isRight) rightName(Offset(cx.value / W.value * wpx, cy.value / H.value * hpx))
                                else {
                                    JourneySounds.play(JourneyEffect.Thud)
                                    scope.launch { for (v in listOf(-1f, 1f, -0.7f, 0.5f, 0f)) shakes[j].animateTo(v, tween(60)) }
                                }
                            },
                            onDrop = { c ->
                                val m = 0.05f * hpx
                                fun onBuilding(o: WorkshopDiscoverer): Boolean {
                                    val ox = o.building.x * cwpx - pan.value
                                    return c.x >= ox - 0.24f * hpx - m && c.x <= ox + 0.24f * hpx + m && c.y >= 0.25f * hpx - m && c.y <= 0.81f * hpx + m
                                }
                                when {
                                    !onBuilding(right) -> false
                                    isRight -> { rightName(c); true }
                                    // The wrong name on the building: the soft "not this one"; anywhere else, it just goes back
                                    else -> { JourneySounds.play(JourneyEffect.Thud); false }
                                }
                            }
                        ) { NamePill(d.name, alifbaFont, Modifier.graphicsLayer { translationX = shakes[j].value * 8.dp.toPx() }) }
                    }
                }
            }
            flyName?.let { name ->
                a.discoverers.getOrNull(tourAt)?.let { d ->
                    val to = Offset(d.building.x * cwpx - panNow, 0.53f * hpx)
                    val k = fly.value
                    val at = flyFrom + (to - flyFrom) * k
                    Box(
                        Modifier.offset(W * (at.x / wpx) - pw / 2, H * (at.y / hpx) - 23.dp).size(pw, 46.dp).graphicsLayer { scaleX = 1f - 0.5f * k; scaleY = 1f - 0.5f * k; alpha = 1f - k }
                    ) { NamePill(name, alifbaFont, Modifier) }
                }
            }
        }

        // ---- the bars ----
        // Top right: start again, how many discoveries, and close
        Row(Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(top = 10.dp, end = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundIcon(isTablet, SafariCopy.RESTART, { Icon(Icons.Rounded.Replay, null, tint = activityInk, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)) }) {
                lastTouch = System.currentTimeMillis()
                askRestart = true
            }
            Spacer(Modifier.width(10.dp))
            Text(
                WorkshopCopy.found(progress.done.count { id -> a.discoverers.any { it.id == id } }, a.discoverers.size), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                color = Color.White, maxLines = 1, modifier = Modifier.shadow(3.dp, CircleShape).background(safariGold, CircleShape).padding(horizontal = 14.dp, vertical = 7.dp)
            )
            Spacer(Modifier.width(10.dp))
            CloseButton(isTablet = isTablet, onClose = { audio?.stop(); onClose() })
        }
        // Leaving the night tour before its outro
        if (tour == Tour.NIGHT || tour == Tour.ASK) Box(
            Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(top = if (isTablet) 76.dp else 64.dp, end = 16.dp)
                .size(36.dp).shadow(3.dp, CircleShape).clip(CircleShape).background(activityInk)
                .clickable(onClickLabel = SafariCopy.CLOSE) { JourneySounds.play(JourneyEffect.Click); leaveTour() },
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Rounded.Close, contentDescription = SafariCopy.CLOSE, tint = Color.White, modifier = Modifier.size(20.dp)) }
        // Bottom right: my discoverers (dimmed during the tour)
        Row(
            Modifier.align(Alignment.BottomEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(end = 16.dp, bottom = 12.dp).alpha(if (tour == Tour.OFF) 1f else 0.5f)
                .shadow(4.dp, CircleShape).clip(CircleShape).background(Color.White)
                .clickable(enabled = tour == Tour.OFF, onClickLabel = WorkshopCopy.MY_DISCOVERERS) { JourneySounds.play(JourneyEffect.Click); lastTouch = System.currentTimeMillis(); myDiscoverers = true }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.CollectionsBookmark, null, tint = safariGold, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(6.dp))
            Text(WorkshopCopy.MY_DISCOVERERS, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = activityInk)
        }
        // Every building standing, the tour not done yet: the way to it
        if (allBuilt && !progress.finaleDone && !busy) GoldPill(WorkshopCopy.LIGHT_UP, alifbaFont, beat, Modifier.align(Alignment.BottomCenter)) {
            audio?.stop()
            startTour()
        }
        // The outro's Done
        if (tour == Tour.OUTRO) GoldPill(WorkshopCopy.DONE, alifbaFont, 0f, Modifier.align(Alignment.BottomCenter)) { finishTour() }

        // ---- a discoverer's game, in a panel under the dialog, zooming out of their plot ----
        playing?.let { id ->
            a.discoverer(id)?.let { d ->
                Box(Modifier.fillMaxSize().alpha(zoom.value).background(Color(0x661F2A44)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {})
                Box(
                    Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp, top = if (isTablet) 150.dp else 120.dp)
                        .widthIn(max = 820.dp).fillMaxSize()
                        .onGloballyPositioned { panelRect = it.boundsInRoot() }
                        .graphicsLayer {
                            val k = zoom.value
                            scaleX = 0.25f + 0.75f * k
                            scaleY = 0.25f + 0.75f * k
                            alpha = k
                            val from = zoomFrom
                            transformOrigin = if (from != null && panelRect.width > 0f && panelRect.height > 0f)
                                TransformOrigin((from.x - panelRect.left) / panelRect.width, (from.y - panelRect.top) / panelRect.height)
                            else TransformOrigin.Center
                        }
                        .shadow(12.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Color(0xFFFFFBF2)).border(3.dp, safariGold, RoundedCornerShape(26.dp))
                ) {
                    key(id) { WorkshopGame(d, a::art, alifbaFont) { finished(id) } }
                    Box(
                        Modifier.align(Alignment.TopEnd).padding(10.dp).size(36.dp).clip(CircleShape).background(activityInk)
                            .clickable(onClickLabel = SafariCopy.CLOSE) { JourneySounds.play(JourneyEffect.Click); closeGame() },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Close, contentDescription = SafariCopy.CLOSE, tint = Color.White, modifier = Modifier.size(20.dp)) }
                }
            }
        }

        // ---- the dialog: the intro, a game's prompt, or the night tour's words ----
        val playingOne = playing?.let { a.discoverer(it) }
        val asked = a.discoverers.getOrNull(tourAt)
        val dialog: Pair<List<String>, String?>? = when {
            intro -> a.introLines to a.introClip?.audio
            playingOne != null -> listOf(playingOne.interaction.prompt) to playingOne.clip("prompt")
            tour == Tour.NIGHT -> listOf(a.finale.prompt) to a.finale.clips["prompt"]?.audio
            tour == Tour.ASK && asked != null -> listOf(asked.building.ask) to asked.clip("ask")
            tour == Tour.OUTRO -> listOf(a.finale.outro) to a.finale.clips["outro"]?.audio
            else -> null
        }
        dialog?.let { (lines, clip) ->
            Column(
                Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.safeDrawing).padding(top = if (isTablet) 78.dp else 62.dp, start = 80.dp, end = 80.dp)
                    .widthIn(max = 560.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Color.White)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        when {
                            intro -> { intro = false; audio?.stop(); store.markIntroSeen(a.id); lastTouch = System.currentTimeMillis() }
                            // Tapping a prompt or a question says it again
                            playingOne != null -> say(playingOne.clip("prompt"))
                            tour == Tour.ASK && asked != null -> say(asked.clip("ask"))
                        }
                    }
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(litLines(lines, litWord(clip)), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 21.sp, color = activityInk)
                if (intro) Text(SafariCopy.TAP, fontFamily = alifbaFont, fontSize = 13.sp, color = activityInk.copy(alpha = 0.6f), textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
            }
        }

        // ---- my discoverers: everyone, grey until their building stands ----
        if (myDiscoverers) MyDiscoverers(a, progress.done, alifbaFont, isTablet, onOpen = { id -> myDiscoverers = false; openCard(id, fresh = false) }) { myDiscoverers = false }

        // ---- a discoverer's card ----
        card?.let { (id, fresh) ->
            a.discoverer(id)?.let { d ->
                FindCard(
                    theme = CardTheme.WORKSHOP, title = d.name,
                    tags = listOfNotNull(
                        d.nameAr.takeIf { it.isNotBlank() }?.let { CardTag(it, Icons.Rounded.Translate) },
                        CardTag(listOf(d.place, d.years).filter { it.isNotBlank() }.joinToString(", "), Icons.Rounded.Place)
                    ),
                    blocks = listOf(
                        CardBlock.Read(d.story, d.clip("story").orEmpty()),
                        CardBlock.Tip(WorkshopCopy.STILL_USED, d.todayWeUse, d.clip("today").orEmpty()),
                        CardBlock.Steps(
                            d.tryAtHome.title, d.tryAtHome.steps, d.tryAtHome.safety,
                            listOfNotNull(d.clip("tryTitle"), d.clip("trySteps"), d.clip("trySafety")), WorkshopCopy.TRY_AT_HOME
                        )
                    ),
                    alifbaFont = alifbaFont, from = lastPointer, progress = { audio?.progress() }, play = { clips -> say(*clips.toTypedArray()) },
                    action = if (fresh) CardAction(WorkshopCopy.ADD, Icons.Rounded.CollectionsBookmark) { closeCard() }
                        else CardAction(WorkshopCopy.CLOSE, Icons.Rounded.Close) { closeCard() },
                    onClose = { closeCard() }
                ) { m -> AsyncImage(a.art(d.sprite), contentDescription = null, contentScale = ContentScale.Fit, modifier = m) }
            }
        }

        // Start again: every building comes down, back to the street's start, and the intro plays again; the badge stays
        if (askRestart) SafariConfirm(alifbaFont, onKeep = { askRestart = false }, body = WorkshopCopy.RESTART_BODY, icon = Icons.Rounded.Replay, theme = CardTheme.WORKSHOP) {
            askRestart = false
            audio?.stop()
            tourJob[0]?.cancel()
            card = null; playing = null; myDiscoverers = false; hint = null; justDone = null; tourNext = false; tour = Tour.OFF; flyName = null
            litIds.clear()
            scope.launch { dark.snapTo(0f); pan.snapTo(0f) }
            save(progress.copy(done = emptySet(), finaleDone = false))
            lastTouch = System.currentTimeMillis()
            if (a.introLines.isNotEmpty()) intro = true
        }

        if (celebrate) SafariBadge(a.badgeId, a.badgeLabel, alifbaFont) { celebrate = false }
    }
}

/** A white arrow at the street's edge: there's more street that way */
@Composable
private fun Arrow(modifier: Modifier, icon: ImageVector, onClick: () -> Unit) {
    Box(
        modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 12.dp).size(44.dp).shadow(4.dp, CircleShape).clip(CircleShape).background(Color.White)
            .clickable { JourneySounds.play(JourneyEffect.Click); onClick() },
        contentAlignment = Alignment.Center
    ) { Icon(icon, contentDescription = null, tint = activityInk, modifier = Modifier.size(30.dp)) }
}

/** A gold pill at the bottom middle ("Light up the city", "Done"), breathing with [beat] */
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

/** A name to drag onto a building in the night tour */
@Composable
private fun NamePill(name: String, alifbaFont: FontFamily, modifier: Modifier) {
    Box(
        modifier.fillMaxSize().shadow(4.dp, CircleShape).clip(CircleShape).background(Color.White).padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) { Text(name, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 17.sp, color = activityInk, textAlign = TextAlign.Center, maxLines = 2) }
}

/** The House of Wisdom's warm windows: a glow behind it, 1.2 times its size, breathing */
@Composable
private fun WindowsGlow(cx: Dp, top: Dp, bw: Dp, bh: Dp, time: FloatState) {
    Canvas(Modifier.offset(cx - bw * 0.6f, top - bh * 0.1f).size(bw * 1.2f, bh * 1.2f)) {
        val a = 0.325f + 0.125f * sin(2 * PI.toFloat() * time.floatValue / 3f)
        val r = size.maxDimension / 2
        drawCircle(Brush.radialGradient(listOf(lampLight.copy(alpha = a), lampLight.copy(alpha = 0f)), center, r), r, center)
    }
}

/**
 * What a finished building does, over it: [cx] is its middle, [top] its top, [bw] by [bh] its box; places are shares of
 * that box. [time] runs in seconds. The windows' glow is drawn behind the building (WindowsGlow).
 */
@Composable
private fun BuildingLife(life: String, index: Int, cx: Dp, top: Dp, bw: Dp, bh: Dp, u: Dp, time: FloatState, art: (String) -> String, notes: TextMeasurer) {
    when (life) {
        "windows" -> Unit
        // Two students walking out of the door and back: the first to the left, the second to the right
        "students" -> for (k in 0..1) {
            val s = u * 0.08f
            AsyncImage(
                art("townsfolk_${k + 1}"), contentDescription = null, contentScale = ContentScale.Fit, alignment = Alignment.BottomCenter,
                modifier = Modifier.offset(cx - s / 2, top + bh - s).size(s).graphicsLayer {
                    val p = (time.floatValue / 6f + k * 0.5f) % 1f
                    val out = p < 0.5f
                    val dir = if (k == 0) -1f else 1f
                    translationX = dir * 0.25f * u.toPx() * (if (out) p * 2 else 2 - p * 2)
                    scaleX = if ((dir > 0) == out) 1f else -1f
                }
            )
        }
        // Every 14 s a camel walks up to the door, waits, and fades
        "caravan" -> {
            val s = u * 0.12f
            AsyncImage(
                art("camel"), contentDescription = null, contentScale = ContentScale.Fit, alignment = Alignment.BottomCenter,
                modifier = Modifier.offset(cx - s * 0.6f, u * 0.81f - s).size(s * 1.2f, s).graphicsLayer {
                    val local = (time.floatValue + index) % 14f
                    translationX = if (local < 3f) -0.6f * u.toPx() * (1 - local / 3f) else 0f
                    alpha = when { local < 4f -> 1f; local < 4.5f -> (4.5f - local) / 0.5f; else -> 0f }
                }
            )
        }
        else -> Canvas(Modifier.offset(cx - bw / 2, top).size(bw, bh)) { drawLife(life, index, time.floatValue, u.toPx(), notes) }
    }
}

private fun DrawScope.drawLife(life: String, index: Int, t: Float, u: Float, notes: TextMeasurer) {
    val w = size.width
    val h = size.height
    val tau = 2 * PI.toFloat()
    when (life) {
        // A soft beam of light from its window, widening to the right
        "beam" -> {
            val p = Offset(0.5f * w, 0.25f * h)
            val a = 0.4f + 0.15f * sin(tau * t / 2.4f)
            val beam = Path().apply { moveTo(p.x, p.y); lineTo(p.x + 0.35f * u, p.y - 0.07f * u); lineTo(p.x + 0.35f * u, p.y + 0.07f * u); close() }
            drawPath(beam, Brush.horizontalGradient(listOf(Color(0xFFFFF1A0).copy(alpha = a), Color(0xFFFFF1A0).copy(alpha = 0f)), startX = p.x, endX = p.x + 0.35f * u))
        }
        // Every 6 s the clock sings: a note rises and fades
        "clock-bird" -> {
            val local = (t + index * 0.5f) % 6f
            if (local < 1.5f) {
                val p = local / 1.5f
                drawText(notes, "♪", Offset(0.5f * w - 0.02f * u, 0.05f * h - 0.04f * u - 0.08f * u * p), TextStyle(fontSize = (0.04f * u).toSp(), color = ink.copy(alpha = 1f - p)))
            }
        }
        // A little white glider circling above it
        "glider" -> {
            val ang = tau * t / 7f + index
            val c = Offset(0.5f * w + 0.35f * w * cos(ang), -0.15f * h + 0.08f * h * sin(ang))
            val d = if (-sin(ang) >= 0f) 1f else -1f
            val half = 0.035f * u
            val body = Path().apply {
                moveTo(c.x + half * d, c.y)
                lineTo(c.x - half * d, c.y - 0.014f * u)
                lineTo(c.x - half * d * 0.6f, c.y)
                lineTo(c.x - half * d, c.y + 0.014f * u)
                close()
            }
            drawPath(body, Color.White)
            drawPath(body, ink, style = Stroke(1.dp.toPx()))
        }
        // White steam puffing from its chimney
        "steam" -> for (n in 0 until 3) {
            val p = ((t % 0.9f) + n * 0.9f) / 2.7f
            drawCircle(Color.White.copy(alpha = 0.8f * (1 - p)), (0.025f + 0.035f * p) * u / 2, Offset(0.65f * w, 0.08f * h - 0.12f * u * p))
        }
        // A green flag waving on its pole
        "flag" -> {
            val base = Offset(0.5f * w, 0f)
            val tip = base - Offset(0f, 0.08f * u)
            drawLine(ink, base, tip, strokeWidth = 0.006f * u, cap = StrokeCap.Round)
            val fw = 0.05f * u
            val fh = 0.03f * u
            val steps = 8
            fun wave(s: Int) = sin(tau * t / 1.2f - s * 0.5f) * 0.006f * u * (s.toFloat() / steps)
            val flag = Path()
            for (s in 0..steps) {
                val x = tip.x + fw * s / steps
                if (s == 0) flag.moveTo(x, tip.y + wave(s)) else flag.lineTo(x, tip.y + wave(s))
            }
            for (s in steps downTo 0) flag.lineTo(tip.x + fw * s / steps, tip.y + fh + wave(s))
            flag.close()
            drawPath(flag, Color(0xFF3FA66B))
        }
        // Four little herb bushes along its base, swaying
        "herbs" -> for (k in 0 until 4) {
            val x = (0.1f + 0.8f * k / 3f) * w
            val r = 0.025f * u
            rotate(5f * sin(2f * t + k), Offset(x, h)) {
                drawCircle(Color(0xFF5BAA5B), r, Offset(x, h - r))
                drawCircle(ink, r, Offset(x, h - r), style = Stroke(1.dp.toPx()))
            }
        }
        // The observatory's telescope slit, sweeping the sky
        "dome" -> {
            val p = Offset(0.5f * w, 0.12f * h)
            val a = (-90f + 20f * sin(tau * t / 4f)) * PI.toFloat() / 180f
            drawLine(Color(0xFF1F2A44), p, p + Offset(cos(a), sin(a)) * (0.06f * u), strokeWidth = 0.012f * u, cap = StrokeCap.Round)
        }
        // A brass astrolabe ring turning on its wall
        "astrolabe" -> {
            val c = Offset(0.82f * w, 0.30f * h)
            val r = 0.04f * u
            val brass = Color(0xFFD9A441)
            drawCircle(brass, r, c, style = Stroke(0.008f * u))
            val turn = tau * t / 8f
            for (k in 0 until 4) {
                val a = turn + k * PI.toFloat() / 2f
                drawLine(brass, c, c + Offset(cos(a), sin(a)) * r, strokeWidth = 0.005f * u)
            }
        }
    }
}

/** Every discoverer in their order: their picture and name once their building stands, a grey picture until then. Tapping a finished one opens their card. */
@Composable
private fun MyDiscoverers(a: Workshop, done: Set<String>, alifbaFont: FontFamily, isTablet: Boolean, onOpen: (String) -> Unit, onClose: () -> Unit) {
    val grey = remember { ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0x991F2A44)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClose() }, contentAlignment = Alignment.Center) {
        val columns = a.discoverers.size.coerceIn(1, 6)
        val rows = (a.discoverers.size + columns - 1) / columns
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
                Text(WorkshopCopy.MY_DISCOVERERS, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = activityInk, modifier = Modifier.weight(1f))
                Box(
                    Modifier.size(32.dp).clip(CircleShape).background(activityInk).clickable(onClickLabel = SafariCopy.CLOSE) { JourneySounds.play(JourneyEffect.Click); onClose() },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.Close, contentDescription = SafariCopy.CLOSE, tint = Color.White, modifier = Modifier.size(18.dp)) }
            }
            Spacer(Modifier.size(10.dp))
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(gap)) {
                a.discoverers.chunked(columns).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        row.forEach { d ->
                            val got = d.id in done
                            Column(
                                Modifier.size(cellW, cellH).clip(RoundedCornerShape(14.dp))
                                    .background(if (got) Color.White else Color(0xFFF0EEE8))
                                    .border(if (got) 2.dp else 1.5.dp, if (got) safariGold else Color(0xFFC9C5BC), RoundedCornerShape(14.dp))
                                    .clickable(enabled = got, onClickLabel = d.name) { JourneySounds.play(JourneyEffect.Click); onOpen(d.id) }
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                            ) {
                                AsyncImage(
                                    a.art(d.sprite), contentDescription = null, contentScale = ContentScale.Fit, colorFilter = if (got) null else grey,
                                    modifier = Modifier.size(minOf(cellH * 0.62f, cellW * 0.8f)).alpha(if (got) 1f else 0.25f)
                                )
                                Text(
                                    d.name, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = if (isTablet) 13.sp else 11.sp, lineHeight = if (isTablet) 15.sp else 13.sp,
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
