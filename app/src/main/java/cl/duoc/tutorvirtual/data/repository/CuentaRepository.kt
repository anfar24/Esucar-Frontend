package cl.duoc.tutorvirtual.data.repository
import cl.duoc.tutorvirtual.data.remote.*
import cl.duoc.tutorvirtual.data.local.SesionStore
import cl.duoc.tutorvirtual.data.local.dao.UsuarioDao
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import com.google.gson.JsonParser

class CuentaRepository(private val api: ApiService, private val sesion: SesionStore, private val dao: UsuarioDao) {
    suspend fun autorizacion(): String = "Bearer " + (sesion.token.first() ?: throw java.io.IOException("Inicia sesión para continuar"))
    suspend fun cargar() = api.miCuenta(autorizacion())
    suspend fun editar(nombre: String, correo: String): UsuarioResponse {
        val usuario=api.editarCuenta(autorizacion(),EditarCuentaRequest(nombre.trim(),correo.trim()))
        val local=dao.buscarPorId(usuario.id.toString())
        val cambiaCorreo=local?.correo != usuario.correo
        if(local!=null) dao.guardar(local.copy(nombre=usuario.nombre,correo=usuario.correo))
        if(cambiaCorreo) sesion.limpiar()
        return usuario
    }
    suspend fun cambiar(actual:String,nueva:String) {
        api.cambiarClave(autorizacion(),CambiarClaveRequest(actual,nueva));sesion.limpiar()
    }
    suspend fun pedir(correo:String) = api.recuperarClave(RecuperarClaveRequest(correo.trim()))
    suspend fun restablecer(codigo:String,nueva:String) {
        api.restablecerClave(RestablecerClaveRequest(codigo.trim(),nueva));sesion.limpiar()
    }
    suspend fun limpiar() = sesion.limpiar()
}

fun mensajeRed(e: Exception): String = when(e) {
    is HttpException -> runCatching {
        JsonParser.parseString(e.response()?.errorBody()?.string()).asJsonObject["mensaje"].asString
    }.getOrNull() ?: when(e.code()) {
        401 -> "La sesión venció. Vuelve a iniciar sesión."
        403 -> "No tienes permiso para esta acción."
        404 -> "El recurso no está disponible."
        409 -> "Los datos cambiaron o ya existe ese registro. Actualiza y vuelve a intentarlo."
        else -> "El servidor no pudo completar la solicitud."
    }
    is java.io.IOException -> "No se pudo conectar. Comprueba internet y vuelve a intentarlo."
    is IllegalArgumentException -> e.message ?: "Revisa los datos ingresados."
    else -> "No se pudo completar la acción."
}
