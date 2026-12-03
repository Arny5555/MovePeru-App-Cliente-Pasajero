package com.example.moveperu.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moveperu.model.Viaje
import com.example.moveperu.ui.theme.*
import com.example.moveperu.viewmodel.SeguimientoMapaState
import kotlinx.coroutines.delay

@Composable
fun MapaSeguimientoEnVivoCard(
    viaje: Viaje,
    seguimiento: SeguimientoMapaState,
    onCompartirViaje: () -> Unit
) {
    val progresoAnimado by animateFloatAsState(
        targetValue = seguimiento.progresoConductor,
        animationSpec = tween(durationMillis = 800),
        label = "progresoConductor"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Seguimiento en Vivo · Huancayo (RF-P04)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = PrimaryBlue
                    )
                    Text(
                        text = seguimiento.ultimaActualizacion,
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFE3F2FD)
                ) {
                    Text(
                        text = "ETA ML-02: ${seguimiento.etaMinutosMl02} min",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = SecondaryBlue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Mapa vectorial de Huancayo con calles, ruta y posición del vehículo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(195.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFEAF2F8))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Cuadrícula de avenidas principales de Huancayo (Av. Real, Giráldez, Ferrocarril)
                    val gridColor = Color(0xFFD4E2EE)
                    for (i in 1..6) {
                        val y = h * (i / 7f)
                        drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 3f)
                    }
                    for (j in 1..7) {
                        val x = w * (j / 8f)
                        drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 3f)
                    }

                    // Río Shullcas / Mantaro decorativo
                    val riverPath = Path().apply {
                        moveTo(0f, h * 0.2f)
                        quadraticTo(w * 0.45f, h * 0.55f, w, h * 0.85f)
                    }
                    drawPath(riverPath, color = Color(0xFFB3E5FC), style = Stroke(width = 12f))

                    val start = Offset(w * 0.14f, h * 0.78f)
                    val control = Offset(w * 0.48f, h * 0.25f)
                    val end = Offset(w * 0.86f, h * 0.22f)

                    // Ruta completa punteada
                    val routePath = Path().apply {
                        moveTo(start.x, start.y)
                        quadraticTo(control.x, control.y, end.x, end.y)
                    }
                    drawPath(
                        path = routePath,
                        color = SecondaryBlue.copy(alpha = 0.45f),
                        style = Stroke(
                            width = 8f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), 0f)
                        )
                    )

                    // Punto Origen (Verde)
                    drawCircle(color = StatusCompleted, radius = 16f, center = start)
                    drawCircle(color = Color.White, radius = 7f, center = start)

                    // Punto Destino (Rojo)
                    drawCircle(color = SosRed, radius = 16f, center = end)
                    drawCircle(color = Color.White, radius = 7f, center = end)

                    // Posición interpolada del vehículo en la curva Bézier cuadrática
                    val t = progresoAnimado.coerceIn(0f, 1f)
                    val oneMinusT = 1f - t
                    val carX = oneMinusT * oneMinusT * start.x + 2 * oneMinusT * t * control.x + t * t * end.x
                    val carY = oneMinusT * oneMinusT * start.y + 2 * oneMinusT * t * control.y + t * t * end.y
                    val carCenter = Offset(carX, carY)

                    // Halo de radar del auto en vivo
                    drawCircle(
                        color = SecondaryBlue.copy(alpha = 0.22f),
                        radius = 34f,
                        center = carCenter
                    )
                    drawCircle(
                        color = PrimaryBlue,
                        radius = 18f,
                        center = carCenter
                    )
                    drawCircle(
                        color = AccentTeal,
                        radius = 8f,
                        center = carCenter
                    )
                }

                // Etiquetas superpuestas
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.92f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${viaje.conductor} · ${seguimiento.velocidadKmh} km/h",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                }

                Text(
                    text = "GPS (${"%.4f".format(seguimiento.latConductor)}, ${"%.4f".format(seguimiento.lngConductor)})",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryBlue,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White.copy(alpha = 0.9f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Botón Compartir mi viaje (RF-P05)
            OutlinedButton(
                onClick = onCompartirViaje,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Compartir mi viaje",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Compartir mi viaje (Enlace válido en curso · RF-P05)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            }

            if (seguimiento.enlaceCompartido.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (seguimiento.enlaceActivo) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = seguimiento.enlaceCompartido,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (seguimiento.enlaceActivo) StatusCompleted else SosRed,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BotonEmergenciaSos3Segundos(
    onActivarSos: () -> Unit,
    mensajeConfirmacion: String?,
    reintentandoCada15s: Boolean
) {
    var presionando by remember { mutableStateOf(false) }
    var progresoSegundos by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(presionando) {
        if (presionando) {
            progresoSegundos = 0f
            val pasos = 30
            for (i in 1..pasos) {
                delay(100L) // 30 * 100ms = 3.0 segundos exactos (HU-P03 / RF-P06)
                if (!presionando) break
                progresoSegundos = i / pasos.toFloat()
            }
            if (presionando && progresoSegundos >= 0.99f) {
                onActivarSos()
                presionando = false
                progresoSegundos = 0f
            }
        } else {
            progresoSegundos = 0f
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "SOS",
                    tint = SosRed,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Botón de Emergencia SOS (HU-P03 · RF-P06 · RNF-07)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    color = SosRedDark
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Mantén presionado durante 3 segundos para enviar tu ubicación en vivo y datos del viaje a la Central en < 5 s.",
                fontSize = 11.5.sp,
                color = Color(0xFF7F1D1D),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (presionando) SosRedDark else SosRed)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                presionando = true
                                tryAwaitRelease()
                                presionando = false
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                if (presionando) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progresoSegundos)
                            .align(Alignment.CenterStart)
                            .background(Color(0xFFFFB300).copy(alpha = 0.45f))
                    )
                }
                Text(
                    text = if (presionando) {
                        "MANTÉN PRESIONADO... ${"%.1f".format(progresoSegundos * 3f)} / 3.0 s"
                    } else {
                        "MANTENER PRESIONADO 3 SEGUNDOS · SOS EMERGENCIA"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp
                )
            }

            // Botón auxiliar de activación directa para pruebas rápidas en emulador con clic simple
            TextButton(onClick = onActivarSos) {
                Text(
                    text = "Simular pulsación de 3s (Prueba rápida para sustentación)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SosRedDark
                )
            }

            if (mensajeConfirmacion != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = mensajeConfirmacion,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = SosRedDark
                        )
                        if (reintentandoCada15s) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "RNF-07 activo: Reintentando envío cada 15 segundos automáticamente.",
                                fontSize = 10.5.sp,
                                color = BancoAndinoGold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QrBancoAndinoBox(codigoViaje: String, monto: Double) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(12.dp)
    ) {
        Text(
            text = "QR Interoperable · Banco Andino",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            color = PrimaryBlue
        )
        Spacer(modifier = Modifier.height(6.dp))
        Canvas(modifier = Modifier.size(110.dp)) {
            val cell = size.width / 11f
            for (r in 0 until 11) {
                for (c in 0 until 11) {
                    val isCorner = (r < 3 && c < 3) || (r < 3 && c > 7) || (r > 7 && c < 3)
                    val pattern = ((r * 31 + c * 17 + codigoViaje.hashCode()) % 2 == 0)
                    if (isCorner || pattern) {
                        drawRect(
                            color = PrimaryBlue,
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell * 0.9f, cell * 0.9f)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Viaje $codigoViaje · S/ ${"%.2f".format(monto)}",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = BancoAndinoGold
        )
    }
}
