package cz.utb.meteodenik.ui.mesta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.model.NalezeneMesto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HledaniUiState(
    val dotaz: String = "",
    val vysledky: List<NalezeneMesto> = emptyList(),
    val hledaSe: Boolean = false,
    val nicNenalezeno: Boolean = false,
    val chyba: DuvodSelhani? = null
)

/** Vyhledání města přes geokódování a jeho uložení do databáze. */
@HiltViewModel
class HledaniViewModel @Inject constructor(
    private val repository: MeteoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HledaniUiState())
    val uiState: StateFlow<HledaniUiState> = _uiState.asStateFlow()

    fun zmenDotaz(dotaz: String) {
        _uiState.update { it.copy(dotaz = dotaz) }
    }

    fun hledej() {
        val dotaz = _uiState.value.dotaz.trim()
        if (dotaz.length < 2) return                 // API chce aspoň 2 znaky
        viewModelScope.launch {
            _uiState.update { it.copy(hledaSe = true, chyba = null, nicNenalezeno = false) }
            when (val v = repository.najdiMesta(dotaz)) {
                is VysledekSite.Uspech -> _uiState.update {
                    it.copy(hledaSe = false, vysledky = v.data, nicNenalezeno = v.data.isEmpty())
                }
                is VysledekSite.Selhani -> _uiState.update {
                    it.copy(hledaSe = false, vysledky = emptyList(), chyba = v.duvod)
                }
            }
        }
    }

    /** Jen zápis do databáze. Seznam měst se doplní sám – sleduje ji přes Flow. */
    fun pridej(nalezene: NalezeneMesto) {
        viewModelScope.launch { repository.pridejMesto(nalezene) }
        _uiState.value = HledaniUiState()            // vyčistit pole i výsledky
    }
}
