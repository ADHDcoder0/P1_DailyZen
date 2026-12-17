package com.example.dailyzen.feature.journal.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyzen.domain.repository.JournalEntryRepository
import com.example.dailyzen.ui.components.MoodLevel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class JournalViewModel internal constructor(
    private val journalEntryRepository: JournalEntryRepository,
    private val clockMillis: () -> Long,
) : ViewModel() {

    @Inject
    constructor(
        journalEntryRepository: JournalEntryRepository,
    ) : this(
        journalEntryRepository = journalEntryRepository,
        clockMillis = { System.currentTimeMillis() },
    )

    private data class ListControls(
        val selectedTab: JournalTab = JournalTab.Entries,
        val isSearching: Boolean = false,
        val searchQuery: String = "",
    )

    private val controls = MutableStateFlow(ListControls())

    private val entriesFlow = controls.flatMapLatest { state ->
        val query = state.searchQuery.trim()
        if (query.isEmpty()) {
            journalEntryRepository.observeAllEntries()
        } else {
            journalEntryRepository.searchEntries(query)
        }
    }

    val listState: StateFlow<JournalListUiState> = combine(
        entriesFlow,
        controls,
    ) { entries, uiControls ->
        val timeFmt = SimpleDateFormat("h:mm a", Locale.US)
        val dateFmt = SimpleDateFormat("MMMM d", Locale.US)
        val headerFmt = SimpleDateFormat("EEEE, MMMM d", Locale.US)

        val filtered = when (uiControls.selectedTab) {
            JournalTab.Ratings -> entries.filter { it.moodRating != null }
            else -> entries
        }

        val uiItems = filtered.map { entry ->
            val timestamp = entry.createdAtMillis.takeIf { it > 0L } ?: clockMillis()
            JournalEntryUiItem(
                id = entry.id.toString(),
                title = entry.title.ifBlank { "Untitled entry" },
                excerpt = entry.body,
                timeLabel = timeFmt.format(Date(timestamp)),
                dateLabel = dateFmt.format(Date(timestamp)),
                mood = entry.moodRating?.let { rating ->
                    MoodLevel.entries.find { it.level == rating }
                },
                imageCount = entry.images.size,
            )
        }

        JournalListUiState(
            isLoading = false,
            errorMessage = null,
            dateLabel = headerFmt.format(Date(clockMillis())),
            selectedTab = uiControls.selectedTab,
            isSearching = uiControls.isSearching,
            searchQuery = uiControls.searchQuery,
            entries = uiItems,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = JournalListUiState(
            dateLabel = SimpleDateFormat("EEEE, MMMM d", Locale.US).format(Date(clockMillis())),
        ),
    )

    fun selectTab(tab: JournalTab) {
        controls.update { it.copy(selectedTab = tab) }
    }

    fun toggleSearch() {
        controls.update {
            val next = !it.isSearching
            it.copy(isSearching = next, searchQuery = if (next) it.searchQuery else "")
        }
    }

    fun updateSearchQuery(query: String) {
        controls.update { it.copy(searchQuery = query) }
    }
}
