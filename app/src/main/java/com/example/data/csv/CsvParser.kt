package com.example.data.csv

import com.example.data.model.Category
import com.example.data.model.Place

object CsvParser {

  private val driveFileRegex = Regex("""https?://drive\.google\.com/file/d/([a-zA-Z0-9_-]+)""")

  fun parseCategories(csvText: String): List<Category> {
    val rows = parseRows(csvText)
    if (rows.size <= 1) return emptyList()
    return rows.drop(1).mapNotNull { cols ->
      val name = cols.getOrElse(0) { "" }.trim()
      if (name.isEmpty()) return@mapNotNull null
      Category(
        name = name,
        nameThai = cols.getOrElse(1) { "" }.trim(),
        imageUrl = normalizeImageUrl(cols.getOrElse(2) { "" }.trim()),
        declaredCount = cols.getOrElse(3) { "0" }.trim().toIntOrNull() ?: 0,
        note = cols.getOrElse(4) { "" }.trim(),
      )
    }
  }

  fun parsePlaces(csvText: String): List<Place> {
    val rows = parseRows(csvText)
    if (rows.size <= 1) return emptyList()
    return rows.drop(1).mapIndexedNotNull { index, cols ->
      val name = cols.getOrElse(0) { "" }.trim()
      if (name.isEmpty()) return@mapIndexedNotNull null

      val coordText = cols.getOrElse(3) { "" }.trim()
      val (lat, lng) = parseCoordinates(coordText)
      val shortMapUrl = cols.getOrElse(4) { "" }.trim()
      val mapsQueryUrl = cols.getOrElse(5) { "" }.trim()
      val resolvedMapsUrl =
        when {
          shortMapUrl.startsWith("http") -> shortMapUrl
          mapsQueryUrl.startsWith("http") -> mapsQueryUrl
          lat != null && lng != null -> "https://www.google.com/maps/search/?api=1&query=$lat,$lng"
          else -> ""
        }

      val rawPrimaryImg = cols.getOrElse(6) { "" }.trim()
      val rawSecondaryImg = cols.getOrElse(7) { "" }.trim()

      Place(
        id = "place_${index}_${name.lowercase().replace(Regex("[^a-z0-9]+"), "_")}",
        name = name,
        nameThai = cols.getOrElse(1) { "" }.trim(),
        description = cleanDescription(cols.getOrElse(2) { "" }),
        latitude = lat,
        longitude = lng,
        shortMapUrl = shortMapUrl,
        googleMapsUrl = resolvedMapsUrl,
        primaryImageUrl = normalizeImageUrl(rawPrimaryImg),
        secondaryImageUrl = normalizeImageUrl(rawSecondaryImg),
        category = cols.getOrElse(8) { "" }.trim(),
        contactNo = cols.getOrElse(9) { "" }.trim(),
        socialMediaUrl = cols.getOrElse(10) { "" }.trim(),
        defaultFavorited = cols.getOrElse(11) { "" }.trim().equals("true", ignoreCase = true),
      )
    }
  }

  fun parseCoordinates(coordText: String): Pair<Double?, Double?> {
    val parts = coordText.split(",")
    if (parts.size < 2) return null to null
    val lat = parts[0].trim().toDoubleOrNull()
    val lng = parts[1].trim().toDoubleOrNull()
    return if (lat != null && lng != null) lat to lng else null to null
  }

  fun normalizeImageUrl(rawUrl: String): String {
    if (rawUrl.isBlank()) return ""
    val match = driveFileRegex.find(rawUrl)
    return if (match != null) {
      val fileId = match.groupValues[1]
      "https://drive.google.com/thumbnail?id=$fileId&sz=w1000"
    } else {
      rawUrl
    }
  }

  fun extractDriveFallbackUrl(normalizedOrRawUrl: String): String? {
    val idFromThumb = Regex("""[?&]id=([a-zA-Z0-9_-]+)""").find(normalizedOrRawUrl)?.groupValues?.get(1)
    val idFromPath = driveFileRegex.find(normalizedOrRawUrl)?.groupValues?.get(1)
    val fileId = idFromThumb ?: idFromPath ?: return null
    return "https://lh3.googleusercontent.com/d/$fileId=w1000"
  }

  private fun cleanDescription(raw: String): String {
    return raw.trim().replace("\r\n", "\n")
  }

  fun parseRows(csvText: String): List<List<String>> {
    val cleaned = csvText.removePrefix("\uFEFF")
    val rows = mutableListOf<List<String>>()
    val currentRow = mutableListOf<String>()
    val currentField = StringBuilder()
    var inQuotes = false
    var i = 0

    while (i < cleaned.length) {
      val c = cleaned[i]
      if (inQuotes) {
        if (c == '"') {
          if (i + 1 < cleaned.length && cleaned[i + 1] == '"') {
            currentField.append('"')
            i += 2
            continue
          } else {
            inQuotes = false
          }
        } else {
          currentField.append(c)
        }
      } else {
        when (c) {
          '"' -> inQuotes = true
          ',' -> {
            currentRow.add(currentField.toString())
            currentField.clear()
          }
          '\n' -> {
            currentRow.add(currentField.toString())
            currentField.clear()
            if (currentRow.any { it.isNotEmpty() }) {
              rows.add(currentRow.toList())
            }
            currentRow.clear()
          }
          '\r' -> {
            // Skip carriage return
          }
          else -> currentField.append(c)
        }
      }
      i++
    }

    if (currentField.isNotEmpty() || currentRow.isNotEmpty()) {
      currentRow.add(currentField.toString())
      if (currentRow.any { it.isNotEmpty() }) {
        rows.add(currentRow.toList())
      }
    }

    return rows
  }
}
