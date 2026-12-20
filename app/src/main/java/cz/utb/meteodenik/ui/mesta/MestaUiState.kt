package cz.utb.meteodenik.ui.mesta

import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.MestoSPocasim

data class MestaUiState(
    val mesta: List<MestoSPocasim> = emptyList(),
    val jednotka: JednotkaTeploty = JednotkaTeploty.CELSIUS,   // NOVÉ v lekci 12: z DataStore
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null      // ZMĚNA proti lekci 08: výčet, ne Int
)
