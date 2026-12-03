package com.example.moveperu.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "operaciones_pendientes")
data class OperacionPendienteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tipoOperacion: String,
    val entidad: String,
    val entidadId: String,
    val payloadJson: String,
    val reintentos: Int = 0,
    val ultimoError: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
