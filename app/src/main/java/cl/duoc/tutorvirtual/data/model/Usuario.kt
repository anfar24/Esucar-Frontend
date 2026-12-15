package cl.duoc.tutorvirtual.data.model

/**
 * Rol con el que una persona usa la app.
 * Un docente puede ser "profesor de la asignatura" en un cuaderno y "profesor guía" en otro:
 * esa función se asigna por cuaderno (ver [Trabajo]).
 */
enum class Rol(val etiqueta: String) {
    ESTUDIANTE("Estudiante"),
    DOCENTE("Profesor de asignatura"),
    AYUDANTE("Profesor ayudante"),
    COORDINADOR("Coordinador académico")
}

/** Grados que cursan el programa en ESUCAR (solo aplica a estudiantes). */
val GRADOS = listOf("Cabo", "Sargento")

/** Usuario tal como lo usan las pantallas y los ViewModels (sin contraseña). */
data class Usuario(
    val id: String,
    val nombre: String,
    val correo: String,
    val rol: Rol,
    val grado: String?
) {
    val esEstudiante: Boolean get() = rol == Rol.ESTUDIANTE
    val esDocente: Boolean get() = rol == Rol.DOCENTE || rol == Rol.AYUDANTE
}

/** Datos que llegan desde el formulario de registro. */
data class DatosRegistro(
    val nombre: String,
    val correo: String,
    val rol: Rol,
    val grado: String?,
    val contrasena: String
)
