package cl.duoc.tutorvirtual.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface ApiService {
    @GET("api/academico/entregas") suspend fun entregas(@Header("Authorization") auth:String):List<EntregaRemota>
    @POST("api/academico/entregas") suspend fun crearEntrega(@Header("Authorization") auth:String,@Body b:BorradorRequest):EntregaRemota
    @PUT("api/academico/entregas/{id}") suspend fun guardarEntrega(@Header("Authorization") auth:String,@retrofit2.http.Path("id") id:Long,@Body b:BorradorRequest):EntregaRemota
    @retrofit2.http.DELETE("api/academico/entregas/{id}") suspend fun borrarEntrega(@Header("Authorization") auth:String,@retrofit2.http.Path("id") id:Long):MensajeResponse
    @retrofit2.http.Multipart @POST("api/academico/entregas/{id}/archivo") suspend fun subirArchivo(@Header("Authorization") auth:String,@retrofit2.http.Path("id") id:Long,@retrofit2.http.Part archivo:okhttp3.MultipartBody.Part):EntregaRemota
    @GET("api/academico/entregas/{id}/archivo") suspend fun archivo(@Header("Authorization") auth:String,@retrofit2.http.Path("id") id:Long):okhttp3.ResponseBody
    @POST("api/academico/entregas/{id}/enviar") suspend fun enviarEntrega(@Header("Authorization") auth:String,@retrofit2.http.Path("id") id:Long):EntregaRemota
    @POST("api/academico/entregas/{id}/revision") suspend fun revisarEntrega(@Header("Authorization") auth:String,@retrofit2.http.Path("id") id:Long,@Body b:RevisionRequest):EntregaRemota
    @GET("api/academico/asignaciones") suspend fun asignaciones(@Header("Authorization") auth:String):List<AsignacionAcademica>
    @PUT("api/academico/asignaciones/{id}") suspend fun reasignar(@Header("Authorization") auth:String,@retrofit2.http.Path("id") id:Long,@Body b:ReasignarRequest):MensajeResponse
    @GET("api/academico/contactos") suspend fun contactos(@Header("Authorization") auth:String):List<ContactoAcademico>
    @GET("api/academico/mensajes") suspend fun mensajes(@Header("Authorization") auth:String):List<MensajeAcademico>
    @POST("api/academico/mensajes") suspend fun escribir(@Header("Authorization") auth:String,@Body b:EnviarMensajeRequest):MensajeAcademico
    @GET("api/academico/avisos") suspend fun avisos(@Header("Authorization") auth:String):List<AvisoAcademico>
    @PUT("api/academico/avisos/{id}/leido") suspend fun leerAviso(@Header("Authorization") auth:String,@retrofit2.http.Path("id") id:Long):MensajeResponse
    @POST("api/academico/dispositivos") suspend fun registrarDispositivo(@Header("Authorization") auth:String,@Body b:DispositivoRequest):MensajeResponse
    @retrofit2.http.HTTP(method="DELETE",path="api/academico/dispositivos",hasBody=true) suspend fun quitarDispositivo(@Header("Authorization") auth:String,@Body b:DispositivoRequest):MensajeResponse
    @POST("api/academico/profesores") suspend fun crearProfesor(@Header("Authorization") auth:String,@Body b:CrearProfesorRequest):UsuarioResponse

    @GET("api/usuarios/mi-perfil")
    suspend fun miCuenta(@Header("Authorization") auth: String): UsuarioResponse
    @PUT("api/usuarios/mi-perfil")
    suspend fun editarCuenta(@Header("Authorization") auth: String, @Body datos: EditarCuentaRequest): UsuarioResponse
    @PUT("api/auth/password")
    suspend fun cambiarClave(@Header("Authorization") auth: String, @Body datos: CambiarClaveRequest): MensajeResponse
    @POST("api/auth/recuperar-password")
    suspend fun recuperarClave(@Body datos: RecuperarClaveRequest): RecuperacionResponse
    @POST("api/auth/restablecer-password")
    suspend fun restablecerClave(@Body datos: RestablecerClaveRequest): MensajeResponse
    @POST("api/auth/logout")
    suspend fun logout(@Header("Authorization") auth: String): MensajeResponse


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
