package com.example.dailyzen.feature.analytics.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dailyzen.ui.components.DailyZenBackground
import com.example.dailyzen.ui.components.GradientSurface
import com.example.dailyzen.ui.components.InsightMetricCard
import com.example.dailyzen.ui.components.MetricTrend
import com.example.dailyzen.ui.theme.DailyZenMotion
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

@Immutable
data class MoodTrendsUiState(
    val year: Int = 2026,
    val averageMood: Float? = null,
    val previousDeltaLabel: String? = null,
    val monthlyAverages: List<Float?> = List(12) { null },
)

private val MonthLabels = listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")

@Composable
fun MoodTrendsScreen(
    uiState: MoodTrendsUiState,
    onPreviousYear: () -> Unit,
    onNextYear: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DailyZenThemeTokens.colors
    val reducedMotion = DailyZenThemeTokens.reducedMotion
    val hasData = uiState.monthlyAverages.any { it != null }

    val drawProgress by animateFloatAsState(
        targetValue = if (hasData) 1f else 0f,
        animationSpec = tween(DailyZenMotion.duration(DailyZenMotion.chartMs, reducedMotion)),
        label = "mood_trend_draw",
    )

    DailyZenBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = DailyZenSpacing.screenHorizontal,
                end = DailyZenSpacing.screenHorizontal,
                top = DailyZenSpacing.sm,
                bottom = DailyZenSpacing.bottomBarClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.lg),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back",
                                tint = colors.textPrimary,
                            )
                        }
                        Text(
                            text = "Mood trends",
                            style = MaterialTheme.typography.headlineLarge,
                            color = colors.textPrimary,
                        )
                    }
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

            item {
                InsightMetricCard(
                    title = "Average mood",
                    value = uiState.averageMood?.let { "%.1f / 5".format(it) } ?: "—",
                    subtitle = uiState.previousDeltaLabel,
                    trend = MetricTrend.Positive,
                    icon = Icons.Outlined.SentimentSatisfied,
                    accentColor = colors.primaryHighlight,
                    isEmpty = uiState.averageMood == null,
                )
            }

            item {
                GradientSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(DailyZenSpacing.panelPadding),
                    ) {
                        Text(
                            text = "Yearly curve",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(DailyZenSpacing.md))

                        if (!hasData) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Log mood check-ins to see your yearly trend.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textMuted,
                                )
                            }
                        } else {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                            ) {
                                val stepX = size.width / 11f
                                val padY = 16.dp.toPx()
                                val usableH = size.height - padY * 2f

                                // Horizontal guide lines (1..5)
                                for (lvl in 1..5) {
                                    val y = padY + usableH * (1f - (lvl - 1) / 4f)
                                    drawLine(
                                        color = colors.hairline,
                                        start = Offset(0f, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = 1.dp.toPx(),
                                    )
                                }

                                val pts = uiState.monthlyAverages.mapIndexedNotNull { idx, value ->
                                    value?.let {
                                        val norm = ((it - 1f) / 4f).coerceIn(0f, 1f)
                                        Offset(
                                            x = idx * stepX,
                                            y = padY + usableH * (1f - norm),
                                        )
                                    }
                                }

                                if (pts.size >= 2) {
                                    val path = Path().apply {
                                        moveTo(pts.first().x, pts.first().y)
                                        for (i in 1 until pts.size) {
                                            val prev = pts[i - 1]
                                            val curr = pts[i]
                                            val midX = (prev.x + curr.x) / 2f
                                            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                                        }
                                    }
                                    drawPath(
                                        path = path,
                                        brush = Brush.horizontalGradient(
                                            listOf(colors.primary, colors.primaryHighlight, colors.accentAqua)
                                        ),
                                        alpha = drawProgress,
                                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                                    )
                                }

                                pts.forEach { pt ->
                                    drawCircle(
                                        color = colors.primaryHighlight,
                                        radius = 4.dp.toPx() * drawProgress,
                                        center = pt,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(DailyZenSpacing.xs))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                MonthLabels.forEach { m ->
                                    Text(
                                        text = m,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textMuted,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MoodTrendsEmptyPreview() {
    DailyZenTheme(reducedMotion = true) {
        MoodTrendsScreen(
            uiState = MoodTrendsUiState(),
            onPreviousYear = {},
            onNextYear = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MoodTrendsPopulatedPreview() {
    DailyZenTheme(reducedMotion = true) {
        MoodTrendsScreen(
            uiState = MoodTrendsUiState(
                year = 2026,
                averageMood = 4.1f,
                previousDeltaLabel = "+0.3 vs 2025",
                monthlyAverages = listOf(3.4f, 3.6f, 3.9f, 3.8f, 4.2f, 4.4f, 4.1f, 4.3f, 4.5f, 4.2f, 4.0f, 4.3f),
            ),
            onPreviousYear = {},
            onNextYear = {},
            onBack = {},
        )
    }
}
