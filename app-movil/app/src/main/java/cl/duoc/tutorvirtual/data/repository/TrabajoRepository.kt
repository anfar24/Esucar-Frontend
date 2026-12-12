package cl.duoc.tutorvirtual.data.repository

import cl.duoc.tutorvirtual.data.local.dao.DocumentoDao
import cl.duoc.tutorvirtual.data.local.dao.TrabajoDao
import cl.duoc.tutorvirtual.data.local.dao.UsuarioDao
import cl.duoc.tutorvirtual.data.local.entity.HistorialEntity
import cl.duoc.tutorvirtual.data.local.entity.IntegranteEntity
import cl.duoc.tutorvirtual.data.local.entity.TrabajoEntity
import cl.duoc.tutorvirtual.data.model.AccionHistorial
import cl.duoc.tutorvirtual.data.model.Asignatura
import cl.duoc.tutorvirtual.data.model.DocentesDemo
import cl.duoc.tutorvirtual.data.model.EntradaHistorial
import cl.duoc.tutorvirtual.data.model.EstadoCuaderno
import cl.duoc.tutorvirtual.data.model.Programa
import cl.duoc.tutorvirtual.data.model.ReglasTrabajo
import cl.duoc.tutorvirtual.data.model.Resultado
import cl.duoc.tutorvirtual.data.model.Rol
import cl.duoc.tutorvirtual.data.model.Trabajo
import cl.duoc.tutorvirtual.data.model.Usuario
import cl.duoc.tutorvirtual.utils.Seguridad
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

/** Operaciones sobre los cuadernos (Trabajos de Título por asignatura). */
interface TrabajoRepository {
    /** Cuadernos del usuario: los suyos si es estudiante, los asignados si es docente. */
    fun observarCuadernos(usuario: Usuario): Flow<List<Trabajo>>
    fun observarTrabajo(trabajoId: String): Flow<Trabajo?>
    fun observarHistorial(trabajoId: String): Flow<List<EntradaHistorial>>
    fun observarDocentes(): Flow<List<Usuario>>

    /** Crea los 3 cuadernos del estudiante (uno por asignatura) si aún no los tiene. */
    suspend fun asegurarCuadernos(estudiante: Usuario, programa: Programa)
    /** Devuelve la asignatura del cuaderno al que se unió. */
    suspend fun unirseConCodigo(estudiante: Usuario, codigo: String): Resultado<Asignatura>
    suspend fun editarTitulo(usuario: Usuario, trabajoId: String, titulo: String, definitivo: Boolean): Resultado<Unit>
    suspend fun elegirProfesorGuia(usuario: Usuario, trabajoId: String, docenteId: String): Resultado<Unit>
    suspend fun enviarAEvaluacion(usuario: Usuario, trabajoId: String): Resultado<Unit>
    suspend fun devolverParaCorregir(docente: Usuario, trabajoId: String): Resultado<Unit>
    suspend fun evaluar(docente: Usuario, trabajoId: String, nota: Double, comentario: String): Resultado<Unit>
}

class RoomTrabajoRepository(
    private val dao: TrabajoDao,
    private val documentoDao: DocumentoDao,
    private val usuarioDao: UsuarioDao
) : TrabajoRepository {

    override fun observarCuadernos(usuario: Usuario): Flow<List<Trabajo>> {
        val fuente = if (usuario.esDocente) dao.observarCuadernosDeDocente(usuario.id)
        else dao.observarCuadernosDeEstudiante(usuario.id)
        // Ordenados como se cursan: Anteproyecto, Título I, Título II.
        return fuente.map { lista -> lista.map { it.aModelo() }.sortedBy { it.asignatura.ordinal } }
    }

    override fun observarTrabajo(trabajoId: String): Flow<Trabajo?> =
        dao.observarTrabajo(trabajoId).map { it?.aModelo() }

    override fun observarHistorial(trabajoId: String): Flow<List<EntradaHistorial>> =
        documentoDao.observarHistorial(trabajoId).map { lista -> lista.map { it.aModelo() } }

    override fun observarDocentes(): Flow<List<Usuario>> =
        usuarioDao.observarDocentes().map { lista -> lista.map { it.aModelo() } }

    /** Evita crear cuadernos duplicados si se pide dos veces al mismo tiempo. */
    private val candado = Mutex()

    override suspend fun asegurarCuadernos(estudiante: Usuario, programa: Programa) = candado.withLock {
        if (!estudiante.esEstudiante) return@withLock
        Asignatura.entries.forEach { asignatura ->
            if (dao.cuadernoDeEstudiante(estudiante.id, asignatura.name) == null) {
                val ahora = System.currentTimeMillis()
                // El profesor de la asignatura queda asignado por defecto.
                val docente = usuarioDao.buscarPorCorreo(DocentesDemo.correoDocenteAsignatura(asignatura))
                val trabajo = TrabajoEntity(
                    id = UUID.randomUUID().toString(),
                    titulo = asignatura.nombrePorDefecto,
                    tituloDefinitivo = false,
                    programa = programa.name,
                    asignatura = asignatura.name,
                    codigoInvitacion = codigoUnico(),
                    docenteAsignaturaId = docente?.id,
                    profesorGuiaId = null,
                    estado = EstadoCuaderno.EN_DESARROLLO.name,
                    nota = null,
                    comentarioEvaluacion = null,
                    evaluadoEn = null,
                    creadoPor = estudiante.id,
                    creadoEn = ahora,
                    actualizadoEn = ahora
                )
                dao.crearConCreador(trabajo, IntegranteEntity(trabajo.id, estudiante.id, ahora))
                registrar(trabajo.id, estudiante.id, AccionHistorial.CREO_TRABAJO, asignatura.titulo)
            }
        }
    }

    override suspend fun unirseConCodigo(estudiante: Usuario, codigo: String): Resultado<Asignatura> {
        if (!estudiante.esEstudiante) {
            return Resultado.Error("Los docentes no se unen con código: los asigna la asignatura o el grupo.")
        }
        val destino = dao.buscarPorCodigo(codigo.trim().uppercase())
            ?: return Resultado.Error("No existe un cuaderno con ese código.")
        val asignatura = Asignatura.valueOf(destino.asignatura)

        if (dao.esIntegrante(destino.id, estudiante.id) > 0) {
            return Resultado.Error("Ya eres integrante de este cuaderno.")
        }
        if (destino.estado == EstadoCuaderno.EVALUADO.name) {
            return Resultado.Error("Ese cuaderno ya fue evaluado; no admite nuevos integrantes.")
        }
        if (dao.contarEstudiantes(destino.id) >= ReglasTrabajo.MAX_ESTUDIANTES) {
            return Resultado.Error("El cuaderno ya tiene ${ReglasTrabajo.MAX_ESTUDIANTES} estudiantes.")
        }
        // Regla: un cuaderno por asignatura. Si el propio está vacío, se reemplaza por el del grupo.
        val propio = dao.cuadernoDeEstudiante(estudiante.id, destino.asignatura)
        if (propio != null) {
            val tieneAvance = documentoDao.ultimoNumeroVersion(propio.id) > 0 || dao.contarEstudiantes(propio.id) > 1
            if (tieneAvance) {
                return Resultado.Error(
                    "Ya tienes avances en tu cuaderno de ${asignatura.titulo}. Pide a tu compañero que se una con tu código."
                )
            }
        }
        val ahora = System.currentTimeMillis()
        dao.cambiarDeCuaderno(propio?.id, IntegranteEntity(destino.id, estudiante.id, ahora))
        dao.marcarActualizado(destino.id, ahora)
        registrar(destino.id, estudiante.id, AccionHistorial.SE_UNIO, "como estudiante")
        return Resultado.Exito(asignatura)
    }

    override suspend fun editarTitulo(usuario: Usuario, trabajoId: String, titulo: String, definitivo: Boolean): Resultado<Unit> {
        estudianteQueEdita(usuario, trabajoId)?.let { return Resultado.Error(it) }
        val nuevo = titulo.trim()
        dao.actualizarTitulo(trabajoId, nuevo, definitivo, System.currentTimeMillis())
        val tipo = if (definitivo) "nombre final" else "nombre provisorio"
        registrar(trabajoId, usuario.id, AccionHistorial.CAMBIO_NOMBRE, "a «$nuevo» ($tipo)")
        return Resultado.Exito(Unit)
    }

    override suspend fun elegirProfesorGuia(usuario: Usuario, trabajoId: String, docenteId: String): Resultado<Unit> {
        estudianteQueEdita(usuario, trabajoId)?.let { return Resultado.Error(it) }
        val trabajo = dao.buscarPorId(trabajoId) ?: return Resultado.Error("El cuaderno ya no existe.")
        if (!Asignatura.valueOf(trabajo.asignatura).tieneProfesorGuia) {
            return Resultado.Error("En esta asignatura no se elige profesor guía.")
        }
        val docente = usuarioDao.buscarPorId(docenteId)
        if (docente == null || docente.rol != Rol.DOCENTE.name) return Resultado.Error("Elige un docente de la lista.")
        dao.actualizarProfesorGuia(trabajoId, docenteId, System.currentTimeMillis())
        registrar(trabajoId, usuario.id, AccionHistorial.ELIGIO_GUIA, docente.nombre)
        return Resultado.Exito(Unit)
    }

    override suspend fun enviarAEvaluacion(usuario: Usuario, trabajoId: String): Resultado<Unit> {
        estudianteQueEdita(usuario, trabajoId)?.let { return Resultado.Error(it) }
        val trabajo = dao.buscarPorId(trabajoId) ?: return Resultado.Error("El cuaderno ya no existe.")
        if (documentoDao.ultimoNumeroVersion(trabajoId) == 0) {
            return Resultado.Error("Adjunta al menos una versión del documento antes de enviar.")
        }
        if (Asignatura.valueOf(trabajo.asignatura).tieneProfesorGuia && trabajo.profesorGuiaId == null) {
            return Resultado.Error("Elige un profesor guía antes de enviar a evaluación.")
        }
        dao.actualizarEstado(trabajoId, EstadoCuaderno.ENVIADO.name, System.currentTimeMillis())
        registrar(trabajoId, usuario.id, AccionHistorial.ENVIO, "Versión ${documentoDao.ultimoNumeroVersion(trabajoId)}")
        return Resultado.Exito(Unit)
    }

    override suspend fun devolverParaCorregir(docente: Usuario, trabajoId: String): Resultado<Unit> {
        evaluadorDelCuaderno(docente, trabajoId)?.let { return Resultado.Error(it) }
        dao.actualizarEstado(trabajoId, EstadoCuaderno.EN_DESARROLLO.name, System.currentTimeMillis())
        registrar(trabajoId, docente.id, AccionHistorial.DEVOLVIO, "Revisar las observaciones")
        return Resultado.Exito(Unit)
    }

    override suspend fun evaluar(docente: Usuario, trabajoId: String, nota: Double, comentario: String): Resultado<Unit> {
        evaluadorDelCuaderno(docente, trabajoId)?.let { return Resultado.Error(it) }
        if (nota < 1.0 || nota > 7.0) return Resultado.Error("La nota debe estar entre 1,0 y 7,0.")
        dao.registrarEvaluacion(trabajoId, EstadoCuaderno.EVALUADO.name, nota, comentario.trim(), System.currentTimeMillis())
        registrar(trabajoId, docente.id, AccionHistorial.EVALUO, "Nota ${"%.1f".format(nota).replace('.', ',')}")
        return Resultado.Exito(Unit)
    }

    // ---------- Reglas comunes ----------

    /** Regla: solo los estudiantes del cuaderno editan, y solo mientras está en desarrollo. */
    private suspend fun estudianteQueEdita(usuario: Usuario, trabajoId: String): String? {
        val trabajo = dao.buscarPorId(trabajoId) ?: return "El cuaderno ya no existe."
        return when {
            !usuario.esEstudiante || dao.esIntegrante(trabajoId, usuario.id) == 0 -> "No tienes permiso para editar este cuaderno."
            trabajo.estado != EstadoCuaderno.EN_DESARROLLO.name -> "El cuaderno está enviado o evaluado; ya no se puede modificar."
            else -> null
        }
    }

    /** Regla: evalúa el profesor guía (Título I y II) o el profesor de la asignatura (Anteproyecto). */
    private suspend fun evaluadorDelCuaderno(docente: Usuario, trabajoId: String): String? {
        val trabajo = dao.buscarPorId(trabajoId) ?: return "El cuaderno ya no existe."
        val evaluadorId = if (Asignatura.valueOf(trabajo.asignatura).tieneProfesorGuia) trabajo.profesorGuiaId
        else trabajo.docenteAsignaturaId
        return when {
            docente.id != evaluadorId -> "Solo el docente evaluador de este cuaderno puede hacerlo."
            trabajo.estado != EstadoCuaderno.ENVIADO.name -> "El cuaderno no está enviado a evaluación."
            else -> null
        }
    }

    private suspend fun registrar(trabajoId: String, usuarioId: String, accion: AccionHistorial, detalle: String) {
        documentoDao.insertarHistorial(
            HistorialEntity(UUID.randomUUID().toString(), trabajoId, usuarioId, accion.name, detalle, System.currentTimeMillis())
        )
    }

    /** Genera códigos hasta encontrar uno que no esté usado. */
    private suspend fun codigoUnico(): String {
        var codigo: String
        do {
            codigo = Seguridad.generarCodigoInvitacion()
        } while (dao.contarCodigo(codigo) > 0)
        return codigo
    }
}
