package cl.duoc.tutorvirtual.data.model

/** Una versión del documento del cuaderno (Word o PDF) subida por un estudiante. */
data class VersionDocumento(
    val id: String,
    val numero: Int,
    val nombreArchivo: String,
    val rutaLocal: String,
    val tipoMime: String,
    val tamanoBytes: Long,
    val nota: String,            // qué cambió en esta versión (opcional)
    val autorNombre: String,
    val subidaEn: Long
)

/** Tipo de observación del profesor: positiva o algo que modificar. */
enum class TipoObservacion(val etiqueta: String, val esPositiva: Boolean) {
    POSITIVA("Bien logrado", true),
    CORREGIR("Corregir", false),
    REDACCION("Redacción", false),
    FALTA_CITAR("Falta citar", false),
    ELIMINAR("Eliminar o reducir", false)
}

/**
 * Observación del profesor sobre un apartado, con ubicación en el documento.
 * Ej.: "Pág. 12 · párrafo 2 · frase 3 — Redacción: la frase es confusa".
 */
data class Observacion(
    val id: String,
    val apartadoId: String,
    val versionNumero: Int,
    val tipo: TipoObservacion,
    val pagina: Int?,
    val parrafo: Int?,
    val referencia: String,      // frase, línea o cita textual breve (opcional)
    val texto: String,
    val autorNombre: String,
    val creadaEn: Long,
    val corregida: Boolean
) {
    /** Ubicación lista para mostrar: "Pág. 12 · párrafo 2 · frase 3". */
    val ubicacion: String
        get() = listOfNotNull(
            pagina?.let { "Pág. $it" },
            parrafo?.let { "párrafo $it" },
            referencia.takeIf { it.isNotBlank() }
        ).joinToString(" · ").ifEmpty { "Observación general" }
}

/** Datos del formulario de observación. */
data class NuevaObservacion(
    val apartadoId: String,
    val tipo: TipoObservacion,
    val pagina: Int?,
    val parrafo: Int?,
    val referencia: String,
    val texto: String
)

/** Tipos de acciones que quedan registradas en el historial del cuaderno. */
enum class AccionHistorial(val verbo: String) {
    CREO_TRABAJO("abrió el cuaderno"),
    CAMBIO_NOMBRE("cambió el nombre"),
    SE_UNIO("se unió al trabajo"),
    SUBIO_VERSION("subió una versión"),
    ELIGIO_GUIA("eligió profesor guía"),
    OBSERVO("agregó una observación"),
    CORRIGIO("marcó una observación como corregida"),
    ENVIO("envió el cuaderno a evaluación"),
    DEVOLVIO("devolvió el cuaderno para corregir"),
    EVALUO("evaluó el cuaderno")
}

/** Una línea del historial de modificaciones: quién hizo qué y cuándo. */
data class EntradaHistorial(
    val id: String,
    val accion: AccionHistorial,
    val detalle: String,
    val autorNombre: String,
    val fecha: Long
)

/** Archivos que se aceptan como documento del cuaderno. */
object TiposDocumento {
    const val PDF = "application/pdf"
    const val DOC = "application/msword"
    const val DOCX = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    val PERMITIDOS = listOf(PDF, DOC, DOCX)

    /** Tamaño máximo de cada versión: 20 MB. */
    const val TAMANO_MAXIMO_BYTES = 20L * 1024 * 1024
}
