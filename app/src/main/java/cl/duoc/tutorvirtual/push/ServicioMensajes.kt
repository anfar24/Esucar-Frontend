package cl.duoc.tutorvirtual.push
import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.*
import cl.duoc.tutorvirtual.MainActivity
import cl.duoc.tutorvirtual.data.local.SesionStore
import com.google.firebase.messaging.*
import kotlinx.coroutines.flow.first

class ServicioMensajes:FirebaseMessagingService() {
    override fun onNewToken(token:String){PushRegistro.registrar(this)}
    override fun onMessageReceived(message:RemoteMessage) {
        val datos=Data.Builder().putString("titulo",message.notification?.title?:"ESUCAR")
            .putString("texto",message.notification?.body?:"Tienes un aviso académico")
            .putString("usuarioId",message.data["usuarioId"])
            .putString("avisoId",message.data["avisoId"]?:message.messageId).build()
        WorkManager.getInstance(this).enqueue(OneTimeWorkRequestBuilder<MostrarAvisoWorker>().setInputData(datos).build())
    }
}
object CanalAcademico {
    fun crear(context:Context){
        if(Build.VERSION.SDK_INT>=26) context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel("academico","Avisos académicos",NotificationManager.IMPORTANCE_DEFAULT))
    }
}
class MostrarAvisoWorker(context:Context,parametros:WorkerParameters):CoroutineWorker(context,parametros) {
    override suspend fun doWork():Result {
        val actual=SesionStore(applicationContext).usuarioId.first()?:return Result.success()
        if(inputData.getString("usuarioId")!=actual)return Result.success()
        if(Build.VERSION.SDK_INT>=33&&ContextCompat.checkSelfPermission(applicationContext,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return Result.success()
        CanalAcademico.crear(applicationContext)
        val id=(inputData.getString("avisoId")?:"esucar").hashCode()
        val intent=Intent(applicationContext,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pendiente=PendingIntent.getActivity(applicationContext,id,intent,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notificacion=NotificationCompat.Builder(applicationContext,"academico")
            .setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(inputData.getString("titulo"))
            .setContentText(inputData.getString("texto")).setContentIntent(pendiente).setAutoCancel(true).build()
        applicationContext.getSystemService(NotificationManager::class.java).notify(id,notificacion)
        return Result.success()
    }
}
