package com.example.dailyzen.data.repository

import com.example.dailyzen.core.database.dao.ReflectionEntryDao
import com.example.dailyzen.data.mapper.toDomain
import com.example.dailyzen.data.mapper.toEntity
import com.example.dailyzen.domain.model.ReflectionEntry
import com.example.dailyzen.domain.model.ReflectionType
import com.example.dailyzen.domain.repository.ReflectionEntryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReflectionEntryRepositoryImpl @Inject constructor(
    private val reflectionEntryDao: ReflectionEntryDao
) : ReflectionEntryRepository {

    override fun observeAllReflections(): Flow<List<ReflectionEntry>> =
        reflectionEntryDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeReflectionsForDate(date: String): Flow<List<ReflectionEntry>> =
        reflectionEntryDao.observeForDate(date).map { list -> list.map { it.toDomain() } }

    override fun observeReflectionsInRange(
        startDate: String,
        endDate: String
    ): Flow<List<ReflectionEntry>> =
        reflectionEntryDao.observeInRange(startDate, endDate).map { list -> list.map { it.toDomain() } }

    override fun observeReflection(date: String, type: ReflectionType): Flow<ReflectionEntry?> =
        reflectionEntryDao.observeByDateAndType(date, type).map { it?.toDomain() }

    override suspend fun upsertReflection(entry: ReflectionEntry): Long {
        val now = System.currentTimeMillis()
        if (entry.id == 0L) {
            val existing = reflectionEntryDao.getByDateAndType(entry.date, entry.type)
            if (existing != null) {
                reflectionEntryDao.update(
                    entry.copy(
                        id = existing.id,
                        createdAtMillis = existing.createdAtMillis,
                        updatedAtMillis = if (entry.updatedAtMillis == 0L) now else entry.updatedAtMillis
                    ).toEntity()
                )
                return existing.id
            }
            return reflectionEntryDao.insertOrReplace(
                entry.copy(
                    createdAtMillis = if (entry.createdAtMillis == 0L) now else entry.createdAtMillis,
                    updatedAtMillis = if (entry.updatedAtMillis == 0L) now else entry.updatedAtMillis
                ).toEntity()
            )
        }
        reflectionEntryDao.update(
            entry.copy(
                updatedAtMillis = if (entry.updatedAtMillis == 0L) now else entry.updatedAtMillis
            ).toEntity()
        )
        return entry.id
    }

    override suspend fun deleteReflection(reflectionId: Long) {
        reflectionEntryDao.deleteById(reflectionId)
    }
}
