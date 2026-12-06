package com.ute.components.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EjercicioBasicoScaffold() {
    var diasPrestamo1 by remember { mutableStateOf("") }
    var diasPrestamo2 by remember { mutableStateOf("") }
    val promedioDias = ((diasPrestamo1.toDoubleOrNull() ?: 0.0) + (diasPrestamo2.toDoubleOrNull() ?: 0.0)) / 2

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Promedio de días de préstamo") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)   // obligatorio en este ejemplo simple
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = diasPrestamo1,
                onValueChange = { diasPrestamo1 = it },
                label = { Text("Días préstamo libro 1") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = diasPrestamo2,
                onValueChange = { diasPrestamo2 = it },
                label = { Text("Días préstamo libro 2") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Text(
                if (promedioDias >= 7.0) "Dentro del plazo permitido ✓ (${"%.2f".format(promedioDias)} días)"
                else "Plazo corto / devolución rápida ✗ (${"%.2f".format(promedioDias)} días)"
            )
        }
    }
}