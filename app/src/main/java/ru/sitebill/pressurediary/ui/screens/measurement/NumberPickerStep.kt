package ru.sitebill.pressurediary.ui.screens.measurement

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import ru.sitebill.pressurediary.ui.components.IconBadge
import ru.sitebill.pressurediary.ui.components.PdPrimaryButton
import ru.sitebill.pressurediary.ui.theme.MetricDisplay

@Composable
fun NumberPickerStep(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    value: Int,
    range: IntClosedRange,
    unit: String,
    onValueChange: (Int) -> Unit,
    onNext: () -> Unit,
    nextLabel: String = "Далее",
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(20.dp))
        IconBadge(icon = icon, background = iconBg, tint = iconTint, size = 64.dp)
        Spacer(Modifier.height(16.dp))
        Text(text = "$value", style = MetricDisplay, color = MaterialTheme.colorScheme.onSurface)
        Text(text = unit, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = range.min.toFloat()..range.max.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
            ),
        )
        Spacer(Modifier.height(12.dp))

        Keypad(
            value = value,
            range = range,
            onValueChange = onValueChange,
        )

        Spacer(Modifier.height(20.dp))
        PdPrimaryButton(text = nextLabel, onClick = onNext)
    }
}

data class IntClosedRange(val min: Int, val max: Int)

private val KEYPAD_ROWS = listOf(
    listOf("1", "2", "3"),
    listOf("4", "5", "6"),
    listOf("7", "8", "9"),
    listOf("", "0", "⌫"),
)

@Composable
private fun Keypad(value: Int, range: IntClosedRange, onValueChange: (Int) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        KEYPAD_ROWS.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { digit ->
                    if (digit.isEmpty()) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        OutlinedButton(
                            onClick = {
                                val next = when (digit) {
                                    "⌫" -> value / 10
                                    else -> (value.toString() + digit).takeLast(3).toIntOrNull() ?: value
                                }
                                onValueChange(next.coerceIn(range.min, range.max))
                            },
                            modifier = Modifier.weight(1f).height(56.dp),
                        ) {
                            if (digit == "⌫") {
                                Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Стереть")
                            } else {
                                Text(digit, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
