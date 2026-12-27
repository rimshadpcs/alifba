package com.alifba.alifba.presenation.activities.ordertimeline

import com.alifba.alifba.presenation.activities.PictureVersions
import android.content.Context
import androidx.compose.ui.graphics.Color
import com.alifba.alifba.presenation.activities.play.PlayCompletionStore
import com.alifba.alifba.presenation.activities.play.playShuffle
import com.alifba.alifba.presenation.activities.safari.storageFileUrl
import kotlin.random.Random

// The Play section's "put in order" games: games/{id} of type "order-timeline", made to
// scripts/content-seed/games.schema.mjs (orderTimelineSchema). One engine plays every one of them (Prophets in order
// first): rounds of cards to put in order along a trail of slots, earliest at the left. The slots fill left to right
// only: the earliest card left in the tray snaps in, anything else slides back, no penalty. A lightbulb (and a wait, and
// two wrong tries in a row) gives the next card's hint. Every open picks the cards afresh; nothing about the layout is
// saved. Progress (users/{uid}/game_progress/{id}: completed) is kept by OrderTimelineStore, only at the finish. No
// picture files: the stickers are drawn by the app (drawNamedSprite), and so are the trail and its slots.
// iOS: OrderTimelineModels.swift.

/** The hub card type that opens an order-timeline game; the card's id is its games/{id} document */
const val ORDER_TIMELINE_TYPE = "order-timeline"

/** One card: a sticker, the English and Arabic name, its border colour, its era (the order), and its hint */
data class OrderCard(
    val id: String,
    val name: String,
    val nameAr: String,
    /** A sticker the app draws by name (drawNamedSprite) */
    val art: String,
    /** Cards are put in order of era; cards sharing an era never meet in a round */
    val era: Int,
    val colour: Color,
    val hint: String,
    /** The hint's recorded clip, relative to the storagePath; null while not recorded (then nothing plays) */
    val hintAudio: String?
)

data class OrderTimelineGame(
    val id: String,
    val version: Int,
    val premium: Boolean,
    val storagePath: String,
    val title: String,
    val intro: String,
    val introAudio: String?,
    /** A hint comes by itself after this long without a right placement */
    val hintAfterSeconds: Int,
    val rounds: Int,
    val cardsPerRound: Int,
    /** True for "deal": "in-order": round n is the n-th run of cardsPerRound cards by era, so a game walks the whole line */
    val inOrder: Boolean,
    val doneText: String,
    val doneAudio: String?,
    val cards: List<OrderCard>
) {
    fun url(path: String): String = storageFileUrl(storagePath + path)

    fun card(id: String): OrderCard? = cards.firstOrNull { it.id == id }

    /** Every clip the game can play, to fetch ahead of time; only entries with an "audio" field */
    val allClips: List<String> get() = listOfNotNull(introAudio, doneAudio) + cards.mapNotNull { it.hintAudio }

    companion object {
        fun fromFirestore(id: String, data: Map<String, Any?>): OrderTimelineGame? {
            PictureVersions.note(data)
            if (data["type"] != ORDER_TIMELINE_TYPE) return null
            fun str(m: Map<*, *>?, k: String) = (m?.get(k) as? String)?.takeIf { it.isNotBlank() }
            fun int(k: String) = (data[k] as? Number)?.toInt()
            // A narration entry is {tts, audio?}: only recorded audio is played
            fun audio(m: Map<*, *>?, k: String) = str(m?.get(k) as? Map<*, *>, "audio")
            val cards = (data["prophets"] as? List<*>).orEmpty().filterIsInstance<Map<*, *>>().mapNotNull { c ->
                OrderCard(
                    id = str(c, "id") ?: return@mapNotNull null,
                    name = str(c, "name") ?: return@mapNotNull null,
                    nameAr = str(c, "nameAr").orEmpty(),
                    art = str(c, "art") ?: return@mapNotNull null,
                    era = (c["era"] as? Number)?.toInt() ?: return@mapNotNull null,
                    colour = parseColour(str(c, "colour")) ?: Color(0xFFF2D38A),
                    hint = str(c, "hint").orEmpty(),
                    hintAudio = audio(c["narration"] as? Map<*, *>, "hint")
                )
            }.distinctBy { it.id }
            // A round needs one card from each of cardsPerRound different eras
            val perRound = (int("cardsPerRound") ?: 4).coerceAtLeast(2)
            if (cards.map { it.era }.distinct().size < perRound) return null
            val narration = data["narration"] as? Map<*, *>
            return OrderTimelineGame(
                id = id,
                version = int("version") ?: 1,
                premium = data["premium"] == true,
                storagePath = data["storagePath"] as? String ?: return null,
                title = data["title"] as? String ?: "",
                intro = data["intro"] as? String ?: "",
                introAudio = audio(narration, "intro"),
                hintAfterSeconds = (int("hintAfterSeconds") ?: 10).coerceAtLeast(3),
                rounds = (int("rounds") ?: 1).coerceAtLeast(1),
                cardsPerRound = perRound,
                inOrder = data["deal"] == "in-order",
                doneText = data["doneText"] as? String ?: "",
                doneAudio = audio(narration, "done"),
                cards = cards
            )
        }

        /** "#RRGGBB" to a colour, or null */
        private fun parseColour(hex: String?): Color? {
            if (hex == null || !Regex("^#[0-9A-Fa-f]{6}$").matches(hex)) return null
            return Color(0xFF000000 or hex.substring(1).toLong(16))
        }
    }
}

/** One round: the right order (by era, earliest first) and the tray's shuffled order, left to right, as card ids */
data class OrderRound(val order: List<String>, val tray: List<String>)

/**
 * Deals a game, on every open and every "Play again". In order ("deal": "in-order"): round n holds the n-th run of
 * cardsPerRound cards by era, so the game walks the whole line once. Otherwise, for each round: cardsPerRound different
 * eras at random (a Fisher–Yates shuffle of the eras, those with a card not used yet in this game first, then the first
 * ones), then one card at random from each (an unused one when the era has any), so no card comes back while there are
 * others not yet seen. The right order is
 * by era; the tray is the round's cards shuffled again until it is well mixed (trayWellMixed). The last deal of each game
 * is kept in memory only (never saved), and a deal that comes out the same as it is dealt again. iOS: OrderDeck.
 */
internal object OrderDeck {
    private val lastDeals = mutableMapOf<String, List<OrderRound>>()

    fun deal(game: OrderTimelineGame, random: Random = Random.Default): List<OrderRound> {
        val last = lastDeals[game.id]
        var deal = dealOnce(game, random)
        while (deal == last) deal = dealOnce(game, random)
        lastDeals[game.id] = deal
        return deal
    }

    private fun dealOnce(game: OrderTimelineGame, random: Random): List<OrderRound> {
        val used = mutableSetOf<String>()
        val eras = game.cards.map { it.era }.distinct()
        // In order: the cards by era, cut into runs of cardsPerRound (a short last run is dropped)
        val runs = game.cards.sortedBy { it.era }.chunked(game.cardsPerRound).filter { it.size == game.cardsPerRound }
        val roundCount = if (game.inOrder) minOf(game.rounds, runs.size) else game.rounds
        return List(roundCount) { index ->
            val picked = if (game.inOrder) runs[index] else {
                // Eras that still have an unused card come first, so no card comes back while others haven't been seen
                val (fresh, spent) = playShuffle(eras, random).partition { era -> game.cards.any { it.era == era && it.id !in used } }
                (fresh + spent).take(game.cardsPerRound).map { era ->
                    val inEra = game.cards.filter { it.era == era }
                    val unused = inEra.filter { it.id !in used }.ifEmpty { inEra }
                    playShuffle(unused, random).first()
                }
            }
            used += picked.map { it.id }
            val order = picked.sortedBy { it.era }.map { it.id }
            var tray = playShuffle(order, random)
            var tries = 0
            while (!trayWellMixed(order, tray) && tries++ < MIX_TRIES) tray = playShuffle(order, random)
            OrderRound(order, tray)
        }
    }

    /**
     * The tray isn't already in the right order, and at most one card stands at its own slot's place (the same idea as
     * match-lines' well mixed rounds: no answer straight across). iOS: trayWellMixed.
     */
    internal fun trayWellMixed(order: List<String>, tray: List<String>): Boolean {
        if (tray == order) return false
        return tray.indices.count { tray[it] == order[it] } <= 1
    }

    /** Well mixed trays are most of them, so this is never reached in practice */
    private const val MIX_TRIES = 500
}

/**
 * Keeps which order-timeline games have been finished (PlayCompletionStore): users/{uid}/game_progress/{gameId}
 * { completed: true, updatedAt } and a device copy for the hub card's tick. iOS: OrderTimelineStore.
 */
class OrderTimelineStore(context: Context) : PlayCompletionStore(context, "order_timeline_progress")
