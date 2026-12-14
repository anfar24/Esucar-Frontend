package cl.duoc.tutorvirtual.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface ApiService {

    @POST("api/auth/login")
    suspend fun login(@Body datos: LoginRequest): LoginResponse

    @POST("api/auth/registro")
    suspend fun registrar(@Body datos: RegistroRequest): UsuarioResponse

    @GET("api/auth/yo")
    suspend fun obtenerUsuario(@Header("Authorization") token: String): UsuarioResponse

    @GET("api/temas")
    suspend fun obtenerTemas(): List<String>

    @GET("api/profesores")
    suspend fun obtenerProfesores(): List<ProfesorResponse>

    @GET("api/coincidencias")
    suspend fun buscarCoincidencias(@Query("tema") tema: String): List<CoincidenciaResponse>

    @POST("api/asignaciones")
    suspend fun aceptarProfesor(@Header("Authorization") token: String, @Body datos: AsignacionRequest): AsignacionResponse

    @GET("api/asignaciones/mi-profesor")
    suspend fun obtenerMiProfesor(@Header("Authorization") token: String): AsignacionResponse

    @PUT("api/profesores/mi-perfil")
    suspend fun guardarPerfil(@Header("Authorization") token: String, @Body datos: PerfilProfesorRequest): ProfesorResponse
}