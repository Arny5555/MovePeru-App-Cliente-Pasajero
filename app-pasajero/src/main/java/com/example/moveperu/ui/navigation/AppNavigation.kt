package com.example.moveperu.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.moveperu.ui.screens.*
import com.example.moveperu.viewmodel.AuthViewModel
import com.example.moveperu.viewmodel.CalificacionViewModel
import com.example.moveperu.viewmodel.SyncViewModel
import com.example.moveperu.viewmodel.ViajeViewModel

@Composable
fun AppNavigation(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    viajeViewModel: ViajeViewModel,
    calificacionViewModel: CalificacionViewModel,
    syncViewModel: SyncViewModel
) {
    val sesionActiva by authViewModel.sesionActiva.collectAsState()
    val loginState by authViewModel.uiState.collectAsState()
    val usuarioActual by authViewModel.usuarioActual.collectAsState()

    val viajes by viajeViewModel.viajesFiltrados.collectAsState()
    val todosLosViajes by viajeViewModel.todosLosViajes.collectAsState()
    val busqueda by viajeViewModel.busqueda.collectAsState()
    val filtroEstado by viajeViewModel.filtroEstado.collectAsState()
    val seguimiento by viajeViewModel.seguimientoState.collectAsState()
    val dialogoRn02 by viajeViewModel.dialogoRn02.collectAsState()
    val estadoSos by viajeViewModel.estadoSos.collectAsState()
    val mensajeOperacion by viajeViewModel.mensajeOperacion.collectAsState()

    val estaConectado by syncViewModel.estaConectado.collectAsState()
    val cantidadPendientes by syncViewModel.cantidadPendientes.collectAsState()
    val operacionesPendientes by syncViewModel.operacionesPendientes.collectAsState()
    val sincronizando by syncViewModel.sincronizando.collectAsState()
    val metadata by syncViewModel.metadata.collectAsState()
    val mensajeSync by syncViewModel.mensajeSync.collectAsState()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(
                sesionActiva = sesionActiva,
                onNavToHome = {
                    navController.navigate("home") {
                        popUpTo("splash") { inclusive = true }
                    }
                },
                onNavToLogin = {
                    navController.navigate("login") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }

        composable("login") {
            LoginScreen(
                uiState = loginState,
                onIniciarSesion = { user, pass -> authViewModel.iniciarSesion(user, pass) },
                onRegistrarPasajero = { nombre, user, dni, tel, pass ->
                    authViewModel.registrarPasajero(nombre, user, dni, tel, pass)
                },
                onLoginExitoso = {
                    authViewModel.limpiarEstado()
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("home") {
            HomeScreen(
                nombrePasajero = usuarioActual?.nombreCompleto ?: "Lucía Mendoza",
                estaConectado = estaConectado,
                operacionesPendientes = cantidadPendientes,
                viajes = todosLosViajes,
                seguimiento = seguimiento,
                estadoSos = estadoSos,
                onSolicitarViaje = { navController.navigate("form") },
                onVerHistorial = { navController.navigate("list") },
                onVerViajeDetalle = { id -> navController.navigate("detail/$id") },
                onIrASync = { navController.navigate("sync") },
                onIrAPerfil = { navController.navigate("perfil") },
                onCompartirViaje = { v -> viajeViewModel.generarEnlaceCompartirViaje(v) },
                onActivarSos = { v -> viajeViewModel.activarBotonEmergenciaSos(v) }
            )
        }

        composable("list") {
            ListScreen(
                viajes = viajes,
                busqueda = busqueda,
                filtroEstado = filtroEstado,
                estaConectado = estaConectado,
                operacionesPendientes = cantidadPendientes,
                onBusquedaChange = viajeViewModel::actualizarBusqueda,
                onFiltroChange = viajeViewModel::actualizarFiltroEstado,
                onSeleccionarViaje = { id -> navController.navigate("detail/$id") },
                onNuevoViaje = { navController.navigate("form") },
                onIrASync = { navController.navigate("sync") },
                onVolver = { navController.popBackStack() }
            )
        }

        composable("form") {
            FormScreen(
                calcularTarifa = viajeViewModel::calcularTarifaDinamica,
                onSolicitarViaje = { origen, destino, tipo, metodoPago, notas ->
                    viajeViewModel.crearSolicitudViaje(
                        origen = origen,
                        destino = destino,
                        tipoVehiculo = tipo,
                        metodoPago = metodoPago,
                        notasCliente = notas
                    ) { creado ->
                        navController.navigate("detail/${creado.id}") {
                            popUpTo("home")
                        }
                    }
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = "detail/{viajeId}",
            arguments = listOf(navArgument("viajeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val viajeId = backStackEntry.arguments?.getString("viajeId").orEmpty()
            val viaje = todosLosViajes.find { it.id == viajeId }
            val pago by viajeViewModel.observarPagoPorViaje(viajeId).collectAsState(initial = null)
            val calif by calificacionViewModel.observarCalificacionDeViaje(viajeId).collectAsState(initial = null)

            DetailScreen(
                viaje = viaje,
                pago = pago,
                calificacion = calif,
                seguimiento = seguimiento,
                dialogoRn02 = dialogoRn02,
                estadoSos = estadoSos,
                mensajeOperacion = mensajeOperacion,
                onCobrarBancoAndino = { v -> viajeViewModel.cobrarViajeEnBancoAndino(v) },
                onSimularSobrecostoRn02 = { v -> viajeViewModel.simularDesvioSobre15Porciento(v) },
                onConfirmarRn02 = viajeViewModel::confirmarSobrecostoRn02,
                onRechazarRn02 = viajeViewModel::rechazarSobrecostoRn02,
                onCompartirViaje = { v -> viajeViewModel.generarEnlaceCompartirViaje(v) },
                onActivarSos = { v -> viajeViewModel.activarBotonEmergenciaSos(v) },
                onCalificar = { id -> navController.navigate("calificar/$id") },
                onCancelarViaje = { v -> viajeViewModel.cancelarViaje(v) },
                onLimpiarMensaje = viajeViewModel::limpiarMensaje,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = "calificar/{viajeId}",
            arguments = listOf(navArgument("viajeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val viajeId = backStackEntry.arguments?.getString("viajeId").orEmpty()
            val viaje = todosLosViajes.find { it.id == viajeId }

            CalificacionScreen(
                viaje = viaje,
                onGuardar = { estrellas, comentario, aspectos ->
                    calificacionViewModel.guardarCalificacion(
                        viajeId = viajeId,
                        conductorNombre = viaje?.conductor ?: "Carlos Quispe",
                        conductorId = viaje?.idConductor ?: "USR-CON-01",
                        estrellas = estrellas,
                        comentario = comentario,
                        aspectosDestacados = aspectos,
                        onGuardado = { navController.popBackStack() }
                    )
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable("sync") {
            SyncScreen(
                estaConectado = estaConectado,
                sincronizando = sincronizando,
                operacionesPendientes = operacionesPendientes,
                metadata = metadata,
                mensajeSync = mensajeSync,
                onSincronizarAhora = syncViewModel::sincronizarAhora,
                onVolver = { navController.popBackStack() }
            )
        }

        composable("perfil") {
            PerfilScreen(
                usuario = usuarioActual,
                totalViajes = todosLosViajes.size,
                onCerrarSesion = {
                    authViewModel.cerrarSesion()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onVolver = { navController.popBackStack() }
            )
        }
    }
}
