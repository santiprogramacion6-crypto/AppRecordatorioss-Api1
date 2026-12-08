package com.example.apprecordatorios.data.auth

sealed interface AuthState {
    data object Cargando : AuthState
    data class Autenticado(val uid: String, val email: String?) : AuthState
    data object NoAutenticado : AuthState
    data class Error(val mensaje: String) : AuthState
}