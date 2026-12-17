package com.example.dailyzen.feature.journal.ui

import com.example.dailyzen.domain.model.FocusMode
import com.example.dailyzen.domain.model.FocusSession
import com.example.dailyzen.domain.model.FocusSessionStatus
import com.example.dailyzen.domain.model.Habit
import com.example.dailyzen.domain.model.HabitCompletion
import com.example.dailyzen.domain.model.JournalEntry
import com.example.dailyzen.domain.model.MoodPeriod
import com.example.dailyzen.domain.model.MoodRecord
import com.example.dailyzen.domain.model.ReflectionEntry
import com.example.dailyzen.domain.model.ReflectionPromptAnswer
import com.example.dailyzen.domain.model.ReflectionType
import com.example.dailyzen.domain.model.Todo
import com.example.dailyzen.domain.usecase.GetDailyTimelineUseCase
import com.example.dailyzen.domain.util.LocalDateKey
import com.example.dailyzen.fake.FakeFocusSessionRepository
import com.example.dailyzen.fake.FakeHabitCompletionRepository
import com.example.dailyzen.fake.FakeHabitRepository
import com.example.dailyzen.fake.FakeJournalEntryRepository
import com.example.dailyzen.fake.FakeMoodRecordRepository
import com.example.dailyzen.fake.FakeReflectionEntryRepository
import com.example.dailyzen.fake.FakeTodoRepository
import com.example.dailyzen.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DailyTimelineViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val todayKey = "2026-12-16" // Wednesday
    private val todayStart = LocalDateKey.startOfDayMillis(todayKey)
    private val nowMillis = todayStart + 18 * 3600_000L

    @Test
    fun combinesSeparateTablesAcrossDayWeekMonthAndPeriodNavigation() = runTest {
        val habits = FakeHabitRepository(listOf(Habit(id = 1L, title = "Hydrate")))
        val completions = FakeHabitCompletionRepository(
            listOf(
                HabitCompletion(id = 1L, habitId = 1L, date = "2026-12-16", completedAtMillis = todayStart + 9 * 3600_000L),
            )
        )
        val sessions = FakeFocusSessionRepository(
            listOf(
                FocusSession(
                    id = 1L,
                    tagName = "Development",
                    mode = FocusMode.FOCUS,
                    plannedDurationSeconds = 1500,
                    actualDurationSeconds = 1500,
                    status = FocusSessionStatus.COMPLETED,
                    date = "2026-12-15",
                    startedAtMillis = LocalDateKey.startOfDayMillis("2026-12-15") + 10 * 3600_000L,
                    endedAtMillis = LocalDateKey.startOfDayMillis("2026-12-15") + 10 * 3600_000L + 1_500_000L,
                )
            )
        )
        val moods = FakeMoodRecordRepository(
            listOf(
                MoodRecord(id = 1L, rating = 4, period = MoodPeriod.GENERAL, date = "2026-12-16", recordedAtMillis = todayStart + 12 * 3600_000L),
            )
        )
        val journals = FakeJournalEntryRepository(
            listOf(
                JournalEntry(id = 1L, title = "Evening note", body = "Calm", date = "2026-12-03", createdAtMillis = LocalDateKey.startOfDayMillis("2026-12-03") + 20 * 3600_000L),
            )
        )
        val reflections = FakeReflectionEntryRepository(
            listOf(
                ReflectionEntry(
                    id = 1L,
                    type = ReflectionType.MORNING,
                    date = "2026-12-16",
                    answers = listOf(ReflectionPromptAnswer("Priority?", "Finish timeline")),
                    moodRating = 5,
                    createdAtMillis = todayStart + 8 * 3600_000L,
                )
            )
        )
        val todos = FakeTodoRepository(
            listOf(
                Todo(
                    id = 1L,
                    title = "Review tests",
                    isCompleted = true,
                    completedAtMillis = todayStart + 16 * 3600_000L,
                )
            )
        )

        val useCase = GetDailyTimelineUseCase(
            habitRepository = habits,
            habitCompletionRepository = completions,
            focusSessionRepository = sessions,
            moodRecordRepository = moods,
            journalEntryRepository = journals,
            reflectionEntryRepository = reflections,
            todoRepository = todos,
        )
        val vm = DailyTimelineViewModel(useCase) { nowMillis }
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        // Day (2026-12-16): Task(16h), Mood(12h), Habit(9h), Reflection(8h)
        val dayState = vm.uiState.value
        assertEquals("Today", dayState.periodLabel)
        assertEquals(4, dayState.entries.size)
        assertEquals(
            listOf(TimelineKind.Task, TimelineKind.Mood, TimelineKind.Habit, TimelineKind.Reflection),
            dayState.entries.map { it.kind },
        )

        // Previous day (2026-12-15): Yesterday with Focus session
        vm.previousPeriod()
        assertEquals("Yesterday", vm.uiState.value.periodLabel)
        assertEquals(1, vm.uiState.value.entries.size)
        assertEquals(TimelineKind.Focus, vm.uiState.value.entries.single().kind)
        assertEquals("25 min · Focus · Completed", vm.uiState.value.entries.single().detail)

        // Next day back to Today, switch to Week (Mon Dec 14 - Sun Dec 20): 5 entries
        vm.nextPeriod()
        vm.selectRange(TimelineRange.Week)
        assertEquals(5, vm.uiState.value.entries.size)

        // Switch to Month (December 2026): includes Dec 3 Journal -> 6 entries
        vm.selectRange(TimelineRange.Month)
        assertEquals("December 2026", vm.uiState.value.periodLabel)
        assertEquals(6, vm.uiState.value.entries.size)

        // Next month (January 2027) -> empty
        vm.nextPeriod()
        assertEquals("January 2027", vm.uiState.value.periodLabel)
        assertTrue(vm.uiState.value.entries.isEmpty())

        collectJob.cancel()
    }
}
