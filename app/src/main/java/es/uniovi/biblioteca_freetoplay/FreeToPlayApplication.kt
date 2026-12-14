package es.uniovi.biblioteca_freetoplay

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import es.uniovi.biblioteca_freetoplay.di.AppContainer

/** 
 * Clase principal de la app. Arranca el inyector de dependencias (AppContainer),
 * pone el tema claro/oscuro y activa el worker que baja juegos en segundo plano.
 */
class FreeToPlayApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        
        val isForceDark = container.sharedPreferences.getBoolean("force_dark_mode", false)
        AppCompatDelegate.setDefaultNightMode(
            if (isForceDark) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )

        setupWorkManager()
    }

    /** Prepara el worker para que actualice la BD cada 24 horas si hay internet. */
    private fun setupWorkManager() {
        val constraints = androidx.work.Constraints.Builder()
            .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
            .build()

        val syncRequest = androidx.work.PeriodicWorkRequestBuilder<es.uniovi.biblioteca_freetoplay.data.worker.SyncWorker>(24, java.util.concurrent.TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()

        androidx.work.WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "CatalogSyncWorker",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )

        val initialSyncRequest = androidx.work.OneTimeWorkRequestBuilder<es.uniovi.biblioteca_freetoplay.data.worker.SyncWorker>()
            .setConstraints(constraints)
            .build()
        
        androidx.work.WorkManager.getInstance(this).enqueueUniqueWork(
            "InitialCatalogSync",
            androidx.work.ExistingWorkPolicy.KEEP,
            initialSyncRequest
        )
    }
}
