package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.MestaZdroj
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"

class MestaViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val vybraneMestoId: StateFlow<Int?> =
        savedStateHandle.getStateFlow<Int?>(KLIC_VYBRANE_MESTO, null)

    private val _uiState = MutableStateFlow(MestaUiState())
    val uiState: StateFlow<MestaUiState> = _uiState.asStateFlow()

    init {
        // seznam drží MestaZdroj (čte z něj i detail), výběr SavedStateHandle; tady se skládají do UiState
        viewModelScope.launch {
            combine(MestaZdroj.mesta, vybraneMestoId) { seznam, vybraneId -> seznam to vybraneId }
                .collect { (seznam, vybraneId) ->
                    _uiState.update { it.copy(mesta = seznam, vybraneMestoId = vybraneId) }
                }
        }
    }

    fun vyberMesto(id: Int) {
        savedStateHandle[KLIC_VYBRANE_MESTO] = id
    }

    // vrací true, když se město přidalo a UI může vyčistit pole
    fun pridejMesto(nazev: String): Boolean {
        val novyNazev = nazev.trim()
        if (novyNazev.isEmpty()) return false

        val jeDuplikat = MestaZdroj.mesta.value.any { it.nazev.trim().equals(novyNazev, ignoreCase = true) }
        if (jeDuplikat) {
            _uiState.update { it.copy(chyba = R.string.mesto_duplikat) }
            return false
        }

        MestaZdroj.pridej(novyNazev)
        zrusChybu()
        return true
    }

    fun zrusChybu() {
        _uiState.update { it.copy(chyba = null) }
    }

    fun smazMesto(id: Int) {
        MestaZdroj.smaz(id)
        zrusChybu()     // smazané město mohlo být právě to duplicitní
        // id smazaného města může dostat nové město; to nesmí být rovnou vybrané
        if (vybraneMestoId.value == id) {
            savedStateHandle.set<Int>(KLIC_VYBRANE_MESTO, null)
        }
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("Stav", "onCleared")
    }
}
