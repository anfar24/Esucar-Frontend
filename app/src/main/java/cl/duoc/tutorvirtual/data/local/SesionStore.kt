package cl.duoc.tutorvirtual.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Archivo distinto al "esucar" que usa TutorViewModel: dos DataStore no pueden compartir archivo.
private val Context.sesionDataStore by preferencesDataStore(name = "sesion")

/**
 * Recuerda qué usuario inició sesión, para no pedir el login cada vez que se abre la app.
 * Solo guarda el id; los datos del usuario están en Room.
 */
class SesionStore(private val context: Context) {

    private val claveUsuarioId = stringPreferencesKey("usuario_id")

    val usuarioId: Flow<String?> = context.sesionDataStore.data.map { it[claveUsuarioId] }

    suspend fun guardar(usuarioId: String) {
        context.sesionDataStore.edit { it[claveUsuarioId] = usuarioId }
    }

    suspend fun limpiar() {
        context.sesionDataStore.edit { it.remove(claveUsuarioId) }
    }
}
