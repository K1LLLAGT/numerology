package net.k1lllagt.numerology.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.k1lllagt.numerology.engine.NumerologyCalculator
import net.k1lllagt.numerology.engine.NumerologyReading
import net.k1lllagt.numerology.engine.NumerologySystem
import net.k1lllagt.numerology.engine.YRule

data class NameAnalyzerState(
    val query: String = "",
    val system: NumerologySystem = NumerologySystem.PYTHAGOREAN,
    val yRule: YRule = YRule.AUTO,
    val result: NumerologyReading? = null,
    val error: String? = null,
)

class NameAnalyzerViewModel : ViewModel() {

    private val _state = MutableStateFlow(NameAnalyzerState())
    val state: StateFlow<NameAnalyzerState> = _state.asStateFlow()

    fun setQuery(query: String) {
        _state.value = _state.value.copy(query = query, result = null, error = null)
    }

    fun setSystem(system: NumerologySystem) {
        _state.value = _state.value.copy(system = system, result = null)
    }

    fun setYRule(rule: YRule) {
        _state.value = _state.value.copy(yRule = rule, result = null)
    }

    fun analyze() {
        val s = _state.value
        if (s.query.isBlank()) return
        viewModelScope.launch {
            runCatching {
                NumerologyCalculator.analyze(s.query, birthDate = null, system = s.system, yRule = s.yRule)
            }.onSuccess { result ->
                _state.value = s.copy(result = result, error = null)
            }.onFailure { e ->
                _state.value = s.copy(error = e.message, result = null)
            }
        }
    }
}
