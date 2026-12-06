package com.ute.components.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ute.components.models.Libro
import com.ute.components.models.librosDeMuestra

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Paso06_DialogosScreen() {
    var libros by remember { mutableStateOf(librosDeMuestra) }
    var busqueda by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todos") }
    var destinoActual by remember { mutableStateOf("catalogo") }

    // Estado de los diálogos — cada variable controla visibilidad de un dialog
    var mostrarNuevo by remember { mutableStateOf(false) }
    var libroAEliminar by remember { mutableStateOf<Libro?>(null) }

    // Snackbar: un String nullable — null = nada que mostrar
    var mensajeSnack by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    // LaunchedEffect: ejecuta el bloque cada vez que 'mensajeSnack' cambia
    // Es una coroutine — showSnackbar() suspende hasta que el snackbar desaparece
    LaunchedEffect(mensajeSnack) {
        mensajeSnack?.let {
            snackbarHostState.showSnackbar(it)
            mensajeSnack = null
        }
    }

    val librosFiltrados = libros
        .filter { libro -> if (filtro == "Disponibles") libro.disponible else true }
        .filter { libro ->
            busqueda.isBlank() ||
                libro.titulo.contains(busqueda, ignoreCase = true) ||
                libro.autor.contains(busqueda, ignoreCase = true)
        }

    val destinos = listOf(
        DestinoNav("catalogo", "Catálogo", Icons.Filled.LibraryBooks, Icons.Outlined.LibraryBooks),
        DestinoNav("disponibles", "Disponibles", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
        DestinoNav("lector", "Lector", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Biblioteca (${libros.size})", fontWeight = FontWeight.Bold)
                },
                actions = {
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
                                MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                destinos.forEach { destino ->
                    val sel = destinoActual == destino.ruta
                    NavigationBarItem(
                        selected = sel,
                        onClick = { destinoActual = destino.ruta },
                        icon = {
                            Icon(
                                if (sel) destino.iconoActivo else destino.iconoInactivo,
                                destino.etiqueta
                            )
                        },
                        label = { Text(destino.etiqueta) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (destinoActual == "catalogo") {
                FloatingActionButton(onClick = { mostrarNuevo = true }) {
                    Icon(Icons.Default.Add, "Nuevo libro")
                }
            }
        },
        // snackbarHost conecta el SnackbarHostState con el Scaffold
        snackbarHost = { SnackbarHost(snackbarHostState) }

    ) { paddingValues ->
        when (destinoActual) {
            "catalogo" -> ContenidoLibros(
                libros = librosFiltrados,
                busqueda = busqueda,
                filtro = filtro,
                onBusqueda = { busqueda = it },
                onFiltro = { filtro = it },
                onMarcarDisponible = { id ->
                    libros = libros.map { item ->
                        if (item.id == id) item.copy(disponible = !item.disponible) else item
                    }
                },
                onPrestar = { titulo -> mensajeSnack = "📖 Préstamo registrado para \"$titulo\"" },
                onEliminar = { libro -> libroAEliminar = libro },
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

    // ── Diálogo 1: Nuevo libro (Dialog personalizado) ──────────────────────
    // Usamos Dialog (no AlertDialog) para tener control total del contenido
    if (mostrarNuevo) {
        DialogNuevoLibro(
            onDismiss = { mostrarNuevo = false },
            onGuardar = { nuevo ->
                libros = libros + nuevo
                mostrarNuevo = false
                mensajeSnack = "✅ \"${nuevo.titulo}\" agregado al catálogo"
            }
        )
    }

    // ── Diálogo 2: Confirmar baja de libro (AlertDialog estándar) ───────────
    // libroAEliminar != null → mostrar dialog; null → ocultarlo
    libroAEliminar?.let { libro ->
        AlertDialog(
            onDismissRequest = { libroAEliminar = null },
            icon = {
                Icon(
                    Icons.Default.Warning, null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Dar de baja libro") },
            text = {
                Text(
                    "¿Seguro que quieres eliminar \"${libro.titulo}\" del catálogo? " +
                        "Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        libros = libros.filter { it.id != libro.id }
                        mensajeSnack = "🗑 \"${libro.titulo}\" eliminado"
                        libroAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Eliminar") }
            },
            dismissButton = {
                OutlinedButton(onClick = { libroAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// ── Contenido de la pestaña Catálogo ────────────────────────────────────────

@Composable
private fun ContenidoLibros(
    libros: List<Libro>,
    busqueda: String,
    filtro: String,
    onBusqueda: (String) -> Unit,
    onFiltro: (String) -> Unit,
    onMarcarDisponible: (Int) -> Unit,
    onPrestar: (String) -> Unit,
    onEliminar: (Libro) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value = busqueda,
            onValueChange = onBusqueda,
            placeholder = { Text("Buscar libro o autor...") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            trailingIcon = {
                if (busqueda.isNotEmpty())
                    IconButton(onClick = { onBusqueda("") }) {
                        Icon(Icons.Default.Clear, "Limpiar")
                    }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(listOf("Todos", "Disponibles")) { opcion ->
                FilterChip(
                    selected = filtro == opcion,
                    onClick = { onFiltro(opcion) },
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

        if (libros.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.SearchOff, null, Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Sin resultados",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        "${libros.size} libro(s)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                items(libros, key = { it.id }) { libro ->
                    TarjetaLibroCompleta(
                        libro = libro,
                        onMarcarDisponible = { onMarcarDisponible(libro.id) },
                        onPrestar = { onPrestar(libro.titulo) },
                        onEliminar = { onEliminar(libro) }
                    )
                }
                item { Spacer(Modifier.height(100.dp)) }
            }
        }
    }
}

// TarjetaLibro extendida con botón de eliminar
@Composable
private fun TarjetaLibroCompleta(
    libro: Libro,
    onMarcarDisponible: () -> Unit,
    onPrestar: () -> Unit,
    onEliminar: () -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    libro.titulo.first().uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    libro.titulo, fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    libro.autor,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "ISBN: ${libro.isbn} · ${if (libro.disponible) "Disponible" else "Prestado"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onMarcarDisponible) {
                Icon(
                    if (libro.disponible) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    null,
                    tint = if (libro.disponible) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onPrestar) {
                Icon(
                    Icons.Default.MenuBook, null,
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
            IconButton(onClick = onEliminar) {
                Icon(
                    Icons.Default.Delete, null,
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// ── Diálogo personalizado: formulario de nuevo libro ────────────────────────
@Composable
private fun DialogNuevoLibro(
    onDismiss: () -> Unit,
    onGuardar: (Libro) -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var autor by remember { mutableStateOf("") }
    var isbn by remember { mutableStateOf("") }

    val tituloValido = titulo.trim().length >= 2
    val autorValido = autor.trim().length >= 2
    val isbnValido = isbn.trim().length >= 7
    val valido = tituloValido && autorValido && isbnValido

    // Dialog (no AlertDialog) → contenido completamente personalizado
    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Nuevo libro",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título") },
                    leadingIcon = { Icon(Icons.Default.Book, null) },
                    isError = titulo.isNotEmpty() && !tituloValido,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                OutlinedTextField(
                    value = autor,
                    onValueChange = { autor = it },
                    label = { Text("Autor") },
                    leadingIcon = { Icon(Icons.Default.Person, null) },
                    isError = autor.isNotEmpty() && !autorValido,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                OutlinedTextField(
                    value = isbn,
                    onValueChange = { isbn = it },
                    label = { Text("ISBN") },
                    leadingIcon = { Icon(Icons.Default.QrCode, null) },
                    isError = isbn.isNotEmpty() && !isbnValido,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onGuardar(
                                Libro(
                                    id = System.currentTimeMillis().toInt(),
                                    titulo = titulo.trim(),
                                    autor = autor.trim(),
                                    isbn = isbn.trim(),
                                    disponible = true
                                )
                            )
                        },
                        enabled = valido
                    ) { Text("Guardar") }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Paso06_Preview() {
    MaterialTheme { Paso06_DialogosScreen() }
}