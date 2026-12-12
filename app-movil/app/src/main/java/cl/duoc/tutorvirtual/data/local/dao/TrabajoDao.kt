package cl.duoc.tutorvirtual.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import cl.duoc.tutorvirtual.data.local.entity.IntegranteEntity
import cl.duoc.tutorvirtual.data.local.entity.TrabajoConIntegrantes
import cl.duoc.tutorvirtual.data.local.entity.TrabajoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrabajoDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarTrabajo(trabajo: TrabajoEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarIntegrante(integrante: IntegranteEntity)

    /** Crea el cuaderno y agrega a su creador como primer integrante, todo o nada. */
    @Transaction
    suspend fun crearConCreador(trabajo: TrabajoEntity, creador: IntegranteEntity) {
        insertarTrabajo(trabajo)
        insertarIntegrante(creador)
    }

    /** Borra un cuaderno vacío (sus integrantes y versiones se borran en cascada). */
    @Query("DELETE FROM trabajos WHERE id = :trabajoId")
    suspend fun eliminar(trabajoId: String)

    /** Deja el cuaderno propio vacío para sumarse al de un compañero, todo o nada. */
    @Transaction
    suspend fun cambiarDeCuaderno(cuadernoPropio: String?, destino: IntegranteEntity) {
        if (cuadernoPropio != null) eliminar(cuadernoPropio)
        insertarIntegrante(destino)
    }

    @Query("SELECT * FROM trabajos WHERE id = :trabajoId LIMIT 1")
    suspend fun buscarPorId(trabajoId: String): TrabajoEntity?

    @Query("SELECT * FROM trabajos WHERE codigoInvitacion = :codigo LIMIT 1")
    suspend fun buscarPorCodigo(codigo: String): TrabajoEntity?

    @Query("SELECT COUNT(*) FROM trabajos WHERE codigoInvitacion = :codigo")
    suspend fun contarCodigo(codigo: String): Int

    @Query("SELECT COUNT(*) FROM integrantes WHERE trabajoId = :trabajoId AND usuarioId = :usuarioId")
    suspend fun esIntegrante(trabajoId: String, usuarioId: String): Int

    @Query("SELECT COUNT(*) FROM integrantes WHERE trabajoId = :trabajoId")
    suspend fun contarEstudiantes(trabajoId: String): Int

    /** El cuaderno de un estudiante en una asignatura (o null si aún no tiene). */
    @Query(
        """
        SELECT t.* FROM trabajos t
        INNER JOIN integrantes i ON i.trabajoId = t.id
        WHERE i.usuarioId = :usuarioId AND t.asignatura = :asignatura
        LIMIT 1
        """
    )
    suspend fun cuadernoDeEstudiante(usuarioId: String, asignatura: String): TrabajoEntity?

    /** Cuadernos de un estudiante. */
    @Transaction
    @Query(
        """
        SELECT t.* FROM trabajos t
        INNER JOIN integrantes i ON i.trabajoId = t.id
        WHERE i.usuarioId = :usuarioId
        """
    )
    fun observarCuadernosDeEstudiante(usuarioId: String): Flow<List<TrabajoConIntegrantes>>

    /** Cuadernos donde un docente es profesor de la asignatura o profesor guía. */
    @Transaction
    @Query(
        """
        SELECT * FROM trabajos
        WHERE docenteAsignaturaId = :docenteId OR profesorGuiaId = :docenteId
        ORDER BY actualizadoEn DESC
        """
    )
    fun observarCuadernosDeDocente(docenteId: String): Flow<List<TrabajoConIntegrantes>>

    @Transaction
    @Query("SELECT * FROM trabajos WHERE id = :trabajoId LIMIT 1")
    fun observarTrabajo(trabajoId: String): Flow<TrabajoConIntegrantes?>

    @Query("UPDATE trabajos SET titulo = :titulo, tituloDefinitivo = :definitivo, actualizadoEn = :fecha WHERE id = :trabajoId")
    suspend fun actualizarTitulo(trabajoId: String, titulo: String, definitivo: Boolean, fecha: Long)

    @Query("UPDATE trabajos SET profesorGuiaId = :docenteId, actualizadoEn = :fecha WHERE id = :trabajoId")
    suspend fun actualizarProfesorGuia(trabajoId: String, docenteId: String, fecha: Long)

    @Query("UPDATE trabajos SET estado = :estado, actualizadoEn = :fecha WHERE id = :trabajoId")
    suspend fun actualizarEstado(trabajoId: String, estado: String, fecha: Long)

    @Query(
        """
        UPDATE trabajos SET estado = :estado, nota = :nota, comentarioEvaluacion = :comentario,
        evaluadoEn = :fecha, actualizadoEn = :fecha WHERE id = :trabajoId
        """
    )
    suspend fun registrarEvaluacion(trabajoId: String, estado: String, nota: Double, comentario: String, fecha: Long)

    @Query("UPDATE trabajos SET actualizadoEn = :fecha WHERE id = :trabajoId")
    suspend fun marcarActualizado(trabajoId: String, fecha: Long)
}
