package com.example.dailyzen.data.repository

import com.example.dailyzen.core.database.dao.FocusTagDao
import com.example.dailyzen.data.mapper.toDomain
import com.example.dailyzen.data.mapper.toEntity
import com.example.dailyzen.domain.model.FocusTag
import com.example.dailyzen.domain.repository.FocusTagRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FocusTagRepositoryImpl @Inject constructor(
    private val focusTagDao: FocusTagDao
) : FocusTagRepository {

    override fun observeTags(): Flow<List<FocusTag>> =
        focusTagDao.observeTags().map { list -> list.map { it.toDomain() } }

    override fun observeTagById(tagId: Long): Flow<FocusTag?> =
        focusTagDao.observeTagById(tagId).map { it?.toDomain() }

    override suspend fun getTagById(tagId: Long): FocusTag? =
        focusTagDao.getTagById(tagId)?.toDomain()

    override suspend fun upsertTag(tag: FocusTag): Long {
        val now = System.currentTimeMillis()
        if (tag.id == 0L) {
            val existingByName = focusTagDao.getTagByName(tag.name.trim())
            if (existingByName != null) {
                focusTagDao.update(
                    existingByName.copy(
                        colorToken = tag.colorToken,
                        lastUsedAtMillis = if (tag.lastUsedAtMillis == 0L) now else tag.lastUsedAtMillis
                    )
                )
                return existingByName.id
            }
            return focusTagDao.insert(
                tag.copy(
                    name = tag.name.trim(),
                    createdAtMillis = if (tag.createdAtMillis == 0L) now else tag.createdAtMillis
                ).toEntity()
            )
        }
        val existing = focusTagDao.getTagById(tag.id)
        return if (existing == null) {
            focusTagDao.insert(tag.copy(name = tag.name.trim()).toEntity())
        } else {
            focusTagDao.update(
                tag.copy(
                    name = tag.name.trim(),
                    createdAtMillis = if (tag.createdAtMillis == 0L) existing.createdAtMillis else tag.createdAtMillis
                ).toEntity()
            )
            tag.id
        }
    }

    override suspend fun markTagUsed(tagId: Long, usedAtMillis: Long) {
        focusTagDao.markUsed(tagId, usedAtMillis)
    }

    override suspend fun deleteTag(tagId: Long) {
        focusTagDao.deleteById(tagId)
    }
}
