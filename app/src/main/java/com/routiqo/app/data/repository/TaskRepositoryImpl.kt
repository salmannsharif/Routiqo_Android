package com.routiqo.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.routiqo.app.data.model.AppData
import com.routiqo.app.data.model.CompletionStatus
import com.routiqo.app.data.model.RecurrenceType
import com.routiqo.app.data.model.Task
import com.routiqo.app.data.model.TaskDayStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "routiqo_data")

/**
 * Implementation of TaskRepository using DataStore for local persistence.
 */
class TaskRepositoryImpl(
    private val context: Context
) : TaskRepository {

    private val gson = Gson()
    private val dataKey = stringPreferencesKey("app_data")
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    private suspend fun getAppData(): AppData {
        val preferences = context.dataStore.data.first()
        val json = preferences[dataKey] ?: return AppData()
        return try {
            gson.fromJson(json, AppData::class.java) ?: AppData()
        } catch (e: Exception) {
            AppData()
        }
    }

    private suspend fun saveAppData(appData: AppData) {
        val json = gson.toJson(appData)
        context.dataStore.edit { preferences ->
            preferences[dataKey] = json
        }
    }

    override fun getTasks(): Flow<List<Task>> {
        return context.dataStore.data.map { preferences ->
            val json = preferences[dataKey] ?: return@map emptyList()
            try {
                val appData = gson.fromJson(json, AppData::class.java)
                appData?.tasks?.filter { it.active } ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    override fun getDayStatuses(): Flow<List<TaskDayStatus>> {
        return context.dataStore.data.map { preferences ->
            val json = preferences[dataKey] ?: return@map emptyList()
            try {
                val appData = gson.fromJson(json, AppData::class.java)
                appData?.dayStatuses ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    override suspend fun addTask(task: Task) {
        val appData = getAppData()
        val updatedTasks = appData.tasks + task
        saveAppData(appData.copy(tasks = updatedTasks))
    }

    override suspend fun deleteTask(taskId: String) {
        val appData = getAppData()
        val updatedTasks = appData.tasks.map { 
            if (it.id == taskId) it.copy(active = false) else it 
        }
        saveAppData(appData.copy(tasks = updatedTasks))
    }

    override suspend fun updateTask(
        taskId: String, 
        taskName: String, 
        scheduledTime: String,
        recurrenceType: RecurrenceType,
        startDate: String,
        endDate: String?,
        reminderEnabled: Boolean
    ) {
        val appData = getAppData()
        val updatedTasks = appData.tasks.map { task ->
            if (task.id == taskId) {
                task.copy(
                    taskName = taskName, 
                    scheduledTime = scheduledTime,
                    recurrenceType = recurrenceType,
                    startDate = startDate,
                    endDate = endDate,
                    reminderEnabled = reminderEnabled
                )
            } else {
                task
            }
        }
        saveAppData(appData.copy(tasks = updatedTasks))
    }

    override suspend fun toggleTaskStatus(taskId: String, date: String) {
        val appData = getAppData()
        val existingStatus = appData.dayStatuses.find { 
            it.taskId == taskId && it.date == date 
        }

        val newStatus = when (existingStatus?.status) {
            CompletionStatus.PENDING, null -> CompletionStatus.COMPLETED
            CompletionStatus.COMPLETED -> CompletionStatus.PENDING
            CompletionStatus.NOT_COMPLETED -> CompletionStatus.COMPLETED
        }

        val updatedStatuses = if (existingStatus != null) {
            appData.dayStatuses.map {
                if (it.taskId == taskId && it.date == date) {
                    it.copy(status = newStatus)
                } else {
                    it
                }
            }
        } else {
            appData.dayStatuses + TaskDayStatus(taskId, date, newStatus)
        }

        saveAppData(appData.copy(dayStatuses = updatedStatuses))
    }

    override suspend fun getTaskStatus(taskId: String, date: String): CompletionStatus {
        val appData = getAppData()
        return appData.dayStatuses.find { 
            it.taskId == taskId && it.date == date 
        }?.status ?: CompletionStatus.PENDING
    }

    override suspend fun getTasksForDate(date: LocalDate): List<Task> {
        val appData = getAppData()
        return appData.tasks.filter { task ->
            task.active && Task.shouldAppearOnDate(task, date)
        }
    }

    override suspend fun getDailyCompletionPercentage(date: String): Int {
        val localDate = LocalDate.parse(date, dateFormatter)
        val tasksForDate = getTasksForDate(localDate)
        if (tasksForDate.isEmpty()) return 0

        val appData = getAppData()
        val completedCount = appData.dayStatuses.count { status ->
            status.date == date && 
            status.status == CompletionStatus.COMPLETED &&
            tasksForDate.any { it.id == status.taskId }
        }

        return ((completedCount.toFloat() / tasksForDate.size) * 100).toInt()
    }

    override suspend fun getWeeklyCompletionPercentage(weekDates: List<String>): Int {
        if (weekDates.isEmpty()) return 0

        val appData = getAppData()
        var totalPossible = 0
        var completedCount = 0

        weekDates.forEach { dateStr ->
            val localDate = LocalDate.parse(dateStr, dateFormatter)
            val tasksForDate = getTasksForDate(localDate)
            totalPossible += tasksForDate.size
            
            completedCount += appData.dayStatuses.count { status ->
                status.date == dateStr && 
                status.status == CompletionStatus.COMPLETED &&
                tasksForDate.any { it.id == status.taskId }
            }
        }

        if (totalPossible == 0) return 0
        return ((completedCount.toFloat() / totalPossible) * 100).toInt()
    }
}
