package net.k1lllagt.numerology.engine

/**
 * Identifies which role an interpretation is requested for.
 * The content layer resolves: role-specific reading if available, otherwise "default".
 */
enum class InterpretationRole {
    DEFAULT,
    LIFE_PATH,
    EXPRESSION,
    SOUL_URGE,
    PERSONALITY,
    BIRTHDAY,
    ATTITUDE,
    MATURITY,
    PINNACLE,
    PERSONAL_YEAR,
}

data class InterpretationEntry(
    val essence: String,
    val reading: String,
    val strengths: List<String>,
    val challenges: List<String>,
    val question: String,
    val isKarmicDebt: Boolean = false,
)
