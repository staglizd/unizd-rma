package org.unizd.rma.putopis.domain.usecase

import javax.inject.Inject
import org.unizd.rma.putopis.domain.repository.PlaceRepository

class DeletePlaceUseCase @Inject constructor(
    private val repository: PlaceRepository,
) {
    suspend operator fun invoke(id: Long) = repository.deletePlace(id)
}
