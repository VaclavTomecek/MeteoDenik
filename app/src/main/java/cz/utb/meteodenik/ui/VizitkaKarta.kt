package cz.utb.meteodenik.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

@Composable
fun VizitkaKarta(
    jmeno: String,
    obor: String,
    email: String,
    modifier: Modifier = Modifier
) {
    // stringResource je @Composable, uvnitř bloku semantics { } ho volat nejde
    val avatarPopis = stringResource(R.string.vizitka_avatar_popis, jmeno)
    val emailPopis = stringResource(R.string.vizitka_email_popis, email)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .semantics { contentDescription = avatarPopis },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = inicialy(jmeno),
                    // Bez tohoto by TalkBack přečetl kromě jména i samotné iniciály
                    modifier = Modifier.clearAndSetSemantics { },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // weight(1f) = zbytek šířky vedle avataru; text se láme uvnitř karty
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = jmeno,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = obor,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = email,
                    modifier = Modifier.semantics { contentDescription = emailPopis },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** První písmeno prvního a posledního slova; tituly zakončené tečkou přeskočí. */
private fun inicialy(jmeno: String): String {
    val slova = jmeno.split(" ").filter { it.isNotBlank() && !it.endsWith(".") }
    return listOfNotNull(slova.firstOrNull(), slova.drop(1).lastOrNull())
        .joinToString("") { it.take(1).uppercase() }
}

@Preview(name = "Vizitka — světlá", widthDp = 360)
@Preview(name = "Vizitka — tmavá", widthDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VizitkaKartaPreview() {
    MeteoDenikTheme {
        Surface {
            VizitkaKarta(
                jmeno = "Jana Nováková",
                obor = "Softwarové inženýrství, 2. ročník",
                email = "j_novakova@example.com",
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(name = "Vizitka — velké písmo", widthDp = 360, fontScale = 1.5f)
@Composable
private fun VizitkaKartaVelkePismoPreview() {
    MeteoDenikTheme {
        Surface {
            VizitkaKarta(
                jmeno = "Ing. Maxmiliána Nejedlá-Vyskočilová",
                obor = "Informační technologie a softwarové inženýrství, 2. ročník",
                email = "maxmiliana.nejedla-vyskocilova@example.com",
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
