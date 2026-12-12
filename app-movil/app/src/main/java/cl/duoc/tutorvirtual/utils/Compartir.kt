package cl.duoc.tutorvirtual.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import cl.duoc.tutorvirtual.data.model.Trabajo
import cl.duoc.tutorvirtual.data.model.VersionDocumento
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Acciones que usan otras apps del teléfono (recurso nativo: compartir y abrir archivos). */
object Compartir {

    /** Abre el menú de Android para enviar el código por WhatsApp, correo, etc. */
    fun codigoInvitacion(context: Context, trabajo: Trabajo) {
        val mensaje = """
            Te invito a unirte a nuestro cuaderno «${trabajo.titulo}» (${trabajo.asignatura.titulo}) en Tutor ESUCAR.
            Abre la app, entra a Asignaturas, elige tu programa y en "¿Trabajas en grupo?" ingresa el código: ${trabajo.codigoInvitacion}
        """.trimIndent()
        val envio = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Código de cuaderno ${trabajo.codigoInvitacion}")
            putExtra(Intent.EXTRA_TEXT, mensaje)
        }
        context.startActivity(Intent.createChooser(envio, "Compartir código"))
    }

    /**
     * Abre una versión con la app de PDF o Word que tenga el teléfono (solo lectura).
     * Devuelve un mensaje de error o null si se pudo abrir.
     */
    fun abrirDocumento(context: Context, version: VersionDocumento): String? {
        val archivo = File(version.rutaLocal)
        if (!archivo.exists()) return "El archivo de esta versión no está en este teléfono."
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", archivo)
        val ver = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, version.tipoMime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return try {
            context.startActivity(ver)
            null
        } catch (e: ActivityNotFoundException) {
            "No hay una app para abrir este tipo de archivo. Instala un lector de PDF o Word."
        }
    }
}

/** Formatos de fecha y tamaño para mostrar en pantalla. */
object Formato {
    private val fechaHora = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-CL"))

    fun fecha(milisegundos: Long): String = fechaHora.format(Date(milisegundos))

    fun tamano(bytes: Long): String = when {
        bytes >= 1024 * 1024 -> String.format(Locale.forLanguageTag("es-CL"), "%.1f MB", bytes / (1024.0 * 1024.0))
        bytes >= 1024 -> "${bytes / 1024} KB"
        else -> "$bytes B"
    }
}
