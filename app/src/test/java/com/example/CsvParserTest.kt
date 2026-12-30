package com.example

import com.example.data.csv.CsvParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CsvParserTest {

  @Test
  fun `normalizeImageUrl converts google drive file link to thumbnail`() {
    val input = "https://drive.google.com/file/d/1sKZBUnunN4l93UXaBcREr8JV6LuWDdRG"
    assertEquals(
      "https://drive.google.com/thumbnail?id=1sKZBUnunN4l93UXaBcREr8JV6LuWDdRG&sz=w1000",
      CsvParser.normalizeImageUrl(input),
    )
    assertEquals(
      "https://lh3.googleusercontent.com/d/1sKZBUnunN4l93UXaBcREr8JV6LuWDdRG=w1000",
      CsvParser.extractDriveFallbackUrl(CsvParser.normalizeImageUrl(input)),
    )
  }

  @Test
  fun `parseCoordinates handles valid and empty inputs`() {
    assertEquals(8.0936 to 98.5871, CsvParser.parseCoordinates("8.0936, 98.5871"))
    val (lat, lng) = CsvParser.parseCoordinates("")
    assertNull(lat)
    assertNull(lng)
  }
}
