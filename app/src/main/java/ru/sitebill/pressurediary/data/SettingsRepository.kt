package ru.sitebill.pressurediary.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val MORNING_MIN = intPreferencesKey("morning_reminder_minutes")
        val EVENING_MIN = intPreferencesKey("evening_reminder_minutes")
        val LEAD_MIN = intPreferencesKey("reminder_lead_minutes")
        val REPEAT = booleanPreferencesKey("reminder_repeat_enabled")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val UNIT = stringPreferencesKey("measurement_unit")
        val THEME = stringPreferencesKey("theme_mode")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        val defaults = AppSettings()
        AppSettings(
            morningReminderMinutes = prefs[Keys.MORNING_MIN] ?: defaults.morningReminderMinutes,
            eveningReminderMinutes = prefs[Keys.EVENING_MIN] ?: defaults.eveningReminderMinutes,
            reminderLeadMinutes = prefs[Keys.LEAD_MIN] ?: defaults.reminderLeadMinutes,
            reminderRepeatEnabled = prefs[Keys.REPEAT] ?: defaults.reminderRepeatEnabled,
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: defaults.remindersEnabled,
            measurementUnit = prefs[Keys.UNIT]?.let { MeasurementUnit.valueOf(it) } ?: defaults.measurementUnit,
            themeMode = prefs[Keys.THEME]?.let { ThemeMode.valueOf(it) } ?: defaults.themeMode,
        )
    }

    suspend fun setMorningReminderMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.MORNING_MIN] = minutes }
    }

    suspend fun setEveningReminderMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.EVENING_MIN] = minutes }
    }

    suspend fun setReminderLeadMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.LEAD_MIN] = minutes }
    }

    suspend fun setReminderRepeatEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REPEAT] = enabled }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REMINDERS_ENABLED] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME] = mode.name }
    }
}
