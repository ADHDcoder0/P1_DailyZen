package com.example.dailyzen.data.repository

import com.example.dailyzen.core.database.dao.MoodRecordDao
import com.example.dailyzen.data.mapper.toDomain
import com.example.dailyzen.data.mapper.toEntity
import com.example.dailyzen.domain.model.MoodRecord
import com.example.dailyzen.domain.repository.MoodRecordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MoodRecordRepositoryImpl @Inject constructor(
    private val moodRecordDao: MoodRecordDao
) : MoodRecordRepository {

    override fun observeAllRecords(): Flow<List<MoodRecord>> =
        moodRecordDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeRecordsForDate(date: String): Flow<List<MoodRecord>> =
        moodRecordDao.observeForDate(date).map { list -> list.map { it.toDomain() } }

    override fun observeRecordsInRange(startDate: String, endDate: String): Flow<List<MoodRecord>> =
        moodRecordDao.observeInRange(startDate, endDate).map { list -> list.map { it.toDomain() } }

    override suspend fun upsertRecord(record: MoodRecord): Long {
        val coerced = record.copy(
            rating = record.rating.coerceIn(MoodRecord.MIN_RATING, MoodRecord.MAX_RATING)
        )
        return if (coerced.id == 0L) {
            moodRecordDao.insert(coerced.toEntity())
        } else {
            moodRecordDao.update(coerced.toEntity())
            coerced.id
        }
    }

    override suspend fun deleteRecord(recordId: Long) {
        moodRecordDao.deleteById(recordId)
    }
}
