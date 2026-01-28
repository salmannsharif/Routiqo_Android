package com.routiqo.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.routiqo.app.data.model.Task
import com.routiqo.app.data.repository.TaskRepositoryImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * BroadcastReceiver that triggers when a reminder alarm fires.
 */
class ReminderReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getStringExtra("task_id") ?: return
        val taskName = intent.getStringExtra("task_name") ?: "Habit Reminder"
        val scheduledTime = intent.getStringExtra("scheduled_time") ?: ""
        
        // Create notification channel if needed
        NotificationHelper.createNotificationChannel(context)
        
        // Show the notification
        NotificationHelper.showReminderNotification(
            context = context,
            taskId = taskId,
            taskName = taskName,
            scheduledTime = scheduledTime
        )
        
        // Reschedule for tomorrow (daily reminder)
        rescheduleForTomorrow(context, taskId)
    }
    
    private fun rescheduleForTomorrow(context: Context, taskId: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = TaskRepositoryImpl(context)
                val tasks = repository.getTasks().first()
                val task = tasks.find { it.id == taskId }
                
                if (task != null && task.reminderEnabled && task.active) {
                    // Check if task should still appear (respecting end date)
                    if (Task.shouldAppearOnDate(task, LocalDate.now().plusDays(1))) {
                        ReminderScheduler.scheduleReminder(context, task)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
