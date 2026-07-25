package com.namaaz.app.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject

class PrayerTimesPrefs(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("prayer_times_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_PRAYER_DAY_JSON = "prayer_day_json"
        private const val KEY_LAST_LAT = "last_lat"
        private const val KEY_LAST_LON = "last_lon"
    }

    fun save(prayerDay: PrayerDay) {
        val json = JSONObject().apply {
            put("dateEpochDay", prayerDay.dateEpochDay)
            put("fajr", prayerDay.fajr)
            put("dhuhr", prayerDay.dhuhr)
            put("asr", prayerDay.asr)
            put("maghrib", prayerDay.maghrib)
            put("isha", prayerDay.isha)
            put("lat", prayerDay.lat)
            put("lon", prayerDay.lon)
        }
        prefs.edit().putString(KEY_PRAYER_DAY_JSON, json.toString()).apply()
        saveLastLocation(prayerDay.lat, prayerDay.lon)
    }

    fun load(): PrayerDay? {
        val jsonStr = prefs.getString(KEY_PRAYER_DAY_JSON, null) ?: return null
        return try {
            val json = JSONObject(jsonStr)
            PrayerDay(
                dateEpochDay = json.getLong("dateEpochDay"),
                fajr = json.getLong("fajr"),
                dhuhr = json.getLong("dhuhr"),
                asr = json.getLong("asr"),
                maghrib = json.getLong("maghrib"),
                isha = json.getLong("isha"),
                lat = json.getDouble("lat"),
                lon = json.getDouble("lon")
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun isValidForToday(todayEpochDay: Long): Boolean {
        val day = load() ?: return false
        return day.dateEpochDay == todayEpochDay
    }

    fun saveLastLocation(lat: Double, lon: Double) {
        prefs.edit()
            .putFloat(KEY_LAST_LAT, lat.toFloat())
            .putFloat(KEY_LAST_LON, lon.toFloat())
            .apply()
    }

    fun loadLastLocation(): Pair<Double, Double>? {
        if (!prefs.contains(KEY_LAST_LAT) || !prefs.contains(KEY_LAST_LON)) return null
        return Pair(
            prefs.getFloat(KEY_LAST_LAT, 0f).toDouble(),
            prefs.getFloat(KEY_LAST_LON, 0f).toDouble()
        )
    }
}
