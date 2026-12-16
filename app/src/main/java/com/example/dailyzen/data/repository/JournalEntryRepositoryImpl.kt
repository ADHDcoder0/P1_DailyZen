package com.example.dailyzen.data.repository

import androidx.room.withTransaction
import com.example.dailyzen.core.database.DailyZenDatabase
import com.example.dailyzen.core.database.dao.JournalEntryDao
import com.example.dailyzen.core.database.dao.JournalImageDao
import com.example.dailyzen.data.mapper.toDomain
import com.example.dailyzen.data.mapper.toEntity
import com.example.dailyzen.domain.model.JournalEntry
import com.example.dailyzen.domain.repository.JournalEntryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JournalEntryRepositoryImpl @Inject constructor(
    private val database: DailyZenDatabase,
    private val journalEntryDao: JournalEntryDao,
    private val journalImageDao: JournalImageDao
) : JournalEntryRepository {

    override fun observeAllEntries(): Flow<List<JournalEntry>> =
        journalEntryDao.observeAllWithImages().map { list -> list.map { it.toDomain() } }

    override fun observeEntriesForDate(date: String): Flow<List<JournalEntry>> =
        journalEntryDao.observeForDateWithImages(date).map { list -> list.map { it.toDomain() } }

    override fun observeEntriesInRange(startDate: String, endDate: String): Flow<List<JournalEntry>> =
        journalEntryDao.observeInRangeWithImages(startDate, endDate).map { list -> list.map { it.toDomain() } }

    override fun observeEntryById(entryId: Long): Flow<JournalEntry?> =
        journalEntryDao.observeByIdWithImages(entryId).map { it?.toDomain() }

    override fun searchEntries(query: String): Flow<List<JournalEntry>> =
        journalEntryDao.searchWithImages(query.trim()).map { list -> list.map { it.toDomain() } }

    override suspend fun getEntryById(entryId: Long): JournalEntry? =
        journalEntryDao.getByIdWithImages(entryId)?.toDomain()

    /**
     * Inserts or updates [entry] together with its [JournalEntry.images] list atomically.
     * For existing entries (`id > 0`), updates the row in-place (avoiding `REPLACE` cascade deletes)
     * and synchronizes the attached images to match [entry.images].
     */
    override suspend fun upsertEntry(entry: JournalEntry): Long = database.withTransaction {
        val now = System.currentTimeMillis()
        val entryId: Long
        if (entry.id == 0L) {
            val normalized = entry.copy(
                createdAtMillis = if (entry.createdAtMillis == 0L) now else entry.createdAtMillis,
                updatedAtMillis = if (entry.updatedAtMillis == 0L) now else entry.updatedAtMillis
            )
            entryId = journalEntryDao.insert(normalized.toEntity())
        } else {
            val existing = journalEntryDao.getByIdWithImages(entry.id)
            if (existing == null) {
                entryId = journalEntryDao.insert(entry.toEntity())
            } else {
                val normalized = entry.copy(
                    createdAtMillis = if (entry.createdAtMillis == 0L) existing.entry.createdAtMillis else entry.createdAtMillis,
                    updatedAtMillis = if (entry.updatedAtMillis == 0L) now else entry.updatedAtMillis
                )
                journalEntryDao.update(normalized.toEntity())
                journalImageDao.deleteForEntry(entry.id)
                entryId = entry.id
            }
        }

        if (entry.images.isNotEmpty()) {
            val imageEntities = entry.images.mapIndexed { index, image ->
                image.copy(
                    id = 0L,
                    journalEntryId = entryId,
                    sortOrder = if (image.sortOrder == 0) index else image.sortOrder,
                    createdAtMillis = if (image.createdAtMillis == 0L) now else image.createdAtMillis
                ).toEntity()
            }
            journalImageDao.insertAll(imageEntities)
        }
        entryId
    }

    override suspend fun deleteEntry(entryId: Long) {
        journalEntryDao.deleteById(entryId)
    }
}
