package com.example.dailyzen.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.dailyzen.core.database.entity.AppPolicyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppPolicyDao {
    @Query("SELECT * FROM app_policies ORDER BY app_label ASC, id ASC")
    fun observeAll(): Flow<List<AppPolicyEntity>>

    @Query("SELECT * FROM app_policies WHERE tag_id = :tagId ORDER BY app_label ASC, id ASC")
    fun observeForTag(tagId: Long): Flow<List<AppPolicyEntity>>

    @Query("SELECT * FROM app_policies WHERE tag_id IS NULL ORDER BY app_label ASC, id ASC")
    fun observeGlobal(): Flow<List<AppPolicyEntity>>

    @Query(
        "SELECT * FROM app_policies " +
            "WHERE package_name = :packageName AND ((:tagId IS NULL AND tag_id IS NULL) OR tag_id = :tagId) " +
            "LIMIT 1"
    )
    suspend fun findPolicy(packageName: String, tagId: Long?): AppPolicyEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(policy: AppPolicyEntity): Long

    @Update
    suspend fun update(policy: AppPolicyEntity)

    @Query(
        "UPDATE app_policies SET is_blocked = :blocked, updated_at_millis = :updatedAtMillis " +
            "WHERE package_name = :packageName AND ((:tagId IS NULL AND tag_id IS NULL) OR tag_id = :tagId)"
    )
    suspend fun setBlocked(packageName: String, tagId: Long?, blocked: Boolean, updatedAtMillis: Long)

    @Query("DELETE FROM app_policies WHERE id = :policyId")
    suspend fun deleteById(policyId: Long)
}
