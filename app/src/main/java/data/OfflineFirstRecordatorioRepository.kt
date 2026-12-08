package com.example.apprecordatorios.data

import com.example.apprecordatorios.Recordatorio
import com.example.apprecordatorios.data.local.ReminderDao
import com.example.apprecordatorios.data.local.SyncStatus
import com.example.apprecordatorios.data.remote.FirestoreReminderDataSource
import com.example.apprecordatorios.data.remote.RemoteResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface SyncOutcome {
    data object Success : SyncOutcome
    data class OfflineOrError(val message: String) : SyncOutcome
}

interface RecordatorioRepository {
    fun observarRecordatorios(userId: String): Flow<List<Recordatorio>>
    fun observarPorId(id: String): Flow<Recordatorio?>
    suspend fun guardarRecordatorio(recordatorio: Recordatorio, userId: String)
    suspend fun alternarCompletado(id: String)
    suspend fun eliminarRecordatorio(id: String)
    suspend fun sincronizar(userId: String): SyncOutcome
    suspend fun limpiarCacheLocal()
}

class OfflineFirstRecordatorioRepository(
    private val dao: ReminderDao,
    private val firestoreDataSource: FirestoreReminderDataSource = FirestoreReminderDataSource()
) : RecordatorioRepository {

    private val syncMutex = Mutex()

    override fun observarRecordatorios(userId: String): Flow<List<Recordatorio>> =
        dao.observarTodos(userId).map { entities -> entities.map { it.toDomain() } }

    override fun observarPorId(id: String): Flow<Recordatorio?> =
        dao.observarPorId(id).map { it?.toDomain() }

    override suspend fun guardarRecordatorio(recordatorio: Recordatorio, userId: String) {
        val existente = dao.obtenerPorId(recordatorio.id)
        val entidad = recordatorio.toEntity(
            currentUserId = userId,
            remoteId = existente?.remoteId,
            status = SyncStatus.PENDING
        )
        dao.insertarOActualizar(entidad)
        sincronizar(userId)
    }

    override suspend fun alternarCompletado(id: String) {
        val actual = dao.obtenerPorId(id) ?: return
        val actualizada = actual.copy(
            completado = !actual.completado,
            fechaCreacion = System.currentTimeMillis(),
            syncStatus = SyncStatus.PENDING
        )
        dao.actualizar(actualizada)
        sincronizar(actual.userId)
    }

    override suspend fun eliminarRecordatorio(id: String) {
        val actual = dao.obtenerPorId(id) ?: return
        val marcadaEliminar = actual.copy(syncStatus = SyncStatus.PENDING_DELETE)
        dao.actualizar(marcadaEliminar)
        sincronizar(actual.userId)
    }

    override suspend fun limpiarCacheLocal() {
        dao.borrarTodo()
        dao.borrarRemotosEliminados()
    }

    override suspend fun sincronizar(userId: String): SyncOutcome = syncMutex.withLock {
        if (userId.isBlank()) return SyncOutcome.Success

        var huboErrorRed = false
        var mensajeError = ""

        // 1. Subir cambios locales pendientes hacia Firestore (users/{userId}/reminders/{localId})
        val pendientes = dao.obtenerPendientesDeSincronizacion(userId)
        for (item in pendientes) {
            if (item.syncStatus == SyncStatus.PENDING_DELETE) {
                when (firestoreDataSource.deleteReminder(item.localId, userId)) {
                    is RemoteResult.Success, is RemoteResult.ClientError -> {
                        dao.eliminarFisicamente(item)
                    }
                    is RemoteResult.NetworkError, is RemoteResult.TimeoutError, is RemoteResult.ServerError -> {
                        huboErrorRed = true
                        mensajeError = "Modo sin conexión: Borrado pendiente de sincronizar."
                    }
                }
            } else {
                // PENDING o ERROR -> upsert en Firestore
                when (val res = firestoreDataSource.saveReminder(item)) {
                    is RemoteResult.Success -> {
                        dao.actualizar(item.copy(syncStatus = SyncStatus.SYNCED))
                    }
                    is RemoteResult.ClientError -> {
                        dao.actualizar(item.copy(syncStatus = SyncStatus.ERROR))
                        huboErrorRed = true
                        mensajeError = res.message
                    }
                    is RemoteResult.NetworkError, is RemoteResult.TimeoutError, is RemoteResult.ServerError -> {
                        huboErrorRed = true
                        mensajeError = "Modo sin conexión: Los cambios se guardaron en el dispositivo."
                    }
                }
            }
        }

        // 2. Descargar novedades desde Firestore (users/{userId}/reminders) y mezclarlas en Room
        when (val descarga = firestoreDataSource.fetchReminders(userId)) {
            is RemoteResult.Success -> {
                descarga.data.forEach { remoto ->
                    val local = dao.obtenerPorId(remoto.localId)
                    if (local == null) {
                        dao.insertarOActualizar(remoto)
                    } else if (local.syncStatus == SyncStatus.SYNCED) {
                        dao.insertarOActualizar(remoto)
                    }
                }
            }
            is RemoteResult.ClientError -> {
                huboErrorRed = true
                if (mensajeError.isEmpty()) mensajeError = descarga.message
            }
            is RemoteResult.NetworkError, is RemoteResult.TimeoutError -> {
                huboErrorRed = true
                if (mensajeError.isEmpty()) mensajeError = "Trabajando sin conexión. Se muestran datos guardados en el teléfono."
            }
            is RemoteResult.ServerError -> {
                huboErrorRed = true
                if (mensajeError.isEmpty()) mensajeError = descarga.message
            }
        }

        return if (huboErrorRed) SyncOutcome.OfflineOrError(mensajeError) else SyncOutcome.Success
    }
}