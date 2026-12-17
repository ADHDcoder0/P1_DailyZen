package com.example.dailyzen.feature.analytics.ui

import com.example.dailyzen.domain.model.FocusMode
import com.example.dailyzen.domain.model.FocusSession
import com.example.dailyzen.domain.model.FocusSessionStatus
import com.example.dailyzen.domain.model.Habit
import com.example.dailyzen.domain.model.HabitCompletion
import com.example.dailyzen.domain.model.JournalEntry
import com.example.dailyzen.domain.model.MoodPeriod
import com.example.dailyzen.domain.model.MoodRecord
import com.example.dailyzen.domain.model.ReflectionEntry
import com.example.dailyzen.domain.model.ReflectionType
import com.example.dailyzen.domain.util.LocalDateKey
import com.example.dailyzen.fake.FakeFocusSessionRepository
import com.example.dailyzen.fake.FakeHabitCompletionRepository
import com.example.dailyzen.fake.FakeHabitRepository
import com.example.dailyzen.fake.FakeJournalEntryRepository
import com.example.dailyzen.fake.FakeMoodRecordRepository
import com.example.dailyzen.fake.FakeReflectionEntryRepository
import com.example.dailyzen.ui.components.HeatmapMode
import com.example.dailyzen.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AnalyticsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val todayKey = "2026-12-16"
    private val nowMillis = LocalDateKey.startOfDayMillis(todayKey) + 18 * 3600_000L

    private fun createSut(
        sessions: FakeFocusSessionRepository = FakeFocusSessionRepository(),
        moods: FakeMoodRecordRepository = FakeMoodRecordRepository(),
        habits: FakeHabitRepository = FakeHabitRepository(),
        completions: FakeHabitCompletionRepository = FakeHabitCompletionRepository(),
        journals: FakeJournalEntryRepository = FakeJournalEntryRepository(),
        reflections: FakeReflectionEntryRepository = FakeReflectionEntryRepository(),
    ): AnalyticsViewModel = AnalyticsViewModel(
        focusSessionRepository = sessions,
        moodRecordRepository = moods,
        habitRepository = habits,
        habitCompletionRepository = completions,
        journalEntryRepository = journals,
        reflectionEntryRepository = reflections,
        clockMillis = { nowMillis },
    )

    @Test
    fun emptyRepositoriesProduceEmptyMetricsHeatmapAndInsufficientDataStates() = runTest {
        val vm = createSut()
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        val state = vm.uiState.value
        assertEquals(2026, state.year)
        assertNull(state.focusHours)
        assertNull(state.avgMood)
        assertNull(state.habitConsistencyPct)
        assertNull(state.journalEntriesCount)
        assertNull(state.focusSessionsCount)
        assertEquals(0, state.activeDaysCount)
        assertTrue(state.heatmapCells.isEmpty())
        assertTrue(state.patternNotes.isEmpty())
        assertTrue(state.correlations.all { !it.hasEnoughData })
        assertTrue(state.wellbeingIndicators.isEmpty())

        collectJob.cancel()
    }

    @Test
    fun computesMetricsRangeSelectorHeatmapModesAndDaySheetFromStoredRecords() = runTest {
        val sessions = FakeFocusSessionRepository(
            listOf(
                FocusSession(
                    id = 1L,
                    tagName = "Development",
                    mode = FocusMode.FOCUS,
                    plannedDurationSeconds = 3600,
                    actualDurationSeconds = 3600,
                    status = FocusSessionStatus.COMPLETED,
                    date = "2026-12-16",
                    startedAtMillis = 100L,
                    endedAtMillis = 200L,
                ),
                FocusSession(
                    id = 2L,
                    tagName = "Reading",
                    mode = FocusMode.FOCUS,
                    plannedDurationSeconds = 1800,
                    actualDurationSeconds = 1800,
                    status = FocusSessionStatus.COMPLETED,
                    date = "2026-11-10",
                    startedAtMillis = 300L,
                    endedAtMillis = 400L,
                ),
            )
        )
        val moods = FakeMoodRecordRepository(
            listOf(
                MoodRecord(id = 1L, rating = 5, period = MoodPeriod.GENERAL, date = "2026-12-16", recordedAtMillis = 10L),
                MoodRecord(id = 2L, rating = 3, period = MoodPeriod.GENERAL, date = "2026-11-10", recordedAtMillis = 20L),
            )
        )
        val habits = FakeHabitRepository(listOf(Habit(id = 1L, title = "Hydrate")))
        val completions = FakeHabitCompletionRepository(
            listOf(HabitCompletion(id = 1L, habitId = 1L, date = "2026-12-16", completedAtMillis = 10L))
        )
        val journals = FakeJournalEntryRepository(
            listOf(JournalEntry(id = 1L, title = "Note", body = "Body", date = "2026-12-16", createdAtMillis = 10L))
        )
        val reflections = FakeReflectionEntryRepository(
            listOf(ReflectionEntry(id = 1L, type = ReflectionType.MORNING, date = "2026-12-16"))
        )

        val vm = createSut(sessions, moods, habits, completions, journals, reflections)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        // Year range: 1.5h focus, avg mood 4.0, 2 focus sessions, 2 active days
        val yearState = vm.uiState.value
        assertEquals(1.5f, yearState.focusHours!!, 0.01f)
        assertEquals(4.0f, yearState.avgMood!!, 0.01f)
        assertEquals(2, yearState.focusSessionsCount)
        assertEquals(1, yearState.journalEntriesCount)
        assertEquals(2, yearState.activeDaysCount)
        assertTrue(yearState.heatmapCells.isNotEmpty())
        assertTrue(yearState.patternNotes.isEmpty()) // < 14 active days
        assertTrue(yearState.correlations.all { !it.hasEnoughData })
        assertEquals(3, yearState.wellbeingIndicators.size)

        // Focus heatmap cell for 2026-12-16 (60 min -> level 3)
        val dec16Focus = yearState.heatmapCells.find { it.id == "2026-12-16" }!!
        assertEquals(3, dec16Focus.level)
        vm.selectDayCell(dec16Focus)
        assertNotNull(vm.uiState.value.selectedDayCell)
        assertTrue(vm.uiState.value.selectedDayCell!!.summary.contains("60 min focus"))

        // Switch heatmap mode to Mood (2026-12-16 rating 5 -> level 5)
        vm.selectHeatmapMode(HeatmapMode.Mood)
        assertNull(vm.uiState.value.selectedDayCell)
        val dec16Mood = vm.uiState.value.heatmapCells.find { it.id == "2026-12-16" }!!
        assertEquals(5, dec16Mood.level)

        // Switch heatmap mode to Habits (2026-12-16 1/1 -> level 4)
        vm.selectHeatmapMode(HeatmapMode.Habits)
        val dec16Habit = vm.uiState.value.heatmapCells.find { it.id == "2026-12-16" }!!
        assertEquals(4, dec16Habit.level)

        // Switch range to Day -> only 2026-12-16 (1.0h focus, 100% habits, avg mood 5.0)
        vm.selectRange(AnalyticsRange.Day)
        val dayState = vm.uiState.value
        assertEquals(1.0f, dayState.focusHours!!, 0.01f)
        assertEquals(5.0f, dayState.avgMood!!, 0.01f)
        assertEquals(100, dayState.habitConsistencyPct)
        assertEquals(1, dayState.activeDaysCount)

        collectJob.cancel()
    }

    @Test
    fun patternsAndCorrelationsUnlockAtFourteenDaysWithVariation() = runTest {
        val sessions = FakeFocusSessionRepository()
        val moods = FakeMoodRecordRepository()
        val completions = FakeHabitCompletionRepository()
        val habits = FakeHabitRepository(listOf(Habit(id = 1L, title = "Read"), Habit(id = 2L, title = "Walk")))

        for (day in 1..14) {
            val date = String.format("2026-10-%02d", day)
            val durationSec = if (day % 2 == 0) 3600 else 1500
            val rating = if (day % 2 == 0) 5 else 3
            sessions.insertSession(
                FocusSession(
                    tagName = "Studying",
                    mode = FocusMode.FOCUS,
                    plannedDurationSeconds = durationSec,
                    actualDurationSeconds = durationSec,
                    status = FocusSessionStatus.COMPLETED,
                    date = date,
                    startedAtMillis = 100L,
                    endedAtMillis = 200L,
                )
            )
            moods.upsertRecord(
                MoodRecord(rating = rating, period = MoodPeriod.GENERAL, date = date, recordedAtMillis = 100L)
            )
            completions.upsertCompletion(
                HabitCompletion(habitId = 1L, date = date, completedAtMillis = 100L)
            )
            if (day % 2 == 0) {
                completions.upsertCompletion(
                    HabitCompletion(habitId = 2L, date = date, completedAtMillis = 100L)
                )
            }
        }

        val vm = createSut(
            sessions = sessions,
            moods = moods,
            habits = habits,
            completions = completions,
        )
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        val state = vm.uiState.value
        assertEquals(14, state.yearActiveDaysCount)
        assertFalse(state.patternNotes.isEmpty())
        // Association wording check: ensure no causal words
        assertTrue(state.patternNotes.none { it.contains("cause", ignoreCase = true) })
        assertTrue(state.correlations.all { it.hasEnoughData })

        collectJob.cancel()
    }
}
