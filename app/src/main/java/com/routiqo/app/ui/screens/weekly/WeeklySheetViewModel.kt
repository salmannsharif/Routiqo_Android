package com.routiqo.app.ui.screens.weekly

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.routiqo.app.data.model.CompletionStatus
import com.routiqo.app.data.model.Task
import com.routiqo.app.data.repository.TaskRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

/**
 * UI state for the weekly sheet screen.
 */
data class WeeklySheetState(
    val tasks: List<Task> = emptyList(),
    val dayStatuses: Map<String, Map<String, CompletionStatus>> = emptyMap(), // taskId -> (date -> status)
    val weekDates: List<LocalDate> = emptyList(),
    val dayLabels: List<String> = listOf("M", "T", "W", "T", "F", "S", "S"),
    val dailyCompletion: Int = 0,
    val weeklyCompletion: Int = 0,
    val isLoading: Boolean = true,
    val weekOffset: Int = 0 // 0 = current week, -1 = last week, +1 = next week
)

/**
 * ViewModel for the weekly sheet screen.
 */
class WeeklySheetViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    
    private val _weekOffset = MutableStateFlow(0)
    private val _state = MutableStateFlow(WeeklySheetState())
    val state: StateFlow<WeeklySheetState> = _state.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            // Listen to week offset changes and update accordingly
            _weekOffset.flatMapLatest { offset ->
                // Calculate week dates based on offset
                val today = LocalDate.now()
                val currentMonday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val targetMonday = currentMonday.plusWeeks(offset.toLong())
                val weekDates = (0..6).map { targetMonday.plusDays(it.toLong()) }
                val weekDateStrings = weekDates.map { it.format(dateFormatter) }

                // Combine tasks and day statuses
                combine(
                    repository.getTasks(),
                    repository.getDayStatuses()
                ) { allTasks, statuses ->
                    // Filter tasks that should appear this week
                    val tasksForWeek = allTasks.filter { task ->
                        weekDates.any { date -> Task.shouldAppearOnDate(task, date) }
                    }

                    // Build status map: taskId -> (date -> status)
                    val statusMap = mutableMapOf<String, MutableMap<String, CompletionStatus>>()
                    statuses.forEach { dayStatus ->
                        val taskStatuses = statusMap.getOrPut(dayStatus.taskId) { mutableMapOf() }
                        taskStatuses[dayStatus.date] = dayStatus.status
                    }

                    // Calculate analytics for this specific week
                    val todayStr = today.format(dateFormatter)
                    val dailyCompletion = repository.getDailyCompletionPercentage(todayStr)
                    val weeklyCompletion = repository.getWeeklyCompletionPercentage(weekDateStrings)

                    WeeklySheetState(
                        tasks = tasksForWeek,
                        dayStatuses = statusMap,
                        weekDates = weekDates,
                        dailyCompletion = dailyCompletion,
                        weeklyCompletion = weeklyCompletion,
                        isLoading = false,
                        weekOffset = offset
                    )
                }
            }.collect { newState ->
                _state.value = newState
            }
        }
    }

    fun navigateToPreviousWeek() {
        _weekOffset.value = _weekOffset.value - 1
    }

    fun navigateToNextWeek() {
        _weekOffset.value = _weekOffset.value + 1
    }

    fun navigateToCurrentWeek() {
        _weekOffset.value = 0
    }

    fun toggleTaskStatus(taskId: String, dayIndex: Int) {
        viewModelScope.launch {
            val date = _state.value.weekDates[dayIndex].format(dateFormatter)
            repository.toggleTaskStatus(taskId, date)
        }
    }

    fun getStatusForTaskDay(taskId: String, dayIndex: Int): CompletionStatus {
        val date = _state.value.weekDates.getOrNull(dayIndex)?.format(dateFormatter) ?: return CompletionStatus.PENDING
        return _state.value.dayStatuses[taskId]?.get(date) ?: CompletionStatus.PENDING
    }

    /**
     * Check if a task should be shown for a specific day in the current week.
     */
    fun shouldShowTaskForDay(task: Task, dayIndex: Int): Boolean {
        val date = _state.value.weekDates.getOrNull(dayIndex) ?: return false
        return Task.shouldAppearOnDate(task, date)
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    class Factory(private val repository: TaskRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WeeklySheetViewModel(repository) as T
        }
    }
}
