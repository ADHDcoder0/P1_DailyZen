package com.example.dailyzen.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.dailyzen.core.database.entity.FocusTagEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusTagDao {
    @Query("SELECT * FROM focus_tags ORDER BY last_used_at_millis DESC, is_default DESC, id ASC")
    fun observeTags(): Flow<List<FocusTagEntity>>

    @Query("SELECT * FROM focus_tags WHERE id = :tagId LIMIT 1")
    fun observeTagById(tagId: Long): Flow<FocusTagEntity?>

    @Query("SELECT * FROM focus_tags WHERE id = :tagId LIMIT 1")
    suspend fun getTagById(tagId: Long): FocusTagEntity?

    @Query("SELECT * FROM focus_tags WHERE name = :name LIMIT 1")
    suspend fun getTagByName(name: String): FocusTagEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(tag: FocusTagEntity): Long

    @Update
    suspend fun update(tag: FocusTagEntity)

    @Query("UPDATE focus_tags SET last_used_at_millis = :usedAtMillis WHERE id = :tagId")
    suspend fun markUsed(tagId: Long, usedAtMillis: Long)

    @Query("DELETE FROM focus_tags WHERE id = :tagId")
    suspend fun deleteById(tagId: Long)
}
