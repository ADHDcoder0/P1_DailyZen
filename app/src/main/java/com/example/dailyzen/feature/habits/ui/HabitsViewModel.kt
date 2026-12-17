package com.example.dailyzen.feature.habits.ui

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class HabitsViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(HabitsUiState())
    val uiState: StateFlow<HabitsUiState> = _uiState.asStateFlow()

    fun openHabit(habit: HabitPlannerItem) {
        _uiState.update { it.copy(selectedHabit = habit) }
    }

    fun closeDetail() {
        _uiState.update { it.copy(selectedHabit = null) }
    }

    fun newHabit() {
        _uiState.update {
            it.copy(
                showEditorSheet = true,
                editingId = null,
                draftTitle = "",
                draftDays = HabitWeekdays,
            )
        }
    }

    fun editHabit(habit: HabitPlannerItem) {
        _uiState.update {
            it.copy(
                showEditorSheet = true,
                editingId = habit.id,
                draftTitle = habit.title,
                draftDays = habit.days,
            )
        }
    }

    fun updateDraftTitle(title: String) {
        _uiState.update { it.copy(draftTitle = title) }
    }

    fun toggleDraftDay(day: String) {
        _uiState.update { state ->
            val next = if (day in state.draftDays) {
                state.draftDays - day
            } else {
                state.draftDays + day
            }
            state.copy(draftDays = next)
        }
    }

    fun saveHabit() {
        _uiState.update { state ->
            val editingId = state.editingId
            val updatedList = if (editingId == null) {
                state.habits + HabitPlannerItem(
                    id = System.currentTimeMillis().toString(),
                    title = state.draftTitle.trim(),
                    days = state.draftDays,
                )
            } else {
                state.habits.map {
                    if (it.id == editingId) it.copy(title = state.draftTitle.trim(), days = state.draftDays)
                    else it
                }
            }
            state.copy(
                habits = updatedList,
                selectedHabit = updatedList.find { it.id == editingId },
                showEditorSheet = false,
            )
        }
    }

    fun deleteHabit(id: String) {
        _uiState.update { state ->
            state.copy(
                habits = state.habits.filterNot { it.id == id },
                selectedHabit = null,
            )
        }
    }

    fun dismissEditor() {
        _uiState.update { it.copy(showEditorSheet = false) }
    }
}
