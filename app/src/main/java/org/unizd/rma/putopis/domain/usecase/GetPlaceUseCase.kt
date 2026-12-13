package org.unizd.rma.putopis.domain.usecase

import javax.inject.Inject
import org.unizd.rma.putopis.domain.model.Place
import org.unizd.rma.putopis.domain.repository.PlaceRepository

class GetPlaceUseCase @Inject constructor(
    private val repository: PlaceRepository,
) {
    suspend operator fun invoke(id: Long): Place? = repository.getPlace(id)
}
