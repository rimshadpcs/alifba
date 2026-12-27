package com.alifba.alifba.presenation.activities

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.imageLoader
import coil.memory.MemoryCache
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Size
import com.alifba.alifba.presenation.activities.body.Body
import com.alifba.alifba.presenation.activities.books.Book
import com.alifba.alifba.presenation.activities.gates.GatesActivity
import com.alifba.alifba.presenation.activities.journey.Journey
import com.alifba.alifba.presenation.activities.journey.JourneyStep
import com.alifba.alifba.presenation.activities.playground.Playground
import com.alifba.alifba.presenation.activities.sky.Sky
import com.alifba.alifba.presenation.activities.treasure.TreasureRoom
import com.alifba.alifba.presenation.activities.workshop.Workshop
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Gets an activity's pictures in before it is shown, and the rest of them while the child plays, so a scene comes up
 * whole: never the drawn stand-in first, nor its pieces one by one. Pictures are kept on the device (Coil), so this is a
 * wait the first time only. iOS: ScenePictures.swift.
 */
internal object ScenePictures {
    /** The longest an activity waits for its first pictures: then it opens with those it has */
    private const val LONGEST_WAIT_MS = 12_000L

    /** A scene that isn't in yet keeps the one before it on screen this long, then shows the loader */
    const val HOLD_MS = 350L

    /** Returns once [urls] are in memory and [onDevice] at least on the device (or can't be had), or after the longest wait */
    suspend fun ready(context: Context, urls: Collection<String>, onDevice: Collection<String> = emptyList()) {
        val loader = context.imageLoader
        val first = urls.distinct().filterNot { inHand(context, it) }
        withTimeoutOrNull(LONGEST_WAIT_MS) {
            coroutineScope {
                (first.map { async { loader.execute(whole(context, it)) } } + (onDevice.distinct() - urls.toSet()).map { async { loader.execute(kept(context, it)) } }).awaitAll()
            }
        }
    }

    /** Fetches pictures needed later onto the device, without holding them in memory */
    fun fetchAhead(context: Context, urls: Collection<String>) {
        val loader = context.imageLoader
        urls.distinct().forEach { loader.enqueue(kept(context, it)) }
    }

    /** The picture is in memory, to draw at once */
    fun inHand(context: Context, url: String): Boolean = context.imageLoader.memoryCache?.get(MemoryCache.Key(url)) != null

    /** Decoded whole, so what is kept in memory serves whatever size the screen then asks for */
    private fun whole(context: Context, url: String) = ImageRequest.Builder(context).data(url).size(Size.ORIGINAL).build()

    /** The file goes into the disk cache; it is decoded tiny, only because Coil always decodes */
    private fun kept(context: Context, url: String) =
        ImageRequest.Builder(context).data(url).size(16).memoryCachePolicy(CachePolicy.DISABLED).build()
}

/** What covers a scene whose picture is still on its way: a calm sky with a spinner */
@Composable
internal fun SceneLoader(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFBFE3F7), Color(0xFFEAF6FD)))), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = activityInk)
    }
}

/**
 * A scene's picture. While it is on its way the scene before it stays a moment, then the loader shows; if it can't be had
 * (no connection), nothing is drawn, so whatever stands behind it shows. [onWaiting] is told when the loader comes and
 * goes, so the scene's things can wait with it.
 */
@Composable
internal fun ScenePicture(url: String, contentScale: ContentScale, modifier: Modifier = Modifier, onWaiting: (Boolean) -> Unit = {}) {
    val context = LocalContext.current
    val tell by rememberUpdatedState(onWaiting)
    /** The last picture that came in */
    var shown by remember { mutableStateOf<String?>(null) }
    var missing by remember(url) { mutableStateOf(false) }
    // Nothing to hold on to: the loader at once
    var waiting by remember(url) { mutableStateOf(shown == null && !ScenePictures.inHand(context, url)) }
    LaunchedEffect(url) {
        if (waiting) tell(true)
        else if (shown != url) {
            delay(ScenePictures.HOLD_MS)
            if (shown != url && !missing) { waiting = true; tell(true) }
        }
    }
    Box(modifier) {
        if (waiting) SceneLoader()
        listOfNotNull(shown?.takeIf { !waiting && !missing }, url).distinct().forEach { u ->
            key(u) {
                AsyncImage(
                    model = remember(u) { ImageRequest.Builder(context).data(u).crossfade(false).build() },
                    contentDescription = null, contentScale = contentScale, modifier = Modifier.fillMaxSize(),
                    onSuccess = { if (u == url) { shown = u; waiting = false; tell(false) } },
                    onError = { if (u == url) { missing = true; waiting = false; tell(false) } }
                )
            }
        }
    }
}

// Which pictures each activity needs

/** Every scene picture of the journey, from the stop at [index] on, then the ones before it */
internal fun Journey.scenes(index: Int = 0): List<String> {
    val from = index.coerceIn(0, stops.size)
    return (stops.drop(from) + stops.take(from)).flatMap { stop -> listOf(stop.scene) + stop.steps.mapNotNull { it.ownScene } }.filter { it.isNotEmpty() }
}

/** The step's own scene, when it isn't the stop's */
private val JourneyStep.ownScene: String?
    get() = when (this) {
        is JourneyStep.TraceLoop -> scene
        is JourneyStep.TraceLine -> scene
        is JourneyStep.Drag -> scene
        else -> null
    }

private val GatesActivity.allGates get() = gates + listOfNotNull(quiz?.gate)
internal val GatesActivity.firstPictures get() = listOf(url(scene), url(star)) + allGates.flatMap { listOf(url(it.art), url(it.symbol)) }
internal val GatesActivity.laterPictures get() = allGates.map { url(it.artOpen) } + url(finaleArch)

/** The space view isn't part of the land */
internal val Playground.firstPictures get() = art.keys.filter { it != "space" }.map { art(it) }
internal val Playground.laterPictures get() = listOf(art("space")) + signs.map { url(it.icon) }

internal val Sky.firstPictures get() = listOf(url(panorama)) + listOf("glow", "star_gold", "town_lights_on").map { art(it) }
internal val Sky.laterPictures
    get() = listOf(
        "sun", "moon", "earth", "star_bright", "clock_dial", "telescope_lens", "planet_venus", "planet_mars", "planet_jupiter", "planet_saturn", "shooting_star",
        "milky_way", "town_lights_off", "ship", "caravan", "caravan_camp", "finale_desert", "town_gate"
    ).map { art(it) }

internal val Workshop.firstPictures
    get() = listOf(url(cityScene)) + discoverers.map { art(it.building.art) } +
        listOf("plot", "scaffold", "camel", "boat", "townsfolk_1", "townsfolk_2", "townsfolk_3").map { art(it) }
internal val Workshop.laterPictures
    get() = discoverers.map { art(it.sprite) } + listOf(
        "pinhole_box", "palm_tree", "tower", "patient_1", "patient_2", "patient_3", "patient_4", "habit_1", "habit_2", "habit_3", "habit_4", "balance_scale",
        "library_frame", "book", "brick", "elephant", "water_tank", "float_bowl", "clock_bird", "astrolabe_base", "astrolabe_ring_1", "astrolabe_ring_2", "bright_star",
        "world_map", "traveller", "hill", "glider_body", "glider_wing_left", "glider_wing_right", "glider_tail", "cooling_tube", "jar", "burner", "flask_muddy",
        "city_map", "hospital", "meat_fresh", "meat_spoiled"
    ).map { art(it) }

internal val Body.firstPictures
    get() = listOf(url("scenes/room.webp")) + listOf("marker", "star_gold", "bed_2", "char_boy", "char_boy_skin", "char_girl", "char_girl_skin").map { art(it) }
internal val Body.laterPictures
    get() = listOf(
        "bed_blanket_2", "xray_bubble", "xray_glass", "heart", "lungs", "skeleton_2", "fingerprint_pad", "colour_scene", "sound_bird", "sound_bell", "sound_drum",
        "memory_apple", "memory_ball", "memory_key", "cup", "plate", "food_bread", "food_dates", "food_fruit", "food_water", "moon"
    ).map { art(it) }

internal val TreasureRoom.firstPictures get() = listOf("room", "mushaf", "gem", "gem_gold").map { art(it) }
internal val TreasureRoom.laterPictures
    get() = listOf(
        "cave_hira", "word_iqra", "bright_star", "soft_light", "timeline_path", "shelf_books", "stars", "globe_lights", "scroll", "page_card", "petals_open", "rose",
        "letter_seal", "letter_read", "five_prayers", "night_sky", "lamp", "light_jar", "staff_sparkles"
    ).map { art(it) }

/** Every page's pictures, in reading order */
internal val Book.pagePictures get() = pages.flatMap { listOfNotNull(url(it.art), it.artOpen?.let(::url)) }
