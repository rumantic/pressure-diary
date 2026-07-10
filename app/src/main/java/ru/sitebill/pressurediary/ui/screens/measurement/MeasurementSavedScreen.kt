package ru.sitebill.pressurediary.ui.screens.measurement

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import ru.sitebill.pressurediary.ui.common.label
import ru.sitebill.pressurediary.ui.components.IconBadge
import ru.sitebill.pressurediary.ui.components.PdCard
import ru.sitebill.pressurediary.ui.components.PdPrimaryButton
import ru.sitebill.pressurediary.ui.theme.MetricDisplay
import ru.sitebill.pressurediary.ui.theme.Pulse
import ru.sitebill.pressurediary.ui.theme.PulseBg
import ru.sitebill.pressurediary.ui.theme.PurpleLight
import ru.sitebill.pressurediary.ui.theme.Success
import java.time.format.DateTimeFormatter

@Composable
fun MeasurementSavedScreen(
    parentEntry: NavBackStackEntry,
    onAddAnother: () -> Unit,
    onDone: () -> Unit,
) {
    val viewModel: MeasurementViewModel = viewModel(parentEntry, factory = MeasurementViewModel.Factory)
    val draft by viewModel.draft.collectAsState()
    val now = remember { java.time.LocalDateTime.now() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(48.dp))
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(Success, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = "Запись сохранена",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = now.format(DateTimeFormatter.ofPattern("dd.MM.yyyy   HH:mm")),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(28.dp))
        PdCard(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(icon = Icons.Filled.MonitorHeart, background = PurpleLight, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(14.dp))
                Text(
                    text = "${draft.systolic}/${draft.diastolic}",
                    style = MetricDisplay,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "мм рт. ст.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(icon = Icons.Filled.Favorite, background = PulseBg, tint = Pulse, size = 36.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("${draft.pulse}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("уд/мин", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Самочувствие: ${draft.wellbeing.label()}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(28.dp))
        OutlinedButton(
            onClick = {
                viewModel.resetForAnother()
                onAddAnother()
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Добавить ещё")
        }
        Spacer(Modifier.height(12.dp))
        PdPrimaryButton(text = "Готово", onClick = onDone)
        Spacer(Modifier.height(24.dp))
    }
}
