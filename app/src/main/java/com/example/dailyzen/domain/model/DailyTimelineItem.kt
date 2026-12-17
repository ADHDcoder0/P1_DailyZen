package com.example.dailyzen.domain.model

enum class TimelineItemKind {
    HABIT_COMPLETION,
    FOCUS_SESSION,
    MOOD_RECORD,
    JOURNAL_ENTRY,
    REFLECTION_ENTRY,
    TODO_COMPLETION
}

/**
 * Unified read-only timeline projection assembled dynamically from separate domain tables.
 */
data class DailyTimelineItem(
    val stableId: String,
    val sourceId: Long,
    val kind: TimelineItemKind,
    val date: String,
    val timestampMillis: Long,
    val title: String,
    val subtitle: String? = null,
    val durationMinutes: Int? = null,
    val moodRating: Int? = null
)
