package com.example.data.model

data class Category(
  val name: String,
  val nameThai: String,
  val imageUrl: String,
  val declaredCount: Int,
  val note: String,
  val actualCount: Int = declaredCount,
)

data class Place(
  val id: String,
  val name: String,
  val nameThai: String,
  val description: String,
  val latitude: Double?,
  val longitude: Double?,
  val shortMapUrl: String,
  val googleMapsUrl: String,
  val primaryImageUrl: String,
  val secondaryImageUrl: String,
  val category: String,
  val contactNo: String,
  val socialMediaUrl: String,
  val defaultFavorited: Boolean,
  val customPlaceDocId: String? = null,
  val extraImageUrls: List<String> = emptyList(),
) {
  companion object {
    const val MAX_IMAGE_COUNT = 5
  }

  val isUserAdded: Boolean
    get() = customPlaceDocId != null

  val hasCoordinates: Boolean
    get() = latitude != null && longitude != null

  val directionsUrl: String
    get() =
      if (latitude != null && longitude != null) {
        "https://www.google.com/maps/dir/?api=1&destination=$latitude,$longitude"
      } else {
        val destination =
          listOf(name.trim(), "Koh Yao Noi")
            .filter { it.isNotBlank() }
            .joinToString(" ")
        val encoded = java.net.URLEncoder.encode(destination, "UTF-8").replace("+", "%20")
        "https://www.google.com/maps/dir/?api=1&destination=$encoded"
      }

  val imageUrls: List<String>
    get() =
      (listOf(primaryImageUrl, secondaryImageUrl) + extraImageUrls)
        .filter { it.isNotBlank() }
        .distinct()
        .take(MAX_IMAGE_COUNT)
}
