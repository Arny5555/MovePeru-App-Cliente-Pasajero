package com.example.moveperu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.moveperu.data.local.entities.CalificacionEntity
import com.example.moveperu.data.repository.CalificacionRepository
import com.example.moveperu.data.session.SessionManager
import com.example.moveperu.model.EstadoSincronizacion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CalificacionViewModel(
    private val calificacionRepository: CalificacionRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun observarCalificacionDeViaje(viajeId: String): Flow<CalificacionEntity?> =
        calificacionRepository.observarCalificacionPorViaje(viajeId)

    fun guardarCalificacion(
        viajeId: String,
        conductorNombre: String,
        conductorId: String,
        estrellas: Int,
        comentario: String,
        aspectosDestacados: List<String>,
        onGuardado: () -> Unit
    ) {
        viewModelScope.launch {
            val formato = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val entidad = CalificacionEntity(
                id = "CAL-$viajeId",
                viajeId = viajeId,
                clienteId = sessionManager.obtenerUserId().ifBlank { "USR-CLI-01" },
                clienteNombre = sessionManager.obtenerNombreUsuario(),
                conductorId = conductorId.ifBlank { "USR-CON-01" },
                conductorNombre = conductorNombre,
                estrellas = estrellas.coerceIn(1, 5),
                comentario = comentario.trim().ifBlank { "Excelente servicio en Huancayo." },
                aspectosDestacados = aspectosDestacados.joinToString(","),
                fecha = formato.format(Date()),
                syncStatus = EstadoSincronizacion.PENDIENTE.name,
                updatedAt = System.currentTimeMillis()
            )
            calificacionRepository.guardarCalificacion(entidad)
            _mensaje.value = "¡Calificación de $estrellas estrellas guardada para $conductorNombre!"
            onGuardado()
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    class Factory(
        private val calificacionRepository: CalificacionRepository,
        private val sessionManager: SessionManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CalificacionViewModel(calificacionRepository, sessionManager) as T
        }
    }
}
