package cl.duoc.tutorvirtual.data.repository

import android.net.Uri
import cl.duoc.tutorvirtual.data.local.ArchivoStorage
import cl.duoc.tutorvirtual.data.local.InfoArchivo
import cl.duoc.tutorvirtual.data.local.dao.DocumentoDao
import cl.duoc.tutorvirtual.data.local.dao.TrabajoDao
import cl.duoc.tutorvirtual.data.local.entity.HistorialEntity
import cl.duoc.tutorvirtual.data.local.entity.ObservacionEntity
import cl.duoc.tutorvirtual.data.local.entity.VersionEntity
import cl.duoc.tutorvirtual.data.model.AccionHistorial
import cl.duoc.tutorvirtual.data.model.Asignatura
import cl.duoc.tutorvirtual.data.model.EstadoCuaderno
import cl.duoc.tutorvirtual.data.model.NuevaObservacion
import cl.duoc.tutorvirtual.data.model.Observacion
import cl.duoc.tutorvirtual.data.model.Resultado
import cl.duoc.tutorvirtual.data.model.Usuario
import cl.duoc.tutorvirtual.data.model.VersionDocumento
import cl.duoc.tutorvirtual.data.contenido.ContenidoAcademico
import cl.duoc.tutorvirtual.utils.Validadores
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

/** Versiones del documento del cuaderno y observaciones del profesor. */
interface DocumentoRepository {
    fun observarVersiones(trabajoId: String): Flow<List<VersionDocumento>>
    fun observarObservaciones(trabajoId: String): Flow<List<Observacion>>
    suspend fun leerInfo(archivo: Uri): InfoArchivo?
    suspend fun agregarVersion(usuario: Usuario, trabajoId: String, archivo: Uri, nota: String): Resultado<Int>
    suspend fun agregarObservacion(docente: Usuario, trabajoId: String, datos: NuevaObservacion): Resultado<Unit>
    suspend fun marcarCorregida(estudiante: Usuario, observacionId: String): Resultado<Unit>
}

class RoomDocumentoRepository(
    private val dao: DocumentoDao,
    private val trabajoDao: TrabajoDao,
    private val archivos: ArchivoStorage
) : DocumentoRepository {

    override fun observarVersiones(trabajoId: String): Flow<List<VersionDocumento>> =
        dao.observarVersiones(trabajoId).map { lista -> lista.map { it.aModelo() } }

    override fun observarObservaciones(trabajoId: String): Flow<List<Observacion>> =
        dao.observarObservaciones(trabajoId).map { lista -> lista.map { it.aModelo() } }

    override suspend fun leerInfo(archivo: Uri): InfoArchivo? = archivos.leerInfo(archivo)

    override suspend fun agregarVersion(usuario: Usuario, trabajoId: String, archivo: Uri, nota: String): Resultado<Int> {
        val trabajo = trabajoDao.buscarPorId(trabajoId) ?: return Resultado.Error("El cuaderno ya no existe.")
        // Regla: solo estudiantes del cuaderno, y solo mientras está en desarrollo.
        if (!usuario.esEstudiante || trabajoDao.esIntegrante(trabajoId, usuario.id) == 0) {
            return Resultado.Error("Solo los estudiantes del cuaderno pueden adjuntar versiones.")
        }
        if (trabajo.estado != EstadoCuaderno.EN_DESARROLLO.name) {
            return Resultado.Error("El cuaderno está enviado o evaluado; ya no admite versiones.")
        }
        val info = archivos.leerInfo(archivo) ?: return Resultado.Error("No se pudo leer el archivo elegido.")
        Validadores.archivoDocumento(info.tipoMime, info.tamanoBytes)?.let { return Resultado.Error(it) }

        val versionId = UUID.randomUUID().toString()
        val ruta = try {
            archivos.guardar(archivo, trabajoId, versionId, info.nombre)
        } catch (e: Exception) {
            return Resultado.Error("No se pudo guardar el archivo: ${e.message}")
        }
        val ahora = System.currentTimeMillis()
        val numero = dao.ultimoNumeroVersion(trabajoId) + 1
        dao.insertarVersion(
            VersionEntity(versionId, trabajoId, numero, info.nombre, ruta, info.tipoMime, info.tamanoBytes, nota.trim(), usuario.id, ahora)
        )
        trabajoDao.marcarActualizado(trabajoId, ahora)
        registrar(trabajoId, usuario.id, AccionHistorial.SUBIO_VERSION, "Versión $numero · ${info.nombre}")
        return Resultado.Exito(numero)
    }

    override suspend fun agregarObservacion(docente: Usuario, trabajoId: String, datos: NuevaObservacion): Resultado<Unit> {
        val trabajo = trabajoDao.buscarPorId(trabajoId) ?: return Resultado.Error("El cuaderno ya no existe.")
        // Regla: observan el profesor de la asignatura y el profesor guía, mientras no esté evaluado.
        val asignado = docente.id == trabajo.docenteAsignaturaId || docente.id == trabajo.profesorGuiaId
        if (!docente.esDocente || !asignado) return Resultado.Error("Solo los docentes asignados pueden observar.")
        if (trabajo.estado == EstadoCuaderno.EVALUADO.name) return Resultado.Error("El cuaderno ya fue evaluado.")
        val version = dao.ultimoNumeroVersion(trabajoId)
        if (version == 0) return Resultado.Error("Aún no hay un documento adjunto para observar.")
        Validadores.textoObservacion(datos.texto)?.let { return Resultado.Error(it) }

        val apartado = ContenidoAcademico.buscar(Asignatura.valueOf(trabajo.asignatura), datos.apartadoId)
        dao.insertarObservacion(
            ObservacionEntity(
                id = UUID.randomUUID().toString(),
                trabajoId = trabajoId,
                apartadoId = datos.apartadoId,
                versionNumero = version,
                tipo = datos.tipo.name,
                pagina = datos.pagina,
                parrafo = datos.parrafo,
                referencia = datos.referencia.trim(),
                texto = datos.texto.trim(),
                autorId = docente.id,
                creadaEn = System.currentTimeMillis(),
                corregida = datos.tipo.esPositiva // una observación positiva no requiere corrección
            )
        )
        registrar(trabajoId, docente.id, AccionHistorial.OBSERVO, "${apartado?.titulo ?: "Apartado"} · ${datos.tipo.etiqueta}")
        return Resultado.Exito(Unit)
    }

    override suspend fun marcarCorregida(estudiante: Usuario, observacionId: String): Resultado<Unit> {
        val obs = dao.buscarObservacion(observacionId) ?: return Resultado.Error("La observación ya no existe.")
        val trabajo = trabajoDao.buscarPorId(obs.trabajoId) ?: return Resultado.Error("El cuaderno ya no existe.")
        if (!estudiante.esEstudiante || trabajoDao.esIntegrante(obs.trabajoId, estudiante.id) == 0) {
            return Resultado.Error("Solo los estudiantes del cuaderno pueden marcarla.")
        }
        if (trabajo.estado != EstadoCuaderno.EN_DESARROLLO.name) {
            return Resultado.Error("El cuaderno está enviado o evaluado.")
        }
        dao.marcarCorregida(observacionId)
        registrar(obs.trabajoId, estudiante.id, AccionHistorial.CORRIGIO, obs.texto.take(60))
        return Resultado.Exito(Unit)
    }

    private suspend fun registrar(trabajoId: String, usuarioId: String, accion: AccionHistorial, detalle: String) {
        dao.insertarHistorial(
            HistorialEntity(UUID.randomUUID().toString(), trabajoId, usuarioId, accion.name, detalle, System.currentTimeMillis())
        )
    }
}
