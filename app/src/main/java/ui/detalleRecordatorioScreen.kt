package com.example.apprecordatorios.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.apprecordatorios.Recordatorio

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleRecordatorioScreen(
    recordatorio: Recordatorio?,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    onVolver: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Recordatorio") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (recordatorio == null) {
            EstadoListaView(
                mensajeVacio = "Registro no disponible.",
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(recordatorio.titulo, style = MaterialTheme.typography.headlineSmall)
                        HorizontalDivider()
                        Text("Categoría: ${recordatorio.categoria}")
                        Text("Prioridad: ${recordatorio.prioridad.name}")
                        Text("Estado: ${if (recordatorio.completado) "Completado" else "Pendiente"}")
                        Text("Sincronización: ${recordatorio.syncStatus.name}")
                        Text("Descripción: ${recordatorio.descripcion ?: "Sin descripción"}")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(onClick = onEditar, modifier = Modifier.weight(1f)) {
                        Text("Editar")
                    }
                    OutlinedButton(onClick = onEliminar, modifier = Modifier.weight(1f)) {
                        Text("Eliminar")
                    }
                }
            }
        }
    }
}