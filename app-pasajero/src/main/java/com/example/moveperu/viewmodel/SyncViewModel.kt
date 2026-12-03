package com.example.moveperu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.moveperu.data.local.entities.OperacionPendienteEntity
import com.example.moveperu.data.local.entities.SyncMetadataEntity
import com.example.moveperu.data.repository.SyncRepository
import com.example.moveperu.util.ConnectivityObserver
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SyncViewModel(
    private val syncRepository: SyncRepository,
    private val connectivityObserver: ConnectivityObserver
) : ViewModel() {

    private val _sincronizando = MutableStateFlow(false)
    val sincronizando: StateFlow<Boolean> = _sincronizando.asStateFlow()

    private val _mensajeSync = MutableStateFlow<String?>(null)
    val mensajeSync: StateFlow<String?> = _mensajeSync.asStateFlow()

    val estaConectado: StateFlow<Boolean> = connectivityObserver.observarConectividad()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), connectivityObserver.estaConectado())

    val operacionesPendientes: StateFlow<List<OperacionPendienteEntity>> =
        syncRepository.observarOperacionesPendientes()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cantidadPendientes: StateFlow<Int> =
        syncRepository.observarCantidadPendientes()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val metadata: StateFlow<SyncMetadataEntity?> =
        syncRepository.observarMetadata()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun sincronizarAhora() {
        if (_sincronizando.value) return
        viewModelScope.launch {
            _sincronizando.value = true
            val res = syncRepository.sincronizarCompleta()
            _mensajeSync.value = res.mensaje
            _sincronizando.value = false
        }
    }

    fun limpiarMensaje() {
        _mensajeSync.value = null
    }

    class Factory(
        private val syncRepository: SyncRepository,
        private val connectivityObserver: ConnectivityObserver
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SyncViewModel(syncRepository, connectivityObserver) as T
        }
    }
}
