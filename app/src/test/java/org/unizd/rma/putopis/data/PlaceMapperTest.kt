package org.unizd.rma.putopis.data

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test
import org.unizd.rma.putopis.data.local.PlaceEntity
import org.unizd.rma.putopis.data.mapper.toDomain
import org.unizd.rma.putopis.data.mapper.toEntity
import org.unizd.rma.putopis.domain.model.Place
import org.unizd.rma.putopis.domain.model.PlaceCategory

class PlaceMapperTest {

    @Test
    fun `domain u entity i natrag daje isto mjesto`() {
        val place = Place(
            id = 7,
            name = "Morske orgulje",
            description = "Zvuk valova",
            category = PlaceCategory.NATURE,
            visitDate = LocalDate.of(2026, 7, 2),
        )
        assertEquals(place, place.toEntity().toDomain())
    }

    @Test
    fun `nepoznata kategorija u bazi postaje OTHER`() {
        val entity = PlaceEntity(1, "X", "Y", null, category = "NEPOSTOJECA", visitDate = 0)
        assertEquals(PlaceCategory.OTHER, entity.toDomain().category)
    }
}
