package com.ute.techdash.ui.ajustes

// 📁 Archivo → ui/ajustes/PantallaAjustes_Jurado_Andres_mp.kt
// ──────────────────────────────────────────────────────────────────
// Pantalla de ajustes de la biblioteca: modo de lectura nocturna,
// tamaño de texto en fichas bibliográficas, recordatorios de vencimiento
// de préstamos y perfil del lector/bibliotecario.
// ──────────────────────────────────────────────────────────────────

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAjustesBiblioteca() {
    val context = LocalContext.current
    val vm: AjustesViewModelBiblioteca = viewModel(factory = AjustesViewModelBiblioteca.factory(context))

    val modoNocturno      by vm.modoLecturaNocturna.collectAsStateWithLifecycle(false)
    val nombreLector      by vm.nombreLector.collectAsStateWithLifecycle("")
    val fuenteFicha       by vm.tamanioTextoFicha.collectAsStateWithLifecycle(16)
    val alertasActivas    by vm.alertasDevolucion.collectAsStateWithLifecycle(true)

    var nombreEdit        by remember(nombreLector) { mutableStateOf(nombreLector) }
    val snackbarState     = remember { SnackbarHostState() }
    val scope             = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajustes de Biblioteca", fontWeight = FontWeight.Bold) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarState) }
    ) { padding ->
        LazyColumn(
            modifier            = Modifier.padding(padding).fillMaxSize(),
            contentPadding      = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sección: Lectura y Catálogo
            item {
                Text(
                    text     = "Lectura y Catálogo",
                    style    = MaterialTheme.typography.labelLarge,
                    color    = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        // Toggle modo nocturno de lectura
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier          = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector        = if (modoNocturno) Icons.Default.DarkMode else Icons.Default.LightMode,
                                    contentDescription = null,
                                    tint               = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("Modo lectura nocturna", fontWeight = FontWeight.Medium)
                                    Text(
                                        text  = "Reduce la fatiga visual al consultar el catálogo",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked         = modoNocturno,
                                onCheckedChange = { vm.toggleModoLecturaNocturna(it) }
                            )
                        }

                        HorizontalDivider(Modifier.padding(vertical = 12.dp))

                        // Tamaño de fuente para fichas bibliográficas y sinopsis
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector        = Icons.Default.AutoStories,
                                contentDescription = null,
                                tint               = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text       = "Tamaño de texto en sinopsis: ${fuenteFicha}sp",
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Slider(
                            value         = fuenteFicha.toFloat(),
                            onValueChange = { vm.actualizarTamanioTexto(it.toInt()) },
                            valueRange    = 12f..24f,
                            steps         = 5,
                            modifier      = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("12sp", style = MaterialTheme.typography.labelSmall)
                            Text("24sp", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Sección: Préstamos y Notificaciones
            item {
                Text(
                    text     = "Préstamos y Devoluciones",
                    style    = MaterialTheme.typography.labelLarge,
                    color    = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                ElevatedCard(Modifier.fillMaxWidth()) {
                    Row(
                        modifier              = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier          = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector        = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint               = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Recordatorios de vencimiento", fontWeight = FontWeight.Medium)
                                Text(
                                    text  = "Avisar antes de la fecha límite de entrega",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked         = alertasActivas,
                            onCheckedChange = { vm.toggleAlertasDevolucion(it) }
                        )
                    }
                }
            }

            // Sección: Credencial del Lector / Bibliotecario
            item {
                Text(
                    text     = "Credencial de Biblioteca",
                    style    = MaterialTheme.typography.labelLarge,
                    color    = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value         = nombreEdit,
                            onValueChange = { nombreEdit = it },
                            label         = { Text("Nombre del lector o bibliotecario") },
                            leadingIcon   = { Icon(Icons.Default.Badge, null) },
                            singleLine    = true,
                            modifier      = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick  = {
                                vm.actualizarNombreLector(nombreEdit)
                                scope.launch {
                                    snackbarState.showSnackbar("Credencial actualizada correctamente")
                                }
                            },
                            enabled  = nombreEdit.isNotBlank() && nombreEdit != nombreLector,
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Guardar cambios")
                        }
                    }
                }
            }

            // Sección: Cierre de Sesión
            item {
                OutlinedButton(
                    onClick = {
                        vm.cerrarSesionBiblioteca()
                        scope.launch {
                            snackbarState.showSnackbar("Sesión de biblioteca cerrada — credenciales limpiadas")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors   = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Logout, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Cerrar sesión de biblioteca")
                }
            }
        }
    }
}