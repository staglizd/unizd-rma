package org.unizd.rma.putopis.presentation.places

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.unizd.rma.putopis.domain.usecase.ObservePlacesUseCase

/** Samo čita: dodavanje, izmjena i brisanje su na ekranima forme i detalja. */
@HiltViewModel
class PlacesViewModel @Inject constructor(
    observePlaces: ObservePlacesUseCase,
) : ViewModel() {

    // stateIn: "hladni" Flow iz baze -> "topli" StateFlow za UI.
    // WhileSubscribed(5 s): preživi rotaciju bez ponovnog upita u bazu.
    val uiState: StateFlow<PlacesUiState> = observePlaces()
        .map { PlacesUiState(places = it, loading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlacesUiState())
}
