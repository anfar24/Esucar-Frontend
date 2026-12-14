package cl.duoc.tutorvirtual.ui.screens.trabajo

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.tutorvirtual.data.model.Programa
import cl.duoc.tutorvirtual.data.model.Trabajo
import cl.duoc.tutorvirtual.data.model.Usuario
import cl.duoc.tutorvirtual.ui.components.Aviso
import cl.duoc.tutorvirtual.ui.components.CampoTexto
import cl.duoc.tutorvirtual.ui.components.Desplegable
import cl.duoc.tutorvirtual.ui.theme.CarabinerosVerde
import cl.duoc.tutorvirtual.ui.theme.CarabinerosVerdeClaro
import cl.duoc.tutorvirtual.ui.theme.EsucarDorado
import cl.duoc.tutorvirtual.ui.theme.FondoSuperficie
import cl.duoc.tutorvirtual.ui.theme.TarjetaBlanca
import cl.duoc.tutorvirtual.viewmodel.TrabajoViewModel

@Composable
fun AsignaturasScreen(
    usuario: Usuario,
    vm: TrabajoViewModel,
    onAbrirCuaderno: (trabajoId: String) -> Unit,
    onHerramientas: () -> Unit,
    onProfesorGuia: () -> Unit,
    onCitaApa: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    LaunchedEffect(usuario.id) { vm.usarUsuario(usuario) }
    val programa by vm.programa.collectAsState()
    val cuadernos by vm.cuadernos.collectAsState()

    Box(Modifier.fillMaxSize().background(FondoSuperficie), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 720.dp).fillMaxWidth().verticalScroll(rememberScrollState())) {
            Encabezado(usuario, onCerrarSesion)
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Asignaturas", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Desplegable(
                    etiqueta = "Programa",
                    opciones = Programa.entries,
                    seleccionada = programa,
                    texto = { it.titulo },
                    onSeleccion = vm::onPrograma
                )

                if (programa == null) {
                    Text("Elige tu programa para ver tus cuadernos.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    Text(
                        if (usuario.esEstudiante) "Mis cuadernos" else "Cuadernos asignados",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (usuario.esEstudiante) "Cada asignatura tiene su cuaderno. Quedan como registro, con la nota y las observaciones de tus profesores."
                        else "Aquí aparecen los cuadernos donde eres profesor de la asignatura o profesor guía.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (cuadernos.isEmpty()) {
                        Text(
                            if (usuario.esEstudiante) "Preparando tus cuadernos…" else "Aún no tienes cuadernos asignados.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    cuadernos.forEach { cuaderno ->
                        TarjetaCuaderno(cuaderno, usuario) { onAbrirCuaderno(cuaderno.id) }
                    }
                    if (usuario.esEstudiante) FormularioUnirse(vm)
                }

                OutlinedButton(onClick = onProfesorGuia, modifier = Modifier.fillMaxWidth()) {
                    Text(if (usuario.esEstudiante) "Buscar profesor guia" else "Mi perfil de profesor")
                }

                OutlinedButton(onClick = onCitaApa, modifier = Modifier.fillMaxWidth()) {
                    Text("Generar cita APA con DOI")
                }

                TextButton(onClick = onHerramientas, modifier = Modifier.fillMaxWidth()) {
                    Text("Ir a la guía, el tutor y la biblioteca")
                }
            }
        }
    }
}

@Composable
private fun Encabezado(usuario: Usuario, onCerrarSesion: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(CarabinerosVerde, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Hola, ${usuario.nombre.substringBefore(" ")}", style = MaterialTheme.typography.titleLarge, color = TarjetaBlanca, fontWeight = FontWeight.Bold)
            Text(
                listOfNotNull(usuario.grado, usuario.rol.etiqueta).joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = CarabinerosVerdeClaro
            )
        }
        TextButton(onClick = onCerrarSesion) { Text("Cerrar sesión", color = TarjetaBlanca) }
    }
}

@Composable
private fun TarjetaCuaderno(cuaderno: Trabajo, usuario: Usuario, onIngresar: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = TarjetaBlanca),
        border = BorderStroke(1.dp, CarabinerosVerdeClaro),
        modifier = Modifier.fillMaxWidth().animateContentSize()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    cuaderno.asignatura.titulo.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = EsucarDorado,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                EtiquetaEstado(cuaderno.estado)
            }
            Text(cuaderno.titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("Profesor de la asignatura: ${cuaderno.docenteAsignatura?.nombre ?: "por asignar"}", style = MaterialTheme.typography.bodySmall)
            if (cuaderno.asignatura.tieneProfesorGuia) {
                Text("Profesor guía: ${cuaderno.profesorGuia?.nombre ?: "por elegir"}", style = MaterialTheme.typography.bodySmall)
            }
            if (usuario.esDocente) {
                Text("Estudiantes: ${cuaderno.estudiantes.joinToString { it.nombre }}", style = MaterialTheme.typography.bodySmall)
                cuaderno.funcionDe(usuario)?.let {
                    Text("Tu función: $it", style = MaterialTheme.typography.bodySmall, color = CarabinerosVerde, fontWeight = FontWeight.SemiBold)
                }
            } else if (cuaderno.estudiantes.size > 1) {
                Text("Trabajo en grupo: ${cuaderno.estudiantes.joinToString { it.nombre }}", style = MaterialTheme.typography.bodySmall)
            }
            cuaderno.nota?.let { ResumenNota(it) }
            Button(onClick = onIngresar, modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                Text(
                    if (usuario.esDocente) cuaderno.asignatura.textoIngresar.replace("Ingresar al", "Revisar el")
                    else cuaderno.asignatura.textoIngresar
                )
            }
        }
    }
}

@Composable
private fun FormularioUnirse(vm: TrabajoViewModel) {
    val estado by vm.unirse.collectAsState()
    Seccion("¿Trabajas en grupo?") {
        Text(
            "Si tu compañero ya tiene avances, ingresa el código de su cuaderno (lo encuentra dentro del cuaderno). " +
                    "Tu cuaderno vacío de esa asignatura se reemplaza por el del grupo.",
            style = MaterialTheme.typography.bodySmall
        )
        CampoTexto(
            valor = estado.codigo,
            onCambio = vm::onCodigo,
            etiqueta = "Código del cuaderno",
            error = estado.error,
            ayuda = "Formato ESU-XXXX"
        )
        Aviso(estado.mensaje, esError = !estado.exito)
        OutlinedButton(onClick = vm::unirseConCodigo, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("Unirme al cuaderno")
        }
    }
}