package com.alifba.alifba.presenation.garden

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.pow
import kotlin.random.Random

/**
 * Soft plucks for the garden, made in code. Only the kitten's meow is a recording (assets/garden/garden_meow.wav, the
 * same file as iOS's). They follow the "Button sound" setting. iOS: MyGardenSounds.swift.
 */
object MyGardenSounds {
    /** How high (Hz), when it starts (seconds), how loud */
    class Note(val pitch: Double, val at: Double, val loud: Double)

    private const val RATE = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun play(vararg pitches: Int, every: Double = 0.07, loud: Double = 0.06) = play(pitches.mapIndexed { i, p -> Note(p.toDouble(), i * every, loud) })

    fun play(notes: List<Note>) {
        if (!SoundEffectManager.isSoundEnabled || notes.isEmpty()) return
        scope.launch { send(wave(notes), RATE) }
    }

    private var kitten: Job? = null

    /** One meow at a time, however fast the child taps */
    private fun meow(context: Context) {
        if (!SoundEffectManager.isSoundEnabled || kitten?.isActive == true) return
        kitten = scope.launch {
            val file = try {
                context.assets.open("garden/garden_meow.wav").use { it.readBytes() }
            } catch (_: IOException) {
                return@launch
            }
            send(samples(file), 44100)
        }
    }

    /** The sound itself, after the 44 bytes that say what kind of WAV it is */
    internal fun samples(file: ByteArray): ShortArray =
        ByteBuffer.wrap(file, 44, file.size - 44).slice().order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().let { b -> ShortArray(b.remaining()).also(b::get) }

    private suspend fun send(sound: ShortArray, rate: Int) {
        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(sound.size * 2).build()
        }.getOrNull() ?: return
        try {
            track.write(sound, 0, sound.size)
            track.play()
            delay(sound.size * 1000L / rate + 120)
        } catch (_: IllegalStateException) {
            // No free audio track: this pluck is skipped
        } finally {
            track.release()
        }
    }

    fun gift() = play(523, 659, 784, 1047, every = 0.09)

    fun rain() = play(List(16) { Note(Random.nextDouble(1200.0, 2100.0), Random.nextDouble(0.1, 2.3), 0.014) } +
        listOf(392, 494, 587, 784).mapIndexed { i, p -> Note(p.toDouble(), 1.3 + i * 0.16, 0.06) })

    fun hello(kind: String, context: Context) = when (kind) {
        "balloon" -> play(392, 523, 659, 784, every = 0.12)
        "kitten" -> meow(context)
        "ducks" -> play(listOf(Note(311.0, 0.0, 0.09), Note(262.0, 0.1, 0.09), Note(622.0, 0.3, 0.05), Note(660.0, 0.4, 0.05)))
        "frog" -> play(listOf(Note(170.0, 0.0, 0.12), Note(215.0, 0.09, 0.12), Note(170.0, 0.24, 0.1), Note(215.0, 0.33, 0.1)))
        "koi", "koi2" -> play(523, 784)
        "squirrel", "squirrel2", "rabbit" -> play(988, 1319, 1175)
        "treehouse" -> play(440, 554, 659, 554, every = 0.13)
        "cabin" -> play(392, 523, 659, every = 0.1)
        "hive", "honey" -> play(220, 247, every = 0.1)
        "fountain", "well", "birdbath", "basin", "jug" -> play(784, 988, 1175)
        "dandelion" -> play(698, 880, 1047, 1319, loud = 0.045)
        else -> play(659, 880)
    }

    private fun wave(notes: List<Note>): ShortArray {
        val sound = DoubleArray(((notes.maxOf { it.at } + 0.5) * RATE).toInt())
        for (n in notes) {
            val start = (n.at * RATE).toInt()
            for (i in 0 until (0.45 * RATE).toInt()) {
                if (start + i >= sound.size) break
                val t = i.toDouble() / RATE
                val fade = if (t < 0.012) t / 0.012 else 0.0016.pow((t - 0.012) / 0.39)
                sound[start + i] += (4 * abs(t * n.pitch % 1 - 0.5) - 1) * fade * n.loud * 3
            }
        }
        return ShortArray(sound.size) { (sound[it].coerceIn(-1.0, 1.0) * 32000).toInt().toShort() }
    }
}
