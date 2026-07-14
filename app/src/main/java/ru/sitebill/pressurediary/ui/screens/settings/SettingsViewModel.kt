package ru.sitebill.pressurediary.ui.screens.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.sitebill.pressurediary.analytics.Analytics
import ru.sitebill.pressurediary.data.AppSettings
import ru.sitebill.pressurediary.data.MeasurementRepository
import ru.sitebill.pressurediary.data.SettingsRepository
import ru.sitebill.pressurediary.data.ThemeMode
import ru.sitebill.pressurediary.notifications.ReminderScheduler
import ru.sitebill.pressurediary.ui.appContainer

class SettingsViewModel(
    private val appContext: Context,
    private val settingsRepository: SettingsRepository,
    private val measurementRepository: MeasurementRepository,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    private suspend fun rescheduleReminders() {
        ReminderScheduler.applySettings(appContext, settingsRepository.settings.first())
    }

    fun setMorningReminderMinutes(minutes: Int) = viewModelScope.launch {
        settingsRepository.setMorningReminderMinutes(minutes)
        rescheduleReminders()
        Analytics.trackEvent("settings_reminder_changed", mapOf("field" to "morning"))
    }

    fun setEveningReminderMinutes(minutes: Int) = viewModelScope.launch {
        settingsRepository.setEveningReminderMinutes(minutes)
        rescheduleReminders()
        Analytics.trackEvent("settings_reminder_changed", mapOf("field" to "evening"))
    }

    fun setReminderLeadMinutes(minutes: Int) = viewModelScope.launch {
        settingsRepository.setReminderLeadMinutes(minutes)
        rescheduleReminders()
        Analytics.trackEvent("settings_reminder_changed", mapOf("field" to "lead"))
    }

    fun setReminderRepeatEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setReminderRepeatEnabled(enabled)
        Analytics.trackEvent("settings_reminder_changed", mapOf("field" to "repeat_enabled", "value" to enabled))
    }

    fun setRemindersEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setRemindersEnabled(enabled)
        rescheduleReminders()
        Analytics.trackEvent("settings_reminder_changed", mapOf("field" to "notifications_enabled", "value" to enabled))
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        settingsRepository.setThemeMode(mode)
        Analytics.trackEvent("settings_theme_changed", mapOf("mode" to mode.name))
    }

    fun deleteAllData() = viewModelScope.launch {
        measurementRepository.deleteAll()
        Analytics.trackEvent("settings_data_deleted")
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                SettingsViewModel(container.appContext, container.settingsRepository, container.measurementRepository)
            }
        }
    }
}
