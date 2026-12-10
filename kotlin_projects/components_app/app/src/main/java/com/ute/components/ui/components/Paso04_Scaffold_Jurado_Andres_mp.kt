package com.ute.components.ui.components

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ute.components.models.librosDeMuestra

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Paso04_ScaffoldScreen() {
    var libros by remember { mutableStateOf(librosDeMuestra) }
    var busqueda by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todos") }
    var mostrarFab by remember { mutableStateOf(false) } // feedback del FAB

    val librosFiltrados = libros
        .filter { libro -> if (filtro == "Disponibles") libro.disponible else true }
        .filter { libro ->
            busqueda.isBlank() ||
                libro.titulo.contains(busqueda, ignoreCase = true) ||
                libro.autor.contains(busqueda, ignoreCase = true)
        }

    Scaffold(
        // ── TopAppBar ──────────────────────────────────────────────────────
        topBar = {
            TopAppBar(
                title = {
                    // El título muestra el conteo — estado elevado al Scaffold
                    Text(
                        "Biblioteca (${libros.size})",
                        fontWeight = FontWeight.Bold
                    )
                },
                // actions: iconos a la derecha del título
                actions = {
                    // Ícono de disponibilidad como acceso rápido
                    IconButton(onClick = {
                        filtro = if (filtro == "Disponibles") "Todos" else "Disponibles"
                    }) {
                        Icon(
                            imageVector = if (filtro == "Disponibles")
                                Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Filtrar disponibles",
                            tint = if (filtro == "Disponibles")
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                // colors: personaliza los colores de la barra
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },

        // ── FloatingActionButton ───────────────────────────────────────────
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mostrarFab = true }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo libro")
            }
        }

        // ── Content ────────────────────────────────────────────────────────────
        // paddingValues contiene el espacio que ocupa topBar y bottomBar
        // SIEMPRE aplícalo al contenido — de lo contrario queda bajo la TopAppBar
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)  // ← CRÍTICO: aplica el padding del Scaffold
                .fillMaxSize()
        ) {
            // Búsqueda
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                placeholder = { Text("Buscar libro o autor...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (busqueda.isNotEmpty())
                        IconButton(onClick = { busqueda = "" }) {
                            Icon(Icons.Default.Clear, "Limpiar")
                        }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Chips de filtro
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                items(listOf("Todos", "Disponibles")) { opcion ->
                    FilterChip(
                        selected = filtro == opcion,
                        onClick = { filtro = opcion },
                        label = { Text(opcion) },
                        leadingIcon = if (filtro == opcion) {
                            {
                                Icon(
                                    Icons.Default.Check, null,
                                    Modifier.size(FilterChipDefaults.IconSize)
                                )
                            }
                        } else null
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // Lista
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        "${librosFiltrados.size} resultado(s)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                items(librosFiltrados, key = { it.id }) { libro ->
                    TarjetaLibro(
                        libro = libro,
                        onMarcarDisponible = {
                            libros = libros.map { item ->
                                if (item.id == libro.id) item.copy(disponible = !item.disponible)
                                else item
                            }
                        }
                    )
                }
                item { Spacer(Modifier.height(80.dp)) } // espacio para FAB
            }
        }
    }

    // Feedback temporal del FAB — en el Paso 6 se reemplaza por un diálogo real
    if (mostrarFab) {
        AlertDialog(
            onDismissRequest = { mostrarFab = false },
            title = { Text("Nuevo libro") },
            text = { Text("Esta función se conectará con el formulario de registro en el Paso 6.") },
            confirmButton = {
                TextButton(onClick = { mostrarFab = false }) { Text("OK") }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun Paso04_Preview() {
    MaterialTheme { Paso04_ScaffoldScreen() }
}