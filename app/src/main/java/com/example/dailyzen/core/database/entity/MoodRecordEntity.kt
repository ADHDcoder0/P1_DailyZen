package com.example.dailyzen.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.dailyzen.domain.model.MoodPeriod

@Entity(
    tableName = "mood_records",
    indices = [
        Index(value = ["date"]),
        Index(value = ["recorded_at_millis"])
    ]
)
data class MoodRecordEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,
    @ColumnInfo(name = "rating")
    val rating: Int,
    @ColumnInfo(name = "period")
    val period: MoodPeriod = MoodPeriod.GENERAL,
    @ColumnInfo(name = "date")
    val date: String,
    @ColumnInfo(name = "recorded_at_millis")
    val recordedAtMillis: Long,
    @ColumnInfo(name = "note")
    val note: String? = null
)
