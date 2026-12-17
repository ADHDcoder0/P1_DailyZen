package com.example.dailyzen.feature.journal.ui

import androidx.lifecycle.SavedStateHandle
import com.example.dailyzen.domain.model.MoodPeriod
import com.example.dailyzen.domain.model.ReflectionEntry
import com.example.dailyzen.domain.model.ReflectionPromptAnswer
import com.example.dailyzen.domain.model.ReflectionPromptConfig
import com.example.dailyzen.domain.model.ReflectionType
import com.example.dailyzen.domain.util.LocalDateKey
import com.example.dailyzen.fake.FakeMoodRecordRepository
import com.example.dailyzen.fake.FakeReflectionEntryRepository
import com.example.dailyzen.fake.FakeUserPreferencesRepository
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
class ReflectionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val nowMillis = LocalDateKey.startOfDayMillis("2026-12-16") + 8 * 3600_000L

    @Test
    fun loadsCustomPromptsAndPersistsMorningReflectionAndMoodRecord() = runTest {
        val reflectionRepo = FakeReflectionEntryRepository()
        val moodRepo = FakeMoodRecordRepository()
        val prefsRepo = FakeUserPreferencesRepository(
            initialPrompts = ReflectionPromptConfig(
                morningPrompts = listOf("Top priority?", "One gratitude?"),
                eveningPrompts = listOf("Highlight?"),
            )
        )
        val vm = ReflectionViewModel(
            reflectionEntryRepository = reflectionRepo,
            moodRecordRepository = moodRepo,
            userPreferencesRepository = prefsRepo,
            savedStateHandle = SavedStateHandle(mapOf("period" to "Morning")),
            clockMillis = { nowMillis },
        )

        assertEquals(listOf("Top priority?", "One gratitude?"), vm.uiState.value.questions)
        vm.updateAnswer("Finish wiring")
        vm.nextStep()
        assertEquals(1, vm.uiState.value.currentStep)
        vm.updateAnswer("Good tea")
        vm.setMood(MoodLevel.Good)
        vm.nextStep()

        assertTrue(vm.uiState.value.isCompleted)
        val savedReflection = reflectionRepo.observeAllReflections().first().single()
        assertEquals(ReflectionType.MORNING, savedReflection.type)
        assertEquals("2026-12-16", savedReflection.date)
        assertEquals(4, savedReflection.moodRating)
        assertEquals(
            listOf(
                ReflectionPromptAnswer("Top priority?", "Finish wiring"),
                ReflectionPromptAnswer("One gratitude?", "Good tea"),
            ),
            savedReflection.answers,
        )

        val savedMood = moodRepo.observeAllRecords().first().single()
        assertEquals(4, savedMood.rating)
        assertEquals(MoodPeriod.MORNING, savedMood.period)
        assertEquals("2026-12-16", savedMood.date)
        assertEquals(nowMillis, savedMood.recordedAtMillis)
    }

    @Test
    fun eveningReflectionPrefillsExistingAndHandlesNullMood() = runTest {
        val reflectionRepo = FakeReflectionEntryRepository(
            listOf(
                ReflectionEntry(
                    id = 9L,
                    type = ReflectionType.EVENING,
                    date = "2026-12-16",
                    answers = listOf(ReflectionPromptAnswer("Highlight?", "Quiet walk")),
                    moodRating = 3,
                    createdAtMillis = 100L,
                )
            )
        )
        val moodRepo = FakeMoodRecordRepository()
        val prefsRepo = FakeUserPreferencesRepository(
            initialPrompts = ReflectionPromptConfig(
                morningPrompts = listOf("Morning?"),
                eveningPrompts = listOf("Highlight?"),
            )
        )
        val vm = ReflectionViewModel(
            reflectionEntryRepository = reflectionRepo,
            moodRecordRepository = moodRepo,
            userPreferencesRepository = prefsRepo,
            savedStateHandle = SavedStateHandle(mapOf("period" to "Evening")),
            clockMillis = { nowMillis },
        )

        assertEquals("Quiet walk", vm.uiState.value.currentAnswer)
        assertEquals(MoodLevel.Okay, vm.uiState.value.mood)

        vm.updateAnswer("Quiet walk and reading")
        vm.setMood(null)
        vm.nextStep()

        assertTrue(vm.uiState.value.isCompleted)
        val updated = reflectionRepo.observeAllReflections().first().single()
        assertEquals(9L, updated.id)
        assertEquals("Quiet walk and reading", updated.answers.single().answer)
        assertEquals(null, updated.moodRating)
        assertTrue(moodRepo.observeAllRecords().first().isEmpty())
    }
}
