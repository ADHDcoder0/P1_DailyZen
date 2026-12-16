package com.example.dailyzen.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.dailyzen.ui.theme.DailyZenMotion
import com.example.dailyzen.ui.theme.DailyZenRadii
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Immutable
data class DateSelectorDay(
    val epochMillis: Long,
    val weekdayShort: String,
    val dayOfMonth: String,
    val accessibilityLabel: String,
)

fun buildWeekDays(anchorMillis: Long = System.currentTimeMillis()): List<DateSelectorDay> {
    val cal = Calendar.getInstance().apply {
        timeInMillis = anchorMillis
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    // Shift to Monday of the current week
    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
    val offsetFromMonday = if (dayOfWeek == Calendar.SUNDAY) -6 else Calendar.MONDAY - dayOfWeek
    cal.add(Calendar.DAY_OF_MONTH, offsetFromMonday)

    val weekdayFmt = SimpleDateFormat("EEE", Locale.US)
    val fullFmt = SimpleDateFormat("EEEE, MMMM d", Locale.US)

    return List(7) { index ->
        val dayCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, index) }
        val date = dayCal.time
        DateSelectorDay(
            epochMillis = dayCal.timeInMillis,
            weekdayShort = weekdayFmt.format(date),
            dayOfMonth = dayCal.get(Calendar.DAY_OF_MONTH).toString(),
            accessibilityLabel = fullFmt.format(date),
        )
    }
}

@Composable
fun DateSelector(
    days: List<DateSelectorDay>,
    selectedIndex: Int,
    onSelectDay: (Int, DateSelectorDay) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DailyZenThemeTokens.colors
    val reducedMotion = DailyZenThemeTokens.reducedMotion
    val itemShape = RoundedCornerShape(DailyZenRadii.control)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        days.forEachIndexed { index, day ->
            val isSelected = index == selectedIndex
            val interactionSource = remember(index) { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()

            val bgColor by animateColorAsState(
                targetValue = if (isSelected) colors.primaryGlow else colors.surfaceSecondary.copy(alpha = 0.45f),
                animationSpec = tween(DailyZenMotion.duration(DailyZenMotion.quickMs, reducedMotion)),
                label = "date_bg",
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) colors.primaryHighlight else Color.Transparent,
                animationSpec = tween(DailyZenMotion.duration(DailyZenMotion.quickMs, reducedMotion)),
                label = "date_border",
            )
            val scale by animateFloatAsState(
                targetValue = if (isPressed) DailyZenMotion.pressScale else 1f,
                animationSpec = tween(DailyZenMotion.duration(DailyZenMotion.pressMs, reducedMotion)),
                label = "date_scale",
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(itemShape)
                    .background(bgColor)
                    .border(
                        width = DailyZenSpacing.hairline,
                        color = borderColor,
                        shape = itemShape,
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Tab,
                        onClick = { onSelectDay(index, day) },
                    )
                    .semantics {
                        this.selected = isSelected
                        this.contentDescription = day.accessibilityLabel
                    }
                    .padding(vertical = DailyZenSpacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = day.weekdayShort,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) colors.primaryHighlight else colors.textMuted,
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.height(DailyZenSpacing.xxs))
                Text(
                    text = day.dayOfMonth,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontFeatureSettings = "tnum",
                    ),
                    color = if (isSelected) colors.textPrimary else colors.textSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DateSelectorPreview() {
    DailyZenTheme(reducedMotion = true) {
        DailyZenBackground {
            val week = remember { buildWeekDays() }
            DateSelector(
                days = week,
                selectedIndex = 2,
                onSelectDay = { _, _ -> },
                modifier = Modifier.padding(DailyZenSpacing.lg),
            )
        }
    }
}
