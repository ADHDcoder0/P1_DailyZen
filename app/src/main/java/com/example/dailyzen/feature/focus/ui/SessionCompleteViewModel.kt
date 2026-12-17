package com.example.dailyzen.feature.focus.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyzen.domain.model.MoodPeriod
import com.example.dailyzen.domain.model.MoodRecord
import com.example.dailyzen.domain.repository.FocusSessionRepository
import com.example.dailyzen.domain.repository.MoodRecordRepository
import com.example.dailyzen.domain.util.LocalDateKey
import com.example.dailyzen.ui.components.MoodLevel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SessionCompleteViewModel internal constructor(
    private val focusSessionRepository: FocusSessionRepository,
    private val moodRecordRepository: MoodRecordRepository,
    savedStateHandle: SavedStateHandle,
    private val clockMillis: () -> Long,
) : ViewModel() {

    @Inject
    constructor(
        focusSessionRepository: FocusSessionRepository,
        moodRecordRepository: MoodRecordRepository,
        savedStateHandle: SavedStateHandle,
    ) : this(
        focusSessionRepository = focusSessionRepository,
        moodRecordRepository = moodRecordRepository,
        savedStateHandle = savedStateHandle,
        clockMillis = { System.currentTimeMillis() },
    )

    private val sessionId: Long = savedStateHandle.get<Long>("sessionId") ?: 0L
    private val elapsedSeconds: Int = savedStateHandle.get<Int>("elapsedSeconds") ?: 0
    private val modeLabel: String = savedStateHandle.get<String>("modeLabel") ?: FocusMode.Focus.label
    private val tagLabel: String = savedStateHandle.get<String>("tagLabel") ?: "Studying"

    private val _uiState = MutableStateFlow(
        SessionCompleteUiState(
            elapsedSeconds = elapsedSeconds,
            modeLabel = modeLabel,
            tagLabel = tagLabel,
        )
    )
    val uiState: StateFlow<SessionCompleteUiState> = _uiState.asStateFlow()

    fun selectMood(mood: MoodLevel?) {
        _uiState.update { it.copy(selectedMood = mood) }
    }

    fun saveAndShowSummary() {
        val current = _uiState.value
        if (current.isSaved) return
        val mood = current.selectedMood
        if (mood == null) {
            _uiState.update { it.copy(isSaved = true) }
            return
        }

        viewModelScope.launch {
            val now = clockMillis()
            val existingSession = if (sessionId > 0L) {
                focusSessionRepository.observeSessionById(sessionId).firstOrNull()
            } else {
                null
            }
            if (existingSession != null) {
                focusSessionRepository.updateSession(
                    existingSession.copy(completionMood = mood.level)
                )
            }
            val dateKey = existingSession?.date ?: LocalDateKey.fromEpochMillis(now)
            moodRecordRepository.upsertRecord(
                MoodRecord(
                    rating = mood.level,
                    period = MoodPeriod.GENERAL,
                    date = dateKey,
                    recordedAtMillis = now,
                    note = "${current.modeLabel} · ${current.tagLabel}",
                )
            )
            _uiState.update { it.copy(isSaved = true) }
        }
    }
}
