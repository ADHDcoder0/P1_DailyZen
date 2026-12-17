package com.example.dailyzen.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "habit_completions",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habit_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["habit_id", "date"], unique = true),
        Index(value = ["date"])
    ]
)
data class HabitCompletionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,
    @ColumnInfo(name = "habit_id")
    val habitId: Long,
    @ColumnInfo(name = "date")
    val date: String,
    @ColumnInfo(name = "completed_at_millis")
    val completedAtMillis: Long,
    @ColumnInfo(name = "count")
    val count: Int = 1,
    @ColumnInfo(name = "note")
    val note: String? = null
)
