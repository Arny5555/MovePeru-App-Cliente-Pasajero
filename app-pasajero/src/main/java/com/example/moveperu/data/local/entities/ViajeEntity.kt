package com.example.moveperu.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.moveperu.model.EstadoSincronizacion

@Entity(tableName = "viajes")
data class ViajeEntity(
    @PrimaryKey val id: String,
    val pasajero: String,
    val idPasajero: String = "USR-CLI-01",
    val conductor: String,
    val idConductor: String = "USR-CON-01",
    val origen: String,
    val destino: String,
    val origenLat: Double = -12.0651,
    val origenLng: Double = -75.2049,
    val destinoLat: Double = -12.0548,
    val destinoLng: Double = -75.1920,
    val tarifa: Double,
    val tarifaEstimada: Double = tarifa,
    val tarifaFinal: Double = tarifa,
    val comisionMovePeru: Double = (tarifaFinal * 0.20),
    val gananciaConductor: Double = (tarifaFinal * 0.80),
    val distanciaKm: Double = 3.5,
    val duracionMin: Int = 12,
    val etaMinutos: Int = 5,
    val estado: String,
    val fecha: String,
    val metodoPago: String = "CUENTA_BANCO_ANDINO",
    val estadoPago: String = "CONFIRMADO",
    val numeroOperacionBanco: String = "BA-50321",
    val confirmadoPorPasajero: Boolean = true,
    val tipoVehiculo: String = "Económico",
    val notasCliente: String = "",
    val motivoCancelacion: String = "",
    val horaSolicitud: String = "10:12",
    val horaAceptacion: String = "10:13",
    val horaInicio: String = "10:17",
    val horaFin: String = "10:31",
    val syncStatus: String = EstadoSincronizacion.SINCRONIZADO.name,
    val updatedAt: Long = System.currentTimeMillis()
)
