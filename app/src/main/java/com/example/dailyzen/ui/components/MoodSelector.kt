package com.example.dailyzen.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dailyzen.ui.theme.DailyZenMotion
import com.example.dailyzen.ui.theme.DailyZenRadii
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

enum class MoodLevel(val level: Int, val label: String) {
    Terrible(1, "Terrible"),
    Low(2, "Low"),
    Okay(3, "Okay"),
    Good(4, "Good"),
    Great(5, "Great"),
}

/**
 * 5-point mood selector per DESIGN.md §13:
 * - Canvas-drawn face: filled circle, two dot eyes, curved mouth per level 1..5
 * - Selected uses primaryHighlight and lifts 4dp with overshoot spring (0ms if reducedMotion)
 */
@Composable
fun MoodSelector(
    selectedMood: MoodLevel?,
    onSelectMood: (MoodLevel?) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = DailyZenThemeTokens.colors
    val reducedMotion = DailyZenThemeTokens.reducedMotion

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MoodLevel.entries.forEachIndexed { index, mood ->
            val isSelected = selectedMood == mood
            val interactionSource = remember(mood) { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()

            val faceColor by animateColorAsState(
                targetValue = when {
                    !enabled -> colors.textMuted.copy(alpha = 0.45f)
                    isSelected -> colors.primaryHighlight
                    selectedMood != null -> colors.textMuted
                    else -> colors.textSecondary
                },
                animationSpec = tween(DailyZenMotion.duration(DailyZenMotion.quickMs, reducedMotion)),
                label = "mood_color",
            )

            val liftOffset by animateDpAsState(
                targetValue = if (isSelected) -DailyZenMotion.moodLift else 0.dp,
                animationSpec = if (reducedMotion) {
                    tween(0)
                } else {
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    )
                },
                label = "mood_lift",
            )

            val pressScale by animateFloatAsState(
                targetValue = if (isPressed && enabled) DailyZenMotion.pressScale else 1f,
                animationSpec = tween(DailyZenMotion.duration(DailyZenMotion.pressMs, reducedMotion)),
                label = "mood_press",
            )

            Column(
                modifier = Modifier
                    .offset(y = liftOffset)
                    .graphicsLayer {
                        scaleX = pressScale
                        scaleY = pressScale
                    }
                    .clip(RoundedCornerShape(DailyZenRadii.control))
                    .clickable(
                        enabled = enabled,
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.RadioButton,
                        onClick = {
                            onSelectMood(if (isSelected) null else mood)
                        },
                    )
                    .semantics {
                        this.selected = isSelected
                        this.contentDescription = "Mood ${mood.label}"
                    }
                    .padding(horizontal = DailyZenSpacing.xxs, vertical = DailyZenSpacing.xs),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Canvas(modifier = Modifier.size(42.dp)) {
                    val scale = size.minDimension / 40f
                    drawCircle(
                        color = faceColor,
                        radius = 19f * scale,
                        center = Offset(20f * scale, 20f * scale),
                    )
                    // Eyes
                    drawCircle(
                        color = colors.background,
                        radius = 1.7f * scale,
                        center = Offset(14f * scale, 16f * scale),
                    )
                    drawCircle(
                        color = colors.background,
                        radius = 1.7f * scale,
                        center = Offset(26f * scale, 16f * scale),
                    )
                    // Curved mouth matching prototype formula: M13 (26-i) Q20 (14+i*5) 27 (26-i)
                    val endY = (26f - index) * scale
                    val ctrlY = (14f + index * 5f) * scale
                    val path = Path().apply {
                        moveTo(13f * scale, endY)
                        quadraticTo(20f * scale, ctrlY, 27f * scale, endY)
                    }
                    drawPath(
                        path = path,
                        color = colors.background,
                        style = Stroke(width = 2f * scale, cap = StrokeCap.Round),
                    )
                }
                Spacer(modifier = Modifier.height(DailyZenSpacing.xxs))
                Text(
                    text = mood.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) colors.primaryHighlight else colors.textSecondary,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MoodSelectorPreview() {
    DailyZenTheme(reducedMotion = true) {
        DailyZenBackground {
            Column(
                modifier = Modifier.padding(DailyZenSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xl),
            ) {
                MoodSelector(selectedMood = null, onSelectMood = {})
                MoodSelector(selectedMood = MoodLevel.Good, onSelectMood = {})
            }
        }
    }
}
