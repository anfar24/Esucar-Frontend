package cl.duoc.tutorvirtual.ui.screens.trabajo

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.tutorvirtual.data.contenido.Apartado
import cl.duoc.tutorvirtual.data.contenido.ContenidoAcademico
import cl.duoc.tutorvirtual.data.contenido.PreguntaFrecuente
import cl.duoc.tutorvirtual.data.model.EntradaHistorial
import cl.duoc.tutorvirtual.data.model.EstadoCuaderno
import cl.duoc.tutorvirtual.data.model.Observacion
import cl.duoc.tutorvirtual.data.model.Permisos
import cl.duoc.tutorvirtual.data.model.TipoObservacion
import cl.duoc.tutorvirtual.data.model.TiposDocumento
import cl.duoc.tutorvirtual.data.model.Trabajo
import cl.duoc.tutorvirtual.data.model.Usuario
import cl.duoc.tutorvirtual.data.model.VersionDocumento
import cl.duoc.tutorvirtual.ui.components.Aviso
import cl.duoc.tutorvirtual.ui.components.CampoTexto
import cl.duoc.tutorvirtual.ui.components.Desplegable
import cl.duoc.tutorvirtual.ui.components.MensajeError
import cl.duoc.tutorvirtual.ui.components.SelectorOpciones
import cl.duoc.tutorvirtual.ui.theme.CarabinerosVerde
import cl.duoc.tutorvirtual.ui.theme.CarabinerosVerdeClaro
import cl.duoc.tutorvirtual.ui.theme.EsucarDorado
import cl.duoc.tutorvirtual.ui.theme.FondoSuperficie
import cl.duoc.tutorvirtual.ui.theme.TarjetaBlanca
import cl.duoc.tutorvirtual.utils.Compartir
import cl.duoc.tutorvirtual.utils.Formato
import cl.duoc.tutorvirtual.viewmodel.CampoObservacion
import cl.duoc.tutorvirtual.viewmodel.CuadernoViewModel

/**
 * Cuaderno de una asignatura. Orden de la pantalla:
 * 1) datos y docentes, 2) adjunta tu informe, avance o tesis, 3) apartados con indicaciones,
 * preguntas frecuentes, bibliografía y observaciones del profesor, 4) evaluación, 5) grupo e historial.
 */
@Composable
fun CuadernoScreen(
    usuario: Usuario,
    trabajoId: String,
    vm: CuadernoViewModel,
    onVolver: () -> Unit
) {
    LaunchedEffect(trabajoId, usuario.id) { vm.cargar(trabajoId, usuario) }
    val trabajo by vm.trabajo.collectAsState()
    val aviso by vm.aviso.collectAsState()

    Box(Modifier.fillMaxSize().background(FondoSuperficie), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 720.dp).fillMaxWidth().verticalScroll(rememberScrollState())) {
            BarraSuperior(trabajo?.asignatura?.titulo ?: "Cuaderno", onVolver)
            val actual = trabajo
            if (actual == null) {
                Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = CarabinerosVerde)
                }
            } else {
                val puedeEditar = Permisos.puedeEditar(usuario, actual)
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Aviso(aviso?.texto, esError = aviso?.exito == false)
                    SeccionCabecera(actual, puedeEditar, vm)
                    SeccionDocentes(actual, puedeEditar, vm)
                    SeccionAdjuntar(actual, usuario, puedeEditar, vm)
                    SeccionApartados(actual, usuario, puedeEditar, vm)
                    if (Permisos.puedeEvaluar(usuario, actual)) SeccionEvaluar(vm)
                    SeccionGrupo(actual, usuario)
                    SeccionHistorial(vm)
                }
            }
        }
    }
}

@Composable
private fun BarraSuperior(titulo: String, onVolver: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(CarabinerosVerde).statusBarsPadding().padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onVolver) { Text("← Asignaturas", color = TarjetaBlanca) }
        Text(titulo, style = MaterialTheme.typography.titleMedium, color = TarjetaBlanca, fontWeight = FontWeight.Bold)
    }
}

// ---------------------------------------------------------------- 1) Cabecera y docentes

@Composable
private fun SeccionCabecera(trabajo: Trabajo, puedeEditar: Boolean, vm: CuadernoViewModel) {
    val estado by vm.nombre.collectAsState()
    Seccion(trabajo.asignatura.titulo) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(trabajo.etiquetaTitulo.uppercase(), style = MaterialTheme.typography.labelMedium, color = EsucarDorado, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            EtiquetaEstado(trabajo.estado)
        }
        if (!estado.editando) {
            Text(trabajo.titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            if (puedeEditar) OutlinedButton(onClick = vm::empezarEdicionNombre) { Text("Editar nombre") }
        } else {
            CampoTexto(valor = estado.titulo, onCambio = vm::onTitulo, etiqueta = "Nombre del trabajo", error = estado.error)
            SelectorOpciones(
                titulo = "Este nombre es:",
                opciones = listOf(false, true),
                seleccionada = estado.definitivo,
                texto = { if (it) "Final" else "Provisorio" },
                onSeleccion = vm::onDefinitivo,
                error = null
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = vm::guardarNombre) { Text("Guardar") }
                TextButton(onClick = vm::cancelarEdicionNombre) { Text("Cancelar") }
            }
        }
        // Registro de la evaluación: queda visible aunque el cuaderno esté cerrado.
        if (trabajo.estado == EstadoCuaderno.EVALUADO && trabajo.nota != null) {
            HorizontalDivider(color = CarabinerosVerdeClaro)
            ResumenNota(trabajo.nota)
            trabajo.comentarioEvaluacion?.let { Text("Comentario del docente: $it", style = MaterialTheme.typography.bodyMedium) }
            trabajo.evaluadoEn?.let { Text("Evaluado el ${Formato.fecha(it)} por ${trabajo.evaluador?.nombre ?: "el docente"}", style = MaterialTheme.typography.bodySmall) }
        }
    }
}

@Composable
private fun SeccionDocentes(trabajo: Trabajo, puedeEditar: Boolean, vm: CuadernoViewModel) {
    val docentes by vm.docentes.collectAsState()
    Seccion("Docentes") {
        Column {
            Text("Profesor de la asignatura", style = MaterialTheme.typography.labelLarge)
            Text(trabajo.docenteAsignatura?.nombre ?: "Por asignar", style = MaterialTheme.typography.bodyLarge)
            Text("Dicta el taller de la asignatura. Queda asignado por defecto.", style = MaterialTheme.typography.bodySmall)
        }
        if (trabajo.asignatura.tieneProfesorGuia) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Profesor guía", style = MaterialTheme.typography.labelLarge)
                if (puedeEditar) {
                    Desplegable(
                        etiqueta = "Elige a tu profesor guía",
                        opciones = docentes,
                        seleccionada = docentes.firstOrNull { it.id == trabajo.profesorGuia?.id },
                        texto = { it.nombre },
                        onSeleccion = vm::elegirProfesorGuia,
                        marcador = "Selecciona un profesor"
                    )
                } else {
                    Text(trabajo.profesorGuia?.nombre ?: "Sin elegir", style = MaterialTheme.typography.bodyLarge)
                }
                Text("Acompaña y evalúa tu proyecto de título. Solo puede leer y observar; no edita.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

// ---------------------------------------------------------------- 2) Adjuntar documento

@Composable
private fun SeccionAdjuntar(trabajo: Trabajo, usuario: Usuario, puedeEditar: Boolean, vm: CuadernoViewModel) {
    val estado by vm.version.collectAsState()
    val versiones by vm.versiones.collectAsState()
    // Selector de archivos del teléfono (recurso nativo): solo Word o PDF.
    val selector = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> vm.onArchivoElegido(uri) }

    Seccion("Adjunta ${trabajo.asignatura.documento}") {
        if (puedeEditar) {
            Text(
                "Sube tu documento completo en un solo archivo Word o PDF. Cada subida queda como versión nueva y tus profesores la revisan por apartado.",
                style = MaterialTheme.typography.bodySmall
            )
            OutlinedButton(onClick = { selector.launch(TiposDocumento.PERMITIDOS.toTypedArray()) }) {
                Text(if (estado.nombreArchivo == null) "Elegir documento (Word o PDF)" else "Cambiar documento")
            }
            estado.nombreArchivo?.let { Text("Archivo: $it", style = MaterialTheme.typography.bodyMedium) }
            MensajeError(estado.errorArchivo)
            CampoTexto(valor = estado.nota, onCambio = vm::onNotaVersion, etiqueta = "¿Qué cambió en esta versión? (opcional)", error = estado.errorNota)
            Button(onClick = vm::subirVersion, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                if (estado.cargando) CircularProgressIndicator(Modifier.size(20.dp), color = TarjetaBlanca, strokeWidth = 2.dp)
                else Text("Adjuntar versión")
            }
        } else {
            Text(
                when {
                    trabajo.estado == EstadoCuaderno.ENVIADO -> "El cuaderno fue enviado a evaluación. Las versiones quedan en modo lectura."
                    trabajo.estado == EstadoCuaderno.EVALUADO -> "Cuaderno evaluado: queda como registro de solo lectura."
                    usuario.esDocente -> "Como docente puedes abrir y leer las versiones, pero no modificarlas."
                    else -> "Solo lectura."
                },
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (versiones.isEmpty()) Text("Todavía no hay versiones adjuntas.", style = MaterialTheme.typography.bodyMedium)
        versiones.forEach { FilaVersion(it) }

        if (puedeEditar) {
            HorizontalDivider(color = CarabinerosVerdeClaro)
            Text("Cuando tu documento esté listo, envíalo para que tu docente lo evalúe. Mientras esté enviado no podrás modificarlo.", style = MaterialTheme.typography.bodySmall)
            Button(onClick = vm::enviarAEvaluacion, modifier = Modifier.fillMaxWidth()) { Text("Enviar a evaluación") }
        }
    }
}

@Composable
private fun FilaVersion(version: VersionDocumento) {
    val context = LocalContext.current
    var errorAbrir by remember { mutableStateOf<String?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("Versión ${version.numero} · ${version.nombreArchivo}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        Text("${version.autorNombre} · ${Formato.fecha(version.subidaEn)} · ${Formato.tamano(version.tamanoBytes)}", style = MaterialTheme.typography.bodySmall)
        if (version.nota.isNotBlank()) Text("Cambios: ${version.nota}", style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = { errorAbrir = Compartir.abrirDocumento(context, version) }) { Text("Ver documento") }
        Aviso(errorAbrir, esError = true)
    }
}

// ---------------------------------------------------------------- 3) Apartados

@Composable
private fun SeccionApartados(trabajo: Trabajo, usuario: Usuario, puedeEditar: Boolean, vm: CuadernoViewModel) {
    val observaciones by vm.observaciones.collectAsState()
    val puedeObservar = Permisos.puedeObservar(usuario, trabajo)
    Text("Apartados", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Text(
        "En cada apartado encontrarás qué debes hacer, preguntas frecuentes, bibliografía recomendada y las observaciones de tus profesores.",
        style = MaterialTheme.typography.bodyMedium
    )
    ContenidoAcademico.apartados(trabajo.asignatura).forEach { apartado ->
        TarjetaApartado(
            apartado = apartado,
            observaciones = observaciones.filter { it.apartadoId == apartado.id },
            puedeObservar = puedeObservar,
            puedeCorregir = puedeEditar,
            vm = vm
        )
    }
    TarjetaVerificacion()
}

@Composable
private fun TarjetaApartado(
    apartado: Apartado,
    observaciones: List<Observacion>,
    puedeObservar: Boolean,
    puedeCorregir: Boolean,
    vm: CuadernoViewModel
) {
    var abierto by rememberSaveable(apartado.id) { mutableStateOf(false) }
    val pendientes = observaciones.count { !it.corregida && !it.tipo.esPositiva }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = TarjetaBlanca),
        border = BorderStroke(1.dp, CarabinerosVerdeClaro),
        modifier = Modifier.fillMaxWidth().animateContentSize()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth().clickable { abierto = !abierto }, verticalAlignment = Alignment.CenterVertically) {
                Text(apartado.titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CarabinerosVerde, modifier = Modifier.weight(1f))
                if (pendientes > 0) Etiqueta("$pendientes por corregir", MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer)
                Text(if (abierto) "  ▲" else "  ▼", color = CarabinerosVerde)
            }
            AnimatedVisibility(visible = abierto) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Bloque("Qué debes hacer") {
                        apartado.indicaciones.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                    }
                    Bloque("Preguntas frecuentes") {
                        apartado.preguntasFrecuentes.forEach { PreguntaDesplegable(it) }
                    }
                    Bloque("Bibliografía recomendada") {
                        apartado.bibliografia.forEach { referencia ->
                            val abrirEnlace = LocalUriHandler.current
                            Column {
                                Text(referencia.citaApa, style = MaterialTheme.typography.bodySmall)
                                Text("Útil para: ${referencia.paraQue}", style = MaterialTheme.typography.labelSmall, color = EsucarDorado)
                                referencia.url?.let { url -> TextButton(onClick = { abrirEnlace.openUri(url) }) { Text("Abrir enlace") } }
                            }
                        }
                    }
                    Bloque("Observaciones del profesor") {
                        if (observaciones.isEmpty()) Text("Sin observaciones en este apartado.", style = MaterialTheme.typography.bodySmall)
                        observaciones.forEach { obs ->
                            TarjetaObservacion(obs, puedeCorregir) { vm.marcarCorregida(obs.id) }
                        }
                        if (puedeObservar) FormularioObservacion(apartado.id, vm)
                    }
                }
            }
        }
    }
}

@Composable
private fun Bloque(titulo: String, contenido: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(titulo, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        contenido()
    }
}

@Composable
private fun PreguntaDesplegable(pregunta: PreguntaFrecuente) {
    var abierta by rememberSaveable(pregunta.pregunta) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().animateContentSize().clickable { abierta = !abierta }) {
        Text((if (abierta) "▾ " else "▸ ") + pregunta.pregunta, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        AnimatedVisibility(visible = abierta) {
            Text(pregunta.respuesta, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 16.dp, top = 4.dp))
        }
    }
}

@Composable
private fun TarjetaObservacion(obs: Observacion, puedeCorregir: Boolean, onCorregida: () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = FondoSuperficie),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EtiquetaTipo(obs.tipo, obs.corregida)
                Text("  ${obs.ubicacion}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            }
            Text(obs.texto, style = MaterialTheme.typography.bodyMedium)
            Text("${obs.autorNombre} · versión ${obs.versionNumero} · ${Formato.fecha(obs.creadaEn)}", style = MaterialTheme.typography.labelSmall)
            if (puedeCorregir && !obs.corregida && !obs.tipo.esPositiva) {
                TextButton(onClick = onCorregida) { Text("Marcar como corregida") }
            }
        }
    }
}

/** Formulario del profesor: tipo, ubicación (página, párrafo, frase) y descripción. */
@Composable
private fun FormularioObservacion(apartadoId: String, vm: CuadernoViewModel) {
    val estado by vm.observacion.collectAsState()
    if (estado.apartadoId != apartadoId) {
        OutlinedButton(onClick = { vm.abrirObservacion(apartadoId) }) { Text("Agregar observación") }
        return
    }
    val errores = estado.errores
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SelectorOpciones(
            titulo = "Tipo de observación",
            opciones = TipoObservacion.entries,
            seleccionada = estado.tipo,
            texto = { it.etiqueta },
            onSeleccion = vm::onTipoObservacion,
            error = errores[CampoObservacion.TIPO]
        )
        Text("Ubicación en el documento (opcional)", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CampoTexto(estado.pagina, vm::onPagina, "Página", errores[CampoObservacion.PAGINA], Modifier.weight(1f), KeyboardType.Number)
            CampoTexto(estado.parrafo, vm::onParrafo, "Párrafo", errores[CampoObservacion.PARRAFO], Modifier.weight(1f), KeyboardType.Number)
        }
        CampoTexto(
            valor = estado.referencia,
            onCambio = vm::onReferencia,
            etiqueta = "Frase o línea",
            error = errores[CampoObservacion.REFERENCIA],
            ayuda = "Ej.: frase 3, línea 4, o las primeras palabras"
        )
        OutlinedTextField(
            value = estado.texto,
            onValueChange = vm::onTextoObservacion,
            label = { Text("Observación") },
            placeholder = { Text("Ej.: la frase está mal redactada; falta citar al autor; la pregunta no es medible porque…") },
            isError = errores[CampoObservacion.TEXTO] != null,
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        MensajeError(errores[CampoObservacion.TEXTO])
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = vm::guardarObservacion, enabled = !estado.cargando) { Text("Guardar observación") }
            TextButton(onClick = vm::cerrarObservacion) { Text("Cancelar") }
        }
    }
}

@Composable
private fun TarjetaVerificacion() {
    var abierta by rememberSaveable { mutableStateOf(false) }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CarabinerosVerdeClaro),
        modifier = Modifier.fillMaxWidth().animateContentSize()
    ) {
        Column(Modifier.padding(16.dp).clickable { abierta = !abierta }, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Lista de verificación antes de entregar " + if (abierta) "▲" else "▼", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CarabinerosVerde)
            AnimatedVisibility(visible = abierta) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ContenidoAcademico.listaVerificacion.forEach { Text("☐ $it", style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- 4) Evaluación

@Composable
private fun SeccionEvaluar(vm: CuadernoViewModel) {
    val estado by vm.evaluacion.collectAsState()
    Seccion("Evaluación del cuaderno") {
        Text("Registra la nota final (escala 1,0 a 7,0) o devuelve el cuaderno al grupo para que corrija.", style = MaterialTheme.typography.bodySmall)
        CampoTexto(estado.nota, vm::onNota, "Nota", estado.errorNota, tipoTeclado = KeyboardType.Decimal, ayuda = "Ej.: 5,5")
        OutlinedTextField(
            value = estado.comentario,
            onValueChange = vm::onComentarioEvaluacion,
            label = { Text("Comentario final") },
            isError = estado.errorComentario != null,
            minLines = 3,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            modifier = Modifier.fillMaxWidth()
        )
        MensajeError(estado.errorComentario)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = vm::evaluar) { Text("Registrar nota") }
            OutlinedButton(onClick = vm::devolverParaCorregir) { Text("Devolver para corregir") }
        }
    }
}

// ---------------------------------------------------------------- 5) Grupo e historial

@Composable
private fun SeccionGrupo(trabajo: Trabajo, usuario: Usuario) {
    val context = LocalContext.current
    val portapapeles = LocalClipboardManager.current
    Seccion("Grupo de trabajo") {
        trabajo.estudiantes.forEach { Text("• ${it.nombre}${it.grado?.let { g -> " ($g)" } ?: ""}", style = MaterialTheme.typography.bodyMedium) }
        if (usuario.esEstudiante && trabajo.estado != EstadoCuaderno.EVALUADO) {
            Text("Para sumar compañeros, compárteles este código. Ellos lo ingresan en Asignaturas.", style = MaterialTheme.typography.bodySmall)
            Text(trabajo.codigoInvitacion, style = MaterialTheme.typography.headlineSmall, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = CarabinerosVerde)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { Compartir.codigoInvitacion(context, trabajo) }) { Text("Compartir") }
                OutlinedButton(onClick = { portapapeles.setText(AnnotatedString(trabajo.codigoInvitacion)) }) { Text("Copiar") }
            }
        }
    }
}

@Composable
private fun SeccionHistorial(vm: CuadernoViewModel) {
    val historial by vm.historial.collectAsState()
    var verTodo by rememberSaveable { mutableStateOf(false) }
    val visibles: List<EntradaHistorial> = if (verTodo) historial else historial.take(5)
    Seccion("Historial de modificaciones") {
        if (historial.isEmpty()) Text("Sin movimientos todavía.", style = MaterialTheme.typography.bodyMedium)
        visibles.forEach { entrada ->
            Column {
                Text("${entrada.autorNombre} ${entrada.accion.verbo}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text("${entrada.detalle} · ${Formato.fecha(entrada.fecha)}", style = MaterialTheme.typography.bodySmall)
            }
        }
        if (historial.size > 5) {
            TextButton(onClick = { verTodo = !verTodo }) { Text(if (verTodo) "Ver menos" else "Ver todo (${historial.size})") }
        }
    }
}
