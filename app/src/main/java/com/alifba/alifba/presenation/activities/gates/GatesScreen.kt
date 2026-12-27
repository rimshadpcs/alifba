package com.alifba.alifba.presenation.activities.gates

import android.app.Application
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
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
import com.alifba.alifba.R
import com.alifba.alifba.presenation.activities.ScenePictures
import com.alifba.alifba.presenation.activities.firstPictures
import com.alifba.alifba.presenation.activities.laterPictures
import com.alifba.alifba.presenation.activities.CloseButton
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.books.Book
import com.alifba.alifba.presenation.activities.books.BookInteraction
import com.alifba.alifba.presenation.activities.books.PageStage
import com.alifba.alifba.presenation.activities.books.QuizPage
import com.alifba.alifba.presenation.activities.books.WordTimes
import com.alifba.alifba.presenation.activities.books.WuduPanel
import com.alifba.alifba.presenation.activities.books.archPath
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
import kotlin.math.sin

// Gates of Jannah: one wide, calm garden scene with a softly glowing path and eight tall arched doors along it, each
// with a small sign over its arch; then the finale arch, and a quiz gate with a "?" at the very end. It scrolls sideways when the doors don't fit. The first time, the intro is said in
// the dialog at the bottom; after a quiet spell the next closed door glows. Tapping a door swings it open in 3D
// with a soft chime and warm light onto its gate's scene, and the gate's card opens: its name in English and Arabic,
// where the name comes from, its lines, and a deed to do today with "I did it!", which puts a gold star over the door
// (one a day for each gate). Once all eight are open a larger arch appears after them; tapping it
// runs the finale: the wudu steps, the shahadah, then every door glows brighter as the outro plays, and the badge
// comes down like a stamp the first time ("Wudu ready"). Then the quiz gate opens: its questions, one at a time, and
// at the end the "Gate opener" badge, the first time. iOS: GatesScreen.swift.

private object GatesCopy {
    fun opened(n: Int, of: Int) = "$n / $of opened"
    const val FROM_HADITH = "From hadith"
    const val SCHOLARS = "Scholars mention"
    const val DEED = "A deed I can do today"
    const val DID_IT = "Done!"
    const val DONE_TODAY = "Done today"
    const val FINALE = "The ninth arch"
    const val QUIZ = "The quiz gate"
    const val RESTART_BODY = "All the doors will close again. Your stars and your badges are safe."
}

/** Where things stand in the scene, as shares of its height (sizes) and width (places); the placeholders match */
private const val SCENE_RATIO = 3900f / 900f
private const val PATH_Y = 0.86f
private const val DOOR_H = 0.50f
private const val FINALE_X = 0.79f
/** The quiz gate stands at the very end of the path, after the finale arch */
private const val QUIZ_X = 0.92f
private const val FINALE_H = 0.64f
private const val FINALE_RATIO = 600f / 840f
private const val SYMBOL = 0.08f
private const val STAR = 0.055f
private const val DOOR_MS = 1000
private const val SWING = 104f
/** The eight gates, along the path */
private fun gateX(i: Int) = 0.06f + 0.088f * i

private val warmLight = Color(0xFFFFE9A8)
private val frameCream = Color(0xFFFBF3E3)
private val readingHighlight = Color(0xFFFFE08A)

/** The finale, in turn: its lines in the dialog, the wudu and the shahadah in their panel, then the outro */
private enum class Finale { NONE, TEXT, STEPS, OUTRO }

@Composable
fun GatesScreen(activityId: String, alifbaFont: FontFamily, isTablet: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { GatesStore(context) }
    var act by remember(activityId) { mutableStateOf<GatesActivity?>(null) }
    var failed by remember(activityId) { mutableStateOf(false) }
    var progress by remember(activityId) { mutableStateOf(GatesProgress()) }
    var introAt by remember(activityId) { mutableIntStateOf(-1) }
    /** The gate whose card is open */
    var card by remember { mutableStateOf<String?>(null) }
    /** The door swinging open now */
    var opening by remember { mutableStateOf<String?>(null) }
    var finale by remember { mutableStateOf(Finale.NONE) }
    var finaleRun by remember { mutableIntStateOf(0) }
    /** How brightly every door glows: up to 1 as the outro plays, then a soft glow once the finale is done */
    val glowAll = remember { Animatable(0f) }
    /** The finale arch appearing, from 0 to 1 */
    val arch = remember { Animatable(0f) }
    /** The star just put over a door, springing in */
    var popped by remember { mutableStateOf<String?>(null) }
    val pop = remember { Animatable(1f) }
    /** The badge coming down like a stamp now */
    var celebrate by remember { mutableStateOf<String?>(null) }
    var askRestart by remember { mutableStateOf(false) }
    var restartTick by remember { mutableIntStateOf(0) }
    /** The quiz gate's questions are showing; each time anew */
    var quizOpen by remember { mutableStateOf(false) }
    var quizRun by remember { mutableIntStateOf(0) }
    /** The quiz gate shaking, when tapped before every door is open */
    val shake = remember { Animatable(0f) }
    var lastTouch by remember { mutableLongStateOf(System.currentTimeMillis()) }
    /** What glows after a quiet spell: a gate's id, or "finale" for the ninth arch */
    var hint by remember { mutableStateOf<String?>(null) }
    var lastPointer by remember { mutableStateOf<Offset?>(null) }
    val words = remember { mutableStateMapOf<String, WordTimes>() }
    /** The clip playing and the word being said in it */
    var lit by remember { mutableStateOf<Pair<String, Int>?>(null) }
    val doors = remember(act) { (act?.gates.orEmpty() + listOfNotNull(act?.quiz?.gate)).associate { it.id to Animatable(0f) } }

    LaunchedEffect(activityId) {
        JourneySounds.load(context)
        val loaded = try {
            FirebaseFirestore.getInstance().collection("activities").document(activityId).get().await().data?.let { GatesActivity.fromFirestore(activityId, it) }
        } catch (e: Exception) {
            Log.w("Gates", "Couldn't load activities/$activityId", e)
            null
        }
        if (loaded == null) { failed = true; return@LaunchedEffect }
        // Its pictures first, behind the spinner, so the place comes up whole
        ScenePictures.ready(context, loaded.firstPictures)
        val p = store.load(activityId, loaded.gates.map { it.id } + listOfNotNull(loaded.quiz?.gate?.id), loaded.badgeId)
        progress = p
        act = loaded
        ScenePictures.fetchAhead(context, loaded.laterPictures)
        if (p.finaleDone || loaded.archDue(p)) arch.snapTo(1f)
        if (p.finaleDone) glowAll.snapTo(0.4f)
        // The intro, the first time only
        if (!store.introSeen(activityId) && p.opened.isEmpty() && !p.finaleDone && loaded.intro.isNotEmpty()) introAt = 0
    }
    LaunchedEffect(doors, progress.opened) { doors.forEach { (id, a) -> if (id in progress.opened && id != opening) a.snapTo(1f) } }

    val audio = remember(act) { act?.let { a -> JourneyAudio(context, scope, a.storagePath, a.version) { a.url(it) } } }
    DisposableEffect(audio) { onDispose { audio?.stop() } }
    // Every clip's word timings, kept beside the clips for offline
    LaunchedEffect(audio) {
        val a = act ?: return@LaunchedEffect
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
    LaunchedEffect(introAt, act) { act?.let { a -> a.intro.getOrNull(introAt)?.let { say(it.clip?.audio) } } }

    fun save(p: GatesProgress) {
        progress = p
        val id = act?.id ?: return
        scope.launch { store.save(id, p) }
    }

    BackHandler {
        when {
            celebrate != null -> Unit
            askRestart -> askRestart = false
            quizOpen -> { quizOpen = false; audio?.stop() }
            card != null -> { card = null; audio?.stop() }
            finale == Finale.STEPS || finale == Finale.TEXT -> { finale = Finale.NONE; audio?.stop() }
            else -> onClose()
        }
    }

    Box(Modifier.fillMaxSize().background(Color(0xFFDDEFF8)).pointerInput(Unit) { trackTouches { lastPointer = it; lastTouch = System.currentTimeMillis(); hint = null } }) {
        val a = act
        if (a == null) {
            if (failed) Text(SafariCopy.UNAVAILABLE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = activityInk, modifier = Modifier.align(Alignment.Center))
            else CircularProgressIndicator(color = activityInk, modifier = Modifier.align(Alignment.Center))
            CloseButton(isTablet = isTablet, onClose = onClose, modifier = Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp))
            return@Box
        }
        val allOpen = a.gates.all { it.id in progress.opened }

        /** Gives a badge the first time: it comes down like a stamp, and joins the child's achievements */
        fun award(id: String) {
            if (id.isEmpty()) return
            celebrate = id
            scope.launch { (context.applicationContext as? Application)?.let { JourneyAchievements(it).award(listOf(id), a.title) } }
        }

        /** Done with a card: once every door is open, the finale arch appears after them */
        fun afterCard(scrollTo: suspend (Float) -> Unit) {
            if (!allOpen || arch.value > 0f) return
            scope.launch {
                delay(350)
                scrollTo(FINALE_X)
                JourneySounds.play(JourneyEffect.Sparkle)
                arch.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 120f))
            }
        }

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val density = LocalDensity.current
            val unit = maxHeight
            val screenH = maxHeight
            val sceneW = maxOf(maxWidth, maxHeight * SCENE_RATIO)
            val scenePx = with(density) { sceneW.toPx() }
            val screenPx = with(density) { maxWidth.toPx() }
            val scroll = rememberScrollState()
            val beat by rememberInfiniteTransition(label = "gatesGlow").animateFloat(0f, 1f, infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "gatesGlowT")
            LaunchedEffect(restartTick) { if (restartTick > 0) scroll.animateScrollTo(0, tween(700, easing = FastOutSlowInEasing)) }
            suspend fun scrollTo(x: Float) = scroll.animateScrollTo((x * scenePx - screenPx / 2f).toInt().coerceIn(0, scroll.maxValue), tween(800, easing = FastOutSlowInEasing))

            // After a quiet spell, the next closed door glows (brought on screen if it isn't), or the ninth arch
            LaunchedEffect(a.id) {
                while (true) {
                    delay(1000)
                    val quiet = System.currentTimeMillis() - lastTouch >= a.hintAfterSeconds * 1000L
                    // The next closed door, then the finale arch, then the quiz gate
                    val next = if (!quiet || card != null || finale != Finale.NONE || introAt >= 0 || celebrate != null || opening != null || quizOpen) null
                        else a.gates.indexOfFirst { it.id !in progress.opened }.let { i ->
                            when {
                                i >= 0 -> a.gates[i].id
                                !progress.finaleDone && arch.value >= 1f -> "finale"
                                a.quiz != null && !progress.quizDone -> a.quiz.gate.id
                                else -> null
                            }
                        }
                    if (next != null && next != hint) {
                        hint = next
                        val x = when (next) {
                            "finale" -> FINALE_X
                            a.quiz?.gate?.id -> QUIZ_X
                            else -> gateX(a.gates.indexOfFirst { it.id == next })
                        }
                        if (x * scenePx !in scroll.value.toFloat()..(scroll.value + screenPx)) launch { scrollTo(x) }
                    } else if (next == null) hint = null
                }
            }
            // The outro: every door glows brighter as the path is panned across, then the finale is done
            LaunchedEffect(finale) {
                if (finale != Finale.OUTRO) return@LaunchedEffect
                launch { glowAll.animateTo(1f, tween(900)) }
                launch { scroll.animateScrollTo(0, tween(500)); scroll.animateScrollTo(scroll.maxValue, tween(5200, easing = LinearEasing)) }
                delay(1200)
                var waited = 0
                while (audio?.progress() != null && waited < 30_000) { delay(200); waited += 200 }
                delay(600)
                finale = Finale.NONE
                glowAll.animateTo(0.4f, tween(800))
                if (a.quiz != null) {
                    // The wudu's own badge, the first time; then the quiz gate is ready at the end of the path
                    val first = a.finale.badgeId.isNotEmpty() && progress.wuduBadge != a.finale.badgeId
                    save(progress.copy(finaleDone = true, wuduBadge = a.finale.badgeId.ifEmpty { progress.wuduBadge }))
                    if (first) award(a.finale.badgeId)
                    if (!progress.quizDone) {
                        scrollTo(QUIZ_X)
                        JourneySounds.play(JourneyEffect.Sparkle)
                        hint = a.quiz.gate.id
                    }
                } else {
                    val first = progress.badge != a.badgeId
                    save(progress.copy(finaleDone = true, badge = a.badgeId))
                    if (first) award(a.badgeId)
                }
            }

            Box(Modifier.fillMaxSize().horizontalScroll(scroll, enabled = finale != Finale.OUTRO)) {
                Box(Modifier.width(sceneW).fillMaxHeight()) {
                    AsyncImage(a.url(a.scene), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
                    val base = unit * PATH_Y
                    a.gates.forEachIndexed { i, g ->
                        val h = unit * DOOR_H
                        val opened = g.id in progress.opened
                        val hinting = hint == g.id
                        GateDoor(
                            a, g, x = sceneW * gateX(i), base = base, w = h * (g.door.w / g.door.h), h = h, unit = unit,
                            open = doors[g.id]?.value ?: 0f, opened = opened,
                            glow = maxOf(if (hinting) 0.55f + 0.45f * beat else 0f, glowAll.value * (0.75f + 0.25f * beat)),
                            stars = progress.deedStars[g.id]?.size ?: 0, pop = if (popped == g.id) pop.value else 1f,
                            onTap = {
                                lastTouch = System.currentTimeMillis(); hint = null
                                when {
                                    introAt >= 0 || finale != Finale.NONE || opening != null -> Unit
                                    opened -> { card = g.id; say(g.textClip?.audio, g.deedClip?.audio) }
                                    else -> {
                                        opening = g.id
                                        JourneySounds.play(JourneyEffect.Twinkle)
                                        scope.launch {
                                            doors[g.id]?.animateTo(1f, tween(DOOR_MS, easing = FastOutSlowInEasing))
                                            save(progress.copy(opened = progress.opened + g.id))
                                            opening = null
                                            delay(250)
                                            card = g.id
                                            say(g.textClip?.audio, g.deedClip?.audio)
                                        }
                                    }
                                }
                            }
                        )
                    }
                    // The quiz gate, a "?" over it, at the very end of the path: it opens once the finale is done
                    a.quiz?.let { quiz ->
                        val g = quiz.gate
                        val h = unit * DOOR_H
                        val opened = g.id in progress.opened
                        GateDoor(
                            a, g, x = sceneW * QUIZ_X, base = base, w = h * (g.door.w / g.door.h), h = h, unit = unit,
                            open = doors[g.id]?.value ?: 0f, opened = opened,
                            glow = maxOf(if (hint == g.id) 0.55f + 0.45f * beat else 0f, glowAll.value * (0.75f + 0.25f * beat)),
                            stars = 0, pop = 1f, locked = !progress.finaleDone, shake = shake.value,
                            onTap = {
                                lastTouch = System.currentTimeMillis(); hint = null
                                when {
                                    introAt >= 0 || finale != Finale.NONE || opening != null -> Unit
                                    // Not yet: it shakes, and what comes first glows (the next closed door, or the arch)
                                    !progress.finaleDone -> {
                                        JourneySounds.play(JourneyEffect.Click)
                                        scope.launch { shake.snapTo(0f); shake.animateTo(1f, tween(500)) }
                                        val next = a.gates.firstOrNull { it.id !in progress.opened }
                                        if (next != null) {
                                            hint = next.id
                                            scope.launch { scrollTo(gateX(a.gates.indexOf(next))) }
                                        } else if (arch.value > 0f) {
                                            hint = "finale"
                                            scope.launch { scrollTo(FINALE_X) }
                                        }
                                    }
                                    opened -> { quizRun += 1; quizOpen = true }
                                    else -> {
                                        opening = g.id
                                        JourneySounds.play(JourneyEffect.Twinkle)
                                        scope.launch {
                                            doors[g.id]?.animateTo(1f, tween(DOOR_MS, easing = FastOutSlowInEasing))
                                            save(progress.copy(opened = progress.opened + g.id))
                                            opening = null
                                            delay(250)
                                            quizRun += 1
                                            quizOpen = true
                                        }
                                    }
                                }
                            }
                        )
                    }
                    // The finale arch, once every door is open, glowing gently
                    if (arch.value > 0f) {
                        val h = unit * FINALE_H
                        val w = h * FINALE_RATIO
                        val x = sceneW * FINALE_X
                        val k = arch.value
                        val g = if (hint == "finale") 0.6f + 0.4f * beat else 0.35f + 0.25f * beat
                        Box(Modifier.offset(x - w, base - h * 1.15f).size(w * 2, h * 1.35f).alpha(g * k.coerceIn(0f, 1f)).background(Brush.radialGradient(listOf(warmLight, warmLight.copy(alpha = 0f)))))
                        AsyncImage(
                            a.url(a.finaleArch), contentDescription = GatesCopy.FINALE, contentScale = ContentScale.FillBounds,
                            modifier = Modifier.offset(x - w / 2, base - h).size(w, h)
                                .graphicsLayer { transformOrigin = TransformOrigin(0.5f, 1f); scaleX = 0.6f + 0.4f * k; scaleY = 0.6f + 0.4f * k; alpha = k.coerceIn(0f, 1f) }
                                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, enabled = k > 0.9f && finale == Finale.NONE && card == null) {
                                    lastTouch = System.currentTimeMillis(); hint = null
                                    finaleRun += 1
                                    finale = Finale.TEXT
                                    say(a.finale.clips["text"]?.audio)
                                }
                        )
                    }
                }
            }

            // Top: start again, how many doors are open, and close
            Row(
                Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(top = 10.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundIcon(isTablet, SafariCopy.RESTART, { Icon(Icons.Rounded.Replay, null, tint = activityInk, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)) }) { askRestart = true }
                Spacer(Modifier.width(10.dp))
                Text(
                    GatesCopy.opened(a.gates.count { it.id in progress.opened }, a.gates.size), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                    color = Color.White, maxLines = 1, modifier = Modifier.shadow(3.dp, CircleShape).background(safariGold, CircleShape).padding(horizontal = 14.dp, vertical = 7.dp)
                )
                Spacer(Modifier.width(10.dp))
                CloseButton(isTablet = isTablet, onClose = { audio?.stop(); onClose() })
            }

            // Bottom: the dialog (the intro, the finale's lines, the outro)
            val dialog: Pair<List<String>, String?>? = when {
                introAt >= 0 -> a.intro.getOrNull(introAt)?.let { it.lines to it.clip?.audio }
                finale == Finale.TEXT -> a.finale.text to a.finale.clips["text"]?.audio
                finale == Finale.OUTRO -> listOf(a.finale.outro) to a.finale.clips["outro"]?.audio
                else -> null
            }
            dialog?.let { (lines, clip) ->
                Column(
                    Modifier.align(Alignment.BottomStart).windowInsetsPadding(WindowInsets.safeDrawing).padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
                        .widthIn(max = 560.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Color.White)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                            when {
                                introAt >= 0 -> if (introAt + 1 < a.intro.size) introAt += 1 else {
                                    introAt = -1; audio?.stop(); store.markIntroSeen(a.id); lastTouch = System.currentTimeMillis()
                                }
                                finale == Finale.TEXT -> { finale = Finale.STEPS; say(a.finale.clips["prompt"]?.audio) }
                                else -> Unit
                            }
                        }
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(litLines(lines, litWord(clip)), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 21.sp, color = activityInk)
                    if (finale != Finale.OUTRO) Text(SafariCopy.TAP, fontFamily = alifbaFont, fontSize = 13.sp, color = activityInk.copy(alpha = 0.6f), textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                }
            }

            // The finale's wudu and shahadah, in a panel over the scene; at its end the panel goes and every door glows
            if (finale == Finale.STEPS) {
                val book = remember(a) {
                    Book(a.id, a.version, a.premium, a.storagePath, a.title, "", "", a.badgeId, a.badgeLabel, emptyList(), emptyList())
                }
                val stage = remember(finaleRun) { PageStage(0, a.finale.steps.size) }
                val wudu = remember(a) { BookInteraction.WuduThenSay(a.finale.prompt, a.finale.steps, a.finale.say, a.finale.outro) }
                val textSize = (screenH.value * 0.05f).coerceIn(16f, 24f).sp
                Box(
                    Modifier.fillMaxSize().background(Color(0x991F2A44)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp).widthIn(max = 620.dp).heightIn(max = screenH - 32.dp)
                            .shadow(12.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Color.White).border(3.dp, safariGold, RoundedCornerShape(26.dp))
                    ) {
                        WuduPanel(
                            book, wudu, stage, textSize, alifbaFont,
                            litWord = { name -> litWord(a.finale.clips[name]?.audio) },
                            say = { names -> say(*names.map { a.finale.clips[it]?.audio }.toTypedArray()) },
                            onDoors = { finale = Finale.OUTRO }
                        )
                        Box(
                            Modifier.align(Alignment.TopEnd).padding(10.dp).size(36.dp).clip(CircleShape).background(activityInk)
                                .clickable(onClickLabel = SafariCopy.CLOSE) { JourneySounds.play(JourneyEffect.Click); finale = Finale.NONE; audio?.stop() },
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Rounded.Close, contentDescription = SafariCopy.CLOSE, tint = Color.White, modifier = Modifier.size(20.dp)) }
                    }
                }
            }

            // The quiz gate's questions, one at a time, in a panel over the scene
            if (quizOpen) a.quiz?.let { quiz ->
                val book = remember(a) {
                    Book(a.id, a.version, a.premium, a.storagePath, a.title, "", "", a.badgeId, a.badgeLabel, emptyList(), quiz.questions)
                }
                val textSize = (screenH.value * 0.05f).coerceIn(16f, 24f).sp
                Box(
                    Modifier.fillMaxSize().background(Color(0x991F2A44)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp).widthIn(max = 620.dp).heightIn(max = screenH - 32.dp)
                            .shadow(12.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Color.White).border(3.dp, safariGold, RoundedCornerShape(26.dp))
                    ) {
                        key(quizRun) {
                            QuizPage(
                                book, textSize * 0.92f, alifbaFont, readToMe = true, active = true,
                                litWord = { name -> litWord(quiz.clips[name]?.audio) },
                                say = { names -> say(*names.map { quiz.clips[it]?.audio }.toTypedArray()) },
                                onDone = { results ->
                                    quizOpen = false
                                    audio?.stop()
                                    // The end: the "Gate opener" badge, the first time
                                    val first = progress.badge != a.badgeId
                                    save(progress.copy(quizDone = true, quizResults = results, badge = a.badgeId))
                                    if (first) award(a.badgeId)
                                }
                            )
                        }
                        Box(
                            Modifier.align(Alignment.TopEnd).padding(10.dp).size(36.dp).clip(CircleShape).background(activityInk)
                                .clickable(onClickLabel = SafariCopy.CLOSE) { JourneySounds.play(JourneyEffect.Click); quizOpen = false; audio?.stop() },
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Rounded.Close, contentDescription = SafariCopy.CLOSE, tint = Color.White, modifier = Modifier.size(20.dp)) }
                    }
                }
            }

            // A gate's card
            a.gates.firstOrNull { it.id == card }?.let { g ->
                val done = progress.starredToday(g.id)
                val hadith = g.nameSource == "hadith"
                FindCard(
                    theme = CardTheme.GATES, title = "${g.gateName} · ${g.gateNameAr}",
                    tags = listOfNotNull(
                        CardTag(if (hadith) GatesCopy.FROM_HADITH else GatesCopy.SCHOLARS, if (hadith) Icons.Rounded.FormatQuote else Icons.AutoMirrored.Rounded.MenuBook),
                        if (done) CardTag(GatesCopy.DONE_TODAY, Icons.Rounded.Star) else null
                    ),
                    blocks = listOf(CardBlock.Read(g.text, g.textClip?.audio.orEmpty()), CardBlock.Tip(GatesCopy.DEED, g.deed, g.deedClip?.audio.orEmpty())),
                    alifbaFont = alifbaFont, from = lastPointer, progress = { audio?.progress() }, play = { clips -> say(*clips.toTypedArray()) },
                    // "Done!": a gold star over the door, one a day; it never blocks anything
                    action = if (done) null else CardAction(GatesCopy.DID_IT, Icons.Rounded.Star) {
                        card = null
                        audio?.stop()
                        save(progress.withStar(g.id))
                        JourneySounds.play(JourneyEffect.Sparkle)
                        popped = g.id
                        scope.launch { pop.snapTo(0f); pop.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = 260f)) }
                        afterCard { x -> scrollTo(x) }
                    },
                    onClose = { card = null; audio?.stop(); afterCard { x -> scrollTo(x) } }
                ) { m -> AsyncImage(a.url(g.symbol), contentDescription = null, contentScale = ContentScale.Fit, modifier = m) }
            }
        }

        // Start again: every door closes and the intro plays again; the stars and the badge stay
        if (askRestart) SafariConfirm(alifbaFont, onKeep = { askRestart = false }, body = GatesCopy.RESTART_BODY, icon = Icons.Rounded.Replay, theme = CardTheme.GATES) {
            askRestart = false
            card = null; finale = Finale.NONE; hint = null; opening = null; quizOpen = false
            audio?.stop()
            save(progress.copy(opened = emptySet(), finaleDone = false, quizDone = false, quizResults = emptyList()))
            scope.launch {
                doors.values.forEach { it.snapTo(0f) }
                arch.snapTo(0f)
                glowAll.snapTo(0f)
            }
            restartTick += 1
            lastTouch = System.currentTimeMillis()
            if (a.intro.isNotEmpty()) introAt = 0
        }

        celebrate?.let { id -> SafariBadge(id, a.badgeLabel(id), alifbaFont) { celebrate = null } }
    }
}

/**
 * One door on the path, its feet on the path at ([x], [base]): its doorway cut out of the gate's closed picture, its
 * two halves swinging open in 3D ([open] from 0 to 1) onto the same doorway of the open picture, warm with light; a
 * gold frame round the arch; the gate's sign over it; and a gold star for each day its deed was done.
 */
@Composable
private fun GateDoor(
    a: GatesActivity, g: Gate, x: Dp, base: Dp, w: Dp, h: Dp, unit: Dp, open: Float, opened: Boolean, glow: Float, stars: Int, pop: Float,
    locked: Boolean = false, shake: Float = 0f, onTap: () -> Unit
) = Box(
    // A locked door (the quiz gate, before every door is open) is a little faded, and shakes when tapped
    Modifier.fillMaxSize().graphicsLayer {
        if (locked) alpha = 0.6f
        translationX = sin(shake * 20f) * 10f * density * (1f - shake)
    }
) {
    GateDoorParts(a, g, x, base, w, h, unit, open, opened, glow, stars, pop, onTap)
}

@Composable
private fun GateDoorParts(
    a: GatesActivity, g: Gate, x: Dp, base: Dp, w: Dp, h: Dp, unit: Dp, open: Float, opened: Boolean, glow: Float, stars: Int, pop: Float, onTap: () -> Unit
) {
    val density = LocalDensity.current
    val wPx = with(density) { w.toPx() }
    val hPx = with(density) { h.toPx() }
    // The whole gate picture, as big as it must be for its doorway to fill the door, and where it sits
    val picture = w / g.door.w
    val ox = -(picture * g.door.x)
    val oy = -(picture * g.door.y)
    val k = if (opened) maxOf(open, 1f) else open

    if (glow > 0f) Box(
        Modifier.offset(x - w, base - h * 1.15f).size(w * 2, h * 1.35f).alpha(glow.coerceIn(0f, 1f))
            .background(Brush.radialGradient(listOf(warmLight, warmLight.copy(alpha = 0f))))
    )
    Box(
        Modifier.offset(x - w / 2, base - h).size(w, h)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClickLabel = g.gateName, onClick = onTap)
    ) {
        // Behind the door: the gate's open scene, warm with light as the door swings
        if (k > 0f) Box(Modifier.fillMaxSize().clip(GenericShape { size, _ -> addPath(archPath(size.width, size.height)) })) {
            AsyncImage(
                a.url(g.artOpen), contentDescription = null, contentScale = ContentScale.FillBounds,
                modifier = Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).requiredSize(picture).offset(ox, oy)
            )
            val warm = (0.25f + 0.55f * sin(PI.toFloat() * k.coerceIn(0f, 1f))).coerceIn(0f, 1f)
            Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(warmLight.copy(alpha = warm), warmLight.copy(alpha = 0f)))))
        }
        // The door's two halves, swinging open on their hinges
        if (k < 1f) for (half in listOf(-1, 1)) {
            val shift = if (half > 0) w / 2 else 0.dp
            Box(
                Modifier.offset(x = shift).size(w / 2, h).graphicsLayer {
                    transformOrigin = TransformOrigin(if (half < 0) 0f else 1f, 0.5f)
                    rotationY = -half * SWING * k
                    cameraDistance = 10f * density.density
                    clip = true
                    shape = GenericShape { _, _ -> addPath(archPath(wPx, hPx, if (half > 0) -wPx / 2 else 0f, 0f)) }
                }
            ) {
                AsyncImage(
                    a.url(g.art), contentDescription = null, contentScale = ContentScale.FillBounds,
                    modifier = Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).requiredSize(picture).offset(ox - shift, oy)
                )
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f * k)))
            }
        }
        // The cream and gold frame round the arch
        Canvas(Modifier.fillMaxSize()) {
            val edge = 5.dp.toPx()
            drawPath(archPath(size.width, size.height), safariGold, style = Stroke(edge))
            drawPath(archPath(size.width - edge * 2, size.height - edge, edge, edge), frameCream, style = Stroke(2.dp.toPx()))
        }
    }
    // The gate's sign over the arch
    val sign = unit * SYMBOL
    AsyncImage(a.url(g.symbol), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.offset(x - sign / 2, base - h - unit * 0.06f - sign / 2).size(sign))
    // A gold star for each day its deed was done (three, then a count)
    if (stars > 0) {
        val s = unit * STAR
        val shown = minOf(stars, 3)
        val rowW = s * shown + 4.dp * (shown - 1) + if (stars > 3) 30.dp else 0.dp
        Row(Modifier.offset(x - rowW / 2, base - h - unit * 0.13f - s / 2), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(shown) { i ->
                AsyncImage(a.url(a.star), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.size(s).scale(if (i == shown - 1) pop else 1f))
            }
            if (stars > 3) Text("×$stars", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = activityInk)
        }
    }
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
