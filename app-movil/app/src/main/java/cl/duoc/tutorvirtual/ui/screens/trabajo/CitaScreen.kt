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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import cl.duoc.tutorvirtual.data.local.entity.CitaEntity
import cl.duoc.tutorvirtual.data.model.Usuario
import cl.duoc.tutorvirtual.ui.components.Aviso
import cl.duoc.tutorvirtual.ui.components.CampoTexto
import cl.duoc.tutorvirtual.ui.theme.CarabinerosVerde
import cl.duoc.tutorvirtual.ui.theme.CarabinerosVerdeClaro
import cl.duoc.tutorvirtual.ui.theme.FondoSuperficie
import cl.duoc.tutorvirtual.ui.theme.TarjetaBlanca
import cl.duoc.tutorvirtual.viewmodel.CitaViewModel

@Composable
fun CitaScreen(usuario: Usuario, vm: CitaViewModel, onVolver: () -> Unit) {
    LaunchedEffect(usuario.id) { vm.usarUsuario(usuario.id) }
    val estado by vm.estado.collectAsState()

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
                Text("Generar cita APA", style = MaterialTheme.typography.titleLarge, color = TarjetaBlanca, fontWeight = FontWeight.Bold)
                Text("Datos obtenidos desde la API publica de Crossref", color = CarabinerosVerdeClaro)
            }

            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Escribe el DOI de un articulo y la app arma la referencia en formato APA 7.")
                CampoTexto(
                    valor = estado.doi,
                    onCambio = vm::cambiarDoi,
                    etiqueta = "DOI del articulo",
                    error = estado.error,
                    ayuda = "Ejemplo: 10.1037/0003-066X.59.1.29"
                )
                Button(
                    onClick = vm::generarCita,
                    enabled = !estado.cargando,
                    colors = ButtonDefaults.buttonColors(containerColor = CarabinerosVerde),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Generar cita")
                }
                if (estado.cargando) {
                    CircularProgressIndicator(color = CarabinerosVerde)
                }
                Aviso(estado.mensaje, esError = false)

                val cita = estado.cita
                if (cita != null) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = TarjetaBlanca),
                        border = BorderStroke(1.dp, CarabinerosVerdeClaro),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Referencia APA", fontWeight = FontWeight.Bold)
                            SelectionContainer {
                                Text(cita)
                            }
                            Text("Manten presionado el texto para copiarlo.", style = MaterialTheme.typography.bodySmall)
                            OutlinedButton(onClick = vm::guardarCita, modifier = Modifier.fillMaxWidth()) {
                                Text("Guardar cita")
                            }
                        }
                    }
                }

                Text("Mis citas guardadas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (estado.guardadas.isEmpty()) {
                    Text("Aun no tienes citas guardadas.", style = MaterialTheme.typography.bodySmall)
                }
                estado.guardadas.forEach { guardada ->
                    TarjetaCitaGuardada(guardada, onEliminar = { vm.eliminarCita(guardada.id) })
                }
            }
        }
    }
}

@Composable
private fun TarjetaCitaGuardada(cita: CitaEntity, onEliminar: () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = TarjetaBlanca),
        border = BorderStroke(1.dp, CarabinerosVerdeClaro),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp)) {
            SelectionContainer {
                Text(cita.texto, style = MaterialTheme.typography.bodyMedium)
            }
            TextButton(onClick = onEliminar) {
                Text("Eliminar")
            }
        }
    }
}
