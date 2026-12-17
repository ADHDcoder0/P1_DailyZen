package com.example.dailyzen.domain.model

/**
 * Category tag attached to focus sessions and optional per-tag app blocklists.
 */
data class FocusTag(
    val id: Long = 0L,
    val name: String,
    val colorToken: String = "focus",
    val isDefault: Boolean = false,
    val lastUsedAtMillis: Long = 0L,
    val createdAtMillis: Long = 0L
) {
    companion object {
        val DEFAULT_TAG_NAMES: List<String> = listOf(
            "Studying",
            "Development",
            "Reading",
            "Writing",
            "Personal work"
        )
    }
}
