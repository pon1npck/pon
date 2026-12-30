package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.csv.CsvParser
import com.example.data.model.Place

internal object PlaceImageSerializer {
  private const val PREFIX = "v1:"

  fun encode(urls: List<String>): String {
    val sanitized =
      urls
        .map { CsvParser.normalizeImageUrl(it.replace("\r", "").replace("\n", "").trim()) }
        .filter { it.isNotEmpty() }
        .distinct()
        .take(Place.MAX_IMAGE_COUNT)
    return PREFIX + sanitized.joinToString("\n")
  }

  fun decode(
    encoded: String,
    fallbackPrimary: String = "",
    fallbackSecondary: String = "",
  ): List<String> {
    if (encoded.startsWith(PREFIX)) {
      val body = encoded.removePrefix(PREFIX)
      if (body.isEmpty()) return emptyList()
      return body
        .split('\n')
        .map { CsvParser.normalizeImageUrl(it.trim()) }
        .filter { it.isNotEmpty() }
        .distinct()
        .take(Place.MAX_IMAGE_COUNT)
    }
    return listOf(fallbackPrimary, fallbackSecondary)
      .map { CsvParser.normalizeImageUrl(it.trim()) }
      .filter { it.isNotEmpty() }
      .distinct()
      .take(Place.MAX_IMAGE_COUNT)
  }
}

@Entity(tableName = "custom_places")
data class CustomPlaceEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val name: String,
  val nameThai: String = "",
  val category: String,
  val description: String = "",
  val latitude: Double? = null,
  val longitude: Double? = null,
  val primaryImageUrl: String = "",
  val contactNo: String = "",
  val socialMediaUrl: String = "",
  val createdAtMillis: Long = System.currentTimeMillis(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
  val galleryImageUrls: String = "",
) {
  fun toPlace(): Place {
    val mapsUrl =
      if (latitude != null && longitude != null) {
        "https://www.google.com/maps/search/?api=1&query=$latitude,$longitude"
      } else {
        ""
      }
    val allImages = PlaceImageSerializer.decode(galleryImageUrls, primaryImageUrl)
    return Place(
      id = "custom_$id",
      name = name,
      nameThai = nameThai,
      description = description,
      latitude = latitude,
      longitude = longitude,
      shortMapUrl = "",
      googleMapsUrl = mapsUrl,
      primaryImageUrl = allImages.getOrNull(0).orEmpty(),
      secondaryImageUrl = allImages.getOrNull(1).orEmpty(),
      category = category,
      contactNo = contactNo,
      socialMediaUrl = socialMediaUrl,
      defaultFavorited = false,
      customPlaceDocId = id.toString(),
      extraImageUrls = allImages.drop(2),
    )
  }
}
