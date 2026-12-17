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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.dailyzen.ui.theme.DailyZenMotion
import com.example.dailyzen.ui.theme.DailyZenRadii
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

/**
 * Segmented control per DESIGN.md §13:
 * - Container radius 16dp, padding 4dp, hairline border
 * - Segments radius 12dp, selected fill white ~8%, textPrimary
 * - Unselected textSecondary
 */
@Composable
fun <T> SegmentedTabBar(
    items: List<T>,
    selectedItem: T,
    onSelect: (T) -> Unit,
    labelProvider: (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = DailyZenThemeTokens.colors
    val reducedMotion = DailyZenThemeTokens.reducedMotion
    val containerShape = RoundedCornerShape(DailyZenRadii.segmentContainer)
    val segmentShape = RoundedCornerShape(DailyZenRadii.control)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(colors.segmentContainerFill)
            .border(
                width = DailyZenSpacing.hairline,
                color = colors.hairline,
                shape = containerShape,
            )
            .padding(DailyZenSpacing.xxs),
        horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            val isSelected = item == selectedItem
            val interactionSource = remember(item) { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()

            val bgColor by animateColorAsState(
                targetValue = if (isSelected) colors.segmentSelectedFill else Color.Transparent,
                animationSpec = tween(DailyZenMotion.duration(DailyZenMotion.quickMs, reducedMotion)),
                label = "segment_bg",
            )
            val textColor by animateColorAsState(
                targetValue = when {
                    !enabled -> colors.textMuted
                    isSelected -> colors.textPrimary
                    else -> colors.textSecondary
                },
                animationSpec = tween(DailyZenMotion.duration(DailyZenMotion.quickMs, reducedMotion)),
                label = "segment_text",
            )
            val scale by animateFloatAsState(
                targetValue = if (isPressed && enabled) DailyZenMotion.pressScale else 1f,
                animationSpec = tween(DailyZenMotion.duration(DailyZenMotion.pressMs, reducedMotion)),
                label = "segment_scale",
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(segmentShape)
                    .background(bgColor)
                    .clickable(
                        enabled = enabled,
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Tab,
                        onClick = { onSelect(item) },
                    )
                    .semantics {
                        this.selected = isSelected
                    }
                    .padding(
                        horizontal = DailyZenSpacing.sm,
                        vertical = DailyZenSpacing.xs,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = labelProvider(item),
                    style = MaterialTheme.typography.labelLarge,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SegmentedTabBarPreview() {
    DailyZenTheme(reducedMotion = true) {
        DailyZenBackground {
            Column(
                modifier = Modifier.padding(DailyZenSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.md),
            ) {
                SegmentedTabBar(
                    items = listOf("Focus", "Short break", "Long break"),
                    selectedItem = "Focus",
                    onSelect = {},
                    labelProvider = { it },
                )
                SegmentedTabBar(
                    items = listOf("Overview", "Patterns", "Correlations", "Wellbeing"),
                    selectedItem = "Patterns",
                    onSelect = {},
                    labelProvider = { it },
                )
            }
        }
    }
}
