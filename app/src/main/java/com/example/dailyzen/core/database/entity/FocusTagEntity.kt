package com.example.dailyzen.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "focus_tags",
    indices = [
        Index(value = ["name"], unique = true)
    ]
)
data class FocusTagEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "color_token")
    val colorToken: String = "focus",
    @ColumnInfo(name = "is_default")
    val isDefault: Boolean = false,
    @ColumnInfo(name = "last_used_at_millis")
    val lastUsedAtMillis: Long = 0L,
    @ColumnInfo(name = "created_at_millis")
    val createdAtMillis: Long = 0L
)
