package com.example.moveperu.data.remote.dto

data class LoginRequestDto(
    val username: String,
    val passwordHash: String
)

data class LoginResponseDto(
    val ok: Boolean = true,
    val token: String = "",
    val usuario: UsuarioDto? = null,
    val error: String? = null
)

data class UsuarioDto(
    val id: String,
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

data class ViajeDto(
    val id: String,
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
    val updatedAt: Long = System.currentTimeMillis()
)

data class CalificacionDto(
    val id: String,
    val viajeId: String,
    val clienteId: String,
    val clienteNombre: String,
    val conductorId: String,
    val conductorNombre: String,
    val estrellas: Int,
    val comentario: String,
    val aspectosDestacados: String = "Puntualidad,Seguridad",
    val fecha: String,
    val updatedAt: Long = System.currentTimeMillis()
)

data class CobrarViajeRequestDto(
    val idViaje: String,
    val idPasajero: String,
    val idConductor: String,
    val montoEstimado: Double,
    val montoCobrado: Double,
    val metodoPago: String,
    val confirmadoPorPasajero: Boolean
)

data class CobrarViajeResponseDto(
    val ok: Boolean = true,
    val requiereConfirmacionPasajero: Boolean = false,
    val porcentajeIncremento: Double = 0.0,
    val mensaje: String = "",
    val pago: PagoDto? = null
)

data class PagoDto(
    val id: String,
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
    val updatedAt: Long = System.currentTimeMillis()
)

data class AccionAlertaDto(
    val hora: String,
    val accion: String,
    val usuario: String
)

data class AlertaEmergenciaDto(
    val id: String,
    val idViaje: String,
    val emitidaPor: String,
    val idEmisor: String,
    val nombreEmisor: String,
    val telefonoEmisor: String,
    val lat: Double,
    val lng: Double,
    val estado: String,
    val acciones: List<AccionAlertaDto> = emptyList(),
    val resultadoCierre: String = "",
    val fechaApertura: String,
    val fechaCierre: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
