package com.example.dailyzen.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class DailyZenColorPalette(
    val background: Color = Color(0xFF091322),
    val backgroundElevated: Color = Color(0xFF101D30),
    val surface: Color = Color(0xFF17263A),
    val surfaceGradientEnd: Color = Color(0xFF111F33),
    val surfaceSecondary: Color = Color(0xFF1D2E43),
    val border: Color = Color(0xFF26364A),
    val hairline: Color = Color(0x1CD3E3FF),
    val primary: Color = Color(0xFFFF786F),
    val primaryHighlight: Color = Color(0xFFFF9685),
    val primaryOnAccent: Color = Color(0xFF22151E),
    val primaryGlow: Color = Color(0x1FFF786F),
    val textPrimary: Color = Color(0xFFF5F6FA),
    val textSecondary: Color = Color(0xFFA5B0C0),
    val textMuted: Color = Color(0xFF718096),
    val success: Color = Color(0xFF77C9A5),
    val warning: Color = Color(0xFFE9B76B),
    val error: Color = Color(0xFFEF7777),
    val accentAqua: Color = Color(0xFF55D6D0),
    val accentEmerald: Color = Color(0xFF174F46),
    val journalBackground: Color = Color(0xFF050505),
    val glassFill: Color = Color(0xCC19293E),
    val glassFillOpaque: Color = Color(0xF219293E),
    val glassBorder: Color = Color(0x30DEEDFF),
    val glassHighlight: Color = Color(0x09FFFFFF),
    val glassShadow: Color = Color(0x40000000),
    val navBarFill: Color = Color(0xDF1B2A40),
    val navBarRing: Color = Color(0xFF132035),
    val navBarInactive: Color = Color(0xFFAFBED1),
    val scrim: Color = Color(0xAD010814),
    val trackSubtle: Color = Color(0x14FFFFFF),
    val heatmapEmpty: Color = Color(0x0FFFFFFF),
    val segmentContainerFill: Color = Color(0x08FFFFFF),
    val segmentSelectedFill: Color = Color(0x14FFFFFF),
    val ambientTopGlow: Color = Color(0xFF142741),
    val ambientCoralGlow: Color = Color(0x21FF8655),
    val morningAccent: Color = Color(0xFFFFB490),
    val eveningAccent: Color = Color(0xFFC0C6FF),
    val recessedTrack: Color = Color(0xCC091322),
    val habitDoneFill: Color = Color(0xFF69D3BC),
    val habitDoneIcon: Color = Color(0xFF102438),
    val habitBorder: Color = Color(0xFF8192AA),
    val focusCardStart: Color = Color(0xFF202C44),
    val focusCardEnd: Color = Color(0xFF362A40),
    val waveStroke: Color = Color(0xFFFF9486),
    val reflectionScrim: Color = Color(0x99091322),
    val reflectionCircleFill: Color = Color(0x19FFFFFF),
    val reflectionCircleBorder: Color = Color(0x35FFFFFF),
    val heroSubtitle: Color = Color(0xFFC4CEDD),
    val weekUnselectedText: Color = Color(0xFFBEC9DB),
) {
    // Semantic feature aliases (DESIGN.md §3)
    val focus: Color get() = primary
    val journal: Color get() = textPrimary
    val habit: Color get() = success
    val learning: Color get() = accentAqua
    val social: Color get() = warning
    val analytics: Color get() = accentAqua

    val moodRamp: List<Color>
        get() = listOf(error, warning, textSecondary, success, accentAqua)

    val focusHeatmapRamp: List<Color>
        get() = listOf(heatmapEmpty, accentEmerald, Color(0xFF1F7A6E), Color(0xFF33AA9F), accentAqua)

    val habitHeatmapRamp: List<Color>
        get() = listOf(heatmapEmpty, accentEmerald, Color(0xFF2D7D61), Color(0xFF4FA685), success)
}

val DefaultDailyZenColors = DailyZenColorPalette()

val LocalDailyZenColors = staticCompositionLocalOf { DefaultDailyZenColors }

// ---------------------------------------------------------------------------
// Legacy compatibility tokens (kept so unedited data/model & old screens build)
// ---------------------------------------------------------------------------
val Lightgreen = Color(0xFF55e6c1)
val ligherGreen = Color(0xFF9aecdb)
val Green = Color(0xFF58b19f)

val Darker = Color(0xFF182C61)
val Dark = Color(0xFF1C3B98)
val Darkest = Color(0xFF1C3A47)

val White = Color(0xFFeeeeee)

val Background = Color(0xFF121212)
val Surface = Color(0xFF1E1E1E)
val Primary = Color(0x473B3B98)
val OrignnalPrimary = Color(0xFFBB86FC)
val Secondary = Color(0xFF03DAC6)
val OnPrimary = Color(0xFFFFFFFF)

val OnBackground = Color(0xFFE0E0E0)
val Error = Color(0xFFCF6679)

val DeepGreen = Color(0xFF14532D)
val MediumGreen = Color(0xFF22C55E)
val LightGreen = Color(0xFFBBF7D0)

val DeepBlue = Color(0xFF1E3A8A)
val MediumBlue = Color(0xFF3B82F6)
val LightBlue = Color(0xFFBFDBFE)

val DeepAmber = Color(0xFF78350F)
val MediumAmber = Color(0xFFF59E0B)
val LightAmber = Color(0xFFFEF3C7)

val DeepViolet = Color(0xFF4C1D95)
val MediumViolet = Color(0xFF8B5CF6)
val LightViolet = Color(0xFFDDD6FE)

val DeepCoral = Color(0xFF7F1D1D)
val MediumCoral = Color(0xFFEF4444)
val LightCoral = Color(0xFFFECACA)

val DeepCyan = Color(0xFF164E63)
val MediumCyan = Color(0xFF06B6D4)
val LightCyan = Color(0xFFCFFAFE)

val DeepSlate = Color(0xFF0F172A)
val MediumSlate = Color(0xFF64748B)
val LightSlate = Color(0xFFCBD5E1)

val SoftGreen = Color(0xFF81C784)
val SoftRed = Color(0xFFE57373)
val SoftOrange = Color(0xFFFFB74D)
val SoftYellow = Color(0xFFFFF176)
