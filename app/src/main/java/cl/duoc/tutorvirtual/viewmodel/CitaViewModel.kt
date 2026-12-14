package cl.duoc.tutorvirtual.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.tutorvirtual.data.Dependencias
import cl.duoc.tutorvirtual.data.local.entity.CitaEntity
import cl.duoc.tutorvirtual.data.model.Resultado
import cl.duoc.tutorvirtual.data.repository.CitaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CitaUiState(
    val doi: String = "",
    val error: String? = null,
    val cita: String? = null,
    val cargando: Boolean = false,
    val mensaje: String? = null,
    val guardadas: List<CitaEntity> = emptyList()
)

class CitaViewModel(application: Application) : AndroidViewModel(application) {

    private val repo: CitaRepository = Dependencias.citaRepository(application)
    private var usuarioId: String? = null

    private val _estado = MutableStateFlow(CitaUiState())
    val estado: StateFlow<CitaUiState> = _estado.asStateFlow()

    fun usarUsuario(id: String) {
        if (usuarioId == id) return
        usuarioId = id
        viewModelScope.launch {
            repo.observarCitas(id).collect { lista ->
                _estado.update { it.copy(guardadas = lista) }
            }
        }
    }

    fun cambiarDoi(texto: String) {
        _estado.update { it.copy(doi = texto, error = null, mensaje = null) }
    }

    fun generarCita() {
        val doi = _estado.value.doi
        if (doi.isBlank()) {
            _estado.update { it.copy(error = "Ingresa un DOI") }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null, cita = null, mensaje = null) }
            when (val resultado = repo.buscarCita(doi)) {
                is Resultado.Exito -> _estado.update { it.copy(cargando = false, cita = resultado.valor) }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, error = resultado.mensaje) }
            }
        }
    }

    fun guardarCita() {
        val cita = _estado.value.cita ?: return
        val id = usuarioId ?: return
        viewModelScope.launch {
            repo.guardar(id, cita)
            _estado.update { it.copy(cita = null, doi = "", mensaje = "Cita guardada") }
        }
    }

    fun eliminarCita(id: Long) {
        viewModelScope.launch {
            repo.eliminar(id)
            _estado.update { it.copy(mensaje = "Cita eliminada") }
        }
    }
}
