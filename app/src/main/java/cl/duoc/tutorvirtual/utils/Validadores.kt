package cl.duoc.tutorvirtual.utils

import cl.duoc.tutorvirtual.data.model.Asignatura
import cl.duoc.tutorvirtual.data.model.GRADOS
import cl.duoc.tutorvirtual.data.model.Programa
import cl.duoc.tutorvirtual.data.model.Rol
import cl.duoc.tutorvirtual.data.model.TiposDocumento
import cl.duoc.tutorvirtual.data.model.TipoObservacion

/**
 * Todas las reglas de validación de los formularios, en un solo lugar.
 *
 * Cada función devuelve null si el valor es válido, o el mensaje de error a mostrar.
 * Los ViewModels las usan; las pantallas solo muestran el resultado.
 * Para agregar una validación nueva: crear la función aquí y llamarla desde el ViewModel.
 */
object Validadores {

    private val regexNombre = Regex("^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ ]+$")
    private val regexCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val regexCodigo = Regex("^ESU-[A-Z0-9]{4}$")

    fun nombre(valor: String): String? {
        val texto = valor.trim()
        return when {
            texto.isEmpty() -> "Ingresa tu nombre completo."
            texto.length < 3 -> "El nombre debe tener al menos 3 caracteres."
            !regexNombre.matches(texto) -> "Usa solo letras y espacios."
            !texto.contains(" ") -> "Ingresa nombre y apellido."
            else -> null
        }
    }

    fun correo(valor: String): String? {
        val texto = valor.trim()
        return when {
            texto.isEmpty() -> "Ingresa tu correo."
            !regexCorreo.matches(texto) -> "El correo no tiene un formato válido."
            else -> null
        }
    }

    fun rol(valor: Rol?): String? =
        if (valor == null) "Elige si eres estudiante o docente." else null

    /** El grado solo es obligatorio para estudiantes. */
    fun grado(rol: Rol?, valor: String?): String? = when {
        rol != Rol.ESTUDIANTE -> null
        valor == null -> "Elige tu grado."
        valor !in GRADOS -> "Grado no válido."
        else -> null
    }

    fun contrasenaNueva(valor: String): String? = when {
        valor.isEmpty() -> "Crea una contraseña."
        valor.length < 8 -> "Debe tener al menos 8 caracteres."
        valor.none { it.isUpperCase() } -> "Debe incluir al menos una mayúscula."
        valor.none { it.isDigit() } -> "Debe incluir al menos un número."
        else -> null
    }

    fun confirmacion(contrasena: String, confirmacion: String): String? = when {
        confirmacion.isEmpty() -> "Repite la contraseña."
        confirmacion != contrasena -> "Las contraseñas no coinciden."
        else -> null
    }

    /** En el login solo se exige que no esté vacía (la regla de formato aplica al registrarse). */
    fun contrasenaLogin(valor: String): String? =
        if (valor.isEmpty()) "Ingresa tu contraseña." else null

    fun tituloTrabajo(valor: String): String? {
        val texto = valor.trim()
        return when {
            texto.isEmpty() -> "Escribe el tema de tu trabajo."
            texto.length < 10 -> "Describe el tema con al menos 10 caracteres."
            texto.length > 150 -> "Máximo 150 caracteres (llevas ${texto.length})."
            else -> null
        }
    }

    fun programa(valor: Programa?): String? =
        if (valor == null) "Elige tu programa." else null

    fun asignatura(valor: Asignatura?): String? =
        if (valor == null) "Elige la asignatura que estás cursando." else null

    /** Solo Word o PDF, y como máximo 20 MB. */
    fun archivoDocumento(tipoMime: String, tamanoBytes: Long): String? = when {
        tipoMime !in TiposDocumento.PERMITIDOS -> "Sube el documento en Word (.doc, .docx) o PDF."
        tamanoBytes > TiposDocumento.TAMANO_MAXIMO_BYTES -> "El archivo supera los 20 MB."
        else -> null
    }

    /** Nota opcional que explica qué cambió en la versión. */
    fun notaVersion(valor: String): String? =
        if (valor.trim().length > 200) "Máximo 200 caracteres." else null

    // ---------- Observaciones y evaluación (profesor) ----------

    fun tipoObservacion(valor: TipoObservacion?): String? =
        if (valor == null) "Elige el tipo de observación." else null

    /** Página opcional: si se escribe, debe ser un número entre 1 y 999. */
    fun pagina(valor: String): String? = numeroOpcional(valor, 999, "La página")

    /** Párrafo opcional: si se escribe, debe ser un número entre 1 y 99. */
    fun parrafo(valor: String): String? = numeroOpcional(valor, 99, "El párrafo")

    fun referencia(valor: String): String? =
        if (valor.trim().length > 60) "Máximo 60 caracteres (ej.: frase 3, línea 4)." else null

    fun textoObservacion(valor: String): String? {
        val texto = valor.trim()
        return when {
            texto.isEmpty() -> "Describe la observación."
            texto.length < 5 -> "Explica un poco más (mínimo 5 caracteres)."
            texto.length > 500 -> "Máximo 500 caracteres (llevas ${texto.length})."
            else -> null
        }
    }

    /** Nota en escala chilena 1,0 a 7,0 con un decimal. Acepta coma o punto. */
    fun nota(valor: String): String? {
        val texto = valor.trim().replace(',', '.')
        val numero = texto.toDoubleOrNull()
        return when {
            texto.isEmpty() -> "Ingresa la nota."
            numero == null || !Regex("^\\d(\\.\\d)?$").matches(texto) -> "Usa el formato 5,5 (un decimal)."
            numero < 1.0 || numero > 7.0 -> "La nota debe estar entre 1,0 y 7,0."
            else -> null
        }
    }

    fun comentarioEvaluacion(valor: String): String? {
        val texto = valor.trim()
        return when {
            texto.length < 10 -> "Escribe un comentario final de al menos 10 caracteres."
            texto.length > 600 -> "Máximo 600 caracteres (llevas ${texto.length})."
            else -> null
        }
    }

    /** Convierte la nota escrita a número (usar solo después de validarla). */
    fun notaComoNumero(valor: String): Double = valor.trim().replace(',', '.').toDouble()

    private fun numeroOpcional(valor: String, maximo: Int, campo: String): String? {
        val texto = valor.trim()
        if (texto.isEmpty()) return null
        val numero = texto.toIntOrNull()
        return when {
            numero == null -> "$campo debe ser un número."
            numero < 1 || numero > maximo -> "$campo debe estar entre 1 y $maximo."
            else -> null
        }
    }

    fun codigoInvitacion(valor: String): String? {
        val texto = valor.trim().uppercase()
        return when {
            texto.isEmpty() -> "Ingresa el código que te compartieron."
            !regexCodigo.matches(texto) -> "El código tiene el formato ESU-XXXX."
            else -> null
        }
    }
}
