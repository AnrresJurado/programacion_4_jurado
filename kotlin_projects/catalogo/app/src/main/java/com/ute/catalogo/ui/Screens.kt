package com.ute.catalogo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ute.catalogo.model.productosDeMuestra

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Paso06_CompletoScreen() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catálogo - Paso 06 Completo") }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(productosDeMuestra) { producto ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(text = producto.nombre, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Categoría: ${producto.categoria}", style = MaterialTheme.typography.bodyMedium)
                        Text(text = "Precio: \$${producto.precio}", style = MaterialTheme.typography.bodyMedium)
                        Text(text = "Stock: ${producto.stock}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}


@Composable
fun Paso04_DetalleScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Paso 04: Detalle")
    }
}

@Composable
fun Paso05_RetrofitScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Paso 05: Retrofit")
    }
}
