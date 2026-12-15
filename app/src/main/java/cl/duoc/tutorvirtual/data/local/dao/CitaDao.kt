package cl.duoc.tutorvirtual.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import cl.duoc.tutorvirtual.data.local.entity.CitaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CitaDao {

    @Insert
    suspend fun insertar(cita: CitaEntity)

    @Query("SELECT * FROM citas WHERE usuarioId = :usuarioId ORDER BY creadaEn DESC")
    fun observarDeUsuario(usuarioId: String): Flow<List<CitaEntity>>

    @Query("DELETE FROM citas WHERE id = :id")
    suspend fun eliminar(id: Long)
}
