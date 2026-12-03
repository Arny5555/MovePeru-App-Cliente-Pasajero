package com.example.moveperu.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moveperu.model.Viaje
import com.example.moveperu.ui.theme.BackgroundLight
import com.example.moveperu.ui.theme.BancoAndinoGold
import com.example.moveperu.ui.theme.PrimaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalificacionScreen(
    viaje: Viaje?,
    onGuardar: (Int, String, List<String>) -> Unit,
    onVolver: () -> Unit
) {
    var estrellas by remember { mutableIntStateOf(5) }
    var comentario by remember { mutableStateOf("Conductor puntual, vehículo limpio y pago inmediato con Banco Andino.") }
    val opcionesAspectos = listOf("Puntualidad", "Seguridad", "Vehículo limpio", "Ruta óptima", "Trato amable")
    val seleccionados = remember { mutableStateListOf("Puntualidad", "Seguridad") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Calificar Viaje ${viaje?.id ?: ""}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    )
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
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = viaje?.conductor ?: "Conductor MovePerú",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = PrimaryBlue
                    )
                    Text(
                        text = "${viaje?.origen ?: ""} → ${viaje?.destino ?: ""}",
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (i in 1..5) {
                            IconButton(onClick = { estrellas = i }) {
                                Icon(
                                    imageVector = if (i <= estrellas) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "$i estrellas",
                                    tint = BancoAndinoGold,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "$estrellas de 5 estrellas",
                        fontWeight = FontWeight.Bold,
                        color = BancoAndinoGold
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Aspectos destacados del conductor",
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        opcionesAspectos.take(3).forEach { asp ->
                            val activo = seleccionados.contains(asp)
                            FilterChip(
                                selected = activo,
                                onClick = {
                                    if (activo) seleccionados.remove(asp) else seleccionados.add(asp)
                                },
                                label = { Text(asp, fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = comentario,
                        onValueChange = { comentario = it },
                        label = { Text("Comentario sobre el viaje") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Button(
                onClick = { onGuardar(estrellas, comentario, seleccionados.toList()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Guardar Calificación (Room + Sync)", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
