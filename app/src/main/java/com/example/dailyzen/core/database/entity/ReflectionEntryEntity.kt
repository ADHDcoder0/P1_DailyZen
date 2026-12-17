package com.example.dailyzen.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.dailyzen.domain.model.ReflectionPromptAnswer
import com.example.dailyzen.domain.model.ReflectionType

@Entity(
    tableName = "reflection_entries",
    indices = [
        Index(value = ["date", "type"], unique = true)
    ]
)
data class ReflectionEntryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,
    @ColumnInfo(name = "type")
    val type: ReflectionType,
    @ColumnInfo(name = "date")
    val date: String,
    @ColumnInfo(name = "answers")
    val answers: List<ReflectionPromptAnswer> = emptyList(),
    @ColumnInfo(name = "mood_rating")
    val moodRating: Int? = null,
    @ColumnInfo(name = "created_at_millis")
    val createdAtMillis: Long = 0L,
    @ColumnInfo(name = "updated_at_millis")
    val updatedAtMillis: Long = 0L
)
