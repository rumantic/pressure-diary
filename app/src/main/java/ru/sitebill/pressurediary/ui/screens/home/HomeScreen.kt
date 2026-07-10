package ru.sitebill.pressurediary.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.sitebill.pressurediary.ui.components.IconBadge
import ru.sitebill.pressurediary.ui.components.PdCard
import ru.sitebill.pressurediary.ui.components.PdPrimaryButton
import ru.sitebill.pressurediary.ui.theme.MetricDisplay
import ru.sitebill.pressurediary.ui.theme.Moon
import ru.sitebill.pressurediary.ui.theme.MoonBg
import ru.sitebill.pressurediary.ui.theme.PressureDiaryTheme
import ru.sitebill.pressurediary.ui.theme.Pulse
import ru.sitebill.pressurediary.ui.theme.PulseBg
import ru.sitebill.pressurediary.ui.theme.PurpleLight
import ru.sitebill.pressurediary.ui.theme.Success
import ru.sitebill.pressurediary.ui.theme.Sun
import ru.sitebill.pressurediary.ui.theme.SunBg
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onStartMeasurement: () -> Unit = {},
    onOpenEntry: (Long) -> Unit = {},
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(12.dp))

        TopBar(reminders = uiState.todayReminders)

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Здравствуйте, ${uiState.userName}!",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Не забудьте измерить давление",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(20.dp))

        NextMeasurementCard(
            label = uiState.nextReminderLabel,
            time = uiState.nextReminderTime,
            onStartMeasurement = onStartMeasurement,
        )

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Напоминания на сегодня",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(12.dp))

        PdCard {
            uiState.todayReminders.forEachIndexed { index, reminder ->
                ReminderRow(reminder)
                if (index != uiState.todayReminders.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        val lastEntry = uiState.lastEntry
        if (lastEntry != null) {
            Text(
                text = "Последняя запись",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(12.dp))

            val zone = ZoneId.systemDefault()
            val dateTime = Instant.ofEpochMilli(lastEntry.timestampMillis).atZone(zone)
            val date = dateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
            val time = dateTime.format(DateTimeFormatter.ofPattern("HH:mm"))

            LastEntryCard(
                date = date,
                time = time,
                systolic = lastEntry.systolic,
                diastolic = lastEntry.diastolic,
                pulse = lastEntry.pulse,
                onClick = { onOpenEntry(lastEntry.id) },
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun TopBar(reminders: List<ReminderUiState>) {
    var showNotifications by remember { mutableStateOf(false) }
    val pending = reminders.filter { !it.done }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box {
            IconButton(onClick = { showNotifications = true }) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = "Уведомления",
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            DropdownMenu(
                expanded = showNotifications,
                onDismissRequest = { showNotifications = false },
            ) {
                if (pending.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("Нет новых уведомлений") },
                        onClick = { showNotifications = false },
                    )
                } else {
                    pending.forEach { reminder ->
                        DropdownMenuItem(
                            text = { Text("Не забудьте: ${reminder.label.lowercase()}е измерение в ${reminder.time}") },
                            modifier = Modifier.widthIn(max = 260.dp),
                            onClick = { showNotifications = false },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NextMeasurementCard(label: String, time: String, onStartMeasurement: () -> Unit) {
    PdCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Следующее измерение",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon = Icons.Filled.WbSunny, background = SunBg, tint = Sun)
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = time,
                    style = MetricDisplay,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        PdPrimaryButton(text = "Ввести показания", onClick = onStartMeasurement)
    }
}

@Composable
private fun ReminderRow(reminder: ReminderUiState) {
    val (icon: ImageVector, bg, tint) = when (reminder.period) {
        ReminderPeriod.MORNING -> Triple(Icons.Filled.WbSunny, SunBg, Sun)
        ReminderPeriod.EVENING -> Triple(Icons.Filled.Bedtime, MoonBg, Moon)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon = icon, background = bg, tint = tint, size = 40.dp)
        Spacer(Modifier.width(14.dp))
        Text(
            text = reminder.time,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = reminder.label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = if (reminder.done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = if (reminder.done) "Выполнено" else "Не выполнено",
            tint = if (reminder.done) Success else MaterialTheme.colorScheme.outline,
        )
    }
}

@Composable
private fun LastEntryCard(
    date: String,
    time: String,
    systolic: Int,
    diastolic: Int,
    pulse: Int,
    onClick: () -> Unit,
) {
    PdCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$date   $time",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(icon = Icons.Filled.MonitorHeart, background = PurpleLight, tint = MaterialTheme.colorScheme.primary, size = 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "$systolic/$diastolic",
                        style = MetricDisplay,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(icon = Icons.Filled.Favorite, background = PulseBg, tint = Pulse, size = 22.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Пульс $pulse",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun HomeScreenPreview() {
    PressureDiaryTheme {
        // Preview renders without a real ViewModel/DB; kept minimal on purpose.
    }
}
