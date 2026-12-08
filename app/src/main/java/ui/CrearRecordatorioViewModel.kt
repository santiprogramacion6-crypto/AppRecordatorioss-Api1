package com.example.apprecordatorios.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apprecordatorios.Prioridad
import com.example.apprecordatorios.Recordatorio
import com.example.apprecordatorios.data.RecordatorioRepository
import com.example.apprecordatorios.data.local.SyncStatus
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class CrearRecordatorioViewModel(
    private val repository: RecordatorioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CrearRecordatorioUiState())
    val uiState: StateFlow<CrearRecordatorioUiState> = _uiState.asStateFlow()

    fun cargarParaEdicion(id: String?) {
        if (id == null) {
            _uiState.value = CrearRecordatorioUiState()
            return
        }
        viewModelScope.launch {
            val existente = repository.observarPorId(id).firstOrNull()
            if (existente != null) {
                _uiState.value = CrearRecordatorioUiState(
                    idEdicion = existente.id,
                    titulo = existente.titulo,
                    descripcion = existente.descripcion ?: "",
                    categoria = existente.categoria,
                    prioridad = existente.prioridad,
                    completado = existente.completado
                )
            }
        }
    }

    fun actualizarTitulo(nuevoTitulo: String) {
        val error = if (nuevoTitulo.trim().length < 4) "Ingresá al menos cuatro caracteres" else null
        _uiState.update { it.copy(titulo = nuevoTitulo, errorTitulo = error) }
    }

    fun actualizarDescripcion(nuevaDesc: String) {
        _uiState.update { it.copy(descripcion = nuevaDesc) }
    }

    fun actualizarCategoria(nuevaCat: String) {
        _uiState.update { it.copy(categoria = nuevaCat) }
    }

    fun actualizarPrioridad(nuevaPrio: Prioridad) {
        _uiState.update { it.copy(prioridad = nuevaPrio) }
    }

    fun guardarRecordatorio(userId: String) {
        val actual = _uiState.value
        if (!actual.formularioValido || actual.enviando) return

        viewModelScope.launch {
            _uiState.update { it.copy(enviando = true) }
            val registro = Recordatorio(
                id = actual.idEdicion ?: UUID.randomUUID().toString(),
                userId = userId,
                titulo = actual.titulo.trim(),
                categoria = actual.categoria,
                prioridad = actual.prioridad,
                completado = actual.completado,
                descripcion = actual.descripcion.trim().ifEmpty { null },
                fechaCreacion = System.currentTimeMillis(),
                syncStatus = SyncStatus.PENDING
            )
            repository.guardarRecordatorio(registro, userId)
            _uiState.update { it.copy(enviando = false, guardado = true) }
        }
    }

    fun reiniciarEstadoGuardado() {
        _uiState.value = CrearRecordatorioUiState()
    }
}