package com.example.dailyzen.feature.onboarding.ui

import com.example.dailyzen.domain.model.Habit
import com.example.dailyzen.fake.FakeHabitRepository
import com.example.dailyzen.fake.FakeUserPreferencesRepository
import com.example.dailyzen.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WelcomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun finishOnboardingPersistsAnswersSyncsSettingsAndCreatesStarterHabitsWithoutDuplicates() = runTest {
        val prefs = FakeUserPreferencesRepository()
        val habits = FakeHabitRepository(
            listOf(Habit(id = 1L, title = "Drink water"))
        )
        val vm = WelcomeViewModel(prefs, habits) { 1_000L }

        vm.updateName("  Elena  ")
        vm.updateGoal(90)
        vm.updateTimerMinutes(40)
        vm.toggleReminder(true)
        vm.toggleHabit("Mindful breathing") // deselect one starter habit
        vm.finishOnboarding()

        assertTrue(vm.uiState.value.isFinished)

        val savedAnswers = prefs.observeOnboardingAnswers().first()
        assertTrue(savedAnswers.completed)
        assertEquals("Elena", savedAnswers.displayName)
        assertEquals(90, savedAnswers.dailyFocusGoalMinutes)
        assertEquals(40, savedAnswers.defaultFocusDurationMinutes)
        assertEquals(setOf("Drink water", "Read for 15 minutes"), savedAnswers.selectedStarterHabits)
        assertTrue(savedAnswers.reflectionReminderEnabled)

        val savedSettings = prefs.observeUserSettings().first()
        assertEquals("Elena", savedSettings.displayName)
        assertEquals(90, savedSettings.dailyFocusGoalMinutes)
        assertEquals(40, savedSettings.focusDurationMinutes)
        assertTrue(savedSettings.dailyReflectionReminderEnabled)

        val allHabits = habits.observeHabits().first()
        assertEquals(listOf("Drink water", "Read for 15 minutes"), allHabits.map { it.title })

        vm.consumeFinished()
        assertFalse(vm.uiState.value.isFinished)
    }
}
