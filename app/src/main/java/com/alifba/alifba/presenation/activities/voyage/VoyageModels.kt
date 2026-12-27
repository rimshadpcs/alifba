package com.alifba.alifba.presenation.activities.voyage

import com.alifba.alifba.presenation.activities.PictureVersions
import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

// A voyage (Wonders of water): a boat sails one long route of joined scenes, past wonders from the
// Quran to find. Read from activities/{id} (content/activities/wonders-of-water); the same fields on
// iOS (VoyageModels.swift). Built on the safari's ways: cards, an album, badges, hints, progress.

data class VoyageZone(val id: String, val title: String, val badgeId: String, val badgeLabel: String)

/** A stretch of the route with its own scene. [from] and [to] are where it starts and ends along the route, 0 to 1. */
data class VoyageSegment(val id: String, val title: String, val scene: String, val dark: Boolean, val from: Float, val to: Float)

/** A wonder's button: an animation in the scene ([type]), then [text] with its clip. */
data class VoyageAction(val type: String, val prompt: String, val text: String, val audio: String)

/** A dua or phrase on a wonder's card, and its two clips */
data class VoyageSay(val arabic: String, val transliteration: String, val meaning: String, val arabicAudio: String, val meaningAudio: String)

data class VoyageWonder(
    val id: String,
    val zone: String,
    val segment: String,
    /** Where it is along the whole route, 0 to 1 */
    val position: Float,
    /** Where it sits on the screen: sky, shore, far-shore, horizon, surface, underwater, seabed or deep */
    val layer: String,
    val title: String,
    val surah: String,
    val ref: String,
    val story: List<String>,
    val storyAudio: String,
    val say: VoyageSay?,
    val action: VoyageAction,
    val sticker: String
) {
    /** Its picture in the scene: "sea-split" is "water_sea_split" */
    val sprite: String get() = "water_" + id.replace('-', '_')
}

data class Voyage(
    val id: String,
    val version: Int,
    val storagePath: String,
    val title: String,
    val introLines: List<String>,
    val introAudio: List<String>,
    val boatSprite: String,
    val hintAfterSeconds: Int,
    val finalBadgeId: String,
    val finalBadgeLabel: String,
    val zones: List<VoyageZone>,
    val segments: List<VoyageSegment>,
    /** In order along the route */
    val wonders: List<VoyageWonder>
) {
    fun wondersIn(zoneId: String): List<VoyageWonder> = wonders.filter { it.zone == zoneId }

    /** The segment at [at] along the route (0 to 1) */
    fun segmentAt(at: Float): VoyageSegment = segments.firstOrNull { at < it.to } ?: segments.last()

    /** The badges earned with [found]: a zone's when all its wonders are found, and the final one for all of them. */
    fun badgesFor(found: Set<String>): List<String> {
        val earned = zones.filter { z -> wondersIn(z.id).let { it.isNotEmpty() && it.all { w -> w.id in found } } }.map { it.badgeId }
        return if (wonders.isNotEmpty() && wonders.all { it.id in found }) earned + finalBadgeId else earned
    }

    fun badgeLabel(badgeId: String): String =
        if (badgeId == finalBadgeId) finalBadgeLabel else zones.firstOrNull { it.badgeId == badgeId }?.badgeLabel.orEmpty()

    companion object {
        /**
         * Each segment's length along the route comes from its wonders: it runs from halfway between
         * its first wonder and the previous segment's last, to halfway to the next segment's first.
         * The first starts at 0 and the last ends at 1. The seeding schema checks the content allows
         * this. iOS: Voyage.segmentBounds.
         */
        fun segmentBounds(order: List<String>, wonders: List<Pair<String, Float>>): List<Pair<Float, Float>> {
            val firsts = order.map { s -> wonders.filter { it.first == s }.minOfOrNull { it.second } ?: 0f }
            val lasts = order.map { s -> wonders.filter { it.first == s }.maxOfOrNull { it.second } ?: 0f }
            return order.indices.map { i ->
                val from = if (i == 0) 0f else (lasts[i - 1] + firsts[i]) / 2f
                val to = if (i == order.lastIndex) 1f else (lasts[i] + firsts[i + 1]) / 2f
                from to to
            }
        }

        /** Null when the document isn't a voyage or has nothing to find. */
        fun fromFirestore(id: String, data: Map<String, Any?>): Voyage? {
            PictureVersions.note(data)
            if (data["type"] != "voyage") return null
            fun strings(v: Any?) = (v as? List<*>).orEmpty().filterIsInstance<String>()
            fun clip(v: Any?) = (v as? Map<*, *>)?.get("audio") as? String ?: ""
            fun text(m: Map<*, *>?, key: String) = m?.get(key) as? String ?: ""
            val zones = (data["zones"] as? List<*>).orEmpty().mapNotNull { raw ->
                val m = raw as? Map<*, *> ?: return@mapNotNull null
                val badge = m["badge"] as? Map<*, *>
                ((m["order"] as? Number)?.toInt() ?: 0) to VoyageZone(m["id"] as? String ?: return@mapNotNull null, text(m, "title"), text(badge, "id"), text(badge, "label"))
            }.sortedBy { it.first }.map { it.second }
            val rawSegments = (data["segments"] as? List<*>).orEmpty().mapNotNull { raw ->
                val m = raw as? Map<*, *> ?: return@mapNotNull null
                Triple((m["order"] as? Number)?.toInt() ?: 0, m["id"] as? String ?: return@mapNotNull null, m)
            }.sortedBy { it.first }
            val known = rawSegments.map { it.second }.toSet()
            val zoneIds = zones.map { it.id }.toSet()
            val wonders = (data["wonders"] as? List<*>).orEmpty().mapNotNull { raw ->
                val m = raw as? Map<*, *> ?: return@mapNotNull null
                val action = m["action"] as? Map<*, *> ?: return@mapNotNull null
                val narration = m["narration"] as? Map<*, *>
                val say = m["say"] as? Map<*, *>
                VoyageWonder(
                    id = m["id"] as? String ?: return@mapNotNull null,
                    zone = (m["zone"] as? String)?.takeIf { it in zoneIds } ?: return@mapNotNull null,
                    segment = (m["segment"] as? String)?.takeIf { it in known } ?: return@mapNotNull null,
                    position = ((m["position"] as? Number)?.toFloat() ?: return@mapNotNull null).coerceIn(0f, 1f),
                    layer = text(m, "layer").ifEmpty { "surface" },
                    title = text(m, "title"),
                    surah = text(m, "surah"),
                    ref = text(m, "ref"),
                    story = strings(m["story"]),
                    storyAudio = clip(narration?.get("story")),
                    say = say?.let { VoyageSay(text(it, "arabic"), text(it, "transliteration"), text(it, "meaning"), clip(narration?.get("sayArabic")), clip(narration?.get("sayMeaning"))) },
                    action = VoyageAction(text(action, "type"), text(action, "prompt"), text(action, "text"), clip(narration?.get("action"))),
                    sticker = text(m, "sticker")
                )
            }.sortedBy { it.position }
            if (zones.isEmpty() || rawSegments.isEmpty() || wonders.isEmpty()) return null
            val bounds = segmentBounds(rawSegments.map { it.second }, wonders.map { it.segment to it.position })
            val segments = rawSegments.mapIndexed { i, (_, sid, m) ->
                VoyageSegment(sid, text(m, "title"), text(m, "scene"), m["dark"] == true, bounds[i].first, bounds[i].second)
            }
            val intro = data["intro"] as? Map<*, *>
            val introLines = strings(intro?.get("lines"))
            val introNarration = intro?.get("narration") as? Map<*, *>
            val finalBadge = data["finalBadge"] as? Map<*, *>
            return Voyage(
                id = id,
                version = (data["version"] as? Number)?.toInt() ?: 1,
                storagePath = data["storagePath"] as? String ?: "",
                title = data["title"] as? String ?: "",
                introLines = introLines,
                introAudio = introLines.indices.map { clip(introNarration?.get("lines_$it")) },
                boatSprite = text(data["boat"] as? Map<*, *>, "sprite").ifEmpty { "boat_fisherman" },
                hintAfterSeconds = ((data["hintAfterSeconds"] as? Number)?.toInt() ?: 8).coerceAtLeast(1),
                finalBadgeId = text(finalBadge, "id"),
                finalBadgeLabel = text(finalBadge, "label"),
                zones = zones,
                segments = segments,
                wonders = wonders
            )
        }
    }
}

/** What the child has done: users/{uid}/activity_progress/{voyageId}: found, boatPosition (0 to 1 along the route), badges. */
data class VoyageProgress(val found: Set<String> = emptySet(), val boatPosition: Float = 0f, val badges: Set<String> = emptySet(), val introSeen: Boolean = false)

/** Keeps the voyage's progress on this device straight away, and in Firestore when signed in. */
class VoyageStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("voyage_progress", Context.MODE_PRIVATE)
    private val firestore = FirebaseFirestore.getInstance()
    private val uid: String? get() = FirebaseAuth.getInstance().currentUser?.uid
    private fun key(id: String, what: String) = "${uid ?: "signed_out"}/$id/$what"

    suspend fun load(id: String): VoyageProgress {
        val local = VoyageProgress(
            found = prefs.getStringSet(key(id, "found"), emptySet()).orEmpty(),
            boatPosition = prefs.getFloat(key(id, "boatPosition"), 0f),
            badges = prefs.getStringSet(key(id, "badges"), emptySet()).orEmpty(),
            introSeen = prefs.getBoolean(key(id, "intro"), false)
        )
        val user = uid ?: return local
        return try {
            val doc = firestore.document("users/$user/activity_progress/$id").get().await()
            val found = (doc.get("found") as? List<*>).orEmpty().filterIsInstance<String>()
            val badges = (doc.get("badges") as? List<*>).orEmpty().filterIsInstance<String>()
            val position = (doc.get("boatPosition") as? Number)?.toFloat()
            local.copy(
                found = local.found + found,
                badges = local.badges + badges,
                // This device's place wins once it has sailed; otherwise the server's
                boatPosition = if (local.boatPosition > 0f) local.boatPosition else (position ?: 0f),
                introSeen = local.introSeen || found.isNotEmpty()
            )
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't read the progress of $id", e)
            local
        }
    }

    fun introSeen(id: String) = prefs.edit().putBoolean(key(id, "intro"), true).apply()

    suspend fun save(id: String, progress: VoyageProgress) {
        prefs.edit()
            .putStringSet(key(id, "found"), progress.found)
            .putFloat(key(id, "boatPosition"), progress.boatPosition)
            .putStringSet(key(id, "badges"), progress.badges)
            .apply()
        val user = uid ?: return
        try {
            firestore.document("users/$user/activity_progress/$id").set(
                mapOf(
                    "found" to progress.found.sorted(), "boatPosition" to progress.boatPosition, "badges" to progress.badges.sorted(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't save the progress of $id", e)
        }
    }

    private companion object {
        const val TAG = "Voyage"
    }
}
