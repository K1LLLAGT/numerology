package net.k1lllagt.numerology.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.k1lllagt.numerology.data.ProfileRepository
import net.k1lllagt.numerology.data.db.Profile
import net.k1lllagt.numerology.data.prefs.UserPreferencesRepository

class OnboardingViewModel(
    private val profiles: ProfileRepository,
    private val prefs: UserPreferencesRepository,
) : ViewModel() {

    private val _done = MutableStateFlow(false)
    val done: StateFlow<Boolean> = _done.asStateFlow()

    fun finish(
        name: String,
        birthDate: String,
        system: String,
        yRule: String,
    ) {
        viewModelScope.launch {
            profiles.save(
                Profile(
                    name      = name.trim(),
                    birthDate = birthDate,
                    isMe      = true,
                    system    = system,
                    yRule     = yRule,
                )
            )
            prefs.setDefaultSystem(system)
            prefs.setDefaultYRule(yRule)
            prefs.setOnboardingDone()
            _done.value = true
        }
    }
}
