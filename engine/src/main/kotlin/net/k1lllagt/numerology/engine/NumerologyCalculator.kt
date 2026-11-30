package net.k1lllagt.numerology.engine

import java.text.Normalizer
import java.time.LocalDate
import kotlin.math.abs

object NumerologyCalculator {

    // ── Public API ────────────────────────────────────────────────────────────

    fun analyze(
        fullName: String,
        birthDate: LocalDate? = null,
        system: NumerologySystem = NumerologySystem.PYTHAGOREAN,
        yRule: YRule = YRule.AUTO,
    ): NumerologyReading {
        val nameNumbers = calcNameNumbers(fullName, system, yRule)
        val dateNumbers = birthDate?.let { calcDateNumbers(it) }
        val maturity = dateNumbers?.let { reduce(it.lifePath + nameNumbers.expression) }
        val balance = calcBalance(fullName, system)
        return NumerologyReading(fullName, birthDate, system, yRule, nameNumbers, dateNumbers, maturity, balance)
    }

    /**
     * Personal Year for [year]. Uses birth month + birth day + all digits of [year], summed and
     * reduced. For Gregory Turner (03-23): 3+23+2026=2052→9; 3+23+2027=2053→10→1.
     */
    fun personalYear(birthDate: LocalDate, year: Int): Int =
        reduce(birthDate.monthValue + birthDate.dayOfMonth + year)

    fun personalMonth(birthDate: LocalDate, year: Int, month: Int): Int =
        reduce(personalYear(birthDate, year) + month)

    fun personalDay(birthDate: LocalDate, year: Int, month: Int, day: Int): Int =
        reduce(personalMonth(birthDate, year, month) + day)

    // ── Name Numbers ─────────────────────────────────────────────────────────

    private fun calcNameNumbers(name: String, system: NumerologySystem, yRule: YRule): NameNumbers {
        val words = parseWords(name)
        val wordResults = mutableListOf<WordResult>()

        var totalCompound = 0
        var vowelCompound = 0
        var consonantCompound = 0
        // digitFrequency[d] = count of letters whose value == d, for d in 1..9
        val freq = IntArray(10)

        for (word in words) {
            var wordSum = 0
            for ((i, ch) in word.withIndex()) {
                val v = letterValue(ch, system)
                wordSum += v
                if (v in 1..9) freq[v]++
                if (isVowel(ch, word, i, yRule)) vowelCompound += v else consonantCompound += v
            }
            val r = reduceWithInfo(wordSum)
            wordResults += WordResult(word.joinToString(""), wordSum, r.value, r.isMaster)
            totalCompound += wordSum
        }

        val exprR = reduceWithInfo(totalCompound)
        val soulR = reduceWithInfo(vowelCompound)
        val persR = reduceWithInfo(consonantCompound)

        val maxFreq = (1..9).maxOf { freq[it] }
        val hiddenPassion = (1..9).filter { freq[it] == maxFreq }.toSet()
        val karmicLessons = (1..9).filter { freq[it] == 0 }.toSet()

        val cornerstone = words.firstOrNull()?.firstOrNull()?.let { letterValue(it, system) } ?: 0
        val capstone = words.firstOrNull()?.lastOrNull()?.let { letterValue(it, system) } ?: 0
        val firstVowel = findFirstVowel(words, system, yRule)

        return NameNumbers(
            words = wordResults,
            expression = exprR.value,
            expressionCompound = totalCompound,
            expressionKarmicDebt = exprR.karmicDebt,
            soulUrge = soulR.value,
            soulUrgeCompound = vowelCompound,
            soulUrgeKarmicDebt = soulR.karmicDebt,
            personality = persR.value,
            personalityCompound = consonantCompound,
            personalityKarmicDebt = persR.karmicDebt,
            cornerstone = cornerstone,
            capstone = capstone,
            firstVowelValue = firstVowel,
            hiddenPassion = hiddenPassion,
            karmicLessons = karmicLessons,
            subconsciousSelf = 9 - karmicLessons.size,
            planes = calcPlanes(words, yRule),
        )
    }

    private fun findFirstVowel(words: List<List<Char>>, system: NumerologySystem, yRule: YRule): Int? {
        for (word in words) {
            for ((i, ch) in word.withIndex()) {
                if (isVowel(ch, word, i, yRule)) return letterValue(ch, system)
            }
        }
        return null
    }

    /** Planes use Pythagorean values regardless of active system (standard practice). */
    private fun calcPlanes(words: List<List<Char>>, yRule: YRule): PlanesOfExpression {
        var mental = 0; var physical = 0; var emotional = 0; var intuitive = 0
        for (word in words) {
            for ((i, ch) in word.withIndex()) {
                when (letterValue(ch, NumerologySystem.PYTHAGOREAN)) {
                    1, 8    -> mental++
                    4, 5    -> physical++
                    2, 3, 6 -> emotional++
                    7, 9    -> intuitive++
                }
            }
        }
        return PlanesOfExpression(mental, physical, emotional, intuitive)
    }

    private fun calcBalance(name: String, system: NumerologySystem): Int {
        val words = parseWords(name)
        val sum = words.sumOf { it.firstOrNull()?.let { ch -> letterValue(ch, system) } ?: 0 }
        return reduce(sum)
    }

    // ── Date Numbers ─────────────────────────────────────────────────────────

    private fun calcDateNumbers(birthDate: LocalDate): DateNumbers {
        val month = birthDate.monthValue
        val day = birthDate.dayOfMonth
        val year = birthDate.year

        // Reduce each component separately, then sum for Life Path
        val mRed = reduce(month)
        val dRed = reduce(day)
        val yRed = reduce(year)

        val lpSum = mRed + dRed + yRed
        val lpR = reduceWithInfo(lpSum)

        val birthday = reduce(day)
        val attitude = reduce(month + day)

        // Pinnacles
        val lp = lpR.value
        // For master life paths use their root digit to calculate the first-pinnacle end age
        val lpRoot = when (lp) { 11 -> 2; 22 -> 4; 33 -> 6; else -> lp }
        val p1End = 36 - lpRoot

        val p1Compound = mRed + dRed
        val p1R = reduceWithInfo(p1Compound)

        val p2Compound = dRed + yRed
        val p2R = reduceWithInfo(p2Compound)

        val p3Compound = p1R.value + p2R.value
        val p3R = reduceWithInfo(p3Compound)

        val p4Compound = mRed + yRed
        val p4R = reduceWithInfo(p4Compound)

        val pinnacles = listOf(
            Pinnacle(p1R.value, p1Compound, p1R.karmicDebt, p1R.isMaster, 0, p1End),
            Pinnacle(p2R.value, p2Compound, p2R.karmicDebt, p2R.isMaster, p1End + 1, p1End + 9),
            Pinnacle(p3R.value, p3Compound, p3R.karmicDebt, p3R.isMaster, p1End + 10, p1End + 18),
            Pinnacle(p4R.value, p4Compound, p4R.karmicDebt, p4R.isMaster, p1End + 19, null),
        )

        // Challenges: absolute differences
        val c1 = abs(mRed - dRed)
        val c2 = abs(dRed - yRed)
        val c3 = abs(c1 - c2)
        val c4 = abs(mRed - yRed)

        return DateNumbers(
            lifePath = lp,
            lifePathCompound = lpSum,
            lifePathKarmicDebt = lpR.karmicDebt,
            lifePathIsMaster = lpR.isMaster,
            birthday = birthday,
            attitude = attitude,
            pinnacles = pinnacles,
            challenges = listOf(c1, c2, c3, c4),
        )
    }

    // ── Input Parsing ─────────────────────────────────────────────────────────

    /**
     * NFD-normalises [name], strips diacritics, removes hyphens/apostrophes/non-letters,
     * then splits on whitespace and returns each word as a list of uppercase chars.
     */
    fun parseWords(name: String): List<List<Char>> {
        return Normalizer.normalize(name, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}"), "")     // strip combining diacritical marks
            .replace(Regex("[-']"), "")        // ignore hyphens and apostrophes
            .replace(Regex("[^A-Za-z\\s]"), "")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .map { it.uppercase().toList() }
    }
}
