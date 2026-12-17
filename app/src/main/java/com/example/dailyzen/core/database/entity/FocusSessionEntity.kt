package com.example.dailyzen.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.dailyzen.domain.model.FocusMode
import com.example.dailyzen.domain.model.FocusSessionStatus

@Entity(
    tableName = "focus_sessions",
    foreignKeys = [
        ForeignKey(
            entity = FocusTagEntity::class,
            parentColumns = ["id"],
            childColumns = ["tag_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["tag_id"]),
        Index(value = ["date"]),
        Index(value = ["started_at_millis"])
    ]
)
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,
    @ColumnInfo(name = "tag_id")
    val tagId: Long? = null,
    @ColumnInfo(name = "tag_name")
    val tagName: String,
    @ColumnInfo(name = "mode")
    val mode: FocusMode = FocusMode.FOCUS,
    @ColumnInfo(name = "planned_duration_seconds")
    val plannedDurationSeconds: Int,
    @ColumnInfo(name = "actual_duration_seconds")
    val actualDurationSeconds: Int,
    @ColumnInfo(name = "status")
    val status: FocusSessionStatus,
    @ColumnInfo(name = "date")
    val date: String,
    @ColumnInfo(name = "started_at_millis")
    val startedAtMillis: Long,
    @ColumnInfo(name = "ended_at_millis")
    val endedAtMillis: Long,
    @ColumnInfo(name = "completion_mood")
    val completionMood: Int? = null,
    @ColumnInfo(name = "note")
    val note: String? = null
)
