package com.example.dailyzen.domain.usecase

import com.example.dailyzen.domain.model.Habit
import com.example.dailyzen.domain.model.StreakStats
import com.example.dailyzen.domain.util.LocalDateKey

/**
 * Computes current streak, longest streak, and active day count from persisted activity dates.
 *
 * Rules:
 * - Only valid dates up to and including [today] are counted.
 * - Unscheduled days of week (not in [scheduledDays]) neither break nor increment a streak.
 * - Missing [today] does not reset an active streak earned up through the previous scheduled day
 *   (today grace period); any missed scheduled day strictly before [today] resets current streak to 0.
 */
object StreakCalculator {

    fun calculate(
        activeDates: Set<String>,
        today: String,
        scheduledDays: Set<Int> = Habit.ALL_DAYS_OF_WEEK
    ): StreakStats {
        if (activeDates.isEmpty() || scheduledDays.isEmpty()) {
            return StreakStats()
        }
        val todayEpoch = LocalDateKey.toEpochDay(today)
        val validActiveDates = activeDates
            .filter { LocalDateKey.isValid(it) && LocalDateKey.toEpochDay(it) <= todayEpoch }
            .toSet()

        if (validActiveDates.isEmpty()) {
            return StreakStats()
        }

        val startEpoch = validActiveDates.minOf { LocalDateKey.toEpochDay(it) }
        var currentRun = 0
        var bestRun = 0

        for (epoch in startEpoch..todayEpoch) {
            val dateKey = LocalDateKey.fromEpochDay(epoch)
            val isoDay = LocalDateKey.dayOfWeekIso(dateKey)
            if (isoDay !in scheduledDays) continue

            if (dateKey in validActiveDates) {
                currentRun++
                if (currentRun > bestRun) {
                    bestRun = currentRun
                }
            } else if (epoch < todayEpoch) {
                currentRun = 0
            }
        }

        return StreakStats(
            currentStreakDays = currentRun,
            longestStreakDays = bestRun,
            totalActiveDays = validActiveDates.size
        )
    }
}
