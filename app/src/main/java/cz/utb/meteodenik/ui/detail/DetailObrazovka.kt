package cz.utb.meteodenik.ui.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.ui.VyberObrazkuProMesto
import cz.utb.meteodenik.ui.mesta.popisId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    val mesto = stav.mesto      // null = město s daným id neexistuje
    val obrazekVm: ObrazekMestaViewModel = hiltViewModel()

    Scaffold { insety ->
        Column(modifier = Modifier.padding(insety)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = mesto?.nazev ?: stringResource(R.string.mesto_nezname),
                    style = MaterialTheme.typography.headlineMedium
                )
                // Poslední měření z databáze; obnovu (a její chyby) řeší seznam.
                stav.pocasi?.let { PocasiDetail(zaznam = it) }
                mesto?.let { m ->
                    val mestoId = m.id
                    val adresa by remember(mestoId) { obrazekVm.adresa(mestoId) }
                        .collectAsStateWithLifecycle(initialValue = null)
                    VyberObrazkuProMesto(
                        ulozenaAdresa = adresa,
                        onVybrano = { uri -> obrazekVm.uloz(mestoId, uri.toString()) }
                    )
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
