package com.alifba.alifba.presenation.activities.safari

import com.alifba.alifba.presenation.activities.PictureVersions

/**
 * A safari (the Quran zoo): habitats set side by side as one wide panorama, with animals hidden
 * in it to find. Read from activities/{id}; the same fields on iOS (SafariModels.swift).
 */
data class SafariHabitat(val id: String, val title: String, val scene: String, val badgeId: String, val badgeLabel: String)

/** A button on an animal's card: a short animation in the scene ([type]), then [text]. */
data class SafariAction(val type: String, val prompt: String, val text: String, val audio: String)

data class SafariAnimal(
    val id: String,
    val habitat: String,
    /** Where it is in its own habitat's scene, 0 to 1 */
    val x: Float,
    val y: Float,
    /** What it hides behind: "dune", "rock", "palm"... */
    val hidden: String,
    val nameEn: String,
    val nameAr: String,
    val surah: String,
    val ref: String,
    val surahNamed: Boolean,
    val story: List<String>,
    val sticker: String,
    val action: SafariAction?,
    /** The recorded story, relative to the storage path; empty until it is recorded */
    val storyAudio: String
) {
    /** The name of its drawing: "she-camel" is "zoo_she_camel" */
    val sprite: String get() = "zoo_" + id.replace('-', '_')
    val cover: String get() = "cover_$hidden"
}

data class Safari(
    val id: String,
    val version: Int,
    val storagePath: String,
    val title: String,
    val introLines: List<String>,
    /** One clip for each intro line; empty where there is none */
    val introAudio: List<String>,
    val hintAfterSeconds: Int,
    val finalBadgeId: String,
    val finalBadgeLabel: String,
    val habitats: List<SafariHabitat>,
    val animals: List<SafariAnimal>
) {
    fun animalsIn(habitatId: String): List<SafariAnimal> = animals.filter { it.habitat == habitatId }

    /**
     * The badges earned with [found]: a habitat's when every animal in it is found, and the final
     * one when every animal is. In habitat order, the final badge last.
     */
    fun badgesFor(found: Set<String>): List<String> {
        val earned = habitats.filter { h -> animalsIn(h.id).let { it.isNotEmpty() && it.all { a -> a.id in found } } }.map { it.badgeId }
        return if (animals.isNotEmpty() && animals.all { it.id in found }) earned + finalBadgeId else earned
    }

    fun badgeLabel(badgeId: String): String =
        if (badgeId == finalBadgeId) finalBadgeLabel else habitats.firstOrNull { it.badgeId == badgeId }?.badgeLabel.orEmpty()

    companion object {
        /** Null when the document isn't a safari or has nothing to find. */
        fun fromFirestore(id: String, data: Map<String, Any?>): Safari? {
            PictureVersions.note(data)
            if (data["type"] != "safari") return null
            fun strings(v: Any?) = (v as? List<*>).orEmpty().filterIsInstance<String>()
            fun clip(v: Any?) = (v as? Map<*, *>)?.get("audio") as? String ?: ""
            val habitats = (data["habitats"] as? List<*>).orEmpty().mapNotNull { raw ->
                val m = raw as? Map<*, *> ?: return@mapNotNull null
                val badge = m["badge"] as? Map<*, *>
                Triple(
                    (m["order"] as? Number)?.toInt() ?: 0,
                    m["id"] as? String ?: return@mapNotNull null,
                    SafariHabitat(m["id"] as String, m["title"] as? String ?: "", m["scene"] as? String ?: "", badge?.get("id") as? String ?: "", badge?.get("label") as? String ?: "")
                )
            }.sortedBy { it.first }.map { it.third }
            val known = habitats.map { it.id }.toSet()
            val animals = (data["animals"] as? List<*>).orEmpty().mapNotNull { raw ->
                val m = raw as? Map<*, *> ?: return@mapNotNull null
                val anchor = m["anchor"] as? Map<*, *>
                val action = m["action"] as? Map<*, *>
                val narration = m["narration"] as? Map<*, *>
                SafariAnimal(
                    id = m["id"] as? String ?: return@mapNotNull null,
                    habitat = (m["habitat"] as? String)?.takeIf { it in known } ?: return@mapNotNull null,
                    x = (anchor?.get("x") as? Number)?.toFloat() ?: 0.5f,
                    y = (anchor?.get("y") as? Number)?.toFloat() ?: 0.5f,
                    hidden = m["hidden"] as? String ?: "bush",
                    nameEn = m["nameEn"] as? String ?: "",
                    nameAr = m["nameAr"] as? String ?: "",
                    surah = m["surah"] as? String ?: "",
                    ref = m["ref"] as? String ?: "",
                    surahNamed = m["surahNamed"] == true,
                    story = strings(m["story"]),
                    sticker = m["sticker"] as? String ?: "",
                    action = action?.let {
                        SafariAction(it["type"] as? String ?: "", it["prompt"] as? String ?: "", it["text"] as? String ?: "", clip(narration?.get("action")))
                    },
                    storyAudio = clip(narration?.get("story"))
                )
            }
            if (habitats.isEmpty() || animals.isEmpty()) return null
            val intro = data["intro"] as? Map<*, *>
            val introLines = strings(intro?.get("lines"))
            val introNarration = intro?.get("narration") as? Map<*, *>
            val finalBadge = data["finalBadge"] as? Map<*, *>
            return Safari(
                id = id,
                version = (data["version"] as? Number)?.toInt() ?: 1,
                storagePath = data["storagePath"] as? String ?: "",
                title = data["title"] as? String ?: "",
                introLines = introLines,
                introAudio = introLines.indices.map { clip(introNarration?.get("lines_$it")) },
                hintAfterSeconds = ((data["hintAfterSeconds"] as? Number)?.toInt() ?: 8).coerceAtLeast(1),
                finalBadgeId = finalBadge?.get("id") as? String ?: "",
                finalBadgeLabel = finalBadge?.get("label") as? String ?: "",
                habitats = habitats,
                animals = animals
            )
        }
    }
}

/** What the child has done in a safari: users/{uid}/activity_progress/{safariId}. */
data class SafariProgress(val found: Set<String> = emptySet(), val badges: Set<String> = emptySet(), val introSeen: Boolean = false)
