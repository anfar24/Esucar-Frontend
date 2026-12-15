package cl.duoc.tutorvirtual.data.repository
import cl.duoc.tutorvirtual.data.local.SesionStore
import cl.duoc.tutorvirtual.data.remote.ApiService
import cl.duoc.tutorvirtual.data.remote.BorradorRequest
import kotlinx.coroutines.flow.first
class AcademicoRepository(val api:ApiService,private val sesion:SesionStore) {
    suspend fun auth():String="Bearer "+(sesion.token.first()?:throw java.io.IOException("Inicia sesión nuevamente"))
    suspend fun crear(titulo:String,contenido:String)=api.crearEntrega(auth(),BorradorRequest(titulo,contenido))
}
