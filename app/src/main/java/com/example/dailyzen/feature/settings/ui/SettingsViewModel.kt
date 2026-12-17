package com.example.dailyzen.feature.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyzen.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        userPreferencesRepository.observeUserSettings(),
        userPreferencesRepository.observeOnboardingAnswers(),
    ) { settings, onboarding ->
        SettingsUiState(
            userName = settings.displayName.ifBlank { onboarding.displayName },
            dailyGoalMinutes = settings.dailyFocusGoalMinutes,
            dndEnabled = settings.doNotDisturbEnabled,
            remindersEnabled = settings.dailyReflectionReminderEnabled,
            reduceMotion = settings.reduceMotion,
            plainBackground = settings.plainMidnightBackground,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(userName = ""),
    )

    fun updateName(name: String) {
        viewModelScope.launch {
            userPreferencesRepository.updateUserSettings { it.copy(displayName = name) }
        }
    }

    fun updateGoalMinutes(minutes: Int) {
        viewModelScope.launch {
            userPreferencesRepository.updateUserSettings { it.copy(dailyFocusGoalMinutes = minutes) }
        }
    }

    fun toggleDnd(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.updateUserSettings { it.copy(doNotDisturbEnabled = enabled) }
        }
    }

    fun toggleReminders(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.updateUserSettings {
                it.copy(dailyReflectionReminderEnabled = enabled)
            }
        }
    }

    fun toggleReduceMotion(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.updateUserSettings { it.copy(reduceMotion = enabled) }
        }
    }

    fun togglePlainBackground(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.updateUserSettings {
                it.copy(plainMidnightBackground = enabled)
            }
        }
    }
}
