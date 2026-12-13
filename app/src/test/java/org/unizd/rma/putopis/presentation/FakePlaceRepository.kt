package org.unizd.rma.putopis.presentation

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.unizd.rma.putopis.domain.model.Place
import org.unizd.rma.putopis.domain.repository.PlaceRepository

/** Lažna "baza" u memoriji: ista sučelja, bez Rooma i bez Androida. */
class FakePlaceRepository(initial: List<Place> = emptyList()) : PlaceRepository {
    val places = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1

    override fun observePlaces(): Flow<List<Place>> = places
    override suspend fun getPlace(id: Long) = places.value.firstOrNull { it.id == id }
    override suspend fun savePlace(place: Place): Long {
        val saved = if (place.id == 0L) place.copy(id = nextId++) else place
        places.value = places.value.filterNot { it.id == saved.id } + saved
        return saved.id
    }
    override suspend fun deletePlace(id: Long) {
        places.value = places.value.filterNot { it.id == id }
    }
}
