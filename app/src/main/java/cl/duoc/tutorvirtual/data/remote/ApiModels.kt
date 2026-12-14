package cl.duoc.tutorvirtual.data.remote

data class LoginRequest(
    val correo: String,
    val password: String
)

data class RegistroRequest(
    val nombre: String,
    val correo: String,
    val password: String
)

data class UsuarioResponse(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: String
)

data class LoginResponse(
    val token: String,
    val usuario: UsuarioResponse
)