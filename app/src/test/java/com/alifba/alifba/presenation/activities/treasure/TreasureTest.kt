package com.alifba.alifba.presenation.activities.treasure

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
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Amazing Quran's real content file, read the way the app reads its Firestore document */
class TreasureTest {
    private fun plain(e: JsonElement): Any? = when (e) {
        is JsonNull -> null
        is JsonObject -> e.mapValues { plain(it.value) }
        is JsonArray -> e.map { plain(it) }
        is JsonPrimitive -> if (e.isString) e.content else e.booleanOrNull ?: e.longOrNull ?: e.doubleOrNull
    }

    private fun room(): TreasureRoom {
        val file = listOf(File("../content/activities/amazing-quran/amazing-quran.json"), File("content/activities/amazing-quran/amazing-quran.json")).first { it.exists() }
        @Suppress("UNCHECKED_CAST")
        val r = TreasureRoom.fromFirestore("amazing-quran", plain(Json.parseToJsonElement(file.readText())) as Map<String, Any?>)
        assertNotNull("Amazing Quran can't be read", r)
        return r!!
    }

    @Test
    fun `the room has fifteen gems in order, each on its own known spot, with an interaction the apps play`() {
        val r = room()
        assertEquals(15, r.gems.size)
        assertEquals((1..15).toList(), r.gems.map { it.order })
        assertEquals(15, r.gems.map { it.spot }.toSet().size)
        assertTrue("every spot is placed", r.gems.all { it.spot in TREASURE_SPOTS })
        val played = setOf("tap-glow", "timeline", "counter", "slice", "compare", "fill", "find-card", "find-hidden", "world-lights")
        assertTrue(r.gems.all { it.interaction.type in played && it.interaction.prompt.isNotEmpty() })
        assertEquals("quran_facts", r.badgeId)
        assertEquals("Rabbi zidni 'ilma", r.finale.say.transliteration)
    }

    @Test
    fun `the five prayers' steps add up to seventeen, and the scrolls carry their numbers`() {
        val r = room()
        val prayers = r.gem("fatihah")!!.interaction
        assertEquals(listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha"), prayers.steps.map { it.label })
        assertEquals(17, prayers.steps.sumOf { it.add })
        assertEquals(listOf(286, 3), r.gem("long-short")!!.interaction.items.map { it.value })
        assertEquals("more than 6,200", r.gem("verses")!!.interaction.displayText)
        assertEquals(1, r.gem("tawbah")!!.interaction.odd)
    }
}
