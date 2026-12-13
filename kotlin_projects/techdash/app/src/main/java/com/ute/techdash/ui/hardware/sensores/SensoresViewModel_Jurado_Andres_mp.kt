package com.ute.techdash.ui.hardware.sensores

// 📄 Archivo → ui/hardware/sensores/SensoresViewModel_Jurado_Andres_mp.kt
// ViewModel para gestionar el flujo de sensores de sala y terminal en la biblioteca.

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SensoresStateBiblioteca(
    val acelerometro: DatoAcelerometroBiblioteca? = null,
    val giroscopio:   DatoGiroscopioBiblioteca?   = null,
    val luz:          DatoLuzBiblioteca?          = null,
    val activo:       Boolean                     = false
)

class SensoresViewModelBiblioteca(
    private val repositorio: SensoresRepositoryBiblioteca
) : ViewModel() {

    private val _state = MutableStateFlow(SensoresStateBiblioteca())
    val state: StateFlow<SensoresStateBiblioteca> = _state.asStateFlow()

    private var jobs = listOf<Job>()

    fun iniciar() {
        if (_state.value.activo) return
        _state.update { it.copy(activo = true) }

        jobs = listOf(
            viewModelScope.launch {
                repositorio.acelerometroFlow()
                    .catch { }
                    .collect { _state.update { s -> s.copy(acelerometro = it) } }
            },
            viewModelScope.launch {
                repositorio.giroscopioFlow()
                    .catch { }
                    .collect { _state.update { s -> s.copy(giroscopio = it) } }
            },
            viewModelScope.launch {
                repositorio.luzAmbienteFlow()
                    .catch { }
                    .collect { _state.update { s -> s.copy(luz = it) } }
            }
        )
    }

    fun detener() {
        jobs.forEach { it.cancel() }
        jobs = emptyList()
        _state.update { it.copy(activo = false) }
    }

    override fun onCleared() {
        super.onCleared()
        detener()
    }

    companion object {
        fun factory(context: Context) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SensoresViewModelBiblioteca(SensoresRepositoryBiblioteca(context)) as T
        }
    }
}