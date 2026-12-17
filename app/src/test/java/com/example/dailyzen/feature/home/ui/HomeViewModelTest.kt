package com.example.dailyzen.feature.home.ui

import com.example.dailyzen.domain.model.FocusMode
import com.example.dailyzen.domain.model.FocusSession
import com.example.dailyzen.domain.model.FocusSessionStatus
import com.example.dailyzen.domain.model.Habit
import com.example.dailyzen.domain.model.HabitCompletion
import com.example.dailyzen.domain.model.MoodPeriod
import com.example.dailyzen.domain.model.OnboardingAnswers
import com.example.dailyzen.domain.model.ReflectionEntry
import com.example.dailyzen.domain.model.ReflectionType
import com.example.dailyzen.domain.model.Todo
import com.example.dailyzen.domain.model.TodoPriority
import com.example.dailyzen.domain.model.UserSettings
import com.example.dailyzen.domain.usecase.ObserveStreaksUseCase
import com.example.dailyzen.domain.util.LocalDateKey
import com.example.dailyzen.fake.FakeFocusSessionRepository
import com.example.dailyzen.fake.FakeHabitCompletionRepository
import com.example.dailyzen.fake.FakeHabitRepository
import com.example.dailyzen.fake.FakeJournalEntryRepository
import com.example.dailyzen.fake.FakeMoodRecordRepository
import com.example.dailyzen.fake.FakeReflectionEntryRepository
import com.example.dailyzen.fake.FakeTodoRepository
import com.example.dailyzen.fake.FakeUserPreferencesRepository
import com.example.dailyzen.ui.components.MoodLevel
import com.example.dailyzen.util.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // Wednesday 2026-12-16 09:00 UTC
    private val wednesdayMorningMillis = LocalDateKey.startOfDayMillis("2026-12-16") + 9 * 3600_000L

    private fun createSut(
        prefs: FakeUserPreferencesRepository = FakeUserPreferencesRepository(),
        habits: FakeHabitRepository = FakeHabitRepository(),
        completions: FakeHabitCompletionRepository = FakeHabitCompletionRepository(),
        todos: FakeTodoRepository = FakeTodoRepository(),
        reflections: FakeReflectionEntryRepository = FakeReflectionEntryRepository(),
        sessions: FakeFocusSessionRepository = FakeFocusSessionRepository(),
        moods: FakeMoodRecordRepository = FakeMoodRecordRepository(),
        journals: FakeJournalEntryRepository = FakeJournalEntryRepository(),
        nowMillis: Long = wednesdayMorningMillis,
    ): HomeViewModel = HomeViewModel(
        userPreferencesRepository = prefs,
        habitRepository = habits,
        habitCompletionRepository = completions,
        todoRepository = todos,
        reflectionEntryRepository = reflections,
        focusSessionRepository = sessions,
        moodRecordRepository = moods,
        observeStreaksUseCase = ObserveStreaksUseCase(
            habitRepository = habits,
            habitCompletionRepository = completions,
            focusSessionRepository = sessions,
            journalEntryRepository = journals,
        ),
        clockMillis = { nowMillis },
    )

    @Test
    fun emptyRepositoriesExposeCleanEmptyHomeState() = runTest {
        val vm = createSut()
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        val state = vm.uiState.value
        assertFalse(state.isLoading)
        assertEquals("", state.userName)
        assertEquals("morning", state.greetingPeriod)
        assertEquals(2, state.selectedDayIndex) // Wednesday in Mon..Sun
        assertTrue(state.isToday)
        assertFalse(state.isFutureDay)
        assertFalse(state.morningDone)
        assertFalse(state.eveningDone)
        assertTrue(state.habits.isEmpty())
        assertTrue(state.tasks.isEmpty())
        assertEquals(0, state.streakDays)
        assertEquals(0, state.focusedMinutes)
        assertEquals(50, state.focusGoalMinutes)
        collectJob.cancel()
    }

    @Test
    fun reflectsStoredPreferencesHabitsTasksReflectionsFocusAndStreaks() = runTest {
        val prefs = FakeUserPreferencesRepository(
            initialOnboarding = OnboardingAnswers(completed = true, displayName = "Maya"),
            initialSettings = UserSettings(
                displayName = "",
                dailyFocusGoalMinutes = 90,
                focusDurationMinutes = 40,
            ),
        )
        val habits = FakeHabitRepository(
            listOf(
                Habit(id = 1L, title = "Hydrate", scheduledDays = setOf(1, 2, 3, 4, 5, 6, 7)),
                Habit(id = 2L, title = "Sunday Review", scheduledDays = setOf(7)),
            )
        )
        val completions = FakeHabitCompletionRepository(
            listOf(
                HabitCompletion(id = 1L, habitId = 1L, date = "2026-12-15", completedAtMillis = 100L),
                HabitCompletion(id = 2L, habitId = 1L, date = "2026-12-16", completedAtMillis = 200L),
            )
        )
        val todos = FakeTodoRepository(
            listOf(
                Todo(id = 10L, title = "Ship wiring", priority = TodoPriority.HIGH, isCompleted = false),
            )
        )
        val reflections = FakeReflectionEntryRepository(
            listOf(
                ReflectionEntry(id = 1L, type = ReflectionType.MORNING, date = "2026-12-16"),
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
                    date = "2026-12-16",
                    startedAtMillis = 1000L,
                    endedAtMillis = 1501_000L,
                ),
                FocusSession(
                    id = 2L,
                    tagName = "Break",
                    mode = FocusMode.SHORT_BREAK,
                    plannedDurationSeconds = 300,
                    actualDurationSeconds = 300,
                    status = FocusSessionStatus.COMPLETED,
                    date = "2026-12-16",
                    startedAtMillis = 2000L,
                    endedAtMillis = 302_000L,
                ),
            )
        )

        val vm = createSut(
            prefs = prefs,
            habits = habits,
            completions = completions,
            todos = todos,
            reflections = reflections,
            sessions = sessions,
        )
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        val state = vm.uiState.value
        assertEquals("Maya", state.userName)
        assertEquals("40 min · Pomodoro", state.focusSummary)
        assertEquals(90, state.focusGoalMinutes)
        assertEquals(25, state.focusedMinutes)
        assertEquals(2, state.streakDays)
        assertTrue(state.morningDone)
        assertFalse(state.eveningDone)
        // Only "Hydrate" is scheduled for Wednesday
        assertEquals(1, state.habits.size)
        assertEquals("Hydrate", state.habits.single().title)
        assertTrue(state.habits.single().done)
        assertEquals(1, state.tasks.size)
        assertEquals("High", state.tasks.single().priority)

        // Switching to Sunday shows "Sunday Review" and marks future day
        vm.selectDay(6)
        val sundayState = vm.uiState.value
        assertTrue(sundayState.isFutureDay)
        assertFalse(sundayState.isToday)
        assertEquals(listOf("Hydrate", "Sunday Review"), sundayState.habits.map { it.title })

        collectJob.cancel()
    }

    @Test
    fun togglingHabitTaskAndSavingMoodCheckInPersistsToRepositories() = runTest {
        val habits = FakeHabitRepository(listOf(Habit(id = 1L, title = "Read")))
        val completions = FakeHabitCompletionRepository()
        val todos = FakeTodoRepository(listOf(Todo(id = 5L, title = "Review PR")))
        val moods = FakeMoodRecordRepository()

        val vm = createSut(
            habits = habits,
            completions = completions,
            todos = todos,
            moods = moods,
        )
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        vm.toggleHabit("1")
        assertTrue(vm.uiState.value.habits.single().done)
        assertEquals(1, completions.observeCompletionsForDate("2026-12-16").first().size)

        vm.toggleHabit("1")
        assertFalse(vm.uiState.value.habits.single().done)
        assertEquals(0, completions.observeCompletionsForDate("2026-12-16").first().size)

        vm.toggleTask("5")
        assertTrue(todos.observeAllTodos().first().single().isCompleted)

        vm.openMoodSheet()
        vm.setCheckInMood(MoodLevel.Great)
        vm.setCheckInNote("Feeling calm")
        vm.saveMoodCheckIn()

        assertFalse(vm.uiState.value.showMoodSheet)
        val savedMoods = moods.observeRecordsForDate("2026-12-16").first()
        assertEquals(1, savedMoods.size)
        assertEquals(5, savedMoods.single().rating)
        assertEquals(MoodPeriod.GENERAL, savedMoods.single().period)
        assertEquals("Feeling calm", savedMoods.single().note)

        collectJob.cancel()
    }
}
