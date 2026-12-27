package com.alifba.alifba.presenation.activities.memory

import com.alifba.alifba.presenation.activities.PictureVersions
import android.content.Context
import android.util.Log
import com.alifba.alifba.presenation.activities.safari.storageFileUrl
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import kotlin.random.Random

// The Play section's memory games: games/{id} of type "memory", made to scripts/content-seed/games.schema.mjs
// (memorySchema). One engine plays every one of them (Masjid treasures first; Hajj journey, Quran zoo, Wonders of water
// and Ramadan nights later, with their own content): a deck of two cards per pair, shuffled on every open, laid face down
// in grid.columns x grid.rows. Flip two: a match stays up and tells its fact, no match turns back. All pairs found: the
// done line and 1 to 3 stars. Progress (users/{uid}/game_progress/{id}) is kept by MemoryStore, only at the finish.
// No voice: the game plays only its four bundled sound effects; any "narration" in a doc is ignored.
// iOS: MemoryModels.swift.

/** The hub card type that opens a memory game; the card's id is its games/{id} document */
const val MEMORY_TYPE = "memory"

/** One pair of cards: what the two cards show, and the fact shown when they are matched */
data class MemoryPair(
    val id: String,
    /** English name, under the picture on the card */
    val name: String,
    val nameAr: String,
    /** Picture name: art/{art}.webp under the game's storagePath */
    val art: String,
    val fact: String
)

data class MemoryGame(
    val id: String,
    val version: Int,
    val premium: Boolean,
    val storagePath: String,
    val title: String,
    val intro: String,
    /** Picture name of the card back */
    val cardBack: String,
    val columns: Int,
    val rows: Int,
    /** Most moves for 3 stars, and for 2 */
    val starsThree: Int,
    val starsTwo: Int,
    val pairs: List<MemoryPair>,
    val doneText: String
) {
    fun url(path: String): String = storageFileUrl(storagePath + path)

    /** One of the game's pictures, by its name (art/{name}.webp) */
    fun art(name: String): String = url("art/$name.webp")

    fun pair(id: String): MemoryPair? = pairs.firstOrNull { it.id == id }

    /** 3 stars at or under stars.three moves, 2 at or under stars.two, else 1 */
    fun starsFor(moves: Int): Int = when {
        moves <= starsThree -> 3
        moves <= starsTwo -> 2
        else -> 1
    }

    companion object {
        fun fromFirestore(id: String, data: Map<String, Any?>): MemoryGame? {
            PictureVersions.note(data)
            if (data["type"] != MEMORY_TYPE) return null
            fun str(m: Map<*, *>?, k: String) = (m?.get(k) as? String)?.takeIf { it.isNotBlank() }
            fun int(m: Map<*, *>?, k: String) = (m?.get(k) as? Number)?.toInt()
            val pairs = (data["pairs"] as? List<*>).orEmpty().filterIsInstance<Map<*, *>>().mapNotNull { p ->
                MemoryPair(
                    id = str(p, "id") ?: return@mapNotNull null,
                    name = str(p, "name") ?: return@mapNotNull null,
                    nameAr = str(p, "nameAr").orEmpty(),
                    art = str(p, "art") ?: return@mapNotNull null,
                    fact = str(p, "fact").orEmpty()
                )
            }.distinctBy { it.id }
            val grid = data["grid"] as? Map<*, *>
            val columns = int(grid, "columns") ?: return null
            val rows = int(grid, "rows") ?: return null
            // The grid has to hold exactly two cards per pair (the schema checks it too)
            if (pairs.size < 2 || columns < 1 || rows < 1 || columns * rows != pairs.size * 2) return null
            val stars = data["stars"] as? Map<*, *>
            return MemoryGame(
                id = id,
                version = (data["version"] as? Number)?.toInt() ?: 1,
                premium = data["premium"] == true,
                storagePath = data["storagePath"] as? String ?: return null,
                title = data["title"] as? String ?: "",
                intro = data["intro"] as? String ?: "",
                cardBack = data["cardBack"] as? String ?: return null,
                columns = columns,
                rows = rows,
                starsThree = int(stars, "three") ?: pairs.size,
                starsTwo = int(stars, "two") ?: (pairs.size * 2),
                pairs = pairs,
                doneText = data["doneText"] as? String ?: ""
            )
        }
    }
}

/**
 * Deals the deck: two cards per pair, shuffled with a Fisher–Yates shuffle on the system's random generator, on every
 * open and every "Play again". The last layout of each game is kept in memory only (never saved), and a deal that
 * comes out the same as it is shuffled again. iOS: MemoryDeck.
 */
internal object MemoryDeck {
    private val lastLayouts = mutableMapOf<String, List<String>>()

    /** The deck as pair ids, one per grid place, row by row */
    fun deal(game: MemoryGame, random: Random = Random.Default): List<String> {
        val cards = game.pairs.flatMap { listOf(it.id, it.id) }
        val last = lastLayouts[game.id]
        var deck = shuffle(cards, random)
        while (deck == last) deck = shuffle(cards, random)
        lastLayouts[game.id] = deck
        return deck
    }

    /** Fisher–Yates, written out: from the end, swap each place with a random place at or before it */
    private fun shuffle(cards: List<String>, random: Random): List<String> {
        val deck = cards.toMutableList()
        for (i in deck.lastIndex downTo 1) {
            val j = random.nextInt(i + 1)
            val t = deck[i]
            deck[i] = deck[j]
            deck[j] = t
        }
        return deck
    }
}

/** The best a child has done in one game */
data class MemoryProgress(val bestStars: Int = 0, val bestMoves: Int? = null, val timesPlayed: Int = 0) {
    /** This record with one more finished game folded in */
    fun plus(stars: Int, moves: Int) = MemoryProgress(
        bestStars = maxOf(bestStars, stars),
        bestMoves = bestMoves?.let { minOf(it, moves) } ?: moves,
        timesPlayed = timesPlayed + 1
    )

    /** The better of two records of the same game (one on the device, one in Firestore) */
    fun merge(other: MemoryProgress) = MemoryProgress(
        bestStars = maxOf(bestStars, other.bestStars),
        bestMoves = listOfNotNull(bestMoves, other.bestMoves).minOrNull(),
        timesPlayed = maxOf(timesPlayed, other.timesPlayed)
    )
}

/**
 * Keeps memory game progress: users/{uid}/game_progress/{gameId} (bestStars, bestMoves, timesPlayed, updatedAt) when
 * signed in, written once at the finish, and a copy on the device so the hub card shows its stars offline and signed
 * out. Also the per-device "intro heard" flag, and the memory games' sound on/off. Nothing is saved mid-game.
 * iOS: MemoryStore.
 */
class MemoryStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("memory_progress", Context.MODE_PRIVATE)
    private val uid: String? get() = FirebaseAuth.getInstance().currentUser?.uid
    private fun key(id: String) = "${uid ?: "signed_out"}/$id"
    private fun doc(user: String, id: String) = FirebaseFirestore.getInstance().document("users/$user/game_progress/$id")

    /** The intro line has been shown on this device (whoever is signed in) */
    fun introSeen(id: String) = prefs.getBoolean("intro/$id", false)
    fun markIntroSeen(id: String) = prefs.edit().putBoolean("intro/$id", true).apply()

    /**
     * The memory games' sound (their four effects), per user: on the device under "sound/{uid or signed_out}", read at
     * once; and, when signed in, users/{uid}/game_settings/play { sound, updatedAt }. Default on.
     */
    fun soundOn(): Boolean = prefs.getBoolean("sound/${uid ?: "signed_out"}", true)

    /** The signed-in user's saved sound setting; null when signed out, never saved, or it can't be read */
    suspend fun serverSoundOn(): Boolean? {
        val user = uid ?: return null
        return try {
            FirebaseFirestore.getInstance().document("users/$user/game_settings/play").get().await().getBoolean("sound")
                ?.also { prefs.edit().putBoolean("sound/$user", it).apply() }
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't read the sound setting", e)
            null
        }
    }

    /** Saves the sound setting: on the device straight away, and in Firestore (set, merge) when signed in */
    fun setSoundOn(on: Boolean) {
        val user = uid
        prefs.edit().putBoolean("sound/${user ?: "signed_out"}", on).apply()
        if (user == null) return
        saveScope.launch {
            try {
                FirebaseFirestore.getInstance().document("users/$user/game_settings/play")
                    .set(mapOf("sound" to on, "updatedAt" to FieldValue.serverTimestamp()), SetOptions.merge()).await()
            } catch (e: Exception) {
                Log.w(TAG, "Couldn't save the sound setting", e)
            }
        }
    }

    /** The copy kept on the device */
    fun local(id: String): MemoryProgress = try {
        prefs.getString(key(id), null)?.let { raw ->
            val o = JSONObject(raw)
            MemoryProgress(
                bestStars = o.optInt("bestStars", 0),
                bestMoves = if (o.has("bestMoves")) o.optInt("bestMoves") else null,
                timesPlayed = o.optInt("timesPlayed", 0)
            )
        } ?: MemoryProgress()
    } catch (e: Exception) {
        MemoryProgress()
    }

    private fun keepLocal(id: String, p: MemoryProgress) {
        val o = JSONObject().put("bestStars", p.bestStars).put("timesPlayed", p.timesPlayed)
        p.bestMoves?.let { o.put("bestMoves", it) }
        prefs.edit().putString(key(id), o.toString()).apply()
    }

    private fun parse(data: Map<String, Any?>?): MemoryProgress? = data?.let {
        MemoryProgress(
            bestStars = (it["bestStars"] as? Number)?.toInt() ?: 0,
            bestMoves = (it["bestMoves"] as? Number)?.toInt(),
            timesPlayed = (it["timesPlayed"] as? Number)?.toInt() ?: 0
        )
    }

    /** Best stars (0 = never finished) of each game, for the hub cards: the device's copy, and Firestore's when signed in */
    suspend fun bestStars(ids: Collection<String>): Map<String, Int> = coroutineScope {
        val user = uid
        ids.distinct().map { id ->
            async {
                var p = local(id)
                if (user != null) {
                    try {
                        parse(doc(user, id).get().await().data)?.let { remote ->
                            p = p.merge(remote)
                            keepLocal(id, p)
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Couldn't read the progress of $id", e)
                    }
                }
                id to p.bestStars
            }
        }.awaitAll().toMap()
    }

    /**
     * Records a finished game. The device's copy straight away; then, when signed in, the Firestore document is read
     * and set whole. Runs on its own scope, so closing the game right away doesn't cut the save short.
     */
    fun recordFinish(id: String, title: String, stars: Int, moves: Int) {
        val before = local(id)
        keepLocal(id, before.plus(stars, moves))
        com.alifba.alifba.presenation.garden.MyGardenKeeper.finished("game:$id", title)
        val user = uid ?: return
        saveScope.launch {
            try {
                val ref = doc(user, id)
                val old = try {
                    parse(ref.get().await().data) ?: MemoryProgress()
                } catch (e: Exception) {
                    // Offline with nothing cached: the device's copy (from before this game) stands in
                    Log.w(TAG, "Couldn't read the progress of $id before saving", e)
                    before
                }
                val next = old.plus(stars, moves)
                ref.set(
                    buildMap<String, Any> {
                        put("bestStars", next.bestStars)
                        next.bestMoves?.let { put("bestMoves", it) }
                        put("timesPlayed", next.timesPlayed)
                        put("updatedAt", FieldValue.serverTimestamp())
                    }
                ).await()
                keepLocal(id, local(id).merge(next))
            } catch (e: Exception) {
                Log.w(TAG, "Couldn't save the progress of $id", e)
            }
        }
    }

    private companion object {
        const val TAG = "Memory"
        val saveScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    }
}
