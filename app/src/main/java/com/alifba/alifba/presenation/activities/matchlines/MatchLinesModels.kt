package com.alifba.alifba.presenation.activities.matchlines

import com.alifba.alifba.presenation.activities.PictureVersions
import android.content.Context
import androidx.compose.ui.graphics.Color
import com.alifba.alifba.presenation.activities.play.PlayCompletionStore
import com.alifba.alifba.presenation.activities.safari.storageFileUrl
import kotlin.math.abs
import kotlin.random.Random

// The Play section's "draw the line" games: games/{id} of type "match-lines", made to scripts/content-seed/games.schema.mjs
// (matchLinesSchema). One engine plays every one of them (Prophets and their signs first; Months and moments later):
// rounds of names on the left and signs on the right; the child draws a line from each name to its sign. A right join
// snaps and stays; a wrong one shrinks back, no penalty. A lightbulb (and a wait, and two wrong tries) gives a pair's
// clue. Every open picks the pairs afresh; nothing about the layout is saved. Progress (users/{uid}/game_progress/{id}:
// completed) is kept by MatchLinesStore, only at the finish. iOS: MatchLinesModels.swift.

/** The hub card type that opens a match-lines game; the card's id is its games/{id} document */
const val MATCH_LINES_TYPE = "match-lines"

/** One pair: a name card on the left, its sign card on the right, and the clue that points to it */
data class LinePair(
    val id: String,
    /** The name card: English, Arabic (right to left), and its border colour */
    val text: String,
    val textAr: String,
    val colour: Color,
    /** The sign card: a sticker the app draws by name (drawNamedSprite), and its label */
    val art: String,
    val label: String,
    val clue: String,
    /** The clue's recorded clip, relative to the storagePath; null while not recorded (then nothing plays) */
    val clueAudio: String?
)

data class MatchLinesGame(
    val id: String,
    val version: Int,
    val premium: Boolean,
    val storagePath: String,
    val title: String,
    val intro: String,
    val introAudio: String?,
    /** A clue comes by itself after this long with no joins */
    val hintAfterSeconds: Int,
    val rounds: Int,
    val pairsPerRound: Int,
    /** Picture name of the name cards' soft background: art/{nameCard}.webp */
    val nameCard: String,
    val pairs: List<LinePair>
) {
    fun url(path: String): String = storageFileUrl(storagePath + path)

    /** One of the game's pictures, by its name (art/{name}.webp) */
    fun art(name: String): String = url("art/$name.webp")

    fun pair(id: String): LinePair? = pairs.firstOrNull { it.id == id }

    /** Every clip the game can play, to fetch ahead of time; only entries with an "audio" field */
    val allClips: List<String> get() = listOfNotNull(introAudio) + pairs.mapNotNull { it.clueAudio }

    companion object {
        fun fromFirestore(id: String, data: Map<String, Any?>): MatchLinesGame? {
            PictureVersions.note(data)
            if (data["type"] != MATCH_LINES_TYPE) return null
            fun str(m: Map<*, *>?, k: String) = (m?.get(k) as? String)?.takeIf { it.isNotBlank() }
            fun int(k: String) = (data[k] as? Number)?.toInt()
            // A narration entry is {tts, audio?}: only recorded audio is played
            fun audio(m: Map<*, *>?, k: String) = str(m?.get(k) as? Map<*, *>, "audio")
            val pairs = (data["pairs"] as? List<*>).orEmpty().filterIsInstance<Map<*, *>>().mapNotNull { p ->
                val left = p["left"] as? Map<*, *> ?: return@mapNotNull null
                val right = p["right"] as? Map<*, *> ?: return@mapNotNull null
                LinePair(
                    id = str(p, "id") ?: return@mapNotNull null,
                    text = str(left, "text") ?: return@mapNotNull null,
                    textAr = str(left, "textAr").orEmpty(),
                    colour = parseColour(str(left, "colour")) ?: Color(0xFFF2D38A),
                    art = str(right, "art") ?: return@mapNotNull null,
                    label = str(right, "label").orEmpty(),
                    clue = str(p, "clue").orEmpty(),
                    clueAudio = audio(p["narration"] as? Map<*, *>, "clue")
                )
            }.distinctBy { it.id }
            val perRound = (int("pairsPerRound") ?: 4).coerceAtLeast(2)
            // As many whole rounds as the pool can fill (the schema asks for enough pairs for all of them)
            val rounds = (int("rounds") ?: 1).coerceAtMost(pairs.size / perRound)
            if (rounds < 1) return null
            return MatchLinesGame(
                id = id,
                version = int("version") ?: 1,
                premium = data["premium"] == true,
                storagePath = data["storagePath"] as? String ?: return null,
                title = data["title"] as? String ?: "",
                intro = data["intro"] as? String ?: "",
                introAudio = audio(data["narration"] as? Map<*, *>, "intro"),
                hintAfterSeconds = (int("hintAfterSeconds") ?: 10).coerceAtLeast(3),
                rounds = rounds,
                pairsPerRound = perRound,
                nameCard = data["nameCard"] as? String ?: return null,
                pairs = pairs
            )
        }

        /** "#RRGGBB" to a colour, or null */
        private fun parseColour(hex: String?): Color? {
            if (hex == null || !Regex("^#[0-9A-Fa-f]{6}$").matches(hex)) return null
            return Color(0xFF000000 or hex.substring(1).toLong(16))
        }
    }
}

/** One round: its pair ids in the order they stand in each column, top to bottom */
data class LinesRound(val left: List<String>, val right: List<String>)

/**
 * Deals a game: rounds x pairsPerRound pairs picked at random from the pool (a Fisher–Yates shuffle of the pool on the
 * system's random generator, then the first ones), split in order into rounds, and each round's left and right columns
 * shuffled separately (Fisher–Yates each), the signs again until the round is well mixed (wellMixed: no answer straight
 * across, and not all lines parallel). On every open and every "Play again". The last deal of each game is kept in
 * memory only (never saved), and a deal that comes out the same as it is dealt again. iOS: LinesDeck.
 */
internal object LinesDeck {
    private val lastDeals = mutableMapOf<String, List<LinesRound>>()

    fun deal(game: MatchLinesGame, random: Random = Random.Default): List<LinesRound> {
        val last = lastDeals[game.id]
        var deal = dealOnce(game, random)
        while (deal == last) deal = dealOnce(game, random)
        lastDeals[game.id] = deal
        return deal
    }

    private fun dealOnce(game: MatchLinesGame, random: Random): List<LinesRound> {
        val picked = shuffle(game.pairs.map { it.id }, random).take(game.rounds * game.pairsPerRound)
        return picked.chunked(game.pairsPerRound).map { ids ->
            val left = shuffle(ids, random)
            // The signs are shuffled again until the round is well mixed (shuffled apart, many answers were straight across)
            var right = shuffle(ids, random)
            var tries = 0
            while (!wellMixed(left, right) && tries++ < MIX_TRIES) right = shuffle(ids, random)
            LinesRound(left, right)
        }
    }

    /**
     * No answer is straight across (no pair on the same row in both columns); with three or more rows, not every line
     * runs the same way by the same amount (all parallel), and at least one line crosses two rows or more. iOS: wellMixed.
     */
    internal fun wellMixed(left: List<String>, right: List<String>): Boolean {
        val shifts = left.mapIndexed { row, id -> right.indexOf(id) - row }
        if (shifts.any { it == 0 }) return false
        if (left.size >= 3 && (shifts.distinct().size == 1 || shifts.none { abs(it) >= 2 })) return false
        return true
    }

    /** Well mixed orders are common (for four rows, most derangements qualify), so this is never reached in practice */
    private const val MIX_TRIES = 500

    /** Fisher–Yates, written out: from the end, swap each place with a random place at or before it */
    private fun shuffle(items: List<String>, random: Random): List<String> {
        val list = items.toMutableList()
        for (i in list.lastIndex downTo 1) {
            val j = random.nextInt(i + 1)
            val t = list[i]
            list[i] = list[j]
            list[j] = t
        }
        return list
    }
}

/**
 * Keeps which match-lines games have been finished (PlayCompletionStore): users/{uid}/game_progress/{gameId}
 * { completed: true, updatedAt } and a device copy for the hub card's tick. iOS: MatchLinesStore.
 */
class MatchLinesStore(context: Context) : PlayCompletionStore(context, "match_lines_progress")
