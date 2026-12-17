package com.example.dailyzen.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.dailyzen.core.database.converter.DailyZenTypeConverters
import com.example.dailyzen.core.database.dao.AppPolicyDao
import com.example.dailyzen.core.database.dao.FocusSessionDao
import com.example.dailyzen.core.database.dao.FocusTagDao
import com.example.dailyzen.core.database.dao.HabitCompletionDao
import com.example.dailyzen.core.database.dao.HabitDao
import com.example.dailyzen.core.database.dao.JournalEntryDao
import com.example.dailyzen.core.database.dao.JournalImageDao
import com.example.dailyzen.core.database.dao.MoodRecordDao
import com.example.dailyzen.core.database.dao.ReflectionEntryDao
import com.example.dailyzen.core.database.dao.TodoDao
import com.example.dailyzen.core.database.entity.AppPolicyEntity
import com.example.dailyzen.core.database.entity.FocusSessionEntity
import com.example.dailyzen.core.database.entity.FocusTagEntity
import com.example.dailyzen.core.database.entity.HabitCompletionEntity
import com.example.dailyzen.core.database.entity.HabitEntity
import com.example.dailyzen.core.database.entity.JournalEntryEntity
import com.example.dailyzen.core.database.entity.JournalImageEntity
import com.example.dailyzen.core.database.entity.MoodRecordEntity
import com.example.dailyzen.core.database.entity.ReflectionEntryEntity
import com.example.dailyzen.core.database.entity.TodoEntity

@Database(
    entities = [
        HabitEntity::class,
        HabitCompletionEntity::class,
        FocusTagEntity::class,
        FocusSessionEntity::class,
        MoodRecordEntity::class,
        JournalEntryEntity::class,
        JournalImageEntity::class,
        ReflectionEntryEntity::class,
        TodoEntity::class,
        AppPolicyEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(DailyZenTypeConverters::class)
abstract class DailyZenDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun habitCompletionDao(): HabitCompletionDao
    abstract fun focusTagDao(): FocusTagDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun moodRecordDao(): MoodRecordDao
    abstract fun journalEntryDao(): JournalEntryDao
    abstract fun journalImageDao(): JournalImageDao
    abstract fun reflectionEntryDao(): ReflectionEntryDao
    abstract fun todoDao(): TodoDao
    abstract fun appPolicyDao(): AppPolicyDao
}
