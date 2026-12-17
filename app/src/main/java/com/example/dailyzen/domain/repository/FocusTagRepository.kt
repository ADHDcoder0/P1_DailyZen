package com.example.dailyzen.domain.repository

import com.example.dailyzen.domain.model.FocusTag
import kotlinx.coroutines.flow.Flow

interface FocusTagRepository {
    fun observeTags(): Flow<List<FocusTag>>
    fun observeTagById(tagId: Long): Flow<FocusTag?>
    suspend fun getTagById(tagId: Long): FocusTag?
    suspend fun upsertTag(tag: FocusTag): Long
    suspend fun markTagUsed(tagId: Long, usedAtMillis: Long)
    suspend fun deleteTag(tagId: Long)
}
