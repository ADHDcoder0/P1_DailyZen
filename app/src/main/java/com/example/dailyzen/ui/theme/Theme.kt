package com.example.dailyzen.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private fun dailyZenDarkColorScheme(palette: DailyZenColorPalette) = darkColorScheme(
    primary = palette.primary,
    onPrimary = palette.primaryOnAccent,
    primaryContainer = palette.primaryHighlight,
    onPrimaryContainer = palette.primaryOnAccent,
    secondary = palette.accentAqua,
    onSecondary = palette.background,
    secondaryContainer = palette.accentEmerald,
    onSecondaryContainer = palette.textPrimary,
    tertiary = palette.warning,
    onTertiary = palette.background,
    background = palette.background,
    onBackground = palette.textPrimary,
    surface = palette.surface,
    onSurface = palette.textPrimary,
    surfaceVariant = palette.surfaceSecondary,
    onSurfaceVariant = palette.textSecondary,
    outline = palette.border,
    outlineVariant = palette.hairline,
    error = palette.error,
    onError = palette.primaryOnAccent,
    scrim = palette.scrim,
)

private fun dailyZenLightColorScheme(palette: DailyZenColorPalette) = lightColorScheme(
    primary = palette.primary,
    onPrimary = palette.primaryOnAccent,
    secondary = palette.accentAqua,
    background = palette.background,
    onBackground = palette.textPrimary,
    surface = palette.surface,
    onSurface = palette.textPrimary,
    error = palette.error,
)

val LocalPlainMidnightBackground = staticCompositionLocalOf { false }

object DailyZenThemeTokens {
    val colors: DailyZenColorPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalDailyZenColors.current

    val reducedMotion: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalReducedMotion.current

    val plainBackground: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalPlainMidnightBackground.current
}

@Composable
fun DailyZenTheme(
    darkTheme: Boolean = true,
    reducedMotion: Boolean = rememberSystemReducedMotion(),
    plainBackground: Boolean = false,
    palette: DailyZenColorPalette = DefaultDailyZenColors,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) {
        dailyZenDarkColorScheme(palette)
    } else {
        dailyZenLightColorScheme(palette)
    }

    CompositionLocalProvider(
        LocalDailyZenColors provides palette,
        LocalReducedMotion provides reducedMotion,
        LocalPlainMidnightBackground provides plainBackground,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = DailyZenShapes,
            typography = DailyZenTypography,
            content = content,
        )
    }
}
