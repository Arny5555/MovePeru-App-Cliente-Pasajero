package com.example.moveperu.viewmodel

import com.example.moveperu.data.local.entities.UsuarioEntity

sealed interface LoginUiState {
    data object Idle : LoginUiState
    data object Loading : LoginUiState
    data class Success(val usuario: UsuarioEntity, val mensaje: String) : LoginUiState
    data class Error(val mensaje: String) : LoginUiState
}
