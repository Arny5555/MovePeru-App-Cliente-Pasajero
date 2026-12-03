package com.example.moveperu.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.moveperu.data.local.entities.AlertaEmergenciaEntity
import com.example.moveperu.data.local.entities.PagoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PagoAlertaDao {
    @Query("SELECT * FROM pagos ORDER BY updatedAt DESC")
    fun observarPagos(): Flow<List<PagoEntity>>

    @Query("SELECT * FROM pagos WHERE idViaje = :idViaje LIMIT 1")
    suspend fun obtenerPagoPorViaje(idViaje: String): PagoEntity?

    @Query("SELECT * FROM pagos WHERE idViaje = :idViaje LIMIT 1")
    fun observarPagoPorViaje(idViaje: String): Flow<PagoEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarPago(pago: PagoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarPagos(pagos: List<PagoEntity>)

    @Query("SELECT * FROM alertas_emergencia ORDER BY updatedAt DESC")
    fun observarAlertas(): Flow<List<AlertaEmergenciaEntity>>

    @Query("SELECT * FROM alertas_emergencia WHERE syncStatus != 'SINCRONIZADO'")
    suspend fun obtenerAlertasPendientesSync(): List<AlertaEmergenciaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarAlerta(alerta: AlertaEmergenciaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarAlertas(alertas: List<AlertaEmergenciaEntity>)
}
