package com.ute.catalogo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ute.catalogo.model.LibroCatalogo
import com.ute.catalogo.model.librosCatalogoDeMuestra
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductosViewModel : ViewModel() {

    // Estado privado mutable — solo el ViewModel lo modifica
    private val _libros = MutableStateFlow<List<LibroCatalogo>>(emptyList())
    // Estado público de solo lectura — la UI lo observa
    val libros: StateFlow<List<LibroCatalogo>> = _libros.asStateFlow()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    // Lista completa en memoria — la fuente de verdad local
    private var todosLosLibros: List<LibroCatalogo> = emptyList()

    // init se ejecuta cuando el ViewModel se crea por primera vez
    init {
        cargarLibros()
    }

    private fun cargarLibros() {
        // viewModelScope.launch: coroutine segura atada al ViewModel
        viewModelScope.launch {
            _cargando.value = true
            delay(800) // simula latencia de red — en Paso 5 será una llamada real
            todosLosLibros = librosCatalogoDeMuestra
            _libros.value = todosLosLibros
            _cargando.value = false
        }
    }

    fun actualizarBusqueda(query: String) {
        _busqueda.value = query
        // Filtra la lista local sin llamar a la red
        _libros.value = if (query.isBlank()) {
            todosLosLibros
        } else {
            todosLosLibros.filter {
                it.titulo.contains(query, ignoreCase = true) ||
                    it.autor.contains(query, ignoreCase = true) ||
                    it.seccion.contains(query, ignoreCase = true)
            }
        }
    }

    fun recargar() { cargarLibros() }
}