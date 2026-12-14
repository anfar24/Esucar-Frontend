package cl.duoc.tutorvirtual.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.tutorvirtual.data.Dependencias
import cl.duoc.tutorvirtual.data.model.Resultado
import cl.duoc.tutorvirtual.data.remote.AsignacionResponse
import cl.duoc.tutorvirtual.data.remote.CoincidenciaResponse
import cl.duoc.tutorvirtual.data.repository.ProfesorGuiaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfesorGuiaUiState(
    val cargando: Boolean = false,
    val temas: List<String> = emptyList(),
    val temaElegido: String? = null,
    val coincidencias: List<CoincidenciaResponse> = emptyList(),
    val miProfesor: AsignacionResponse? = null,
    val principal: String? = null,
    val secundaria: String? = null,
    val terciaria: String? = null,
    val cupos: String = "",
    val mensaje: String? = null
)

class ProfesorGuiaViewModel(application: Application) : AndroidViewModel(application) {

    private val repo: ProfesorGuiaRepository = Dependencias.profesorGuiaRepository(application)

    private val _estado = MutableStateFlow(ProfesorGuiaUiState())
    val estado: StateFlow<ProfesorGuiaUiState> = _estado.asStateFlow()

    fun cargar(esEstudiante: Boolean) {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensaje = null) }
            when (val resultado = repo.obtenerTemas()) {
                is Resultado.Exito -> _estado.update { it.copy(temas = resultado.valor) }
                is Resultado.Error -> _estado.update { it.copy(mensaje = resultado.mensaje) }
            }
            if (esEstudiante) {
                val resultado = repo.obtenerMiProfesor()
                if (resultado is Resultado.Exito) {
                    _estado.update { it.copy(miProfesor = resultado.valor) }
                }
            }
            _estado.update { it.copy(cargando = false) }
        }
    }

    fun elegirTema(tema: String) {
        _estado.update { it.copy(temaElegido = tema, coincidencias = emptyList(), mensaje = null) }
    }

    fun buscarProfesores() {
        val tema = _estado.value.temaElegido
        if (tema == null) {
            _estado.update { it.copy(mensaje = "Elige un tema primero") }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensaje = null) }
            when (val resultado = repo.buscarCoincidencias(tema)) {
                is Resultado.Exito -> _estado.update {
                    it.copy(
                        cargando = false,
                        coincidencias = resultado.valor,
                        mensaje = if (resultado.valor.isEmpty()) "No hay profesores para ese tema" else null
                    )
                }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, mensaje = resultado.mensaje) }
            }
        }
    }

    fun aceptarProfesor(profesorId: Long) {
        val tema = _estado.value.temaElegido ?: return
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensaje = null) }
            when (val resultado = repo.aceptarProfesor(profesorId, tema)) {
                is Resultado.Exito -> _estado.update {
                    it.copy(
                        cargando = false,
                        miProfesor = resultado.valor,
                        coincidencias = emptyList(),
                        mensaje = "Profesor guia asignado"
                    )
                }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, mensaje = resultado.mensaje) }
            }
        }
    }

    fun elegirPrincipal(tema: String) {
        _estado.update { it.copy(principal = tema) }
    }

    fun elegirSecundaria(tema: String) {
        _estado.update { it.copy(secundaria = tema) }
    }

    fun elegirTerciaria(tema: String) {
        _estado.update { it.copy(terciaria = tema) }
    }

    fun cambiarCupos(texto: String) {
        _estado.update { it.copy(cupos = texto.filter { c -> c.isDigit() }.take(2)) }
    }

    fun guardarPerfil() {
        val datos = _estado.value
        val error = validarPerfil(datos.principal, datos.secundaria, datos.terciaria, datos.cupos)
        if (error != null) {
            _estado.update { it.copy(mensaje = error) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensaje = null) }
            val resultado = repo.guardarPerfil(
                datos.principal!!,
                datos.secundaria!!,
                datos.terciaria!!,
                datos.cupos.toInt()
            )
            when (resultado) {
                is Resultado.Exito -> _estado.update { it.copy(cargando = false, mensaje = "Perfil guardado") }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, mensaje = resultado.mensaje) }
            }
        }
    }

    companion object {
        fun validarPerfil(principal: String?, secundaria: String?, terciaria: String?, cupos: String): String? = when {
            principal == null || secundaria == null || terciaria == null -> "Elige las tres especialidades"
            principal == secundaria || principal == terciaria || secundaria == terciaria -> "Las especialidades deben ser distintas"
            cupos.isBlank() -> "Ingresa la cantidad de cupos"
            cupos.toInt() > 20 -> "El maximo es 20 cupos"
            else -> null
        }
    }
}