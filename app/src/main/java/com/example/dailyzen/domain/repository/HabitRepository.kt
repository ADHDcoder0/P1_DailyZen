package com.example.dailyzen.domain.repository

import com.example.dailyzen.domain.model.Habit
import kotlinx.coroutines.flow.Flow

interface HabitRepository {
    fun observeHabits(includeArchived: Boolean = false): Flow<List<Habit>>
    fun observeHabitById(habitId: Long): Flow<Habit?>
    suspend fun getHabitById(habitId: Long): Habit?
    suspend fun upsertHabit(habit: Habit): Long
    suspend fun setArchived(habitId: Long, archived: Boolean)
    suspend fun deleteHabit(habitId: Long)
}
