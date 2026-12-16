package cl.duoc.tutorvirtual.repository

import cl.duoc.tutorvirtual.data.local.SesionStore
import cl.duoc.tutorvirtual.data.local.dao.UsuarioDao
import cl.duoc.tutorvirtual.data.model.DatosRegistro
import cl.duoc.tutorvirtual.data.model.Resultado
import cl.duoc.tutorvirtual.data.model.Rol
import cl.duoc.tutorvirtual.data.model.Usuario
import cl.duoc.tutorvirtual.data.remote.ApiService
import cl.duoc.tutorvirtual.data.remote.LoginResponse
import cl.duoc.tutorvirtual.data.remote.RetrofitClient
import cl.duoc.tutorvirtual.data.remote.UsuarioResponse
import cl.duoc.tutorvirtual.data.repository.ApiAuthRepository
import cl.duoc.tutorvirtual.data.repository.RoomAuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import java.io.IOException

class ApiAuthRepositoryTest {

    private val api = mockk<ApiService>()
    private val dao = mockk<UsuarioDao>(relaxed = true)
    private val sesion = mockk<SesionStore>(relaxed = true)
    private val local = mockk<RoomAuthRepository>(relaxed = true)
    private lateinit var repo: ApiAuthRepository

    private val alumno = UsuarioResponse(7, "Ana Farmer", "ana@alumno.esucar.cl", "ESTUDIANTE")

    private fun errorHttp(codigo: Int): HttpException {
        val error = mockk<HttpException>()
        every { error.code() } returns codigo
        return error
    }

    @Before
    fun preparar() {
        mockkObject(RetrofitClient)
        every { RetrofitClient.api } returns api
        coEvery { dao.buscarPorCorreo(any()) } returns null
        repo = ApiAuthRepository(dao, sesion, local)
    }

    @After
    fun limpiar() {
        unmockkObject(RetrofitClient)
    }

    @Test
    fun estudianteConCorreoIncorrecto() = runBlocking {
        val datos = DatosRegistro("Ana", "ana@gmail.com", Rol.ESTUDIANTE, "Cabo", "Clave1234")
        assertEquals(Resultado.Error("Los estudiantes deben usar un correo @alumno.esucar.cl"), repo.registrar(datos))
    }

    @Test
    fun docenteConCorreoIncorrecto() = runBlocking {
        val datos = DatosRegistro("Felipe", "felipe@alumno.esucar.cl", Rol.DOCENTE, null, "Clave1234")
        assertEquals(Resultado.Error("Los docentes deben usar un correo @profesor.esucar.cl"), repo.registrar(datos))
    }

    @Test
    fun registroCorrectoGuardaTokenYCopiaLocal() = runBlocking {
        coEvery { api.registrar(any()) } returns alumno
        coEvery { api.login(any()) } returns LoginResponse("abc", alumno)
        val datos = DatosRegistro("Ana Farmer", "ana@alumno.esucar.cl", Rol.ESTUDIANTE, "Cabo", "Clave1234")
        val resultado = repo.registrar(datos)
        assertEquals(Resultado.Exito(Usuario("7", "Ana Farmer", "ana@alumno.esucar.cl", Rol.ESTUDIANTE, "Cabo")), resultado)
        coVerify { sesion.guardarToken("abc") }
        coVerify { dao.guardar(any()) }
        coVerify { sesion.guardar("7") }
    }

    @Test
    fun registroDuplicado() = runBlocking {
        coEvery { api.registrar(any()) } throws errorHttp(409)
        val datos = DatosRegistro("Ana", "ana@alumno.esucar.cl", Rol.ESTUDIANTE, "Cabo", "Clave1234")
        assertEquals(Resultado.Error("Ya existe una cuenta con ese correo"), repo.registrar(datos))
    }

    @Test
    fun registroSinConexion() = runBlocking {
        coEvery { api.registrar(any()) } throws IOException()
        val datos = DatosRegistro("Ana", "ana@alumno.esucar.cl", Rol.ESTUDIANTE, "Cabo", "Clave1234")
        assertEquals(Resultado.Error("No se pudo conectar con el servidor"), repo.registrar(datos))
    }

    @Test
    fun loginAsignaElRolSegunElServidor() = runBlocking {
        val roles = mapOf(
            "PROFESOR" to Rol.DOCENTE,
            "AYUDANTE" to Rol.AYUDANTE,
            "COORDINADOR" to Rol.COORDINADOR,
            "ESTUDIANTE" to Rol.ESTUDIANTE
        )
        roles.forEach { (rolServidor, rolApp) ->
            val usuario = UsuarioResponse(8, "Persona", "p@profesor.esucar.cl", rolServidor)
            coEvery { api.login(any()) } returns LoginResponse("xyz", usuario)
            val resultado = repo.iniciarSesion("p@profesor.esucar.cl", "Clave1234")
            assertEquals(rolApp, (resultado as Resultado.Exito).valor.rol)
        }
    }

    @Test
    fun loginConClaveIncorrecta() = runBlocking {
        coEvery { api.login(any()) } throws errorHttp(401)
        assertEquals(Resultado.Error("Correo o contraseña incorrectos"), repo.iniciarSesion("a@alumno.esucar.cl", "mala"))
    }

    @Test
    fun loginSinConexion() = runBlocking {
        coEvery { api.login(any()) } throws IOException()
        assertEquals(
            Resultado.Error("Sin conexión. Los borradores se conservan, pero el acceso requiere el servidor."),
            repo.iniciarSesion("a@alumno.esucar.cl", "Clave1234")
        )
    }

    @Test
    fun loginConErrorDelServidor() = runBlocking {
        coEvery { api.login(any()) } throws errorHttp(500)
        assertEquals(Resultado.Error("Error del servidor, código 500"), repo.iniciarSesion("a@alumno.esucar.cl", "x"))
    }
}
