package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.NalezeneMesto

@Composable
fun HledaniMest(
    modifier: Modifier = Modifier,
    viewModel: HledaniViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = stav.dotaz,
                onValueChange = viewModel::zmenDotaz,
                label = { Text(stringResource(R.string.hledani_napoveda)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { viewModel.hledej() }),
                modifier = Modifier.weight(1f)
            )
            Button(onClick = viewModel::hledej, modifier = Modifier.padding(start = 8.dp)) {
                Text(stringResource(R.string.akce_hledat))
            }
        }
        if (stav.hledaSe) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
        }
        stav.chyba?.let { duvod ->
            Text(
                text = stringResource(duvod.textProUzivatele()),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        if (stav.nicNenalezeno) {
            Text(
                text = stringResource(R.string.hledani_nic_nenalezeno),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        stav.vysledky.forEach { nalezene ->
            NalezeneMestoRadek(nalezene = nalezene, onPridat = { viewModel.pridej(nalezene) })
        }
    }
}

@Composable
private fun NalezeneMestoRadek(nalezene: NalezeneMesto, onPridat: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPridat)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = nalezene.nazev, style = MaterialTheme.typography.bodyLarge)
            // „Zlínský kraj, Česko“ – chybějící části se vynechají
            val podrobnosti = listOfNotNull(nalezene.kraj, nalezene.stat).joinToString(", ")
            if (podrobnosti.isNotEmpty()) {
                Text(text = podrobnosti, style = MaterialTheme.typography.bodySmall)
            }
        }
        Text(
            text = stringResource(R.string.mesto_pridat),
            color = MaterialTheme.colorScheme.primary
        )
    }
}
