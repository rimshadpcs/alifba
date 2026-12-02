package com.alifba.alifba.presenation.activities.safari

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.longOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The Sunnah garden's real content file, read the way the app reads its Firestore document, and the rules for its badges. */
class GardenTest {
    private fun plain(e: JsonElement): Any? = when (e) {
        is JsonNull -> null
        is JsonObject -> e.mapValues { plain(it.value) }
        is JsonArray -> e.map { plain(it) }
        is JsonPrimitive -> if (e.isString) e.content else e.booleanOrNull ?: e.longOrNull ?: e.doubleOrNull
    }

    private fun garden(): Garden {
        val file = listOf(File("../content/activities/sunnah-garden/sunnah-garden.json"), File("content/activities/sunnah-garden/sunnah-garden.json")).first { it.exists() }
        @Suppress("UNCHECKED_CAST")
        val garden = Garden.fromFirestore("sunnah-garden", plain(Json.parseToJsonElement(file.readText())) as Map<String, Any?>)
        assertNotNull("the Sunnah garden can't be read", garden)
        return garden!!
    }

    @Test
    fun `the Sunnah garden has four beds in order, fourteen plants and three grow steps`() {
        val g = garden()
        assertEquals(listOf("trees", "vines", "herbs", "field"), g.beds.map { it.id })
        assertEquals(14, g.plants.size)
        assertEquals(listOf(5, 3, 5, 1), g.beds.map { g.plantsIn(it.id).size })
        assertEquals(listOf("seed", "water", "sun"), g.steps.map { it.id })
        val wheat = g.plants.first { it.id == "wheat" }
        assertEquals("multiply", wheat.action?.type)
        assertEquals("wheat", wheat.harvest)
        assertEquals(listOf("black-seed", "arak"), g.plants.filter { it.source == "hadith" }.map { it.id })
        assertEquals(9, g.plants.count { it.harvest.isNotEmpty() })
        assertTrue(g.plants.all { it.seed.startsWith("seed_") && it.sprout.startsWith("sprout_") && it.grown.startsWith("plant_") })
    }

    @Test
    fun `a bed's badge comes with its last plant, and the gardener badge with the last of all`() {
        val g = garden()
        assertEquals(listOf("garden_field"), g.badgesFor(setOf("wheat")))
        val vines = g.plantsIn("vines").map { it.id }.toSet()
        assertEquals(listOf("garden_vines"), g.badgesFor(vines))
        assertEquals(emptyList<String>(), g.badgesFor(vines - "gourd"))
        assertEquals(listOf("garden_trees", "garden_vines", "garden_herbs", "garden_field", "sunnah_gardener"), g.badgesFor(g.plants.map { it.id }.toSet()))
        assertEquals("Field farmer", g.badgeLabel("garden_field"))
    }

    @Test
    fun `a document that is not a garden is not read as one`() {
        assertNull(Garden.fromFirestore("x", mapOf("type" to "safari")))
    }
}
