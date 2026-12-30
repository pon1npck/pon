package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaceOverrideDao {
  @Query("SELECT * FROM place_overrides")
  fun observeAll(): Flow<List<PlaceOverrideEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: PlaceOverrideEntity)

  @Query("DELETE FROM place_overrides WHERE placeId = :placeId")
  suspend fun deleteByPlaceId(placeId: String): Int
}
