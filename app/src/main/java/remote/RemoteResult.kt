package com.example.apprecordatorios.data.remote

sealed interface RemoteResult<out T> {
    data class Success<T>(val data: T) : RemoteResult<T>
    data class ClientError(val code: Int, val message: String) : RemoteResult<Nothing> // Errores 4xx
    data class ServerError(val code: Int, val message: String) : RemoteResult<Nothing> // Errores 5xx
    data object TimeoutError : RemoteResult<Nothing>
    data object NetworkError : RemoteResult<Nothing> // Sin conexión
}