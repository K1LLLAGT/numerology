package net.k1lllagt.numerology.engine

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class EdgeCasesTest {

    // ── Reduction utilities ──────────────────────────────────────────────────

    @Test fun `reduce keeps master 11`()  { assertEquals(11, reduce(11)) }
    @Test fun `reduce keeps master 22`()  { assertEquals(22, reduce(22)) }
    @Test fun `reduce keeps master 33`()  { assertEquals(33, reduce(33)) }
    @Test fun `reduce 29 passes through 11`() { assertEquals(11, reduce(29)) } // 2+9=11
    @Test fun `reduce 44`()               { assertEquals(8, reduce(44)) }
    @Test fun `reduce 999`()              { assertEquals(9, reduce(999)) }
    @Test fun `reduce single digit`()     { assertEquals(7, reduce(7)) }

    @Test fun `reduceWithInfo detects karmic debt 14`() {
        val r = reduceWithInfo(68)   // 6+8=14→5
        assertEquals(5, r.value)
        assertEquals(14, r.karmicDebt)
        assertFalse(r.isMaster)
    }

    @Test fun `reduceWithInfo detects karmic debt 13`() {
        val r = reduceWithInfo(13)
        assertEquals(4, r.value)
        assertEquals(13, r.karmicDebt)
    }

    @Test fun `reduceWithInfo detects karmic debt 16`() {
        val r = reduceWithInfo(16)
        assertEquals(7, r.value)
        assertEquals(16, r.karmicDebt)
    }

    @Test fun `reduceWithInfo detects karmic debt 19`() {
        val r = reduceWithInfo(19)
        assertEquals(1, r.value)
        assertEquals(19, r.karmicDebt)
    }

    @Test fun `reduceWithInfo master 33 is not karmic`() {
        val r = reduceWithInfo(33)
        assertEquals(33, r.value)
        assertNull(r.karmicDebt)
        assertTrue(r.isMaster)
    }

    // ── Leap-day birthday ────────────────────────────────────────────────────

    @Test fun `leap day 1992-02-29 is valid and Life Path is correct`() {
        // month=2, day=29, year=1992
        // mRed=2, dRed=reduce(29)=11(master), yRed=reduce(1992)=1+9+9+2=21→3
        // lpSum = 2+11+3 = 16 → (karmic debt 16) → 7
        val r = NumerologyCalculator.analyze("Test Person", LocalDate.of(1992, 2, 29))
        val d = r.dateNumbers!!
        assertEquals(11, reduce(29))             // leap day reduces to master 11
        assertEquals(16, d.lifePathCompound)
        assertEquals(7,  d.lifePath)
        assertEquals(16, d.lifePathKarmicDebt)
    }

    // ── Diacritics ───────────────────────────────────────────────────────────

    @Test fun `name with diacritics strips to ASCII equivalents`() {
        // "Élodie" → "Elodie", "Ángel" → "Angel"
        val withDiacritics    = NumerologyCalculator.analyze("Élodie Ángel")
        val withoutDiacritics = NumerologyCalculator.analyze("Elodie Angel")
        assertEquals(withDiacritics.nameNumbers.expression, withoutDiacritics.nameNumbers.expression)
        assertEquals(withDiacritics.nameNumbers.soulUrge,   withoutDiacritics.nameNumbers.soulUrge)
    }

    // ── Single-word name ─────────────────────────────────────────────────────

    @Test fun `single name Cher produces valid numbers`() {
        val r = NumerologyCalculator.analyze("Cher")
        val n = r.nameNumbers
        // C(3)+H(8)+E(5)+R(9)=25→7
        assertEquals(1, n.words.size)
        assertEquals(25, n.expressionCompound)
        assertEquals(7,  n.expression)
        // Soul urge: E(5) → 5
        assertEquals(5, n.soulUrgeCompound)
        assertEquals(5, n.soulUrge)
        // Personality: C(3)+H(8)+R(9)=20→2
        assertEquals(20, n.personalityCompound)
        assertEquals(2,  n.personality)
        // Cornerstone = C = 3, Capstone = R = 9
        assertEquals(3, n.cornerstone)
        assertEquals(9, n.capstone)
    }

    // ── Name whose sum is a master number ─────────────────────────────────────

    @Test fun `name summing to 22 is kept as master`() {
        // Need a name whose total letter values sum to 22.
        // "BUG" = B(2)+U(3)+G(7)=12, not 22.
        // "JAVA" = J(1)+A(1)+V(4)+A(1)=7, not 22.
        // Let's construct: need sum=22. Use 4 letters summing to 22: e.g. SSSS = 1+1+1+1=4, no.
        // Easier: a name where sum=22 directly.
        // "Ruth" = R(9)+U(3)+T(2)+H(8)=22 ✓
        val r = NumerologyCalculator.analyze("Ruth")
        val n = r.nameNumbers
        assertEquals(22, n.expressionCompound)
        assertEquals(22, n.expression)
        assertTrue(n.words[0].isMaster)
        assertEquals(22, n.words[0].reduced)
    }

    // ── Hyphens and apostrophes ───────────────────────────────────────────────

    @Test fun `hyphenated name equals unhyphenated`() {
        val hyphenated    = NumerologyCalculator.analyze("Mary-Jane")
        val unhyphenated  = NumerologyCalculator.analyze("Mary Jane")
        // After stripping hyphens, "Mary-Jane" becomes one word "MaryJane"
        // "Mary Jane" is two words. Letter values summed are the same either way.
        assertEquals(hyphenated.nameNumbers.expressionCompound, unhyphenated.nameNumbers.expressionCompound)
    }

    @Test fun `apostrophe is stripped`() {
        val withApos    = NumerologyCalculator.analyze("O'Brien")
        val withoutApos = NumerologyCalculator.analyze("OBrien")
        assertEquals(withApos.nameNumbers.expressionCompound, withoutApos.nameNumbers.expressionCompound)
    }

    // ── Y rule variations ────────────────────────────────────────────────────

    @Test fun `Y-always treats Y as vowel in TYSON`() {
        // TYSON: T,Y,S,O,N — in ALWAYS mode Y is a vowel
        val always = NumerologyCalculator.analyze("Tyson", yRule = YRule.ALWAYS_VOWEL)
        // Pythagorean Y=7. Soul urge vowels: Y(7)+O(6)=13→4
        assertEquals(13, always.nameNumbers.soulUrgeCompound)
        assertEquals(4,  always.nameNumbers.soulUrge)
    }

    @Test fun `Y-never treats Y as consonant in TYSON`() {
        val never = NumerologyCalculator.analyze("Tyson", yRule = YRule.NEVER_VOWEL)
        // Soul urge vowels: only O(6)=6
        assertEquals(6, never.nameNumbers.soulUrgeCompound)
        assertEquals(6, never.nameNumbers.soulUrge)
    }

    @Test fun `Y-auto treats Y as consonant when adjacent to vowel`() {
        // YOLANDA: Y,O,L,A,N,D,A — Y at index 0, next = O (vowel) → Y is consonant
        val auto = NumerologyCalculator.analyze("Yolanda", yRule = YRule.AUTO)
        // Soul urge vowels: O(6)+A(1)+A(1)=8
        assertEquals(8, auto.nameNumbers.soulUrgeCompound)
        assertEquals(8, auto.nameNumbers.soulUrge)
    }

    // ── Personal Month & Day ─────────────────────────────────────────────────

    @Test fun `Personal Month and Day are well-formed single digits or masters`() {
        val birth = LocalDate.of(1989, 3, 23)
        val py = NumerologyCalculator.personalYear(birth, 2026)   // 9
        val pm = NumerologyCalculator.personalMonth(birth, 2026, 6) // reduce(9+6)=reduce(15)=6
        val pd = NumerologyCalculator.personalDay(birth, 2026, 6, 15) // reduce(6+15)=reduce(21)=3
        assertEquals(9, py)
        assertEquals(6, pm)
        assertEquals(3, pd)
    }
}
