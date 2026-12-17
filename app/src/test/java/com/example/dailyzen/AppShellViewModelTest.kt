package com.example.dailyzen

import com.example.dailyzen.domain.model.OnboardingAnswers
import com.example.dailyzen.domain.model.UserSettings
import com.example.dailyzen.fake.FakeUserPreferencesRepository
import com.example.dailyzen.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppShellViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun routesFirstLaunchToOnboardingAndSubsequentLaunchesToHome() = runTest {
        val prefs = FakeUserPreferencesRepository()
        val vm = AppShellViewModel(prefs)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        // First launch: onboarding not completed
        assertTrue(vm.uiState.value.isReady)
        assertFalse(vm.uiState.value.onboardingCompleted)
        assertFalse(vm.uiState.value.reduceMotion)
        assertFalse(vm.uiState.value.plainBackground)

        // Complete onboarding and enable appearance flags
        prefs.saveOnboardingAnswers(OnboardingAnswers(completed = true, displayName = "Alex"))
        prefs.updateUserSettings {
            UserSettings(reduceMotion = true, plainMidnightBackground = true)
        }

        assertTrue(vm.uiState.value.onboardingCompleted)
        assertTrue(vm.uiState.value.reduceMotion)
        assertTrue(vm.uiState.value.plainBackground)

        collectJob.cancel()
    }
}
