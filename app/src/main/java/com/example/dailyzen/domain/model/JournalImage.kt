package com.example.dailyzen.domain.model

/**
 * An image attachment associated with a [JournalEntry].
 */
data class JournalImage(
    val id: Long = 0L,
    val journalEntryId: Long,
    val uri: String,
    val caption: String? = null,
    val sortOrder: Int = 0,
    val createdAtMillis: Long = 0L
)
