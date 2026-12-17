package com.example.dailyzen.domain.model

/**
 * A user-defined recurring habit tracked on selected ISO days of the week (1 = Monday .. 7 = Sunday).
 */
data class Habit(
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val scheduledDays: Set<Int> = ALL_DAYS_OF_WEEK,
    val targetPerDay: Int = 1,
    val colorToken: String = "habit",
    val isArchived: Boolean = false,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
) {
    companion object {
        val ALL_DAYS_OF_WEEK: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7)
    }
}
