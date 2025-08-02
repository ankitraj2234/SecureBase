package com.securebase.utils.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.*
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

data class LocationInfo(
    val latitude: Double,
    val longitude: Double,
    val locationName: String,
    val accuracy: Float
)

@Singleton
class LocationManager @Inject constructor(
    private val context: Context
) {

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    private val geocoder = Geocoder(context, Locale.getDefault())

    suspend fun getCurrentLocation(): LocationInfo? {
        return try {
            if (!hasLocationPermission()) {
                return null
            }

            val location = getLastKnownLocation()
            location?.let {
                val locationName = getLocationName(it.latitude, it.longitude)
                LocationInfo(
                    latitude = it.latitude,
                    longitude = it.longitude,
                    locationName = locationName,
                    accuracy = it.accuracy
                )
            }
        } catch (e: Exception) {
            android.util.Log.e("LocationManager", "Failed to get location", e)
            null
        }
    }

    private suspend fun getLastKnownLocation(): Location? = suspendCancellableCoroutine { continuation ->
        if (!hasLocationPermission()) {
            continuation.resume(null)
            return@suspendCancellableCoroutine
        }

        try {
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location ->
                    continuation.resume(location)
                }
                .addOnFailureListener { exception ->
                    android.util.Log.e("LocationManager", "Failed to get location", exception)
                    continuation.resume(null)
                }
        } catch (e: SecurityException) {
            android.util.Log.e("LocationManager", "Security exception getting location", e)
            continuation.resume(null)
        }
    }

    private suspend fun getLocationName(latitude: Double, longitude: Double): String {
        return try {
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)
            if (addresses != null && addresses.isNotEmpty()) {
                val address = addresses[0]
                buildLocationName(address)
            } else {
                "Unknown Location"
            }
        } catch (e: Exception) {
            android.util.Log.e("LocationManager", "Failed to get location name", e)
            "Unknown Location"
        }
    }

    private fun buildLocationName(address: Address): String {
        val components = mutableListOf<String>()

        address.subLocality?.let { components.add(it) }
        address.locality?.let { components.add(it) }
        address.subAdminArea?.let { components.add(it) }
        address.adminArea?.let { components.add(it) }
        address.countryName?.let { components.add(it) }

        return if (components.isNotEmpty()) {
            components.joinToString(", ")
        } else {
            "${address.latitude}, ${address.longitude}"
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    fun isLocationEnabled(): Boolean {
        val locationRequest = LocationRequest.create().apply {
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
            interval = 10000
            fastestInterval = 5000
        }

        val settingsRequest = LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)
            .setAlwaysShow(true)
            .build()

        val settingsClient = LocationServices.getSettingsClient(context)

        return try {
            val task = settingsClient.checkLocationSettings(settingsRequest)
            task.result?.locationSettingsStates?.isLocationUsable ?: false
        } catch (e: Exception) {
            false
        }
    }
}
