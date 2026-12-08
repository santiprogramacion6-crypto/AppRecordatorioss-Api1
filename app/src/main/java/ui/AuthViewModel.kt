package com.example.apprecordatorios.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apprecordatorios.data.auth.AuthRepository
import com.example.apprecordatorios.data.auth.AuthState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val email: String = "",
    val pass: String = "",
    val esRegistro: Boolean = false,
    val cargando: Boolean = false,
    val errorEmail: String? = null,
    val errorPass: String? = null,
    val errorGeneral: String? = null
) {
    val formularioValido: Boolean
        get() = email.isNotBlank() && email.contains("@") && pass.length >= 6
}

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val estadoAuth: StateFlow<AuthState> = authRepository.estadoAuth

    fun actualizarEmail(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                errorEmail = if (email.isNotBlank() && !email.contains("@")) "Ingresá un correo electrónico válido" else null,
                errorGeneral = null
            )
        }
    }

    fun actualizarPass(pass: String) {
        _uiState.update {
            it.copy(
                pass = pass,
                errorPass = if (pass.isNotEmpty() && pass.length < 6) "La contraseña debe tener al menos 6 caracteres" else null,
                errorGeneral = null
            )
        }
    }

    fun alternarModoRegistro() {
        _uiState.update {
            it.copy(
                esRegistro = !it.esRegistro,
                errorGeneral = null
            )
        }
    }

    fun autenticar() {
        val estadoActual = _uiState.value
        if (!estadoActual.formularioValido) return

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorGeneral = null) }

            val resultado = if (estadoActual.esRegistro) {
                authRepository.register(estadoActual.email, estadoActual.pass)
            } else {
                authRepository.login(estadoActual.email, estadoActual.pass)
            }

            resultado.onFailure { error ->
                _uiState.update {
                    it.copy(
                        cargando = false,
                        errorGeneral = error.message ?: "Ocurrió un error inesperado"
                    )
                }
            }.onSuccess {
                _uiState.update { it.copy(cargando = false, pass = "") }
            }
        }
    }

    fun cerrarSesion(onLogout: suspend () -> Unit = {}) {
        viewModelScope.launch {
            onLogout()
            authRepository.logout()
        }
    }
}