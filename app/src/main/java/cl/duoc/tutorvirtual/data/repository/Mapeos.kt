package cl.duoc.tutorvirtual.data.repository

import cl.duoc.tutorvirtual.data.local.entity.HistorialConAutor
import cl.duoc.tutorvirtual.data.local.entity.ObservacionConAutor
import cl.duoc.tutorvirtual.data.local.entity.TrabajoConIntegrantes
import cl.duoc.tutorvirtual.data.local.entity.UsuarioEntity
import cl.duoc.tutorvirtual.data.local.entity.VersionConAutor
import cl.duoc.tutorvirtual.data.model.AccionHistorial
import cl.duoc.tutorvirtual.data.model.Asignatura
import cl.duoc.tutorvirtual.data.model.EntradaHistorial
import cl.duoc.tutorvirtual.data.model.EstadoCuaderno
import cl.duoc.tutorvirtual.data.model.Observacion
import cl.duoc.tutorvirtual.data.model.Programa
import cl.duoc.tutorvirtual.data.model.Rol
import cl.duoc.tutorvirtual.data.model.TipoObservacion
import cl.duoc.tutorvirtual.data.model.Trabajo
import cl.duoc.tutorvirtual.data.model.Usuario
import cl.duoc.tutorvirtual.data.model.VersionDocumento

/*
 * Conversión entre las tablas de Room (Entity) y los modelos que usan las pantallas.
 * Así la interfaz no depende de cómo se guardan los datos.
 */

fun UsuarioEntity.aModelo() = Usuario(
    id = id,
    nombre = nombre,
    correo = correo,
    rol = Rol.valueOf(rol),
    grado = grado
)

fun TrabajoConIntegrantes.aModelo() = Trabajo(
    id = trabajo.id,
    titulo = trabajo.titulo,
    tituloDefinitivo = trabajo.tituloDefinitivo,
    programa = Programa.valueOf(trabajo.programa),
    asignatura = Asignatura.valueOf(trabajo.asignatura),
    codigoInvitacion = trabajo.codigoInvitacion,
    estudiantes = estudiantes.map { it.aModelo() }.sortedBy { it.nombre },
    docenteAsignatura = docenteAsignatura?.aModelo(),
    profesorGuia = profesorGuia?.aModelo(),
    estado = EstadoCuaderno.valueOf(trabajo.estado),
    nota = trabajo.nota,
    comentarioEvaluacion = trabajo.comentarioEvaluacion,
    evaluadoEn = trabajo.evaluadoEn
)

fun VersionConAutor.aModelo() = VersionDocumento(
    id = version.id,
    numero = version.numero,
    nombreArchivo = version.nombreArchivo,
    rutaLocal = version.rutaLocal,
    tipoMime = version.tipoMime,
    tamanoBytes = version.tamanoBytes,
    nota = version.nota,
    autorNombre = autorNombre,
    subidaEn = version.subidoEn
)

fun ObservacionConAutor.aModelo() = Observacion(
    id = observacion.id,
    apartadoId = observacion.apartadoId,
    versionNumero = observacion.versionNumero,
    tipo = TipoObservacion.valueOf(observacion.tipo),
    pagina = observacion.pagina,
    parrafo = observacion.parrafo,
    referencia = observacion.referencia,
    texto = observacion.texto,
    autorNombre = autorNombre,
    creadaEn = observacion.creadaEn,
    corregida = observacion.corregida
)

fun HistorialConAutor.aModelo() = EntradaHistorial(
    id = entrada.id,
    accion = AccionHistorial.valueOf(entrada.accion),
    detalle = entrada.detalle,
    autorNombre = autorNombre,
    fecha = entrada.fecha
)
