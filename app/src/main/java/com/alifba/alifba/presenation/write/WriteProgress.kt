package com.alifba.alifba.presenation.write

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.alifba.alifba.presenation.garden.MyGardenKeeper
import com.alifba.alifba.presenation.garden.MyGardenState
import com.alifba.alifba.utils.QaMode
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

/**
 * Which letters a child has learned. Kept on the device first, then in users/{uid}/write_progress/{profileId}. Never inside
 * the child's profile: both apps rewrite profiles with a fixed list of fields, which would erase it. iOS: WriteProgress.swift.
 * [sample]: made-up progress for the QA build's debug screen; nothing is read or saved.
 */
class WriteProgress(context: Context, private val sample: Boolean = false, learned: Set<Int> = emptySet(), reviewed: Set<Int> = emptySet(), marks: Set<Int> = emptySet(), joins: Set<Int> = emptySet(), sounds: Set<Int> = emptySet()) {
    val book = WriteBook.get(context)
    private val prefs = context.applicationContext.getSharedPreferences("write_progress", Context.MODE_PRIVATE)
    var learned by mutableStateOf(learned); private set
    /** The little marks learned, by their order (Fatha is 29). Apart from the letters, which are counted out of 28. */
    var marks by mutableStateOf(marks); private set
    /** The joining lessons done, by their order (33 to 39) */
    var joins by mutableStateOf(joins); private set
    /** The lessons about sounds, doubles and first words done, by their order (40 on) */
    var sounds by mutableStateOf(sounds); private set
    var reviewed by mutableStateOf(reviewed); private set
    /** False until this device's copy has been read */
    var ready by mutableStateOf(sample); private set
    private var profileId: String? = null

    private val uid get() = if (QaMode.enabled) null else FirebaseAuth.getInstance().currentUser?.uid
    private val key get() = "${uid ?: "signed_out"}/${profileId ?: "guest"}"
    private val doc get() = uid?.let { u -> profileId?.takeIf { it.isNotBlank() }?.let { FirebaseFirestore.getInstance().document("users/$u/write_progress/$it") } }

    /** New steps finished today. Counted on this device only, like the Learn tab's limit. */
    private val doneToday get() = if (prefs.getInt("$key/day", 0) == MyGardenState.today()) prefs.getInt("$key/day_count", 0) else 0
    /** True once today's new steps are done */
    val isDoneForToday get() = !sample && doneToday >= DAILY_LIMIT

    val current: WriteSpot? get() = book.spots.firstOrNull { !isDone(it) }?.takeIf { book.isMade(it) }

    fun isDone(spot: WriteSpot) = when (spot) {
        is WriteSpot.Letter -> spot.order in learned
        is WriteSpot.Mark -> spot.order in marks
        is WriteSpot.Join -> spot.order in joins
        is WriteSpot.Sound -> spot.order in sounds
        is WriteSpot.Double -> spot.order in sounds
        is WriteSpot.First -> spot.order in sounds
        is WriteSpot.Review -> spot.unit in reviewed
    }

    /** The child in use. This device's copy shows at once; the account's copy is added when it arrives. */
    suspend fun open(profileId: String?) {
        if (sample) return
        this.profileId = profileId
        learned = saved("learned")
        marks = saved("marks")
        joins = saved("joins")
        sounds = saved("sounds")
        reviewed = saved("reviewed")
        ready = true
        val data = try { doc?.get()?.await()?.data } catch (e: Exception) { Log.w(TAG, "Couldn't read synced progress", e); null } ?: return
        if (this.profileId != profileId) return
        val more = learned + numbers(data["learned"]); val moreMarks = marks + numbers(data["marks"]); val moreJoins = joins + numbers(data["joins"]); val moreSounds = sounds + numbers(data["sounds"]); val moreReviews = reviewed + numbers(data["reviewed"])
        if (more != learned || moreMarks != marks || moreJoins != joins || moreSounds != sounds || moreReviews != reviewed) { learned = more; marks = moreMarks; joins = moreJoins; sounds = moreSounds; reviewed = moreReviews; keep() }
    }

    /** Returns whether it was new */
    fun finish(spot: WriteSpot): Boolean {
        if (isDone(spot)) return false
        when (spot) {
            is WriteSpot.Letter -> learned = learned + spot.order
            is WriteSpot.Mark -> marks = marks + spot.order
            is WriteSpot.Join -> joins = joins + spot.order
            is WriteSpot.Sound -> sounds = sounds + spot.order
            is WriteSpot.Double -> sounds = sounds + spot.order
            is WriteSpot.First -> sounds = sounds + spot.order
            is WriteSpot.Review -> reviewed = reviewed + spot.unit
        }
        if (sample) return true
        keep()
        prefs.edit().putInt("$key/day_count", doneToday + 1).putInt("$key/day", MyGardenState.today()).apply()
        // Only adds, so two devices can't undo each other. Queued while offline.
        val data = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
        if (learned.isNotEmpty()) data["learned"] = FieldValue.arrayUnion(*learned.sorted().toTypedArray())
        if (marks.isNotEmpty()) data["marks"] = FieldValue.arrayUnion(*marks.sorted().toTypedArray())
        if (joins.isNotEmpty()) data["joins"] = FieldValue.arrayUnion(*joins.sorted().toTypedArray())
        if (sounds.isNotEmpty()) data["sounds"] = FieldValue.arrayUnion(*sounds.sorted().toTypedArray())
        if (reviewed.isNotEmpty()) data["reviewed"] = FieldValue.arrayUnion(*reviewed.sorted().toTypedArray())
        doc?.set(data, SetOptions.merge())?.addOnFailureListener { Log.w(TAG, "Couldn't sync; it stays saved on the device", it) }
        when (spot) {
            is WriteSpot.Letter, is WriteSpot.Mark, is WriteSpot.Join, is WriteSpot.Sound, is WriteSpot.Double, is WriteSpot.First -> addXp(LETTER_XP)
            is WriteSpot.Review -> addXp(REVIEW_XP)
        }
        MyGardenKeeper.finished(spot.gardenTask)
        return true
    }

    private fun saved(name: String) = prefs.getStringSet("$key/$name", emptySet()).orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
    private fun keep() = prefs.edit().putStringSet("$key/learned", learned.map { "$it" }.toSet()).putStringSet("$key/marks", marks.map { "$it" }.toSet()).putStringSet("$key/joins", joins.map { "$it" }.toSet()).putStringSet("$key/sounds", sounds.map { "$it" }.toSet()).putStringSet("$key/reviewed", reviewed.map { "$it" }.toSet()).apply()
    private fun numbers(v: Any?) = (v as? List<*>).orEmpty().mapNotNull { (it as? Number)?.toInt() }

    private fun addXp(xp: Int) {
        val u = uid ?: return; val id = profileId ?: return
        val db = FirebaseFirestore.getInstance(); val user = db.document("users/$u")
        db.runTransaction { t ->
            val profiles = (t.get(user).get("profiles") as? List<*>).orEmpty()
            if (profiles.none { (it as? Map<*, *>)?.get("profileId") == id }) return@runTransaction
            t.update(user, "profiles", profiles.map { p -> if (p is Map<*, *> && p["profileId"] == id) p + ("xp" to ((p["xp"] as? Number)?.toInt() ?: 0) + xp) else p })
        }.addOnFailureListener { Log.w(TAG, "Couldn't add XP", it) }
    }

    companion object {
        const val LETTER_XP = 15
        const val REVIEW_XP = 20
        /** New steps a child can finish in a day, chests included. Practising a finished one is always open and gives nothing again. */
        const val DAILY_LIMIT = 5
        private const val TAG = "WriteProgress"
    }
}
