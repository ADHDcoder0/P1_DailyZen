package com.example.dailyzen.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "description")
    val description: String = "",
    @ColumnInfo(name = "scheduled_days")
    val scheduledDays: Set<Int>,
    @ColumnInfo(name = "target_per_day")
    val targetPerDay: Int = 1,
    @ColumnInfo(name = "color_token")
    val colorToken: String = "habit",
    @ColumnInfo(name = "is_archived")
    val isArchived: Boolean = false,
    @ColumnInfo(name = "created_at_millis")
    val createdAtMillis: Long = 0L,
    @ColumnInfo(name = "updated_at_millis")
    val updatedAtMillis: Long = 0L
)
