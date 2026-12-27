package com.alifba.alifba.presenation.activities.journey

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL
import kotlin.coroutines.resume

/**
 * Plays the journey's recorded narration. A clip is fetched from Storage the first time it is
 * needed and kept on the device, so it plays straight away after that and works offline.
 *
 * Clips are kept in <app files>/<storagePath>audio-v<version>/, one folder per content version:
 * a clip that is recorded again keeps its name, so a new version starts with an empty folder
 * rather than playing the old recording. Older versions' folders are deleted.
 *
 * Follows the app's sound setting. If a clip can't be fetched or played, nothing happens: the
 * text is on screen either way.
 */
class JourneyAudio(
    context: Context,
    private val scope: CoroutineScope,
    storagePath: String,
    version: Int,
    /** Download address of a file given relative to the journey's storage path */
    private val urlOf: (String) -> String
) {
    private val root = File(context.applicationContext.filesDir, storagePath)
    private val cache = File(root, "audio-v$version")
    private var player: MediaPlayer? = null
    private var job: Job? = null

    init {
        scope.launch(Dispatchers.IO) {
            root.listFiles { f -> f.isDirectory && f.name.startsWith("audio-v") && f != cache }?.forEach { it.deleteRecursively() }
        }
    }

    /** Whether something is being said, from the moment it is asked for until its last clip is over */
    val isBusy get() = job?.isActive == true

    /** Called once when the first clips of the current sequence are over, however that happens */
    private var onMark: (() -> Unit)? = null

    private fun reachMark() {
        val mark = onMark
        onMark = null
        mark?.invoke()
    }

    /**
     * Plays [paths] one after another, replacing anything already playing. [onFirstDone], if
     * given, is called once the first [first] clips are over: when they have finished playing,
     * or straight away if they can't play (sound off, nothing to play) or are cut short.
     */
    fun play(paths: List<String>, first: Int = 0, onFirstDone: (() -> Unit)? = null) {
        stop()
        val clips = paths.filter { it.isNotBlank() }
        onMark = onFirstDone
        if (clips.isEmpty() || !SoundEffectManager.isSoundEnabled) return reachMark()
        job = scope.launch {
            clips.forEachIndexed { i, path ->
                if (i == first) reachMark()
                fetch(path)?.let {
                    playing = path
                    playToEnd(it)
                    playing = null
                }
            }
            reachMark()
        }
    }

    /** The clip playing now, as given to [play] */
    private var playing: String? = null

    /**
     * The clip playing now and how far through it is, 0 to 1; null when nothing is playing. A card uses it to light
     * up the sentence being read.
     */
    fun progress(): Pair<String, Float>? {
        val p = player ?: return null
        val path = playing ?: return null
        return runCatching { if (p.isPlaying && p.duration > 0) path to (p.currentPosition.toFloat() / p.duration).coerceIn(0f, 1f) else null }.getOrNull()
    }

    fun play(path: String) = play(listOf(path))

    /** The clip playing now and how far into it, in seconds; null when nothing is playing. A book lights up each word with it. */
    fun seconds(): Pair<String, Float>? {
        val p = player ?: return null
        val path = playing ?: return null
        return runCatching { if (p.isPlaying) path to p.currentPosition / 1000f else null }.getOrNull()
    }

    /** A file kept beside the clips (a clip's word timings), downloading it first if needed; null if it can't be had */
    suspend fun file(path: String): File? = fetch(path)

    /** Fetches clips ahead of time, so they are ready when their lines come up. */
    fun prefetch(paths: Collection<String>) {
        scope.launch { paths.filter { it.isNotBlank() }.forEach { fetch(it) } }
    }

    fun stop() {
        job?.cancel()
        job = null
        playing = null
        reachMark()
        player?.release()
        player = null
    }

    /** The clip's file on the device, downloading it first if needed. Null if it can't be had. */
    private suspend fun fetch(path: String): File? = withContext(Dispatchers.IO) {
        val file = File(cache, path.substringAfterLast('/'))
        if (file.isFile && file.length() > 0) return@withContext file
        try {
            cache.mkdirs()
            val part = File(cache, file.name + ".part")
            URL(urlOf(path)).openStream().use { input -> part.outputStream().use { input.copyTo(it) } }
            if (part.renameTo(file)) file else null
        } catch (e: Exception) {
            Log.w("JourneyAudio", "Couldn't fetch $path", e)
            null
        }
    }

    private suspend fun playToEnd(file: File) = suspendCancellableCoroutine { done ->
        try {
            val p = MediaPlayer()
            player = p
            p.setDataSource(file.path)
            p.setOnCompletionListener { if (done.isActive) done.resume(Unit) }
            p.setOnErrorListener { _, _, _ -> if (done.isActive) done.resume(Unit); true }
            p.prepare()
            p.start()
            done.invokeOnCancellation { runCatching { p.release() } }
        } catch (e: Exception) {
            Log.w("JourneyAudio", "Couldn't play ${file.name}", e)
            if (done.isActive) done.resume(Unit)
        }
    }
}
