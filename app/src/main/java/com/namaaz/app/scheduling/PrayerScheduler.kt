package com.namaaz.app.scheduling

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.BackoffPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import com.namaaz.app.data.PrayerDay
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

object PrayerScheduler {

    fun scheduleTodayRemaining(context: Context, prayerDay: PrayerDay) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()

        val prayers = listOf(
            "Fajr" to prayerDay.fajr,
            "Dhuhr" to prayerDay.dhuhr,
            "Asr" to prayerDay.asr,
            "Maghrib" to prayerDay.maghrib,
            "Isha" to prayerDay.isha
        )

        val canScheduleExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        prayers.forEachIndexed { index, (name, time) ->
            if (time > now) {
                val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                    putExtra("prayer_name", name)
                    putExtra("notification_id", index)
                }
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    index,
                    intent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )

                try {
                    if (canScheduleExact) {
                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pendingIntent)
                    } else {
                        alarmManager.set(AlarmManager.RTC_WAKEUP, time, pendingIntent)
                    }
                } catch (e: SecurityException) {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, time, pendingIntent)
                }
            }
        }
    }

    fun enqueueNextNightlyFetch(context: Context) {
        val now = LocalDateTime.now()
        val nextMidnight = LocalDate.now().plusDays(1).atTime(LocalTime.MIDNIGHT).plusMinutes(5)
        val delay = Duration.between(now, nextMidnight).toMillis()

        val workRequest = OneTimeWorkRequestBuilder<PrayerFetchWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS
            )
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "NightlyPrayerFetch",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }
}
