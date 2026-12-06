package com.ute.components.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun Paso01_TextFieldScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            "Paso 1 · TextField y OutlinedTextField (Biblioteca)",
            style = MaterialTheme.typography.titleMedium
        )
        HorizontalDivider()

        DemoBusquedaLibro()
        HorizontalDivider()
        DemoFormularioRegistroLibro()
    }
}

// ── Demo 1: campo de búsqueda de libros con limpiar ──────────────────────────
@Composable
private fun DemoBusquedaLibro() {
    var busqueda by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Búsqueda de libros con ícono y botón limpiar",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            placeholder = { Text("Buscar libro, autor o ISBN...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            // trailingIcon solo aparece cuando hay texto — evita un ícono permanente inútil
            trailingIcon = {
                if (busqueda.isNotEmpty()) {
                    IconButton(onClick = { busqueda = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpiar búsqueda")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // El texto de ayuda refleja el estado en tiempo real
        Text(
            text = if (busqueda.isBlank()) "Escribe un título o autor para filtrar"
            else "Buscando en catálogo: \"$busqueda\"",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ── Demo 2: formulario de registro de libro con validación completa ──────────
@Composable
private fun DemoFormularioRegistroLibro() {
    var titulo by remember { mutableStateOf("") }
    var correoResponsable by remember { mutableStateOf("") }
    var isbn by remember { mutableStateOf("") }
    var claveAcceso by remember { mutableStateOf("") }
    var verClave by remember { mutableStateOf(false) }

    // Validaciones derivadas del estado — se recalculan en cada recomposición
    val tituloValido = titulo.trim().length >= 2
    val correoValido = correoResponsable.contains("@") && correoResponsable.contains(".")
    val isbnValido = isbn.length >= 7 && isbn.all { it.isDigit() || it == '-' || it == ' ' }
    val claveValida = claveAcceso.length >= 8

    val formularioValido = tituloValido && correoValido && isbnValido && claveValida

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "Formulario de registro de libro",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        // Título — validación básica de longitud
        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            label = { Text("Título del libro") },
            leadingIcon = { Icon(Icons.Default.Book, contentDescription = null) },
            isError = titulo.isNotEmpty() && !tituloValido,
            supportingText = {
                when {
                    titulo.isNotEmpty() && !tituloValido ->
                        Text("Mínimo 2 caracteres", color = MaterialTheme.colorScheme.error)
                    tituloValido ->
                        Text("✓ Título válido", color = MaterialTheme.colorScheme.primary)
                    else -> Text("Requerido")
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Correo de contacto/catalogador
        OutlinedTextField(
            value = correoResponsable,
            onValueChange = { correoResponsable = it },
            label = { Text("Correo del bibliotecario o editorial") },
            placeholder = { Text("biblioteca@ute.edu.ec") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            isError = correoResponsable.isNotEmpty() && !correoValido,
            supportingText = {
                if (correoResponsable.isNotEmpty() && !correoValido)
                    Text(
                        "Formato inválido (requiere @ y dominio)",
                        color = MaterialTheme.colorScheme.error
                    )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // ISBN
        OutlinedTextField(
            value = isbn,
            onValueChange = { isbn = it },
            label = { Text("ISBN") },
            placeholder = { Text("978-0132350884") },
            leadingIcon = { Icon(Icons.Default.QrCode, contentDescription = null) },
            isError = isbn.isNotEmpty() && !isbnValido,
            supportingText = {
                if (isbn.isNotEmpty() && !isbnValido)
                    Text(
                        "Mínimo 7 caracteres numéricos o guiones",
                        color = MaterialTheme.colorScheme.error
                    )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Clave de autorización de inventario
        OutlinedTextField(
            value = claveAcceso,
            onValueChange = { claveAcceso = it },
            label = { Text("Clave de inventario") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { verClave = !verClave }) {
                    Icon(
                        imageVector = if (verClave) Icons.Default.VisibilityOff
                        else Icons.Default.Visibility,
                        contentDescription = if (verClave) "Ocultar clave"
                        else "Mostrar clave"
                    )
                }
            },
            visualTransformation = if (verClave) VisualTransformation.None
            else PasswordVisualTransformation(),
            isError = claveAcceso.isNotEmpty() && !claveValida,
            supportingText = {
                Text(
                    text = "${claveAcceso.length}/8 caracteres mínimos",
                    color = if (claveValida) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { /* Paso 6: mostrará un diálogo de confirmación */ },
            enabled = formularioValido,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (formularioValido) "Guardar libro ✓" else "Completa todos los campos")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Paso01_Preview() {
    MaterialTheme { Paso01_TextFieldScreen() }
}