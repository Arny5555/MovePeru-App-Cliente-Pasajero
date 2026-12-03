package com.example.moveperu

import android.app.Application
import com.example.moveperu.di.AppContainer
import com.example.moveperu.worker.SyncWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MovePeruApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        SyncWorker.programarSincronizacionPeriodica(this)

        appScope.launch {
            container.connectivityObserver.observarConectividad().collect { conectado ->
                if (conectado) {
                    SyncWorker.ejecutarSincronizacionInmediata(this@MovePeruApplication)
                }
            }
        }
    }
}
