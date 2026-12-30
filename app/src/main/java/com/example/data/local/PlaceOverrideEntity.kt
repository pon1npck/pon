package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.Place

@Entity(tableName = "place_overrides")
data class PlaceOverrideEntity(
  @PrimaryKey val placeId: String,
  val name: String,
  val nameThai: String = "",
  val category: String,
  val description: String = "",
  val latitude: Double? = null,
  val longitude: Double? = null,
  val primaryImageUrl: String = "",
  val contactNo: String = "",
  val socialMediaUrl: String = "",
  val updatedAtMillis: Long = System.currentTimeMillis(),
  val galleryImageUrls: String = "",
) {
  fun applyTo(base: Place): Place {
    val allImages =
      PlaceImageSerializer.decode(
        encoded = galleryImageUrls,
        fallbackPrimary = primaryImageUrl,
        fallbackSecondary = base.secondaryImageUrl,
      )
    return base.copy(
      name = name,
      nameThai = nameThai,
      category = category,
      description = description,
      latitude = latitude,
      longitude = longitude,
      primaryImageUrl = allImages.getOrNull(0).orEmpty(),
      secondaryImageUrl = allImages.getOrNull(1).orEmpty(),
      extraImageUrls = allImages.drop(2),
      contactNo = contactNo,
      socialMediaUrl = socialMediaUrl,
    )
  }
}
