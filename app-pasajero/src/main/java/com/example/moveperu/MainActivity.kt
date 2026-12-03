package com.example.moveperu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.moveperu.ui.navigation.AppNavigation
import com.example.moveperu.ui.theme.MoveperuTheme
import com.example.moveperu.viewmodel.AuthViewModel
import com.example.moveperu.viewmodel.CalificacionViewModel
import com.example.moveperu.viewmodel.SyncViewModel
import com.example.moveperu.viewmodel.ViajeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as MovePeruApplication).container

        setContent {
            MoveperuTheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.Factory(
                        container.authRepository,
                        container.sessionManager
                    )
                )
                val viajeViewModel: ViajeViewModel = viewModel(
                    factory = ViajeViewModel.Factory(
                        container.viajeRepository,
                        container.syncRepository,
                        container.sessionManager,
                        container.connectivityObserver
                    )
                )
                val calificacionViewModel: CalificacionViewModel = viewModel(
                    factory = CalificacionViewModel.Factory(
                        container.calificacionRepository,
                        container.sessionManager
                    )
                )
                val syncViewModel: SyncViewModel = viewModel(
                    factory = SyncViewModel.Factory(
                        container.syncRepository,
                        container.connectivityObserver
                    )
                )

                AppNavigation(
                    navController = navController,
                    authViewModel = authViewModel,
                    viajeViewModel = viajeViewModel,
                    calificacionViewModel = calificacionViewModel,
                    syncViewModel = syncViewModel
                )
            }
        }
    }
}
