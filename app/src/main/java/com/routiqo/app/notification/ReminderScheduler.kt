package com.routiqo.app.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.routiqo.app.data.model.Task
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Handles scheduling and canceling reminder alarms for tasks.
 */
object ReminderScheduler {
    
    private const val ACTION_REMINDER = "com.routiqo.app.REMINDER"
    private const val EXTRA_TASK_ID = "task_id"
    private const val EXTRA_TASK_NAME = "task_name"
    private const val EXTRA_SCHEDULED_TIME = "scheduled_time"
    
    /**
     * Schedule a reminder for tomorrow at the task's scheduled time.
     * This schedules a repeating daily alarm.
     */
    fun scheduleReminder(context: Context, task: Task) {
        if (!task.reminderEnabled) return
        
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = createReminderIntent(context, task)
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            task.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Parse scheduled time
        val timeParts = task.scheduledTime.split(":")
        val hour = timeParts.getOrNull(0)?.toIntOrNull() ?: 8
        val minute = timeParts.getOrNull(1)?.toIntOrNull() ?: 0
        
        // Calculate next alarm time
        val now = LocalDateTime.now()
        var alarmTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(hour, minute))
        
        // If the time has passed today, schedule for tomorrow
        if (alarmTime.isBefore(now)) {
            alarmTime = alarmTime.plusDays(1)
        }
        
        val triggerTimeMillis = alarmTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        
        // Schedule the alarm
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTimeMillis,
                        pendingIntent
                    )
                } else {
                    // Fall back to inexact alarm
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTimeMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTimeMillis,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            // Exact alarm permission not granted, use inexact
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTimeMillis,
                pendingIntent
            )
        }
    }
    
    /**
     * Cancel a scheduled reminder for a task.
     */
    fun cancelReminder(context: Context, taskId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_REMINDER
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        alarmManager.cancel(pendingIntent)
    }
    
    private fun createReminderIntent(context: Context, task: Task): Intent {
        return Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_REMINDER
            putExtra(EXTRA_TASK_ID, task.id)
            putExtra(EXTRA_TASK_NAME, task.taskName)
            putExtra(EXTRA_SCHEDULED_TIME, task.scheduledTime)
        }
    }
}
