package com.namaaz.app.scheduling

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.namaaz.app.data.PrayerTimesPrefs
import java.time.LocalDate

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = PrayerTimesPrefs(context)
            val todayEpochDay = LocalDate.now().toEpochDay()
            
            if (prefs.isValidForToday(todayEpochDay)) {
                val day = prefs.load()
                if (day != null) {
                    PrayerScheduler.scheduleTodayRemaining(context, day)
                    PrayerScheduler.enqueueNextNightlyFetch(context)
                }
            } else {
                // Stale or missing data, fetch immediately
                val workRequest = OneTimeWorkRequestBuilder<PrayerFetchWorker>().build()
                WorkManager.getInstance(context).enqueueUniqueWork(
                    "NightlyPrayerFetch",
                    ExistingWorkPolicy.REPLACE,
                    workRequest
                )
            }
        }
    }
}
