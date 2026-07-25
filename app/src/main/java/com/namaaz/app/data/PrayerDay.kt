package com.namaaz.app.data

data class PrayerDay(
    val dateEpochDay: Long,
    val fajr: Long,
    val dhuhr: Long,
    val asr: Long,
    val maghrib: Long,
    val isha: Long,
    val lat: Double,
    val lon: Double
)
