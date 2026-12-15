package cl.duoc.tutorvirtual.ui.screens.auth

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
import cl.duoc.tutorvirtual.ui.components.Aviso
import cl.duoc.tutorvirtual.ui.components.CampoTexto
import cl.duoc.tutorvirtual.ui.theme.TarjetaBlanca
import cl.duoc.tutorvirtual.viewmodel.AuthViewModel
import cl.duoc.tutorvirtual.viewmodel.CampoLogin

@Composable
fun LoginScreen(vm: AuthViewModel, onIrARegistro: () -> Unit, onRecuperar: () -> Unit = {}) {
    val estado by vm.login.collectAsState()

    PlantillaAcceso(titulo = "Tutor Virtual ESUCAR", subtitulo = "Trabajo de Título · Inicia sesión") {
        CampoTexto(
            valor = estado.correo,
            onCambio = vm::onCorreoLogin,
            etiqueta = "Correo",
            error = estado.errores[CampoLogin.CORREO],
            tipoTeclado = KeyboardType.Email
        )
        CampoTexto(
            valor = estado.contrasena,
            onCambio = vm::onContrasenaLogin,
            etiqueta = "Contraseña",
            error = estado.errores[CampoLogin.CONTRASENA],
            tipoTeclado = KeyboardType.Password,
            esContrasena = true
        )

        TextButton(onClick=onRecuperar) { Text("Olvidé mi contraseña") }

        Aviso(estado.mensaje, esError = true)

        Button(
            onClick = vm::iniciarSesion,
            enabled = !estado.cargando,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            if (estado.cargando) CircularProgressIndicator(Modifier.size(22.dp), color = TarjetaBlanca, strokeWidth = 2.dp)
            else Text("Iniciar sesión")
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("¿No tienes cuenta?", style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onIrARegistro) { Text("Regístrate") }
        }
    }
}
