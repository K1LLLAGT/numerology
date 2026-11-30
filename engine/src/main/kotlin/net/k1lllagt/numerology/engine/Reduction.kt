package net.k1lllagt.numerology.engine

val MASTER_NUMBERS = setOf(11, 22, 33)
val KARMIC_DEBT_NUMBERS = setOf(13, 14, 16, 19)

fun digitSum(n: Int): Int = n.toString().sumOf { it.digitToInt() }

/** Reduces [n] to a single digit, stopping at master numbers 11, 22, 33. */
fun reduce(n: Int): Int {
    var current = n
    while (current >= 10) {
        if (current in MASTER_NUMBERS) return current
        current = digitSum(current)
    }
    return current
}

data class ReductionResult(
    /** Final value: single digit or a master number. */
    val value: Int,
    /** First karmic-debt compound (13, 14, 16, 19) encountered during reduction, if any. */
    val karmicDebt: Int?,
    val isMaster: Boolean,
)

/**
 * Reduces [n] and captures the first karmic-debt compound encountered on the way,
 * as well as whether the result is a master number.
 */
fun reduceWithInfo(n: Int): ReductionResult {
    if (n in MASTER_NUMBERS) return ReductionResult(n, null, isMaster = true)
    var current = n
    var karmic: Int? = null
    while (current >= 10) {
        if (current in MASTER_NUMBERS) return ReductionResult(current, karmic, isMaster = true)
        if (karmic == null && current in KARMIC_DEBT_NUMBERS) karmic = current
        current = digitSum(current)
    }
    return ReductionResult(current, karmic, isMaster = false)
}
