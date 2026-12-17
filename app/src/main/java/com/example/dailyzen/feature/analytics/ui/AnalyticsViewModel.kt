package com.example.dailyzen.feature.analytics.ui

import androidx.lifecycle.ViewModel
import com.example.dailyzen.ui.components.HeatmapCell
import com.example.dailyzen.ui.components.HeatmapMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// TODO: Inject AnalyticsRepository once domain/ lands.
class AnalyticsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    fun selectTab(tab: AnalyticsTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectRange(range: AnalyticsRange) {
        _uiState.update { it.copy(selectedRange = range) }
    }

    fun previousYear() {
        _uiState.update { it.copy(year = it.year - 1) }
    }

    fun nextYear() {
        _uiState.update { it.copy(year = it.year + 1) }
    }

    fun selectHeatmapMode(mode: HeatmapMode) {
        _uiState.update { it.copy(heatmapMode = mode, selectedDayCell = null) }
    }

    fun selectDayCell(cell: HeatmapCell) {
        _uiState.update { it.copy(selectedDayCell = cell) }
    }

    fun dismissDaySheet() {
        _uiState.update { it.copy(selectedDayCell = null) }
    }
}
