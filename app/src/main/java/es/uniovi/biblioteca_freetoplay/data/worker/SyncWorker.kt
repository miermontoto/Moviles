package es.uniovi.biblioteca_freetoplay.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import es.uniovi.biblioteca_freetoplay.FreeToPlayApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Worker que sincroniza los juegos en segundo plano cada 24 horas. */
class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        return@withContext try {
            val appContainer = (applicationContext as FreeToPlayApplication).container
            appContainer.gameRepository.syncCatalog(forceSync = true)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
