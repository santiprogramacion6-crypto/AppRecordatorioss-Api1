package com.example.apprecordatorios.ui

import com.example.apprecordatorios.Prioridad
import com.example.apprecordatorios.Recordatorio
import com.example.apprecordatorios.data.preferences.UserPreferences

sealed interface ListaRecordatoriosUiState {
    data object Cargando : ListaRecordatoriosUiState
    data class Contenido(
        val recordatorios: List<Recordatorio>,
        val preferencias: UserPreferences = UserPreferences(),
        val sincronizando: Boolean = false,
        val mensajeEstadoRed: String? = null
    ) : ListaRecordatoriosUiState
}

data class CrearRecordatorioUiState(
    val idEdicion: String? = null,
    val titulo: String = "",
    val descripcion: String = "",
    val categoria: String = "Trabajo",
    val prioridad: Prioridad = Prioridad.MEDIA,
    val completado: Boolean = false,
    val errorTitulo: String? = null,
    val errorGeneral: String? = null,
    val enviando: Boolean = false,
    val guardado: Boolean = false
) {
    val formularioValido: Boolean
        get() = titulo.trim().length >= 4 && categoria.isNotBlank()
}