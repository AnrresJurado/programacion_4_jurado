package com.ute.components.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

fun calcularAdquisicionLibros(
    precioUnitarioTexto: String,
    cantidadEjemplaresTexto: String,
    tipoLectorTexto: String
): String {
    val precioUnitario = precioUnitarioTexto.toDoubleOrNull()
    val cantidadEjemplares = cantidadEjemplaresTexto.toDoubleOrNull()
    val tipoLector = tipoLectorTexto.toIntOrNull()

    if (precioUnitario == null || cantidadEjemplares == null || precioUnitario <= 0.0 || cantidadEjemplares <= 0.0) {
        return "Ingrese precio y cantidad de ejemplares mayores que cero"
    }

    if (tipoLector == null || tipoLector !in 1..3) {
        return "Tipo de lector inválido. Use 1 (General), 2 (Estudiante UTE) o 3 (Docente/Investigador)"
    }

    val subtotal = precioUnitario * cantidadEjemplares

    var porcentajeDescuento = when (tipoLector) {
        1 -> 0.0
        2 -> 0.05
        3 -> 0.15
        else -> 0.0
    }

    if (subtotal > 200.0) {
        porcentajeDescuento += 0.05
    }

    val descuentoAplicado = subtotal * porcentajeDescuento
    val totalFinal = subtotal - descuentoAplicado

    return "Subtotal: $%.2f\nDescuento aplicado: $%.2f\nTotal a pagar: $%.2f".format(
        subtotal,
        descuentoAplicado,
        totalFinal
    )
}

@Composable
fun EjercicioDescuentoCompra() {
    var precioLibro by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var tipoLector by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Calculadora de adquisición y descuento de libros",
            style = MaterialTheme.typography.titleMedium
        )
        OutlinedTextField(
            value = precioLibro,
            onValueChange = { precioLibro = it },
            label = { Text("Precio unitario del libro") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = cantidad,
            onValueChange = { cantidad = it },
            label = { Text("Cantidad de ejemplares") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = tipoLector,
            onValueChange = { tipoLector = it },
            label = { Text("Tipo de lector (1=General, 2=Estudiante UTE, 3=Docente)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                resultado = calcularAdquisicionLibros(precioLibro, cantidad, tipoLector)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calcular compra")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = resultado,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}