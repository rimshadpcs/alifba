package com.alifba.alifba.presenation.activities.playground

import android.app.Application
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
import com.alifba.alifba.presenation.activities.ScenePictures
import com.alifba.alifba.presenation.activities.firstPictures
import com.alifba.alifba.presenation.activities.laterPictures
import com.alifba.alifba.presenation.activities.CloseButton
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.books.Book
import com.alifba.alifba.presenation.activities.books.BookInteraction
import com.alifba.alifba.presenation.activities.books.PageStage
import com.alifba.alifba.presenation.activities.books.TapHand
import com.alifba.alifba.presenation.activities.books.Tracks
import com.alifba.alifba.presenation.activities.books.WordTimes
import com.alifba.alifba.presenation.activities.books.WuduPanel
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

// Signs in nature, the Wonder section's sky playground: one living landscape (a big sky, three low mountain bumps,
// a dry field, a garden bed of three young plants, a tent, grey flowers and birds waiting for colour) and a tray of
// five tools: the sun, a cloud, the wind, a watering can and a paintbrush. Each sign is found by doing something in
// it: pushing the sky up, moving the sun and moon round their own paths in the space view, dragging the sun from
// sunrise to sunset, raining on the dry field, pushing the clouds together, raising the mountains, watering the three
// plants, colouring the flowers, birds and mountains. Then the scene reacts, a soft glow pulses and the sign's card
// opens. Once all eight are found: the closing words to say, the outro and the badge; after that it stays a sandbox.
// A wrong tool for a spot only wobbles it and shows the hint. No mascot: the dialog sits at the top, under the bar,
// clear of the tray.
//
// Guidance: after the intro, "how to play"; then one sign at a time, in an easy order, its prompt said and kept in the
// dialog until it is found: first a hand tapping the tool it needs in the tray, then a hand showing the very drag to
// make, along a dotted trail (the sun along its arc to sunset, a cloud onto the field, and so on). The next sign is
// guided once a card closes; the light bulb shows it again any time. In the space view, the same for the sun's loop and
// then the moon's, then how to go back. Every sign can be found with a drag (taps still work where they did).
// iOS: PlaygroundScreen.swift.

private object PlaygroundCopy {
    fun found(n: Int, of: Int) = "$n / $of signs found"
    const val LOOK = "Look outside!"
    const val ADD = "Add to my signs"
    const val CLOSE = "Close"
    const val SPACE = "Space"
    const val BACK = "Back to the land"
    const val HELP = "What to do next"
    const val RESTART_BODY = "The land will go back to how it was. Your badge is safe."
    const val DONE = "Done"
    const val SAY_DUA = "Say the dua"
}

/** Where things stand, as shares of the screen's width (x) and height (y, and sizes); the placeholders match */
private const val HORIZON = 0.56f
private const val FIELD_X0 = 0.03f
private const val FIELD_X1 = 0.28f
private const val FIELD_Y0 = 0.60f
private const val FIELD_Y1 = 0.80f
private val MOUNT_X = listOf(0.40f, 0.52f, 0.64f)
private const val MOUNT_FOOT = 0.58f
private const val MOUNT_H = 0.40f
private const val MOUNT_W = 0.34f
private const val MOUNT_LOW = 0.45f
private const val TENT_X = 0.735f
private const val TENT_FOOT = 0.66f
private val FLOWERS = Offset(0.46f, 0.72f)
private val PLANT_X = listOf(0.80f, 0.87f, 0.94f)
private const val PLANT_FOOT = 0.80f
private val BIRDS = Offset(0.11f, 0.37f)
/** The clouds float low in the open sky, clear of the top buttons and the dialog (a swipe on them must reach the sky) */
private val CLOUDS = listOf(Offset(0.36f, 0.38f), Offset(0.52f, 0.36f), Offset(0.68f, 0.39f), Offset(0.84f, 0.37f))
/** Where the joined cloud hangs, its rain and hail falling on the land below */
private const val CLOUD_BIG_Y = 0.34f
private const val SUN_START = 0.25f
private const val SUN_SIZE = 0.14f

/** The sun's place on its arc from sunrise (0) to sunset (1), as shares of the screen */
private fun arc(t: Float) = Offset(0.5f - 0.42f * cos(PI.toFloat() * t), HORIZON - 0.46f * sin(PI.toFloat() * t))

/** The five tools, in the tray's order: their key, their picture's art key and their name */
private val TOOLS = listOf("sun" to "toolSun", "cloud" to "toolCloud", "wind" to "toolWind", "can" to "toolCan", "brush" to "toolBrush")
private val TOOL_NAMES = mapOf("sun" to "Sun", "cloud" to "Cloud", "wind" to "Wind", "can" to "Water", "brush" to "Paint")

/** The order signs are guided in: the easy ones first, the space view last */
private val GUIDE_ORDER = listOf("push-sky", "sun-arc", "rain-field", "water-three", "raise", "paint", "wind-join", "orbit")

/** The drag the guiding hand shows for each sign, as points on the screen (shares of its width and height) */
private fun demoPath(trigger: String, sunT: Float): List<Offset> = when (trigger) {
    "push-sky" -> listOf(Offset(0.2f, 0.47f), Offset(0.2f, 0.16f))
    "sun-arc" -> (0..12).map { k -> arc(sunT.coerceAtMost(0.85f) + (1f - sunT.coerceAtMost(0.85f)) * k / 12f) }
    "rain-field" -> listOf(Offset(0.36f, 0.20f), Offset(0.16f, 0.50f))
    "wind-join" -> listOf(Offset(0.88f, 0.37f), Offset(0.40f, 0.37f))
    "raise" -> listOf(Offset(0.52f, 0.56f), Offset(0.52f, 0.30f))
    "water-three" -> listOf(Offset(0.80f, 0.66f), Offset(0.87f, 0.66f), Offset(0.94f, 0.66f))
    "paint" -> listOf(Offset(0.46f, 0.72f), Offset(0.52f, 0.46f), Offset(0.11f, 0.37f))
    else -> emptyList()
}

/** A point `k` (0 to 1) of the way along a line through `points` */
private fun along(points: List<Offset>, k: Float): Offset {
    if (points.size < 2) return points.firstOrNull() ?: Offset(0.5f, 0.5f)
    val lengths = points.zipWithNext { a, b -> (b - a).getDistance() }
    var left = lengths.sum() * k.coerceIn(0f, 1f)
    lengths.forEachIndexed { i, len ->
        if (left <= len || i == lengths.lastIndex) return points[i] + (points[i + 1] - points[i]) * (if (len > 0f) (left / len).coerceIn(0f, 1f) else 1f)
        left -= len
    }
    return points.last()
}

/** The tool each trigger needs: null for the bare finger, "space" for the space button */
private fun toolFor(trigger: String): String? = when (trigger) {
    "orbit" -> "space"
    "sun-arc" -> "sun"
    "rain-field" -> "cloud"
    "wind-join" -> "wind"
    "water-three" -> "can"
    "paint" -> "brush"
    else -> null
}

/** Where each trigger happens, for the hint's glow and the found glow */
private fun placeOf(trigger: String, sunT: Float): Offset = when (trigger) {
    "push-sky" -> Offset(0.5f, 0.30f)
    "sun-arc" -> arc(sunT)
    "rain-field" -> Offset((FIELD_X0 + FIELD_X1) / 2, (FIELD_Y0 + FIELD_Y1) / 2)
    "wind-join" -> Offset(0.6f, 0.37f)
    "raise" -> Offset(0.52f, 0.42f)
    "water-three" -> Offset(0.87f, 0.70f)
    "paint" -> FLOWERS
    else -> Offset(0.5f, 0.5f)
}

private val readingHighlight = Color(0xFFFFE08A)
private val warmLight = Color(0xFFFFE9A8)

/** The finale, in turn: its lines in the dialog, the words to say in their panel, then the outro */
private enum class Finale { NONE, TEXT, STEPS, OUTRO }

@Composable
fun PlaygroundScreen(activityId: String, alifbaFont: FontFamily, isTablet: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { PlaygroundStore(context) }
    var pg by remember(activityId) { mutableStateOf<Playground?>(null) }
    var failed by remember(activityId) { mutableStateOf(false) }
    var progress by remember(activityId) { mutableStateOf(PlaygroundProgress()) }
    var intro by remember { mutableStateOf(false) }
    /** "How to play", said once the intro is done */
    var howTo by remember { mutableStateOf(false) }
    var tool by remember { mutableStateOf<String?>(null) }
    /** The sign whose card is open, and whether it has only just been found */
    var card by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var space by remember { mutableStateOf(false) }

    // The scene, each part from its starting state (0) to its grown one (1)
    val dome = remember { Animatable(0f) }
    var sunT by remember { mutableFloatStateOf(SUN_START) }
    val field = remember { Animatable(0f) }
    val mountains = remember { Animatable(0f) }
    val plants = remember { List(3) { Animatable(0f) } }
    /** The flowers, the birds and the mountains' stripes */
    val paint = remember { List(3) { Animatable(0f) } }
    val cloudX = remember { CLOUDS.map { Animatable(it.x) } }
    val merged = remember { Animatable(0f) }
    var mergeX by remember { mutableFloatStateOf(0.6f) }
    var storming by remember { mutableStateOf(false) }
    /** The cloud being dragged (the cloud tool) and the wind's gust, as shares of the screen */
    var dragCloud by remember { mutableStateOf<Offset?>(null) }
    var windAt by remember { mutableStateOf<Offset?>(null) }
    var rainOnField by remember { mutableFloatStateOf(0f) }
    var fieldGrowing by remember { mutableStateOf(false) }
    var nightReached by remember { mutableStateOf(false) }
    // The space view: the sun's and the moon's angle round their own loops, and how far each has turned
    var sunA by remember { mutableFloatStateOf((-PI / 2).toFloat()) }
    var moonA by remember { mutableFloatStateOf((PI / 2).toFloat()) }
    var turnedSun by remember { mutableFloatStateOf(0f) }
    var turnedMoon by remember { mutableFloatStateOf(0f) }

    // Feedback: the glow when a sign is found, a wobble for the wrong tool, the hint, the tray's bounce
    val pulse = remember { Animatable(0f) }
    var pulseAt by remember { mutableStateOf(Offset(0.5f, 0.5f)) }
    var wobbling by remember { mutableStateOf<String?>(null) }
    val wobble = remember { Animatable(1f) }
    /** The trigger being hinted, and whether the hint has moved on from the tool to the place */
    var hint by remember { mutableStateOf<String?>(null) }
    var hintPlace by remember { mutableStateOf(false) }
    val trayBounce = remember { Animatable(1f) }
    var finale by remember { mutableStateOf(Finale.NONE) }
    var finaleRun by remember { mutableIntStateOf(0) }
    val glowAll = remember { Animatable(0f) }
    /** Every sign found: each one's flight from its slot at the top into the ring in the middle, 0 to 1 */
    val ringIn = remember { List(8) { Animatable(0f) } }
    var celebrate by remember { mutableStateOf(false) }
    var askRestart by remember { mutableStateOf(false) }
    var lastTouch by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var lastPointer by remember { mutableStateOf<Offset?>(null) }
    val words = remember { mutableStateMapOf<String, WordTimes>() }
    var lit by remember { mutableStateOf<Pair<String, Int>?>(null) }

    /** Puts every part already found in its grown state */
    suspend fun restore(p: PlaygroundProgress, a: Playground) {
        fun has(trigger: String) = a.sign(trigger)?.id in p.found
        dome.snapTo(if (has("push-sky")) 1f else 0f)
        field.snapTo(if (has("rain-field")) 1f else 0f)
        merged.snapTo(if (has("wind-join")) 1f else 0f)
        mountains.snapTo(if (has("raise")) 1f else 0f)
        plants.forEach { it.snapTo(if (has("water-three")) 1f else 0f) }
        paint.forEach { it.snapTo(if (has("paint")) 1f else 0f) }
    }

    LaunchedEffect(activityId) {
        JourneySounds.load(context)
        val loaded = try {
            FirebaseFirestore.getInstance().collection("activities").document(activityId).get().await().data?.let { Playground.fromFirestore(activityId, it) }
        } catch (e: Exception) {
            Log.w("Playground", "Couldn't load activities/$activityId", e)
            null
        }
        if (loaded == null) { failed = true; return@LaunchedEffect }
        // Its pictures first, behind the spinner, so the place comes up whole
        ScenePictures.ready(context, loaded.firstPictures)
        val p = store.load(activityId, loaded.signs.map { it.id }, loaded.badgeId)
        progress = p
        restore(p, loaded)
        pg = loaded
        ScenePictures.fetchAhead(context, loaded.laterPictures)
        // The intro, the first time only
        if (!store.introSeen(activityId) && p.found.isEmpty() && !p.finaleDone && loaded.introLines.isNotEmpty()) intro = true
    }

    val audio = remember(pg) { pg?.let { a -> JourneyAudio(context, scope, a.storagePath, a.version) { a.url(it) } } }
    DisposableEffect(audio) { onDispose { audio?.stop() } }
    // Every clip's word timings, kept beside the clips for offline
    LaunchedEffect(audio) {
        val a = pg ?: return@LaunchedEffect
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
    LaunchedEffect(intro, pg) { if (intro) say(pg?.introClip?.audio) }

    fun save(p: PlaygroundProgress) {
        progress = p
        val id = pg?.id ?: return
        scope.launch { store.save(id, p) }
    }

    fun openCard(id: String, fresh: Boolean) {
        val s = pg?.signs?.firstOrNull { it.id == id } ?: return
        card = id to fresh
        say(s.clip("title"), s.clip("text"), s.clip("ayahArabic"), s.clip("ayahMeaning"), s.clip("look"))
    }

    /** A trigger completed: the glow pulses, and a sign not found before is kept and its card opens */
    fun found(trigger: String) {
        val a = pg ?: return
        val s = a.sign(trigger) ?: return
        if (hint == trigger) hint = null
        pulseAt = placeOf(trigger, sunT)
        scope.launch { pulse.snapTo(0f); pulse.animateTo(1f, tween(1300)) }
        JourneySounds.play(JourneyEffect.Twinkle)
        if (s.id in progress.found) return
        save(progress.copy(found = progress.found + s.id))
        scope.launch { delay(900); if (card == null) openCard(s.id, fresh = true) }
    }

    /**
     * Guides one sign: its prompt is said and stays in the dialog until it is found; the hand shows its tool in the tray
     * (when another is in hand), then the very drag to make
     */
    fun hintFor(trigger: String) {
        val s = pg?.sign(trigger) ?: return
        // The bare finger is needed: a tool that would take the drag is put down
        if (trigger in listOf("push-sky", "raise") && tool in listOf("sun", "cloud", "wind", "brush")) tool = null
        hint = trigger
        hintPlace = toolFor(trigger).let { it == null || it == "space" || it == tool }
        say(s.clip("prompt"))
    }

    /** Guides the next sign not found yet, in the easy order */
    fun guideNext() {
        val a = pg ?: return
        GUIDE_ORDER.firstOrNull { t -> a.sign(t)?.id?.let { it !in progress.found } == true }?.let { hintFor(it) }
    }

    /** After a card: once every sign is found, the finale begins; until then, the next sign is guided */
    fun afterCard() {
        val a = pg ?: return
        if (finale != Finale.NONE || progress.finaleDone) return
        if (!a.signs.all { it.id in progress.found }) {
            scope.launch {
                delay(700)
                if (card != null || finale != Finale.NONE) return@launch
                if (space) say(a.guide?.clip("spaceBack")) else guideNext()
            }
            return
        }
        scope.launch {
            delay(500)
            space = false
            finaleRun += 1
            finale = Finale.TEXT
            launch { glowAll.animateTo(0.6f, tween(900)) }
            say(a.finale.clips["text"]?.audio)
        }
    }

    /** The wrong tool for a spot: a gentle wobble, and the hint for what it needs */
    fun wrong(what: String, trigger: String) {
        JourneySounds.play(JourneyEffect.Click)
        wobbling = what
        scope.launch { wobble.snapTo(0f); wobble.animateTo(1f, tween(500)) }
        if (pg?.sign(trigger)?.id !in progress.found || hint == null) hintFor(trigger)
    }

    fun paintIt(i: Int) {
        if (paint[i].value >= 1f) { JourneySounds.play(JourneyEffect.Sparkle); return }
        JourneySounds.play(JourneyEffect.Sparkle)
        scope.launch {
            paint[i].animateTo(1f, tween(700, easing = FastOutSlowInEasing))
            if (paint.all { it.value >= 1f }) found("paint")
        }
    }

    fun water(i: Int) {
        if (plants[i].value > 0f) return
        JourneySounds.play(JourneyEffect.Pour)
        scope.launch {
            plants[i].animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 120f))
            if (plants.all { it.value >= 0.99f }) found("water-three")
        }
    }

    fun raise() {
        if (mountains.value > 0f) { if (mountains.value >= 1f) found("raise"); return }
        JourneySounds.play(JourneyEffect.Thud)
        scope.launch {
            mountains.animateTo(1f, tween(1400, easing = FastOutSlowInEasing))
            found("raise")
        }
    }

    fun setSun(x: Float) {
        val t = ((x - 0.08f) / 0.84f).coerceIn(0f, 1f)
        sunT = t
        if (t < 0.9f) nightReached = false
        if (t >= 0.97f && !nightReached) { nightReached = true; found("sun-arc") }
    }

    /** A gust of wind from `start` to `end`: the clouds it passes are pushed along; three close together join */
    fun gust(start: Offset, end: Offset) {
        if (merged.value > 0.5f) {
            // Blown apart again, back to their places
            scope.launch { merged.animateTo(0f, tween(600)) }
            cloudX.forEachIndexed { i, c -> scope.launch { c.animateTo(CLOUDS[i].x, tween(700)) } }
            return
        }
        val lo = minOf(start.x, end.x) - 0.06f
        val hi = maxOf(start.x, end.x) + 0.06f
        scope.launch {
            cloudX.map { c ->
                launch { if (c.value in lo..hi) c.animateTo((c.value + (end.x - c.value) * 0.7f).coerceIn(0.08f, 0.92f), tween(700, easing = FastOutSlowInEasing)) }
            }.forEach { it.join() }
            val xs = cloudX.map { it.value }.sorted()
            val group = xs.windowed(3).firstOrNull { it.last() - it.first() <= 0.12f } ?: return@launch
            mergeX = group.average().toFloat()
            merged.animateTo(1f, tween(700))
            storming = true
            JourneySounds.play(JourneyEffect.Pour)
            delay(2600)
            storming = false
            found("wind-join")
        }
    }

    // The cloud tool: rain on the field, long enough, turns it green
    LaunchedEffect(pg) {
        while (true) {
            delay(50)
            val c = dragCloud
            if (c == null || field.value >= 1f || fieldGrowing) { rainOnField = 0f; continue }
            if (c.x in (FIELD_X0 - 0.03f)..(FIELD_X1 + 0.03f) && c.y < FIELD_Y0 + 0.05f) {
                rainOnField += 50f
                if (rainOnField >= 1200f) {
                    fieldGrowing = true
                    JourneySounds.play(JourneyEffect.Pour)
                    launch { field.animateTo(1f, tween(1500)); fieldGrowing = false; found("rain-field") }
                }
            } else rainOnField = 0f
        }
    }

    // After a quiet spell, a sign not found yet is hinted
    LaunchedEffect(pg) {
        while (true) {
            delay(1000)
            val a = pg ?: continue
            val quiet = System.currentTimeMillis() - lastTouch >= a.hintAfterSeconds * 1000L
            if (!quiet || hint != null || intro || howTo || card != null || finale != Finale.NONE || space || celebrate || askRestart) continue
            guideNext()
        }
    }

    /** Done after the dua: the panel closes, the finale is kept, and the badge is given the first time */
    fun finishFinale() {
        val a = pg ?: return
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

    BackHandler {
        when {
            celebrate -> Unit
            askRestart -> askRestart = false
            card != null -> { card = null; audio?.stop(); afterCard() }
            finale == Finale.OUTRO -> finishFinale()
            finale == Finale.STEPS || finale == Finale.TEXT -> { finale = Finale.NONE; audio?.stop(); scope.launch { glowAll.animateTo(0f) } }
            space -> space = false
            howTo -> { howTo = false; audio?.stop(); guideNext() }
            else -> onClose()
        }
    }

    Box(Modifier.fillMaxSize().background(Color(0xFFBFE0F5)).pointerInput(Unit) { trackTouches { lastPointer = it; lastTouch = System.currentTimeMillis() } }) {
        val a = pg
        if (a == null) {
            if (failed) Text(SafariCopy.UNAVAILABLE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = activityInk, modifier = Modifier.align(Alignment.Center))
            else CircularProgressIndicator(color = activityInk, modifier = Modifier.align(Alignment.Center))
            CloseButton(isTablet = isTablet, onClose = onClose, modifier = Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp))
            return@Box
        }
        val beat by rememberInfiniteTransition(label = "pgBeat").animateFloat(0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "pgBeatT")
        /** The guided sign's tool isn't in hand yet: the hand shows it in the tray first */
        val toolPhase = hint?.let { toolFor(it) }?.let { it != "space" && it != tool } == true
        val orbitFound = a.sign("orbit")?.id in progress.found
        // The space view says what to do there, the first time it opens before its sign is found
        LaunchedEffect(space) { if (space && !orbitFound) say(a.guide?.clip("space")) }

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val W = maxWidth
            val H = maxHeight
            fun wob(key: String) = if (wobbling == key) sin(wobble.value * 18f) * 10f * (1f - wobble.value) else 0f

            // ---- the scene ----
            Box(
                Modifier.fillMaxSize().pointerInput(Unit) {
                    // One finger: a tap, or a drag; what it does depends on the tool in hand
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        val aspect = h / w
                        fun f(p: Offset) = Offset(p.x / w, p.y / h)
                        val start = f(down.position)
                        // The tray at the bottom and the bar at the top are the buttons' own
                        if (start.y > 0.84f || start.y < 0.1f || pg == null || intro || howTo || card != null || finale != Finale.NONE || space) return@awaitEachGesture
                        var dragging = false
                        var pushing = false
                        var pushBase = 0f
                        var raising = false
                        var raiseBase = 0f
                        var last = start
                        fun plantAt(p: Offset) = PLANT_X.indexOfFirst { abs(p.x - it) < 0.035f && p.y in 0.58f..0.84f }.takeIf { it >= 0 }
                        fun inFlowers(p: Offset) = abs(p.x - FLOWERS.x) < 0.2f * aspect && abs(p.y - FLOWERS.y) < 0.09f
                        fun inBirds(p: Offset) = abs(p.x - BIRDS.x) < 0.17f * aspect && abs(p.y - BIRDS.y) < 0.09f
                        fun inField(p: Offset) = p.x in FIELD_X0..FIELD_X1 && p.y in FIELD_Y0..FIELD_Y1
                        fun inMountains(p: Offset): Boolean {
                            val top = MOUNT_FOOT - MOUNT_H * (MOUNT_LOW + (1 - MOUNT_LOW) * mountains.value)
                            return p.x in 0.30f..0.74f && p.y in top..(MOUNT_FOOT + 0.08f)
                        }
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            val now = f(change.position)
                            if (!change.pressed) {
                                if (!dragging) {
                                    // A tap
                                    val plant = plantAt(now)
                                    when {
                                        plant != null -> if (tool == "can") water(plant) else wrong("plant-$plant", "water-three")
                                        inFlowers(now) -> if (tool == "brush") paintIt(0) else wrong("flowers", "paint")
                                        inBirds(now) -> if (tool == "brush") paintIt(1) else wrong("birds", "paint")
                                        inField(now) -> if (tool == "cloud") hintFor("rain-field") else wrong("field", "rain-field")
                                        inMountains(now) -> if (tool == "brush") paintIt(2) else raise()
                                        tool == "sun" && now.y < HORIZON -> setSun(now.x)
                                    }
                                } else {
                                    when {
                                        tool == "cloud" -> dragCloud = null
                                        tool == "wind" -> { windAt = null; gust(start, now) }
                                        pushing -> if (dome.value < 1f && pg?.sign("push-sky")?.id !in progress.found) scope.launch { dome.animateTo(0f, spring(dampingRatio = 0.5f)) }
                                        // Not pulled all the way: the mountains settle back down
                                        raising -> if (mountains.value < 1f) scope.launch { mountains.animateTo(0f, spring(dampingRatio = 0.6f)) }
                                    }
                                }
                                break
                            }
                            if (!dragging && (change.position - down.position).getDistance() > viewConfiguration.touchSlop) {
                                dragging = true
                                when (tool) {
                                    "sun" -> setSun(now.x)
                                    "cloud" -> dragCloud = now
                                    "wind" -> windAt = now
                                    else -> when {
                                        // Pulling the mountains up (any tool but the paintbrush, which colours them)
                                        tool != "brush" && inMountains(start) && now.y < start.y -> { raising = true; raiseBase = mountains.value }
                                        start.y < HORIZON - 0.02f && now.y < start.y -> { pushing = true; pushBase = dome.value }
                                    }
                                }
                            }
                            if (dragging) {
                                change.consume()
                                when {
                                    tool == "sun" -> setSun(now.x)
                                    tool == "cloud" -> dragCloud = now
                                    tool == "wind" -> windAt = now
                                    pushing -> {
                                        // The sky stretches up with the finger, with nothing under it
                                        val lift = (pushBase + (start.y - now.y) / 0.25f).coerceIn(0f, 1f)
                                        scope.launch { dome.snapTo(lift) }
                                        if (lift >= 1f && pg?.sign("push-sky")?.id !in progress.found) found("push-sky")
                                    }
                                    raising -> {
                                        // The mountains rise with the finger
                                        val lift = (raiseBase + (start.y - now.y) / 0.2f).coerceIn(0f, 1f)
                                        scope.launch { mountains.snapTo(lift) }
                                        if (lift >= 1f) { raising = false; JourneySounds.play(JourneyEffect.Thud); found("raise") }
                                    }
                                    tool == "can" -> plantAt(now)?.let { water(it) }
                                    // The paintbrush colours what it is dragged over
                                    tool == "brush" -> when {
                                        inFlowers(now) -> if (paint[0].value == 0f) paintIt(0)
                                        inBirds(now) -> if (paint[1].value == 0f) paintIt(1)
                                        inMountains(now) -> if (paint[2].value == 0f) paintIt(2)
                                    }
                                }
                            }
                            last = now
                        }
                    }
                }
            ) {
                // The sky, its colour following the sun; at sunset the moon and the stars
                val (skyTop, skyLow) = Tracks.sky(sunT)
                val night = Tracks.night(sunT)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(skyTop, skyLow, skyLow), endY = Float.POSITIVE_INFINITY)))
                // The sky dome, raised higher when pushed, with nothing holding it up
                val domeH = H * (0.30f + 0.20f * dome.value)
                Pic(a.art("skyDome"), W / 2, H * HORIZON - domeH / 2, W, domeH)
                // The sun on its arc
                val sun = arc(sunT)
                Pic(a.art("sun"), W * sun.x, H * sun.y, H * SUN_SIZE, H * SUN_SIZE)
                val cw = H * 0.22f
                // The mountains, low bumps that rise tall, behind the land; their stripes once painted
                MOUNT_X.forEach { x ->
                    val k = MOUNT_LOW + (1 - MOUNT_LOW) * mountains.value
                    val mod = Modifier.graphicsLayer { transformOrigin = TransformOrigin(0.5f, 1f); scaleY = k; translationX = wob("mountains") * density }
                    Pic(a.art("mountain"), W * x, H * (MOUNT_FOOT - MOUNT_H / 2), H * MOUNT_W, H * MOUNT_H, mod)
                    if (paint[2].value > 0f) Pic(a.art("mountainStripes"), W * x, H * (MOUNT_FOOT - MOUNT_H / 2), H * MOUNT_W, H * MOUNT_H, mod.alpha(paint[2].value))
                }
                // The land
                AsyncImage(a.art("landscape"), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
                // The field: dry, then green
                val fieldMod = Modifier.graphicsLayer { translationX = wob("field") * density }
                val fw = W * (FIELD_X1 - FIELD_X0)
                val fh = H * (FIELD_Y1 - FIELD_Y0)
                Pic(a.art("fieldDry"), W * (FIELD_X0 + FIELD_X1) / 2, H * (FIELD_Y0 + FIELD_Y1) / 2, fw, fh, fieldMod)
                if (field.value > 0f) Pic(a.art("fieldGreen"), W * (FIELD_X0 + FIELD_X1) / 2, H * (FIELD_Y0 + FIELD_Y1) / 2, fw, fh, fieldMod.alpha(field.value))
                // The clouds, low in the sky in front of the mountains, or the one big cloud they joined into, with its rain
                // and hail falling on the land
                if (merged.value < 1f) cloudX.forEachIndexed { i, c ->
                    Pic(a.art("cloud"), W * c.value, H * CLOUDS[i].y, cw, cw * 0.6f, Modifier.alpha(1f - merged.value))
                }
                if (merged.value > 0f) {
                    if (storming) {
                        val fall = beat
                        Pic(a.art("rain"), W * mergeX, H * (CLOUD_BIG_Y + 0.23f + 0.06f * fall), H * 0.4f, H * 0.33f)
                        Pic(a.art("hail"), W * mergeX + H * 0.05f, H * (CLOUD_BIG_Y + 0.27f + 0.05f * fall), H * 0.3f, H * 0.25f, Modifier.alpha(0.9f))
                    }
                    Pic(a.art("cloudBig"), W * mergeX, H * CLOUD_BIG_Y, H * 0.5f, H * 0.25f, Modifier.alpha(merged.value).scale(0.7f + 0.3f * merged.value))
                }
                // The tent, its pegs showing once the mountains stand tall
                Pic(a.art("tent"), W * TENT_X, H * (TENT_FOOT - 0.06f), H * 0.16f, H * 0.12f)
                if (mountains.value > 0.5f) Pic(a.art("tentPegs"), W * TENT_X, H * (TENT_FOOT - 0.06f), H * 0.16f, H * 0.12f, Modifier.alpha((mountains.value - 0.5f) * 2f))
                // The flowers, grey then in colour
                val flowerMod = Modifier.graphicsLayer { translationX = wob("flowers") * density }
                Pic(a.art("flowersGrey"), W * FLOWERS.x, H * FLOWERS.y, H * 0.40f, H * 0.17f, flowerMod)
                if (paint[0].value > 0f) Pic(a.art("flowersColour"), W * FLOWERS.x, H * FLOWERS.y, H * 0.40f, H * 0.17f, flowerMod.alpha(paint[0].value))
                // The three plants: sprouts that grow into a date palm, a lemon tree and a grapevine
                listOf("datePalm", "lemonTree", "grapevine").forEachIndexed { i, grown ->
                    val g = plants[i].value
                    val mod = Modifier.graphicsLayer { translationX = wob("plant-$i") * density }
                    if (g < 1f) Pic(a.art("sprout"), W * PLANT_X[i], H * (PLANT_FOOT - 0.06f), H * 0.12f, H * 0.12f, mod.alpha(1f - g.coerceIn(0f, 1f)))
                    if (g > 0f) Pic(
                        a.art(grown), W * PLANT_X[i], H * (PLANT_FOOT - 0.15f), H * 0.20f, H * 0.30f,
                        mod.graphicsLayer { transformOrigin = TransformOrigin(0.5f, 1f); scaleX = g; scaleY = g }
                    )
                }
                // The birds, grey then in colour
                val birdMod = Modifier.graphicsLayer { translationX = wob("birds") * density; translationY = 3f * sin(beat * PI.toFloat()) * density }
                Pic(a.art("birdsGrey"), W * BIRDS.x, H * BIRDS.y, H * 0.34f, H * 0.17f, birdMod)
                if (paint[1].value > 0f) Pic(a.art("birdsColour"), W * BIRDS.x, H * BIRDS.y, H * 0.34f, H * 0.17f, birdMod.alpha(paint[1].value))
                // Night: the land dims, and the moon and the stars come out
                if (night > 0f) {
                    Box(Modifier.fillMaxSize().background(Color(0xFF0B1240).copy(alpha = 0.35f * night)))
                    Pic(a.art("stars"), W / 2, H * HORIZON / 2, W, H * HORIZON, Modifier.alpha(night))
                    Pic(a.art("moon"), W * 0.85f, H * 0.16f, H * 0.12f, H * 0.12f, Modifier.alpha(night))
                }
                // The cloud in hand, raining as it goes
                dragCloud?.let { c ->
                    Canvas(Modifier.fillMaxSize()) {
                        val fall = (System.currentTimeMillis() % 600L) / 600f
                        for (n in 0 until 9) {
                            val x = (c.x + ((n * 37) % 11 - 5) / 5f * 0.045f) * size.width
                            val y = (c.y + 0.05f + ((fall + n * 0.13f) % 1f) * 0.18f) * size.height
                            drawLine(Color(0xFF5BA8E0), Offset(x, y), Offset(x - 2.dp.toPx(), y + 14.dp.toPx()), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                        }
                    }
                    Pic(a.art("cloud"), W * c.x, H * c.y, cw * 1.1f, cw * 0.66f)
                }
                // The wind's gust, under the finger
                windAt?.let { w -> Pic(a.art("toolWind"), W * w.x, H * w.y, H * 0.14f, H * 0.14f, Modifier.alpha(0.85f)) }
                // A soft glow where a sign was just found
                if (pulse.value in 0.001f..0.999f) {
                    val k = sin(pulse.value * PI.toFloat())
                    Pic(a.art("glow"), W * pulseAt.x, H * pulseAt.y, H * (0.4f + 0.3f * pulse.value), H * (0.4f + 0.3f * pulse.value), Modifier.alpha(k))
                }
                // The guided sign, once its tool is in hand: a soft glow on its place, and a hand showing the very drag
                hint?.takeIf { !toolPhase && it != "orbit" && card == null && finale == Finale.NONE && !intro && !howTo }?.let { t ->
                    val at = placeOf(t, sunT)
                    Pic(a.art("glow"), W * at.x, H * at.y, H * 0.45f, H * 0.45f, Modifier.alpha(0.3f + 0.3f * beat))
                    GhostDrag(demoPath(t, sunT), W, H)
                }
                // The finale: the whole scene is lit with a soft, even warm light (no halo in the middle, which looked like
                // something to tap)
                if (glowAll.value > 0f) Box(
                    Modifier.fillMaxSize().alpha(glowAll.value * (0.55f + 0.25f * beat)).background(warmLight.copy(alpha = 0.3f))
                )
            }

            /** Every sign found and the dua not said yet: the ring of signs is up (and the tools are put away) */
            val ringShown = a.signs.isNotEmpty() && a.signs.all { it.id in progress.found } && !progress.finaleDone &&
                (finale == Finale.NONE || finale == Finale.TEXT) && card == null && !space && !intro && !howTo && !askRestart

            // ---- the bars ----
            // Top left: the space button, and the light bulb (what to do next)
            Row(Modifier.align(Alignment.TopStart).windowInsetsPadding(WindowInsets.safeDrawing).padding(start = 16.dp, top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box {
                    val ringing = hint == "orbit"
                    if (ringing) Box(Modifier.size(if (isTablet) 70.dp else 58.dp).offset((-7).dp, (-7).dp).scale(0.9f + 0.2f * beat).border(4.dp, safariGold, CircleShape))
                    RoundIcon(isTablet, PlaygroundCopy.SPACE, { Icon(Icons.Rounded.Public, null, tint = activityInk, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)) }) {
                        lastTouch = System.currentTimeMillis()
                        space = !space
                    }
                    if (ringing && !space) TapHand(Modifier.offset(x = 18.dp, y = 22.dp))
                }
                RoundIcon(isTablet, PlaygroundCopy.HELP, { Icon(Icons.Rounded.Lightbulb, null, tint = safariGold, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)) }) {
                    lastTouch = System.currentTimeMillis()
                    when {
                        hint != null -> hintFor(hint!!)
                        a.signs.any { it.id !in progress.found } -> guideNext()
                        else -> a.guide?.let { howTo = true; say(it.clip("howTo")) }
                    }
                }
            }
            // Top right: start again, how many signs are found (and the signs found), and close
            Row(Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(top = 10.dp, end = 16.dp), verticalAlignment = Alignment.Top) {
                RoundIcon(isTablet, SafariCopy.RESTART, { Icon(Icons.Rounded.Replay, null, tint = activityInk, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)) }) { askRestart = true }
                Spacer(Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        PlaygroundCopy.found(a.signs.count { it.id in progress.found }, a.signs.size), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                        color = Color.White, maxLines = 1, modifier = Modifier.shadow(3.dp, CircleShape).background(safariGold, CircleShape).padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                    // A slot for every sign: its picture once found (tap to see its card again), a "?" until then
                    Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        a.signs.forEach { s ->
                            if (s.id in progress.found) AsyncImage(
                                a.url(s.icon), contentDescription = s.title, contentScale = ContentScale.Fit,
                                modifier = Modifier.size(28.dp).shadow(2.dp, CircleShape).clip(CircleShape).background(Color.White)
                                    .clickable(onClickLabel = s.title) { JourneySounds.play(JourneyEffect.Click); openCard(s.id, fresh = false) }
                            ) else Box(Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.55f)), contentAlignment = Alignment.Center) {
                                Text("?", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = activityInk.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
                Spacer(Modifier.width(10.dp))
                CloseButton(isTablet = isTablet, onClose = { audio?.stop(); onClose() })
            }

            // Bottom: the tool tray, each with its name; the tool in hand is ringed, and tapping it again puts it down. The
            // guided sign's tool, when another is in hand, glows with a hand tapping it.
            val btn = if (isTablet) 72.dp else 54.dp
            // While the ring of signs is up the tools are put away: every sign is found, and the ring has the room
            if (!ringShown) Row(
                Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.safeDrawing).padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TOOLS.forEachIndexed { i, (key, art) ->
                    val chosen = tool == key
                    val hinted = toolPhase && card == null && toolFor(hint!!) == key
                    val v = trayBounce.value
                    val hop = if (v < 1f) abs(sin(v * 3f * PI.toFloat() + i * 0.5f)) * 14f * (1f - v) else 0f
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.offset(y = (-hop).dp)) {
                    Box {
                    Box(
                        Modifier.size(btn).scale(if (hinted) 1f + 0.12f * beat else if (chosen) 1.08f else 1f)
                            .shadow(if (chosen) 6.dp else 3.dp, CircleShape).clip(CircleShape).background(Color.White)
                            .border(if (chosen || hinted) 4.dp else 0.dp, if (chosen || hinted) safariGold else Color.Transparent, CircleShape)
                            .clickable(onClickLabel = TOOL_NAMES[key]) {
                                JourneySounds.play(JourneyEffect.Click)
                                lastTouch = System.currentTimeMillis()
                                tool = if (chosen) null else key
                                if (hint != null && toolFor(hint!!) == tool) hintPlace = true
                            },
                        contentAlignment = Alignment.Center
                    ) { AsyncImage(a.art(art), contentDescription = TOOL_NAMES[key], contentScale = ContentScale.Fit, modifier = Modifier.size(btn * 0.72f)) }
                    if (hinted) TapHand(Modifier.align(Alignment.BottomEnd).offset(x = 16.dp, y = 10.dp))
                    }
                    Text(
                        TOOL_NAMES[key].orEmpty(), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = activityInk, maxLines = 1,
                        modifier = Modifier.padding(top = 3.dp).background(Color.White.copy(alpha = if (chosen) 1f else 0.8f), CircleShape).padding(horizontal = 8.dp, vertical = 1.dp)
                    )
                    }
                }
            }

            // ---- every sign found: the signs gather in a ring in the middle, round the button that starts the dua ----
            // It stays until the dua is said, so closing the dua's panel never leaves the child with nothing to do.
            LaunchedEffect(ringShown) {
                if (!ringShown || ringIn.take(a.signs.size).all { it.value >= 1f }) return@LaunchedEffect
                ringIn.take(a.signs.size).forEachIndexed { i, g ->
                    launch {
                        delay(i * 110L)
                        g.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 180f))
                    }
                    launch { delay(i * 110L + 380L); JourneySounds.play(JourneyEffect.Twinkle, pitch = 1f + i * 0.06f) }
                }
            }
            if (ringShown) SignsRing(
                signs = a.signs.map { Triple(it.id, a.url(it.icon), it.title) }, flight = ringIn, W = W, H = H, isTablet = isTablet,
                alifbaFont = alifbaFont, beat = beat,
                onSign = { id -> JourneySounds.play(JourneyEffect.Click); lastTouch = System.currentTimeMillis(); openCard(id, fresh = false) },
                onSay = {
                    JourneySounds.play(JourneyEffect.Click)
                    lastTouch = System.currentTimeMillis()
                    audio?.stop()
                    finaleRun += 1
                    finale = Finale.STEPS
                    scope.launch { glowAll.animateTo(0.6f, tween(600)) }
                }
            )

            // Top centre, under the bar: the dialog (the intro, a hint's prompt, the finale's lines, the outro)
            val hinted = hint?.let { a.sign(it) }
            val dialog: Pair<List<String>, String?>? = when {
                intro -> a.introLines to a.introClip?.audio
                howTo -> a.guide?.howTo.orEmpty() to a.guide?.clip("howTo")
                finale == Finale.TEXT -> a.finale.text to a.finale.clips["text"]?.audio
                hinted != null && card == null && !space -> listOf(hinted.prompt) to hinted.clip("prompt")
                else -> null
            }
            dialog?.let { (lines, clip) ->
                Column(
                    Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.safeDrawing).padding(top = if (isTablet) 78.dp else 62.dp, start = 80.dp, end = 80.dp)
                        // While a tool is being used in the picture, the dialog fades back so the sky stays clear
                        .alpha(if (windAt != null || dragCloud != null) 0.25f else 1f)
                        .widthIn(max = 560.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Color.White)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                            when {
                                intro -> {
                                    intro = false
                                    audio?.stop()
                                    store.markIntroSeen(a.id)
                                    lastTouch = System.currentTimeMillis()
                                    // The tray bounces, to show where the tools are, as how to play is said
                                    scope.launch { trayBounce.snapTo(0f); trayBounce.animateTo(1f, tween(1400, easing = LinearEasing)) }
                                    a.guide?.let { howTo = true; say(it.clip("howTo")) } ?: guideNext()
                                }
                                howTo -> { howTo = false; audio?.stop(); lastTouch = System.currentTimeMillis(); guideNext() }
                                finale == Finale.TEXT -> finale = Finale.STEPS
                                // Tapping the guide says it again
                                hint != null && finale == Finale.NONE -> hint?.let { t -> a.sign(t)?.let { say(it.clip("prompt")) } }
                            }
                        }
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(litLines(lines, litWord(clip)), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 21.sp, color = activityInk)
                    if (intro || howTo || finale == Finale.TEXT) Text(SafariCopy.TAP, fontFamily = alifbaFont, fontSize = 13.sp, color = activityInk.copy(alpha = 0.6f), textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                }
            }

            // ---- the space view: the sun and the moon, each round its own path ----
            if (space) SpaceView(
                a, isTablet, sunA, moonA, alifbaFont,
                // What to do there: the sun's loop, then the moon's, then back to the land
                line = if (orbitFound) a.guide?.spaceBack else a.guide?.space,
                lineClip = if (orbitFound) a.guide?.clip("spaceBack") else a.guide?.clip("space"),
                litWord = { litWord(it) },
                demo = when { orbitFound -> null; turnedSun < 1.6f * PI -> true; else -> false },
                onLine = { say(if (orbitFound) a.guide?.clip("spaceBack") else a.guide?.clip("space")) },
                onMove = { isSun, angle, delta ->
                lastTouch = System.currentTimeMillis()
                if (isSun) { sunA = angle; turnedSun += abs(delta) } else { moonA = angle; turnedMoon += abs(delta) }
                if (turnedSun >= 1.6f * PI && turnedMoon >= 1.6f * PI && pg?.sign("orbit")?.id !in progress.found) {
                    pulseAt = Offset(0.5f, 0.5f)
                    found("orbit")
                }
            }, onBack = { space = false })

            // ---- the finale's words to say, in a panel; at their end the outro, then the badge ----
            // It stays open through the outro, so the dua can be read to the end; Done (or close) finishes
            if (finale == Finale.STEPS || finale == Finale.OUTRO) {
                val book = remember(a) { Book(a.id, a.version, a.premium, a.storagePath, a.title, "", "", a.badgeId, a.badgeLabel, emptyList(), emptyList()) }
                val stage = remember(finaleRun) { PageStage(0, 0) }
                val words2 = remember(a) { BookInteraction.WuduThenSay("", emptyList(), a.finale.say, a.finale.outro) }
                val textSize = (H.value * 0.05f).coerceIn(16f, 24f).sp
                Box(
                    Modifier.fillMaxSize().background(Color(0x991F2A44)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp).widthIn(max = 620.dp).heightIn(max = H - 32.dp)
                            .shadow(12.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Color.White).border(3.dp, safariGold, RoundedCornerShape(26.dp))
                    ) {
                        WuduPanel(
                            book, words2, stage, textSize, alifbaFont,
                            litWord = { name -> litWord(a.finale.clips[name]?.audio) },
                            say = { names -> say(*names.map { a.finale.clips[it]?.audio }.toTypedArray()) },
                            onDoors = { finale = Finale.OUTRO }
                        )
                        if (finale == Finale.OUTRO) Text(
                            PlaygroundCopy.DONE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color.White,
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
            // The outro (the panel says it): the land glows brighter, and the panel stays until Done
            LaunchedEffect(finale) { if (finale == Finale.OUTRO) glowAll.animateTo(1f, tween(900)) }
        }

        // A sign's card: its title, lines, ayah and "Look outside!"
        card?.let { (id, fresh) ->
            a.signs.firstOrNull { it.id == id }?.let { s ->
                FindCard(
                    theme = CardTheme.SKY, title = s.title, tags = listOf(CardTag(s.ayah.ref, Icons.AutoMirrored.Rounded.MenuBook)),
                    blocks = listOf(
                        CardBlock.Read(s.text, s.clip("text").orEmpty()),
                        CardBlock.Say(s.ayah.arabic, s.ayah.transliteration, s.ayah.meaning, listOfNotNull(s.clip("ayahArabic"), s.clip("ayahMeaning"))),
                        CardBlock.Tip(PlaygroundCopy.LOOK, s.lookOutside, s.clip("look").orEmpty())
                    ),
                    alifbaFont = alifbaFont, from = lastPointer, progress = { audio?.progress() }, play = { clips -> say(*clips.toTypedArray()) },
                    action = if (fresh) CardAction(PlaygroundCopy.ADD, Icons.Rounded.CollectionsBookmark) { card = null; audio?.stop(); afterCard() }
                        else CardAction(PlaygroundCopy.CLOSE, Icons.Rounded.Close) { card = null; audio?.stop(); afterCard() },
                    onClose = { card = null; audio?.stop(); afterCard() }
                ) { m -> AsyncImage(a.url(s.icon), contentDescription = null, contentScale = ContentScale.Fit, modifier = m) }
            }
        }

        // Start again: the land goes back to how it was and the intro plays again; the badge stays
        if (askRestart) SafariConfirm(alifbaFont, onKeep = { askRestart = false }, body = PlaygroundCopy.RESTART_BODY, icon = Icons.Rounded.Replay, theme = CardTheme.SKY) {
            askRestart = false
            card = null; finale = Finale.NONE; hint = null; tool = null; space = false
            dragCloud = null; windAt = null; storming = false; nightReached = false
            sunT = SUN_START; sunA = (-PI / 2).toFloat(); moonA = (PI / 2).toFloat(); turnedSun = 0f; turnedMoon = 0f
            audio?.stop()
            val p = progress.copy(found = emptySet(), finaleDone = false)
            save(p)
            scope.launch {
                restore(p, a)
                glowAll.snapTo(0f)
                ringIn.forEach { it.snapTo(0f) }
                cloudX.forEachIndexed { i, c -> c.snapTo(CLOUDS[i].x) }
            }
            lastTouch = System.currentTimeMillis()
            if (a.introLines.isNotEmpty()) intro = true
        }

        if (celebrate) SafariBadge(a.badgeId, a.badgeLabel, alifbaFont) { celebrate = false }
    }
}

/** A picture centred on (cx, cy), w by h */
@Composable
private fun Pic(url: String, cx: Dp, cy: Dp, w: Dp, h: Dp, modifier: Modifier = Modifier) {
    AsyncImage(url, contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.offset(cx - w / 2, cy - h / 2).size(w, h).then(modifier))
}

/**
 * The space view: deep space, and the sun and the moon each on its own dashed loop, side by side, never touching.
 * Dragging moves whichever is nearer the finger round its own loop; [onMove] gets which, its new angle and how far
 * it turned.
 */
@Composable
private fun SpaceView(
    a: Playground, isTablet: Boolean, sunA: Float, moonA: Float, alifbaFont: FontFamily,
    line: String?, lineClip: String?, litWord: (String?) -> Int?,
    /** Which loop the guiding hand goes round: true the sun's, false the moon's, null none (the sign is found) */
    demo: Boolean?, onLine: () -> Unit,
    onMove: (Boolean, Float, Float) -> Unit, onBack: () -> Unit
) {
    Box(Modifier.fillMaxSize().background(Color(0xFF1E2550)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}) {
        AsyncImage(a.art("space"), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        BoxWithConstraints(Modifier.align(Alignment.Center).padding(top = 40.dp)) {
            val side = minOf(maxWidth, maxHeight) * 0.92f
            var movingSun by remember { mutableStateOf(true) }
            val nowSun by rememberUpdatedState(sunA)
            val nowMoon by rememberUpdatedState(moonA)
            val move by rememberUpdatedState(onMove)
            Box(
                Modifier.size(side).pointerInput(Unit) {
                    fun angleOf(p: Offset, cx: Float, cy: Float) = atan2(p.y / size.height - cy, p.x / size.width - cx)
                    var last = 0f
                    detectDragGestures(onDragStart = { p ->
                        val fx = p.x / size.width
                        val fy = p.y / size.height
                        val s = Offset(Tracks.SUN_X + Tracks.SUN_R * cos(nowSun), Tracks.SUN_Y + Tracks.SUN_R * sin(nowSun))
                        val m = Offset(Tracks.MOON_X + Tracks.MOON_R * cos(nowMoon), Tracks.MOON_Y + Tracks.MOON_R * sin(nowMoon))
                        movingSun = hypot(fx - s.x, fy - s.y) <= hypot(fx - m.x, fy - m.y)
                        last = if (movingSun) nowSun else nowMoon
                    }) { change, _ ->
                        change.consume()
                        val target = if (movingSun) angleOf(change.position, Tracks.SUN_X, Tracks.SUN_Y) else angleOf(change.position, Tracks.MOON_X, Tracks.MOON_Y)
                        var delta = (target - last) % (2 * PI.toFloat())
                        if (delta > PI) delta -= 2 * PI.toFloat() else if (delta < -PI) delta += 2 * PI.toFloat()
                        last += delta
                        move(movingSun, last, delta)
                    }
                }
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val line = Stroke(3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12.dp.toPx(), 9.dp.toPx())), cap = StrokeCap.Round)
                    drawCircle(Color.White.copy(alpha = 0.6f), Tracks.SUN_R * size.width, Offset(Tracks.SUN_X * size.width, Tracks.SUN_Y * size.height), style = line)
                    drawCircle(Color.White.copy(alpha = 0.6f), Tracks.MOON_R * size.width, Offset(Tracks.MOON_X * size.width, Tracks.MOON_Y * size.height), style = line)
                }
                val s = Offset(Tracks.SUN_X + Tracks.SUN_R * cos(sunA), Tracks.SUN_Y + Tracks.SUN_R * sin(sunA))
                val m = Offset(Tracks.MOON_X + Tracks.MOON_R * cos(moonA), Tracks.MOON_Y + Tracks.MOON_R * sin(moonA))
                Pic(a.art("sun"), side * s.x, side * s.y, side * Tracks.SUN_SIZE, side * Tracks.SUN_SIZE)
                Pic(a.art("moon"), side * m.x, side * m.y, side * Tracks.MOON_SIZE, side * Tracks.MOON_SIZE)
                // The guiding hand, going round the loop to drag along next
                demo?.let { onSun ->
                    val (cx, cy, r, from) = if (onSun) listOf(Tracks.SUN_X, Tracks.SUN_Y, Tracks.SUN_R, sunA) else listOf(Tracks.MOON_X, Tracks.MOON_Y, Tracks.MOON_R, moonA)
                    GhostDrag((0..16).map { k -> val t = from + k / 16f * 2f * PI.toFloat(); Offset(cx + r * cos(t), cy + r * sin(t)) }, side, side)
                }
            }
        }
        Box(Modifier.align(Alignment.TopStart).windowInsetsPadding(WindowInsets.safeDrawing).padding(start = 16.dp, top = 10.dp)) {
            // Once its sign is found, the way back rings
            val beat by rememberInfiniteTransition(label = "spaceBeat").animateFloat(0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "spaceBeatT")
            if (demo == null) Box(Modifier.size(if (isTablet) 70.dp else 58.dp).offset((-7).dp, (-7).dp).scale(0.9f + 0.2f * beat).border(4.dp, safariGold, CircleShape))
            RoundIcon(isTablet, PlaygroundCopy.BACK, { Icon(Icons.Rounded.Public, null, tint = activityInk, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)) }) { onBack() }
            if (demo == null) TapHand(Modifier.offset(x = 18.dp, y = 22.dp))
        }
        // What to do here, at the top; a tap says it again
        line?.let { text ->
            Text(
                litLines(listOf(text), litWord(lineClip)), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 21.sp, color = activityInk,
                modifier = Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.safeDrawing).padding(top = 10.dp, start = 90.dp, end = 90.dp)
                    .widthIn(max = 560.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Color.White)
                    .clickable { onLine() }.padding(horizontal = 18.dp, vertical = 10.dp)
            )
        }
    }
}

/**
 * The guiding hand: it moves along the drag to make, over and over, leaving a dotted trail; [points] are shares of a
 * [w] by [h] area
 */
@Composable
private fun GhostDrag(points: List<Offset>, w: Dp, h: Dp) {
    if (points.size < 2) return
    val t by rememberInfiniteTransition(label = "ghost").animateFloat(0f, 1.35f, infiniteRepeatable(tween(2400, easing = LinearEasing)), label = "ghostT")
    val k = t.coerceAtMost(1f)
    Canvas(Modifier.fillMaxSize()) {
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(points[0].x * w.toPx(), points[0].y * h.toPx())
            points.drop(1).forEach { lineTo(it.x * w.toPx(), it.y * h.toPx()) }
        }
        drawPath(path, Color.White.copy(alpha = 0.85f), style = Stroke(5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 10.dp.toPx())), cap = StrokeCap.Round))
        // An arrowhead at the end, so the way to go is clear
        val end = points.last()
        val before = points[points.size - 2]
        val ang = atan2((end.y - before.y) * h.toPx(), (end.x - before.x) * w.toPx())
        val tip = Offset(end.x * w.toPx(), end.y * h.toPx())
        val len = 16.dp.toPx()
        for (side in listOf(-1f, 1f)) {
            val a2 = ang + PI.toFloat() + side * 0.5f
            drawLine(Color.White, tip, tip + Offset(cos(a2) * len, sin(a2) * len), strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
        }
    }
    val p = along(points, k)
    // The hand, pressed while it moves, lifting at the end
    Box(
        Modifier.offset(w * p.x - 23.dp, h * p.y - 8.dp).size(46.dp).alpha(if (t > 1f) (1.35f - t) / 0.35f else 1f)
            .shadow(4.dp, CircleShape).background(Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) { Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = activityInk, modifier = Modifier.size(30.dp)) }
}

/** Lines as one text, with the word being said lit up (words split on spaces, as the timings are) */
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

/**
 * Every sign found: the signs' pictures fly from their slots at the top right into a ring in the middle of the sky
 * ([flight], each 0 to 1), each one tappable to see its card again, round a big gold button that starts the dua. It
 * keeps clear of the dialog above and the tray below. iOS: SignsRing.
 */
@Composable
private fun BoxScope.SignsRing(
    signs: List<Triple<String, String, String>>, flight: List<Animatable<Float, *>>, W: Dp, H: Dp, isTablet: Boolean,
    alifbaFont: FontFamily, beat: Float, onSign: (String) -> Unit, onSay: () -> Unit
) {
    val n = signs.size
    val bandTop = (if (isTablet) 78.dp else 62.dp) + (if (isTablet) 100.dp else 86.dp)
    // The tool tray is put away while the ring is up
    val bandBottom = H - 24.dp
    val band = (bandBottom - bandTop).coerceAtLeast(160.dp)
    val icon = (band * 0.24f).coerceIn(38.dp, 72.dp)
    val radius = minOf(band / 2 - icon / 2 - 2.dp, 180.dp, W * 0.25f)
    val cx = W / 2
    val cy = bandTop + band / 2
    val button = minOf(radius * 2 - icon - 14.dp, 170.dp)
    // The scene dims a little, so the ring stands out
    Box(Modifier.fillMaxSize().background(Color(0x401F2A44)))
    // The button in the middle: it comes once the signs have gathered
    val ready = flight.getOrNull(n - 1)?.value ?: 1f
    Box(Modifier.offset(cx - button / 2, cy - button / 2).size(button).alpha(ready.coerceIn(0f, 1f)).scale((0.6f + 0.4f * ready.coerceIn(0f, 1f)) * (1f + 0.05f * beat))) {
        Box(
            Modifier.fillMaxSize().shadow(8.dp, CircleShape).clip(CircleShape).background(safariGold).border(4.dp, Color.White, CircleShape)
                .clickable(onClickLabel = PlaygroundCopy.SAY_DUA, onClick = onSay),
            contentAlignment = Alignment.Center
        ) {
            Text(
                PlaygroundCopy.SAY_DUA, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center,
                fontSize = (button.value * 0.17f).coerceIn(14f, 26f).sp, lineHeight = (button.value * 0.2f).coerceIn(16f, 30f).sp,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
        }
        if (ready >= 1f) TapHand(Modifier.align(Alignment.BottomEnd).offset(x = 6.dp, y = 6.dp))
    }
    // The signs, each flying from its slot at the top right (where it was kept) to its place in the ring
    signs.forEachIndexed { i, (id, url, title) ->
        val g = flight.getOrNull(i)?.value ?: 1f
        val angle = (-90f + 360f * i / n) * PI.toFloat() / 180f
        val toX = cx + radius * cos(angle)
        val toY = cy + radius * sin(angle)
        val fromX = W - 16.dp - (if (isTablet) 70.dp else 58.dp) - 10.dp - 32.dp * (n - i) + 16.dp
        val fromY = 60.dp
        val size = 28.dp + (icon - 28.dp) * g.coerceIn(0f, 1f)
        Box(
            Modifier.offset(fromX + (toX - fromX) * g - size / 2, fromY + (toY - fromY) * g - size / 2).size(size)
                .shadow(4.dp, CircleShape).clip(CircleShape).background(Color.White).border(3.dp, safariGold, CircleShape)
                .clickable(onClickLabel = title) { onSign(id) },
            contentAlignment = Alignment.Center
        ) { AsyncImage(url, contentDescription = title, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(size * 0.12f)) }
    }
}
