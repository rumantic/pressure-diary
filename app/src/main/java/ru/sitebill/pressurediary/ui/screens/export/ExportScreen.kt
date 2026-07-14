package ru.sitebill.pressurediary.ui.screens.export

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import ru.sitebill.pressurediary.analytics.Analytics
import ru.sitebill.pressurediary.export.TextReportGenerator
import ru.sitebill.pressurediary.ui.components.PdCard
import ru.sitebill.pressurediary.ui.components.PdPrimaryButton

private enum class ExportFormat { PDF, TEXT }

@Composable
fun ExportScreen(
    onBack: () -> Unit = {},
    onGeneratePdf: () -> Unit = {},
    viewModel: ExportViewModel = viewModel(factory = ExportViewModel.Factory),
) {
    var format by remember { mutableStateOf(ExportFormat.PDF) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Экспорт данных",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Экспортируется весь дневник",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(24.dp))
        Text(
            text = "Формат экспорта",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))

        PdCard(modifier = Modifier.fillMaxWidth()) {
            FormatRow(
                title = "PDF для печати",
                subtitle = "Подойдёт для печати и отправки врачу",
                selected = format == ExportFormat.PDF,
                onClick = { format = ExportFormat.PDF },
            )
            Spacer(Modifier.height(14.dp))
            FormatRow(
                title = "Текстовый формат",
                subtitle = "Для просмотра на экране",
                selected = format == ExportFormat.TEXT,
                onClick = { format = ExportFormat.TEXT },
            )
        }

        Spacer(Modifier.height(24.dp))
        PdPrimaryButton(
            text = "Сформировать",
            onClick = {
                when (format) {
                    ExportFormat.PDF -> {
                        Analytics.trackEvent("export_generated", mapOf("format" to "pdf"))
                        onGeneratePdf()
                    }
                    ExportFormat.TEXT -> scope.launch {
                        Analytics.trackEvent("export_generated", mapOf("format" to "text"))
                        val entries = viewModel.loadAllEntries()
                        val text = TextReportGenerator.generate(entries)
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(Intent.createChooser(intent, "Поделиться дневником"))
                    }
                }
            },
        )
    }
}

@Composable
private fun FormatRow(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(Modifier.width(6.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
