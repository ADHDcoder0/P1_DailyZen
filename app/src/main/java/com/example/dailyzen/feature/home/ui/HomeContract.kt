package com.example.dailyzen.feature.home.ui

import androidx.compose.runtime.Immutable
import com.example.dailyzen.ui.components.DateSelectorDay
import com.example.dailyzen.ui.components.MoodLevel
import com.example.dailyzen.ui.components.buildWeekDays

@Immutable
data class HomeHabitItem(
    val id: String,
    val title: String,
    val done: Boolean,
    val kindIndex: Int = 0,
)

@Immutable
data class HomeTaskItem(
    val id: String,
    val title: String,
    val priority: String = "Normal",
    val done: Boolean = false,
)

@Immutable
data class HomeUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val userName: String = "Alex",
    val greetingPeriod: String = "morning",
    val weekDays: List<DateSelectorDay> = buildWeekDays(),
    val selectedDayIndex: Int = 0,
    val selectedDateLabel: String = "",
    val isToday: Boolean = true,
    val isFutureDay: Boolean = false,
    val morningDone: Boolean = false,
    val eveningDone: Boolean = false,
    val dailyPrompt: String = "What brought you a moment of calm today?",
    val isFocusActive: Boolean = false,
    val focusSummary: String = "25 min · Pomodoro",
    val habits: List<HomeHabitItem> = emptyList(),
    val tasks: List<HomeTaskItem> = emptyList(),
    val streakDays: Int = 0,
    val focusedMinutes: Int = 0,
    val focusGoalMinutes: Int = 50,
    val showMoodSheet: Boolean = false,
    val checkInMood: MoodLevel? = null,
    val checkInNote: String = "",
)

val DefaultDailyPrompts = listOf(
    "What brought you a moment of calm today?",
    "What’s one small thing you’re grateful for today?",
    "What made you smile today?",
    "What would you like to make more time for?",
    "When did you feel most like yourself today?",
    "What’s something you learned about yourself today?",
    "What would you like to carry into next week?",
)
