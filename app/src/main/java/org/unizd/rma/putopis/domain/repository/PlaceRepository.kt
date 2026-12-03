package org.unizd.rma.putopis.domain.repository

import kotlinx.coroutines.flow.Flow
import org.unizd.rma.putopis.domain.model.Place

interface PlaceRepository {
    fun observePlaces(): Flow<List<Place>>
    suspend fun getPlace(id: Long): Place?
    suspend fun savePlace(place: Place): Long
    suspend fun deletePlace(id: Long)
}
