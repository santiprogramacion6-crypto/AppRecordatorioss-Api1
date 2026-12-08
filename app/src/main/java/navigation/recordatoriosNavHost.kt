package com.example.apprecordatorios.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.apprecordatorios.data.auth.AuthState
import com.example.apprecordatorios.ui.*

@Composable
fun RecordatoriosNavHost(
    authViewModel: AuthViewModel,
    listaViewModel: ListaRecordatoriosViewModel,
    crearViewModel: CrearRecordatorioViewModel,
    onLogout: suspend () -> Unit,
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val estadoAuth by authViewModel.estadoAuth.collectAsStateWithLifecycle()

    // Redirección reactiva según estado de autenticación de Firebase
    LaunchedEffect(estadoAuth) {
        when (val actual = estadoAuth) {
            is AuthState.Autenticado -> {
                listaViewModel.setUserId(actual.uid)
                navController.navigate(ListaRoute) {
                    popUpTo(AuthRoute) { inclusive = true }
                }
            }
            is AuthState.NoAutenticado, is AuthState.Error -> {
                navController.navigate(AuthRoute) {
                    popUpTo(0) { inclusive = true }
                }
            }
            is AuthState.Cargando -> { /* Espera la resolución inicial */ }
        }
    }

    val startDestination = if (estadoAuth is AuthState.Autenticado) ListaRoute else AuthRoute

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable<AuthRoute> {
            AuthScreen(viewModel = authViewModel)
        }

        composable<ListaRoute> {
            val authActual = estadoAuth
            val uid = if (authActual is AuthState.Autenticado) authActual.uid else ""

            LaunchedEffect(uid) {
                if (uid.isNotBlank()) {
                    listaViewModel.setUserId(uid)
                }
            }

            ListadoScreen(
                viewModel = listaViewModel,
                onCrearRecordatorio = {
                    crearViewModel.cargarParaEdicion(null)
                    navController.navigate(CrearRoute(null))
                },
                onRecordatorioClick = { id ->
                    navController.navigate(DetalleRoute(recordatorioId = id))
                },
                onCerrarSesion = {
                    authViewModel.cerrarSesion(onLogout = onLogout)
                }
            )
        }

        composable<CrearRoute> { backStackEntry ->
            val ruta = backStackEntry.toRoute<CrearRoute>()
            val authActual = estadoAuth
            val uid = if (authActual is AuthState.Autenticado) authActual.uid else ""

            LaunchedEffect(ruta.recordatorioId) {
                crearViewModel.cargarParaEdicion(ruta.recordatorioId)
            }

            CrearRecordatorioScreen(
                userId = uid,
                viewModel = crearViewModel,
                onGuardado = { navController.popBackStack() },
                onCancelar = { navController.popBackStack() }
            )
        }

        composable<DetalleRoute> { backStackEntry ->
            val ruta = backStackEntry.toRoute<DetalleRoute>()
            val recordatorio by listaViewModel.observarDetalle(ruta.recordatorioId)
                .collectAsStateWithLifecycle(initialValue = null)

            DetalleRecordatorioScreen(
                recordatorio = recordatorio,
                onEditar = {
                    navController.navigate(CrearRoute(recordatorioId = ruta.recordatorioId))
                },
                onEliminar = {
                    listaViewModel.eliminarRecordatorio(ruta.recordatorioId)
                    navController.popBackStack()
                },
                onVolver = { navController.popBackStack() }
            )
        }
    }
}