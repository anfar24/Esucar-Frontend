package cl.duoc.tutorvirtual.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sesionDataStore by preferencesDataStore(name = "sesion")

class SesionStore(private val context: Context) {

    private val claveUsuarioId = stringPreferencesKey("usuario_id")
    private val claveToken = stringPreferencesKey("token")

    val usuarioId: Flow<String?> = context.sesionDataStore.data.map { it[claveUsuarioId] }

    val token: Flow<String?> = context.sesionDataStore.data.map { it[claveToken] }

    suspend fun guardarToken(token: String) {
        context.sesionDataStore.edit { it[claveToken] = token }
    }

    suspend fun guardar(usuarioId: String) {
        context.sesionDataStore.edit { it[claveUsuarioId] = usuarioId }
    }

    suspend fun limpiar() {
        context.sesionDataStore.edit {
            it.remove(claveUsuarioId)
            it.remove(claveToken)
        }
    }
}