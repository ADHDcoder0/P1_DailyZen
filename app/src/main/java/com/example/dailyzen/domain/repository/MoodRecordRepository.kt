package com.example.dailyzen.domain.repository

import com.example.dailyzen.domain.model.MoodRecord
import kotlinx.coroutines.flow.Flow

interface MoodRecordRepository {
    fun observeAllRecords(): Flow<List<MoodRecord>>
    fun observeRecordsForDate(date: String): Flow<List<MoodRecord>>
    fun observeRecordsInRange(startDate: String, endDate: String): Flow<List<MoodRecord>>
    suspend fun upsertRecord(record: MoodRecord): Long
    suspend fun deleteRecord(recordId: Long)
}
