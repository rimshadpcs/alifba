package com.alifba.alifba.presenation.activities.sky

import com.alifba.alifba.presenation.activities.PictureVersions
import com.alifba.alifba.presenation.activities.safari.storageFileUrl

// The night sky, in the Wonder section: activities/{id} of type "sky", made to
// scripts/content-seed/activities.schema.mjs (skySchema). A night panorama panned by hand, a twinkling glow for each
// wonder; tapping one plays its interaction in place over the sky, then its card opens and the glow turns into a small
// gold star. Once every wonder is found: the caravan finale (find the Pole Star, lead the caravan north to the town
// gate, dawn), its words to say, the outro, the badge. Progress is kept as a playground's is (PlaygroundStore: found,
// finaleDone, badge). iOS: SkyModels.swift.

/** The hub card type that opens it */
const val SKY_TYPE = "sky"

/** A recorded clip, relative to the activity's storagePath, and its word timings if made */
data class SkyClip(val audio: String, val words: String?)

/** An ayah (or the finale's words to say) and where it's from */
data class SkyAyah(val arabic: String, val transliteration: String, val meaning: String, val ref: String)

/** One shape of stars to join, and how many stars it has */
data class SkyShape(val id: String, val label: String, val points: Int)

/** A bright star with an Arabic name */
data class SkyNamedStar(val name: String, val arabic: String, val meaning: String)

/**
 * What the child does to find a wonder: [type] is tap-light, reveal-moon, tap-glow, time-spin, connect, tap-label,
 * telescope, catch or lights-off; the other fields are the ones that type uses (see skyInteraction in the schema).
 */
data class SkyInteraction(
    val type: String,
    val prompt: String,
    /** tap-light: how many stars to light */
    val count: Int = 0,
    /** tap-glow: the pictures along the horizon */
    val targets: List<String> = emptyList(),
    /** time-spin: the star that stays still */
    val find: String = "",
    val shapes: List<SkyShape> = emptyList(),
    val stars: List<SkyNamedStar> = emptyList(),
    /** telescope: venus, mars, jupiter, saturn */
    val planets: List<String> = emptyList()
)

data class SkyWonder(
    val id: String,
    val order: Int,
    /** Where its glow sits across the panorama (0 the left end, 1 the right) */
    val position: Float,
    val title: String,
    val text: List<String>,
    val ayah: SkyAyah?,
    val interaction: SkyInteraction,
    /** By clip: title, text, prompt, ayahArabic, ayahMeaning, star_0.. */
    val clips: Map<String, SkyClip>
) {
    fun clip(key: String) = clips[key]?.audio
}

/** The caravan finale: its lines, its steps (find-pole-star, lead-caravan), the words to say and the outro */
data class SkyFinale(
    val intro: String,
    val prompt: String,
    val steps: List<String>,
    val doneLines: List<String>,
    val say: SkyAyah,
    val outro: String,
    /** By clip: intro, prompt, done, sayArabic, sayMeaning, outro */
    val clips: Map<String, SkyClip>
) {
    fun clip(key: String) = clips[key]?.audio
}

data class Sky(
    val id: String,
    val version: Int,
    val premium: Boolean,
    val storagePath: String,
    val title: String,
    val hintAfterSeconds: Int,
    val introLines: List<String>,
    val introClip: SkyClip?,
    val badgeId: String,
    val badgeLabel: String,
    /** The panorama's picture, relative to the storagePath, and how many screens (16:9) wide it is */
    val panorama: String,
    val widthScreens: Float,
    /** In their order */
    val wonders: List<SkyWonder>,
    val finale: SkyFinale
) {
    fun url(path: String): String = storageFileUrl(storagePath + path)
    /** One of the sky's pictures, by its name (art/{name}.webp) */
    fun art(name: String): String = url("art/$name.webp")
    fun wonder(id: String) = wonders.firstOrNull { it.id == id }

    /** Every clip with word timings: its audio path, and its timings' path */
    val timedClips: Map<String, String>
        get() = (listOfNotNull(introClip) + wonders.flatMap { it.clips.values } + finale.clips.values)
            .mapNotNull { c -> c.words?.let { c.audio to it } }.toMap()

    companion object {
        fun fromFirestore(id: String, data: Map<String, Any?>): Sky? {
            PictureVersions.note(data)
            if (data["type"] != SKY_TYPE) return null
            fun str(m: Map<*, *>?, k: String) = m?.get(k) as? String
            fun int(m: Map<*, *>?, k: String) = (m?.get(k) as? Number)?.toInt()
            fun strs(v: Any?) = (v as? List<*>).orEmpty().filterIsInstance<String>()
            fun maps(v: Any?) = (v as? List<*>).orEmpty().filterIsInstance<Map<*, *>>()
            fun clip(v: Any?): SkyClip? = (v as? Map<*, *>)?.let { m -> str(m, "audio")?.let { SkyClip(it, str(m, "words")) } }
            fun clips(v: Any?): Map<String, SkyClip> = (v as? Map<*, *>).orEmpty().mapNotNull { (k, c) -> clip(c)?.let { (k as? String ?: return@mapNotNull null) to it } }.toMap()
            fun ayah(v: Any?): SkyAyah? = (v as? Map<*, *>)?.let { SkyAyah(str(it, "arabic").orEmpty(), str(it, "transliteration").orEmpty(), str(it, "meaning").orEmpty(), str(it, "ref").orEmpty()) }
            val wonders = maps(data["wonders"]).mapNotNull { m ->
                val x = m["interaction"] as? Map<*, *> ?: return@mapNotNull null
                SkyWonder(
                    id = str(m, "id") ?: return@mapNotNull null, order = int(m, "order") ?: 0,
                    position = (m["position"] as? Number)?.toFloat() ?: 0.5f,
                    title = str(m, "title").orEmpty(), text = strs(m["text"]), ayah = ayah(m["ayah"]),
                    interaction = SkyInteraction(
                        type = str(x, "type") ?: return@mapNotNull null, prompt = str(x, "prompt").orEmpty(),
                        count = int(x, "count") ?: 0, targets = strs(x["targets"]), find = str(x, "find").orEmpty(),
                        shapes = maps(x["shapes"]).map { SkyShape(str(it, "id").orEmpty(), str(it, "label").orEmpty(), int(it, "points") ?: 0) },
                        stars = maps(x["stars"]).map { SkyNamedStar(str(it, "name").orEmpty(), str(it, "arabic").orEmpty(), str(it, "meaning").orEmpty()) },
                        planets = strs(x["planets"])
                    ),
                    clips = clips(m["narration"])
                )
            }.sortedBy { it.order }
            if (wonders.isEmpty()) return null
            val scene = data["scene"] as? Map<*, *> ?: return null
            val f = data["finale"] as? Map<*, *> ?: return null
            val intro = data["intro"] as? Map<*, *>
            val badge = data["badge"] as? Map<*, *>
            return Sky(
                id = id, version = (data["version"] as? Number)?.toInt() ?: 1, premium = data["premium"] == true,
                storagePath = data["storagePath"] as? String ?: return null, title = data["title"] as? String ?: "",
                hintAfterSeconds = (data["hintAfterSeconds"] as? Number)?.toInt() ?: 8,
                introLines = strs(intro?.get("lines")), introClip = clip(intro?.get("narration")),
                badgeId = str(badge, "id").orEmpty(), badgeLabel = str(badge, "label").orEmpty(),
                panorama = str(scene, "panorama") ?: return null, widthScreens = (scene["widthScreens"] as? Number)?.toFloat() ?: 3f,
                wonders = wonders,
                finale = SkyFinale(
                    intro = str(f, "intro").orEmpty(), prompt = str(f, "prompt").orEmpty(), steps = strs(f["steps"]),
                    doneLines = strs(f["doneLines"]), say = ayah(f["say"]) ?: return null, outro = str(f, "outro").orEmpty(),
                    clips = clips(f["narration"])
                )
            )
        }
    }
}

internal object SkyCopy {
    fun found(n: Int, of: Int) = "$n / $of wonders"
    const val MY_WONDERS = "My wonders"
    const val ADD = "Add to my wonders"
    const val CLOSE = "Close"
    const val HELP_CARAVAN = "Help the caravan"
    const val DONE = "Done"
    const val RESTART_BODY = "All the wonders will hide again. Your badge is safe."
}
