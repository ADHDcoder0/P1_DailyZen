package com.example.dailyzen.feature.focus.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyzen.domain.model.FocusMode as DomainFocusMode
import com.example.dailyzen.domain.model.FocusSession
import com.example.dailyzen.domain.model.FocusSessionStatus
import com.example.dailyzen.domain.model.FocusTag
import com.example.dailyzen.domain.model.UserSettings
import com.example.dailyzen.domain.repository.AppPolicyRepository
import com.example.dailyzen.domain.repository.FocusSessionRepository
import com.example.dailyzen.domain.repository.FocusTagRepository
import com.example.dailyzen.domain.repository.UserPreferencesRepository
import com.example.dailyzen.domain.util.LocalDateKey
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FocusViewModel internal constructor(
    private val focusTagRepository: FocusTagRepository,
    private val focusSessionRepository: FocusSessionRepository,
    private val appPolicyRepository: AppPolicyRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val savedStateHandle: SavedStateHandle,
    private val clockMillis: () -> Long,
) : ViewModel() {

    @Inject
    constructor(
        focusTagRepository: FocusTagRepository,
        focusSessionRepository: FocusSessionRepository,
        appPolicyRepository: AppPolicyRepository,
        userPreferencesRepository: UserPreferencesRepository,
        savedStateHandle: SavedStateHandle,
    ) : this(
        focusTagRepository = focusTagRepository,
        focusSessionRepository = focusSessionRepository,
        appPolicyRepository = appPolicyRepository,
        userPreferencesRepository = userPreferencesRepository,
        savedStateHandle = savedStateHandle,
        clockMillis = { System.currentTimeMillis() },
    )

    private val _uiState = MutableStateFlow(restoreInitialState())
    val uiState: StateFlow<FocusUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var tagsByName: Map<String, FocusTag> = emptyMap()
    private var latestSettings: UserSettings? = null
    private var customDurationPicked: Boolean = savedStateHandle[KEY_CUSTOM_DURATION] ?: false
    private var startedAtMillis: Long = savedStateHandle[KEY_STARTED_AT_MILLIS] ?: 0L
    private var isSavingCompletion: Boolean = false

    init {
        observeTags()
        observeBlockedApps()
        observeSettings()

        if (_uiState.value.isRunning && _uiState.value.remainingSeconds > 0) {
            startTicker()
        }
    }

    private fun restoreInitialState(): FocusUiState {
        val modeName = savedStateHandle.get<String>(KEY_MODE)
        val mode = FocusMode.entries.find { it.name == modeName } ?: FocusMode.Focus
        val selectedMinutes = savedStateHandle.get<Int>(KEY_SELECTED_MINUTES) ?: mode.defaultMinutes
        val savedRemaining = savedStateHandle.get<Int>(KEY_REMAINING_SECONDS) ?: (selectedMinutes * 60)
        val isRunning = savedStateHandle.get<Boolean>(KEY_IS_RUNNING) ?: false
        val isPaused = savedStateHandle.get<Boolean>(KEY_IS_PAUSED) ?: false
        val selectedTag = savedStateHandle.get<String>(KEY_SELECTED_TAG) ?: "Studying"
        val lastTick = savedStateHandle.get<Long>(KEY_LAST_TICK_MILLIS) ?: 0L

        val adjustedRemaining = if (isRunning && lastTick > 0L) {
            val elapsedSinceTick = ((clockMillis() - lastTick) / 1000L).toInt().coerceAtLeast(0)
            (savedRemaining - elapsedSinceTick).coerceAtLeast(0)
        } else {
            savedRemaining
        }

        return FocusUiState(
            mode = mode,
            selectedMinutes = selectedMinutes,
            remainingSeconds = adjustedRemaining,
            isRunning = isRunning && adjustedRemaining > 0,
            isPaused = isPaused,
            selectedTag = selectedTag,
        )
    }

    private fun observeTags() {
        viewModelScope.launch {
            focusTagRepository.observeTags().collect { tags ->
                tagsByName = tags.associateBy { it.name }
                val names = if (tags.isNotEmpty()) {
                    tags.map { it.name }
                } else {
                    FocusTag.DEFAULT_TAG_NAMES
                }
                _uiState.update { state ->
                    val nextSelected = if (state.selectedTag in names) {
                        state.selectedTag
                    } else {
                        names.firstOrNull() ?: state.selectedTag
                    }
                    savedStateHandle[KEY_SELECTED_TAG] = nextSelected
                    state.copy(
                        availableTags = names,
                        selectedTag = nextSelected,
                    )
                }
            }
        }
    }

    private fun observeBlockedApps() {
        viewModelScope.launch {
            appPolicyRepository.observeAllPolicies().collect { policies ->
                val count = policies.count { it.isBlocked }
                _uiState.update { it.copy(blockedAppsCount = count) }
            }
        }
    }

    private fun observeSettings() {
        viewModelScope.launch {
            userPreferencesRepository.observeUserSettings().collect { settings ->
                latestSettings = settings
                _uiState.update { state ->
                    if (state.isActive || customDurationPicked) {
                        state
                    } else {
                        val minutes = preferredMinutesForMode(state.mode, settings)
                        persistStateToHandle(
                            mode = state.mode,
                            selectedMinutes = minutes,
                            remainingSeconds = minutes * 60,
                            isRunning = state.isRunning,
                            isPaused = state.isPaused,
                        )
                        state.copy(
                            selectedMinutes = minutes,
                            remainingSeconds = minutes * 60,
                        )
                    }
                }
            }
        }
    }

    fun selectMode(mode: FocusMode) {
        if (_uiState.value.isActive) return
        customDurationPicked = false
        savedStateHandle[KEY_CUSTOM_DURATION] = false
        val minutes = latestSettings?.let { preferredMinutesForMode(mode, it) } ?: mode.defaultMinutes
        _uiState.update {
            persistStateToHandle(
                mode = mode,
                selectedMinutes = minutes,
                remainingSeconds = minutes * 60,
                isRunning = false,
                isPaused = false,
            )
            it.copy(
                mode = mode,
                selectedMinutes = minutes,
                remainingSeconds = minutes * 60,
                isRunning = false,
                isPaused = false,
            )
        }
    }

    fun selectDuration(minutes: Int) {
        if (_uiState.value.isActive) return
        customDurationPicked = true
        savedStateHandle[KEY_CUSTOM_DURATION] = true
        _uiState.update {
            persistStateToHandle(
                mode = it.mode,
                selectedMinutes = minutes,
                remainingSeconds = minutes * 60,
                isRunning = it.isRunning,
                isPaused = it.isPaused,
            )
            it.copy(
                selectedMinutes = minutes,
                remainingSeconds = minutes * 60,
            )
        }
    }

    fun selectTag(tag: String) {
        savedStateHandle[KEY_SELECTED_TAG] = tag
        _uiState.update { it.copy(selectedTag = tag) }
    }

    fun toggleStartPause() {
        val current = _uiState.value
        if (current.isRunning) {
            timerJob?.cancel()
            _uiState.update {
                persistStateToHandle(
                    mode = it.mode,
                    selectedMinutes = it.selectedMinutes,
                    remainingSeconds = it.remainingSeconds,
                    isRunning = false,
                    isPaused = true,
                )
                it.copy(isRunning = false, isPaused = true)
            }
        } else {
            if (!current.isPaused || startedAtMillis == 0L) {
                startedAtMillis = clockMillis()
                savedStateHandle[KEY_STARTED_AT_MILLIS] = startedAtMillis
            }
            _uiState.update {
                persistStateToHandle(
                    mode = it.mode,
                    selectedMinutes = it.selectedMinutes,
                    remainingSeconds = it.remainingSeconds,
                    isRunning = true,
                    isPaused = false,
                )
                it.copy(isRunning = true, isPaused = false)
            }
            startTicker()
        }
    }

    private fun startTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.isRunning && _uiState.value.remainingSeconds > 0) {
                delay(1000L)
                var completedTotalSeconds: Int? = null
                _uiState.update { state ->
                    if (!state.isRunning) return@update state
                    val next = (state.remainingSeconds - 1).coerceAtLeast(0)
                    if (next == 0) {
                        completedTotalSeconds = state.totalSeconds
                        persistStateToHandle(
                            mode = state.mode,
                            selectedMinutes = state.selectedMinutes,
                            remainingSeconds = 0,
                            isRunning = false,
                            isPaused = false,
                        )
                        state.copy(
                            remainingSeconds = 0,
                            isRunning = false,
                            isPaused = false,
                        )
                    } else {
                        persistStateToHandle(
                            mode = state.mode,
                            selectedMinutes = state.selectedMinutes,
                            remainingSeconds = next,
                            isRunning = true,
                            isPaused = false,
                        )
                        state.copy(remainingSeconds = next)
                    }
                }
                completedTotalSeconds?.let { total ->
                    persistCompletedSession(
                        elapsedSeconds = total,
                        status = FocusSessionStatus.COMPLETED,
                    )
                }
            }
        }
    }

    fun requestStop() {
        timerJob?.cancel()
        _uiState.update {
            persistStateToHandle(
                mode = it.mode,
                selectedMinutes = it.selectedMinutes,
                remainingSeconds = it.remainingSeconds,
                isRunning = false,
                isPaused = true,
            )
            it.copy(isRunning = false, isPaused = true, showEndSessionSheet = true)
        }
    }

    fun dismissStopSheet() {
        _uiState.update { it.copy(showEndSessionSheet = false) }
    }

    fun confirmStopAndReset() {
        timerJob?.cancel()
        startedAtMillis = 0L
        savedStateHandle[KEY_STARTED_AT_MILLIS] = 0L
        _uiState.update {
            persistStateToHandle(
                mode = it.mode,
                selectedMinutes = it.selectedMinutes,
                remainingSeconds = it.totalSeconds,
                isRunning = false,
                isPaused = false,
            )
            it.copy(
                isRunning = false,
                isPaused = false,
                remainingSeconds = it.totalSeconds,
                showEndSessionSheet = false,
            )
        }
    }

    fun completeEarly() {
        timerJob?.cancel()
        val snapshot = _uiState.value
        val elapsed = (snapshot.totalSeconds - snapshot.remainingSeconds).coerceAtLeast(0)
        val status = if (elapsed >= snapshot.totalSeconds) {
            FocusSessionStatus.COMPLETED
        } else {
            FocusSessionStatus.INTERRUPTED
        }
        _uiState.update { state ->
            persistStateToHandle(
                mode = state.mode,
                selectedMinutes = state.selectedMinutes,
                remainingSeconds = state.totalSeconds,
                isRunning = false,
                isPaused = false,
            )
            state.copy(
                isRunning = false,
                isPaused = false,
                remainingSeconds = state.totalSeconds,
                showEndSessionSheet = false,
            )
        }
        viewModelScope.launch {
            persistCompletedSession(elapsedSeconds = elapsed, status = status)
        }
    }

    private suspend fun persistCompletedSession(
        elapsedSeconds: Int,
        status: FocusSessionStatus,
    ) {
        if (isSavingCompletion) return
        isSavingCompletion = true
        try {
            val state = _uiState.value
            val endedAt = clockMillis()
            val start = startedAtMillis
                .takeIf { it > 0L }
                ?.coerceAtMost(endedAt)
                ?: (endedAt - elapsedSeconds * 1000L)
            val dateKey = LocalDateKey.fromEpochMillis(endedAt)
            val tag = tagsByName[state.selectedTag]
            val domainMode = when (state.mode) {
                FocusMode.Focus -> DomainFocusMode.FOCUS
                FocusMode.ShortBreak -> DomainFocusMode.SHORT_BREAK
                FocusMode.LongBreak -> DomainFocusMode.LONG_BREAK
            }
            val sessionId = focusSessionRepository.insertSession(
                FocusSession(
                    tagId = tag?.id,
                    tagName = state.selectedTag,
                    mode = domainMode,
                    plannedDurationSeconds = state.totalSeconds,
                    actualDurationSeconds = elapsedSeconds,
                    status = status,
                    date = dateKey,
                    startedAtMillis = start,
                    endedAtMillis = endedAt,
                )
            )
            tag?.id?.let { focusTagRepository.markTagUsed(it, endedAt) }

            startedAtMillis = 0L
            savedStateHandle[KEY_STARTED_AT_MILLIS] = 0L
            _uiState.update {
                persistStateToHandle(
                    mode = it.mode,
                    selectedMinutes = it.selectedMinutes,
                    remainingSeconds = it.totalSeconds,
                    isRunning = false,
                    isPaused = false,
                )
                it.copy(
                    remainingSeconds = it.totalSeconds,
                    isRunning = false,
                    isPaused = false,
                    completedSession = CompletedSessionEvent(
                        sessionId = sessionId,
                        elapsedSeconds = elapsedSeconds,
                        modeLabel = it.mode.label,
                        tagLabel = it.selectedTag,
                    ),
                )
            }
        } finally {
            isSavingCompletion = false
        }
    }

    fun consumeCompletion() {
        _uiState.update { it.copy(completedSession = null) }
    }

    private fun preferredMinutesForMode(mode: FocusMode, settings: UserSettings): Int =
        when (mode) {
            FocusMode.Focus -> settings.focusDurationMinutes
            FocusMode.ShortBreak -> settings.shortBreakMinutes
            FocusMode.LongBreak -> settings.longBreakMinutes
        }

    private fun persistStateToHandle(
        mode: FocusMode,
        selectedMinutes: Int,
        remainingSeconds: Int,
        isRunning: Boolean,
        isPaused: Boolean,
    ) {
        savedStateHandle[KEY_MODE] = mode.name
        savedStateHandle[KEY_SELECTED_MINUTES] = selectedMinutes
        savedStateHandle[KEY_REMAINING_SECONDS] = remainingSeconds
        savedStateHandle[KEY_IS_RUNNING] = isRunning
        savedStateHandle[KEY_IS_PAUSED] = isPaused
        savedStateHandle[KEY_LAST_TICK_MILLIS] = clockMillis()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    companion object {
        internal const val KEY_MODE = "focus_mode"
        internal const val KEY_SELECTED_MINUTES = "focus_selected_minutes"
        internal const val KEY_REMAINING_SECONDS = "focus_remaining_seconds"
        internal const val KEY_IS_RUNNING = "focus_is_running"
        internal const val KEY_IS_PAUSED = "focus_is_paused"
        internal const val KEY_SELECTED_TAG = "focus_selected_tag"
        internal const val KEY_STARTED_AT_MILLIS = "focus_started_at_millis"
        internal const val KEY_LAST_TICK_MILLIS = "focus_last_tick_millis"
        internal const val KEY_CUSTOM_DURATION = "focus_custom_duration"
    }
}
