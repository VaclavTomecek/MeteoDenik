package cz.utb.meteodenik.ui

import android.content.Intent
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.DetailMestaActivity
import cz.utb.meteodenik.Mesto
import cz.utb.meteodenik.R
import cz.utb.meteodenik.ZaznamUlozenReceiver

private val UKAZKOVA_MESTA = listOf(
    Mesto("Zlín", 21.4),
    Mesto("Brno", 23.1),
    Mesto("Ostrava", 19.8)
)

@Composable
fun SeznamMestObrazovka() {
    val context = LocalContext.current          // Context pro startActivity – na začátku funkce

    Scaffold { insety ->
        Column(modifier = Modifier.padding(insety).padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium
            )
            PolohaKarta(onPolohaPovolena = {})
            UKAZKOVA_MESTA.forEach { mesto ->
                RadekMesta(mesto = mesto, priKliknuti = {
                    val intent = Intent(context, DetailMestaActivity::class.java).apply {
                        putExtra(DetailMestaActivity.EXTRA_MESTO, mesto.nazev)      // data právě toho města
                        putExtra(DetailMestaActivity.EXTRA_TEPLOTA, mesto.teplota)
                    }
                    context.startActivity(intent)
                })
            }
            Button(onClick = {
                val intent = Intent(ZaznamUlozenReceiver.AKCE).apply {
                    setPackage(context.packageName)          // broadcast jen pro naši aplikaci
                    putExtra(ZaznamUlozenReceiver.EXTRA_MESTO, "Zlín")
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
            .clickable(onClick = priKliknuti)      // celý řádek reaguje na klepnutí
            .padding(16.dp)
    ) {
        Text(text = mesto.nazev, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = stringResource(R.string.teplota_format, mesto.teplota),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
