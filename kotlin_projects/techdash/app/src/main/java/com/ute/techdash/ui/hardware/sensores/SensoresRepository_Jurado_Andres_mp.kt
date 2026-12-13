package com.ute.techdash.ui.hardware.sensores

// 📄 Archivo → ui/hardware/sensores/SensoresRepository_Jurado_Andres_mp.kt
// Repositorio de sensores físicos aplicado al entorno de lectura e inventario bibliotecario.

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlin.math.atan2
import kotlin.math.sqrt

data class DatoAcelerometroBiblioteca(val x: Float, val y: Float, val z: Float) {
    val magnitud get() = sqrt((x * x + y * y + z * z).toDouble()).toFloat()
    val inclinacion get() = Math.toDegrees(atan2(y.toDouble(), x.toDouble())).toFloat()
}

data class DatoGiroscopioBiblioteca(val x: Float, val y: Float, val z: Float)

data class DatoLuzBiblioteca(val lux: Float) {
    val descripcion get() = when {
        lux < 10    -> "Archivo cerrado / muy oscuro"
        lux < 100   -> "Estantería tenue (recomendar modo lectura)"
        lux < 1000  -> "Sala de lectura óptima"
        lux < 10000 -> "Lectura junto a ventanal"
        else        -> "Exposición solar directa (proteger ejemplares)"
    }
}

class SensoresRepositoryBiblioteca(context: Context) {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private fun sensorFlow(tipoSensor: Int): Flow<FloatArray> = callbackFlow {
        val sensor = sensorManager.getDefaultSensor(tipoSensor)
            ?: run { close(Exception("Sensor $tipoSensor no disponible en el terminal")); return@callbackFlow }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                trySend(event.values.clone())
            }
            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}
        }

        sensorManager.registerListener(
            listener,
            sensor,
            SensorManager.SENSOR_DELAY_UI
        )

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }

    fun acelerometroFlow(): Flow<DatoAcelerometroBiblioteca> =
        sensorFlow(Sensor.TYPE_ACCELEROMETER).map { v ->
            DatoAcelerometroBiblioteca(v[0], v[1], v[2])
        }

    fun giroscopioFlow(): Flow<DatoGiroscopioBiblioteca> =
        sensorFlow(Sensor.TYPE_GYROSCOPE).map { v ->
            DatoGiroscopioBiblioteca(v[0], v[1], v[2])
        }

    fun luzAmbienteFlow(): Flow<DatoLuzBiblioteca> =
        sensorFlow(Sensor.TYPE_LIGHT).map { v -> DatoLuzBiblioteca(v[0]) }

    fun sensorDisponible(tipo: Int): Boolean =
        sensorManager.getDefaultSensor(tipo) != null
}