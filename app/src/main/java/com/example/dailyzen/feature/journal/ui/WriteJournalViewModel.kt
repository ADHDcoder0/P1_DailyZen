package com.example.dailyzen.feature.journal.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyzen.domain.model.JournalEntry
import com.example.dailyzen.domain.model.JournalImage
import com.example.dailyzen.domain.repository.JournalEntryRepository
import com.example.dailyzen.domain.util.LocalDateKey
import com.example.dailyzen.ui.components.MoodLevel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class WriteJournalViewModel internal constructor(
    private val journalEntryRepository: JournalEntryRepository,
    savedStateHandle: SavedStateHandle,
    private val clockMillis: () -> Long,
) : ViewModel() {

    @Inject
    constructor(
        journalEntryRepository: JournalEntryRepository,
        savedStateHandle: SavedStateHandle,
    ) : this(
        journalEntryRepository = journalEntryRepository,
        savedStateHandle = savedStateHandle,
        clockMillis = { System.currentTimeMillis() },
    )

    private val entryId: Long = savedStateHandle.get<Long>("entryId") ?: 0L
    private val initialPrompt: String = savedStateHandle.get<String>("prompt").orEmpty()

    private var existingDate: String? = null
    private var existingCreatedAtMillis: Long = 0L
    private var existingPromptUsed: String? = initialPrompt.takeIf { it.isNotBlank() }

    private val _uiState = MutableStateFlow(
        WriteJournalUiState(
            entryId = entryId,
            title = if (entryId == 0L) initialPrompt else "",
            dateTimeLabel = formatDateTime(clockMillis()),
        )
    )
    val uiState: StateFlow<WriteJournalUiState> = _uiState.asStateFlow()

    init {
        if (entryId > 0L) {
            viewModelScope.launch {
                val entry = journalEntryRepository.getEntryById(entryId) ?: return@launch
                existingDate = entry.date
                existingCreatedAtMillis = entry.createdAtMillis
                existingPromptUsed = entry.promptUsed
                _uiState.update {
                    it.copy(
                        entryId = entry.id,
                        title = entry.title,
                        body = entry.body,
                        dateTimeLabel = formatDateTime(
                            entry.createdAtMillis.takeIf { ts -> ts > 0L } ?: clockMillis()
                        ),
                        mood = entry.moodRating?.let { rating ->
                            MoodLevel.entries.find { m -> m.level == rating }
                        },
                        imageUris = entry.images.sortedBy { img -> img.sortOrder }.map { img -> img.uri },
                    )
                }
            }
        }
    }

    fun updateTitle(title: String) {
        _uiState.update { it.copy(title = title) }
    }

    fun updateBody(body: String) {
        _uiState.update { it.copy(body = body) }
    }

    fun updateMood(mood: MoodLevel?) {
        _uiState.update { it.copy(mood = mood) }
    }

    fun addImageUri(uri: String) {
        val trimmed = uri.trim()
        if (trimmed.isEmpty()) return
        _uiState.update { state ->
            if (trimmed in state.imageUris) state
            else state.copy(imageUris = state.imageUris + trimmed)
        }
    }

    fun removeImageUri(uri: String) {
        _uiState.update { state ->
            state.copy(imageUris = state.imageUris.filterNot { it == uri })
        }
    }

    fun saveEntry() {
        val draft = _uiState.value
        if (draft.title.isBlank() && draft.body.isBlank() && draft.imageUris.isEmpty()) return

        val now = clockMillis()
        val entryDate = existingDate ?: LocalDateKey.fromEpochMillis(now)
        val createdAt = existingCreatedAtMillis.takeIf { it > 0L } ?: now
        val targetId = draft.entryId
        val images = draft.imageUris.mapIndexed { idx, uri ->
            JournalImage(
                journalEntryId = targetId,
                uri = uri,
                sortOrder = idx,
                createdAtMillis = now,
            )
        }

        viewModelScope.launch {
            journalEntryRepository.upsertEntry(
                JournalEntry(
                    id = targetId,
                    title = draft.title.trim().ifBlank { "Untitled entry" },
                    body = draft.body,
                    date = entryDate,
                    moodRating = draft.mood?.level,
                    promptUsed = existingPromptUsed,
                    images = images,
                    createdAtMillis = createdAt,
                    updatedAtMillis = now,
                )
            )
            _uiState.update { it.copy(isSaved = true) }
        }
    }

    fun deleteEntry() {
        val targetId = _uiState.value.entryId
        if (targetId <= 0L) return
        viewModelScope.launch {
            journalEntryRepository.deleteEntry(targetId)
            _uiState.update { it.copy(isSaved = true) }
        }
    }

    private fun formatDateTime(millis: Long): String =
        SimpleDateFormat("EEE, MMM d · h:mm a", Locale.US).format(Date(millis))
}
