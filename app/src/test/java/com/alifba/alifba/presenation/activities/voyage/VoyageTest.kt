package com.alifba.alifba.presenation.activities.voyage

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

/** Wonders of water's real content file, read the way the app reads its Firestore document. */
class VoyageTest {
    private fun plain(e: JsonElement): Any? = when (e) {
        is JsonNull -> null
        is JsonObject -> e.mapValues { plain(it.value) }
        is JsonArray -> e.map { plain(it) }
        is JsonPrimitive -> if (e.isString) e.content else e.booleanOrNull ?: e.longOrNull ?: e.doubleOrNull
    }

    private fun voyage(): Voyage {
        val file = listOf(File("../content/activities/wonders-of-water/wonders-of-water.json"), File("content/activities/wonders-of-water/wonders-of-water.json")).first { it.exists() }
        @Suppress("UNCHECKED_CAST")
        val v = Voyage.fromFirestore("wonders-of-water", plain(Json.parseToJsonElement(file.readText())) as Map<String, Any?>)
        assertNotNull("Wonders of water can't be read", v)
        return v!!
    }

    @Test
    fun `fifteen wonders in four zones along six joined segments`() {
        val v = voyage()
        assertEquals(15, v.wonders.size)
        assertEquals(listOf("coast", "surface", "underwater", "deep"), v.zones.map { it.id })
        assertEquals(listOf("shore", "cliffs", "open-sea", "reef", "deep", "sunset"), v.segments.map { it.id })
        // The segments run end to end from 0 to 1, each holding its own wonders
        assertEquals(0f, v.segments.first().from, 0f)
        assertEquals(1f, v.segments.last().to, 0f)
        v.segments.zipWithNext().forEach { (a, b) -> assertEquals(a.to, b.from, 1e-6f) }
        for (w in v.wonders) assertEquals("${w.id} is in the wrong segment", w.segment, v.segmentAt(w.position).id)
        // Only the deep segment is dark, and the deep wonder is in it
        assertEquals(listOf("deep"), v.segments.filter { it.dark }.map { it.id })
        assertTrue(v.segmentAt(v.wonders.first { it.id == "deep-dark" }.position).dark)
    }

    @Test
    fun `every wonder has its story, action and sticker, and the whale its dua`() {
        val v = voyage()
        for (w in v.wonders) {
            assertTrue(w.id, w.story.isNotEmpty() && w.action.type.isNotEmpty() && w.sticker.startsWith("sticker_"))
            assertEquals("audio/${w.id}_story.mp3", w.storyAudio)
            assertEquals("audio/${w.id}_action.mp3", w.action.audio)
        }
        val say = v.wonders.first { it.id == "whale" }.say
        assertNotNull(say)
        assertEquals("audio/whale_say_arabic.mp3", say!!.arabicAudio)
        assertEquals("audio/whale_say_meaning.mp3", say.meaningAudio)
    }

    @Test
    fun `a zone's badge for all its wonders, and water_explorer for all fifteen`() {
        val v = voyage()
        val coast = v.wondersIn("coast").map { it.id }.toSet()
        assertEquals(listOf("water_coast"), v.badgesFor(coast))
        assertEquals(listOf("water_coast", "water_surface", "water_underwater", "water_deep", "water_explorer"), v.badgesFor(v.wonders.map { it.id }.toSet()))
    }
}
