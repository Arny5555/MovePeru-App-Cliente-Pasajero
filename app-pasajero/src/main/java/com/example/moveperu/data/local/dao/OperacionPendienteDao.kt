package com.example.moveperu.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.moveperu.data.local.entities.OperacionPendienteEntity
import com.example.moveperu.data.local.entities.SyncMetadataEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OperacionPendienteDao {
    @Query("SELECT * FROM operaciones_pendientes ORDER BY createdAt ASC")
    suspend fun obtenerPendientes(): List<OperacionPendienteEntity>

    @Query("SELECT * FROM operaciones_pendientes ORDER BY createdAt ASC")
    fun observarPendientes(): Flow<List<OperacionPendienteEntity>>

    @Query("SELECT COUNT(*) FROM operaciones_pendientes")
    fun observarConteoPendientes(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(operacion: OperacionPendienteEntity): Long

    @Query("DELETE FROM operaciones_pendientes WHERE id = :id")
    suspend fun eliminar(id: Long)

    @Query("DELETE FROM operaciones_pendientes WHERE entidadId = :entidadId")
    suspend fun eliminarPorEntidadId(entidadId: String)

    @Query("UPDATE operaciones_pendientes SET reintentos = reintentos + 1, ultimoError = :error WHERE id = :id")
    suspend fun incrementarReintentos(id: Long, error: String)

    @Query("SELECT * FROM sync_metadata WHERE id = 1 LIMIT 1")
    fun observarSyncMetadata(): Flow<SyncMetadataEntity?>

    @Query("SELECT * FROM sync_metadata WHERE id = 1 LIMIT 1")
    suspend fun obtenerSyncMetadata(): SyncMetadataEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarSyncMetadata(metadata: SyncMetadataEntity)
}
