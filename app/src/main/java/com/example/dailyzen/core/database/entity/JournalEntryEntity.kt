package com.example.dailyzen.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "journal_entries",
    indices = [
        Index(value = ["date"]),
        Index(value = ["created_at_millis"])
    ]
)
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "body")
    val body: String,
    @ColumnInfo(name = "date")
    val date: String,
    @ColumnInfo(name = "mood_rating")
    val moodRating: Int? = null,
    @ColumnInfo(name = "prompt_used")
    val promptUsed: String? = null,
    @ColumnInfo(name = "created_at_millis")
    val createdAtMillis: Long = 0L,
    @ColumnInfo(name = "updated_at_millis")
    val updatedAtMillis: Long = 0L
)
