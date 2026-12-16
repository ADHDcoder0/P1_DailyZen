package com.example.dailyzen.domain.repository

import com.example.dailyzen.domain.model.FocusSession
import kotlinx.coroutines.flow.Flow

interface FocusSessionRepository {
    fun observeAllSessions(): Flow<List<FocusSession>>
    fun observeSessionsForDate(date: String): Flow<List<FocusSession>>
    fun observeSessionsInRange(startDate: String, endDate: String): Flow<List<FocusSession>>
    fun observeSessionsByTag(tagId: Long): Flow<List<FocusSession>>
    fun observeSessionById(sessionId: Long): Flow<FocusSession?>
    suspend fun insertSession(session: FocusSession): Long
    suspend fun updateSession(session: FocusSession)
    suspend fun deleteSession(sessionId: Long)
}
