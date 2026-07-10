package ru.sitebill.pressurediary.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import ru.sitebill.pressurediary.data.SettingsRepository
import ru.sitebill.pressurediary.data.ThemeMode

class AppThemeViewModel(settingsRepository: SettingsRepository) : ViewModel() {
    val themeMode: StateFlow<ThemeMode> = settingsRepository.settings
        .map { it.themeMode }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

    companion object {
        val Factory = viewModelFactory {
            initializer { AppThemeViewModel(appContainer().settingsRepository) }
        }
    }
}
