package com.routiqo.app.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.routiqo.app.MainActivity
import com.routiqo.app.R

/**
 * Helper class for creating and managing notifications.
 */
object NotificationHelper {
    
    const val CHANNEL_ID = "routiqo_reminders"
    const val CHANNEL_NAME = "Habit Reminders"
    const val CHANNEL_DESCRIPTION = "Notifications for your daily habit reminders"
    
    /**
     * Create notification channel (required for Android 8.0+)
     */
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                enableLights(true)
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    /**
     * Show a reminder notification for a task.
     */
    fun showReminderNotification(
        context: Context,
        taskId: String,
        taskName: String,
        scheduledTime: String
    ) {
        // Create intent to open app when notification is tapped
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("taskId", taskId)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            taskId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Build the notification
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("⏰ Time for: $taskName")
            .setContentText("Scheduled for $scheduledTime - Don't forget your habit!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setVibrate(longArrayOf(0, 250, 250, 250))
            .build()
        
        // Show notification
        try {
            NotificationManagerCompat.from(context).notify(taskId.hashCode(), notification)
        } catch (e: SecurityException) {
            // Permission not granted, ignore
            e.printStackTrace()
        }
    }
    
    /**
     * Cancel a specific reminder notification.
     */
    fun cancelNotification(context: Context, taskId: String) {
        NotificationManagerCompat.from(context).cancel(taskId.hashCode())
    }
}
