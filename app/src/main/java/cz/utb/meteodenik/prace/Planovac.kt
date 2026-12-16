package cz.utb.meteodenik.prace

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

object Planovac {
    const val JMENO_DENNI_AKTUALIZACE = "denni-aktualizace"

    fun naplanujDenniAktualizaci(context: Context) {
        val podminky = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()
        val pozadavek = PeriodicWorkRequestBuilder<AktualizaceWorker>(
            repeatInterval = 15, repeatIntervalTimeUnit = TimeUnit.MINUTES   // na zkoušku; jinak 1, TimeUnit.DAYS
        )
            .setConstraints(podminky)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag("meteo")
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            JMENO_DENNI_AKTUALIZACE,
            ExistingPeriodicWorkPolicy.UPDATE,
            pozadavek
        )
    }

    fun aktualizujHned(context: Context) {
        val pozadavek = OneTimeWorkRequestBuilder<AktualizaceWorker>()
            .setInputData(workDataOf(AktualizaceWorker.KLIC_VYNUTIT to true))
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .addTag("meteo")
            .build()
        WorkManager.getInstance(context).enqueue(pozadavek)
    }
}
