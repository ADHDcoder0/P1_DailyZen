package com.example.dailyzen.feature.analytics.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dailyzen.ui.components.ActivityHeatmap
import com.example.dailyzen.ui.components.DailyZenBackground
import com.example.dailyzen.ui.components.GradientSurface
import com.example.dailyzen.ui.components.HeatmapCell
import com.example.dailyzen.ui.components.HeatmapMode
import com.example.dailyzen.ui.components.InsightMetricCard
import com.example.dailyzen.ui.components.MetricTrend
import com.example.dailyzen.ui.components.SegmentedTabBar
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

private val MonthShortLabels = listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    uiState: AnalyticsUiState,
    onSelectTab: (AnalyticsTab) -> Unit,
    onSelectRange: (AnalyticsRange) -> Unit,
    onPreviousYear: () -> Unit,
    onNextYear: () -> Unit,
    onSelectHeatmapMode: (HeatmapMode) -> Unit,
    onSelectDayCell: (HeatmapCell) -> Unit,
    onDismissDaySheet: () -> Unit,
    onOpenTimeline: () -> Unit,
    onOpenMoodTrends: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DailyZenThemeTokens.colors

    DailyZenBackground(modifier = modifier) {
        when {
            uiState.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.primary)
                }
            }
            uiState.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(DailyZenSpacing.screenHorizontal),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.error,
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                    contentPadding = PaddingValues(
                        start = DailyZenSpacing.screenHorizontal,
                        end = DailyZenSpacing.screenHorizontal,
                        top = DailyZenSpacing.lg,
                        bottom = DailyZenSpacing.bottomBarClearance,
                    ),
                    verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.md),
                ) {
                    // Header + Year switcher
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Analytics",
                                style = MaterialTheme.typography.displayMedium,
                                color = colors.textPrimary,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(colors.segmentSelectedFill)
                                        .border(DailyZenSpacing.hairline, colors.hairline, CircleShape)
                                        .clickable(onClick = onPreviousYear),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                        contentDescription = "Previous year",
                                        tint = colors.textPrimary,
                                    )
                                }
                                Text(
                                    text = uiState.year.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary,
                                )
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(colors.segmentSelectedFill)
                                        .border(DailyZenSpacing.hairline, colors.hairline, CircleShape)
                                        .clickable(onClick = onNextYear),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                        contentDescription = "Next year",
                                        tint = colors.textPrimary,
                                    )
                                }
                            }
                        }
                    }

                    // 4 main tabs: Overview · Patterns · Correlations · Wellbeing
                    item {
                        SegmentedTabBar(
                            items = AnalyticsTab.entries,
                            selectedItem = uiState.selectedTab,
                            onSelect = onSelectTab,
                            labelProvider = { it.label },
                        )
                    }

                    when (uiState.selectedTab) {
                        AnalyticsTab.Overview -> {
                            item {
                                SegmentedTabBar(
                                    items = AnalyticsRange.entries,
                                    selectedItem = uiState.selectedRange,
                                    onSelect = onSelectRange,
                                    labelProvider = { it.label },
                                )
                            }

                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                                    ) {
                                        InsightMetricCard(
                                            title = "Focus time",
                                            value = uiState.focusHours?.let { "%.1fh".format(it) } ?: "—",
                                            icon = Icons.Outlined.Timer,
                                            accentColor = colors.focus,
                                            isEmpty = uiState.focusHours == null,
                                            modifier = Modifier.weight(1f),
                                        )
                                        InsightMetricCard(
                                            title = "Avg mood",
                                            value = uiState.avgMood?.let { "%.1f".format(it) } ?: "—",
                                            icon = Icons.Outlined.SentimentSatisfied,
                                            accentColor = colors.primaryHighlight,
                                            isEmpty = uiState.avgMood == null,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                                    ) {
                                        InsightMetricCard(
                                            title = "Habits",
                                            value = uiState.habitConsistencyPct?.let { "$it%" } ?: "—",
                                            icon = Icons.Outlined.CheckCircle,
                                            accentColor = colors.habit,
                                            isEmpty = uiState.habitConsistencyPct == null,
                                            modifier = Modifier.weight(1f),
                                        )
                                        InsightMetricCard(
                                            title = "Journal",
                                            value = uiState.journalEntriesCount?.toString() ?: "—",
                                            icon = Icons.Outlined.Book,
                                            accentColor = colors.analytics,
                                            isEmpty = uiState.journalEntriesCount == null,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                                    ) {
                                        InsightMetricCard(
                                            title = "Sessions",
                                            value = uiState.focusSessionsCount?.toString() ?: "—",
                                            icon = Icons.Outlined.Insights,
                                            accentColor = colors.focus,
                                            isEmpty = uiState.focusSessionsCount == null,
                                            modifier = Modifier.weight(1f),
                                        )
                                        InsightMetricCard(
                                            title = "Active days",
                                            value = if (uiState.activeDaysCount == 0) "—" else uiState.activeDaysCount.toString(),
                                            icon = Icons.Outlined.CalendarToday,
                                            accentColor = colors.analytics,
                                            isEmpty = uiState.activeDaysCount == 0,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }

                            item {
                                ActivityHeatmap(
                                    mode = uiState.heatmapMode,
                                    cells = uiState.heatmapCells,
                                    selectedCellId = uiState.selectedDayCell?.id,
                                    onSelectMode = onSelectHeatmapMode,
                                    onSelectCell = onSelectDayCell,
                                )
                            }

                            item {
                                GradientSurface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onOpenMoodTrends)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(DailyZenSpacing.panelPadding),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column {
                                            Text(
                                                text = "Mood trends",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = colors.textPrimary,
                                            )
                                            Text(
                                                text = "View yearly mood curve & comparisons",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.textSecondary,
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                            contentDescription = "Open mood trends",
                                            tint = colors.primaryHighlight,
                                        )
                                    }
                                }
                            }
                        }

                        AnalyticsTab.Patterns -> {
                            item {
                                MonthlyFocusBarCard(monthlyHours = uiState.monthlyFocusHours)
                            }
                            item {
                                if (uiState.yearActiveDaysCount < 14 || uiState.patternNotes.isEmpty()) {
                                    InsufficientDataCard(
                                        title = "Patterns",
                                        message = "Not enough data yet. At least 14 active days are needed to surface reliable patterns.",
                                    )
                                } else {
                                    GradientSurface(modifier = Modifier.fillMaxWidth()) {
                                        Column(
                                            modifier = Modifier.padding(DailyZenSpacing.panelPadding),
                                            verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
                                        ) {
                                            Text(
                                                text = "Observed patterns",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = colors.textPrimary,
                                            )
                                            uiState.patternNotes.forEach { note ->
                                                Text(
                                                    text = "• $note",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = colors.textSecondary,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        AnalyticsTab.Correlations -> {
                            item {
                                Text(
                                    text = "Associations only — correlation does not imply causation.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary,
                                )
                            }
                            uiState.correlations.forEach { series ->
                                item {
                                    CorrelationCard(series = series)
                                }
                            }
                        }

                        AnalyticsTab.Wellbeing -> {
                            if (uiState.wellbeingIndicators.isEmpty()) {
                                item {
                                    InsufficientDataCard(
                                        title = "Wellbeing overview",
                                        message = "Descriptive wellbeing indicators appear once you log focus, mood, or reflection sessions.",
                                    )
                                }
                            } else {
                                uiState.wellbeingIndicators.forEach { indicator ->
                                    item {
                                        InsightMetricCard(
                                            title = indicator.title,
                                            value = indicator.status,
                                            subtitle = indicator.description,
                                            trend = MetricTrend.Neutral,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val selectedCell = uiState.selectedDayCell
        if (selectedCell != null) {
            ModalBottomSheet(
                onDismissRequest = onDismissDaySheet,
                containerColor = colors.backgroundElevated,
                contentColor = colors.textPrimary,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = DailyZenSpacing.lg,
                            vertical = DailyZenSpacing.md,
                        ),
                    verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
                ) {
                    Text(
                        text = selectedCell.dateLabel,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = selectedCell.summary,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(DailyZenSpacing.xs))
                    Button(
                        onClick = {
                            onDismissDaySheet()
                            onOpenTimeline()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.primaryOnAccent,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Open timeline")
                    }
                    Spacer(modifier = Modifier.height(DailyZenSpacing.lg))
                }
            }
        }
    }
}

@Composable
private fun MonthlyFocusBarCard(monthlyHours: List<Float>) {
    val colors = DailyZenThemeTokens.colors
    val hasData = monthlyHours.any { it > 0f }
    val maxVal = (monthlyHours.maxOrNull() ?: 1f).coerceAtLeast(1f)

    GradientSurface(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(DailyZenSpacing.panelPadding)) {
            Text(
                text = "Monthly focus · hours",
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(DailyZenSpacing.md))
            if (!hasData) {
                Text(
                    text = "No records this year.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textMuted,
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                ) {
                    val slotWidth = size.width / 12f
                    val barWidth = (slotWidth * 0.55f).coerceAtMost(18.dp.toPx())
                    monthlyHours.take(12).forEachIndexed { idx, value ->
                        val h = (value / maxVal) * (size.height - 8.dp.toPx())
                        if (h > 0f) {
                            drawRoundRect(
                                color = colors.primaryHighlight,
                                topLeft = Offset(
                                    x = idx * slotWidth + (slotWidth - barWidth) / 2f,
                                    y = size.height - h,
                                ),
                                size = Size(barWidth, h),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(DailyZenSpacing.xs))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                ) {
                    MonthShortLabels.forEach { label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CorrelationCard(series: CorrelationSeries) {
    val colors = DailyZenThemeTokens.colors
    GradientSurface(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(DailyZenSpacing.panelPadding),
            verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
        ) {
            Text(
                text = series.title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
            )
            if (!series.hasEnoughData) {
                Text(
                    text = "Not enough data. At least 14 paired observations with variation are needed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textMuted,
                )
            } else {
                val maxX = series.points.maxOf { it.first }.coerceAtLeast(1f)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                ) {
                    val axis = Path().apply {
                        moveTo(8.dp.toPx(), 0f)
                        lineTo(8.dp.toPx(), size.height - 8.dp.toPx())
                        lineTo(size.width, size.height - 8.dp.toPx())
                    }
                    drawPath(axis, color = colors.hairline, style = Stroke(width = 1.dp.toPx()))
                    series.points.forEach { (x, y) ->
                        val px = 12.dp.toPx() + (x / maxX) * (size.width - 20.dp.toPx())
                        val py = (size.height - 12.dp.toPx()) - ((y / 5f).coerceIn(0f, 1f)) * (size.height - 20.dp.toPx())
                        drawCircle(
                            color = colors.primaryHighlight.copy(alpha = 0.6f),
                            radius = 4.dp.toPx(),
                            center = Offset(px, py),
                        )
                    }
                }
                Text(
                    text = "${series.points.size} paired observations",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted,
                )
            }
        }
    }
}

@Composable
private fun InsufficientDataCard(
    title: String,
    message: String,
) {
    val colors = DailyZenThemeTokens.colors
    GradientSurface(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(DailyZenSpacing.panelPadding),
            verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xs),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AnalyticsEmptyPreview() {
    DailyZenTheme(reducedMotion = true) {
        AnalyticsScreen(
            uiState = AnalyticsUiState(),
            onSelectTab = {},
            onSelectRange = {},
            onPreviousYear = {},
            onNextYear = {},
            onSelectHeatmapMode = {},
            onSelectDayCell = {},
            onDismissDaySheet = {},
            onOpenTimeline = {},
            onOpenMoodTrends = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AnalyticsPopulatedPreview() {
    DailyZenTheme(reducedMotion = true) {
        AnalyticsScreen(
            uiState = AnalyticsUiState(
                focusHours = 18.5f,
                avgMood = 4.2f,
                habitConsistencyPct = 84,
                journalEntriesCount = 12,
                focusSessionsCount = 26,
                activeDaysCount = 19,
                heatmapCells = List(8 * 7) { i ->
                    HeatmapCell("c-$i", "Dec ${i + 1}", (i % 5), "${(i % 4) * 25} min focus")
                },
            ),
            onSelectTab = {},
            onSelectRange = {},
            onPreviousYear = {},
            onNextYear = {},
            onSelectHeatmapMode = {},
            onSelectDayCell = {},
            onDismissDaySheet = {},
            onOpenTimeline = {},
            onOpenMoodTrends = {},
        )
    }
}
