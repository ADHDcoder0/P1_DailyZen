package com.example.dailyzen.ui.theme

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

object DailyZenMotion {
    const val pressMs = 125
    const val quickMs = 180
    const val standardMs = 240
    const val expandedMs = 300
    const val navigationMs = 350
    const val chartMs = 600
    const val ambientMs = 12_000

    const val pressScale = 0.97f
    val moodLift = 4.dp

    fun duration(targetMs: Int, reducedMotion: Boolean): Int =
        if (reducedMotion) 0 else targetMs
}

val LocalReducedMotion = staticCompositionLocalOf { false }

@Composable
fun rememberSystemReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val scale = try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        } catch (_: Exception) {
            1f
        }
        scale == 0f
    }
}
