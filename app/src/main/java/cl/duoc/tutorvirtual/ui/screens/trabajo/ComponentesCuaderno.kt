package cl.duoc.tutorvirtual.ui.screens.trabajo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.tutorvirtual.data.model.EstadoCuaderno
import cl.duoc.tutorvirtual.data.model.ReglasTrabajo
import cl.duoc.tutorvirtual.data.model.TipoObservacion
import cl.duoc.tutorvirtual.ui.theme.CarabinerosVerde
import cl.duoc.tutorvirtual.ui.theme.CarabinerosVerdeClaro
import cl.duoc.tutorvirtual.ui.theme.EsucarDorado
import cl.duoc.tutorvirtual.ui.theme.TarjetaBlanca

/** Tarjeta blanca con título verde, usada por todas las secciones del cuaderno. */
@Composable
internal fun Seccion(titulo: String, contenido: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = TarjetaBlanca),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CarabinerosVerde)
            contenido()
        }
    }
}

/** Etiqueta pequeña con color de fondo. */
@Composable
internal fun Etiqueta(texto: String, fondo: Color, colorTexto: Color) {
    Text(
        texto,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = colorTexto,
        modifier = Modifier
            .background(fondo, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
internal fun EtiquetaEstado(estado: EstadoCuaderno) = when (estado) {
    EstadoCuaderno.EN_DESARROLLO -> Etiqueta(estado.etiqueta, CarabinerosVerdeClaro, CarabinerosVerde)
    EstadoCuaderno.ENVIADO -> Etiqueta(estado.etiqueta, EsucarDorado.copy(alpha = 0.25f), MaterialTheme.colorScheme.onSurface)
    EstadoCuaderno.EVALUADO -> Etiqueta(estado.etiqueta, CarabinerosVerde, TarjetaBlanca)
}

@Composable
internal fun EtiquetaTipo(tipo: TipoObservacion, corregida: Boolean) = when {
    tipo.esPositiva -> Etiqueta(tipo.etiqueta, CarabinerosVerdeClaro, CarabinerosVerde)
    corregida -> Etiqueta("${tipo.etiqueta} · corregida", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
    else -> Etiqueta(tipo.etiqueta, MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer)
}

/** Nota con una coma decimal (5,5) y si aprueba o no. */
internal fun notaTexto(nota: Double): String = String.format(java.util.Locale.forLanguageTag("es-CL"), "%.1f", nota)

@Composable
internal fun ResumenNota(nota: Double) {
    val aprobado = nota >= ReglasTrabajo.NOTA_APROBACION
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Nota ${notaTexto(nota)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CarabinerosVerde)
        Text(
            if (aprobado) "Aprobado" else "Reprobado",
            style = MaterialTheme.typography.bodyMedium,
            color = if (aprobado) CarabinerosVerde else MaterialTheme.colorScheme.error
        )
    }
}
