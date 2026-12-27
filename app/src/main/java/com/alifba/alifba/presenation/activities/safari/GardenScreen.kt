package com.alifba.alifba.presenation.activities.safari

import android.app.Application
import android.content.Context
import android.util.Log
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alifba.alifba.R
import com.alifba.alifba.presenation.activities.ScenePictures
import com.alifba.alifba.presenation.activities.ScenePicture
import com.alifba.alifba.presenation.activities.CloseButton
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.journey.JourneyAchievements
import com.alifba.alifba.presenation.activities.journey.JourneyAudio
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.LocalFlorist

private const val GTAG = "Garden"
internal val gardenTeal = Color(0xFF2F9E8F)
private val tipGold = Color(0xFFFFF3C4)

/** The garden's own words. The same on iOS. */
private object GardenCopy {
    fun grown(n: Int, of: Int) = "$n / $of grown"
    const val QURAN = "Quran"
    const val HADITH = "Hadith"
    const val TIP = "Sunnah tip"
    const val RESTART_BODY = "All the plants will go back to seeds. Your badges are safe."
    const val BASKET = "Harvest basket"
}

/** Sizes, as shares of the screen's height: a plot, the seed packet, the watering can and the sun */
private const val PLOT = 0.22f
private const val PACKET = 0.13f
private const val CAN = 0.17f
private const val SUN = 0.15f
/** How long the can must water the plot, the sun must shine and the plant takes to grow */
private const val WATER_MS = 1200L
private const val SHINE_MS = 800
private const val GROW_MS = 1500
private const val MULTIPLY_MS = 3400
private const val FLY_MS = 850
private const val AMBIENCE = 0.45f
private const val AMBIENCE_UNDER_VOICE = 0.12f

/** Overshoots a little before settling: a springy grow. */
private fun easeOutBack(t: Float): Float {
    val c = 1.9f
    val u = t.coerceIn(0f, 1f) - 1f
    return 1f + (c + 1f) * u * u * u + c * u * u
}

/**
 * Keeps what the child has grown and picked: on this device straight away, and in
 * users/{uid}/activity_progress/{gardenId} (grown, harvest, badges, updatedAt) when signed in.
 */
class GardenStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("garden_progress", Context.MODE_PRIVATE)
    private val firestore = FirebaseFirestore.getInstance()
    private val uid: String? get() = FirebaseAuth.getInstance().currentUser?.uid
    private fun key(id: String, what: String) = "${uid ?: "signed_out"}/$id/$what"

    suspend fun load(id: String): GardenProgress {
        val local = GardenProgress(
            grown = prefs.getStringSet(key(id, "grown"), emptySet()).orEmpty(),
            harvest = prefs.getStringSet(key(id, "harvest"), emptySet()).orEmpty(),
            badges = prefs.getStringSet(key(id, "badges"), emptySet()).orEmpty()
        )
        val user = uid ?: return local
        return try {
            val doc = firestore.document("users/$user/activity_progress/$id").get().await()
            fun list(name: String) = (doc.get(name) as? List<*>).orEmpty().filterIsInstance<String>()
            local.copy(grown = local.grown + list("grown"), harvest = local.harvest + list("harvest"), badges = local.badges + list("badges"))
        } catch (e: Exception) {
            Log.w(GTAG, "Couldn't read the progress of $id", e)
            local
        }
    }

    suspend fun save(id: String, progress: GardenProgress) {
        prefs.edit().putStringSet(key(id, "grown"), progress.grown).putStringSet(key(id, "harvest"), progress.harvest).putStringSet(key(id, "badges"), progress.badges).apply()
        val user = uid ?: return
        try {
            firestore.document("users/$user/activity_progress/$id").set(
                mapOf("grown" to progress.grown.sorted(), "harvest" to progress.harvest.sorted(), "badges" to progress.badges.sorted(), "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        } catch (e: Exception) {
            Log.w(GTAG, "Couldn't save the progress of $id", e)
        }
    }
}

private data class PlantCard(val plantId: String, val fresh: Boolean, val actionDone: Boolean = false)

/**
 * A garden: the beds as one panorama that scrolls sideways, like the Quran zoo, with an empty plot
 * for each plant. Tapping a plot plants it: drag the seeds in, water it, tap the sun, and it grows.
 * Grown plants sway, open their card when tapped, and may carry something to pick for the harvest
 * basket. Growing every plant in a bed, and the whole garden, gives a badge.
 */
@Composable
fun GardenScreen(activityId: String, alifbaFont: FontFamily, isTablet: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { GardenStore(context) }
    var garden by remember(activityId) { mutableStateOf<Garden?>(null) }
    var failed by remember(activityId) { mutableStateOf(false) }
    var progress by remember(activityId) { mutableStateOf(GardenProgress()) }
    var introAt by remember(activityId) { mutableIntStateOf(-1) }
    var card by remember { mutableStateOf<PlantCard?>(null) }
    var album by remember { mutableStateOf(false) }
    var askRestart by remember { mutableStateOf(false) }
    var restartTick by remember { mutableIntStateOf(0) }
    /** The plant being grown, the step it is on (its index in the grow steps; past the last, it is growing) */
    var growing by remember { mutableStateOf<String?>(null) }
    var step by remember { mutableIntStateOf(0) }
    val grow = remember { Animatable(0f) }
    /** Wheat's "multiply": how far it has played, or null when it isn't playing */
    var multiplying by remember { mutableStateOf<String?>(null) }
    val multiply = remember { Animatable(0f) }
    var celebrate by remember { mutableStateOf(listOf<String>()) }
    var lastTouch by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var hintId by remember { mutableStateOf<String?>(null) }
    var flying by remember { mutableStateOf<GardenPlant?>(null) }
    val flight = remember { Animatable(0f) }
    val albumPop = remember { Animatable(1f) }
    /** Something picked on its way to the basket: its icon, where it started on screen, and how far it has flown */
    var picked by remember { mutableStateOf<Pair<String, Offset>?>(null) }
    val pickFlight = remember { Animatable(0f) }
    val basketPop = remember { Animatable(1f) }

    LaunchedEffect(activityId) {
        JourneySounds.load(context)
        val loaded = try {
            FirebaseFirestore.getInstance().collection("activities").document(activityId).get().await().data?.let { Garden.fromFirestore(activityId, it) }
        } catch (e: Exception) {
            Log.w(GTAG, "Couldn't load activities/$activityId", e)
            null
        }
        if (loaded == null) { failed = true; return@LaunchedEffect }
        // Its pictures first, behind the spinner, so the place comes up whole
        val scenes = loaded.beds.map { storageFileUrl(loaded.storagePath + it.scene) }
        ScenePictures.ready(context, scenes.take(2), onDevice = scenes)
        progress = store.load(activityId)
        garden = loaded
        // The garden always opens with its spoken intro; a tap moves it on
        if (loaded.introLines.isNotEmpty()) introAt = 0
    }

    val audio = remember(garden) { garden?.let { g -> JourneyAudio(context, scope, g.storagePath, g.version) { storageFileUrl(g.storagePath + it) } } }
    DisposableEffect(audio) { onDispose { audio?.stop() } }
    fun say(vararg paths: String) {
        val clips = paths.filter { it.isNotEmpty() }
        if (clips.isEmpty()) audio?.stop() else audio?.play(clips)
    }

    // The nature sound, as in the Quran zoo: looping quietly, pausing in the background, dipping under the voice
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
    LaunchedEffect(card, introAt, growing) {
        val v = if (card != null || introAt >= 0 || growing != null) AMBIENCE_UNDER_VOICE else AMBIENCE
        runCatching { ambience?.setVolume(v, v) }
    }
    LaunchedEffect(introAt, garden) { garden?.let { g -> if (introAt >= 0) say(g.introAudio.getOrElse(introAt) { "" }) } }
    // Each grow step's prompt is said as it starts
    LaunchedEffect(growing, step, garden) {
        val g = garden ?: return@LaunchedEffect
        if (growing != null) g.steps.getOrNull(step)?.let { say(it.audio) }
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

    /** One step done: on to the next, or, after the last, the plant grows, is kept, and its card opens. */
    fun stepDone(g: Garden, plant: GardenPlant) {
        lastTouch = System.currentTimeMillis()
        if (step + 1 < g.steps.size) { step += 1; return }
        step = g.steps.size
        scope.launch {
            JourneySounds.play(JourneyEffect.Twinkle)
            grow.snapTo(0f)
            grow.animateTo(1f, tween(GROW_MS, easing = LinearEasing))
            progress = progress.copy(grown = progress.grown + plant.id)
            val saved = progress
            launch { store.save(g.id, saved) }
            growing = null
            step = 0
            // Its badge waits until the child is done with the plant's card
            card = PlantCard(plant.id, fresh = true)
            say(plant.storyAudio, plant.tipAudio)
        }
    }

    /**
     * Gives the badges the grown plants have earned and not had yet. Called once the child is done with a plant (its
     * card closed and its sticker in the album), so a badge never interrupts the card or its action.
     */
    fun grantBadges(g: Garden) {
        val earned = g.badgesFor(progress.grown).filter { it !in progress.badges }
        if (earned.isEmpty()) return
        progress = progress.copy(badges = progress.badges + earned)
        val saved = progress
        scope.launch { store.save(g.id, saved) }
        celebrate = celebrate + com.alifba.alifba.presenation.garden.MyGardenNews.toShow(earned, progress.badges)
        scope.launch { (context.applicationContext as? Application)?.let { JourneyAchievements(it).award(earned, g.title) } }
    }

    // Where the child last touched: a card grows out of what was tapped
    var lastPointer by remember { mutableStateOf<Offset?>(null) }
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFD6ECF8)).pointerInput(Unit) { trackTouches { lastPointer = it } }) {
        val g = garden
        if (g == null) {
            if (failed) Text(SafariCopy.UNAVAILABLE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = activityInk, modifier = Modifier.align(Alignment.Center))
            else CircularProgressIndicator(color = activityInk, modifier = Modifier.align(Alignment.Center))
            CloseButton(isTablet = isTablet, onClose = onClose, modifier = Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp))
            return@Box
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val density = LocalDensity.current
            val screenHeight = maxHeight
            val screenWidth = maxWidth
            val bedWidth = maxOf(screenHeight * 16f / 9f, maxWidth * 0.9f)
            val bedPx = with(density) { bedWidth.toPx() }
            val screenPx = with(density) { maxWidth.toPx() }
            val scroll = rememberScrollState()
            LaunchedEffect(restartTick) { if (restartTick > 0) scroll.animateScrollTo(0, tween(700, easing = FastOutSlowInEasing)) }
            val current = (((scroll.value + screenPx / 2f) / bedPx).toInt()).coerceIn(0, g.beds.size - 1)
            val sway by rememberInfiniteTransition(label = "gardenSway").animateFloat(
                initialValue = 0f, targetValue = (2 * PI).toFloat(), animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing)), label = "gardenSwayT"
            )

            // With no tap for a while, the nearest empty plot on screen glows
            LaunchedEffect(g.id) {
                while (true) {
                    delay(1000)
                    val quiet = System.currentTimeMillis() - lastTouch >= g.hintAfterSeconds * 1000L
                    hintId = if (!quiet || card != null || album || introAt >= 0 || growing != null || celebrate.isNotEmpty()) null else {
                        val centre = scroll.value + screenPx / 2f
                        g.plants.filter { it.id !in progress.grown }.map { p -> p to (g.beds.indexOfFirst { it.id == p.bed } + p.x) * bedPx }
                            .filter { it.second in scroll.value.toFloat()..(scroll.value + screenPx) }.minByOrNull { abs(it.second - centre) }?.first?.id
                    }
                }
            }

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
                    .horizontalScroll(scroll, enabled = growing == null)
            ) {
                g.beds.forEachIndexed { i, bed ->
                    Box(modifier = Modifier.width(bedWidth).height(screenHeight)) {
                        HabitatBackdrop(bed.id, g.beds.getOrNull(i + 1)?.id)
                        ScenePicture(storageFileUrl(g.storagePath + bed.scene), ContentScale.FillBounds, Modifier.fillMaxSize().clipToBounds())
                        // The plot being planted is drawn last, above the others, so nothing covers its seeds, can or sun
                        g.plantsIn(bed.id).sortedBy { it.id == growing }.forEach { plant ->
                            val x = bedWidth * plant.x
                            val y = screenHeight * plant.y
                            val grownHere = plant.id in progress.grown
                            val here = growing == plant.id
                            GardenPlot(
                                plant = plant, x = x, y = y, unit = screenHeight,
                                grown = grownHere, growing = here, step = if (here) g.steps.getOrNull(step)?.id.orEmpty() else "",
                                // Only a plant past its last step is growing; until then nothing shows but the plot
                                growth = if (here && step >= g.steps.size) grow.value else if (grownHere) 1f else 0f,
                                hinting = hintId == plant.id, sway = sway,
                                harvestLeft = plant.harvest.isNotEmpty() && grownHere && plant.harvest !in progress.harvest,
                                onTap = {
                                    when {
                                        introAt >= 0 || multiplying != null -> Unit
                                        grownHere -> { card = PlantCard(plant.id, fresh = false); say(plant.storyAudio, plant.tipAudio) }
                                        growing == null -> {
                                            scope.launch { grow.snapTo(0f) }
                                            growing = plant.id; step = 0; lastTouch = System.currentTimeMillis()
                                        }
                                    }
                                },
                                onStepDone = { stepDone(g, plant) },
                                onPick = { at ->
                                    // Picked: it flies to the basket, which bounces as it lands
                                    val screenAt = Offset(with(density) { (i * bedPx - scroll.value).toDp() } .value + at.x, at.y)
                                    picked = plant.harvest to screenAt
                                    JourneySounds.play(JourneyEffect.Click)
                                    progress = progress.copy(harvest = progress.harvest + plant.harvest)
                                    val saved = progress
                                    scope.launch { store.save(g.id, saved) }
                                    scope.launch {
                                        pickFlight.snapTo(0f)
                                        pickFlight.animateTo(1f, tween(FLY_MS, easing = FastOutSlowInEasing))
                                        picked = null
                                        JourneySounds.play(JourneyEffect.Twinkle)
                                        basketPop.animateTo(1.25f, tween(130))
                                        basketPop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Top bar: back, beds, the count, the basket, start again, close
            // Back sits at the screen's very left, in the corner the safe area leaves empty, so the chips get the room
            val leftInset = with(LocalDensity.current) { WindowInsets.safeDrawing.getLeft(this, androidx.compose.ui.unit.LayoutDirection.Ltr).toDp() }
            val backSize = if (isTablet) 56.dp else 44.dp
            val barStart = maxOf(leftInset + 8.dp, BACK_EDGE + backSize + 8.dp)
            Box(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)).padding(start = BACK_EDGE, top = 10.dp)) {
                    RoundIcon(isTablet, SafariCopy.BACK, { Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = activityInk, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)) }) {
                        if (introAt > 0) introAt -= 1 else { audio?.stop(); onClose() }
                    }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.End)).padding(start = barStart, end = 16.dp, top = 10.dp, bottom = 10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState())) {
                    g.beds.forEachIndexed { i, bed ->
                        val on = i == current
                        Text(
                            bed.title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, color = if (on) Color.White else activityInk,
                            modifier = Modifier.shadow(if (on) 3.dp else 1.dp, CircleShape).clip(CircleShape).background(if (on) safariBlue else Color.White)
                                .clickable {
                                    JourneySounds.play(JourneyEffect.Click)
                                    scope.launch { scroll.animateScrollTo((i * bedPx - (screenPx - bedPx) / 2f).toInt().coerceIn(0, scroll.maxValue), tween(700, easing = FastOutSlowInEasing)) }
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    GardenCopy.grown(progress.grown.count { id -> g.plants.any { it.id == id } }, g.plants.size), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White, maxLines = 1,
                    modifier = Modifier.shadow(3.dp, CircleShape).background(safariGold, CircleShape).padding(horizontal = 14.dp, vertical = 7.dp)
                )
                Spacer(Modifier.width(8.dp))
                // The harvest basket, with how many kinds have been picked
                Box(modifier = Modifier.scale(basketPop.value).size(if (isTablet) 56.dp else 44.dp).shadow(4.dp, CircleShape).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                    ZooArt("garden_basket", Modifier.size(if (isTablet) 40.dp else 32.dp))
                    val n = progress.harvest.size
                    if (n > 0) Text("$n", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.White,
                        modifier = Modifier.align(Alignment.TopEnd).background(gardenTeal, CircleShape).padding(horizontal = 5.dp, vertical = 1.dp))
                }
                Spacer(Modifier.width(8.dp))
                RoundIcon(isTablet, SafariCopy.RESTART, { Icon(Icons.Rounded.Replay, null, tint = activityInk, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)) }) { askRestart = true }
                Spacer(Modifier.width(8.dp))
                CloseButton(isTablet = isTablet, onClose = onClose)
            }

            // Bottom: what to do (the intro, or the grow step), and the album
            Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 16.dp, vertical = 10.dp)) {
                val line = when {
                    introAt >= 0 -> g.introLines.getOrElse(introAt) { "" }
                    growing != null -> g.steps.getOrNull(step)?.prompt.orEmpty()
                    else -> ""
                }
                if (line.isNotEmpty()) Column(
                    modifier = Modifier.padding(bottom = 4.dp).weight(1f, fill = false).widthIn(max = 520.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Color.White)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                            if (introAt >= 0) {
                                if (introAt + 1 < g.introLines.size) introAt += 1 else { introAt = -1; audio?.stop(); lastTouch = System.currentTimeMillis() }
                            }
                        }
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(line, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 20.sp, color = activityInk)
                    if (introAt >= 0) Text(SafariCopy.TAP, fontFamily = alifbaFont, fontSize = 13.sp, color = safariSubtle, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                }
                Spacer(Modifier.weight(1f))
                Text(
                    SafariCopy.ALBUM, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White, maxLines = 1,
                    modifier = Modifier.scale(albumPop.value).shadow(4.dp, CircleShape).clip(CircleShape).background(safariBlue)
                        .clickable { JourneySounds.play(JourneyEffect.Click); album = true }.padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }

            // Something picked, on its way to the basket in the top bar
            picked?.let { (icon, from) ->
                val t = pickFlight.value
                val to = Offset((screenWidth - 16.dp - 44.dp - 8.dp - 44.dp - 8.dp - 22.dp).value, (10.dp + 22.dp).value)
                ZooArt("harvest_$icon", Modifier.offset(x = (from.x + (to.x - from.x) * t).dp - 24.dp, y = (from.y + (to.y - from.y) * t - 80f * sin(t * PI.toFloat())).dp - 24.dp).size(48.dp - 16.dp * t))
            }
        }

        if (album) AlbumBookView(g.albumBook(progress.grown), alifbaFont, isTablet, onOpen = { id ->
            album = false
            card = PlantCard(id, fresh = false)
            g.plants.firstOrNull { it.id == id }?.let { say(it.storyAudio, it.tipAudio) }
        }, onClose = { album = false })

        val open = card
        val plant = open?.let { c -> g.plants.firstOrNull { it.id == c.plantId } }
        if (open != null && plant != null && multiplying == null) GardenCard(
            plant = plant, card = open, alifbaFont = alifbaFont, from = lastPointer,
            progress = { audio?.progress() }, play = { clips -> say(*clips.toTypedArray()) },
            onAction = {
                audio?.stop()
                multiplying = plant.id
                scope.launch {
                    multiply.snapTo(0f)
                    JourneySounds.play(JourneyEffect.Twinkle)
                    multiply.animateTo(1f, tween(MULTIPLY_MS, easing = LinearEasing))
                    multiplying = null
                    card = open.copy(actionDone = true)
                    say(plant.action?.audio.orEmpty())
                }
            },
            onClose = {
                card = null
                audio?.stop()
                // A newly grown plant's sticker flies into the album, which bounces as it lands
                if (open.fresh) {
                    flying = plant
                    scope.launch {
                        flight.snapTo(0f)
                        flight.animateTo(1f, tween(FLY_MS, easing = FastOutSlowInEasing))
                        flying = null
                        JourneySounds.play(JourneyEffect.Twinkle)
                        albumPop.animateTo(1.25f, tween(130))
                        albumPop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
                        // Now the plant is done with: any badge it completed
                        grantBadges(g)
                    }
                } else grantBadges(g)
            }
        )

        if (multiplying != null) Multiply(multiply.value, alifbaFont)

        flying?.let { p ->
            BoxWithConstraints(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                val t = flight.value
                val fromX = maxWidth / 2 - 60.dp
                val fromY = maxHeight / 2 - 60.dp
                val toX = maxWidth - 16.dp - 80.dp
                val toY = maxHeight - 10.dp - 44.dp
                ArtSticker(p.grown, Modifier.offset(x = fromX + (toX - fromX) * t, y = fromY + (toY - fromY) * t - 90.dp * sin(t * PI.toFloat())).size(120.dp + (44.dp - 120.dp) * t).rotate(18f * t))
            }
        }

        if (askRestart) SafariConfirm(alifbaFont, onKeep = { askRestart = false }, body = GardenCopy.RESTART_BODY, icon = Icons.Rounded.LocalFlorist, theme = CardTheme.GARDEN) {
            askRestart = false
            card = null; album = false; growing = null; step = 0
            audio?.stop()
            progress = progress.copy(grown = emptySet(), harvest = emptySet())
            val saved = progress
            scope.launch { store.save(g.id, saved) }
            restartTick += 1
            lastTouch = System.currentTimeMillis()
            if (g.introLines.isNotEmpty()) introAt = 0
        }

        celebrate.firstOrNull()?.let { badgeId -> SafariBadge(badgeId, g.badgeLabel(badgeId), alifbaFont, progress.badges - celebrate.drop(1).toSet()) { celebrate = celebrate.drop(1) } }
    }
}

@Composable
internal fun RoundIcon(isTablet: Boolean, label: String, icon: @Composable () -> Unit, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(if (isTablet) 56.dp else 44.dp).shadow(4.dp, CircleShape).clip(CircleShape).background(Color.White)
            .clickable(onClickLabel = label) { JourneySounds.play(JourneyEffect.Click); onClick() },
        contentAlignment = Alignment.Center
    ) { icon() }
}

/**
 * One plant's place in the bed, its plot centred on ([x], [y]). Empty, it is a plot of soil with
 * its seed packet beside it (glowing when [hinting]). While [growing], the [step] in hand stands
 * by it: the seeds to drag onto the soil, the watering can to drag over it, or the sun to tap.
 * Then [growth] runs from 0 to 1: a sprout springs up, and gives way to the grown plant. Grown, it
 * sways gently, and may carry something to pick ([harvestLeft]).
 */
@Composable
private fun GardenPlot(
    plant: GardenPlant, x: Dp, y: Dp, unit: Dp, grown: Boolean, growing: Boolean, step: String, growth: Float, hinting: Boolean, sway: Float,
    harvestLeft: Boolean, onTap: () -> Unit, onStepDone: () -> Unit, onPick: (Offset) -> Unit
) {
    val density = LocalDensity.current
    val plot = unit * PLOT
    val plantSize = unit * plant.height
    val phase = sway + plant.x * 7f

    // The plot of soil, with a glow when it is asking to be planted
    Box(modifier = Modifier.offset(x = x - plot / 2, y = y - plot / 2).size(plot).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClickLabel = plant.nameEn, onClick = onTap), contentAlignment = Alignment.Center) {
        if (hinting && !grown) Box(Modifier.size(plot * (1.05f + 0.08f * sin(phase * 3f))).alpha(0.55f).background(safariGold.copy(alpha = 0.5f), CircleShape))
        ZooArt("garden_plot", Modifier.size(plot))
    }

    // The plant: a sprout springing up, then the grown plant, standing on the plot
    if (growth > 0f || grown) {
        val sproutShow = (growth / 0.45f).coerceIn(0f, 1f)
        val grownShow = ((growth - 0.45f) / 0.55f).coerceIn(0f, 1f)
        if (growth < 1f && grownShow < 1f) {
            val s = unit * 0.16f
            ZooArt(plant.sprout, Modifier.offset(x = x - s / 2, y = y - s * 0.92f).size(s).graphicsLayer {
                transformOrigin = TransformOrigin(0.5f, 0.95f); scaleX = easeOutBack(sproutShow); scaleY = easeOutBack(sproutShow); alpha = 1f - grownShow
            })
        }
        if (grownShow > 0f || grown) {
            val k = if (grown) 1f else easeOutBack(grownShow)
            ZooArt(plant.grown, Modifier.offset(x = x - plantSize / 2, y = y - plantSize * 0.93f).size(plantSize)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, enabled = grown, onClickLabel = plant.nameEn, onClick = onTap)
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 0.93f)
                    scaleX = k; scaleY = k
                    rotationZ = if (grown) 2.2f * sin(phase) else 0f
                })
        }
        if (harvestLeft) {
            val icon = unit * 0.08f
            val at = Offset((x + plantSize * 0.22f).value, (y - plantSize * 0.62f + 4.dp * sin(phase * 2f)).value)
            Box(modifier = Modifier.offset(x = at.x.dp - icon / 2, y = at.y.dp - icon / 2).size(icon).shadow(3.dp, CircleShape).background(Color.White, CircleShape).clickable { onPick(at) }.padding(4.dp)) {
                ZooArt("harvest_${plant.harvest}", Modifier.fillMaxSize())
            }
        }
    }

    // The seed packet waits beside an empty plot
    val packet = unit * PACKET
    val packetAt = Offset((x - plot * 0.75f).value, (y + plot * 0.05f).value)
    if (!grown && !(growing && step != "seed" && step.isNotEmpty() ) && growth == 0f) {
        Box(modifier = Modifier.offset(x = packetAt.x.dp - packet / 2, y = packetAt.y.dp - packet / 2).size(packet), contentAlignment = Alignment.Center) {
            ZooArt("garden_packet", Modifier.fillMaxSize())
            ZooArt(plant.seed, Modifier.size(packet * 0.5f).offset(y = packet * 0.06f))
        }
    }

    if (!growing) return
    when (step) {
        // Drag the seeds from the packet onto the soil
        "seed" -> {
            var drag by remember(plant.id) { mutableStateOf(Offset.Zero) }
            val s = packet * 0.7f
            Box(modifier = Modifier.offset(x = packetAt.x.dp - s / 2 + with(density) { drag.x.toDp() }, y = packetAt.y.dp - s / 2 + with(density) { drag.y.toDp() }).size(s)
                .pointerInput(plant.id) {
                    detectDragGestures(onDragEnd = {
                        val dx = with(density) { (packetAt.x.dp + drag.x.toDp() - x).toPx() }
                        val dy = with(density) { (packetAt.y.dp + drag.y.toDp() - y).toPx() }
                        if (hypot(dx, dy) < with(density) { (plot * 0.55f).toPx() }) { JourneySounds.play(JourneyEffect.Click); onStepDone() } else drag = Offset.Zero
                    }) { change, amount -> change.consume(); drag += amount }
                }) {
                ZooArt(plant.seed, Modifier.fillMaxSize())
                if (drag == Offset.Zero) Box(Modifier.fillMaxSize().border(3.dp, safariGold.copy(alpha = 0.5f + 0.5f * sin(phase * 4f)), CircleShape))
            }
        }
        // Drag the watering can over the plot until it has had enough water
        "water" -> {
            var drag by remember(plant.id) { mutableStateOf(Offset.Zero) }
            var watered by remember(plant.id) { mutableFloatStateOf(0f) }
            val can = unit * CAN
            val home = Offset((x + plot * 0.9f).value, (y - plot * 1.1f).value)
            // The spout is at the can's top right; it waters what is below and a little to the right of it
            val canX = home.x.dp + with(density) { drag.x.toDp() }
            val canY = home.y.dp + with(density) { drag.y.toDp() }
            val spoutX = canX + can * 0.38f
            val over = abs((spoutX - x).value) < (plot * 0.5f).value && (canY < y)
            // The sprinkle of water, heard only while the can is pouring over the plot
            val context = androidx.compose.ui.platform.LocalContext.current
            val pour = remember(plant.id) { runCatching { android.media.MediaPlayer.create(context, R.raw.garden_water)?.apply { isLooping = true; setVolume(0.8f, 0.8f) } }.getOrNull() }
            DisposableEffect(pour) { onDispose { runCatching { pour?.release() } } }
            LaunchedEffect(over) { runCatching { if (over) pour?.start() else if (pour?.isPlaying == true) pour.pause() else Unit } }
            LaunchedEffect(over) {
                while (over) {
                    delay(50)
                    watered += 50f
                    if (watered >= WATER_MS) { runCatching { pour?.pause() }; onStepDone(); break }
                }
            }
            if (over) Canvas(Modifier.offset(x = spoutX - 30.dp, y = canY - can * 0.1f).size(60.dp, y - canY)) {
                repeat(6) { k ->
                    val t = ((sway * 1.6f + k * 0.37f) % 1f)
                    drawLine(Color(0xFF7FA6EE), Offset(size.width * (0.2f + 0.12f * k), size.height * t), Offset(size.width * (0.2f + 0.12f * k), size.height * t + 14.dp.toPx()), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                }
            }
            ZooArt("garden_can", Modifier.offset(x = canX - can / 2, y = canY - can / 2).size(can).rotate(if (over) -24f else 0f)
                .pointerInput(plant.id) { detectDragGestures { change, amount -> change.consume(); drag += amount } })
        }
        // Tap the sun; it shines on the plot
        "sun" -> {
            val sun = unit * SUN
            var shining by remember(plant.id) { mutableStateOf(false) }
            val shine = remember(plant.id) { Animatable(0f) }
            val scope = rememberCoroutineScope()
            val sunX = x
            val sunY = y - plot * 1.7f
            if (shining) Canvas(Modifier.offset(x = sunX - plot / 2, y = sunY).size(plot, plot * 1.7f).alpha(shine.value)) {
                repeat(5) { k ->
                    val dx = size.width * (0.1f + 0.2f * k)
                    drawLine(Color(0xFFF7C948).copy(alpha = 0.6f), Offset(size.width / 2, 0f), Offset(dx, size.height), strokeWidth = 10.dp.toPx(), cap = StrokeCap.Round)
                }
            }
            ZooArt("garden_sun", Modifier.offset(x = sunX - sun / 2, y = sunY - sun / 2).size(sun).rotate(sway * 15f).scale(1f + 0.06f * sin(phase * 3f))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, enabled = !shining) {
                    shining = true
                    JourneySounds.play(JourneyEffect.Twinkle)
                    scope.launch { shine.animateTo(1f, tween(SHINE_MS)); onStepDone() }
                })
        }
    }
}

/**
 * Wheat's action: one grain splits into seven ears, each fills with grains, and a counter runs to
 * 700 ("multiply", Al-Baqarah 2:261). [t] goes from 0 to 1.
 */
@Composable
private fun Multiply(t: Float, alifbaFont: FontFamily) {
    Box(modifier = Modifier.fillMaxSize().background(Color(0x991F2A44)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.shadow(10.dp, RoundedCornerShape(26.dp)).background(Color.White, RoundedCornerShape(26.dp)).border(3.dp, safariGold, RoundedCornerShape(26.dp)).padding(20.dp)) {
            Canvas(Modifier.size(260.dp, 220.dp)) {
                val base = Offset(size.width / 2, size.height * 0.92f)
                val grow = ((t - 0.15f) / 0.35f).coerceIn(0f, 1f)
                val fill = ((t - 0.5f) / 0.45f).coerceIn(0f, 1f)
                // The grain
                drawOval(Color(0xFFE3B85A), Offset(base.x - 10.dp.toPx(), base.y - 16.dp.toPx()), androidx.compose.ui.geometry.Size(20.dp.toPx(), 30.dp.toPx()))
                // Seven stalks fanning out, each with an ear that fills with grains
                repeat(7) { k ->
                    val a = (-60f + k * 20f) * PI.toFloat() / 180f
                    val len = size.height * 0.62f * grow
                    val tip = Offset(base.x + sin(a) * len, base.y - cos(a) * len)
                    drawLine(Color(0xFFC9A74A), base, tip, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    val grains = (10 * fill).roundToInt()
                    repeat(grains) { j ->
                        val along = 1f - j * 0.07f
                        val p = Offset(base.x + sin(a) * len * along, base.y - cos(a) * len * along)
                        val side = if (j % 2 == 0) 1f else -1f
                        drawOval(Color(0xFFE8C25A), Offset(p.x + side * 4.dp.toPx() - 5.dp.toPx(), p.y - 7.dp.toPx()), androidx.compose.ui.geometry.Size(10.dp.toPx(), 14.dp.toPx()))
                    }
                }
            }
            Text("${if (t < 0.5f) 1 else (700 * ((t - 0.5f) / 0.45f).coerceIn(0f, 1f)).roundToInt().coerceAtLeast(1)}", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 40.sp, color = activityInk)
        }
    }
}

/**
 * A plant's card: its picture, its two names, where it is named (Quran or Hadith, in two colours),
 * its story (or, after its action, the action's text), a gold Sunnah tip, and its buttons.
 */
@Composable
private fun GardenCard(
    plant: GardenPlant, card: PlantCard, alifbaFont: FontFamily, from: Offset?, progress: () -> Pair<String, Float>?, play: (List<String>) -> Unit,
    onAction: () -> Unit, onClose: () -> Unit
) {
    // The story, then the Sunnah tip on a page of its own; after the action, its text
    val blocks = if (card.actionDone) listOf(CardBlock.Read(listOfNotNull(plant.action?.text), plant.action?.audio.orEmpty()))
        else listOf(CardBlock.Read(plant.story, plant.storyAudio)) + listOfNotNull(plant.sunnahTip.takeIf { it.isNotEmpty() }?.let { CardBlock.Tip(GardenCopy.TIP, it, plant.tipAudio) })
    val action = when {
        plant.action != null && !card.actionDone -> CardAction(plant.action.prompt, Icons.Rounded.TouchApp, onAction)
        card.fresh -> CardAction(SafariCopy.ADD, Icons.Rounded.CollectionsBookmark, onClose)
        else -> null
    }
    val tag = if (plant.source == "hadith") CardTag("${GardenCopy.HADITH} · ${plant.ref}", Icons.Rounded.FormatQuote)
        else CardTag("${GardenCopy.QURAN} · ${plant.ref}", Icons.AutoMirrored.Rounded.MenuBook)
    FindCard(
        theme = CardTheme.GARDEN, title = "${plant.nameEn} · ${plant.nameAr}", tags = listOf(tag),
        blocks = blocks, alifbaFont = alifbaFont, from = from, progress = progress, play = play, action = action, onClose = onClose
    ) { m -> ZooArt(plant.grown, m) }
}

