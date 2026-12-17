package com.example.dailyzen.domain.model

/**
 * User responses captured during onboarding (editable later in Settings).
 */
data class OnboardingAnswers(
    val completed: Boolean = false,
    val displayName: String = "",
    val primaryDistractions: Set<String> = emptySet(),
    val dailyScreenTimeHours: Float = 4f,
    val dailyFocusGoalMinutes: Int = 50,
    val defaultFocusDurationMinutes: Int = 25,
    val selectedStarterHabits: Set<String> = emptySet(),
    val reflectionReminderEnabled: Boolean = false
)
