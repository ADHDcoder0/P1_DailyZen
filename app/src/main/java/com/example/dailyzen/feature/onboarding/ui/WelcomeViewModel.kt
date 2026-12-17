package com.example.dailyzen.feature.onboarding.ui

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class WelcomeViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(WelcomeUiState())
    val uiState: StateFlow<WelcomeUiState> = _uiState.asStateFlow()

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
}
