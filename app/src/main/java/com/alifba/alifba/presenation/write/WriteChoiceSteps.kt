package com.alifba.alifba.presenation.write

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.alifba.alifba.ui_components.widgets.AnswerCard
import com.alifba.alifba.ui_components.widgets.AnswerState
import com.alifba.alifba.ui_components.widgets.LessonPrimaryButton
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min

/*
 * Meeting the letter and the picture it looks like, and the quick questions: which picture looks like this letter, and which
 * letter hides in this picture. One tap answers; the right one turns green, the black letter comes up in its picture, and the
 * lesson moves on by itself. iOS: WriteChoiceSteps.swift.
 */

/**
 * The letter on its own, then the picture it looks like, then the black letter blinking in its place.
 * [title] replaces "Meet Baa" (onboarding uses its own).
 */
@Composable
fun WriteMeetStep(letter: WriteLetter, modifier: Modifier = Modifier, title: String? = null, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val context = LocalContext.current
    val shown = remember { Animatable(0.6f) }; val picture = remember { Animatable(0f) }; val looks = remember { Animatable(0f) }
    var round by remember { mutableIntStateOf(0) }
    // Continue comes once the voice has finished, so the child hears all of it. Onboarding speaks too, but never holds a parent up.
    var heard by remember { mutableStateOf(title != null) }; val ready by animateFloatAsState(if (heard) 1f else 0f, tween(300), label = "continue")
    LaunchedEffect(round) {
        delay(1600)     // by now the voice has begun, if it can
        WriteSounds.quiet(); heard = true
    }
    val again = { SoundEffectManager.tapHaptic(); round += 1 }
    LaunchedEffect(Unit) { shown.animateTo(1f, spring(0.6f, 195f)) }
    LaunchedEffect(round) {
        if (round > 0) picture.animateTo(0f, tween(300))
        // "This is Baa. It says ba, ba." Then the picture comes in as "It looks like a boat" begins.
        // The letter is on its own for a moment even when nothing can be said.
        val began = System.nanoTime()
        WriteSounds.sayFirst(letter.clip("meet"), letter.clip("looks"))
        delay(1500 - (System.nanoTime() - began) / 1_000_000)
        launch { looks.animateTo(1f, tween(400)) }
        picture.animateTo(1f, tween(700)); delay(1300)
        repeat(3) { picture.animateTo(WRITE_FADED, tween(350)); delay(650); picture.animateTo(1f, tween(350)); delay(600) }
    }
    Column(modifier.fillMaxSize()) {
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((18 * k).dp)) {
            WriteHeading(title ?: "Meet ${letter.name}")
            Column(
                Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = (430 * k).dp).writeCard(RoundedCornerShape(LessonTheme.imageRadius), WriteTheme.paper, WriteTheme.paperLine, 6.dp).padding((12 * k).dp, (16 * k).dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((8 * k).dp)
            ) {
                WriteShape(letter, Modifier.weight(1f).fillMaxWidth().graphicsLayer { scaleX = shown.value; scaleY = shown.value }.writeTap("Show again", onClick = again)) { picture.value }
                WriteSoundButton(letter.name.lowercase(), letter.letterClip)
            }
            Row(Modifier.fillMaxWidth().writeCard(RoundedCornerShape(22.dp)).padding((16 * k).dp, (12 * k).dp), horizontalArrangement = Arrangement.spacedBy((12 * k).dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy((4 * k).dp)) {
                    Text(buildAnnotatedString {
                        append("${letter.name} makes the ")
                        withStyle(SpanStyle(color = LessonTheme.primary)) { append(letter.sound) }
                        append(" sound")
                    }, style = writeBold(17 * k, WriteTheme.soft))
                    Text("It looks like ${letter.shape}", Modifier.graphicsLayer { alpha = looks.value }, style = writeBold(20 * k))
                }
                Box(Modifier.size((46 * k).dp).background(LessonTheme.primary.copy(alpha = 0.12f), CircleShape).writeTap("Show again", onClick = again), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Replay, null, Modifier.size((25 * k).dp), tint = LessonTheme.primary)
                }
            }
        }
        LessonPrimaryButton("Continue", Modifier.padding(top = 12.dp).graphicsLayer { alpha = ready }.then(if (heard) Modifier else Modifier.clearAndSetSemantics { }), onClick = { if (heard) onDone() })
    }
}

/** Four cards, two by two, or as many as [across]. A wrong one wiggles and can be tried again after; the right one turns green. The same cards can be asked about again: give it another [right]. [onWrong] says something else than "try again"; with [waits], it goes on only once she has finished. */
@Composable
internal fun <T : Any> WriteChoices(items: List<T>, right: T, height: Float, onRight: () -> Unit, onSolved: () -> Unit = {}, across: Int = 2, onWrong: ((T) -> Unit)? = null, waits: Boolean = false, label: @Composable (T, Boolean) -> Unit) {
    val k = LessonTheme.scale(); val scope = rememberCoroutineScope()
    val done by rememberUpdatedState(onRight)
    var wrong by remember { mutableStateOf<T?>(null) }
    // The one chosen rightly; done once it is the one asked for
    var chosen by remember { mutableStateOf<T?>(null) }
    val solved = chosen == right
    val tries = remember { mutableStateMapOf<T, Int>() }
    val shown = remember { List(items.size) { Animatable(0f) } }
    LaunchedEffect(Unit) { shown.forEach { a -> delay(130); scope.launch { a.animateTo(1f, spring(0.65f, 440f)) } } }
    LaunchedEffect(wrong) { if (wrong != null) { delay(700); wrong = null } }
    LaunchedEffect(chosen) { if (chosen != null) { delay(1400); if (waits) WriteSounds.quiet(6_000); done() } }
    Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy((16 * k).dp)) {
        items.withIndex().chunked(across).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy((16 * k).dp)) {
                for ((i, item) in pair) Box(Modifier.weight(1f).writeWiggle(tries[item] ?: 0).graphicsLayer { val v = shown[i].value; alpha = v.coerceIn(0f, 1f); scaleX = 0.7f + 0.3f * v; scaleY = scaleX }) {
                    AnswerCard(
                        if (solved && item == right) AnswerState.Correct else if (wrong == item) AnswerState.Wrong else AnswerState.Normal,
                        Modifier.fillMaxWidth().height(height.dp), enabled = !solved,
                        onClick = {
                            SoundEffectManager.tapHaptic()
                            if (item == right) { wrong = null; chosen = item; onSolved(); SoundEffectManager.playCorrectSound() }
                            else { wrong = item; tries[item] = (tries[item] ?: 0) + 1; WriteSounds.play(WriteSounds.Effect.Miss); if (onWrong != null) onWrong(item) else WriteSounds.say("again") }
                        }
                    ) { label(item, solved && item == right) }
                }
            }
        }
    }
}

@Composable
fun WritePictureStep(book: WriteBook, letter: WriteLetter, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val context = LocalContext.current
    val items = remember { (listOf(letter.order) + letter.otherPictures).shuffled() }
    LaunchedEffect(Unit) { WriteSounds.say(letter.clip("which")) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val h = maxHeight.value
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            Row(Modifier.height((62 * k).dp), horizontalArrangement = Arrangement.spacedBy((10 * k).dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Which one looks like", style = writeBold(25 * k), maxLines = 1)
                WriteArabic(letter.letter, 46 * k, LessonTheme.primary)
                Text("?", style = writeBold(25 * k))
            }
            WriteSoundButton(letter.name.lowercase(), letter.letterClip)
            WriteChoices(items, letter.order, min(220 * k, (h - 215 * k) / 2), onDone, { WriteSounds.say(letter.letterClip) }) { order, solved ->
                val picture by animateFloatAsState(if (solved) WRITE_FADED else 1f, tween(350), label = "picture")
                WriteShape(book.letter(order), Modifier.fillMaxSize().padding(10.dp)) { picture }
            }
        }
    }
}

@Composable
fun WriteLetterStep(letter: WriteLetter, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val context = LocalContext.current
    val items = remember { (listOf(letter.letter) + letter.lookalikes.take(3)).shuffled() }
    var found by remember { mutableStateOf(false) }
    val picture by animateFloatAsState(if (found) WRITE_FADED else 1f, tween(350), label = "picture")
    LaunchedEffect(Unit) { WriteSounds.say("hiding") }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val h = maxHeight.value
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            val side = min(220f, h / k * 0.32f) * k
            WriteHeading("Which letter is hiding here?", size = 27f)
            WriteShape(letter, Modifier.size(side.dp).background(WriteTheme.paper, RoundedCornerShape(24.dp)).border(2.dp, WriteTheme.paperLine, RoundedCornerShape(24.dp)).padding((12 * k).dp)) { picture }
            WriteChoices(items, letter.letter, min(140 * k, (h - 135 * k - side) / 2), onDone, { found = true; WriteSounds.say(letter.letterClip) }) { glyph, _ -> WriteArabic(glyph, 60 * k, LessonTheme.ink) }
        }
    }
}
