package com.example.dailyzen.feature.analytics.ui

import com.example.dailyzen.domain.model.MoodPeriod
import com.example.dailyzen.domain.model.MoodRecord
import com.example.dailyzen.domain.util.LocalDateKey
import com.example.dailyzen.fake.FakeMoodRecordRepository
import com.example.dailyzen.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MoodTrendsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val nowMillis = LocalDateKey.startOfDayMillis("2026-12-16")

    @Test
    fun computesEmptyStateMonthlyAveragesAverageMoodAndYearComparison() = runTest {
        val repo = FakeMoodRecordRepository()
        val vm = MoodTrendsViewModel(repo) { nowMillis }
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        // Empty year
        assertEquals(2026, vm.uiState.value.year)
        assertNull(vm.uiState.value.averageMood)
        assertNull(vm.uiState.value.previousDeltaLabel)
        assertTrue(vm.uiState.value.monthlyAverages.all { it == null })

        // Add records for 2025 and 2026
        repo.upsertRecord(MoodRecord(rating = 3, period = MoodPeriod.GENERAL, date = "2025-11-10", recordedAtMillis = 10L))
        repo.upsertRecord(MoodRecord(rating = 4, period = MoodPeriod.MORNING, date = "2026-01-05", recordedAtMillis = 20L))
        repo.upsertRecord(MoodRecord(rating = 2, period = MoodPeriod.EVENING, date = "2026-01-06", recordedAtMillis = 30L))
        repo.upsertRecord(MoodRecord(rating = 5, period = MoodPeriod.GENERAL, date = "2026-12-16", recordedAtMillis = 40L))

        val state2026 = vm.uiState.value
        assertEquals(2026, state2026.year)
        // Average of (4, 2, 5) = 11 / 3 = 3.6667
        assertEquals(11f / 3f, state2026.averageMood!!, 0.01f)
        assertEquals(3.0f, state2026.monthlyAverages[0]!!, 0.01f) // Jan: (4+2)/2 = 3.0
        assertNull(state2026.monthlyAverages[1]) // Feb: null
        assertEquals(5.0f, state2026.monthlyAverages[11]!!, 0.01f) // Dec: 5.0
        assertEquals("+0.7 vs 2025", state2026.previousDeltaLabel)

        // Switch to 2025
        vm.previousYear()
        val state2025 = vm.uiState.value
        assertEquals(2025, state2025.year)
        assertEquals(3.0f, state2025.averageMood!!, 0.01f)
        assertEquals(3.0f, state2025.monthlyAverages[10]!!, 0.01f)
        assertNull(state2025.previousDeltaLabel)

        // Switch back to 2026 and forward to 2027
        vm.nextYear()
        vm.nextYear()
        assertEquals(2027, vm.uiState.value.year)
        assertNull(vm.uiState.value.averageMood)

        collectJob.cancel()
    }
}
