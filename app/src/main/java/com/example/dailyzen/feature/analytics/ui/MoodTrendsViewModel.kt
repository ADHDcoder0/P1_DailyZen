package com.example.dailyzen.feature.analytics.ui

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class MoodTrendsViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(MoodTrendsUiState())
    val uiState: StateFlow<MoodTrendsUiState> = _uiState.asStateFlow()

    fun previousYear() {
        _uiState.update { it.copy(year = it.year - 1) }
    }

    fun nextYear() {
        _uiState.update { it.copy(year = it.year + 1) }
    }
}
