package cl.duoc.tutorvirtual.ui.screens
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.tutorvirtual.data.model.*
import cl.duoc.tutorvirtual.data.remote.*
import cl.duoc.tutorvirtual.viewmodel.*
import cl.duoc.tutorvirtual.ui.components.CampoTexto
import cl.duoc.tutorvirtual.ui.theme.*
import cl.duoc.tutorvirtual.ui.screens.auth.MiCuentaScreen
import java.io.File

@Composable fun PanelAcademico(usuario:Usuario,onBorradores:()->Unit,onBiblioteca:()->Unit,onHerramientas:()->Unit,onSalir:()->Unit,initialSection:String="inicio",vm:AcademicoViewModel=viewModel()) {
    val s by vm.estado.collectAsState()
    var seccion by rememberSaveable {mutableStateOf(initialSection)}
    var editor by rememberSaveable {mutableStateOf(initialSection=="entregas")}
    var confirmarBorrado by remember {mutableStateOf<EntregaRemota?>(null)}
    var confirmarEnvio by remember {mutableStateOf<EntregaRemota?>(null)}
    var confirmarAsignacion by remember {mutableStateOf<ProfesorResponse?>(null)}
    var confirmarMenorCoincidencia by remember {mutableStateOf(false)}
    var confirmarReasignacion by remember {mutableStateOf<AsignacionAcademica?>(null)}
    val contenidoScroll = rememberScrollState()
    val context=LocalContext.current
    val estudiante=usuario.rol==Rol.ESTUDIANTE
    val coordinador=usuario.rol==Rol.COORDINADOR
    val rol=when(usuario.rol){Rol.ESTUDIANTE->"ESTUDIANTE";Rol.DOCENTE->"PROFESOR";Rol.AYUDANTE->"AYUDANTE";Rol.COORDINADOR->"COORDINADOR"}
    val permiso=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(usuario.id) {
        vm.cargar(rol)
        vm.iniciarPollingAvisos()
        cl.duoc.tutorvirtual.push.PushRegistro.registrar(context)
        if(Build.VERSION.SDK_INT>=33&&ContextCompat.checkSelfPermission(context,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) permiso.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    LaunchedEffect(initialSection) {
        seccion = initialSection
        editor = initialSection == "entregas"
    }
    DisposableEffect(usuario.id, estudiante) {
        onDispose { vm.detenerPollingAvisos() }
    }
    LaunchedEffect(editor) {
        if (editor) contenidoScroll.animateScrollTo(0)
    }
    LaunchedEffect(s.archivoLocal) {
        s.archivoLocal?.let { path ->
            runCatching {
                val uri=FileProvider.getUriForFile(context,"${context.packageName}.files",File(path))
                val tipo=if(path.endsWith(".pdf",true))"application/pdf" else "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                context.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri,tipo).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
            }.onFailure{vm.actualizar{it.copy(mensaje="Archivo descargado. Instala un lector de PDF o Word para abrirlo.",error=true)}}
        }
    }
    val archivo=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){it?.let(vm::adjuntar)}
    if(seccion=="cuenta") {
        val cuenta:CuentaViewModel=viewModel(key="mi-cuenta")
        MiCuentaScreen(cuenta){seccion="inicio"};return
    }
    Column(Modifier.fillMaxSize().background(FondoSuperficie).statusBarsPadding()) {
        Surface(color=CarabinerosVerde) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Text("ESUCAR",style=MaterialTheme.typography.labelLarge,color=EsucarDorado)
                Text("Hola, ${usuario.nombre}",style=MaterialTheme.typography.headlineSmall,color=TarjetaBlanca)
                Text(usuario.rol.etiqueta,color=TarjetaBlanca)
            }
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = FondoSuperficie,
            tonalElevation = 3.dp
        ) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal=12.dp, vertical=8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val tabs=mutableListOf("inicio" to "Inicio","entregas" to "Entregas","asignaciones" to if(coordinador)"Profesores y alumnos" else "Mi asignación","avisos" to "Avisos")
            if(!estudiante)tabs.add("mensajes" to "Mensajes")
            if(coordinador)tabs.add("profesores" to "Crear profesor")
            tabs.forEach{(id,titulo)->
                val activo = seccion == id
                if (activo) {
                    Button(onClick={seccion=id;editor=false},enabled=!s.cargando, contentPadding=PaddingValues(horizontal=14.dp, vertical=8.dp), shape=MaterialTheme.shapes.large) {
                        Text(titulo, fontWeight=FontWeight.Bold)
                    }
                } else {
                    OutlinedButton(onClick={seccion=id;editor=false},enabled=!s.cargando, contentPadding=PaddingValues(horizontal=14.dp, vertical=8.dp), shape=MaterialTheme.shapes.large) {
                        Text(titulo)
                    }
                }
            }
        }
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(contenidoScroll).imePadding().navigationBarsPadding().padding(start=20.dp,end=20.dp,top=20.dp,bottom=36.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                TextButton(onClick={vm.cargar(rol)},enabled=!s.cargando){Text("Actualizar")}
                TextButton(onClick={seccion="cuenta"},enabled=!s.cargando){Text("Mi cuenta")}
                TextButton(onClick=onSalir,enabled=!s.cargando){Text("Salir")}
            }
            if(s.cargando)LinearProgressIndicator(Modifier.fillMaxWidth())
            s.mensaje?.let{Text(it,color=if(s.error)MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)}
            when(seccion) {
                "inicio" -> {
                    Text("Tu espacio académico",style=MaterialTheme.typography.headlineSmall)
                    Text("Entregas, revisiones y mensajes se guardan en el servidor. Puedes consultarlos desde otro dispositivo con tu cuenta.")
                    Card {Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Text("${s.entregas.size} trabajos visibles",style=MaterialTheme.typography.titleLarge)
                        Text("${s.entregas.count{it.estado=="ENVIADO"}} pendientes de revisión")
                        Text("${s.avisos.count{!it.leido}} avisos sin leer")
                        Button(onClick={seccion="entregas"}){Text(if(estudiante)"Mis entregas" else "Ver trabajos")}
                    }}
                    if(estudiante) {
                        OutlinedButton(onClick=onBorradores){Text("Cuadernos de trabajo local")}
                        Text("Los cuadernos locales son preparación personal; usa Entregas para enviar un documento al profesor.",style=MaterialTheme.typography.bodySmall)
                        OutlinedButton(onClick=onBiblioteca){Text("Referencias APA con Crossref")}
                    }
                    OutlinedButton(onClick=onHerramientas){Text("Guía y recursos de estudio")}
                }
                "entregas" -> {
                    Text(if(estudiante)"Mis entregas" else "Trabajos asignados",style=MaterialTheme.typography.headlineSmall)
                    if (estudiante && editor && s.seleccionada == null) {
                        Card(colors = CardDefaults.cardColors(containerColor = CarabinerosVerdeClaro.copy(alpha = .45f))) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Tu anteproyecto está completo", fontWeight = FontWeight.Bold, color = CarabinerosVerde)
                                Text("Adjunta el PDF o Word final y pulsa “Enviar al profesor”. El estado cambiará a pendiente de revisión.")
                            }
                        }
                    }
                    if(estudiante)Button(onClick={vm.abrir(null);editor=true},enabled=!s.cargando){Text("Nuevo borrador")}
                    if(editor) {
                        val e=s.seleccionada
                        val editable=estudiante && (e==null||e.estado in listOf("BORRADOR","CORREGIR"))
                        Card {Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                            if(editable) {
                                CampoTexto(s.titulo,{v->vm.actualizar{it.copy(titulo=v)}},"Título",null)
                                OutlinedTextField(s.contenido,{v->vm.actualizar{it.copy(contenido=v)}},label={Text("Contenido / descripción del avance")},modifier=Modifier.fillMaxWidth(),minLines=5)
                                Button(onClick=vm::guardar,enabled=!s.cargando){Text("Guardar borrador en el servidor")}
                                if(e!=null) {
                                    Text(e.archivoNombre?:"Sin documento adjunto")
                                    OutlinedButton(onClick={archivo.launch(arrayOf("application/pdf","application/vnd.openxmlformats-officedocument.wordprocessingml.document"))},enabled=!s.cargando){Text("Adjuntar PDF o Word · hasta 5 MB")}
                                    Button(onClick={confirmarEnvio=e},enabled=!s.cargando && e.archivoNombre != null){Text("Enviar al profesor")}
                                }
                            } else if(e!=null) {
                                Text(e.titulo,style=MaterialTheme.typography.titleLarge);Text(e.contenido);Text("Estado: ${e.estado}")
                            }
                            e?.correcciones?.let{Text("Observaciones: $it")}
                            e?.nota?.let{Text("Nota: $it")}
                            if(e?.archivoNombre!=null)OutlinedButton(onClick={vm.descargar(e)},enabled=!s.cargando){Text("Abrir documento")}
                            if(!estudiante&&!coordinador&&e!=null) {
                                val estadoEntrega = e.estado.uppercase()
                                val pendiente = estadoEntrega == "ENVIADO" || estadoEntrega == "ENVIADA" || estadoEntrega == "EN_REVISION" || estadoEntrega == "PENDIENTE" || estadoEntrega == "PENDIENTE_REVISION"
                                val responsable=s.asignaciones.any{it.alumnoId==e.alumnoId&&it.profesorId.toString()==usuario.id}
                                if (pendiente) {
                                    Text("Acciones de revisión", fontWeight=FontWeight.Bold, color=CarabinerosVerde)
                                    CampoTexto(s.comentario,{v->vm.actualizar{it.copy(comentario=v)}},"Observaciones / correcciones",null)
                                    Button(onClick={vm.revisar(e,false)},enabled=!s.cargando, modifier=Modifier.fillMaxWidth()){Text("Solicitar correcciones")}
                                    if(responsable) {
                                        CampoTexto(s.nota,{v->vm.actualizar{it.copy(nota=v)}},"Nota de 1 a 7",null)
                                        Button(onClick={vm.revisar(e,true)},enabled=!s.cargando, modifier=Modifier.fillMaxWidth()){Text("Aprobar y finalizar revisión")}
                                    } else {
                                        Text("Esta entrega está asignada a otro profesor; puedes solicitar correcciones, pero solo el responsable puede calificarla.", style=MaterialTheme.typography.bodySmall)
                                    }
                                } else {
                                    Text("Estado actual: ${e.estado}. Las acciones aparecerán cuando la entrega esté pendiente de revisión.", style=MaterialTheme.typography.bodySmall)
                                }
                            }
                            TextButton(onClick={editor=false}){Text("Cerrar detalle")}
                        }}
                    }
                    if(s.entregas.isEmpty())Text("Todavía no hay entregas para mostrar.")
                    s.entregas.forEach{e->Card {Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        Text(e.titulo,style=MaterialTheme.typography.titleMedium);Text("${e.alumnoNombre} · ${e.estado}")
                        Text(e.archivoNombre?:"Sin archivo")
                        Button(
                            onClick = {
                                vm.abrir(e)
                                editor = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !s.cargando,
                            colors = ButtonDefaults.buttonColors(containerColor = CarabinerosVerde)
                        ) { Text("Ver trabajo y revisar") }
                        if(estudiante&&e.estado=="BORRADOR") TextButton(onClick={confirmarBorrado=e},enabled=!s.cargando){Text("Eliminar borrador")}
                    }}}
                }
                "asignaciones" -> {
                    Text(if(coordinador)"Profesores y alumnos" else "Asignación académica",style=MaterialTheme.typography.headlineSmall)
                    if(estudiante&&s.asignaciones.isEmpty()) {
                        Text("Selecciona el tema de investigación. Puedes pasar a otra recomendación antes de aceptar.")
                        Elegir("Tema",s.temas,s.tema,{it}){v->vm.buscar(v)}
                        val c=s.coincidencias.getOrNull(s.indice)
                        if(c!=null)Card {Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                            Text(c.profesor.nombre,style=MaterialTheme.typography.titleLarge)
                            Text("Coincidencia: ${c.puntaje}%");Text(c.motivo)
                            Text("Principal: ${c.profesor.especialidadPrincipal}");Text("Secundaria: ${c.profesor.especialidadSecundaria}")
                            Button(onClick={confirmarAsignacion=c.profesor},enabled=!s.cargando){Text("Aceptar profesor")}
                            if(s.indice>0)TextButton(onClick=vm::anterior,enabled=!s.cargando){Text("Profesor anterior")}
                            OutlinedButton(onClick={
                                val proxima=s.coincidencias.getOrNull(s.indice+1)
                                if(c.puntaje==100&&proxima!=null&&proxima.puntaje<100) confirmarMenorCoincidencia=true else vm.siguiente()
                            },enabled=!s.cargando){Text("Ver siguiente opción")}
                        }} else if(s.tema!=null&&!s.cargando) {
                            Text("No quedan recomendaciones. Puedes volver a las anteriores o cambiar el tema.")
                            if(s.indice>0)OutlinedButton(onClick=vm::anterior){Text("Profesor anterior")}
                        }
                    }
                    if(coordinador) {
                        Text("Totales informativos, sin límites de cupos.")
                        TextButton(onClick={vm.actualizar{it.copy(profesorFiltro=null)}}){Text("Ver todos")}
                        Elegir("Filtrar profesor",s.profesores,s.profesores.find{it.id==s.profesorFiltro},{it.nombre}){p->vm.actualizar{it.copy(profesorFiltro=p.id)}}
                        s.profesores.filter{s.profesorFiltro==null||it.id==s.profesorFiltro}.forEach{p->
                            val total=s.asignaciones.count{it.profesorId==p.id}
                            Text("${p.nombre}: $total alumnos como responsable",fontWeight=FontWeight.Bold)
                        }
                        Elegir("Profesor para reasignar",s.profesores,s.profesores.find{it.id==s.nuevoProfesor},{it.nombre}){p->vm.actualizar{it.copy(nuevoProfesor=p.id)}}
                    }
                    s.asignaciones.filter{!coordinador||s.profesorFiltro==null||it.profesorId==s.profesorFiltro}.forEach{a->Card {Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Text(if(estudiante)"Tu profesor de asignatura" else a.alumnoNombre,style=MaterialTheme.typography.titleMedium)
                        Text(a.nombreProfesor);Text("Tema: ${a.tema}");Text("Ayudante: ${a.nombreAyudante?:"Sin ayudante asignado"}")
                        if(coordinador)OutlinedButton(onClick={confirmarReasignacion=a},enabled=!s.cargando&&s.nuevoProfesor!=null){Text("Reasignar profesor")}
                        else if(estudiante)Text("Para cambiar profesor, contacta al coordinador académico.")
                    }}}
                }
                "mensajes" -> {
                    Text("Mensajería académica",style=MaterialTheme.typography.headlineSmall)
                    Elegir("Destinatario",s.contactos,s.contactos.find{it.id==s.destino},{it.nombre}){c->vm.actualizar{it.copy(destino=c.id)}}
                    CampoTexto(s.texto,{v->vm.actualizar{it.copy(texto=v)}},"Mensaje",null)
                    Button(onClick=vm::escribir,enabled=!s.cargando){Text("Enviar mensaje")}
                    val visibles=s.mensajes.filter{s.destino==null||it.remitenteId==s.destino||it.destinatarioId==s.destino}
                    visibles.forEach{m->Card {Column(Modifier.padding(14.dp)) {
                        Text(if(m.remitenteId.toString()==usuario.id)"Tú" else s.contactos.find{it.id==m.remitenteId}?.nombre?:"Contacto académico",fontWeight=FontWeight.Bold)
                        Text(m.texto)
                        if(m.remitenteId.toString()!=usuario.id)TextButton(onClick={vm.actualizar{it.copy(destino=m.remitenteId)}}){Text("Responder")}
                    }}}
                }
                "avisos" -> {
                    Text("Tus avisos",style=MaterialTheme.typography.headlineSmall)
                    if(s.avisos.isEmpty())Text("No tienes avisos todavía.")
                    s.avisos.forEach{a->Card {Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        Text(a.titulo,fontWeight=FontWeight.Bold);Text(a.texto)
                        if(!a.leido)TextButton(onClick={vm.leer(a)},enabled=!s.cargando){Text("Marcar como leído")}
                        a.entregaId?.let{id->s.entregas.find{it.id==id}?.let{e->TextButton(onClick={vm.abrir(e);editor=true;seccion="entregas"}){Text("Abrir trabajo")}}}
                    }}}
                }
                "profesores" -> if(coordinador) {
                    Text("Crear profesor",style=MaterialTheme.typography.headlineSmall)
                    CampoTexto(s.nombreProfesor,{v->vm.actualizar{it.copy(nombreProfesor=v)}},"Nombre",null)
                    CampoTexto(s.correoProfesor,{v->vm.actualizar{it.copy(correoProfesor=v)}},"Correo @profesor.esucar.cl",null)
                    CampoTexto(s.claveProfesor,{v->vm.actualizar{it.copy(claveProfesor=v)}},"Contraseña inicial",null,esContrasena=true)
                    Row {Checkbox(s.ayudante,{v->vm.actualizar{it.copy(ayudante=v)}});Text("Crear como profesor ayudante")}
                    Elegir("Principal · 100%",s.temas,s.principal,{it}){v->vm.actualizar{it.copy(principal=v)}}
                    Elegir("Secundaria · 75%",s.temas,s.secundaria,{it}){v->vm.actualizar{it.copy(secundaria=v)}}
                    Elegir("Tercera · 50%",s.temas,s.tercera,{it}){v->vm.actualizar{it.copy(tercera=v)}}
                    Button(onClick=vm::crearProfesor,enabled=!s.cargando){Text("Crear cuenta y especialidades")}
                }
            }
        }
    }
    confirmarBorrado?.let{e->Confirmar("Eliminar borrador","Esta acción elimina el borrador del servidor.",{confirmarBorrado=null}){vm.eliminar(e);editor=false;confirmarBorrado=null}}
    confirmarEnvio?.let{e->Confirmar("Enviar al profesor","Se enviará la versión guardada y su documento. No podrás editarla hasta que sea devuelta.",{confirmarEnvio=null}){vm.enviar(e);confirmarEnvio=null}}
    if(confirmarMenorCoincidencia) AlertDialog(
        onDismissRequest={confirmarMenorCoincidencia=false},
        title={Text("Antes de ver otras opciones")},
        text={Text("Ya revisaste los profesores cuya especialidad principal coincide con tu tema. Las siguientes recomendaciones tienen una coincidencia menor, basada en sus áreas secundarias o de apoyo. Puedes seguir buscando o revisar nuevamente este profesor.")},
        confirmButton={TextButton(onClick={vm.siguiente();confirmarMenorCoincidencia=false}){Text("Seguir buscando")}},
        dismissButton={TextButton(onClick={confirmarMenorCoincidencia=false}){Text("Revisar este profesor")}})
    confirmarAsignacion?.let{p->Confirmar("Aceptar profesor","Después de aceptar, solo el coordinador podrá cambiar la asignación.",{confirmarAsignacion=null}){vm.aceptar(p);confirmarAsignacion=null}}
    confirmarReasignacion?.let{a->Confirmar("Cambiar profesor","Se avisará al alumno y a los profesores afectados.",{confirmarReasignacion=null}){vm.reasignar(a);confirmarReasignacion=null}}
}

@Composable private fun Confirmar(titulo:String,texto:String,cancelar:()->Unit,aceptar:()->Unit) {
    AlertDialog(onDismissRequest=cancelar,title={Text(titulo)},text={Text(texto)},confirmButton={TextButton(onClick=aceptar){Text("Confirmar")}},dismissButton={TextButton(onClick=cancelar){Text("Cancelar")}})
}
@Composable private fun <T> Elegir(titulo:String,opciones:List<T>,seleccion:T?,etiqueta:(T)->String,elegir:(T)->Unit) {
    var abierto by remember{mutableStateOf(false)}
    Box {
        OutlinedButton(onClick={abierto=true},modifier=Modifier.fillMaxWidth()){Text("$titulo: ${seleccion?.let(etiqueta)?:"Seleccionar"}")}
        DropdownMenu(expanded=abierto,onDismissRequest={abierto=false}){
            opciones.forEach{opcion->DropdownMenuItem(text={Text(etiqueta(opcion))},onClick={elegir(opcion);abierto=false})}
        }
    }
}
