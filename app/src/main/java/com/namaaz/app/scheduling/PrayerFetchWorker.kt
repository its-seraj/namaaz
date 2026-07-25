package com.namaaz.app.scheduling

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.namaaz.app.data.PrayerTimesPrefs
import com.namaaz.app.location.LocationHelper
import com.namaaz.app.network.AladhanApiClient
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class PrayerFetchWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val locationHelper = LocationHelper(appContext)
        val prefs = PrayerTimesPrefs(appContext)

        val location = suspendCancellableCoroutine { continuation ->
            locationHelper.getLastKnownOrFetchLocation(
                onLocation = { lat, lon ->
                    continuation.resume(Pair(lat, lon))
                },
                onError = {
                    val lastKnown = prefs.loadLastLocation()
                    if (lastKnown != null) {
                        continuation.resume(lastKnown)
                    } else {
                        continuation.resume(null)
                    }
                }
            )
        }

        if (location == null) {
            return Result.retry()
        }

        val prayerDay = AladhanApiClient.fetchTimings(location.first, location.second)
        return if (prayerDay != null) {
            prefs.save(prayerDay)
            PrayerScheduler.scheduleTodayRemaining(appContext, prayerDay)
            PrayerScheduler.enqueueNextNightlyFetch(appContext)
            Result.success()
        } else {
            Result.retry()
        }
    }
}
