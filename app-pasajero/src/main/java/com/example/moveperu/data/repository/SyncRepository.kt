package com.example.moveperu.data.repository

import android.util.Log
import com.example.moveperu.data.local.dao.CalificacionDao
import com.example.moveperu.data.local.dao.OperacionPendienteDao
import com.example.moveperu.data.local.dao.PagoAlertaDao
import com.example.moveperu.data.local.dao.ViajeDao
import com.example.moveperu.data.local.entities.SyncMetadataEntity
import com.example.moveperu.data.mapper.Mappers.toEntity
import com.example.moveperu.data.remote.api.ApiService
import com.example.moveperu.data.remote.dto.*
import com.example.moveperu.model.EstadoSincronizacion
import com.example.moveperu.util.ConnectivityObserver
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow

data class ResultadoSincronizacion(
    val exito: Boolean,
    val operacionesEnviadas: Int,
    val registrosDescargados: Int,
    val mensaje: String
)

class SyncRepository(
    private val viajeDao: ViajeDao,
    private val calificacionDao: CalificacionDao,
    private val pagoAlertaDao: PagoAlertaDao,
    private val operacionPendienteDao: OperacionPendienteDao,
    private val apiService: ApiService,
    private val connectivityObserver: ConnectivityObserver,
    private val gson: Gson = Gson()
) {
    fun observarOperacionesPendientes() = operacionPendienteDao.observarPendientes()
    fun observarCantidadPendientes(): Flow<Int> = operacionPendienteDao.observarConteoPendientes()
    fun observarMetadata(): Flow<SyncMetadataEntity?> = operacionPendienteDao.observarSyncMetadata()
    fun observarViajesPendientes(): Flow<Int> = viajeDao.observarCantidadPendientes()
    fun observarCalificacionesPendientes(): Flow<Int> = calificacionDao.observarConteoPendientes()

    suspend fun reintentarAlertasSosPendientes(): Int {
        if (!connectivityObserver.estaConectado()) return 0
        val alertasPendientes = pagoAlertaDao.obtenerAlertasPendientesSync()
        var enviadas = 0
        for (alerta in alertasPendientes) {
            try {
                val dto = AlertaEmergenciaDto(
                    id = alerta.id,
                    idViaje = alerta.idViaje,
                    emitidaPor = alerta.emitidaPor,
                    idEmisor = alerta.idEmisor,
                    nombreEmisor = alerta.nombreEmisor,
                    telefonoEmisor = alerta.telefonoEmisor,
                    lat = alerta.lat,
                    lng = alerta.lng,
                    estado = alerta.estado,
                    acciones = emptyList(),
                    resultadoCierre = alerta.resultadoCierre,
                    fechaApertura = alerta.fechaApertura,
                    fechaCierre = alerta.fechaCierre,
                    updatedAt = alerta.updatedAt
                )
                val resp = apiService.emitirAlertaEmergencia(dto)
                if (resp.isSuccessful) {
                    pagoAlertaDao.insertarAlerta(alerta.copy(syncStatus = EstadoSincronizacion.SINCRONIZADO.name))
                    operacionPendienteDao.eliminarPorEntidadId(alerta.id)
                    enviadas++
                }
            } catch (e: Exception) {
                Log.w("SyncRepo", "Reintento SOS pendiente: ${e.message}")
            }
        }
        return enviadas
    }

    suspend fun sincronizarCompleta(): ResultadoSincronizacion {
        if (!connectivityObserver.estaConectado()) {
            return ResultadoSincronizacion(
                exito = false,
                operacionesEnviadas = 0,
                registrosDescargados = 0,
                mensaje = "Sin conexión a la red. Tus viajes, pagos y alertas SOS están seguros en Room."
            )
        }

        var enviadas = 0
        var descargadas = 0

        try {
            // Prioridad 1: Enviar alertas de emergencia pendientes (RNF-07)
            enviadas += reintentarAlertasSosPendientes()

            // Prioridad 2: Procesar cola FIFO de operaciones pendientes
            val cola = operacionPendienteDao.obtenerPendientes()
            for (op in cola) {
                try {
                    val ok = when (op.entidad) {
                        "VIAJE" -> {
                            val dto = gson.fromJson(op.payloadJson, ViajeDto::class.java)
                            val r = if (op.tipoOperacion == "CREATE") apiService.crearViaje(dto)
                            else apiService.actualizarViaje(op.entidadId, dto)
                            if (r.isSuccessful) {
                                viajeDao.actualizarEstadoSync(
                                    op.entidadId,
                                    EstadoSincronizacion.SINCRONIZADO.name,
                                    System.currentTimeMillis()
                                )
                                true
                            } else false
                        }
                        "CALIFICACION" -> {
                            val dto = gson.fromJson(op.payloadJson, CalificacionDto::class.java)
                            val r = apiService.crearCalificacion(dto)
                            if (r.isSuccessful) {
                                calificacionDao.actualizarEstadoSync(
                                    op.entidadId,
                                    EstadoSincronizacion.SINCRONIZADO.name
                                )
                                true
                            } else false
                        }
                        "PAGO" -> {
                            val req = gson.fromJson(op.payloadJson, CobrarViajeRequestDto::class.java)
                            val r = apiService.cobrarViajeBancoAndino(req)
                            r.isSuccessful
                        }
                        "ALERTA_SOS" -> {
                            val dto = gson.fromJson(op.payloadJson, AlertaEmergenciaDto::class.java)
                            val r = apiService.emitirAlertaEmergencia(dto)
                            r.isSuccessful
                        }
                        else -> true
                    }

                    if (ok) {
                        operacionPendienteDao.eliminar(op.id)
                        enviadas++
                    } else {
                        operacionPendienteDao.incrementarReintentos(op.id, "HTTP Error")
                    }
                } catch (e: Exception) {
                    operacionPendienteDao.incrementarReintentos(op.id, e.message ?: "Error de red")
                }
            }

            // Descargar viajes actualizados (LWW)
            val respViajes = apiService.obtenerViajes()
            if (respViajes.isSuccessful) {
                val remotos = respViajes.body().orEmpty()
                val paraGuardar = remotos.mapNotNull { dto ->
                    val local = viajeDao.obtenerPorId(dto.id)
                    if (local == null || local.syncStatus == EstadoSincronizacion.SINCRONIZADO.name || dto.updatedAt >= local.updatedAt) {
                        dto.toEntity(EstadoSincronizacion.SINCRONIZADO)
                    } else null
                }
                if (paraGuardar.isNotEmpty()) {
                    viajeDao.insertarTodos(paraGuardar)
                    descargadas += paraGuardar.size
                }
            }

            // Descargar pagos confirmados por Banco Andino
            val respPagos = apiService.obtenerPagos()
            if (respPagos.isSuccessful) {
                val pagos = respPagos.body().orEmpty().map { it.toEntity(EstadoSincronizacion.SINCRONIZADO) }
                if (pagos.isNotEmpty()) {
                    pagoAlertaDao.insertarPagos(pagos)
                    descargadas += pagos.size
                }
            }

            // Descargar calificaciones
            val respCalif = apiService.obtenerCalificaciones()
            if (respCalif.isSuccessful) {
                val califs = respCalif.body().orEmpty().map { it.toEntity(EstadoSincronizacion.SINCRONIZADO) }
                if (califs.isNotEmpty()) {
                    calificacionDao.insertarTodas(califs)
                    descargadas += califs.size
                }
            }

            // Descargar alertas SOS actualizadas desde Central de Flota
            val respAlertas = apiService.obtenerAlertas()
            if (respAlertas.isSuccessful) {
                val alertasRemotas = respAlertas.body().orEmpty().map { dto ->
                    com.example.moveperu.data.local.entities.AlertaEmergenciaEntity(
                        id = dto.id,
                        idViaje = dto.idViaje,
                        emitidaPor = dto.emitidaPor,
                        idEmisor = dto.idEmisor,
                        nombreEmisor = dto.nombreEmisor,
                        telefonoEmisor = dto.telefonoEmisor,
                        lat = dto.lat,
                        lng = dto.lng,
                        estado = dto.estado,
                        accionesJson = gson.toJson(dto.acciones),
                        resultadoCierre = dto.resultadoCierre,
                        fechaApertura = dto.fechaApertura,
                        fechaCierre = dto.fechaCierre,
                        syncStatus = EstadoSincronizacion.SINCRONIZADO.name,
                        updatedAt = dto.updatedAt
                    )
                }
                if (alertasRemotas.isNotEmpty()) {
                    pagoAlertaDao.insertarAlertas(alertasRemotas)
                    descargadas += alertasRemotas.size
                }
            }

            val meta = SyncMetadataEntity(
                id = 1,
                ultimaSincronizacionMs = System.currentTimeMillis(),
                ultimoResultado = "EXITOSO",
                operacionesEnviadas = enviadas,
                operacionesRecibidas = descargadas,
                mensajeDetalle = "Sincronización MovePerú + Banco Andino exitosa ($enviadas enviadas, $descargadas recibidas)"
            )
            operacionPendienteDao.guardarSyncMetadata(meta)

            return ResultadoSincronizacion(
                exito = true,
                operacionesEnviadas = enviadas,
                registrosDescargados = descargadas,
                mensaje = meta.mensajeDetalle
            )
        } catch (e: Exception) {
            Log.e("SyncRepo", "Error en sincronización: ${e.message}")
            val meta = SyncMetadataEntity(
                id = 1,
                ultimaSincronizacionMs = System.currentTimeMillis(),
                ultimoResultado = "MODO_OFFLINE",
                operacionesEnviadas = enviadas,
                operacionesRecibidas = descargadas,
                mensajeDetalle = "Modo Offline activo: datos resguardados en Room (${e.localizedMessage ?: "sin servidor"})"
            )
            operacionPendienteDao.guardarSyncMetadata(meta)
            return ResultadoSincronizacion(
                exito = false,
                operacionesEnviadas = enviadas,
                registrosDescargados = descargadas,
                mensaje = meta.mensajeDetalle
            )
        }
    }
}
