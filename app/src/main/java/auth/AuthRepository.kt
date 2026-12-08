package com.example.apprecordatorios.data.auth

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

interface AuthRepository {
    val estadoAuth: StateFlow<AuthState>
    suspend fun login(email: String, pass: String): Result<Unit>
    suspend fun register(email: String, pass: String): Result<Unit>
    suspend fun logout()
    fun obtenerUidActual(): String?
}

class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : AuthRepository {

    private val _estadoAuth = MutableStateFlow<AuthState>(AuthState.Cargando)
    override val estadoAuth: StateFlow<AuthState> = _estadoAuth.asStateFlow()

    init {
        auth.addAuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            if (user != null) {
                _estadoAuth.value = AuthState.Autenticado(
                    uid = user.uid,
                    email = user.email
                )
            } else {
                _estadoAuth.value = AuthState.NoAutenticado
            }
        }
    }

    override fun obtenerUidActual(): String? = auth.currentUser?.uid

    override suspend fun login(email: String, pass: String): Result<Unit> {
        return try {
            auth.signInWithEmailAndPassword(email.trim(), pass.trim()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(traducirExcepcionFirebase(e)))
        }
    }

    override suspend fun register(email: String, pass: String): Result<Unit> {
        return try {
            auth.createUserWithEmailAndPassword(email.trim(), pass.trim()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(traducirExcepcionFirebase(e)))
        }
    }

    override suspend fun logout() {
        auth.signOut()
    }

    private fun traducirExcepcionFirebase(e: Exception): String {
        return when (e) {
            is FirebaseAuthWeakPasswordException -> "La contraseña es muy débil. Debe tener al menos 6 caracteres."
            is FirebaseAuthInvalidCredentialsException -> "El correo o la contraseña son incorrectos."
            is FirebaseAuthUserCollisionException -> "Ya existe una cuenta registrada con este correo electrónico."
            is FirebaseAuthInvalidUserException -> "No existe una cuenta activa con este correo electrónico."
            is FirebaseNetworkException -> "Error de conexión a Internet. Verifica tu red e intenta de nuevo."
            else -> e.localizedMessage ?: "Ocurrió un error inesperado al autenticar. Intenta de nuevo."
        }
    }
}