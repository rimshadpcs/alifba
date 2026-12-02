package com.alifba.alifba.presenation.activities.memory

import android.content.Context
import com.alifba.alifba.R
import com.alifba.alifba.presenation.activities.play.PlaySoundPool

/** The memory games' only sound effects, bundled in res/raw and shared by every game. The same four files on iOS. */
internal enum class MemoryEffect(val sound: Int) {
    /** A card turns face up */
    Flip(R.raw.memory_flip),
    /** A match, as the bounce starts */
    Chime(R.raw.memory_chime),
    /** No match, as the two cards start flipping back */
    Whoosh(R.raw.memory_whoosh),
    /** The finish, as the celebration starts */
    Fanfare(R.raw.memory_fanfare)
}

/**
 * Plays [MemoryEffect]s, the memory games' only sounds (no voice), from a SoundPool loaded when the game screen opens and
 * released when it closes (PlaySoundPool). Silent while the game's sound toggle is off ([enabled]) or the app's sound
 * effects are off (SoundEffectManager). iOS: MemorySounds (preloaded AVAudioPlayers).
 */
internal class MemorySounds(context: Context) {
    private val pool = PlaySoundPool(context, MemoryEffect.entries.map { it.sound })

    /** The game's own sound toggle */
    var enabled: Boolean
        get() = pool.enabled
        set(value) { pool.enabled = value }

    fun play(effect: MemoryEffect) = pool.play(effect.sound)

    fun release() = pool.release()
}
