package com.example.moveperu.data.mapper

import com.example.moveperu.data.local.entities.*
import com.example.moveperu.data.remote.dto.*
import com.example.moveperu.model.EstadoSincronizacion
import com.example.moveperu.model.Viaje

object Mappers {
    fun ViajeEntity.toDomain(): Viaje = Viaje(
        id = id,
        pasajero = pasajero,
        idPasajero = idPasajero,
        conductor = conductor,
        idConductor = idConductor,
        origen = origen,
        destino = destino,
        origenLat = origenLat,
        origenLng = origenLng,
        destinoLat = destinoLat,
        destinoLng = destinoLng,
        tarifa = tarifa,
        tarifaEstimada = tarifaEstimada,
        tarifaFinal = tarifaFinal,
        comisionMovePeru = comisionMovePeru,
        gananciaConductor = gananciaConductor,
        distanciaKm = distanciaKm,
        duracionMin = duracionMin,
        etaMinutos = etaMinutos,
        estado = estado,
        fecha = fecha,
        metodoPago = metodoPago,
        estadoPago = estadoPago,
        numeroOperacionBanco = numeroOperacionBanco,
        confirmadoPorPasajero = confirmadoPorPasajero,
        tipoVehiculo = tipoVehiculo,
        notasCliente = notasCliente,
        motivoCancelacion = motivoCancelacion,
        horaSolicitud = horaSolicitud,
        horaAceptacion = horaAceptacion,
        horaInicio = horaInicio,
        horaFin = horaFin,
        syncStatus = try {
            EstadoSincronizacion.valueOf(syncStatus)
        } catch (_: Exception) {
            EstadoSincronizacion.SINCRONIZADO
        },
        updatedAt = updatedAt
    )

    fun Viaje.toEntity(syncOverride: EstadoSincronizacion? = null): ViajeEntity = ViajeEntity(
        id = id,
        pasajero = pasajero,
        idPasajero = idPasajero,
        conductor = conductor,
        idConductor = idConductor,
        origen = origen,
        destino = destino,
        origenLat = origenLat,
        origenLng = origenLng,
        destinoLat = destinoLat,
        destinoLng = destinoLng,
        tarifa = tarifa,
        tarifaEstimada = tarifaEstimada,
        tarifaFinal = tarifaFinal,
        comisionMovePeru = comisionMovePeru,
        gananciaConductor = gananciaConductor,
        distanciaKm = distanciaKm,
        duracionMin = duracionMin,
        etaMinutos = etaMinutos,
        estado = estado,
        fecha = fecha,
        metodoPago = metodoPago,
        estadoPago = estadoPago,
        numeroOperacionBanco = numeroOperacionBanco,
        confirmadoPorPasajero = confirmadoPorPasajero,
        tipoVehiculo = tipoVehiculo,
        notasCliente = notasCliente,
        motivoCancelacion = motivoCancelacion,
        horaSolicitud = horaSolicitud,
        horaAceptacion = horaAceptacion,
        horaInicio = horaInicio,
        horaFin = horaFin,
        syncStatus = (syncOverride ?: syncStatus).name,
        updatedAt = updatedAt
    )

    fun ViajeEntity.toDto(): ViajeDto = ViajeDto(
        id = id,
        pasajero = pasajero,
        idPasajero = idPasajero,
        conductor = conductor,
        idConductor = idConductor,
        origen = origen,
        destino = destino,
        origenLat = origenLat,
        origenLng = origenLng,
        destinoLat = destinoLat,
        destinoLng = destinoLng,
        tarifa = tarifa,
        tarifaEstimada = tarifaEstimada,
        tarifaFinal = tarifaFinal,
        comisionMovePeru = comisionMovePeru,
        gananciaConductor = gananciaConductor,
        distanciaKm = distanciaKm,
        duracionMin = duracionMin,
        etaMinutos = etaMinutos,
        estado = estado,
        fecha = fecha,
        metodoPago = metodoPago,
        estadoPago = estadoPago,
        numeroOperacionBanco = numeroOperacionBanco,
        confirmadoPorPasajero = confirmadoPorPasajero,
        tipoVehiculo = tipoVehiculo,
        notasCliente = notasCliente,
        motivoCancelacion = motivoCancelacion,
        horaSolicitud = horaSolicitud,
        horaAceptacion = horaAceptacion,
        horaInicio = horaInicio,
        horaFin = horaFin,
        updatedAt = updatedAt
    )

    fun ViajeDto.toEntity(sync: EstadoSincronizacion = EstadoSincronizacion.SINCRONIZADO): ViajeEntity =
        ViajeEntity(
            id = id,
            pasajero = pasajero,
            idPasajero = idPasajero,
            conductor = conductor,
            idConductor = idConductor,
            origen = origen,
            destino = destino,
            origenLat = origenLat,
            origenLng = origenLng,
            destinoLat = destinoLat,
            destinoLng = destinoLng,
            tarifa = tarifa,
            tarifaEstimada = tarifaEstimada,
            tarifaFinal = tarifaFinal,
            comisionMovePeru = comisionMovePeru,
            gananciaConductor = gananciaConductor,
            distanciaKm = distanciaKm,
            duracionMin = duracionMin,
            etaMinutos = etaMinutos,
            estado = estado,
            fecha = fecha,
            metodoPago = metodoPago,
            estadoPago = estadoPago,
            numeroOperacionBanco = numeroOperacionBanco,
            confirmadoPorPasajero = confirmadoPorPasajero,
            tipoVehiculo = tipoVehiculo,
            notasCliente = notasCliente,
            motivoCancelacion = motivoCancelacion,
            horaSolicitud = horaSolicitud,
            horaAceptacion = horaAceptacion,
            horaInicio = horaInicio,
            horaFin = horaFin,
            syncStatus = sync.name,
            updatedAt = updatedAt
        )

    fun UsuarioDto.toEntity(): UsuarioEntity = UsuarioEntity(
        id = id,
        username = username,
        passwordHash = passwordHash,
        nombreCompleto = nombreCompleto,
        rol = rol,
        dni = dni,
        telefono = telefono,
        email = email,
        placaVehiculo = placaVehiculo,
        modeloVehiculo = modeloVehiculo,
        calificacionPromedio = calificacionPromedio,
        activo = activo
    )

    fun CalificacionEntity.toDto(): CalificacionDto = CalificacionDto(
        id = id,
        viajeId = viajeId,
        clienteId = clienteId,
        clienteNombre = clienteNombre,
        conductorId = conductorId,
        conductorNombre = conductorNombre,
        estrellas = estrellas,
        comentario = comentario,
        aspectosDestacados = aspectosDestacados,
        fecha = fecha,
        updatedAt = updatedAt
    )

    fun CalificacionDto.toEntity(sync: EstadoSincronizacion = EstadoSincronizacion.SINCRONIZADO): CalificacionEntity =
        CalificacionEntity(
            id = id,
            viajeId = viajeId,
            clienteId = clienteId,
            clienteNombre = clienteNombre,
            conductorId = conductorId,
            conductorNombre = conductorNombre,
            estrellas = estrellas,
            comentario = comentario,
            aspectosDestacados = aspectosDestacados,
            fecha = fecha,
            syncStatus = sync.name,
            updatedAt = updatedAt
        )

    fun PagoDto.toEntity(sync: EstadoSincronizacion = EstadoSincronizacion.SINCRONIZADO): PagoEntity =
        PagoEntity(
            id = id,
            idViaje = idViaje,
            idPasajero = idPasajero,
            idConductor = idConductor,
            montoEstimado = montoEstimado,
            montoCobrado = montoCobrado,
            comisionMovePeru = comisionMovePeru,
            netoConductor = netoConductor,
            metodoPago = metodoPago,
            estado = estado,
            numeroOperacionBanco = numeroOperacionBanco,
            requiereConfirmacionSobrecosto = requiereConfirmacionSobrecosto,
            confirmadoPorPasajero = confirmadoPorPasajero,
            fechaHora = fechaHora,
            syncStatus = sync.name,
            updatedAt = updatedAt
        )
}
