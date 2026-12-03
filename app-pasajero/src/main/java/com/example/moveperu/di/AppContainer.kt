package com.example.moveperu.di

import android.content.Context
import com.example.moveperu.data.local.AppDatabase
import com.example.moveperu.data.remote.RetrofitClient
import com.example.moveperu.data.repository.AuthRepository
import com.example.moveperu.data.repository.CalificacionRepository
import com.example.moveperu.data.repository.SyncRepository
import com.example.moveperu.data.repository.ViajeRepository
import com.example.moveperu.data.session.SessionManager
import com.example.moveperu.util.ConnectivityObserver

class AppContainer(context: Context) {
    val database: AppDatabase = AppDatabase.getInstance(context)
    val sessionManager: SessionManager = SessionManager(context)
    val connectivityObserver: ConnectivityObserver = ConnectivityObserver(context)
    val apiService = RetrofitClient.apiService

    val authRepository: AuthRepository = AuthRepository(
        usuarioDao = database.usuarioDao(),
        apiService = apiService,
        sessionManager = sessionManager,
        connectivityObserver = connectivityObserver
    )

    val viajeRepository: ViajeRepository = ViajeRepository(
        viajeDao = database.viajeDao(),
        pagoAlertaDao = database.pagoAlertaDao(),
        operacionPendienteDao = database.operacionPendienteDao(),
        apiService = apiService,
        connectivityObserver = connectivityObserver
    )

    val calificacionRepository: CalificacionRepository = CalificacionRepository(
        calificacionDao = database.calificacionDao(),
        operacionPendienteDao = database.operacionPendienteDao(),
        apiService = apiService,
        connectivityObserver = connectivityObserver
    )

    val syncRepository: SyncRepository = SyncRepository(
        viajeDao = database.viajeDao(),
        calificacionDao = database.calificacionDao(),
        pagoAlertaDao = database.pagoAlertaDao(),
        operacionPendienteDao = database.operacionPendienteDao(),
        apiService = apiService,
        connectivityObserver = connectivityObserver
    )
}
