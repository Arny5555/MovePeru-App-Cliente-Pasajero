package com.example.moveperu.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moveperu.model.Viaje
import com.example.moveperu.ui.components.ConnectivityBanner
import com.example.moveperu.ui.components.ViajeCard
import com.example.moveperu.ui.theme.BackgroundLight
import com.example.moveperu.ui.theme.PrimaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    viajes: List<Viaje>,
    busqueda: String,
    filtroEstado: String,
    estaConectado: Boolean,
    operacionesPendientes: Int,
    onBusquedaChange: (String) -> Unit,
    onFiltroChange: (String) -> Unit,
    onSeleccionarViaje: (String) -> Unit,
    onNuevoViaje: () -> Unit,
    onIrASync: () -> Unit,
    onVolver: () -> Unit
) {
    val estados = listOf("Todos", "En Curso", "Completado", "Pendiente", "Cancelado")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Actividad (${viajes.size})",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "Tus viajes y comprobantes Banco Andino",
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
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNuevoViaje,
                containerColor = PrimaryBlue,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Solicitar Viaje", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(padding)
        ) {
            ConnectivityBanner(
                estaConectado = estaConectado,
                operacionesPendientes = operacionesPendientes,
                onClickSync = onIrASync
            )

            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = onBusquedaChange,
                    placeholder = { Text("Buscar por código MV, origen, destino, BA-50321...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    estados.forEach { est ->
                        FilterChip(
                            selected = filtroEstado.equals(est, ignoreCase = true),
                            onClick = { onFiltroChange(est) },
                            label = { Text(est, fontSize = 11.sp) }
                        )
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 300.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(viajes, key = { it.id }) { viaje ->
                    ViajeCard(
                        viaje = viaje,
                        onClick = { onSeleccionarViaje(viaje.id) }
                    )
                }
            }
        }
    }
}
