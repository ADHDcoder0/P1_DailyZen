package com.example.dailyzen.feature.journal.ui

import androidx.lifecycle.SavedStateHandle
import com.example.dailyzen.domain.model.JournalEntry
import com.example.dailyzen.domain.model.JournalImage
import com.example.dailyzen.domain.util.LocalDateKey
import com.example.dailyzen.fake.FakeJournalEntryRepository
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
class WriteJournalViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val nowMillis = LocalDateKey.startOfDayMillis("2026-12-16") + 21 * 3600_000L

    @Test
    fun createAndSaveEntryWithImageUrisPersistsToRepository() = runTest {
        val repo = FakeJournalEntryRepository()
        val handle = SavedStateHandle(mapOf("prompt" to "Daily calm", "entryId" to 0L))
        val vm = WriteJournalViewModel(repo, handle) { nowMillis }

        assertEquals("Daily calm", vm.uiState.value.title)
        vm.updateBody("Read by the window")
        vm.updateMood(MoodLevel.Great)
        vm.addImageUri("content://media/external/images/1")
        vm.addImageUri("content://media/external/images/2")
        vm.addImageUri("content://media/external/images/1") // deduped
        vm.removeImageUri("content://media/external/images/2")
        vm.saveEntry()

        assertTrue(vm.uiState.value.isSaved)
        val saved = repo.observeAllEntries().first().single()
        assertEquals("Daily calm", saved.title)
        assertEquals("Read by the window", saved.body)
        assertEquals(5, saved.moodRating)
        assertEquals("Daily calm", saved.promptUsed)
        assertEquals(listOf("content://media/external/images/1"), saved.images.map { it.uri })
    }

    @Test
    fun loadExistingEntryUpdatesAndDeletesCleanly() = runTest {
        val repo = FakeJournalEntryRepository(
            listOf(
                JournalEntry(
                    id = 7L,
                    title = "Initial",
                    body = "Body",
                    date = "2026-12-15",
                    moodRating = 3,
                    images = listOf(JournalImage(id = 1L, journalEntryId = 7L, uri = "content://missing/file")),
                    createdAtMillis = nowMillis - 86_400_000L,
                )
            )
        )
        val handle = SavedStateHandle(mapOf("entryId" to 7L, "prompt" to ""))
        val vm = WriteJournalViewModel(repo, handle) { nowMillis }

        assertEquals("Initial", vm.uiState.value.title)
        assertEquals(MoodLevel.Okay, vm.uiState.value.mood)
        assertEquals(listOf("content://missing/file"), vm.uiState.value.imageUris)

        vm.updateTitle("Edited title")
        vm.saveEntry()
        assertEquals("Edited title", repo.getEntryById(7L)?.title)
        assertEquals("2026-12-15", repo.getEntryById(7L)?.date)

        vm.deleteEntry()
        assertTrue(repo.observeAllEntries().first().isEmpty())
    }
}
