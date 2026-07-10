package ru.sitebill.pressurediary.ui.screens.measurement

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import ru.sitebill.pressurediary.data.Wellbeing
import ru.sitebill.pressurediary.ui.common.emoji
import ru.sitebill.pressurediary.ui.common.label
import ru.sitebill.pressurediary.ui.components.PdPrimaryButton
import ru.sitebill.pressurediary.ui.theme.PdCardShape

private const val COMMENT_MAX_LENGTH = 120

@Composable
fun MeasurementStep4Screen(
    parentEntry: NavBackStackEntry,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    val viewModel: MeasurementViewModel = viewModel(parentEntry, factory = MeasurementViewModel.Factory)
    val draft by viewModel.draft.collectAsState()

    MeasurementStepScaffold(stepIndex = 4, onBack = onBack) {
        Text(
            text = "Самочувствие",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Wellbeing.entries.forEach { option ->
                WellbeingChip(
                    option = option,
                    selected = draft.wellbeing == option,
                    onClick = { viewModel.updateWellbeing(option) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = "Комментарий",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = draft.comment,
            onValueChange = { if (it.length <= COMMENT_MAX_LENGTH) viewModel.updateComment(it) },
            placeholder = { Text("Например: головная боль, слабость...") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
        )
        Text(
            text = "${draft.comment.length}/$COMMENT_MAX_LENGTH",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End,
        )

        Spacer(Modifier.height(14.dp))
        Text(
            text = "Принятые лекарства",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = draft.medications,
            onValueChange = viewModel::updateMedications,
            placeholder = { Text("Введите название лекарства") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Лекарства приняты",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Switch(
                checked = draft.medicationsTaken,
                onCheckedChange = viewModel::updateMedicationsTaken,
                colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
            )
        }

        Spacer(Modifier.height(24.dp))
        PdPrimaryButton(text = "Сохранить", onClick = { viewModel.save(onSaved) })
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun WellbeingChip(
    option: Wellbeing,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Column(
        modifier = modifier
            .clip(PdCardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(width = if (selected) 2.dp else 1.dp, color = borderColor, shape = PdCardShape)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = option.emoji(), style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(4.dp))
        Text(
            text = option.label(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
    }
}
