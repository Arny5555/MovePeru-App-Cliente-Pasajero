package com.example.moveperu.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey val id: String,
    val username: String,
    val passwordHash: String,
    val nombreCompleto: String,
    val rol: String,
    val dni: String,
    val telefono: String,
    val email: String,
    val placaVehiculo: String = "",
    val modeloVehiculo: String = "",
    val calificacionPromedio: Double = 5.0,
    val activo: Boolean = true
)
