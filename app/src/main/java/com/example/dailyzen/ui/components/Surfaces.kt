package com.example.dailyzen.ui.components

import android.os.Build
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.dailyzen.ui.theme.DailyZenMotion
import com.example.dailyzen.ui.theme.DailyZenRadii
import com.example.dailyzen.ui.theme.DailyZenSpacing
import com.example.dailyzen.ui.theme.DailyZenTheme
import com.example.dailyzen.ui.theme.DailyZenThemeTokens

/**
 * Midnight navy canvas with subtle top atmospheric gradient.
 * Set [isEditorial] = true for Journal/Reflection flat near-black surface.
 */
@Composable
fun DailyZenBackground(
    modifier: Modifier = Modifier,
    isEditorial: Boolean = false,
    showAmbientGlow: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = DailyZenThemeTokens.colors
    val plainBackground = DailyZenThemeTokens.plainBackground

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isEditorial) colors.journalBackground else colors.background)
    ) {
        if (!isEditorial && !plainBackground) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.ambientTopGlow,
                            colors.background.copy(alpha = 0f),
                        ),
                        center = Offset(size.width * 0.5f, 0f),
                        radius = size.height * 0.72f,
                    )
                )
            }
            if (showAmbientGlow) {
                AmbientGlow(modifier = Modifier.fillMaxSize())
            }
        }
        content()
    }
}

/**
 * Slow breathing radial glow for Home and Focus screens.
 * Respects reduced-motion settings (static when disabled).
 */
@Composable
fun AmbientGlow(
    modifier: Modifier = Modifier,
    glowColor: Color = DailyZenThemeTokens.colors.ambientCoralGlow,
    secondaryGlowColor: Color = DailyZenThemeTokens.colors.accentEmerald.copy(alpha = 0.16f),
) {
    val reducedMotion = DailyZenThemeTokens.reducedMotion

    val pulseAlpha = if (reducedMotion) {
        0.85f
    } else {
        val transition = rememberInfiniteTransition(label = "ambient_glow")
        val animated by transition.animateFloat(
            initialValue = 0.65f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = DailyZenMotion.ambientMs),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "ambient_alpha",
        )
        animated
    }

    Canvas(modifier = modifier) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    glowColor.copy(alpha = glowColor.alpha * pulseAlpha),
                    glowColor.copy(alpha = 0f),
                ),
                center = Offset(size.width * 0.85f, size.height * 0.18f),
                radius = size.width * 0.65f,
            ),
            center = Offset(size.width * 0.85f, size.height * 0.18f),
            radius = size.width * 0.65f,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    secondaryGlowColor.copy(alpha = secondaryGlowColor.alpha * pulseAlpha),
                    secondaryGlowColor.copy(alpha = 0f),
                ),
                center = Offset(size.width * 0.15f, size.height * 0.42f),
                radius = size.width * 0.7f,
            ),
            center = Offset(size.width * 0.15f, size.height * 0.42f),
            radius = size.width * 0.7f,
        )
    }
}

/**
 * Translucent glass surface for nav bars, sheets, and overlays.
 * Uses RenderEffect blur on API 31+ (applied to background layer only so text stays crisp)
 * and falls back to a higher-alpha solid fill below API 31.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(DailyZenRadii.card),
    blurRadius: Dp = 28.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = DailyZenThemeTokens.colors
    val supportsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    Box(
        modifier = modifier
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = colors.glassShadow,
                spotColor = colors.glassShadow,
            )
            .clip(shape)
            .border(
                width = DailyZenSpacing.hairline,
                color = colors.glassBorder,
                shape = shape,
            )
    ) {
        // Dedicated background layer so blur never degrades foreground text/icons
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(
                    if (supportsBlur) {
                        Modifier
                            .background(colors.glassFill)
                            .blur(blurRadius, edgeTreatment = BlurredEdgeTreatment.Rectangle)
                    } else {
                        Modifier.background(colors.glassFillOpaque)
                    }
                )
                .drawWithContent {
                    drawContent()
                    drawLine(
                        color = colors.glassHighlight,
                        start = Offset(0f, 1f),
                        end = Offset(size.width, 1f),
                        strokeWidth = 2f,
                    )
                }
        )
        content()
    }
}

/**
 * Standard elevated card surface with subtle top-to-bottom gradient and 1dp hairline border.
 */
@Composable
fun GradientSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(DailyZenRadii.card),
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = DailyZenThemeTokens.colors

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(colors.surface, colors.surfaceGradientEnd),
                ),
                shape = shape,
            )
            .border(
                width = DailyZenSpacing.hairline,
                color = colors.hairline,
                shape = shape,
            ),
        content = content,
    )
}

@Preview(showBackground = true)
@Composable
private fun SurfacesPreview() {
    DailyZenTheme(reducedMotion = true) {
        DailyZenBackground(showAmbientGlow = true) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(DailyZenSpacing.lg),
            ) {
                GlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = DailyZenSpacing.md)
                ) {
                    Text(
                        text = "GlassSurface (API 31+ blur / opaque fallback)",
                        style = MaterialTheme.typography.titleMedium,
                        color = DailyZenThemeTokens.colors.textPrimary,
                        modifier = Modifier.padding(DailyZenSpacing.panelPadding),
                    )
                }
                GradientSurface(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "GradientSurface (Standard Card)",
                        style = MaterialTheme.typography.titleMedium,
                        color = DailyZenThemeTokens.colors.textPrimary,
                        modifier = Modifier.padding(DailyZenSpacing.panelPadding),
                    )
                }
            }
        }
    }
}
