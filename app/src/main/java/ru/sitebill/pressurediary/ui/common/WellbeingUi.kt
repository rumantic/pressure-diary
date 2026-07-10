package ru.sitebill.pressurediary.ui.common

import androidx.compose.ui.graphics.Color
import ru.sitebill.pressurediary.data.Wellbeing
import ru.sitebill.pressurediary.ui.theme.Pulse
import ru.sitebill.pressurediary.ui.theme.Success
import ru.sitebill.pressurediary.ui.theme.Sun

fun Wellbeing.label(): String = when (this) {
    Wellbeing.GREAT -> "Отличное"
    Wellbeing.GOOD -> "Хорошее"
    Wellbeing.BAD -> "Плохое"
}

fun Wellbeing.emoji(): String = when (this) {
    Wellbeing.GREAT -> "😊"
    Wellbeing.GOOD -> "😐"
    Wellbeing.BAD -> "😟"
}

fun Wellbeing.color(): Color = when (this) {
    Wellbeing.GREAT -> Sun
    Wellbeing.GOOD -> Success
    Wellbeing.BAD -> Pulse
}
