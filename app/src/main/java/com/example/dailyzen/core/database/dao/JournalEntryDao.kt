package com.example.dailyzen.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.dailyzen.core.database.entity.JournalEntryEntity
import com.example.dailyzen.core.database.entity.JournalEntryWithImages
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalEntryDao {
    @Transaction
    @Query("SELECT * FROM journal_entries ORDER BY date DESC, created_at_millis DESC, id DESC")
    fun observeAllWithImages(): Flow<List<JournalEntryWithImages>>

    @Transaction
    @Query("SELECT * FROM journal_entries WHERE date = :date ORDER BY created_at_millis DESC, id DESC")
    fun observeForDateWithImages(date: String): Flow<List<JournalEntryWithImages>>

    @Transaction
    @Query(
        "SELECT * FROM journal_entries WHERE date BETWEEN :startDate AND :endDate " +
            "ORDER BY date DESC, created_at_millis DESC, id DESC"
    )
    fun observeInRangeWithImages(startDate: String, endDate: String): Flow<List<JournalEntryWithImages>>

    @Transaction
    @Query("SELECT * FROM journal_entries WHERE id = :entryId LIMIT 1")
    fun observeByIdWithImages(entryId: Long): Flow<JournalEntryWithImages?>

    @Transaction
    @Query(
        "SELECT * FROM journal_entries " +
            "WHERE title LIKE '%' || :query || '%' OR body LIKE '%' || :query || '%' " +
            "ORDER BY date DESC, created_at_millis DESC, id DESC"
    )
    fun searchWithImages(query: String): Flow<List<JournalEntryWithImages>>

    @Transaction
    @Query("SELECT * FROM journal_entries WHERE id = :entryId LIMIT 1")
    suspend fun getByIdWithImages(entryId: Long): JournalEntryWithImages?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entry: JournalEntryEntity): Long

    @Update
    suspend fun update(entry: JournalEntryEntity)

    @Query("DELETE FROM journal_entries WHERE id = :entryId")
    suspend fun deleteById(entryId: Long)
}
