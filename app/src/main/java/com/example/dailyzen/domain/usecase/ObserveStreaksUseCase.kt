package com.example.dailyzen.domain.usecase

import com.example.dailyzen.domain.model.AllStreaksSummary
import com.example.dailyzen.domain.model.FocusMode
import com.example.dailyzen.domain.model.FocusSessionStatus
import com.example.dailyzen.domain.model.StreakStats
import com.example.dailyzen.domain.repository.FocusSessionRepository
import com.example.dailyzen.domain.repository.HabitCompletionRepository
import com.example.dailyzen.domain.repository.HabitRepository
import com.example.dailyzen.domain.repository.JournalEntryRepository
import com.example.dailyzen.domain.util.LocalDateKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Observes habit, focus, journal, and overall streaks computed strictly from stored records.
 */
class ObserveStreaksUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val habitCompletionRepository: HabitCompletionRepository,
    private val focusSessionRepository: FocusSessionRepository,
    private val journalEntryRepository: JournalEntryRepository
) {
    fun observeAllStreaks(today: String = currentTodayKey()): Flow<AllStreaksSummary> =
        combine(
            habitCompletionRepository.observeAllCompletions(),
            focusSessionRepository.observeAllSessions(),
            journalEntryRepository.observeAllEntries()
        ) { completions, sessions, journals ->
            val habitDates = completions.map { it.date }.toSet()
            val focusDates = sessions
                .filter { it.mode == FocusMode.FOCUS && it.status == FocusSessionStatus.COMPLETED }
                .map { it.date }
                .toSet()
            val journalDates = journals.map { it.date }.toSet()
            val allDates = habitDates + focusDates + journalDates

            AllStreaksSummary(
                habitStreak = StreakCalculator.calculate(habitDates, today),
                focusStreak = StreakCalculator.calculate(focusDates, today),
                journalStreak = StreakCalculator.calculate(journalDates, today),
                overallStreak = StreakCalculator.calculate(allDates, today)
            )
        }

    fun observeHabitStreak(
        habitId: Long,
        today: String = currentTodayKey()
    ): Flow<StreakStats> =
        combine(
            habitRepository.observeHabitById(habitId),
            habitCompletionRepository.observeCompletionsForHabit(habitId)
        ) { habit, completions ->
            if (habit == null) {
                StreakStats()
            } else {
                StreakCalculator.calculate(
                    activeDates = completions.map { it.date }.toSet(),
                    today = today,
                    scheduledDays = habit.scheduledDays
                )
            }
        }

    fun observeFocusStreak(today: String = currentTodayKey()): Flow<StreakStats> =
        focusSessionRepository.observeAllSessions().map { sessions ->
            val focusDates = sessions
                .filter { it.mode == FocusMode.FOCUS && it.status == FocusSessionStatus.COMPLETED }
                .map { it.date }
                .toSet()
            StreakCalculator.calculate(focusDates, today)
        }

    fun observeJournalStreak(today: String = currentTodayKey()): Flow<StreakStats> =
        journalEntryRepository.observeAllEntries().map { entries ->
            val journalDates = entries.map { it.date }.toSet()
            StreakCalculator.calculate(journalDates, today)
        }

    private fun currentTodayKey(): String =
        LocalDateKey.fromEpochMillis(System.currentTimeMillis())
}
