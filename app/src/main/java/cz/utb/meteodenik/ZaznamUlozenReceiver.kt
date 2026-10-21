package cz.utb.meteodenik

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

private const val TAG = "Cyklus"

class ZaznamUlozenReceiver(
    private val priPrijeti: (String) -> Unit
) : BroadcastReceiver() {

    companion object {
        const val AKCE = "cz.utb.meteodenik.ZAZNAM_ULOZEN"
        const val EXTRA_MESTO = "cz.utb.meteodenik.MESTO"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val mesto = intent.getStringExtra(EXTRA_MESTO) ?: "?"
        Log.d(TAG, "Receiver  onReceive  mesto=$mesto")
        priPrijeti(mesto)
    }
}
