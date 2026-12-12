package cl.duoc.tutorvirtual.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import cl.duoc.tutorvirtual.data.local.dao.DocumentoDao
import cl.duoc.tutorvirtual.data.local.dao.TrabajoDao
import cl.duoc.tutorvirtual.data.local.dao.UsuarioDao
import cl.duoc.tutorvirtual.data.local.entity.HistorialEntity
import cl.duoc.tutorvirtual.data.local.entity.IntegranteEntity
import cl.duoc.tutorvirtual.data.local.entity.ObservacionEntity
import cl.duoc.tutorvirtual.data.local.entity.TrabajoEntity
import cl.duoc.tutorvirtual.data.local.entity.UsuarioEntity
import cl.duoc.tutorvirtual.data.local.entity.VersionEntity

/**
 * Base de datos local de la app. Para agregar una tabla:
 * 1) crear la @Entity, 2) sumarla a [entities], 3) subir [version] y agregar su DAO.
 */
@Database(
    entities = [
        UsuarioEntity::class,
        TrabajoEntity::class,
        IntegranteEntity::class,
        VersionEntity::class,
        ObservacionEntity::class,
        HistorialEntity::class
    ],
    version = 3, // v3: docentes, cuadernos por asignatura, observaciones y evaluación
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun trabajoDao(): TrabajoDao
    abstract fun documentoDao(): DocumentoDao

    companion object {
        @Volatile private var instancia: AppDatabase? = null

        /** Una sola instancia para toda la app (patrón singleton). */
        fun obtener(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tutor_virtual_esucar.db"
                )
                    // Mientras el MVP está en desarrollo: si cambia el esquema se recrea la base.
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instancia = it }
            }
    }
}
