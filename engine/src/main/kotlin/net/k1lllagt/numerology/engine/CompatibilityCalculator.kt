package net.k1lllagt.numerology.engine

object CompatibilityCalculator {

    fun calculate(a: NumerologyReading, b: NumerologyReading): CompatibilityResult {
        val lpA = a.dateNumbers?.lifePath ?: 0
        val lpB = b.dateNumbers?.lifePath ?: 0
        val lpScore = if (lpA > 0 && lpB > 0) pairScore(lpA, lpB) else 50

        val exScore = pairScore(a.nameNumbers.expression, b.nameNumbers.expression)
        val suScore = pairScore(a.nameNumbers.soulUrge, b.nameNumbers.soulUrge)

        // Weights: Life Path 40%, Expression 35%, Soul Urge 25%
        val overall = (lpScore * 40 + exScore * 35 + suScore * 25) / 100

        val notes = buildList {
            if (lpA == lpB && lpA > 0) add("Shared Life Path ${lpA}: deep mutual understanding.")
            if (a.nameNumbers.expression == b.nameNumbers.expression)
                add("Matching Expression numbers suggest compatible life purposes.")
            if (a.nameNumbers.soulUrge == b.nameNumbers.soulUrge)
                add("Identical Soul Urge: closely aligned inner desires.")
            if (overall >= 80) add("Strong natural resonance between these two charts.")
            else if (overall >= 60) add("Solid foundation with room for growth.")
            else add("Different energies — complementary with conscious effort.")
        }

        return CompatibilityResult(overall, lpScore, exScore, suScore, notes)
    }

    /** 0–100 compatibility between two numerology numbers. */
    private fun pairScore(a: Int, b: Int): Int {
        // Reduce masters to root digit for comparison
        val x = rootDigit(a)
        val y = rootDigit(b)
        if (x == y) return 95
        val (lo, hi) = if (x < y) x to y else y to x
        return when {
            lo == 1 && hi == 9 -> 85   // natural complements
            lo == 2 && hi == 8 -> 82
            lo == 4 && hi == 6 -> 80
            lo == 3 && hi == 7 -> 78
            hi - lo == 1       -> 65   // adjacent numbers
            hi - lo == 2       -> 55
            hi - lo == 3       -> 50
            else               -> 42
        }
    }

    private fun rootDigit(n: Int): Int = when (n) { 11 -> 2; 22 -> 4; 33 -> 6; else -> n }
}
