package com.example.dailyzen.data.repository

import com.example.dailyzen.core.database.dao.HabitDao
import com.example.dailyzen.data.mapper.toDomain
import com.example.dailyzen.data.mapper.toEntity
import com.example.dailyzen.domain.model.Habit
import com.example.dailyzen.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HabitRepositoryImpl @Inject constructor(
    private val habitDao: HabitDao
) : HabitRepository {

    override fun observeHabits(includeArchived: Boolean): Flow<List<Habit>> =
        habitDao.observeHabits(includeArchived).map { list -> list.map { it.toDomain() } }

    override fun observeHabitById(habitId: Long): Flow<Habit?> =
        habitDao.observeHabitById(habitId).map { it?.toDomain() }

    override suspend fun getHabitById(habitId: Long): Habit? =
        habitDao.getHabitById(habitId)?.toDomain()

    override suspend fun upsertHabit(habit: Habit): Long {
        val now = System.currentTimeMillis()
        if (habit.id == 0L) {
            val entity = habit.copy(
                createdAtMillis = if (habit.createdAtMillis == 0L) now else habit.createdAtMillis,
                updatedAtMillis = if (habit.updatedAtMillis == 0L) now else habit.updatedAtMillis
            ).toEntity()
            return habitDao.insert(entity)
        }
        val existing = habitDao.getHabitById(habit.id)
        return if (existing == null) {
            habitDao.insert(habit.toEntity())
        } else {
            habitDao.update(
                habit.copy(
                    createdAtMillis = if (habit.createdAtMillis == 0L) existing.createdAtMillis else habit.createdAtMillis,
                    updatedAtMillis = if (habit.updatedAtMillis == 0L) now else habit.updatedAtMillis
                ).toEntity()
            )
            habit.id
        }
    }

    override suspend fun setArchived(habitId: Long, archived: Boolean) {
        habitDao.setArchived(habitId, archived)
    }

    override suspend fun deleteHabit(habitId: Long) {
        habitDao.deleteById(habitId)
    }
}
