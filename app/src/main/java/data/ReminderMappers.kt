package com.example.apprecordatorios.data

import com.example.apprecordatorios.Prioridad
import com.example.apprecordatorios.Recordatorio
import com.example.apprecordatorios.data.local.ReminderEntity
import com.example.apprecordatorios.data.local.SyncStatus
import com.example.apprecordatorios.data.remote.ReminderDto

// Entity (Room) -> Dominio / UI
fun ReminderEntity.toDomain(): Recordatorio = Recordatorio(
    id = localId,
    userId = userId,
    titulo = titulo,
    categoria = categoria,
    prioridad = prioridad,
    completado = completado,
    descripcion = descripcion,
    fechaCreacion = fechaCreacion,
    syncStatus = syncStatus
)

// Dominio -> Entity (Room)
fun Recordatorio.toEntity(
    currentUserId: String = userId,
    remoteId: Int? = null,
    status: SyncStatus = syncStatus
): ReminderEntity = ReminderEntity(
    localId = id,
    userId = currentUserId,
    remoteId = remoteId,
    titulo = titulo,
    descripcion = descripcion,
    categoria = categoria,
    prioridad = prioridad,
    completado = completado,
    fechaCreacion = fechaCreacion,
    syncStatus = status
)

// Entity (Room) -> DTO (Retrofit)
fun ReminderEntity.toDto(): ReminderDto = ReminderDto(
    id = remoteId,
    title = titulo,
    description = descripcion,
    category = categoria,
    priority = prioridad.name,
    completed = completado,
    updatedAt = fechaCreacion
)

// DTO (Retrofit) -> Entity (Room) con valores seguros ante campos nulos/desconocidos
fun ReminderDto.toEntity(currentUserId: String, existingLocalId: String? = null): ReminderEntity {
    val prioridadSegura = runCatching {
        Prioridad.valueOf(priority?.uppercase() ?: "")
    }.getOrDefault(Prioridad.MEDIA)

    return ReminderEntity(
        localId = existingLocalId ?: java.util.UUID.randomUUID().toString(),
        userId = currentUserId,
        remoteId = id,
        titulo = title.ifBlank { "Recordatorio remoto" },
        descripcion = description,
        categoria = category ?: "General",
        prioridad = prioridadSegura,
        completado = completed,
        fechaCreacion = updatedAt ?: System.currentTimeMillis(),
        syncStatus = SyncStatus.SYNCED
    )
}