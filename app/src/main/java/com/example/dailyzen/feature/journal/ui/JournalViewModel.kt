package com.example.dailyzen.feature.journal.ui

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
class JournalViewModel @Inject constructor() : ViewModel() {

    private val _listState = MutableStateFlow(
        JournalListUiState(
            dateLabel = SimpleDateFormat("EEEE, MMMM d", Locale.US).format(Date()),
        )
    )
    val listState: StateFlow<JournalListUiState> = _listState.asStateFlow()

    private val _writeState = MutableStateFlow(
        WriteJournalUiState(
            dateTimeLabel = SimpleDateFormat("EEE, MMM d · h:mm a", Locale.US).format(Date()),
        )
    )
    val writeState: StateFlow<WriteJournalUiState> = _writeState.asStateFlow()

    private val _reflectionState = MutableStateFlow(ReflectionUiState())
    val reflectionState: StateFlow<ReflectionUiState> = _reflectionState.asStateFlow()

    fun selectTab(tab: JournalTab) {
        _listState.update { it.copy(selectedTab = tab) }
    }

    fun toggleSearch() {
        _listState.update {
            val next = !it.isSearching
            it.copy(isSearching = next, searchQuery = if (next) it.searchQuery else "")
        }
    }

    fun updateSearchQuery(query: String) {
        _listState.update { it.copy(searchQuery = query) }
    }

    fun prepareNewEntry(prompt: String? = null) {
        _writeState.value = WriteJournalUiState(
            title = prompt.orEmpty(),
            body = "",
            dateTimeLabel = SimpleDateFormat("EEE, MMM d · h:mm a", Locale.US).format(Date()),
            mood = null,
            isSaved = false,
        )
    }

    fun updateWriteTitle(title: String) {
        _writeState.update { it.copy(title = title) }
    }

    fun updateWriteBody(body: String) {
        _writeState.update { it.copy(body = body) }
    }

    fun updateWriteMood(mood: MoodLevel?) {
        _writeState.update { it.copy(mood = mood) }
    }

    fun saveEntry() {
        val draft = _writeState.value
        if (draft.title.isBlank() && draft.body.isBlank()) return
        val newItem = JournalEntryUiItem(
            id = System.currentTimeMillis().toString(),
            title = draft.title.ifBlank { "Untitled entry" },
            excerpt = draft.body,
            timeLabel = SimpleDateFormat("h:mm a", Locale.US).format(Date()),
            dateLabel = SimpleDateFormat("MMMM d", Locale.US).format(Date()),
            mood = draft.mood,
        )
        _listState.update { it.copy(entries = listOf(newItem) + it.entries) }
        _writeState.update { it.copy(isSaved = true) }
    }

    fun startReflection(isMorning: Boolean) {
        val qs = if (isMorning) DefaultMorningPrompts else DefaultEveningPrompts
        _reflectionState.value = ReflectionUiState(
            isMorning = isMorning,
            questions = qs,
            answers = List(qs.size) { "" },
            currentStep = 0,
            mood = null,
            isCompleted = false,
        )
    }

    fun updateReflectionAnswer(answer: String) {
        _reflectionState.update { state ->
            val updated = state.answers.toMutableList()
            if (state.currentStep in updated.indices) {
                updated[state.currentStep] = answer
            }
            state.copy(answers = updated)
        }
    }

    fun setReflectionMood(mood: MoodLevel?) {
        _reflectionState.update { it.copy(mood = mood) }
    }

    fun nextReflectionStep() {
        _reflectionState.update { state ->
            if (state.isLastStep) {
                state.copy(isCompleted = true)
            } else {
                state.copy(currentStep = state.currentStep + 1)
            }
        }
    }

    fun previousReflectionStep() {
        _reflectionState.update { state ->
            if (state.currentStep > 0) {
                state.copy(currentStep = state.currentStep - 1)
            } else {
                state
            }
        }
    }
}
