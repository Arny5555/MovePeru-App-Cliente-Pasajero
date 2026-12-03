package com.example.moveperu.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_metadata")
data class SyncMetadataEntity(
    @PrimaryKey val id: Int = 1,
    val ultimaSincronizacionMs: Long = 0L,
    val ultimoResultado: String = "NUNCA",
    val operacionesEnviadas: Int = 0,
    val operacionesRecibidas: Int = 0,
    val mensajeDetalle: String = "Sincronización pendiente"
)
