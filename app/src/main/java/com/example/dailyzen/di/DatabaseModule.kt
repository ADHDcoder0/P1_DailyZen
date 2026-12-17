package com.example.dailyzen.di

import android.content.Context
import androidx.room.Room
import com.example.dailyzen.core.database.DailyZenDatabase
import com.example.dailyzen.core.database.DatabaseMigrations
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
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val DATABASE_NAME = "dailyzen.db"

    @Provides
    @Singleton
    fun provideDailyZenDatabase(
        @ApplicationContext context: Context
    ): DailyZenDatabase =
        Room.databaseBuilder(
            context,
            DailyZenDatabase::class.java,
            DATABASE_NAME
        )
            .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)
            .addCallback(DatabaseMigrations.DefaultFocusTagsCallback())
            .build()

    @Provides
    fun provideHabitDao(database: DailyZenDatabase): HabitDao = database.habitDao()

    @Provides
    fun provideHabitCompletionDao(database: DailyZenDatabase): HabitCompletionDao =
        database.habitCompletionDao()

    @Provides
    fun provideFocusTagDao(database: DailyZenDatabase): FocusTagDao = database.focusTagDao()

    @Provides
    fun provideFocusSessionDao(database: DailyZenDatabase): FocusSessionDao =
        database.focusSessionDao()

    @Provides
    fun provideMoodRecordDao(database: DailyZenDatabase): MoodRecordDao = database.moodRecordDao()

    @Provides
    fun provideJournalEntryDao(database: DailyZenDatabase): JournalEntryDao =
        database.journalEntryDao()

    @Provides
    fun provideJournalImageDao(database: DailyZenDatabase): JournalImageDao =
        database.journalImageDao()

    @Provides
    fun provideReflectionEntryDao(database: DailyZenDatabase): ReflectionEntryDao =
        database.reflectionEntryDao()

    @Provides
    fun provideTodoDao(database: DailyZenDatabase): TodoDao = database.todoDao()

    @Provides
    fun provideAppPolicyDao(database: DailyZenDatabase): AppPolicyDao = database.appPolicyDao()
}
