package net.k1lllagt.numerology.engine

// A=1..I=9 then repeating: A(1)B(2)C(3)D(4)E(5)F(6)G(7)H(8)I(9)J(1)…Z(8)
private val PYTHAGOREAN: Map<Char, Int> = buildMap {
    val cycle = intArrayOf(1, 2, 3, 4, 5, 6, 7, 8, 9)
    "ABCDEFGHIJKLMNOPQRSTUVWXYZ".forEachIndexed { i, c -> put(c, cycle[i % 9]) }
}

// From the prompt: A1 B2 C3 D4 E5 F8 G3 H5 I1 J1 K2 L3 M4 N5 O7 P8 Q1 R2 S3 T4 U6 V6 W6 X5 Y1 Z7
private val CHALDEAN: Map<Char, Int> = mapOf(
    'A' to 1, 'B' to 2, 'C' to 3, 'D' to 4, 'E' to 5,
    'F' to 8, 'G' to 3, 'H' to 5, 'I' to 1, 'J' to 1,
    'K' to 2, 'L' to 3, 'M' to 4, 'N' to 5, 'O' to 7,
    'P' to 8, 'Q' to 1, 'R' to 2, 'S' to 3, 'T' to 4,
    'U' to 6, 'V' to 6, 'W' to 6, 'X' to 5, 'Y' to 1,
    'Z' to 7,
)

fun letterValue(ch: Char, system: NumerologySystem): Int =
    (if (system == NumerologySystem.PYTHAGOREAN) PYTHAGOREAN else CHALDEAN)[ch.uppercaseChar()] ?: 0

private val BASE_VOWELS = setOf('A', 'E', 'I', 'O', 'U')

/**
 * Decides whether [ch] acts as a vowel in its word context.
 *
 * AUTO rule: Y is a vowel when neither its left nor right neighbour (within the same word)
 * is a base vowel (A E I O U). A missing neighbour counts as non-vowel.
 */
fun isVowel(ch: Char, word: List<Char>, index: Int, yRule: YRule): Boolean {
    val upper = ch.uppercaseChar()
    if (upper !in BASE_VOWELS && upper != 'Y') return false
    if (upper != 'Y') return true
    return when (yRule) {
        YRule.ALWAYS_VOWEL -> true
        YRule.NEVER_VOWEL -> false
        YRule.AUTO -> {
            val prevVowel = index > 0 && word[index - 1].uppercaseChar() in BASE_VOWELS
            val nextVowel = index < word.size - 1 && word[index + 1].uppercaseChar() in BASE_VOWELS
            !prevVowel && !nextVowel
        }
    }
}
