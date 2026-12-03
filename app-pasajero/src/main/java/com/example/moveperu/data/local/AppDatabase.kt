package com.example.moveperu.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.moveperu.data.local.dao.*
import com.example.moveperu.data.local.entities.*
import com.example.moveperu.model.EstadoSincronizacion
import com.example.moveperu.util.HashUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UsuarioEntity::class,
        ViajeEntity::class,
        CalificacionEntity::class,
        PagoEntity::class,
        AlertaEmergenciaEntity::class,
        OperacionPendienteEntity::class,
        SyncMetadataEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun viajeDao(): ViajeDao
    abstract fun calificacionDao(): CalificacionDao
    abstract fun pagoAlertaDao(): PagoAlertaDao
    abstract fun operacionPendienteDao(): OperacionPendienteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "moveperu_pasajero_db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.let { poblarDatosSemilla(it) }
                            }
                        }

                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.let { database ->
                                    if (database.usuarioDao().contarUsuarios() == 0) {
                                        poblarDatosSemilla(database)
                                    }
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun poblarDatosSemilla(database: AppDatabase) {
            val hash1234 = HashUtil.sha256("1234")
            val usuarios = listOf(
                UsuarioEntity(
                    id = "USR-CLI-01",
                    username = "cliente01",
                    passwordHash = hash1234,
                    nombreCompleto = "Lucía Mendoza",
                    rol = "CLIENTE",
                    dni = "72348910",
                    telefono = "+51 964 112 233",
                    email = "lucia.mendoza@moveperu.pe",
                    calificacionPromedio = 4.95,
                    activo = true
                ),
                UsuarioEntity(
                    id = "USR-CLI-02",
                    username = "cliente02",
                    passwordHash = hash1234,
                    nombreCompleto = "Arny Ruben Saravia Chavez",
                    rol = "CLIENTE",
                    dni = "74891023",
                    telefono = "+51 964 998 877",
                    email = "arny.saravia@moveperu.pe",
                    calificacionPromedio = 5.0,
                    activo = true
                )
            )
            database.usuarioDao().insertarTodos(usuarios)

            val origenes = listOf(
                "El Tambo - UNCP", "Plaza Constitución - Centro", "Real Plaza Huancayo",
                "Terminal Los Andes", "Parque de la Identidad Wanka", "Hospital Ramiro Prialé",
                "Universidad Continental", "Chilca - Av. 9 de Diciembre", "San Carlos - Clínica Ortega",
                "Pilcomayo - Cruce Principal", "Cerrito de la Libertad", "Open Plaza Huancayo"
            )
            val destinos = listOf(
                "Plaza Constitución - Centro", "Real Plaza Huancayo", "El Tambo - UNCP",
                "Hospital Daniel Alcides Carrión", "Parque Huamanmarca", "Terminal Terrestre Huancayo",
                "Estación Ferrocarril Central", "Aeropuerto Francisco Carlé (Jauja)", "San Agustín de Cajas",
                " Sapallanga - Plaza Principal", "Feria Dominical Av. Huancavelica", " Estadio Huancayo"
            )
            val conductores = listOf(
                "Carlos Quispe · W2B-451",
                "Jorge Huamán · W3C-892",
                "Miguel Castro · W1A-774",
                "Raúl Poma · W4F-118"
            )

            val now = System.currentTimeMillis()
            val listaViajes = mutableListOf<ViajeEntity>()
            val listaPagos = mutableListOf<PagoEntity>()

            // Viaje activo MV-88120
            listaViajes.add(
                ViajeEntity(
                    id = "MV-88120",
                    pasajero = "Lucía Mendoza",
                    idPasajero = "USR-CLI-01",
                    conductor = "Carlos Quispe · W2B-451",
                    idConductor = "USR-CON-01",
                    origen = "El Tambo - UNCP",
                    destino = "Plaza Constitución - Centro",
                    tarifa = 12.40,
                    tarifaEstimada = 11.50,
                    tarifaFinal = 12.40,
                    comisionMovePeru = 2.48,
                    gananciaConductor = 9.92,
                    distanciaKm = 4.2,
                    duracionMin = 14,
                    etaMinutos = 6,
                    estado = "En Curso",
                    fecha = "2026-11-04 10:15",
                    metodoPago = "CUENTA_BANCO_ANDINO",
                    estadoPago = "CONFIRMADO",
                    numeroOperacionBanco = "BA-50321",
                    confirmadoPorPasajero = true,
                    tipoVehiculo = "Económico",
                    notasCliente = "Frente a puerta principal UNCP",
                    syncStatus = EstadoSincronizacion.SINCRONIZADO.name,
                    updatedAt = now + 1000
                )
            )
            listaPagos.add(
                PagoEntity(
                    id = "PAG-88120",
                    idViaje = "MV-88120",
                    idPasajero = "USR-CLI-01",
                    idConductor = "USR-CON-01",
                    montoEstimado = 11.50,
                    montoCobrado = 12.40,
                    comisionMovePeru = 2.48,
                    netoConductor = 9.92,
                    metodoPago = "CUENTA_BANCO_ANDINO",
                    estado = "CONFIRMADO",
                    numeroOperacionBanco = "BA-50321",
                    requiereConfirmacionSobrecosto = false,
                    confirmadoPorPasajero = true,
                    fechaHora = "2026-11-04 10:31:15",
                    updatedAt = now + 1000
                )
            )

            // Viaje MV-88121 con tarifa > 15% para demostrar RN-02
            listaViajes.add(
                ViajeEntity(
                    id = "MV-88121",
                    pasajero = "Lucía Mendoza",
                    idPasajero = "USR-CLI-01",
                    conductor = "Carlos Quispe · W2B-451",
                    idConductor = "USR-CON-01",
                    origen = "Real Plaza Huancayo",
                    destino = "Aeropuerto Jauja (Vía Expresa)",
                    tarifa = 21.90,
                    tarifaEstimada = 18.00,
                    tarifaFinal = 21.90,
                    comisionMovePeru = 4.38,
                    gananciaConductor = 17.52,
                    distanciaKm = 7.4,
                    duracionMin = 24,
                    etaMinutos = 5,
                    estado = "Pendiente",
                    fecha = "2026-11-04 10:42",
                    metodoPago = "QR",
                    estadoPago = "PENDIENTE",
                    numeroOperacionBanco = "",
                    confirmadoPorPasajero = false,
                    tipoVehiculo = "Confort",
                    notasCliente = "Desvío por obras supera +21.7% (requiere confirmación RN-02)",
                    syncStatus = EstadoSincronizacion.SINCRONIZADO.name,
                    updatedAt = now + 500
                )
            )

            for (i in 1..30) {
                val codigo = "MV-${88000 + i}"
                val est = 9.0 + (i % 10) * 1.5
                val fin = est + 0.5
                val com = kotlin.math.round(fin * 0.20 * 100) / 100.0
                val net = kotlin.math.round(fin * 0.80 * 100) / 100.0
                val metodo = if (i % 2 == 0) "QR" else "CUENTA_BANCO_ANDINO"
                val numOp = "BA-${50300 + i}"
                val estadoViaje = when {
                    i % 9 == 0 -> "Cancelado"
                    else -> "Completado"
                }
                listaViajes.add(
                    ViajeEntity(
                        id = codigo,
                        pasajero = if (i % 2 == 0) "Lucía Mendoza" else "Arny Ruben Saravia Chavez",
                        idPasajero = if (i % 2 == 0) "USR-CLI-01" else "USR-CLI-02",
                        conductor = conductores[i % conductores.size],
                        idConductor = "USR-CON-0${(i % 4) + 1}",
                        origen = origenes[i % origenes.size],
                        destino = destinos[(i + 2) % destinos.size],
                        tarifa = fin,
                        tarifaEstimada = est,
                        tarifaFinal = fin,
                        comisionMovePeru = com,
                        gananciaConductor = net,
                        distanciaKm = 2.5 + (i % 7),
                        duracionMin = 10 + (i % 15),
                        etaMinutos = 4 + (i % 5),
                        estado = estadoViaje,
                        fecha = "2026-11-0${(i % 4) + 1} ${8 + (i % 12)}:${10 + (i % 45)}",
                        metodoPago = metodo,
                        estadoPago = if (estadoViaje == "Cancelado") "RECHAZADO" else "CONFIRMADO",
                        numeroOperacionBanco = if (estadoViaje == "Cancelado") "" else numOp,
                        confirmadoPorPasajero = true,
                        tipoVehiculo = if (i % 3 == 0) "Confort" else "Económico",
                        notasCliente = "Viaje verificado con Banco Andino",
                        syncStatus = EstadoSincronizacion.SINCRONIZADO.name,
                        updatedAt = now - (i * 60000L)
                    )
                )
            }

            database.viajeDao().insertarTodos(listaViajes)
            database.pagoAlertaDao().insertarPagos(listaPagos)

            database.operacionPendienteDao().guardarSyncMetadata(
                SyncMetadataEntity(
                    id = 1,
                    ultimaSincronizacionMs = now,
                    ultimoResultado = "EXITOSO",
                    operacionesEnviadas = 0,
                    operacionesRecibidas = listaViajes.size,
                    mensajeDetalle = "Semilla MovePerú + Banco Andino cargada (${listaViajes.size} viajes)"
                )
            )
        }
    }
}
