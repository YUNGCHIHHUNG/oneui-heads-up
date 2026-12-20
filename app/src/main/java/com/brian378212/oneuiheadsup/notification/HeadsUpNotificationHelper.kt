package com.brian378212.oneuiheadsup.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.brian378212.oneuiheadsup.MainActivity
import com.brian378212.oneuiheadsup.R
import com.brian378212.oneuiheadsup.model.HeadsUpReminder

object HeadsUpNotificationHelper {
    const val CHANNEL_ID = "oneui_heads_up_high"
    const val ACTION_DISMISS = "com.brian378212.oneuiheadsup.ACTION_DISMISS"
    const val ACTION_SNOOZE = "com.brian378212.oneuiheadsup.ACTION_SNOOZE"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_MESSAGE = "extra_message"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "One UI Heads-Up Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "High-priority heads-up banner alerts"
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showHeadsUp(context: Context, reminder: HeadsUpReminder): Boolean {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return false

        val contentIntent = PendingIntent.getActivity(
            context,
            reminder.id,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val doneIntent = PendingIntent.getBroadcast(
            context,
            reminder.id * 10 + 1,
            Intent(context, HeadsUpActionReceiver::class.java).apply {
                action = ACTION_DISMISS
                putExtra(EXTRA_NOTIFICATION_ID, reminder.id)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = PendingIntent.getBroadcast(
            context,
            reminder.id * 10 + 2,
            Intent(context, HeadsUpActionReceiver::class.java).apply {
                action = ACTION_SNOOZE
                putExtra(EXTRA_NOTIFICATION_ID, reminder.id)
                putExtra(EXTRA_TITLE, reminder.title)
                putExtra(EXTRA_MESSAGE, reminder.message)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_heads_up)
            .setContentTitle(reminder.title)
            .setContentText(reminder.message.ifBlank { "Heads-up reminder" })
            .setStyle(NotificationCompat.BigTextStyle().bigText(reminder.message.ifBlank { "Heads-up reminder" }))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .addAction(0, "延後 5 分鐘", snoozeIntent)
            .addAction(0, "完成", doneIntent)
            .build()

        NotificationManagerCompat.from(context).notify(reminder.id, notification)
        return true
    }
}
