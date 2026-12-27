package com.alifba.alifba.presenation.activities.treasure

import com.alifba.alifba.presenation.activities.PictureVersions
import com.alifba.alifba.presenation.activities.books.SayLine
import com.alifba.alifba.presenation.activities.safari.storageFileUrl

// Amazing Quran, the Wonder section's treasure room: activities/{id} of type "treasure-room", made to
// scripts/content-seed/activities.schema.mjs (treasureRoomSchema). A calm room round a closed Mushaf on its rehal, a
// glowing gem at each spot; tapping one plays its interaction, then its fact card opens. Progress is kept as a
// playground's is (PlaygroundStore: found, finaleDone, badge). iOS: TreasureModels.swift.

/** The hub card type that opens it */
const val TREASURE_TYPE = "treasure-room"

/** A recorded clip, relative to the activity's storagePath, and its word timings if made */
data class TreasureClip(val audio: String, val words: String?)

data class TreasureSay(val arabic: String, val transliteration: String, val meaning: String, val ref: String?)

/** One labelled step of a counter (the five prayers), and what it adds */
data class TreasureStep(val label: String, val add: Int)

/** One of the two scrolls, and its value */
data class TreasureItem(val label: String, val value: Int)

/**
 * What the child does to find a gem's fact: [type] is tap-glow, timeline, counter, slice, compare, fill, find-card,
 * find-hidden or world-lights; the other fields are the ones that type uses (see treasureInteraction in the schema).
 */
data class TreasureInteraction(
    val type: String,
    val prompt: String,
    val target: String = "",
    val reveal: String = "",
    val from: String = "",
    val to: String = "",
    val countTo: Int = 0,
    val unit: String = "",
    val visual: String = "",
    val displayText: String? = null,
    val steps: List<TreasureStep> = emptyList(),
    val slices: Int = 0,
    val items: List<TreasureItem> = emptyList(),
    val taps: Int = 0,
    val cards: Int = 0,
    val odd: Int = 0
)

data class TreasureGem(
    val id: String,
    val order: Int,
    val spot: String,
    val title: String,
    val fact: List<String>,
    val ref: String?,
    val say: TreasureSay?,
    val interaction: TreasureInteraction,
    /** By clip: title, fact, prompt, sayArabic, sayMeaning */
    val clips: Map<String, TreasureClip>
) {
    fun clip(key: String) = clips[key]?.audio
}

data class TreasureFinale(
    val lines: List<String>,
    val say: TreasureSay,
    val outro: String,
    /** By clip: text, sayArabic, sayMeaning, outro */
    val clips: Map<String, TreasureClip>
)

data class TreasureRoom(
    val id: String,
    val version: Int,
    val premium: Boolean,
    val storagePath: String,
    val title: String,
    val hintAfterSeconds: Int,
    val introLines: List<String>,
    val introClip: TreasureClip?,
    /** In their order */
    val gems: List<TreasureGem>,
    val finale: TreasureFinale,
    val badgeId: String,
    val badgeLabel: String
) {
    fun url(path: String): String = storageFileUrl(storagePath + path)
    /** One of the room's pictures, by its name (art/{name}.webp) */
    fun art(name: String): String = url("art/$name.webp")
    fun gem(id: String) = gems.firstOrNull { it.id == id }

    /** Every clip with word timings: its audio path, and its timings' path */
    val timedClips: Map<String, String>
        get() = (listOfNotNull(introClip) + gems.flatMap { it.clips.values } + finale.clips.values)
            .mapNotNull { c -> c.words?.let { c.audio to it } }.toMap()

    companion object {
        fun fromFirestore(id: String, data: Map<String, Any?>): TreasureRoom? {
            PictureVersions.note(data)
            if (data["type"] != TREASURE_TYPE) return null
            fun str(m: Map<*, *>?, k: String) = m?.get(k) as? String
            fun int(m: Map<*, *>?, k: String) = (m?.get(k) as? Number)?.toInt()
            fun strs(v: Any?) = (v as? List<*>).orEmpty().filterIsInstance<String>()
            fun clip(v: Any?): TreasureClip? = (v as? Map<*, *>)?.let { m -> str(m, "audio")?.let { TreasureClip(it, str(m, "words")) } }
            fun clips(v: Any?): Map<String, TreasureClip> = (v as? Map<*, *>).orEmpty().mapNotNull { (k, c) -> clip(c)?.let { (k as? String ?: return@mapNotNull null) to it } }.toMap()
            fun say(v: Any?): TreasureSay? = (v as? Map<*, *>)?.let { TreasureSay(str(it, "arabic").orEmpty(), str(it, "transliteration").orEmpty(), str(it, "meaning").orEmpty(), str(it, "ref")) }
            val gems = (data["gems"] as? List<*>).orEmpty().mapNotNull { raw ->
                val m = raw as? Map<*, *> ?: return@mapNotNull null
                val x = m["interaction"] as? Map<*, *> ?: return@mapNotNull null
                TreasureGem(
                    id = str(m, "id") ?: return@mapNotNull null, order = int(m, "order") ?: 0, spot = str(m, "spot").orEmpty(),
                    title = str(m, "title").orEmpty(), fact = strs(m["fact"]), ref = str(m, "ref"), say = say(m["say"]),
                    interaction = TreasureInteraction(
                        type = str(x, "type") ?: return@mapNotNull null, prompt = str(x, "prompt").orEmpty(),
                        target = str(x, "target").orEmpty(), reveal = str(x, "reveal").orEmpty(), from = str(x, "from").orEmpty(), to = str(x, "to").orEmpty(),
                        countTo = int(x, "countTo") ?: 0, unit = str(x, "unit").orEmpty(), visual = str(x, "visual").orEmpty(), displayText = str(x, "displayText"),
                        steps = (x["steps"] as? List<*>).orEmpty().mapNotNull { s -> (s as? Map<*, *>)?.let { TreasureStep(str(it, "label").orEmpty(), int(it, "add") ?: 0) } },
                        slices = int(x, "slices") ?: 0,
                        items = (x["items"] as? List<*>).orEmpty().mapNotNull { s -> (s as? Map<*, *>)?.let { TreasureItem(str(it, "label").orEmpty(), int(it, "value") ?: 0) } },
                        taps = int(x, "taps") ?: 0, cards = int(x, "cards") ?: 0, odd = int(x, "odd") ?: 0
                    ),
                    clips = clips(m["narration"])
                )
            }.sortedBy { it.order }
            if (gems.isEmpty()) return null
            val f = data["finale"] as? Map<*, *> ?: return null
            val intro = data["intro"] as? Map<*, *>
            val badge = data["badge"] as? Map<*, *>
            return TreasureRoom(
                id = id, version = (data["version"] as? Number)?.toInt() ?: 1, premium = data["premium"] == true,
                storagePath = data["storagePath"] as? String ?: return null, title = data["title"] as? String ?: "",
                hintAfterSeconds = (data["hintAfterSeconds"] as? Number)?.toInt() ?: 8,
                introLines = strs(intro?.get("lines")), introClip = clip(intro?.get("narration")),
                gems = gems,
                finale = TreasureFinale(strs(f["lines"]), say(f["say"]) ?: return null, str(f, "outro").orEmpty(), clips(f["narration"])),
                badgeId = str(badge, "id").orEmpty(), badgeLabel = str(badge, "label").orEmpty()
            )
        }
    }
}

/** Where each gem floats, as shares of the room picture (content/activities/amazing-quran/placeholders.py SPOTS) */
internal val TREASURE_SPOTS = mapOf(
    "shelf-left-1" to (0.11f to 0.26f), "shelf-left-2" to (0.11f to 0.43f), "shelf-left-3" to (0.11f to 0.60f), "floor-left" to (0.11f to 0.84f),
    "window" to (0.28f to 0.29f), "vase" to (0.28f to 0.60f), "prayer-mat" to (0.29f to 0.86f), "ceiling" to (0.50f to 0.12f),
    "drawer" to (0.62f to 0.76f), "table" to (0.76f to 0.60f), "lamp" to (0.76f to 0.27f), "globe" to (0.89f to 0.76f),
    "shelf-right-1" to (0.89f to 0.26f), "shelf-right-2" to (0.89f to 0.43f), "scroll-case" to (0.89f to 0.60f)
)

/** The room picture's floor line (the wall above it, the floor below), as a share of its height */
internal const val ROOM_FLOOR = 0.768f
