package com.example.dailyzen.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

enum class MetricTrend {
    Positive,
    Neutral,
    Negative,
}

@Composable
fun InsightMetricCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trend: MetricTrend = MetricTrend.Neutral,
    icon: ImageVector? = null,
    accentColor: Color = DailyZenThemeTokens.colors.analytics,
    isEmpty: Boolean = false,
) {
    val colors = DailyZenThemeTokens.colors
    val subtitleColor = when {
        isEmpty -> colors.textMuted
        trend == MetricTrend.Positive -> colors.success
        trend == MetricTrend.Negative -> colors.error
        else -> colors.textSecondary
    }

    GradientSurface(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DailyZenSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isEmpty) colors.textMuted else accentColor,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(DailyZenSpacing.xs))
            Text(
                text = if (isEmpty) "—" else value,
                style = MaterialTheme.typography.displaySmall,
                color = if (isEmpty) colors.textMuted else colors.textPrimary,
                maxLines = 1,
            )
            if (subtitle != null || isEmpty) {
                Spacer(modifier = Modifier.height(DailyZenSpacing.xxs))
                Text(
                    text = if (isEmpty) "Not enough data" else subtitle.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun InsightMetricCardPreview() {
    DailyZenTheme(reducedMotion = true) {
        DailyZenBackground {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(DailyZenSpacing.lg),
                horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
            ) {
                InsightMetricCard(
                    title = "Focus time",
                    value = "14.2h",
                    subtitle = "+18% this week",
                    trend = MetricTrend.Positive,
                    icon = Icons.Outlined.Timer,
                    accentColor = DailyZenThemeTokens.colors.focus,
                    modifier = Modifier.weight(1f),
                )
                InsightMetricCard(
                    title = "Habit consistency",
                    value = "0%",
                    isEmpty = true,
                    icon = Icons.Outlined.CheckCircle,
                    accentColor = DailyZenThemeTokens.colors.habit,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
