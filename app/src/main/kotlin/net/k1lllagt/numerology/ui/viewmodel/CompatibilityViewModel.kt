package net.k1lllagt.numerology.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.k1lllagt.numerology.data.InterpretationRepository
import net.k1lllagt.numerology.engine.CompatibilityCalculator
import net.k1lllagt.numerology.engine.CompatibilityResult
import net.k1lllagt.numerology.engine.NumerologyCalculator
import net.k1lllagt.numerology.engine.NumerologySystem
import net.k1lllagt.numerology.engine.YRule
import java.time.LocalDate

data class CompatibilityUiState(
    val nameA: String = "",
    val birthA: String = "",
    val nameB: String = "",
    val birthB: String = "",
    val result: CompatibilityResult? = null,
    val error: String? = null,
    val isLoading: Boolean = false,
)

class CompatibilityViewModel(
    private val interp: InterpretationRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(CompatibilityUiState())
    val state: StateFlow<CompatibilityUiState> = _state.asStateFlow()

    fun update(nameA: String? = null, birthA: String? = null, nameB: String? = null, birthB: String? = null) {
        _state.value = _state.value.copy(
            nameA  = nameA  ?: _state.value.nameA,
            birthA = birthA ?: _state.value.birthA,
            nameB  = nameB  ?: _state.value.nameB,
            birthB = birthB ?: _state.value.birthB,
            result = null,
            error  = null,
        )
    }

    fun calculate() {
        val s = _state.value
        if (s.nameA.isBlank() || s.nameB.isBlank()) return
        _state.value = s.copy(isLoading = true, error = null)
        viewModelScope.launch {
            runCatching {
                val dateA = if (s.birthA.isNotEmpty()) LocalDate.parse(s.birthA) else null
                val dateB = if (s.birthB.isNotEmpty()) LocalDate.parse(s.birthB) else null
                val readingA = NumerologyCalculator.analyze(s.nameA, dateA, NumerologySystem.PYTHAGOREAN, YRule.AUTO)
                val readingB = NumerologyCalculator.analyze(s.nameB, dateB, NumerologySystem.PYTHAGOREAN, YRule.AUTO)
                CompatibilityCalculator.calculate(readingA, readingB)
            }.onSuccess { result ->
                _state.value = _state.value.copy(result = result, isLoading = false)
            }.onFailure { e ->
                _state.value = _state.value.copy(error = e.message, isLoading = false)
            }
        }
    }
}
