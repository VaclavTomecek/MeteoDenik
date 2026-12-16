package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkManager
import cz.utb.meteodenik.R
import cz.utb.meteodenik.prace.Planovac

/** Cvičení 9.2: naplánování HistorieWorkeru a živý stav úlohy – bez Contextu ve ViewModelu. */
@Composable
fun HistorieUloha(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val workManager = remember(context) { WorkManager.getInstance(context) }
    // remember: jinak by každá rekompozice vytvořila nový Flow a sběr by začínal znovu.
    val ulohy by remember(workManager) {
        workManager.getWorkInfosForUniqueWorkFlow(Planovac.JMENO_HISTORIE)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val stav = ulohy.firstOrNull()?.state?.name ?: "—"

    Column(modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Button(onClick = { Planovac.naplanujHistorii(context) }) {
            Text(stringResource(R.string.historie_naplanovat))
        }
        Text(
            text = stringResource(R.string.historie_stav_ulohy, stav),
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
