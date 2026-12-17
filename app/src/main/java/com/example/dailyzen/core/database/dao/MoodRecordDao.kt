package com.example.dailyzen.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.dailyzen.core.database.entity.MoodRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodRecordDao {
    @Query("SELECT * FROM mood_records ORDER BY recorded_at_millis DESC, id DESC")
    fun observeAll(): Flow<List<MoodRecordEntity>>

    @Query("SELECT * FROM mood_records WHERE date = :date ORDER BY recorded_at_millis DESC, id DESC")
    fun observeForDate(date: String): Flow<List<MoodRecordEntity>>

    @Query(
        "SELECT * FROM mood_records WHERE date BETWEEN :startDate AND :endDate " +
            "ORDER BY recorded_at_millis DESC, id DESC"
    )
    fun observeInRange(startDate: String, endDate: String): Flow<List<MoodRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(record: MoodRecordEntity): Long

    @Update
    suspend fun update(record: MoodRecordEntity)

    @Query("DELETE FROM mood_records WHERE id = :recordId")
    suspend fun deleteById(recordId: Long)
}
