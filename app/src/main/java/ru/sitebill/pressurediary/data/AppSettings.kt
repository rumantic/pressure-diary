package ru.sitebill.pressurediary.data

enum class ThemeMode { LIGHT, DARK, SYSTEM }

enum class MeasurementUnit { MMHG }

data class AppSettings(
    /** Minutes since midnight, e.g. 8:00 -> 480. */
    val morningReminderMinutes: Int = 8 * 60,
    val eveningReminderMinutes: Int = 20 * 60,
    val reminderLeadMinutes: Int = 15,
    val reminderRepeatEnabled: Boolean = true,
    val remindersEnabled: Boolean = false,
    val measurementUnit: MeasurementUnit = MeasurementUnit.MMHG,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
)
