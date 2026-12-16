package com.example.dailyzen.data.repository

import com.example.dailyzen.core.database.dao.HabitCompletionDao
import com.example.dailyzen.data.mapper.toDomain
import com.example.dailyzen.data.mapper.toEntity
import com.example.dailyzen.domain.model.HabitCompletion
import com.example.dailyzen.domain.repository.HabitCompletionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HabitCompletionRepositoryImpl @Inject constructor(
    private val habitCompletionDao: HabitCompletionDao
) : HabitCompletionRepository {

    override fun observeCompletionsForDate(date: String): Flow<List<HabitCompletion>> =
        habitCompletionDao.observeForDate(date).map { list -> list.map { it.toDomain() } }

    override fun observeCompletionsForHabit(habitId: Long): Flow<List<HabitCompletion>> =
        habitCompletionDao.observeForHabit(habitId).map { list -> list.map { it.toDomain() } }

    override fun observeCompletionsInRange(
        startDate: String,
        endDate: String
    ): Flow<List<HabitCompletion>> =
        habitCompletionDao.observeInRange(startDate, endDate).map { list -> list.map { it.toDomain() } }

    override fun observeAllCompletions(): Flow<List<HabitCompletion>> =
        habitCompletionDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun upsertCompletion(completion: HabitCompletion): Long =
        habitCompletionDao.upsert(completion.toEntity())

    override suspend fun deleteCompletion(habitId: Long, date: String) {
        habitCompletionDao.deleteForHabitAndDate(habitId, date)
    }
}
