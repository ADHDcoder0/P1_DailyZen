package com.example.dailyzen.feature.focus.ui

import androidx.lifecycle.SavedStateHandle
import com.example.dailyzen.domain.model.FocusMode as DomainFocusMode
import com.example.dailyzen.domain.model.FocusSession
import com.example.dailyzen.domain.model.FocusSessionStatus
import com.example.dailyzen.domain.model.MoodPeriod
import com.example.dailyzen.domain.util.LocalDateKey
import com.example.dailyzen.fake.FakeFocusSessionRepository
import com.example.dailyzen.fake.FakeMoodRecordRepository
import com.example.dailyzen.ui.components.MoodLevel
import com.example.dailyzen.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SessionCompleteViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val nowMillis = LocalDateKey.startOfDayMillis("2026-12-16") + 16 * 3600_000L

    @Test
    fun savingWithMoodUpdatesFocusSessionAndCreatesMoodRecord() = runTest {
        val sessionRepo = FakeFocusSessionRepository(
            listOf(
                FocusSession(
                    id = 42L,
                    tagName = "Writing",
                    mode = DomainFocusMode.FOCUS,
                    plannedDurationSeconds = 1500,
                    actualDurationSeconds = 1500,
                    status = FocusSessionStatus.COMPLETED,
                    date = "2026-12-16",
                    startedAtMillis = nowMillis - 1_500_000L,
                    endedAtMillis = nowMillis,
                )
            )
        )
        val moodRepo = FakeMoodRecordRepository()
        val handle = SavedStateHandle(
            mapOf(
                "sessionId" to 42L,
                "elapsedSeconds" to 1500,
                "modeLabel" to "Focus",
                "tagLabel" to "Writing",
            )
        )

        val vm = SessionCompleteViewModel(sessionRepo, moodRepo, handle) { nowMillis }
        vm.selectMood(MoodLevel.Great)
        vm.saveAndShowSummary()

        assertTrue(vm.uiState.value.isSaved)
        assertEquals(5, sessionRepo.observeSessionById(42L).first()?.completionMood)

        val moods = moodRepo.observeAllRecords().first()
        assertEquals(1, moods.size)
        assertEquals(5, moods.single().rating)
        assertEquals(MoodPeriod.GENERAL, moods.single().period)
        assertEquals("2026-12-16", moods.single().date)
    }

    @Test
    fun savingWithoutMoodMarksSavedWithoutCreatingMoodRecord() = runTest {
        val sessionRepo = FakeFocusSessionRepository()
        val moodRepo = FakeMoodRecordRepository()
        val handle = SavedStateHandle(
            mapOf(
                "sessionId" to 0L,
                "elapsedSeconds" to 300,
                "modeLabel" to "Short break",
                "tagLabel" to "Studying",
            )
        )

        val vm = SessionCompleteViewModel(sessionRepo, moodRepo, handle) { nowMillis }
        vm.saveAndShowSummary()

        assertTrue(vm.uiState.value.isSaved)
        assertTrue(moodRepo.observeAllRecords().first().isEmpty())
    }
}
