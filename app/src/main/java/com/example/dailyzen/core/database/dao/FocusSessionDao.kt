package com.example.dailyzen.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.dailyzen.core.database.entity.FocusSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {
    @Query("SELECT * FROM focus_sessions ORDER BY started_at_millis DESC, id DESC")
    fun observeAll(): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions WHERE date = :date ORDER BY started_at_millis DESC, id DESC")
    fun observeForDate(date: String): Flow<List<FocusSessionEntity>>

    @Query(
        "SELECT * FROM focus_sessions WHERE date BETWEEN :startDate AND :endDate " +
            "ORDER BY started_at_millis DESC, id DESC"
    )
    fun observeInRange(startDate: String, endDate: String): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions WHERE tag_id = :tagId ORDER BY started_at_millis DESC, id DESC")
    fun observeByTag(tagId: Long): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions WHERE id = :sessionId LIMIT 1")
    fun observeById(sessionId: Long): Flow<FocusSessionEntity?>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(session: FocusSessionEntity): Long

    @Update
    suspend fun update(session: FocusSessionEntity)

    @Query("DELETE FROM focus_sessions WHERE id = :sessionId")
    suspend fun deleteById(sessionId: Long)
}
