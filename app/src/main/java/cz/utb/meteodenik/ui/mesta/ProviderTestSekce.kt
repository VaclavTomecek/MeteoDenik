package cz.utb.meteodenik.ui.mesta

import android.content.ContentUris
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.MestaKontrakt
import cz.utb.meteodenik.data.MestoZProvideru

/** Cvičení 10.2: tři dotazy na vlastní MestaProvider a výsledek pod nimi. */
@Composable
fun ProviderTestSekce(viewModel: ProviderTestViewModel = hiltViewModel()) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { viewModel.otestuj() }) {
                Text(stringResource(R.string.provider_vsechna_mesta))
            }
            Button(onClick = {
                viewModel.otestuj(ContentUris.withAppendedId(MestaKontrakt.URI_MESTA, 2L))
            }) {
                Text(stringResource(R.string.provider_mesto_2))
            }
            Button(onClick = {
                viewModel.otestuj("content://${MestaKontrakt.AUTHORITY}/pocasi".toUri())
            }) {
                Text(stringResource(R.string.provider_neznama_cesta))
            }
        }
        stav.chyba?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }
        stav.mesta?.let { mesta ->
            Text(
                text = if (mesta.isEmpty()) stringResource(R.string.provider_zadna_mesta)
                else mesta.map { radekMesta(it) }.joinToString("\n")
            )
        }
    }
}

@Composable
private fun radekMesta(m: MestoZProvideru): String =
    if (m.teplota != null) stringResource(R.string.provider_radek_teplota, m.id, m.nazev, m.teplota)
    else stringResource(R.string.provider_radek_bez_mereni, m.id, m.nazev)
