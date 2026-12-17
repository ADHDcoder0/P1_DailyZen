package com.example.dailyzen.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.example.dailyzen.domain.model.OnboardingAnswers
import com.example.dailyzen.domain.model.ReflectionPromptConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class DailyZenPreferencesDataStoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun createDataStore(file: File, scope: CoroutineScope): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { file }
        )

    @Test
    fun defaultsAndPromptMinimumGuardWorkCorrectly() = runTest {
        val file = File(tempFolder.newFolder(), "prefs.preferences_pb")
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val repo = DailyZenPreferencesDataStore(createDataStore(file, scope))

            val initialSettings = repo.observeUserSettings().first()
            assertEquals(25, initialSettings.focusDurationMinutes)
            assertEquals(5, initialSettings.shortBreakMinutes)
            assertEquals(15, initialSettings.longBreakMinutes)

            val initialPrompts = repo.observeReflectionPromptConfig().first()
            assertEquals(5, initialPrompts.morningPrompts.size)
            assertEquals(5, initialPrompts.eveningPrompts.size)

            // Attempting to save empty/blank prompts keeps at least one prompt in each list
            repo.updateReflectionPromptConfig(
                ReflectionPromptConfig(
                    morningPrompts = listOf("   ", ""),
                    eveningPrompts = listOf("Custom evening prompt")
                )
            )
            val updatedPrompts = repo.observeReflectionPromptConfig().first()
            assertEquals(5, updatedPrompts.morningPrompts.size)
            assertEquals(listOf("Custom evening prompt"), updatedPrompts.eveningPrompts)
        } finally {
            scope.coroutineContext[Job]?.cancelAndJoin()
        }
    }

    @Test
    fun preferencesSurviveDataStoreCloseAndReopenRestart() = runTest {
        val file = File(tempFolder.newFolder(), "restart_prefs.preferences_pb")

        val scope1 = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val repo1 = DailyZenPreferencesDataStore(createDataStore(file, scope1))
        repo1.saveOnboardingAnswers(
            OnboardingAnswers(
                completed = true,
                displayName = "Aria",
                primaryDistractions = setOf("Social media", "Video"),
                dailyScreenTimeHours = 5.5f,
                dailyFocusGoalMinutes = 90,
                defaultFocusDurationMinutes = 40,
                selectedStarterHabits = setOf("Read for 15 minutes"),
                reflectionReminderEnabled = true
            )
        )
        repo1.updateUserSettings {
            it.copy(
                displayName = "Aria",
                dailyFocusGoalMinutes = 90,
                focusDurationMinutes = 40,
                reduceMotion = true,
                doNotDisturbEnabled = true,
                dailyReflectionReminderEnabled = true,
                dailyReflectionReminderTime = "21:15"
            )
        }
        repo1.updateReflectionPromptConfig(
            ReflectionPromptConfig(
                morningPrompts = listOf("What matters most?", "What am I grateful for?"),
                eveningPrompts = listOf("What went well?")
            )
        )
        scope1.coroutineContext[Job]?.cancelAndJoin()

        // Reopen with a completely fresh DataStore instance on the same file
        val scope2 = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val repo2 = DailyZenPreferencesDataStore(createDataStore(file, scope2))
            val onboarding = repo2.observeOnboardingAnswers().first()
            assertTrue(onboarding.completed)
            assertEquals("Aria", onboarding.displayName)
            assertEquals(setOf("Social media", "Video"), onboarding.primaryDistractions)
            assertEquals(5.5f, onboarding.dailyScreenTimeHours)
            assertEquals(90, onboarding.dailyFocusGoalMinutes)

            val settings = repo2.observeUserSettings().first()
            assertEquals("Aria", settings.displayName)
            assertEquals(90, settings.dailyFocusGoalMinutes)
            assertEquals(40, settings.focusDurationMinutes)
            assertTrue(settings.reduceMotion)
            assertTrue(settings.doNotDisturbEnabled)
            assertEquals("21:15", settings.dailyReflectionReminderTime)

            val prompts = repo2.observeReflectionPromptConfig().first()
            assertEquals(listOf("What matters most?", "What am I grateful for?"), prompts.morningPrompts)
            assertEquals(listOf("What went well?"), prompts.eveningPrompts)
        } finally {
            scope2.coroutineContext[Job]?.cancelAndJoin()
        }
    }
}
