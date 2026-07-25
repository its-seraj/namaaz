package com.namaaz.app.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat

class LocationHelper(private val context: Context) {

    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    fun getLastKnownOrFetchLocation(onLocation: (lat: Double, lon: Double) -> Unit, onError: () -> Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            onError()
            return
        }

        val lastLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

        if (lastLocation != null && System.currentTimeMillis() - lastLocation.time < 5 * 60 * 1000) {
            // Fresh enough
            onLocation(lastLocation.latitude, lastLocation.longitude)
            return
        }

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                locationManager.removeUpdates(this)
                onLocation(location.latitude, location.longitude)
            }
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }

        val providers = locationManager.getProviders(true)
        if (providers.isEmpty()) {
            onError()
            return
        }

        val provider = if (providers.contains(LocationManager.GPS_PROVIDER)) {
            LocationManager.GPS_PROVIDER
        } else {
            LocationManager.NETWORK_PROVIDER
        }

        locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())

        Handler(Looper.getMainLooper()).postDelayed({
            locationManager.removeUpdates(listener)
            val fallback = locationManager.getLastKnownLocation(provider)
            if (fallback != null) {
                onLocation(fallback.latitude, fallback.longitude)
            } else {
                onError()
            }
        }, 15000)
    }
}
