package cl.duoc.tutorvirtual.data.remote

data class LoginRequest(val correo: String, val password: String)

data class RegistroRequest(val nombre: String, val correo: String, val password: String)

data class UsuarioResponse(val id: Long, val nombre: String, val correo: String, val rol: String)

data class LoginResponse(val token: String, val usuario: UsuarioResponse)

data class ProfesorResponse(
    val id: Long,
    val nombre: String,
    val especialidadPrincipal: String,
    val especialidadSecundaria: String,
    val especialidadTerciaria: String,
    val cuposDisponibles: Int
)

data class CoincidenciaResponse(val profesor: ProfesorResponse, val puntaje: Int, val motivo: String)

data class AsignacionRequest(val profesorId: Long, val tema: String)

data class AsignacionResponse(val alumnoId: Long, val profesorId: Long, val nombreProfesor: String, val tema: String)

data class PerfilProfesorRequest(
    val especialidadPrincipal: String,
    val especialidadSecundaria: String,
    val especialidadTerciaria: String,
    val cuposDisponibles: Int
)
data class EditarCuentaRequest(val nombre: String, val correo: String?)
data class CambiarClaveRequest(val passwordActual: String, val passwordNueva: String)
data class RecuperarClaveRequest(val correo: String)
data class RestablecerClaveRequest(val token: String, val passwordNueva: String)
data class MensajeResponse(val mensaje: String)
data class RecuperacionResponse(val mensaje: String, val codigoSimulado: String? = null, val venceEn: String? = null)

data class EntregaRemota(val id:Long,val version:Long,val alumnoId:Long,val alumnoNombre:String,val titulo:String,val contenido:String,val estado:String,val correcciones:String?,val nota:Double?,val actualizadoEn:String,val archivoNombre:String?)
data class BorradorRequest(val titulo:String,val contenido:String,val version:Long?=null)
data class RevisionRequest(val comentario:String,val nota:Double?,val aprobar:Boolean)
data class AsignacionAcademica(val alumnoId:Long,val alumnoNombre:String,val profesorId:Long,val nombreProfesor:String,val tema:String,val ayudanteId:Long?,val nombreAyudante:String?)
data class ReasignarRequest(val profesorId:Long)
data class ContactoAcademico(val id:Long,val nombre:String,val rol:String)
data class MensajeAcademico(val id:Long,val remitenteId:Long,val destinatarioId:Long,val texto:String,val creadoEn:String)
data class EnviarMensajeRequest(val destinatarioId:Long,val texto:String)
data class AvisoAcademico(val id:Long,val usuarioId:Long,val titulo:String,val texto:String,val entregaId:Long?,val leido:Boolean,val creadoEn:String)
data class DispositivoRequest(val token:String)
data class CrearProfesorRequest(val nombre:String,val correo:String,val password:String,val rol:String,val especialidadPrincipal:String,val especialidadSecundaria:String,val especialidadTerciaria:String)
