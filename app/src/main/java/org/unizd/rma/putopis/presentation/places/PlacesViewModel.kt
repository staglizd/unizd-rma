package org.unizd.rma.putopis.presentation.places

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.unizd.rma.putopis.domain.model.Place
import org.unizd.rma.putopis.domain.model.PlaceCategory
import org.unizd.rma.putopis.domain.usecase.DeletePlaceUseCase
import org.unizd.rma.putopis.domain.usecase.ObservePlacesUseCase
import org.unizd.rma.putopis.domain.usecase.SavePlaceUseCase

@HiltViewModel
class PlacesViewModel @Inject constructor(
    observePlaces: ObservePlacesUseCase,
    private val savePlace: SavePlaceUseCase,
    private val deletePlace: DeletePlaceUseCase,
) : ViewModel() {

    // stateIn: "hladni" Flow iz baze -> "topli" StateFlow za UI.
    // WhileSubscribed(5 s): preživi rotaciju bez ponovnog upita u bazu.
    val uiState: StateFlow<PlacesUiState> = observePlaces()
        .map { PlacesUiState(places = it, loading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlacesUiState())

    /** Privremeno (do forme u V7): ubaci primjer da ima što vidjeti. */
    fun addSample() {
        val index = uiState.value.places.size % SAMPLES.size
        viewModelScope.launch { savePlace(SAMPLES[index].copy(visitDate = LocalDate.now())) }
    }

    fun delete(id: Long) {
        viewModelScope.launch { deletePlace(id) }
    }

    private companion object {
        val SAMPLES = listOf(
            Place(
                name = "Pješčana plaža Sakarun",
                description = "Bijeli šljunak i tirkizno more, Dugi otok.",
                category = PlaceCategory.BEACH,
                visitDate = LocalDate.now(),
            ),
            Place(
                name = "Morske orgulje",
                description = "Zvuk valova kroz cijevi na zadarskoj rivi.",
                category = PlaceCategory.NATURE,
                visitDate = LocalDate.now(),
            ),
            Place(
                name = "Muzej antičkog stakla",
                description = "Zbirka rimskog stakla u palači Cosmacendi.",
                category = PlaceCategory.MUSEUM,
                visitDate = LocalDate.now(),
            ),
        )
    }
}
