package com.namaaz.app.data

object RakaatData {
    val COUNTS: Map<String, Int> = mapOf(
        "Fajr" to 4, // 2 Sunnah, 2 Fard
        "Dhuhr" to 12, // 4 Sunnah, 4 Fard, 2 Sunnah, 2 Nafl
        "Asr" to 8, // 4 Sunnah, 4 Fard
        "Maghrib" to 7, // 3 Fard, 2 Sunnah, 2 Nafl
        "Isha" to 17 // 4 Sunnah, 4 Fard, 2 Sunnah, 2 Nafl, 3 Witr, 2 Nafl
    )

    val DETAILS: Map<String, List<String>> = mapOf(
        "Fajr" to listOf("2 Rakaat Sunnah", "2 Rakaat Fard"),
        "Dhuhr" to listOf("4 Rakaat Sunnah", "4 Rakaat Fard", "2 Rakaat Sunnah", "2 Rakaat Nafl"),
        "Asr" to listOf("4 Rakaat Sunnah", "4 Rakaat Fard"),
        "Maghrib" to listOf("3 Rakaat Fard", "2 Rakaat Sunnah", "2 Rakaat Nafl"),
        "Isha" to listOf("4 Rakaat Sunnah", "4 Rakaat Fard", "2 Rakaat Sunnah", "2 Rakaat Nafl", "3 Rakaat Witr", "2 Rakaat Nafl")
    )
}
