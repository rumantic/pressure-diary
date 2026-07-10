package ru.sitebill.pressurediary.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.sitebill.pressurediary.data.AppSettings
import ru.sitebill.pressurediary.data.MeasurementRepository
import ru.sitebill.pressurediary.data.SettingsRepository
import ru.sitebill.pressurediary.data.ThemeMode
import ru.sitebill.pressurediary.ui.appContainer

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val measurementRepository: MeasurementRepository,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    fun setMorningReminderMinutes(minutes: Int) = viewModelScope.launch {
        settingsRepository.setMorningReminderMinutes(minutes)
    }

    fun setEveningReminderMinutes(minutes: Int) = viewModelScope.launch {
        settingsRepository.setEveningReminderMinutes(minutes)
    }

    fun setReminderLeadMinutes(minutes: Int) = viewModelScope.launch {
        settingsRepository.setReminderLeadMinutes(minutes)
    }

    fun setReminderRepeatEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setReminderRepeatEnabled(enabled)
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        settingsRepository.setThemeMode(mode)
    }

    fun deleteAllData() = viewModelScope.launch {
        measurementRepository.deleteAll()
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                SettingsViewModel(container.settingsRepository, container.measurementRepository)
            }
        }
    }
}
