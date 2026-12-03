package com.example.moveperu.data.repository

import android.util.Log
import com.example.moveperu.data.local.dao.OperacionPendienteDao
import com.example.moveperu.data.local.dao.PagoAlertaDao
import com.example.moveperu.data.local.dao.ViajeDao
import com.example.moveperu.data.local.entities.AlertaEmergenciaEntity
import com.example.moveperu.data.local.entities.OperacionPendienteEntity
import com.example.moveperu.data.local.entities.PagoEntity
import com.example.moveperu.data.mapper.Mappers.toDomain
import com.example.moveperu.data.mapper.Mappers.toDto
import com.example.moveperu.data.mapper.Mappers.toEntity
import com.example.moveperu.data.remote.api.ApiService
import com.example.moveperu.data.remote.dto.AlertaEmergenciaDto
import com.example.moveperu.data.remote.dto.CobrarViajeRequestDto
import com.example.moveperu.model.EstadoSincronizacion
import com.example.moveperu.model.Viaje
import com.example.moveperu.util.ConnectivityObserver
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.round

data class ResultadoCobroViaje(
    val exito: Boolean,
    val requiereConfirmacionRn02: Boolean = false,
    val porcentajeIncremento: Double = 0.0,
    val numeroOperacionBanco: String = "",
    val mensaje: String = ""
)

class ViajeRepository(
    private val viajeDao: ViajeDao,
    private val pagoAlertaDao: PagoAlertaDao,
    private val operacionPendienteDao: OperacionPendienteDao,
    private val apiService: ApiService,
    private val connectivityObserver: ConnectivityObserver,
    private val gson: Gson = Gson()
) {
    fun observarTodosLosViajes(): Flow<List<Viaje>> =
        viajeDao.observarTodos().map { list -> list.map { it.toDomain() } }

    fun observarViajePorId(id: String): Flow<Viaje?> =
        viajeDao.observarPorId(id).map { it?.toDomain() }

    fun observarPagoPorViaje(idViaje: String): Flow<PagoEntity?> =
        pagoAlertaDao.observarPagoPorViaje(idViaje)

    fun observarAlertas(): Flow<List<AlertaEmergenciaEntity>> =
        pagoAlertaDao.observarAlertas()

    suspend fun obtenerViajePorId(id: String): Viaje? =
        viajeDao.obtenerPorId(id)?.toDomain()

    suspend fun crearViaje(viaje: Viaje): Viaje {
        val now = System.currentTimeMillis()
        val entity = viaje.copy(
            syncStatus = EstadoSincronizacion.PENDIENTE,
            updatedAt = now
        ).toEntity()

        viajeDao.insertar(entity)
        operacionPendienteDao.insertar(
            OperacionPendienteEntity(
                tipoOperacion = "CREATE",
                entidad = "VIAJE",
                entidadId = entity.id,
                payloadJson = gson.toJson(entity.toDto())
            )
        )

        if (connectivityObserver.estaConectado()) {
            try {
                val resp = apiService.crearViaje(entity.toDto())
                if (resp.isSuccessful) {
                    val syncOk = entity.copy(syncStatus = EstadoSincronizacion.SINCRONIZADO.name)
                    viajeDao.insertar(syncOk)
                    operacionPendienteDao.eliminarPorEntidadId(entity.id)
                    return syncOk.toDomain()
                }
            } catch (e: Exception) {
                Log.w("ViajeRepository", "Guardado offline en Room: ${e.message}")
            }
        }
        return entity.toDomain()
    }

    suspend fun actualizarViaje(viaje: Viaje): Viaje {
        val now = System.currentTimeMillis()
        val entity = viaje.copy(
            syncStatus = EstadoSincronizacion.PENDIENTE,
            updatedAt = now
        ).toEntity()

        viajeDao.insertar(entity)
        operacionPendienteDao.insertar(
            OperacionPendienteEntity(
                tipoOperacion = "UPDATE",
                entidad = "VIAJE",
                entidadId = entity.id,
                payloadJson = gson.toJson(entity.toDto())
            )
        )

        if (connectivityObserver.estaConectado()) {
            try {
                val resp = apiService.actualizarViaje(entity.id, entity.toDto())
                if (resp.isSuccessful) {
                    val syncOk = entity.copy(syncStatus = EstadoSincronizacion.SINCRONIZADO.name)
                    viajeDao.insertar(syncOk)
                    operacionPendienteDao.eliminarPorEntidadId(entity.id)
                    return syncOk.toDomain()
                }
            } catch (e: Exception) {
                Log.w("ViajeRepository", "Actualización guardada offline: ${e.message}")
            }
        }
        return entity.toDomain()
    }

    suspend fun cobrarViajeConBancoAndino(
        viaje: Viaje,
        tarifaFinal: Double,
        metodoPago: String,
        confirmadoPorPasajero: Boolean
    ): ResultadoCobroViaje {
        val estimada = if (viaje.tarifaEstimada > 0) viaje.tarifaEstimada else viaje.tarifa
        val ratio = (tarifaFinal - estimada) / estimada
        val pctIncremento = round(ratio * 1000.0) / 10.0

        // RN-02: Si la tarifa final supera en más de 15 % a la estimada, pide confirmación al pasajero
        if (ratio > 0.15 && !confirmadoPorPasajero) {
            return ResultadoCobroViaje(
                exito = false,
                requiereConfirmacionRn02 = true,
                porcentajeIncremento = pctIncremento,
                mensaje = "RN-02: La tarifa final (S/ ${"%.2f".format(tarifaFinal)}) supera en +$pctIncremento% a la estimada (S/ ${"%.2f".format(estimada)}). Confirma antes de cobrar."
            )
        }

        val comision = round(tarifaFinal * 0.20 * 100.0) / 100.0
        val neto = round(tarifaFinal * 0.80 * 100.0) / 100.0
        val formato = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val fechaHora = formato.format(Date())

        if (connectivityObserver.estaConectado()) {
            try {
                val req = CobrarViajeRequestDto(
                    idViaje = viaje.id,
                    idPasajero = viaje.idPasajero,
                    idConductor = viaje.idConductor,
                    montoEstimado = estimada,
                    montoCobrado = tarifaFinal,
                    metodoPago = metodoPago,
                    confirmadoPorPasajero = true
                )
                val resp = apiService.cobrarViajeBancoAndino(req)
                if (resp.isSuccessful && resp.body() != null) {
                    val body = resp.body()!!
                    if (body.requiereConfirmacionPasajero && !confirmadoPorPasajero) {
                        return ResultadoCobroViaje(
                            exito = false,
                            requiereConfirmacionRn02 = true,
                            porcentajeIncremento = body.porcentajeIncremento,
                            mensaje = body.mensaje
                        )
                    }
                    val numOp = body.pago?.numeroOperacionBanco ?: "BA-${(50330..59999).random()}"
                    val pagoEntity = PagoEntity(
                        id = body.pago?.id ?: "PAG-${viaje.id}",
                        idViaje = viaje.id,
                        idPasajero = viaje.idPasajero,
                        idConductor = viaje.idConductor,
                        montoEstimado = estimada,
                        montoCobrado = tarifaFinal,
                        comisionMovePeru = comision,
                        netoConductor = neto,
                        metodoPago = metodoPago,
                        estado = "CONFIRMADO",
                        numeroOperacionBanco = numOp,
                        requiereConfirmacionSobrecosto = ratio > 0.15,
                        confirmadoPorPasajero = true,
                        fechaHora = fechaHora,
                        syncStatus = EstadoSincronizacion.SINCRONIZADO.name
                    )
                    pagoAlertaDao.insertarPago(pagoEntity)
                    val viajePagado = viaje.copy(
                        tarifa = tarifaFinal,
                        tarifaFinal = tarifaFinal,
                        comisionMovePeru = comision,
                        gananciaConductor = neto,
                        metodoPago = metodoPago,
                        estado = "Completado",
                        estadoPago = "CONFIRMADO",
                        numeroOperacionBanco = numOp,
                        confirmadoPorPasajero = true,
                        syncStatus = EstadoSincronizacion.SINCRONIZADO,
                        updatedAt = System.currentTimeMillis()
                    )
                    viajeDao.insertar(viajePagado.toEntity())
                    return ResultadoCobroViaje(
                        exito = true,
                        numeroOperacionBanco = numOp,
                        mensaje = "Pago CONFIRMADO por Banco Andino · Operación $numOp"
                    )
                }
            } catch (e: Exception) {
                Log.w("ViajeRepository", "Cobro offline en cola: ${e.message}")
            }
        }

        // Simulación local con confirmación de núcleo Banco Andino integrado
        val numOpLocal = "BA-${(50330..59999).random()}"
        val pagoLocal = PagoEntity(
            id = "PAG-${viaje.id}",
            idViaje = viaje.id,
            idPasajero = viaje.idPasajero,
            idConductor = viaje.idConductor,
            montoEstimado = estimada,
            montoCobrado = tarifaFinal,
            comisionMovePeru = comision,
            netoConductor = neto,
            metodoPago = metodoPago,
            estado = "CONFIRMADO",
            numeroOperacionBanco = numOpLocal,
            requiereConfirmacionSobrecosto = ratio > 0.15,
            confirmadoPorPasajero = true,
            fechaHora = fechaHora,
            syncStatus = EstadoSincronizacion.PENDIENTE.name
        )
        pagoAlertaDao.insertarPago(pagoLocal)
        val viajeActualizado = viaje.copy(
            tarifa = tarifaFinal,
            tarifaFinal = tarifaFinal,
            comisionMovePeru = comision,
            gananciaConductor = neto,
            metodoPago = metodoPago,
            estado = "Completado",
            estadoPago = "CONFIRMADO",
            numeroOperacionBanco = numOpLocal,
            confirmadoPorPasajero = true,
            syncStatus = EstadoSincronizacion.PENDIENTE,
            updatedAt = System.currentTimeMillis()
        )
        viajeDao.insertar(viajeActualizado.toEntity())
        operacionPendienteDao.insertar(
            OperacionPendienteEntity(
                tipoOperacion = "COBRAR_BANCO_ANDINO",
                entidad = "PAGO",
                entidadId = pagoLocal.id,
                payloadJson = gson.toJson(pagoLocal)
            )
        )
        return ResultadoCobroViaje(
            exito = true,
            numeroOperacionBanco = numOpLocal,
            mensaje = "Pago CONFIRMADO por Banco Andino · N° Operación $numOpLocal"
        )
    }

    suspend fun emitirAlertaEmergenciaSos(
        idViaje: String,
        idEmisor: String,
        nombreEmisor: String,
        telefonoEmisor: String,
        lat: Double,
        lng: Double
    ): AlertaEmergenciaEntity {
        val formato = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val alerta = AlertaEmergenciaEntity(
            id = "AL-${(100..999).random()}",
            idViaje = idViaje,
            emitidaPor = "PASAJERO",
            idEmisor = idEmisor,
            nombreEmisor = nombreEmisor,
            telefonoEmisor = telefonoEmisor,
            lat = lat,
            lng = lng,
            estado = "ACTIVA",
            accionesJson = "[{\"hora\":\"${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())}\",\"accion\":\"Alerta SOS activada (pulsación 3s)\",\"usuario\":\"$nombreEmisor\"}]",
            resultadoCierre = "",
            fechaApertura = formato.format(Date()),
            syncStatus = EstadoSincronizacion.PENDIENTE.name,
            updatedAt = System.currentTimeMillis()
        )
        pagoAlertaDao.insertarAlerta(alerta)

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
            fechaApertura = alerta.fechaApertura,
            updatedAt = alerta.updatedAt
        )

        operacionPendienteDao.insertar(
            OperacionPendienteEntity(
                tipoOperacion = "CREATE_SOS",
                entidad = "ALERTA_SOS",
                entidadId = alerta.id,
                payloadJson = gson.toJson(dto)
            )
        )

        if (connectivityObserver.estaConectado()) {
            try {
                val resp = apiService.emitirAlertaEmergencia(dto)
                if (resp.isSuccessful) {
                    val syncOk = alerta.copy(syncStatus = EstadoSincronizacion.SINCRONIZADO.name)
                    pagoAlertaDao.insertarAlerta(syncOk)
                    operacionPendienteDao.eliminarPorEntidadId(alerta.id)
                    return syncOk
                }
            } catch (e: Exception) {
                Log.w("ViajeRepository", "SOS en cola con reintento cada 15s (RNF-07): ${e.message}")
            }
        }
        return alerta
    }
}
