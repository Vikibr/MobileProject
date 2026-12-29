package com.example.hw1_spaceship_game.utilities

import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await

/**
 * Utility helper for fetching geographical coordinates using Fused Location Provider.
 */
object LocationHelper {

    suspend fun getCurrentLocation(context: Context): Pair<Double, Double>? {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) return null

        return try {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

            // Try cached last location first
            var location: Location? = fusedLocationClient.lastLocation.await()
            if (location != null) {
                return Pair(location.latitude, location.longitude)
            }

            // Fallback to fresh high-accuracy location fix
            val cts = CancellationTokenSource()
            location = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cts.token
            ).await()

            if (location != null) {
                Pair(location.latitude, location.longitude)
            } else null
        } catch (e: Exception) {
            null
        }
    }
}
