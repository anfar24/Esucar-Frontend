package cl.duoc.tutorvirtual.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.tutorvirtual.data.Dependencias
import cl.duoc.tutorvirtual.data.model.Programa
import cl.duoc.tutorvirtual.data.model.Resultado
import cl.duoc.tutorvirtual.data.model.Trabajo
import cl.duoc.tutorvirtual.data.model.Usuario
import cl.duoc.tutorvirtual.data.repository.TrabajoRepository
import cl.duoc.tutorvirtual.utils.Validadores
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UnirseUiState(
    val codigo: String = "",
    val error: String? = null,
    val intentoEnviar: Boolean = false,
    val cargando: Boolean = false,
    val mensaje: String? = null,
    val exito: Boolean = false   // true: el mensaje es de éxito; false: es de error
)

/** Pantalla "Asignaturas": elegir programa, ver los 3 cuadernos y unirse al de un compañero. */
class TrabajoViewModel(application: Application) : AndroidViewModel(application) {

    private val repo: TrabajoRepository = Dependencias.trabajoRepository(application)

    private val usuario = MutableStateFlow<Usuario?>(null)

    private val _programa = MutableStateFlow<Programa?>(null)
    val programa: StateFlow<Programa?> = _programa.asStateFlow()

    /** Cuadernos del usuario (estudiante: los suyos; docente: los asignados). */
    @OptIn(ExperimentalCoroutinesApi::class)
    val cuadernos: StateFlow<List<Trabajo>> = usuario
        .filterNotNull()
        .flatMapLatest { repo.observarCuadernos(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _unirse = MutableStateFlow(UnirseUiState())
    val unirse: StateFlow<UnirseUiState> = _unirse.asStateFlow()

    /** La pantalla avisa quién inició sesión. */
    fun usarUsuario(actual: Usuario) {
        if (usuario.value?.id != actual.id) {
            usuario.value = actual
            _programa.value = null
            _unirse.value = UnirseUiState()
        }
    }

    /** Al elegir el programa, el estudiante recibe sus 3 cuadernos si aún no los tiene. */
    fun onPrograma(valor: Programa) {
        _programa.value = valor
        val actual = usuario.value ?: return
        if (actual.esEstudiante) viewModelScope.launch { repo.asegurarCuadernos(actual, valor) }
    }

    // ---------- Unirse al cuaderno de un compañero ----------

    /** Se guarda en mayúsculas para que coincida con el formato ESU-XXXX. */
    fun onCodigo(valor: String) = _unirse.update { anterior ->
        val nuevo = anterior.copy(codigo = valor.uppercase(), mensaje = null, exito = false)
        if (nuevo.intentoEnviar) nuevo.copy(error = Validadores.codigoInvitacion(nuevo.codigo)) else nuevo
    }

    fun unirseConCodigo() {
        val actual = usuario.value ?: return
        val error = Validadores.codigoInvitacion(_unirse.value.codigo)
        _unirse.update { it.copy(intentoEnviar = true, error = error, mensaje = null, exito = false) }
        if (error != null) return

        viewModelScope.launch {
            _unirse.update { it.copy(cargando = true) }
            when (val r = repo.unirseConCodigo(actual, _unirse.value.codigo)) {
                is Resultado.Exito -> _unirse.value = UnirseUiState(
                    mensaje = "Te uniste al cuaderno de ${r.valor.titulo} de tu compañero.",
                    exito = true
                )
                is Resultado.Error -> _unirse.update { it.copy(cargando = false, mensaje = r.mensaje) }
            }
        }
    }
}
