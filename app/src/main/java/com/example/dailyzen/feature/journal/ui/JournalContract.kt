package com.example.dailyzen.feature.journal.ui

import androidx.compose.runtime.Immutable
import com.example.dailyzen.ui.components.MoodLevel

enum class JournalTab(val label: String) {
    Entries("Entries"),
    Timeline("Timeline"),
    Ratings("Ratings"),
}

@Immutable
data class JournalEntryUiItem(
    val id: String,
    val title: String,
    val excerpt: String,
    val timeLabel: String,
    val dateLabel: String,
    val mood: MoodLevel? = null,
    val imageCount: Int = 0,
)

@Immutable
data class JournalListUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val dateLabel: String = "",
    val selectedTab: JournalTab = JournalTab.Entries,
    val isSearching: Boolean = false,
    val searchQuery: String = "",
    val entries: List<JournalEntryUiItem> = emptyList(),
)

@Immutable
data class WriteJournalUiState(
    val entryId: Long = 0L,
    val title: String = "",
    val body: String = "",
    val dateTimeLabel: String = "",
    val mood: MoodLevel? = null,
    val imageUris: List<String> = emptyList(),
    val isSaved: Boolean = false,
)

val DefaultMorningPrompts = listOf(
    "What is the most important thing today?",
    "What do I want to accomplish?",
    "What am I grateful for?",
    "How am I feeling right now?",
    "What might distract me today?",
)

val DefaultEveningPrompts = listOf(
    "What went well today?",
    "What could have gone better?",
    "What did I learn?",
    "Did I achieve my priorities?",
    "How am I feeling now?",
)

@Immutable
data class ReflectionUiState(
    val isMorning: Boolean = true,
    val questions: List<String> = DefaultMorningPrompts,
    val answers: List<String> = List(DefaultMorningPrompts.size) { "" },
    val currentStep: Int = 0,
    val mood: MoodLevel? = null,
    val isCompleted: Boolean = false,
) {
    val title: String get() = if (isMorning) "Morning preparation" else "Evening reflection"
    val totalSteps: Int get() = questions.size.coerceAtLeast(1)
    val currentQuestion: String get() = questions.getOrElse(currentStep) { "" }
    val currentAnswer: String get() = answers.getOrElse(currentStep) { "" }
    val isLastStep: Boolean get() = currentStep >= totalSteps - 1
}
