package com.example.moveperu.data.local.dao

import androidx.room.*
import com.example.moveperu.data.local.entities.ViajeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ViajeDao {
    @Query("SELECT * FROM viajes ORDER BY updatedAt DESC")
    fun observarTodos(): Flow<List<ViajeEntity>>

    @Query("SELECT * FROM viajes WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: String): ViajeEntity?

    @Query("SELECT * FROM viajes WHERE id = :id LIMIT 1")
    fun observarPorId(id: String): Flow<ViajeEntity?>

    @Query("SELECT * FROM viajes WHERE syncStatus != 'SINCRONIZADO'")
    suspend fun obtenerPendientesSincronizacion(): List<ViajeEntity>

    @Query("SELECT COUNT(*) FROM viajes WHERE syncStatus != 'SINCRONIZADO'")
    fun observarCantidadPendientes(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(viaje: ViajeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(viajes: List<ViajeEntity>)

    @Update
    suspend fun actualizar(viaje: ViajeEntity)

    @Query("DELETE FROM viajes WHERE id = :id")
    suspend fun eliminarPorId(id: String)

    @Query("UPDATE viajes SET syncStatus = :nuevoEstado, updatedAt = :updatedAt WHERE id = :id")
    suspend fun actualizarEstadoSync(id: String, nuevoEstado: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM viajes")
    suspend fun contarViajes(): Int
}
