package ru.sitebill.pressurediary.ui.screens.measurement

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import ru.sitebill.pressurediary.ui.theme.Success
import ru.sitebill.pressurediary.ui.theme.SuccessBg

@Composable
fun MeasurementStep3Screen(
    parentEntry: NavBackStackEntry,
    onNext: () -> Unit,
    onBack: () -> Unit,
) {
    val viewModel: MeasurementViewModel = viewModel(parentEntry, factory = MeasurementViewModel.Factory)
    val draft by viewModel.draft.collectAsState()

    MeasurementStepScaffold(stepIndex = 3, onBack = onBack) {
        NumberPickerStep(
            title = "Пульс",
            subtitle = null,
            icon = Icons.Filled.Favorite,
            iconBg = SuccessBg,
            iconTint = Success,
            value = draft.pulse,
            range = IntClosedRange(30, 220),
            unit = "уд/мин",
            onValueChange = viewModel::updatePulse,
            onNext = onNext,
        )
    }
}
