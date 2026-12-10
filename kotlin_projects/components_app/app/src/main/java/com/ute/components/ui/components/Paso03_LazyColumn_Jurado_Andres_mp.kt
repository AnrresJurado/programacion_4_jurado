package com.ute.components.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ute.components.models.librosDeMuestra

@Composable
fun Paso03_LazyColumnScreen() {
    // Estado mutable de la lista — usamos mutableStateOf con una lista
    // Al reasignar la lista, Compose detecta el cambio y recompone
    var libros by remember { mutableStateOf(librosDeMuestra) }
    var busqueda by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todos") }

    // Derivamos la lista filtrada — se recalcula en cada recomposición
    val librosFiltrados = libros
        .filter { libro ->
            when (filtro) {
                "Disponibles" -> libro.disponible
                else -> true
            }
        }
        .filter { libro ->
            busqueda.isBlank() ||
                libro.titulo.contains(busqueda, ignoreCase = true) ||
                libro.autor.contains(busqueda, ignoreCase = true) ||
                libro.isbn.contains(busqueda, ignoreCase = true)
        }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            "Paso 3 · LazyColumn + LazyRow (Catálogo)",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp)
        )

        // ── Campo de búsqueda (del Paso 1) ───────────────────────────────
        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            placeholder = { Text("Buscar libro o autor...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (busqueda.isNotEmpty())
                    IconButton(onClick = { busqueda = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                    }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(8.dp))

        // ── LazyRow: filtros de disponibilidad ───────────────────────────
        // LazyRow = Row virtualizado → ideal para chips horizontales con scroll
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(listOf("Todos", "Disponibles")) { opcion ->
                FilterChip(
                    selected = filtro == opcion,
                    onClick = { filtro = opcion },
                    label = { Text(opcion) },
                    // leadingIcon cambia según si está seleccionado
                    leadingIcon = if (filtro == opcion) {
                        {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(FilterChipDefaults.IconSize)
                            )
                        }
                    } else null
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // ── LazyColumn: lista principal ──────────────────────────────────
        if (librosFiltrados.isEmpty()) {
            // Estado vacío — buena práctica siempre manejar lista vacía
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.SearchOff,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Sin libros encontrados",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                // contentPadding: espacio en los bordes de la lista
                // No confundir con padding del Modifier — este respeta el scroll
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // item { } → elemento único (cabecera, separador, etc.)
                item {
                    Text(
                        "${librosFiltrados.size} libro(s)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                // items(lista, key) → renderiza un composable por cada elemento
                // key = { it.id } → Compose identifica cada ítem por su id,
                // no por su posición — crítico para animaciones y rendimiento
                items(
                    items = librosFiltrados,
                    key = { it.id }
                ) { libro ->
                    TarjetaLibro(
                        libro = libro,
                        onPrestar = { /* Paso 6: snackbar */ },
                        onMarcarDisponible = {
                            // Creamos nueva lista con la disponibilidad alternada
                            // Las listas en Kotlin son inmutables por defecto —
                            // reasignamos en lugar de mutar
                            libros = libros.map { item ->
                                if (item.id == libro.id) item.copy(disponible = !item.disponible)
                                else item
                            }
                        }
                    )
                }

                // item de pie — espacio para futura NavigationBar
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Paso03_Preview() {
    MaterialTheme { Paso03_LazyColumnScreen() }
}