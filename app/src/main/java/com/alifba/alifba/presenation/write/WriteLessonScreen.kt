package com.alifba.alifba.presenation.write

import android.app.Activity
import androidx.compose.animation.SizeTransform
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.alifba.alifba.ui_components.widgets.LeaveLessonSheet
import com.alifba.alifba.ui_components.widgets.LessonFeedbackSheet
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.LocalLessonScale
import com.alifba.alifba.presenation.garden.MyGardenKeeper
import com.alifba.alifba.utils.AppEvents
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.math.max

sealed class WriteStep(val name: String) {
    class Meet(val letter: WriteLetter) : WriteStep("meet")
    class Trace(val letter: WriteLetter, val rounds: Int) : WriteStep("trace")
    class Bubbles(val letter: WriteLetter) : WriteStep("bubbles")
    class Dots(val letter: WriteLetter) : WriteStep("dots")
    class Koi(val letter: WriteLetter) : WriteStep("koi")
    /** The last page: the plain letter written three times */
    class Write(val letter: WriteLetter) : WriteStep("write")
    class Picture(val letter: WriteLetter) : WriteStep("picture")
    class Letter(val letter: WriteLetter) : WriteStep("letter")
    /** A page of a little mark's lesson (WriteMarkSteps) */
    class Mark(val mark: WriteMark, val lesson: WriteMarkLesson, val page: WriteMarkPage) : WriteStep("mark_" + page.name.lowercase())
    /** A question of the little marks' review (WriteMarkReview) */
    class Marks(val question: WriteQuestion) : WriteStep(question.kind)
    /** A question of the joined letters' review (WriteJoinReview) */
    class Joins(val question: WriteQuestion) : WriteStep(question.kind)
    /** A question of the long sounds' review (WriteSoundReview), and the butterfly that ends it */
    class Longs(val question: WriteQuestion) : WriteStep(question.kind)
    /** A question of the doubles' review (WriteDoubleReview), and the chicks that end it */
    class Twice(val question: WriteQuestion) : WriteStep(question.kind)
    /** A question of the first words' review (WriteFirstReview), and the balloon that ends it */
    class Lasts(val question: WriteQuestion) : WriteStep(question.kind)
    /** A page of a joining lesson (WriteJoinSteps) */
    class Join(val join: WriteJoin, val page: WriteJoinPage) : WriteStep("join_" + if (page == WriteJoinPage.Play) join.play.name.lowercase(java.util.Locale.ROOT) else page.name.lowercase())
    /** A page of a lesson about sounds (WriteSoundLessonSteps) */
    class Sound(val lesson: WriteSoundLesson, val page: WriteSoundPage) : WriteStep("sound_" + if (page == WriteSoundPage.Play) lesson.play.name.lowercase(java.util.Locale.ROOT) else page.name.lowercase())
    /** A page of a lesson about doubles (WriteDoubleSteps) */
    class Double(val lesson: WriteDoubleLesson, val page: WriteDoublePage) : WriteStep("double_" + if (page == WriteDoublePage.Play) lesson.play.name.lowercase(java.util.Locale.ROOT) else page.name.lowercase(java.util.Locale.ROOT))
    /** One of the games that take turns with the bubbles and the koi. [second]: the lesson has asked to "catch every" already. */
    class Play(val letter: WriteLetter, val kind: WritePlayKind, val second: Boolean) : WriteStep(kind.name.lowercase(java.util.Locale.ROOT))
    /** A page of a first words lesson (WriteFirstSteps), by its place in the lesson */
    class First(val lesson: WriteFirstLesson, val at: Int) : WriteStep("first_" + lesson.pages[at].let { it.game ?: it.kind }) { val page get() = lesson.pages[at] }
    class Learned(val letter: WriteLetter) : WriteStep("end")
    class MarkLearned(val mark: WriteMark, val lesson: WriteMarkLesson) : WriteStep("end")
    class Joined(val join: WriteJoin) : WriteStep("end")
    class Sounded(val lesson: WriteSoundLesson) : WriteStep("end")
    class Doubled(val lesson: WriteDoubleLesson) : WriteStep("end")
    class FirstDone(val lesson: WriteFirstLesson) : WriteStep("end")
    class Reviewed(val unit: WriteUnit) : WriteStep("end")

    /** The letter this step is about, if it is about one */
    val subject: WriteLetter? get() = when (this) {
        is Meet -> letter; is Trace -> letter; is Bubbles -> letter; is Dots -> letter; is Koi -> letter; is Write -> letter; is Picture -> letter; is Letter -> letter; is Learned -> letter; is Play -> letter
        is Mark, is Marks, is Joins, is Longs, is Twice, is Lasts, is MarkLearned, is Join, is Joined, is Sound, is Sounded, is Double, is Doubled, is First, is FirstDone, is Reviewed -> null
    }

    /** The game of WritePlayStep it is, if it is one: the page then has that game's own sky */
    val stage: WritePlayKind? get() = when (this) {
        is Play -> kind
        is Join -> join.play.takeIf { page == WriteJoinPage.Play && it != WritePlayKind.Bubbles && it != WritePlayKind.Koi }
        is Sound -> lesson.play.takeIf { page == WriteSoundPage.Play && it != WritePlayKind.Bubbles && it != WritePlayKind.Koi }
        is Double -> lesson.play.takeIf { page == WriteDoublePage.Play && it != WritePlayKind.Bubbles && it != WritePlayKind.Koi }
        is Longs -> WritePlayKind.Lantern.takeIf { question.kind == "sound_catch" }
        is Twice -> WritePlayKind.Frog.takeIf { question.kind == "double_catch" }
        else -> null
    }

    /** It is night on this page */
    val dark get() = stage?.dark == true || this is First && page.game == "lantern"

    /** A page's own sky, up to the top of the screen, and its scene past the page's edges */
    val backdrop: Long? get() = stage?.sky ?: (this as? First)?.page?.sky ?: 0xFFE9F6FB.takeIf { this is Longs && (question.kind == "sound_feed" || question.kind == "sound_out") || this is Twice && question.kind == "double_out" } ?: (this as? Lasts)?.let { when (question.kind) { "last_hop" -> 0xFFD7EEFA; "last_up" -> 0xFFCDE9F8; else -> null } }

    companion object {
        fun of(book: WriteBook, spot: WriteSpot): List<WriteStep> = when (spot) {
            is WriteSpot.Letter -> book.letter(spot.order).let { l ->
                val games = l.plays.mapIndexed { i, kind ->
                    when (kind) { WritePlayKind.Bubbles -> Bubbles(l); WritePlayKind.Koi -> Koi(l); else -> Play(l, kind, l.plays.take(i).any { it.catches }) }
                }
                listOfNotNull(Meet(l), Trace(l, WriteTraceRules.ROUNDS), games[0], l.detective?.let { Dots(l) }, Picture(l), games[1], Letter(l), Write(l), Learned(l))
            }
            is WriteSpot.Mark -> book.mark(spot.order).let { m -> m.lesson?.let { lesson -> lesson.pages.map { Mark(m, lesson, it) } + MarkLearned(m, lesson) }.orEmpty() }
            is WriteSpot.Join -> book.join(spot.order).let { j -> j.pages.map { Join(j, it) } + Joined(j) }
            is WriteSpot.Sound -> book.sound(spot.order).let { s -> s.pages.map { Sound(s, it) } + Sounded(s) }
            is WriteSpot.Double -> book.double(spot.order).let { d -> d.pages.map { Double(d, it) } + Doubled(d) }
            is WriteSpot.First -> book.first(spot.order).let { f -> f.pages.indices.map { First(f, it) } + FirstDone(f) }
            is WriteSpot.Review -> book.units[spot.unit - 1].let { unit ->
                unit.review.mapNotNull { q ->
                    val l = book.letter(q.letter ?: return@mapNotNull if (book.soundsOf(unit.id).isNotEmpty()) Longs(q) else if (book.doublesOf(unit.id).isNotEmpty()) Twice(q) else if (book.firstsOf(unit.id).isNotEmpty()) Lasts(q) else if (q.kind.startsWith("join_")) Joins(q) else Marks(q))
                    when (q.kind) {
                        "trace" -> Trace(l, 1)
                        "bubbles" -> Bubbles(l)
                        "koi" -> Koi(l)
                        "dots" -> l.detective?.let { Dots(l) }
                        "picture" -> Picture(l)
                        else -> Letter(l)
                    }
                } + Reviewed(unit)
            }
        }
    }
}

/** The pages a little mark's lesson is made of; each lesson lists its own, in order (content/write/build.py) */
@Serializable
enum class WriteMarkPage {
    @SerialName("same") Same, @SerialName("slide") Slide, @SerialName("shrink") Shrink, @SerialName("stop") Stop, @SerialName("meet") Meet, @SerialName("every") Every, @SerialName("tell") Tell, @SerialName("put") Put,
    @SerialName("write") Write, @SerialName("pop") Pop, @SerialName("koi") Koi, @SerialName("hear") Hear, @SerialName("read") Read
}

/**
 * One letter's lesson (meet, trace, a game, dot detective, which picture, another game, which letter, write it three times, learned; the seven games take turns,
 * WritePlay.kt), a learned letter's practice, a little mark's lesson, or a unit's review of six quick questions. iOS: WriteLessonScreen.swift.
 */
@Composable
fun WriteLessonScreen(spot: WriteSpot, progress: WriteProgress, start: Int = 0, onClose: () -> Unit) =
    CompositionLocalProvider(LocalLessonScale provides LessonTheme.grown()) { WriteLesson(spot, progress, start, onClose) }

/** How wide a lesson's page may be */
@Composable
internal fun writePageWidth() = if (LessonTheme.isTablet()) max(600f, 528 * LessonTheme.scale()).dp else 660.dp

@Composable
private fun WriteLesson(spot: WriteSpot, progress: WriteProgress, start: Int, onClose: () -> Unit) {
    val context = LocalContext.current; val book = progress.book
    val steps = remember(spot) { WriteStep.of(book, spot) }
    var index by remember(spot) { mutableIntStateOf(start.coerceIn(steps.indices)) }
    var praise by remember(spot) { mutableStateOf<Pair<String, String>?>(null) }
    // Kept while the sheet slides away
    var words by remember(spot) { mutableStateOf("" to "") }
    var leaving by remember(spot) { mutableStateOf(false) }
    // Learned before this lesson: it is practice, with no new XP
    val again = remember(spot) { progress.isDone(spot) }
    val began = remember(spot) { System.currentTimeMillis() }
    val ended = index == steps.lastIndex
    // What the finger drew in this lesson, for the page that keeps it
    val ink = remember(spot) { mutableMapOf<Int, List<List<Offset>>>() }
    val facts = remember(spot) {
        when (spot) {
            is WriteSpot.Letter -> mapOf("letter" to book.letter(spot.order).name, "letter_order" to spot.order, "practice" to again)
            is WriteSpot.Mark -> mapOf("mark" to book.mark(spot.order).name, "mark_order" to spot.order, "practice" to again)
            is WriteSpot.Join -> mapOf("join" to book.join(spot.order).name, "join_order" to spot.order, "practice" to again)
            is WriteSpot.Sound -> mapOf("sound" to book.sound(spot.order).name, "sound_order" to spot.order, "practice" to again)
            is WriteSpot.Double -> mapOf("double" to book.double(spot.order).name, "double_order" to spot.order, "practice" to again)
            is WriteSpot.First -> mapOf("first" to book.first(spot.order).name, "first_order" to spot.order, "practice" to again)
            is WriteSpot.Review -> mapOf("review_unit" to spot.unit, "practice" to again)
        } + spot.facts(book) + ("premium" to MyGardenKeeper.premium)
    }
    // Wrong tries so far, and the page with the most of them
    fun tries(): Map<String, Any> {
        val hardest = WriteSounds.misses.entries.sortedBy { it.key }.maxByOrNull { it.value } ?: return mapOf("wrong_tries" to 0)
        return mapOf("wrong_tries" to WriteSounds.misses.values.sum(), "hardest_step" to hardest.key, "hardest_step_tries" to hardest.value)
    }
    // Before the first page can be touched, and again on every page
    remember(spot) { WriteSounds.misses.clear() }
    androidx.compose.runtime.SideEffect { WriteSounds.page = steps[index].name }
    fun go(to: Int) { praise = null; index = to.coerceIn(steps.indices) }
    fun say(title: String, message: String, vararg lines: String) { words = title to message; praise = words; WriteSounds.say(*lines) }

    LaunchedEffect(spot) { WriteSounds.load(context, book.voice); WriteSounds.prefetch(steps.mapNotNull { it.subject }.distinct(), if (steps.any { it is WriteStep.Mark || it is WriteStep.Marks }) book.marks else emptyList(), (spot as? WriteSpot.Join)?.let { s -> book.join(s.order).let { it.otherClips(book) + it.clip("") } }.orEmpty() + (spot as? WriteSpot.Sound)?.let { s -> book.sound(s.order).let { it.otherClips(book) + it.clip("") } }.orEmpty() + (spot as? WriteSpot.Double)?.let { s -> book.double(s.order).let { it.otherClips(book) + it.clip("") } }.orEmpty() + (spot as? WriteSpot.First)?.let { book.first(it.order).clips }.orEmpty() + steps.flatMap { s -> ((s as? WriteStep.Joins)?.question ?: (s as? WriteStep.Longs)?.question ?: (s as? WriteStep.Twice)?.question ?: (s as? WriteStep.Lasts)?.question)?.joinClips(book).orEmpty() }); AppEvents.send("write_lesson_started", facts) }
    LaunchedEffect(ended) {
        if (ended) { progress.finish(spot); AppEvents.send("write_lesson_completed", facts + tries() + ("time_spent_ms" to System.currentTimeMillis() - began)) }
    }
    DisposableEffect(Unit) { onDispose { WriteSounds.stop() } }
    BackHandler { if (ended) onClose() else leaving = true }

    if (ended) {
        when (val end = steps.last()) {
            is WriteStep.Learned -> WriteLearnedScreen(book, end.letter, steps.size - 1, again, progress.learned, onClose)
            is WriteStep.MarkLearned -> WriteMarkLearnedScreen(book, end.mark, end.lesson, steps.size - 1, again, progress.marks, onClose)
            is WriteStep.Joined -> WriteJoinedScreen(book, end.join, steps.size - 1, again, progress.joins, onClose)
            is WriteStep.Sounded -> WriteSoundedScreen(book, end.lesson, again, progress.sounds, onClose)
            is WriteStep.Doubled -> WriteDoubledScreen(book, end.lesson, again, progress.sounds, onClose)
            is WriteStep.FirstDone -> WriteFirstDoneScreen(book, end.lesson, again, progress.sounds, onClose)
            is WriteStep.Reviewed -> if (book.firstsOf(end.unit.id).isNotEmpty()) WriteAllDoneScreen(book, end.unit, again, ink, onClose) else WriteReviewedScreen(book, end.unit, steps.count { it !== end && it.name != "sound_out" && it.name != "double_out" }, again, onClose)
            else -> Unit
        }
        return
    }
    val sky = steps[index].let { it is WriteStep.Bubbles || it is WriteStep.Koi || (it is WriteStep.Mark && (it.page == WriteMarkPage.Pop || it.page == WriteMarkPage.Koi)) || (it is WriteStep.Join && it.page == WriteJoinPage.Play) || (it is WriteStep.Sound && it.page == WriteSoundPage.Play) || (it is WriteStep.Double && it.page == WriteDoublePage.Play) || (it is WriteStep.Marks && it.question.pop.isNotEmpty()) || (it is WriteStep.Joins && it.question.swim.isNotEmpty()) || it.name == "last_pop" }
    // A play page's own sky, up to the top of the screen; the night one needs a light clock and battery over it
    val backdrop = steps[index].backdrop
    WriteDarkBar(steps[index].dark)
    Box(Modifier.fillMaxSize().background(if (backdrop != null) SolidColor(Color(backdrop)) else if (sky) Brush.verticalGradient(listOf(Color(0xFFF2FAFE), Color(0xFFDDF0FB))) else Brush.verticalGradient(listOf(Color.White, Color.White))), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.statusBarsPadding().navigationBarsPadding().widthIn(max = writePageWidth()).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Each unit has its own icon on the bar (WriteUnitBar). The long sounds' review grows a caterpillar in place of the bar, and hides it once it has wrapped itself up. The doubles' review rolls an egg along, until it lands in its nest.
            // The first words' review fills a balloon, until it flies.
            val long = (steps[index] as? WriteStep.Longs)?.question?.kind
            val twice = (steps[index] as? WriteStep.Twice)?.question?.kind
            val last = (steps[index] as? WriteStep.Lasts)?.question?.kind
            CompositionLocalProvider(LocalLessonScale provides LessonTheme.scale() * if (LessonTheme.isTablet()) 1.2f else 1f) {
                if (last != null) { if (last != "last_up") WriteBalloonHeader(index, index > 0, onBack = { go(index - 1) }, onClose = { leaving = true }) }
                else if (twice != null) { if (twice != "double_out") WriteEggHeader(index, index > 0, onBack = { go(index - 1) }, onClose = { leaving = true }) }
                else if (long == null) WriteUnitHeader(
                    book.unitOf(spot), index, steps.size - 1, spot is WriteSpot.Review, if (steps[index].dark) WriteBarPage.Night else if (sky || backdrop != null) WriteBarPage.Coloured else WriteBarPage.White,
                    index > 0, onBack = { go(index - 1) }, onClose = { leaving = true }
                )
                else if (long != "sound_out") WriteCatHeader(index, long == "sound_catch", index > 0, onBack = { go(index - 1) }, onClose = { leaving = true })
            }
            AnimatedContent(index, Modifier.weight(1f), transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) using SizeTransform(clip = false) }, label = "step") { i ->
                val side = Modifier.padding(horizontal = LessonTheme.margin)
                when (val step = steps[i]) {
                    is WriteStep.Meet -> WriteMeetStep(step.letter, side.padding(bottom = 16.dp)) { go(i + 1) }
                    is WriteStep.Trace -> WriteTraceStep(step.letter, side, step.rounds) { say("Masha’Allah!", if (again || step.rounds == 1) "You wrote ${step.letter.name}." else "You wrote your first ${step.letter.name}.", step.letter.clip("wrote")) }
                    is WriteStep.Bubbles -> WriteBubblesStep(WriteHunt.Letter(step.letter)) { say("Pop, pop, pop!", "You found every ${step.letter.name}.", step.letter.clip("found")) }
                    is WriteStep.Write -> WriteTraceStep(step.letter, side, plain = true) { say("Masha’Allah!", "You wrote ${step.letter.name} three times.", step.letter.clip("wrote")) }
                    is WriteStep.Koi -> WriteKoiStep(remember { WriteHunt.Letter(step.letter) }) { say("Splash, splash, splash!", "You caught every ${step.letter.name}.", step.letter.clip("caught")) }
                    is WriteStep.Play -> {
                        val l = step.letter; val catches = step.kind.catches && !step.second
                        WritePlayStep(step.kind, remember { WriteHunt.Letter(l) }, l.clip(if (catches) "catch" else "name")) { say(step.kind.cheer, "You ${step.kind.counted} every ${l.name}.", l.clip(if (catches) "caught" else "found")) }
                    }
                    is WriteStep.Dots -> WriteDotsStep(step.letter, side) { say("You made ${step.letter.name}!", step.letter.detective?.done.orEmpty(), step.letter.clip("made")) }
                    is WriteStep.Picture -> WritePictureStep(book, step.letter, side) { go(i + 1) }
                    is WriteStep.Letter -> WriteLetterStep(step.letter, side) { go(i + 1) }
                    is WriteStep.Mark -> {
                        val m = step.mark; val lesson = step.lesson
                        when (step.page) {
                            WriteMarkPage.Same, WriteMarkPage.Every -> WriteMarkSoundsStep(book, m, lesson, step.page == WriteMarkPage.Same, side.padding(bottom = 16.dp)) { go(i + 1) }
                            WriteMarkPage.Slide -> WriteMarkSlideStep(book, m, lesson, side.padding(bottom = 16.dp)) { go(i + 1) }
                            WriteMarkPage.Shrink -> WriteMarkShrinkStep(book, m, lesson, side.padding(bottom = 16.dp)) { go(i + 1) }
                            WriteMarkPage.Stop -> WriteMarkStopStep(book, m, lesson, side.padding(bottom = 16.dp)) { go(i + 1) }
                            WriteMarkPage.Meet -> WriteMarkMeetStep(book, m, lesson, side.padding(bottom = 16.dp)) { go(i + 1) }
                            WriteMarkPage.Tell -> WriteMarkHearStep(book, m, lesson.tell, side) { go(i + 1) }
                            WriteMarkPage.Put -> WriteMarkPutStep(book, m, lesson, side) { go(i + 1) }
                            WriteMarkPage.Write -> WriteMarkWriteStep(book, lesson.write.map { WriteSound(it, m.order) }, m.clip("write"), side) { say("Masha’Allah!", "You wrote ${m.name} ${lesson.write.size} times.", m.clip("wrote")) }
                            WriteMarkPage.Pop -> WriteBubblesStep(remember { WriteHunt.Mark(book, m, lesson.look, lesson.pop) }) { say("Pop, pop, pop!", "You found ${m.name} every time.", m.clip("found")) }
                            WriteMarkPage.Koi -> WriteKoiStep(remember { WriteHunt.Mark(book, m, lesson.look, lesson.pop) }) { say("Splash, splash, splash!", "You caught ${m.name} every time.", m.clip("caught")) }
                            WriteMarkPage.Hear -> WriteMarkHearStep(book, m, lesson.hear, side) { go(i + 1) }
                            WriteMarkPage.Read -> WriteMarkReadStep(book, m, lesson, side.padding(bottom = 16.dp)) { go(i + 1) }
                        }
                    }
                    is WriteStep.Marks -> {
                        val q = step.question; val rounds = q.rounds
                        when (q.kind) {
                            "mark_faces" -> WriteMarkFacesStep(book, rounds, side) { go(i + 1) }
                            "mark_koi" -> book.mark(q.mark ?: 31).let { m -> WriteKoiStep(remember { WriteHunt.Mark(book, m, q.look, q.pop) }) { say("Splash, splash, splash!", "You caught ${m.name} every time.", m.clip("caught")) } }
                            "mark_give" -> WriteMarkGiveStep(book, rounds, q.on, side) { go(i + 1) }
                            "mark_hear" -> WriteMarkHearStep(book, book.mark(rounds[0].mark), remember { rounds.map { it.withEveryMark(book) } }, side) { go(i + 1) }
                            "mark_write" -> WriteMarkWriteStep(book, rounds, "review-write", side) { say("Masha’Allah!", "You wrote all ${rounds.size} little marks.", "review-wrote") }
                            else -> WriteMarkWordsStep(book, rounds, side) { go(i + 1) }
                        }
                    }
                    is WriteStep.Joins -> {
                        val q = step.question
                        when (q.kind) {
                            "join_which" -> WriteJoinWhichStep(book, q.which, side) { go(i + 1) }
                            "join_will" -> WriteJoinWillStep(book, q.will, side) { go(i + 1) }
                            "join_koi" -> book.letter(q.hero ?: 24).let { l -> WriteKoiStep(remember { WriteHunt.Join(book, l, q.look, q.swim) }) { say("Splash, splash, splash!", "You caught every ${l.name}.", l.clip("caught")) } }
                            "join_dots" -> WriteJoinDotsStep(book, q.dots, q.pieces, side) { go(i + 1) }
                            "join_whole" -> book.word(q.word ?: "qamar").let { w -> WriteJoinWholeStep(book, w, q.pen, side) { say("Masha’Allah!", "You wrote ${w.say}, ${w.means.lowercase()}.", w.clip, "join-whole-done") } }
                            else -> WriteJoinPictureStep(book, q.read, side) { go(i + 1) }
                        }
                    }
                    is WriteStep.Longs -> {
                        val q = step.question
                        when (q.kind) {
                            "sound_hear" -> WriteSoundThreeStep(book, q.rounds, side) { go(i + 1) }
                            "sound_fits" -> WriteSoundFitsStep(book, remember { q.fits.map { WriteGap.of(book, it, q.from) } }, side) { go(i + 1) }
                            "sound_catch" -> WritePlayStep(WritePlayKind.Lantern, remember { WriteHunt.Sounds(book, q.look, q.rounds) }, "long-catch") { say(WritePlayKind.Lantern.cheer, "You caught every long sound.", "long-caught") }
                            "sound_feed" -> WriteSoundFeedStep(book, q.rounds) { go(i + 1) }
                            "sound_match" -> WriteSoundMatchStep(book, q.read, side) { go(i + 1) }
                            "join_whole" -> book.word(q.word ?: "eed").let { w -> WriteJoinWholeStep(book, w, q.pen, side) { say("Masha’Allah!", "You wrote ${w.say}, ${w.means.lowercase()}.", w.clip, "join-whole-done") } }
                            else -> WriteSoundOutStep(book) { go(i + 1) }
                        }
                    }
                    is WriteStep.Twice -> {
                        val q = step.question; val next = { go(i + 1) }
                        when (q.kind) {
                            "double_hear" -> WriteDoubleCardsStep(book, q.cards, side, next)
                            "double_fits" -> WriteSoundFitsStep(book, remember { q.gaps.map(WriteGap::of) }, side, next)
                            "double_catch" -> WritePlayStep(WritePlayKind.Frog, remember { WriteDoubleHunt(book, book.double(43).copy(pop = q.rounds, look = q.look)) }, "43-catch") { say(WritePlayKind.Frog.cheer, "You caught every Shadda.", "43-caught") }
                            "double_twins" -> WriteTwinCardsStep(book, q.twins, side, next)
                            "double_say" -> WriteSayStep(book, q.says, q.words, side, next)
                            "double_out" -> WriteHatchStep(book, onDone = next)
                            else -> book.word(q.word ?: "hubbun").let { w -> WriteJoinWholeStep(book, w, q.pen, side, q.ends) { say("Masha’Allah!", "You wrote ${w.say}, ${w.means.lowercase()}.", w.clip, "join-whole-done") } }
                        }
                    }
                    is WriteStep.Lasts -> {
                        val q = step.question; val page = q.page; val next = { go(i + 1) }
                        fun cheer() { page?.done?.let { say(it.title, it.text, it.clip) } }
                        when (q.kind) {
                            "last_hear", "last_which" -> page?.let { WriteWhichStep(it, side, next) }
                            "last_fits" -> WriteSoundFitsStep(book, remember { q.blanks.map(WriteGap::of) }, side, next)
                            "last_pop" -> page?.let { WriteBubblesStep(remember { WriteFirstHunt(it) }) { cheer() } }
                            "last_hop" -> page?.let { WriteHopStep(it) { cheer() } }
                            "last_write" -> page?.write?.firstOrNull()?.let { w -> book.word(w.word).let { word -> WriteJoinWholeStep(book, word, w.pen, side, w.last, onInk = { id, lines -> ink[id] = lines }) { say("Masha’Allah!", "You wrote ${word.say}, ${word.means.lowercase()}.", word.clip, "join-whole-done") } } }
                            else -> WriteUpStep(q.sky, next)
                        }
                    }
                    is WriteStep.Join -> {
                        val j = step.join; val hero = book.letter(j.hero)
                        when (step.page) {
                            WriteJoinPage.Push -> WriteJoinPushStep(book, j, side.padding(bottom = 16.dp)) { go(i + 1) }
                            WriteJoinPage.Made -> WriteJoinMadeStep(book, j, side.padding(bottom = 16.dp)) { go(i + 1) }
                            WriteJoinPage.Place -> WriteJoinPlaceStep(book, j, side.padding(bottom = 16.dp)) { go(i + 1) }
                            WriteJoinPage.Rows -> WriteJoinRowsStep(book, j, side.padding(bottom = 16.dp)) { go(i + 1) }
                            WriteJoinPage.Which -> WriteJoinWhichStep(book, j.which, side) { go(i + 1) }
                            WriteJoinPage.Find -> WriteJoinFindStep(book, j.find, side) { go(i + 1) }
                            WriteJoinPage.Dots -> WriteJoinDotsStep(book, j.dots, j.pieces, side) { go(i + 1) }
                            WriteJoinPage.Write -> WriteJoinWriteStep(book, remember { j.write.map(book::shape) }, side) { say("Masha’Allah!", "You wrote them joined up.", "join-wrote") }
                            WriteJoinPage.Play -> {
                                val hunt = remember { WriteHunt.Join(book, hero, j.look, j.pop) }; val found = { say(j.play.cheer, "You ${if (j.play == WritePlayKind.Bubbles) "found" else j.play.counted} every ${hero.name}.", hero.clip(j.play.closes)) }
                                when (j.play) {
                                    WritePlayKind.Bubbles -> WriteBubblesStep(hunt, onDone = found)
                                    WritePlayKind.Koi -> WriteKoiStep(hunt, onDone = found)
                                    else -> WritePlayStep(j.play, hunt, hero.clip(j.play.opens), onDone = found)
                                }
                            }
                            WriteJoinPage.Build -> WriteJoinBuildStep(book, book.word(j.build), side) { go(i + 1) }
                            WriteJoinPage.Read -> WriteReadStep(book, book.word(j.read), "29-read", true, side.padding(bottom = 16.dp)) { go(i + 1) }
                        }
                    }
                    is WriteStep.Sound -> {
                        val s = step.lesson
                        when (step.page) {
                            WriteSoundPage.Pull -> WriteSoundPullStep(book, s, side.padding(bottom = 16.dp)) { go(i + 1) }
                            WriteSoundPage.Made -> WriteSoundMadeStep(book, s, side.padding(bottom = 16.dp)) { go(i + 1) }
                            WriteSoundPage.Pairs -> WriteSoundPairsStep(book, s, side.padding(bottom = 16.dp)) { go(i + 1) }
                            WriteSoundPage.Hear -> WriteSoundHearStep(book, s, side) { go(i + 1) }
                            WriteSoundPage.Which -> WriteSoundWhichStep(book, s.which, side) { go(i + 1) }
                            WriteSoundPage.Play -> {
                                val hunt = remember { WriteHunt.Sound(book, s) }; val found = { say(s.play.cheer, "You ${if (s.play == WritePlayKind.Bubbles) "found" else s.play.counted} every ${s.name.lowercase()}.", s.clip(s.play.closes)) }
                                when (s.play) {
                                    WritePlayKind.Bubbles -> WriteBubblesStep(hunt, onDone = found)
                                    WritePlayKind.Koi -> WriteKoiStep(hunt, onDone = found)
                                    else -> WritePlayStep(s.play, hunt, s.clip(s.play.opens), onDone = found)
                                }
                            }
                            WriteSoundPage.Tap -> WriteSoundTapStep(book, s, side) { go(i + 1) }
                            WriteSoundPage.Build -> WriteJoinBuildStep(book, book.word(s.build), side) { go(i + 1) }
                            WriteSoundPage.Read -> WriteReadStep(book, book.word(s.read), "29-read", true, side.padding(bottom = 16.dp)) { go(i + 1) }
                            WriteSoundPage.Write -> book.word(s.write).let { w -> WriteJoinWholeStep(book, w, s.pen, side) { say("Masha’Allah!", "You wrote ${w.say}, ${w.means.lowercase()}.", w.clip, "join-whole-done") } }
                        }
                    }
                    is WriteStep.Double -> {
                        val d = step.lesson; val next = { go(i + 1) }; val low = side.padding(bottom = 16.dp)
                        when (step.page) {
                            WriteDoublePage.Twins -> WriteTwinsStep(book, d, low, next)
                            WriteDoublePage.Made -> d.made?.let { WriteDoubleMadeStep(book, d, it, low, next) }
                            WriteDoublePage.Pairs -> d.pairs?.let { WriteDoublePairsStep(book, d, it, low, next) }
                            WriteDoublePage.Hear -> d.hear?.let { WriteDoubleHearStep(book, d, it, side, next) }
                            WriteDoublePage.Shadda -> WriteShaddaStep(book, d, side) { say("Masha’Allah!", "You wrote ${d.name} ${d.shadda.size} times.", d.clip("wrote")) }
                            WriteDoublePage.Rows -> d.rows?.let { WriteDoubleRowsStep(book, d, it, low, next) }
                            WriteDoublePage.Put -> WriteDoublePutStep(book, "Where does Kasra go?", d.put, "Kasra goes home with Shadda", "It tucks in right under it", d.clip("put"), low, next)
                            WriteDoublePage.Three -> WriteDoubleThreeStep(book, d.three, side, next)
                            WriteDoublePage.Add -> d.add?.let { WriteDoublePutStep(book, it.title, it.rounds, it.small, it.big, d.clip("add"), low, next) }
                            WriteDoublePage.Play -> {
                                val hunt = remember { WriteDoubleHunt(book, d) }; val found = { say(d.play.cheer, d.found, d.clip(d.play.closes)) }
                                when (d.play) {
                                    WritePlayKind.Bubbles -> WriteBubblesStep(hunt, onDone = found)
                                    WritePlayKind.Koi -> WriteKoiStep(hunt, onDone = found)
                                    else -> WritePlayStep(d.play, hunt, d.clip(d.play.opens), onDone = found)
                                }
                            }
                            WriteDoublePage.Tap -> d.tap?.let { WriteDoubleTapStep(book, d, it, side, next) }
                            WriteDoublePage.Build -> WriteJoinBuildStep(book, book.word(d.build ?: d.read), side, next)
                            WriteDoublePage.Read -> WriteReadStep(book, book.word(d.read), "29-read", true, low, next)
                            WriteDoublePage.Write -> book.word(d.write).let { w -> WriteJoinWholeStep(book, w, d.pen, side, listOf(d.last)) { say("Masha’Allah!", "You wrote ${w.say}, ${w.means.lowercase()}.", w.clip, "join-whole-done") } }
                            WriteDoublePage.Endings -> WriteEndingsStep(book, d, low, next)
                            WriteDoublePage.Match -> WriteSoundMatchStep(book, listOf(d.match), side, "Old words, new endings", d.clip("match"), next)
                        }
                    }
                    is WriteStep.First -> WriteFirstPageView(book, step.lesson, step.page, ink, { title, text, clip -> say(title, text, clip) }) { go(i + 1) }
                    else -> Unit
                }
            }
        }
        LessonFeedbackSheet(visible = praise != null, correct = true, title = words.first, message = words.second) { if (praise != null) go(index + 1) }
    }
    if (leaving) LeaveLessonSheet(onKeepLearning = { leaving = false }, onLeave = {
        leaving = false
        AppEvents.send("write_lesson_abandoned", facts + tries() + ("step" to steps[index].name))
        onClose()
    })
}

/** While [on], the clock and battery at the top are white */
@Composable
internal fun WriteDarkBar(on: Boolean) {
    val view = LocalView.current
    DisposableEffect(on) {
        val bars = if (on) (view.context as? Activity)?.window?.let { WindowCompat.getInsetsController(it, view) } else null
        val was = bars?.isAppearanceLightStatusBars
        bars?.isAppearanceLightStatusBars = false
        onDispose { if (was != null) bars.isAppearanceLightStatusBars = was }
    }
}
