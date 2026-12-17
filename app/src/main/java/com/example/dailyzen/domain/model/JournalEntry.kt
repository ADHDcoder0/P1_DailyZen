package com.example.dailyzen.domain.model

/**
 * A journal entry with optional mood rating, prompt, and attached images.
 */
data class JournalEntry(
    val id: Long = 0L,
    val title: String,
    val body: String,
    val date: String,
    val moodRating: Int? = null,
    val promptUsed: String? = null,
    val images: List<JournalImage> = emptyList(),
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)
