package ru.sitebill.pressurediary.ui.screens.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import ru.sitebill.pressurediary.data.MeasurementEntry
import ru.sitebill.pressurediary.data.MeasurementRepository
import ru.sitebill.pressurediary.ui.appContainer
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class DiaryUiState(
    val groups: List<DiaryDayGroup> = emptyList(),
)

data class DiaryDayGroup(
    val date: LocalDate,
    val entries: List<MeasurementEntry>,
)

class DiaryViewModel(repository: MeasurementRepository) : ViewModel() {

    val uiState: StateFlow<DiaryUiState> = repository.observeAll()
        .map { entries ->
            val zone = ZoneId.systemDefault()
            val groups = entries
                .groupBy { Instant.ofEpochMilli(it.timestampMillis).atZone(zone).toLocalDate() }
                .toSortedMap(compareByDescending { it })
                .map { (date, entriesForDay) -> DiaryDayGroup(date, entriesForDay) }
            DiaryUiState(groups)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DiaryUiState())

    companion object {
        val Factory = viewModelFactory {
            initializer { DiaryViewModel(appContainer().measurementRepository) }
        }
    }
}
