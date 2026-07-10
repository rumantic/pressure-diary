package ru.sitebill.pressurediary.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val PdShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

// Reused directly where a component needs a radius outside the Material scale.
val PdCardShape = RoundedCornerShape(20.dp)
val PdButtonShape = RoundedCornerShape(16.dp)
val PdPillShape = RoundedCornerShape(50)
