package org.unizd.rma.putopis.domain.model

import java.time.LocalDate

/** Mjesto koje smo posjetili. Domain model: pravi tipovi, bez znanja o bazi. */
data class Place(
    val id: Long = 0,
    val name: String,
    val description: String,
    val photoPath: String? = null,
    val category: PlaceCategory,
    val visitDate: LocalDate,
)

enum class PlaceCategory(val label: String) {
    BEACH("Plaža"),
    MUSEUM("Muzej"),
    RESTAURANT("Restoran"),
    NATURE("Priroda"),
    OTHER("Ostalo"),
}
