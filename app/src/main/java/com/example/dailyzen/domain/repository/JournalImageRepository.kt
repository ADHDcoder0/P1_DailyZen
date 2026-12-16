package com.example.dailyzen.domain.repository

import com.example.dailyzen.domain.model.JournalImage
import kotlinx.coroutines.flow.Flow

interface JournalImageRepository {
    fun observeImagesForEntry(journalEntryId: Long): Flow<List<JournalImage>>
    suspend fun upsertImage(image: JournalImage): Long
    suspend fun deleteImage(imageId: Long)
    suspend fun deleteImagesForEntry(journalEntryId: Long)
}
