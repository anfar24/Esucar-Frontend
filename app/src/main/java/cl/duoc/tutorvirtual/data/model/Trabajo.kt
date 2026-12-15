package cl.duoc.tutorvirtual.data.model

/** Programa académico de ESUCAR. Por ahora solo Perfeccionamiento. */
enum class Programa(val titulo: String) {
    PERFECCIONAMIENTO("Perfeccionamiento")
}

/**
 * Asignaturas del Trabajo de Título, en el orden en que se cursan.
 * Cada estudiante tiene un "cuaderno" por asignatura, que queda como registro.
 */
enum class Asignatura(
    val titulo: String,
    val descripcion: String,
    val tieneProfesorGuia: Boolean,   // en Título I y II el grupo elige profesor guía
    val documento: String,            // qué adjunta el estudiante
    val textoIngresar: String,        // botón para entrar al cuaderno
    val nombrePorDefecto: String
) {
    TRABAJO_ANTEPROYECTO(
        titulo = "Trabajo de Anteproyecto",
        descripcion = "La clase donde aprendes a hacer una tesis y preparas el plan de investigación.",
        tieneProfesorGuia = false,
        documento = "tu anteproyecto",
        textoIngresar = "Ingresar al anteproyecto",
        nombrePorDefecto = "Anteproyecto (nombre por definir)"
    ),
    TRABAJO_TITULO_I(
        titulo = "Trabajo de Título I",
        descripcion = "Desarrollas la investigación y entregas los estados de avance.",
        tieneProfesorGuia = true,
        documento = "tu informe de avance",
        textoIngresar = "Ingresar al proyecto de título",
        nombrePorDefecto = "Proyecto de título (nombre por definir)"
    ),
    TRABAJO_TITULO_II(
        titulo = "Trabajo de Título II",
        descripcion = "Entregas el informe final y lo defiendes ante la comisión.",
        tieneProfesorGuia = true,
        documento = "tu tesis o informe final",
        textoIngresar = "Ingresar al proyecto de título",
        nombrePorDefecto = "Tesis (nombre por definir)"
    )
}

/** Estado del cuaderno de una asignatura. */
enum class EstadoCuaderno(val etiqueta: String) {
    EN_DESARROLLO("En desarrollo"),
    ENVIADO("Enviado a evaluación"),
    EVALUADO("Evaluado")
}

/** Un cuaderno (Trabajo de Título de una asignatura) con sus estudiantes y docentes. */
data class Trabajo(
    val id: String,
    val titulo: String,
    val tituloDefinitivo: Boolean,     // false = nombre provisorio
    val programa: Programa,
    val asignatura: Asignatura,
    val codigoInvitacion: String,
    val estudiantes: List<Usuario>,
    val docenteAsignatura: Usuario?,   // profesor que dicta la asignatura (taller)
    val profesorGuia: Usuario?,        // solo Título I y II
    val estado: EstadoCuaderno,
    val nota: Double?,                 // escala 1,0 a 7,0
    val comentarioEvaluacion: String?,
    val evaluadoEn: Long?
) {
    val etiquetaTitulo: String get() = if (tituloDefinitivo) "Nombre final" else "Nombre provisorio"

    /** Quién pone la nota: el profesor guía si la asignatura lo tiene; si no, el profesor de la asignatura. */
    val evaluador: Usuario? get() = if (asignatura.tieneProfesorGuia) profesorGuia else docenteAsignatura

    fun esEstudiante(usuario: Usuario) = estudiantes.any { it.id == usuario.id }
    fun esDocenteAsignado(usuario: Usuario) =
        usuario.id == docenteAsignatura?.id || usuario.id == profesorGuia?.id

    /** Función del docente en este cuaderno, para mostrarla en pantalla. */
    fun funcionDe(usuario: Usuario): String? = when (usuario.id) {
        profesorGuia?.id -> "Profesor guía"
        docenteAsignatura?.id -> "Profesor de la asignatura"
        else -> null
    }
}

/** Reglas de negocio de los cuadernos. */
object ReglasTrabajo {
    /** Máximo de estudiantes por trabajo. Ajustar cuando ESUCAR lo confirme. */
    const val MAX_ESTUDIANTES = 4

    /** Nota mínima de aprobación en la escala chilena. */
    const val NOTA_APROBACION = 4.0
}

/**
 * Docentes de demostración que se crean solos en el teléfono, y el profesor que dicta
 * cada asignatura por defecto. Cambiar aquí cuando ESUCAR entregue la lista real.
 */
object DocentesDemo {
    const val CONTRASENA = "Esucar2026"
    val NOMBRES = listOf("Profesor 1", "Profesor 2", "Profesor 3", "Profesor 4", "Profesor 5")
    fun correo(numero: Int) = "profesor$numero@esucar.cl"

    /** Correo del profesor que dicta cada asignatura. */
    fun correoDocenteAsignatura(asignatura: Asignatura): String = when (asignatura) {
        Asignatura.TRABAJO_ANTEPROYECTO -> correo(1)
        Asignatura.TRABAJO_TITULO_I -> correo(1)
        Asignatura.TRABAJO_TITULO_II -> correo(1)
    }
}

/**
 * Permisos dentro de un cuaderno.
 * Estudiantes: editan mientras está en desarrollo. Docentes asignados: solo ven, observan y evalúan.
 */
object Permisos {
    fun puedeEditar(usuario: Usuario, trabajo: Trabajo): Boolean =
        usuario.esEstudiante && trabajo.esEstudiante(usuario) && trabajo.estado == EstadoCuaderno.EN_DESARROLLO

    fun puedeObservar(usuario: Usuario, trabajo: Trabajo): Boolean =
        usuario.esDocente && trabajo.esDocenteAsignado(usuario) && trabajo.estado != EstadoCuaderno.EVALUADO

    fun puedeEvaluar(usuario: Usuario, trabajo: Trabajo): Boolean =
        usuario.esDocente && usuario.id == trabajo.evaluador?.id && trabajo.estado == EstadoCuaderno.ENVIADO

    fun descripcion(rol: Rol): String = when (rol) {
        Rol.ESTUDIANTE -> "Puede editar y subir versiones"
        Rol.DOCENTE -> "Revisa y evalúa sus trabajos asignados"
        Rol.AYUDANTE -> "Observa sus trabajos de apoyo, sin aprobación final"
        Rol.COORDINADOR -> "Administra las asignaciones y el personal académico"
    }
}
