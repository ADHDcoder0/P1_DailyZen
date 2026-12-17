package com.example.dailyzen.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dailyzen.ui.theme.DailyZenMotion
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

fun formatTimerSeconds(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val minutes = safe / 60
    val seconds = safe % 60
    return "%02d:%02d".format(minutes, seconds)
}

/**
 * 300-unit circular focus timer dial per DESIGN.md §13:
 * - Outer 12dp faint halo
 * - Recessed fill (#091322 @ 80%)
 * - Track (#FFFFFF @ 8%), stroke 7dp
 * - Progress arc (primary coral, round cap, soft coral glow)
 * - Tabular numerals + uppercase status label
 */
@Composable
fun FocusTimerRing(
    remainingSeconds: Int,
    totalSeconds: Int,
    label: String,
    modifier: Modifier = Modifier,
    size: Dp = 280.dp,
    isPaused: Boolean = false,
) {
    val colors = DailyZenThemeTokens.colors
    val reducedMotion = DailyZenThemeTokens.reducedMotion
    val safeTotal = totalSeconds.coerceAtLeast(1)
    val rawProgress = (remainingSeconds.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)

    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(
            durationMillis = DailyZenMotion.duration(DailyZenMotion.standardMs, reducedMotion)
        ),
        label = "timer_ring_progress",
    )

    val formattedTime = formatTimerSeconds(remainingSeconds)

    Box(
        modifier = modifier
            .size(size)
            .semantics {
                contentDescription = "$label, $formattedTime remaining"
            },
        contentAlignment = Alignment.Center,
    ) {
        // Outer 12dp faint halo + recessed circle
        Box(
            modifier = Modifier
                .size(size - 24.dp)
                .clip(CircleShape)
                .background(colors.recessedTrack)
        )

        Canvas(modifier = Modifier.size(size)) {
            val haloWidth = 12.dp.toPx()
            val strokePx = 7.dp.toPx()
            val inset = haloWidth + strokePx / 2f
            val arcSize = Size(
                width = this.size.width - inset * 2f,
                height = this.size.height - inset * 2f,
            )
            val topLeft = Offset(inset, inset)

            // Faint outer halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.primaryGlow.copy(alpha = if (isPaused) 0.05f else 0.14f),
                        Color.Transparent,
                    ),
                ),
                radius = this.size.minDimension / 2f,
            )

            // Track ring
            drawArc(
                color = colors.trackSubtle,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            val sweep = 360f * animatedProgress
            if (sweep > 0f) {
                // Soft coral glow behind progress arc
                drawArc(
                    color = colors.primary.copy(alpha = if (isPaused) 0.12f else 0.24f),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx * 2.2f, cap = StrokeCap.Round),
                )

                // Primary progress arc
                drawArc(
                    color = if (isPaused) colors.primary.copy(alpha = 0.65f) else colors.primary,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = formattedTime,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 60.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(DailyZenSpacing.xxs))
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp,
                ),
                color = colors.primaryHighlight,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FocusTimerRingPreview() {
    DailyZenTheme(reducedMotion = true) {
        DailyZenBackground(showAmbientGlow = true) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(DailyZenSpacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(DailyZenSpacing.xl),
            ) {
                FocusTimerRing(
                    remainingSeconds = 1125,
                    totalSeconds = 1500,
                    label = "Focus",
                )
                FocusTimerRing(
                    remainingSeconds = 300,
                    totalSeconds = 1500,
                    label = "Paused",
                    isPaused = true,
                    size = 200.dp,
                )
            }
        }
    }
}
