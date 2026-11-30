package net.k1lllagt.numerology.engine

enum class NumerologySystem { PYTHAGOREAN, CHALDEAN }

enum class YRule {
    /** Y is a vowel only when neither adjacent letter (within the same word) is a base vowel. */
    AUTO,
    ALWAYS_VOWEL,
    NEVER_VOWEL,
}
