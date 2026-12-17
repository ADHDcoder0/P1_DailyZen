package com.example.dailyzen.core.database.entity

import androidx.room.Embedded
import androidx.room.Relation

data class JournalEntryWithImages(
    @Embedded
    val entry: JournalEntryEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "journal_entry_id"
    )
    val images: List<JournalImageEntity>
)
