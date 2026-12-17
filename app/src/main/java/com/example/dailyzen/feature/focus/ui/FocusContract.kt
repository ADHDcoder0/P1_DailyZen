package com.example.dailyzen.feature.focus.ui

import androidx.compose.runtime.Immutable
import com.example.dailyzen.ui.components.MoodLevel

enum class FocusMode(val label: String, val presetsMinutes: List<Int>, val defaultMinutes: Int) {
    Focus("Focus", listOf(25, 40, 55), 25),
    ShortBreak("Short break", listOf(3, 5, 10), 5),
    LongBreak("Long break", listOf(15, 20, 30), 15),
}

@Immutable
data class CompletedSessionEvent(
    val sessionId: Long,
    val elapsedSeconds: Int,
    val modeLabel: String,
    val tagLabel: String,
)

@Immutable
data class FocusUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val mode: FocusMode = FocusMode.Focus,
    val selectedMinutes: Int = 25,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val selectedTag: String = "Studying",
    val availableTags: List<String> = listOf(
        "Studying",
        "Development",
        "Reading",
        "Writing",
        "Personal work",
    ),
    val blockedAppsCount: Int = 0,
    val showEndSessionSheet: Boolean = false,
    val completedSession: CompletedSessionEvent? = null,
) {
    val totalSeconds: Int get() = selectedMinutes * 60
    val isActive: Boolean get() = isRunning || isPaused
    val ringLabel: String
        get() = when {
            isRunning -> if (mode == FocusMode.Focus) "Focusing" else "Resting"
            isPaused -> "Paused"
            else -> "Ready"
        }
}

@Immutable
data class SessionCompleteUiState(
    val elapsedSeconds: Int = 0,
    val modeLabel: String = "Focus",
    val tagLabel: String = "Studying",
    val selectedMood: MoodLevel? = null,
    val isSaved: Boolean = false,
)
