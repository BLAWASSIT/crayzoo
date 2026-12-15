package com.crayzoo.coloring.kids.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CatalogTest {
    @Test fun fortyActivitiesWithUniqueIds() {
        assertEquals(40, Catalog.all.size)
        assertEquals(40, Catalog.all.map { it.id }.toSet().size)
    }

    @Test fun openTilesShowEveryCategory() {
        val open = Catalog.all.take(Catalog.OPEN_AT_START).map { it.category }.toSet()
        assertEquals(Category.entries.toSet(), open)
    }

    @Test fun unlocksGrowWithPlayAndStopAtTheEnd() {
        assertEquals(20, Unlocks.openCount(0, 0))
        assertEquals(23, Unlocks.openCount(2, 1))
        assertEquals(40, Unlocks.openCount(500, 0))
        assertTrue(Unlocks.isOpen(19, 0, 0))
        assertFalse(Unlocks.isOpen(20, 0, 0))
    }
}

class AdPacingTest {
    private val min = AdPacing.MIN_GAP_MS

    @Test fun noAdsBeforeTwoActivitiesOrWhenRemoved() {
        assertFalse(AdPacing.interstitialDue(false, 1, 10 * min, 0, 0))
        assertFalse(AdPacing.interstitialDue(true, 9, 10 * min, 0, 0))
        assertTrue(AdPacing.interstitialDue(false, 2, 10 * min, 0, 0))
    }

    @Test fun waitsThreeMinutesSinceLaunchAndSinceLastAd() {
        assertFalse(AdPacing.interstitialDue(false, 5, 1000 + min - 1, 0, 1000))
        assertTrue(AdPacing.interstitialDue(false, 5, 1000 + min, 0, 1000))
        assertFalse(AdPacing.interstitialDue(false, 5, 5000 + min - 1, 5000, 0))
    }
}

class QuizTest {
    private val variants = Catalog.all.filter { it.kind == Kind.QUIZ }.map { it.variant }

    @Test fun everyQuizMakesValidQuestionsAtEveryLevel() {
        for (lang in Lang.entries) for (v in variants) for (level in 0..2) {
            val maker = QuizMaker(Random(level * 31 + v.hashCode()), lang)
            repeat(200) {
                val q = maker.make(v, level)
                assertTrue(q.answer in q.choices.indices)
                assertEquals(q.choices.size, q.choices.distinct().size)
            }
        }
    }

    @Test fun countingAnswerIsTheNumberShown() {
        val maker = QuizMaker(Random(1), Lang.EN)
        repeat(100) {
            val q = maker.make("count", 2)
            val group = q.picture.single() as Visual.Group
            assertEquals(group.count, (q.choices[q.answer] as Visual.Num).n)
        }
    }

    @Test fun sumsAddUp() {
        val maker = QuizMaker(Random(2), Lang.FR)
        repeat(100) {
            val q = maker.make("sums", 1)
            val a = (q.picture[0] as Visual.Group).count
            val b = (q.picture[2] as Visual.Group).count
            assertEquals(a + b, (q.choices[q.answer] as Visual.Num).n)
        }
    }

    @Test fun compareAnswerHasMore() {
        val maker = QuizMaker(Random(3), Lang.EN)
        repeat(100) {
            val q = maker.make("compare", 1)
            val counts = q.choices.map { (it as Visual.Group).count }
            assertEquals(counts.max(), counts[q.answer])
        }
    }

    @Test fun firstLetterFollowsTheLanguage() {
        assertEquals('A', Thing.APPLE.firstLetter(Lang.EN))
        assertEquals('P', Thing.APPLE.firstLetter(Lang.FR))
        assertEquals('E', Thing.STAR.firstLetter(Lang.FR))
        assertEquals('O', Thing.EGG.firstLetter(Lang.FR))
        assertEquals('C', Thing.HEART.firstLetter(Lang.FR))
    }

    @Test fun patternAnswerContinuesTheSequence() {
        val maker = QuizMaker(Random(4), Lang.EN)
        repeat(100) {
            val q = maker.make("pattern", 1)
            val seq = q.picture.filterIsInstance<Visual.Balloon>().map { it.color }
            val unit = seq.indices.first { n -> n > 0 && seq.indices.all { seq[it] == seq[it % n] } }
            assertEquals(seq[seq.size % unit], (q.choices[q.answer] as Visual.Balloon).color)
        }
    }

    @Test fun oddOneIsTheOnlyDifferentThing() {
        val maker = QuizMaker(Random(5), Lang.EN)
        repeat(100) {
            val q = maker.make("odd_one_out", 1)
            val things = q.choices.map { (it as Visual.Item).thing }
            val odd = things[q.answer]
            assertEquals(1, things.count { it == odd })
            assertEquals(1, things.toSet().size - 1)
        }
    }

    @Test fun roundHasNoBackToBackRepeat() {
        val r = QuizMaker(Random(6), Lang.EN).round("colors", 0, 8)
        for (i in 1 until r.size) assertTrue(r[i] != r[i - 1])
    }
}

class MazeTest {
    @Test fun everyMazeIsSolvableAndAPerfectMaze() {
        for (seed in 0 until 50) {
            val m = Maze(7, 5, Random(seed))
            val path = m.solve()
            assertEquals(0, path.first())
            assertEquals(m.cols * m.rows - 1, path.last())
            // A perfect maze on n cells has exactly n - 1 open passages.
            var open = 0
            for (y in 0 until m.rows) for (x in 0 until m.cols) {
                if (m.canMove(x, y, 1)) open++
                if (m.canMove(x, y, 2)) open++
            }
            assertEquals(m.cols * m.rows - 1, open)
        }
    }

    @Test fun wallsAreSymmetric() {
        val m = Maze(6, 6, Random(9))
        for (y in 0 until 6) for (x in 0 until 5) assertEquals(m.canMove(x, y, 1), m.canMove(x + 1, y, 3))
    }
}

class MemoryTest {
    @Test fun matchingAllPairsFinishes() {
        val g = Memory(4, Random(1))
        assertEquals(8, g.cards.size)
        val byThing = g.cards.indices.groupBy { g.cards[it] }
        for ((_, idx) in byThing) {
            assertEquals(Memory.Result.FIRST, g.flip(idx[0]))
            assertEquals(Memory.Result.MATCH, g.flip(idx[1]))
        }
        assertTrue(g.done)
        assertEquals(4, g.moves)
    }

    @Test fun missLeavesCardsHiddenAndSameCardIsIgnored() {
        val g = Memory(3, Random(2))
        val a = 0
        val b = g.cards.indices.first { g.cards[it] != g.cards[a] }
        g.flip(a)
        assertEquals(Memory.Result.IGNORED, g.flip(a))
        assertEquals(Memory.Result.MISS, g.flip(b))
        assertFalse(g.faceUp(a) || g.faceUp(b))
    }
}

class TraceTest {
    private fun traceAll(glyph: Glyph): TraceProgress {
        val t = TraceProgress(glyph)
        for (s in t.strokes) for (p in s) t.touch(p.x, p.y)
        return t
    }

    @Test fun followingEveryGlyphFinishesIt() {
        for (g in Glyphs.letters + Glyphs.digits + Glyphs.shapes) assertTrue(g.label, traceAll(g).done)
    }

    @Test fun glyphsStayInsideTheBox() {
        for (g in Glyphs.letters + Glyphs.digits + Glyphs.shapes) for (s in g.strokes) for (p in s) {
            assertTrue(g.label, p.x in -0.01f..1.01f && p.y in -0.01f..1.01f)
        }
    }

    @Test fun touchingFarAwayDoesNothing() {
        val t = TraceProgress(Glyphs.letters[0])
        assertFalse(t.touch(0.95f, 0.05f))
        assertEquals(0, t.index)
    }

    @Test fun allLettersAndDigitsAreThere() {
        assertEquals(('A'..'Z').map { it.toString() }, Glyphs.letters.map { it.label })
        assertEquals(('0'..'9').map { it.toString() }, Glyphs.digits.map { it.label })
    }

    @Test fun dotsGoInOrder() {
        val d = Dots(Dots.pictures[1].second)
        val pts = d.points
        assertFalse(d.touch(pts[3].x, pts[3].y))
        for (i in 1 until pts.size) assertTrue(d.touch(pts[i].x, pts[i].y))
        assertTrue(d.done)
    }
}

class PixelArtTest {
    @Test fun picturesAreSquareGridsWithValidColors() {
        for (p in PixelPictures.all) {
            assertEquals(p.name, 10, p.rows.size)
            assertEquals(p.name, 10, p.cols)
            // Every palette color is used.
            for (c in 1..p.palette.size) assertTrue(p.name, p.rows.any { r -> r.contains(('0' + c)) })
        }
    }

    @Test fun onlyTheRightColorPaints() {
        val b = PixelBoard(PixelPictures.all[0])
        val p = b.picture
        val (x, y) = (0 until 10).flatMap { y -> (0 until 10).map { it to y } }.first { (x, y) -> p.cell(x, y) == 1 }
        assertFalse(b.paint(x, y, 2))
        assertTrue(b.paint(x, y, 1))
        assertFalse(b.paint(x, y, 1))
        for (yy in 0 until 10) for (xx in 0 until 10) b.paint(xx, yy, p.cell(xx, yy))
        assertTrue(b.done)
    }
}
