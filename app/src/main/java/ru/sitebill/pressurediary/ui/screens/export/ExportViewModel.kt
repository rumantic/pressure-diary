package ru.sitebill.pressurediary.ui.screens.export

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.first
import ru.sitebill.pressurediary.data.MeasurementEntry
import ru.sitebill.pressurediary.data.MeasurementRepository
import ru.sitebill.pressurediary.ui.appContainer

class ExportViewModel(private val repository: MeasurementRepository) : ViewModel() {

    suspend fun loadAllEntries(): List<MeasurementEntry> = repository.observeAll().first()

    companion object {
        val Factory = viewModelFactory {
            initializer { ExportViewModel(appContainer().measurementRepository) }
        }
    }
}
