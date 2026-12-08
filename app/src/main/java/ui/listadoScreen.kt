package com.example.apprecordatorios.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.apprecordatorios.data.preferences.CriterioOrden

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListadoScreen(
    viewModel: ListaRecordatoriosViewModel,
    onCrearRecordatorio: () -> Unit,
    onRecordatorioClick: (String) -> Unit,
    onCerrarSesion: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recordatorios Local-First") },
                actions = {
                    IconButton(onClick = { viewModel.sincronizar() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Sincronizar")
                    }
                    IconButton(onClick = onCerrarSesion) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCrearRecordatorio) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo recordatorio")
            }
        }
    ) { innerPadding ->
        when (val estado = uiState) {
            is ListaRecordatoriosUiState.Cargando -> {
                EstadoListaView(cargando = true, modifier = Modifier.padding(innerPadding))
            }
            is ListaRecordatoriosUiState.Contenido -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (estado.sincronizando) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }

                    // Banner de aviso offline / error recuperable sin perder la lista local
                    estado.mensajeEstadoRed?.let { mensaje ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = mensaje,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }

                    // Controles de Preferencias DataStore
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = estado.preferencias.temaOscuro,
                            onClick = { viewModel.cambiarTemaOscuro(!estado.preferencias.temaOscuro) },
                            label = { Text(if (estado.preferencias.temaOscuro) "Oscuro" else "Claro") }
                        )
                        FilterChip(
                            selected = estado.preferencias.mostrarCompletados,
                            onClick = { viewModel.cambiarMostrarCompletados(!estado.preferencias.mostrarCompletados) },
                            label = { Text("Completados") }
                        )
                        FilterChip(
                            selected = estado.preferencias.criterioOrden == CriterioOrden.PRIORIDAD,
                            onClick = {
                                val siguiente = if (estado.preferencias.criterioOrden == CriterioOrden.PRIORIDAD)
                                    CriterioOrden.FECHA_DESC else CriterioOrden.PRIORIDAD
                                viewModel.cambiarCriterioOrden(siguiente)
                            },
                            label = { Text("Orden: ${estado.preferencias.criterioOrden.name}") }
                        )
                    }

                    if (estado.recordatorios.isEmpty()) {
                        EstadoListaView(
                            mensajeVacio = "No hay recordatorios para mostrar. Presioná + para crear uno."
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(
                                items = estado.recordatorios,
                                key = { it.id }
                            ) { item ->
                                RecordatorioCard(
                                    recordatorio = item,
                                    onClick = { onRecordatorioClick(item.id) },
                                    onToggleCompletado = { viewModel.alternarCompletado(item.id) },
                                    onEliminar = { viewModel.eliminarRecordatorio(item.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}