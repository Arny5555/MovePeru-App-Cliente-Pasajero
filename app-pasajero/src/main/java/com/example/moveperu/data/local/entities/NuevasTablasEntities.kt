package com.example.moveperu.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.moveperu.model.EstadoSincronizacion

@Entity(tableName = "pagos")
data class PagoEntity(
    @PrimaryKey val id: String,
    val idViaje: String,
    val idPasajero: String,
    val idConductor: String,
    val montoEstimado: Double,
    val montoCobrado: Double,
    val comisionMovePeru: Double,
    val netoConductor: Double,
    val metodoPago: String,
    val estado: String,
    val numeroOperacionBanco: String,
    val requiereConfirmacionSobrecosto: Boolean = false,
    val confirmadoPorPasajero: Boolean = true,
    val fechaHora: String,
    val syncStatus: String = EstadoSincronizacion.SINCRONIZADO.name,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "alertas_emergencia")
data class AlertaEmergenciaEntity(
    @PrimaryKey val id: String,
    val idViaje: String,
    val emitidaPor: String,
    val idEmisor: String,
    val nombreEmisor: String,
    val telefonoEmisor: String,
    val lat: Double,
    val lng: Double,
    val estado: String,
    val accionesJson: String = "[]",
    val resultadoCierre: String = "",
    val fechaApertura: String,
    val fechaCierre: String = "",
    val syncStatus: String = EstadoSincronizacion.SINCRONIZADO.name,
    val updatedAt: Long = System.currentTimeMillis()
)
