package com.routiqo.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.routiqo.app.data.repository.TaskRepositoryImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver that triggers on device boot to reschedule all reminders.
 */
class BootReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Create notification channel
            NotificationHelper.createNotificationChannel(context)
            
            // Reschedule all active reminders
            rescheduleAllReminders(context)
        }
    }
    
    private fun rescheduleAllReminders(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = TaskRepositoryImpl(context)
                val tasks = repository.getTasks().first()
                
                tasks.filter { it.reminderEnabled && it.active }.forEach { task ->
                    ReminderScheduler.scheduleReminder(context, task)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
