package com.example.dailyzen.feature.focus.ui

import androidx.lifecycle.SavedStateHandle
import com.example.dailyzen.domain.model.AppPolicy
import com.example.dailyzen.domain.model.FocusMode as DomainFocusMode
import com.example.dailyzen.domain.model.FocusSessionStatus
import com.example.dailyzen.domain.model.UserSettings
import com.example.dailyzen.domain.util.LocalDateKey
import com.example.dailyzen.fake.FakeAppPolicyRepository
import com.example.dailyzen.fake.FakeFocusSessionRepository
import com.example.dailyzen.fake.FakeFocusTagRepository
import com.example.dailyzen.fake.FakeUserPreferencesRepository
import com.example.dailyzen.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FocusViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(testDispatcher)

    private var fakeNow = LocalDateKey.startOfDayMillis("2026-12-16") + 14 * 3600_000L

    private fun createSut(
        tagRepo: FakeFocusTagRepository = FakeFocusTagRepository.withDefaultTags(),
        sessionRepo: FakeFocusSessionRepository = FakeFocusSessionRepository(),
        policyRepo: FakeAppPolicyRepository = FakeAppPolicyRepository(),
        prefsRepo: FakeUserPreferencesRepository = FakeUserPreferencesRepository(),
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
    ): FocusViewModel = FocusViewModel(
        focusTagRepository = tagRepo,
        focusSessionRepository = sessionRepo,
        appPolicyRepository = policyRepo,
        userPreferencesRepository = prefsRepo,
        savedStateHandle = savedStateHandle,
        clockMillis = { fakeNow },
    )

    @Test
    fun observesTagsBlockedCountAndSettingsDefaults() = runTest(testDispatcher) {
        val policyRepo = FakeAppPolicyRepository(
            listOf(
                AppPolicy(id = 1L, packageName = "com.social.a", appLabel = "Social A", isBlocked = true),
                AppPolicy(id = 2L, packageName = "com.social.b", appLabel = "Social B", isBlocked = false),
            )
        )
        val prefsRepo = FakeUserPreferencesRepository(
            initialSettings = UserSettings(focusDurationMinutes = 40)
        )
        val vm = createSut(policyRepo = policyRepo, prefsRepo = prefsRepo)
        runCurrent()

        val state = vm.uiState.value
        assertEquals(40, state.selectedMinutes)
        assertEquals(40 * 60, state.remainingSeconds)
        assertEquals(1, state.blockedAppsCount)
        assertEquals(5, state.availableTags.size)
        assertEquals("Studying", state.selectedTag)
    }

    @Test
    fun pauseAndResumeSurviveViewModelRecreationViaSavedStateHandle() = runTest(testDispatcher) {
        val handle = SavedStateHandle()
        val vm1 = createSut(savedStateHandle = handle)
        runCurrent()

        vm1.selectDuration(1) // 60 seconds
        vm1.selectTag("Development")
        vm1.toggleStartPause() // start
        runCurrent()

        fakeNow += 5_000L
        advanceTimeBy(5_000L)
        runCurrent()
        assertEquals(55, vm1.uiState.value.remainingSeconds)
        assertTrue(vm1.uiState.value.isRunning)

        // Pause
        vm1.toggleStartPause()
        runCurrent()
        assertFalse(vm1.uiState.value.isRunning)
        assertTrue(vm1.uiState.value.isPaused)
        assertEquals(55, vm1.uiState.value.remainingSeconds)

        // Recreate VM with same SavedStateHandle (simulating rotation / state restoration)
        val vm2 = createSut(savedStateHandle = handle)
        runCurrent()
        assertTrue(vm2.uiState.value.isPaused)
        assertFalse(vm2.uiState.value.isRunning)
        assertEquals(55, vm2.uiState.value.remainingSeconds)
        assertEquals("Development", vm2.uiState.value.selectedTag)

        // Resume on recreated VM
        vm2.toggleStartPause()
        fakeNow += 3_000L
        advanceTimeBy(3_000L)
        runCurrent()
        assertEquals(52, vm2.uiState.value.remainingSeconds)
        assertTrue(vm2.uiState.value.isRunning)
        vm2.confirmStopAndReset()
    }

    @Test
    fun naturalCompletionSavesFocusSessionAndMarksTagUsed() = runTest(testDispatcher) {
        val tagRepo = FakeFocusTagRepository.withDefaultTags()
        val sessionRepo = FakeFocusSessionRepository()
        val vm = createSut(tagRepo = tagRepo, sessionRepo = sessionRepo)
        runCurrent()

        val startTime = fakeNow
        vm.selectDuration(1) // 60s
        vm.selectTag("Reading")
        vm.toggleStartPause()
        runCurrent()

        fakeNow += 60_000L
        advanceTimeBy(60_000L)
        runCurrent()

        val event = vm.uiState.value.completedSession
        assertNotNull(event)
        assertEquals(60, event!!.elapsedSeconds)
        assertEquals("Focus", event.modeLabel)
        assertEquals("Reading", event.tagLabel)

        val savedSessions = sessionRepo.observeAllSessions().first()
        assertEquals(1, savedSessions.size)
        val session = savedSessions.single()
        assertEquals("Reading", session.tagName)
        assertEquals(3L, session.tagId)
        assertEquals(DomainFocusMode.FOCUS, session.mode)
        assertEquals(FocusSessionStatus.COMPLETED, session.status)
        assertEquals(60, session.plannedDurationSeconds)
        assertEquals(60, session.actualDurationSeconds)
        assertEquals(startTime, session.startedAtMillis)
        assertEquals(startTime + 60_000L, session.endedAtMillis)
        assertEquals(startTime + 60_000L, tagRepo.getTagById(3L)?.lastUsedAtMillis)

        vm.consumeCompletion()
        assertNull(vm.uiState.value.completedSession)
    }

    @Test
    fun completeEarlySavesInterruptedAndDiscardDoesNotSave() = runTest(testDispatcher) {
        val sessionRepo = FakeFocusSessionRepository()
        val vm = createSut(sessionRepo = sessionRepo)
        runCurrent()

        // Start 25 min, stop and discard -> 0 sessions
        vm.toggleStartPause()
        advanceTimeBy(4_000L)
        runCurrent()
        vm.requestStop()
        vm.confirmStopAndReset()
        runCurrent()
        assertTrue(sessionRepo.observeAllSessions().first().isEmpty())

        // Start 25 min, advance 10s, complete early -> 1 INTERRUPTED session
        vm.toggleStartPause()
        fakeNow += 10_000L
        advanceTimeBy(10_000L)
        runCurrent()
        vm.completeEarly()
        runCurrent()

        val sessions = sessionRepo.observeAllSessions().first()
        assertEquals(1, sessions.size)
        assertEquals(FocusSessionStatus.INTERRUPTED, sessions.single().status)
        assertEquals(10, sessions.single().actualDurationSeconds)
    }
}
