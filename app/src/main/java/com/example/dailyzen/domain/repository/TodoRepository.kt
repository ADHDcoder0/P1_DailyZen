package com.example.dailyzen.domain.repository

import com.example.dailyzen.domain.model.Todo
import kotlinx.coroutines.flow.Flow

interface TodoRepository {
    fun observeAllTodos(): Flow<List<Todo>>
    fun observeTodosForDate(dueDate: String): Flow<List<Todo>>
    fun observeCompletedTodosInRange(startDate: String, endDate: String): Flow<List<Todo>>
    fun observeTodoById(todoId: Long): Flow<Todo?>
    suspend fun upsertTodo(todo: Todo): Long
    suspend fun setCompleted(todoId: Long, completed: Boolean, completedAtMillis: Long?)
    suspend fun deleteTodo(todoId: Long)
}
