package cl.duoc.tutorvirtual.viewmodel
import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.tutorvirtual.data.local.SesionStore
import cl.duoc.tutorvirtual.data.remote.*
import cl.duoc.tutorvirtual.data.repository.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.MediaType
import java.io.File

data class AcademicoEstado(
    val entregas:List<EntregaRemota> = emptyList(),val asignaciones:List<AsignacionAcademica> = emptyList(),
    val profesores:List<ProfesorResponse> = emptyList(),val temas:List<String> = emptyList(),
    val contactos:List<ContactoAcademico> = emptyList(),val mensajes:List<MensajeAcademico> = emptyList(),
    val avisos:List<AvisoAcademico> = emptyList(),val coincidencias:List<CoincidenciaResponse> = emptyList(),
    val cargando:Boolean=false,val mensaje:String?=null,val error:Boolean=false,
    val titulo:String="",val contenido:String="",val seleccionada:EntregaRemota?=null,
    val comentario:String="",val nota:String="",val destino:Long?=null,val texto:String="",
    val profesorFiltro:Long?=null,val nuevoProfesor:Long?=null,val tema:String?=null,val indice:Int=0,
    val nombreProfesor:String="",val correoProfesor:String="",val claveProfesor:String="esucar2026",
    val principal:String?=null,val secundaria:String?=null,val tercera:String?=null,val ayudante:Boolean=false,
    val archivoLocal:String?=null
)
object ReglasAcademicas {
    fun borrador(titulo:String,contenido:String):String?=when {
        titulo.trim().length !in 3..150 -> "Escribe un tÃ­tulo de 3 a 150 caracteres."
        contenido.length>20000 -> "El contenido supera 20.000 caracteres."
        else -> null
    }
    fun revision(texto:String,nota:String,aprobar:Boolean):String?=when {
        texto.trim().length !in 3..5000 -> "Escribe las observaciones de la revisiÃ³n."
        aprobar && (nota.replace(',','.').toDoubleOrNull()?.let{it !in 1.0..7.0} != false) -> "La nota debe estar entre 1 y 7."
        else -> null
    }
    fun especialidades(a:String?,b:String?,c:String?):String? = when {
        a==null||b==null||c==null -> "Selecciona las tres especialidades."
        setOf(a,b,c).size!=3 -> "Las especialidades deben ser distintas."
        else -> null
    }
}
class AcademicoViewModel(application:Application):AndroidViewModel(application) {
    private val sesion=SesionStore(application)
    private val repo=AcademicoRepository(RetrofitClient.api,sesion)
    private val m=MutableStateFlow(AcademicoEstado())
    val estado=m.asStateFlow()
    private var rol="ESTUDIANTE"
    private var avisosJob: Job? = null
    fun actualizar(f:(AcademicoEstado)->AcademicoEstado){m.update(f)}
    private suspend fun refrescar() {
        val h=repo.auth()
        val entregas=repo.api.entregas(h);val asignaciones=repo.api.asignaciones(h)
        val avisos=repo.api.avisos(h);val profesores=repo.api.obtenerProfesores();val temas=repo.api.obtenerTemas()
        val contactos=if(rol!="ESTUDIANTE")repo.api.contactos(h) else emptyList()
        val mensajes=if(rol!="ESTUDIANTE")repo.api.mensajes(h) else emptyList()
        m.update{it.copy(entregas=entregas,asignaciones=asignaciones,avisos=avisos,profesores=profesores,temas=temas,contactos=contactos,mensajes=mensajes)}
    }
    private suspend fun refrescarAvisos() {
        val avisos = repo.api.avisos(repo.auth())
        val entregas = repo.api.entregas(repo.auth())
        m.update { actual ->
            if (actual.cargando) actual else actual.copy(
                avisos = avisos,
                entregas = entregas,
                seleccionada = actual.seleccionada?.let { abierta ->
                    entregas.find { it.id == abierta.id } ?: abierta
                }
            )
        }
    }
    fun iniciarPollingAvisos() {
        avisosJob?.cancel()
        avisosJob = viewModelScope.launch {
            while (isActive) {
                delay(5_000)
                runCatching { refrescarAvisos() }
            }
        }
    }
    fun detenerPollingAvisos() {
        avisosJob?.cancel()
        avisosJob = null
    }
    override fun onCleared() {
        detenerPollingAvisos()
        super.onCleared()
    }
    fun cargar(nuevoRol:String){rol=nuevoRol;tarea{refrescar()}}
    private fun fallo(t:String){m.update{it.copy(mensaje=t,error=true)}}
    private fun tarea(accion:suspend()->Unit) {
        if(m.value.cargando)return
        m.update{it.copy(cargando=true,mensaje=null,error=false,archivoLocal=null)}
        viewModelScope.launch {
            try{accion()}catch(e:CancellationException){throw e}
            catch(e:Exception){fallo(mensajeRed(e));if(e is retrofit2.HttpException&&e.code()==401)sesion.limpiar()}
            finally{m.update{it.copy(cargando=false)}}
        }
    }
    fun abrir(e:EntregaRemota?){m.update{it.copy(seleccionada=e,titulo=e?.titulo?:"",contenido=e?.contenido?:"",comentario="",nota="",mensaje=null)}}
    fun guardar(){val s=m.value;val error=ReglasAcademicas.borrador(s.titulo,s.contenido);if(error!=null){fallo(error);return}
        tarea{val e=if(s.seleccionada==null)repo.crear(s.titulo.trim(),s.contenido) else repo.api.guardarEntrega(repo.auth(),s.seleccionada.id,BorradorRequest(s.titulo.trim(),s.contenido,s.seleccionada.version))
            m.update{it.copy(seleccionada=e,mensaje="Borrador guardado en el servidor")};refrescar()}}
    fun eliminar(e:EntregaRemota)=tarea{repo.api.borrarEntrega(repo.auth(),e.id);m.update{it.copy(seleccionada=null,mensaje="Borrador eliminado")};refrescar()}
    fun enviar(e:EntregaRemota) {
        val actual = m.value.seleccionada ?: return
        if (actual.id != e.id || actual.estado !in setOf("BORRADOR", "CORREGIR")) return
        tarea {
            val nuevo = repo.api.enviarEntrega(repo.auth(), actual.id)
            m.update { estado ->
                estado.copy(
                    seleccionada = nuevo,
                    entregas = estado.entregas.map { if (it.id == nuevo.id) nuevo else it },
                    mensaje = "Documento enviado al profesor. Pendiente de revisión."
                )
            }
        }
    }
    fun revisar(e:EntregaRemota,aprobar:Boolean){val s=m.value;val error=ReglasAcademicas.revision(s.comentario,s.nota,aprobar);if(error!=null){fallo(error);return}
        tarea{val nuevo=repo.api.revisarEntrega(repo.auth(),e.id,RevisionRequest(s.comentario.trim(),if(aprobar)s.nota.replace(',','.').toDouble() else null,aprobar));m.update{it.copy(seleccionada=nuevo,mensaje="RevisiÃ³n guardada; alumno notificado.")};refrescar()}}
    fun adjuntar(uri:Uri){val e=m.value.seleccionada?:run{fallo("Guarda primero el borrador.");return}
        tarea{
            val resolver=getApplication<Application>().contentResolver
            val (nombre,bytes)=withContext(Dispatchers.IO){
                val nombre=resolver.query(uri,arrayOf(OpenableColumns.DISPLAY_NAME),null,null,null)?.use{c->if(c.moveToFirst())c.getString(0) else null}?:"documento.pdf"
                val bytes=resolver.openInputStream(uri)?.use { input ->
                    val output=java.io.ByteArrayOutputStream()
                    val buffer=ByteArray(8192)
                    while(output.size()<=5*1024*1024) {
                        val read=input.read(buffer)
                        if(read<0)break
                        output.write(buffer,0,read)
                    }
                    output.toByteArray()
                }?:throw java.io.IOException()
                require(bytes.isNotEmpty()&&bytes.size<=5*1024*1024){"El archivo no debe superar 5 MB."};nombre to bytes
            }
            val parte=MultipartBody.Part.createFormData("archivo",nombre,
                RequestBody.create(MediaType.parse("application/octet-stream"), bytes))
            val nuevo=repo.api.subirArchivo(repo.auth(),e.id,parte);m.update{it.copy(seleccionada=nuevo,mensaje="Documento adjuntado")};refrescar()
        }}
    fun descargar(e:EntregaRemota)=tarea{
        val body=repo.api.archivo(repo.auth(),e.id)
        val archivo=withContext(Dispatchers.IO){
            val carpeta=File(getApplication<Application>().cacheDir,"documentos").apply{mkdirs()}
            val nombre=(e.archivoNombre?:"documento.pdf").replace(Regex("[^a-zA-Z0-9._ -]"),"_")
            val f=File(carpeta,"${e.id}_$nombre");body.use{r->r.byteStream().use{input->f.outputStream().use{input.copyTo(it)}}};f
        };m.update{it.copy(archivoLocal=archivo.absolutePath)}
    }
    fun buscar(tema:String){m.update{it.copy(tema=tema,indice=0)};tarea{val c=repo.api.buscarCoincidencias(tema);m.update{it.copy(coincidencias=c)}}}
    fun siguiente(){m.update{it.copy(indice=(it.indice+1).coerceAtMost(it.coincidencias.size))}}
    fun anterior(){m.update{it.copy(indice=(it.indice-1).coerceAtLeast(0))}}
    fun aceptar(p:ProfesorResponse){val tema=m.value.tema?:return;tarea{repo.api.aceptarProfesor(repo.auth(),AsignacionRequest(p.id,tema));m.update{it.copy(coincidencias=emptyList(),mensaje="Profesor asignado. Los cambios posteriores los realiza el coordinador.")};refrescar()}}
    fun reasignar(a:AsignacionAcademica){val id=m.value.nuevoProfesor?:run{fallo("Selecciona el profesor nuevo.");return};tarea{repo.api.reasignar(repo.auth(),a.alumnoId,ReasignarRequest(id));m.update{it.copy(mensaje="Profesor reasignado")};refrescar()}}
    fun escribir(){val s=m.value;val d=s.destino?:run{fallo("Selecciona el destinatario.");return};if(s.texto.trim().length !in 1..3000){fallo("Escribe un mensaje de hasta 3000 caracteres.");return}
        tarea{repo.api.escribir(repo.auth(),EnviarMensajeRequest(d,s.texto.trim()));m.update{it.copy(texto="",mensaje="Mensaje enviado")};refrescar()}}
    fun leer(a:AvisoAcademico)=tarea{repo.api.leerAviso(repo.auth(),a.id);refrescar()}
    fun crearProfesor(){val s=m.value;val error=ReglasAcademicas.especialidades(s.principal,s.secundaria,s.tercera)?:ReglasCuenta.clave(s.claveProfesor,s.claveProfesor)
        if(error!=null){fallo(error);return};if(s.nombreProfesor.trim().length !in 3..150 || !s.correoProfesor.trim().endsWith("@profesor.esucar.cl")){fallo("Ingresa nombre y correo @profesor.esucar.cl.");return}
        tarea{repo.api.crearProfesor(repo.auth(),CrearProfesorRequest(s.nombreProfesor.trim(),s.correoProfesor.trim(),s.claveProfesor,if(s.ayudante)"AYUDANTE" else "PROFESOR",s.principal!!,s.secundaria!!,s.tercera!!));m.update{it.copy(nombreProfesor="",correoProfesor="",mensaje="Cuenta del profesor creada")};refrescar()}}
}
