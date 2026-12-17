package com.example.dailyzen.domain.repository

import com.example.dailyzen.domain.model.JournalEntry
import kotlinx.coroutines.flow.Flow

interface JournalEntryRepository {
    fun observeAllEntries(): Flow<List<JournalEntry>>
    fun observeEntriesForDate(date: String): Flow<List<JournalEntry>>
    fun observeEntriesInRange(startDate: String, endDate: String): Flow<List<JournalEntry>>
    fun observeEntryById(entryId: Long): Flow<JournalEntry?>
    fun searchEntries(query: String): Flow<List<JournalEntry>>
    suspend fun getEntryById(entryId: Long): JournalEntry?
    suspend fun upsertEntry(entry: JournalEntry): Long
    suspend fun deleteEntry(entryId: Long)
}
