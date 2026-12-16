package com.example.dailyzen.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.dailyzen.ui.theme.DailyZenMotion
import com.example.dailyzen.ui.theme.DailyZenRadii
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

/**
 * 6dp horizontal progress bar with coral gradient fill per index.css .progress.
 */
@Composable
fun GradientProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val colors = DailyZenThemeTokens.colors
    val reducedMotion = DailyZenThemeTokens.reducedMotion
    val clamped = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(DailyZenMotion.duration(DailyZenMotion.expandedMs, reducedMotion)),
        label = "gradient_progress",
    )
    val shape = RoundedCornerShape(DailyZenRadii.card)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(shape)
            .background(colors.trackSubtle)
    ) {
        if (animated > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .fillMaxHeight()
                    .clip(shape)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(colors.primary, colors.primaryHighlight),
                        )
                    )
            )
        }
    }
}

/**
 * Decorative 23-line cubic wave backdrop for the Focus session card per ui.tsx Waves().
 */
@Composable
fun FocusWaves(modifier: Modifier = Modifier) {
    val waveColor = DailyZenThemeTokens.colors.waveStroke
    Canvas(modifier = modifier) {
        val sx = size.width / 280f
        val sy = size.height / 100f
        val strokePx = 0.8.dp.toPx()

        for (i in 0 until 23) {
            val path = Path().apply {
                moveTo(0f, (74f + i * 2f) * sy)
                cubicTo(
                    110f * sx,
                    (105f - i * 5f) * sy,
                    103f * sx,
                    (-56f + i * 8f) * sy,
                    280f * sx,
                    (64f - i * 2f) * sy,
                )
            }
            drawPath(
                path = path,
                color = waveColor.copy(alpha = 0.32f),
                style = Stroke(width = strokePx),
            )
        }
    }
}
