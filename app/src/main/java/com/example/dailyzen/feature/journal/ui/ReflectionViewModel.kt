package com.example.dailyzen.feature.journal.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.dailyzen.ui.components.MoodLevel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class ReflectionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val periodArg: String = savedStateHandle.get<String>("period") ?: "Morning"
    private val isMorning: Boolean = periodArg.equals("Morning", ignoreCase = true)

    private val _uiState = MutableStateFlow(createInitialState(isMorning))
    val uiState: StateFlow<ReflectionUiState> = _uiState.asStateFlow()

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
        _uiState.update { state ->
            if (state.isLastStep) {
                state.copy(isCompleted = true)
            } else {
                state.copy(currentStep = state.currentStep + 1)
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
