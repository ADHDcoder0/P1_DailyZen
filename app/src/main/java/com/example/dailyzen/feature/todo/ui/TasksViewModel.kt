package com.example.dailyzen.feature.todo.ui

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class TasksViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(TasksUiState())
    val uiState: StateFlow<TasksUiState> = _uiState.asStateFlow()

    fun toggleTask(id: String) {
        _uiState.update { state ->
            state.copy(
                tasks = state.tasks.map { if (it.id == id) it.copy(done = !it.done) else it }
            )
        }
    }

    fun deleteTask(id: String) {
        _uiState.update { state ->
            state.copy(tasks = state.tasks.filterNot { it.id == id })
        }
    }

    fun newTask() {
        _uiState.update {
            it.copy(
                showEditorSheet = true,
                draftTitle = "",
                draftPriority = TaskPriority.Normal,
            )
        }
    }

    fun updateDraftTitle(title: String) {
        _uiState.update { it.copy(draftTitle = title) }
    }

    fun updateDraftPriority(priority: TaskPriority) {
        _uiState.update { it.copy(draftPriority = priority) }
    }

    fun saveTask() {
        _uiState.update { state ->
            state.copy(
                tasks = state.tasks + TodoItemUi(
                    id = System.currentTimeMillis().toString(),
                    title = state.draftTitle.trim(),
                    priority = state.draftPriority,
                ),
                showEditorSheet = false,
            )
        }
    }

    fun dismissEditor() {
        _uiState.update { it.copy(showEditorSheet = false) }
    }
}
