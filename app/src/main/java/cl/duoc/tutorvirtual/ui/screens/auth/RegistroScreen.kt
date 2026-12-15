package cl.duoc.tutorvirtual.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.tutorvirtual.data.model.GRADOS
import cl.duoc.tutorvirtual.data.model.Rol
import cl.duoc.tutorvirtual.ui.components.Aviso
import cl.duoc.tutorvirtual.ui.components.CampoTexto
import cl.duoc.tutorvirtual.ui.components.SelectorOpciones
import cl.duoc.tutorvirtual.ui.theme.TarjetaBlanca
import cl.duoc.tutorvirtual.viewmodel.AuthViewModel
import cl.duoc.tutorvirtual.viewmodel.CampoRegistro

@Composable
fun RegistroScreen(vm: AuthViewModel, onVolverALogin: () -> Unit) {
    val estado by vm.registro.collectAsState()
    val errores = estado.errores

    PlantillaAcceso(titulo = "Crear cuenta", subtitulo = "Regístrate como estudiante o docente") {
        CampoTexto(
            valor = estado.nombre,
            onCambio = vm::onNombre,
            etiqueta = "Nombre completo",
            error = errores[CampoRegistro.NOMBRE]
        )
        CampoTexto(
            valor = estado.correo,
            onCambio = vm::onCorreoRegistro,
            etiqueta = "Correo",
            error = errores[CampoRegistro.CORREO],
            tipoTeclado = KeyboardType.Email
        )
        SelectorOpciones(
            titulo = "Soy",
            opciones = listOf(Rol.ESTUDIANTE, Rol.DOCENTE),
            seleccionada = estado.rol,
            texto = { it.etiqueta },
            onSeleccion = vm::onRol,
            error = errores[CampoRegistro.ROL]
        )
        // El grado solo aparece para estudiantes.
        AnimatedVisibility(visible = estado.rol == Rol.ESTUDIANTE) {
            SelectorOpciones(
                titulo = "Grado",
                opciones = GRADOS,
                seleccionada = estado.grado,
                texto = { it },
                onSeleccion = vm::onGrado,
                error = errores[CampoRegistro.GRADO]
            )
        }
        CampoTexto(
            valor = estado.contrasena,
            onCambio = vm::onContrasenaRegistro,
            etiqueta = "Contraseña",
            error = errores[CampoRegistro.CONTRASENA],
            tipoTeclado = KeyboardType.Password,
            esContrasena = true,
            ayuda = "Mínimo 8 caracteres, una mayúscula y un número."
        )
        CampoTexto(
            valor = estado.confirmacion,
            onCambio = vm::onConfirmacion,
            etiqueta = "Repetir contraseña",
            error = errores[CampoRegistro.CONFIRMACION],
            tipoTeclado = KeyboardType.Password,
            esContrasena = true
        )

        Aviso(estado.mensaje, esError = true)

        Button(
            onClick = vm::registrar,
            enabled = !estado.cargando,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            if (estado.cargando) CircularProgressIndicator(Modifier.size(22.dp), color = TarjetaBlanca, strokeWidth = 2.dp)
            else Text("Crear cuenta")
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("¿Ya tienes cuenta?", style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onVolverALogin) { Text("Inicia sesión") }
        }
    }
}
