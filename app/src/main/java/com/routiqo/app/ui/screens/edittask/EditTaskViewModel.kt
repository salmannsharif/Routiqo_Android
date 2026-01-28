package com.routiqo.app.ui.screens.edittask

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
 * UI state for the edit task screen.
 */
data class EditTaskState(
    val taskId: String = "",
    val taskName: String = "",
    val scheduledTime: String = "08:00",
    val recurrenceType: RecurrenceType = RecurrenceType.DAILY,
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate? = null,
    val hasEndDate: Boolean = false,
    val reminderEnabled: Boolean = false,
    val isValid: Boolean = false,
    val isSaving: Boolean = false,
    val savedSuccessfully: Boolean = false
)

/**
 * ViewModel for the edit task screen.
 */
class EditTaskViewModel(
    private val repository: TaskRepository,
    private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(EditTaskState())
    val state: StateFlow<EditTaskState> = _state.asStateFlow()
    
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun loadTask(task: Task) {
        val startDate = try {
            LocalDate.parse(task.startDate, dateFormatter)
        } catch (e: Exception) {
            LocalDate.now()
        }
        val endDate = task.endDate?.let { 
            try {
                LocalDate.parse(it, dateFormatter)
            } catch (e: Exception) {
                null
            }
        }
        
        _state.value = EditTaskState(
            taskId = task.id,
            taskName = task.taskName,
            scheduledTime = task.scheduledTime,
            recurrenceType = task.recurrenceType,
            startDate = startDate,
            endDate = endDate,
            hasEndDate = task.endDate != null,
            reminderEnabled = task.reminderEnabled,
            isValid = task.taskName.isNotBlank()
        )
    }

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
            
            val taskId = _state.value.taskId
            val reminderEnabled = _state.value.reminderEnabled
            
            repository.updateTask(
                taskId = taskId,
                taskName = _state.value.taskName.trim(),
                scheduledTime = _state.value.scheduledTime,
                recurrenceType = _state.value.recurrenceType,
                startDate = _state.value.startDate.format(dateFormatter),
                endDate = if (_state.value.hasEndDate) {
                    _state.value.endDate?.format(dateFormatter)
                } else null,
                reminderEnabled = reminderEnabled
            )
            
            // Update reminder scheduling
            if (reminderEnabled) {
                val task = Task(
                    id = taskId,
                    taskName = _state.value.taskName.trim(),
                    scheduledTime = _state.value.scheduledTime,
                    recurrenceType = _state.value.recurrenceType,
                    startDate = _state.value.startDate.format(dateFormatter),
                    endDate = if (_state.value.hasEndDate) {
                        _state.value.endDate?.format(dateFormatter)
                    } else null,
                    reminderEnabled = true
                )
                ReminderScheduler.scheduleReminder(context, task)
            } else {
                ReminderScheduler.cancelReminder(context, taskId)
            }
            
            _state.value = _state.value.copy(
                isSaving = false,
                savedSuccessfully = true
            )
        }
    }

    fun resetState() {
        _state.value = EditTaskState()
    }

    class Factory(
        private val repository: TaskRepository,
        private val context: Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EditTaskViewModel(repository, context) as T
        }
    }
}
