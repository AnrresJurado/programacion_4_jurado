package com.ute.components.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ute.components.models.Libro
import com.ute.components.models.librosDeMuestra

// Modelo del destino de navegación
// Separar datos de presentación es buena práctica (SRP)
data class DestinoNav(
    val ruta: String,
    val etiqueta: String,
    val iconoActivo: ImageVector,
    val iconoInactivo: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Paso05_NavBarScreen() {
    var destinoActual by remember { mutableStateOf("catalogo") }
    var libros by remember { mutableStateOf(librosDeMuestra) }

    val destinos = listOf(
        DestinoNav("catalogo", "Catálogo", Icons.Filled.LibraryBooks, Icons.Outlined.LibraryBooks),
        DestinoNav("disponibles", "Disponibles", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
        DestinoNav("lector", "Lector", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión de Biblioteca", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },

        // ── NavigationBar ──────────────────────────────────────────────────
        bottomBar = {
            NavigationBar {
                destinos.forEach { destino ->
                    val seleccionado = destinoActual == destino.ruta
                    NavigationBarItem(
                        selected = seleccionado,
                        onClick = { destinoActual = destino.ruta },
                        icon = {
                            // Convención M3: relleno = activo, contorno = inactivo
                            Icon(
                                imageVector = if (seleccionado) destino.iconoActivo
                                else destino.iconoInactivo,
                                contentDescription = destino.etiqueta
                            )
                        },
                        label = { Text(destino.etiqueta) }
                    )
                }
            }
        },

        floatingActionButton = {
            // FAB solo visible en la pestaña de catálogo
            if (destinoActual == "catalogo") {
                FloatingActionButton(onClick = { /* Paso 6 */ }) {
                    Icon(Icons.Default.Add, "Nuevo libro")
                }
            }
        }

    ) { paddingValues ->
        // when actúa como router simple — en pág. 13 usaremos NavHost
        when (destinoActual) {
            "catalogo" -> PantallaCatalogoContent(
                libros = libros,
                onMarcarDisponible = { id ->
                    libros = libros.map { item ->
                        if (item.id == id) item.copy(disponible = !item.disponible)
                        else item
                    }
                },
                modifier = Modifier.padding(paddingValues)
            )
            "disponibles" -> PantallaDisponiblesContent(
                disponibles = libros.filter { it.disponible },
                modifier = Modifier.padding(paddingValues)
            )
            "lector" -> PantallaLectorContent(
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}

// ── Contenido de cada pestaña ────────────────────────────────────────────────

@Composable
private fun PantallaCatalogoContent(
    libros: List<Libro>,
    onMarcarDisponible: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(libros, key = { it.id }) { libro ->
            TarjetaLibro(
                libro = libro,
                onMarcarDisponible = { onMarcarDisponible(libro.id) }
            )
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
fun PantallaDisponiblesContent(
    disponibles: List<Libro>,
    modifier: Modifier = Modifier
) {
    if (disponibles.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.BookmarkBorder, null,
                    Modifier.size(56.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Sin libros disponibles",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Todos los ejemplares están prestados",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(disponibles, key = { it.id }) { libro ->
                TarjetaLibro(libro = libro)
            }
        }
    }
}

@Composable
fun PantallaLectorContent(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.AccountCircle, null, Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Perfil de Lector · Andrés Jurado",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Historial de préstamos próximamente...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Paso05_Preview() {
    MaterialTheme { Paso05_NavBarScreen() }
}