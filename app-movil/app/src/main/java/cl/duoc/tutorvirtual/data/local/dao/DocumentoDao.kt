package cl.duoc.tutorvirtual.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import cl.duoc.tutorvirtual.data.local.entity.HistorialConAutor
import cl.duoc.tutorvirtual.data.local.entity.HistorialEntity
import cl.duoc.tutorvirtual.data.local.entity.ObservacionConAutor
import cl.duoc.tutorvirtual.data.local.entity.ObservacionEntity
import cl.duoc.tutorvirtual.data.local.entity.VersionConAutor
import cl.duoc.tutorvirtual.data.local.entity.VersionEntity
import kotlinx.coroutines.flow.Flow

/** Versiones del documento, observaciones e historial de un cuaderno. */
@Dao
interface DocumentoDao {

    // ---------- Versiones ----------

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarVersion(version: VersionEntity)

    /** Número de la última versión (0 si todavía no hay ninguna). */
    @Query("SELECT COALESCE(MAX(numero), 0) FROM versiones WHERE trabajoId = :trabajoId")
    suspend fun ultimoNumeroVersion(trabajoId: String): Int

    @Query(
        """
        SELECT v.*, u.nombre AS autorNombre FROM versiones v
        INNER JOIN usuarios u ON u.id = v.subidoPor
        WHERE v.trabajoId = :trabajoId
        ORDER BY v.numero DESC
        """
    )
    fun observarVersiones(trabajoId: String): Flow<List<VersionConAutor>>

    // ---------- Observaciones ----------

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarObservacion(observacion: ObservacionEntity)

    @Query("SELECT * FROM observaciones WHERE id = :id LIMIT 1")
    suspend fun buscarObservacion(id: String): ObservacionEntity?

    @Query("UPDATE observaciones SET corregida = 1 WHERE id = :id")
    suspend fun marcarCorregida(id: String)

    /** Observaciones del cuaderno, de la más nueva a la más antigua. */
    @Query(
        """
        SELECT o.*, u.nombre AS autorNombre FROM observaciones o
        INNER JOIN usuarios u ON u.id = o.autorId
        WHERE o.trabajoId = :trabajoId
        ORDER BY o.creadaEn DESC
        """
    )
    fun observarObservaciones(trabajoId: String): Flow<List<ObservacionConAutor>>

    // ---------- Historial ----------

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarHistorial(entrada: HistorialEntity)

    @Query(
        """
        SELECT h.*, u.nombre AS autorNombre FROM historial h
        INNER JOIN usuarios u ON u.id = h.usuarioId
        WHERE h.trabajoId = :trabajoId
        ORDER BY h.fecha DESC
        """
    )
    fun observarHistorial(trabajoId: String): Flow<List<HistorialConAutor>>
}
