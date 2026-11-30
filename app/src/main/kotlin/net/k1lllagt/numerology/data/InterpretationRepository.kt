package net.k1lllagt.numerology.data

import android.content.Context
import net.k1lllagt.numerology.engine.InterpretationEntry
import net.k1lllagt.numerology.engine.InterpretationRole
import org.json.JSONObject

/**
 * Loads interpretation content from assets/interpretations/numbers.json.
 *
 * Lookup strategy: for a given (number, role), returns the role-specific reading if present,
 * falling back to the "default" role. Karmic-debt numbers (13, 14, 16, 19) are looked up in
 * the separate "karmic_debts" map.
 *
 * Cache: JSON is parsed once and held in memory for the app's lifetime.
 */
class InterpretationRepository(context: Context) {

    private val numbersRoot: JSONObject
    private val karmicRoot: JSONObject

    init {
        val raw = context.assets.open("interpretations/numbers.json")
            .bufferedReader()
            .readText()
        val root = JSONObject(raw)
        numbersRoot = root.getJSONObject("numbers")
        karmicRoot  = root.getJSONObject("karmic_debts")
    }

    /**
     * Returns an [InterpretationEntry] for [number] in context [role].
     * Returns null if [number] is not found in the library.
     */
    fun get(number: Int, role: InterpretationRole = InterpretationRole.DEFAULT): InterpretationEntry? {
        val isKarmic = number in KARMIC_DEBT_NUMBERS
        val numberJson = if (isKarmic) {
            karmicRoot.optJSONObject(number.toString()) ?: return null
        } else {
            numbersRoot.optJSONObject(number.toString()) ?: return null
        }

        val essence    = numberJson.optString("essence", "")
        val strengths  = numberJson.jsonArray("strengths")
        val challenges = numberJson.jsonArray("challenges")

        return if (isKarmic) {
            InterpretationEntry(
                essence      = essence,
                reading      = numberJson.optString("reading", ""),
                strengths    = strengths,
                challenges   = challenges,
                question     = numberJson.optString("question", ""),
                isKarmicDebt = true,
            )
        } else {
            val roles      = numberJson.optJSONObject("roles") ?: return null
            val roleKey    = role.jsonKey
            val roleJson   = roles.optJSONObject(roleKey) ?: roles.optJSONObject("default") ?: return null
            val defaultJson = roles.optJSONObject("default")
            InterpretationEntry(
                essence    = essence,
                reading    = roleJson.optString("reading", defaultJson?.optString("reading", "") ?: ""),
                strengths  = strengths,
                challenges = challenges,
                question   = roleJson.optString("question", defaultJson?.optString("question", "") ?: ""),
            )
        }
    }

    private fun JSONObject.jsonArray(key: String): List<String> {
        val arr = optJSONArray(key) ?: return emptyList()
        return List(arr.length()) { arr.getString(it) }
    }

    private companion object {
        val KARMIC_DEBT_NUMBERS = setOf(13, 14, 16, 19)

        val InterpretationRole.jsonKey: String
            get() = when (this) {
                InterpretationRole.DEFAULT       -> "default"
                InterpretationRole.LIFE_PATH     -> "life_path"
                InterpretationRole.EXPRESSION    -> "expression"
                InterpretationRole.SOUL_URGE     -> "soul_urge"
                InterpretationRole.PERSONALITY   -> "personality"
                InterpretationRole.BIRTHDAY      -> "birthday"
                InterpretationRole.ATTITUDE      -> "attitude"
                InterpretationRole.MATURITY      -> "maturity"
                InterpretationRole.PINNACLE      -> "pinnacle"
                InterpretationRole.PERSONAL_YEAR -> "personal_year"
            }
    }
}
