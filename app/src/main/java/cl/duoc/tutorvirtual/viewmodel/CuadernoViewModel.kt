package cl.duoc.tutorvirtual.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.tutorvirtual.data.Dependencias
import cl.duoc.tutorvirtual.data.model.EntradaHistorial
import cl.duoc.tutorvirtual.data.model.NuevaObservacion
import cl.duoc.tutorvirtual.data.model.Observacion
import cl.duoc.tutorvirtual.data.model.Resultado
import cl.duoc.tutorvirtual.data.model.TipoObservacion
import cl.duoc.tutorvirtual.data.model.Trabajo
import cl.duoc.tutorvirtual.data.model.Usuario
import cl.duoc.tutorvirtual.data.model.VersionDocumento
import cl.duoc.tutorvirtual.data.repository.DocumentoRepository
import cl.duoc.tutorvirtual.data.repository.TrabajoRepository
import cl.duoc.tutorvirtual.utils.Validadores
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Mensaje breve tras una acción (enviar, devolver, elegir guía...). */
data class AvisoUiState(val texto: String, val exito: Boolean)

data class EditarNombreUiState(
    val editando: Boolean = false,
    val titulo: String = "",
    val definitivo: Boolean = false,
    val error: String? = null
)

data class NuevaVersionUiState(
    val archivo: Uri? = null,
    val nombreArchivo: String? = null,
    val errorArchivo: String? = null,
    val nota: String = "",
    val errorNota: String? = null,
    val cargando: Boolean = false
)

enum class CampoObservacion { TIPO, PAGINA, PARRAFO, REFERENCIA, TEXTO }

/** Formulario de observación del profesor (uno abierto a la vez, en un apartado). */
data class ObservacionUiState(
    val apartadoId: String? = null,
    val tipo: TipoObservacion? = null,
    val pagina: String = "",
    val parrafo: String = "",
    val referencia: String = "",
    val texto: String = "",
    val errores: Map<CampoObservacion, String> = emptyMap(),
    val intentoEnviar: Boolean = false,
    val cargando: Boolean = false
)

data class EvaluacionUiState(
    val nota: String = "",
    val comentario: String = "",
    val errorNota: String? = null,
    val errorComentario: String? = null,
    val cargando: Boolean = false
)

class CuadernoViewModel(application: Application) : AndroidViewModel(application) {

    private val trabajos: TrabajoRepository = Dependencias.trabajoRepository(application)
    private val documentos: DocumentoRepository = Dependencias.documentoRepository(application)

    private val trabajoId = MutableStateFlow<String?>(null)
    private var usuario: Usuario? = null

    /** Observa algo del cuaderno actual y lo expone como StateFlow. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun <T> delCuaderno(inicial: T, fuente: (String) -> Flow<T>): StateFlow<T> =
        trabajoId.filterNotNull()
            .flatMapLatest { fuente(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), inicial)

    val trabajo: StateFlow<Trabajo?> = delCuaderno(null) { trabajos.observarTrabajo(it) }
    val versiones: StateFlow<List<VersionDocumento>> = delCuaderno(emptyList()) { documentos.observarVersiones(it) }
    val observaciones: StateFlow<List<Observacion>> = delCuaderno(emptyList()) { documentos.observarObservaciones(it) }
    val historial: StateFlow<List<EntradaHistorial>> = delCuaderno(emptyList()) { trabajos.observarHistorial(it) }
    val docentes: StateFlow<List<Usuario>> = trabajos.observarDocentes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _aviso = MutableStateFlow<AvisoUiState?>(null)
    val aviso: StateFlow<AvisoUiState?> = _aviso.asStateFlow()

    private val _nombre = MutableStateFlow(EditarNombreUiState())
    val nombre: StateFlow<EditarNombreUiState> = _nombre.asStateFlow()

    private val _version = MutableStateFlow(NuevaVersionUiState())
    val version: StateFlow<NuevaVersionUiState> = _version.asStateFlow()

    private val _observacion = MutableStateFlow(ObservacionUiState())
    val observacion: StateFlow<ObservacionUiState> = _observacion.asStateFlow()

    private val _evaluacion = MutableStateFlow(EvaluacionUiState())
    val evaluacion: StateFlow<EvaluacionUiState> = _evaluacion.asStateFlow()

    fun cargar(id: String, actual: Usuario) {
        usuario = actual
        if (trabajoId.value != id) {
            trabajoId.value = id
            _aviso.value = null
            _nombre.value = EditarNombreUiState()
            _version.value = NuevaVersionUiState()
            _observacion.value = ObservacionUiState()
            _evaluacion.value = EvaluacionUiState()
        }
    }

    /** Ejecuta una acción del repositorio y muestra su resultado como aviso. */
    private fun accion(textoExito: String, bloque: suspend (Usuario, String) -> Resultado<*>) {
        val actual = usuario ?: return
        val id = trabajoId.value ?: return
        viewModelScope.launch {
            _aviso.value = when (val r = bloque(actual, id)) {
                is Resultado.Exito -> AvisoUiState(textoExito, exito = true)
                is Resultado.Error -> AvisoUiState(r.mensaje, exito = false)
            }
        }
    }

    // ---------- Nombre del cuaderno ----------

    fun empezarEdicionNombre() {
        val t = trabajo.value ?: return
        _nombre.value = EditarNombreUiState(editando = true, titulo = t.titulo, definitivo = t.tituloDefinitivo)
    }

    fun cancelarEdicionNombre() { _nombre.value = EditarNombreUiState() }
    fun onTitulo(valor: String) = _nombre.update { it.copy(titulo = valor, error = Validadores.tituloTrabajo(valor)) }
    fun onDefinitivo(valor: Boolean) = _nombre.update { it.copy(definitivo = valor) }

    fun guardarNombre() {
        val estado = _nombre.value
        val error = Validadores.tituloTrabajo(estado.titulo)
        if (error != null) { _nombre.update { it.copy(error = error) }; return }
        _nombre.value = EditarNombreUiState()
        accion("Nombre actualizado.") { u, id -> trabajos.editarTitulo(u, id, estado.titulo, estado.definitivo) }
    }

    // ---------- Profesor guía ----------

    fun elegirProfesorGuia(docente: Usuario) =
        accion("Profesor guía asignado: ${docente.nombre}.") { u, id -> trabajos.elegirProfesorGuia(u, id, docente.id) }

    // ---------- Adjuntar documento ----------

    /** El usuario eligió un archivo: se valida de inmediato que sea Word o PDF. */
    fun onArchivoElegido(uri: Uri?) {
        if (uri == null) return // canceló el selector
        viewModelScope.launch {
            val info = documentos.leerInfo(uri)
            val error = if (info == null) "No se pudo leer el archivo." else Validadores.archivoDocumento(info.tipoMime, info.tamanoBytes)
            _version.update { it.copy(archivo = uri, nombreArchivo = info?.nombre, errorArchivo = error) }
        }
    }

    fun onNotaVersion(valor: String) = _version.update { it.copy(nota = valor, errorNota = Validadores.notaVersion(valor)) }

    fun subirVersion() {
        val actual = usuario ?: return
        val id = trabajoId.value ?: return
        val estado = _version.value
        val errorArchivo = if (estado.archivo == null) "Elige el documento (Word o PDF)." else estado.errorArchivo
        val errorNota = Validadores.notaVersion(estado.nota)
        _version.update { it.copy(errorArchivo = errorArchivo, errorNota = errorNota) }
        if (errorArchivo != null || errorNota != null) return

        viewModelScope.launch {
            _version.update { it.copy(cargando = true) }
            when (val r = documentos.agregarVersion(actual, id, estado.archivo!!, estado.nota)) {
                is Resultado.Exito -> {
                    _version.value = NuevaVersionUiState()
                    _aviso.value = AvisoUiState("Versión ${r.valor} adjuntada.", exito = true)
                }
                is Resultado.Error -> {
                    _version.update { it.copy(cargando = false) }
                    _aviso.value = AvisoUiState(r.mensaje, exito = false)
                }
            }
        }
    }

    // ---------- Estado del cuaderno ----------

    fun enviarAEvaluacion() = accion("Cuaderno enviado a evaluación.") { u, id -> trabajos.enviarAEvaluacion(u, id) }
    fun devolverParaCorregir() = accion("Cuaderno devuelto al grupo para corregir.") { u, id -> trabajos.devolverParaCorregir(u, id) }

    // ---------- Observaciones (profesor) ----------

    fun abrirObservacion(apartadoId: String) { _observacion.value = ObservacionUiState(apartadoId = apartadoId) }
    fun cerrarObservacion() { _observacion.value = ObservacionUiState() }

    fun onTipoObservacion(valor: TipoObservacion) = actualizarObservacion { it.copy(tipo = valor) }
    fun onPagina(valor: String) = actualizarObservacion { it.copy(pagina = valor.filter(Char::isDigit).take(3)) }
    fun onParrafo(valor: String) = actualizarObservacion { it.copy(parrafo = valor.filter(Char::isDigit).take(2)) }
    fun onReferencia(valor: String) = actualizarObservacion { it.copy(referencia = valor) }
    fun onTextoObservacion(valor: String) = actualizarObservacion { it.copy(texto = valor) }

    fun guardarObservacion() {
        val actual = usuario ?: return
        val id = trabajoId.value ?: return
        val estado = _observacion.value
        val errores = validarObservacion(estado)
        _observacion.update { it.copy(intentoEnviar = true, errores = errores) }
        if (errores.isNotEmpty() || estado.apartadoId == null) return

        val datos = NuevaObservacion(
            apartadoId = estado.apartadoId,
            tipo = estado.tipo!!,
            pagina = estado.pagina.toIntOrNull(),
            parrafo = estado.parrafo.toIntOrNull(),
            referencia = estado.referencia,
            texto = estado.texto
        )
        viewModelScope.launch {
            _observacion.update { it.copy(cargando = true) }
            when (val r = documentos.agregarObservacion(actual, id, datos)) {
                is Resultado.Exito -> {
                    _observacion.value = ObservacionUiState()
                    _aviso.value = AvisoUiState("Observación guardada.", exito = true)
                }
                is Resultado.Error -> {
                    _observacion.update { it.copy(cargando = false) }
                    _aviso.value = AvisoUiState(r.mensaje, exito = false)
                }
            }
        }
    }

    fun marcarCorregida(observacionId: String) =
        accion("Observación marcada como corregida.") { u, _ -> documentos.marcarCorregida(u, observacionId) }

    private fun actualizarObservacion(cambio: (ObservacionUiState) -> ObservacionUiState) {
        _observacion.update { anterior ->
            val nuevo = cambio(anterior)
            if (nuevo.intentoEnviar) nuevo.copy(errores = validarObservacion(nuevo)) else nuevo
        }
    }

    private fun validarObservacion(e: ObservacionUiState): Map<CampoObservacion, String> = buildMap {
        Validadores.tipoObservacion(e.tipo)?.let { put(CampoObservacion.TIPO, it) }
        Validadores.pagina(e.pagina)?.let { put(CampoObservacion.PAGINA, it) }
        Validadores.parrafo(e.parrafo)?.let { put(CampoObservacion.PARRAFO, it) }
        Validadores.referencia(e.referencia)?.let { put(CampoObservacion.REFERENCIA, it) }
        Validadores.textoObservacion(e.texto)?.let { put(CampoObservacion.TEXTO, it) }
    }

    // ---------- Evaluación (nota final) ----------

    fun onNota(valor: String) = _evaluacion.update { it.copy(nota = valor.take(3), errorNota = null) }
    fun onComentarioEvaluacion(valor: String) = _evaluacion.update { it.copy(comentario = valor, errorComentario = null) }

    fun evaluar() {
        val estado = _evaluacion.value
        val errorNota = Validadores.nota(estado.nota)
        val errorComentario = Validadores.comentarioEvaluacion(estado.comentario)
        _evaluacion.update { it.copy(errorNota = errorNota, errorComentario = errorComentario) }
        if (errorNota != null || errorComentario != null) return
        val nota = Validadores.notaComoNumero(estado.nota)
        _evaluacion.value = EvaluacionUiState()
        accion("Cuaderno evaluado con nota ${estado.nota.replace('.', ',')}.") { u, id ->
            trabajos.evaluar(u, id, nota, estado.comentario)
        }
    }
}
