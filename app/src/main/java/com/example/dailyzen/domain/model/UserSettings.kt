package com.example.dailyzen.domain.model

/**
 * Persisted application and focus preferences.
 */
data class UserSettings(
    val displayName: String = "",
    val dailyFocusGoalMinutes: Int = 50,
    val focusDurationMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val longBreakMinutes: Int = 15,
    val plainMidnightBackground: Boolean = false,
    val reduceMotion: Boolean = false,
    val doNotDisturbEnabled: Boolean = false,
    val alwaysOnDisplayEnabled: Boolean = false,
    val dailyReflectionReminderEnabled: Boolean = false,
    val dailyReflectionReminderTime: String = "20:00"
)
