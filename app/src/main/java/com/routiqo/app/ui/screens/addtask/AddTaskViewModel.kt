package com.routiqo.app.ui.screens.addtask

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.routiqo.app.data.model.RecurrenceType
import com.routiqo.app.data.model.Task
import com.routiqo.app.data.repository.TaskRepository
import com.routiqo.app.notification.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * UI state for the add task screen.
 */
data class AddTaskState(
    val taskName: String = "",
    val scheduledTime: String = "08:00",
    val recurrenceType: RecurrenceType = RecurrenceType.DAILY,
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate? = null,
    val hasEndDate: Boolean = false,
    val reminderEnabled: Boolean = true, // Default to on for new tasks
    val isValid: Boolean = false,
    val isSaving: Boolean = false,
    val savedSuccessfully: Boolean = false,
    val savedTask: Task? = null // Reference to saved task for scheduling
)

/**
 * ViewModel for the add task screen.
 */
class AddTaskViewModel(
    private val repository: TaskRepository,
    private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(AddTaskState())
    val state: StateFlow<AddTaskState> = _state.asStateFlow()
    
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun updateTaskName(name: String) {
        _state.value = _state.value.copy(
            taskName = name,
            isValid = name.isNotBlank()
        )
    }

    fun updateScheduledTime(hour: Int, minute: Int) {
        val timeString = String.format("%02d:%02d", hour, minute)
        _state.value = _state.value.copy(scheduledTime = timeString)
    }

    fun updateRecurrenceType(type: RecurrenceType) {
        _state.value = _state.value.copy(recurrenceType = type)
    }

    fun updateStartDate(date: LocalDate) {
        _state.value = _state.value.copy(startDate = date)
    }

    fun updateEndDate(date: LocalDate?) {
        _state.value = _state.value.copy(endDate = date)
    }

    fun toggleHasEndDate(hasEndDate: Boolean) {
        _state.value = _state.value.copy(
            hasEndDate = hasEndDate,
            endDate = if (hasEndDate) _state.value.startDate.plusMonths(1) else null
        )
    }

    fun toggleReminder(enabled: Boolean) {
        _state.value = _state.value.copy(reminderEnabled = enabled)
    }

    fun saveTask() {
        if (!_state.value.isValid) return

        viewModelScope.launch {
            _state.value = _state.value.copy(isSaving = true)
            
            val task = Task(
                taskName = _state.value.taskName.trim(),
                scheduledTime = _state.value.scheduledTime,
                recurrenceType = _state.value.recurrenceType,
                startDate = _state.value.startDate.format(dateFormatter),
                endDate = if (_state.value.hasEndDate) {
                    _state.value.endDate?.format(dateFormatter)
                } else null,
                reminderEnabled = _state.value.reminderEnabled
            )
            
            repository.addTask(task)
            
            // Schedule reminder if enabled
            if (task.reminderEnabled) {
                ReminderScheduler.scheduleReminder(context, task)
            }
            
            _state.value = _state.value.copy(
                isSaving = false,
                savedSuccessfully = true,
                savedTask = task
            )
        }
    }

    fun resetState() {
        _state.value = AddTaskState()
    }

    class Factory(
        private val repository: TaskRepository,
        private val context: Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AddTaskViewModel(repository, context) as T
        }
    }
}
