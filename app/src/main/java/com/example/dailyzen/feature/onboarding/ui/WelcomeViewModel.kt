package com.example.dailyzen.feature.onboarding.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyzen.domain.model.Habit
import com.example.dailyzen.domain.model.OnboardingAnswers
import com.example.dailyzen.domain.repository.HabitRepository
import com.example.dailyzen.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WelcomeViewModel internal constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val habitRepository: HabitRepository,
    private val clockMillis: () -> Long,
) : ViewModel() {

    @Inject
    constructor(
        userPreferencesRepository: UserPreferencesRepository,
        habitRepository: HabitRepository,
    ) : this(
        userPreferencesRepository = userPreferencesRepository,
        habitRepository = habitRepository,
        clockMillis = { System.currentTimeMillis() },
    )

    private val _uiState = MutableStateFlow(WelcomeUiState())
    val uiState: StateFlow<WelcomeUiState> = _uiState.asStateFlow()

    private var isSaving: Boolean = false

    init {
        viewModelScope.launch {
            val saved = userPreferencesRepository.observeOnboardingAnswers().first()
            if (saved.completed) {
                _uiState.update { state ->
                    state.copy(
                        name = saved.displayName,
                        dailyGoalMinutes = saved.dailyFocusGoalMinutes,
                        selectedHabits = saved.selectedStarterHabits.toList(),
                        defaultTimerMinutes = saved.defaultFocusDurationMinutes,
                        reflectionReminderEnabled = saved.reflectionReminderEnabled,
                    )
                }
            }
        }
    }

    fun updateName(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun updateGoal(minutes: Int) {
        _uiState.update { it.copy(dailyGoalMinutes = minutes) }
    }

    fun toggleHabit(habit: String) {
        _uiState.update { state ->
            val next = if (habit in state.selectedHabits) {
                state.selectedHabits - habit
            } else {
                state.selectedHabits + habit
            }
            state.copy(selectedHabits = next)
        }
    }

    fun updateTimerMinutes(minutes: Int) {
        _uiState.update { it.copy(defaultTimerMinutes = minutes) }
    }

    fun toggleReminder(enabled: Boolean) {
        _uiState.update { it.copy(reflectionReminderEnabled = enabled) }
    }

    fun previousStep() {
        _uiState.update { it.copy(step = (it.step - 1).coerceAtLeast(0)) }
    }

    fun nextStep() {
        _uiState.update { it.copy(step = (it.step + 1).coerceAtMost(it.totalSteps - 1)) }
    }

    fun finishOnboarding() {
        val state = _uiState.value
        if (isSaving || state.isFinished) return
        isSaving = true

        viewModelScope.launch {
            try {
                val trimmedName = state.name.trim()
                userPreferencesRepository.saveOnboardingAnswers(
                    OnboardingAnswers(
                        completed = true,
                        displayName = trimmedName,
                        dailyFocusGoalMinutes = state.dailyGoalMinutes,
                        defaultFocusDurationMinutes = state.defaultTimerMinutes,
                        selectedStarterHabits = state.selectedHabits.toSet(),
                        reflectionReminderEnabled = state.reflectionReminderEnabled,
                    )
                )
                userPreferencesRepository.updateUserSettings { settings ->
                    settings.copy(
                        displayName = trimmedName.ifBlank { settings.displayName },
                        dailyFocusGoalMinutes = state.dailyGoalMinutes,
                        focusDurationMinutes = state.defaultTimerMinutes,
                        dailyReflectionReminderEnabled = state.reflectionReminderEnabled,
                    )
                }

                val existingTitles = habitRepository.observeHabits(includeArchived = false)
                    .first()
                    .map { it.title.trim().lowercase() }
                    .toSet()
                val now = clockMillis()
                state.selectedHabits.forEach { starterTitle ->
                    val normalized = starterTitle.trim()
                    if (normalized.isNotEmpty() && normalized.lowercase() !in existingTitles) {
                        habitRepository.upsertHabit(
                            Habit(
                                title = normalized,
                                scheduledDays = Habit.ALL_DAYS_OF_WEEK,
                                createdAtMillis = now,
                                updatedAtMillis = now,
                            )
                        )
                    }
                }
                _uiState.update { it.copy(isFinished = true) }
            } finally {
                isSaving = false
            }
        }
    }

    fun consumeFinished() {
        _uiState.update { it.copy(isFinished = false) }
    }
}
