package com.alifba.alifba.presenation.activities.workshop

import com.alifba.alifba.presenation.activities.PictureVersions
import android.content.Context
import android.util.Log
import com.alifba.alifba.presenation.activities.safari.storageFileUrl
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

// Muslim discoverers, the Wonder section's workshop: activities/{id} of type "workshop", made to
// scripts/content-seed/activities.schema.mjs (workshopSchema). One long city street by a river, panned by hand; each
// discoverer stands by their empty plot. Tapping it zooms into their mini-game; once won, their building rises and
// their card opens. Finished buildings come alive, and townsfolk and boats fill the city. Once every building stands,
// the night tour: each name is dragged onto what they built and its lanterns light; then the badge. Progress is kept
// as a playground's is, with its own fields (WorkshopStore: done, finaleDone, badge). iOS: WorkshopModels.swift.

/** The hub card type that opens it */
const val WORKSHOP_TYPE = "workshop"

/** A recorded clip, relative to the activity's storagePath, and its word timings if made */
data class WorkshopClip(val audio: String, val words: String?)

/** A weight on the balance: its label ("?" for the mystery one) and what it weighs */
data class WorkshopWeight(val label: String, val value: Int)

/** One stage of a build: [count] of [item] onto the [target] */
data class WorkshopStage(val item: String, val count: Int, val target: String)

/** A patient's problem and the habit that helps */
data class WorkshopHabit(val problem: String, val habit: String)

/**
 * The bench's mini-game: [type] is pinhole, balance, build, assemble, rotate, route, glider, distill, site-test,
 * doctor-match or tusi-spin; the other fields are the ones that type uses (see workshopInteraction in the schema).
 */
data class WorkshopInteraction(
    val type: String,
    val prompt: String,
    /** pinhole: the thing seen through the hole */
    val objectName: String = "",
    val result: String = "",
    /** assemble: the parts from the bottom up; glider: the two wings */
    val parts: List<String> = emptyList(),
    /** glider: the tail */
    val fix: String = "",
    val stages: List<WorkshopStage> = emptyList(),
    val stops: List<String> = emptyList(),
    val countTo: Int = 0,
    val unit: String = "",
    val left: List<WorkshopWeight> = emptyList(),
    val rightStart: List<WorkshopWeight> = emptyList(),
    val weights: List<Int> = emptyList(),
    val answer: Int = 0,
    val start: String = "",
    val spots: List<String> = emptyList(),
    val best: String = "",
    val pairs: List<WorkshopHabit> = emptyList(),
    val rings: Int = 0,
    val target: String = ""
)

data class WorkshopTry(val title: String, val steps: List<String>, val safety: String)

/** What a discoverer builds: its name, its picture, where along the street (0 to 1), what it does once built
 * (beam, clock-bird, glider, students, caravan, windows, steam, flag, herbs, dome or astrolabe), and the night tour's
 * question for it */
data class WorkshopBuilding(val name: String, val art: String, val x: Float, val life: String, val ask: String)

data class WorkshopDiscoverer(
    val id: String,
    val order: Int,
    val name: String,
    val nameAr: String,
    val place: String,
    val years: String,
    /** The discoverer's picture (art/{sprite}.webp) */
    val sprite: String,
    val look: String,
    val building: WorkshopBuilding,
    val interaction: WorkshopInteraction,
    val story: List<String>,
    val todayWeUse: String,
    val tryAtHome: WorkshopTry,
    /** By clip: prompt, story, today, tryTitle, trySteps, trySafety, ask */
    val clips: Map<String, WorkshopClip>
) {
    fun clip(key: String) = clips[key]?.audio
}

/** The night tour, once every building stands: its prompt and outro, and their clips (prompt, outro) */
data class WorkshopFinale(val prompt: String, val outro: String, val clips: Map<String, WorkshopClip>)

data class Workshop(
    val id: String,
    val version: Int,
    val premium: Boolean,
    val storagePath: String,
    val title: String,
    val hintAfterSeconds: Int,
    val introLines: List<String>,
    val introClip: WorkshopClip?,
    val badgeId: String,
    val badgeLabel: String,
    /** The street's picture, relative to the storagePath, and how many times wider than tall it is */
    val cityScene: String,
    val cityAspect: Float,
    val finale: WorkshopFinale,
    /** In their order */
    val discoverers: List<WorkshopDiscoverer>
) {
    fun url(path: String): String = storageFileUrl(storagePath + path)
    /** One of the workshop's pictures, by its name (art/{name}.webp) */
    fun art(name: String): String = url("art/$name.webp")
    fun discoverer(id: String) = discoverers.firstOrNull { it.id == id }

    /** Every clip with word timings: its audio path, and its timings' path */
    val timedClips: Map<String, String>
        get() = (listOfNotNull(introClip) + discoverers.flatMap { it.clips.values } + finale.clips.values)
            .mapNotNull { c -> c.words?.let { c.audio to it } }.toMap()

    companion object {
        fun fromFirestore(id: String, data: Map<String, Any?>): Workshop? {
            PictureVersions.note(data)
            if (data["type"] != WORKSHOP_TYPE) return null
            fun str(m: Map<*, *>?, k: String) = m?.get(k) as? String
            fun int(m: Map<*, *>?, k: String) = (m?.get(k) as? Number)?.toInt()
            fun strs(v: Any?) = (v as? List<*>).orEmpty().filterIsInstance<String>()
            fun maps(v: Any?) = (v as? List<*>).orEmpty().filterIsInstance<Map<*, *>>()
            fun clip(v: Any?): WorkshopClip? = (v as? Map<*, *>)?.let { m -> str(m, "audio")?.let { WorkshopClip(it, str(m, "words")) } }
            fun clips(v: Any?): Map<String, WorkshopClip> = (v as? Map<*, *>).orEmpty().mapNotNull { (k, c) -> clip(c)?.let { (k as? String ?: return@mapNotNull null) to it } }.toMap()
            fun weights(v: Any?) = maps(v).map { WorkshopWeight(str(it, "label").orEmpty(), int(it, "value") ?: 0) }
            val discoverers = maps(data["discoverers"]).mapNotNull { m ->
                val x = m["interaction"] as? Map<*, *> ?: return@mapNotNull null
                val b = m["building"] as? Map<*, *> ?: return@mapNotNull null
                val character = m["character"] as? Map<*, *>
                val t = m["tryAtHome"] as? Map<*, *>
                WorkshopDiscoverer(
                    id = str(m, "id") ?: return@mapNotNull null, order = int(m, "order") ?: 0,
                    name = str(m, "name").orEmpty(), nameAr = str(m, "nameAr").orEmpty(), place = str(m, "place").orEmpty(), years = str(m, "years").orEmpty(),
                    sprite = str(character, "sprite").orEmpty(), look = str(character, "look").orEmpty(),
                    building = WorkshopBuilding(
                        name = str(b, "name").orEmpty(), art = str(b, "art").orEmpty(), x = (b["x"] as? Number)?.toFloat() ?: 0.5f,
                        life = str(b, "life").orEmpty(), ask = str(b, "ask").orEmpty()
                    ),
                    interaction = WorkshopInteraction(
                        type = str(x, "type") ?: return@mapNotNull null, prompt = str(x, "prompt").orEmpty(),
                        objectName = str(x, "object").orEmpty(), result = str(x, "result").orEmpty(), parts = strs(x["parts"]), fix = str(x, "fix").orEmpty(),
                        stages = maps(x["stages"]).map { WorkshopStage(str(it, "item").orEmpty(), int(it, "count") ?: 0, str(it, "target").orEmpty()) },
                        stops = strs(x["stops"]), countTo = int(x, "countTo") ?: 0, unit = str(x, "unit").orEmpty(),
                        left = weights(x["left"]), rightStart = weights(x["rightStart"]),
                        weights = (x["weights"] as? List<*>).orEmpty().mapNotNull { (it as? Number)?.toInt() }, answer = int(x, "answer") ?: 0,
                        start = str(x, "start").orEmpty(), spots = strs(x["spots"]), best = str(x, "best").orEmpty(),
                        pairs = maps(x["pairs"]).map { WorkshopHabit(str(it, "problem").orEmpty(), str(it, "habit").orEmpty()) },
                        rings = int(x, "rings") ?: 0, target = str(x, "target").orEmpty()
                    ),
                    story = strs(m["story"]), todayWeUse = str(m, "todayWeUse").orEmpty(),
                    tryAtHome = WorkshopTry(str(t, "title").orEmpty(), strs(t?.get("steps")), str(t, "safety").orEmpty()),
                    clips = clips(m["narration"])
                )
            }.sortedBy { it.order }
            if (discoverers.isEmpty()) return null
            val city = data["city"] as? Map<*, *> ?: return null
            val f = data["finale"] as? Map<*, *>
            val intro = data["intro"] as? Map<*, *>
            val badge = data["badge"] as? Map<*, *>
            return Workshop(
                id = id, version = (data["version"] as? Number)?.toInt() ?: 1, premium = data["premium"] == true,
                storagePath = data["storagePath"] as? String ?: return null, title = data["title"] as? String ?: "",
                hintAfterSeconds = (data["hintAfterSeconds"] as? Number)?.toInt() ?: 8,
                introLines = strs(intro?.get("lines")), introClip = clip(intro?.get("narration")),
                badgeId = str(badge, "id").orEmpty(), badgeLabel = str(badge, "label").orEmpty(),
                cityScene = str(city, "scene") ?: return null, cityAspect = (city["aspect"] as? Number)?.toFloat() ?: 6f,
                finale = WorkshopFinale(str(f, "prompt").orEmpty(), str(f, "outro").orEmpty(), clips(f?.get("narration"))),
                discoverers = discoverers
            )
        }
    }
}

/** What the child has done: the buildings built, the night tour, the badge */
data class WorkshopProgress(val done: Set<String> = emptySet(), val finaleDone: Boolean = false, val badge: String = "") {
    fun merge(o: WorkshopProgress) = WorkshopProgress(done + o.done, finaleDone || o.finaleDone, badge.ifEmpty { o.badge })
}

/**
 * Keeps the progress on this device straight away, and in users/{uid}/activity_progress/{id} (done, finaleDone,
 * badge, updatedAt) when signed in. The first version kept the buildings done as "found": they are read too, so
 * nothing finished is lost. The rooms version's roomFinales are left out.
 */
class WorkshopStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("workshop_progress", Context.MODE_PRIVATE)
    private val uid: String? get() = FirebaseAuth.getInstance().currentUser?.uid
    private fun key(id: String) = "${uid ?: "signed_out"}/$id"

    /** The intro has been heard on this device */
    fun introSeen(id: String) = prefs.getBoolean("${key(id)}/intro", false)
    fun markIntroSeen(id: String) = prefs.edit().putBoolean("${key(id)}/intro", true).apply()

    private fun local(id: String): WorkshopProgress = try {
        prefs.getString(key(id), null)?.let { raw ->
            val o = JSONObject(raw)
            fun set(name: String) = (o.optJSONArray(name) ?: JSONArray()).let { a -> (0 until a.length()).map { a.optString(it) }.toSet() }
            WorkshopProgress(set("done") + set("found"), o.optBoolean("finaleDone"), o.optString("badge"))
        } ?: WorkshopProgress()
    } catch (e: Exception) {
        WorkshopProgress()
    }

    suspend fun load(id: String): WorkshopProgress {
        var p = local(id)
        val user = uid ?: return p
        try {
            val doc = FirebaseFirestore.getInstance().document("users/$user/activity_progress/$id").get().await()
            if (doc.exists()) {
                fun set(name: String) = (doc.get(name) as? List<*>).orEmpty().filterIsInstance<String>().toSet()
                p = p.merge(WorkshopProgress(set("done") + set("found"), doc.getBoolean("finaleDone") == true, doc.getString("badge").orEmpty()))
            }
        } catch (e: Exception) {
            Log.w("Workshop", "Couldn't read the progress of $id", e)
        }
        return p
    }

    suspend fun save(id: String, p: WorkshopProgress) {
        prefs.edit().putString(
            key(id), JSONObject().put("done", JSONArray(p.done.sorted())).put("finaleDone", p.finaleDone).put("badge", p.badge).toString()
        ).apply()
        val user = uid ?: return
        try {
            FirebaseFirestore.getInstance().document("users/$user/activity_progress/$id").set(
                mapOf("done" to p.done.sorted(), "finaleDone" to p.finaleDone, "badge" to p.badge, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        } catch (e: Exception) {
            Log.w("Workshop", "Couldn't save the progress of $id", e)
        }
    }
}
