package cz.utb.meteodenik

import android.app.Application
import android.os.StrictMode
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp                                                 // z lekce 12
class MeteoAplikace : Application(), Configuration.Provider {   // NOVÉ: Configuration.Provider

    @Inject lateinit var workerFactory: HiltWorkerFactory        // NOVÉ

    override fun onCreate() {                                    // z konceptu 1
        super.onCreate()                                         // tady proběhne injekce polí
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder()
                    .detectDiskReads()
                    .detectDiskWrites()
                    .detectNetwork()
                    .penaltyLog()
                    .penaltyDeathOnNetwork()   // síť na hlavním vlákně dál shodí aplikaci
                    .build()
            )
        }
    }

    override val workManagerConfiguration: Configuration         // NOVÉ
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
