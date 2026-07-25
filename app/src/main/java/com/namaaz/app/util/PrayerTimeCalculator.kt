package com.namaaz.app.util

import com.namaaz.app.data.PrayerDay

object PrayerTimeCalculator {

    fun getCurrentPrayerIndex(prayerDay: PrayerDay, currentTimeMillis: Long = System.currentTimeMillis()): Int {
        val times = listOf(
            prayerDay.fajr,
            prayerDay.dhuhr,
            prayerDay.asr,
            prayerDay.maghrib,
            prayerDay.isha
        )

        // Find the latest prayer time that is <= now
        for (i in times.indices.reversed()) {
            if (currentTimeMillis >= times[i]) {
                return i
            }
        }
        
        // If current time is before Fajr, the "current" prayer is still Isha from yesterday (index 4)
        return 4
    }
}
