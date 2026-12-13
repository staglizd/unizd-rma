package org.unizd.rma.putopis.presentation.placedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.unizd.rma.putopis.domain.model.Place
import org.unizd.rma.putopis.domain.usecase.DeletePlaceUseCase
import org.unizd.rma.putopis.domain.usecase.ObservePlacesUseCase

data class PlaceDetailUiState(
    val place: Place? = null,
    val loading: Boolean = true,
)

@HiltViewModel(assistedFactory = PlaceDetailViewModel.Factory::class)
class PlaceDetailViewModel @AssistedInject constructor(
    @Assisted private val id: Long,
    observePlaces: ObservePlacesUseCase,
    private val deletePlace: DeletePlaceUseCase,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(id: Long): PlaceDetailViewModel
    }

    // Detalji PRATE bazu: izmjena iz forme se ovdje vidi sama (Flow), bez ručnog osvježavanja
    val state: StateFlow<PlaceDetailUiState> = observePlaces()
        .map { list -> PlaceDetailUiState(place = list.firstOrNull { it.id == id }, loading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlaceDetailUiState())

    fun delete() {
        viewModelScope.launch { deletePlace(id) }
    }
}
