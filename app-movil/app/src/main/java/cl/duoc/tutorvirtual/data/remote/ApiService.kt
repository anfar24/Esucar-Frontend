package cl.duoc.tutorvirtual.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface ApiService {

    @POST("api/auth/login")
    suspend fun login(@Body datos: LoginRequest): LoginResponse

    @POST("api/auth/registro")
    suspend fun registrar(@Body datos: RegistroRequest): UsuarioResponse

    @GET("api/auth/yo")
    suspend fun obtenerUsuario(@Header("Authorization") token: String): UsuarioResponse
}