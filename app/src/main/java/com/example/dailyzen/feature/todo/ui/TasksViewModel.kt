package com.example.dailyzen.feature.todo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyzen.domain.model.Todo
import com.example.dailyzen.domain.model.TodoPriority
import com.example.dailyzen.domain.repository.TodoRepository
import com.example.dailyzen.domain.util.LocalDateKey
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class TasksViewModel internal constructor(
    private val todoRepository: TodoRepository,
    private val clockMillis: () -> Long,
) : ViewModel() {

    @Inject
    constructor(
        todoRepository: TodoRepository,
    ) : this(
        todoRepository = todoRepository,
        clockMillis = { System.currentTimeMillis() },
    )

    private data class EditorDraft(
        val showEditorSheet: Boolean = false,
        val editingId: String? = null,
        val draftTitle: String = "",
        val draftPriority: TaskPriority = TaskPriority.Normal,
        val draftDueDate: String? = null,
    )

    private val editorDraft = MutableStateFlow(EditorDraft())
    private var latestTodosById: Map<Long, Todo> = emptyMap()

    val uiState: StateFlow<TasksUiState> = combine(
        todoRepository.observeAllTodos(),
        editorDraft,
    ) { todos, draft ->
        val todayKey = LocalDateKey.fromEpochMillis(clockMillis())
        latestTodosById = todos.associateBy { it.id }

        val sorted = todos.sortedWith(
            compareBy<Todo> { it.isCompleted }
                .thenByDescending { it.priority.ordinal }
                .thenBy { it.dueDate ?: "9999-12-31" }
                .thenBy { it.createdAtMillis }
        )

        val uiItems = sorted.map { todo ->
            TodoItemUi(
                id = todo.id.toString(),
                title = todo.title,
                priority = todo.priority.toUiPriority(),
                done = todo.isCompleted,
                dueDate = todo.dueDate,
                dueDateLabel = todo.dueDate?.let { formatDueDateLabel(it, todayKey) },
            )
        }

        TasksUiState(
            tasks = uiItems,
            showEditorSheet = draft.showEditorSheet,
            editingId = draft.editingId,
            draftTitle = draft.draftTitle,
            draftPriority = draft.draftPriority,
            draftDueDate = draft.draftDueDate,
            dueDateOptions = buildDueDateOptions(todayKey, draft.draftDueDate),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TasksUiState(),
    )

    fun toggleTask(id: String) {
        val todoId = id.toLongOrNull() ?: return
        val existing = latestTodosById[todoId] ?: return
        val nextCompleted = !existing.isCompleted
        viewModelScope.launch {
            todoRepository.setCompleted(
                todoId = todoId,
                completed = nextCompleted,
                completedAtMillis = if (nextCompleted) clockMillis() else null,
            )
        }
    }

    fun deleteTask(id: String) {
        val todoId = id.toLongOrNull() ?: return
        viewModelScope.launch {
            todoRepository.deleteTodo(todoId)
        }
    }

    fun newTask() {
        editorDraft.value = EditorDraft(
            showEditorSheet = true,
            editingId = null,
            draftTitle = "",
            draftPriority = TaskPriority.Normal,
            draftDueDate = null,
        )
    }

    fun editTask(task: TodoItemUi) {
        editorDraft.value = EditorDraft(
            showEditorSheet = true,
            editingId = task.id,
            draftTitle = task.title,
            draftPriority = task.priority,
            draftDueDate = task.dueDate,
        )
    }

    fun updateDraftTitle(title: String) {
        editorDraft.update { it.copy(draftTitle = title) }
    }

    fun updateDraftPriority(priority: TaskPriority) {
        editorDraft.update { it.copy(draftPriority = priority) }
    }

    fun updateDraftDueDate(dueDate: String?) {
        editorDraft.update { it.copy(draftDueDate = dueDate) }
    }

    fun saveTask() {
        val draft = editorDraft.value
        val trimmedTitle = draft.draftTitle.trim()
        if (trimmedTitle.isEmpty()) return

        val editingLongId = draft.editingId?.toLongOrNull()
        val existing = editingLongId?.let { latestTodosById[it] }
        val now = clockMillis()

        viewModelScope.launch {
            todoRepository.upsertTodo(
                if (existing != null) {
                    existing.copy(
                        title = trimmedTitle,
                        priority = draft.draftPriority.toDomainPriority(),
                        dueDate = draft.draftDueDate,
                        updatedAtMillis = now,
                    )
                } else {
                    Todo(
                        title = trimmedTitle,
                        priority = draft.draftPriority.toDomainPriority(),
                        dueDate = draft.draftDueDate,
                        createdAtMillis = now,
                        updatedAtMillis = now,
                    )
                }
            )
            editorDraft.update { it.copy(showEditorSheet = false, editingId = null) }
        }
    }

    fun dismissEditor() {
        editorDraft.update { it.copy(showEditorSheet = false) }
    }

    private fun TodoPriority.toUiPriority(): TaskPriority = when (this) {
        TodoPriority.LOW -> TaskPriority.Low
        TodoPriority.NORMAL -> TaskPriority.Normal
        TodoPriority.HIGH -> TaskPriority.High
    }

    private fun TaskPriority.toDomainPriority(): TodoPriority = when (this) {
        TaskPriority.Low -> TodoPriority.LOW
        TaskPriority.Normal -> TodoPriority.NORMAL
        TaskPriority.High -> TodoPriority.HIGH
    }

    private fun buildDueDateOptions(todayKey: String, customDate: String?): List<DueDateOptionUi> {
        val tomorrowKey = LocalDateKey.plusDays(todayKey, 1)
        val nextWeekKey = LocalDateKey.plusDays(todayKey, 7)
        val base = listOf(
            DueDateOptionUi(null, "None"),
            DueDateOptionUi(todayKey, "Today"),
            DueDateOptionUi(tomorrowKey, "Tomorrow"),
            DueDateOptionUi(nextWeekKey, "+7 days"),
        )
        return if (customDate != null && base.none { it.dateKey == customDate }) {
            base + DueDateOptionUi(customDate, formatDueDateLabel(customDate, todayKey))
        } else {
            base
        }
    }

    private fun formatDueDateLabel(dateKey: String, todayKey: String): String {
        val tomorrowKey = LocalDateKey.plusDays(todayKey, 1)
        return when (dateKey) {
            todayKey -> "Today"
            tomorrowKey -> "Tomorrow"
            else -> if (LocalDateKey.isValid(dateKey)) {
                val millis = LocalDateKey.startOfDayMillis(dateKey)
                SimpleDateFormat("MMM d", Locale.US).format(Date(millis))
            } else {
                dateKey
            }
        }
    }
}
