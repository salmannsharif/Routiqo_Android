package com.routiqo.app.data.model

/**
 * Represents the completion status of a task for a specific day.
 */
enum class CompletionStatus {
    PENDING,
    COMPLETED,
    NOT_COMPLETED
}

/**
 * Represents the status of a task for a specific date.
 */
data class TaskDayStatus(
    val taskId: String,
    val date: String, // Format: "yyyy-MM-dd"
    val status: CompletionStatus = CompletionStatus.PENDING
)
