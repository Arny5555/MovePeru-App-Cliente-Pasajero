package com.example.moveperu.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.moveperu.model.EstadoSincronizacion

@Entity(tableName = "calificaciones")
data class CalificacionEntity(
    @PrimaryKey val id: String,
    val viajeId: String,
    val clienteId: String,
    val clienteNombre: String,
    val conductorId: String,
    val conductorNombre: String,
    val estrellas: Int,
    val comentario: String,
    val aspectosDestacados: String = "Puntualidad,Seguridad",
    val fecha: String,
    val syncStatus: String = EstadoSincronizacion.SINCRONIZADO.name,
    val updatedAt: Long = System.currentTimeMillis()
)
