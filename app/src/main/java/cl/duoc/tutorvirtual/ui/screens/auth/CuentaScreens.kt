package cl.duoc.tutorvirtual.ui.screens.auth
import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.tutorvirtual.viewmodel.CuentaViewModel
import cl.duoc.tutorvirtual.ui.components.CampoTexto

@Composable fun RecuperarCuentaScreen(vm:CuentaViewModel,onVolver:()->Unit) {
    val s by vm.estado.collectAsState()
    val context=LocalContext.current
    Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Text("Recuperar contraseña",style=MaterialTheme.typography.headlineMedium)
        Text("Usamos cuentas de prueba: el servidor muestra aquí un código temporal en lugar de enviarlo por correo.")
        if(!s.terminado) {
            CampoTexto(s.correo,vm::correo,"Correo",null,tipoTeclado=KeyboardType.Email)
            Button(onClick=vm::pedir,enabled=!s.cargando){Text("Obtener código")}
            s.codigoVisible?.let { codigo -> Card {Column(Modifier.padding(16.dp)){
                Text("Código de recuperación de prueba")
                SelectionContainer {Text(codigo)}
                Text("Válido durante 15 minutos y para un solo uso.")
                TextButton(onClick={context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Código",codigo))}){Text("Copiar código")}
            }}}
            CampoTexto(s.codigo,vm::codigo,"Código",null)
            CampoTexto(s.nueva,vm::nueva,"Nueva contraseña",null,esContrasena=true)
            CampoTexto(s.confirmacion,vm::confirmar,"Repetir contraseña",null,esContrasena=true)
            Button(onClick=vm::restablecer,enabled=!s.cargando){Text("Restablecer contraseña")}
        }
        if(s.cargando) CircularProgressIndicator()
        s.mensaje?.let{Text(it,color=if(s.error)MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)}
        TextButton(onClick=onVolver){Text("Volver al inicio de sesión")}
    }
}

@Composable fun MiCuentaScreen(vm:CuentaViewModel,onVolver:()->Unit) {
    val s by vm.estado.collectAsState()
    LaunchedEffect(Unit){vm.cargar()}
    Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Text("Mi cuenta",style=MaterialTheme.typography.headlineMedium)
        CampoTexto(s.nombre,vm::nombre,"Nombre",null)
        CampoTexto(s.correo,vm::correo,"Correo",null,tipoTeclado=KeyboardType.Email)
        Button(onClick=vm::guardar,enabled=!s.cargando){Text("Guardar perfil")}
        HorizontalDivider()
        Text("Cambiar contraseña",style=MaterialTheme.typography.titleLarge)
        CampoTexto(s.claveActual,vm::actual,"Contraseña actual",null,esContrasena=true)
        CampoTexto(s.nueva,vm::nueva,"Nueva contraseña",null,esContrasena=true)
        CampoTexto(s.confirmacion,vm::confirmar,"Repetir nueva contraseña",null,esContrasena=true)
        Button(onClick=vm::cambiar,enabled=!s.cargando){Text("Cambiar contraseña")}
        Text("Cambiar correo o contraseña cierra tus sesiones anteriores.")
        if(s.cargando) CircularProgressIndicator()
        s.mensaje?.let{Text(it,color=if(s.error)MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)}
        TextButton(onClick=onVolver){Text("Volver")}
    }
}
