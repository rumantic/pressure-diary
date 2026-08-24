package ru.sitebill.pressurediary.ui.screens.measurement

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.sitebill.pressurediary.analytics.Analytics
import ru.sitebill.pressurediary.data.MeasurementEntry
import ru.sitebill.pressurediary.data.MeasurementRepository
import ru.sitebill.pressurediary.data.Wellbeing
import ru.sitebill.pressurediary.ui.appContainer
import ru.sitebill.pressurediary.ui.navigation.Routes

data class MeasurementDraft(
    val systolic: Int = 120,
    val diastolic: Int = 80,
    val pulse: Int = 72,
    val wellbeing: Wellbeing = Wellbeing.GOOD,
    val comment: String = "",
    val medications: String = "",
    val medicationsTaken: Boolean = false,
    val savedEntryId: Long? = null,
    /** True once the draft reflects real data — immediately for a new entry, after the
     *  async load completes when editing. Lets the values screen tell "nothing loaded
     *  yet" apart from "user hasn't typed anything", so it can prefill real values only
     *  when editing instead of showing the numeric defaults as if the user entered them. */
    val loaded: Boolean = false,
)

class MeasurementViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: MeasurementRepository,
) : ViewModel() {

    val origin: String = savedStateHandle.get<String>("origin") ?: Routes.ORIGIN_HOME
    private val entryId: Long = savedStateHandle.get<String>("entryId")?.toLongOrNull() ?: Routes.NO_ENTRY_ID
    val isEditMode: Boolean get() = entryId != Routes.NO_ENTRY_ID

    private var existingTimestampMillis: Long? = null

    private val _draft = MutableStateFlow(MeasurementDraft())
    val draft: StateFlow<MeasurementDraft> = _draft.asStateFlow()

    init {
        if (isEditMode) {
            viewModelScope.launch {
                repository.getById(entryId)?.let { entry ->
                    existingTimestampMillis = entry.timestampMillis
                    _draft.value = MeasurementDraft(
                        systolic = entry.systolic,
                        diastolic = entry.diastolic,
                        pulse = entry.pulse,
                        wellbeing = entry.wellbeing,
                        comment = entry.comment,
                        medications = entry.medications,
                        medicationsTaken = entry.medicationsTaken,
                        loaded = true,
                    )
                }
            }
        } else {
            _draft.update { it.copy(loaded = true) }
        }
    }

    fun updateSystolic(value: Int) = _draft.update { it.copy(systolic = value) }
    fun updateDiastolic(value: Int) = _draft.update { it.copy(diastolic = value) }
    fun updatePulse(value: Int) = _draft.update { it.copy(pulse = value) }
    fun updateComment(value: String) = _draft.update { it.copy(comment = value) }
    fun updateMedications(value: String) = _draft.update { it.copy(medications = value) }
    fun updateMedicationsTaken(value: Boolean) = _draft.update { it.copy(medicationsTaken = value) }

    fun save(onSaved: () -> Unit) {
        val d = _draft.value
        val entry = MeasurementEntry(
            id = if (isEditMode) entryId else 0L,
            systolic = d.systolic,
            diastolic = d.diastolic,
            pulse = d.pulse,
            wellbeing = d.wellbeing,
            comment = d.comment,
            medications = d.medications,
            medicationsTaken = d.medicationsTaken,
            timestampMillis = existingTimestampMillis ?: System.currentTimeMillis(),
        )
        viewModelScope.launch {
            val savedId = repository.save(entry)
            _draft.update { it.copy(savedEntryId = savedId) }
            Analytics.trackEvent(
                "measurement_saved",
                mapOf(
                    "mode" to if (isEditMode) "edit" else "new",
                    "origin" to origin,
                    "medications_taken" to d.medicationsTaken,
                ),
            )
            onSaved()
        }
    }

    fun resetForAnother() {
        existingTimestampMillis = null
        _draft.value = MeasurementDraft(loaded = true)
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                MeasurementViewModel(createSavedStateHandle(), appContainer().measurementRepository)
            }
        }
    }
}
