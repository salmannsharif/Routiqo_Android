package com.routiqo.app.data.model

import java.util.UUID
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Type of recurrence for a task.
 */
enum class RecurrenceType {
    DAILY,      // Every day
    WEEKLY,     // Same day each week (Mon, Tue, etc.)
    MONTHLY     // Same date each month (1st, 15th, etc.)
}

/**
 * Represents a recurring task/habit that the user wants to track.
 */
data class Task(
    val id: String = UUID.randomUUID().toString(),
    val taskName: String = "",
    val scheduledTime: String = "08:00", // Format: "HH:mm"
    val recurrenceType: RecurrenceType = RecurrenceType.DAILY,
    val startDate: String = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), // Format: "yyyy-MM-dd"
    val endDate: String? = null, // null means no end date
    val reminderEnabled: Boolean = false, // Whether to show notifications
    val active: Boolean = true
) {
    companion object {
        private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        
        /**
         * Check if a task should appear on a given date based on its recurrence.
         */
        fun shouldAppearOnDate(task: Task, date: LocalDate): Boolean {
            // Handle null or empty startDate gracefully (for old data)
            if (task.startDate.isNullOrBlank()) return true
            
            return try {
                val startDate = LocalDate.parse(task.startDate, dateFormatter)
                
                // Check if date is before start date
                if (date.isBefore(startDate)) return false
                
                // Check if date is after end date (if set)
                if (!task.endDate.isNullOrBlank()) {
                    val endDate = LocalDate.parse(task.endDate, dateFormatter)
                    if (date.isAfter(endDate)) return false
                }
                
                // Check recurrence pattern
                when (task.recurrenceType) {
                    RecurrenceType.DAILY -> true
                    RecurrenceType.WEEKLY -> date.dayOfWeek == startDate.dayOfWeek
                    RecurrenceType.MONTHLY -> date.dayOfMonth == startDate.dayOfMonth
                }
            } catch (e: Exception) {
                // If there's any parsing error, show the task
                true
            }
        }
    }
}
