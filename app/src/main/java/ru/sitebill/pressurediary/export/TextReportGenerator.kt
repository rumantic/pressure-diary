package ru.sitebill.pressurediary.export

import ru.sitebill.pressurediary.data.MeasurementEntry
import ru.sitebill.pressurediary.ui.common.label
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object TextReportGenerator {

    fun generate(entries: List<MeasurementEntry>): String {
        val zone = ZoneId.systemDefault()
        val fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
        val sorted = entries.sortedByDescending { it.timestampMillis }

        return buildString {
            appendLine("Дневник артериального давления")
            appendLine("Всего измерений: ${sorted.size}")
            appendLine()
            sorted.forEach { entry ->
                val dt = Instant.ofEpochMilli(entry.timestampMillis).atZone(zone).format(fmt)
                append(dt)
                append(" — ${entry.systolic}/${entry.diastolic} мм рт. ст., пульс ${entry.pulse}, самочувствие: ${entry.wellbeing.label()}")
                if (entry.comment.isNotBlank()) append(" — ${entry.comment}")
                appendLine()
            }
        }
    }
}
