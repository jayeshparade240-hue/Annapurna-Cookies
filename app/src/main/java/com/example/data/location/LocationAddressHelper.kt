package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class FetchedLocationAddress(
    val addressLine: String,
    val city: String,
    val pincode: String,
    val latitude: Double,
    val longitude: Double,
    val isExactGps: Boolean
)

class LocationAddressHelper(private val context: Context) {

    private val fusedLocationClient by lazy {
        LocationServices.getFusedLocationProviderClient(context.applicationContext)
    }

    fun hasLocationPermission(): Boolean {
        return hasFineLocationPermission() || hasCoarseLocationPermission()
    }

    fun hasFineLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasCoarseLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun isLocationEnabled(): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return false
        return LocationManagerCompat.isLocationEnabled(locationManager)
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentDeliveryAddress(): Result<FetchedLocationAddress> {
        if (!hasLocationPermission()) {
            return Result.failure(
                SecurityException("Location permission is required to fetch your exact delivery address.")
            )
        }

        val isExact = hasFineLocationPermission()
        val priority = if (isExact) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }

        val location = getCurrentLocationOrFallback(priority)
            ?: return Result.failure(
                IllegalStateException(
                    if (!isLocationEnabled()) {
                        "Device GPS/Location is turned off. Please turn on Location in settings or enter your address manually."
                    } else {
                        "Unable to acquire current GPS fix right now. Please try again outdoors or enter your address manually."
                    }
                )
            )

        val geocodedAddress = reverseGeocode(location.latitude, location.longitude)
        val result = if (geocodedAddress != null) {
            formatAddressParts(
                address = geocodedAddress,
                latitude = location.latitude,
                longitude = location.longitude,
                isExactGps = isExact
            )
        } else {
            FetchedLocationAddress(
                addressLine = "GPS Location (${formatCoordinates(location.latitude, location.longitude)})",
                city = "Indore",
                pincode = "",
                latitude = location.latitude,
                longitude = location.longitude,
                isExactGps = isExact
            )
        }
        return Result.success(result)
    }

    @SuppressLint("MissingPermission")
    private suspend fun getCurrentLocationOrFallback(priority: Int): Location? {
        val freshLocation = withTimeoutOrNull(8_000L) {
            suspendCancellableCoroutine { cont ->
                val cts = CancellationTokenSource()
                cont.invokeOnCancellation { cts.cancel() }

                fusedLocationClient.getCurrentLocation(priority, cts.token)
                    .addOnSuccessListener { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(null)
                    }
            }
        }
        if (freshLocation != null) return freshLocation

        return withTimeoutOrNull(4_000L) {
            suspendCancellableCoroutine { cont ->
                fusedLocationClient.lastLocation
                    .addOnSuccessListener { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(null)
                    }
            }
        }
    }

    private suspend fun reverseGeocode(latitude: Double, longitude: Double): Address? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.getDefault())

        return withTimeoutOrNull(6_000L) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    try {
                        geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                            if (cont.isActive) cont.resume(addresses.firstOrNull())
                        }
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            } else {
                withContext(Dispatchers.IO) {
                    try {
                        @Suppress("DEPRECATION")
                        geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
                    } catch (_: Exception) {
                        null
                    }
                }
            }
        }
    }

    companion object {
        fun formatCoordinates(latitude: Double, longitude: Double): String {
            return String.format(Locale.US, "%.5f, %.5f", latitude, longitude)
        }

        internal fun formatAddressParts(
            address: Address,
            latitude: Double,
            longitude: Double,
            isExactGps: Boolean
        ): FetchedLocationAddress {
            val rawLine = if (address.maxAddressLineIndex >= 0) {
                address.getAddressLine(0)?.trim().orEmpty()
            } else {
                ""
            }

            val parts = listOfNotNull(
                address.featureName?.takeIf { it.isNotBlank() && !it.equals(address.subLocality, ignoreCase = true) },
                address.thoroughfare?.takeIf { it.isNotBlank() },
                address.subLocality?.takeIf { it.isNotBlank() },
                address.locality?.takeIf { it.isNotBlank() }
            ).distinctBy { it.lowercase() }

            val formattedAddress = when {
                rawLine.isNotBlank() -> rawLine
                parts.isNotEmpty() -> parts.joinToString(", ")
                else -> "GPS Location (${formatCoordinates(latitude, longitude)})"
            }

            val cleanPincode = address.postalCode
                ?.filter { it.isDigit() }
                ?.take(6)
                .orEmpty()

            val city = address.locality
                ?.takeIf { it.isNotBlank() }
                ?: address.subAdminArea?.takeIf { it.isNotBlank() }
                ?: "Indore"

            return FetchedLocationAddress(
                addressLine = formattedAddress,
                city = city,
                pincode = cleanPincode,
                latitude = latitude,
                longitude = longitude,
                isExactGps = isExactGps
            )
        }
    }
}
