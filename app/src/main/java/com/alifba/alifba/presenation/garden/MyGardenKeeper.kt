package com.alifba.alifba.presenation.garden

import android.app.Application
import android.util.Log
import com.alifba.alifba.presenation.activities.journey.JourneyAchievements
import com.alifba.alifba.utils.QaMode
import com.alifba.alifba.utils.AppEvents
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await

/**
 * Reads and saves each child's garden in users/{uid}/gardens/{profileId}, and counts a task the moment it is
 * finished. The garden is never kept inside the child's profile: both apps rewrite profiles with a fixed list of
 * fields, which would erase it. Lessons and stamps are read from the profile, so a garden can't lose a reward.
 * iOS: MyGardenKeeper.swift.
 */
object MyGardenKeeper {
    /** [isFirst]: the account's first child, who gets the games and colouring finished before gardens existed */
    data class Child(val uid: String, val profileId: String, val name: String, val isFirst: Boolean, val chapters: List<String>, val stamps: List<String>)

    /** [canSave] is false when the saved garden couldn't be read: it is shown, but never saved over */
    class Loaded(val child: Child, val state: MyGardenState, val canSave: Boolean)

    private const val TAG = "MyGarden"
    private lateinit var app: Application
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    /** One change at a time, so two tasks finished together are both counted */
    private val turn = Mutex()

    val table: MyGardenTable by lazy { MyGardenTable.read(app.assets.open("garden/garden.json").bufferedReader().use { it.readText() }) }

    fun start(application: Application) { app = application }

    /** The QA build's garden lives in memory, like its child */
    private var qa: MyGardenRecord? = null
    private val qaChild get() = Child(QaMode.USER_ID, QaMode.PROFILE_ID, QaMode.CHILD_NAME, true, QaMode.completedChapterIds.value.toList(), emptyList())

    private val dataStore by lazy { EntryPointAccessors.fromApplication(app, JourneyAchievements.Dependencies::class.java).dataStoreManager() }
    val premium: Boolean get() = dataStore.isPremium.value

    private fun doc(child: Child) = FirebaseFirestore.getInstance().document("users/${child.uid}/gardens/${child.profileId}")

    /** The child in use on this device, as the lesson badges and the stamps find it */
    private suspend fun activeChild(source: Source = Source.DEFAULT): Child? {
        if (QaMode.enabled) return qaChild
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return null
        return try {
            val userRef = FirebaseFirestore.getInstance().collection("users").document(uid)
            val asked = userRef.get(source)
            val device = userRef.collection("devices").document(dataStore.getOrCreateDeviceId()).get(source)
            val onDevice = device.await().getString("activeProfileId")
            val user = asked.await()
            val profiles = (user.get("profiles") as? List<*>).orEmpty().filterIsInstance<Map<*, *>>()
            if (profiles.isEmpty()) return null
            val legacy = (user.getLong("activeProfileIndex") ?: 0).toInt().coerceIn(0, profiles.lastIndex)
            val chosen = profiles.indexOfFirst { !onDevice.isNullOrBlank() && it["profileId"] == onDevice }
            val resolved = if (chosen >= 0) chosen else legacy
            // Without premium only the first child is in use
            val index = if (!dataStore.isPremium.value && resolved > 0) 0 else resolved
            val profile = profiles[index]
            val id = (profile["profileId"] as? String)?.takeIf { it.isNotBlank() } ?: return null
            Child(uid, id, (profile["childName"] as? String).orEmpty(), index == 0, strings(profile["chaptersCompleted"]), strings(profile["earnedBadges"]))
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't find the child", e)
            null
        }
    }

    private fun strings(value: Any?) = (value as? List<*>).orEmpty().mapNotNull { it?.toString() }

    /** The account in use; empty when signed out */
    val uid: String get() = if (QaMode.enabled) QaMode.USER_ID else FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

    /** The garden as this device last knew it, to show while [load] asks the internet. Nothing is counted or saved. */
    suspend fun remembered(): Loaded? {
        if (QaMode.enabled) return null
        val child = activeChild(Source.CACHE) ?: return null
        val saved = runCatching { doc(child).get(Source.CACHE).await() }.getOrNull()?.takeIf { it.exists() }?.let(::read)?.takeIf { it.arranged } ?: return null
        val record = saved.copy(done = saved.done + written(child, Source.CACHE)).withNewTasks(table, child.chapters)
        return Loaded(child, MyGardenState(table, record, child.chapters, child.stamps), canSave = false)
    }

    /** The child's garden with every finished task counted. Makes it the first time. */
    suspend fun load(justFinished: String? = null, title: String? = null): Loaded? = turn.withLock {
        val child = activeChild() ?: return null
        // Both are asked for at once
        val garden = if (QaMode.enabled) null else doc(child).get()
        val writing = written(child)
        var isNew = false
        var record = try {
            val saved = if (garden == null) qa else garden.await().takeIf { it.exists() }?.let(::read)
            saved ?: MyGardenState.start(table, child.chapters, child.stamps, past(child) + writing, justFinished).also { isNew = true }
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't read the garden", e)
            val shown = MyGardenState.start(table, child.chapters, child.stamps, emptySet())
            return Loaded(child, MyGardenState(table, shown, child.chapters, child.stamps), canSave = false)
        }
        // What was given before this task, for the news
        val had = record
        record = record.copy(done = record.done + writing)
        if (justFinished != null && (QaMode.enabled || !justFinished.startsWith("lesson:") && !justFinished.startsWith("stamp:"))) record = record.copy(done = record.done + justFinished)
        record = record.withNewTasks(table, child.chapters, justFinished, title)
        val state = MyGardenState(table, record, child.chapters, child.stamps)
        // A replay is only a task when it is told about one it already knew
        val counted = state.counted(replay = justFinished != null && justFinished in record.known)
        if (counted != null || isNew || record != had) save((counted ?: state).record, child)
        MyGardenReminder.update(app, (counted ?: state).record, child.name, table)
        if (justFinished != null) {
            val news = counted?.let { MyGardenNews.between(justFinished, MyGardenState(table, had, had.known, state.today), it) }
            val kind = news?.kinds?.firstOrNull()
            if (counted != null && kind != null && justFinished !in had.known) AppEvents.send("garden_gift_earned", counted.facts(premium) +
                mapOf("task" to justFinished, "source" to MyGardenTable.source(justFinished), "kind" to kind, "saved_garden" to news.saved))
            MyGardenNews.arrived(news, justFinished)
        }
        return Loaded(child, counted ?: state, canSave = true)
    }

    /**
     * What the child has earned, for the progress page before the paywall. Read from this device only, so the page
     * never waits for the internet; nothing is counted or saved.
     */
    suspend fun earned(profileId: String, chapters: List<String>, stamps: List<String>): List<String> {
        val saved = if (QaMode.enabled) qa else runCatching {
            FirebaseAuth.getInstance().currentUser?.uid?.let { FirebaseFirestore.getInstance().document("users/$it/gardens/$profileId").get(Source.CACHE).await() }?.takeIf { it.exists() }?.let(::read)
        }.getOrNull()
        val garden = (saved?.let { it.copy(done = it.done + it.known) } ?: MyGardenRecord()).withNewTasks(table, chapters)
        return MyGardenState(table, garden, chapters, stamps).owned
    }

    /**
     * Call when a lesson, stamp, game or colouring page is finished, after it has been saved. Finishing the same one
     * again is fine. A colouring page is finished when the child adds it to the album, or has coloured every area.
     * It brings its [title], for one that is newer than this app.
     */
    fun finished(id: String, title: String? = null) {
        scope.launch {
            if (table.counts(id)) runCatching { load(justFinished = id, title = title) }.onFailure { Log.w(TAG, "Couldn't count $id", it); MyGardenNews.arrived(null, id) }
        }
    }

    /** A page newer than this app counts for the [book] it is in */
    fun finishedPage(pageId: String, book: String, title: String? = null) { scope.launch { finished("colouring:" + (table.pages[pageId] ?: book), title) } }

    /** Games and colouring from before gardens were saved for the account, not for a child */
    private suspend fun past(child: Child): Set<String> {
        if (!child.isFirst || QaMode.enabled) return emptySet()
        val user = FirebaseFirestore.getInstance().document("users/${child.uid}")
        val games = user.collection("game_progress").get().await().documents
            .filter { (it.getLong("timesPlayed") ?: 0) > 0 || it.getBoolean("completed") == true }.map { "game:${it.id}" }
        // A page is finished when it was kept in the album (older versions also marked pages done)
        val kept = user.collection("colouring_album").get().await().documents.mapNotNull { page -> page.getString("pageId")?.let { table.pages[it] } ?: page.getString("bookId") }
        val pages = user.collection("colouring").get().await().documents.filter { it.getBoolean("done") == true }.map { it.id }
        return (games + (kept + pages.mapNotNull { table.pages[it] }).filter { it.isNotEmpty() }.map { "colouring:$it" }).toSet()
    }

    /** What the child finished on the Write tab. Read each time, so a reward that couldn't be counted then comes later. */
    private suspend fun written(child: Child, source: Source = Source.DEFAULT): Set<String> {
        if (QaMode.enabled) return emptySet()
        val d = try { FirebaseFirestore.getInstance().document("users/${child.uid}/write_progress/${child.profileId}").get(source).await() } catch (e: Exception) { Log.w(TAG, "Couldn't read the Write tab's progress", e); return emptySet() }
        return listOf("learned" to "letter:", "marks" to "mark:", "joins" to "join:", "sounds" to "sound:", "reviewed" to "review:").flatMap { (field, id) -> strings(d.get(field)).map { id + it } }.toSet()
    }

    /** Replaces each field whole, so something put away is gone from "placed". Queued while offline. */
    fun save(r: MyGardenRecord, child: Child) {
        if (QaMode.enabled) { qa = r; return }
        val data = mapOf(
            "v" to GardenSpot.VERSION, "arranged" to r.arranged,
            "placed" to r.placed.mapValues { (_, s) -> mapOf("x" to s.x.toDouble(), "y" to s.y.toDouble(), "f" to s.flip) },
            "seen" to r.seen.sorted(), "known" to r.known.sorted(), "done" to r.done.sorted(),
            "gifts" to r.gifts.mapValues { (_, g) -> mapOf("kind" to g.kind, "title" to g.title) },
            "days" to r.days.mapKeys { it.key.toString() }, "lastDay" to r.lastDay, "lampLit" to r.lampLit, "rain" to r.rain,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        doc(child).set(data, SetOptions.mergeFields(data.keys.toList())).addOnFailureListener { Log.w(TAG, "Couldn't save the garden", it) }
    }

    private fun read(d: DocumentSnapshot) = MyGardenRecord(
        arranged = d.getBoolean("arranged") ?: false,
        placed = (d.get("placed") as? Map<*, *>).orEmpty().mapNotNull { (kind, spot) ->
            val s = spot as? Map<*, *> ?: return@mapNotNull null
            val x = (s["x"] as? Number)?.toFloat() ?: return@mapNotNull null
            val y = (s["y"] as? Number)?.toFloat() ?: return@mapNotNull null
            kind.toString() to GardenSpot(x, y, s["f"] == true).saved(d.getLong("v")?.toInt() ?: 1)
        }.toMap(),
        seen = strings(d.get("seen")).toSet(),
        known = strings(d.get("known")).toSet(),
        done = strings(d.get("done")).toSet(),
        gifts = (d.get("gifts") as? Map<*, *>).orEmpty().mapNotNull { (id, gift) ->
            (gift as? Map<*, *>)?.let { id.toString() to GardenGift(it["kind"]?.toString().orEmpty(), it["title"]?.toString().orEmpty()) }
        }.toMap(),
        days = (d.get("days") as? Map<*, *>).orEmpty().mapNotNull { (day, n) -> day.toString().toIntOrNull()?.let { it to ((n as? Number)?.toInt() ?: 0) } }.toMap(),
        lastDay = d.getLong("lastDay")?.toInt(),
        lampLit = d.getBoolean("lampLit") ?: true,
        rain = d.getBoolean("rain") ?: false
    )
}
