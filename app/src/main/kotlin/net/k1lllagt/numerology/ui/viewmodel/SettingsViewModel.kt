package net.k1lllagt.numerology.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import net.k1lllagt.numerology.data.ProfileRepository
import net.k1lllagt.numerology.data.prefs.UserPrefs
import net.k1lllagt.numerology.data.prefs.UserPreferencesRepository

class SettingsViewModel(
    private val prefs: UserPreferencesRepository,
    private val profileRepo: ProfileRepository,
) : ViewModel() {

    val userPrefs: StateFlow<UserPrefs> = prefs.userPrefs
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPrefs())

    fun setTheme(theme: String) = viewModelScope.launch { prefs.setTheme(theme) }

    fun setDefaultSystem(system: String) = viewModelScope.launch { prefs.setDefaultSystem(system) }

    fun setDefaultYRule(rule: String) = viewModelScope.launch { prefs.setDefaultYRule(rule) }

    fun setNotificationsEnabled(enabled: Boolean) =
        viewModelScope.launch { prefs.setNotificationsEnabled(enabled) }

    fun setNotificationHour(hour: Int) =
        viewModelScope.launch { prefs.setNotificationHour(hour) }

    fun deleteAllData() = viewModelScope.launch {
        profileRepo.deleteAll()
        prefs.clearAll()
    }
}
