package com.example.dailyzen.domain.model

/**
 * A completion record for a [Habit] on a specific calendar [date] (`YYYY-MM-DD`).
 */
data class HabitCompletion(
    val id: Long = 0L,
    val habitId: Long,
    val date: String,
    val completedAtMillis: Long,
    val count: Int = 1,
    val note: String? = null
)
