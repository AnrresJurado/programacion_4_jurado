package com.ute.techdash.ui.hardware.red

// 📄 Archivo → ui/hardware/red/ConectividadRepository_Jurado_Andres_mp.kt
// Monitoreo de red para consultas en línea del catálogo, reservas y préstamos de libros.

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

enum class EstadoRedBiblioteca { CONECTADO_WIFI, CONECTADO_DATOS, SIN_CONEXION }

class ConectividadRepositoryBiblioteca(context: Context) {

    private val conectividadManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    // Estado actual (instantáneo)
    fun estadoActual(): EstadoRedBiblioteca {
        val red  = conectividadManager.activeNetwork ?: return EstadoRedBiblioteca.SIN_CONEXION
        val caps = conectividadManager.getNetworkCapabilities(red) ?: return EstadoRedBiblioteca.SIN_CONEXION
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)     -> EstadoRedBiblioteca.CONECTADO_WIFI
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> EstadoRedBiblioteca.CONECTADO_DATOS
            else -> EstadoRedBiblioteca.SIN_CONEXION
        }
    }

    // Flow reactivo — emite cuando cambia la conectividad
    fun conectividadFlow(): Flow<EstadoRedBiblioteca> = callbackFlow {
        trySend(estadoActual())

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                val caps = conectividadManager.getNetworkCapabilities(network)
                val estado = when {
                    caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)     == true
                        -> EstadoRedBiblioteca.CONECTADO_WIFI
                    caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
                        -> EstadoRedBiblioteca.CONECTADO_DATOS
                    else -> EstadoRedBiblioteca.CONECTADO_DATOS
                }
                trySend(estado)
            }

            override fun onLost(network: Network) {
                trySend(EstadoRedBiblioteca.SIN_CONEXION)
            }

            override fun onCapabilitiesChanged(
                network:             Network,
                networkCapabilities: NetworkCapabilities
            ) {
                val estado = when {
                    networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)     ->
                        EstadoRedBiblioteca.CONECTADO_WIFI
                    networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ->
                        EstadoRedBiblioteca.CONECTADO_DATOS
                    else -> EstadoRedBiblioteca.SIN_CONEXION
                }
                trySend(estado)
            }
        }

        val peticion = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        conectividadManager.registerNetworkCallback(peticion, callback)

        awaitClose {
            conectividadManager.unregisterNetworkCallback(callback)
        }
    }.distinctUntilChanged()
}