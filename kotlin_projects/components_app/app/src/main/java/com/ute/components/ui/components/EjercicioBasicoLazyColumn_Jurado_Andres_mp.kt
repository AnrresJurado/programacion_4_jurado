package com.ute.components.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

@Composable
fun EjercicioBasicoLazyColumn() {
    val codigosEjemplar = (1..20).toList()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(codigosEjemplar) { codigo ->
            // Condicional simple por cada ejemplar de la lista
            val esPar = codigo % 2 == 0
            Text(
                text = "Ejemplar #$codigo → ${if (esPar) "Sala general (Par)" else "Préstamo a domicilio (Impar)"}",
                color = if (esPar) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error
            )
        }
    }
}