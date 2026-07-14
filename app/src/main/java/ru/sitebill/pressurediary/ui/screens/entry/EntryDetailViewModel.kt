package ru.sitebill.pressurediary.ui.screens.entry

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.sitebill.pressurediary.analytics.Analytics
import ru.sitebill.pressurediary.data.MeasurementEntry
import ru.sitebill.pressurediary.data.MeasurementRepository
import ru.sitebill.pressurediary.ui.appContainer
import ru.sitebill.pressurediary.ui.navigation.Routes

class EntryDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: MeasurementRepository,
) : ViewModel() {

    private val entryId: Long = savedStateHandle.get<Long>("entryId") ?: Routes.NO_ENTRY_ID

    val entry: StateFlow<MeasurementEntry?> = repository.observeById(entryId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun delete(onDeleted: () -> Unit) {
        val current = entry.value ?: return
        viewModelScope.launch {
            repository.delete(current)
            Analytics.trackEvent("measurement_deleted")
            onDeleted()
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                EntryDetailViewModel(createSavedStateHandle(), appContainer().measurementRepository)
            }
        }
    }
}
