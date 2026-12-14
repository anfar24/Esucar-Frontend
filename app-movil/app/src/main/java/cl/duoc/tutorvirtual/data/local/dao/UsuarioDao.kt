package cl.duoc.tutorvirtual.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import cl.duoc.tutorvirtual.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    /** Falla si el correo ya existe (índice único), por eso usamos ABORT. */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(usuario: UsuarioEntity)

    /** Para cargar los docentes de demostración sin duplicarlos. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarSiNoExiste(usuario: UsuarioEntity)

    @Upsert
    suspend fun guardar(usuario: UsuarioEntity)
    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    suspend fun buscarPorCorreo(correo: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: String): UsuarioEntity?

    /** Flow: la pantalla se actualiza sola si el usuario cambia. */
    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    fun observarPorId(id: String): Flow<UsuarioEntity?>

    /** Lista de docentes para elegir profesor guía. */
    @Query("SELECT * FROM usuarios WHERE rol = 'DOCENTE' ORDER BY nombre")
    fun observarDocentes(): Flow<List<UsuarioEntity>>
}
