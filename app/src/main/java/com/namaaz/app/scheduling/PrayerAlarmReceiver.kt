package com.namaaz.app.scheduling

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.namaaz.app.notification.NotificationHelper

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("prayer_name") ?: return
        val notificationId = intent.getIntExtra("notification_id", -1)
        if (notificationId != -1) {
            NotificationHelper.showPrayerNotification(context, prayerName, notificationId)
        }
    }
}
