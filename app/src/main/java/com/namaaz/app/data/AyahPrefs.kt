package com.namaaz.app.data

import android.content.Context
import android.content.SharedPreferences
import java.time.LocalDate

class AyahPrefs(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("ayah_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_LAST_FETCH_DAY = "last_fetch_day"
        private const val KEY_TODAY_AYAH = "today_ayah"
        private const val KEY_USED_AYAHS = "used_ayahs"
        const val MAX_AYAH = 6236
    }

    fun getDailyAyah(): Int {
        val today = LocalDate.now().toEpochDay()
        val lastFetchDay = prefs.getLong(KEY_LAST_FETCH_DAY, 0)
        
        if (lastFetchDay == today) {
            val ayah = prefs.getInt(KEY_TODAY_AYAH, -1)
            if (ayah != -1) return ayah
        }
        
        // Generate new random ayah
        return generateNewDailyAyah(today)
    }

    private fun generateNewDailyAyah(today: Long): Int {
        val usedString = prefs.getString(KEY_USED_AYAHS, "") ?: ""
        var usedList = usedString.split(",").filter { it.isNotEmpty() }.map { it.toInt() }.toMutableList()

        if (usedList.size >= MAX_AYAH) {
            usedList.clear()
        }

        var newAyah: Int
        do {
            newAyah = (1..MAX_AYAH).random()
        } while (usedList.contains(newAyah))

        usedList.add(newAyah)
        val newUsedString = usedList.joinToString(",")

        prefs.edit()
            .putLong(KEY_LAST_FETCH_DAY, today)
            .putInt(KEY_TODAY_AYAH, newAyah)
            .putString(KEY_USED_AYAHS, newUsedString)
            .apply()

        return newAyah
    }
}
