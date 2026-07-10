package ru.sitebill.pressurediary.ui.screens.entry

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.sitebill.pressurediary.data.MeasurementEntry
import ru.sitebill.pressurediary.ui.common.emoji
import ru.sitebill.pressurediary.ui.common.label
import ru.sitebill.pressurediary.ui.components.PdCard
import ru.sitebill.pressurediary.ui.components.PdPrimaryButton
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun EntryDetailScreen(
    entryId: Long,
    onBack: () -> Unit = {},
    onEdit: () -> Unit = {},
    onDeleted: () -> Unit = {},
    viewModel: EntryDetailViewModel = viewModel(factory = EntryDetailViewModel.Factory),
) {
    val entry by viewModel.entry.collectAsState()
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
            }
            Text(
                text = "Запись",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "Редактировать")
                }
                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Удалить")
                }
            }
        }
        Spacer(Modifier.height(20.dp))

        val current = entry
        if (current != null) {
            EntryDetailBody(current)
            Spacer(Modifier.height(24.dp))
            PdPrimaryButton(
                text = "Поделиться / Экспорт",
                onClick = { shareEntry(context, current) },
            )
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Удалить запись?") },
            text = { Text("Это действие необратимо.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    viewModel.delete(onDeleted)
                }) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Отмена") }
            },
        )
    }
}

@Composable
private fun EntryDetailBody(entry: MeasurementEntry) {
    val zone = ZoneId.systemDefault()
    val dateTime = Instant.ofEpochMilli(entry.timestampMillis).atZone(zone)
    val date = dateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
    val time = dateTime.format(DateTimeFormatter.ofPattern("HH:mm"))

    Text(
        text = "$date   $time",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(16.dp))

    PdCard(modifier = Modifier.fillMaxWidth()) {
        DetailRow("Систолическое давление", "${entry.systolic} мм рт. ст.")
        Spacer(Modifier.height(14.dp))
        DetailRow("Диастолическое давление", "${entry.diastolic} мм рт. ст.")
        Spacer(Modifier.height(14.dp))
        DetailRow("Пульс", "${entry.pulse} уд/мин")
        Spacer(Modifier.height(14.dp))
        DetailRow("Самочувствие", "${entry.wellbeing.emoji()} ${entry.wellbeing.label()}")
        if (entry.comment.isNotBlank()) {
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Комментарий",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = entry.comment,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        if (entry.medications.isNotBlank()) {
            Spacer(Modifier.height(14.dp))
            DetailRow("Лекарства", entry.medications)
        }
        Spacer(Modifier.height(14.dp))
        DetailRow("Лекарства приняты", if (entry.medicationsTaken) "Да" else "Нет")
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

private fun shareEntry(context: android.content.Context, entry: MeasurementEntry) {
    val zone = ZoneId.systemDefault()
    val dateTime = Instant.ofEpochMilli(entry.timestampMillis).atZone(zone)
        .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
    val text = buildString {
        appendLine("Дневник давления — запись от $dateTime")
        appendLine("Давление: ${entry.systolic}/${entry.diastolic} мм рт. ст.")
        appendLine("Пульс: ${entry.pulse} уд/мин")
        appendLine("Самочувствие: ${entry.wellbeing.label()}")
        if (entry.comment.isNotBlank()) appendLine("Комментарий: ${entry.comment}")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Поделиться записью"))
}
