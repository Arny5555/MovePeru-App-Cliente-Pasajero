package com.example.moveperu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.moveperu.data.local.entities.AlertaEmergenciaEntity
import com.example.moveperu.data.local.entities.PagoEntity
import com.example.moveperu.data.repository.ResultadoCobroViaje
import com.example.moveperu.data.repository.SyncRepository
import com.example.moveperu.data.repository.ViajeRepository
import com.example.moveperu.data.session.SessionManager
import com.example.moveperu.model.*
import com.example.moveperu.util.ConnectivityObserver
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class SeguimientoMapaState(
    val progresoConductor: Float = 0.35f,
    val latConductor: Double = -12.0660,
    val lngConductor: Double = -75.2070,
    val etaMinutosMl02: Int = 6,
    val velocidadKmh: Int = 34,
    val ultimaActualizacion: String = "Hace 1 s",
    val enlaceCompartido: String = "",
    val enlaceActivo: Boolean = false
)

data class DialogoSobrecostoRn02State(
    val visible: Boolean = false,
    val viaje: Viaje? = null,
    val tarifaEstimada: Double = 0.0,
    val tarifaFinal: Double = 0.0,
    val porcentajeIncremento: Double = 0.0,
    val metodoPago: String = "CUENTA_BANCO_ANDINO",
    val mensaje: String = ""
)

data class EstadoSosPasajero(
    val enviando: Boolean = false,
    val alertaActiva: AlertaEmergenciaEntity? = null,
    val mensajeConfirmacion: String? = null,
    val reintentandoCada15s: Boolean = false
)

class ViajeViewModel(
    private val viajeRepository: ViajeRepository,
    private val syncRepository: SyncRepository,
    private val sessionManager: SessionManager,
    private val connectivityObserver: ConnectivityObserver
) : ViewModel() {

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _filtroEstado = MutableStateFlow("Todos")
    val filtroEstado: StateFlow<String> = _filtroEstado.asStateFlow()

    private val _mensajeOperacion = MutableStateFlow<String?>(null)
    val mensajeOperacion: StateFlow<String?> = _mensajeOperacion.asStateFlow()

    private val _seguimientoState = MutableStateFlow(SeguimientoMapaState())
    val seguimientoState: StateFlow<SeguimientoMapaState> = _seguimientoState.asStateFlow()

    private val _dialogoRn02 = MutableStateFlow(DialogoSobrecostoRn02State())
    val dialogoRn02: StateFlow<DialogoSobrecostoRn02State> = _dialogoRn02.asStateFlow()

    private val _estadoSos = MutableStateFlow(EstadoSosPasajero())
    val estadoSos: StateFlow<EstadoSosPasajero> = _estadoSos.asStateFlow()

    val estaConectado: StateFlow<Boolean> = connectivityObserver.observarConectividad()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), connectivityObserver.estaConectado())

    val todosLosViajes: StateFlow<List<Viaje>> = viajeRepository.observarTodosLosViajes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val alertasEmergencia: StateFlow<List<AlertaEmergenciaEntity>> = viajeRepository.observarAlertas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val viajesFiltrados: StateFlow<List<Viaje>> = combine(
        todosLosViajes,
        _busqueda,
        _filtroEstado
    ) { lista, query, estado ->
        lista.filter { v ->
            val coincideEstado = estado == "Todos" || v.estado.equals(estado, ignoreCase = true)
            val q = query.trim().lowercase()
            val coincideTexto = q.isEmpty() ||
                v.id.lowercase().contains(q) ||
                v.origen.lowercase().contains(q) ||
                v.destino.lowercase().contains(q) ||
                v.conductor.lowercase().contains(q) ||
                v.tipoVehiculo.lowercase().contains(q) ||
                v.metodoPago.lowercase().contains(q) ||
                v.numeroOperacionBanco.lowercase().contains(q)
            coincideEstado && coincideTexto
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var trackingJob: Job? = null
    private var sosRetryJob: Job? = null
    private var realtimeSyncJob: Job? = null

    init {
        iniciarSimulacionTrackingCada5Segundos()
        iniciarReintentoSosCada15Segundos()
        iniciarSincronizacionTiempoRealCada3Segundos()
    }

    private fun iniciarSincronizacionTiempoRealCada3Segundos() {
        realtimeSyncJob?.cancel()
        realtimeSyncJob = viewModelScope.launch {
            while (true) {
                try {
                    syncRepository.sincronizarCompleta()
                } catch (_: Exception) {
                }
                delay(3000L)
            }
        }
    }

    private fun iniciarSimulacionTrackingCada5Segundos() {
        trackingJob?.cancel()
        trackingJob = viewModelScope.launch {
            while (true) {
                delay(5000L) // RF-P04: Actualización cada 5 segundos
                val actual = _seguimientoState.value
                val nuevoProgreso = if (actual.progresoConductor >= 0.92f) 0.25f else actual.progresoConductor + 0.08f
                val nuevoEta = ((1f - nuevoProgreso) * 9).roundToInt().coerceAtLeast(1)
                val formato = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                _seguimientoState.value = actual.copy(
                    progresoConductor = nuevoProgreso,
                    latConductor = -12.0680 + (nuevoProgreso * 0.012),
                    lngConductor = -75.2100 + (nuevoProgreso * 0.008),
                    etaMinutosMl02 = nuevoEta,
                    velocidadKmh = (28..42).random(),
                    ultimaActualizacion = "Actualizado ${formato.format(Date())} (cada 5s)"
                )
            }
        }
    }

    private fun iniciarReintentoSosCada15Segundos() {
        sosRetryJob?.cancel()
        sosRetryJob = viewModelScope.launch {
            while (true) {
                delay(15000L) // RNF-07: Reintento cada 15 segundos si la señal es débil
                val enviadas = syncRepository.reintentarAlertasSosPendientes()
                if (enviadas > 0) {
                    _estadoSos.value = _estadoSos.value.copy(
                        reintentandoCada15s = false,
                        mensajeConfirmacion = "Alerta SOS reintentada y confirmada por Central MovePerú"
                    )
                }
            }
        }
    }

    fun actualizarBusqueda(texto: String) {
        _busqueda.value = texto
    }

    fun actualizarFiltroEstado(estado: String) {
        _filtroEstado.value = estado
    }

    fun obtenerViajePorId(id: String): Viaje? = todosLosViajes.value.find { it.id == id }

    fun observarPagoPorViaje(idViaje: String): Flow<PagoEntity?> =
        viajeRepository.observarPagoPorViaje(idViaje)

    fun calcularTarifaDinamica(
        origen: String,
        destino: String,
        tipoVehiculo: String
    ): Triple<Double, Double, Int> {
        val categoria = CatalogoMovePeru.categoriasVehiculo.find { it.nombre == tipoVehiculo }
            ?: CatalogoMovePeru.categoriasVehiculo.first()
        val par = (origen.trim().length + destino.trim().length).coerceAtLeast(4)
        val distanciaKm = ((par * 0.32) * 10.0).roundToInt() / 10.0
        val distanciaFinal = distanciaKm.coerceIn(2.2, 14.5)
        val minutosEstimados = (distanciaFinal * 2.5 + 3).roundToInt()
        val tarifa = categoria.tarifaBase +
            (distanciaFinal * categoria.costoPorKm) +
            (minutosEstimados * categoria.costoPorMinuto)
        val tarifaRedondeada = (tarifa * 10.0).roundToInt() / 10.0
        return Triple(tarifaRedondeada, distanciaFinal, minutosEstimados)
    }

    fun crearSolicitudViaje(
        origen: String,
        destino: String,
        tipoVehiculo: String,
        metodoPago: String,
        notasCliente: String,
        onExito: (Viaje) -> Unit
    ) {
        if (origen.trim().equals(destino.trim(), ignoreCase = true)) {
            _mensajeOperacion.value = "Error de validación: El origen y el destino deben ser distintos."
            return
        }
        viewModelScope.launch {
            val (tarifa, km, min) = calcularTarifaDinamica(origen, destino, tipoVehiculo)
            val formato = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val nuevoId = "MV-${(88122..99999).random()}"
            val comision = ((tarifa * 0.20) * 100.0).roundToInt() / 100.0
            val neto = ((tarifa * 0.80) * 100.0).roundToInt() / 100.0
            val nuevoViaje = Viaje(
                id = nuevoId,
                pasajero = sessionManager.obtenerNombreUsuario(),
                idPasajero = sessionManager.obtenerUserId().ifBlank { "USR-CLI-01" },
                conductor = "Por asignar (Esperando conductor)",
                idConductor = "",
                origen = origen.trim(),
                destino = destino.trim(),
                origenLat = -12.0651,
                origenLng = -75.2049,
                destinoLat = -12.0548,
                destinoLng = -75.1920,
                tarifa = tarifa,
                tarifaEstimada = tarifa,
                tarifaFinal = tarifa,
                comisionMovePeru = comision,
                gananciaConductor = neto,
                distanciaKm = km,
                duracionMin = min,
                etaMinutos = (3..7).random(),
                estado = "Solicitado",
                fecha = formato.format(Date()),
                metodoPago = metodoPago,
                estadoPago = "PENDIENTE",
                numeroOperacionBanco = "",
                confirmadoPorPasajero = false,
                tipoVehiculo = tipoVehiculo,
                notasCliente = notasCliente.trim(),
                horaSolicitud = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                horaAceptacion = ""
            )
            val creado = viajeRepository.crearViaje(nuevoViaje)
            _mensajeOperacion.value = "Solicitud ${creado.id} enviada a conductores en vivo (S/ ${"%.2f".format(tarifa)} · $metodoPago)"
            onExito(creado)
        }
    }

    fun generarEnlaceCompartirViaje(viaje: Viaje): String {
        val activo = viaje.estado.equals("En Curso", ignoreCase = true) ||
            viaje.estado.equals("Pendiente", ignoreCase = true)
        val enlace = if (activo) {
            "https://moveperu.pe/live/${viaje.id}?conductor=${viaje.idConductor}&valido=EN_CURSO"
        } else {
            "Enlace expirado (el viaje ${viaje.id} ya no está en curso)"
        }
        _seguimientoState.value = _seguimientoState.value.copy(
            enlaceCompartido = enlace,
            enlaceActivo = activo
        )
        _mensajeOperacion.value = if (activo) {
            "Enlace en vivo generado y copiado: $enlace"
        } else {
            "RF-P05: El enlace solo es válido mientras el viaje está en curso."
        }
        return enlace
    }

    fun cobrarViajeEnBancoAndino(
        viaje: Viaje,
        tarifaFinalCobrar: Double = viaje.tarifaFinal,
        metodoPago: String = viaje.metodoPago,
        confirmadoPorPasajero: Boolean = false
    ) {
        viewModelScope.launch {
            val resultado = viajeRepository.cobrarViajeConBancoAndino(
                viaje = viaje,
                tarifaFinal = tarifaFinalCobrar,
                metodoPago = metodoPago,
                confirmadoPorPasajero = confirmadoPorPasajero
            )
            if (resultado.requiereConfirmacionRn02 && !confirmadoPorPasajero) {
                _dialogoRn02.value = DialogoSobrecostoRn02State(
                    visible = true,
                    viaje = viaje,
                    tarifaEstimada = viaje.tarifaEstimada,
                    tarifaFinal = tarifaFinalCobrar,
                    porcentajeIncremento = resultado.porcentajeIncremento,
                    metodoPago = metodoPago,
                    mensaje = resultado.mensaje
                )
            } else {
                _dialogoRn02.value = DialogoSobrecostoRn02State(visible = false)
                _mensajeOperacion.value = resultado.mensaje
            }
        }
    }

    fun confirmarSobrecostoRn02() {
        val estado = _dialogoRn02.value
        val viaje = estado.viaje ?: return
        _dialogoRn02.value = DialogoSobrecostoRn02State(visible = false)
        cobrarViajeEnBancoAndino(
            viaje = viaje,
            tarifaFinalCobrar = estado.tarifaFinal,
            metodoPago = estado.metodoPago,
            confirmadoPorPasajero = true
        )
    }

    fun rechazarSobrecostoRn02() {
        _dialogoRn02.value = DialogoSobrecostoRn02State(visible = false)
        _mensajeOperacion.value = "Cobro cancelado por el pasajero (RN-02: tarifa > 15% sin confirmar)."
    }

    fun simularDesvioSobre15Porciento(viaje: Viaje) {
        val nuevaTarifaFinal = ((viaje.tarifaEstimada * 1.25) * 10.0).roundToInt() / 10.0
        cobrarViajeEnBancoAndino(
            viaje = viaje,
            tarifaFinalCobrar = nuevaTarifaFinal,
            metodoPago = viaje.metodoPago,
            confirmadoPorPasajero = false
        )
    }

    fun activarBotonEmergenciaSos(viaje: Viaje?) {
        viewModelScope.launch {
            _estadoSos.value = _estadoSos.value.copy(enviando = true)
            val idViaje = viaje?.id ?: "MV-88120"
            val alerta = viajeRepository.emitirAlertaEmergenciaSos(
                idViaje = idViaje,
                idEmisor = sessionManager.obtenerUserId().ifBlank { "USR-CLI-01" },
                nombreEmisor = sessionManager.obtenerNombreUsuario(),
                telefonoEmisor = "+51 964 112 233",
                lat = _seguimientoState.value.latConductor,
                lng = _seguimientoState.value.lngConductor
            )
            val sincronizada = alerta.syncStatus == EstadoSincronizacion.SINCRONIZADO.name
            _estadoSos.value = EstadoSosPasajero(
                enviando = false,
                alertaActiva = alerta,
                reintentandoCada15s = !sincronizada,
                mensajeConfirmacion = if (sincronizada) {
                    "¡ALERTA SOS (${alerta.id}) recibida en Central de Flota en < 5 s! Ubicación en vivo compartida."
                } else {
                    "Señal débil: Alerta SOS (${alerta.id}) guardada en Room con reintento automático cada 15 s (RNF-07)."
                }
            )
            _mensajeOperacion.value = _estadoSos.value.mensajeConfirmacion
        }
    }

    fun cancelarViaje(viaje: Viaje) {
        viewModelScope.launch {
            val cancelado = viaje.copy(
                estado = "Cancelado",
                motivoCancelacion = "Cancelado por el pasajero desde la app"
            )
            viajeRepository.actualizarViaje(cancelado)
            _mensajeOperacion.value = "Viaje ${viaje.id} marcado como Cancelado."
        }
    }

    fun limpiarMensaje() {
        _mensajeOperacion.value = null
    }

    fun limpiarBannerSos() {
        _estadoSos.value = _estadoSos.value.copy(mensajeConfirmacion = null)
    }

    class Factory(
        private val viajeRepository: ViajeRepository,
        private val syncRepository: SyncRepository,
        private val sessionManager: SessionManager,
        private val connectivityObserver: ConnectivityObserver
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ViajeViewModel(
                viajeRepository,
                syncRepository,
                sessionManager,
                connectivityObserver
            ) as T
        }
    }
}
