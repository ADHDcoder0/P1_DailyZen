package com.example.dailyzen.ui.components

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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dailyzen.ui.theme.DailyZenMotion
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

enum class ReflectionPeriod {
    Morning,
    Evening,
}

@Composable
fun ReflectionCard(
    period: ReflectionPeriod,
    done: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DailyZenThemeTokens.colors
    val reducedMotion = DailyZenThemeTokens.reducedMotion
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) DailyZenMotion.pressScale else 1f,
        animationSpec = tween(DailyZenMotion.duration(DailyZenMotion.pressMs, reducedMotion)),
        label = "reflection_card_scale",
    )

    val isEvening = period == ReflectionPeriod.Evening
    val accentColor = if (isEvening) colors.eveningAccent else colors.morningAccent
    val title = if (isEvening) "Evening\nreflection" else "Morning\npreparation"

    GradientSurface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DailyZenSpacing.panelPadding),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Icon(
                imageVector = if (isEvening) Icons.Outlined.NightsStay else Icons.Outlined.WbSunny,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.height(DailyZenSpacing.md))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(DailyZenSpacing.md))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (done) colors.success.copy(alpha = 0.16f) else colors.segmentSelectedFill
                    )
                    .border(
                        width = DailyZenSpacing.hairline,
                        color = if (done) colors.success.copy(alpha = 0.5f) else colors.hairline,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (done) Icons.Outlined.Check else Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = if (done) "Completed" else "Open",
                    tint = if (done) colors.success else colors.textPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReflectionCardPreview() {
    DailyZenTheme(reducedMotion = true) {
        DailyZenBackground {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(DailyZenSpacing.lg),
                horizontalArrangement = Arrangement.spacedBy(DailyZenSpacing.sm),
            ) {
                ReflectionCard(
                    period = ReflectionPeriod.Morning,
                    done = true,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
                ReflectionCard(
                    period = ReflectionPeriod.Evening,
                    done = false,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
