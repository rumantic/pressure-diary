package ru.sitebill.pressurediary.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import ru.sitebill.pressurediary.data.MeasurementEntry
import ru.sitebill.pressurediary.data.MeasurementRepository
import ru.sitebill.pressurediary.ui.appContainer
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class ChartPoint(val timestampMillis: Long, val systolic: Int, val diastolic: Int)

data class StatsUiState(
    val period: Int = 30,
    val periodLabel: String = "",
    val avgSystolic: Int = 0,
    val avgDiastolic: Int = 0,
    val avgPulse: Int = 0,
    val entryCount: Int = 0,
    val completionPercent: Int = 0,
    val chartPoints: List<ChartPoint> = emptyList(),
)

/** Expected measurements per day used for the completion-rate estimate (morning + evening). */
private const val EXPECTED_PER_DAY = 2

class StatsViewModel(repository: MeasurementRepository) : ViewModel() {

    private val periodDays = MutableStateFlow(30)

    val uiState: StateFlow<StatsUiState> = combine(periodDays, repository.observeAll()) { days, all ->
        buildState(days, all)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsUiState())

    fun setPeriod(days: Int) {
        periodDays.value = days
    }

    private fun buildState(days: Int, all: List<MeasurementEntry>): StatsUiState {
        val zone = ZoneId.systemDefault()
        val now = java.time.LocalDate.now(zone)
        val fromMillis = now.minusDays((days - 1).toLong()).atStartOfDay(zone).toInstant().toEpochMilli()

        val inRange = all.filter { it.timestampMillis >= fromMillis }.sortedBy { it.timestampMillis }

        val avgSystolic = inRange.map { it.systolic }.average().takeIf { !it.isNaN() }?.toInt() ?: 0
        val avgDiastolic = inRange.map { it.diastolic }.average().takeIf { !it.isNaN() }?.toInt() ?: 0
        val avgPulse = inRange.map { it.pulse }.average().takeIf { !it.isNaN() }?.toInt() ?: 0

        val expected = days * EXPECTED_PER_DAY
        val completion = if (expected > 0) ((inRange.size * 100) / expected).coerceAtMost(100) else 0

        val fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy")
        val periodLabel = "${now.minusDays((days - 1).toLong()).format(fmt)} — ${now.format(fmt)}"

        return StatsUiState(
            period = days,
            periodLabel = periodLabel,
            avgSystolic = avgSystolic,
            avgDiastolic = avgDiastolic,
            avgPulse = avgPulse,
            entryCount = inRange.size,
            completionPercent = completion,
            chartPoints = inRange.map { ChartPoint(it.timestampMillis, it.systolic, it.diastolic) },
        )
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { StatsViewModel(appContainer().measurementRepository) }
        }
    }
}
