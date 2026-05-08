package com.jeff.eduguide.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jeff.eduguide.preferences.ThemePreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val themePreferencesRepository: ThemePreferencesRepository
) : ViewModel() {
    val darkModeEnabled: StateFlow<Boolean> = themePreferencesRepository.darkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun onDarkModeToggled(enabled: Boolean) {
        viewModelScope.launch {
            themePreferencesRepository.setDarkMode(enabled)
        }
    }
}
