package com.namaaz.app.network

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AyahData(
    val number: Int,
    val text: String,
    val surahName: String,
    val numberInSurah: Int
)

object QuranApiClient {

    fun fetchAyah(number: Int): AyahData? {
        val urlString = "https://api.alquran.cloud/v1/ayah/$number/en.sahih"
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
            
            val text = data.getString("text")
            val number = data.getInt("number")
            val numberInSurah = data.getInt("numberInSurah")
            
            val surah = data.getJSONObject("surah")
            val surahName = surah.getString("englishName")

            AyahData(
                number = number,
                text = text,
                surahName = surahName,
                numberInSurah = numberInSurah
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            connection?.disconnect()
        }
    }
}
