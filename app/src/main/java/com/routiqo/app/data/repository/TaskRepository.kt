package com.routiqo.app.data.repository

import com.routiqo.app.data.model.AppData
import com.routiqo.app.data.model.CompletionStatus
import com.routiqo.app.data.model.RecurrenceType
import com.routiqo.app.data.model.Task
import com.routiqo.app.data.model.TaskDayStatus
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Repository interface for managing tasks and their daily statuses.
 */
interface TaskRepository {
    /**
     * Get all tasks as a Flow.
     */
    fun getTasks(): Flow<List<Task>>

    /**
     * Get all day statuses as a Flow.
     */
    fun getDayStatuses(): Flow<List<TaskDayStatus>>

    /**
     * Add a new task.
     */
    suspend fun addTask(task: Task)

    /**
     * Delete a task by ID.
     */
    suspend fun deleteTask(taskId: String)

    /**
     * Update an existing task with all fields.
     */
    suspend fun updateTask(
        taskId: String, 
        taskName: String, 
        scheduledTime: String,
        recurrenceType: RecurrenceType,
        startDate: String,
        endDate: String?,
        reminderEnabled: Boolean
    )

    /**
     * Toggle the status of a task for a specific date.
     */
    suspend fun toggleTaskStatus(taskId: String, date: String)

    /**
     * Get the status for a specific task and date.
     */
    suspend fun getTaskStatus(taskId: String, date: String): CompletionStatus

    /**
     * Calculate daily completion percentage for a given date.
     * Only counts tasks that should appear on that date.
     */
    suspend fun getDailyCompletionPercentage(date: String): Int

    /**
     * Calculate weekly completion percentage for a week containing the given date.
     * Only counts tasks that should appear on each date.
     */
    suspend fun getWeeklyCompletionPercentage(weekDates: List<String>): Int

    /**
     * Get tasks that should appear on a specific date based on their recurrence.
     */
    suspend fun getTasksForDate(date: LocalDate): List<Task>
}
