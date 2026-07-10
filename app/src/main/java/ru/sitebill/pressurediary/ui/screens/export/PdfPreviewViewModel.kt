package ru.sitebill.pressurediary.ui.screens.export

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import ru.sitebill.pressurediary.data.MeasurementEntry
import ru.sitebill.pressurediary.data.MeasurementRepository
import ru.sitebill.pressurediary.ui.appContainer

class PdfPreviewViewModel(private val repository: MeasurementRepository) : ViewModel() {

    private val _entries = MutableStateFlow<List<MeasurementEntry>>(emptyList())
    val entries: StateFlow<List<MeasurementEntry>> = _entries.asStateFlow()

    init {
        viewModelScope.launch {
            _entries.value = repository.observeAll().first()
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { PdfPreviewViewModel(appContainer().measurementRepository) }
        }
    }
}
