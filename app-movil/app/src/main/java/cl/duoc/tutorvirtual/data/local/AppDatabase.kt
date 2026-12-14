package cl.duoc.tutorvirtual.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import cl.duoc.tutorvirtual.data.local.dao.CitaDao
import cl.duoc.tutorvirtual.data.local.dao.DocumentoDao
import cl.duoc.tutorvirtual.data.local.dao.TrabajoDao
import cl.duoc.tutorvirtual.data.local.dao.UsuarioDao
import cl.duoc.tutorvirtual.data.local.entity.CitaEntity
import cl.duoc.tutorvirtual.data.local.entity.HistorialEntity
import cl.duoc.tutorvirtual.data.local.entity.IntegranteEntity
import cl.duoc.tutorvirtual.data.local.entity.ObservacionEntity
import cl.duoc.tutorvirtual.data.local.entity.TrabajoEntity
import cl.duoc.tutorvirtual.data.local.entity.UsuarioEntity
import cl.duoc.tutorvirtual.data.local.entity.VersionEntity

@Database(
    entities = [
        UsuarioEntity::class,
        TrabajoEntity::class,
        IntegranteEntity::class,
        VersionEntity::class,
        ObservacionEntity::class,
        HistorialEntity::class,
        CitaEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun trabajoDao(): TrabajoDao
    abstract fun documentoDao(): DocumentoDao
    abstract fun citaDao(): CitaDao

    companion object {
        @Volatile private var instancia: AppDatabase? = null

        fun obtener(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tutor_virtual_esucar.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instancia = it }
            }
    }
}
