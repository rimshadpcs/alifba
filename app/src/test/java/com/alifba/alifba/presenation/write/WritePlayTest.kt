package com.alifba.alifba.presenation.write

import androidx.compose.ui.geometry.Offset
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The seven games take turns through the letters, and the five new ones can always be finished: by finding the right letters, on a short or a tall screen, after any wrong
 * ones. iOS: WritePlayTests.swift.
 */
class WritePlayTest {
    private val book = Json { ignoreUnknownKeys = true }.decodeFromString(WriteBook.serializer(), File("src/main/assets/write/write_letters.json").readText())
    private val kinds = listOf(WritePlayKind.Lantern, WritePlayKind.Frog, WritePlayKind.Basket, WritePlayKind.Cars, WritePlayKind.Clouds)

    /** The bells ring only in the double letter lessons */
    private val inLetters = WritePlayKind.entries - WritePlayKind.Bells

    @Test fun `the games take turns`() {
        val clips = book.voice!!.clips.toSet()
        for (l in book.letters) {
            assertTrue(l.name, l.plays.size == 2 && l.plays[0] != l.plays[1])
            for (c in listOf("name", "pop", "found", "catch", "caught")) assertTrue(l.clip(c), l.clip(c) in clips)
            // Both would ask to "catch every", and the koi only knows that line, so it goes first
            if (l.plays.all { it.catches }) assertEquals(l.name, WritePlayKind.Koi, l.plays[0])
        }
        for ((a, b) in book.letters.zipWithNext()) assertTrue("${a.name} and ${b.name}", a.plays.none { it in b.plays })
        for (kind in inLetters) {
            val at = book.letters.filter { kind in it.plays }.map { it.order }
            assertTrue("$kind $at", at.size == 8 && at.zipWithNext().all { (a, b) -> b - a in 3..4 })
        }
        assertEquals(listOf("meet", "trace", "clouds", "dots", "picture", "lantern", "letter", "write", "end"), WriteStep.of(book, WriteSpot.Letter(2)).map { it.name })
    }

    @Test fun `each joining lesson has a game of its own`() {
        val clips = book.voice!!.clips.toSet()
        assertEquals(inLetters.toSet(), book.joins.map { it.play }.toSet()); assertEquals(7, book.joins.size)
        for (j in book.joins) {
            assertTrue(j.name, j.otherClips(book).all { it in clips } && "join_" + j.play.name.lowercase() in WriteStep.of(book, WriteSpot.Join(j.order)).map { it.name })
            val hero = book.letter(j.hero); val hunt = WriteHunt.Join(book, hero, j.look, j.pop)
            assertTrue(j.name, (0..20).all { hunt.right(it).right && !hunt.wrong(it).right })
            if (j.play !in kinds) continue
            // Three finds, each a different shape of the letter
            assertEquals(j.name, 3, (0..2).map { hunt.right(it).letter }.toSet().size)
            val play = WritePlay.make(j.play, hunt, false).also { it.fit(460f, -20f, 314f) }; val events = run(play, 90) { help(play) }
            assertTrue(j.name, play.count == 3 && events.count { it == WritePlay.Event.Right(hero.letterClip, (it as? WritePlay.Event.Right)?.at ?: Offset.Zero) } == 3 && WritePlay.Event.Done in events)
        }
    }

    @Test fun `every picture is there`() {
        val art = WriteArt(File("src/main/assets/write/write_plays.json").readText()).book
        assertTrue(art.size > 40)
        val sizes = mapOf('M' to 2, 'L' to 2, 'C' to 6, 'Z' to 0)
        for ((name, pieces) in art) { assertTrue(name, pieces.isNotEmpty()); for (p in pieces) WriteArt.commands(p.d) { c, n -> assertEquals("$name $c", sizes[c], n.size) } }
        for (kind in kinds) {
            val play = start(kind, 460f)
            repeat(1500) {
                play.tick(1 / 30f); help(play)
                for (c in play.cels()) when (val s = c.shape) { is WriteCel.Shape.Art -> assertTrue(s.name, s.name in art); is WriteCel.Shape.Lit -> assertTrue(s.name, s.name in art); else -> Unit }
                for (t in play.tags()) assertTrue("$kind", t.x.isFinite() && t.y.isFinite() && t.r > 0)
            }
        }
    }

    private fun start(kind: WritePlayKind, h: Float, calm: Boolean = false) = WritePlay.make(kind, WriteHunt.Letter(book.letter(2)), calm).also { it.fit(h, -20f, 314f) }
    /** Finds the next right one */
    private fun help(play: WritePlay) { play.items.firstOrNull { it.find.right && it.mode == WritePlayItem.Mode.Live }?.let { play.choose(it.id) } }
    private fun run(play: WritePlay, seconds: Int, each: () -> Unit): List<WritePlay.Event> {
        val all = mutableListOf<WritePlay.Event>()
        for (i in 0 until seconds * 60) { play.tick(1 / 60f); each(); all += play.take(); if (WritePlay.Event.Done in all) break }
        return all
    }

    @Test fun `three right ones finish it`() {
        for (kind in kinds) for (h in listOf(430f, 520f)) for (calm in listOf(false, true)) {
            val play = start(kind, h, calm); val events = run(play, 90) { help(play) }
            assertTrue("$kind $h calm $calm", play.count == 3 && events.count { it is WritePlay.Event.Right } == 3 && events.count { it == WritePlay.Event.Done } == 1)
        }
    }

    @Test fun `wrong ones never count or block`() {
        for (kind in kinds) {
            val play = start(kind, 460f)
            val events = run(play, 40) { play.items.firstOrNull { !it.find.right && it.mode == WritePlayItem.Mode.Live }?.let { play.choose(it.id) } }
            // The basket may catch a right one that happens to fall on it
            assertTrue("$kind", WritePlay.Event.Wrong in events && (kind == WritePlayKind.Basket || play.count == 0))
            assertTrue("$kind", WritePlay.Event.Done in run(play, 90) { help(play) } || play.count == 3)
        }
    }

    @Test fun `a missed one comes again`() {
        for (kind in listOf(WritePlayKind.Basket, WritePlayKind.Cars)) {
            val play = start(kind, 460f); val seen = mutableSetOf<Int>()
            // The basket keeps away from the lowest right one, every car is sent on
            val events = run(play, 60) { (play as? WriteCarsPlay)?.driveAway(); if (kind == WritePlayKind.Basket) play.items.filter { it.find.right && it.mode == WritePlayItem.Mode.Live }.maxByOrNull { it.y }?.let { low -> play.press(Offset(if (low.x < 147) 294f else 0f, 0f)) }; play.items.filter { it.find.right }.mapTo(seen) { it.id } }
            assertTrue("$kind ${seen.size} ${play.items.size}", seen.size > 4 && play.items.size < 8)
            // Sending a car on is never wrong and never counts, even a right one
            if (kind == WritePlayKind.Cars) assertTrue(play.count == 0 && WritePlay.Event.Wrong !in events)
        }
    }

    /** The same moves as a child's finger, not the shortcut */
    @Test fun `a finger can play`() {
        val frog = start(WritePlayKind.Frog, 460f) as WriteFrogPlay
        frog.tick(0.1f)
        // A tap on the frog or the sky does nothing, one on a wrong letter doesn't count, and a second tap while the tongue is out waits its turn
        fun tap(p: Offset) { frog.press(p); frog.lift(p) }
        fun pause() = repeat(60) { frog.tick(1 / 60f) }
        tap(Offset(147f, 380f)); pause(); assertTrue(frog.count == 0 && frog.take().isEmpty())
        tap(frog.tagSpot(frog.items.first { !it.find.right })); pause(); assertTrue(frog.count == 0 && WritePlay.Event.Wrong in frog.take())
        frog.items.filter { it.find.right }.take(2).forEach { tap(frog.tagSpot(it)) }
        pause(); pause(); assertEquals(2, frog.count)

        val clouds = start(WritePlayKind.Clouds, 460f) as WriteCloudsPlay
        clouds.tick(0.1f)
        val c = clouds.items.first { it.find.right }; val over = Offset(150f, clouds.low + 20)
        clouds.press(c.at); clouds.drag(over); repeat(30) { clouds.tick(1 / 60f) }; clouds.lift(over)
        assertEquals(1, clouds.count)
        // Let go up in the sky, a cloud only floats back
        clouds.tick(0.1f)
        clouds.items.first { it.mode == WritePlayItem.Mode.Live }.let { clouds.press(it.at); clouds.drag(Offset(150f, 100f)); clouds.tick(0.05f); clouds.lift(Offset(150f, 100f)) }
        assertEquals(1, clouds.count)

        val lantern = start(WritePlayKind.Lantern, 460f) as WriteLanternPlay
        val f = lantern.items.first { it.find.right }; val by = Offset(f.x, f.y + 40)
        assertTrue(lantern.lit(f) == 0f)
        lantern.press(lantern.lamp); lantern.drag(by); repeat(60) { lantern.tick(1 / 60f) }; lantern.lift(by)
        assertTrue(lantern.lit(f) > 0.8f)
        lantern.press(f.at); lantern.lift(f.at)
        assertEquals(1, lantern.count)

        val cars = start(WritePlayKind.Cars, 460f) as WriteCarsPlay
        repeat(150) { cars.tick(1 / 60f) }
        cars.press(cars.items.first().at); assertEquals(1, cars.count)
        // The second is a wrong one: sent on, and the third is at the garage in no time
        fun live() = cars.items.filter { it.mode == WritePlayItem.Mode.Live }
        repeat(150) { cars.tick(1 / 60f) }
        val next = live().last(); assertTrue(!live().first().find.right && live().size == 2 && cars.hint() != null)
        cars.take(); cars.press(cars.button); assertTrue(WritePlay.Event.Wrong !in cars.take() && cars.count == 1)
        repeat(80) { cars.tick(1 / 60f) }
        assertTrue("${live().first().x}", live().first().id == next.id && next.x < 155)
        // Left alone, a car drives on by itself in the end
        repeat(480) { cars.tick(1 / 60f) }
        assertTrue(live().first().id != next.id)
    }
}
