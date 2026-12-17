package com.example.dailyzen.feature.journal.ui

import com.example.dailyzen.domain.model.JournalEntry
import com.example.dailyzen.domain.model.JournalImage
import com.example.dailyzen.domain.util.LocalDateKey
import com.example.dailyzen.fake.FakeJournalEntryRepository
import com.example.dailyzen.ui.components.MoodLevel
import com.example.dailyzen.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class JournalViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val nowMillis = LocalDateKey.startOfDayMillis("2026-12-16") + 20 * 3600_000L

    @Test
    fun observesEntriesSearchAndRatingsTab() = runTest {
        val repo = FakeJournalEntryRepository(
            listOf(
                JournalEntry(
                    id = 1L,
                    title = "Quiet Walk",
                    body = "Cool breeze",
                    date = "2026-12-16",
                    moodRating = 4,
                    images = listOf(JournalImage(id = 1L, journalEntryId = 1L, uri = "content://img/1")),
                    createdAtMillis = nowMillis - 1000L,
                ),
                JournalEntry(
                    id = 2L,
                    title = "Notes",
                    body = "Work ideas",
                    date = "2026-12-16",
                    moodRating = null,
                    createdAtMillis = nowMillis,
                ),
            )
        )
        val vm = JournalViewModel(repo) { nowMillis }
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.listState.collect {}
        }

        assertEquals(2, vm.listState.value.entries.size)
        val walk = vm.listState.value.entries.find { it.id == "1" }!!
        assertEquals(MoodLevel.Good, walk.mood)
        assertEquals(1, walk.imageCount)

        // Ratings tab filters to entries with mood
        vm.selectTab(JournalTab.Ratings)
        assertEquals(1, vm.listState.value.entries.size)
        assertEquals("Quiet Walk", vm.listState.value.entries.single().title)

        // Search queries repository
        vm.selectTab(JournalTab.Entries)
        vm.toggleSearch()
        vm.updateSearchQuery("breeze")
        assertEquals(1, vm.listState.value.entries.size)
        assertEquals("Quiet Walk", vm.listState.value.entries.single().title)

        // Closing search clears query
        vm.toggleSearch()
        assertEquals(2, vm.listState.value.entries.size)

        // Empty repository check
        repo.deleteEntry(1L)
        repo.deleteEntry(2L)
        assertTrue(vm.listState.value.entries.isEmpty())

        collectJob.cancel()
    }
}
