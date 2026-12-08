package com.example.apprecordatorios.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.apprecordatorios.Prioridad
import java.util.UUID

enum class SyncStatus {
    SYNCED,         // Confirmado con el servicio remoto
    PENDING,        // Creado o editado offline, pendiente de subir
    PENDING_DELETE, // Marcado para eliminar en el servidor
    ERROR           // Falló la última sincronización, requiere reintento
}

@Entity(
    tableName = "reminders",
    indices = [Index(value = ["remote_id"], unique = true)]
)
data class ReminderEntity(
    @PrimaryKey
    @ColumnInfo(name = "local_id")
    val localId: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "user_id")
    val userId: String = "",

    @ColumnInfo(name = "remote_id")
    val remoteId: Int? = null,

    @ColumnInfo(name = "titulo")
    val titulo: String,

    @ColumnInfo(name = "descripcion")
    val descripcion: String?,

    @ColumnInfo(name = "categoria")
    val categoria: String,

    @ColumnInfo(name = "prioridad")
    val prioridad: Prioridad,

    @ColumnInfo(name = "completado")
    val completado: Boolean = false,

    @ColumnInfo(name = "fecha_creacion")
    val fechaCreacion: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "sync_status")
    val syncStatus: SyncStatus = SyncStatus.PENDING
)