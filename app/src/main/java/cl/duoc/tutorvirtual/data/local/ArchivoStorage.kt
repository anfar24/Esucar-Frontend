package cl.duoc.tutorvirtual.data.local

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Datos básicos de un archivo elegido por el usuario. */
data class InfoArchivo(val nombre: String, val tamanoBytes: Long, val tipoMime: String)

/**
 * Dónde se guardan los documentos de cada versión.
 * Hoy en la memoria interna del teléfono; en el futuro podría subirlos a la nube.
 */
interface ArchivoStorage {
    suspend fun leerInfo(origen: Uri): InfoArchivo?
    /** Copia el archivo y devuelve la ruta de la copia. */
    suspend fun guardar(origen: Uri, trabajoId: String, versionId: String, nombre: String): String
}

class LocalArchivoStorage(private val context: Context) : ArchivoStorage {

    override suspend fun leerInfo(origen: Uri): InfoArchivo? = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val tipo = resolver.getType(origen) ?: return@withContext null
        resolver.query(origen, null, null, null, null)?.use { cursor ->
            if (!cursor.moveToFirst()) return@use null
            val columnaNombre = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val columnaTamano = cursor.getColumnIndex(OpenableColumns.SIZE)
            InfoArchivo(
                nombre = if (columnaNombre >= 0) cursor.getString(columnaNombre) ?: "documento" else "documento",
                tamanoBytes = if (columnaTamano >= 0) cursor.getLong(columnaTamano) else 0L,
                tipoMime = tipo
            )
        }
    }

    override suspend fun guardar(origen: Uri, trabajoId: String, versionId: String, nombre: String): String =
        withContext(Dispatchers.IO) {
            // Carpeta files/versiones/<trabajo>/ ; FileProvider la expone para abrir el documento.
            val carpeta = File(context.filesDir, "versiones/$trabajoId").apply { mkdirs() }
            val destino = File(carpeta, "${versionId}_${nombre.replace(Regex("[^A-Za-z0-9._-]"), "_")}")
            context.contentResolver.openInputStream(origen).use { entrada ->
                requireNotNull(entrada) { "No se pudo leer el archivo." }
                destino.outputStream().use { salida -> entrada.copyTo(salida) }
            }
            destino.absolutePath
        }
}
