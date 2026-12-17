package com.example.dailyzen.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.dailyzen.core.database.entity.HabitCompletionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitCompletionDao {
    @Query("SELECT * FROM habit_completions WHERE date = :date ORDER BY completed_at_millis DESC, id DESC")
    fun observeForDate(date: String): Flow<List<HabitCompletionEntity>>

    @Query("SELECT * FROM habit_completions WHERE habit_id = :habitId ORDER BY date DESC, completed_at_millis DESC")
    fun observeForHabit(habitId: Long): Flow<List<HabitCompletionEntity>>

    @Query(
        "SELECT * FROM habit_completions WHERE date BETWEEN :startDate AND :endDate " +
            "ORDER BY date DESC, completed_at_millis DESC"
    )
    fun observeInRange(startDate: String, endDate: String): Flow<List<HabitCompletionEntity>>

    @Query("SELECT * FROM habit_completions ORDER BY date DESC, completed_at_millis DESC")
    fun observeAll(): Flow<List<HabitCompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(completion: HabitCompletionEntity): Long

    @Query("DELETE FROM habit_completions WHERE habit_id = :habitId AND date = :date")
    suspend fun deleteForHabitAndDate(habitId: Long, date: String)
}
