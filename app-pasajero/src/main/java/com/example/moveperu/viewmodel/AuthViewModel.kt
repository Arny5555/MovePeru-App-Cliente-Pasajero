package com.example.moveperu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.moveperu.data.local.entities.UsuarioEntity
import com.example.moveperu.data.repository.AuthRepository
import com.example.moveperu.data.repository.ResultadoAuth
import com.example.moveperu.data.session.SessionManager
import com.example.moveperu.model.RolUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _usuarioActual = MutableStateFlow<UsuarioEntity?>(null)
    val usuarioActual: StateFlow<UsuarioEntity?> = _usuarioActual.asStateFlow()

    val sesionActiva: StateFlow<Boolean> = sessionManager.sesionActivaFlow

    init {
        restaurarSesion()
    }

    fun restaurarSesion() {
        viewModelScope.launch {
            val usuario = authRepository.obtenerUsuarioSesionActual()
            _usuarioActual.value = usuario
        }
    }

    fun iniciarSesion(username: String, passwordPlain: String) {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            when (val res = authRepository.iniciarSesion(username, passwordPlain, RolUsuario.CLIENTE)) {
                is ResultadoAuth.Exito -> {
                    _usuarioActual.value = res.usuario
                    _uiState.value = LoginUiState.Success(res.usuario, res.mensaje)
                }
                is ResultadoAuth.Error -> {
                    _uiState.value = LoginUiState.Error(res.mensaje)
                }
            }
        }
    }

    fun registrarPasajero(
        nombreCompleto: String,
        username: String,
        dni: String,
        telefono: String,
        passwordPlain: String
    ) {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            when (val res = authRepository.registrarPasajero(nombreCompleto, username, dni, telefono, passwordPlain)) {
                is ResultadoAuth.Exito -> {
                    _usuarioActual.value = res.usuario
                    _uiState.value = LoginUiState.Success(res.usuario, res.mensaje)
                }
                is ResultadoAuth.Error -> {
                    _uiState.value = LoginUiState.Error(res.mensaje)
                }
            }
        }
    }

    fun limpiarEstado() {
        _uiState.value = LoginUiState.Idle
    }

    fun cerrarSesion() {
        authRepository.cerrarSesion()
        _usuarioActual.value = null
        _uiState.value = LoginUiState.Idle
    }

    class Factory(
        private val authRepository: AuthRepository,
        private val sessionManager: SessionManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(authRepository, sessionManager) as T
        }
    }
}
