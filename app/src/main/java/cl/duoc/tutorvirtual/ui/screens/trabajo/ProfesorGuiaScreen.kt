package cl.duoc.tutorvirtual.ui.screens.trabajo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import cl.duoc.tutorvirtual.data.model.Usuario
import cl.duoc.tutorvirtual.data.remote.CoincidenciaResponse
import cl.duoc.tutorvirtual.ui.components.Aviso
import cl.duoc.tutorvirtual.ui.components.Desplegable
import cl.duoc.tutorvirtual.ui.theme.CarabinerosVerde
import cl.duoc.tutorvirtual.ui.theme.CarabinerosVerdeClaro
import cl.duoc.tutorvirtual.ui.theme.FondoSuperficie
import cl.duoc.tutorvirtual.ui.theme.TarjetaBlanca
import cl.duoc.tutorvirtual.viewmodel.ProfesorGuiaViewModel

@Composable
fun ProfesorGuiaScreen(
    usuario: Usuario,
    vm: ProfesorGuiaViewModel,
    onVolver: () -> Unit
) {
    LaunchedEffect(usuario.id) { vm.cargar(usuario.esEstudiante) }
    val estado by vm.estado.collectAsState()
    val mensajesBuenos = listOf("Perfil guardado", "Profesor guia asignado")

    Box(Modifier.fillMaxSize().background(FondoSuperficie), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 720.dp).fillMaxWidth().verticalScroll(rememberScrollState())) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(CarabinerosVerde, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .statusBarsPadding()
                    .padding(20.dp)
            ) {
                TextButton(onClick = onVolver) { Text("Volver", color = TarjetaBlanca) }
                Text(
                    if (usuario.esEstudiante) "Profesor guia" else "Mi perfil de profesor",
                    style = MaterialTheme.typography.titleLarge,
                    color = TarjetaBlanca,
                    fontWeight = FontWeight.Bold
                )
                Text("Datos guardados en el servidor", color = CarabinerosVerdeClaro)
            }

            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (estado.cargando) {
                    CircularProgressIndicator(color = CarabinerosVerde)
                }
                Aviso(estado.mensaje, esError = estado.mensaje !in mensajesBuenos)

                if (usuario.esEstudiante) {
                    SeccionEstudiante(vm)
                } else {
                    SeccionProfesor(vm)
                }
            }
        }
    }
}

@Composable
private fun SeccionEstudiante(vm: ProfesorGuiaViewModel) {
    val estado by vm.estado.collectAsState()
    var pendiente by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<CoincidenciaResponse?>(null) }
    val asignado = estado.miProfesor

    if (asignado != null) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = TarjetaBlanca),
            border = BorderStroke(1.dp, CarabinerosVerdeClaro),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Tu profesor guia", fontWeight = FontWeight.Bold)
                Text(asignado.nombreProfesor, style = MaterialTheme.typography.titleMedium)
                Text("Tema: ${asignado.tema}")
            }
        }
        return
    }

    Text("Elige el tema de tu investigacion y busca un profesor guia.")
    Desplegable(
        etiqueta = "Tema",
        opciones = estado.temas,
        seleccionada = estado.temaElegido,
        texto = { it },
        onSeleccion = vm::elegirTema
    )
    Button(
        onClick = vm::buscarProfesores,
        colors = ButtonDefaults.buttonColors(containerColor = CarabinerosVerde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Buscar profesores")
    }
    estado.coincidencias.forEach { coincidencia ->
        TarjetaCoincidencia(coincidencia, onAceptar = {
            if (coincidencia.puntaje < 100) pendiente = coincidencia
            else vm.aceptarProfesor(coincidencia.profesor.id)
        })
    }
    pendiente?.let { coincidencia ->
        AlertDialog(
            onDismissRequest = { pendiente = null },
            title = { Text("Hay profesores especialistas en tu tema") },
            text = { Text("Esta opción tiene una coincidencia menor. ¿Estás seguro de que no quieres elegir a los profesores especialistas? Después de confirmar, no podrás cambiar la asignación desde tu cuenta.") },
            confirmButton = { TextButton(onClick = { vm.aceptarProfesor(coincidencia.profesor.id); pendiente = null }) { Text("Sí, elegir este profesor") } },
            dismissButton = { TextButton(onClick = { pendiente = null }) { Text("Volver a revisar") } }
        )
    }
}

@Composable
private fun TarjetaCoincidencia(coincidencia: CoincidenciaResponse, onAceptar: () -> Unit) {
    val profesor = coincidencia.profesor
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = TarjetaBlanca),
        border = BorderStroke(1.dp, CarabinerosVerdeClaro),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(profesor.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Especialidades: ${profesor.especialidadPrincipal}, ${profesor.especialidadSecundaria}, ${profesor.especialidadTerciaria}")
            Text("Cupos disponibles: ${profesor.cuposDisponibles}")
            val colorPuntaje = if (coincidencia.puntaje >= 100) Color(0xFF087F3E) else if (coincidencia.puntaje >= 75) Color(0xFF5C8F35) else MaterialTheme.colorScheme.onSurfaceVariant
            Text("${coincidencia.puntaje}% de coincidencia", color = colorPuntaje, fontWeight = FontWeight.Bold)
            Text(coincidencia.motivo, color = colorPuntaje)
            Button(
                onClick = onAceptar,
                enabled = profesor.cuposDisponibles > 0,
                colors = ButtonDefaults.buttonColors(containerColor = CarabinerosVerde)
            ) {
                Text("Aceptar como profesor guia")
            }
        }
    }
}

@Composable
private fun SeccionProfesor(vm: ProfesorGuiaViewModel) {
    val estado by vm.estado.collectAsState()

    Text("Elige tus tres especialidades y cuantos alumnos puedes guiar. Asi apareceras en la busqueda de los estudiantes.")
    Desplegable(
        etiqueta = "Especialidad principal",
        opciones = estado.temas,
        seleccionada = estado.principal,
        texto = { it },
        onSeleccion = vm::elegirPrincipal
    )
    Desplegable(
        etiqueta = "Especialidad secundaria",
        opciones = estado.temas,
        seleccionada = estado.secundaria,
        texto = { it },
        onSeleccion = vm::elegirSecundaria
    )
    Desplegable(
        etiqueta = "Especialidad terciaria",
        opciones = estado.temas,
        seleccionada = estado.terciaria,
        texto = { it },
        onSeleccion = vm::elegirTerciaria
    )
    OutlinedTextField(
        value = estado.cupos,
        onValueChange = vm::cambiarCupos,
        label = { Text("Cupos disponibles") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
    Button(
        onClick = vm::guardarPerfil,
        colors = ButtonDefaults.buttonColors(containerColor = CarabinerosVerde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Guardar perfil")
    }
}
