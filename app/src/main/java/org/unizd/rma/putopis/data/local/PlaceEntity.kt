package org.unizd.rma.putopis.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Oblik tablice "places". Samo primitivni tipovi koje SQLite razumije. */
@Entity(tableName = "places")
data class PlaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val photoPath: String? = null,
    val category: String,   // PlaceCategory.name
    val visitDate: Long,    // LocalDate.toEpochDay()
)
