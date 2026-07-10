package ru.sitebill.pressurediary.ui.screens.measurement

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import ru.sitebill.pressurediary.ui.theme.PurpleLight

@Composable
fun MeasurementStep1Screen(
    parentEntry: NavBackStackEntry,
    onNext: () -> Unit,
    onExit: () -> Unit,
) {
    val viewModel: MeasurementViewModel = viewModel(parentEntry, factory = MeasurementViewModel.Factory)
    val draft by viewModel.draft.collectAsState()

    MeasurementStepScaffold(stepIndex = 1, onBack = onExit) {
        NumberPickerStep(
            title = "Систолическое давление",
            subtitle = "(верхнее)",
            icon = Icons.Filled.MonitorHeart,
            iconBg = PurpleLight,
            iconTint = MaterialTheme.colorScheme.primary,
            value = draft.systolic,
            range = IntClosedRange(70, 220),
            unit = "мм рт. ст.",
            onValueChange = viewModel::updateSystolic,
            onNext = onNext,
        )
    }
}
