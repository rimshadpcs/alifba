package com.alifba.alifba.presenation.activities.playground

import com.alifba.alifba.presenation.activities.PictureVersions
import android.content.Context
import android.util.Log
import com.alifba.alifba.presenation.activities.books.BookStore
import com.alifba.alifba.presenation.activities.books.SayLine
import com.alifba.alifba.presenation.activities.safari.storageFileUrl
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

// Signs in nature as a playground in the Wonder section, activities/{id} of type "playground", made to
// scripts/content-seed/activities.schema.mjs (playgroundSchema): one living landscape and a tray of tools; each sign
// is found by doing something in the scene (its trigger). Its words and clips are the Signs in nature book's, so its
// clips keep the book's names. iOS: PlaygroundModels.swift.

/** The hub card type that opens it */
const val PLAYGROUND_TYPE = "playground"

/** A recorded clip, relative to the activity's storagePath, and its word timings if made */
data class PlaygroundClip(val audio: String, val words: String?)

data class PlaygroundAyah(val arabic: String, val transliteration: String, val meaning: String, val ref: String)

data class PlaygroundSign(
    val id: String,
    val title: String,
    val text: List<String>,
    val ayah: PlaygroundAyah,
    val lookOutside: String,
    /** push-sky, orbit, sun-arc, rain-field, wind-join, raise, water-three or paint */
    val trigger: String,
    val prompt: String,
    val icon: String,
    /** By clip: title, text, ayahArabic, ayahMeaning, look, prompt */
    val clips: Map<String, PlaygroundClip>
) {
    fun clip(key: String) = clips[key]?.audio
}

data class PlaygroundFinale(
    val text: List<String>,
    val source: String?,
    val say: List<SayLine>,
    val outro: String,
    /** By clip: text, say_{n}_arabic, say_{n}_meaning, outro */
    val clips: Map<String, PlaygroundClip>
)

/** How to play (after the intro, and from the light bulb), and the space view's two lines */
data class PlaygroundGuide(val howTo: List<String>, val space: String, val spaceBack: String, val clips: Map<String, PlaygroundClip>) {
    fun clip(key: String) = clips[key]?.audio
}

data class Playground(
    val id: String,
    val version: Int,
    val premium: Boolean,
    val storagePath: String,
    val title: String,
    val hintAfterSeconds: Int,
    /** The pictures, by the keys of playgroundSchema's art: landscape, skyDome, fieldDry, … toolBrush */
    val art: Map<String, String>,
    val introLines: List<String>,
    val introClip: PlaygroundClip?,
    val signs: List<PlaygroundSign>,
    val finale: PlaygroundFinale,
    val badgeId: String,
    val badgeLabel: String,
    val guide: PlaygroundGuide? = null
) {
    fun url(path: String): String = storageFileUrl(storagePath + path)
    fun art(key: String): String = url(art[key].orEmpty())
    fun sign(trigger: String) = signs.firstOrNull { it.trigger == trigger }

    /** Every clip with word timings: its audio path, and its timings' path */
    val timedClips: Map<String, String>
        get() = (listOfNotNull(introClip) + signs.flatMap { it.clips.values } + finale.clips.values + guide?.clips?.values.orEmpty())
            .mapNotNull { c -> c.words?.let { c.audio to it } }.toMap()

    companion object {
        fun fromFirestore(id: String, data: Map<String, Any?>): Playground? {
            PictureVersions.note(data)
            if (data["type"] != PLAYGROUND_TYPE) return null
            fun str(m: Map<*, *>?, k: String) = m?.get(k) as? String
            fun strs(v: Any?) = (v as? List<*>).orEmpty().filterIsInstance<String>()
            fun clip(v: Any?): PlaygroundClip? = (v as? Map<*, *>)?.let { m -> str(m, "audio")?.let { PlaygroundClip(it, str(m, "words")) } }
            fun clips(v: Any?): Map<String, PlaygroundClip> = (v as? Map<*, *>).orEmpty().mapNotNull { (k, c) -> clip(c)?.let { (k as? String ?: return@mapNotNull null) to it } }.toMap()
            val signs = (data["signs"] as? List<*>).orEmpty().mapNotNull { raw ->
                val m = raw as? Map<*, *> ?: return@mapNotNull null
                val a = m["ayah"] as? Map<*, *>
                PlaygroundSign(
                    id = str(m, "id") ?: return@mapNotNull null, title = str(m, "title").orEmpty(), text = strs(m["text"]),
                    ayah = PlaygroundAyah(str(a, "arabic").orEmpty(), str(a, "transliteration").orEmpty(), str(a, "meaning").orEmpty(), str(a, "ref").orEmpty()),
                    lookOutside = str(m, "lookOutside").orEmpty(), trigger = str(m, "trigger") ?: return@mapNotNull null,
                    prompt = str(m, "prompt").orEmpty(), icon = str(m, "icon").orEmpty(), clips = clips(m["narration"])
                )
            }
            if (signs.isEmpty()) return null
            val f = data["finale"] as? Map<*, *> ?: return null
            val intro = data["intro"] as? Map<*, *>
            val badge = data["badge"] as? Map<*, *>
            return Playground(
                id = id, version = (data["version"] as? Number)?.toInt() ?: 1, premium = data["premium"] == true,
                storagePath = data["storagePath"] as? String ?: return null, title = data["title"] as? String ?: "",
                hintAfterSeconds = (data["hintAfterSeconds"] as? Number)?.toInt() ?: 8,
                art = (data["art"] as? Map<*, *>).orEmpty().mapNotNull { (k, v) -> (k as? String)?.let { key -> (v as? String)?.let { key to it } } }.toMap(),
                introLines = strs(intro?.get("lines")), introClip = clip(intro?.get("narration")),
                signs = signs,
                finale = PlaygroundFinale(
                    text = strs(f["text"]), source = str(f, "source"),
                    say = (f["say"] as? List<*>).orEmpty().mapNotNull { s -> (s as? Map<*, *>)?.let { SayLine(str(it, "arabic").orEmpty(), str(it, "transliteration").orEmpty(), str(it, "meaning").orEmpty()) } },
                    outro = str(f, "outro").orEmpty(), clips = clips(f["narration"])
                ),
                badgeId = str(badge, "id").orEmpty(), badgeLabel = str(badge, "label").orEmpty(),
                guide = (data["guide"] as? Map<*, *>)?.let { g ->
                    PlaygroundGuide(strs(g["howTo"]), str(g, "space").orEmpty(), str(g, "spaceBack").orEmpty(), clips(g["narration"]))
                }
            )
        }
    }
}

/** What the child has done: the signs found, the finale, the badge */
data class PlaygroundProgress(val found: Set<String> = emptySet(), val finaleDone: Boolean = false, val badge: String = "") {
    fun merge(o: PlaygroundProgress) = PlaygroundProgress(found + o.found, finaleDone || o.finaleDone, badge.ifEmpty { o.badge })
}

/**
 * Keeps the progress on this device straight away, and in users/{uid}/activity_progress/{id} (found, finaleDone,
 * badge, updatedAt) when signed in. A child who finished the Signs in nature book (the same id) starts with every
 * sign found and the finale done, the first time only, so starting again sticks.
 */
class PlaygroundStore(context: Context) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("playground_progress", Context.MODE_PRIVATE)
    private val uid: String? get() = FirebaseAuth.getInstance().currentUser?.uid
    private fun key(id: String) = "${uid ?: "signed_out"}/$id"

    /** The intro has been heard on this device */
    fun introSeen(id: String) = prefs.getBoolean("${key(id)}/intro", false)
    fun markIntroSeen(id: String) = prefs.edit().putBoolean("${key(id)}/intro", true).apply()
    fun forgetIntro(id: String) = prefs.edit().remove("${key(id)}/intro").apply()

    private fun local(id: String): PlaygroundProgress = try {
        prefs.getString(key(id), null)?.let { raw ->
            val o = JSONObject(raw)
            val a = o.optJSONArray("found") ?: JSONArray()
            PlaygroundProgress((0 until a.length()).map { a.optString(it) }.toSet(), o.optBoolean("finaleDone"), o.optString("badge"))
        } ?: PlaygroundProgress()
    } catch (e: Exception) {
        PlaygroundProgress()
    }

    suspend fun load(id: String, signIds: List<String>, badgeId: String): PlaygroundProgress {
        var p = local(id)
        var known = prefs.contains(key(id))
        val user = uid
        if (user != null) {
            try {
                val doc = FirebaseFirestore.getInstance().document("users/$user/activity_progress/$id").get().await()
                if (doc.exists()) {
                    known = true
                    p = p.merge(
                        PlaygroundProgress(
                            (doc.get("found") as? List<*>).orEmpty().filterIsInstance<String>().toSet(),
                            doc.getBoolean("finaleDone") == true, doc.getString("badge").orEmpty()
                        )
                    )
                }
            } catch (e: Exception) {
                Log.w("Playground", "Couldn't read the progress of $id", e)
            }
        }
        // Finished as a book: every sign found, the finale done, and the badge (already earned) kept
        if (!known) {
            val book = BookStore(app).load(id)
            if (book.finished) {
                p = PlaygroundProgress(signIds.toSet(), true, if (book.badge == badgeId) badgeId else "")
                save(id, p)
            }
        }
        return p
    }

    suspend fun save(id: String, p: PlaygroundProgress) {
        prefs.edit().putString(key(id), JSONObject().put("found", JSONArray(p.found.sorted())).put("finaleDone", p.finaleDone).put("badge", p.badge).toString()).apply()
        val user = uid ?: return
        try {
            FirebaseFirestore.getInstance().document("users/$user/activity_progress/$id").set(
                mapOf("found" to p.found.sorted(), "finaleDone" to p.finaleDone, "badge" to p.badge, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        } catch (e: Exception) {
            Log.w("Playground", "Couldn't save the progress of $id", e)
        }
    }
}
