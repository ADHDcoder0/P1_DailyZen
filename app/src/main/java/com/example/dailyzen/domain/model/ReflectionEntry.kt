package com.example.dailyzen.domain.model

enum class ReflectionType {
    MORNING,
    EVENING
}

data class ReflectionPromptAnswer(
    val prompt: String,
    val answer: String
)

/**
 * A Morning preparation or Evening reflection entry for a specific calendar [date] (`YYYY-MM-DD`).
 */
data class ReflectionEntry(
    val id: Long = 0L,
    val type: ReflectionType,
    val date: String,
    val answers: List<ReflectionPromptAnswer> = emptyList(),
    val moodRating: Int? = null,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)
