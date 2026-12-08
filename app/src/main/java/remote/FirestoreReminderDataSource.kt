package com.example.apprecordatorios.data.remote

import com.example.apprecordatorios.Prioridad
import com.example.apprecordatorios.data.local.ReminderEntity
import com.example.apprecordatorios.data.local.SyncStatus
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.tasks.await

class FirestoreReminderDataSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    suspend fun fetchReminders(userId: String): RemoteResult<List<ReminderEntity>> {
        if (userId.isBlank()) return RemoteResult.Success(emptyList())
        return try {
            val snapshot = firestore
                .collection("users")
                .document(userId)
                .collection("reminders")
                .get()
                .await()

            val entidades = snapshot.documents.mapNotNull { doc ->
                val id = doc.getString("id") ?: doc.id
                val titulo = doc.getString("titulo") ?: return@mapNotNull null
                val descripcion = doc.getString("descripcion")
                val categoria = doc.getString("categoria") ?: "General"
                val prioridadStr = doc.getString("prioridad") ?: Prioridad.MEDIA.name
                val prioridadSegura = runCatching { Prioridad.valueOf(prioridadStr) }.getOrDefault(Prioridad.MEDIA)
                val completado = doc.getBoolean("completado") ?: false
                val fechaCreacion = doc.getLong("fechaCreacion") ?: System.currentTimeMillis()

                ReminderEntity(
                    localId = id,
                    userId = userId,
                    remoteId = null,
                    titulo = titulo,
                    descripcion = descripcion,
                    categoria = categoria,
                    prioridad = prioridadSegura,
                    completado = completado,
                    fechaCreacion = fechaCreacion,
                    syncStatus = SyncStatus.SYNCED
                )
            }

            RemoteResult.Success(entidades)
        } catch (e: Exception) {
            manejarExcepcionFirestore(e)
        }
    }

    suspend fun saveReminder(entity: ReminderEntity): RemoteResult<Unit> {
        if (entity.userId.isBlank()) return RemoteResult.ClientError(400, "Usuario no especificado.")
        return try {
            val datos = mapOf(
                "id" to entity.localId,
                "userId" to entity.userId,
                "titulo" to entity.titulo,
                "descripcion" to entity.descripcion,
                "categoria" to entity.categoria,
                "prioridad" to entity.prioridad.name,
                "completado" to entity.completado,
                "fechaCreacion" to entity.fechaCreacion
            )

            firestore
                .collection("users")
                .document(entity.userId)
                .collection("reminders")
                .document(entity.localId)
                .set(datos)
                .await()

            RemoteResult.Success(Unit)
        } catch (e: Exception) {
            manejarExcepcionFirestore(e)
        }
    }

    suspend fun deleteReminder(localId: String, userId: String): RemoteResult<Unit> {
        if (userId.isBlank()) return RemoteResult.ClientError(400, "Usuario no especificado.")
        return try {
            firestore
                .collection("users")
                .document(userId)
                .collection("reminders")
                .document(localId)
                .delete()
                .await()

            RemoteResult.Success(Unit)
        } catch (e: Exception) {
            manejarExcepcionFirestore(e)
        }
    }

    private fun <T> manejarExcepcionFirestore(e: Exception): RemoteResult<T> {
        return when (e) {
            is FirebaseFirestoreException -> {
                when (e.code) {
                    FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                        RemoteResult.ClientError(403, "Permiso denegado: No tienes acceso a los recordatorios de esta cuenta.")
                    FirebaseFirestoreException.Code.UNAVAILABLE ->
                        RemoteResult.NetworkError
                    else ->
                        RemoteResult.ServerError(500, e.message ?: "Error de servidor en Firestore (${e.code}).")
                }
            }
            is FirebaseNetworkException -> RemoteResult.NetworkError
            else -> RemoteResult.ServerError(500, e.message ?: "Error inesperado al conectar con Firestore.")
        }
    }
}