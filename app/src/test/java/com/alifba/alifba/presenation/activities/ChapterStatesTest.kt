package com.alifba.alifba.presenation.activities

import org.junit.Assert.assertEquals
import org.junit.Test

class ChapterStatesTest {
    private fun chapter(n: Int) = CollectionChapter("c-$n", n, "Chapter $n", "", 5, premium = n > 1, badgeId = "c_ch$n", badgeLabel = "")
    private val four = (1..4).map(::chapter)

    @Test
    fun `only the first chapter has content`() {
        assertEquals(
            listOf(ChapterState.Current, ChapterState.ComingSoon, ChapterState.ComingSoon, ChapterState.ComingSoon),
            chapterStates(four, existing = setOf("c-1"), earned = emptySet())
        )
        assertEquals(
            listOf(ChapterState.Done, ChapterState.ComingSoon, ChapterState.ComingSoon, ChapterState.ComingSoon),
            chapterStates(four, existing = setOf("c-1"), earned = setOf("c_ch1"))
        )
    }

    @Test
    fun `chapters unlock in order`() {
        val all = four.map { it.id }.toSet()
        assertEquals(listOf(ChapterState.Current, ChapterState.Locked, ChapterState.Locked, ChapterState.Locked), chapterStates(four, all, emptySet()))
        assertEquals(listOf(ChapterState.Done, ChapterState.Current, ChapterState.Locked, ChapterState.Locked), chapterStates(four, all, setOf("c_ch1")))
        // A badge earned out of order still shows, but doesn't open what comes after a gap
        assertEquals(listOf(ChapterState.Current, ChapterState.Locked, ChapterState.Done, ChapterState.Locked), chapterStates(four, all, setOf("c_ch3")))
        assertEquals(List(4) { ChapterState.Done }, chapterStates(four, all, setOf("c_ch1", "c_ch2", "c_ch3", "c_ch4")))
    }

    @Test
    fun `a collection document is read, and anything else is refused`() {
        val doc = mapOf(
            "type" to "collection", "title" to "T", "intro" to "I", "countLabel" to "prophets",
            "finalBadge" to mapOf("id" to "c_complete", "label" to "All"),
            "chapters" to listOf(
                mapOf("id" to "c-2", "order" to 2, "title" to "Two", "subtitle" to "", "count" to 6, "premium" to true, "badge" to mapOf("id" to "c_ch2", "label" to "Two")),
                mapOf("id" to "c-1", "order" to 1, "title" to "One", "subtitle" to "", "count" to 5, "premium" to false, "badge" to mapOf("id" to "c_ch1", "label" to "One"))
            )
        )
        val c = ActivityCollection.fromFirestore("c", doc)!!
        assertEquals(listOf("c-1", "c-2"), c.chapters.map { it.id })
        assertEquals("c_complete", c.finalBadgeId)
        assertEquals("prophets", c.countLabel)
        assertEquals(true, c.chapters[1].premium)
        assertEquals(null, ActivityCollection.fromFirestore("j", mapOf("type" to "journey")))
    }
}
