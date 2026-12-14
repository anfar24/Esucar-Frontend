package cl.duoc.tutorvirtual.data.repository

import cl.duoc.tutorvirtual.data.local.SesionStore
import cl.duoc.tutorvirtual.data.model.Resultado
import cl.duoc.tutorvirtual.data.remote.ApiService
import cl.duoc.tutorvirtual.data.remote.AsignacionRequest
import cl.duoc.tutorvirtual.data.remote.AsignacionResponse
import cl.duoc.tutorvirtual.data.remote.CoincidenciaResponse
import cl.duoc.tutorvirtual.data.remote.PerfilProfesorRequest
import cl.duoc.tutorvirtual.data.remote.ProfesorResponse
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import java.io.IOException

class ProfesorGuiaRepository(
    private val api: ApiService,
    private val sesion: SesionStore
) {

    suspend fun obtenerTemas(): Resultado<List<String>> =
        llamar { api.obtenerTemas() }

    suspend fun buscarCoincidencias(tema: String): Resultado<List<CoincidenciaResponse>> =
        llamar { api.buscarCoincidencias(tema) }

    suspend fun aceptarProfesor(profesorId: Long, tema: String): Resultado<AsignacionResponse> {
        val token = token() ?: return Resultado.Error(SIN_TOKEN)
        return llamar { api.aceptarProfesor(token, AsignacionRequest(profesorId, tema)) }
    }

    suspend fun obtenerMiProfesor(): Resultado<AsignacionResponse> {
        val token = token() ?: return Resultado.Error(SIN_TOKEN)
        return llamar { api.obtenerMiProfesor(token) }
    }

    suspend fun guardarPerfil(principal: String, secundaria: String, terciaria: String, cupos: Int): Resultado<ProfesorResponse> {
        val token = token() ?: return Resultado.Error(SIN_TOKEN)
        return llamar { api.guardarPerfil(token, PerfilProfesorRequest(principal, secundaria, terciaria, cupos)) }
    }

    private suspend fun token(): String? {
        val valor = sesion.token.first()
        return if (valor == null) null else "Bearer $valor"
    }

    private suspend fun <T> llamar(accion: suspend () -> T): Resultado<T> {
        return try {
            Resultado.Exito(accion())
        } catch (e: HttpException) {
            Resultado.Error(mensajeError(e.code()))
        } catch (e: IOException) {
            Resultado.Error("No se pudo conectar con el servidor")
        }
    }

    private fun mensajeError(codigo: Int): String = when (codigo) {
        400 -> "Revisa los datos ingresados"
        401 -> "Tu sesion vencio, vuelve a iniciar sesion"
        403 -> "No tienes permiso para usar esta opcion"
        404 -> "Todavia no tienes profesor guia asignado"
        409 -> "Ya tienes profesor guia o el profesor no tiene cupos"
        else -> "Error del servidor, codigo $codigo"
    }

    companion object {
        const val SIN_TOKEN = "Inicia sesion con el servidor encendido para usar esta opcion"
    }
}