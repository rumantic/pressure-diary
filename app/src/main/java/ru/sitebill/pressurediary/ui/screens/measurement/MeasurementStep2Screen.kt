package ru.sitebill.pressurediary.ui.screens.measurement

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import ru.sitebill.pressurediary.ui.theme.Pulse
import ru.sitebill.pressurediary.ui.theme.PulseBg

@Composable
fun MeasurementStep2Screen(
    parentEntry: NavBackStackEntry,
    onNext: () -> Unit,
    onBack: () -> Unit,
) {
    val viewModel: MeasurementViewModel = viewModel(parentEntry, factory = MeasurementViewModel.Factory)
    val draft by viewModel.draft.collectAsState()

    MeasurementStepScaffold(stepIndex = 2, onBack = onBack) {
        NumberPickerStep(
            title = "Диастолическое давление",
            subtitle = "(нижнее)",
            icon = Icons.Filled.Favorite,
            iconBg = PulseBg,
            iconTint = Pulse,
            value = draft.diastolic,
            range = IntClosedRange(40, 140),
            unit = "мм рт. ст.",
            onValueChange = viewModel::updateDiastolic,
            onNext = onNext,
        )
    }
}
