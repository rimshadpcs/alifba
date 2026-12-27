package com.alifba.alifba.presenation.write

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alifba.alifba.R
import com.alifba.alifba.ui_components.widgets.LessonPrimaryButton
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.math.sin

/* The end of a Write lesson: the gold letter card and the letter book, a little mark's gold card, or a unit's chest. iOS: WriteEndScreens.swift. */

@Composable
internal fun RowScope.Stat(value: String, label: String, colour: Color, k: Float) {
    Column(Modifier.weight(1f).writeCard(RoundedCornerShape(18.dp)).padding(vertical = (12 * k).dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = writeBold(25 * k, colour))
        Text(label, style = writeBold(14 * k, WriteTheme.soft), maxLines = 1)
    }
}

/** Slow paper confetti */
@Composable
private fun Confetti() {
    val calm = rememberCalm(); var t by remember { mutableFloatStateOf(1.3f) }
    if (!calm) LaunchedEffect(Unit) { val start = withFrameNanos { it }; while (true) withFrameNanos { t = 1.3f + (it - start) / 1e9f } }
    val colours = listOf(WriteTheme.gold, LessonTheme.primary, LessonTheme.correct, LessonTheme.wrong, Color(0xFFF2A0B4))
    Canvas(Modifier.fillMaxSize()) {
        for (i in 0 until 14) {
            val u = (t / 4.2f + i * 0.137f) % 1; val at = Offset(size.width * ((i * 37 + 9) % 100) / 100 + sin(u * 9 + i) * 10.dp.toPx(), -20.dp.toPx() + (size.height + 40.dp.toPx()) * u)
            rotate(u * 540 + i * 40, at) { drawRoundRect(colours[i % 5].copy(alpha = 0.9f), at - Offset(5.dp.toPx(), 8.dp.toPx()), Size(10.dp.toPx(), 16.dp.toPx()), CornerRadius(3.dp.toPx())) }
        }
    }
}

@Composable
internal fun EndPage(title: String, note: String, onDone: () -> Unit, middle: @Composable ColumnScope.(k: Float) -> Unit) {
    val big = LessonTheme.scale()
    LaunchedEffect(Unit) { SoundEffectManager.tapHaptic(); SoundEffectManager.playCorrectSound() }
    Box(Modifier.fillMaxSize().background(Color.White).drawBehind { drawRect(Brush.radialGradient(listOf(Color(0xFFFFF0C6), Color.White), Offset(size.width / 2, size.height * 0.34f), 420 * big * density)) }, contentAlignment = Alignment.TopCenter) {
        Confetti()
        BoxWithConstraints(Modifier.statusBarsPadding().navigationBarsPadding().widthIn(max = writePageWidth()).fillMaxHeight()) {
        // Everything shrinks together on a short phone, so Continue always shows
        val k = min(big, (maxHeight.value - 90) / 640)
        Column(
            Modifier.fillMaxSize().padding(horizontal = LessonTheme.margin).padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((20 * k).dp)
        ) {
            Column(Modifier.padding(top = (26 * k).dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((6 * k).dp)) {
                Text(title, style = writeBold(32 * k).copy(textAlign = TextAlign.Center))
                Text(note, style = writeBold(18 * k, WriteTheme.soft).copy(textAlign = TextAlign.Center))
            }
            middle(k)
            Spacer(Modifier.weight(1f))
            LessonPrimaryButton("Continue", onClick = onDone)
        }
        }
    }
}

@Composable
fun WriteLearnedScreen(book: WriteBook, letter: WriteLetter, steps: Int, again: Boolean, learned: Set<Int>, onDone: () -> Unit) {
    val context = LocalContext.current; val count = (learned + letter.order).size
    val shown = remember { Animatable(0f) }; val shine = remember { Animatable(-220f) }
    LaunchedEffect(Unit) { WriteSounds.say(letter.clip(if (again) "name" else "learned")); launch { delay(500); shine.animateTo(220f, tween(1500)) }; shown.animateTo(1f, spring(0.6f, 158f)) }
    EndPage(if (again) "Lovely ${letter.name}!" else "You learned ${letter.name}!", if (again) "Practice makes it stick" else "Added to your letter book", onDone) { k ->
        val shape = RoundedCornerShape((30 * k).dp)
        Box(Modifier.padding(vertical = (8 * k).dp).graphicsLayer { val v = shown.value; rotationZ = 10 - 14 * v; scaleX = 0.5f + 0.5f * v; scaleY = scaleX }) {
            Box(Modifier.matchParentSize().offset(y = 8.dp).background(Color(0xFFD9A21F), shape))
            Box(Modifier.size((204 * k).dp, (256 * k).dp).clip(shape).background(Brush.linearGradient(listOf(Color(0xFFFFD866), WriteTheme.gold, Color(0xFFF5B427)))), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((8 * k).dp)) {
                    WriteInk(letter, Color.White, Modifier.size((172 * k).dp, (166 * k).dp), padding = 4f, most = 0.5f * k, shade = Color(0xFFD9A21F))
                    Text(letter.name, Modifier.background(Color.White.copy(alpha = 0.92f), RoundedCornerShape((12 * k).dp)).padding(horizontal = (14 * k).dp, vertical = (4 * k).dp), style = writeBold(19 * k, Color(0xFF7A5200)))
                }
                Box(Modifier.graphicsLayer { translationX = shine.value * k * density; rotationZ = 20f; scaleY = 1.6f }.size((44 * k).dp, (256 * k).dp).background(Color.White.copy(alpha = 0.35f)))
            }
            WriteShape(letter, Modifier.align(Alignment.BottomEnd).offset((16 * k).dp, (14 * k).dp).size((76 * k).dp).background(Color.White, RoundedCornerShape((18 * k).dp)).padding(3.dp).background(WriteTheme.paper, RoundedCornerShape((16 * k).dp)).padding((4 * k).dp), ink = false)
        }
        Row(horizontalArrangement = Arrangement.spacedBy((10 * k).dp)) {
            Stat("$steps", "activities", LessonTheme.primary, k)
            Stat("${WriteTraceRules.ROUNDS}", "times traced", LessonTheme.correct, k)
            Stat(if (again) "★" else "+${WriteProgress.LETTER_XP}", if (again) "practised" else "XP", WriteTheme.amber, k)
        }
        Column(verticalArrangement = Arrangement.spacedBy((8 * k).dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Your letter book", style = writeBold(16 * k, WriteTheme.soft)); Text("$count of 28 letters", style = writeBold(16 * k, WriteTheme.soft))
            }
            Box(Modifier.fillMaxWidth().height((14 * k).dp).background(LessonTheme.track, CircleShape)) { Box(Modifier.fillMaxWidth(count / 28f).fillMaxHeight().background(WriteTheme.gold, CircleShape)) }
            // Ten letters with this one among them, read from the right like the alphabet
            val first = (letter.order - 5).coerceIn(1, 19)
            Row(Modifier.fillMaxWidth()) {
                for (o in (first until first + 10).reversed()) Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    WriteArabic(book.letter(o).letter, 25 * k, if (o == letter.order) LessonTheme.primary else if (o in learned) WriteTheme.amber else Color(0xFFCBD1E0))
                }
            }
        }
    }
}

@Composable
fun WriteMarkLearnedScreen(book: WriteBook, mark: WriteMark, lesson: WriteMarkLesson, steps: Int, again: Boolean, learned: Set<Int>, onDone: () -> Unit) {
    val all = book.marksOf(mark.unit); val have = learned + mark.order
    val shown = remember { Animatable(0f) }; val shine = remember { Animatable(-220f) }
    LaunchedEffect(Unit) { WriteSounds.say(mark.clip(if (again) "name" else "learned")); launch { delay(500); shine.animateTo(220f, tween(1500)) }; shown.animateTo(1f, spring(0.6f, 158f)) }
    EndPage(if (again) "Lovely ${mark.name}!" else "You learned ${mark.name}!", if (again) "Practice makes it stick" else if (have.size > 1) "You can read ${have.size} words now" else "You can read ${lesson.word.say}", onDone) { k ->
        val shape = RoundedCornerShape((30 * k).dp)
        Box(Modifier.padding(vertical = (8 * k).dp).graphicsLayer { val v = shown.value; rotationZ = 10 - 14 * v; scaleX = 0.5f + 0.5f * v; scaleY = scaleX }) {
            Box(Modifier.matchParentSize().offset(y = 8.dp).background(Color(0xFFD9A21F), shape))
            Box(Modifier.size((204 * k).dp, (240 * k).dp).clip(shape).background(Brush.linearGradient(listOf(Color(0xFFFFD866), WriteTheme.gold, Color(0xFFF5B427)))), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((6 * k).dp)) {
                    WriteMarkRing(mark, Modifier.size((164 * k).dp), Color.White, Color.White, shade = Color(0xFFD9A21F))
                    Text(mark.name, Modifier.background(Color.White.copy(alpha = 0.92f), RoundedCornerShape((12 * k).dp)).padding(horizontal = (14 * k).dp, vertical = (4 * k).dp), style = writeBold(19 * k, Color(0xFF7A5200)))
                }
                Box(Modifier.graphicsLayer { translationX = shine.value * k * density; rotationZ = 20f; scaleY = 1.6f }.size((44 * k).dp, (240 * k).dp).background(Color.White.copy(alpha = 0.35f)))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy((10 * k).dp)) {
            Stat("$steps", "activities", LessonTheme.primary, k)
            Stat("1", "word read", LessonTheme.correct, k)
            Stat(if (again) "★" else "+${WriteProgress.LETTER_XP}", if (again) "practised" else "XP", WriteTheme.amber, k)
        }
        Column(verticalArrangement = Arrangement.spacedBy((8 * k).dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Little marks", style = writeBold(16 * k, WriteTheme.soft)); Text("${have.size} of ${all.size}", style = writeBold(16 * k, WriteTheme.soft))
            }
            Box(Modifier.fillMaxWidth().height((14 * k).dp).background(LessonTheme.track, CircleShape)) { Box(Modifier.fillMaxWidth(have.size / all.size.toFloat()).fillMaxHeight().background(WriteTheme.gold, CircleShape)) }
            // Read from the right, like the letters
            Row(Modifier.fillMaxWidth()) {
                for (m in all.reversed()) Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    val mine = m.order in have
                    WriteMarkRing(m, Modifier.size((52 * k).dp), if (mine) WriteTheme.amber else Color(0xFFC3CADB), Color(if (mine) 0xFFF3D489 else 0xFFDDE2EE))
                }
            }
        }
    }
}

/** A sound lesson's end: the letter said long on the gold card, a long caterpillar, and the words it opened */
@Composable
fun WriteSoundedScreen(book: WriteBook, lesson: WriteSoundLesson, again: Boolean, done: Set<Int>, onDone: () -> Unit) {
    val all = book.soundsOf(lesson.unit); val have = all.count { it.order in done || it.order == lesson.order }; val words = listOf(book.word(lesson.build), book.word(lesson.read)); val sound = lesson.stretched(lesson.letter)
    val shown = remember { Animatable(0f) }; val shine = remember { Animatable(-240f) }
    LaunchedEffect(Unit) { if (!again) WriteSounds.say("long-done"); launch { delay(500); shine.animateTo(240f, tween(1500)) }; shown.animateTo(1f, spring(0.6f, 158f)) }
    EndPage(if (again) "Lovely long sounds!" else "You can say it long!", if (again) "Practice makes it stick" else "You can read 2 more words", onDone) { k ->
        val shape = RoundedCornerShape((30 * k).dp)
        Box(Modifier.padding(vertical = (8 * k).dp).graphicsLayer { val v = shown.value; rotationZ = 9 - 12 * v; scaleX = 0.5f + 0.5f * v; scaleY = scaleX }) {
            Box(Modifier.matchParentSize().offset(y = 8.dp).background(Color(0xFFD9A21F), shape))
            Box(Modifier.size((236 * k).dp, (200 * k).dp).clip(shape).background(Brush.linearGradient(listOf(Color(0xFFFFD866), WriteTheme.gold, Color(0xFFF5B427)))), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.height((136 * k).dp), contentAlignment = Alignment.Center) {
                        val shade = Color(0xFFD9A21F)
                        WriteSoundText(book, sound, 84 * k, Modifier.offset(y = 4.dp), shade, shade); WriteSoundText(book, sound, 84 * k, ink = Color.White, tint = Color.White)
                    }
                    Text(lesson.name, Modifier.background(Color.White.copy(alpha = 0.92f), RoundedCornerShape((12 * k).dp)).padding(horizontal = (16 * k).dp, vertical = (5 * k).dp), style = writeBold(20 * k, Color(0xFF7A5200)))
                }
                Box(Modifier.graphicsLayer { translationX = shine.value * k * density; rotationZ = 20f; scaleY = 1.6f }.size((44 * k).dp, (200 * k).dp).background(Color.White.copy(alpha = 0.35f)))
            }
        }
        WriteCrawl(7, 66 * k)
        Row(horizontalArrangement = Arrangement.spacedBy((12 * k).dp)) {
            for (w in words) Row(
                Modifier.weight(1f).height((82 * k).dp).writeCard(RoundedCornerShape(18.dp)).writeTap("Hear ${w.say}, ${w.means}") { SoundEffectManager.tapHaptic(); WriteSounds.say(w.clip) },
                horizontalArrangement = Arrangement.spacedBy((8 * k).dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically
            ) { WordPicture(w.picture, Modifier.size((46 * k).dp)); WriteArabic(w.text, 36 * k, WriteTheme.amber) }
        }
        Column(verticalArrangement = Arrangement.spacedBy((8 * k).dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(book.units[lesson.unit - 1].title, style = writeBold(16 * k, WriteTheme.soft)); Text("$have of ${all.size}", style = writeBold(16 * k, WriteTheme.soft))
            }
            Box(Modifier.fillMaxWidth().height((14 * k).dp).background(LessonTheme.track, CircleShape)) { Box(Modifier.fillMaxWidth(have / all.size.toFloat()).fillMaxHeight().background(WriteTheme.gold, CircleShape)) }
        }
    }
}

/** A doubles lesson's end: what was doubled on the gold card, the twins or the ringing bell, and three words */
@Composable
fun WriteDoubledScreen(book: WriteBook, lesson: WriteDoubleLesson, again: Boolean, done: Set<Int>, onDone: () -> Unit) {
    val all = book.doublesOf(lesson.unit); val have = all.count { it.order in done || it.order == lesson.order }; val shown = remember { Animatable(0f) }; val shine = remember { Animatable(-240f) }
    LaunchedEffect(Unit) { if (!again) WriteSounds.say(lesson.clip("done")); launch { delay(500); shine.animateTo(240f, tween(1500)) }; shown.animateTo(1f, spring(0.6f, 158f)) }
    EndPage(lesson.end.title, if (again) "Practice makes it stick" else lesson.end.note, onDone) { k ->
        val shape = RoundedCornerShape((30 * k).dp)
        Box(Modifier.padding(vertical = (8 * k).dp).graphicsLayer { val v = shown.value; rotationZ = 9 - 12 * v; scaleX = 0.5f + 0.5f * v; scaleY = scaleX }) {
            Box(Modifier.matchParentSize().offset(y = 8.dp).background(Color(0xFFD9A21F), shape))
            Box(Modifier.size((236 * k).dp, (200 * k).dp).clip(shape).background(Brush.linearGradient(listOf(Color(0xFFFFD866), WriteTheme.gold, Color(0xFFF5B427)))), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.height((140 * k).dp), contentAlignment = Alignment.Center) {
                        WriteArabic(lesson.badge.text(book), 82 * k, Color(0xFFD9A21F), Modifier.offset(y = 4.dp)); WriteArabic(lesson.badge.text(book), 82 * k, Color.White)
                    }
                    Text(lesson.name, Modifier.background(Color.White.copy(alpha = 0.92f), RoundedCornerShape((12 * k).dp)).padding(horizontal = (16 * k).dp, vertical = (5 * k).dp), style = writeBold(20 * k, Color(0xFF7A5200)))
                }
                Box(Modifier.graphicsLayer { translationX = shine.value * k * density; rotationZ = 20f; scaleY = 1.6f }.size((44 * k).dp, (200 * k).dp).background(Color.White.copy(alpha = 0.35f)))
            }
        }
        WriteDoubleArt(lesson.badge, 70 * k, true)
        Row(horizontalArrangement = Arrangement.spacedBy((10 * k).dp)) {
            // Read from the right
            for (w in lesson.end.words.map(book::word).reversed()) Box(
                Modifier.weight(1f).height((82 * k).dp).writeCard(RoundedCornerShape(18.dp)).writeTap("Hear ${w.say}, ${w.means}") { SoundEffectManager.tapHaptic(); WriteSounds.say(w.clip) },
                contentAlignment = Alignment.Center
            ) { WriteArabic(w.text, 30 * k, WriteTheme.amber) }
        }
        Column(verticalArrangement = Arrangement.spacedBy((8 * k).dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(book.units[lesson.unit - 1].title, style = writeBold(16 * k, WriteTheme.soft)); Text("$have of ${all.size}", style = writeBold(16 * k, WriteTheme.soft))
            }
            Box(Modifier.fillMaxWidth().height((14 * k).dp).background(LessonTheme.track, CircleShape)) { Box(Modifier.fillMaxWidth(have / all.size.toFloat()).fillMaxHeight().background(WriteTheme.gold, CircleShape)) }
        }
    }
}

/** A first words lesson's end: what it was about on the gold card, its picture, and its words */
@Composable
fun WriteFirstDoneScreen(book: WriteBook, lesson: WriteFirstLesson, again: Boolean, done: Set<Int>, onDone: () -> Unit) {
    val all = book.firstsOf(lesson.unit); val have = all.count { it.order in done || it.order == lesson.order }; val shown = remember { Animatable(0f) }; val shine = remember { Animatable(-240f) }
    val two = lesson.end.gold.size > 1; val words = lesson.end.words.map(book::word)
    LaunchedEffect(Unit) { if (!again) WriteSounds.say("${lesson.order}-end"); launch { delay(500); shine.animateTo(240f, tween(1500)) }; shown.animateTo(1f, spring(0.6f, 158f)) }
    EndPage(lesson.end.title, if (again) "Practice makes it stick" else lesson.end.note, onDone) { k ->
        val shape = RoundedCornerShape((30 * k).dp)
        Box(Modifier.padding(vertical = (8 * k).dp).graphicsLayer { val v = shown.value; rotationZ = 9 - 12 * v; scaleX = 0.5f + 0.5f * v; scaleY = scaleX }.clearAndSetSemantics { contentDescription = "${lesson.name} learned" }) {
            Box(Modifier.matchParentSize().offset(y = 8.dp).background(Color(0xFFD9A21F), shape))
            Box(Modifier.size((236 * k).dp, (200 * k).dp).clip(shape).background(Brush.linearGradient(listOf(Color(0xFFFFD866), WriteTheme.gold, Color(0xFFF5B427)))), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    for (line in lesson.end.gold) Box(Modifier.height(((if (two) 68 else 140) * k).dp), contentAlignment = Alignment.Center) {
                        val size = (if (two) 56 else 84) * k
                        WriteArabic(line, size, Color(0xFFD9A21F), Modifier.offset(y = 4.dp)); WriteArabic(line, size, Color.White)
                    }
                    Text(lesson.end.name, Modifier.background(Color.White.copy(alpha = 0.92f), RoundedCornerShape((12 * k).dp)).padding(horizontal = (16 * k).dp, vertical = (5 * k).dp), style = writeBold(20 * k, Color(0xFF7A5200)))
                }
                Box(Modifier.graphicsLayer { translationX = shine.value * k * density; rotationZ = 20f; scaleY = 1.6f }.size((44 * k).dp, (200 * k).dp).background(Color.White.copy(alpha = 0.35f)))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy((18 * k).dp)) { for (name in lesson.end.art) WordPicture(name, Modifier.height((78 * k).dp)) }
        Row(horizontalArrangement = Arrangement.spacedBy((10 * k).dp)) {
            // Read from the right
            for (w in words.reversed()) Box(
                Modifier.weight(1f).height((82 * k).dp).writeCard(RoundedCornerShape(18.dp)).writeTap("Hear ${w.say}, ${w.means}") { SoundEffectManager.tapHaptic(); WriteSounds.say(w.clip) }.padding(horizontal = (5 * k).dp),
                contentAlignment = Alignment.Center
            ) { WriteFirstLine(AnnotatedString(w.text, SpanStyle(WriteTheme.amber)), (if (words.size == 1) 40 else 30) * k, Modifier.fillMaxWidth()) }
        }
        Column(verticalArrangement = Arrangement.spacedBy((8 * k).dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(book.units[lesson.unit - 1].title, style = writeBold(16 * k, WriteTheme.soft)); Text("$have of ${all.size}", style = writeBold(16 * k, WriteTheme.soft))
            }
            Box(Modifier.fillMaxWidth().height((14 * k).dp).background(LessonTheme.track, CircleShape)) { Box(Modifier.fillMaxWidth(have / all.size.toFloat()).fillMaxHeight().background(WriteTheme.gold, CircleShape)) }
        }
    }
}

/** A joining lesson's end: the letter in its three places on the gold card, and the words it opened */
@Composable
fun WriteJoinedScreen(book: WriteBook, lesson: WriteJoin, steps: Int, again: Boolean, done: Set<Int>, onDone: () -> Unit) {
    val all = book.joinsOf(lesson.unit).size; val have = (done + lesson.order).size; val words = listOf(book.word(lesson.read), book.word(lesson.build))
    // A letter that lets go has no start or middle of its own: its friends stand with it
    val forms = if (WriteForm.joins(book.letter(lesson.hero).letter)) listOf("e", "m", "s").map { WriteForm(lesson.hero, it) } else lesson.letters.takeLast(3).reversed().map { WriteForm(it, "e") }
    val shown = remember { Animatable(0f) }; val shine = remember { Animatable(-260f) }
    LaunchedEffect(Unit) { if (!again) WriteSounds.say("join-done"); launch { delay(500); shine.animateTo(260f, tween(1500)) }; shown.animateTo(1f, spring(0.6f, 158f)) }
    EndPage(if (again) "Lovely joining!" else "They all join up!", if (again) "Practice makes it stick" else "You can read 2 more words", onDone) { k ->
        val shape = RoundedCornerShape((30 * k).dp)
        Box(Modifier.padding(vertical = (8 * k).dp).graphicsLayer { val v = shown.value; rotationZ = 9 - 12 * v; scaleX = 0.5f + 0.5f * v; scaleY = scaleX }) {
            Box(Modifier.matchParentSize().offset(y = 8.dp).background(Color(0xFFD9A21F), shape))
            Box(Modifier.size((270 * k).dp, (200 * k).dp).clip(shape).background(Brush.linearGradient(listOf(Color(0xFFFFD866), WriteTheme.gold, Color(0xFFF5B427)))), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((10 * k).dp)) {
                    Row(Modifier.height((104 * k).dp), horizontalArrangement = Arrangement.spacedBy((14 * k).dp), verticalAlignment = Alignment.CenterVertically) {
                        for (f in forms) Box(contentAlignment = Alignment.Center) {
                            WriteArabic(f.text(book), 62 * k, Color(0xFFD9A21F), Modifier.offset(y = 4.dp)); WriteArabic(f.text(book, Color.White, Color(0xFFFFEFBE)), 62 * k)
                        }
                    }
                    Text("${lesson.letters.size} letters joined", Modifier.background(Color.White.copy(alpha = 0.92f), RoundedCornerShape((12 * k).dp)).padding(horizontal = (14 * k).dp, vertical = (5 * k).dp), style = writeBold(18 * k, Color(0xFF7A5200)))
                }
                Box(Modifier.graphicsLayer { translationX = shine.value * k * density; rotationZ = 20f; scaleY = 1.6f }.size((44 * k).dp, (200 * k).dp).background(Color.White.copy(alpha = 0.35f)))
            }
        }
        Row(Modifier.padding(top = (8 * k).dp), horizontalArrangement = Arrangement.spacedBy((12 * k).dp)) {
            for (w in words) Row(
                Modifier.weight(1f).height((82 * k).dp).writeCard(RoundedCornerShape(18.dp)).writeTap("Hear ${w.say}, ${w.means}") { SoundEffectManager.tapHaptic(); WriteSounds.say(w.clip) },
                horizontalArrangement = Arrangement.spacedBy((8 * k).dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically
            ) { WordPicture(w.picture, Modifier.size((46 * k).dp)); WriteArabic(w.text, 36 * k, WriteTheme.amber) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy((10 * k).dp)) {
            Stat("$steps", "activities", LessonTheme.primary, k)
            Stat("2", "words read", LessonTheme.correct, k)
            Stat(if (again) "★" else "+${WriteProgress.LETTER_XP}", if (again) "practised" else "XP", WriteTheme.amber, k)
        }
        Column(verticalArrangement = Arrangement.spacedBy((8 * k).dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Letters join up", style = writeBold(16 * k, WriteTheme.soft)); Text("$have of $all", style = writeBold(16 * k, WriteTheme.soft))
            }
            Box(Modifier.fillMaxWidth().height((14 * k).dp).background(LessonTheme.track, CircleShape)) { Box(Modifier.fillMaxWidth(have / all.toFloat()).fillMaxHeight().background(WriteTheme.gold, CircleShape)) }
        }
    }
}

@Composable
fun WriteReviewedScreen(book: WriteBook, unit: WriteUnit, questions: Int, again: Boolean, onDone: () -> Unit) {
    val letters = book.lettersOf(unit.id); val marks = book.marksOf(unit.id); val sounds = book.soundsOf(unit.id); val doubles = book.doublesOf(unit.id).isNotEmpty()
    // Every word of the unit, five to a row; the doubles' longer ones come in rows of their own
    val rows = (if (doubles) unit.review.lastOrNull()?.read.orEmpty() else (book.joinsOf(unit.id).flatMap { listOf(it.build, it.read) } + sounds.flatMap { it.words }).chunked(5)).map { it.map(book::word) }; val words = rows.flatten()
    var open by remember { mutableStateOf(false) }; val pop = remember { Animatable(0f) }
    LaunchedEffect(Unit) { delay(600); open = true; SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Done); if (marks.isNotEmpty()) WriteSounds.say("review-done"); if (words.isNotEmpty()) WriteSounds.say(if (doubles) "double-chest" else if (sounds.isNotEmpty()) "long-chest" else "join-chest"); pop.animateTo(1f, spring(0.5f, 320f)) }
    EndPage("Unit ${unit.id} complete!", if (doubles) "You can read every double" else if (sounds.isNotEmpty()) "You can say it short and long" else if (words.isEmpty()) "${unit.title}, all ${if (marks.isEmpty()) "${letters.size} letters" else "${marks.size} marks"}" else "All 28 letters join up", onDone) { k ->
        Box(Modifier.height((250 * k).dp).width((300 * k).dp), contentAlignment = Alignment.Center) {
            if (open) WriteBurst(Modifier.fillMaxSize(), 170 * k)
            Image(painterResource(if (open) R.drawable.write_chest_open else R.drawable.write_chest), null,
                Modifier.size((210 * k).dp).graphicsLayer { transformOrigin = TransformOrigin(0.5f, 1f); scaleX = 1.04f - 0.04f * pop.value; scaleY = 0.94f + 0.06f * pop.value },
                alignment = Alignment.BottomCenter, contentScale = ContentScale.Fit)
            if (doubles && open) for (side in listOf(-1, 1)) WritePicture(if (side < 0) "chick_back" else "chick", chickBox, 74 * k,
                Modifier.graphicsLayer { transformOrigin = TransformOrigin(0.5f, 1f); translationX = side * 128 * k * density; translationY = 72 * k * density; scaleX = 0.2f + 0.8f * pop.value; scaleY = scaleX })
            // The caterpillar that grew at the top of its pages
            if (sounds.isNotEmpty()) WriteFly(Modifier.size((104 * k).dp).graphicsLayer { translationX = 112 * k * density * pop.value; translationY = (12 * pop.value - 84) * k * density })
        }
        // From the right
        if (words.isNotEmpty()) Column(Modifier.fillMaxWidth()) {
            for (row in rows) Row(Modifier.fillMaxWidth()) { for (w in row.reversed()) Box(Modifier.weight(1f).height((42 * k).dp), contentAlignment = Alignment.Center) { WriteArabic(w.text, 27 * k, WriteTheme.amber) } }
        } else Row(Modifier.fillMaxWidth()) {
            for (l in letters.reversed()) Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { WriteArabic(l.letter, 32 * k, WriteTheme.amber) }
            // Each mark over the word it was read in, from the right
            for (m in marks.reversed()) Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((2 * k).dp)) {
                WriteMarkRing(m, Modifier.size((54 * k).dp), WriteTheme.amber, Color(0xFFF3D489))
                WriteArabic(m.lesson?.word?.text.orEmpty(), 31 * k, WriteTheme.amber)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy((10 * k).dp)) {
            Stat("$questions", "questions", LessonTheme.primary, k)
            Stat("${if (words.isNotEmpty()) words.size else if (marks.isEmpty()) letters.size else marks.size}", if (sounds.isNotEmpty()) "new words" else if (words.isEmpty() && marks.isEmpty()) "letters" else "words", LessonTheme.correct, k)
            Stat(if (again) "★" else "+${WriteProgress.REVIEW_XP}", if (again) "practised" else "XP", WriteTheme.amber, k)
        }
    }
}
