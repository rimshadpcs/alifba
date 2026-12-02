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

/** The Quran zoo's real content file, read the way the app reads its Firestore document, and the rules for its badges. */
class SafariTest {
    private fun plain(e: JsonElement): Any? = when (e) {
        is JsonNull -> null
        is JsonObject -> e.mapValues { plain(it.value) }
        is JsonArray -> e.map { plain(it) }
        is JsonPrimitive -> if (e.isString) e.content else e.booleanOrNull ?: e.longOrNull ?: e.doubleOrNull
    }

    private fun zoo(): Safari {
        val file = listOf(File("../content/activities/quran-zoo/quran-zoo.json"), File("content/activities/quran-zoo/quran-zoo.json")).first { it.exists() }
        @Suppress("UNCHECKED_CAST")
        val safari = Safari.fromFirestore("quran-zoo", plain(Json.parseToJsonElement(file.readText())) as Map<String, Any?>)
        assertNotNull("the Quran zoo can't be read", safari)
        return safari!!
    }

    @Test
    fun `the Quran zoo has five habitats in order and twenty-two animals, each in a habitat`() {
        val zoo = zoo()
        assertEquals(listOf("desert", "farm", "garden", "sky", "hills"), zoo.habitats.map { it.id })
        assertEquals(22, zoo.animals.size)
        assertEquals(listOf(5, 4, 6, 4, 3), zoo.habitats.map { zoo.animalsIn(it.id).size })
        assertEquals(2, zoo.introLines.size)
        assertEquals(8, zoo.hintAfterSeconds)
        val sheCamel = zoo.animals.first { it.id == "she-camel" }
        assertEquals("zoo_she_camel", sheCamel.sprite)
        assertEquals("cover_rock", sheCamel.cover)
        assertEquals("sticker_she_camel_zoo", sheCamel.sticker)
        assertNull(sheCamel.action)
        assertEquals(listOf("water", "march", "web", "fly", "dig"), zoo.animals.mapNotNull { it.action?.type })
        assertTrue(zoo.animals.all { it.x in 0f..1f && it.y in 0f..1f && it.story.isNotEmpty() })
    }

    @Test
    fun `a habitat's badge comes with its last animal, and the keeper badge with the last of all`() {
        val zoo = zoo()
        val hills = zoo.animalsIn("hills").map { it.id }.toSet()
        assertEquals(emptyList<String>(), zoo.badgesFor(emptySet()))
        assertEquals("all but one is not enough", emptyList<String>(), zoo.badgesFor(hills - "termite"))
        assertEquals(listOf("zoo_hills"), zoo.badgesFor(hills))
        assertEquals("ids the zoo doesn't know change nothing", listOf("zoo_hills"), zoo.badgesFor(hills + "dragon"))
        val all = zoo.animals.map { it.id }.toSet()
        assertEquals(listOf("zoo_desert", "zoo_farm", "zoo_garden", "zoo_sky", "zoo_hills", "quran_zoo_keeper"), zoo.badgesFor(all))
        assertEquals("Hill climber", zoo.badgeLabel("zoo_hills"))
        assertEquals("Quran zoo keeper", zoo.badgeLabel("quran_zoo_keeper"))
    }

    @Test
    fun `a document that is not a safari is not read as one`() {
        assertNull(Safari.fromFirestore("x", mapOf("type" to "journey")))
        assertNull(Safari.fromFirestore("x", mapOf("type" to "safari", "habitats" to emptyList<Any>(), "animals" to emptyList<Any>())))
    }
}
