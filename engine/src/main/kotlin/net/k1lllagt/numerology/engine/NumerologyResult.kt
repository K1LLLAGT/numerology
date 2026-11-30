package net.k1lllagt.numerology.engine

import java.time.LocalDate

data class WordResult(
    val word: String,
    val compound: Int,
    /** Reduced to single digit or master. For Turner(33): value=33, isMaster=true. */
    val reduced: Int,
    val isMaster: Boolean,
)

data class PlanesOfExpression(
    /** Count of letters with Pythagorean values 1 or 8. */
    val mental: Int,
    /** Count of letters with Pythagorean values 4 or 5. */
    val physical: Int,
    /** Count of letters with Pythagorean values 2, 3, or 6. */
    val emotional: Int,
    /** Count of letters with Pythagorean values 7 or 9. */
    val intuitive: Int,
)

data class NameNumbers(
    val words: List<WordResult>,

    val expression: Int,
    val expressionCompound: Int,
    val expressionKarmicDebt: Int?,

    val soulUrge: Int,
    val soulUrgeCompound: Int,
    val soulUrgeKarmicDebt: Int?,

    val personality: Int,
    val personalityCompound: Int,
    val personalityKarmicDebt: Int?,

    /** Pythagorean value of the first letter of the first name. */
    val cornerstone: Int,
    /** Pythagorean value of the last letter of the first name. */
    val capstone: Int,
    /** Value of the first vowel (by current system) encountered in the full name. */
    val firstVowelValue: Int?,

    /** Most-frequent digit(s) across all letter values; may be a set if tied. */
    val hiddenPassion: Set<Int>,
    /** Digits 1–9 absent from the name chart. */
    val karmicLessons: Set<Int>,
    /** 9 minus the number of karmic lessons. */
    val subconsciousSelf: Int,

    val planes: PlanesOfExpression,
)

data class Pinnacle(
    val number: Int,
    val compound: Int,
    val karmicDebt: Int?,
    val isMaster: Boolean,
    val startAge: Int,
    /** null for the fourth (lifetime) pinnacle. */
    val endAge: Int?,
)

data class DateNumbers(
    val lifePath: Int,
    val lifePathCompound: Int,
    val lifePathKarmicDebt: Int?,
    val lifePathIsMaster: Boolean,

    /** Day-of-month reduced. */
    val birthday: Int,
    /** Reduce(birthMonth + birthDay). */
    val attitude: Int,

    val pinnacles: List<Pinnacle>,
    val challenges: List<Int>,
)

data class NumerologyReading(
    val name: String,
    val birthDate: LocalDate?,
    val system: NumerologySystem,
    val yRule: YRule,
    val nameNumbers: NameNumbers,
    val dateNumbers: DateNumbers?,
    /** reduce(lifePath + expression); null when no birth date provided. */
    val maturity: Int?,
    /** Reduce(sum of first letters of each name word, by current system). */
    val balance: Int,
)

data class CompatibilityResult(
    /** 0–100 weighted score. */
    val score: Int,
    val lifePathScore: Int,
    val expressionScore: Int,
    val soulUrgeScore: Int,
    val notes: List<String>,
)
