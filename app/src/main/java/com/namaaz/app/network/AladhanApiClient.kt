package com.namaaz.app.network

import com.namaaz.app.data.PrayerDay
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object AladhanApiClient {

    fun fetchTimings(lat: Double, lon: Double): PrayerDay? {
        val urlString = "https://api.aladhan.com/v1/timings?latitude=$lat&longitude=$lon&method=1"
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(urlString)
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                return null
            }

            val response = connection.inputStream.bufferedReader().use { it.readText() }
            val jsonObject = JSONObject(response)
            val data = jsonObject.getJSONObject("data")
            val timings = data.getJSONObject("timings")
            val meta = data.getJSONObject("meta")
            val timezoneStr = meta.getString("timezone")

            val zoneId = ZoneId.of(timezoneStr)

            val parseTime = { timeStr: String ->
                // Clean any trailing e.g. " (IST)"
                val cleanTime = timeStr.substringBefore(" ")
                val localTime = java.time.LocalTime.parse(cleanTime, DateTimeFormatter.ofPattern("HH:mm"))
                val zonedDateTime = LocalDate.now(zoneId).atTime(localTime).atZone(zoneId)
                zonedDateTime.toInstant().toEpochMilli()
            }

            PrayerDay(
                dateEpochDay = LocalDate.now().toEpochDay(),
                fajr = parseTime(timings.getString("Fajr")),
                dhuhr = parseTime(timings.getString("Dhuhr")),
                asr = parseTime(timings.getString("Asr")),
                maghrib = parseTime(timings.getString("Maghrib")),
                isha = parseTime(timings.getString("Isha")),
                lat = lat,
                lon = lon
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            connection?.disconnect()
        }
    }
}
