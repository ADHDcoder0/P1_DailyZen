package com.example.dailyzen

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyzen.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@Immutable
data class AppShellUiState(
    val isReady: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val reduceMotion: Boolean = false,
    val plainBackground: Boolean = false,
)

@HiltViewModel
class AppShellViewModel @Inject constructor(
    userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    val uiState: StateFlow<AppShellUiState> = combine(
        userPreferencesRepository.observeOnboardingAnswers(),
        userPreferencesRepository.observeUserSettings(),
    ) { onboarding, settings ->
        AppShellUiState(
            isReady = true,
            onboardingCompleted = onboarding.completed,
            reduceMotion = settings.reduceMotion,
            plainBackground = settings.plainMidnightBackground,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppShellUiState(),
    )
}
