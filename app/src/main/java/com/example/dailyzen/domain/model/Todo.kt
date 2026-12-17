package com.example.dailyzen.domain.model

enum class TodoPriority {
    LOW,
    NORMAL,
    HIGH
}

/**
 * A to-do task with optional due date (`YYYY-MM-DD`) and completion timestamp.
 */
data class Todo(
    val id: Long = 0L,
    val title: String,
    val note: String? = null,
    val priority: TodoPriority = TodoPriority.NORMAL,
    val dueDate: String? = null,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)
