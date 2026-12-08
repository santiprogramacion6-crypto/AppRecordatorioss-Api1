package com.example.apprecordatorios.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// Instancia única (Singleton) a nivel de Context
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "recordatorios_preferences"
)

// Criterios de ordenamiento soportados
enum class CriterioOrden {
    FECHA_DESC,
    PRIORIDAD,
    TITULO;

    companion object {
        // Si llega un valor corrupto o desconocido en disco, vuelve al predeterminado sin fallar
        fun fromStringSafe(valor: String?): CriterioOrden {
            return entries.find { it.name == valor } ?: FECHA_DESC
        }
    }
}

// Modelo propio de preferencias con valores predeterminados seguros
data class UserPreferences(
    val temaOscuro: Boolean = false,
    val mostrarCompletados: Boolean = true,
    val criterioOrden: CriterioOrden = CriterioOrden.FECHA_DESC
)

class UserPreferencesRepository(context: Context) {

    private val dataStore = context.applicationContext.dataStore

    // Claves tipadas
    private object Keys {
        val TEMA_OSCURO = booleanPreferencesKey("tema_oscuro")
        val MOSTRAR_COMPLETADOS = booleanPreferencesKey("mostrar_completados")
        val CRITERIO_ORDEN = stringPreferencesKey("criterio_orden")
    }

    // Flujo reactivo con manejo controlado de errores de lectura
    val preferenciasFlow: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferences(
                temaOscuro = prefs[Keys.TEMA_OSCURO] ?: false,
                mostrarCompletados = prefs[Keys.MOSTRAR_COMPLETADOS] ?: true,
                criterioOrden = CriterioOrden.fromStringSafe(prefs[Keys.CRITERIO_ORDEN])
            )
        }

    // Funciones suspendidas para modificar cada preferencia sin bloquear el hilo principal
    suspend fun actualizarTemaOscuro(habilitado: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.TEMA_OSCURO] = habilitado
        }
    }

    suspend fun actualizarMostrarCompletados(mostrar: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.MOSTRAR_COMPLETADOS] = mostrar
        }
    }

    suspend fun actualizarCriterioOrden(criterio: CriterioOrden) {
        dataStore.edit { prefs ->
            prefs[Keys.CRITERIO_ORDEN] = criterio.name
        }
    }
}