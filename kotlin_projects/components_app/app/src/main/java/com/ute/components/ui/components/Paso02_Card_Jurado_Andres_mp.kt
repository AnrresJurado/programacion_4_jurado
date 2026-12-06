package com.ute.components.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ute.components.models.Libro
import com.ute.components.models.librosDeMuestra

// ── Composable reutilizable — se usará desde el Paso 3 en adelante ───────────
@Composable
fun TarjetaLibro(
    libro: Libro,
    onClick: () -> Unit = {},
    onPrestar: () -> Unit = {},
    onMarcarDisponible: () -> Unit = {}
) {
    // ElevatedCard con onClick → toda la tarjeta es presionable
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ── Portada con inicial del título ───────────────────────────────
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = libro.titulo.first().uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(Modifier.width(12.dp))

            // ── Datos del libro ────────────────────────────────────────────
            // weight(1f) → esta Column toma el espacio sobrante del Row
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = libro.titulo,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = libro.autor,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                // AssistChip — etiqueta pequeña para ISBN y estado
                AssistChip(
                    onClick = {},
                    label = {
                        Text(
                            "ISBN ${libro.isbn} · ${if (libro.disponible) "Disponible" else "Prestado"}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                )
            }

            // ── Acciones rápidas ───────────────────────────────────────────
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onMarcarDisponible) {
                    Icon(
                        imageVector = if (libro.disponible) Icons.Default.Bookmark
                        else Icons.Default.BookmarkBorder,
                        contentDescription = if (libro.disponible) "Marcar como prestado"
                        else "Marcar como disponible",
                        tint = if (libro.disponible)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.error
                    )
                }
                IconButton(onClick = onPrestar) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "Ver detalle de préstamo",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

// ── Screen del paso 2: muestra las tarjetas con datos estáticos ──────────────
@Composable
fun Paso02_CardScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Paso 2 · Card y ElevatedCard (Catálogo)",
            style = MaterialTheme.typography.titleMedium
        )
        HorizontalDivider()

        Text(
            "ElevatedCard — ítem interactivo",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )

        // Mostramos los primeros 2 libros de la lista de muestra
        librosDeMuestra.take(2).forEach { libro ->
            TarjetaLibro(
                libro = libro,
                onClick = { /* En el Paso 6: navegar al detalle */ },
                onPrestar = { /* En el Paso 6: mostrar snackbar */ },
                onMarcarDisponible = { /* En el Paso 3: toggle en la lista */ }
            )
        }

        HorizontalDivider()
        Text(
            "Comparación de variantes",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )

        // Card plana
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                "Card — ficha sin elevación visible",
                Modifier.padding(16.dp)
            )
        }

        // ElevatedCard
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                "ElevatedCard — ficha destacada con sombra",
                Modifier.padding(16.dp)
            )
        }

        // OutlinedCard
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                "OutlinedCard — ficha de consulta con borde",
                Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Paso02_Preview() {
    MaterialTheme { Paso02_CardScreen() }
}