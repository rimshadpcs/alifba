package com.alifba.alifba.presenation.activities.play

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.util.Log
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.imageLoader
import coil.request.ImageRequest
import coil.size.Scale
import com.alifba.alifba.presenation.activities.CloseButton
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.journey.journeyGold
import com.alifba.alifba.presenation.activities.journey.journeyScale
import com.alifba.alifba.presenation.activities.safari.CardTheme
import com.alifba.alifba.presenation.activities.safari.cardButtonInk
import com.alifba.alifba.presenation.activities.safari.safariGold
import com.alifba.alifba.presenation.activities.sky.drawSparkle
import com.alifba.alifba.ui_components.widgets.BadgeRays
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

// What the Play section's game engines share (the memory game, the match-lines game): the story player's look
// (docs/activities-style-guide.md, section 15, "Journeys and Play"), its text box, its end card, the finish celebration,
// picture preloading and a bundled-effects player. iOS: PlayKit.swift.

/** Layout numbers both games use, in dp (points on iOS) */
internal object PlayLayout {
    val SIDE = 16.dp
    val TOP = 8.dp
    val BOTTOM = 6.dp
    /** The top bar's height: the close button's */
    val BAR = 44.dp
    /** A round white top-bar button (sound toggle, lightbulb), the close button's size */
    val ROUND_BUTTON = 44.dp
    /** Room kept at the bottom for the dialog (two lines), whether it shows or not, so nothing ever goes under it */
    val DIALOG_RESERVED = 62.dp
    val DIALOG_MAX_WIDTH = 760.dp
    val DIALOG_CORNER = 20.dp
    const val DIALOG_TEXT = 16f
    /** The dialog's text shrinks to stay in two lines, down to this share of its size */
    const val DIALOG_MIN_TEXT = 0.7f
}

/** Timings both games use, in ms. The same on iOS. */
internal object PlayTiming {
    /** The sparkles and confetti at the finish */
    const val CELEBRATION_MS = 2600
    /** Longest wait for a game's pictures before it starts; the game then goes on and loads the rest as it shows them */
    const val PRELOAD_TIMEOUT_MS = 6000L
}

/** Words both games show. The same on iOS. */
internal object PlayCopy {
    const val UNAVAILABLE = "This game isn't ready yet."
    const val PLAY_AGAIN = "Play again"
    const val BACK = "Back"
}

/** The soft gold glow and ring round a found card */
internal val playGlow = Color(0xFFF2B84B)

/** The warm background fades from the story player's header colour to this, downwards */
private val playBackgroundLow = Color(0xFFFFF8E4)

/** The games' background: the story player's warm header colour, fading lighter downwards */
internal fun playBackground(theme: CardTheme) = Brush.verticalGradient(listOf(theme.header, playBackgroundLow))

/** Confetti colours at the finish */
private val confettiColours = listOf(Color(0xFFE8B33A), Color(0xFFF2B84B), Color(0xFFFFD86B), Color(0xFFF59E5B), Color(0xFF7FC8A9), Color(0xFF8DB7F0))

/**
 * Draws [content] bigger on a tablet by one factor, as the story player does (journeyScale): the layout sees a
 * phone-sized space and fills the tablet with it.
 */
@Composable
internal fun PlayScaled(content: @Composable () -> Unit) {
    val configuration = LocalConfiguration.current
    val scale = journeyScale(minOf(configuration.screenWidthDp, configuration.screenHeightDp).toFloat())
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density * scale, density.fontScale)) { content() }
}

/** Every game picture is decoded at this size (px, filling it), by the preload and by the screen alike */
private const val PLAY_IMAGE_PX = 512

/**
 * The one request for a game picture, used by the preload and by the screen, so they share a memory cache entry: a
 * fixed decode size, the URL as the cache key, and no crossfade (the app's image loader fades by default).
 */
internal fun playImageRequest(context: Context, url: String): ImageRequest = ImageRequest.Builder(context)
    .data(url)
    .size(PLAY_IMAGE_PX)
    .scale(Scale.FILL)
    .memoryCacheKey(url)
    .crossfade(false)
    .build()

/**
 * Fetches [urls] into the memory and disk caches, all at once, before a game starts. Gives up waiting after
 * [PlayTiming.PRELOAD_TIMEOUT_MS]: the screen then loads whatever is left as it shows it.
 */
internal suspend fun preloadImages(context: Context, urls: Collection<String>) {
    val loader = context.imageLoader
    withTimeoutOrNull(PlayTiming.PRELOAD_TIMEOUT_MS) {
        coroutineScope { urls.distinct().map { url -> async { loader.execute(playImageRequest(context, url)) } }.awaitAll() }
    }
}

/** Text that shrinks (never below [minSize]) until it fits its space in [maxLines] lines; the space never grows */
@Composable
internal fun PlayFitText(
    text: String, maxSize: TextUnit, minSize: TextUnit, maxLines: Int, color: Color, fontFamily: FontFamily?,
    modifier: Modifier = Modifier, textAlign: TextAlign? = null, fontWeight: FontWeight = FontWeight.Bold,
    style: TextStyle = TextStyle.Default
) {
    var size by remember(text, maxSize) { mutableStateOf(maxSize) }
    var ready by remember(text, maxSize) { mutableStateOf(false) }
    Text(
        text, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = size, lineHeight = size * 1.25f, color = color,
        maxLines = maxLines, softWrap = maxLines > 1, overflow = TextOverflow.Clip, textAlign = textAlign, style = style,
        onTextLayout = { r ->
            if (r.hasVisualOverflow && size.value > minSize.value) size = (size.value * 0.92f).coerceAtLeast(minSize.value).sp
            else ready = true
        },
        modifier = modifier.drawWithContent { if (ready) drawContent() }
    )
}

/**
 * The story player's text box: white with a 2-point ring in the gold ring colour, at most two lines (the text shrinks to
 * stay in two, to 70% at most). [onTap], when given, is what tapping it does (say its line again); otherwise nothing.
 * It grows up into place with each line (key it by the line).
 */
@Composable
internal fun PlayDialog(text: String, theme: CardTheme, alifbaFont: FontFamily, onTap: (() -> Unit)? = null) {
    val shown = remember { Animatable(0f) }
    LaunchedEffect(Unit) { shown.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 380f)) }
    val shape = RoundedCornerShape(PlayLayout.DIALOG_CORNER)
    Box(
        Modifier
            .graphicsLayer {
                val k = shown.value
                scaleX = 0.85f + 0.15f * k
                scaleY = 0.85f + 0.15f * k
                alpha = k.coerceIn(0f, 1f)
                transformOrigin = TransformOrigin(0.5f, 1f)
            }
            .widthIn(max = PlayLayout.DIALOG_MAX_WIDTH)
            .fillMaxWidth()
            .heightIn(max = PlayLayout.DIALOG_RESERVED)
            .shadow(6.dp, shape)
            .clip(shape)
            .background(Color.White)
            .border(2.dp, theme.ring, shape)
            .then(
                if (onTap != null) Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onTap)
                else Modifier
            )
            .padding(horizontal = 18.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        PlayFitText(
            text, PlayLayout.DIALOG_TEXT.sp, minSize = (PlayLayout.DIALOG_TEXT * PlayLayout.DIALOG_MIN_TEXT).sp, maxLines = 2,
            color = activityInk, fontFamily = alifbaFont
        )
    }
}

/** A round white top-bar button with an icon in the story player's ink: the memory game's sound toggle, the lightbulb */
@Composable
internal fun PlayRoundButton(icon: ImageVector, description: String, theme: CardTheme, onClick: () -> Unit, size: Dp = PlayLayout.ROUND_BUTTON, tint: Color = theme.ink) {
    Box(
        Modifier
            .size(size)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(size * 0.55f))
    }
}

/** Gold sparkles and confetti over the play area at the finish, for [PlayTiming.CELEBRATION_MS] */
@Composable
internal fun PlayCelebration(modifier: Modifier) {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(PlayTiming.CELEBRATION_MS, easing = LinearEasing)) }
    // Each piece: across, start height, fall speed, sway, spin, colour
    val pieces = remember {
        val rnd = Random(7)
        List(CONFETTI_PIECES) {
            floatArrayOf(rnd.nextFloat(), -0.1f - rnd.nextFloat() * 0.5f, 0.9f + rnd.nextFloat() * 0.7f, rnd.nextFloat() * 2f * PI.toFloat(), rnd.nextFloat() * 720f - 360f, rnd.nextInt(confettiColours.size).toFloat())
        }
    }
    val sparkles = remember {
        val rnd = Random(11)
        List(SPARKLES) { floatArrayOf(0.08f + rnd.nextFloat() * 0.84f, 0.08f + rnd.nextFloat() * 0.84f, rnd.nextFloat() * 0.6f) }
    }
    Canvas(modifier) {
        val k = t.value
        if (k >= 1f) return@Canvas
        val fade = if (k > 0.8f) (1f - k) / 0.2f else 1f
        val unit = size.minDimension
        pieces.forEach { p ->
            val y = (p[1] + k * p[2] * 1.3f) * size.height
            if (y < -unit * 0.05f || y > size.height * 1.05f) return@forEach
            val x = p[0] * size.width + sin(k * 6f + p[3]) * unit * 0.03f
            val w = unit * 0.022f
            rotate(p[4] * k, Offset(x, y)) {
                drawRoundRect(confettiColours[p[5].toInt()].copy(alpha = fade), Offset(x - w / 2, y - w * 0.35f), Size(w, w * 0.7f), CornerRadius(w * 0.15f))
            }
        }
        sparkles.forEach { s ->
            val local = ((k - s[2] * 0.5f) * 2.2f).coerceIn(0f, 1f)
            val a = sin(local * PI.toFloat()) * fade
            drawSparkle(Offset(s[0] * size.width, s[1] * size.height), unit * 0.05f * (0.4f + 0.6f * a), journeyGold, a)
        }
    }
}

private const val CONFETTI_PIECES = 48
private const val SPARKLES = 12

/**
 * The end card, in the story player's look: a gold star on a white tile popping out of the top-left with gold rays
 * turning behind it, the title on the coloured band with the dark X, the game's own [content], then "Play again"
 * (white, ringed) and the big gold "Back". It grows in from the middle and shrinks away. Silent.
 */
@Composable
internal fun PlayEndCard(
    theme: CardTheme, alifbaFont: FontFamily, title: String, onPlayAgain: () -> Unit, onClose: () -> Unit,
    /** What it gave the child's garden is shown beside the buttons, the first time it is finished */
    gameId: String? = null,
    content: @Composable ColumnScope.() -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val shown = remember { Animatable(0f) }
    val star = remember { Animatable(0f) }
    var leaving by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 380f)) }
    LaunchedEffect(Unit) { delay(220); star.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 260f)) }
    fun leave(then: () -> Unit) {
        if (leaving) return
        leaving = true
        scope.launch { shown.animateTo(0f, tween(200)); then() }
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(activityInk.copy(alpha = 0.6f * shown.value.coerceIn(0f, 1f)))
            // Swallows taps, so nothing underneath can be pressed
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 16.dp, end = 16.dp, top = 30.dp, bottom = 12.dp)
                .widthIn(max = 520.dp)
                .graphicsLayer {
                    val k = shown.value
                    scaleX = 0.35f + 0.65f * k
                    scaleY = 0.35f + 0.65f * k
                    alpha = k.coerceIn(0f, 1f)
                }
        ) {
            Column(Modifier.shadow(12.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).background(Color.White)) {
                // The title on the coloured band, and the X
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 62.dp).background(theme.header).padding(start = 116.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 21.sp, color = theme.ink, maxLines = 2, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(activityInk).clickable(onClickLabel = "Close") { leave(onClose) },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(20.dp)) }
                }
                Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    content()
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) { if (gameId != null) com.alifba.alifba.presenation.garden.GardenRewardRow("game:$gameId") }
                        Row(
                            Modifier.heightIn(min = 48.dp).clip(CircleShape).background(Color.White).border(2.dp, theme.ring, CircleShape)
                                .clickable { leave(onPlayAgain) }.padding(horizontal = 18.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = null, tint = theme.ink, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(PlayCopy.PLAY_AGAIN, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = theme.ink, maxLines = 1)
                        }
                        Spacer(Modifier.width(10.dp))
                        Row(
                            Modifier.heightIn(min = 48.dp).shadow(3.dp, CircleShape).clip(CircleShape).background(safariGold)
                                .clickable { leave(onClose) }.padding(horizontal = 26.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(PlayCopy.BACK, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = cardButtonInk, maxLines = 1)
                        }
                    }
                }
            }
            // The star on its tile, popping out of the top corner, a little tilted, with rays turning behind it
            Box(
                Modifier.offset(x = 12.dp, y = (-26).dp).rotate(-6f).size(96.dp).shadow(6.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp)).background(Color.White).border(3.dp, theme.ring, RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                BadgeRays(Modifier.fillMaxSize())
                Icon(
                    Icons.Rounded.Star, contentDescription = null, tint = journeyGold,
                    modifier = Modifier.size(62.dp).graphicsLayer {
                        val s = star.value
                        scaleX = 0.3f + 0.7f * s
                        scaleY = 0.3f + 0.7f * s
                        rotationZ = -20f * (1f - s)
                        alpha = s.coerceIn(0f, 1f)
                    }
                )
            }
        }
    }
}

/**
 * Plays a game's bundled sound effects (res/raw ids) from a SoundPool loaded when its screen opens; [release] it when
 * the screen closes. Separate from the voice's player, so an effect never stops the voice. Silent while [enabled] is
 * false or the app's sound is off (SoundEffectManager).
 */
internal class PlaySoundPool(context: Context, sounds: Collection<Int>) {
    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(MAX_STREAMS)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
    private val ids: Map<Int, Int> = sounds.distinct().associateWith { pool.load(context.applicationContext, it, 1) }

    var enabled: Boolean = true

    fun play(sound: Int) {
        if (!enabled || !SoundEffectManager.isSoundEnabled) return
        ids[sound]?.let { pool.play(it, VOLUME, VOLUME, 1, 0, 1f) }
    }

    fun release() = pool.release()

    private companion object {
        const val MAX_STREAMS = 4
        const val VOLUME = 0.8f
    }
}

/**
 * Keeps which games of a "finish it" kind (match-lines, order-timeline) have been finished:
 * users/{uid}/game_progress/{gameId} { completed: true, updatedAt } (set, merge) when signed in, written once at the
 * finish, and a copy on the device ([prefsName], by uid or "signed_out") for the hub card's tick offline and signed out.
 * Nothing else is saved. iOS: PlayCompletionStore.
 */
open class PlayCompletionStore(context: Context, prefsName: String) {
    private val prefs = context.applicationContext.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
    private val uid: String? get() = FirebaseAuth.getInstance().currentUser?.uid
    private fun key(id: String) = "${uid ?: "signed_out"}/$id"
    private fun doc(user: String, id: String) = FirebaseFirestore.getInstance().document("users/$user/game_progress/$id")

    /** Finished, by the device's copy */
    fun localCompleted(id: String): Boolean = prefs.getBoolean(key(id), false)

    /** Which of [ids] are finished: the device's copy, or Firestore's when signed in */
    suspend fun completed(ids: Collection<String>): Set<String> = coroutineScope {
        val user = uid
        ids.distinct().map { id ->
            async {
                var done = localCompleted(id)
                if (!done && user != null) {
                    try {
                        done = doc(user, id).get().await().getBoolean("completed") == true
                        if (done) prefs.edit().putBoolean(key(id), true).apply()
                    } catch (e: Exception) {
                        Log.w(STORE_TAG, "Couldn't read the progress of $id", e)
                    }
                }
                id.takeIf { done }
            }
        }.awaitAll().filterNotNull().toSet()
    }

    /** The game is finished: the device's copy straight away, then Firestore (set, merge) when signed in */
    fun recordCompleted(id: String, title: String) {
        prefs.edit().putBoolean(key(id), true).apply()
        com.alifba.alifba.presenation.garden.MyGardenKeeper.finished("game:$id", title)
        val user = uid ?: return
        saveScope.launch {
            try {
                doc(user, id).set(mapOf("completed" to true, "updatedAt" to FieldValue.serverTimestamp()), SetOptions.merge()).await()
            } catch (e: Exception) {
                Log.w(STORE_TAG, "Couldn't save the progress of $id", e)
            }
        }
    }

    private companion object {
        const val STORE_TAG = "PlayProgress"
        val saveScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    }
}

/** Fisher–Yates, written out, on the system's random generator: from the end, swap each place with one at or before it */
internal fun <T> playShuffle(items: List<T>, random: Random = Random.Default): List<T> {
    val list = items.toMutableList()
    for (i in list.lastIndex downTo 1) {
        val j = random.nextInt(i + 1)
        val t = list[i]
        list[i] = list[j]
        list[j] = t
    }
    return list
}

/**
 * The top bar of a game played in rounds: a small "Round n / N" pill ([round]) centred, the lightbulb ([onHint]) left
 * of the close button, the close button top-right. No back button, no title.
 */
@Composable
internal fun PlayRoundsTopBar(round: String?, theme: CardTheme, alifbaFont: FontFamily, hintLabel: String, onHint: (() -> Unit)?, onClose: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(start = PlayLayout.SIDE, end = PlayLayout.SIDE, top = PlayLayout.TOP).height(PlayLayout.BAR)) {
        if (round != null) {
            Text(
                round, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = theme.ink, maxLines = 1,
                modifier = Modifier
                    .align(Alignment.Center)
                    .shadow(2.dp, CircleShape)
                    .background(Color.White, CircleShape)
                    .border(2.dp, theme.ring, CircleShape)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
        Row(Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically) {
            if (onHint != null) {
                PlayRoundButton(Icons.Rounded.Lightbulb, hintLabel, theme, onHint, tint = playBulb)
                Spacer(Modifier.width(10.dp))
            }
            CloseButton(isTablet = false, onClose = onClose)
        }
    }
}

/** The lightbulb's yellow */
internal val playBulb = Color(0xFFFFC107)

/** The soft gold glow round a found or placed card, drawn outside its edge (in drawBehind), at [strength] 0 to 1 */
internal fun DrawScope.drawPlayGlow(corner: Dp, strength: Float) {
    if (strength <= 0f) return
    val r = corner.toPx()
    for ((spread, alpha) in listOf(7.dp to 0.18f, 4.dp to 0.32f)) {
        val e = spread.toPx()
        drawRoundRect(playGlow.copy(alpha = alpha * strength), Offset(-e, -e), Size(size.width + e * 2, size.height + e * 2), CornerRadius(r + e))
    }
}
