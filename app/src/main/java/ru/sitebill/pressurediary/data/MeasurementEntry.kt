package ru.sitebill.pressurediary.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class Wellbeing {
    GREAT, GOOD, BAD,
}

@Entity(tableName = "measurement_entries")
data class MeasurementEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int,
    val wellbeing: Wellbeing,
    val comment: String = "",
    val medications: String = "",
    val medicationsTaken: Boolean = false,
    val timestampMillis: Long,
)
