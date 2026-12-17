package com.example.dailyzen.feature.focus.ui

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
class SessionCompleteViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val elapsedSeconds: Int = savedStateHandle["elapsedSeconds"] ?: 0
    private val modeLabel: String = savedStateHandle["modeLabel"] ?: FocusMode.Focus.label

    private val _uiState = MutableStateFlow(
        SessionCompleteUiState(
            elapsedSeconds = elapsedSeconds,
            modeLabel = modeLabel,
        )
    )
    val uiState: StateFlow<SessionCompleteUiState> = _uiState.asStateFlow()

    fun selectMood(mood: MoodLevel?) {
        _uiState.update { it.copy(selectedMood = mood) }
    }

    fun saveAndShowSummary() {
        _uiState.update { it.copy(isSaved = true) }
    }
}
