package cl.duoc.tutorvirtual.data.repository

import cl.duoc.tutorvirtual.data.local.SesionStore
import cl.duoc.tutorvirtual.data.local.dao.UsuarioDao
import cl.duoc.tutorvirtual.data.local.entity.UsuarioEntity
import cl.duoc.tutorvirtual.data.model.DatosRegistro
import cl.duoc.tutorvirtual.data.model.Resultado
import cl.duoc.tutorvirtual.data.model.Rol
import cl.duoc.tutorvirtual.data.model.Usuario
import cl.duoc.tutorvirtual.data.remote.LoginRequest
import cl.duoc.tutorvirtual.data.remote.RegistroRequest
import cl.duoc.tutorvirtual.data.remote.RetrofitClient
import cl.duoc.tutorvirtual.data.remote.UsuarioResponse
import cl.duoc.tutorvirtual.utils.Seguridad
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import retrofit2.HttpException
import java.io.IOException

class ApiAuthRepository(
    private val usuarioDao: UsuarioDao,
    private val sesion: SesionStore,
    private val local: RoomAuthRepository
) : AuthRepository {

    override val usuarioActual: Flow<Usuario?> = local.usuarioActual

    override suspend fun registrar(datos: DatosRegistro): Resultado<Usuario> {
        val correo = datos.correo.trim().lowercase()
        if (datos.rol == Rol.ESTUDIANTE && !correo.endsWith("@alumno.esucar.cl")) {
            return Resultado.Error("Los estudiantes deben usar un correo @alumno.esucar.cl")
        }
        if (datos.rol == Rol.DOCENTE && !correo.endsWith("@profesor.esucar.cl")) {
            return Resultado.Error("Los docentes deben usar un correo @profesor.esucar.cl")
        }
        return try {
            RetrofitClient.api.registrar(RegistroRequest(datos.nombre.trim(), correo, datos.contrasena))
            val respuesta = RetrofitClient.api.login(LoginRequest(correo, datos.contrasena))
            sesion.guardarToken(respuesta.token)
            Resultado.Exito(guardarCopiaLocal(respuesta.usuario, datos.contrasena, datos.grado))
        } catch (e: HttpException) {
            Resultado.Error(mensajeError(e.code()))
        } catch (e: IOException) {
            Resultado.Error("No se pudo conectar con el servidor")
        }
    }

    override suspend fun iniciarSesion(correo: String, contrasena: String): Resultado<Usuario> {
        val correoLimpio = correo.trim().lowercase()
        return try {
            val respuesta = RetrofitClient.api.login(LoginRequest(correoLimpio, contrasena))
            sesion.guardarToken(respuesta.token)
            Resultado.Exito(guardarCopiaLocal(respuesta.usuario, contrasena, null))
        } catch (e: HttpException) {
            Resultado.Error(mensajeError(e.code()))
        } catch (e: IOException) {
            Resultado.Error("Sin conexión. Los borradores se conservan, pero el acceso requiere el servidor.")
        }
    }

    override suspend fun cerrarSesion() {
        try {
            val token = sesion.token.first()
            if (token != null) {
                kotlinx.coroutines.withTimeoutOrNull(5000) {
                    try {
                        val dispositivo=com.google.firebase.messaging.FirebaseMessaging.getInstance().token.await()
                        RetrofitClient.api.quitarDispositivo("Bearer $token",cl.duoc.tutorvirtual.data.remote.DispositivoRequest(dispositivo))
                        com.google.firebase.messaging.FirebaseMessaging.getInstance().deleteToken().await()
                    } catch(e:kotlinx.coroutines.CancellationException){throw e} catch(_:Exception){}
                }
                RetrofitClient.api.logout("Bearer $token")
            }
        } catch (_: IOException) {
            // La sesión local se limpia igualmente; el token remoto vence por tiempo.
        } catch (_: HttpException) {
        } finally { local.cerrarSesion() }
    }

    override suspend fun asegurarDocentesDemo() = local.asegurarDocentesDemo()

    private suspend fun guardarCopiaLocal(remoto: UsuarioResponse, contrasena: String, grado: String?): Usuario {
        val existente = usuarioDao.buscarPorCorreo(remoto.correo)
        val sal = Seguridad.generarSal()
        val entidad = UsuarioEntity(
            id = existente?.id ?: remoto.id.toString(),
            nombre = remoto.nombre,
            correo = remoto.correo,
            rol = when (remoto.rol) {
                "PROFESOR" -> Rol.DOCENTE.name
                "AYUDANTE" -> Rol.AYUDANTE.name
                "COORDINADOR" -> Rol.COORDINADOR.name
                "ESTUDIANTE" -> Rol.ESTUDIANTE.name
                else -> throw IOException("Rol no reconocido por la app")
            },
            grado = grado ?: existente?.grado,
            hashContrasena = "AUTENTICACION_REMOTA",
            sal = sal,
            creadoEn = existente?.creadoEn ?: System.currentTimeMillis()
        )
        usuarioDao.guardar(entidad)
        sesion.guardar(entidad.id)
        return entidad.aModelo()
    }

    private fun mensajeError(codigo: Int): String = when (codigo) {
        400 -> "Revisa los datos: correo institucional y contraseña de 8 a 64 caracteres"
        401 -> "Correo o contraseña incorrectos"
        409 -> "Ya existe una cuenta con ese correo"
        else -> "Error del servidor, código $codigo"
    }
}
