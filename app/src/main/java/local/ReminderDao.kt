package com.example.apprecordatorios.data.local

import androidx.room.*
import com.example.apprecordatorios.Prioridad
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    // Consulta principal reactiva aislada por usuario (excluye los marcados para borrar)
    @Query("SELECT * FROM reminders WHERE user_id = :userId AND sync_status != 'PENDING_DELETE' ORDER BY fecha_creacion DESC")
    fun observarTodos(userId: String): Flow<List<ReminderEntity>>

    // Consulta filtrada por prioridad y aislada por usuario
    @Query("SELECT * FROM reminders WHERE user_id = :userId AND prioridad = :prioridad AND sync_status != 'PENDING_DELETE' ORDER BY fecha_creacion DESC")
    fun observarPorPrioridad(userId: String, prioridad: Prioridad): Flow<List<ReminderEntity>>

    // Consulta reactiva por identificador local
    @Query("SELECT * FROM reminders WHERE local_id = :localId LIMIT 1")
    fun observarPorId(localId: String): Flow<ReminderEntity?>

    @Query("SELECT * FROM reminders WHERE local_id = :localId LIMIT 1")
    suspend fun obtenerPorId(localId: String): ReminderEntity?

    @Query("SELECT * FROM reminders WHERE remote_id = :remoteId AND user_id = :userId LIMIT 1")
    suspend fun obtenerPorRemoteId(remoteId: Int, userId: String): ReminderEntity?

    // Registros pendientes de sincronización hacia el servidor aislados por usuario
    @Query("SELECT * FROM reminders WHERE user_id = :userId AND sync_status IN ('PENDING', 'PENDING_DELETE', 'ERROR')")
    suspend fun obtenerPendientesDeSincronizacion(userId: String): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarOActualizar(reminder: ReminderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarOActualizarTodos(reminders: List<ReminderEntity>)

    @Update
    suspend fun actualizar(reminder: ReminderEntity)

    @Delete
    suspend fun eliminarFisicamente(reminder: ReminderEntity)

    @Query("DELETE FROM reminders")
    suspend fun borrarTodo()

    // Manejo de registros remotos eliminados para evitar reimportaciones desde mock APIs
    @Query("SELECT remoteId FROM deleted_reminders")
    suspend fun obtenerIdsRemotosEliminados(): List<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun registrarEliminadoRemoto(deleted: DeletedReminderEntity)

    @Query("DELETE FROM deleted_reminders")
    suspend fun borrarRemotosEliminados()
}