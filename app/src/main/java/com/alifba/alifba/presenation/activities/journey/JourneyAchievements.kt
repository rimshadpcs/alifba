package com.alifba.alifba.presenation.activities.journey

import android.app.Application
import android.util.Log
import com.alifba.alifba.features.authentication.DataStoreManager
import com.alifba.alifba.presenation.garden.MyGardenKeeper
import com.alifba.alifba.utils.QaMode
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.tasks.await

/**
 * Puts the stamps a child earns in a journey with their other achievements, so they show on the
 * profile tab: each stamp is a badge id (badges/{stampId} in Firestore, written by
 * scripts/content-seed/seed-stamps.mjs) added to the active child's `earnedBadges`, the same
 * list lesson badges go in. iOS: JourneyAchievements.swift.
 *
 * A guest, or an account with no child profile yet, has nowhere to keep achievements; their
 * stamps stay in the journey's own progress and are added here the next time the journey is
 * opened once a profile exists.
 */
class JourneyAchievements(private val application: Application) {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencies {
        fun dataStoreManager(): DataStoreManager
    }

    private val firestore = FirebaseFirestore.getInstance()

    /**
     * Adds any of [ids] the active child doesn't have yet. Safe to call again with the same ids. [title]: what the
     * child finished, shown in the garden for a stamp newer than this app.
     */
    suspend fun award(ids: List<String>, title: String? = null) {
        val stampIds = ids.filter { it.isNotEmpty() }
        // The QA build keeps its one child in memory and writes nothing to users/
        if (QaMode.enabled) stampIds.forEach { MyGardenKeeper.finished("stamp:$it", title) }
        if (stampIds.isEmpty() || QaMode.enabled) return
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        try {
            val dataStore = EntryPointAccessors.fromApplication(application, Dependencies::class.java).dataStoreManager()
            val userRef = firestore.collection("users").document(uid)
            // The child chosen on this device, as the lesson badges use
            val deviceProfileId = userRef.collection("devices").document(dataStore.getOrCreateDeviceId()).get().await().getString("activeProfileId")
            val isPremium = dataStore.isPremium.value

            val new = firestore.runTransaction { transaction ->
                val user = transaction.get(userRef)
                @Suppress("UNCHECKED_CAST")
                val profiles = user.get("profiles") as? List<Map<String, Any>> ?: emptyList()
                if (profiles.isEmpty()) return@runTransaction emptyList()
                val legacy = (user.getLong("activeProfileIndex") ?: 0).toInt().coerceIn(0, profiles.lastIndex)
                val chosen = profiles.indexOfFirst { !deviceProfileId.isNullOrBlank() && it["profileId"] == deviceProfileId }
                val resolved = if (chosen >= 0) chosen else legacy
                // Without premium only the first child is in use
                val index = if (!isPremium && resolved > 0) 0 else resolved

                val profile = profiles[index].toMutableMap()
                val earned = (profile["earnedBadges"] as? List<*>).orEmpty().filterIsInstance<String>()
                val missing = stampIds.filter { it !in earned }
                if (missing.isEmpty()) return@runTransaction emptyList()
                profile["earnedBadges"] = earned + missing
                transaction.update(userRef, mapOf("profiles" to profiles.toMutableList().also { it[index] = profile }, "lastUpdated" to System.currentTimeMillis()))
                missing
            }.await()
            new.orEmpty().forEach { MyGardenKeeper.finished("stamp:$it", title) }
        } catch (e: Exception) {
            Log.w("JourneyAchievements", "Couldn't add stamps $stampIds to the achievements; they stay in the journey's progress", e)
        }
    }
}
