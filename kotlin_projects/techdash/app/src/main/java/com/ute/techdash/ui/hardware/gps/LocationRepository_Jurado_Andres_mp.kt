package com.ute.techdash.ui.hardware.gps

// 📄 Archivo → ui/hardware/gps/LocationRepository_Jurado_Andres_mp.kt
// Rastreo de ubicación para puntos de retiro, sucursales y entregas de biblioteca.

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

data class UbicacionDatoBiblioteca(
    val latitud:   Double,
    val longitud:  Double,
    val precision: Float,
    val altitud:   Double,
    val velocidad: Float,
    val timestamp: Long
) {
    val coordenadas get() = "${"%.6f".format(latitud)}, ${"%.6f".format(longitud)}"
    val precisionTexto get() = "±${"%.0f".format(precision)}m"
}

fun Location.toUbicacionDatoBiblioteca() = UbicacionDatoBiblioteca(
    latitud   = latitude,
    longitud  = longitude,
    precision = accuracy,
    altitud   = altitude,
    velocidad = speed,
    timestamp = time
)

class LocationRepositoryBiblioteca(private val context: Context) {

    private val clienteUbicacion: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val peticionUbicacion = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY,
        5_000L
    )
        .setMinUpdateIntervalMillis(2_000L)
        .setMaxUpdateDelayMillis(10_000L)
        .setMinUpdateDistanceMeters(5f)
        .build()

    @SuppressLint("MissingPermission")
    fun ubicacionFlow(): Flow<UbicacionDatoBiblioteca> = callbackFlow {
        val callback = object : LocationCallback() {
            override fun onLocationResult(resultado: LocationResult) {
                resultado.lastLocation?.let { location ->
                    trySend(location.toUbicacionDatoBiblioteca())
                }
            }
        }

        clienteUbicacion.requestLocationUpdates(
            peticionUbicacion,
            callback,
            Looper.getMainLooper()
        )

        awaitClose {
            clienteUbicacion.removeLocationUpdates(callback)
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun ultimaUbicacionConocida(): UbicacionDatoBiblioteca? {
        return clienteUbicacion.lastLocation.await()?.toUbicacionDatoBiblioteca()
    }
}