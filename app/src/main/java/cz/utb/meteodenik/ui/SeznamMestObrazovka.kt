package cz.utb.meteodenik.ui

import android.content.Intent
import android.location.Location
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.DetailMestaActivity
import cz.utb.meteodenik.Mesto
import cz.utb.meteodenik.R
import cz.utb.meteodenik.ZaznamUlozenReceiver
import cz.utb.meteodenik.zjistiPolohu

private val UKAZKOVA_MESTA = listOf(
    Mesto("Zlín", 21.4),
    Mesto("Brno", 23.1),
    Mesto("Ostrava", 19.8)
)

@Composable
fun SeznamMestObrazovka() {
    val context = LocalContext.current
    var poloha by remember { mutableStateOf<Location?>(null) }
    var polohaZjistovana by remember { mutableStateOf(false) }
    var polohaNacita by remember { mutableStateOf(false) }

    Scaffold { insety ->
        Column(modifier = Modifier.padding(insety).padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = pluralStringResource(
                    R.plurals.pocet_mest, UKAZKOVA_MESTA.size, UKAZKOVA_MESTA.size
                ),
                style = MaterialTheme.typography.bodyMedium
            )
            PolohaKarta(onPolohaPovolena = {
                polohaZjistovana = true
                polohaNacita = true
                zjistiPolohu(context) { vysledek ->
                    poloha = vysledek
                    polohaNacita = false
                }
            })
            if (polohaZjistovana) {
                Text(
                    text = when {
                        polohaNacita -> stringResource(R.string.poloha_zjistuji)
                        poloha != null -> stringResource(
                            R.string.poloha_souradnice, poloha!!.latitude, poloha!!.longitude
                        )
                        else -> stringResource(R.string.poloha_nedostupna)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            UKAZKOVA_MESTA.forEach { mesto ->
                RadekMesta(mesto = mesto, priKliknuti = {
                    val intent = Intent(context, DetailMestaActivity::class.java).apply {
                        putExtra(DetailMestaActivity.EXTRA_MESTO, mesto.nazev)
                        putExtra(DetailMestaActivity.EXTRA_TEPLOTA, mesto.teplota)
                    }
                    context.startActivity(intent)
                })
            }
            Button(onClick = {
                val intent = Intent(ZaznamUlozenReceiver.AKCE).apply {
                    setPackage(context.packageName)
                    putExtra(ZaznamUlozenReceiver.EXTRA_MESTO, UKAZKOVA_MESTA.first().nazev)
                }
                context.sendBroadcast(intent)
            }) {
                Text(stringResource(R.string.poslat_zpravu))
            }
        }
    }
}

@Composable
fun RadekMesta(mesto: Mesto, priKliknuti: () -> Unit) {
    Column(
        modifier = Modifier
            .background(colorResource(R.color.pozadi_karty))
            .fillMaxWidth()
            .clickable(onClick = priKliknuti)
            .padding(16.dp)
    ) {
        Text(text = mesto.nazev, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = stringResource(R.string.teplota_format, mesto.teplota),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
