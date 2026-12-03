package org.unizd.rma.putopis.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import org.unizd.rma.putopis.domain.model.Place
import org.unizd.rma.putopis.domain.repository.PlaceRepository

/** Mjesta kao tok: UI se osvježi sam kad se baza promijeni. */
class ObservePlacesUseCase @Inject constructor(
    private val repository: PlaceRepository,
) {
    operator fun invoke(): Flow<List<Place>> = repository.observePlaces()
}
