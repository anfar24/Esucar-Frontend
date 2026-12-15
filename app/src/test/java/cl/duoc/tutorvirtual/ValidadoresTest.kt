package cl.duoc.tutorvirtual

import cl.duoc.tutorvirtual.data.model.Asignatura
import cl.duoc.tutorvirtual.data.model.Trabajo
import cl.duoc.tutorvirtual.data.model.TipoObservacion
import cl.duoc.tutorvirtual.data.model.Observacion
import cl.duoc.tutorvirtual.data.model.EstadoCuaderno
import cl.duoc.tutorvirtual.data.model.Permisos
import cl.duoc.tutorvirtual.data.model.Programa
import cl.duoc.tutorvirtual.data.model.Rol
import cl.duoc.tutorvirtual.data.model.TiposDocumento
import cl.duoc.tutorvirtual.data.model.Usuario
import cl.duoc.tutorvirtual.utils.Seguridad
import cl.duoc.tutorvirtual.utils.Validadores
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadoresTest {

    @Test fun nombreValidoYErrores() {
        assertNull(Validadores.nombre("Ana Farmer"))
        assertNull(Validadores.nombre("José Núñez"))
        assertNotNull(Validadores.nombre(""))
        assertNotNull(Validadores.nombre("Ana"))          // falta apellido
        assertNotNull(Validadores.nombre("Ana Farmer 2")) // números no
    }

    @Test fun correo() {
        assertNull(Validadores.correo("ana@esucar.cl"))
        assertNotNull(Validadores.correo("ana@esucar"))
        assertNotNull(Validadores.correo("ana.esucar.cl"))
    }

    @Test fun gradoSoloObligatorioParaEstudiantes() {
        assertNull(Validadores.grado(Rol.DOCENTE, null))
        assertNotNull(Validadores.grado(Rol.ESTUDIANTE, null))
        assertNull(Validadores.grado(Rol.ESTUDIANTE, "Cabo"))
        assertNotNull(Validadores.grado(Rol.ESTUDIANTE, "Coronel"))
    }

    @Test fun contrasenaNuevaExigeLargoMayusculaYNumero() {
        assertNull(Validadores.contrasenaNueva("Esucar2026"))
        assertNotNull(Validadores.contrasenaNueva("Esu2026"))     // corta
        assertNotNull(Validadores.contrasenaNueva("esucar2026"))  // sin mayúscula
        assertNotNull(Validadores.contrasenaNueva("EsucarESUCAR")) // sin número
    }

    @Test fun confirmacionDebeCoincidir() {
        assertNull(Validadores.confirmacion("Esucar2026", "Esucar2026"))
        assertNotNull(Validadores.confirmacion("Esucar2026", "Esucar2025"))
    }

    @Test fun tituloProgramaYAsignaturaDelTrabajo() {
        assertNull(Validadores.tituloTrabajo("Accidentes de tránsito y alcohol en Antofagasta"))
        assertNotNull(Validadores.tituloTrabajo("Corto"))
        assertNotNull(Validadores.tituloTrabajo("x".repeat(151)))
        assertNotNull(Validadores.programa(null))
        assertNull(Validadores.programa(Programa.PERFECCIONAMIENTO))
        assertNotNull(Validadores.asignatura(null))
        assertNull(Validadores.asignatura(Asignatura.TRABAJO_TITULO_I))
    }

    @Test fun codigoInvitacionAceptaMinusculasYEspacios() {
        assertNull(Validadores.codigoInvitacion("ESU-4F7K"))
        assertNull(Validadores.codigoInvitacion(" esu-4f7k "))
        assertNotNull(Validadores.codigoInvitacion("ESU-4F7"))
        assertNotNull(Validadores.codigoInvitacion("ABC-4F7K"))
    }

    @Test fun codigoGeneradoCumpleElFormato() {
        repeat(50) {
            assertNull(Validadores.codigoInvitacion(Seguridad.generarCodigoInvitacion()))
        }
    }

    @Test fun hashDeContrasenaUsaSal() {
        val sal = Seguridad.generarSal()
        val hash = Seguridad.hashContrasena("Esucar2026", sal)
        assertTrue(Seguridad.contrasenaCorrecta("Esucar2026", sal, hash))
        assertTrue(!Seguridad.contrasenaCorrecta("Esucar2025", sal, hash))
        // La misma contraseña con otra sal produce otro hash.
        assertNotEquals(hash, Seguridad.hashContrasena("Esucar2026", Seguridad.generarSal()))
        assertEquals(64, hash.length) // SHA-256 en hexadecimal
    }

    @Test fun documentoSoloWordOPdfHasta20MB() {
        assertNull(Validadores.archivoDocumento(TiposDocumento.PDF, 1_000_000))
        assertNull(Validadores.archivoDocumento(TiposDocumento.DOCX, 1_000_000))
        assertNotNull(Validadores.archivoDocumento("image/png", 1_000))
        assertNotNull(Validadores.archivoDocumento(TiposDocumento.PDF, TiposDocumento.TAMANO_MAXIMO_BYTES + 1))
    }

    @Test fun notaDeVersionYObservacion() {
        assertNull(Validadores.notaVersion(""))
        assertNotNull(Validadores.notaVersion("x".repeat(201)))
        assertNull(Validadores.textoObservacion("Falta citar al autor de esta definición."))
        assertNotNull(Validadores.textoObservacion("mal"))
        assertNotNull(Validadores.tipoObservacion(null))
        assertNull(Validadores.tipoObservacion(TipoObservacion.REDACCION))
    }

    @Test fun paginaYParrafoSonOpcionalesPeroNumericos() {
        assertNull(Validadores.pagina(""))
        assertNull(Validadores.pagina("12"))
        assertNotNull(Validadores.pagina("0"))
        assertNotNull(Validadores.pagina("doce"))
        assertNull(Validadores.parrafo("2"))
        assertNotNull(Validadores.parrafo("150"))
    }

    @Test fun notaEnEscalaChilena() {
        assertNull(Validadores.nota("5,5"))
        assertNull(Validadores.nota("7"))
        assertNull(Validadores.nota("1.0"))
        assertNotNull(Validadores.nota(""))
        assertNotNull(Validadores.nota("7,5"))
        assertNotNull(Validadores.nota("0,9"))
        assertNotNull(Validadores.nota("5,55"))
        assertEquals(5.5, Validadores.notaComoNumero("5,5"), 0.0)
    }

    @Test fun ubicacionDeLaObservacion() {
        val obs = Observacion("o", "ap", 1, TipoObservacion.REDACCION, 12, 2, "frase 3", "Mal redactada", "Profesor 1", 0L, false)
        assertEquals("Pág. 12 · párrafo 2 · frase 3", obs.ubicacion)
        assertEquals("Observación general", obs.copy(pagina = null, parrafo = null, referencia = "").ubicacion)
    }

    private val estudiante = Usuario("e", "Ana Farmer", "ana@esucar.cl", Rol.ESTUDIANTE, "Cabo")
    private val docenteRamo = Usuario("d1", "Profesor 1", "profesor1@esucar.cl", Rol.DOCENTE, null)
    private val guia = Usuario("d2", "Profesor 2", "profesor2@esucar.cl", Rol.DOCENTE, null)

    private fun cuaderno(asignatura: Asignatura, estado: EstadoCuaderno) = Trabajo(
        "t", "Tema", false, Programa.PERFECCIONAMIENTO, asignatura, "ESU-AAAA",
        listOf(estudiante), docenteRamo, if (asignatura.tieneProfesorGuia) guia else null,
        estado, null, null, null
    )

    @Test fun estudianteEditaSoloEnDesarrolloYDocenteNuncaEdita() {
        val enDesarrollo = cuaderno(Asignatura.TRABAJO_TITULO_I, EstadoCuaderno.EN_DESARROLLO)
        assertTrue(Permisos.puedeEditar(estudiante, enDesarrollo))
        assertTrue(!Permisos.puedeEditar(guia, enDesarrollo))
        assertTrue(!Permisos.puedeEditar(estudiante, enDesarrollo.copy(estado = EstadoCuaderno.ENVIADO)))
        assertTrue(Permisos.puedeObservar(guia, enDesarrollo))
        assertTrue(Permisos.puedeObservar(docenteRamo, enDesarrollo))
        assertTrue(!Permisos.puedeObservar(estudiante, enDesarrollo))
        assertTrue(!Permisos.puedeObservar(guia, enDesarrollo.copy(estado = EstadoCuaderno.EVALUADO)))
    }

    @Test fun evaluaElGuiaEnTituloYElProfesorDelRamoEnAnteproyecto() {
        val titulo = cuaderno(Asignatura.TRABAJO_TITULO_II, EstadoCuaderno.ENVIADO)
        assertTrue(Permisos.puedeEvaluar(guia, titulo))
        assertTrue(!Permisos.puedeEvaluar(docenteRamo, titulo))
        val ante = cuaderno(Asignatura.TRABAJO_ANTEPROYECTO, EstadoCuaderno.ENVIADO)
        assertTrue(Permisos.puedeEvaluar(docenteRamo, ante))
        assertTrue(!Permisos.puedeEvaluar(docenteRamo, ante.copy(estado = EstadoCuaderno.EN_DESARROLLO)))
        assertEquals("Profesor guía", titulo.funcionDe(guia))
        assertEquals("Profesor de la asignatura", titulo.funcionDe(docenteRamo))
    }
}
