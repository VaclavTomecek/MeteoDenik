package cz.utb.meteodenik

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat

private const val TAG = "Poloha"

// Výsledek je null, pokud je vypnuté oprávnění na polohu
fun zjistiPolohu(context: Context, priVysledku: (Location?) -> Unit) {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        != PackageManager.PERMISSION_GRANTED
    ) {
        priVysledku(null)
        return
    }

    val spravce = context.getSystemService(LocationManager::class.java)
    val poskytovatel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        LocationManager.FUSED_PROVIDER
    } else {
        LocationManager.NETWORK_PROVIDER
    }
    if (!LocationManagerCompat.isLocationEnabled(spravce) || !spravce.isProviderEnabled(poskytovatel)) {
        Log.d(TAG, "zjistiPolohu  poloha je vypnutá   (poskytovatel = $poskytovatel)")
        priVysledku(null)
        return
    }

    zeptejSe(context, spravce, poskytovatel) { poloha ->
        if (poloha != null || !spravce.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            priVysledku(poloha)
        } else {

            zeptejSe(context, spravce, LocationManager.GPS_PROVIDER, priVysledku)
        }
    }
}

private fun zeptejSe(
    context: Context,
    spravce: LocationManager,
    poskytovatel: String,
    priVysledku: (Location?) -> Unit
) {
    try {
        LocationManagerCompat.getCurrentLocation(
            spravce, poskytovatel, null as CancellationSignal?, ContextCompat.getMainExecutor(context)
        ) { poloha: Location? ->
            val vysledek = poloha ?: spravce.getLastKnownLocation(poskytovatel)    // čerstvá, jinak poslední známá
            Log.d(TAG, "zjistiPolohu  výsledek   (poskytovatel = $poskytovatel, nalezeno = ${vysledek != null})")
            priVysledku(vysledek)
        }
    } catch (e: SecurityException) {                    // oprávnění mezitím odebráno
        Log.d(TAG, "zjistiPolohu  bez oprávnění   (poskytovatel = $poskytovatel)")
        priVysledku(null)
    }
}
