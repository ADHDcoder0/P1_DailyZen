package com.example.dailyzen.feature.focus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FocusViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(FocusUiState())
    val uiState: StateFlow<FocusUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    fun selectMode(mode: FocusMode) {
        if (_uiState.value.isActive) return
        _uiState.update {
            it.copy(
                mode = mode,
                selectedMinutes = mode.defaultMinutes,
                remainingSeconds = mode.defaultMinutes * 60,
                isRunning = false,
                isPaused = false,
            )
        }
    }

    fun selectDuration(minutes: Int) {
        if (_uiState.value.isActive) return
        _uiState.update {
            it.copy(
                selectedMinutes = minutes,
                remainingSeconds = minutes * 60,
            )
        }
    }

    fun selectTag(tag: String) {
        _uiState.update { it.copy(selectedTag = tag) }
    }

    fun toggleStartPause() {
        val current = _uiState.value
        if (current.isRunning) {
            timerJob?.cancel()
            _uiState.update { it.copy(isRunning = false, isPaused = true) }
        } else {
            _uiState.update { it.copy(isRunning = true, isPaused = false) }
            startTicker()
        }
    }

    private fun startTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.isRunning && _uiState.value.remainingSeconds > 0) {
                delay(1000L)
                _uiState.update { state ->
                    if (!state.isRunning) return@update state
                    val next = (state.remainingSeconds - 1).coerceAtLeast(0)
                    if (next == 0) {
                        state.copy(
                            remainingSeconds = 0,
                            isRunning = false,
                            isPaused = false,
                            completedElapsedSeconds = state.totalSeconds,
                        )
                    } else {
                        state.copy(remainingSeconds = next)
                    }
                }
            }
        }
    }

    fun requestStop() {
        timerJob?.cancel()
        _uiState.update { it.copy(isRunning = false, isPaused = true, showEndSessionSheet = true) }
    }

    fun dismissStopSheet() {
        _uiState.update { it.copy(showEndSessionSheet = false) }
    }

    fun confirmStopAndReset() {
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                isRunning = false,
                isPaused = false,
                remainingSeconds = it.totalSeconds,
                showEndSessionSheet = false,
            )
        }
    }

    fun completeEarly() {
        timerJob?.cancel()
        _uiState.update { state ->
            val elapsed = (state.totalSeconds - state.remainingSeconds).coerceAtLeast(0)
            state.copy(
                isRunning = false,
                isPaused = false,
                remainingSeconds = state.totalSeconds,
                showEndSessionSheet = false,
                completedElapsedSeconds = elapsed,
            )
        }
    }

    fun consumeCompletion() {
        _uiState.update { it.copy(completedElapsedSeconds = null) }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
