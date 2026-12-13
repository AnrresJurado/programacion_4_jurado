package com.ute.techdash.ui.ajustes

// 📁 Archivo → ui/ajustes/AjustesViewModel_Jurado_Andres_mp.kt
// ──────────────────────────────────────────────────────────────────
// ViewModel de la pantalla de Ajustes del Sistema de Biblioteca.
// Expone los Flows del repositorio (tema de lectura, tamaño de texto,
// recordatorios de devolución y datos del lector/bibliotecario).
// ──────────────────────────────────────────────────────────────────

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ute.techdash.utils.PreferenciasRepository
import kotlinx.coroutines.launch

class AjustesViewModelBiblioteca(
    private val repositorio: PreferenciasRepository
) : ViewModel() {

    val modoLecturaNocturna by lazy { repositorio.modoOscuro }
    val nombreLector        by lazy { repositorio.nombreUsuario }
    val tamanioTextoFicha   by lazy { repositorio.tamanioFuente }
    val alertasDevolucion   by lazy { repositorio.notificacionesActivas }

    fun toggleModoLecturaNocturna(activo: Boolean) {
        viewModelScope.launch { repositorio.setModoOscuro(activo) }
    }

    fun toggleAlertasDevolucion(activo: Boolean) {
        viewModelScope.launch { repositorio.setNotificacionesActivas(activo) }
    }

    fun actualizarNombreLector(nombre: String) {
        viewModelScope.launch { repositorio.setNombreUsuario(nombre) }
    }

    fun actualizarTamanioTexto(tamano: Int) {
        viewModelScope.launch { repositorio.setTamanioFuente(tamano) }
    }

    fun cerrarSesionBiblioteca() {
        viewModelScope.launch { repositorio.cerrarSesion() }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AjustesViewModelBiblioteca(PreferenciasRepository(context)) as T
        }
    }
}