package org.unizd.rma.putopis.domain.usecase

import javax.inject.Inject
import org.unizd.rma.putopis.domain.model.Place
import org.unizd.rma.putopis.domain.repository.PlaceRepository

class SavePlaceUseCase @Inject constructor(
    private val repository: PlaceRepository,
) {
    suspend operator fun invoke(place: Place): Long = repository.savePlace(place)
}
