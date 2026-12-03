package org.unizd.rma.putopis.data.repository

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.unizd.rma.putopis.data.local.PlaceDao
import org.unizd.rma.putopis.data.mapper.toDomain
import org.unizd.rma.putopis.data.mapper.toEntity
import org.unizd.rma.putopis.domain.model.Place
import org.unizd.rma.putopis.domain.repository.PlaceRepository

@Singleton
class PlaceRepositoryImpl @Inject constructor(
    private val dao: PlaceDao,
) : PlaceRepository {

    override fun observePlaces(): Flow<List<Place>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getPlace(id: Long): Place? = dao.getById(id)?.toDomain()

    override suspend fun savePlace(place: Place): Long = dao.upsert(place.toEntity())

    override suspend fun deletePlace(id: Long) = dao.deleteById(id)
}
