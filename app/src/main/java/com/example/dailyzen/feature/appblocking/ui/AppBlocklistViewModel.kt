package com.example.dailyzen.feature.appblocking.ui

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class AppBlocklistViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(AppBlocklistUiState())
    val uiState: StateFlow<AppBlocklistUiState> = _uiState.asStateFlow()

    fun selectScheduleMode(mode: BlockScheduleMode) {
        _uiState.update { it.copy(scheduleMode = mode) }
    }

    fun toggleApp(packageName: String) {
        _uiState.update { state ->
            state.copy(
                apps = state.apps.map {
                    if (it.packageName == packageName) it.copy(isBlocked = !it.isBlocked) else it
                }
            )
        }
    }
}
