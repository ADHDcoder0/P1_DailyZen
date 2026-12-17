package com.example.dailyzen.feature.settings.ui

import com.example.dailyzen.domain.model.OnboardingAnswers
import com.example.dailyzen.fake.FakeUserPreferencesRepository
import com.example.dailyzen.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun readsAndUpdatesAllUserSettingsViaRepository() = runTest {
        val prefs = FakeUserPreferencesRepository(
            initialOnboarding = OnboardingAnswers(completed = true, displayName = "Sam")
        )
        val vm = SettingsViewModel(prefs)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        assertEquals("Sam", vm.uiState.value.userName)
        assertEquals(50, vm.uiState.value.dailyGoalMinutes)

        vm.updateName("Jordan")
        vm.updateGoalMinutes(90)
        vm.toggleDnd(true)
        vm.toggleReminders(true)
        vm.toggleReduceMotion(true)
        vm.togglePlainBackground(true)

        val state = vm.uiState.value
        assertEquals("Jordan", state.userName)
        assertEquals(90, state.dailyGoalMinutes)
        assertTrue(state.dndEnabled)
        assertTrue(state.remindersEnabled)
        assertTrue(state.reduceMotion)
        assertTrue(state.plainBackground)

        val persisted = prefs.observeUserSettings().first()
        assertEquals("Jordan", persisted.displayName)
        assertEquals(90, persisted.dailyFocusGoalMinutes)
        assertTrue(persisted.doNotDisturbEnabled)
        assertTrue(persisted.dailyReflectionReminderEnabled)
        assertTrue(persisted.reduceMotion)
        assertTrue(persisted.plainMidnightBackground)

        collectJob.cancel()
    }
}
