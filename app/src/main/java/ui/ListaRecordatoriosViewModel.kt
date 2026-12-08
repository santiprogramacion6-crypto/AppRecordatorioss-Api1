package com.example.apprecordatorios.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apprecordatorios.Prioridad
import com.example.apprecordatorios.Recordatorio
import com.example.apprecordatorios.data.RecordatorioRepository
import com.example.apprecordatorios.data.SyncOutcome
import com.example.apprecordatorios.data.preferences.CriterioOrden
import com.example.apprecordatorios.data.preferences.UserPreferences
import com.example.apprecordatorios.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ListaRecordatoriosViewModel(
    private val repository: RecordatorioRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _userId = MutableStateFlow("")
    private val _sincronizando = MutableStateFlow(false)
    private val _mensajeRed = MutableStateFlow<String?>(null)

    val preferenciasFlow: StateFlow<UserPreferences> = preferencesRepository.preferenciasFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    fun setUserId(uid: String) {
        if (_userId.value != uid) {
            _userId.value = uid
            if (uid.isNotBlank()) {
                sincronizar()
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ListaRecordatoriosUiState> = combine(
        _userId.flatMapLatest { uid ->
            if (uid.isBlank()) flowOf(emptyList()) else repository.observarRecordatorios(uid)
        },
        preferenciasFlow,
        _sincronizando,
        _mensajeRed
    ) { lista: List<Recordatorio>, prefs: UserPreferences, sync: Boolean, msgRed: String? ->
        // 1. Filtrar completados según DataStore
        val filtrados = if (prefs.mostrarCompletados) {
            lista
        } else {
            lista.filter { !it.completado }
        }

        // 2. Ordenar según DataStore
        val ordenados = when (prefs.criterioOrden) {
            CriterioOrden.FECHA_DESC -> filtrados.sortedByDescending { it.fechaCreacion }
            CriterioOrden.TITULO -> filtrados.sortedBy { it.titulo.lowercase() }
            CriterioOrden.PRIORIDAD -> filtrados.sortedBy {
                when (it.prioridad) {
                    Prioridad.ALTA -> 0
                    Prioridad.MEDIA -> 1
                    Prioridad.BAJA -> 2
                }
            }
        }

        ListaRecordatoriosUiState.Contenido(
            recordatorios = ordenados,
            preferencias = prefs,
            sincronizando = sync,
            mensajeEstadoRed = msgRed
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ListaRecordatoriosUiState.Cargando
    )

    fun sincronizar() {
        val uid = _userId.value
        if (uid.isBlank() || _sincronizando.value) return
        viewModelScope.launch {
            _sincronizando.value = true
            when (val res = repository.sincronizar(uid)) {
                is SyncOutcome.Success -> _mensajeRed.value = null
                is SyncOutcome.OfflineOrError -> _mensajeRed.value = res.message
            }
            _sincronizando.value = false
        }
    }

    fun alternarCompletado(id: String) {
        viewModelScope.launch {
            repository.alternarCompletado(id)
        }
    }

    fun eliminarRecordatorio(id: String) {
        viewModelScope.launch {
            repository.eliminarRecordatorio(id)
        }
    }

    fun observarDetalle(id: String): Flow<Recordatorio?> = repository.observarPorId(id)

    // Acciones de DataStore
    fun cambiarTemaOscuro(habilitado: Boolean) {
        viewModelScope.launch { preferencesRepository.actualizarTemaOscuro(habilitado) }
    }

    fun cambiarMostrarCompletados(mostrar: Boolean) {
        viewModelScope.launch { preferencesRepository.actualizarMostrarCompletados(mostrar) }
    }

    fun cambiarCriterioOrden(criterio: CriterioOrden) {
        viewModelScope.launch { preferencesRepository.actualizarCriterioOrden(criterio) }
    }
}