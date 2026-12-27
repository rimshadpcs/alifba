package com.alifba.alifba.presenation.activities.safari

import com.alifba.alifba.presenation.activities.PictureVersions

/**
 * A garden (the Sunnah garden): beds set side by side as one panorama, like a safari, with plants
 * to grow. Each plant starts as an empty plot; tapping it runs the grow steps (seed, water, sun),
 * then it grows. Read from activities/{id}; the same fields on iOS (GardenModels.swift).
 */
data class GardenBed(val id: String, val title: String, val scene: String, val badgeId: String, val badgeLabel: String)

/** One of the steps every plant goes through: "seed", "water" or "sun", what the dialog says, and its clip. */
data class GardenStep(val id: String, val prompt: String, val audio: String)

data class GardenAction(val type: String, val prompt: String, val text: String, val audio: String)

data class GardenPlant(
    val id: String,
    val bed: String,
    /** Where its plot is in its own bed's scene, 0 to 1 */
    val x: Float,
    val y: Float,
    val nameEn: String,
    val nameAr: String,
    /** "quran" or "hadith" */
    val source: String,
    val ref: String,
    val story: List<String>,
    val sunnahTip: String,
    val action: GardenAction?,
    val seed: String,
    val sprout: String,
    val grown: String,
    /** What can be picked from it once grown ("dates"); empty for nothing */
    val harvest: String,
    val sticker: String,
    val storyAudio: String,
    val tipAudio: String
) {
    /** How tall it grows, as a share of the screen's height: trees tallest, herbs smallest */
    val height: Float get() = when (sprout) {
        "sprout_palm", "sprout_tree" -> 0.42f
        "sprout_vine" -> 0.32f
        "sprout_grass" -> 0.3f
        else -> 0.26f
    }
}

data class Garden(
    val id: String,
    val version: Int,
    val storagePath: String,
    val title: String,
    val introLines: List<String>,
    val introAudio: List<String>,
    val steps: List<GardenStep>,
    val hintAfterSeconds: Int,
    val finalBadgeId: String,
    val finalBadgeLabel: String,
    val beds: List<GardenBed>,
    val plants: List<GardenPlant>
) {
    fun plantsIn(bedId: String): List<GardenPlant> = plants.filter { it.bed == bedId }

    /** The badges earned with [grown]: a bed's when every plant in it has grown, and the final one when every plant has. */
    fun badgesFor(grown: Set<String>): List<String> {
        val earned = beds.filter { b -> plantsIn(b.id).let { it.isNotEmpty() && it.all { p -> p.id in grown } } }.map { it.badgeId }
        return if (plants.isNotEmpty() && plants.all { it.id in grown }) earned + finalBadgeId else earned
    }

    fun badgeLabel(badgeId: String): String =
        if (badgeId == finalBadgeId) finalBadgeLabel else beds.firstOrNull { it.badgeId == badgeId }?.badgeLabel.orEmpty()

    companion object {
        /** Null when the document isn't a garden or has nothing to grow. */
        fun fromFirestore(id: String, data: Map<String, Any?>): Garden? {
            PictureVersions.note(data)
            if (data["type"] != "garden") return null
            fun strings(v: Any?) = (v as? List<*>).orEmpty().filterIsInstance<String>()
            fun clip(v: Any?) = (v as? Map<*, *>)?.get("audio") as? String ?: ""
            val beds = (data["beds"] as? List<*>).orEmpty().mapNotNull { raw ->
                val m = raw as? Map<*, *> ?: return@mapNotNull null
                val badge = m["badge"] as? Map<*, *>
                val bedId = m["id"] as? String ?: return@mapNotNull null
                ((m["order"] as? Number)?.toInt() ?: 0) to GardenBed(bedId, m["title"] as? String ?: "", m["scene"] as? String ?: "", badge?.get("id") as? String ?: "", badge?.get("label") as? String ?: "")
            }.sortedBy { it.first }.map { it.second }
            val known = beds.map { it.id }.toSet()
            val plants = (data["plants"] as? List<*>).orEmpty().mapNotNull { raw ->
                val m = raw as? Map<*, *> ?: return@mapNotNull null
                val anchor = m["anchor"] as? Map<*, *>
                val sprites = m["sprites"] as? Map<*, *>
                val action = m["action"] as? Map<*, *>
                val narration = m["narration"] as? Map<*, *>
                GardenPlant(
                    id = m["id"] as? String ?: return@mapNotNull null,
                    bed = (m["bed"] as? String)?.takeIf { it in known } ?: return@mapNotNull null,
                    x = (anchor?.get("x") as? Number)?.toFloat() ?: 0.5f,
                    y = (anchor?.get("y") as? Number)?.toFloat() ?: 0.6f,
                    nameEn = m["nameEn"] as? String ?: "",
                    nameAr = m["nameAr"] as? String ?: "",
                    source = m["source"] as? String ?: "quran",
                    ref = m["ref"] as? String ?: "",
                    story = strings(m["story"]),
                    sunnahTip = m["sunnahTip"] as? String ?: "",
                    action = action?.let { GardenAction(it["type"] as? String ?: "", it["prompt"] as? String ?: "", it["text"] as? String ?: "", clip(narration?.get("action"))) },
                    seed = sprites?.get("seed") as? String ?: "",
                    sprout = sprites?.get("sprout") as? String ?: "",
                    grown = sprites?.get("grown") as? String ?: "",
                    harvest = m["harvest"] as? String ?: "",
                    sticker = m["sticker"] as? String ?: "",
                    storyAudio = clip(narration?.get("story")),
                    tipAudio = clip(narration?.get("tip"))
                )
            }
            if (beds.isEmpty() || plants.isEmpty()) return null
            val intro = data["intro"] as? Map<*, *>
            val introLines = strings(intro?.get("lines"))
            val introNarration = intro?.get("narration") as? Map<*, *>
            val finalBadge = data["finalBadge"] as? Map<*, *>
            return Garden(
                id = id,
                version = (data["version"] as? Number)?.toInt() ?: 1,
                storagePath = data["storagePath"] as? String ?: "",
                title = data["title"] as? String ?: "",
                introLines = introLines,
                introAudio = introLines.indices.map { clip(introNarration?.get("lines_$it")) },
                steps = (data["growSteps"] as? List<*>).orEmpty().mapNotNull { raw ->
                    val m = raw as? Map<*, *> ?: return@mapNotNull null
                    GardenStep(m["id"] as? String ?: return@mapNotNull null, m["prompt"] as? String ?: "", clip(m["narration"]))
                },
                hintAfterSeconds = ((data["hintAfterSeconds"] as? Number)?.toInt() ?: 8).coerceAtLeast(1),
                finalBadgeId = finalBadge?.get("id") as? String ?: "",
                finalBadgeLabel = finalBadge?.get("label") as? String ?: "",
                beds = beds,
                plants = plants
            )
        }
    }
}

/** What the child has done in a garden: users/{uid}/activity_progress/{gardenId}. */
data class GardenProgress(val grown: Set<String> = emptySet(), val harvest: Set<String> = emptySet(), val badges: Set<String> = emptySet())
