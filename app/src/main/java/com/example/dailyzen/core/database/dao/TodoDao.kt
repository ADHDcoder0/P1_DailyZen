package com.example.dailyzen.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.dailyzen.core.database.entity.TodoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Query("SELECT * FROM todos ORDER BY is_completed ASC, due_date ASC, created_at_millis DESC, id DESC")
    fun observeAll(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE due_date = :dueDate ORDER BY is_completed ASC, created_at_millis DESC, id DESC")
    fun observeForDate(dueDate: String): Flow<List<TodoEntity>>

    @Query(
        "SELECT * FROM todos WHERE is_completed = 1 AND completed_at_millis BETWEEN :startMillis AND :endMillis " +
            "ORDER BY completed_at_millis DESC, id DESC"
    )
    fun observeCompletedInMillisRange(startMillis: Long, endMillis: Long): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE id = :todoId LIMIT 1")
    fun observeById(todoId: Long): Flow<TodoEntity?>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(todo: TodoEntity): Long

    @Update
    suspend fun update(todo: TodoEntity)

    @Query(
        "UPDATE todos SET is_completed = :completed, completed_at_millis = :completedAtMillis, " +
            "updated_at_millis = :updatedAtMillis WHERE id = :todoId"
    )
    suspend fun setCompleted(todoId: Long, completed: Boolean, completedAtMillis: Long?, updatedAtMillis: Long)

    @Query("DELETE FROM todos WHERE id = :todoId")
    suspend fun deleteById(todoId: Long)
}
