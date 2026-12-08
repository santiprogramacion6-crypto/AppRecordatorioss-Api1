package com.example.apprecordatorios

import com.example.apprecordatorios.data.local.SyncStatus
import java.util.UUID

enum class Prioridad {
    ALTA, MEDIA, BAJA
}

data class Recordatorio(
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val titulo: String,
    val categoria: String,
    val prioridad: Prioridad,
    val completado: Boolean = false,
    val descripcion: String? = null,
    val fechaCreacion: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING
)