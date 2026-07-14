package ru.sitebill.pressurediary.ui.screens.export

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.sitebill.pressurediary.analytics.Analytics
import ru.sitebill.pressurediary.export.PdfActions
import ru.sitebill.pressurediary.export.PdfReportGenerator
import ru.sitebill.pressurediary.ui.common.label
import ru.sitebill.pressurediary.ui.components.PdCard
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun PdfPreviewScreen(
    onBack: () -> Unit = {},
    viewModel: PdfPreviewViewModel = viewModel(factory = PdfPreviewViewModel.Factory),
) {
    val loadedEntries by viewModel.entries.collectAsState()
    val entries = loadedEntries.orEmpty()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pdfFile by remember { mutableStateOf<File?>(null) }

    LaunchedEffect(loadedEntries) {
        val data = loadedEntries ?: return@LaunchedEffect
        pdfFile = withContext(Dispatchers.IO) { PdfReportGenerator.generate(context, data) }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Предпросмотр",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Spacer(Modifier.height(16.dp))

        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            PdCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Дневник артериального давления",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Всего измерений: ${entries.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))

                val zone = ZoneId.systemDefault()
                val fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
                entries.sortedByDescending { it.timestampMillis }.take(8).forEach { entry ->
                    Text(
                        text = "${Instant.ofEpochMilli(entry.timestampMillis).atZone(zone).format(fmt)}   " +
                            "${entry.systolic}/${entry.diastolic}   ${entry.pulse} уд/мин   ${entry.wellbeing.label()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                }
                if (entries.size > 8) {
                    Text(
                        text = "… и ещё ${entries.size - 8}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (entries.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    val avgSys = entries.map { it.systolic }.average().toInt()
                    val avgDia = entries.map { it.diastolic }.average().toInt()
                    val avgPulse = entries.map { it.pulse }.average().toInt()
                    Text(
                        text = "Средние показатели: $avgSys/$avgDia мм рт. ст., пульс $avgPulse",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            PreviewAction(icon = Icons.Filled.IosShare, label = "Поделиться", enabled = pdfFile != null) {
                pdfFile?.let {
                    Analytics.trackEvent("export_pdf_shared")
                    PdfActions.share(context, it)
                }
            }
            PreviewAction(icon = Icons.Filled.Print, label = "Печать", enabled = pdfFile != null) {
                pdfFile?.let {
                    Analytics.trackEvent("export_pdf_printed")
                    PdfActions.print(context, it)
                }
            }
            PreviewAction(icon = Icons.Filled.SaveAlt, label = "Сохранить", enabled = pdfFile != null) {
                pdfFile?.let { file ->
                    Analytics.trackEvent("export_pdf_saved")
                    scope.launch {
                        val saved = withContext(Dispatchers.IO) {
                            PdfActions.saveToDownloads(context, file, "diary-export.pdf")
                        }
                        val message = if (saved != null) "Сохранено в Загрузки" else "Не удалось сохранить файл"
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun PreviewAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = onClick, enabled = enabled) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary)
        }
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
