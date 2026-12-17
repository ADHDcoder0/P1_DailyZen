package com.example.dailyzen.domain.usecase

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.dailyzen.core.database.DailyZenDatabase
import com.example.dailyzen.data.repository.FocusSessionRepositoryImpl
import com.example.dailyzen.data.repository.HabitCompletionRepositoryImpl
import com.example.dailyzen.data.repository.HabitRepositoryImpl
import com.example.dailyzen.data.repository.JournalEntryRepositoryImpl
import com.example.dailyzen.domain.model.FocusMode
import com.example.dailyzen.domain.model.FocusSession
import com.example.dailyzen.domain.model.FocusSessionStatus
import com.example.dailyzen.domain.model.Habit
import com.example.dailyzen.domain.model.HabitCompletion
import com.example.dailyzen.domain.model.JournalEntry
import com.example.dailyzen.domain.util.LocalDateKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [34])
class StreakUseCaseTest {

    private lateinit var db: DailyZenDatabase
    private lateinit var habitRepo: HabitRepositoryImpl
    private lateinit var completionRepo: HabitCompletionRepositoryImpl
    private lateinit var focusSessionRepo: FocusSessionRepositoryImpl
    private lateinit var journalRepo: JournalEntryRepositoryImpl
    private lateinit var observeStreaks: ObserveStreaksUseCase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            DailyZenDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
        habitRepo = HabitRepositoryImpl(db.habitDao())
        completionRepo = HabitCompletionRepositoryImpl(db.habitCompletionDao())
        focusSessionRepo = FocusSessionRepositoryImpl(db.focusSessionDao())
        journalRepo = JournalEntryRepositoryImpl(db, db.journalEntryDao(), db.journalImageDao())
        observeStreaks = ObserveStreaksUseCase(
            habitRepository = habitRepo,
            habitCompletionRepository = completionRepo,
            focusSessionRepository = focusSessionRepo,
            journalEntryRepository = journalRepo
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun localDateKeyHandlesLeapYearsWeekdaysAndMillisRoundTrip() {
        assertEquals("2024-03-01", LocalDateKey.plusDays("2024-02-29", 1))
        assertEquals("2025-03-01", LocalDateKey.plusDays("2025-02-28", 1))
        assertEquals("2026-01-01", LocalDateKey.plusDays("2025-12-31", 1))
        // 2026-12-16 is a Wednesday (3)
        assertEquals(3, LocalDateKey.dayOfWeekIso("2026-12-16"))

        val millis = LocalDateKey.startOfDayMillis("2026-12-16") + 3600_000L
        assertEquals("2026-12-16", LocalDateKey.fromEpochMillis(millis))
    }

    @Test
    fun streakCalculatorHandlesEmptyGracePeriodBreaksAndScheduledWeekdays() {
        val today = "2026-12-16" // Wednesday

        val empty = StreakCalculator.calculate(emptySet(), today)
        assertEquals(0, empty.currentStreakDays)
        assertEquals(0, empty.longestStreakDays)

        // Completed yesterday and day before, not yet today -> grace period preserves 2-day streak
        val grace = StreakCalculator.calculate(setOf("2026-12-14", "2026-12-15"), today)
        assertEquals(2, grace.currentStreakDays)
        assertEquals(2, grace.longestStreakDays)

        // Gap on Dec 15 breaks current streak while preserving 3-day longest streak
        val broken = StreakCalculator.calculate(
            setOf("2026-12-10", "2026-12-11", "2026-12-12", "2026-12-16"),
            today
        )
        assertEquals(1, broken.currentStreakDays)
        assertEquals(3, broken.longestStreakDays)
        assertEquals(4, broken.totalActiveDays)

        // Scheduled Mon(1), Wed(3), Fri(5): Fri Dec 11, Mon Dec 14, Wed Dec 16 -> 3 consecutive scheduled days!
        val scheduledOnly = StreakCalculator.calculate(
            activeDates = setOf("2026-12-11", "2026-12-14", "2026-12-16"),
            today = today,
            scheduledDays = setOf(1, 3, 5)
        )
        assertEquals(3, scheduledOnly.currentStreakDays)
        assertEquals(3, scheduledOnly.longestStreakDays)
    }

    @Test
    fun observeStreaksComputesHabitFocusJournalAndOverallFromStoredRecords() = runTest {
        val today = "2026-12-16"

        val habitId = habitRepo.upsertHabit(
            Habit(
                title = "MWF Run",
                scheduledDays = setOf(1, 3, 5),
                createdAtMillis = 1L,
                updatedAtMillis = 1L
            )
        )
        completionRepo.upsertCompletion(HabitCompletion(habitId = habitId, date = "2026-12-14", completedAtMillis = 10L))
        completionRepo.upsertCompletion(HabitCompletion(habitId = habitId, date = "2026-12-16", completedAtMillis = 20L))

        // Focus: completed focus on Dec 15 & Dec 16 (2 days). Break & cancelled on Dec 14 must NOT count.
        focusSessionRepo.insertSession(
            FocusSession(
                tagName = "Studying",
                mode = FocusMode.SHORT_BREAK,
                plannedDurationSeconds = 300,
                actualDurationSeconds = 300,
                status = FocusSessionStatus.COMPLETED,
                date = "2026-12-14",
                startedAtMillis = 100L,
                endedAtMillis = 400L
            )
        )
        focusSessionRepo.insertSession(
            FocusSession(
                tagName = "Studying",
                mode = FocusMode.FOCUS,
                plannedDurationSeconds = 1500,
                actualDurationSeconds = 120,
                status = FocusSessionStatus.CANCELLED,
                date = "2026-12-14",
                startedAtMillis = 500L,
                endedAtMillis = 620L
            )
        )
        focusSessionRepo.insertSession(
            FocusSession(
                tagName = "Studying",
                mode = FocusMode.FOCUS,
                plannedDurationSeconds = 1500,
                actualDurationSeconds = 1500,
                status = FocusSessionStatus.COMPLETED,
                date = "2026-12-15",
                startedAtMillis = 1000L,
                endedAtMillis = 2500L
            )
        )
        focusSessionRepo.insertSession(
            FocusSession(
                tagName = "Development",
                mode = FocusMode.FOCUS,
                plannedDurationSeconds = 1500,
                actualDurationSeconds = 1500,
                status = FocusSessionStatus.COMPLETED,
                date = "2026-12-16",
                startedAtMillis = 3000L,
                endedAtMillis = 4500L
            )
        )

        // Journal on Dec 16 only
        journalRepo.upsertEntry(
            JournalEntry(
                title = "Today",
                body = "Done",
                date = "2026-12-16",
                createdAtMillis = 5000L,
                updatedAtMillis = 5000L
            )
        )

        val perHabitStreak = observeStreaks.observeHabitStreak(habitId, today).first()
        assertEquals(2, perHabitStreak.currentStreakDays)
        assertEquals(2, perHabitStreak.longestStreakDays)

        val summary = observeStreaks.observeAllStreaks(today).first()
        assertEquals(2, summary.focusStreak.currentStreakDays)
        assertEquals(1, summary.journalStreak.currentStreakDays)
        // Overall union of active dates: Dec 14 (habit), Dec 15 (focus), Dec 16 (all) -> 3 days
        assertEquals(3, summary.overallStreak.currentStreakDays)
        assertEquals(3, summary.overallStreak.totalActiveDays)
    }
}
