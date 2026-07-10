package ru.sitebill.pressurediary.ui.screens.diary

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.sitebill.pressurediary.data.MeasurementEntry
import ru.sitebill.pressurediary.ui.components.IconBadge
import ru.sitebill.pressurediary.ui.components.PdCard
import ru.sitebill.pressurediary.ui.theme.Moon
import ru.sitebill.pressurediary.ui.theme.MoonBg
import ru.sitebill.pressurediary.ui.theme.Pulse
import ru.sitebill.pressurediary.ui.theme.PulseBg
import ru.sitebill.pressurediary.ui.theme.Sun
import ru.sitebill.pressurediary.ui.theme.SunBg
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun DiaryScreen(
    onAddMeasurement: () -> Unit = {},
    onOpenEntry: (Long) -> Unit = {},
    viewModel: DiaryViewModel = viewModel(factory = DiaryViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddMeasurement,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Новое измерение")
            }
        },
    ) { innerPadding ->
        if (uiState.groups.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "Пока нет записей — добавьте первое измерение",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 48.dp, start = 24.dp, end = 24.dp),
                )
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
        ) {
            item {
                Text(
                    text = "Мой дневник",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 12.dp, bottom = 16.dp),
                )
            }
            uiState.groups.forEach { group ->
                item(key = "header-${group.date}") {
                    Text(
                        text = dayLabel(group.date),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(bottom = 10.dp, top = 8.dp),
                    )
                }
                item(key = "card-${group.date}") {
                    PdCard(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                        group.entries.forEachIndexed { index, entry ->
                            DiaryEntryRow(entry = entry, onClick = { onOpenEntry(entry.id) })
                            if (index != group.entries.lastIndex) {
                                Spacer(Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

private fun dayLabel(date: LocalDate): String {
    val today = LocalDate.now()
    val formatted = date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
    return when (date) {
        today -> "Сегодня, $formatted"
        today.minusDays(1) -> "Вчера, $formatted"
        else -> formatted
    }
}

@Composable
private fun DiaryEntryRow(entry: MeasurementEntry, onClick: () -> Unit) {
    val zone = ZoneId.systemDefault()
    val time = Instant.ofEpochMilli(entry.timestampMillis).atZone(zone).toLocalTime()
    val isMorning = time.hour < 14

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(
            icon = if (isMorning) Icons.Filled.WbSunny else Icons.Filled.Bedtime,
            background = if (isMorning) SunBg else MoonBg,
            tint = if (isMorning) Sun else Moon,
            size = 36.dp,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = time.format(DateTimeFormatter.ofPattern("HH:mm")),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = "${entry.systolic}/${entry.diastolic}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.width(10.dp))
        Icon(Icons.Filled.Favorite, contentDescription = null, tint = Pulse, modifier = Modifier.height(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = "${entry.pulse}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
