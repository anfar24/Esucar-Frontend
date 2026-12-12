package cl.duoc.tutorvirtual.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import cl.duoc.tutorvirtual.R
import cl.duoc.tutorvirtual.ui.theme.CarabinerosVerde
import cl.duoc.tutorvirtual.ui.theme.CarabinerosVerdeClaro
import kotlin.math.roundToInt

/**
 * Campo de texto con retroalimentación visual de error:
 * borde rojo, ícono de error, mensaje animado debajo y una pequeña sacudida.
 */
@Composable
fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    error: String?,
    modifier: Modifier = Modifier,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    esContrasena: Boolean = false,
    ayuda: String? = null
) {
    var mostrarContrasena by rememberSaveable { mutableStateOf(false) }

    // Animación de sacudida cada vez que aparece un error nuevo.
    val desplazamiento = remember { Animatable(0f) }
    LaunchedEffect(error) {
        if (error != null) {
            for (x in listOf(10f, -10f, 6f, -6f, 0f)) desplazamiento.animateTo(x, tween(45))
        }
    }

    // Texto de ayuda bajo el campo, solo cuando no hay error.
    val textoAyuda: (@Composable () -> Unit)? =
        if (error == null && ayuda != null) { { Text(ayuda) } } else null

    Column(modifier.fillMaxWidth().offset { IntOffset(desplazamiento.value.roundToInt(), 0) }) {
        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            label = { Text(etiqueta) },
            isError = error != null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = tipoTeclado),
            visualTransformation =
                if (esContrasena && !mostrarContrasena) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = {
                when {
                    error != null -> Icon(painterResource(R.drawable.ic_error), contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                    esContrasena -> TextButton(onClick = { mostrarContrasena = !mostrarContrasena }) {
                        Text(if (mostrarContrasena) "Ocultar" else "Ver")
                    }
                }
            },
            supportingText = textoAyuda,
            modifier = Modifier.fillMaxWidth()
        )
        MensajeError(error)
    }
}

/** Texto de error que aparece y desaparece con animación. */
@Composable
fun MensajeError(error: String?) {
    AnimatedVisibility(
        visible = error != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        Row(Modifier.padding(start = 12.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_error), contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
            Text(
                error.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}

/** Grupo de opciones seleccionables (chips), con su propio mensaje de error. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> SelectorOpciones(
    titulo: String,
    opciones: List<T>,
    seleccionada: T?,
    texto: (T) -> String,
    onSeleccion: (T) -> Unit,
    error: String?
) {
    Column(Modifier.fillMaxWidth()) {
        Text(titulo, style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            opciones.forEach { opcion ->
                FilterChip(
                    selected = opcion == seleccionada,
                    onClick = { onSeleccion(opcion) },
                    label = { Text(texto(opcion)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CarabinerosVerdeClaro,
                        selectedLabelColor = CarabinerosVerde
                    )
                )
            }
        }
        MensajeError(error)
    }
}

/** Aviso destacado (resultado de una acción, por ejemplo "correo ya registrado"). */
@Composable
fun Aviso(texto: String?, esError: Boolean) {
    AnimatedVisibility(visible = texto != null, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (esError) MaterialTheme.colorScheme.errorContainer else CarabinerosVerdeClaro
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                texto.orEmpty(),
                color = if (esError) MaterialTheme.colorScheme.onErrorContainer else CarabinerosVerde,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}

/**
 * Lista desplegable (por ejemplo Programa o Asignatura).
 * Muestra la opción elegida y, al tocarla, abre el menú con todas las opciones.
 */
@Composable
fun <T> Desplegable(
    etiqueta: String,
    opciones: List<T>,
    seleccionada: T?,
    texto: (T) -> String,
    onSeleccion: (T) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    marcador: String = "Selecciona una opción"
) {
    var abierto by remember { mutableStateOf(false) }
    Column(modifier.fillMaxWidth()) {
        Box {
            OutlinedTextField(
                value = seleccionada?.let(texto) ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text(etiqueta) },
                placeholder = { Text(marcador) },
                isError = error != null,
                trailingIcon = { Text(if (abierto) "▲" else "▼", color = CarabinerosVerde) },
                modifier = Modifier.fillMaxWidth()
            )
            // Capa transparente encima del campo para abrir el menú con un toque.
            Box(
                Modifier
                    .matchParentSize()
                    .clickable { abierto = true }
                    .semantics { contentDescription = "$etiqueta: abrir opciones" }
            )
            DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                opciones.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(texto(opcion)) },
                        onClick = {
                            onSeleccion(opcion)
                            abierto = false
                        }
                    )
                }
            }
        }
        MensajeError(error)
    }
}
