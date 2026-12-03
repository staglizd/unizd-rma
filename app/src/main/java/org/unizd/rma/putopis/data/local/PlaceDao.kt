package org.unizd.rma.putopis.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaceDao {

    // Flow: svaka promjena tablice ponovno izvrši upit i emitira novu listu
    @Query("SELECT * FROM places ORDER BY visitDate DESC")
    fun observeAll(): Flow<List<PlaceEntity>>

    @Query("SELECT * FROM places WHERE id = :id")
    suspend fun getById(id: Long): PlaceEntity?

    // id = 0 -> novi redak; postojeći id -> izmjena (koristimo u V7)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(place: PlaceEntity): Long

    @Query("DELETE FROM places WHERE id = :id")
    suspend fun deleteById(id: Long)
}
