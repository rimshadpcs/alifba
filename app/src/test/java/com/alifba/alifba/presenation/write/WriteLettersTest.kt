package com.alifba.alifba.presenation.write

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

/** The Write tab's letters: the data is whole, and a child's unsteady finger can finish every one. iOS: WriteLettersTests.swift. */
class WriteLettersTest {
    private val book = Json { ignoreUnknownKeys = true }.decodeFromString(WriteBook.serializer(), File("src/main/assets/write/write_letters.json").readText())

    @Test fun `every letter has what its lesson needs`() {
        assertEquals((1..28).toList(), book.letters.map { it.order })
        assertEquals(listOf(1, 2, 3), book.letters.filter { it.free }.map { it.order })
        for (l in book.letters) {
            assertTrue(l.name, l.lines.isNotEmpty() && l.lookalikes.size == 3 && l.letter !in l.lookalikes)
            assertEquals(l.name, 4, (l.otherPictures + l.order).toSet().size)
            assertTrue(l.name, l.shape.isNotEmpty() && File("src/main/res/drawable-nodpi/write_shape_%02d.webp".format(l.order)).exists() && File("src/main/res/drawable-nodpi/write_dotted_%02d.webp".format(l.order)).exists())
            // The picture's square holds the whole letter, so the letter can stand exactly behind it
            assertTrue(l.name, l.span >= maxOf(l.box[2] - l.box[0], l.box[3] - l.box[1]))
            l.detective?.let { d ->
                if (d.answer == null) assertTrue(l.name, l.dots.isEmpty() && d.extraDots.isNotEmpty())
                else assertTrue(l.name, d.slots.size > 1 && d.slots.any { it.id == d.answer } && l.dots.size in d.pieces)
            }
        }
    }

    @Test fun `the path is each unit's letters then its review`() {
        assertEquals(59, book.spots.size)
        assertEquals(WriteSpot.Review(1), book.spots[7])
        assertEquals(listOf(WriteSpot.Review(4), WriteSpot.Mark(29)), book.spots.subList(31, 33))
        assertEquals(listOf(WriteSpot.Review(5), WriteSpot.Join(33)), book.spots.subList(36, 38))
        assertEquals(listOf(WriteSpot.Review(6), WriteSpot.Sound(40), WriteSpot.Sound(41), WriteSpot.Sound(42), WriteSpot.Review(7)), book.spots.takeLast(15).take(5))
        assertEquals((43..46).map { WriteSpot.Double(it) } + WriteSpot.Review(8), book.spots.takeLast(10).take(5))
        assertEquals((47..50).map { WriteSpot.First(it) } + WriteSpot.Review(9), book.spots.takeLast(5))
        assertEquals(emptyList<WriteSpot>(), book.spots.filterNot(book::isMade))
        for (u in book.units.filter { it.id < 5 }) { assertEquals(6, u.review.size); for (q in u.review) { val l = book.letter(q.letter!!); assertEquals(u.id, l.unit); if (q.kind == "dots") assertTrue(l.name, l.detective != null) } }
    }

    @Test fun `the marks' review has what each question needs`() {
        val review = book.units[4].review; val clips = book.voice!!.clips.toSet(); val all = book.marks.map { it.order }
        assertEquals(listOf("mark_faces", "mark_koi", "mark_give", "mark_hear", "mark_write", "mark_words"), review.map { it.kind })
        val q = review.associateBy { it.kind }
        // One round a mark; three for listening, each another mark
        for (r in review.filter { it.rounds.isNotEmpty() }) assertTrue(r.kind, r.rounds.map { it.mark }.let { m -> m.toSet().size == m.size && m.size == if (r.kind == "mark_hear") 3 else 4 })
        for (r in review.filter { it.kind != "mark_words" }.flatMap { it.rounds }) assertTrue(r.clip(book), r.clip(book) in clips)
        for (r in q.getValue("mark_hear").rounds) assertTrue(r.withEveryMark(book).let { c -> c[0] == r && c.map { it.mark }.toSet() == all.toSet() && c.all { it.clip(book) in clips } })
        for (r in q.getValue("mark_words").rounds) assertTrue(book.mark(r.mark).clip("word") in clips)
        val koi = q.getValue("mark_koi"); val hunted = book.mark(koi.mark!!)
        assertTrue(koi.pop.all { it.mark.isNotEmpty() } && koi.pop.map { it.mark }.toSet().size == 4 && koi.pop.filter { it.mark == hunted.mark }.let { r -> r.size >= 3 && r.all { hunted.clip(book.letter(it.letter)) in clips } })
        // The mark lands where its empty place is, inside the card, above or below
        val give = q.getValue("mark_give")
        assertEquals(give.rounds.map { it.letter }, give.on.map { it.letter })
        for ((r, on) in give.rounds.zip(give.on)) {
            val l = book.letter(r.letter); val card = giveBox(l); val b = on.line.bounds; val w = on.line.width / 2
            assertTrue(l.name, b[0] - w >= card[0] && b[1] - w >= card[1] && b[2] + w <= card[2] && b[3] + w <= card[3])
            assertTrue(l.name, if (book.mark(r.mark).kind == WriteMark.Kind.Kasra) b[1] > l.box[3] else b[3] < l.box[1])
        }
        for (r in q.getValue("mark_write").rounds) assertTrue(r.letter in book.mark(r.mark).lesson!!.write)
    }

    @Test fun `the long sounds review has what each question needs`() {
        val review = book.units[6].review; val clips = book.voice!!.clips.toSet(); val q = review.associateBy { it.kind }
        assertEquals(listOf("sound_hear", "sound_fits", "sound_catch", "sound_feed", "sound_match", "join_whole", "sound_out"), review.map { it.kind })
        for (r in review) for (c in r.joinClips(book)) assertTrue("${r.kind} $c", c in clips)
        // One of each long letter to catch, and three short leaves and three long
        assertEquals(book.sounds.map { it.long }.toSet(), q.getValue("sound_catch").rounds.mapNotNull { it.long }.toSet())
        assertEquals(listOf(3, 3), q.getValue("sound_feed").rounds.partition { it.long != null }.let { (a, b) -> listOf(a.size, b.size) })
        val fits = q.getValue("sound_fits"); for (t in fits.fits) { assertEquals(book.word(t.word).text, t.letters.joinToString("")); assertTrue(fits.from.any { book.letter(it).letter == t.letters[t.at] }) }
        assertEquals(3, q.getValue("join_whole").pen.size); assertEquals(9, book.sounds.flatMap { it.words }.size)
    }

    @Test fun `the doubles review has what each question needs`() {
        val review = book.units[7].review; val q = review.associateBy { it.kind }
        assertEquals(listOf("double_hear", "double_fits", "double_catch", "double_twins", "double_say", "join_whole", "double_out"), review.map { it.kind })
        for (c in q.getValue("double_hear").cards) assertTrue(c.sounds.toSet().size == 3 && c.right in c.sounds.indices && c.sounds.map { it.letter }.toSet().size == 1)
        // The right tile fills the gap, and only it
        for (g in q.getValue("double_fits").gaps) { assertEquals(book.word(g.word).text, g.letters.joinToString("")); assertEquals(g.word, listOf(g.right), g.sounds.indices.filter { book.word(g.word).sounds[g.at].let { s -> s.times == g.sounds[it].times && s.bell == g.sounds[it].bell } }) }
        assertTrue(q.getValue("double_catch").rounds.count { it.times == 2 } >= 3)
        assertTrue(q.getValue("double_twins").twins.all { it.toSet().size == 3 })
        for (s in q.getValue("double_say").says) assertTrue(s.word in q.getValue("double_say").words)
        val whole = q.getValue("join_whole"); assertEquals(2, whole.ends.size); assertTrue((whole.pen + whole.ends.map { it.pen }).map { it.box }.toSet().size == 1)
        assertEquals(14, q.getValue("double_out").read.flatten().map(book::word).toSet().size)
    }

    @Test fun `the last review has what each question needs`() {
        val review = book.units[8].review; val q = review.associateBy { it.kind }
        assertEquals(listOf("last_hear", "last_fits", "last_pop", "last_hop", "last_which", "last_write", "last_up"), review.map { it.kind })
        for (r in review) assertEquals(r.kind, r.clips, r.joinClips(book))
        // The right tile fills the gap, and only it
        for (b in q.getValue("last_fits").blanks) { assertEquals(book.word(b.word).text, b.letters.joinToString("")); assertEquals(b.word, listOf(b.right), b.tiles.indices.filter { b.tiles[it] == b.letters[b.at] }) }
        // The line shows only where the word before joins on
        assertEquals(listOf("ـ", "", "ـ", ""), listOf("بِ" to "ئْ", "مَا" to "ء", "سَمَ" to "ك", "وَ" to "ر").map { (a, b) -> WriteForm.line(a, b) })
        assertTrue(q.getValue("last_pop").page!!.pop.count { it.right == true } >= 3)
        for (s in q.getValue("last_hop").page!!.says) assertTrue(s.words.size == 3 && s.words.all { it.clip != null } && s.picture in listOf("in", "on", "under"))
        val whole = q.getValue("last_write").page!!.write.single(); assertEquals(1, (whole.pen + whole.last.map { it.pen }).map { it.box }.toSet().size)
        assertEquals(listOf(28, 8, 8, 5), q.getValue("last_up").sky.map { it.size }); for (w in q.getValue("last_up").read.flatten()) book.word(w)
    }

    @Test fun `the joined review has what each question needs`() {
        val review = book.units[5].review; val clips = book.voice!!.clips.toSet(); val q = review.associateBy { it.kind }
        assertEquals(listOf("join_which", "join_will", "join_koi", "join_dots", "join_whole", "join_picture"), review.map { it.kind })
        // The names, words and koi lines are all recorded already
        for (r in review) for (c in r.joinClips(book)) assertTrue("${r.kind} $c", c in clips)
        fun group(letter: Int) = book.joins.first { letter in it.letters }.order
        val which = q.getValue("join_which").which
        assertTrue(which.map { group(it.right) }.toSet().size == 4 && which.all { it.show.letter == it.right && it.from.toSet().size == 4 && it.right in it.from })
        // Two that join and two that don't
        assertEquals(listOf(true, false, true, false), q.getValue("join_will").will.map { WriteForm.joins(book.letter(it[0]).letter) })
        val koi = q.getValue("join_koi")
        assertTrue(book.joins.none { it.hero == koi.hero } && koi.swim.count { it.letter == koi.hero } >= 5 && koi.swim.any { it.letter != koi.hero })
        val dots = q.getValue("join_dots")
        assertEquals(4, dots.dots.map { group(it.letter) }.toSet().size)
        for (d in dots.dots) assertTrue(d.shape, d.shape in book.shapes && book.letter(d.letter).dots.size == d.count && d.count in dots.pieces && d.above[1] < d.below[1])
        for (r in q.getValue("join_picture").read) assertEquals(4, r.map { book.word(it).picture }.toSet().size)
    }

    /** Each letter of the whole word starts where the last one stopped, and an unsteady finger can write it */
    @Test fun `a whole word is written in one go`() {
        val q = book.units[5].review.first { it.kind == "join_whole" }; val pen = q.pen
        assertEquals(book.word(q.word!!).sounds.map { it.letter }, pen.map { it.letter }); assertEquals(1, pen.map { it.box }.toSet().size)
        val lines = pen.map { it.traced(book).lines }
        for ((a, b) in lines.zipWithNext()) assertTrue((a.map { it.points.last() }.minBy { it.x } - b[0].points.first()).getDistance() < 3)
        for (p in pen) {
            val letter = p.traced(book); val scale = WriteTraceRules.fit(letter, Size(350f, 330f), 1f, true).scale; val follow = minOf(WriteTraceRules.FOLLOW / scale, WriteTraceRules.WORD_FOLLOW)
            assertTrue(p.form, p.dots.size == book.letter(p.letter).dots.size && scale >= 0.43f)
            for (line in letter.lines) for ((wobble, step) in listOf(0f to 6f, 14f to 12f)) assertTrue("${p.form} wobble $wobble", finishes(line, scale, wobble, step, Random(5), follow))
            // Straight from its start to its end is not writing it
            for (line in letter.lines.filter { it.length > 300 }) { var cut = 0f; for (i in 0..40) cut = WriteTraceRules.pull(line, cut, line.points.first() + (line.points.last() - line.points.first()) * (i / 40f), follow); assertTrue("${p.form} can be skipped: $cut of ${line.length}", cut < line.length * 0.8f) }
        }
    }

    @Test fun `every mark has what its lesson needs`() {
        assertEquals(listOf(29, 30, 31, 32), book.marks.map { it.order })
        assertTrue(book.marks.all { it.lesson != null })
        for (m in book.marks) {
            val l = m.lesson ?: continue
            assertTrue(m.name, l.on.map { it.letter }.containsAll(l.put + l.write + l.meet))
            assertTrue(m.name, l.pages.last() == WriteMarkPage.Read && l.pages.toSet().size == l.pages.size)
            assertTrue(m.name, l.hear.all { it.toSet().size == 4 })
            // The word has this mark, and only marks they know by now
            assertTrue(m.name, l.word.sounds.any { it.mark == m.order } && l.word.sounds.all { it.mark <= m.order } && File("src/main/res/drawable-nodpi/${l.word.picture}.webp").exists())
            // Told by ear: this mark against another on the same letter, and not always the answer
            assertTrue(m.name, l.every.size == 3 && l.tell.all { r -> r.map { it.mark }.toSet().size == 2 && r.map { it.letter }.toSet().size == 1 && r.any { it.mark == m.order } } && l.tell.map { it[0].mark }.toSet().size > 1)
            assertTrue(m.name, l.pop.count { it.mark == m.mark } >= 3 && l.pop.any { it.mark != m.mark })
            for (on in l.on) {
                val b = book.letter(on.letter).box
                assertTrue("${m.name} on ${on.letter}", on.box[0] <= b[0] && on.box[2] >= b[2] && (if (m.kind == WriteMark.Kind.Kasra) on.box[1] <= b[1] && on.box[3] > b[3] else on.box[1] < b[1] && on.box[3] >= b[3]) && on.line.length > 80)
            }
        }
    }

    @Test fun `every joining lesson has what it needs`() {
        assertEquals((33..39).toList(), book.joins.map { it.order }); assertEquals((1..28).toList(), book.joins.flatMap { it.letters }.sorted())
        for (w in book.words.values) {
            assertTrue(w.say, File("src/main/res/drawable-nodpi/${w.picture}.webp").exists() && w.parts.joinToString("") == w.text && w.parts.size == w.sounds.size.coerceAtLeast(1))
            // The second word of two starts after a space
            assertTrue(w.say, w.parts.zip(w.letters(book)).all { (p, l) -> p.trim().first() == l.letter.first() })
        }
        // A word without sounds is only shown whole: no lesson builds it or reads it letter by letter
        for (name in book.joins.flatMap { listOf(it.build, it.read) } + book.sounds.flatMap { listOf(it.build, it.read) } + book.doubles.flatMap { listOfNotNull(it.build, it.read) }) assertTrue(name, book.word(name).sounds.isNotEmpty())
        for (j in book.joins) {
            assertTrue(j.name, j.pages.first() == WriteJoinPage.Push && j.pages.takeLast(4) == listOf(WriteJoinPage.Write, WriteJoinPage.Play, WriteJoinPage.Build, WriteJoinPage.Read) && j.pages.toSet().size == j.pages.size && (WriteJoinPage.Dots in j.pages) == j.dots.isNotEmpty())
            // The pushed letter lands where the word has it
            assertEquals(j.name, book.word(j.push.word).text.filter { Character.getType(it) != Character.NON_SPACING_MARK.toInt() }, j.push.before + book.letter(j.push.letter).letter + j.push.after)
            assertTrue(j.name, j.which.all { it.show.letter == it.right && it.from.toSet().size == 4 && it.right in it.from })
            assertTrue(j.name, j.find.size == 3 && j.find.all { it.at in book.word(it.word).parts.indices })
            assertTrue(j.name, j.pop.count { it.letter == j.hero } >= 3 && j.pop.any { it.letter != j.hero })
            for (d in j.dots) {
                val l = book.letter(d.letter)
                assertTrue("${j.name} ${d.shape}", d.shape in book.shapes && l.dots.size == d.count && d.count in j.pieces && d.above[1] < d.below[1] && (d.answer == "above") == (l.dots[0][1] < (l.box[1] + l.box[3]) / 2))
            }
            for (name in j.write) {
                val shape = book.shape(name); val letter = shape.traced(book); val scale = WriteTraceRules.fit(letter, Size(350f, 440f), 1f).scale
                assertEquals(name, book.letter(shape.letter).dots.size, shape.dots.size)
                for (line in letter.lines) for ((wobble, step) in listOf(0f to 6f, 14f to 12f)) assertTrue("$name wobble $wobble", finishes(line, scale, wobble, step, Random(5)))
            }
        }
    }

    @Test fun `every sound lesson has what it needs`() {
        assertEquals((40..42).toList(), book.sounds.map { it.order }); assertEquals(3, book.sounds.map { it.play }.toSet().size)
        // A shape is remembered by its number: two words with the same numbers would be traced as one
        (book.sounds.flatMap { it.pen } + book.units.flatMap { it.review }.flatMap { it.pen } + book.shapes.values).map { it.id }.let { assertEquals(it.size, it.toSet().size) }
        val fits = book.sounds.associate { it.mark to it.long }
        for (l in book.sounds) {
            assertTrue(l.name, l.pages.first() == WriteSoundPage.Pull && l.pages.takeLast(3) == listOf(WriteSoundPage.Build, WriteSoundPage.Read, WriteSoundPage.Write) && l.pages.toSet().size == l.pages.size && (WriteSoundPage.Which in l.pages) == l.which.isNotEmpty())
            assertEquals(listOf("%d-s%02d".format(l.order, l.letter), "%d-s%02d".format(l.mark, l.letter)), listOf(l.stretched(l.letter).clip(book), l.short(l.letter).clip(book)))
            // Its own sound, short and long, and neither is always the answer
            assertTrue(l.name, l.pairs.size == 3 && l.hear.size == 4 && l.hear.all { it.mark == l.mark && (it.long == null || it.long == l.long) } && l.hear.map { it.long == null }.toSet().size == 2)
            // The mark says which long letter fits
            assertTrue(l.name, l.which.all { fits[it.sound.mark] == it.sound.long && it.sound.long in it.from && it.from.toSet().size == it.from.size } && (l.pop + l.hear).all { it.long == null || fits[it.mark] == it.long })
            assertTrue(l.name, l.pop.count { it.long == l.long } >= 3 && l.pop.any { it.long != l.long })
            assertTrue(l.name, l.tap.size == 3 && l.tap.all { it.letters.joinToString("") == book.word(it.word).text && it.letters[it.at].startsWith(book.letter(l.long).letter) })
            assertTrue(l.name, l.write in book.words && listOf(l.build, l.read).all { w -> book.word(w).sounds.any { it.long == l.long } })
            // The word is written in one go: each letter that joins starts where the last one stopped
            for ((a, b) in l.pen.zipWithNext()) if (a.form == "s" || a.form == "m") assertTrue("${l.name} ${a.letter} to ${b.letter}", b.form in listOf("m", "e") && (a.traced(book).lines[0].points.last() - b.traced(book).lines[0].points.first()).getDistance() < 60)
            for (p in l.pen) {
                val letter = p.traced(book); val scale = WriteTraceRules.fit(letter, Size(350f, 330f), 1f, true).scale; val follow = minOf(WriteTraceRules.FOLLOW / scale, WriteTraceRules.WORD_FOLLOW)
                assertTrue("${l.name} ${p.letter}", p.dots.size == book.letter(p.letter).dots.size && p.form in listOf("s", "m", "e", "i"))
                for (line in letter.lines) for ((wobble, step) in listOf(0f to 6f, 14f to 12f)) assertTrue("${l.name} ${p.letter} wobble $wobble", finishes(line, scale, wobble, step, Random(5), follow))
            }
        }
    }

    @Test fun `a tap in a word finds its letter`() {
        // Three letters from the right
        val at = listOf(60f..90f, 40f..60f, 0f..40f)
        assertEquals(1, wordHit(at, 50f, 1, 9f)); assertEquals(1, wordHit(at, 66f, 1, 9f)); assertEquals(0, wordHit(at, 72f, 1, 9f)); assertEquals(2, wordHit(at, -5f, 1, 9f))
    }

    @Test fun `a tap on any letter of any word finds that letter`() {
        for (word in book.words.values) {
            // Ten wide for each character, laid out the way Android does it: the word's two ends come back swapped
            val n = word.parts.sumOf { it.length }; val width = n * 10f
            val ranges = wordRanges(word.parts, width) { if (it == 0) 0f else if (it == n) width else width - it * 10 }
            var from = 0
            word.parts.forEachIndexed { i, part ->
                val middle = width - (from + part.length / 2f) * 10; from += part.length
                for (wanted in word.parts.indices) assertEquals("${word.say}, letter $i, asked for $wanted", i, wordHit(ranges, middle, wanted, 4f))
            }
        }
    }

    /** Wobble in dp, on a phone's tracing card */
    private fun finishes(line: WriteLine, scale: Float, wobble: Float, step: Float, random: Random, follow: Float = WriteTraceRules.FOLLOW / scale): Boolean {
        var s = 0f; var off = Offset.Zero; var at = 0f
        while (at <= line.length + step) {
            off = off * 0.7f + Offset(random.nextFloat() * 2 - 1, random.nextFloat() * 2 - 1) * (wobble * 0.54f / scale)
            val q = line.point(at) + off
            s = WriteTraceRules.pull(line, s, q, follow)
            if (WriteTraceRules.ends(line, s, q, WriteTraceRules.END / scale)) return true
            at += step / scale
        }
        return false
    }

    /** The marks' lines on the writing page: a curl can be followed to its end, but not skipped over */
    @Test fun `a finger writes every mark`() {
        for (m in book.marks) for (order in m.lesson?.write.orEmpty()) {
            val lesson = m.lesson!!; val on = lesson.writing(order); val line = on.line
            val follow = WriteTraceRules.follow(line, WriteFit(on.box, Size(350f, 420f), if (lesson.writeOn == null) 30f else 18f, 1.05f).scale, 1f)
            // The whole letter shows, not only its top
            assertTrue(on.box[3] >= book.letter(order).box[3])
            var s = 0f; var at = 0f
            while (at <= line.length + 8) { s = WriteTraceRules.pull(line, s, line.point(at), follow); at += 8 }
            assertTrue("${m.name} on $order", s >= line.length - 14)
            if (m.kind != WriteMark.Kind.Damma && m.kind != WriteMark.Kind.Sukoon) continue
            var cut = 0f
            // A circle: from the green dot to its middle, and stay there
            if (line.closed) for (i in 0..60) cut = WriteTraceRules.pull(line, cut, line.points.first() + (line.middle - line.points.first()) * minOf(1f, i / 20f), follow)
            for (i in 0..30) cut = WriteTraceRules.pull(line, cut, line.points.first() + (line.points.last() - line.points.first()) * (i / 30f), follow)
            assertTrue("${m.name} on $order can be skipped", cut < line.length * 0.8f)
        }
    }

    @Test fun `an unsteady finger finishes every stroke`() {
        val random = Random(3)
        for (l in book.letters) {
            val scale = WriteTraceRules.fit(l, androidx.compose.ui.geometry.Size(350f, 440f), 1f).scale
            for (line in l.lines) for ((wobble, step) in listOf(0f to 6f, 14f to 12f, 20f to 24f)) assertTrue("${l.name} wobble $wobble", finishes(line, scale, wobble, step, random))
        }
    }

    @Test fun `a straight swipe doesn't write a curved letter`() {
        for (name in listOf("Baa", "Jeem", "Seen", "Saad", "Ain", "Qaaf", "Noon", "Yaa")) {
            val l = book.letters.first { it.name == name }; val line = l.lines[0]; var s = 0f
            for (k in 0..40) s = WriteTraceRules.pull(line, s, line.points.first() + (line.points.last() - line.points.first()) * (k / 40f), WriteTraceRules.FOLLOW)
            assertTrue(name, s < line.length * 0.8f)
        }
    }
}
