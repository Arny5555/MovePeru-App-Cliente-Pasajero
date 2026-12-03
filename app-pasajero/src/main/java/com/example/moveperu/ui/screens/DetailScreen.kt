package com.example.moveperu.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moveperu.data.local.entities.CalificacionEntity
import com.example.moveperu.data.local.entities.PagoEntity
import com.example.moveperu.model.Viaje
import com.example.moveperu.ui.components.*
import com.example.moveperu.ui.theme.*
import com.example.moveperu.viewmodel.DialogoSobrecostoRn02State
import com.example.moveperu.viewmodel.EstadoSosPasajero
import com.example.moveperu.viewmodel.SeguimientoMapaState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    viaje: Viaje?,
    pago: PagoEntity?,
    calificacion: CalificacionEntity?,
    seguimiento: SeguimientoMapaState,
    dialogoRn02: DialogoSobrecostoRn02State,
    estadoSos: EstadoSosPasajero,
    mensajeOperacion: String?,
    onCobrarBancoAndino: (Viaje) -> Unit,
    onSimularSobrecostoRn02: (Viaje) -> Unit,
    onConfirmarRn02: () -> Unit,
    onRechazarRn02: () -> Unit,
    onCompartirViaje: (Viaje) -> Unit,
    onActivarSos: (Viaje) -> Unit,
    onCalificar: (String) -> Unit,
    onCancelarViaje: (Viaje) -> Unit,
    onLimpiarMensaje: () -> Unit,
    onVolver: () -> Unit
) {
    if (viaje == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Viaje no encontrado en Room")
        }
        return
    }

    val pagoConfirmado = viaje.estadoPago.equals("CONFIRMADO", ignoreCase = true) ||
        viaje.estadoPago.equals("PAGADO", ignoreCase = true)

    val incrementoPct = if (viaje.tarifaEstimada > 0) {
        (((viaje.tarifaFinal - viaje.tarifaEstimada) / viaje.tarifaEstimada) * 1000.0).roundToInt() / 10.0
    } else 0.0

    // Diálogo explícito RN-02 cuando la tarifa final supera en más de 15 % a la estimada
    if (dialogoRn02.visible) {
        AlertDialog(
            onDismissRequest = onRechazarRn02,
            icon = {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = BancoAndinoGold,
                    modifier = Modifier.size(34.dp)
                )
            },
            title = {
                Text(
                    text = "Confirmar Tarifa Final (RN-02 · > 15%)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    color = PrimaryBlue
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "La tarifa final supera en +${"%.1f".format(dialogoRn02.porcentajeIncremento)}% a la tarifa estimada inicial (umbral RN-02: 15%).",
                        fontSize = 13.sp,
                        color = TextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BancoAndinoBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "• Tarifa Estimada: S/ ${"%.2f".format(dialogoRn02.tarifaEstimada)}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "• Nueva Tarifa Final: S/ ${"%.2f".format(dialogoRn02.tarifaFinal)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BancoAndinoGold
                            )
                            Text(
                                text = "• Medio de pago: ${dialogoRn02.metodoPago}",
                                fontSize = 12.sp
                            )
                        }
                    }
                    Text(
                        text = "¿Autorizas explícitamente a Banco Andino debitar el nuevo monto?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = PrimaryBlue
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = onConfirmarRn02,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Autorizar y Cobrar S/ ${"%.2f".format(dialogoRn02.tarifaFinal)}")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = onRechazarRn02) {
                    Text("Rechazar Cobro")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Viaje ${viaje.id} · ${viaje.estado}",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "Seguimiento en Ruta y Pago Banco Andino",
                            fontSize = 11.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (mensajeOperacion != null) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = mensajeOperacion,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onLimpiarMensaje) {
                            Text("OK", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            // Resumen de ruta y tiempos
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${viaje.id} · ${viaje.tipoVehiculo}",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = PrimaryBlue
                        )
                        SyncStatusIndicator(estado = viaje.syncStatus)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Origen: ${viaje.origen}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Destino: ${viaje.destino}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Conductor: ${viaje.conductor} · Distancia: ${viaje.distanciaKm} km (${viaje.duracionMin} min)",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "Tiempos: Solicitado ${viaje.horaSolicitud.ifBlank { "10:12" }} · Aceptado ${viaje.horaAceptacion.ifBlank { "10:13" }} · Fin ${viaje.horaFin.ifBlank { "En ruta" }}",
                        fontSize = 11.5.sp,
                        color = TextSecondary
                    )
                }
            }

            // Panel Financiero Banco Andino (HU-P01, RF-P01, RF-P02, RF-P03, RN-01, RN-02)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (pagoConfirmado) Color(0xFFE8F5E9) else BancoAndinoBg
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccountBalance,
                                contentDescription = null,
                                tint = if (pagoConfirmado) StatusCompleted else BancoAndinoGold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Núcleo Financiero Banco Andino",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = PrimaryBlue
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (pagoConfirmado) StatusCompleted else BancoAndinoGold
                        ) {
                            Text(
                                text = if (pagoConfirmado) "PAGADO" else "PENDIENTE",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Tarifa Estimada", fontSize = 11.sp, color = TextSecondary)
                            Text(
                                "S/ ${"%.2f".format(viaje.tarifaEstimada)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        Column {
                            Text("Tarifa Final", fontSize = 11.sp, color = TextSecondary)
                            Text(
                                "S/ ${"%.2f".format(viaje.tarifaFinal)}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                color = PrimaryBlue
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Variación (RN-02)", fontSize = 11.sp, color = TextSecondary)
                            Text(
                                text = "${if (incrementoPct >= 0) "+" else ""}${"%.1f".format(incrementoPct)}%",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = if (incrementoPct > 15.0) SosRed else StatusCompleted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Medio elegido: ${viaje.metodoPago}" +
                            if (viaje.numeroOperacionBanco.isNotBlank()) " · N° Operación: ${viaje.numeroOperacionBanco}" else "",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )

                    if (pago != null && pago.numeroOperacionBanco.isNotBlank()) {
                        Text(
                            text = "RN-01 Verificado: Confirmación bancaria ${pago.numeroOperacionBanco} (${pago.fechaHora})",
                            fontSize = 11.5.sp,
                            color = StatusCompleted,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (viaje.metodoPago == "QR") {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            QrBancoAndinoBox(codigoViaje = viaje.id, monto = viaje.tarifaFinal)
                        }
                    }

                    if (!pagoConfirmado) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onCobrarBancoAndino(viaje) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                        ) {
                            Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Cobrar en Banco Andino (S/ ${"%.2f".format(viaje.tarifaFinal)})",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedButton(
                            onClick = { onSimularSobrecostoRn02(viaje) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Probar Regla RN-02 (Simular desvío +25% > 15%)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Mapa de seguimiento en vivo (HU-P02, RF-P04, RF-P05)
            MapaSeguimientoEnVivoCard(
                viaje = viaje,
                seguimiento = seguimiento,
                onCompartirViaje = { onCompartirViaje(viaje) }
            )

            // Botón SOS 3 segundos (HU-P03, RF-P06, RNF-07)
            BotonEmergenciaSos3Segundos(
                onActivarSos = { onActivarSos(viaje) },
                mensajeConfirmacion = estadoSos.mensajeConfirmacion,
                reintentandoCada15s = estadoSos.reintentandoCada15s
            )

            // Calificación del viaje (RF-P07)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Calificación del Servicio (RF-P07)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = PrimaryBlue
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (calificacion != null) {
                        Text(
                            text = "★".repeat(calificacion.estrellas) + " (${calificacion.estrellas}/5) · ${calificacion.comentario}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = BancoAndinoGold
                        )
                    } else {
                        Text(
                            text = "Aún no has calificado este viaje.",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onCalificar(viaje.id) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (calificacion == null) "Calificar Conductor" else "Editar Calificación")
                        }
                        if (!viaje.estado.equals("Cancelado", ignoreCase = true) && !pagoConfirmado) {
                            OutlinedButton(
                                onClick = { onCancelarViaje(viaje) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SosRed)
                            ) {
                                Text("Cancelar")
                            }
                        }
                    }
                }
            }
        }
    }
}
