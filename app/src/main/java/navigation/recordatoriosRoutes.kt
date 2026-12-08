package com.example.apprecordatorios.navigation

import kotlinx.serialization.Serializable

@Serializable
data object AuthRoute

@Serializable
data object ListaRoute

@Serializable
data class CrearRoute(
    val recordatorioId: String? = null
)

@Serializable
data class DetalleRoute(
    val recordatorioId: String
)