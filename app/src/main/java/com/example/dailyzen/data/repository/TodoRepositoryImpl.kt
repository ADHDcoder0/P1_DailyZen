package com.example.dailyzen.data.repository

import com.example.dailyzen.core.database.dao.TodoDao
import com.example.dailyzen.data.mapper.toDomain
import com.example.dailyzen.data.mapper.toEntity
import com.example.dailyzen.domain.model.Todo
import com.example.dailyzen.domain.repository.TodoRepository
import com.example.dailyzen.domain.util.LocalDateKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TodoRepositoryImpl @Inject constructor(
    private val todoDao: TodoDao
) : TodoRepository {

    override fun observeAllTodos(): Flow<List<Todo>> =
        todoDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeTodosForDate(dueDate: String): Flow<List<Todo>> =
        todoDao.observeForDate(dueDate).map { list -> list.map { it.toDomain() } }

    override fun observeCompletedTodosInRange(startDate: String, endDate: String): Flow<List<Todo>> {
        val startMillis = LocalDateKey.startOfDayMillis(startDate)
        val endMillis = LocalDateKey.endOfDayMillis(endDate)
        return todoDao.observeCompletedInMillisRange(startMillis, endMillis)
            .map { list -> list.map { it.toDomain() } }
    }

    override fun observeTodoById(todoId: Long): Flow<Todo?> =
        todoDao.observeById(todoId).map { it?.toDomain() }

    override suspend fun upsertTodo(todo: Todo): Long {
        val now = System.currentTimeMillis()
        return if (todo.id == 0L) {
            todoDao.insert(
                todo.copy(
                    createdAtMillis = if (todo.createdAtMillis == 0L) now else todo.createdAtMillis,
                    updatedAtMillis = if (todo.updatedAtMillis == 0L) now else todo.updatedAtMillis
                ).toEntity()
            )
        } else {
            todoDao.update(
                todo.copy(
                    updatedAtMillis = if (todo.updatedAtMillis == 0L) now else todo.updatedAtMillis
                ).toEntity()
            )
            todo.id
        }
    }

    override suspend fun setCompleted(todoId: Long, completed: Boolean, completedAtMillis: Long?) {
        val now = System.currentTimeMillis()
        todoDao.setCompleted(
            todoId = todoId,
            completed = completed,
            completedAtMillis = if (completed) (completedAtMillis ?: now) else null,
            updatedAtMillis = now
        )
    }

    override suspend fun deleteTodo(todoId: Long) {
        todoDao.deleteById(todoId)
    }
}
