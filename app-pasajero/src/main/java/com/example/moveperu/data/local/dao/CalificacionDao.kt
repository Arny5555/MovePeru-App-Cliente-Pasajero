package com.example.moveperu.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.moveperu.data.local.entities.CalificacionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CalificacionDao {
    @Query("SELECT * FROM calificaciones WHERE viajeId = :viajeId LIMIT 1")
    fun observarPorViaje(viajeId: String): Flow<CalificacionEntity?>

    @Query("SELECT * FROM calificaciones WHERE viajeId = :viajeId LIMIT 1")
    suspend fun obtenerPorViaje(viajeId: String): CalificacionEntity?

    @Query("SELECT * FROM calificaciones WHERE conductorId = :conductorId ORDER BY updatedAt DESC")
    fun observarPorConductor(conductorId: String): Flow<List<CalificacionEntity>>

    @Query("SELECT * FROM calificaciones ORDER BY updatedAt DESC")
    fun observarTodas(): Flow<List<CalificacionEntity>>

    @Query("SELECT * FROM calificaciones WHERE syncStatus != 'SINCRONIZADO'")
    suspend fun obtenerPendientes(): List<CalificacionEntity>

    @Query("SELECT COUNT(*) FROM calificaciones WHERE syncStatus != 'SINCRONIZADO'")
    fun observarConteoPendientes(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(calificacion: CalificacionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(calificaciones: List<CalificacionEntity>)

    @Query("UPDATE calificaciones SET syncStatus = :estado WHERE id = :id")
    suspend fun actualizarEstadoSync(id: String, estado: String)
}
