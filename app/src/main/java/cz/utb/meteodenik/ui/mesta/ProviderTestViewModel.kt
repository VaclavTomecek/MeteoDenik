package cz.utb.meteodenik.ui.mesta

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MestaKontrakt
import cz.utb.meteodenik.data.MestaProviderKlient
import cz.utb.meteodenik.data.MestoZProvideru
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Výsledek posledního dotazu: buď seznam měst, nebo text výjimky. */
data class ProviderTestUiState(
    val mesta: List<MestoZProvideru>? = null,   // null = zatím se nic nečetlo
    val chyba: String? = null
)

/** Nedostává ContentResolver ani Context – ty zná jen MestaProviderKlient v datové vrstvě. */
@HiltViewModel
class ProviderTestViewModel @Inject constructor(
    private val klient: MestaProviderKlient
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProviderTestUiState())
    val uiState: StateFlow<ProviderTestUiState> = _uiState.asStateFlow()

    fun otestuj(uri: Uri = MestaKontrakt.URI_MESTA) {
        viewModelScope.launch {
            Log.d("Provider", "Typ: ${klient.typ(uri)}")
            _uiState.value = try {
                ProviderTestUiState(mesta = klient.precti(uri))
            } catch (e: IllegalArgumentException) {   // neznámá cesta: výjimka z MestaProvider.query()
                ProviderTestUiState(chyba = e.message)
            }
        }
    }
}
