package cz.utb.meteodenik.ui.mesta

import android.content.ContentUris
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.MestaKontrakt
import cz.utb.meteodenik.prace.Planovac

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    viewModel: MestaViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current                  // Context do ViewModelu nedáváme (lekce 08)
    val providerVm: ProviderTestViewModel = hiltViewModel()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.mesta_titulek)) },
                actions = {
                    // Přepnutí jen zapíše do DataStore; seznam přepočítá combine ve ViewModelu.
                    TextButton(onClick = viewModel::prepniJednotku) {
                        Text(stringResource(R.string.prepnout_jednotky))
                    }
                    // Gesto uživatele = vynucená obnova.
                    TextButton(onClick = { viewModel.obnov(vynutit = true) }) {
                        Text(stringResource(R.string.akce_obnovit))
                    }
                    TlacitkoExportCsv(stav.mesta)
                }
            )
        }
    ) { insety ->
        Column(modifier = Modifier.padding(insety)) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { Planovac.naplanujDenniAktualizaci(context) }) { Text("Naplánovat aktualizaci") }
                Button(onClick = { Planovac.aktualizujHned(context) }) { Text("Aktualizovat hned") }
            }
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { providerVm.otestuj() }) { Text("Seznam") }
                Button(onClick = {
                    providerVm.otestuj(ContentUris.withAppendedId(MestaKontrakt.URI_MESTA, 2L))
                }) { Text("Id 2") }
                Button(onClick = {
                    providerVm.otestuj("content://cz.utb.meteodenik.provider/pocasi".toUri())
                }) { Text("Neznámé") }
            }
            HistorieUloha()                          // cvičení 9.2: naplánování + stav úlohy
            HledaniMest()                            // přidání města: síť → Room → seznam sám
            HistorieSekce()                          // cvičení 9.1: main-safe načtení historie
            SeznamMestObsah(
                stav = stav,
                onZkusitZnovu = { viewModel.obnov(vynutit = true) },
                onMestoKliknuto = onMestoKliknuto    // navigace na detail z lekce 08
            )
        }
    }
}
