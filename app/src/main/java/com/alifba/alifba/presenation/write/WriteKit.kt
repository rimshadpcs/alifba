package com.alifba.alifba.presenation.write

import android.content.Context
import android.media.AudioAttributes
import android.net.Uri
import android.media.SoundPool
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alifba.alifba.R
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import com.alifba.alifba.presenation.activities.journey.JourneyAudio
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/*
 * What the Write lesson's steps share: the Arabic and handwriting fonts, the sound button, the picture tile, the burst of
 * diamonds, and the small sounds. iOS: WriteKit.swift.
 */

object WriteTheme {
    val soft = Color(0xFF5B6078)
    val guide = Color(0xFFE9ECF5)
    val dash = Color(0xFFB9C3E3)
    val paper = Color(0xFFFFF8EC)
    val paperLine = Color(0xFFF0E2C4)
    val gold = Color(0xFFFFC93C)
    val amber = Color(0xFFD8930B)
    val arabic = FontFamily(Font(R.font.baloo_bhaijaan_bold, FontWeight.Bold))
    val hand = FontFamily(Font(R.font.patrick_hand, FontWeight.Normal))
    val black = Color(0xFF171923)
}

fun writeBold(size: Float, colour: Color = LessonTheme.ink) = TextStyle(fontFamily = LessonTheme.font, fontWeight = FontWeight.Bold, fontSize = size.sp, color = colour)

/** An Arabic letter or word. The size is in dp, so it never outgrows the shape it sits in. */
@Composable
fun WriteArabic(text: String, size: Float, colour: Color, modifier: Modifier = Modifier) {
    val fixed = with(androidx.compose.ui.platform.LocalDensity.current) { size.dp.toSp() }
    // Taller than its row may be: never cut off the dots above or below
    Text(text, modifier.wrapContentHeight(unbounded = true), style = TextStyle(fontFamily = WriteTheme.arabic, fontWeight = FontWeight.Bold, fontSize = fixed, color = colour, platformStyle = PlatformTextStyle(includeFontPadding = false)), maxLines = 1, softWrap = false)
}

/** A letter's own outline round (0, 0), at 100 a line, and how far its ink reaches from there */
private class WriteInk(val whole: Path, val letter: Path, val reach: Float) {
    companion object {
        private val known = mutableMapOf<String, WriteInk>()
        private var paint: android.graphics.Paint? = null
        fun of(context: Context, letter: String, mark: String) = known.getOrPut("$letter|$mark") {
            val pen = paint ?: android.graphics.Paint().apply { textSize = 100f; typeface = androidx.core.content.res.ResourcesCompat.getFont(context, com.alifba.alifba.R.font.baloo_bhaijaan_bold) }.also { paint = it }
            fun outline(text: String) = android.graphics.Path().also { pen.getTextPath(text, 0, text.length, 0f, 0f, it) }
            val whole = outline(letter + mark); val bare = if (mark.isEmpty()) android.graphics.Path(whole) else outline(letter)
            val box = android.graphics.RectF().also { whole.computeBounds(it, true) }
            for (p in listOf(whole, bare)) p.offset(-box.centerX(), -box.centerY())
            var reach = 1f; val at = FloatArray(2); val way = android.graphics.PathMeasure(whole, true)
            do { var d = 0f; while (d < way.length) { if (way.getPosTan(d, at, null)) reach = maxOf(reach, kotlin.math.hypot(at[0], at[1])); d += 3 } } while (way.nextContour())
            WriteInk(whole.asComposePath(), bare.asComposePath(), reach)
        }
    }
}

/**
 * A letter on a small round disc (the koi, the apples, the cars): its ink stands in the disc's middle, [size] big, or smaller if it would reach past [room] from there.
 * Text is placed by its line, so a letter with a low tail ran off the disc.
 */
@Composable
fun WriteDiscLetter(letter: String, mark: String, size: Float, room: Float, tint: Color, modifier: Modifier = Modifier) {
    val context = LocalContext.current; val ink = remember(letter, mark) { WriteInk.of(context, letter, mark) }
    Canvas(modifier.fillMaxSize()) {
        val k = minOf(size / 100, room / ink.reach) * density
        translate(this.size.width / 2, this.size.height / 2) {
            scale(k, k, Offset.Zero) { if (mark.isNotEmpty()) drawPath(ink.whole, tint); drawPath(ink.letter, LessonTheme.ink) }
        }
    }
}

/** The same with its letters in colours of their own */
@Composable
fun WriteArabic(text: androidx.compose.ui.text.AnnotatedString, size: Float, modifier: Modifier = Modifier, onLayout: (androidx.compose.ui.text.TextLayoutResult) -> Unit = {}) {
    val fixed = with(androidx.compose.ui.platform.LocalDensity.current) { size.dp.toSp() }
    Text(text, modifier.wrapContentHeight(unbounded = true), style = TextStyle(fontFamily = WriteTheme.arabic, fontWeight = FontWeight.Bold, fontSize = fixed, platformStyle = PlatformTextStyle(includeFontPadding = false)), maxLines = 1, softWrap = false, onTextLayout = onLayout)
}

@Composable
fun rememberCalm(): Boolean {
    val context = LocalContext.current
    return remember { Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
}

/**
 * Plays the lesson's spoken lines and the small sounds. A line is fetched from Storage the first time and kept on the device
 * (JourneyAudio); a line that isn't recorded yet is skipped.
 */
object WriteSounds {
    enum class Effect(val res: Int) { Pop(R.raw.journey_clip), Snap(R.raw.journey_clink), Done(R.raw.journey_twinkle), Miss(R.raw.journey_thud), Beep(R.raw.write_beep), Croak(R.raw.write_croak), Rain(R.raw.write_rain), Bell(R.raw.write_bell) }

    private var pool: SoundPool? = null
    private val ids = mutableMapOf<Effect, Int>()
    private var audio: JourneyAudio? = null
    private var clips: Set<String> = emptySet()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    fun load(context: Context, voice: WriteVoice?) {
        if (audio == null && voice != null) {
            clips = voice.clips.toSet()
            audio = JourneyAudio(context, scope, voice.path, voice.version) { path ->
                val bucket = FirebaseApp.getInstance().options.storageBucket ?: "alifba-app.appspot.com"
                "https://firebasestorage.googleapis.com/v0/b/$bucket/o/${Uri.encode(voice.path + path)}?alt=media"
            }
        }
        if (pool != null) return
        val p = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build()
        Effect.entries.forEach { ids[it] = p.load(context.applicationContext, it.res, 1) }
        pool = p
    }

    /** Wrong tries in the lesson that is open, by its page, for PostHog. Every page plays the miss sound for one. */
    val misses = mutableMapOf<String, Int>()
    /** The page the wrong tries are counted for */
    var page = ""

    /** [mistake]: false where the miss sound isn't about something the child got wrong */
    fun play(effect: Effect, mistake: Boolean = true) {
        if (effect == Effect.Miss && mistake) misses[page] = (misses[page] ?: 0) + 1
        if (SoundEffectManager.isSoundEnabled) ids[effect]?.let { pool?.play(it, 1f, 1f, 1, 0, 1f) }
    }

    fun has(clip: String) = clip in clips

    /** Says [lines] one after another, in place of whatever was being said. */
    fun say(vararg lines: String) {
        val known = lines.filter(::has)
        if (known.isNotEmpty()) audio?.play(known.map { "audio/$it.mp3" })
    }

    /** Says [first], then [then], and returns once [first] is over; false straight away if [first] isn't recorded. */
    suspend fun sayFirst(first: String, vararg then: String): Boolean {
        val player = audio ?: return false
        if (!has(first)) return false
        suspendCancellableCoroutine { done -> player.play((listOf(first) + then.filter(::has)).map { "audio/$it.mp3" }, 1) { if (done.isActive) done.resume(Unit) } }
        return true
    }

    /** Returns once everything being said is over. No longer than [most] ms, so a slow network never holds a child up. */
    suspend fun quiet(most: Long = 15_000) { withTimeoutOrNull(most) { while (audio?.isBusy == true) delay(100) } }

    /** Fetches a lesson's lines ahead, so the first one doesn't wait on the network */
    fun prefetch(letters: Collection<WriteLetter>, marks: Collection<WriteMark> = emptyList(), others: Collection<String> = emptyList()) {
        val mine = letters.map { it.clip("") } + marks.map { it.clip("") } + others
        audio?.prefetch(clips.filter { c -> mine.any { c.startsWith(it) } || !c.first().isDigit() }.map { "audio/$it.mp3" })
    }

    fun stop() { audio?.stop() }
}

/** A tap with no ripple */
@Composable
fun Modifier.writeTap(label: String? = null, enabled: Boolean = true, onClick: () -> Unit): Modifier =
    clickable(remember { MutableInteractionSource() }, null, enabled, label, onClick = onClick)

/** A white (or coloured) card with a line round it and a solid edge below */
fun Modifier.writeCard(shape: Shape, face: Color = Color.White, line: Color = LessonTheme.line, edge: Dp = 4.dp) =
    padding(bottom = edge)
        .drawBehind { translate(top = edge.toPx()) { drawOutline(shape.createOutline(size, layoutDirection, this@drawBehind), line) } }
        .background(face, shape).border(2.dp, line, shape)

/** Three small sideways swings each time [times] goes up, ending at rest */
@Composable
fun Modifier.writeWiggle(times: Int): Modifier {
    val t = remember { Animatable(0f) }
    LaunchedEffect(times) { if (times > 0) { t.snapTo(0f); t.animateTo(1f, tween(280, easing = LinearEasing)); t.snapTo(0f) } }
    return graphicsLayer { translationX = 7.dp.toPx() * sin(t.value * 3 * 2 * PI.toFloat()) }
}

/** The blue pill that says a letter or a word */
@Composable
fun WriteSoundButton(label: String, clip: String, modifier: Modifier = Modifier) {
    val k = LessonTheme.scale(); val context = LocalContext.current; val scope = rememberCoroutineScope()
    val pop = remember { Animatable(1f) }
    Row(
        modifier.padding(bottom = 4.dp).graphicsLayer { scaleX = pop.value; scaleY = pop.value }
            .drawBehind { translate(top = 4.dp.toPx()) { drawOutline(CircleShape.createOutline(size, layoutDirection, this@drawBehind), LessonTheme.primaryEdge) } }
            .background(LessonTheme.primary, CircleShape)
            .writeTap("Hear $label") {
                SoundEffectManager.tapHaptic()
                WriteSounds.say(clip)
                scope.launch { pop.snapTo(1.1f); pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 440f)) }
            }
            .height((46 * k).dp).padding(horizontal = (16 * k).dp),
        horizontalArrangement = Arrangement.spacedBy((8 * k).dp), verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, Modifier.size((24 * k).dp), tint = Color.White)
        Text(label, style = writeBold(19 * k, Color.White))
    }
}

/** A whole picture is 1, only the letter is 0. This is pale enough for the black letter to stand out, and still shows what it is. */
const val WRITE_FADED = 0.38f

/** The letter's picture (a boat for baa) with the letter itself in the same place: as the picture goes pale, the letter comes up in solid black */
@Composable
fun WriteShape(letter: WriteLetter, modifier: Modifier = Modifier, ink: Boolean = true, picture: () -> Float = { 1f }) {
    val context = LocalContext.current
    val id = remember(letter) { context.resources.getIdentifier("write_shape_%02d".format(java.util.Locale.ROOT, letter.order), "drawable", context.packageName) }
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val side = minOf(maxWidth, maxHeight)
        Image(painterResource(id), letter.shape, Modifier.size(side).graphicsLayer { alpha = picture().coerceIn(0f, 1f) })
        if (ink) WriteInk(letter, WriteTheme.black, Modifier.size(side).graphicsLayer { alpha = ((1 - picture()) / (1 - WRITE_FADED)).coerceIn(0f, 1f) }, most = side.value / letter.span)
    }
}

/** Green, gold and blue diamonds that fly out once and fade. [reach] in dp. */
@Composable
fun WriteBurst(modifier: Modifier = Modifier, reach: Float = 150f) {
    if (rememberCalm()) return
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(750, easing = LinearEasing)) }
    val colours = listOf(LessonTheme.correct, WriteTheme.gold, LessonTheme.primary)
    Canvas(modifier) {
        val v = t.value; if (v >= 1f) return@Canvas
        val out = 1 - (1 - v).pow(3)
        for (i in 0 until 12) {
            val a = i / 12f * 2 * PI.toFloat() + 0.2f; val far = reach.dp.toPx() * (if (i % 2 == 0) 1f else 0.74f) * (0.35f + 0.65f * out); val r = (if (i % 3 == 0) 11 else 6).dp.toPx()
            val c = center + Offset(cos(a), sin(a)) * far
            drawPath(Path().apply { moveTo(c.x, c.y - r); lineTo(c.x + r, c.y); lineTo(c.x, c.y + r); lineTo(c.x - r, c.y); close() }, colours[i % 3].copy(alpha = 1 - v))
        }
    }
}

/** A title over a line of help, the same in every step */
@Composable
fun WriteHeading(title: String, help: String? = null, size: Float = 30f) {
    val k = LessonTheme.scale()
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((6 * k).dp)) {
        Text(title, style = writeBold(size * k).copy(textAlign = TextAlign.Center))
        if (help != null) Text(help, style = writeBold(17 * k, WriteTheme.soft).copy(textAlign = TextAlign.Center))
    }
}
