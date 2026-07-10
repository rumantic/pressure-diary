package ru.sitebill.pressurediary.ui.screens.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.sitebill.pressurediary.ui.components.PdCard
import ru.sitebill.pressurediary.ui.theme.Pulse

@Composable
fun StatsScreen(
    onOpenExport: () -> Unit = {},
    viewModel: StatsViewModel = viewModel(factory = StatsViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Статистика",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            IconButton(onClick = onOpenExport) {
                Icon(Icons.Filled.IosShare, contentDescription = "Экспорт данных")
            }
        }
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PeriodChip("7 дней", uiState.period == 7) { viewModel.setPeriod(7) }
            PeriodChip("14 дней", uiState.period == 14) { viewModel.setPeriod(14) }
            PeriodChip("30 дней", uiState.period == 30) { viewModel.setPeriod(30) }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = uiState.periodLabel,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(
                modifier = Modifier.weight(1f),
                label = "Среднее давление",
                value = "${uiState.avgSystolic}/${uiState.avgDiastolic}",
                unit = "мм рт. ст.",
            )
            StatTile(
                modifier = Modifier.weight(1f),
                label = "Средний пульс",
                value = "${uiState.avgPulse}",
                unit = "уд/мин",
            )
        }

        Spacer(Modifier.height(16.dp))
        PdCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Динамика давления",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            PressureChart(points = uiState.chartPoints, modifier = Modifier.fillMaxWidth().height(160.dp))
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(modifier = Modifier.weight(1f), label = "Измерений", value = "${uiState.entryCount}", unit = "")
            StatTile(modifier = Modifier.weight(1f), label = "Выполнено", value = "${uiState.completionPercent}%", unit = "")
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun PeriodChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = fg,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
    )
}

@Composable
private fun StatTile(modifier: Modifier = Modifier, label: String, value: String, unit: String) {
    PdCard(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        Text(text = value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        if (unit.isNotEmpty()) {
            Text(text = unit, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PressureChart(points: List<ChartPoint>, modifier: Modifier = Modifier) {
    val systolicColor = MaterialTheme.colorScheme.primary
    val diastolicColor = Pulse
    val gridColor = MaterialTheme.colorScheme.outline

    if (points.size < 2) {
        Row(modifier = modifier, horizontalArrangement = Arrangement.Center) {
            Text(
                text = "Недостаточно данных для графика",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    Canvas(modifier = modifier) {
        val allValues = points.flatMap { listOf(it.systolic, it.diastolic) }
        val minV = (allValues.min() - 5).toFloat()
        val maxV = (allValues.max() + 5).toFloat()
        val range = (maxV - minV).coerceAtLeast(1f)

        val stepX = size.width / (points.size - 1)
        fun yFor(v: Int) = size.height - ((v - minV) / range) * size.height

        // grid
        for (i in 0..3) {
            val y = size.height * i / 3
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        }

        fun drawSeries(values: List<Int>, color: androidx.compose.ui.graphics.Color) {
            val path = androidx.compose.ui.graphics.Path()
            values.forEachIndexed { index, v ->
                val point = Offset(index * stepX, yFor(v))
                if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
            }
            drawPath(path, color = color, style = Stroke(width = 4f))
            values.forEachIndexed { index, v ->
                drawCircle(color, radius = 4f, center = Offset(index * stepX, yFor(v)))
            }
        }

        drawSeries(points.map { it.systolic }, systolicColor)
        drawSeries(points.map { it.diastolic }, diastolicColor)
    }
}
