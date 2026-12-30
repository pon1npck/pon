package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.csv.CsvParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Koh Yao Noi", appName)
  }

  @Test
  fun `bundled CSV assets parse all categories and places accurately`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val categoriesCsv = context.assets.open("categories.csv").bufferedReader().use { it.readText() }
    val itemsCsv = context.assets.open("items.csv").bufferedReader().use { it.readText() }

    val categories = CsvParser.parseCategories(categoriesCsv)
    val places = CsvParser.parsePlaces(itemsCsv)

    assertEquals(11, categories.size)
    assertEquals("Pier", categories.first().name)
    assertEquals("ท่าเรือ", categories.first().nameThai)
    assertEquals("Can't travel by road", categories.find { it.name == "Islands" }?.note)

    assertEquals(255, places.size)
    val manohPier = places.first { it.name == "Manoh Pier" }
    assertEquals("ท่าเรือมาเนาะห์", manohPier.nameThai)
    assertEquals(8.0936, manohPier.latitude!!, 0.0001)
    assertEquals(98.5871, manohPier.longitude!!, 0.0001)
    assertTrue(manohPier.primaryImageUrl.contains("thumbnail?id="))
    assertEquals("Pier", manohPier.category)

    val laeNaHome = places.first { it.name == "Lae Na Home" }
    assertTrue(laeNaHome.defaultFavorited)
  }

  @Test
  fun `allPlaces pagination splits 255 places into 17 pages of 15 items`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val categories =
      CsvParser.parseCategories(
        context.assets.open("categories.csv").bufferedReader().use { it.readText() }
      )
    val places =
      CsvParser.parsePlaces(
        context.assets.open("items.csv").bufferedReader().use { it.readText() }
      )

    val page1 =
      com.example.ui.viewmodel.GuideUiState.Success(
        categories = categories,
        allPlaces = places,
        favoriteIds = emptySet(),
        allPlacesSearchQuery = "",
        showOnlyFavorites = false,
        allPlacesPage = 1,
      )
    assertEquals(17, page1.allPlacesTotalPages)
    assertEquals(15, page1.pagedAllPlaces.size)
    assertEquals(places[0].id, page1.pagedAllPlaces.first().id)
    assertEquals(places[14].id, page1.pagedAllPlaces.last().id)

    val page2 = page1.copy(allPlacesPage = 2)
    assertEquals(15, page2.pagedAllPlaces.size)
    assertEquals(places[15].id, page2.pagedAllPlaces.first().id)

    val outOfBounds = page1.copy(allPlacesPage = 99)
    assertEquals(17, outOfBounds.clampedAllPlacesPage)
    assertEquals(15, outOfBounds.pagedAllPlaces.size)
  }
}
