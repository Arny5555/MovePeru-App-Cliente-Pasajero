package com.example.moveperu.data.session

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("moveperu_pasajero_session", Context.MODE_PRIVATE)

    private val _sesionActivaFlow = MutableStateFlow(estaAutenticado())
    val sesionActivaFlow: StateFlow<Boolean> = _sesionActivaFlow.asStateFlow()

    fun guardarSesion(
        userId: String,
        username: String,
        nombreCompleto: String,
        rol: String,
        token: String
    ) {
        prefs.edit()
            .putBoolean("logged_in", true)
            .putString("user_id", userId)
            .putString("username", username)
            .putString("nombre_completo", nombreCompleto)
            .putString("rol", rol)
            .putString("token", token)
            .apply()
        _sesionActivaFlow.value = true
    }

    fun estaAutenticado(): Boolean = prefs.getBoolean("logged_in", false)
    fun obtenerUserId(): String = prefs.getString("user_id", "USR-CLI-01").orEmpty()
    fun obtenerUsername(): String = prefs.getString("username", "cliente01").orEmpty()
    fun obtenerNombreUsuario(): String = prefs.getString("nombre_completo", "Lucía Mendoza").orEmpty()
    fun obtenerRol(): String = prefs.getString("rol", "CLIENTE").orEmpty()

    fun cerrarSesion() {
        prefs.edit().clear().apply()
        _sesionActivaFlow.value = false
    }
}
