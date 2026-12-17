package com.example.dailyzen.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.dailyzen.core.database.entity.ReflectionEntryEntity
import com.example.dailyzen.domain.model.ReflectionType
import kotlinx.coroutines.flow.Flow

@Dao
interface ReflectionEntryDao {
    @Query("SELECT * FROM reflection_entries ORDER BY date DESC, created_at_millis DESC, id DESC")
    fun observeAll(): Flow<List<ReflectionEntryEntity>>

    @Query("SELECT * FROM reflection_entries WHERE date = :date ORDER BY created_at_millis DESC, id DESC")
    fun observeForDate(date: String): Flow<List<ReflectionEntryEntity>>

    @Query(
        "SELECT * FROM reflection_entries WHERE date BETWEEN :startDate AND :endDate " +
            "ORDER BY date DESC, created_at_millis DESC, id DESC"
    )
    fun observeInRange(startDate: String, endDate: String): Flow<List<ReflectionEntryEntity>>

    @Query("SELECT * FROM reflection_entries WHERE date = :date AND type = :type LIMIT 1")
    fun observeByDateAndType(date: String, type: ReflectionType): Flow<ReflectionEntryEntity?>

    @Query("SELECT * FROM reflection_entries WHERE date = :date AND type = :type LIMIT 1")
    suspend fun getByDateAndType(date: String, type: ReflectionType): ReflectionEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplace(entry: ReflectionEntryEntity): Long

    @Update
    suspend fun update(entry: ReflectionEntryEntity)

    @Query("DELETE FROM reflection_entries WHERE id = :reflectionId")
    suspend fun deleteById(reflectionId: Long)
}
