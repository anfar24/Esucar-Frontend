package cl.duoc.tutorvirtual.viewmodel
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.tutorvirtual.data.local.AppDatabase
import cl.duoc.tutorvirtual.data.local.SesionStore
import cl.duoc.tutorvirtual.data.remote.RetrofitClient
import cl.duoc.tutorvirtual.data.repository.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

data class CuentaEstado(
    val nombre:String="",val correo:String="",val codigo:String="",val claveActual:String="",
    val nueva:String="",val confirmacion:String="",val cargando:Boolean=false,
    val mensaje:String?=null,val error:Boolean=false,val terminado:Boolean=false,val codigoVisible:String?=null
)
object ReglasCuenta {
    fun clave(nueva:String,confirmacion:String):String? = when {
        nueva.length !in 8..64 -> "La contraseÃ±a debe tener de 8 a 64 caracteres."
        nueva.toByteArray(Charsets.UTF_8).size>72 -> "La contraseÃ±a supera 72 bytes."
        nueva!=confirmacion -> "Las contraseÃ±as no coinciden."
        else -> null
    }
    fun perfil(nombre:String,correo:String):String? = when {
        nombre.trim().length !in 3..150 -> "Ingresa un nombre de 3 a 150 caracteres."
        !Regex("""^[^@\s]+@(alumno|profesor)\.esucar\.cl$""",RegexOption.IGNORE_CASE).matches(correo.trim()) -> "Usa tu correo institucional de prueba."
        else -> null
    }
}
class CuentaViewModel(application:Application):AndroidViewModel(application) {
    private val repo=CuentaRepository(RetrofitClient.api,SesionStore(application),AppDatabase.obtener(application).usuarioDao())
    private val mutable=MutableStateFlow(CuentaEstado())
    val estado=mutable.asStateFlow()
    fun nombre(v:String){mutable.update{it.copy(nombre=v,mensaje=null)}}
    fun correo(v:String){mutable.update{it.copy(correo=v,codigo="",codigoVisible=null,mensaje=null)}}
    fun codigo(v:String){mutable.update{it.copy(codigo=v)}}
    fun actual(v:String){mutable.update{it.copy(claveActual=v)}}
    fun nueva(v:String){mutable.update{it.copy(nueva=v)}}
    fun confirmar(v:String){mutable.update{it.copy(confirmacion=v)}}
    private fun error(msg:String){mutable.update{it.copy(mensaje=msg,error=true)}}
    private fun tarea(block:suspend()->Unit) {
        if(mutable.value.cargando)return
        mutable.update{it.copy(cargando=true,mensaje=null,error=false)}
        viewModelScope.launch {
            try{block()}catch(e:CancellationException){throw e}
            catch(e:Exception){error(mensajeRed(e));if(e is retrofit2.HttpException&&e.code()==401)repo.limpiar()}
            finally{mutable.update{it.copy(cargando=false)}}
        }
    }
    fun cargar()=tarea{val u=repo.cargar();mutable.update{it.copy(nombre=u.nombre,correo=u.correo)}}
    fun guardar(){val s=mutable.value;val e=ReglasCuenta.perfil(s.nombre,s.correo);if(e!=null){error(e);return}
        tarea{repo.editar(s.nombre,s.correo);mutable.update{it.copy(mensaje="Perfil actualizado. Si cambiaste el correo, inicia sesiÃ³n nuevamente.")}}}
    fun cambiar(){val s=mutable.value;val e=ReglasCuenta.clave(s.nueva,s.confirmacion);if(e!=null){error(e);return}
        if(s.claveActual.isBlank()){error("Ingresa la contraseÃ±a actual.");return}
        tarea{repo.cambiar(s.claveActual,s.nueva);mutable.update{it.copy(claveActual="",nueva="",confirmacion="",terminado=true,mensaje="ContraseÃ±a actualizada. Inicia sesiÃ³n nuevamente.")}}}
    fun pedir(){val s=mutable.value;if(s.correo.isBlank()){error("Ingresa el correo de la cuenta.");return}
        tarea{val r=repo.pedir(s.correo);mutable.update{it.copy(mensaje=r.mensaje,codigoVisible=r.codigoSimulado?:it.codigoVisible,codigo=r.codigoSimulado?:it.codigo)}}}
    fun restablecer(){val s=mutable.value;val e=ReglasCuenta.clave(s.nueva,s.confirmacion);if(e!=null){error(e);return}
        if(s.codigo.isBlank()){error("Ingresa el cÃ³digo de recuperaciÃ³n.");return}
        tarea{repo.restablecer(s.codigo,s.nueva);mutable.update{it.copy(codigo="",codigoVisible=null,nueva="",confirmacion="",terminado=true,mensaje="Acceso recuperado. Vuelve al inicio de sesiÃ³n.")}}}
}
