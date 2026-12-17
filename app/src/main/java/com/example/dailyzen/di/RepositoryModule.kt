package com.example.dailyzen.di

import com.example.dailyzen.data.local.datastore.DailyZenPreferencesDataStore
import com.example.dailyzen.data.repository.AppPolicyRepositoryImpl
import com.example.dailyzen.data.repository.FocusSessionRepositoryImpl
import com.example.dailyzen.data.repository.FocusTagRepositoryImpl
import com.example.dailyzen.data.repository.HabitCompletionRepositoryImpl
import com.example.dailyzen.data.repository.HabitRepositoryImpl
import com.example.dailyzen.data.repository.JournalEntryRepositoryImpl
import com.example.dailyzen.data.repository.JournalImageRepositoryImpl
import com.example.dailyzen.data.repository.MoodRecordRepositoryImpl
import com.example.dailyzen.data.repository.ReflectionEntryRepositoryImpl
import com.example.dailyzen.data.repository.TodoRepositoryImpl
import com.example.dailyzen.domain.repository.AppPolicyRepository
import com.example.dailyzen.domain.repository.FocusSessionRepository
import com.example.dailyzen.domain.repository.FocusTagRepository
import com.example.dailyzen.domain.repository.HabitCompletionRepository
import com.example.dailyzen.domain.repository.HabitRepository
import com.example.dailyzen.domain.repository.JournalEntryRepository
import com.example.dailyzen.domain.repository.JournalImageRepository
import com.example.dailyzen.domain.repository.MoodRecordRepository
import com.example.dailyzen.domain.repository.ReflectionEntryRepository
import com.example.dailyzen.domain.repository.TodoRepository
import com.example.dailyzen.domain.repository.UserPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindHabitRepository(impl: HabitRepositoryImpl): HabitRepository

    @Binds
    @Singleton
    abstract fun bindHabitCompletionRepository(
        impl: HabitCompletionRepositoryImpl
    ): HabitCompletionRepository

    @Binds
    @Singleton
    abstract fun bindFocusTagRepository(impl: FocusTagRepositoryImpl): FocusTagRepository

    @Binds
    @Singleton
    abstract fun bindFocusSessionRepository(impl: FocusSessionRepositoryImpl): FocusSessionRepository

    @Binds
    @Singleton
    abstract fun bindMoodRecordRepository(impl: MoodRecordRepositoryImpl): MoodRecordRepository

    @Binds
    @Singleton
    abstract fun bindJournalEntryRepository(impl: JournalEntryRepositoryImpl): JournalEntryRepository

    @Binds
    @Singleton
    abstract fun bindJournalImageRepository(impl: JournalImageRepositoryImpl): JournalImageRepository

    @Binds
    @Singleton
    abstract fun bindReflectionEntryRepository(
        impl: ReflectionEntryRepositoryImpl
    ): ReflectionEntryRepository

    @Binds
    @Singleton
    abstract fun bindTodoRepository(impl: TodoRepositoryImpl): TodoRepository

    @Binds
    @Singleton
    abstract fun bindAppPolicyRepository(impl: AppPolicyRepositoryImpl): AppPolicyRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        impl: DailyZenPreferencesDataStore
    ): UserPreferencesRepository
}
