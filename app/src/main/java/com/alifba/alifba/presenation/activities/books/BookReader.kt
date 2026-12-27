package com.alifba.alifba.presenation.activities.books

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alifba.alifba.R
import com.alifba.alifba.presenation.activities.ScenePictures
import com.alifba.alifba.presenation.activities.pagePictures
import com.alifba.alifba.presenation.activities.CloseButton
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.journey.JourneyAudio
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.alifba.alifba.presenation.activities.safari.cardButtonInk
import com.alifba.alifba.presenation.activities.safari.safariGold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import kotlin.math.abs
import kotlin.random.Random

// The reader: the book open across the screen, its picture on the left page and its words on the right, on soft paper
// with a fold down the middle. It opens on the cover spread (the cover, the title, "Read to me" or "I'll read", and
// "Continue from page N" when the child has read some of it before). Pages turn with a swipe, or a tap on the corner,
// curling over at the spine with a paper sound. "Read to me" reads each page aloud and lights up each word as it is
// said (each line in turn when a clip has no word timings), then the corner's arrow pulses; "I'll read" stays quiet
// and a speaker reads the page on a tap. A thin bar at the top shows how far through the book the child is.
// iOS: BookReader.swift.

internal object ReaderCopy {
    const val READ_TO_ME = "Read to me"
    const val I_READ = "I'll read"
    const val START = "Start reading"
    fun continueFrom(page: Int) = "Continue from page $page"
    const val START_AGAIN = "Start again"
    const val DEED = "A deed I can do today"
    const val FROM_HADITH = "From hadith"
    const val SCHOLARS = "Scholars mention"
    const val THE_END = "The end"
    const val END_BODY = "You read the whole book!"
    const val READ_AGAIN = "Read again"
    const val LISTEN = "Read the page"
    const val LOOK_OUTSIDE = "Look outside!"
}

private const val TURN_MS = 560
private val readingHighlight = Color(0xFFFFE08A)
private val deedBox = Color(0xFFFFF3C4)
private val hadithChip = Color(0xFFDDF0CF)
private val scholarsChip = Color(0xFFE6DDF6)
private val titleInk = Color(0xFF2F6E4A)
private val ayahCard = Color(0xFFF1F7EA)
private val ayahEdge = Color(0xFFCFE3BE)
private val ayahChip = Color(0xFFDDEBCF)
private val lookBox = Color(0xFFE6F3FC)
private val lookEdge = Color(0xFFB7DAF2)
private val lookInk = Color(0xFF2F6FA8)

/** One word's time in its clip, in seconds, and the line of the screen text it is on */
internal data class WordTime(val line: Int, val start: Float, val end: Float)
internal data class WordTimes(val duration: Float, val words: List<WordTime>)

internal fun parseWords(text: String): WordTimes? = try {
    val o = JSONObject(text)
    val a = o.getJSONArray("words")
    WordTimes(o.optDouble("duration", 0.0).toFloat(), (0 until a.length()).map { i -> a.getJSONObject(i).let { WordTime(it.optInt("line"), it.optDouble("start").toFloat(), it.optDouble("end").toFloat()) } })
} catch (e: Exception) {
    null
}

/** What is lit up now: a clip, and the word (or, with no word timings, the line) being said */
private data class Lit(val clip: String, val index: Int, val byLine: Boolean)

/** A turn of the page, from one spread to another: -1 is the cover, the page count the end */
private data class Turn(val from: Int, val to: Int) { val forward get() = to > from }

/** "Read to me" or "I'll read", kept on the device */
private fun readModePrefs(context: Context) = context.applicationContext.getSharedPreferences("book_reader", Context.MODE_PRIVATE)

@Composable
fun BookReaderScreen(book: Book, alifbaFont: FontFamily, isTablet: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val store = remember { BookStore(context) }
    val prefs = remember { readModePrefs(context) }
    val n = book.pages.size
    val audio = remember(book.id) { JourneyAudio(context, scope, book.storagePath, book.audioVersion) { book.url(it) } }
    var readToMe by remember { mutableStateOf(prefs.getBoolean("read_to_me", true)) }
    var progress by remember { mutableStateOf<BookProgress?>(null) }
    var at by remember { mutableIntStateOf(-1) }
    var turning by remember { mutableStateOf<Turn?>(null) }
    val turn = remember { Animatable(0f) }
    val words = remember { mutableStateMapOf<String, WordTimes>() }
    var lit by remember { mutableStateOf<Lit?>(null) }
    /** The page's narration is over (or there is none): its corner arrow pulses, and its interaction may start */
    var narrated by remember { mutableStateOf(false) }
    var sync by remember { mutableStateOf<Job?>(null) }
    /** What has happened on each page: doors opened, parts popped, the wudu */
    val stages = remember { mutableMapOf<Int, PageStage>() }
    fun stageOf(i: Int): PageStage = stages.getOrPut(i) {
        val it = book.pages.getOrNull(i)?.interaction
        PageStage((it as? BookInteraction.Popup)?.parts?.size ?: 0, (it as? BookInteraction.WuduThenSay)?.steps?.size ?: 0, (it as? BookInteraction.Reveal)?.spots?.size ?: 0)
    }
    /** The quiz is done and the book finished: the last spread says so */
    var ended by remember { mutableStateOf(false) }
    var badgeShowing by remember { mutableStateOf(false) }
    var quizResults by remember { mutableStateOf<List<Boolean>>(emptyList()) }

    LaunchedEffect(book.id) {
        progress = store.load(book.id)
        audio.prefetch(book.audio.values.map { it.file })
        ScenePictures.fetchAhead(context, book.pagePictures)
        // Every clip's word timings, kept beside the clips for offline
        for ((clip, c) in book.audio) {
            val path = c.words ?: continue
            withContext(Dispatchers.IO) { audio.file(path)?.readText()?.let(::parseWords) }?.let { words[clip] = it }
        }
    }
    DisposableEffect(audio) {
        onDispose {
            audio.stop()
            progress?.let { p -> kotlinx.coroutines.GlobalScope.launch { store.saveRemote(book.id, p) } }
        }
    }

    /** A page's narration, in order: its title, its words, its ayah (the Arabic, then the meaning), "Look outside!", its deed */
    fun clipsOf(i: Int): List<String> = book.pages.getOrNull(i)?.let { p ->
        listOf("title", "text", "ayah_arabic", "ayah_meaning", "look", "deed").map { "${p.id}_$it" }.filter { book.audio[it] != null }
    }.orEmpty()

    /** Plays clips by name (a wudu step, the shahadah, the outro, a quiz question), lighting up their words */
    fun say(clips: List<String>) {
        val files = clips.mapNotNull { book.audio[it]?.file }
        if (files.isNotEmpty()) audio.play(files)
    }

    /** The word of `clip` being said now, if it is playing and has word timings */
    fun litWord(clip: String): Int? = lit?.takeIf { it.clip == clip && !it.byLine }?.index

    /** Whether the page may turn on: a door must be open, the wudu or the words said, every spot revealed */
    fun canGoOn(i: Int): Boolean = when (book.pages.getOrNull(i)?.interaction) {
        is BookInteraction.Door -> stageOf(i).opened
        is BookInteraction.WuduThenSay, is BookInteraction.Say -> stageOf(i).wuduDone
        is BookInteraction.Reveal -> stageOf(i).allRevealed
        else -> true
    }

    fun narrate(i: Int) {
        val files = clipsOf(i).map { book.audio.getValue(it).file }
        narrated = false
        if (files.isEmpty()) { narrated = true; return }
        audio.play(files, first = files.size) { narrated = true }
    }

    fun land(i: Int) {
        // Starting the book again closes its doors again
        if (i == 0 && (at == -1 || at == n)) { stages.clear(); ended = false }
        at = i
        lit = null
        if (i in 0 until n) {
            // Where the child is, kept straight away on the device and soon after in the account
            val p = (progress ?: BookProgress()).copy(lastPage = i + 1, updatedAt = System.currentTimeMillis())
            progress = p
            store.saveLocal(book.id, p)
            sync?.cancel()
            sync = scope.launch { delay(1500); store.saveRemote(book.id, p) }
            if (readToMe) narrate(i) else narrated = true
        }
    }

    fun turnTo(target: Int) {
        if (turning != null || target == at || target < -1 || target > n) return
        if (target > at && at in 0 until n && !canGoOn(at)) { JourneySounds.play(JourneyEffect.Click); return }
        audio.stop()
        lit = null
        JourneySounds.play(JourneyEffect.Page)
        turning = Turn(at, target)
        scope.launch {
            turn.snapTo(0f)
            turn.animateTo(1f, tween(TURN_MS, easing = FastOutSlowInEasing))
            turning = null
            land(target)
            turn.snapTo(0f)
        }
    }

    fun setMode(read: Boolean) {
        JourneySounds.play(JourneyEffect.Click)
        readToMe = read
        prefs.edit().putBoolean("read_to_me", read).apply()
        if (!read) { audio.stop(); lit = null; narrated = true } else if (at in 0 until n) narrate(at)
    }

    // Follow the voice: the word (or line) being said now
    LaunchedEffect(book.id) {
        while (true) {
            val now = audio.seconds()
            lit = now?.let { (path, secs) ->
                val clip = book.audio.entries.firstOrNull { it.value.file == path }?.key ?: return@let null
                val timed = words[clip]
                if (timed != null && timed.words.isNotEmpty()) {
                    Lit(clip, timed.words.indexOfLast { it.start <= secs + 0.04f }.coerceAtLeast(0), byLine = false)
                } else {
                    val lines = clipLines(book, clip)
                    val fraction = audio.progress()?.second ?: 0f
                    Lit(clip, lineAt(lines, fraction), byLine = true)
                }
            }
            delay(50)
        }
    }

    // A swipe turns the page: to the left goes on, to the right goes back
    val swipe = Modifier.pointerInput(at, turning) {
        var dragged = 0f
        detectHorizontalDragGestures(onDragStart = { dragged = 0f }, onDragEnd = {
            if (dragged < -50f) turnTo(if (at == -1) startPage(progress, n) else at + 1) else if (dragged > 50f) turnTo(at - 1)
        }) { _, amount -> dragged += amount }
    }

    BackHandler { onClose() }
    Box(Modifier.fillMaxSize().background(wallColour)) {
        BoxWithConstraints(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(start = 20.dp, end = 20.dp, top = 40.dp, bottom = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            // The open book, as big as fits, each page a little taller than wide
            val pageH = minOf(maxHeight, maxWidth / 2 / 0.95f)
            val pageW = pageH * 0.95f
            val textSize = (pageH.value * 0.058f).coerceIn(16f, 30f).sp
            @Composable
            fun left(i: Int) = LeftPage(book, i, pageW, pageH, stages = ::stageOf, ready = i == at && turning == null && (narrated || !readToMe), alifbaFont = alifbaFont) {
                scope.launch { swingOpen(stageOf(i)) }
            }
            @Composable
            fun right(i: Int) = RightPage(
                book, i, pageW, pageH, textSize, alifbaFont, isTablet, readToMe, narrated && turning == null, lit.takeIf { turning == null }, words, progress,
                onMode = ::setMode, onListen = { narrate(at) }, onStart = { turnTo(it) }, onTurn = { turnTo(at + 1) },
                stage = book.pages.getOrNull(i)?.let { stageOf(i) }, canGoOn = canGoOn(i), ended = ended,
                interactive = i == at && turning == null && (narrated || !readToMe),
                say = ::say, litWord = ::litWord,
                onDoors = { scope.launch { swingOpen(stageOf(i)) } },
                onQuizDone = { results ->
                    quizResults = results
                    // The badge the first time; the ribbon either way
                    if (progress?.badge != book.badgeId && book.badgeId.isNotEmpty()) badgeShowing = true else {
                        finish(book, store, progress, results, scope, context) { progress = it; ended = true }
                    }
                }
            )
            Box(Modifier.size(pageW * 2, pageH).shadow(14.dp, RoundedCornerShape(10.dp)).then(swipe)) {
                val t = turning
                Row(Modifier.clip(RoundedCornerShape(10.dp))) {
                    if (t == null) { left(at); right(at) } else if (t.forward) { left(t.from); right(t.to) } else { left(t.to); right(t.from) }
                }
                // The page turning over at the spine: its front, then once past halfway, its back
                if (t != null) {
                    val f = turn.value
                    val pastHalf = f >= 0.5f
                    Box(
                        Modifier.offset(x = if (t.forward) pageW else 0.dp).size(pageW, pageH).graphicsLayer {
                            transformOrigin = TransformOrigin(if (t.forward) 0f else 1f, 0.5f)
                            rotationY = (if (t.forward) -180f else 180f) * f
                            cameraDistance = 14f * density.density
                        }
                    ) {
                        Box(Modifier.fillMaxSize().graphicsLayer { if (pastHalf) scaleX = -1f }) {
                            if (t.forward) { if (pastHalf) left(t.to) else right(t.from) } else { if (pastHalf) right(t.to) else left(t.from) }
                        }
                        // The curl: a shade as the page stands up
                        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.22f * (1f - abs(1f - 2f * f))), Color.Transparent))))
                    }
                }
                // The fold down the middle
                Box(
                    Modifier.offset(x = pageW - 18.dp).width(36.dp).fillMaxHeight()
                        .background(Brush.horizontalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.16f), Color.Transparent)))
                )
            }
        }
        // Top: how far through the book, "Read to me" or "I'll read", and close
        Row(
            Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing).padding(start = 96.dp, end = 16.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ModeToggle(readToMe, alifbaFont, compact = true, onMode = ::setMode)
            Spacer(Modifier.width(14.dp))
            val shown = ((at + 1).coerceIn(0, n)).toFloat() / n
            Box(Modifier.weight(1f).height(8.dp).background(Color.White, CircleShape)) {
                Box(Modifier.fillMaxWidth(shown).fillMaxHeight().background(safariGold, CircleShape))
            }
            Spacer(Modifier.width(14.dp))
            CloseButton(isTablet = isTablet, onClose = onClose)
        }
        // The badge, stamped down the first time the book is finished
        if (badgeShowing) com.alifba.alifba.presenation.activities.safari.SafariBadge(book.badgeId, book.badgeLabel, alifbaFont) {
            badgeShowing = false
            finish(book, store, progress, quizResults, scope, context) { progress = it; ended = true }
        }
    }
}

/** Where "Continue" goes: the page the child got to, or the first */
private fun startPage(p: BookProgress?, n: Int) = ((p?.lastPage ?: 1) - 1).coerceIn(0, n - 1)

/** The lines a clip reads, for lighting up a line at a time */
private fun clipLines(book: Book, clip: String): List<String> {
    book.pages.firstOrNull { clip == "${it.id}_text" }?.let { return it.text }
    book.pages.firstOrNull { clip == "${it.id}_deed" }?.let { return listOfNotNull(it.deed) }
    for (p in book.pages) {
        when (clip) {
            "${p.id}_title" -> return listOfNotNull(p.title)
            "${p.id}_ayah_arabic" -> return listOfNotNull(p.ayah?.arabic)
            "${p.id}_ayah_meaning" -> return listOfNotNull(p.ayah?.meaning)
            "${p.id}_look" -> return listOfNotNull(p.lookOutside)
        }
        val it = p.interaction
        val (steps, say, outro) = when (it) {
            is BookInteraction.WuduThenSay -> Triple(it.steps, it.say, it.outro)
            is BookInteraction.Say -> Triple(emptyList(), it.say, it.outro)
            else -> continue
        }
        steps.firstOrNull { clip == "wudu_${it.id}" }?.let { return listOf(it.label) }
        say.forEachIndexed { i, s -> if (clip == "say_${i + 1}_meaning") return listOf(s.meaning) }
        if (clip == "outro") return listOf(outro)
    }
    book.quiz.forEachIndexed { i, q ->
        if (clip == "quiz_${i + 1}_question") return listOf(q.question)
        if (clip == "quiz_${i + 1}_explain") return listOf(q.explain)
    }
    return emptyList()
}

/**
 * The book is finished: the ribbon, the quiz answers and the badge, kept on the device and in the account, and the
 * badge given the first time, with the child's other achievements.
 */
private fun finish(book: Book, store: BookStore, progress: BookProgress?, results: List<Boolean>, scope: kotlinx.coroutines.CoroutineScope, context: Context, done: (BookProgress) -> Unit) {
    val first = progress?.badge != book.badgeId
    val p = (progress ?: BookProgress()).copy(lastPage = book.pages.size, finished = true, quizResults = results, badge = book.badgeId, updatedAt = System.currentTimeMillis())
    store.saveLocal(book.id, p)
    done(p)
    scope.launch {
        store.saveRemote(book.id, p)
        if (first && book.badgeId.isNotEmpty()) (context.applicationContext as? android.app.Application)?.let {
            com.alifba.alifba.presenation.activities.journey.JourneyAchievements(it).award(listOf(book.badgeId), book.title)
        }
    }
}

/** The line being said at `fraction` of the clip, each line's share of it its length */
private fun lineAt(lines: List<String>, fraction: Float): Int {
    val total = lines.sumOf { it.length + 10 }.toFloat().coerceAtLeast(1f)
    var acc = 0f
    lines.forEachIndexed { i, l -> acc += (l.length + 10) / total; if (fraction <= acc) return i }
    return (lines.size - 1).coerceAtLeast(0)
}

/** Soft paper: warm white with a fine speckle, and a little shade towards the spine */
private fun Modifier.paper(isLeft: Boolean) = this.background(paperColour).drawBehind {
    val r = Random(if (isLeft) 7 else 11)
    repeat(260) { drawCircle(Color(0xFF8A6A3E).copy(alpha = 0.05f), radius = 1.1f * density, center = Offset(r.nextFloat() * size.width, r.nextFloat() * size.height)) }
    drawRect(Brush.horizontalGradient(if (isLeft) listOf(Color.Transparent, Color.Black.copy(alpha = 0.06f)) else listOf(Color.Black.copy(alpha = 0.06f), Color.Transparent), startX = if (isLeft) size.width * 0.8f else 0f, endX = if (isLeft) size.width else size.width * 0.2f))
}

/**
 * The left page: the cover on the cover spread, a page's picture (square, with its pop-up parts or its doors), or, at
 * the end, the cover again
 */
@Composable
private fun LeftPage(book: Book, i: Int, w: Dp, h: Dp, stages: (Int) -> PageStage, ready: Boolean, alifbaFont: FontFamily, onDoors: () -> Unit) {
    Box(Modifier.size(w, h).paper(isLeft = true).padding(16.dp), contentAlignment = Alignment.Center) {
        val page = book.pages.getOrNull(i)
        if (page != null) {
            ArtStage(book, page, stages(i), minOf(w, h) - 32.dp, ready, alifbaFont, onDoors)
        } else AsyncImage(book.url(book.cover), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)))
    }
}

@Composable
private fun RightPage(
    book: Book, i: Int, w: Dp, h: Dp, textSize: TextUnit, alifbaFont: FontFamily, isTablet: Boolean, readToMe: Boolean, narrated: Boolean,
    lit: Lit?, words: Map<String, WordTimes>, progress: BookProgress?,
    onMode: (Boolean) -> Unit, onListen: () -> Unit, onStart: (Int) -> Unit, onTurn: () -> Unit,
    stage: PageStage?, canGoOn: Boolean, ended: Boolean, interactive: Boolean,
    say: (List<String>) -> Unit, litWord: (String) -> Int?, onDoors: () -> Unit, onQuizDone: (List<Boolean>) -> Unit
) {
    Box(Modifier.size(w, h).paper(isLeft = false)) {
        when {
            i == -1 -> CoverPage(book, alifbaFont, readToMe, progress, onMode, onStart)
            i == book.pages.size -> if (ended) EndPage(alifbaFont, onAgain = { onStart(0) })
                else QuizPage(book, textSize * 0.92f, alifbaFont, readToMe, interactive, litWord, say, onQuizDone)
            else -> {
                val page = book.pages[i]
                // A say page is the end of a wudu page: the words to say, then the outro
                val wudu = page.interaction as? BookInteraction.WuduThenSay
                    ?: (page.interaction as? BookInteraction.Say)?.let { BookInteraction.WuduThenSay("", emptyList(), it.say, it.outro) }
                // The wudu (or say) page shows its panel once it has been read (or the child reads alone)
                if (wudu != null && stage != null && interactive) LaunchedEffect(Unit) { stage.wuduShown = true }
                if (wudu != null && stage != null && stage.wuduShown) WuduPanel(book, wudu, stage, textSize, alifbaFont, litWord, say, onDoors)
                else TextPage(book, page, textSize, alifbaFont, lit, say)
                // "I'll read": a speaker reads the page on a tap
                if (!readToMe) Box(
                    Modifier.align(Alignment.TopEnd).padding(10.dp).size(46.dp).shadow(3.dp, CircleShape).clip(CircleShape).background(Color.White)
                        .clickable(onClickLabel = ReaderCopy.LISTEN) { JourneySounds.play(JourneyEffect.Click); onListen() },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = ReaderCopy.LISTEN, tint = activityInk, modifier = Modifier.size(26.dp)) }
                // It pulses once the page is read, or once its door is open, its wudu or words done, its spots revealed
                val unlocked = page.interaction.let { it is BookInteraction.Door || it is BookInteraction.WuduThenSay || it is BookInteraction.Say || it is BookInteraction.Reveal }
                if (canGoOn) PageCorner(pulse = (readToMe && narrated) || unlocked, modifier = Modifier.align(Alignment.BottomEnd), onTap = onTurn)
            }
        }
    }
}

/** The words of a page: its title; for a gate, its name in English and Arabic and where the name comes from; the lines,
 * each word lit up as it is said; its ayah in a soft card; the source; the deed in its gold box; and "Look outside!" */
@Composable
private fun TextPage(book: Book, page: BookPage, textSize: TextUnit, alifbaFont: FontFamily, lit: Lit?, say: (List<String>) -> Unit) {
    fun litOf(clip: String) = lit?.takeIf { it.clip == "${page.id}_$clip" }
    // A page with an ayah has more to fit, so its words are a little smaller
    val bodySize = if (page.ayah != null) textSize * 0.9f else textSize
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 30.dp, end = 30.dp, top = 22.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.Center
    ) {
        page.title?.let { title ->
            Text(
                litText(listOf(title), litOf("title")), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = bodySize * 1.15f,
                lineHeight = bodySize * 1.3f, color = titleInk, modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        if (page.isGate) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(page.gateName.orEmpty(), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = textSize * 1.05f, color = safariGoldInk, modifier = Modifier.weight(1f, fill = false))
                Spacer(Modifier.width(10.dp))
                Text(page.gateNameAr.orEmpty(), fontSize = textSize * 1.15f, color = safariGoldInk, style = TextStyle(textDirection = TextDirection.Rtl))
            }
            val hadith = page.nameSource == "hadith"
            Chip(if (hadith) ReaderCopy.FROM_HADITH else ReaderCopy.SCHOLARS, if (hadith) hadithChip else scholarsChip, alifbaFont, Modifier.padding(top = 4.dp, bottom = 10.dp))
        }
        val textClip = "${page.id}_text"
        Text(
            litText(page.text, lit?.takeIf { it.clip == textClip }),
            fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = bodySize, lineHeight = bodySize * 1.38f, color = activityInk
        )
        // The ayah: the Arabic large, how to say it, what it means, and where it is from; a tap reads it again
        page.ayah?.let { ayah ->
            Column(
                Modifier.padding(top = 14.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(ayahCard).border(1.5.dp, ayahEdge, RoundedCornerShape(18.dp))
                    .clickable { say(listOf("${page.id}_ayah_arabic", "${page.id}_ayah_meaning")) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    litText(listOf(ayah.arabic), litOf("ayah_arabic")), fontSize = textSize * 1.2f, lineHeight = textSize * 1.85f, color = activityInk,
                    textAlign = TextAlign.Center, style = TextStyle(textDirection = TextDirection.Rtl), modifier = Modifier.fillMaxWidth()
                )
                Text(
                    ayah.transliteration, fontFamily = alifbaFont, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, fontSize = textSize * 0.66f,
                    color = Color(0xFF3E8E4F), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    litText(listOf(ayah.meaning), litOf("ayah_meaning")), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = textSize * 0.76f,
                    lineHeight = textSize * 1.05f, color = activityInk, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp)
                )
                Chip(ayah.ref, ayahChip, alifbaFont, Modifier.padding(top = 8.dp), book = true)
            }
        }
        page.source?.let { Chip(it, Color(0xFFEDE3CC), alifbaFont, Modifier.padding(top = 10.dp), book = true) }
        page.deed?.let { deed ->
            Column(
                Modifier.padding(top = 14.dp).fillMaxWidth().background(deedBox, RoundedCornerShape(16.dp)).border(2.dp, safariGold, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = safariGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(ReaderCopy.DEED, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = textSize * 0.72f, color = safariGoldInk)
                }
                Text(
                    litText(listOf(deed), lit?.takeIf { it.clip == "${page.id}_deed" }),
                    fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = textSize * 0.86f, lineHeight = textSize * 1.2f, color = activityInk,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        // "Look outside!": something to look for in the world today
        page.lookOutside?.let { look ->
            Row(
                Modifier.padding(top = 14.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(lookBox).border(1.5.dp, lookEdge, RoundedCornerShape(16.dp))
                    .clickable { say(listOf("${page.id}_look")) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = safariGold, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(ReaderCopy.LOOK_OUTSIDE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = textSize * 0.68f, color = lookInk)
                    Text(
                        litText(listOf(look), litOf("look")), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = textSize * 0.74f,
                        lineHeight = textSize * 1.02f, color = activityInk
                    )
                }
            }
        }
    }
}

private val safariGoldInk = Color(0xFF8A5A00)

/** The lines as one text, with the word (or line) being said lit up. Words are split on spaces, as the timings are. */
private fun litText(lines: List<String>, lit: Lit?): AnnotatedString = buildAnnotatedString {
    var index = 0
    lines.forEachIndexed { li, line ->
        if (li > 0) append(" ")
        val parts = line.split(Regex("\\s+")).filter { it.isNotEmpty() }
        parts.forEachIndexed { wi, word ->
            if (wi > 0) append(" ")
            val on = lit != null && (if (lit.byLine) lit.index == li else lit.index == index)
            if (on) withStyle(SpanStyle(background = readingHighlight)) { append(word) } else append(word)
            index++
        }
    }
}

@Composable
private fun Chip(text: String, colour: Color, alifbaFont: FontFamily, modifier: Modifier = Modifier, book: Boolean = false) {
    Row(modifier.background(colour, CircleShape).padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        if (book) {
            Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = activityInk, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(text, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = activityInk, maxLines = 1)
    }
}

/** The page's corner, folded up a little, with an arrow: tap it to turn the page. It pulses once the page has been read. */
@Composable
private fun PageCorner(pulse: Boolean, modifier: Modifier, onTap: () -> Unit) {
    val beat = rememberInfiniteTransition(label = "corner")
    val k by beat.animateFloat(1f, 1.14f, infiniteRepeatable(tween(650), RepeatMode.Reverse), label = "cornerPulse")
    Box(
        modifier.size(64.dp).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onTap() }
            .drawBehind {
                val fold = Path().apply { moveTo(size.width, size.height * 0.28f); lineTo(size.width, size.height); lineTo(size.width * 0.28f, size.height); close() }
                drawPath(fold, Color(0xFFEDE3CC))
                drawPath(fold, Color.Black.copy(alpha = 0.08f), style = androidx.compose.ui.graphics.drawscope.Stroke(1.5f * density))
            }
    ) {
        Box(
            Modifier.align(Alignment.BottomEnd).padding(end = 8.dp, bottom = 8.dp).size(32.dp).scale(if (pulse) k else 1f)
                .shadow(if (pulse) 4.dp else 1.dp, CircleShape).background(if (pulse) safariGold else Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Next page", tint = if (pulse) cardButtonInk else activityInk, modifier = Modifier.size(20.dp)) }
    }
}

/** "Read to me" or "I'll read", as two halves of one pill */
@Composable
private fun ModeToggle(readToMe: Boolean, alifbaFont: FontFamily, compact: Boolean, onMode: (Boolean) -> Unit) {
    Row(Modifier.shadow(3.dp, CircleShape).background(Color.White, CircleShape).padding(3.dp)) {
        for ((on, label, icon) in listOf(Triple(true, ReaderCopy.READ_TO_ME, Icons.AutoMirrored.Rounded.VolumeUp), Triple(false, ReaderCopy.I_READ, Icons.AutoMirrored.Rounded.MenuBook))) {
            val chosen = readToMe == on
            Row(
                Modifier.clip(CircleShape).background(if (chosen) safariGold else Color.Transparent).clickable { if (!chosen) onMode(on) }
                    .padding(horizontal = if (compact) 10.dp else 14.dp, vertical = if (compact) 5.dp else 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null, tint = if (chosen) cardButtonInk else activityInk, modifier = Modifier.size(if (compact) 16.dp else 20.dp))
                Spacer(Modifier.width(5.dp))
                Text(label, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = if (compact) 13.sp else 15.sp, color = if (chosen) cardButtonInk else activityInk, maxLines = 1)
            }
        }
    }
}

/** The cover spread's right page: the title, how to read, and where to begin */
@Composable
private fun CoverPage(book: Book, alifbaFont: FontFamily, readToMe: Boolean, progress: BookProgress?, onMode: (Boolean) -> Unit, onStart: (Int) -> Unit) {
    val n = book.pages.size
    val resume = progress?.lastPage?.takeIf { it in 2..n }
    Column(Modifier.fillMaxSize().padding(horizontal = 26.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(book.title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 32.sp, color = activityInk, textAlign = TextAlign.Center)
        Text(book.subtitle, fontFamily = alifbaFont, fontSize = 17.sp, color = activityInk.copy(alpha = 0.75f), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
        Spacer(Modifier.height(18.dp))
        ModeToggle(readToMe, alifbaFont, compact = false, onMode = onMode)
        Spacer(Modifier.height(18.dp))
        if (resume != null) {
            BigButton(ReaderCopy.continueFrom(resume), alifbaFont, gold = true) { onStart(resume - 1) }
            Spacer(Modifier.height(10.dp))
            BigButton(ReaderCopy.START_AGAIN, alifbaFont, gold = false, icon = Icons.Rounded.Replay) { onStart(0) }
        } else BigButton(ReaderCopy.START, alifbaFont, gold = true) { onStart(0) }
    }
}

/** After the quiz: the end, and reading again */
@Composable
private fun EndPage(alifbaFont: FontFamily, onAgain: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(26.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Rounded.Star, contentDescription = null, tint = safariGold, modifier = Modifier.size(56.dp))
        Text(ReaderCopy.THE_END, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = activityInk)
        Text(ReaderCopy.END_BODY, fontFamily = alifbaFont, fontSize = 17.sp, color = activityInk, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))
        BigButton(ReaderCopy.READ_AGAIN, alifbaFont, gold = true, icon = Icons.Rounded.Replay, onClick = onAgain)
    }
}

@Composable
private fun BigButton(text: String, alifbaFont: FontFamily, gold: Boolean, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, onClick: () -> Unit) {
    Row(
        Modifier.heightIn(min = 50.dp).shadow(if (gold) 3.dp else 0.dp, CircleShape).clip(CircleShape).background(if (gold) safariGold else Color.White)
            .then(if (gold) Modifier else Modifier.border(2.dp, Color(0xFFE3D4B4), CircleShape))
            .clickable { JourneySounds.play(JourneyEffect.Click); onClick() }.padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon?.let { Icon(it, contentDescription = null, tint = if (gold) cardButtonInk else activityInk, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)) }
        Text(text, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = if (gold) cardButtonInk else activityInk, maxLines = 1)
    }
}
