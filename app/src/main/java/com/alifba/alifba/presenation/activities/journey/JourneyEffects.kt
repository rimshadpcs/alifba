package com.alifba.alifba.presenation.activities.journey

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.alifba.alifba.R
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlin.math.cos
import kotlin.math.sin

// What each action looks and sounds like: the sound, the little burst of bits where it happens,
// and what the tool itself does (scissors snip, clippers squeeze, a jug tips). iOS has the same
// effects, tables and timings in JourneyEffects.swift. The sounds are made by
// scripts/make-journey-sounds.py; to use recordings instead, replace the files of the same names.

/** One kind of action. [sound] is the file in res/raw; null for the app's own button click. */
enum class JourneyEffect(val sound: Int?) {
    /** The plain "that worked" for anything without a sound of its own: the app's usual click */
    Click(null),
    /** Scissors cutting hair */
    Snip(R.raw.journey_snip),
    /** Nail clippers */
    Clip(R.raw.journey_clip),
    /** Water poured or drunk */
    Pour(R.raw.journey_pour),
    /** A pebble dropped in the pouch */
    Clink(R.raw.journey_clink),
    /** A pebble hitting a pillar */
    Knock(R.raw.journey_knock),
    /** Cloth put on */
    Cloth(R.raw.journey_cloth),
    /** Not this one: a soft, low sound, never harsh */
    Thud(R.raw.journey_thud),
    /** A dua going up */
    Sparkle(R.raw.journey_sparkle),
    /** The stamp pressed */
    Stamp(R.raw.journey_stamp),
    /** A glowing spot in the scene opened: a starry twinkle */
    Twinkle(R.raw.journey_twinkle),
    /** One footstep, while walking between Safa and Marwah */
    Footstep(R.raw.journey_footstep),
    /** A book's page turning: a soft paper swoosh */
    Page(R.raw.journey_page),
    /** An area of a colouring page filled: a bright sparkle */
    Fill(R.raw.colouring_fill)
}

/** The effect for carrying or wearing the sprite called [sprite]. */
internal fun effectFor(sprite: String): JourneyEffect = when {
    sprite == "scissors" -> JourneyEffect.Snip
    sprite == "nail_clippers" -> JourneyEffect.Clip
    sprite == "water_jug" || sprite == "zamzam_cup" -> JourneyEffect.Pour
    sprite == "pebble" -> JourneyEffect.Clink
    sprite == "rock" -> JourneyEffect.Thud
    sprite in setOf("izar", "rida", "long_dress", "headscarf") -> JourneyEffect.Cloth
    sprite.startsWith("dua_") -> JourneyEffect.Sparkle
    else -> JourneyEffect.Click
}

/** Plays the effects' sounds. Follows the app's sound setting. */
internal object JourneySounds {
    private var pool: SoundPool? = null
    private val ids = mutableMapOf<JourneyEffect, Int>()

    /** Loads every sound, so the first one doesn't play late. Safe to call again. */
    fun load(context: Context) {
        SpriteImages.init(context)
        if (pool != null) return
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val made = SoundPool.Builder().setMaxStreams(3).setAudioAttributes(attributes).build()
        JourneyEffect.entries.forEach { effect -> effect.sound?.let { ids[effect] = made.load(context.applicationContext, it, 1) } }
        pool = made
    }

    /** [pitch] is the playback speed: 1 as recorded, a little under or over to vary a repeated sound. */
    fun play(effect: JourneyEffect, pitch: Float = 1f) {
        // The click is the app's own, with its own tap
        if (effect == JourneyEffect.Click) return SoundEffectManager.playClickSound()
        if (!SoundEffectManager.isSoundEnabled) return
        val id = ids[effect] ?: return
        pool?.play(id, 0.8f, 0.8f, 1, 0, pitch)
    }

    private var cheer: android.media.MediaPlayer? = null

    /**
     * The cheer played when a stamp is earned: the same one the app plays for a new badge
     * (res/raw/yay.mp3). It is too long for the sound pool, so it has a player of its own.
     */
    fun playCheer(context: Context) {
        if (!SoundEffectManager.isSoundEnabled) return
        try {
            cheer?.release()
            cheer = android.media.MediaPlayer.create(context.applicationContext, R.raw.yay)?.apply {
                setOnCompletionListener { it.release(); if (cheer === it) cheer = null }
                start()
            }
        } catch (e: Exception) {
            // No cheer is not worth interrupting the stamp for
        }
    }

    private var lastFootstep = 0L
    private var leftFoot = false

    /**
     * One footstep of a walk: left and right feet sound slightly different, and steps are never
     * closer together than [FOOTSTEP_GAP_MS] (or [FOOTSTEP_HURRY_GAP_MS] when [hurrying] between
     * the green lights), however fast the finger moves.
     */
    fun footstep(hurrying: Boolean = false) {
        val now = android.os.SystemClock.uptimeMillis()
        if (now - lastFootstep < (if (hurrying) FOOTSTEP_HURRY_GAP_MS else FOOTSTEP_GAP_MS)) return
        lastFootstep = now
        leftFoot = !leftFoot
        play(JourneyEffect.Footstep, if (leftFoot) FOOTSTEP_LOW else FOOTSTEP_HIGH)
    }
}

/** Least time between two footsteps, and the two feet's pitches. The same on iOS. */
internal const val FOOTSTEP_GAP_MS = 170L
internal const val FOOTSTEP_HURRY_GAP_MS = 105L
internal const val FOOTSTEP_LOW = 0.92f
internal const val FOOTSTEP_HIGH = 1.06f

/** How long a burst lasts */
internal const val BURST_MS = 600

/** One flying bit of a burst. [angle] in degrees (0 right, -90 up); [reach] and [size] in dp. */
private class Bit(val angle: Float, val reach: Float, val size: Float, val colour: Color, val stroke: Boolean = false)

/** The bits of an effect, how fast they fall (dp; negative rises), and whether a ring spreads out. */
private class Burst(val bits: List<Bit>, val fall: Float, val ring: Color? = null)

private val water = Color(0xFF4A7FE0)
private val waterLight = Color(0xFF7FA6EE)
private val hair = Color(0xFF1F2A44)
private val stone = Color(0xFF9A958C)
private val pebble = Color(0xFFA99A8A)
private val gold = Color(0xFFE8B33A)
private val steel = Color(0xFFD5D9E0)

private val bursts: Map<JourneyEffect, Burst> = mapOf(
    // Drops fly up and out, then fall; a ripple spreads
    JourneyEffect.Pour to Burst(
        listOf(-150f, -130f, -110f, -90f, -70f, -50f, -30f).mapIndexed { i, a -> Bit(a, 46f, 7f, if (i % 2 == 0) water else waterLight) },
        fall = 70f, ring = waterLight
    ),
    // Snippets of hair drift down
    JourneyEffect.Snip to Burst(listOf(-160f, -120f, -90f, -60f, -20f).map { Bit(it, 26f, 9f, hair, stroke = true) }, fall = 80f),
    // Three little nail clippings
    JourneyEffect.Clip to Burst(listOf(-140f, -90f, -40f).map { Bit(it, 30f, 6f, steel, stroke = true) }, fall = 70f),
    // A puff of dust from the pouch
    JourneyEffect.Clink to Burst(listOf(-135f, -100f, -80f, -45f).map { Bit(it, 24f, 4f, pebble) }, fall = 40f),
    // Chips off the pillar
    JourneyEffect.Knock to Burst(listOf(-170f, -130f, -100f, -80f, -50f, -10f).map { Bit(it, 40f, 5f, stone) }, fall = 80f),
    // Sparkles that rise
    JourneyEffect.Sparkle to Burst(listOf(0f, 60f, 120f, 180f, 240f, 300f).map { Bit(it, 34f, 5f, gold) }, fall = -30f),
    // A soft white swish
    JourneyEffect.Cloth to Burst(emptyList(), fall = 0f, ring = Color.White),
    JourneyEffect.Click to Burst(emptyList(), fall = 0f, ring = Color.White)
)

/**
 * The burst of [effect] at ([x], [y]). It plays once each time [play] changes; [play] 0 shows
 * nothing. Purely for show: it takes no touches and changes nothing.
 */
@Composable
internal fun BoxScope.EffectBurst(effect: JourneyEffect, x: Dp, y: Dp, play: Int) {
    val burst = bursts[effect] ?: return
    val t = remember { Animatable(1f) }
    LaunchedEffect(play) {
        if (play == 0) return@LaunchedEffect
        t.snapTo(0f)
        t.animateTo(1f, tween(BURST_MS, easing = LinearEasing))
    }
    val now = t.value
    if (now >= 1f) return
    Canvas(Modifier.fillMaxSize()) {
        val centre = Offset(x.toPx(), y.toPx())
        // Bits fly out quickly and slow down, falling (or rising) all the while
        val out = 1f - (1f - now) * (1f - now)
        val alpha = 1f - now * now
        burst.ring?.let { drawCircle(it.copy(alpha = 0.7f * (1f - now)), (14 + 34 * out).dp.toPx(), centre, style = Stroke(4.dp.toPx())) }
        burst.bits.forEach { bit ->
            val a = Math.toRadians(bit.angle.toDouble())
            val p = Offset(
                centre.x + (cos(a) * bit.reach * out).toFloat().dp.toPx(),
                centre.y + (sin(a) * bit.reach * out).toFloat().dp.toPx() + (burst.fall * now * now).dp.toPx()
            )
            if (bit.stroke) {
                // A short curved-looking sliver, turned along its flight
                val half = Offset((cos(a + 1.2) * bit.size / 2).toFloat().dp.toPx(), (sin(a + 1.2) * bit.size / 2).toFloat().dp.toPx())
                drawLine(bit.colour.copy(alpha = alpha), p - half, p + half, strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round)
            } else {
                drawCircle(bit.colour.copy(alpha = alpha), (bit.size / 2 * (1f - 0.4f * now)).dp.toPx(), p)
            }
        }
    }
}
