package ru.sitebill.pressurediary.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewmodel.initializer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import ru.sitebill.pressurediary.data.AppSettings
import ru.sitebill.pressurediary.data.MeasurementEntry
import ru.sitebill.pressurediary.data.MeasurementRepository
import ru.sitebill.pressurediary.data.SettingsRepository
import ru.sitebill.pressurediary.ui.appContainer
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

enum class ReminderPeriod { MORNING, EVENING }

data class ReminderUiState(
    val period: ReminderPeriod,
    val label: String,
    val time: String,
    val done: Boolean,
)

data class HomeUiState(
    val userName: String = "Анна",
    val nextReminderLabel: String = "Утро",
    val nextReminderTime: String = "08:00",
    val todayReminders: List<ReminderUiState> = emptyList(),
    val lastEntry: MeasurementEntry? = null,
)

class HomeViewModel(
    measurementRepository: MeasurementRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private fun todayStartMillis(): Long =
        java.time.LocalDate.now(ZoneId.systemDefault())
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

    val uiState: StateFlow<HomeUiState> = combine(
        settingsRepository.settings,
        measurementRepository.observeLatest(),
        measurementRepository.observeSince(todayStartMillis()),
    ) { settings, latest, todayEntries ->
        buildUiState(settings, latest, todayEntries)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(),
    )

    private fun buildUiState(
        settings: AppSettings,
        latest: MeasurementEntry?,
        todayEntries: List<MeasurementEntry>,
    ): HomeUiState {
        val zone = ZoneId.systemDefault()
        val nowMinutes = LocalTime.now(zone).let { it.hour * 60 + it.minute }

        fun entryMinuteOfDay(entry: MeasurementEntry): Int =
            Instant.ofEpochMilli(entry.timestampMillis).atZone(zone).toLocalTime()
                .let { it.hour * 60 + it.minute }

        val morningDone = todayEntries.any { entryMinuteOfDay(it) in settings.morningReminderMinutes until settings.eveningReminderMinutes }
        val eveningDone = todayEntries.any { entryMinuteOfDay(it) >= settings.eveningReminderMinutes }

        val reminders = listOf(
            ReminderUiState(ReminderPeriod.MORNING, "Утро", formatMinutes(settings.morningReminderMinutes), morningDone),
            ReminderUiState(ReminderPeriod.EVENING, "Вечер", formatMinutes(settings.eveningReminderMinutes), eveningDone),
        )

        val next = when {
            nowMinutes < settings.morningReminderMinutes -> reminders[0]
            nowMinutes < settings.eveningReminderMinutes -> reminders[1]
            else -> reminders[0]
        }

        return HomeUiState(
            nextReminderLabel = next.label,
            nextReminderTime = next.time,
            todayReminders = reminders,
            lastEntry = latest,
        )
    }

    private fun formatMinutes(minutes: Int): String =
        "%02d:%02d".format(minutes / 60, minutes % 60)

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                HomeViewModel(container.measurementRepository, container.settingsRepository)
            }
        }
    }
}
