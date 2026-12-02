package cz.utb.meteodenik.ui.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.ui.mesta.popisId
import cz.utb.meteodenik.ui.mesta.textProUzivatele
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    viewModel: DetailViewModel = viewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    val mesto = stav.mesto      // null = město s daným id neexistuje

    Scaffold { insety ->
        Column(modifier = Modifier.padding(insety)) {
            if (stav.nacitaSe) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = mesto?.nazev ?: stringResource(R.string.mesto_nezname),
                    style = MaterialTheme.typography.headlineMedium
                )
                // Mám data? → ukaž je. Chyba? → hláška a Zkusit znovu (data případně zůstanou).
                stav.pocasi?.let { PocasiDetail(zaznam = it) }
                val duvod = stav.chyba
                if (duvod != null) {
                    Text(
                        text = stringResource(duvod.textProUzivatele()),
                        modifier = Modifier.padding(top = 16.dp)
                    )
                    OutlinedButton(
                        onClick = { viewModel.nactiPocasi(vynutit = true) },
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(stringResource(R.string.akce_zkusit_znovu))
                    }
                }
                Button(onClick = onZpet, modifier = Modifier.padding(top = 24.dp)) {
                    Text(stringResource(R.string.zpet))
                }
            }
        }
    }
}

@Composable
private fun PocasiDetail(zaznam: MeteoZaznam) {
    Column(modifier = Modifier.padding(top = 8.dp)) {
        Text(
            text = stringResource(
                R.string.teplota_a_stav,
                zaznam.teplotaC,
                stringResource(zaznam.stav.popisId())
            ),
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = stringResource(R.string.detail_vlhkost, zaznam.vlhkostProcent),
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(text = stringResource(R.string.detail_vitr, zaznam.rychlostVetruKmH))
        Text(
            // Formát data a času podle jazyka zařízení (např. „02.12.26 16:00“ česky).
            text = stringResource(
                R.string.detail_cas_mereni,
                zaznam.cas.format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT))
            ),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
