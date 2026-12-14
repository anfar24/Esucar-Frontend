package cl.duoc.tutorvirtual.data.repository

import cl.duoc.tutorvirtual.data.local.dao.CitaDao
import cl.duoc.tutorvirtual.data.local.entity.CitaEntity
import cl.duoc.tutorvirtual.data.model.Resultado
import cl.duoc.tutorvirtual.data.remote.CrossrefAutor
import cl.duoc.tutorvirtual.data.remote.CrossrefService
import cl.duoc.tutorvirtual.data.remote.CrossrefTrabajo
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException

class CitaRepository(
    private val api: CrossrefService,
    private val dao: CitaDao
) {

    suspend fun buscarCita(doi: String): Resultado<String> {
        val limpio = limpiarDoi(doi)
        if (!limpio.startsWith("10.")) {
            return Resultado.Error("El DOI debe empezar con 10.")
        }
        return try {
            val respuesta = api.buscarPorDoi(limpio)
            Resultado.Exito(formatearApa(respuesta.message))
        } catch (e: HttpException) {
            if (e.code() == 404) {
                Resultado.Error("No se encontro un articulo con ese DOI")
            } else {
                Resultado.Error("Error del servicio de citas, codigo ${e.code()}")
            }
        } catch (e: IOException) {
            Resultado.Error("No se pudo conectar con el servicio de citas")
        }
    }

    fun observarCitas(usuarioId: String): Flow<List<CitaEntity>> = dao.observarDeUsuario(usuarioId)

    suspend fun guardar(usuarioId: String, texto: String) {
        dao.insertar(CitaEntity(usuarioId = usuarioId, texto = texto, creadaEn = System.currentTimeMillis()))
    }

    suspend fun eliminar(id: Long) {
        dao.eliminar(id)
    }

    companion object {

        fun limpiarDoi(texto: String): String =
            texto.trim()
                .removePrefix("https://doi.org/")
                .removePrefix("http://doi.org/")
                .removePrefix("doi:")
                .trim()

        fun formatearAutor(autor: CrossrefAutor): String {
            val apellido = autor.family ?: ""
            val iniciales = (autor.given ?: "")
                .split(" ", "-")
                .filter { it.isNotBlank() }
                .joinToString(" ") { "${it.first().uppercaseChar()}." }
            return if (iniciales.isEmpty()) apellido else "$apellido, $iniciales"
        }

        fun formatearAutores(autores: List<CrossrefAutor>): String {
            val nombres = autores.map { formatearAutor(it) }
            return when (nombres.size) {
                0 -> ""
                1 -> nombres[0]
                else -> nombres.dropLast(1).joinToString(", ") + ", & " + nombres.last()
            }
        }

        fun formatearApa(trabajo: CrossrefTrabajo): String {
            val autores = formatearAutores(trabajo.author ?: emptyList())
            val anio = trabajo.issued?.partes?.firstOrNull()?.firstOrNull()?.toString() ?: "s.f."
            val titulo = trabajo.title?.firstOrNull() ?: "Sin titulo"
            val revista = trabajo.revista?.firstOrNull()

            val texto = StringBuilder()
            if (autores.isNotEmpty()) texto.append("$autores ")
            texto.append("($anio). $titulo.")
            if (revista != null) {
                texto.append(" $revista")
                if (trabajo.volume != null) texto.append(", ${trabajo.volume}")
                if (trabajo.issue != null) texto.append("(${trabajo.issue})")
                if (trabajo.page != null) texto.append(", ${trabajo.page}")
                texto.append(".")
            }
            if (trabajo.doi != null) texto.append(" https://doi.org/${trabajo.doi}")
            return texto.toString()
        }
    }
}
