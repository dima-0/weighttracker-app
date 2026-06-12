package me.dima.weighttracker.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import me.dima.weighttracker.R
import me.dima.weighttracker.data.model.DailyEntry
import me.dima.weighttracker.ui.theme.WeightTrackerTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private enum class TimeRange { DAYS_7, DAYS_30, DAYS_90, ALL }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WeightChartScreen(entries: List<DailyEntry>) {
    val formatter = remember { DateTimeFormatter.ofPattern("dd.MM") }

    var showWeight by remember { mutableStateOf(true) }
    var showKcal by remember { mutableStateOf(true) }
    var timeRange by remember { mutableStateOf(TimeRange.DAYS_30) }

    val filteredEntries by remember(entries, timeRange) {
        derivedStateOf {
            val now = LocalDate.now()
            val from = when (timeRange) {
                TimeRange.DAYS_7 -> now.minusDays(7)
                TimeRange.DAYS_30 -> now.minusDays(30)
                TimeRange.DAYS_90 -> now.minusDays(90)
                TimeRange.ALL -> LocalDate.MIN
            }
            entries
                .filter { it.date >= from }
                .sortedBy { it.date }
        }
    }

    val weightColor = Color(0xFF1976D2)
    val kcalColor = Color(0xFFE64A19)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp)
    ) {
        Text(
            stringResource(R.string.chart_title),
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(Modifier.height(8.dp))

        // Time range chips
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            data class ChipDef(val label: Int, val range: TimeRange)

            val chips = listOf(
                ChipDef(R.string.last_7_days, TimeRange.DAYS_7),
                ChipDef(R.string.last_30_days, TimeRange.DAYS_30),
                ChipDef(R.string.last_90_days, TimeRange.DAYS_90),
                ChipDef(R.string.all_time, TimeRange.ALL)
            )
            chips.forEach { chip ->
                FilterChip(
                    selected = timeRange == chip.range,
                    onClick = { timeRange = chip.range },
                    label = { Text(stringResource(chip.label), style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        // Data type toggles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = showWeight,
                onClick = { if (showKcal || !showWeight) showWeight = !showWeight },
                label = { Text(stringResource(R.string.show_weight)) }
            )
            FilterChip(
                selected = showKcal,
                onClick = { if (showWeight || !showKcal) showKcal = !showKcal },
                label = { Text(stringResource(R.string.show_kcal)) }
            )
        }

        Spacer(Modifier.height(8.dp))

        // Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (showWeight) {
                Row {
                    Canvas(modifier = Modifier.height(14.dp).padding(end = 4.dp)) {
                        drawLine(weightColor, Offset(0f, size.height / 2), Offset(24.dp.toPx(), size.height / 2), strokeWidth = 4f)
                    }
                    Text(stringResource(R.string.show_weight), style = MaterialTheme.typography.labelSmall)
                }
            }
            if (showKcal) {
                Row {
                    Canvas(modifier = Modifier.height(14.dp).padding(end = 4.dp)) {
                        drawLine(kcalColor, Offset(0f, size.height / 2), Offset(24.dp.toPx(), size.height / 2), strokeWidth = 4f)
                    }
                    Text(stringResource(R.string.show_kcal), style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        if (filteredEntries.isEmpty()) {
            Text(stringResource(R.string.no_data_for_chart))
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(bottom = 16.dp)
            ) {
                val paddingLeft = 60f
                val paddingBottom = 60f
                val paddingTop = 16f
                val paddingRight = 16f
                val chartWidth = size.width - paddingLeft - paddingRight
                val chartHeight = size.height - paddingTop - paddingBottom

                if (filteredEntries.size < 2) return@Canvas

                val dates = filteredEntries.map { it.date }
                val minEpoch = dates.first().toEpochDay().toFloat()
                val maxEpoch = dates.last().toEpochDay().toFloat()
                val epochRange = (maxEpoch - minEpoch).coerceAtLeast(1f)

                fun xForDate(date: LocalDate): Float {
                    return paddingLeft + ((date.toEpochDay() - minEpoch) / epochRange) * chartWidth
                }

                // Draw weight line
                if (showWeight) {
                    val weightEntries = filteredEntries.filter { it.weightKg != null }
                    if (weightEntries.size >= 2) {
                        val minW = weightEntries.minOf { it.weightKg!! } - 1.0
                        val maxW = weightEntries.maxOf { it.weightKg!! } + 1.0
                        val wRange = (maxW - minW).coerceAtLeast(1.0)

                        fun yForWeight(w: Double): Float {
                            return paddingTop + chartHeight - ((w - minW) / wRange * chartHeight).toFloat()
                        }

                        val path = Path()
                        weightEntries.forEachIndexed { i, entry ->
                            val x = xForDate(entry.date)
                            val y = yForWeight(entry.weightKg!!)
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(path, weightColor, style = Stroke(width = 4f))

                        // Dots
                        weightEntries.forEach { entry ->
                            drawCircle(
                                weightColor,
                                radius = 5f,
                                center = Offset(xForDate(entry.date), yForWeight(entry.weightKg!!))
                            )
                        }

                        // Y-axis labels for weight
                        val steps = 5
                        for (i in 0..steps) {
                            val value = minW + (wRange * i / steps)
                            val y = yForWeight(value)
                            drawContext.canvas.nativeCanvas.drawText(
                                "%.1f".format(value),
                                8f,
                                y + 5f,
                                android.graphics.Paint().apply {
                                    textSize = 28f
                                    color = android.graphics.Color.parseColor("#1976D2")
                                }
                            )
                        }
                    }
                }

                // Draw kcal line
                if (showKcal) {
                    val kcalEntries = filteredEntries.filter { it.kcal != null }
                    if (kcalEntries.size >= 2) {
                        val minK = (kcalEntries.minOf { it.kcal!! } - 100).coerceAtLeast(0)
                        val maxK = kcalEntries.maxOf { it.kcal!! } + 100
                        val kRange = (maxK - minK).coerceAtLeast(1)

                        fun yForKcal(k: Int): Float {
                            return paddingTop + chartHeight - ((k - minK).toFloat() / kRange * chartHeight)
                        }

                        val path = Path()
                        kcalEntries.forEachIndexed { i, entry ->
                            val x = xForDate(entry.date)
                            val y = yForKcal(entry.kcal!!)
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(path, kcalColor, style = Stroke(width = 4f))

                        kcalEntries.forEach { entry ->
                            drawCircle(
                                kcalColor,
                                radius = 5f,
                                center = Offset(xForDate(entry.date), yForKcal(entry.kcal!!))
                            )
                        }

                        // Y-axis labels for kcal (right side)
                        if (!showWeight) {
                            val steps = 5
                            for (i in 0..steps) {
                                val value = minK + (kRange * i / steps)
                                val y = yForKcal(value)
                                drawContext.canvas.nativeCanvas.drawText(
                                    "$value",
                                    8f,
                                    y + 5f,
                                    android.graphics.Paint().apply {
                                        textSize = 28f
                                        color = android.graphics.Color.parseColor("#E64A19")
                                    }
                                )
                            }
                        } else {
                            val steps = 5
                            for (i in 0..steps) {
                                val value = minK + (kRange * i / steps)
                                val y = yForKcal(value)
                                drawContext.canvas.nativeCanvas.drawText(
                                    "$value",
                                    size.width - 55f,
                                    y + 5f,
                                    android.graphics.Paint().apply {
                                        textSize = 24f
                                        color = android.graphics.Color.parseColor("#E64A19")
                                        textAlign = android.graphics.Paint.Align.RIGHT
                                    }
                                )
                            }
                        }
                    }
                }

                // X-axis date labels
                val labelCount = (filteredEntries.size).coerceAtMost(6)
                val step = (filteredEntries.size - 1).coerceAtLeast(1) / labelCount.coerceAtLeast(1)
                for (i in 0 until filteredEntries.size step step.coerceAtLeast(1)) {
                    val entry = filteredEntries[i]
                    val x = xForDate(entry.date)
                    drawContext.canvas.nativeCanvas.drawText(
                        entry.date.format(formatter),
                        x,
                        size.height - 8f,
                        android.graphics.Paint().apply {
                            textSize = 26f
                            color = android.graphics.Color.GRAY
                            textAlign = android.graphics.Paint.Align.CENTER
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WeightChartScreenPreview() {
    val today = LocalDate.now()
    val sampleEntries = listOf(
        DailyEntry(id = "1", date = today.minusDays(10), weightKg = 83.0, kcal = 2200),
        DailyEntry(id = "2", date = today.minusDays(8), weightKg = 82.5, kcal = 2100),
        DailyEntry(id = "3", date = today.minusDays(6), weightKg = 82.3, kcal = 1950),
        DailyEntry(id = "4", date = today.minusDays(4), weightKg = 81.8, kcal = 2000),
        DailyEntry(id = "5", date = today.minusDays(2), weightKg = 81.5, kcal = 1800),
        DailyEntry(id = "6", date = today, weightKg = 81.2, kcal = 2050),
    )
    WeightTrackerTheme {
        WeightChartScreen(entries = sampleEntries)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WeightChartScreenEmptyPreview() {
    WeightTrackerTheme {
        WeightChartScreen(entries = emptyList())
    }
}
