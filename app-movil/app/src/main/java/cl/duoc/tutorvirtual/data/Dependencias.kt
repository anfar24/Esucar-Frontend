package cl.duoc.tutorvirtual.data

import android.content.Context
import cl.duoc.tutorvirtual.data.local.AppDatabase
import cl.duoc.tutorvirtual.data.local.LocalArchivoStorage
import cl.duoc.tutorvirtual.data.local.SesionStore
import cl.duoc.tutorvirtual.data.repository.ApiAuthRepository
import cl.duoc.tutorvirtual.data.repository.AuthRepository
import cl.duoc.tutorvirtual.data.repository.DocumentoRepository
import cl.duoc.tutorvirtual.data.repository.RoomAuthRepository
import cl.duoc.tutorvirtual.data.repository.RoomDocumentoRepository
import cl.duoc.tutorvirtual.data.repository.RoomTrabajoRepository
import cl.duoc.tutorvirtual.data.repository.TrabajoRepository



/**
 * Lugar único donde se decide qué implementación usa cada repositorio.
 * Para pasar a la nube bastaría con cambiar las clases que se crean aquí.
 */
object Dependencias {

    @Volatile private var auth: AuthRepository? = null
    @Volatile private var trabajos: TrabajoRepository? = null
    @Volatile private var documentos: DocumentoRepository? = null

    fun authRepository(context: Context): AuthRepository =
        auth ?: synchronized(this) {
            val usuarioDao = AppDatabase.obtener(context).usuarioDao()
            val sesion = SesionStore(context.applicationContext)
            auth ?: ApiAuthRepository(
                usuarioDao,
                sesion,
                RoomAuthRepository(usuarioDao, sesion)
            ).also { auth = it }
        }

    fun trabajoRepository(context: Context): TrabajoRepository =
        trabajos ?: synchronized(this) {
            val db = AppDatabase.obtener(context)
            trabajos ?: RoomTrabajoRepository(db.trabajoDao(), db.documentoDao(), db.usuarioDao()).also { trabajos = it }
        }

    fun documentoRepository(context: Context): DocumentoRepository =
        documentos ?: synchronized(this) {
            val db = AppDatabase.obtener(context)
            documentos ?: RoomDocumentoRepository(
                db.documentoDao(),
                db.trabajoDao(),
                LocalArchivoStorage(context.applicationContext)
            ).also { documentos = it }
        }
}
