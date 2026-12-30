package com.example

import com.example.data.csv.CsvParser
import com.example.data.i18n.AppLanguage
import com.example.data.i18n.PlaceDescriptionCatalog
import com.example.data.i18n.categoryDisplayName
import com.example.data.i18n.stringsForLanguage
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MultiLanguageTest {

  @Test
  fun `default language is English and all 6 languages are supported`() {
    assertEquals(6, AppLanguage.entries.size)
    assertEquals(AppLanguage.EN, AppLanguage.fromCode(null))
    assertEquals(AppLanguage.EN, AppLanguage.fromCode(""))
    assertEquals(AppLanguage.EN, AppLanguage.fromCode("unknown"))
    assertEquals(AppLanguage.TH, AppLanguage.fromCode("th"))
    assertEquals(AppLanguage.DE, AppLanguage.fromCode("de"))
    assertEquals(AppLanguage.FR, AppLanguage.fromCode("fr"))
    assertEquals(AppLanguage.RU, AppLanguage.fromCode("ru"))
    assertEquals(AppLanguage.ZH, AppLanguage.fromCode("zh"))
  }

  @Test
  fun `all 6 languages provide distinct UI strings and all 11 category names`() {
    val expectedCategories =
      listOf(
        "Pier",
        "Viewpoint",
        "Islands",
        "Restaurant/Drink",
        "Bar&Cafe",
        "Local food",
        "Hotel/Accommodation",
        "Luxury Hotel",
        "Shops&Businesses",
        "Emergency Contact",
        "Other",
      )

    val aboutSet = mutableSetOf<String>()
    val directionsSet = mutableSetOf<String>()

    AppLanguage.entries.forEach { lang ->
      val s = stringsForLanguage(lang)
      assertTrue(s.sectionAbout.isNotBlank())
      assertTrue(s.sectionLocation.isNotBlank())
      assertTrue(s.actionDirections.isNotBlank())
      assertTrue(s.navSupport.isNotBlank())
      assertTrue(s.searchPlaceholder.isNotBlank())
      assertTrue(s.signInButton.isNotBlank())
      assertTrue(s.errorCloudAdminRequired.isNotBlank())
      assertTrue(s.menuSignOut.isNotBlank())
      assertTrue(s.guestReadOnlyBadge.isNotBlank())
      assertTrue(s.adminSignInDialogTitle.isNotBlank())
      assertTrue(s.actionSwitchGoogleAccount.isNotBlank())
      assertTrue(s.errorCloudAdminRequired.contains("pon1npck@gmail.com"))
      aboutSet.add(s.sectionAbout)
      directionsSet.add(s.actionDirections)

      expectedCategories.forEach { cat ->
        val translatedCat = s.categoryDisplayName(cat)
        assertTrue("Missing category '$cat' for $lang", translatedCat.isNotBlank())
        if (lang != AppLanguage.EN && cat != "Bar&Cafe") {
          assertNotEquals("Untranslated category '$cat' for $lang", cat, translatedCat)
        }
      }
    }

    assertEquals(6, aboutSet.size)
    assertEquals(6, directionsSet.size)
  }

  @Test
  fun `all bundled CSV place descriptions translate to TH DE FR RU ZH`() {
    val candidates =
      listOf(
        File("src/main/assets/items.csv"),
        File("app/src/main/assets/items.csv"),
      )
    val csvFile = candidates.firstOrNull { it.exists() }
    assertTrue("Could not locate items.csv for test", csvFile != null)

    val places = CsvParser.parsePlaces(csvFile!!.readText())
    val nonBlankDescriptions = places.map { it.description }.filter { it.isNotBlank() }.distinct()
    assertTrue(nonBlankDescriptions.isNotEmpty())

    val targetLanguages =
      listOf(AppLanguage.TH, AppLanguage.DE, AppLanguage.FR, AppLanguage.RU, AppLanguage.ZH)

    nonBlankDescriptions.forEach { rawDesc ->
      assertEquals(rawDesc, PlaceDescriptionCatalog.translate(rawDesc, AppLanguage.EN))
      targetLanguages.forEach { lang ->
        val translated = PlaceDescriptionCatalog.translate(rawDesc, lang)
        assertTrue("Blank translation for '$rawDesc' in $lang", translated.isNotBlank())
        assertNotEquals(
          "Description was not translated for '$rawDesc' in $lang",
          rawDesc.trim(),
          translated.trim(),
        )
      }
    }
  }
}
