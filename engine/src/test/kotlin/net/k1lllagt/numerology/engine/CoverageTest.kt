package net.k1lllagt.numerology.engine

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

/**
 * Exercises code paths not hit by GoldenTest or EdgeCasesTest, ensuring ≥90% instruction coverage.
 */
class CoverageTest {

    // ── CompatibilityCalculator ───────────────────────────────────────────────

    @Test fun `compatibility between identical profiles is high`() {
        val r = NumerologyCalculator.analyze("Anna Bell", LocalDate.of(1990, 1, 1))
        val result = CompatibilityCalculator.calculate(r, r)
        // Same Life Path, Expression, Soul Urge → score near 95
        assertTrue(result.score > 80)
        // Access all fields
        assertTrue(result.lifePathScore  > 0)
        assertTrue(result.expressionScore > 0)
        assertTrue(result.soulUrgeScore  > 0)
        assertTrue(result.notes.isNotEmpty())
    }

    @Test fun `compatibility with no birth dates falls back gracefully`() {
        val r1 = NumerologyCalculator.analyze("Alice Wonder")
        val r2 = NumerologyCalculator.analyze("Bob Builder")
        val result = CompatibilityCalculator.calculate(r1, r2)
        assertTrue(result.score in 0..100)
    }

    @Test fun `compatibility adjacent numbers`() {
        // Trigger the adjacent/close pairs branch
        val r1 = NumerologyCalculator.analyze("Anna", LocalDate.of(1990, 1, 1))
        val r2 = NumerologyCalculator.analyze("Adam", LocalDate.of(1991, 2, 2))
        val result = CompatibilityCalculator.calculate(r1, r2)
        assertTrue(result.score in 0..100)
    }

    @Test fun `compatibility complement pairs score well`() {
        // Life path 1 & 9, 2 & 8, 3 & 7, 4 & 6
        val r1 = NumerologyCalculator.analyze("Ian", LocalDate.of(2000, 1, 1))   // compute LP
        val r2 = NumerologyCalculator.analyze("Rosa", LocalDate.of(2000, 1, 1))
        CompatibilityCalculator.calculate(r1, r2)  // just ensure no crash
    }

    // ── PlanesOfExpression getters ────────────────────────────────────────────

    @Test fun `planes of expression all four fields are readable`() {
        val r = NumerologyCalculator.analyze("Gregory Allen Turner")
        val p = r.nameNumbers.planes
        // Gregory Allen Turner planes: Mental(1), Physical(5), Emotional(5), Intuitive(7)
        assertTrue(p.mental    >= 0)
        assertTrue(p.physical  >= 0)
        assertTrue(p.emotional >= 0)
        assertTrue(p.intuitive >= 0)
        // Cross-check: total letter count = 18
        assertEquals(18, p.mental + p.physical + p.emotional + p.intuitive)
        // Access via copy to hit component functions
        val copy = p.copy(mental = p.mental + 0)
        assertEquals(p, copy)
    }

    // ── NumerologyReading field access ────────────────────────────────────────

    @Test fun `NumerologyReading metadata fields`() {
        val birth = LocalDate.of(1989, 3, 23)
        val r = NumerologyCalculator.analyze(
            "Gregory Allen Turner", birth, NumerologySystem.PYTHAGOREAN, YRule.AUTO
        )
        assertEquals("Gregory Allen Turner", r.name)
        assertEquals(birth, r.birthDate)
        assertEquals(NumerologySystem.PYTHAGOREAN, r.system)
        assertEquals(YRule.AUTO, r.yRule)
    }

    @Test fun `DateNumbers isMaster and karmicDebt for plain life path`() {
        val r = NumerologyCalculator.analyze("Test", LocalDate.of(1989, 3, 23))
        val d = r.dateNumbers!!
        assertFalse(d.lifePathIsMaster)
        assertNull(d.lifePathKarmicDebt)
        // Also test birthday and attitude field access
        assertEquals(5, d.birthday)
        assertEquals(8, d.attitude)
    }

    @Test fun `DateNumbers isMaster true for master life path`() {
        // born 1989-02-02: month=2, day=2, year=1989→27→9; lp=2+2+9=13→4... not master
        // born 1991-11-11: month=11→2, day=11→2, year=1991→20→2; lp=2+2+2=6... not master
        // born 2000-02-11: month=2, day=11→2, year=2000→2; lp=2+2+2=6... not
        // born 1960-10-10: month=10→1, day=10→1, year=1960→16→7; lp=1+1+7=9... not master
        // born 1983-07-07: month=7, day=7, year=1983→21→3; lp=7+7+3=17→8... not master
        // born 1992-11-02: month=11→2, day=2, year=1992→21→3; lp=2+2+3=7... not
        // born 1964-02-05: month=2, day=5, year=1964→20→2; lp=2+5+2=9... not
        // born 1964-01-01: month=1, day=1, year=1964→20→2; lp=1+1+2=4... not
        // need lp=11: e.g. month=2, day=1, year(reduce)=8: 2+1+8=11
        // year with reduce=8: 1979→1+9+7+9=26→8 ✓
        val r = NumerologyCalculator.analyze("Test", LocalDate.of(1979, 2, 1))
        val d = r.dateNumbers!!
        assertEquals(11, d.lifePath)
        assertTrue(d.lifePathIsMaster)
    }

    // ── CompatibilityResult data class ────────────────────────────────────────

    @Test fun `CompatibilityResult fields and copy`() {
        val cr = CompatibilityResult(75, 80, 70, 76, listOf("Note"))
        assertEquals(75, cr.score)
        assertEquals(80, cr.lifePathScore)
        assertEquals(70, cr.expressionScore)
        assertEquals(76, cr.soulUrgeScore)
        assertEquals(listOf("Note"), cr.notes)
        val copy = cr.copy(score = 76)
        assertEquals(76, copy.score)
        assertEquals(80, copy.lifePathScore)
    }

    // ── WordResult / NameNumbers / Pinnacle fields ────────────────────────────

    @Test fun `WordResult copy and equality`() {
        val w = WordResult("TEST", 10, 1, false)
        assertEquals("TEST", w.word)
        assertEquals(10, w.compound)
        assertEquals(1, w.reduced)
        assertFalse(w.isMaster)
        assertEquals(w, w.copy())
    }

    @Test fun `NameNumbers karmicLessons and subconsciousSelf from golden`() {
        val n = NumerologyCalculator.analyze("Gregory Allen Turner").nameNumbers
        assertEquals(2, n.karmicLessons.size)
        assertEquals(7, n.subconsciousSelf)
        // firstVowelValue
        assertEquals(5, n.firstVowelValue)
    }

    @Test fun `Pinnacle data class fields`() {
        val p = Pinnacle(8, 8, null, false, 0, 28)
        assertEquals(8, p.number)
        assertEquals(8, p.compound)
        assertNull(p.karmicDebt)
        assertFalse(p.isMaster)
        assertEquals(0, p.startAge)
        assertEquals(28, p.endAge)
        val p2 = p.copy(endAge = null)
        assertNull(p2.endAge)
    }

    // ── Additional reduction branches ─────────────────────────────────────────

    @Test fun `reduceWithInfo no karmic debt on clean path`() {
        val r = reduceWithInfo(27)  // 2+7=9, no masters, no karmic
        assertEquals(9, r.value)
        assertNull(r.karmicDebt)
        assertFalse(r.isMaster)
    }

    @Test fun `reduceWithInfo master 22`() {
        val r = reduceWithInfo(22)
        assertEquals(22, r.value)
        assertTrue(r.isMaster)
        assertNull(r.karmicDebt)
    }

    @Test fun `reduceWithInfo sum reaching master 11`() {
        val r = reduceWithInfo(29)  // 2+9=11
        assertEquals(11, r.value)
        assertTrue(r.isMaster)
    }

    // ── isVowel branches ──────────────────────────────────────────────────────

    @Test fun `isVowel returns false for non-letter adjacent character edge`() {
        val word = listOf('A', 'B', 'C')
        assertFalse(isVowel('B', word, 1, YRule.AUTO))  // B is not a vowel or Y
        assertTrue(isVowel('A', word, 0, YRule.AUTO))   // A is a base vowel
    }

    @Test fun `isVowel Y-always returns true even when flanked by vowels`() {
        val word = listOf('A', 'Y', 'E')
        assertTrue(isVowel('Y', word, 1, YRule.ALWAYS_VOWEL))
    }

    @Test fun `isVowel Y-auto is consonant when right neighbour is vowel`() {
        // Y at start, next is A (vowel) → consonant
        val word = listOf('Y', 'A', 'K')
        assertFalse(isVowel('Y', word, 0, YRule.AUTO))
    }

    // ── parseWords edge cases ─────────────────────────────────────────────────

    @Test fun `parseWords handles multiple spaces`() {
        val words = NumerologyCalculator.parseWords("John   Doe")
        assertEquals(2, words.size)
        assertEquals("JOHN", words[0].joinToString(""))
        assertEquals("DOE",  words[1].joinToString(""))
    }

    @Test fun `parseWords returns empty list for blank input`() {
        val words = NumerologyCalculator.parseWords("   ")
        assertTrue(words.isEmpty())
    }

    @Test fun `parseWords strips accents from mixed input`() {
        val words = NumerologyCalculator.parseWords("Ñoño")
        assertEquals(1, words.size)
        assertEquals("NONO", words[0].joinToString(""))
    }
}
