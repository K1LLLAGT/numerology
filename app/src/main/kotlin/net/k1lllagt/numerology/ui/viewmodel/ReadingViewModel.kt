package net.k1lllagt.numerology.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.k1lllagt.numerology.data.InterpretationRepository
import net.k1lllagt.numerology.data.ProfileRepository
import net.k1lllagt.numerology.data.db.Profile
import net.k1lllagt.numerology.engine.InterpretationRole
import net.k1lllagt.numerology.engine.NumerologyCalculator
import net.k1lllagt.numerology.engine.NumerologyReading
import net.k1lllagt.numerology.engine.NumerologySystem
import net.k1lllagt.numerology.engine.YRule
import java.time.LocalDate

sealed interface ReadingUiState {
    object Loading : ReadingUiState
    data class Success(
        val profile: Profile,
        val reading: NumerologyReading,
        val today: LocalDate,
    ) : ReadingUiState
    data class Error(val message: String) : ReadingUiState
}

class ReadingViewModel(
    private val profileId: Long,
    private val profileRepo: ProfileRepository,
    private val interp: InterpretationRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ReadingUiState>(ReadingUiState.Loading)
    val uiState: StateFlow<ReadingUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val profile = profileRepo.getById(profileId)
            if (profile == null) {
                _uiState.value = ReadingUiState.Error("Profile not found")
                return@launch
            }
            runCatching {
                val system = NumerologySystem.valueOf(profile.system)
                val yRule  = YRule.valueOf(profile.yRule)
                val date   = if (profile.birthDate.isNotEmpty())
                    LocalDate.parse(profile.birthDate) else null
                NumerologyCalculator.analyze(profile.name, date, system, yRule)
            }.onSuccess { reading ->
                _uiState.value = ReadingUiState.Success(
                    profile = profile,
                    reading = reading,
                    today   = LocalDate.now(),
                )
            }.onFailure { e ->
                _uiState.value = ReadingUiState.Error(e.message ?: "Calculation failed")
            }
        }
    }

    fun getInterpretation(number: Int, role: InterpretationRole) =
        interp.get(number, role)
}
