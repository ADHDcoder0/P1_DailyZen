package com.example.dailyzen.domain.model

enum class FocusMode {
    FOCUS,
    SHORT_BREAK,
    LONG_BREAK
}

enum class FocusSessionStatus {
    COMPLETED,
    INTERRUPTED,
    CANCELLED
}

/**
 * Independent persisted record of a Pomodoro / focus or break session.
 */
data class FocusSession(
    val id: Long = 0L,
    val tagId: Long? = null,
    val tagName: String,
    val mode: FocusMode = FocusMode.FOCUS,
    val plannedDurationSeconds: Int,
    val actualDurationSeconds: Int,
    val status: FocusSessionStatus,
    val date: String,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    val completionMood: Int? = null,
    val note: String? = null
)
