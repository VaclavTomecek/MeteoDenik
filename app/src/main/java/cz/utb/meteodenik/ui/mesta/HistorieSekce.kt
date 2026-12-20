package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R

@Composable
fun HistorieSekce(viewModel: HistorieViewModel = hiltViewModel()) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Button(onClick = viewModel::nactiHistorii, enabled = !stav.nacitaSe) {
            Text(stringResource(R.string.historie_nacti))
        }
        when {
            stav.nacitaSe -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            stav.chyba != null -> Text(
                text = stringResource(R.string.historie_chyba, stav.chyba!!),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
            stav.hodnoty.isNotEmpty() -> Text(
                text = stav.hodnoty.joinToString("  ") { "%.1f".format(it) },
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
