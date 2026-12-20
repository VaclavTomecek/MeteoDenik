package cz.utb.meteodenik.data.remote

import cz.utb.meteodenik.data.remote.dto.GeoMistoDto
import cz.utb.meteodenik.data.remote.dto.PredpovedDto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.NalezeneMesto
import cz.utb.meteodenik.model.StavPocasi
import kotlinx.serialization.SerializationException
import java.time.LocalDateTime

/** Hodnoty mimo fyzikálně možný rozsah znamenají neplatnou odpověď, ne měření. */
internal fun PredpovedDto.toDomain(): MeteoZaznam {
    over(current.teplotaC in -100.0..70.0) { "teplota ${current.teplotaC} °C" }
    over(current.vlhkostProcent in 0..100) { "vlhkost ${current.vlhkostProcent} %" }
    over(current.rychlostVetruKmH in 0.0..500.0) { "vítr ${current.rychlostVetruKmH} km/h" }
    return MeteoZaznam(
        cas = LocalDateTime.parse(current.time),
        teplotaC = current.teplotaC,
        vlhkostProcent = current.vlhkostProcent,
        rychlostVetruKmH = current.rychlostVetruKmH,
        stav = wmoNaStav(current.kodPocasi)
    )
}

private const val MAX_DELKA_NAZVU = 100

/** Místo z geokódování, které se smí uložit do databáze. */
internal fun GeoMistoDto.jePlatne(): Boolean =
    name.isNotBlank() && name.length <= MAX_DELKA_NAZVU &&
        (admin1?.length ?: 0) <= MAX_DELKA_NAZVU &&
        (country?.length ?: 0) <= MAX_DELKA_NAZVU &&
        latitude in -90.0..90.0 && longitude in -180.0..180.0

private inline fun over(podminka: Boolean, popis: () -> String) {
    if (!podminka) throw SerializationException("Hodnota mimo rozsah: ${popis()}")
}

internal fun GeoMistoDto.toDomain(): NalezeneMesto = NalezeneMesto(
    nazev = name,
    kraj = admin1,
    stat = country,
    sirka = latitude,
    delka = longitude
)

/** WMO Weather interpretation codes (WW) podle open-meteo.com/en/docs, ověřeno 31. 8. 2026. */
private fun wmoNaStav(kod: Int): StavPocasi = when (kod) {
    0 -> StavPocasi.JASNO
    1, 2 -> StavPocasi.POLOJASNO
    3 -> StavPocasi.ZATAZENO
    45, 48 -> StavPocasi.MLHA
    51, 53, 55, 56, 57 -> StavPocasi.MRHOLENI
    61, 63, 65, 66, 67 -> StavPocasi.DEST
    71, 73, 75, 77 -> StavPocasi.SNEZENI
    80, 81, 82, 85, 86 -> StavPocasi.PREHANKY
    95, 96, 99 -> StavPocasi.BOURKA
    else -> StavPocasi.NEZNAMY
}
