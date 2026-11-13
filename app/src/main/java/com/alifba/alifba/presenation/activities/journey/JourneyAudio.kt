package com.alifba.alifba.presenation.activities.journey

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import java.io.File

/**
 * Hook for the journey's recorded audio. Nothing is recorded yet, so today every line is text
 * only. Once a journey's files are downloaded into the cached pack folder, a line's audio plays
 * if its file is there; if it isn't, nothing happens. There is no text-to-speech.
 *
 * The cached pack for a journey is <app files>/<storagePath>, e.g. files/activities/hajj/v1/.
 */
class JourneyAudio(context: Context, storagePath: String) {

    private val packDir = File(context.applicationContext.filesDir, storagePath)
    private var player: MediaPlayer? = null

    /** Plays [fileName] from the cached pack if it exists. Any audio already playing is stopped. */
    fun playIfCached(fileName: String) {
        stop()
        if (fileName.isBlank()) return
        val file = File(packDir, fileName)
        if (!file.isFile) return
        try {
            player = MediaPlayer().apply {
                setDataSource(file.path)
                setOnCompletionListener { stop() }
                prepare()
                start()
            }
        } catch (e: Exception) {
            Log.w("JourneyAudio", "Couldn't play $fileName", e)
            stop()
        }
    }

    fun stop() {
        player?.release()
        player = null
    }
}
