package com.example.dailyzen.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.dailyzen.core.database.entity.JournalImageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalImageDao {
    @Query("SELECT * FROM journal_images WHERE journal_entry_id = :journalEntryId ORDER BY sort_order ASC, id ASC")
    fun observeForEntry(journalEntryId: Long): Flow<List<JournalImageEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(image: JournalImageEntity): Long

    @Update
    suspend fun update(image: JournalImageEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(images: List<JournalImageEntity>)

    @Query("DELETE FROM journal_images WHERE id = :imageId")
    suspend fun deleteById(imageId: Long)

    @Query("DELETE FROM journal_images WHERE journal_entry_id = :journalEntryId")
    suspend fun deleteForEntry(journalEntryId: Long)
}
