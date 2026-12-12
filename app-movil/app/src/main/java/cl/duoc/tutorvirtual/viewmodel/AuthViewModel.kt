package cl.duoc.tutorvirtual.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.tutorvirtual.data.Dependencias
import cl.duoc.tutorvirtual.data.model.DatosRegistro
import cl.duoc.tutorvirtual.data.model.Resultado
import cl.duoc.tutorvirtual.data.model.Rol
import cl.duoc.tutorvirtual.data.model.Usuario
import cl.duoc.tutorvirtual.data.repository.AuthRepository
import cl.duoc.tutorvirtual.utils.Validadores
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado de la sesión: mientras se lee del disco, sin sesión, o con un usuario activo. */
sealed interface EstadoSesion {
    data object Cargando : EstadoSesion
    data object SinSesion : EstadoSesion
    data class Activa(val usuario: Usuario) : EstadoSesion
}

/** Campos del formulario de registro (para asociar cada error a su campo). */
enum class CampoRegistro { NOMBRE, CORREO, ROL, GRADO, CONTRASENA, CONFIRMACION }

data class RegistroUiState(
    val nombre: String = "",
    val correo: String = "",
    val rol: Rol? = null,
    val grado: String? = null,
    val contrasena: String = "",
    val confirmacion: String = "",
    val errores: Map<CampoRegistro, String> = emptyMap(),
    val intentoEnviar: Boolean = false,
    val cargando: Boolean = false,
    val mensaje: String? = null
)

enum class CampoLogin { CORREO, CONTRASENA }

data class LoginUiState(
    val correo: String = "",
    val contrasena: String = "",
    val errores: Map<CampoLogin, String> = emptyMap(),
    val intentoEnviar: Boolean = false,
    val cargando: Boolean = false,
    val mensaje: String? = null
)

// AndroidViewModel: Android lo crea con un constructor que recibe solo Application.
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repo: AuthRepository = Dependencias.authRepository(application)

    val sesion: StateFlow<EstadoSesion> = repo.usuarioActual
        .map { usuario -> if (usuario == null) EstadoSesion.SinSesion else EstadoSesion.Activa(usuario) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadoSesion.Cargando)

    private val _registro = MutableStateFlow(RegistroUiState())
    val registro: StateFlow<RegistroUiState> = _registro.asStateFlow()

    private val _login = MutableStateFlow(LoginUiState())
    val login: StateFlow<LoginUiState> = _login.asStateFlow()

    init {
        // Deja listos los docentes de demostración (Profesor 1, 2...) para elegir profesor guía.
        viewModelScope.launch { repo.asegurarDocentesDemo() }
    }

    // ---------- Registro ----------

    fun onNombre(valor: String) = actualizarRegistro { it.copy(nombre = valor) }
    fun onCorreoRegistro(valor: String) = actualizarRegistro { it.copy(correo = valor) }
    fun onContrasenaRegistro(valor: String) = actualizarRegistro { it.copy(contrasena = valor) }
    fun onConfirmacion(valor: String) = actualizarRegistro { it.copy(confirmacion = valor) }

    /** Si cambia a profesor guía, el grado deja de aplicar y se borra. */
    fun onRol(valor: Rol) = actualizarRegistro {
        it.copy(rol = valor, grado = if (valor == Rol.ESTUDIANTE) it.grado else null)
    }

    fun onGrado(valor: String) = actualizarRegistro { it.copy(grado = valor) }

    fun registrar() {
        val estado = _registro.value
        val errores = validarRegistro(estado)
        _registro.update { it.copy(intentoEnviar = true, errores = errores, mensaje = null) }
        if (errores.isNotEmpty()) return

        viewModelScope.launch {
            _registro.update { it.copy(cargando = true) }
            val resultado = repo.registrar(
                DatosRegistro(estado.nombre, estado.correo, estado.rol!!, estado.grado, estado.contrasena)
            )
            _registro.update {
                when (resultado) {
                    is Resultado.Exito -> RegistroUiState() // limpia el formulario
                    is Resultado.Error -> it.copy(cargando = false, mensaje = resultado.mensaje)
                }
            }
        }
    }

    /** Aplica el cambio y, si el usuario ya intentó enviar, revalida en vivo. */
    private fun actualizarRegistro(cambio: (RegistroUiState) -> RegistroUiState) {
        _registro.update { anterior ->
            val nuevo = cambio(anterior).copy(mensaje = null)
            if (nuevo.intentoEnviar) nuevo.copy(errores = validarRegistro(nuevo)) else nuevo
        }
    }

    private fun validarRegistro(e: RegistroUiState): Map<CampoRegistro, String> = buildMap {
        Validadores.nombre(e.nombre)?.let { put(CampoRegistro.NOMBRE, it) }
        Validadores.correo(e.correo)?.let { put(CampoRegistro.CORREO, it) }
        Validadores.rol(e.rol)?.let { put(CampoRegistro.ROL, it) }
        Validadores.grado(e.rol, e.grado)?.let { put(CampoRegistro.GRADO, it) }
        Validadores.contrasenaNueva(e.contrasena)?.let { put(CampoRegistro.CONTRASENA, it) }
        Validadores.confirmacion(e.contrasena, e.confirmacion)?.let { put(CampoRegistro.CONFIRMACION, it) }
    }

    // ---------- Login ----------

    fun onCorreoLogin(valor: String) = actualizarLogin { it.copy(correo = valor) }
    fun onContrasenaLogin(valor: String) = actualizarLogin { it.copy(contrasena = valor) }

    fun iniciarSesion() {
        val estado = _login.value
        val errores = validarLogin(estado)
        _login.update { it.copy(intentoEnviar = true, errores = errores, mensaje = null) }
        if (errores.isNotEmpty()) return

        viewModelScope.launch {
            _login.update { it.copy(cargando = true) }
            when (val resultado = repo.iniciarSesion(estado.correo, estado.contrasena)) {
                is Resultado.Exito -> _login.value = LoginUiState()
                is Resultado.Error -> _login.update { it.copy(cargando = false, mensaje = resultado.mensaje) }
            }
        }
    }

    private fun actualizarLogin(cambio: (LoginUiState) -> LoginUiState) {
        _login.update { anterior ->
            val nuevo = cambio(anterior).copy(mensaje = null)
            if (nuevo.intentoEnviar) nuevo.copy(errores = validarLogin(nuevo)) else nuevo
        }
    }

    private fun validarLogin(e: LoginUiState): Map<CampoLogin, String> = buildMap {
        Validadores.correo(e.correo)?.let { put(CampoLogin.CORREO, it) }
        Validadores.contrasenaLogin(e.contrasena)?.let { put(CampoLogin.CONTRASENA, it) }
    }

    fun cerrarSesion() {
        viewModelScope.launch { repo.cerrarSesion() }
    }
}
