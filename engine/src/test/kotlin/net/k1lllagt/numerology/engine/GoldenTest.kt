package net.k1lllagt.numerology.engine

import org.junit.Assert.*
import org.junit.BeforeClass
import org.junit.Test
import java.time.LocalDate

/**
 * Golden test: "Gregory Allen Turner", born 1989-03-23, Pythagorean, Y-auto.
 *
 * Expected values are taken verbatim from the build prompt spec.
 */
class GoldenTest {

    companion object {
        private lateinit var r: NumerologyReading
        private lateinit var d: DateNumbers
        private lateinit var n: NameNumbers
        private val BIRTH = LocalDate.of(1989, 3, 23)

        @BeforeClass @JvmStatic fun setup() {
            r = NumerologyCalculator.analyze(
                fullName  = "Gregory Allen Turner",
                birthDate = BIRTH,
                system    = NumerologySystem.PYTHAGOREAN,
                yRule     = YRule.AUTO,
            )
            d = r.dateNumbers!!
            n = r.nameNumbers
        }
    }

    // ── Word compounds ────────────────────────────────────────────────────────

    @Test fun `Gregory compound is 50 reduced to 5`() {
        assertEquals(50, n.words[0].compound)
        assertEquals(5,  n.words[0].reduced)
        assertFalse(n.words[0].isMaster)
    }

    @Test fun `Allen compound is 17 reduced to 8`() {
        assertEquals(17, n.words[1].compound)
        assertEquals(8,  n.words[1].reduced)
        assertFalse(n.words[1].isMaster)
    }

    @Test fun `Turner compound is 33, master`() {
        assertEquals(33, n.words[2].compound)
        assertTrue(n.words[2].isMaster)
        // 33 is master: reduced value is kept as 33, not collapsed to 6
        assertEquals(33, n.words[2].reduced)
    }

    // ── Expression ───────────────────────────────────────────────────────────

    @Test fun `Expression compound 100 reduces to 1`() {
        assertEquals(100, n.expressionCompound)
        assertEquals(1,   n.expression)
    }

    // ── Soul Urge ────────────────────────────────────────────────────────────

    @Test fun `Soul Urge compound 32 reduces to 5`() {
        assertEquals(32, n.soulUrgeCompound)
        assertEquals(5,  n.soulUrge)
    }

    // ── Personality ──────────────────────────────────────────────────────────

    @Test fun `Personality compound 68, reduces to 5 via karmic debt 14`() {
        assertEquals(68, n.personalityCompound)
        assertEquals(5,  n.personality)
        assertEquals(14, n.personalityKarmicDebt)
    }

    // ── Life Path ────────────────────────────────────────────────────────────

    @Test fun `Life Path compound 17 reduces to 8`() {
        assertEquals(17, d.lifePathCompound)
        assertEquals(8,  d.lifePath)
    }

    // ── Single-value outputs ──────────────────────────────────────────────────

    @Test fun `Birthday is 5`()    { assertEquals(5, d.birthday) }
    @Test fun `Attitude is 8`()    { assertEquals(8, d.attitude) }
    @Test fun `Maturity is 9`()    { assertEquals(9, r.maturity) }
    @Test fun `Balance is 1`()     { assertEquals(1, r.balance) }
    @Test fun `Cornerstone is 7`() { assertEquals(7, n.cornerstone) }
    @Test fun `Capstone is 7`()    { assertEquals(7, n.capstone) }
    @Test fun `First vowel is 5`() { assertEquals(5, n.firstVowelValue) }

    // ── Hidden Passion & Karmic Lessons ───────────────────────────────────────

    @Test fun `Missing numbers are 4 and 8`() {
        assertEquals(setOf(4, 8), n.karmicLessons)
    }

    @Test fun `Hidden Passion is 5`() {
        assertEquals(setOf(5), n.hiddenPassion)
    }

    // ── Pinnacles ────────────────────────────────────────────────────────────

    @Test fun `Pinnacle 1 is 8, ends at age 28`() {
        val p = d.pinnacles[0]
        assertEquals(8,  p.number)
        assertNull(p.karmicDebt)
        assertEquals(0,  p.startAge)
        assertEquals(28, p.endAge)
    }

    @Test fun `Pinnacle 2 is 5 via karmic debt 14, ends at age 37`() {
        val p = d.pinnacles[1]
        assertEquals(5,  p.number)
        assertEquals(14, p.karmicDebt)
        assertEquals(29, p.startAge)
        assertEquals(37, p.endAge)
    }

    @Test fun `Pinnacle 3 is 4 via karmic debt 13, ends at age 46`() {
        val p = d.pinnacles[2]
        assertEquals(4,  p.number)
        assertEquals(13, p.karmicDebt)
        assertEquals(38, p.startAge)
        assertEquals(46, p.endAge)
    }

    @Test fun `Pinnacle 4 is 3, no end age`() {
        val p = d.pinnacles[3]
        assertEquals(3,   p.number)
        assertNull(p.karmicDebt)
        assertEquals(47,  p.startAge)
        assertNull(p.endAge)
    }

    // ── Challenges ───────────────────────────────────────────────────────────

    @Test fun `Challenges are 2, 4, 2, 6`() {
        assertEquals(listOf(2, 4, 2, 6), d.challenges)
    }

    // ── Personal Year ─────────────────────────────────────────────────────────

    @Test fun `Personal Year 2026 is 9`() {
        assertEquals(9, NumerologyCalculator.personalYear(BIRTH, 2026))
    }

    @Test fun `Personal Year 2027 is 1`() {
        assertEquals(1, NumerologyCalculator.personalYear(BIRTH, 2027))
    }

    // ── Chaldean ─────────────────────────────────────────────────────────────

    @Test fun `Chaldean word compounds Gregory 23 Allen 17 Turner 24, expression 64 to 1`() {
        val c = NumerologyCalculator.analyze(
            "Gregory Allen Turner",
            system = NumerologySystem.CHALDEAN,
            yRule  = YRule.AUTO,
        )
        assertEquals(23, c.nameNumbers.words[0].compound) // Gregory
        assertEquals(17, c.nameNumbers.words[1].compound) // Allen
        assertEquals(24, c.nameNumbers.words[2].compound) // Turner
        assertEquals(64, c.nameNumbers.expressionCompound)
        assertEquals(1,  c.nameNumbers.expression)
    }
}
