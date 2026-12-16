package cl.duoc.tutorvirtual.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.duoc.tutorvirtual.data.model.Usuario
import cl.duoc.tutorvirtual.ui.screens.EsucarApp
import cl.duoc.tutorvirtual.ui.screens.auth.LoginScreen
import cl.duoc.tutorvirtual.ui.screens.auth.RegistroScreen
import cl.duoc.tutorvirtual.ui.screens.trabajo.AsignaturasScreen
import cl.duoc.tutorvirtual.ui.screens.trabajo.CitaScreen
import cl.duoc.tutorvirtual.ui.screens.trabajo.CuadernoScreen
import cl.duoc.tutorvirtual.ui.screens.trabajo.ProfesorGuiaScreen
import cl.duoc.tutorvirtual.ui.theme.CarabinerosVerde
import cl.duoc.tutorvirtual.viewmodel.AuthViewModel
import cl.duoc.tutorvirtual.viewmodel.CitaViewModel
import cl.duoc.tutorvirtual.viewmodel.EstadoSesion
import cl.duoc.tutorvirtual.viewmodel.CuadernoViewModel
import cl.duoc.tutorvirtual.viewmodel.ProfesorGuiaViewModel
import cl.duoc.tutorvirtual.viewmodel.TrabajoViewModel

object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val ASIGNATURAS = "asignaturas"
    const val CUADERNO = "cuaderno/{id}"
    const val HERRAMIENTAS = "herramientas"
    const val PROFESOR_GUIA = "profesor-guia"
    const val CITA_APA = "cita-apa"

    fun cuaderno(id: String) = "cuaderno/$id"
}

private enum class Seccion { CARGANDO, ACCESO, APP }

@Composable
fun AppNavegacion(authVm: AuthViewModel = viewModel()) {
    val sesion by authVm.sesion.collectAsState()
    val seccion = when (sesion) {
        EstadoSesion.Cargando -> Seccion.CARGANDO
        EstadoSesion.SinSesion -> Seccion.ACCESO
        is EstadoSesion.Activa -> Seccion.APP
    }

    AnimatedContent(
        targetState = seccion,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "seccion"
    ) { actual ->
        when (actual) {
            Seccion.CARGANDO -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = CarabinerosVerde)
            }
            Seccion.ACCESO -> NavegacionAcceso(authVm)
            Seccion.APP -> (sesion as? EstadoSesion.Activa)?.let { activa ->
                NavegacionApp(activa.usuario, onCerrarSesion = authVm::cerrarSesion)
            }
        }
    }
}

@Composable
private fun NavegacionAcceso(authVm: AuthViewModel) {
    val nav = rememberNavController()
    NavHost(
        navController = nav,
        startDestination = Rutas.LOGIN,
        enterTransition = { slideInHorizontally { it / 3 } + fadeIn() },
        exitTransition = { fadeOut() },
        popEnterTransition = { fadeIn() },
        popExitTransition = { slideOutHorizontally { it / 3 } + fadeOut() }
    ) {
        composable(Rutas.LOGIN) {
            LoginScreen(authVm, onIrARegistro = { nav.navigate(Rutas.REGISTRO) }, onRecuperar = { nav.navigate("recuperar") })
        }
        composable("recuperar") {
            val cuenta: cl.duoc.tutorvirtual.viewmodel.CuentaViewModel = viewModel()
            cl.duoc.tutorvirtual.ui.screens.auth.RecuperarCuentaScreen(cuenta) { nav.popBackStack() }
        }
        composable(Rutas.REGISTRO) {
            RegistroScreen(authVm, onVolverALogin = { nav.popBackStack() })
        }
    }
}

@Composable
private fun NavegacionApp(usuario: Usuario, onCerrarSesion: () -> Unit) {
    val nav = rememberNavController()
    val trabajoVm: TrabajoViewModel = viewModel()

    NavHost(
        navController = nav,
        // El estudiante conserva la experiencia visual de la versión base;
        // los perfiles docentes usan el panel académico remoto.
        startDestination = if (!usuario.esEstudiante) "panel" else Rutas.HERRAMIENTAS,
        enterTransition = { slideInHorizontally { it / 3 } + fadeIn() },
        exitTransition = { fadeOut() },
        popEnterTransition = { fadeIn() },
        popExitTransition = { slideOutHorizontally { it / 3 } + fadeOut() }
    ) {
        composable("panel") {
            cl.duoc.tutorvirtual.ui.screens.PanelAcademico(usuario,
                onBorradores={nav.navigate(Rutas.ASIGNATURAS)},
                onBiblioteca={nav.navigate(Rutas.CITA_APA)},
                onHerramientas={nav.navigate(Rutas.HERRAMIENTAS)},onSalir=onCerrarSesion)
        }
        composable("panel-entrega") {
            cl.duoc.tutorvirtual.ui.screens.PanelAcademico(usuario,
                onBorradores={nav.navigate(Rutas.ASIGNATURAS)},
                onBiblioteca={nav.navigate(Rutas.CITA_APA)},
                onHerramientas={nav.navigate(Rutas.HERRAMIENTAS)},onSalir=onCerrarSesion,
                initialSection="entregas")
        }
        composable(Rutas.ASIGNATURAS) {
            AsignaturasScreen(
                usuario = usuario,
                vm = trabajoVm,
                onAbrirCuaderno = { id -> nav.navigate(Rutas.cuaderno(id)) },
                onHerramientas = { nav.navigate(Rutas.HERRAMIENTAS) },
                onProfesorGuia = { nav.navigate(Rutas.PROFESOR_GUIA) },
                onCitaApa = { nav.navigate(Rutas.CITA_APA) },
                onCerrarSesion = onCerrarSesion
            )
        }
        composable(
            Rutas.CUADERNO,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entrada ->
            val cuadernoVm: CuadernoViewModel = viewModel()
            CuadernoScreen(
                usuario = usuario,
                trabajoId = entrada.arguments?.getString("id").orEmpty(),
                vm = cuadernoVm,
                onVolver = { nav.popBackStack() }
            )
        }
        composable(Rutas.PROFESOR_GUIA) {
            val profesorVm: ProfesorGuiaViewModel = viewModel()
            ProfesorGuiaScreen(
                usuario = usuario,
                vm = profesorVm,
                onVolver = { nav.popBackStack() }
            )
        }
        composable(Rutas.CITA_APA) {
            val citaVm: CitaViewModel = viewModel()
            CitaScreen(usuario = usuario, vm = citaVm, onVolver = { nav.popBackStack() })
        }
        composable(Rutas.HERRAMIENTAS) {
            EsucarApp(
                remoteUsuario = usuario,
                onCambiarTrabajo = { nav.navigate(Rutas.ASIGNATURAS) { launchSingleTop = true } },
                onAsignacion = { nav.navigate(Rutas.PROFESOR_GUIA) },
                onEnviarProfesor = { nav.navigate("panel-entrega") { launchSingleTop = true } },
                onEntregasRemotas = { nav.navigate("panel") { launchSingleTop = true } },
                onCerrarSesion = onCerrarSesion
            )
        }
    }
}
