package com.example.moveperu.data.repository

import android.util.Log
import com.example.moveperu.data.local.dao.UsuarioDao
import com.example.moveperu.data.local.entities.UsuarioEntity
import com.example.moveperu.data.mapper.Mappers.toEntity
import com.example.moveperu.data.remote.api.ApiService
import com.example.moveperu.data.remote.dto.LoginRequestDto
import com.example.moveperu.data.session.SessionManager
import com.example.moveperu.model.RolUsuario
import com.example.moveperu.util.ConnectivityObserver
import com.example.moveperu.util.HashUtil
import java.util.UUID

sealed class ResultadoAuth {
    data class Exito(val usuario: UsuarioEntity, val mensaje: String) : ResultadoAuth()
    data class Error(val mensaje: String) : ResultadoAuth()
}

class AuthRepository(
    private val usuarioDao: UsuarioDao,
    private val apiService: ApiService,
    private val sessionManager: SessionManager,
    private val connectivityObserver: ConnectivityObserver
) {
    suspend fun iniciarSesion(
        username: String,
        passwordPlain: String,
        rolRequerido: RolUsuario? = RolUsuario.CLIENTE
    ): ResultadoAuth {
        val cleanUser = username.trim()
        val cleanPass = passwordPlain.trim()
        if (cleanUser.isEmpty() || cleanPass.isEmpty()) {
            return ResultadoAuth.Error("Por favor, ingresa tu usuario y contraseña.")
        }

        val hash = HashUtil.sha256(cleanPass)

        if (connectivityObserver.estaConectado()) {
            try {
                val resp = apiService.login(LoginRequestDto(cleanUser, hash))
                if (resp.isSuccessful && resp.body()?.usuario != null) {
                    val body = resp.body()!!
                    val entity = body.usuario!!.toEntity()
                    usuarioDao.insertar(entity)
                    sessionManager.guardarSesion(
                        userId = entity.id,
                        username = entity.username,
                        nombreCompleto = entity.nombreCompleto,
                        rol = entity.rol,
                        token = body.token.ifBlank { "JWT-${UUID.randomUUID()}" }
                    )
                    return ResultadoAuth.Exito(entity, "Autenticado con servidor MovePerú + Banco Andino")
                }
            } catch (e: Exception) {
                Log.w("AuthRepository", "Servidor no disponible, usando Room Offline: ${e.message}")
            }
        }

        val local = usuarioDao.obtenerPorUsername(cleanUser)
            ?: return ResultadoAuth.Error("Usuario '$cleanUser' no encontrado. Prueba con cliente01 / 1234.")

        if (local.passwordHash != hash) {
            return ResultadoAuth.Error("Contraseña incorrecta.")
        }

        if (rolRequerido != null && !local.rol.equals(rolRequerido.name, ignoreCase = true)) {
            return ResultadoAuth.Error("Esta app es exclusiva para Pasajeros (${rolRequerido.name}).")
        }

        sessionManager.guardarSesion(
            userId = local.id,
            username = local.username,
            nombreCompleto = local.nombreCompleto,
            rol = local.rol,
            token = "OFFLINE-TOKEN-${local.id}"
        )
        return ResultadoAuth.Exito(local, "Sesión autenticada en Modo Offline (Room)")
    }

    suspend fun registrarPasajero(
        nombreCompleto: String,
        username: String,
        dni: String,
        telefono: String,
        passwordPlain: String
    ): ResultadoAuth {
        val cleanName = nombreCompleto.trim()
        val cleanUser = username.trim().lowercase()
        val cleanPass = passwordPlain.trim()
        if (cleanName.isEmpty() || cleanUser.isEmpty() || cleanPass.length < 4) {
            return ResultadoAuth.Error("Completa nombre, usuario y una contraseña de al menos 4 caracteres.")
        }
        val existente = usuarioDao.obtenerPorUsername(cleanUser)
        if (existente != null) {
            return ResultadoAuth.Error("El usuario '$cleanUser' ya está registrado.")
        }
        val nuevo = UsuarioEntity(
            id = "USR-CLI-${System.currentTimeMillis() % 100000}",
            username = cleanUser,
            passwordHash = HashUtil.sha256(cleanPass),
            nombreCompleto = cleanName,
            rol = RolUsuario.CLIENTE.name,
            dni = dni.trim().ifEmpty { "70000000" },
            telefono = telefono.trim().ifEmpty { "+51 964 000 000" },
            email = "$cleanUser@moveperu.pe",
            placaVehiculo = "",
            modeloVehiculo = "",
            calificacionPromedio = 5.0,
            activo = true
        )
        usuarioDao.insertar(nuevo)
        sessionManager.guardarSesion(
            userId = nuevo.id,
            username = nuevo.username,
            nombreCompleto = nuevo.nombreCompleto,
            rol = nuevo.rol,
            token = "REG-TOKEN-${nuevo.id}"
        )
        return ResultadoAuth.Exito(nuevo, "Pasajero registrado correctamente en MovePerú")
    }

    suspend fun obtenerUsuarioSesionActual(): UsuarioEntity? {
        if (!sessionManager.estaAutenticado()) return null
        val id = sessionManager.obtenerUserId()
        if (id.isNotBlank()) {
            usuarioDao.obtenerPorId(id)?.let { return it }
        }
        return usuarioDao.obtenerPorUsername(sessionManager.obtenerUsername())
    }

    fun cerrarSesion() {
        sessionManager.cerrarSesion()
    }
}
