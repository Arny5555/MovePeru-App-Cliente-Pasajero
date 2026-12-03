package com.example.moveperu.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moveperu.model.CatalogoMovePeru
import com.example.moveperu.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    calcularTarifa: (String, String, String) -> Triple<Double, Double, Int>,
    onSolicitarViaje: (String, String, String, String, String) -> Unit,
    onVolver: () -> Unit
) {
    var origen by remember { mutableStateOf("El Tambo - UNCP") }
    var destino by remember { mutableStateOf("Plaza Constitución - Centro") }
    var tipoVehiculo by remember { mutableStateOf("Económico") }
    var metodoPago by remember { mutableStateOf("CUENTA_BANCO_ANDINO") }
    var notasCliente by remember { mutableStateOf("Recoger en puerta principal") }
    var errorValidacion by remember { mutableStateOf<String?>(null) }

    val (tarifaEstimada, distanciaKm, minutosEstimados) = remember(origen, destino, tipoVehiculo) {
        calcularTarifa(origen, destino, tipoVehiculo)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "¿A dónde vamos?",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Elige tu destino, vehículo y medio de pago",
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
            // Origen y Destino
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "1. Punto de partida y destino en Huancayo",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = PrimaryBlue
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = origen,
                        onValueChange = {
                            origen = it
                            errorValidacion = null
                        },
                        label = { Text("Punto de Origen") },
                        leadingIcon = { Icon(Icons.Default.Place, contentDescription = null, tint = StatusCompleted) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = destino,
                        onValueChange = {
                            destino = it
                            errorValidacion = null
                        },
                        label = { Text("Punto de Destino") },
                        leadingIcon = { Icon(Icons.Default.Place, contentDescription = null, tint = SosRed) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Chips rápidos de destinos frecuentes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CatalogoMovePeru.destinosFrecuentes.take(3).forEach { dest ->
                            AssistChip(
                                onClick = {
                                    destino = dest.nombre
                                    errorValidacion = null
                                },
                                label = { Text(dest.nombre.take(15), fontSize = 10.5.sp) }
                            )
                        }
                    }
                }
            }

            // Selección de Categoría de Vehículo
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "2. Categoría de Vehículo",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = PrimaryBlue
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CatalogoMovePeru.categoriasVehiculo.forEach { cat ->
                            val seleccionado = tipoVehiculo == cat.nombre
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (seleccionado) PrimaryBlue.copy(alpha = 0.1f) else BackgroundLight)
                                    .border(
                                        width = if (seleccionado) 2.dp else 1.dp,
                                        color = if (seleccionado) PrimaryBlue else Color.LightGray,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { tipoVehiculo = cat.nombre }
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsCar,
                                    contentDescription = null,
                                    tint = if (seleccionado) PrimaryBlue else TextSecondary
                                )
                                Text(
                                    text = cat.nombre,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = PrimaryBlue
                                )
                                Text(
                                    text = "Base S/ ${cat.tarifaBase}",
                                    fontSize = 10.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // HU-P01 / RF-P01: Selección de Medio de Pago antes de pedir el viaje (QR o Cuenta Banco Andino)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Medio de Pago · Banco Andino",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = PrimaryBlue
                    )
                    Text(
                        text = "Pago 100% digital sin efectivo ni vueltos.",
                        fontSize = 11.5.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val esCuenta = metodoPago == "CUENTA_BANCO_ANDINO"
                        val esQr = metodoPago == "QR"

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (esCuenta) BancoAndinoBg else BackgroundLight)
                                .border(
                                    width = if (esCuenta) 2.dp else 1.dp,
                                    color = if (esCuenta) BancoAndinoGold else Color.LightGray,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { metodoPago = "CUENTA_BANCO_ANDINO" }
                                .padding(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalance,
                                contentDescription = null,
                                tint = BancoAndinoGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Cuenta Banco Andino",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp,
                                color = PrimaryBlue
                            )
                            Text(
                                text = "Débito directo ****2284",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (esQr) BancoAndinoBg else BackgroundLight)
                                .border(
                                    width = if (esQr) 2.dp else 1.dp,
                                    color = if (esQr) BancoAndinoGold else Color.LightGray,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { metodoPago = "QR" }
                                .padding(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCode2,
                                contentDescription = null,
                                tint = BancoAndinoGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Pago con QR",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp,
                                color = PrimaryBlue
                            )
                            Text(
                                text = "QR interoperable al finalizar",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Resumen de Tarifa Estimada (RF-P02)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryBlue)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Tarifa Estimada",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$distanciaKm km · ~$minutosEstimados min",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "S/ ${"%.2f".format(tarifaEstimada)}",
                            color = Color(0xFF00C853),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notasCliente,
                onValueChange = { notasCliente = it },
                label = { Text("Notas para el conductor (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            if (errorValidacion != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFFEBEE),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorValidacion!!,
                        color = SosRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Button(
                onClick = {
                    if (origen.isBlank() || destino.isBlank()) {
                        errorValidacion = "Por favor ingresa tanto el origen como el destino."
                    } else if (origen.trim().equals(destino.trim(), ignoreCase = true)) {
                        errorValidacion = "Validación MovePerú: El origen y el destino no pueden ser iguales."
                    } else {
                        onSolicitarViaje(origen, destino, tipoVehiculo, metodoPago, notasCliente)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text(
                    text = "Confirmar Solicitud · S/ ${"%.2f".format(tarifaEstimada)} ($metodoPago)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp
                )
            }
        }
    }
}
