package com.example

import com.example.data.auth.AdminPasscodeManager
import com.example.data.auth.GoogleAuthHelper
import com.example.data.model.Place
import com.example.data.repository.CloudPlacesDataSource
import com.example.data.repository.CustomPlaceInput
import com.example.data.repository.CustomPlacesRepository
import com.example.data.repository.PlaceOverrideRecord
import com.example.ui.viewmodel.CustomPlacesViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeCloudPlacesDataSource : CloudPlacesDataSource {
  private val sharedPlaces = MutableStateFlow<List<Place>>(emptyList())
  private val placeOverrides = MutableStateFlow<Map<String, PlaceOverrideRecord>>(emptyMap())
  private var nextDocIndex = 1

  override fun observeSharedPlaces(): Flow<List<Place>> = sharedPlaces

  override fun observePlaceOverrides(): Flow<Map<String, PlaceOverrideRecord>> =
    placeOverrides.map { it.toMap() }

  override suspend fun createSharedPlace(input: CustomPlaceInput) {
    val docId = "shared_doc_${nextDocIndex++}"
    val place =
      Place(
        id = "custom_$docId",
        name = input.name,
        nameThai = input.nameThai,
        description = input.description,
        latitude = input.latitude,
        longitude = input.longitude,
        shortMapUrl = "",
        googleMapsUrl =
          if (input.latitude != null && input.longitude != null) {
            "https://www.google.com/maps/search/?api=1&query=${input.latitude},${input.longitude}"
          } else {
            ""
          },
        primaryImageUrl = input.imageUrls.getOrNull(0).orEmpty(),
        secondaryImageUrl = input.imageUrls.getOrNull(1).orEmpty(),
        category = input.category,
        contactNo = input.contactNo,
        socialMediaUrl = input.socialMediaUrl,
        defaultFavorited = false,
        customPlaceDocId = docId,
        extraImageUrls = input.imageUrls.drop(2),
      )
    sharedPlaces.value = listOf(place) + sharedPlaces.value
  }

  override suspend fun updateSharedPlace(docId: String, input: CustomPlaceInput) {
    var updated = false
    sharedPlaces.value =
      sharedPlaces.value.map { existing ->
        if (existing.customPlaceDocId == docId) {
          updated = true
          existing.copy(
            name = input.name,
            nameThai = input.nameThai,
            category = input.category,
            description = input.description,
            latitude = input.latitude,
            longitude = input.longitude,
            primaryImageUrl = input.imageUrls.getOrNull(0).orEmpty(),
            secondaryImageUrl = input.imageUrls.getOrNull(1).orEmpty(),
            extraImageUrls = input.imageUrls.drop(2),
            contactNo = input.contactNo,
            socialMediaUrl = input.socialMediaUrl,
          )
        } else {
          existing
        }
      }
    require(updated) { "Place not found: $docId" }
  }

  override suspend fun upsertPlaceOverride(placeId: String, input: CustomPlaceInput) {
    val record =
      PlaceOverrideRecord(
        placeId = placeId,
        name = input.name,
        nameThai = input.nameThai,
        category = input.category,
        description = input.description,
        latitude = input.latitude,
        longitude = input.longitude,
        imageUrls = input.imageUrls,
        contactNo = input.contactNo,
        socialMediaUrl = input.socialMediaUrl,
        updatedAtMillis = System.currentTimeMillis(),
      )
    placeOverrides.value = placeOverrides.value + (placeId to record)
  }

  override suspend fun deleteSharedPlace(docId: String) {
    sharedPlaces.value = sharedPlaces.value.filterNot { it.customPlaceDocId == docId }
  }
}

class AdminAndCustomPlacesTest {

  @Test
  fun `admin passcode verifies default 219211 and rejects wrong inputs`() {
    assertTrue(AdminPasscodeManager.verify("219211"))
    assertTrue(AdminPasscodeManager.verify(" 219211 "))
    assertFalse(AdminPasscodeManager.verify("123456"))
    assertFalse(AdminPasscodeManager.verify(""))
    assertFalse(AdminPasscodeManager.verify("   "))
  }

  @Test
  fun `authorized cloud admin emails allow both primary admins and reject others or unverified`() {
    assertTrue(GoogleAuthHelper.isPrimaryAdminEmail("kynlocalguide@gmail.com", isVerified = true))
    assertTrue(GoogleAuthHelper.isPrimaryAdminEmail("pon1npck@gmail.com", isVerified = true))
    assertTrue(GoogleAuthHelper.isPrimaryAdminEmail("PON1NPCK@GMAIL.COM", isVerified = true))
    assertFalse(GoogleAuthHelper.isPrimaryAdminEmail("pon1npck@gmail.com", isVerified = false))
    assertFalse(GoogleAuthHelper.isPrimaryAdminEmail("traveler@gmail.com", isVerified = true))
    assertFalse(GoogleAuthHelper.isPrimaryAdminEmail(null, isVerified = true))
  }

  @Test
  fun `cloud places support both image URLs and uploaded base64 data URIs up to 5 photos`() =
    runTest {
      val dataSource = FakeCloudPlacesDataSource()
      val repository = CustomPlacesRepository(dataSource)
      val viewModel = CustomPlacesViewModel(repository)

      val dataUriPhoto = "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQAAAQABAAD/2wBDAA=="
      val fivePhotos =
        listOf(
          dataUriPhoto,
          "https://example.com/2.jpg",
          "https://example.com/3.jpg",
          "https://example.com/4.jpg",
          "https://example.com/5.jpg",
        )
      val sixPhotos = fivePhotos + "https://example.com/6.jpg"

      val sampleInput =
        CustomPlaceInput(
          name = "Ao Kian Viewpoint",
          nameThai = "จุดชมวิวอ่าวเคียน",
          category = "Viewpoint",
          description = "Quiet sea view spot",
          latitude = 8.1512,
          longitude = 98.6123,
          imageUrls = fivePhotos,
          contactNo = "",
          socialMediaUrl = "",
        )

      val bundledPlace =
        Place(
          id = "place_0_manoh_pier",
          name = "Manoh Pier",
          nameThai = "ท่าเรือมาเนาะห์",
          description = "Main pier",
          latitude = 8.0936,
          longitude = 98.5871,
          shortMapUrl = "",
          googleMapsUrl = "",
          primaryImageUrl = "",
          secondaryImageUrl = "",
          category = "Pier",
          contactNo = "",
          socialMediaUrl = "",
          defaultFavorited = false,
        )

      // Locked by default: writes fail
      assertFalse(viewModel.isAdminUnlocked.value)
      assertTrue(viewModel.addCustomPlace(sampleInput).isFailure)
      assertTrue(viewModel.savePlaceEdit(bundledPlace, sampleInput).isFailure)

      // Unlock admin
      assertTrue(viewModel.verifyAdminPasscode("219211"))

      // Rejects > 5 photos, invalid doc IDs, and oversized non-image data URIs
      assertTrue(viewModel.addCustomPlace(sampleInput.copy(imageUrls = sixPhotos)).isFailure)
      assertTrue(
        viewModel.savePlaceEdit(bundledPlace, sampleInput.copy(imageUrls = sixPhotos)).isFailure
      )
      assertTrue(viewModel.deleteCustomPlace("invalid/id").isFailure)
      assertTrue(
        viewModel
          .addCustomPlace(
            sampleInput.copy(imageUrls = listOf("data:text/plain;base64,SGVsbG8="))
          )
          .isFailure
      )

      // Saves bundled place override with mixed data URI + URL photos
      assertTrue(
        viewModel
          .savePlaceEdit(
            bundledPlace,
            sampleInput.copy(name = "Manoh Pier Updated", category = "Pier"),
          )
          .isSuccess
      )
      val updatedBundled =
        dataSource.observePlaceOverrides().first()[bundledPlace.id]!!.applyTo(bundledPlace)
      assertEquals("Manoh Pier Updated", updatedBundled.name)
      assertEquals(5, updatedBundled.imageUrls.size)
      assertEquals(fivePhotos, updatedBundled.imageUrls)

      // Saves shared custom place with 5 photos, updates, and deletes
      assertTrue(viewModel.addCustomPlace(sampleInput).isSuccess)
      val customPlace = dataSource.observeSharedPlaces().first().first()
      assertEquals(5, customPlace.imageUrls.size)
      assertEquals(dataUriPhoto, customPlace.primaryImageUrl)

      assertTrue(
        viewModel
          .savePlaceEdit(
            customPlace,
            sampleInput.copy(name = "Ao Kian Sunrise Point", imageUrls = fivePhotos.take(3)),
          )
          .isSuccess
      )
      val editedCustom = dataSource.observeSharedPlaces().first().first()
      assertEquals("Ao Kian Sunrise Point", editedCustom.name)
      assertEquals(3, editedCustom.imageUrls.size)

      assertTrue(viewModel.deleteCustomPlace(editedCustom.customPlaceDocId!!).isSuccess)
      assertTrue(dataSource.observeSharedPlaces().first().isEmpty())
    }
}
