package com.example.dailyzen.feature.journal.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.dailyzen.ui.components.MoodLevel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class WriteJournalViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val initialPrompt: String = savedStateHandle.get<String>("prompt").orEmpty()

    private val _uiState = MutableStateFlow(
        WriteJournalUiState(
            title = initialPrompt,
            dateTimeLabel = SimpleDateFormat("EEE, MMM d · h:mm a", Locale.US).format(Date()),
        )
    )
    val uiState: StateFlow<WriteJournalUiState> = _uiState.asStateFlow()

    fun updateTitle(title: String) {
        _uiState.update { it.copy(title = title) }
    }

    fun updateBody(body: String) {
        _uiState.update { it.copy(body = body) }
    }

    fun updateMood(mood: MoodLevel?) {
        _uiState.update { it.copy(mood = mood) }
    }

    fun saveEntry() {
        val draft = _uiState.value
        if (draft.title.isBlank() && draft.body.isBlank()) return
        _uiState.update { it.copy(isSaved = true) }
    }
}
