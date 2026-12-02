package com.farmconnect.app.utils

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class UserLocation(
    val state: String = "",
    val district: String = "",
    val villageOrTown: String = "",
    val fullAddress: String = ""
)

object LocationHelper {

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): UserLocation = withContext(Dispatchers.IO) {
        try {
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: return@withContext UserLocation()

            // 1. Try cached last known location first
            var location: Location? = null
            val providers = locationManager.getProviders(true)
            for (provider in providers) {
                val loc = locationManager.getLastKnownLocation(provider) ?: continue
                if (location == null || loc.accuracy < location.accuracy) {
                    location = loc
                }
            }

            // 2. If no cached location, request a fresh location fix with 5-second timeout
            if (location == null) {
                location = fetchFreshLocationFix(context, locationManager)
            }

            if (location == null) {
                return@withContext UserLocation()
            }

            // 3. Reverse geocode coordinates to State, District, Village
            val address = reverseGeocode(context, location.latitude, location.longitude)
                ?: return@withContext UserLocation()

            val state = address.adminArea ?: ""
            val district = address.subAdminArea
                ?: address.locality
                ?: address.subLocality
                ?: address.featureName
                ?: ""
            val village = address.locality ?: address.subLocality ?: address.subThoroughfare ?: ""
            val fullAddress = address.getAddressLine(0) ?: listOf(village, district, state).filter { it.isNotBlank() }.joinToString(", ")

            UserLocation(
                state = state,
                district = district,
                villageOrTown = village,
                fullAddress = fullAddress
            )
        } catch (e: Exception) {
            UserLocation()
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchFreshLocationFix(
        context: Context,
        locationManager: LocationManager
    ): Location? = withTimeoutOrNull(5000L) {
        suspendCancellableCoroutine { continuation ->
            val listener = object : LocationListener {
                override fun onLocationChanged(loc: Location) {
                    try {
                        locationManager.removeUpdates(this)
                    } catch (e: Exception) {}
                    if (continuation.isActive) {
                        continuation.resume(loc)
                    }
                }
                override fun onProviderEnabled(provider: String) {}
                override fun onProviderDisabled(provider: String) {}
                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            }

            try {
                val provider = when {
                    locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                    locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                    else -> locationManager.getProviders(true).firstOrNull()
                }

                if (provider != null) {
                    locationManager.requestLocationUpdates(
                        provider,
                        0L,
                        0f,
                        listener,
                        Looper.getMainLooper()
                    )
                } else {
                    if (continuation.isActive) continuation.resume(null)
                }
            } catch (e: Exception) {
                if (continuation.isActive) continuation.resume(null)
            }

            continuation.invokeOnCancellation {
                try {
                    locationManager.removeUpdates(listener)
                } catch (e: Exception) {}
            }
        }
    }

    private suspend fun reverseGeocode(context: Context, latitude: Double, longitude: Double): Address? {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { continuation ->
                    geocoder.getFromLocation(latitude, longitude, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            if (continuation.isActive) {
                                continuation.resume(addresses.firstOrNull())
                            }
                        }

                        override fun onError(errorMessage: String?) {
                            if (continuation.isActive) {
                                continuation.resume(null)
                            }
                        }
                    })
                }
            } else {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                addresses?.firstOrNull()
            }
        } catch (e: Exception) {
            null
        }
    }
}
