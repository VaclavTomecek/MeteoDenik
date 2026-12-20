package cz.utb.meteodenik.ui

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.nactiBitmapu
import kotlinx.coroutines.CancellationException

@Composable
fun VyberObrazkuProMesto(
    ulozenaAdresa: String?,                       // to, co jsme si zapamatovali dřív
    onVybrano: (Uri) -> Unit
) {
    val context = LocalContext.current
    val vyber = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()    // vstup je Array<String> MIME typů
    ) { uri: Uri? ->
        if (uri != null) {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            onVybrano(uri)
        }
    }
    Column {
        Button(onClick = { vyber.launch(arrayOf("image/*")) }) {
            Text(stringResource(R.string.vyber_obrazek))
        }
        if (ulozenaAdresa != null) {
            NahledObrazku(uri = ulozenaAdresa.toUri())
        }
    }
}

@Composable
fun NahledObrazku(uri: Uri) {
    val context = LocalContext.current
    var bitmapa by remember(uri) { mutableStateOf<Bitmap?>(null) }
    var chyba by remember(uri) { mutableStateOf<String?>(null) }

    // Nová adresa = nové načtení; při odchodu z obrazovky se načítání zruší samo.
    LaunchedEffect(uri) {
        try {
            bitmapa = nactiBitmapu(context, uri)
        } catch (e: CancellationException) {
            throw e                                 // zrušení korutiny nepolykat
        } catch (e: Exception) {                    // typicky SecurityException bez trvalého grantu
            Log.e("NahledObrazku", "Obrázek nelze načíst: ${e.javaClass.simpleName}")
            chyba = e.javaClass.simpleName
        }
    }

    bitmapa?.let {
        Image(
            bitmap = it.asImageBitmap(),
            contentDescription = stringResource(R.string.obrazek_mesta),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth()
                .heightIn(max = 220.dp)
        )
    }
    chyba?.let {
        Text(
            text = it,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
