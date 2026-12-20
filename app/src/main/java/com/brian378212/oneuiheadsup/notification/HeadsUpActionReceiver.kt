package com.brian378212.oneuiheadsup.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.core.app.NotificationManagerCompat
import com.brian378212.oneuiheadsup.model.HeadsUpReminder

class HeadsUpActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val notificationId = intent.getIntExtra(HeadsUpNotificationHelper.EXTRA_NOTIFICATION_ID, 0)
        if (notificationId != 0) {
            NotificationManagerCompat.from(context).cancel(notificationId)
        }

        when (intent.action) {
            HeadsUpNotificationHelper.ACTION_DISMISS -> {
                Toast.makeText(context, "提醒已完成", Toast.LENGTH_SHORT).show()
            }
            HeadsUpNotificationHelper.ACTION_SNOOZE -> {
                val title = intent.getStringExtra(HeadsUpNotificationHelper.EXTRA_TITLE) ?: "Heads-Up"
                val message = intent.getStringExtra(HeadsUpNotificationHelper.EXTRA_MESSAGE) ?: ""
                Toast.makeText(context, "已延後 5 分鐘再提醒", Toast.LENGTH_SHORT).show()
                val appContext = context.applicationContext
                Handler(Looper.getMainLooper()).postDelayed({
                    HeadsUpNotificationHelper.showHeadsUp(
                        appContext,
                        HeadsUpReminder(id = notificationId, title = title, message = message)
                    )
                }, 5 * 60 * 1000L)
            }
        }
    }
}
