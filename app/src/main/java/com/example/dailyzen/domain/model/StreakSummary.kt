package com.example.dailyzen.domain.model

data class StreakStats(
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val totalActiveDays: Int = 0
)

data class AllStreaksSummary(
    val habitStreak: StreakStats = StreakStats(),
    val focusStreak: StreakStats = StreakStats(),
    val journalStreak: StreakStats = StreakStats(),
    val overallStreak: StreakStats = StreakStats()
)
