package com.example.dailyzen.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dailyzen.ui.theme.DailyZenRadii
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

enum class HeatmapMode(val label: String) {
    Focus("Focus"),
    Mood("Mood"),
    Habits("Habits"),
}

/**
 * [level] is 0 for empty/no activity; 1..4 for Focus/Habits intensity, 1..5 for Mood.
 */
@Immutable
data class HeatmapCell(
    val id: String,
    val dateLabel: String,
    val level: Int,
    val summary: String,
)

private val WeekdayLabels = listOf("M", "T", "W", "T", "F", "S", "S")
private val CellSize = 18.dp
private val CellGap = 4.dp

@Composable
fun ActivityHeatmap(
    mode: HeatmapMode,
    cells: List<HeatmapCell>,
    selectedCellId: String?,
    onSelectMode: (HeatmapMode) -> Unit,
    onSelectCell: (HeatmapCell) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DailyZenThemeTokens.colors
    val cellShape = RoundedCornerShape(DailyZenRadii.heatmapCell)

    val ramp: List<Color> = when (mode) {
        HeatmapMode.Focus -> colors.focusHeatmapRamp
        HeatmapMode.Mood -> listOf(colors.heatmapEmpty) + colors.moodRamp
        HeatmapMode.Habits -> colors.habitHeatmapRamp
    }

    GradientSurface(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DailyZenSpacing.panelPadding),
        ) {
            SegmentedTabBar(
                items = HeatmapMode.entries,
                selectedItem = mode,
                onSelect = onSelectMode,
                labelProvider = { it.label },
            )

            Spacer(modifier = Modifier.height(DailyZenSpacing.md))

            if (cells.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = DailyZenSpacing.xl),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "No ${mode.label.lowercase()} records yet",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textMuted,
                    )
                }
            } else {
                val weeks = cells.chunked(7)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    // Weekday labels column
                    Column(
                        verticalArrangement = Arrangement.spacedBy(CellGap),
                        modifier = Modifier.padding(end = DailyZenSpacing.xs),
                    ) {
                        WeekdayLabels.forEach { day ->
                            Box(
                                modifier = Modifier.height(CellSize),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = day,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textMuted,
                                )
                            }
                        }
                    }

                    // Scrollable week columns (no glass on heatmap cells)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(CellGap),
                    ) {
                        weeks.forEach { week ->
                            Column(verticalArrangement = Arrangement.spacedBy(CellGap)) {
                                week.forEach { cell ->
                                    val isSelected = cell.id == selectedCellId
                                    val colorIndex = cell.level.coerceIn(0, ramp.lastIndex)
                                    val cellColor = ramp[colorIndex]

                                    Box(
                                        modifier = Modifier
                                            .size(CellSize)
                                            .clip(cellShape)
                                            .background(cellColor)
                                            .then(
                                                if (isSelected) {
                                                    Modifier.border(
                                                        width = 2.dp,
                                                        color = colors.textPrimary,
                                                        shape = cellShape,
                                                    )
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable(
                                                role = Role.Button,
                                                onClick = { onSelectCell(cell) },
                                            )
                                            .semantics {
                                                selected = isSelected
                                                contentDescription = "${cell.dateLabel}: ${cell.summary}"
                                            },
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(DailyZenSpacing.md))

                // Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (mode == HeatmapMode.Mood) "Terrible" else "Less",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted,
                    )
                    Spacer(modifier = Modifier.width(DailyZenSpacing.xs))
                    Row(horizontalArrangement = Arrangement.spacedBy(CellGap)) {
                        ramp.forEach { swatchColor ->
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(RoundedCornerShape(DailyZenRadii.heatmapCell))
                                    .background(swatchColor)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(DailyZenSpacing.xs))
                    Text(
                        text = if (mode == HeatmapMode.Mood) "Great" else "More",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ActivityHeatmapPreview() {
    DailyZenTheme(reducedMotion = true) {
        DailyZenBackground {
            val sampleCells = List(12 * 7) { idx ->
                val level = if (idx % 5 == 0) 0 else (idx % 4) + 1
                HeatmapCell(
                    id = "day-$idx",
                    dateLabel = "Day ${idx + 1}",
                    level = level,
                    summary = "${level * 25} min",
                )
            }
            Column(
                modifier = Modifier.padding(DailyZenSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.md),
            ) {
                ActivityHeatmap(
                    mode = HeatmapMode.Focus,
                    cells = sampleCells,
                    selectedCellId = "day-10",
                    onSelectMode = {},
                    onSelectCell = {},
                )
                ActivityHeatmap(
                    mode = HeatmapMode.Mood,
                    cells = emptyList(),
                    selectedCellId = null,
                    onSelectMode = {},
                    onSelectCell = {},
                )
            }
        }
    }
}
