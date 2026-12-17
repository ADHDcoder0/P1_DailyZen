package com.example.dailyzen.domain.repository

import com.example.dailyzen.domain.model.OnboardingAnswers
import com.example.dailyzen.domain.model.ReflectionPromptConfig
import com.example.dailyzen.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    fun observeOnboardingAnswers(): Flow<OnboardingAnswers>
    fun observeUserSettings(): Flow<UserSettings>
    fun observeReflectionPromptConfig(): Flow<ReflectionPromptConfig>
    suspend fun saveOnboardingAnswers(answers: OnboardingAnswers)
    suspend fun updateUserSettings(transform: (UserSettings) -> UserSettings)
    suspend fun updateReflectionPromptConfig(config: ReflectionPromptConfig)
}
