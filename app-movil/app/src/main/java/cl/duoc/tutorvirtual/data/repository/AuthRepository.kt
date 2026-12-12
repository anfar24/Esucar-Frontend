package cl.duoc.tutorvirtual.data.repository

import cl.duoc.tutorvirtual.data.local.SesionStore
import cl.duoc.tutorvirtual.data.local.dao.UsuarioDao
import cl.duoc.tutorvirtual.data.local.entity.UsuarioEntity
import cl.duoc.tutorvirtual.data.model.DatosRegistro
import cl.duoc.tutorvirtual.data.model.DocentesDemo
import cl.duoc.tutorvirtual.data.model.Resultado
import cl.duoc.tutorvirtual.data.model.Rol
import cl.duoc.tutorvirtual.data.model.Usuario
import cl.duoc.tutorvirtual.utils.Seguridad
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.util.UUID

/**
 * Qué se puede hacer con las cuentas, sin decir cómo.
 * Hoy lo implementa [RoomAuthRepository]; en el futuro podría haber una versión con la nube
 * sin cambiar los ViewModels ni las pantallas.
 */
interface AuthRepository {
    /** Usuario con sesión iniciada, o null si no hay nadie. */
    val usuarioActual: Flow<Usuario?>
    suspend fun registrar(datos: DatosRegistro): Resultado<Usuario>
    suspend fun iniciarSesion(correo: String, contrasena: String): Resultado<Usuario>
    suspend fun cerrarSesion()
    /** Crea los docentes de demostración (Profesor 1, 2...) si aún no existen. */
    suspend fun asegurarDocentesDemo()
}

class RoomAuthRepository(
    private val usuarioDao: UsuarioDao,
    private val sesion: SesionStore
) : AuthRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val usuarioActual: Flow<Usuario?> = sesion.usuarioId.flatMapLatest { id ->
        if (id == null) flowOf(null)
        else usuarioDao.observarPorId(id).map { it?.aModelo() }
    }

    override suspend fun registrar(datos: DatosRegistro): Resultado<Usuario> {
        val correo = datos.correo.trim().lowercase()
        if (usuarioDao.buscarPorCorreo(correo) != null) {
            return Resultado.Error("Ya existe una cuenta con ese correo.")
        }
        val sal = Seguridad.generarSal()
        val entidad = UsuarioEntity(
            id = UUID.randomUUID().toString(),
            nombre = datos.nombre.trim(),
            correo = correo,
            rol = datos.rol.name,
            grado = datos.grado,
            hashContrasena = Seguridad.hashContrasena(datos.contrasena, sal),
            sal = sal,
            creadoEn = System.currentTimeMillis()
        )
        usuarioDao.insertar(entidad)
        sesion.guardar(entidad.id)
        return Resultado.Exito(entidad.aModelo())
    }

    override suspend fun iniciarSesion(correo: String, contrasena: String): Resultado<Usuario> {
        val usuario = usuarioDao.buscarPorCorreo(correo.trim().lowercase())
        // Mismo mensaje en ambos casos para no revelar qué correos están registrados.
        if (usuario == null || !Seguridad.contrasenaCorrecta(contrasena, usuario.sal, usuario.hashContrasena)) {
            return Resultado.Error("Correo o contraseña incorrectos.")
        }
        sesion.guardar(usuario.id)
        return Resultado.Exito(usuario.aModelo())
    }

    override suspend fun cerrarSesion() = sesion.limpiar()

    override suspend fun asegurarDocentesDemo() {
        DocentesDemo.NOMBRES.forEachIndexed { indice, nombre ->
            val correo = DocentesDemo.correo(indice + 1)
            if (usuarioDao.buscarPorCorreo(correo) == null) {
                val sal = Seguridad.generarSal()
                usuarioDao.insertarSiNoExiste(
                    UsuarioEntity(
                        id = UUID.randomUUID().toString(),
                        nombre = nombre,
                        correo = correo,
                        rol = Rol.DOCENTE.name,
                        grado = null,
                        hashContrasena = Seguridad.hashContrasena(DocentesDemo.CONTRASENA, sal),
                        sal = sal,
                        creadoEn = System.currentTimeMillis()
                    )
                )
            }
        }
    }
}
