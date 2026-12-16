package com.example.dailyzen.data.repository

import com.example.dailyzen.core.database.dao.JournalImageDao
import com.example.dailyzen.data.mapper.toDomain
import com.example.dailyzen.data.mapper.toEntity
import com.example.dailyzen.domain.model.JournalImage
import com.example.dailyzen.domain.repository.JournalImageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JournalImageRepositoryImpl @Inject constructor(
    private val journalImageDao: JournalImageDao
) : JournalImageRepository {

    override fun observeImagesForEntry(journalEntryId: Long): Flow<List<JournalImage>> =
        journalImageDao.observeForEntry(journalEntryId).map { list -> list.map { it.toDomain() } }

    override suspend fun upsertImage(image: JournalImage): Long {
        return if (image.id == 0L) {
            journalImageDao.insert(image.toEntity())
        } else {
            journalImageDao.update(image.toEntity())
            image.id
        }
    }

    override suspend fun deleteImage(imageId: Long) {
        journalImageDao.deleteById(imageId)
    }

    override suspend fun deleteImagesForEntry(journalEntryId: Long) {
        journalImageDao.deleteForEntry(journalEntryId)
    }
}
