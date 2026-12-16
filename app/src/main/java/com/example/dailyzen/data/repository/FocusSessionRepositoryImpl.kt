package com.example.dailyzen.data.repository

import com.example.dailyzen.core.database.dao.FocusSessionDao
import com.example.dailyzen.data.mapper.toDomain
import com.example.dailyzen.data.mapper.toEntity
import com.example.dailyzen.domain.model.FocusSession
import com.example.dailyzen.domain.repository.FocusSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FocusSessionRepositoryImpl @Inject constructor(
    private val focusSessionDao: FocusSessionDao
) : FocusSessionRepository {

    override fun observeAllSessions(): Flow<List<FocusSession>> =
        focusSessionDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeSessionsForDate(date: String): Flow<List<FocusSession>> =
        focusSessionDao.observeForDate(date).map { list -> list.map { it.toDomain() } }

    override fun observeSessionsInRange(startDate: String, endDate: String): Flow<List<FocusSession>> =
        focusSessionDao.observeInRange(startDate, endDate).map { list -> list.map { it.toDomain() } }

    override fun observeSessionsByTag(tagId: Long): Flow<List<FocusSession>> =
        focusSessionDao.observeByTag(tagId).map { list -> list.map { it.toDomain() } }

    override fun observeSessionById(sessionId: Long): Flow<FocusSession?> =
        focusSessionDao.observeById(sessionId).map { it?.toDomain() }

    override suspend fun insertSession(session: FocusSession): Long =
        focusSessionDao.insert(session.toEntity())

    override suspend fun updateSession(session: FocusSession) {
        focusSessionDao.update(session.toEntity())
    }

    override suspend fun deleteSession(sessionId: Long) {
        focusSessionDao.deleteById(sessionId)
    }
}
