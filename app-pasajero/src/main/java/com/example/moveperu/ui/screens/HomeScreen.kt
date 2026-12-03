package com.example.moveperu.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moveperu.model.CatalogoMovePeru
import com.example.moveperu.model.Viaje
import com.example.moveperu.ui.components.BotonEmergenciaSos3Segundos
import com.example.moveperu.ui.components.ConnectivityBanner
import com.example.moveperu.ui.components.MapaSeguimientoEnVivoCard
import com.example.moveperu.ui.components.ViajeCard
import com.example.moveperu.ui.theme.*
import com.example.moveperu.viewmodel.EstadoSosPasajero
import com.example.moveperu.viewmodel.SeguimientoMapaState

@Composable
fun HomeScreen(
    nombrePasajero: String,
    estaConectado: Boolean,
    operacionesPendientes: Int,
    viajes: List<Viaje>,
    seguimiento: SeguimientoMapaState,
    estadoSos: EstadoSosPasajero,
    onSolicitarViaje: () -> Unit,
    onVerHistorial: () -> Unit,
    onVerViajeDetalle: (String) -> Unit,
    onIrASync: () -> Unit,
    onIrAPerfil: () -> Unit,
    onCompartirViaje: (Viaje) -> Unit,
    onActivarSos: (Viaje?) -> Unit
) {
    val viajeActivo = viajes.firstOrNull {
        it.estado.equals("Solicitado", ignoreCase = true) ||
            it.estado.equals("Pendiente", ignoreCase = true) ||
            it.estado.equals("Aceptado", ignoreCase = true) ||
            it.estado.equals("En Camino", ignoreCase = true) ||
            it.estado.equals("En Curso", ignoreCase = true) ||
            it.id == "MV-88120"
    } ?: viajes.firstOrNull()

    val viajeSobrecostoRn02 = viajes.firstOrNull { it.id == "MV-88121" }

    val totalViajes = viajes.size
    val pagadosBancoAndino = viajes.count {
        it.estadoPago.equals("CONFIRMADO", ignoreCase = true) ||
            it.estadoPago.equals("PAGADO", ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        ConnectivityBanner(
            estaConectado = estaConectado,
            operacionesPendientes = operacionesPendientes,
            onClickSync = onIrASync
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Cabecera Pasajero + Cuenta Banco Andino vinculada
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryBlue)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hola, $nombrePasajero",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp
                            )
                            Text(
                                text = "Pasajero Verificado · Huancayo, Junín",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp
                            )
                        }
                        IconButton(onClick = onIrAPerfil) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Perfil",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Cuenta Banco Andino ****2284 (HU-P01)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalance,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD54F),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Banco Andino · Cuenta ****2284 y QR",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    )
                                    Text(
                                        text = "Pagos confirmados hoy: $pagadosBancoAndino · Historial: $totalViajes viajes",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Text(
                                text = "ACTIVA",
                                color = Color(0xFFA7F3D0),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onSolicitarViaje,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentTeal)
                        ) {
                            Icon(Icons.Default.AddLocationAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pedir Viaje", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onVerHistorial,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                        ) {
                            Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Mis Viajes ($totalViajes)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Tarjeta destacada RN-02 si existe MV-88121 pendiente de confirmación (>15%)
            if (viajeSobrecostoRn02 != null && viajeSobrecostoRn02.estadoPago != "CONFIRMADO") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onVerViajeDetalle(viajeSobrecostoRn02.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BancoAndinoBg)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PriceCheck,
                            contentDescription = null,
                            tint = BancoAndinoGold,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "RN-02 · Confirmación de Tarifa · ${viajeSobrecostoRn02.id}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = Color(0xFFD97706)
                            )
                            Text(
                                text = "Estimada S/ ${"%.2f".format(viajeSobrecostoRn02.tarifaEstimada)} → Final S/ ${"%.2f".format(viajeSobrecostoRn02.tarifaFinal)} (+21.7%). Toca para autorizar pago.",
                                fontSize = 11.5.sp,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // Seguimiento en vivo en el mapa + ETA ML-02 + Compartir mi viaje (HU-P02, RF-P04, RF-P05)
            if (viajeActivo != null) {
                MapaSeguimientoEnVivoCard(
                    viaje = viajeActivo,
                    seguimiento = seguimiento,
                    onCompartirViaje = { onCompartirViaje(viajeActivo) }
                )
            }

            // Botón de Emergencia SOS con pulsación de 3 segundos (HU-P03, RF-P06, RNF-07)
            BotonEmergenciaSos3Segundos(
                onActivarSos = { onActivarSos(viajeActivo) },
                mensajeConfirmacion = estadoSos.mensajeConfirmacion,
                reintentandoCada15s = estadoSos.reintentandoCada15s
            )

            // Destinos frecuentes en Huancayo
            Text(
                text = "Destinos Frecuentes en Huancayo",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = PrimaryBlue
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CatalogoMovePeru.destinosFrecuentes.take(3).forEach { dest ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSolicitarViaje() },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = dest.nombre,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = PrimaryBlue,
                                maxLines = 1
                            )
                            Text(
                                text = dest.distrito,
                                fontSize = 10.5.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = "~${dest.tiempoPromedioMin} min",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = SecondaryBlue
                            )
                        }
                    }
                }
            }

            // Viajes recientes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Viajes Recientes y Pagos Banco Andino",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = PrimaryBlue
                )
                TextButton(onClick = onVerHistorial) {
                    Text("Ver todos ($totalViajes)")
                }
            }

            viajes.take(4).forEach { v ->
                ViajeCard(
                    viaje = v,
                    onClick = { onVerViajeDetalle(v.id) }
                )
            }
        }
    }
}
