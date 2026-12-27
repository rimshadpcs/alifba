package com.alifba.alifba.presenation.activities.safari

import com.alifba.alifba.presenation.activities.ScenePictures
import com.alifba.alifba.presenation.activities.ScenePicture
import com.alifba.alifba.presenation.activities.PictureVersions
import com.alifba.alifba.presenation.garden.FOR_GARDEN
import com.alifba.alifba.presenation.garden.GardenThingPicture
import com.alifba.alifba.presenation.garden.MyGardenKeeper
import com.alifba.alifba.presenation.garden.MyGardenNews
import com.alifba.alifba.ui_components.widgets.BadgeRays
import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alifba.alifba.R
import com.alifba.alifba.presenation.activities.CloseButton
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.journey.JourneyAchievements
import com.alifba.alifba.presenation.activities.journey.JourneyAudio
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.alifba.alifba.presenation.activities.journey.drawNamedSprite
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Pets

private const val TAG = "Safari"
internal val safariGold = Color(0xFFE8B33A)
internal val safariGreen = Color(0xFF3FA45B)
internal val safariBlue = Color(0xFF4A7FE0)
internal val safariSubtle = Color(0xFF6B7385)

/** The words on the safari's own buttons and chips. The same on iOS. */
internal object SafariCopy {
    const val ALBUM = "My album"
    const val CLOSE = "Close"
    const val LISTEN = "Listen"
    const val NAMED = "A whole surah is named after me!"
    const val UNAVAILABLE = "This isn't ready yet."
    const val TAP = "Tap to continue"
    const val WELL_DONE = "Well done!"
    const val GREAT = "Yay!"
    const val ADD = "Add to album"
    const val RESTART_TITLE = "Start again?"
    const val RESTART_BODY = "All the animals will hide again. Your badges are safe."
    const val RESTART = "Start again"
    const val KEEP = "Keep playing"
    const val BACK = "Back"
    fun found(n: Int, of: Int) = "$n / $of found"
    fun surah(name: String, ref: String) = "Surah $name · $ref"
}

/** Sizes, as shares of the screen's height: an animal, the thing it hides behind, and how far it peeks out */
private const val ANIMAL = 0.2f
private const val COVER = 0.28f
private const val PEEK = 0.42f
/** How long a newly found animal's sticker takes to fly into the album */
private const val FLY_TO_ALBUM_MS = 850
/** How long an action plays in the scene before its text shows */
private const val ACTION_MS = 2200
/** How long after an animal is found its card opens */
private const val CARD_AFTER_MS = 650L
/** The nature sound's volume, and how low it dips while a story or the intro is being told */
/** How far the back button sits from the screen's left edge */
internal val BACK_EDGE = 12.dp
private const val AMBIENCE = 0.45f
private const val AMBIENCE_UNDER_VOICE = 0.12f

/** Each habitat's stand-in colours until its scene is in Storage: sky, far ground, near ground. Unknown habitats are green. */
private fun habitatColours(id: String): Triple<Color, Color, Color> = when (id) {
    "desert" -> Triple(Color(0xFFFBE3C4), Color(0xFFEAC98F), Color(0xFFF2D9A6))
    "farm" -> Triple(Color(0xFFD6ECF8), Color(0xFF9CCB7E), Color(0xFFB5D889))
    "garden" -> Triple(Color(0xFFDFF1F9), Color(0xFF86C46A), Color(0xFFA8D88A))
    "sky" -> Triple(Color(0xFFBFE0F5), Color(0xFFD6ECF8), Color(0xFFA9D4A0))
    "hills" -> Triple(Color(0xFFD9DEEA), Color(0xFF9AA3AE), Color(0xFFBFC9B0))
    else -> Triple(Color(0xFFD6ECF8), Color(0xFF9CCB7E), Color(0xFFA8D88A))
}

internal fun storageFileUrl(path: String): String {
    val bucket = runCatching { FirebaseApp.getInstance().options.storageBucket }.getOrNull() ?: "alifba-app.appspot.com"
    return "https://firebasestorage.googleapis.com/v0/b/$bucket/o/${Uri.encode(path)}?alt=media${PictureVersions.suffix(path)}"
}

/**
 * Keeps what the child has found: on this device straight away, and in
 * users/{uid}/activity_progress/{safariId} (found, badges, updatedAt) when they are signed in.
 */
class SafariStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("safari_progress", Context.MODE_PRIVATE)
    private val firestore = FirebaseFirestore.getInstance()
    private val uid: String? get() = FirebaseAuth.getInstance().currentUser?.uid
    private fun key(id: String, what: String) = "${uid ?: "signed_out"}/$id/$what"

    suspend fun load(id: String): SafariProgress {
        val local = SafariProgress(
            found = prefs.getStringSet(key(id, "found"), emptySet()).orEmpty(),
            badges = prefs.getStringSet(key(id, "badges"), emptySet()).orEmpty(),
            introSeen = prefs.getBoolean(key(id, "intro"), false)
        )
        val user = uid ?: return local
        return try {
            val doc = firestore.document("users/$user/activity_progress/$id").get().await()
            val found = (doc.get("found") as? List<*>).orEmpty().filterIsInstance<String>()
            val badges = (doc.get("badges") as? List<*>).orEmpty().filterIsInstance<String>()
            local.copy(found = local.found + found, badges = local.badges + badges, introSeen = local.introSeen || found.isNotEmpty())
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't read the progress of $id", e)
            local
        }
    }

    fun introSeen(id: String) = prefs.edit().putBoolean(key(id, "intro"), true).apply()

    suspend fun save(id: String, progress: SafariProgress) {
        prefs.edit().putStringSet(key(id, "found"), progress.found).putStringSet(key(id, "badges"), progress.badges).apply()
        val user = uid ?: return
        try {
            firestore.document("users/$user/activity_progress/$id")
                .set(mapOf("found" to progress.found.sorted(), "badges" to progress.badges.sorted(), "updatedAt" to FieldValue.serverTimestamp())).await()
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't save the progress of $id", e)
        }
    }
}

/** The card that is open: whose it is, whether the animal has only just been found, and whether its action has played. */
private data class OpenCard(val animalId: String, val fresh: Boolean, val actionDone: Boolean = false)

/**
 * A safari: the habitats as one panorama that scrolls sideways, with animals hidden in it. A top
 * bar of habitat chips, the count of animals found and the close button stays put; so do the
 * mascot and the album button at the bottom. Tapping a hidden animal brings it out and opens its
 * card; the album shows every sticker; finishing a habitat, and the whole safari, gives a badge.
 */
@Composable
fun SafariScreen(activityId: String, alifbaFont: FontFamily, isTablet: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { SafariStore(context) }
    var safari by remember(activityId) { mutableStateOf<Safari?>(null) }
    var failed by remember(activityId) { mutableStateOf(false) }
    var progress by remember(activityId) { mutableStateOf(SafariProgress()) }
    /** The intro line showing, or -1 for none */
    var introAt by remember(activityId) { mutableIntStateOf(-1) }
    var card by remember { mutableStateOf<OpenCard?>(null) }
    var album by remember { mutableStateOf(false) }
    /** The animal whose action is playing in the scene, and how far through it is */
    var acting by remember { mutableStateOf<String?>(null) }
    val act = remember { Animatable(0f) }
    /** Badges waiting to be celebrated, first one showing */
    var celebrate by remember { mutableStateOf(listOf<String>()) }
    var lastTouch by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var hintId by remember { mutableStateOf<String?>(null) }
    var askRestart by remember { mutableStateOf(false) }
    /** A newly found animal's sticker on its way from the card to the album, how far it has flown, and the album button's bounce when it lands */
    var flying by remember { mutableStateOf<SafariAnimal?>(null) }
    val flight = remember { Animatable(0f) }
    val albumPop = remember { Animatable(1f) }
    /** Goes up each time the child starts again, which scrolls the panorama back to its start */
    var restartTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(activityId) {
        JourneySounds.load(context)
        val loaded = try {
            FirebaseFirestore.getInstance().collection("activities").document(activityId).get().await().data?.let { Safari.fromFirestore(activityId, it) }
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't load activities/$activityId", e)
            null
        }
        if (loaded == null) { failed = true; return@LaunchedEffect }
        // Its pictures first, behind the spinner, so the place comes up whole
        val scenes = loaded.habitats.map { storageFileUrl(loaded.storagePath + it.scene) }
        ScenePictures.ready(context, scenes.take(2), onDevice = scenes)
        progress = store.load(activityId)
        safari = loaded
        // The zoo always opens with its spoken intro; a tap moves it on
        if (loaded.introLines.isNotEmpty()) introAt = 0
    }

    // The nature sound: water and birds, looping quietly while the zoo is open. It pauses while the
    // app is in the background and dips while a story or the intro is told.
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
        onDispose {
            lifecycle.removeObserver(watcher)
            ambience?.release()
        }
    }
    LaunchedEffect(card, introAt) {
        val v = if (card != null || introAt >= 0) AMBIENCE_UNDER_VOICE else AMBIENCE
        runCatching { ambience?.setVolume(v, v) }
    }

    val audio = remember(safari) {
        safari?.let { s -> JourneyAudio(context, scope, s.storagePath, s.version) { storageFileUrl(s.storagePath + it) } }
    }
    DisposableEffect(audio) { onDispose { audio?.stop() } }
    fun say(path: String) { if (path.isNotEmpty()) audio?.play(path) else audio?.stop() }

    // Each intro line is spoken as it shows
    LaunchedEffect(introAt, safari) {
        val s = safari ?: return@LaunchedEffect
        if (introAt >= 0) say(s.introAudio.getOrElse(introAt) { "" })
    }

    BackHandler {
        when {
            askRestart -> askRestart = false
            celebrate.isNotEmpty() -> celebrate = celebrate.drop(1)
            card != null -> { card = null; audio?.stop() }
            album -> album = false
            else -> onClose()
        }
    }

    /** An animal has been found: it is kept and its card opens. Its badge waits until the child is done with it. */
    fun find(s: Safari, animal: SafariAnimal) {
        if (animal.id in progress.found) return
        progress = progress.copy(found = progress.found + animal.id)
        JourneySounds.play(JourneyEffect.Twinkle)
        val saved = progress
        scope.launch { store.save(s.id, saved) }
        scope.launch {
            delay(CARD_AFTER_MS)
            card = OpenCard(animal.id, fresh = true)
            say(animal.storyAudio)
        }
    }

    /**
     * Gives the badges the found animals have earned and not had yet. Called once the child is done with an animal
     * (its card closed and its sticker in the album), so a badge never interrupts the card or its action.
     */
    fun grantBadges(s: Safari) {
        val earned = s.badgesFor(progress.found).filter { it !in progress.badges }
        if (earned.isEmpty()) return
        progress = progress.copy(badges = progress.badges + earned)
        val saved = progress
        scope.launch { store.save(s.id, saved) }
        celebrate = celebrate + com.alifba.alifba.presenation.garden.MyGardenNews.toShow(earned, progress.badges)
        scope.launch { (context.applicationContext as? Application)?.let { JourneyAchievements(it).award(earned, s.title) } }
    }

    // Where the child last touched: a card grows out of what was tapped
    var lastPointer by remember { mutableStateOf<Offset?>(null) }
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFD6ECF8)).pointerInput(Unit) { trackTouches { lastPointer = it } }) {
        val s = safari
        if (s == null) {
            if (failed) Text(SafariCopy.UNAVAILABLE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = activityInk, modifier = Modifier.align(Alignment.Center))
            else CircularProgressIndicator(color = activityInk, modifier = Modifier.align(Alignment.Center))
            CloseButton(isTablet = isTablet, onClose = onClose, modifier = Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp))
            return@Box
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val density = LocalDensity.current
            // Each habitat is a 16:9 scene as tall as the screen, and never narrower than most of the screen
            val screenHeight = maxHeight
            val habitatWidth = maxOf(screenHeight * 16f / 9f, maxWidth * 0.9f)
            val habitatPx = with(density) { habitatWidth.toPx() }
            val screenPx = with(density) { maxWidth.toPx() }
            val scroll = rememberScrollState()
            LaunchedEffect(restartTick) { if (restartTick > 0) scroll.animateScrollTo(0, tween(700, easing = FastOutSlowInEasing)) }
            val current = (((scroll.value + screenPx / 2f) / habitatPx).toInt()).coerceIn(0, s.habitats.size - 1)
            val bob by rememberInfiniteTransition(label = "safariIdle").animateFloat(
                initialValue = 0f, targetValue = (2 * PI).toFloat(),
                animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "safariBob"
            )

            // With no tap for a while, the nearest hidden animal on screen asks to be found
            LaunchedEffect(s.id) {
                while (true) {
                    delay(1000)
                    val quiet = System.currentTimeMillis() - lastTouch >= s.hintAfterSeconds * 1000L
                    hintId = if (!quiet || card != null || album || introAt >= 0 || celebrate.isNotEmpty()) null else {
                        val centre = scroll.value + screenPx / 2f
                        s.animals.filter { it.id !in progress.found }.map { a ->
                            a to (s.habitats.indexOfFirst { it.id == a.habitat } + a.x) * habitatPx
                        }.filter { it.second in scroll.value.toFloat()..(scroll.value + screenPx) }.minByOrNull { abs(it.second - centre) }?.first?.id
                    }
                }
            }

            // The panorama
            Row(
                modifier = Modifier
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
                    .horizontalScroll(scroll)
            ) {
                s.habitats.forEachIndexed { i, habitat ->
                    Box(modifier = Modifier.width(habitatWidth).height(screenHeight)) {
                        HabitatBackdrop(habitat.id, s.habitats.getOrNull(i + 1)?.id)
                        ScenePicture(storageFileUrl(s.storagePath + habitat.scene), ContentScale.FillBounds, Modifier.fillMaxSize().clipToBounds())
                        s.animalsIn(habitat.id).forEach { animal ->
                            SafariAnimalView(
                                animal = animal,
                                found = animal.id in progress.found,
                                hinting = hintId == animal.id,
                                acting = if (acting == animal.id) act.value else -1f,
                                bob = bob,
                                at = Offset(with(density) { (habitatWidth * animal.x).toPx() }, with(density) { (screenHeight * animal.y).toPx() }),
                                unit = screenHeight,
                                onTap = {
                                    if (introAt >= 0 || acting != null) return@SafariAnimalView
                                    if (animal.id in progress.found) {
                                        card = OpenCard(animal.id, fresh = false)
                                        say(animal.storyAudio)
                                    } else find(s, animal)
                                }
                            )
                        }
                    }
                }
            }

            // Top bar: back, habitats, the count, start again, close
            // Back sits at the screen's very left, in the corner the safe area leaves empty, so the chips get the room
            val leftInset = with(LocalDensity.current) { WindowInsets.safeDrawing.getLeft(this, androidx.compose.ui.unit.LayoutDirection.Ltr).toDp() }
            val backSize = if (isTablet) 56.dp else 44.dp
            val barStart = maxOf(leftInset + 8.dp, BACK_EDGE + backSize + 8.dp)
            Box(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)).padding(start = BACK_EDGE, top = 10.dp)) {
                    // Back, as in the journeys: during the intro, the line before; otherwise out of the zoo
                    Box(
                        modifier = Modifier
                            .size(if (isTablet) 56.dp else 44.dp)
                            .shadow(4.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable(onClickLabel = SafariCopy.BACK) {
                                JourneySounds.play(JourneyEffect.Click)
                                if (introAt > 0) introAt -= 1 else {
                                    audio?.stop()
                                    onClose()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = SafariCopy.BACK, tint = activityInk, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp))
                    }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.End)).padding(start = barStart, end = 16.dp, top = 10.dp, bottom = 10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState())) {
                    s.habitats.forEachIndexed { i, habitat ->
                        val on = i == current
                        Text(
                            habitat.title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1,
                            color = if (on) Color.White else activityInk,
                            modifier = Modifier
                                .shadow(if (on) 3.dp else 1.dp, CircleShape)
                                .clip(CircleShape)
                                .background(if (on) safariBlue else Color.White)
                                .clickable {
                                    JourneySounds.play(JourneyEffect.Click)
                                    scope.launch { scroll.animateScrollTo((i * habitatPx - (screenPx - habitatPx) / 2f).toInt().coerceIn(0, scroll.maxValue), tween(700, easing = FastOutSlowInEasing)) }
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    SafariCopy.found(progress.found.count { id -> s.animals.any { it.id == id } }, s.animals.size),
                    fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White, maxLines = 1,
                    modifier = Modifier.shadow(3.dp, CircleShape).background(safariGold, CircleShape).padding(horizontal = 14.dp, vertical = 7.dp)
                )
                Spacer(Modifier.width(8.dp))
                // Start again: every animal hides once more
                Box(
                    modifier = Modifier
                        .size(if (isTablet) 56.dp else 44.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(onClickLabel = SafariCopy.RESTART) {
                            JourneySounds.play(JourneyEffect.Click)
                            askRestart = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = SafariCopy.RESTART, tint = activityInk, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp))
                }
                Spacer(Modifier.width(8.dp))
                CloseButton(isTablet = isTablet, onClose = onClose)
            }

            // Bottom: the intro while it is being said, and the album
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                if (introAt >= 0) {
                    Column(
                        modifier = Modifier
                            .padding(bottom = 4.dp)
                            .weight(1f, fill = false)
                            .widthIn(max = 520.dp)
                            .shadow(6.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White)
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                                if (introAt + 1 < s.introLines.size) introAt += 1 else {
                                    introAt = -1
                                    audio?.stop()
                                    store.introSeen(s.id)
                                    lastTouch = System.currentTimeMillis()
                                }
                            }
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text(s.introLines.getOrElse(introAt) { "" }, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 20.sp, color = activityInk)
                        Text(SafariCopy.TAP, fontFamily = alifbaFont, fontSize = 13.sp, color = safariSubtle, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(
                    SafariCopy.ALBUM, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White, maxLines = 1,
                    modifier = Modifier
                        .scale(albumPop.value)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(safariBlue)
                        .clickable {
                            JourneySounds.play(JourneyEffect.Click)
                            album = true
                        }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }
        }

        if (album) AlbumBookView(s.albumBook(progress.found), alifbaFont, isTablet, onOpen = { id ->
            album = false
            card = OpenCard(id, fresh = false)
            say(s.animals.firstOrNull { it.id == id }?.storyAudio.orEmpty())
        }, onClose = { album = false })

        val open = card
        val animal = open?.let { c -> s.animals.firstOrNull { it.id == c.animalId } }
        if (open != null && animal != null && acting == null) {
            SafariCard(
                animal = animal, card = open, alifbaFont = alifbaFont, from = lastPointer,
                progress = { audio?.progress() }, play = { clips -> if (clips.isEmpty()) audio?.stop() else audio?.play(clips) },
                onAction = {
                    // The card steps aside while the action plays in the scene, then comes back with its text
                    audio?.stop()
                    acting = animal.id
                    scope.launch {
                        act.snapTo(0f)
                        JourneySounds.play(JourneyEffect.Twinkle)
                        act.animateTo(1f, tween(ACTION_MS, easing = LinearEasing))
                        acting = null
                        card = open.copy(actionDone = true)
                        say(animal.action?.audio.orEmpty())
                    }
                },
                onClose = {
                    card = null
                    audio?.stop()
                    // A newly found animal's sticker flies from the card into the album, which bounces as it lands
                    if (open.fresh) {
                        flying = animal
                        scope.launch {
                            flight.snapTo(0f)
                            flight.animateTo(1f, tween(FLY_TO_ALBUM_MS, easing = FastOutSlowInEasing))
                            flying = null
                            JourneySounds.play(JourneyEffect.Twinkle)
                            albumPop.animateTo(1.25f, tween(130))
                            albumPop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
                            // Now the animal is done with: any badge it completed
                            grantBadges(s)
                        }
                    } else grantBadges(s)
                }
            )
        }

        if (askRestart) SafariConfirm(alifbaFont, onKeep = { askRestart = false }, icon = Icons.Rounded.Pets, theme = CardTheme.ZOO) {
            // Every animal hides again; the badges stay
            askRestart = false
            card = null
            album = false
            audio?.stop()
            progress = progress.copy(found = emptySet())
            val saved = progress
            scope.launch { store.save(s.id, saved) }
            restartTick += 1
            lastTouch = System.currentTimeMillis()
            // Starting again starts with the intro, as the first time did
            if (s.introLines.isNotEmpty()) introAt = 0
        }

        flying?.let { animal ->
            BoxWithConstraints(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                val t = flight.value
                // From the middle of the screen, where the card was, in an arc down to the album button
                val size = 120.dp + (44.dp - 120.dp) * t
                val fromX = maxWidth / 2 - 60.dp
                val fromY = maxHeight / 2 - 60.dp
                val toX = maxWidth - 16.dp - 80.dp
                val toY = maxHeight - 10.dp - 44.dp
                ZooSticker(
                    animal,
                    Modifier
                        .offset(x = fromX + (toX - fromX) * t, y = fromY + (toY - fromY) * t - 90.dp * sin(t * PI.toFloat()))
                        .size(size)
                        .rotate(18f * t)
                )
            }
        }

        celebrate.firstOrNull()?.let { badgeId ->
            SafariBadge(badgeId, s.badgeLabel(badgeId), alifbaFont, progress.badges - celebrate.drop(1).toSet()) { celebrate = celebrate.drop(1) }
        }
    }
}

/** A habitat's stand-in scene: its sky, a far rise and the near ground, fading into the [next] habitat's colours at its right edge. */
@Composable
internal fun HabitatBackdrop(id: String, next: String?) {
    val (sky, far, near) = habitatColours(id)
    val (nextSky, nextFar, nextNear) = habitatColours(next ?: id)
    // Kept inside its own habitat: a rise that ran past the edge would paint over the habitat next to it
    Canvas(modifier = Modifier.fillMaxSize().clipToBounds()) {
        fun across(a: Color, b: Color) = Brush.horizontalGradient(0f to a, 0.86f to a, 1f to b)
        drawRect(across(sky, nextSky))
        val horizon = size.height * 0.5f
        // Far rises along the horizon
        listOf(0.12f to 0.3f, 0.42f to 0.22f, 0.7f to 0.34f, 0.94f to 0.24f).forEach { (cx, w) ->
            drawOval(across(far, nextFar), Offset(size.width * (cx - w / 2f), horizon - size.height * 0.12f), Size(size.width * w, size.height * 0.3f))
        }
        drawRect(across(near, nextNear), Offset(0f, horizon), Size(size.width, size.height - horizon))
        drawOval(across(far, nextFar).let { Brush.horizontalGradient(0f to far.copy(alpha = 0.45f), 1f to nextFar.copy(alpha = 0.45f)) }, Offset(size.width * 0.1f, size.height * 0.72f), Size(size.width * 0.5f, size.height * 0.16f))
        drawOval(Brush.horizontalGradient(0f to far.copy(alpha = 0.45f), 1f to nextFar.copy(alpha = 0.45f)), Offset(size.width * 0.56f, size.height * 0.84f), Size(size.width * 0.46f, size.height * 0.16f))
    }
}

/**
 * One animal in the scene, centred on [at]. Hidden, it peeks out from behind its cover with a
 * sparkle, brighter and wiggling when [hinting]. Found, the cover has moved aside and the animal
 * stands in the open, bobbing gently. [acting] from 0 to 1 plays its action; below 0 is none.
 */
@Composable
private fun SafariAnimalView(animal: SafariAnimal, found: Boolean, hinting: Boolean, acting: Float, bob: Float, at: Offset, unit: Dp, onTap: () -> Unit) {
    val density = LocalDensity.current
    val size = unit * ANIMAL
    val cover = unit * COVER
    val out by animateFloatAsState(if (found) 1f else 0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow), label = "safariOut")
    val x = with(density) { at.x.toDp() }
    val y = with(density) { at.y.toDp() }
    val wiggle = if (hinting) sin(bob * 6f) * 7f else 0f
    val phase = bob + animal.x * 9f
    val a = acting.coerceIn(0f, 1f)
    val busy = acting >= 0f

    Box(
        modifier = Modifier
            .offset(x = x - cover / 2, y = y - cover / 2)
            .size(cover)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClickLabel = animal.nameEn, onClick = onTap),
        contentAlignment = Alignment.Center
    ) {
        // What the action needs in the scene, behind the animal
        if (busy) when (animal.action?.type) {
            "water" -> ZooArt("zoo_trough", Modifier.offset(x = size * 0.62f, y = size * 0.34f).size(size * 0.6f).alpha((a * 4f).coerceAtMost(1f)))
            "march" -> {
                ZooArt("zoo_nest", Modifier.offset(x = size * 1.3f, y = size * 0.1f).size(size * 0.7f))
                repeat(4) { k ->
                    val t = (a * 1.6f - k * 0.18f).coerceIn(0f, 1f)
                    if (t > 0f && t < 1f) ZooArt("zoo_ant", Modifier.offset(x = size * (0.2f + 1.1f * t), y = size * (0.3f - 0.06f * sin(t * 20f))).size(size * 0.3f))
                }
            }
            "web" -> Canvas(Modifier.size(cover * 1.2f)) {
                val centre = Offset(this.size.width / 2f, this.size.height * 0.36f)
                val reach = this.size.minDimension * 0.46f * a
                val thread = Color.White.copy(alpha = 0.9f)
                repeat(8) { k ->
                    val angle = k * PI.toFloat() / 4f
                    drawLine(thread, centre, centre + Offset(cos(angle) * reach, sin(angle) * reach), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                }
                listOf(0.35f, 0.65f, 0.95f).forEach { ring ->
                    repeat(8) { k ->
                        val a0 = k * PI.toFloat() / 4f
                        val a1 = (k + 1) * PI.toFloat() / 4f
                        drawLine(thread, centre + Offset(cos(a0), sin(a0)) * (reach * ring), centre + Offset(cos(a1), sin(a1)) * (reach * ring), strokeWidth = 1.5.dp.toPx())
                    }
                }
            }
            "dig" -> Canvas(Modifier.offset(x = size * 0.45f, y = size * 0.42f).size(size * 0.5f)) {
                repeat(5) { k ->
                    val t = ((a * 3f + k * 0.2f) % 1f)
                    drawCircle(Color(0xFF8F5F36), 3.dp.toPx(), Offset(this.size.width * (0.2f + 0.15f * k), this.size.height * (0.8f - t * 0.6f)), alpha = 1f - t)
                }
                drawOval(Color(0xFF6E4526), Offset(this.size.width * 0.1f, this.size.height * 0.78f), Size(this.size.width * 0.8f, this.size.height * 0.2f * a))
            }
        }

        // The animal: peeking from behind its cover, then out in the open
        val tilt = when (animal.action?.type) {
            "water" -> if (busy) 14f * sin(a * PI.toFloat()) else 0f
            "dig" -> if (busy) 18f * abs(sin(a * PI.toFloat() * 4f)) else 0f
            else -> 0f
        }
        val away = if (busy && animal.action?.type == "fly") sin(a * PI.toFloat()) else 0f
        ZooArt(
            animal.sprite,
            Modifier
                .offset(x = size * 2.6f * away, y = size * (PEEK * (1f - out) * -1f + (if (found) sin(phase) * 0.025f else 0f) - 1.1f * away))
                .size(size)
                .scale(0.8f + 0.2f * out)
                .rotate(wiggle + tilt)
        )
        if (busy && animal.action?.type == "fly") {
            ZooArt("zoo_letter", Modifier.offset(x = size * (2.6f * away + 0.3f), y = size * (0.35f - 1.1f * away)).size(size * 0.34f))
        }

        // The cover, which moves aside and fades when the animal is found
        if (out < 0.999f) ZooArt(animal.cover, Modifier
                .offset(x = cover * 0.75f * out)
                .size(cover)
                .alpha(1f - out)
                .rotate(wiggle * 0.4f))

        // A sparkle over a hidden animal: gentle, or brighter and bigger for a hint
        if (!found) {
            val glow = 0.5f + 0.5f * sin(phase * 2f)
            Canvas(Modifier.offset(x = cover * 0.24f, y = -cover * 0.34f).size(cover * (if (hinting) 0.3f else 0.18f)).alpha(if (hinting) 0.7f + 0.3f * glow else 0.35f + 0.45f * glow).rotate(bob * 20f)) {
                drawNamedSprite("star", Rect(Offset.Zero, this.size))
            }
        }
    }
}

/**
 * An animal's picture. The picture shipped with the app is used when there is one; otherwise the
 * stand-in drawn in code.
 */
@Composable
internal fun ZooArt(name: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val id = remember(name) { context.resources.getIdentifier(name, "drawable", context.packageName) }
    if (id != 0) Image(painter = painterResource(id), contentDescription = null, contentScale = ContentScale.Fit, modifier = modifier)
    else Canvas(modifier) { drawNamedSprite(name, Rect(Offset.Zero, size)) }
}

/** An animal's album sticker: its picture on a white disc with a gold ring. */
@Composable
private fun ZooSticker(animal: SafariAnimal, modifier: Modifier = Modifier) = ArtSticker(animal.sprite, modifier)

/** An album sticker: the picture [name] on a white disc with a gold ring. */
@Composable
internal fun ArtSticker(name: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.background(safariGold, CircleShape).padding(3.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
        ZooArt(name, Modifier.fillMaxSize().padding(6.dp))
    }
}

/** A chip on a card. */
@Composable
internal fun SafariChip(text: String, color: Color, alifbaFont: FontFamily) {
    Text(
        text, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White, maxLines = 1,
        modifier = Modifier.background(color, CircleShape).padding(horizontal = 12.dp, vertical = 4.dp)
    )
}

@Composable
internal fun SafariCardButton(text: String, color: Color, alifbaFont: FontFamily, onClick: () -> Unit) {
    Text(
        text, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = if (color == Color.White) activityInk else Color.White, maxLines = 1,
        modifier = Modifier
            .padding(3.dp)
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .background(color)
            .then(if (color == Color.White) Modifier.border(2.dp, Color(0xFFD5DBE5), CircleShape) else Modifier)
            .clickable {
                JourneySounds.play(JourneyEffect.Click)
                onClick()
            }
            .padding(horizontal = 20.dp, vertical = 10.dp)
    )
}

/**
 * An animal's card, over the panorama: its picture, its two names, where it is in the Quran, its
 * story (or, once its action has played, the action's text), and its buttons.
 */
@Composable
private fun SafariCard(
    animal: SafariAnimal, card: OpenCard, alifbaFont: FontFamily, from: Offset?, progress: () -> Pair<String, Float>?, play: (List<String>) -> Unit,
    onAction: () -> Unit, onClose: () -> Unit
) {
    val blocks = if (card.actionDone) listOf(CardBlock.Read(listOfNotNull(animal.action?.text), animal.action?.audio.orEmpty()))
        else listOf(CardBlock.Read(animal.story, animal.storyAudio))
    // The one big button: the animal's action, then "Add to album" for a new find
    val action = when {
        animal.action != null && !card.actionDone -> CardAction(animal.action.prompt, Icons.Rounded.TouchApp, onAction)
        card.fresh -> CardAction(SafariCopy.ADD, Icons.Rounded.CollectionsBookmark, onClose)
        else -> null
    }
    FindCard(
        theme = CardTheme.ZOO, title = "${animal.nameEn} · ${animal.nameAr}",
        tags = listOfNotNull(CardTag(SafariCopy.surah(animal.surah, animal.ref), Icons.AutoMirrored.Rounded.MenuBook), if (animal.surahNamed) CardTag(SafariCopy.NAMED, Icons.Rounded.Star) else null),
        blocks = blocks, alifbaFont = alifbaFont, from = from, progress = progress, play = play, action = action, onClose = onClose
    ) { m -> ZooArt(animal.sprite, m) }
}


/** The warning red of "Start again" */
internal val restartRed = Color(0xFFE0604A)

/**
 * Asks before starting again. [icon] and [theme] show what starting again means in this activity (the boat going
 * back, the shelf emptying); "Keep playing" is the safe blue button, "Start again" a clear warning red.
 */
@Composable
internal fun SafariConfirm(
    alifbaFont: FontFamily, onKeep: () -> Unit, body: String = SafariCopy.RESTART_BODY,
    icon: ImageVector = Icons.Rounded.Replay, theme: CardTheme = CardTheme.ZOO,
    /** The safe button's words */
    keep: String = SafariCopy.KEEP,
    /** The question, and the red button's words */
    title: String = SafariCopy.RESTART_TITLE, go: String = SafariCopy.RESTART,
    onRestart: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x991F2A44))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onKeep),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(top = 34.dp)
                .widthIn(max = 400.dp)
                .shadow(10.dp, RoundedCornerShape(26.dp))
                .background(Color.White, RoundedCornerShape(26.dp))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            // What starting again means here, in the activity's colours
            Box(Modifier.size(64.dp).background(theme.header, CircleShape).border(3.dp, theme.ring, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = theme.ink, modifier = Modifier.size(34.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = activityInk, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(body, fontFamily = alifbaFont, fontSize = 16.sp, lineHeight = 22.sp, color = activityInk, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SafariCardButton(keep, safariBlue, alifbaFont, onKeep)
                SafariCardButton(go, restartRed, alifbaFont, onRestart)
            }
        }
    }
}

/**
 * A badge has been earned: it arrives with a cheer, and a button sends it on its way. [have]: the badges the child has
 * now, for a garden thing that takes any two of them.
 */
@Composable
internal fun SafariBadge(badgeId: String, label: String, alifbaFont: FontFamily, have: Set<String> = emptySet(), onDone: () -> Unit) {
    val context = LocalContext.current
    // What it gives the child's garden, shown in the badge's place. Some give nothing: then a gold star and "Well done!".
    val gift = remember(badgeId) { MyGardenNews.gift(badgeId, have) } ?: MyGardenNews.newGift(badgeId)
    var shown by remember(badgeId) { mutableStateOf(false) }
    LaunchedEffect(badgeId) {
        shown = true
        JourneySounds.play(JourneyEffect.Stamp)
        JourneySounds.playCheer(context)
    }
    // The card springs up; the badge then comes down on it like a stamp, a little turned, and settles
    val scale by animateFloatAsState(if (shown) 1f else 0.5f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow), label = "safariBadge")
    val stamp = remember(badgeId) { Animatable(0f) }
    LaunchedEffect(badgeId) { delay(180); stamp.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 260f)) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB31F2A44))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {}),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 360.dp)
                .padding(vertical = 8.dp)
        ) {
            Text(if (gift == null) SafariCopy.WELL_DONE else FOR_GARDEN, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Color.White)
            Box(Modifier.size(230.dp), contentAlignment = Alignment.Center) {
                // Soft gold rays turning slowly behind it
                BadgeRays(Modifier.fillMaxSize())
                val s = stamp.value
                val landing = Modifier.size(180.dp).graphicsLayer {
                    val k = 1.7f - 0.7f * s
                    scaleX = k
                    scaleY = k
                    rotationZ = -14f * (1f - s)
                    alpha = s.coerceIn(0f, 1f)
                }
                if (gift != null) GardenThingPicture(gift, landing.padding(12.dp))
                else Box(landing.padding(18.dp).shadow(6.dp, CircleShape).background(safariGold, CircleShape).border(6.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(84.dp))
                }
            }
            Text(
                gift?.let { MyGardenKeeper.table.name(it) } ?: label, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = activityInk, textAlign = TextAlign.Center,
                modifier = Modifier.shadow(4.dp, CircleShape).background(Color.White, CircleShape).padding(horizontal = 20.dp, vertical = 8.dp)
            )
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.heightIn(min = 50.dp).shadow(3.dp, CircleShape).clip(CircleShape).background(safariGold)
                    .clickable { JourneySounds.play(JourneyEffect.Click); onDone() }
                    .padding(horizontal = 34.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) { Text(SafariCopy.GREAT, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = cardButtonInk) }
        }
    }
}
