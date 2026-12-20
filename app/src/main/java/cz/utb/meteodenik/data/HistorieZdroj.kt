package cz.utb.meteodenik.data

import android.util.Log
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import kotlin.random.Random

class HistorieZdroj @Inject constructor(
    @Named("io") private val ioDispatcher: CoroutineDispatcher
) {
    /** Main-safe: blokující práce běží na IO vlákně, volat se smí odkudkoli. */
    suspend fun tydenniHistorie(nazevMesta: String): List<Double> = withContext(ioDispatcher) {
        Log.d("Historie", "withContext začátek: ${Thread.currentThread().name}")
        try {
            // Simulace blokující knihovny třetí strany, kterou nemůžeme přepsat – proto Dispatchers.IO.
            Thread.sleep(2000)
            if (Random.nextInt(4) == 0) error("Historie není k dispozici")
            List(7) { Random.nextDouble(-5.0, 28.0) }
        } finally {
            Log.d("Historie", "withContext konec: ${Thread.currentThread().name}")   // i při chybě
        }
    }
}
