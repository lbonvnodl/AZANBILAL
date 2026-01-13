package com.example.azanbilal.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await

/**
 * Result wrapper for location operations.
 */
sealed class LocationResult {
    data class Success(val latitude: Double, val longitude: Double) : LocationResult()
    data class Error(val message: String) : LocationResult()
}

/**
 * Service responsible for fetching the user's current location using Google Play Services.
 */
class LocationService(context: Context) {
    
    private val fusedLocationClient: FusedLocationProviderClient = 
        LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): LocationResult {
        return try {
            val cancellationTokenSource = CancellationTokenSource()
            
            // Fetch current location using the high accuracy priority.
            // await() converts the Play Services Task into a suspendable coroutine.
            val location: Location? = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.token
            ).await()

            // Safe null check to handle cases where GPS might be disabled or location is unavailable.
            if (location != null) {
                LocationResult.Success(
                    latitude = location.latitude,
                    longitude = location.longitude
                )
            } else {
                LocationResult.Error("تعذر جلب الموقع الحالي، يرجى التأكد من تفعيل الـ GPS")
            }
        } catch (e: Exception) {
            // Catching any exceptions during the process (e.g., security exceptions, connection issues).
            LocationResult.Error(e.localizedMessage ?: "خطأ غير متوقع أثناء جلب الموقع")
        }
    }
}
