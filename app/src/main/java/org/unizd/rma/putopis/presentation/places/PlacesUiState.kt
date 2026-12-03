package org.unizd.rma.putopis.presentation.places

import org.unizd.rma.putopis.domain.model.Place

data class PlacesUiState(
    val places: List<Place> = emptyList(),
    val loading: Boolean = true,
)
