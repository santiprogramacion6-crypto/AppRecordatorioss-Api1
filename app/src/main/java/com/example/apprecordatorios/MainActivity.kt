package com.example.apprecordatorios

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.apprecordatorios.data.OfflineFirstRecordatorioRepository
import com.example.apprecordatorios.data.auth.FirebaseAuthRepository
import com.example.apprecordatorios.data.local.AppDatabase
import com.example.apprecordatorios.data.preferences.UserPreferencesRepository
import com.example.apprecordatorios.navigation.RecordatoriosNavHost
import com.example.apprecordatorios.ui.AuthViewModel
import com.example.apprecordatorios.ui.CrearRecordatorioViewModel
import com.example.apprecordatorios.ui.ListaRecordatoriosViewModel
import com.example.apprecordatorios.ui.theme.AppRecordatoriosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = applicationContext
            val repository = remember {
                val db = AppDatabase.getDatabase(context)
                OfflineFirstRecordatorioRepository(
                    dao = db.reminderDao()
                )
            }
            val preferencesRepository = remember { UserPreferencesRepository(context) }
            val authRepository = remember { FirebaseAuthRepository() }

            val authViewModel: AuthViewModel = viewModel {
                AuthViewModel(authRepository)
            }
            val listaViewModel: ListaRecordatoriosViewModel = viewModel {
                ListaRecordatoriosViewModel(repository, preferencesRepository)
            }
            val crearViewModel: CrearRecordatorioViewModel = viewModel {
                CrearRecordatorioViewModel(repository)
            }

            val prefs by listaViewModel.preferenciasFlow.collectAsStateWithLifecycle()

            AppRecordatoriosTheme(darkTheme = prefs.temaOscuro) {
                RecordatoriosNavHost(
                    authViewModel = authViewModel,
                    listaViewModel = listaViewModel,
                    crearViewModel = crearViewModel,
                    onLogout = { repository.limpiarCacheLocal() }
                )
            }
        }
    }
}