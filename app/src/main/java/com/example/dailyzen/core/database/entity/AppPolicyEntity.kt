package com.example.dailyzen.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.dailyzen.domain.model.BlockScheduleType

@Entity(
    tableName = "app_policies",
    foreignKeys = [
        ForeignKey(
            entity = FocusTagEntity::class,
            parentColumns = ["id"],
            childColumns = ["tag_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["package_name"]),
        Index(value = ["tag_id"])
    ]
)
data class AppPolicyEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,
    @ColumnInfo(name = "package_name")
    val packageName: String,
    @ColumnInfo(name = "app_label")
    val appLabel: String,
    @ColumnInfo(name = "tag_id")
    val tagId: Long? = null,
    @ColumnInfo(name = "is_blocked")
    val isBlocked: Boolean = true,
    @ColumnInfo(name = "schedule_type")
    val scheduleType: BlockScheduleType = BlockScheduleType.FOCUS_ONLY,
    @ColumnInfo(name = "window_start_time")
    val windowStartTime: String? = null,
    @ColumnInfo(name = "window_end_time")
    val windowEndTime: String? = null,
    @ColumnInfo(name = "created_at_millis")
    val createdAtMillis: Long = 0L,
    @ColumnInfo(name = "updated_at_millis")
    val updatedAtMillis: Long = 0L
)
