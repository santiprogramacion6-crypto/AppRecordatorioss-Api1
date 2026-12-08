package com.example.apprecordatorios.data.local

import androidx.room.TypeConverter
import com.example.apprecordatorios.Prioridad

class DatabaseConverters {

    @TypeConverter
    fun fromPrioridad(prioridad: Prioridad): String = prioridad.name

    @TypeConverter
    fun toPrioridad(valor: String): Prioridad =
        Prioridad.entries.find { it.name == valor } ?: Prioridad.MEDIA

    @TypeConverter
    fun fromSyncStatus(status: SyncStatus): String = status.name

    @TypeConverter
    fun toSyncStatus(valor: String): SyncStatus =
        SyncStatus.entries.find { it.name == valor } ?: SyncStatus.PENDING
}