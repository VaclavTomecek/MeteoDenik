package cz.utb.meteodenik.data.remote

import cz.utb.meteodenik.data.remote.dto.AktualneDto
import cz.utb.meteodenik.data.remote.dto.GeoMistoDto
import cz.utb.meteodenik.data.remote.dto.JednotkyDto
import cz.utb.meteodenik.data.remote.dto.PredpovedDto
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MapovaniTest {

    private fun predpoved(teplota: Double = 5.0, vlhkost: Int = 80, vitr: Double = 10.0) = PredpovedDto(
        latitude = 49.2, longitude = 17.7, timezone = "Europe/Prague", elevation = 230.0,
        jednotky = JednotkyDto(teplota = "°C", vitr = "km/h"),
        current = AktualneDto(
            time = "2026-12-20T12:00", interval = 900, teplotaC = teplota,
            vlhkostProcent = vlhkost, kodPocasi = 3, rychlostVetruKmH = vitr
        )
    )

    private fun misto(nazev: String = "Zlín", sirka: Double = 49.2, delka: Double = 17.7) =
        GeoMistoDto(id = 1, name = nazev, latitude = sirka, longitude = delka)

    @Test
    fun platnaPredpovedSeNamapuje() {
        assertEquals(5.0, predpoved().toDomain().teplotaC, 0.0)
    }

    @Test(expected = SerializationException::class)
    fun vlhkostNad100JeNeplatnaOdpoved() {
        predpoved(vlhkost = 250).toDomain()
    }

    @Test(expected = SerializationException::class)
    fun nesmyslnaTeplotaJeNeplatnaOdpoved() {
        predpoved(teplota = 1e9).toDomain()
    }

    @Test(expected = SerializationException::class)
    fun zapornyVitrJeNeplatnaOdpoved() {
        predpoved(vitr = -1.0).toDomain()
    }

    @Test
    fun mistoMimoRozsahNeboSDlouhymNazvemSeVyradi() {
        assertTrue(misto().jePlatne())
        assertFalse(misto(sirka = 91.0).jePlatne())
        assertFalse(misto(delka = -181.0).jePlatne())
        assertFalse(misto(nazev = " ").jePlatne())
        assertFalse(misto(nazev = "x".repeat(101)).jePlatne())
    }
}
