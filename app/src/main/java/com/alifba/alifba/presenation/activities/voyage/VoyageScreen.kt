package com.alifba.alifba.presenation.activities.voyage

import com.alifba.alifba.presenation.activities.ScenePictures
import com.alifba.alifba.presenation.activities.safari.albumBook
import com.alifba.alifba.presenation.activities.safari.AlbumBookView
import android.app.Application
import android.content.Context
import android.content.res.Resources
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alifba.alifba.R
import com.alifba.alifba.presenation.activities.CloseButton
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.journey.HintHandIcon
import com.alifba.alifba.presenation.activities.journey.JourneyAchievements
import com.alifba.alifba.presenation.activities.journey.JourneyAudio
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.alifba.alifba.presenation.activities.safari.ArtSticker
import com.alifba.alifba.presenation.activities.safari.BACK_EDGE
import com.alifba.alifba.presenation.activities.safari.SafariBadge
import com.alifba.alifba.presenation.activities.safari.SafariCardButton
import com.alifba.alifba.presenation.activities.safari.SafariChip
import com.alifba.alifba.presenation.activities.safari.SafariConfirm
import com.alifba.alifba.presenation.activities.safari.SafariCopy
import com.alifba.alifba.presenation.activities.safari.ZooArt
import com.alifba.alifba.presenation.activities.safari.safariBlue
import com.alifba.alifba.presenation.activities.safari.safariGold
import com.alifba.alifba.presenation.activities.safari.safariGreen
import com.alifba.alifba.presenation.activities.safari.safariSubtle
import com.alifba.alifba.presenation.activities.safari.storageFileUrl
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Sailing
import com.alifba.alifba.presenation.activities.safari.FindCard
import com.alifba.alifba.presenation.activities.safari.CardTheme
import com.alifba.alifba.presenation.activities.safari.CardTag
import com.alifba.alifba.presenation.activities.safari.CardBlock
import com.alifba.alifba.presenation.activities.safari.CardAction
import com.alifba.alifba.presenation.activities.safari.trackTouches

/** The words on the voyage's own buttons. The same on iOS (VoyageCopy). */
internal object VoyageCopy {
    const val ADD = "Add to album"
    const val SAIL = "Sail"
    const val SAIL_HINT = "Swipe the sea, or hold the sail button"
    const val RESTART_BODY = "The boat will go back to the start and the wonders will be waiting again. Your badges are safe."
}

/** How long the route is, in screen widths: the scenes are joined end to end along it */
internal const val ROUTE_SCREENS = 14f
/** The waterline: sky and shore above, the sea below, as a share of the screen's height */
internal const val WATERLINE = 0.45f
/** Where the boat sits across the screen */
internal const val BOAT_X = 0.3f
/** The boat's top speed, in screen widths a second, and how quickly it gets there and slows down */
private const val SAIL_SPEED = 0.34f
private const val SAIL_EASE = 0.4f
/** A wonder this close to the boat (in screen widths) pulses more */
private const val NEAR = 0.38f
/** The lantern's light, as a share of the screen's height */
internal const val LIGHT = 0.2f
/** How long a newly found wonder's sticker takes to fly into the album, and how long after a tap its card opens */
private const val FLY_TO_ALBUM_MS = 850
private const val CARD_AFTER_MS = 450L
/** How long each turn of the sailing hint lasts: the hand swipes the sea, then holds the sail button */
private const val SAIL_HINT_TURN_MS = 2600L
/** The sea sound's volume, and how low it dips while someone is talking */
private const val AMBIENCE = 0.45f
private const val AMBIENCE_UNDER_VOICE = 0.12f
/** The scenes' pictures are 3840 by 1080 */
private const val SCENE_ASPECT = 3840f / 1080f

/** Where each layer's wonders stand (their middle, as a share of the screen's height) and how big they are */
internal fun layerY(layer: String): Float = when (layer) {
    "sky" -> 0.22f
    "shore" -> 0.36f
    "far-shore" -> 0.33f
    "horizon" -> 0.36f
    "surface" -> 0.39f
    "underwater" -> 0.67f
    "seabed" -> 0.85f
    "deep" -> 0.74f
    else -> 0.5f
}

internal fun layerSize(layer: String): Float = when (layer) {
    "sky" -> 0.24f
    "shore" -> 0.24f
    "far-shore" -> 0.28f
    "horizon" -> 0.28f
    "surface" -> 0.32f
    "underwater" -> 0.26f
    "seabed" -> 0.22f
    "deep" -> 0.26f
    else -> 0.24f
}

/** Each segment's stand-in colours until its scene is in Storage: sky and sea */
private fun segmentColours(id: String): Pair<Color, Color> = when (id) {
    "shore" -> Color(0xFFD6EEF7) to Color(0xFF5FB4C8)
    "cliffs" -> Color(0xFFDCE9F0) to Color(0xFF4F9BB2)
    "open-sea" -> Color(0xFFCBE5F5) to Color(0xFF3483B4)
    "reef" -> Color(0xFFD3ECF8) to Color(0xFF3AA5C2)
    "deep" -> Color(0xFF7E8CA6) to Color(0xFF0E1A30)
    "sunset" -> Color(0xFFF9D2A6) to Color(0xFF4E5596)
    else -> Color(0xFFD6ECF8) to Color(0xFF3A8FBF)
}

/** The voyage's pictures shipped with the app (res/drawable-nodpi): the wonders, the boat, the lantern, fish... */
internal object WaterImages {
    private var resources: Resources? = null
    private var pkg = ""
    private val cache = HashMap<String, ImageBitmap?>()
    fun init(context: Context) {
        if (resources != null) return
        resources = context.applicationContext.resources
        pkg = context.applicationContext.packageName
    }
    fun get(name: String): ImageBitmap? {
        val res = resources ?: return null
        return cache.getOrPut(name) {
            val id = res.getIdentifier(name, "drawable", pkg)
            if (id == 0) null else runCatching { BitmapFactory.decodeResource(res, id)?.asImageBitmap() }.getOrNull()
        }
    }
}

/** Draws the picture [name] in [box], keeping its shape, at [alpha] */
internal fun DrawScope.drawArt(name: String, box: Rect, alpha: Float = 1f) {
    val image = WaterImages.get(name) ?: return
    val k = minOf(box.width / image.width, box.height / image.height)
    val w = image.width * k
    val h = image.height * k
    drawImage(
        image,
        dstOffset = IntOffset((box.center.x - w / 2).roundToInt(), (box.center.y - h / 2).roundToInt()),
        dstSize = IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1)),
        alpha = alpha.coerceIn(0f, 1f)
    )
}

/** The card that is open: whose, whether the wonder was only just found, and whether its action has played */
private data class OpenCard(val wonderId: String, val fresh: Boolean, val actionDone: Boolean = false)

/**
 * A voyage: the boat sails one long route, the scenes joined end to end, the screen split at the
 * waterline (sky and shore above, the sea below). The boat stays a third of the way across and
 * bobs on the water while the world scrolls past: hold the sail button, or swipe the water, to
 * sail; it can sail back but never past the start. Wonders wait along the route, each in its layer;
 * tapping one stops the boat and opens its card, whose action plays in the scene. In the dark
 * segment the sea turns deep navy and a lantern hangs from the boat on a rope: dragged about, it
 * lights a circle, and only what is in the light can be seen. iOS: VoyageScreen.swift.
 */
@Composable
fun VoyageScreen(activityId: String, alifbaFont: FontFamily, isTablet: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { VoyageStore(context) }
    var voyage by remember(activityId) { mutableStateOf<Voyage?>(null) }
    var failed by remember(activityId) { mutableStateOf(false) }
    var progress by remember(activityId) { mutableStateOf(VoyageProgress()) }
    /** Where the boat is along the route, 0 to 1, and how fast it is going (route a second) */
    var boat by remember { mutableFloatStateOf(0f) }
    var speed by remember { mutableFloatStateOf(0f) }
    var sailing by remember { mutableStateOf(false) }
    var introAt by remember(activityId) { mutableIntStateOf(-1) }
    var card by remember { mutableStateOf<OpenCard?>(null) }
    var album by remember { mutableStateOf(false) }
    var acting by remember { mutableStateOf<String?>(null) }
    var celebrate by remember { mutableStateOf(listOf<String>()) }
    var askRestart by remember { mutableStateOf(false) }
    var lastTouch by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var hintId by remember { mutableStateOf<String?>(null) }
    /** Whether the child has sailed yet: until then a hand shows the sail button, once nothing is left to find on screen */
    var everSailed by remember { mutableStateOf(false) }
    /** No tap and no sailing for a while: the hints come back */
    var idle by remember { mutableStateOf(false) }
    /** While the sailing hint shows, its hand takes turns: swiping the sea, then holding the sail button */
    var holdTurn by remember { mutableStateOf(false) }
    /** The lantern, in screen pixels; null puts it on its rope under the boat */
    var lantern by remember { mutableStateOf<Offset?>(null) }
    var flying by remember { mutableStateOf<VoyageWonder?>(null) }
    val flight = remember { Animatable(0f) }
    val albumPop = remember { Animatable(1f) }
    WaterImages.init(context)

    LaunchedEffect(activityId) {
        JourneySounds.load(context)
        val loaded = try {
            FirebaseFirestore.getInstance().collection("activities").document(activityId).get().await().data?.let { Voyage.fromFirestore(activityId, it) }
        } catch (e: Exception) {
            null
        }
        if (loaded == null) { failed = true; return@LaunchedEffect }
        progress = store.load(activityId)
        boat = progress.boatPosition
        // The scene the boat is in first, behind the spinner, and the others onto the device
        val scenes = loaded.segments.map { storageFileUrl(loaded.storagePath + it.scene) }
        val here = loaded.segments.indexOfLast { it.from <= boat }.coerceAtLeast(0)
        ScenePictures.ready(context, listOfNotNull(scenes.getOrNull(here)), onDevice = scenes)
        voyage = loaded
        // The voyage opens with its spoken intro the first time; a tap moves it on
        if (!progress.introSeen && loaded.introLines.isNotEmpty()) introAt = 0
    }

    // The sea sound: water and birds, quiet, pausing in the background and dipping under a voice
    val ambience = remember { runCatching { android.media.MediaPlayer.create(context, R.raw.zoo_ambience)?.apply { isLooping = true; setVolume(AMBIENCE, AMBIENCE) } }.getOrNull() }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    DisposableEffect(ambience, lifecycle) {
        val watcher = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_START -> ambience?.start()
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> ambience?.pause()
                else -> Unit
            }
        }
        lifecycle.addObserver(watcher)
        if (lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.STARTED)) ambience?.start()
        onDispose { lifecycle.removeObserver(watcher); ambience?.release() }
    }
    LaunchedEffect(card, introAt) {
        val v = if (card != null || introAt >= 0) AMBIENCE_UNDER_VOICE else AMBIENCE
        runCatching { ambience?.setVolume(v, v) }
    }

    val audio = remember(voyage) { voyage?.let { v -> JourneyAudio(context, scope, v.storagePath, v.version) { storageFileUrl(v.storagePath + it) } } }
    DisposableEffect(audio) { onDispose { audio?.stop() } }
    fun say(vararg paths: String) {
        val clips = paths.filter { it.isNotEmpty() }
        if (clips.isEmpty()) audio?.stop() else audio?.play(clips)
    }
    LaunchedEffect(introAt, voyage) {
        val v = voyage ?: return@LaunchedEffect
        if (introAt >= 0) say(v.introAudio.getOrElse(introAt) { "" })
    }

    /** Keeps where the boat is: when it stops, and when the voyage closes */
    fun keepPlace() {
        val v = voyage ?: return
        progress = progress.copy(boatPosition = boat)
        val saved = progress
        CoroutineScope(Dispatchers.IO).launch { store.save(v.id, saved) }
    }

    fun close() {
        audio?.stop()
        keepPlace()
        onClose()
    }

    BackHandler {
        when {
            askRestart -> askRestart = false
            celebrate.isNotEmpty() -> celebrate = celebrate.drop(1)
            acting != null -> Unit
            card != null -> { card = null; audio?.stop() }
            album -> album = false
            else -> close()
        }
    }

    /** Nothing is open over the route: the boat may sail and the wonders may be tapped */
    val free = card == null && !album && acting == null && celebrate.isEmpty() && introAt < 0 && !askRestart

    // The boat: it eases up to speed while the sail button is held, and eases to a stop when let go
    val currentFree by rememberUpdatedState(free)
    LaunchedEffect(voyage) {
        if (voyage == null) return@LaunchedEffect
        var last = 0L
        var wasMoving = false
        while (true) {
            withFrameNanos { now ->
                val dt = if (last == 0L) 0f else ((now - last) / 1e9f).coerceAtMost(0.05f)
                last = now
                val target = if (sailing && currentFree) SAIL_SPEED / ROUTE_SCREENS else 0f
                speed += (target - speed) * (dt / SAIL_EASE).coerceAtMost(1f)
                if (target == 0f && abs(speed) < 0.0004f / ROUTE_SCREENS) speed = 0f
                if (speed != 0f) {
                    boat = (boat + speed * dt).coerceIn(0f, 1f)
                    if (boat >= 1f) speed = 0f
                    lastTouch = System.currentTimeMillis()
                }
                val moving = speed != 0f
                if (wasMoving && !moving) keepPlace()
                wasMoving = moving
            }
        }
    }

    // Where the child last touched: a card grows out of what was tapped
    var lastPointer by remember { mutableStateOf<Offset?>(null) }
    Box(Modifier.fillMaxSize().background(Color(0xFFD6EEF7)).pointerInput(Unit) { trackTouches { lastPointer = it } }) {
        val v = voyage
        if (v == null) {
            if (failed) Text(SafariCopy.UNAVAILABLE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = activityInk, modifier = Modifier.align(Alignment.Center))
            else CircularProgressIndicator(color = activityInk, modifier = Modifier.align(Alignment.Center))
            CloseButton(isTablet = isTablet, onClose = onClose, modifier = Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp))
            return@Box
        }

        /** A wonder is found: kept, and its card opens. Its badge waits until the child is done with it. */
        fun find(w: VoyageWonder) {
            progress = progress.copy(found = progress.found + w.id, boatPosition = boat)
            JourneySounds.play(JourneyEffect.Twinkle)
            val saved = progress
            scope.launch { store.save(v.id, saved) }
            scope.launch {
                delay(CARD_AFTER_MS)
                card = OpenCard(w.id, fresh = true)
                say(w.storyAudio)
            }
        }

        /**
         * Gives the badges the found wonders have earned and not had yet. Called once the child is done with a wonder
         * (its card closed and its sticker in the album), so a badge never interrupts the card or its action.
         */
        fun grantBadges() {
            val earned = v.badgesFor(progress.found).filter { it !in progress.badges }
            if (earned.isEmpty()) return
            progress = progress.copy(badges = progress.badges + earned)
            val saved = progress
            scope.launch { store.save(v.id, saved) }
            celebrate = celebrate + com.alifba.alifba.presenation.garden.MyGardenNews.toShow(earned, progress.badges)
            scope.launch { (context.applicationContext as? Application)?.let { JourneyAchievements(it).award(earned, v.title) } }
        }

        fun tapWonder(w: VoyageWonder) {
            if (!free) return
            // The boat stops for every wonder
            sailing = false
            speed = 0f
            lastTouch = System.currentTimeMillis()
            hintId = null
            if (w.id in progress.found) {
                card = OpenCard(w.id, fresh = false)
                say(w.storyAudio)
            } else find(w)
        }

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val density = LocalDensity.current
            val wPx = with(density) { maxWidth.toPx() }
            val hPx = with(density) { maxHeight.toPx() }
            val routePx = wPx * ROUTE_SCREENS
            val boatScreenX = wPx * BOAT_X
            val cam = boat * routePx - boatScreenX
            val waterY = hPx * WATERLINE
            val bob by rememberInfiniteTransition(label = "voyage").animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(3200, easing = LinearEasing)), label = "voyageBob")
            val clock by rememberInfiniteTransition(label = "voyageClock").animateFloat(0f, 1000f, infiniteRepeatable(tween(1_000_000, easing = LinearEasing)), label = "voyageClock")

            /** How dark the sea is at [worldX]: 1 well inside a dark segment, fading over half a screen at its edges */
            fun darkAt(worldX: Float): Float = v.segments.filter { it.dark }.maxOfOrNull { s ->
                val from = s.from * routePx
                val to = s.to * routePx
                (((worldX - (from - wPx * 0.25f)) / (wPx * 0.5f)).coerceIn(0f, 1f) * (((to + wPx * 0.25f) - worldX) / (wPx * 0.5f)).coerceIn(0f, 1f))
            } ?: 0f
            val boatDark = darkAt(boat * routePx)
            val lanternAt = lantern ?: Offset(boatScreenX + wPx * 0.04f, waterY + hPx * 0.24f)
            val lightR = hPx * LIGHT

            // The next unfound wonder on screen sparkles and a hand taps it, whenever the boat is stopped
            LaunchedEffect(v.id) {
                while (true) {
                    delay(500)
                    val quiet = System.currentTimeMillis() - lastTouch >= v.hintAfterSeconds * 1000L
                    if (quiet != idle) idle = quiet
                    // Always, whenever nothing is open and the boat is stopped: the glow alone isn't enough to show what to tap
                    val show = currentFree && !sailing && speed == 0f
                    hintId = if (!show) null else v.wonders.firstOrNull { w ->
                        val x = w.position * routePx - (boat * routePx - boatScreenX)
                        w.id !in progress.found && x in 0f..wPx
                    }?.id
                }
            }

            // How to sail: with nothing left to find on screen, a hand shows it, taking turns between swiping the sea
            // and holding the sail button. Each visit it shows until the child has sailed, then again whenever they
            // sit still for a while with nothing to find.
            val sailHint = free && boat < 1f && (!everSailed || idle) &&
                v.wonders.none { w -> w.id !in progress.found && (w.position * routePx - cam) in 0f..wPx }
            LaunchedEffect(sailHint) {
                holdTurn = false
                while (sailHint) {
                    delay(SAIL_HINT_TURN_MS)
                    holdTurn = !holdTurn
                }
            }

            // The scenes: each segment's picture repeated along its stretch, over its stand-in colours
            Box(
                Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent(PointerEventPass.Initial)
                                lastTouch = System.currentTimeMillis()
                                hintId = null
                            }
                        }
                    }
                    .pointerInput(routePx) {
                        // Swiping the water sails: a swipe to the left sails forward, to the right back
                        detectHorizontalDragGestures(onDragEnd = { keepPlace() }) { change, amount ->
                            if (!currentFree) return@detectHorizontalDragGestures
                            change.consume()
                            speed = 0f
                            boat = (boat - amount / routePx).coerceIn(0f, 1f)
                            if (boat > 0f) everSailed = true
                        }
                    }
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    for (s in v.segments) {
                        val left = (if (s == v.segments.first()) -wPx else s.from * routePx) - cam
                        val right = (if (s == v.segments.last()) routePx + wPx else s.to * routePx) - cam
                        if (right < 0f || left > size.width) continue
                        val (sky, sea) = segmentColours(s.id)
                        drawRect(sky, Offset(left, 0f), Size(right - left, waterY))
                        drawRect(sea, Offset(left, waterY), Size(right - left, size.height - waterY))
                    }
                }
                val tileW = hPx * SCENE_ASPECT
                v.segments.forEachIndexed { i, s ->
                    val start = if (i == 0) -wPx else s.from * routePx
                    val end = if (i == v.segments.lastIndex) routePx + wPx else s.to * routePx
                    // A short overlap fades into the scene before, so the joins are soft
                    val fade = if (i == 0) 0f else wPx * 0.3f
                    var x = start - fade
                    var k = 0
                    while (x < end) {
                        val screenX = x - cam
                        if (screenX < wPx && screenX + tileW > 0f) {
                            key(s.id, k) {
                                val first = k == 0 && fade > 0f
                                AsyncImage(
                                    model = storageFileUrl(v.storagePath + s.scene), contentDescription = null, contentScale = ContentScale.FillBounds,
                                    modifier = Modifier
                                        .offset { IntOffset(screenX.roundToInt(), 0) }
                                        // Wider than the screen, so it must not be squeezed to the screen's width: without
                                        // this the picture shrank to one screen wide and left a plain gap before the next
                                        .wrapContentSize(Alignment.TopStart, unbounded = true)
                                        // Full width: the next segment's scene is drawn over the rest, fading in over it
                                        .size(with(density) { tileW.toDp() }, with(density) { hPx.toDp() })
                                        .graphicsLayer { if (first) compositingStrategy = CompositingStrategy.Offscreen }
                                        .drawWithContent {
                                            drawContent()
                                            if (first) drawRect(Brush.horizontalGradient(0f to Color.Transparent, (fade / size.width).coerceIn(0.01f, 1f) to Color.Black), blendMode = BlendMode.DstIn)
                                        }
                                )
                            }
                        }
                        x += tileW
                        k++
                    }
                }

                // The two seas, painted into the sea itself around their wonder: sweet, then salty, then the open sea again
                val twoSeasX = v.wonders.firstOrNull { it.action.type == "two-seas" }?.let { it.position * routePx - cam }
                if (twoSeasX != null && twoSeasX > -wPx && twoSeasX < wPx * 2f) Canvas(Modifier.fillMaxSize()) { twoSeasWater(twoSeasX, wPx, waterY, clock) }

                // Small fish swimming past below the boat all the way, for life (never across the line between the two seas)
                Canvas(Modifier.fillMaxSize()) {
                    val t = clock
                    for (f in 0 until 8) {
                        val dir = if (f % 3 == 0) -1f else 1f
                        val y = size.height * (0.56f + 0.05f * ((f * 37) % 8))
                        val s = size.height * (0.06f + 0.012f * (f % 4))
                        val span = size.width * 1.5f
                        val x = (((f * 0.27f * span) + dir * t * size.width * (0.05f + 0.012f * (f % 5)) - cam * 0.35f) % span + span) % span - size.width * 0.25f
                        val wiggle = sin(t * 5f + f) * s * 0.06f
                        val box = Rect(Offset(x - s, y - s / 2 + wiggle), Size(s * 2, s))
                        val shown = if (twoSeasX == null) 1f else ((abs(x - twoSeasX) - wPx * 0.5f) / (wPx * 0.15f)).coerceIn(0f, 1f)
                        if (shown <= 0f) continue
                        if (dir < 0f) withTransform({ scale(-1f, 1f, box.center) }) { drawArt("water_fish_${f % 4 + 1}", box, shown) } else drawArt("water_fish_${f % 4 + 1}", box, shown)
                    }
                }

                // The wonders under the water (the dark hides them unless the lantern lights them)
                v.wonders.filter { it.layer in setOf("underwater", "seabed", "deep") }.forEach { w ->
                    WonderView(w, w.position * routePx - cam, hPx, found = w.id in progress.found, hinting = hintId == w.id,
                        near = abs(w.position * routePx - cam - boatScreenX) < wPx * NEAR, hidden = acting == w.id || goneOnceFound(w, progress.found, card?.takeIf { it.wonderId == w.id && !it.actionDone } != null), bob = bob) {
                        val sx = w.position * routePx - cam
                        val sy = hPx * layerY(w.layer)
                        val dark = darkAt(w.position * routePx)
                        // In the dark, only what the lantern lights can be found
                        if (dark < 0.5f || hypot(sx - lanternAt.x, sy - lanternAt.y) < lightR * 1.15f) tapWonder(w)
                    }
                }

                // The dark: the sea under a dark segment turns deep navy, with the lantern's circle of light cut out of it
                if (v.segments.any { it.dark }) Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
                    for (s in v.segments.filter { it.dark }) {
                        val from = s.from * routePx - wPx * 0.25f - cam
                        val to = s.to * routePx + wPx * 0.25f - cam
                        if (to < 0f || from > size.width) continue
                        val fadeShare = (wPx * 0.5f) / (to - from)
                        drawRect(
                            Brush.horizontalGradient(0f to Color.Transparent, fadeShare to DEEP, 1f - fadeShare to DEEP, 1f to Color.Transparent, startX = from, endX = to),
                            Offset(from, waterY + 6f), Size(to - from, size.height - waterY)
                        )
                    }
                    if (boatDark > 0.02f) drawCircle(
                        Brush.radialGradient(0f to Color.Black, 0.6f to Color.Black, 1f to Color.Transparent, center = lanternAt, radius = lightR),
                        lightR, lanternAt, blendMode = BlendMode.DstOut
                    )
                }

                // The wonders above the water
                v.wonders.filter { it.layer !in setOf("underwater", "seabed", "deep") }.forEach { w ->
                    WonderView(w, w.position * routePx - cam, hPx, found = w.id in progress.found, hinting = hintId == w.id,
                        near = abs(w.position * routePx - cam - boatScreenX) < wPx * NEAR, hidden = acting == w.id || goneOnceFound(w, progress.found, card?.takeIf { it.wonderId == w.id && !it.actionDone } != null), bob = bob) { tapWonder(w) }
                }

                // The lantern on its rope, in the dark: dragged about, it lights a circle
                if (boatDark > 0.02f) {
                    Canvas(Modifier.fillMaxSize()) {
                        val top = Offset(boatScreenX + wPx * 0.04f, waterY - hPx * 0.02f)
                        drawLine(Color(0xFFB9AC92).copy(alpha = boatDark), top, lanternAt - Offset(0f, hPx * 0.07f), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
                        drawCircle(Color(0xFFFFE7A0).copy(alpha = 0.18f * boatDark), lightR * 0.55f, lanternAt)
                        drawArt("water_lantern", Rect(lanternAt - Offset(hPx * 0.08f, hPx * 0.09f), Size(hPx * 0.16f, hPx * 0.18f)), boatDark)
                    }
                    Box(
                        Modifier
                            .offset { IntOffset((lanternAt.x - hPx * 0.08f).roundToInt(), (lanternAt.y - hPx * 0.08f).roundToInt()) }
                            .size(with(density) { (hPx * 0.16f).toDp() })
                            .pointerInput(Unit) {
                                detectDragGestures { change, amount ->
                                    change.consume()
                                    val now = lantern ?: Offset(boatScreenX + wPx * 0.04f, waterY + hPx * 0.24f)
                                    lantern = Offset((now.x + amount.x).coerceIn(0f, wPx), (now.y + amount.y).coerceIn(waterY + hPx * 0.06f, hPx - 10f))
                                }
                            }
                    )
                }

                // Where to touch: a hand tapping the wonder to find; in the dark, a hand carrying the lantern over to it
                hintId?.let { id -> v.wonders.firstOrNull { it.id == id } }?.let { w ->
                    val at = Offset(w.position * routePx - cam, hPx * layerY(w.layer) + hPx * layerSize(w.layer) * 0.12f)
                    if (darkAt(w.position * routePx) >= 0.5f && hypot(at.x - lanternAt.x, at.y - lanternAt.y) > lightR * 0.8f) DragHint(lanternAt, at)
                    else TapHint(at)
                }
                if (sailHint) {
                    // The words stay; the hand swipes the sea on its turn (the sail button has the other turn)
                    Text(
                        VoyageCopy.SAIL_HINT, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = activityInk,
                        modifier = Modifier.align(Alignment.TopCenter).offset { IntOffset(0, (waterY + hPx * 0.16f).roundToInt()) }
                            .shadow(4.dp, CircleShape).background(Color.White, CircleShape).padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                    if (!holdTurn) SwipeHint(Offset(wPx * 0.78f, waterY + hPx * 0.3f), Offset(wPx * 0.4f, waterY + hPx * 0.3f))
                }

                // The boat, bobbing on the water a third of the way across
                val boatSize = hPx * 0.36f
                Canvas(Modifier.fillMaxSize()) {
                    val lift = sin(bob) * hPx * 0.008f
                    val tilt = sin(bob + 0.8f) * 2f + speed * ROUTE_SCREENS * 6f
                    val box = Rect(Offset(boatScreenX - boatSize / 2, waterY - boatSize * 0.66f + lift), Size(boatSize, boatSize))
                    rotate(tilt, box.center) { drawArt(v.boatSprite, box) }
                    // A little wake behind it while it moves
                    if (abs(speed) > 0f) for (k in 0 until 3) {
                        val t = (clock * 1.6f + k / 3f) % 1f
                        drawCircle(Color.White.copy(alpha = 0.5f * (1f - t)), boatSize * (0.03f + 0.05f * t), Offset(boatScreenX - boatSize * (0.45f + 0.5f * t), waterY + hPx * 0.01f))
                    }
                }
            }

            // The action playing in the scene
            acting?.let { id ->
                val w = v.wonders.first { it.id == id }
                VoyageActionLayer(
                    w, at = Offset(w.position * routePx - cam, hPx * layerY(w.layer)), unit = hPx, screenW = wPx, waterY = waterY,
                    lantern = lanternAt, alifbaFont = alifbaFont,
                    // Stopped part way: back to the card, where the action can be tried again
                    onCancel = { acting = null; lastTouch = System.currentTimeMillis() }
                ) {
                    acting = null
                    card = card?.copy(actionDone = true) ?: OpenCard(w.id, fresh = false, actionDone = true)
                    say(w.action.audio)
                }
            }

            // Top bar: back, the route with its zones and the boat on it, the count, start again, close
            val leftInset = with(density) { WindowInsets.safeDrawing.getLeft(this, androidx.compose.ui.unit.LayoutDirection.Ltr).toDp() }
            val round = if (isTablet) 56.dp else 44.dp
            Box(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)).padding(start = BACK_EDGE, top = 10.dp)) {
                Box(
                    Modifier.size(round).shadow(4.dp, CircleShape).clip(CircleShape).background(Color.White)
                        .clickable(onClickLabel = SafariCopy.BACK) {
                            JourneySounds.play(JourneyEffect.Click)
                            if (introAt > 0) introAt -= 1 else close()
                        },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = SafariCopy.BACK, tint = activityInk, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)) }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.End))
                    .padding(start = maxOf(leftInset + 8.dp, BACK_EDGE + round + 10.dp), end = 16.dp, top = 10.dp)
            ) {
                RouteLine(v, progress.found, boat, Modifier.weight(1f).height(round))
                Spacer(Modifier.width(10.dp))
                Text(
                    SafariCopy.found(progress.found.count { id -> v.wonders.any { it.id == id } }, v.wonders.size),
                    fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White, maxLines = 1,
                    modifier = Modifier.shadow(3.dp, CircleShape).background(safariGold, CircleShape).padding(horizontal = 14.dp, vertical = 7.dp)
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier.size(round).shadow(4.dp, CircleShape).clip(CircleShape).background(Color.White)
                        .clickable(onClickLabel = SafariCopy.RESTART) { JourneySounds.play(JourneyEffect.Click); askRestart = true },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.Replay, contentDescription = SafariCopy.RESTART, tint = activityInk, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)) }
                Spacer(Modifier.width(8.dp))
                CloseButton(isTablet = isTablet, onClose = { close() })
            }

            // Bottom: the intro at the left; the album and the sail button at the right
            val anyOnScreen = v.wonders.any { w -> w.id !in progress.found && (w.position * routePx - cam) in 0f..wPx }
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                if (introAt >= 0) {
                    Column(
                        Modifier
                            .padding(bottom = 8.dp)
                            .weight(1f, fill = false)
                            .widthIn(max = 520.dp)
                            .shadow(6.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White)
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                                if (introAt + 1 < v.introLines.size) introAt += 1 else {
                                    introAt = -1
                                    audio?.stop()
                                    store.introSeen(v.id)
                                    lastTouch = System.currentTimeMillis()
                                }
                            }
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text(v.introLines.getOrElse(introAt) { "" }, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 20.sp, color = activityInk)
                        Text(SafariCopy.TAP, fontFamily = alifbaFont, fontSize = 13.sp, color = safariSubtle, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(
                    SafariCopy.ALBUM, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White, maxLines = 1,
                    modifier = Modifier
                        .padding(bottom = 14.dp)
                        .scale(albumPop.value)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(safariBlue)
                        .clickable { JourneySounds.play(JourneyEffect.Click); album = true }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                )
                Spacer(Modifier.width(12.dp))
                // Until the child has sailed, a hand shows the sail button once there is nothing left to find on screen
                SailButton(isTablet, pulsing = free && !anyOnScreen && boat < 1f, hint = sailHint && holdTurn, bob = bob) { held ->
                    sailing = held && currentFree
                    if (sailing) everSailed = true
                }
            }
        }

        if (album) AlbumBookView(v.albumBook(progress.found), alifbaFont, isTablet, onOpen = { id ->
            album = false
            card = OpenCard(id, fresh = false)
            say(v.wonders.firstOrNull { it.id == id }?.storyAudio.orEmpty())
        }, onClose = { album = false })

        val open = card
        val wonder = open?.let { c -> v.wonders.firstOrNull { it.id == c.wonderId } }
        if (open != null && wonder != null && acting == null) {
            VoyageCard(
                wonder, actionDone = open.actionDone, fresh = open.fresh, alifbaFont = alifbaFont, from = lastPointer,
                progress = { audio?.progress() }, play = { clips -> say(*clips.toTypedArray()) },
                onAction = {
                    // The card steps aside while the action plays in the scene, then comes back with its text
                    audio?.stop()
                    JourneySounds.play(JourneyEffect.Twinkle)
                    acting = wonder.id
                },
                onClose = {
                    card = null
                    audio?.stop()
                    lastTouch = System.currentTimeMillis()
                    if (open.fresh) {
                        flying = wonder
                        scope.launch {
                            flight.snapTo(0f)
                            flight.animateTo(1f, tween(FLY_TO_ALBUM_MS, easing = FastOutSlowInEasing))
                            flying = null
                            JourneySounds.play(JourneyEffect.Twinkle)
                            albumPop.animateTo(1.25f, tween(130))
                            albumPop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
                            // Now the wonder is done with: any badge it completed
                            grantBadges()
                        }
                    } else grantBadges()
                }
            )
        }

        if (askRestart) SafariConfirm(alifbaFont, onKeep = { askRestart = false }, body = VoyageCopy.RESTART_BODY, icon = Icons.Rounded.Sailing, theme = CardTheme.SEA) {
            // Back to the start, every wonder waiting again; the badges stay
            askRestart = false
            card = null
            album = false
            audio?.stop()
            speed = 0f
            boat = 0f
            lantern = null
            // Back at the start, the sailing hint shows again until the child sails
            everSailed = false
            progress = progress.copy(found = emptySet(), boatPosition = 0f)
            val saved = progress
            scope.launch { store.save(v.id, saved) }
            lastTouch = System.currentTimeMillis()
            if (v.introLines.isNotEmpty()) introAt = 0
        }

        flying?.let { w ->
            BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                val t = flight.value
                val size = 120.dp + (44.dp - 120.dp) * t
                val fromX = maxWidth / 2 - 60.dp
                val fromY = maxHeight / 2 - 60.dp
                val toX = maxWidth - 16.dp - (if (isTablet) 220.dp else 190.dp)
                val toY = maxHeight - 30.dp - 44.dp
                ArtSticker(w.sticker, Modifier.offset(x = fromX + (toX - fromX) * t, y = fromY + (toY - fromY) * t - 90.dp * sin(t * PI.toFloat())).size(size).rotate(18f * t))
            }
        }

        celebrate.firstOrNull()?.let { badgeId ->
            SafariBadge(badgeId, v.badgeLabel(badgeId), alifbaFont, progress.badges - celebrate.drop(1).toSet()) { celebrate = celebrate.drop(1) }
        }
    }
}

/** Actions that send the wonder away: the ships sail off on the wind, Musa's fish swims off */
private val GONE_AFTER_ACTION = setOf("wind", "follow")

/**
 * Once found, a wonder that goes away in its action is no longer in the sea; it lives in the album. It stays while
 * [waiting] (its card is open and its action hasn't played yet). iOS: goneOnceFound.
 */
internal fun goneOnceFound(w: VoyageWonder, found: Set<String>, waiting: Boolean) = !waiting && w.id in found && w.action.type in GONE_AFTER_ACTION

/** The deep sea's navy, almost black */
internal val DEEP = Color(0xF0060B18)

/**
 * A wonder in the scene, centred at [x] across and its layer's height. Unfound, it has a soft glow
 * and a gentle pulse, stronger when the boat is [near], and sparkles when [hinting]. Found, it rests.
 */
@Composable
private fun WonderView(w: VoyageWonder, x: Float, screenH: Float, found: Boolean, hinting: Boolean, near: Boolean, hidden: Boolean, bob: Float, onTap: () -> Unit) {
    val density = LocalDensity.current
    val size = screenH * layerSize(w.layer)
    val y = screenH * layerY(w.layer)
    if (x < -size || x > with(density) { 4000.dp.toPx() } || hidden) return
    val phase = bob + w.position * 40f
    val pulse = if (found) 1f else 1f + (if (near) 0.07f else 0.03f) * sin(phase * 2f)
    val floatY = when (w.layer) { "underwater", "deep" -> sin(phase) * size * 0.04f; "sky" -> sin(phase * 0.7f) * size * 0.03f; else -> 0f }
    val sizeDp = with(density) { size.toDp() }
    Box(
        Modifier
            .offset { IntOffset((x - size / 2).roundToInt(), (y - size / 2 + floatY).roundToInt()) }
            .size(sizeDp)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClickLabel = w.title, onClick = onTap)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            if (!found) {
                val glow = (if (near) 0.55f else 0.35f) + 0.15f * sin(phase * 2f)
                drawCircle(Brush.radialGradient(0f to Color(0xFFFFE9A8).copy(alpha = glow), 1f to Color.Transparent), this.size.minDimension * 0.62f)
            }
            withTransform({ scale(pulse, pulse, center) }) { drawArt(w.sprite, Rect(Offset.Zero, this.size)) }
            if (hinting) {
                // Gold sparkles circling it
                for (k in 0 until 5) {
                    val a = phase * 1.4f + k * (2 * PI.toFloat() / 5)
                    val r = this.size.minDimension * 0.5f
                    val c = center + Offset(kotlin.math.cos(a) * r, sin(a) * r * 0.8f)
                    sparkle(c, this.size.minDimension * 0.06f * (0.7f + 0.3f * sin(phase * 3 + k)), safariGold)
                }
            }
        }
    }
}

/** A four-pointed star */
internal fun DrawScope.sparkle(c: Offset, r: Float, colour: Color, alpha: Float = 1f) {
    val p = Path().apply {
        moveTo(c.x, c.y - r * 2); quadraticBezierTo(c.x, c.y, c.x + r * 2, c.y); quadraticBezierTo(c.x, c.y, c.x, c.y + r * 2)
        quadraticBezierTo(c.x, c.y, c.x - r * 2, c.y); quadraticBezierTo(c.x, c.y, c.x, c.y - r * 2); close()
    }
    drawPath(p, colour.copy(alpha = alpha.coerceIn(0f, 1f)))
}

/** The route along the top: a thin line, gold up to the boat, with a dot for each zone (gold once all its wonders are found) and the boat on it */
@Composable
private fun RouteLine(v: Voyage, found: Set<String>, boat: Float, modifier: Modifier) {
    Canvas(modifier) {
        val y = size.height / 2
        val left = 8.dp.toPx()
        val right = size.width - 8.dp.toPx()
        val w = right - left
        drawLine(Color.White.copy(alpha = 0.85f), Offset(left, y), Offset(right, y), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
        drawLine(safariGold, Offset(left, y), Offset(left + w * boat, y), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
        for (z in v.zones) {
            val at = v.wondersIn(z.id).minOfOrNull { it.position } ?: continue
            val done = v.wondersIn(z.id).all { it.id in found }
            val c = Offset(left + w * at, y)
            drawCircle(Color.White, 8.dp.toPx(), c)
            drawCircle(if (done) safariGold else safariBlue, 6.dp.toPx(), c)
        }
        // The boat: a little hull with a sail
        val bx = left + w * boat
        drawCircle(Color.White, 10.dp.toPx(), Offset(bx, y))
        val hull = Path().apply { moveTo(bx - 7.dp.toPx(), y + 1.dp.toPx()); lineTo(bx + 7.dp.toPx(), y + 1.dp.toPx()); lineTo(bx + 4.dp.toPx(), y + 5.dp.toPx()); lineTo(bx - 4.dp.toPx(), y + 5.dp.toPx()); close() }
        drawPath(hull, Color(0xFFA8683A))
        val sail = Path().apply { moveTo(bx, y - 7.dp.toPx()); lineTo(bx + 5.dp.toPx(), y); lineTo(bx, y); close() }
        drawPath(sail, activityInk)
    }
}

/**
 * The sail button: held, the boat sails; let go, it eases to a stop. It pulses when there is nothing left to find on
 * screen, and with [hint] a hand presses and holds it.
 */
@Composable
private fun SailButton(isTablet: Boolean, pulsing: Boolean, hint: Boolean, bob: Float, onHold: (Boolean) -> Unit) {
    var held by remember { mutableStateOf(false) }
    val size = if (isTablet) 96.dp else 72.dp
    val pulse = if (pulsing && !held) 1f + 0.06f * sin(bob * 3f) else 1f
    Box(Modifier.size(size)) {
    Box(
        Modifier
            .size(size)
            .scale(pulse * (if (held) 0.92f else 1f))
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(if (held) Color(0xFF2F9E8F) else Color(0xFF3FB3A3))
            .border(3.dp, Color.White, CircleShape)
            .pointerInput(Unit) {
                detectTapGestures(onPress = {
                    held = true
                    onHold(true)
                    tryAwaitRelease()
                    held = false
                    onHold(false)
                })
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(size * 0.56f)) {
            val w = this.size.width
            val h = this.size.height
            drawLine(Color.White, Offset(w * 0.5f, h * 0.05f), Offset(w * 0.5f, h * 0.72f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
            drawPath(Path().apply { moveTo(w * 0.54f, h * 0.08f); quadraticBezierTo(w * 0.98f, h * 0.4f, w * 0.9f, h * 0.66f); lineTo(w * 0.54f, h * 0.66f); close() }, Color.White)
            drawPath(Path().apply { moveTo(w * 0.46f, h * 0.2f); quadraticBezierTo(w * 0.14f, h * 0.46f, w * 0.18f, h * 0.66f); lineTo(w * 0.46f, h * 0.66f); close() }, Color.White.copy(alpha = 0.85f))
            drawPath(Path().apply { moveTo(w * 0.08f, h * 0.74f); lineTo(w * 0.92f, h * 0.74f); quadraticBezierTo(w * 0.84f, h * 0.96f, w * 0.7f, h * 0.96f); lineTo(w * 0.3f, h * 0.96f); quadraticBezierTo(w * 0.16f, h * 0.96f, w * 0.08f, h * 0.74f); close() }, Color.White)
        }
    }
    if (hint && !held) {
        val density = LocalDensity.current
        TapHint(with(density) { Offset(size.toPx() * 0.5f, size.toPx() * 0.55f) }, hold = true)
    }
    }
}

/** Where to touch: a hand pressing at [at] with a gold ring spreading out under it. [hold] keeps the press longer (press and hold). */
@Composable
private fun TapHint(at: Offset, hold: Boolean = false) {
    val t by rememberInfiniteTransition(label = "tapHint").animateFloat(0f, 1f, infiniteRepeatable(tween(if (hold) 1900 else 1200, easing = LinearEasing)), label = "tapHintT")
    val down = 0.18f
    val up = if (hold) 0.72f else 0.42f
    val press = when { t < down -> t / down; t < up -> 1f; t < up + 0.15f -> 1f - (t - up) / 0.15f; else -> 0f }
    Canvas(Modifier.fillMaxSize()) {
        val k = ((t - down) / 0.6f).coerceIn(0f, 1f)
        if (t >= down) {
            val r = 14.dp.toPx() + 38.dp.toPx() * k
            drawCircle(Color.White.copy(alpha = 0.9f * (1f - k)), r, at, style = Stroke(7.dp.toPx()))
            drawCircle(safariGold.copy(alpha = 1f - k), r, at, style = Stroke(4.dp.toPx()))
        }
    }
    HintHandIcon(
        Modifier
            .offset { IntOffset((at.x - HAND_TIP_X.toPx()).roundToInt(), (at.y - HAND_TIP_Y.toPx() + 16.dp.toPx() * (1f - press)).roundToInt()) }
            .scale(1f - 0.1f * press)
    )
}

/** Where to drag: a hand gliding from [from] to [to], over and over (the lantern over to a wonder in the dark) */
@Composable
private fun DragHint(from: Offset, to: Offset) {
    val t by rememberInfiniteTransition(label = "dragHint").animateFloat(0f, 1f, infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing)), label = "dragHintT")
    val p = from + (to - from) * t
    HintHandIcon(Modifier.offset { IntOffset((p.x - HAND_TIP_X.toPx()).roundToInt(), (p.y - HAND_TIP_Y.toPx()).roundToInt()) })
}

/**
 * Where to swipe: a hand sliding from [from] to [to] across the sea, leaving a trail of dots that ends in an arrow,
 * over and over. A swipe to the left sails forward.
 */
@Composable
private fun SwipeHint(from: Offset, to: Offset) {
    val t by rememberInfiniteTransition(label = "swipeHint").animateFloat(0f, 1f, infiniteRepeatable(tween(1500, easing = LinearEasing)), label = "swipeHintT")
    val m = (t / 0.7f).coerceIn(0f, 1f)
    val k = if (m < 0.5f) 2f * m * m else 1f - (-2f * m + 2f).let { it * it } / 2f
    val p = from + (to - from) * k
    val fade = when { t < 0.08f -> t / 0.08f; t > 0.82f -> 1f - (t - 0.82f) / 0.18f; else -> 1f }
    Canvas(Modifier.fillMaxSize()) {
        val dot = 5.dp.toPx()
        for (i in 0..12) {
            val f = i / 12f
            if (f > k) break
            drawCircle(Color.White.copy(alpha = 0.85f * fade * (0.3f + 0.7f * f)), dot * (0.6f + 0.4f * f), from + (p - from) * f)
        }
        // The arrow at the end, pointing the way to swipe
        val dir = if (to.x < from.x) -1f else 1f
        val tip = to + Offset(dir * 14.dp.toPx(), 0f)
        val wing = 12.dp.toPx()
        val arrow = Path().apply {
            moveTo(tip.x - dir * wing, tip.y - wing)
            lineTo(tip.x, tip.y)
            lineTo(tip.x - dir * wing, tip.y + wing)
        }
        drawPath(arrow, Color.White.copy(alpha = 0.9f * fade), style = Stroke(5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
    HintHandIcon(
        Modifier
            .offset { IntOffset((p.x - HAND_TIP_X.toPx()).roundToInt(), (p.y - HAND_TIP_Y.toPx()).roundToInt()) }
            .graphicsLayer { alpha = fade }
    )
}

/** Where the fingertip is in the hint hand's 48 dp circle */
private val HAND_TIP_X = 23.dp
private val HAND_TIP_Y = 14.dp

/**
 * A wonder's card: its sticker, title, where it is in the Quran, its story (or, once its action has
 * played, the action's text), its say block, and its buttons: Listen, the action, and "Add to album"
 * the first time, "Close" after that.
 */
@Composable
private fun VoyageCard(
    w: VoyageWonder, actionDone: Boolean, fresh: Boolean, alifbaFont: FontFamily, from: Offset?, progress: () -> Pair<String, Float>?, play: (List<String>) -> Unit,
    onAction: () -> Unit, onClose: () -> Unit
) {
    // The story (or, after the action, its text), then the dua on a page of its own
    val read = if (actionDone) CardBlock.Read(listOf(w.action.text), w.action.audio) else CardBlock.Read(w.story, w.storyAudio)
    val blocks = listOf(read) + listOfNotNull(w.say?.let { CardBlock.Say(it.arabic, it.transliteration, it.meaning, listOf(it.arabicAudio, it.meaningAudio)) })
    val action = when {
        !actionDone -> CardAction(w.action.prompt, Icons.Rounded.TouchApp, onAction)
        fresh -> CardAction(VoyageCopy.ADD, Icons.Rounded.CollectionsBookmark, onClose)
        else -> null
    }
    Box(Modifier.fillMaxSize()) {
        FindCard(
            theme = CardTheme.SEA, title = w.title, tags = listOf(CardTag(SafariCopy.surah(w.surah, w.ref), Icons.AutoMirrored.Rounded.MenuBook)),
            blocks = blocks, alifbaFont = alifbaFont, from = from, progress = progress, play = play, action = action, onClose = onClose
        ) { m -> ArtSticker(w.sticker, m) }
    }
}

