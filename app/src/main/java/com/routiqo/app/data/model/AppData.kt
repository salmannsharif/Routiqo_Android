package com.routiqo.app.data.model

/**
 * Container class for storing all app data as JSON.
 */
data class AppData(
    val tasks: List<Task> = emptyList(),
    val dayStatuses: List<TaskDayStatus> = emptyList()
)
