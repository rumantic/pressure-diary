package ru.sitebill.pressurediary.ui.screens.measurement

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import ru.sitebill.pressurediary.ui.components.PdPrimaryButton
import ru.sitebill.pressurediary.ui.theme.Pulse
import ru.sitebill.pressurediary.ui.theme.Success

private val SYSTOLIC_RANGE = 70..220
private val DIASTOLIC_RANGE = 40..140
private val PULSE_RANGE = 30..220

/**
 * Systolic/diastolic/pulse are entered together on one screen via plain number inputs
 * (system numeric keyboard), replacing the old three-step slider+custom-keypad wizard.
 */
@Composable
fun MeasurementValuesScreen(
    parentEntry: NavBackStackEntry,
    onNext: () -> Unit,
    onExit: () -> Unit,
) {
    val viewModel: MeasurementViewModel = viewModel(parentEntry, factory = MeasurementViewModel.Factory)
    val draft by viewModel.draft.collectAsState()

    // Fields start empty and show example numbers as placeholders — the actual defaults
    // (120/80/72) live only in MeasurementDraft as fallback values for save(), never as
    // pre-filled text a user could mistake for something they entered. When editing an
    // existing entry, prefill with its real values once the async load finishes.
    var systolicText by rememberSaveable { mutableStateOf("") }
    var diastolicText by rememberSaveable { mutableStateOf("") }
    var pulseText by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(draft.loaded) {
        if (draft.loaded && viewModel.isEditMode) {
            systolicText = draft.systolic.toString()
            diastolicText = draft.diastolic.toString()
            pulseText = draft.pulse.toString()
        }
    }

    val systolicValid = systolicText.toIntOrNull()?.let { it in SYSTOLIC_RANGE } == true
    val diastolicValid = diastolicText.toIntOrNull()?.let { it in DIASTOLIC_RANGE } == true
    val pulseValid = pulseText.toIntOrNull()?.let { it in PULSE_RANGE } == true

    MeasurementStepScaffold(stepIndex = 1, onBack = onExit) {
        Text(
            text = "Показания давления",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Введите значения тонометра",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PressureValueField(
                label = "СИС",
                unit = "мм рт. ст.",
                placeholder = "120",
                text = systolicText,
                isValid = systolicValid,
                accentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
                onTextChange = { new ->
                    systolicText = new.filter(Char::isDigit).take(3)
                    systolicText.toIntOrNull()?.let(viewModel::updateSystolic)
                },
            )
            Text(
                text = "/",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(20.dp),
                textAlign = TextAlign.Center,
            )
            PressureValueField(
                label = "ДИА",
                unit = "мм рт. ст.",
                placeholder = "80",
                text = diastolicText,
                isValid = diastolicValid,
                accentColor = Pulse,
                modifier = Modifier.weight(1f),
                onTextChange = { new ->
                    diastolicText = new.filter(Char::isDigit).take(3)
                    diastolicText.toIntOrNull()?.let(viewModel::updateDiastolic)
                },
            )
            Spacer(Modifier.width(10.dp))
            PressureValueField(
                label = "Пульс",
                unit = "уд/мин",
                placeholder = "72",
                text = pulseText,
                isValid = pulseValid,
                accentColor = Success,
                modifier = Modifier.weight(1f),
                onTextChange = { new ->
                    pulseText = new.filter(Char::isDigit).take(3)
                    pulseText.toIntOrNull()?.let(viewModel::updatePulse)
                },
            )
        }
        Spacer(Modifier.height(32.dp))
        PdPrimaryButton(
            text = "Далее",
            onClick = onNext,
            enabled = systolicValid && diastolicValid && pulseValid,
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun PressureValueField(
    label: String,
    unit: String,
    placeholder: String,
    text: String,
    isValid: Boolean,
    accentColor: Color,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(
                fontSize = 26.sp,
                textAlign = TextAlign.Center,
                color = accentColor,
            ),
            placeholder = {
                Text(
                    text = placeholder,
                    style = TextStyle(fontSize = 26.sp, textAlign = TextAlign.Center),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            singleLine = true,
            isError = text.isNotEmpty() && !isValid,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = MaterialTheme.shapes.large,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentColor,
                unfocusedBorderColor = accentColor.copy(alpha = 0.5f),
                cursorColor = accentColor,
            ),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = unit,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
