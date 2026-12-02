package com.example.pulsemesh_android.hardware

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.pulsemesh_android.data.LocalStore
import java.util.concurrent.atomic.AtomicBoolean

class LocationHelper(context: Context) {

    private val appContext = context.applicationContext
    private val store = LocalStore(appContext)
    private val locationManager =
        appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private val handler = Handler(Looper.getMainLooper())

    // Live GPS nahi mila to cached last location dega, 10 sec me timeout
    fun getLocation(callback: (Double?, Double?, Float?) -> Unit) {
        val done = AtomicBoolean(false)
        fun finish(lat: Double?, lng: Double?, acc: Float?) {
            if (done.compareAndSet(false, true)) callback(lat, lng, acc)
        }

        if (ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            val cached = store.getLastLocation()
            finish(cached?.first, cached?.second, null)
            return
        }

        val last = runCatching {
            locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        }.getOrNull()

        if (last != null) {
            store.saveLastLocation(last.latitude, last.longitude)
            finish(last.latitude, last.longitude, last.accuracy)
            return
        }

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                store.saveLastLocation(location.latitude, location.longitude)
                runCatching { locationManager.removeUpdates(this) }
                finish(location.latitude, location.longitude, location.accuracy)
            }

            override fun onProviderDisabled(provider: String) {
                val cached = store.getLastLocation()
                finish(cached?.first, cached?.second, null)
            }
        }

        try {
            locationManager.requestSingleUpdate(
                LocationManager.GPS_PROVIDER, listener, Looper.getMainLooper()
            )
            handler.postDelayed({
                runCatching { locationManager.removeUpdates(listener) }
                val cached = store.getLastLocation()
                finish(cached?.first, cached?.second, null)
            }, 10000)
        } catch (e: Exception) {
            val cached = store.getLastLocation()
            finish(cached?.first, cached?.second, null)
        }
    }
}