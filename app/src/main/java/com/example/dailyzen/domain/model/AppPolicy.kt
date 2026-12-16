package com.example.dailyzen.domain.model

enum class BlockScheduleType {
    FOCUS_ONLY,
    DAILY_WINDOW
}

/**
 * Best-effort app blocklist policy entry, optionally scoped to a [FocusTag] via [tagId].
 * Note: Consumer-device app blocking is best-effort only and cannot guarantee system-level enforcement.
 */
data class AppPolicy(
    val id: Long = 0L,
    val packageName: String,
    val appLabel: String,
    val tagId: Long? = null,
    val isBlocked: Boolean = true,
    val scheduleType: BlockScheduleType = BlockScheduleType.FOCUS_ONLY,
    val windowStartTime: String? = null,
    val windowEndTime: String? = null,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)
