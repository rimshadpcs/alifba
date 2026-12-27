package com.alifba.alifba.presenation.activities.body

import com.alifba.alifba.presenation.activities.PictureVersions
import android.content.Context
import android.util.Log
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.alifba.alifba.presenation.activities.safari.storageFileUrl
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

// My amazing body, in the Wonder section: activities/{id} of type "body", made to
// scripts/content-seed/activities.schema.mjs (bodySchema). The child's chosen explorer (a boy or a girl, in the skin
// tone they pick) stands in a bright room with a marker at each of nine parts; tapping one plays its interaction (organs
// and bones only ever inside a round x-ray bubble or the x-ray glass, over the clothes), then its card opens and the
// marker turns into a small gold star. Once every part is found: the finale's lines, its ayah, the words to say, the
// outro, the badge. Progress (the explorer too) is kept by BodyStore. iOS: BodyModels.swift.

/** The hub card type that opens it */
const val BODY_TYPE = "body"

/** A recorded clip, relative to the activity's storagePath, and its word timings if made */
data class BodyClip(val audio: String, val words: String?)

/** An ayah (or the finale's words to say, with no ref) and where it's from */
data class BodyAyah(val arabic: String, val transliteration: String, val meaning: String, val ref: String)

/**
 * What the child does to find a part: [type] is rhythm, breathe, fingerprint, colours, where-sound, memory, xray, plate
 * or night; the other fields are the ones that type uses (see bodyInteraction in the schema).
 */
data class BodyInteraction(
    val type: String,
    val prompt: String,
    /** rhythm: taps to make */
    val beats: Int = 0,
    /** breathe: breaths to take */
    val cycles: Int = 0,
    /** fingerprint: said big once the print is whole */
    val doneLine: String = "",
    /** colours: how many different ones to find, and the ones that can be tapped */
    val count: Int = 0,
    val colours: List<String> = emptyList(),
    /** where-sound: how many sounds */
    val rounds: Int = 0,
    /** memory: how many things to remember */
    val memoryItems: Int = 0,
    /** plate: the foods and the drink on the tray, and what's said when the plate is too full */
    val plateItems: List<String> = emptyList(),
    val fullLine: String = ""
)

data class BodyPart(
    val id: String,
    val order: Int,
    /** Where its marker sits on the explorer: one of BODY_SPOTS' keys */
    val spot: String,
    val title: String,
    val text: List<String>,
    val ayah: BodyAyah?,
    val interaction: BodyInteraction,
    val tryNow: String,
    /** By clip: title, text, prompt, ayahArabic, ayahMeaning, try, done, full, colour_{name} */
    val clips: Map<String, BodyClip>
) {
    fun clip(key: String) = clips[key]?.audio
}

/** The explorers to choose from, the skin tones, and what's said while choosing (clips kind, skin) */
data class BodyCharacterSetup(
    val choose: List<String>,
    val skinTones: List<String>,
    val kindLine: String,
    val skinLine: String,
    val clips: Map<String, BodyClip>
) {
    fun clip(key: String) = clips[key]?.audio
    /** The tone the explorers are shown in before one is picked */
    val defaultTone: String get() = skinTones.getOrNull(2) ?: skinTones.firstOrNull() ?: "#D9A06F"
}

data class BodyFinale(
    val lines: List<String>,
    val ayah: BodyAyah,
    val say: BodyAyah,
    val outro: String,
    /** By clip: text, ayahArabic, ayahMeaning, sayArabic, sayMeaning, outro */
    val clips: Map<String, BodyClip>
) {
    fun clip(key: String) = clips[key]?.audio
}

data class Body(
    val id: String,
    val version: Int,
    val premium: Boolean,
    val storagePath: String,
    val title: String,
    val hintAfterSeconds: Int,
    val introLines: List<String>,
    val introAyah: BodyAyah?,
    /** By clip: text, ayahArabic, ayahMeaning */
    val introClips: Map<String, BodyClip>,
    val character: BodyCharacterSetup,
    /** In their order */
    val parts: List<BodyPart>,
    val finale: BodyFinale,
    val badgeId: String,
    val badgeLabel: String
) {
    fun url(path: String): String = storageFileUrl(storagePath + path)
    /** One of the body's pictures, by its name (art/{name}.webp) */
    fun art(name: String): String = url("art/$name.webp")
    fun part(id: String) = parts.firstOrNull { it.id == id }
    fun introClip(key: String) = introClips[key]?.audio

    /** Every clip with word timings: its audio path, and its timings' path */
    val timedClips: Map<String, String>
        get() = (introClips.values + character.clips.values + parts.flatMap { it.clips.values } + finale.clips.values)
            .mapNotNull { c -> c.words?.let { c.audio to it } }.toMap()

    companion object {
        fun fromFirestore(id: String, data: Map<String, Any?>): Body? {
            PictureVersions.note(data)
            if (data["type"] != BODY_TYPE) return null
            fun str(m: Map<*, *>?, k: String) = m?.get(k) as? String
            fun int(m: Map<*, *>?, k: String) = (m?.get(k) as? Number)?.toInt()
            fun strs(v: Any?) = (v as? List<*>).orEmpty().filterIsInstance<String>()
            fun maps(v: Any?) = (v as? List<*>).orEmpty().filterIsInstance<Map<*, *>>()
            fun clip(v: Any?): BodyClip? = (v as? Map<*, *>)?.let { m -> str(m, "audio")?.let { BodyClip(it, str(m, "words")) } }
            fun clips(v: Any?): Map<String, BodyClip> = (v as? Map<*, *>).orEmpty().mapNotNull { (k, c) -> clip(c)?.let { (k as? String ?: return@mapNotNull null) to it } }.toMap()
            fun ayah(v: Any?): BodyAyah? = (v as? Map<*, *>)?.let { BodyAyah(str(it, "arabic").orEmpty(), str(it, "transliteration").orEmpty(), str(it, "meaning").orEmpty(), str(it, "ref").orEmpty()) }
            val parts = maps(data["parts"]).mapNotNull { m ->
                val x = m["interaction"] as? Map<*, *> ?: return@mapNotNull null
                BodyPart(
                    id = str(m, "id") ?: return@mapNotNull null, order = int(m, "order") ?: 0, spot = str(m, "spot").orEmpty(),
                    title = str(m, "title").orEmpty(), text = strs(m["text"]), ayah = ayah(m["ayah"]),
                    interaction = BodyInteraction(
                        type = str(x, "type") ?: return@mapNotNull null, prompt = str(x, "prompt").orEmpty(),
                        beats = int(x, "beats") ?: 0, cycles = int(x, "cycles") ?: 0, doneLine = str(x, "doneLine").orEmpty(),
                        count = int(x, "count") ?: 0, colours = strs(x["colours"]), rounds = int(x, "rounds") ?: 0,
                        // "items" is a number for memory and a list for the plate
                        memoryItems = int(x, "items") ?: 0, plateItems = strs(x["items"]), fullLine = str(x, "fullLine").orEmpty()
                    ),
                    tryNow = str(m, "tryNow").orEmpty(),
                    clips = clips(m["narration"])
                )
            }.sortedBy { it.order }
            if (parts.isEmpty()) return null
            val f = data["finale"] as? Map<*, *> ?: return null
            val intro = data["intro"] as? Map<*, *>
            val c = data["character"] as? Map<*, *>
            val lines = c?.get("lines") as? Map<*, *>
            val badge = data["badge"] as? Map<*, *>
            val tones = strs(c?.get("skinTones")).filter { parseTone(it) != null }
            return Body(
                id = id, version = (data["version"] as? Number)?.toInt() ?: 1, premium = data["premium"] == true,
                storagePath = data["storagePath"] as? String ?: return null, title = data["title"] as? String ?: "",
                hintAfterSeconds = (data["hintAfterSeconds"] as? Number)?.toInt() ?: 8,
                introLines = strs(intro?.get("lines")), introAyah = ayah(intro?.get("ayah")), introClips = clips(intro?.get("narration")),
                character = BodyCharacterSetup(
                    choose = strs(c?.get("choose")).filter { it == "boy" || it == "girl" }.ifEmpty { listOf("boy", "girl") },
                    skinTones = tones.ifEmpty { listOf("#F9DCC4", "#F1C29B", "#D9A06F", "#B5784A", "#8A5634", "#5E3A24") },
                    kindLine = str(lines, "kind").orEmpty(), skinLine = str(lines, "skin").orEmpty(),
                    clips = clips(c?.get("narration"))
                ),
                parts = parts,
                finale = BodyFinale(
                    lines = strs(f["lines"]), ayah = ayah(f["ayah"]) ?: return null, say = ayah(f["say"]) ?: return null,
                    outro = str(f, "outro").orEmpty(), clips = clips(f["narration"])
                ),
                badgeId = str(badge, "id").orEmpty(), badgeLabel = str(badge, "label").orEmpty()
            )
        }
    }
}

/** A "#RRGGBB" skin tone as a colour; null if it isn't one */
internal fun parseTone(hex: String): Color? {
    if (!Regex("^#[0-9A-Fa-f]{6}$").matches(hex)) return null
    return Color(0xFF000000 or hex.substring(1).toLong(16))
}

/**
 * Where each part's marker sits, as shares of the explorer's box ((0, 0) its top-left). "whole" (sleep) sits off to the
 * side, by the explorer's head.
 */
internal val BODY_SPOTS = mapOf(
    "head" to Offset(0.5f, 0.05f),
    "eyes" to Offset(0.5f, 0.165f),
    "ears" to Offset(0.30f, 0.18f),
    "chest" to Offset(0.42f, 0.36f),
    "chest-left" to Offset(0.60f, 0.36f),
    "hand" to Offset(0.14f, 0.56f),
    "tummy" to Offset(0.5f, 0.50f),
    "body" to Offset(0.5f, 0.72f),
    "whole" to Offset(0.92f, 0.10f)
)

/** The explorer the child chose: "boy" or "girl", and a "#RRGGBB" skin tone */
data class BodyCharacter(val kind: String, val skinTone: String)

/** What the child has done: their explorer, the parts found, the finale, the badge */
data class BodyProgress(
    val character: BodyCharacter? = null,
    val found: Set<String> = emptySet(),
    val finaleDone: Boolean = false,
    val badge: String = ""
) {
    fun merge(o: BodyProgress) = BodyProgress(character ?: o.character, found + o.found, finaleDone || o.finaleDone, badge.ifEmpty { o.badge })
}

/**
 * Keeps the progress on this device straight away, and in users/{uid}/activity_progress/{id} ({ character: { kind,
 * skinTone }, found, finaleDone, badge, updatedAt }) when signed in. Saving always writes the whole doc, the explorer
 * included. Whether the intro has been heard is kept on this device only. Modelled on PlaygroundStore.
 */
class BodyStore(context: Context) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("body_progress", Context.MODE_PRIVATE)
    private val uid: String? get() = FirebaseAuth.getInstance().currentUser?.uid
    private fun key(id: String) = "${uid ?: "signed_out"}/$id"

    /** The intro has been heard on this device */
    fun introSeen(id: String) = prefs.getBoolean("${key(id)}/intro", false)
    fun markIntroSeen(id: String) = prefs.edit().putBoolean("${key(id)}/intro", true).apply()

    private fun character(kind: String?, tone: String?): BodyCharacter? {
        if (kind != "boy" && kind != "girl") return null
        val t = tone?.takeIf { parseTone(it) != null } ?: return null
        return BodyCharacter(kind, t)
    }

    private fun local(id: String): BodyProgress = try {
        prefs.getString(key(id), null)?.let { raw ->
            val o = JSONObject(raw)
            val a = o.optJSONArray("found") ?: JSONArray()
            val c = o.optJSONObject("character")
            BodyProgress(
                character(c?.optString("kind"), c?.optString("skinTone")),
                (0 until a.length()).map { a.optString(it) }.toSet(), o.optBoolean("finaleDone"), o.optString("badge")
            )
        } ?: BodyProgress()
    } catch (e: Exception) {
        BodyProgress()
    }

    suspend fun load(id: String): BodyProgress {
        var p = local(id)
        val user = uid ?: return p
        try {
            val doc = FirebaseFirestore.getInstance().document("users/$user/activity_progress/$id").get().await()
            if (doc.exists()) {
                val c = doc.get("character") as? Map<*, *>
                p = p.merge(
                    BodyProgress(
                        character(c?.get("kind") as? String, c?.get("skinTone") as? String),
                        (doc.get("found") as? List<*>).orEmpty().filterIsInstance<String>().toSet(),
                        doc.getBoolean("finaleDone") == true, doc.getString("badge").orEmpty()
                    )
                )
            }
        } catch (e: Exception) {
            Log.w("Body", "Couldn't read the progress of $id", e)
        }
        return p
    }

    suspend fun save(id: String, p: BodyProgress) {
        val o = JSONObject().put("found", JSONArray(p.found.sorted())).put("finaleDone", p.finaleDone).put("badge", p.badge)
        p.character?.let { o.put("character", JSONObject().put("kind", it.kind).put("skinTone", it.skinTone)) }
        prefs.edit().putString(key(id), o.toString()).apply()
        val user = uid ?: return
        try {
            val doc = buildMap<String, Any> {
                p.character?.let { put("character", mapOf("kind" to it.kind, "skinTone" to it.skinTone)) }
                put("found", p.found.sorted())
                put("finaleDone", p.finaleDone)
                put("badge", p.badge)
                put("updatedAt", FieldValue.serverTimestamp())
            }
            FirebaseFirestore.getInstance().document("users/$user/activity_progress/$id").set(doc).await()
        } catch (e: Exception) {
            Log.w("Body", "Couldn't save the progress of $id", e)
        }
    }
}

/** The words on the body's own buttons and labels. The same on iOS. */
internal object BodyCopy {
    fun found(n: Int, of: Int) = "$n / $of wonders"
    const val MY_WONDERS = "My wonders"
    const val ADD = "Add to my wonders"
    const val CLOSE = "Close"
    const val NEXT = "Next"
    const val CHOOSE = "Choose your explorer"
    const val LETS_GO = "Let's go!"
    const val BREATHE_IN = "Breathe in"
    const val BREATHE_OUT = "Breathe out"
    const val LOOK = "Look!"
    const val WHERE = "Where is it?"
    const val FOOD = "Food"
    const val DRINK = "Drink"
    const val AIR = "Air"
    const val SAY_DUA = "Say the dua"
    const val DONE = "Done"
    const val TRY = "Try it now"
    const val RESTART_BODY = "All the wonders will hide again, and you'll choose your explorer again. Your badge is safe."
}
