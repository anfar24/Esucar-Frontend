package cl.duoc.tutorvirtual.data.remote

data class LoginRequest(val correo: String, val password: String)

data class RegistroRequest(val nombre: String, val correo: String, val password: String)

data class UsuarioResponse(val id: Long, val nombre: String, val correo: String, val rol: String)

data class LoginResponse(val token: String, val usuario: UsuarioResponse)

data class ProfesorResponse(
    val id: Long,
    val nombre: String,
    val especialidadPrincipal: String,
    val especialidadSecundaria: String,
    val especialidadTerciaria: String,
    val cuposDisponibles: Int
)

data class CoincidenciaResponse(val profesor: ProfesorResponse, val puntaje: Int, val motivo: String)

data class AsignacionRequest(val profesorId: Long, val tema: String)

data class AsignacionResponse(val alumnoId: Long, val profesorId: Long, val nombreProfesor: String, val tema: String)

data class PerfilProfesorRequest(
    val especialidadPrincipal: String,
    val especialidadSecundaria: String,
    val especialidadTerciaria: String,
    val cuposDisponibles: Int
)