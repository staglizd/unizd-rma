package org.unizd.rma.putopis.data.mapper

import java.time.LocalDate
import org.unizd.rma.putopis.data.local.PlaceEntity
import org.unizd.rma.putopis.domain.model.Place
import org.unizd.rma.putopis.domain.model.PlaceCategory

fun PlaceEntity.toDomain() = Place(
    id = id,
    name = name,
    description = description,
    photoPath = photoPath,
    // nepoznata vrijednost u bazi ne smije srušiti aplikaciju
    category = PlaceCategory.entries.firstOrNull { it.name == category } ?: PlaceCategory.OTHER,
    visitDate = LocalDate.ofEpochDay(visitDate),
)

fun Place.toEntity() = PlaceEntity(
    id = id,
    name = name,
    description = description,
    photoPath = photoPath,
    category = category.name,
    visitDate = visitDate.toEpochDay(),
)
