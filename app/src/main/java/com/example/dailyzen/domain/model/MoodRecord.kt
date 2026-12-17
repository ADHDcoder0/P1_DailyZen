package com.example.dailyzen.domain.model

enum class MoodPeriod {
    MORNING,
    EVENING,
    GENERAL
}

/**
 * Timestamped 1..5 mood check-in (1 = Terrible .. 5 = Great).
 */
data class MoodRecord(
    val id: Long = 0L,
    val rating: Int,
    val period: MoodPeriod = MoodPeriod.GENERAL,
    val date: String,
    val recordedAtMillis: Long,
    val note: String? = null
) {
    companion object {
        const val MIN_RATING = 1
        const val MAX_RATING = 5
    }
}
