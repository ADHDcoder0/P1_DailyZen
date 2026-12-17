package com.example.dailyzen.feature.journal.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyzen.domain.model.MoodPeriod
import com.example.dailyzen.domain.model.MoodRecord
import com.example.dailyzen.domain.model.ReflectionEntry
import com.example.dailyzen.domain.model.ReflectionPromptAnswer
import com.example.dailyzen.domain.model.ReflectionType
import com.example.dailyzen.domain.repository.MoodRecordRepository
import com.example.dailyzen.domain.repository.ReflectionEntryRepository
import com.example.dailyzen.domain.repository.UserPreferencesRepository
import com.example.dailyzen.domain.util.LocalDateKey
import com.example.dailyzen.ui.components.MoodLevel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReflectionViewModel internal constructor(
    private val reflectionEntryRepository: ReflectionEntryRepository,
    private val moodRecordRepository: MoodRecordRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    savedStateHandle: SavedStateHandle,
    private val clockMillis: () -> Long,
) : ViewModel() {

    @Inject
    constructor(
        reflectionEntryRepository: ReflectionEntryRepository,
        moodRecordRepository: MoodRecordRepository,
        userPreferencesRepository: UserPreferencesRepository,
        savedStateHandle: SavedStateHandle,
    ) : this(
        reflectionEntryRepository = reflectionEntryRepository,
        moodRecordRepository = moodRecordRepository,
        userPreferencesRepository = userPreferencesRepository,
        savedStateHandle = savedStateHandle,
        clockMillis = { System.currentTimeMillis() },
    )

    private val periodArg: String = savedStateHandle.get<String>("period") ?: "Morning"
    private val isMorning: Boolean = periodArg.equals("Morning", ignoreCase = true)
    private val reflectionType: ReflectionType =
        if (isMorning) ReflectionType.MORNING else ReflectionType.EVENING

    private var existingEntryId: Long = 0L
    private var existingCreatedAtMillis: Long = 0L
    private var isSaving: Boolean = false

    private val _uiState = MutableStateFlow(createInitialState(isMorning))
    val uiState: StateFlow<ReflectionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val todayKey = LocalDateKey.fromEpochMillis(clockMillis())
            val promptConfig = userPreferencesRepository.observeReflectionPromptConfig().first()
            val configuredPrompts = if (isMorning) {
                promptConfig.morningPrompts
            } else {
                promptConfig.eveningPrompts
            }.ifEmpty {
                if (isMorning) DefaultMorningPrompts else DefaultEveningPrompts
            }

            val existing = reflectionEntryRepository.observeReflection(todayKey, reflectionType).first()
            if (existing != null) {
                existingEntryId = existing.id
                existingCreatedAtMillis = existing.createdAtMillis
            }
            val answerByPrompt = existing?.answers?.associate { it.prompt to it.answer }.orEmpty()
            val initialAnswers = configuredPrompts.mapIndexed { idx, prompt ->
                answerByPrompt[prompt]
                    ?: existing?.answers?.getOrNull(idx)?.answer
                    ?: ""
            }
            val initialMood = existing?.moodRating?.let { rating ->
                MoodLevel.entries.find { it.level == rating }
            }

            _uiState.update { state ->
                state.copy(
                    questions = configuredPrompts,
                    answers = initialAnswers,
                    mood = initialMood,
                    currentStep = state.currentStep.coerceIn(0, (configuredPrompts.size - 1).coerceAtLeast(0)),
                )
            }
        }
    }

    private fun createInitialState(morning: Boolean): ReflectionUiState {
        val questions = if (morning) DefaultMorningPrompts else DefaultEveningPrompts
        return ReflectionUiState(
            isMorning = morning,
            questions = questions,
            answers = List(questions.size) { "" },
            currentStep = 0,
            mood = null,
            isCompleted = false,
        )
    }

    fun updateAnswer(answer: String) {
        _uiState.update { state ->
            val updated = state.answers.toMutableList()
            if (state.currentStep in updated.indices) {
                updated[state.currentStep] = answer
            }
            state.copy(answers = updated)
        }
    }

    fun setMood(mood: MoodLevel?) {
        _uiState.update { it.copy(mood = mood) }
    }

    fun nextStep() {
        val current = _uiState.value
        if (!current.isLastStep) {
            _uiState.update { it.copy(currentStep = it.currentStep + 1) }
            return
        }
        if (isSaving || current.isCompleted) return
        isSaving = true

        viewModelScope.launch {
            try {
                val now = clockMillis()
                val todayKey = LocalDateKey.fromEpochMillis(now)
                val promptAnswers = current.questions.mapIndexed { idx, prompt ->
                    ReflectionPromptAnswer(
                        prompt = prompt,
                        answer = current.answers.getOrElse(idx) { "" },
                    )
                }
                reflectionEntryRepository.upsertReflection(
                    ReflectionEntry(
                        id = existingEntryId,
                        type = reflectionType,
                        date = todayKey,
                        answers = promptAnswers,
                        moodRating = current.mood?.level,
                        createdAtMillis = if (existingCreatedAtMillis > 0L) existingCreatedAtMillis else now,
                        updatedAtMillis = now,
                    )
                )
                current.mood?.let { mood ->
                    moodRecordRepository.upsertRecord(
                        MoodRecord(
                            rating = mood.level,
                            period = if (isMorning) MoodPeriod.MORNING else MoodPeriod.EVENING,
                            date = todayKey,
                            recordedAtMillis = now,
                            note = current.title,
                        )
                    )
                }
                _uiState.update { it.copy(isCompleted = true) }
            } finally {
                isSaving = false
            }
        }
    }

    fun previousStep() {
        _uiState.update { state ->
            if (state.currentStep > 0) {
                state.copy(currentStep = state.currentStep - 1)
            } else {
                state
            }
        }
    }
}
