package net.k1lllagt.numerology.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import net.k1lllagt.numerology.data.ProfileRepository
import net.k1lllagt.numerology.data.db.Profile

class ProfilesViewModel(
    private val repo: ProfileRepository,
) : ViewModel() {

    val profiles: StateFlow<List<Profile>> = repo.profiles
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun save(profile: Profile) = viewModelScope.launch { repo.save(profile) }

    fun delete(profile: Profile) = viewModelScope.launch { repo.delete(profile) }

    fun update(profile: Profile) = viewModelScope.launch { repo.update(profile) }
}
