package com.example.dailyzen.feature.habits.ui

import com.example.dailyzen.domain.model.Habit
import com.example.dailyzen.domain.model.HabitCompletion
import com.example.dailyzen.domain.util.LocalDateKey
import com.example.dailyzen.fake.FakeHabitCompletionRepository
import com.example.dailyzen.fake.FakeHabitRepository
import com.example.dailyzen.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HabitsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val todayKey = "2026-12-16"
    private val nowMillis = LocalDateKey.startOfDayMillis(todayKey) + 10 * 3600_000L

    @Test
    fun createEditToggleCompletionHistoryStreakAndDeletePersistCorrectly() = runTest {
        val habitRepo = FakeHabitRepository()
        val completionRepo = FakeHabitCompletionRepository()
        val vm = HabitsViewModel(habitRepo, completionRepo) { nowMillis }
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        assertTrue(vm.uiState.value.habits.isEmpty())

        // Create a habit scheduled Mon/Wed/Fri
        vm.newHabit()
        vm.updateDraftTitle("Morning Run")
        HabitWeekdays.forEach { day ->
            if (day !in listOf("Mon", "Wed", "Fri")) {
                vm.toggleDraftDay(day)
            }
        }
        vm.saveHabit()

        val created = vm.uiState.value.habits.single()
        assertEquals("Morning Run", created.title)
        assertEquals(listOf("Mon", "Wed", "Fri"), created.days)
        assertFalse(created.completedToday)
        assertEquals(14, created.recentHistory.size)

        // Seed Monday 2026-12-14 completion, then toggle today (Wednesday 2026-12-16)
        completionRepo.upsertCompletion(
            HabitCompletion(habitId = created.id.toLong(), date = "2026-12-14", completedAtMillis = 100L)
        )
        vm.openHabit(created)
        vm.toggleToday(created.id)

        val detailAfterToggle = vm.uiState.value.selectedHabit!!
        assertTrue(detailAfterToggle.completedToday)
        assertEquals(2, detailAfterToggle.currentStreak)
        assertEquals(2, detailAfterToggle.longestStreak)
        assertEquals(2, detailAfterToggle.totalCompletedDays)
        assertTrue(detailAfterToggle.recentHistory.last().completed)
        assertEquals(todayKey, detailAfterToggle.recentHistory.last().dateKey)

        // Edit habit title
        vm.editHabit(detailAfterToggle)
        vm.updateDraftTitle("Evening Run")
        vm.saveHabit()

        assertEquals("Evening Run", vm.uiState.value.selectedHabit?.title)
        assertEquals("Evening Run", habitRepo.observeHabits().first().single().title)

        // Toggle off today's completion
        vm.toggleToday(created.id)
        assertFalse(vm.uiState.value.selectedHabit!!.completedToday)
        assertEquals(1, completionRepo.observeAllCompletions().first().size)

        // Delete habit
        vm.deleteHabit(created.id)
        assertNull(vm.uiState.value.selectedHabit)
        assertTrue(vm.uiState.value.habits.isEmpty())
        assertTrue(habitRepo.observeHabits().first().isEmpty())

        collectJob.cancel()
    }

    @Test
    fun weekdayConversionRoundTripsAccurately() {
        val selected = listOf("Sun", "Wed", "Fri")
        val iso = HabitsViewModel.weekdayLabelsToIsoDays(selected)
        assertEquals(setOf(7, 3, 5), iso)
        assertEquals(selected, HabitsViewModel.isoDaysToWeekdayLabels(iso))
    }
}
