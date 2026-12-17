package com.example.dailyzen.feature.journal.ui

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class DailyTimelineViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(DailyTimelineUiState())
    val uiState: StateFlow<DailyTimelineUiState> = _uiState.asStateFlow()

    fun selectRange(range: TimelineRange) {
        _uiState.update { it.copy(range = range) }
    }

    fun previousPeriod() = Unit

    fun nextPeriod() = Unit
}
