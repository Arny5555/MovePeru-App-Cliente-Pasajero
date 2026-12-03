package com.example.moveperu.data.repository

import android.util.Log
import com.example.moveperu.data.local.dao.CalificacionDao
import com.example.moveperu.data.local.dao.OperacionPendienteDao
import com.example.moveperu.data.local.entities.CalificacionEntity
import com.example.moveperu.data.local.entities.OperacionPendienteEntity
import com.example.moveperu.data.mapper.Mappers.toDto
import com.example.moveperu.data.remote.api.ApiService
import com.example.moveperu.model.EstadoSincronizacion
import com.example.moveperu.util.ConnectivityObserver
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow

class CalificacionRepository(
    private val calificacionDao: CalificacionDao,
    private val operacionPendienteDao: OperacionPendienteDao,
    private val apiService: ApiService,
    private val connectivityObserver: ConnectivityObserver,
    private val gson: Gson = Gson()
) {
    fun observarCalificacionPorViaje(viajeId: String): Flow<CalificacionEntity?> =
        calificacionDao.observarPorViaje(viajeId)

    fun observarCalificacionesPorConductor(conductorId: String): Flow<List<CalificacionEntity>> =
        calificacionDao.observarPorConductor(conductorId)

    suspend fun obtenerCalificacionPorViaje(viajeId: String): CalificacionEntity? =
        calificacionDao.obtenerPorViaje(viajeId)

    suspend fun guardarCalificacion(calificacion: CalificacionEntity): CalificacionEntity {
        val pendiente = calificacion.copy(
            syncStatus = EstadoSincronizacion.PENDIENTE.name,
            updatedAt = System.currentTimeMillis()
        )
        calificacionDao.insertar(pendiente)
        operacionPendienteDao.insertar(
            OperacionPendienteEntity(
                tipoOperacion = "CREATE",
                entidad = "CALIFICACION",
                entidadId = pendiente.id,
                payloadJson = gson.toJson(pendiente.toDto())
            )
        )
        if (connectivityObserver.estaConectado()) {
            try {
                val resp = apiService.crearCalificacion(pendiente.toDto())
                if (resp.isSuccessful) {
                    val syncOk = pendiente.copy(syncStatus = EstadoSincronizacion.SINCRONIZADO.name)
                    calificacionDao.insertar(syncOk)
                    operacionPendienteDao.eliminarPorEntidadId(pendiente.id)
                    return syncOk
                }
            } catch (e: Exception) {
                Log.w("CalificacionRepo", "Guardada offline en Room: ${e.message}")
            }
        }
        return pendiente
    }
}
