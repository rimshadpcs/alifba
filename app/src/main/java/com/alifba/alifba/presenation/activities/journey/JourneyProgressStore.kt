package com.alifba.alifba.presenation.activities.journey

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

/**
 * Where journey progress lives: on the device first (so it survives being offline), then in
 * Firestore at users/{uid}/activity_progress/{activityId}, which only that user can read or write.
 */
class JourneyProgressStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("journey_progress", Context.MODE_PRIVATE)
    private val firestore = FirebaseFirestore.getInstance()

    private val uid: String? get() = FirebaseAuth.getInstance().currentUser?.uid

    // Kept per user, so two parents on one device don't share progress
    private fun key(activityId: String) = "${uid ?: "signed_out"}/$activityId"

    fun loadLocal(activityId: String): JourneyProgress {
        val json = prefs.getString(key(activityId), null) ?: return JourneyProgress()
        return try {
            val o = JSONObject(json)
            JourneyProgress(
                completedStops = o.optJSONArray("completedStops").strings(),
                lastStop = o.optString("lastStop"),
                stamps = o.optJSONArray("stamps").strings(),
                virtues = o.optJSONArray("virtues").strings(),
                stickers = o.optJSONArray("stickers").strings(),
                contentVersion = o.optInt("contentVersion", 1),
                resumeStop = o.optString("resumeStop"),
                resumeStep = o.optString("resumeStep")
            )
        } catch (e: Exception) {
            Log.w(TAG, "Unreadable saved progress for $activityId, starting fresh", e)
            JourneyProgress()
        }
    }

    /** The server's copy, or null when signed out, offline, or nothing is saved there yet. */
    suspend fun loadRemote(activityId: String): JourneyProgress? {
        val uid = uid ?: return null
        return try {
            val doc = firestore.document("users/$uid/activity_progress/$activityId").get().await()
            if (!doc.exists()) return null
            JourneyProgress(
                completedStops = (doc.get("completedStops") as? List<*>).orEmpty().filterIsInstance<String>(),
                lastStop = doc.getString("lastStop").orEmpty(),
                stamps = (doc.get("stamps") as? List<*>).orEmpty().filterIsInstance<String>(),
                virtues = (doc.get("virtues") as? List<*>).orEmpty().filterIsInstance<String>(),
                stickers = (doc.get("stickers") as? List<*>).orEmpty().filterIsInstance<String>(),
                contentVersion = doc.getLong("contentVersion")?.toInt() ?: 1,
                resumeStop = doc.getString("resumeStop").orEmpty(),
                resumeStep = doc.getString("resumeStep").orEmpty()
            )
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't read synced progress for $activityId", e)
            null
        }
    }

    /** Saves on the device straight away, then syncs. A failed sync is retried by the next save. */
    suspend fun save(activityId: String, progress: JourneyProgress) {
        prefs.edit().putString(key(activityId), toJson(progress).toString()).apply()

        val uid = uid ?: return
        try {
            firestore.document("users/$uid/activity_progress/$activityId").set(
                mapOf(
                    "completedStops" to progress.completedStops,
                    "lastStop" to progress.lastStop,
                    "stamps" to progress.stamps,
                    "virtues" to progress.virtues,
                    "stickers" to progress.stickers,
                    "contentVersion" to progress.contentVersion,
                    "resumeStop" to progress.resumeStop,
                    "resumeStep" to progress.resumeStep,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't sync progress for $activityId; it stays saved on the device", e)
        }
    }

    private fun toJson(progress: JourneyProgress) = JSONObject().apply {
        put("completedStops", JSONArray(progress.completedStops))
        put("lastStop", progress.lastStop)
        put("stamps", JSONArray(progress.stamps))
        put("virtues", JSONArray(progress.virtues))
        put("stickers", JSONArray(progress.stickers))
        put("contentVersion", progress.contentVersion)
        put("resumeStop", progress.resumeStop)
        put("resumeStep", progress.resumeStep)
    }

    private fun JSONArray?.strings(): List<String> =
        if (this == null) emptyList() else (0 until length()).map { getString(it) }

    private companion object {
        const val TAG = "JourneyProgress"
    }
}
