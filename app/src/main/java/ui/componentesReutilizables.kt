package com.example.apprecordatorios.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.apprecordatorios.Prioridad
import com.example.apprecordatorios.Recordatorio

// 1. Componente reutilizable para representar cada recordatorio
@Composable
fun RecordatorioCard(
    recordatorio: Recordatorio,
    onClick: () -> Unit,
    onToggleCompletado: () -> Unit,
    onEliminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Checkbox(
                checked = recordatorio.completado,
                onCheckedChange = { onToggleCompletado() }
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = recordatorio.titulo,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Categoría: ${recordatorio.categoria} • Prioridad: ${recordatorio.prioridad.name}",
                    style = MaterialTheme.typography.bodySmall
                )
                val etiquetaSync = when (recordatorio.syncStatus) {
                    com.example.apprecordatorios.data.local.SyncStatus.SYNCED -> "✓ Sincronizado"
                    com.example.apprecordatorios.data.local.SyncStatus.PENDING -> "⏳ Pendiente de sincronización"
                    com.example.apprecordatorios.data.local.SyncStatus.ERROR -> "⚠ Error al sincronizar"
                    com.example.apprecordatorios.data.local.SyncStatus.PENDING_DELETE -> "Eliminando..."
                }
                Text(
                    text = etiquetaSync,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            IconButton(onClick = onEliminar) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar recordatorio",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// 2. Componente reutilizable para comunicar Carga, Vacío o Error con reintento
@Composable
fun EstadoListaView(
    cargando: Boolean = false,
    mensajeVacio: String? = null,
    mensajeError: String? = null,
    onReintentar: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        when {
            cargando -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = "Cargando recordatorios...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            mensajeError != null -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = mensajeError,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                    if (onReintentar != null) {
                        Button(onClick = onReintentar) {
                            Text("Reintentar")
                        }
                    }
                }
            }
            mensajeVacio != null -> {
                Text(
                    text = mensajeVacio,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// 3. Componente controlled para campos de texto del formulario
@Composable
fun CampoTextoControlado(
    valor: String,
    alCambiarValor: (String) -> Unit,
    etiqueta: String,
    mensajeError: String? = null,
    unaSolaLinea: Boolean = true,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiarValor,
        label = { Text(etiqueta) },
        isError = mensajeError != null,
        supportingText = {
            if (mensajeError != null) {
                Text(text = mensajeError)
            }
        },
        singleLine = unaSolaLinea,
        modifier = modifier.fillMaxWidth()
    )
}