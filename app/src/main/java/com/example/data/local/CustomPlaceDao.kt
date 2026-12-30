package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomPlaceDao {
  @Query("SELECT * FROM custom_places ORDER BY createdAtMillis DESC, id DESC")
  fun observeAll(): Flow<List<CustomPlaceEntity>>

  @Query("SELECT * FROM custom_places WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): CustomPlaceEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(entity: CustomPlaceEntity): Long

  @Query(
    """
    UPDATE custom_places
    SET name = :name,
        nameThai = :nameThai,
        category = :category,
        description = :description,
        latitude = :latitude,
        longitude = :longitude,
        primaryImageUrl = :primaryImageUrl,
        galleryImageUrls = :galleryImageUrls,
        contactNo = :contactNo,
        socialMediaUrl = :socialMediaUrl,
        updatedAtMillis = :updatedAtMillis
    WHERE id = :id
    """
  )
  suspend fun updateFields(
    id: Long,
    name: String,
    nameThai: String,
    category: String,
    description: String,
    latitude: Double?,
    longitude: Double?,
    primaryImageUrl: String,
    galleryImageUrls: String,
    contactNo: String,
    socialMediaUrl: String,
    updatedAtMillis: Long,
  ): Int

  @Query("DELETE FROM custom_places WHERE id = :id")
  suspend fun deleteById(id: Long): Int
}
