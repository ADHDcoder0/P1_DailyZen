package com.example.dailyzen.domain.repository

import com.example.dailyzen.domain.model.HabitCompletion
import kotlinx.coroutines.flow.Flow

interface HabitCompletionRepository {
    fun observeCompletionsForDate(date: String): Flow<List<HabitCompletion>>
    fun observeCompletionsForHabit(habitId: Long): Flow<List<HabitCompletion>>
    fun observeCompletionsInRange(startDate: String, endDate: String): Flow<List<HabitCompletion>>
    fun observeAllCompletions(): Flow<List<HabitCompletion>>
    suspend fun upsertCompletion(completion: HabitCompletion): Long
    suspend fun deleteCompletion(habitId: Long, date: String)
}
