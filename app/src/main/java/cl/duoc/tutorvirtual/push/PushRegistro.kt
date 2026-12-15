package cl.duoc.tutorvirtual.push
import android.content.Context
import androidx.work.*
import com.google.firebase.messaging.FirebaseMessaging
import cl.duoc.tutorvirtual.data.local.SesionStore
import cl.duoc.tutorvirtual.data.remote.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await

object PushRegistro {
    fun registrar(context:Context) {
        val trabajo=OneTimeWorkRequestBuilder<RegistrarDispositivoWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()).build()
        WorkManager.getInstance(context).enqueueUniqueWork("esucar-registro-push",ExistingWorkPolicy.REPLACE,trabajo)
    }
}
class RegistrarDispositivoWorker(context:Context,parametros:WorkerParameters):CoroutineWorker(context,parametros) {
    override suspend fun doWork():Result {
        val sesion=SesionStore(applicationContext)
        val credencial=sesion.token.first()?:return Result.success()
        return try {
            val dispositivo=FirebaseMessaging.getInstance().token.await()
            if(sesion.token.first()!=credencial)return Result.success()
            RetrofitClient.api.registrarDispositivo("Bearer $credencial",DispositivoRequest(dispositivo))
            Result.success()
        }catch(e:retrofit2.HttpException){if(e.code()==401||e.code()==403)Result.success() else if(runAttemptCount<5)Result.retry() else Result.failure()}
        catch(e:kotlinx.coroutines.CancellationException){throw e}
        catch(e:Exception){if(runAttemptCount<5)Result.retry() else Result.failure()}
    }
}
