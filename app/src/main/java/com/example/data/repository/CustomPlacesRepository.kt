package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.csv.CsvParser
import com.example.data.model.Place
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

data class CustomPlaceInput(
  val name: String,
  val nameThai: String,
  val category: String,
  val description: String,
  val latitude: Double?,
  val longitude: Double?,
  val imageUrls: List<String>,
  val contactNo: String,
  val socialMediaUrl: String,
) {
  val primaryImageUrl: String
    get() = imageUrls.firstOrNull().orEmpty()
}

data class PlaceOverrideRecord(
  val placeId: String,
  val name: String,
  val nameThai: String = "",
  val category: String,
  val description: String = "",
  val latitude: Double? = null,
  val longitude: Double? = null,
  val imageUrls: List<String> = emptyList(),
  val contactNo: String = "",
  val socialMediaUrl: String = "",
  val updatedAtMillis: Long = 0L,
) {
  fun applyTo(base: Place): Place {
    val sanitized =
      imageUrls
        .map { CsvParser.normalizeImageUrl(it.trim()) }
        .filter { it.isNotEmpty() }
        .distinct()
        .take(Place.MAX_IMAGE_COUNT)
    return base.copy(
      name = name,
      nameThai = nameThai,
      category = category,
      description = description,
      latitude = latitude,
      longitude = longitude,
      primaryImageUrl = sanitized.getOrNull(0).orEmpty(),
      secondaryImageUrl = sanitized.getOrNull(1).orEmpty(),
      extraImageUrls = sanitized.drop(2),
      contactNo = contactNo,
      socialMediaUrl = socialMediaUrl,
    )
  }
}

interface CloudPlacesDataSource {
  fun observeSharedPlaces(): Flow<List<Place>>

  fun observePlaceOverrides(): Flow<Map<String, PlaceOverrideRecord>>

  suspend fun createSharedPlace(input: CustomPlaceInput)

  suspend fun updateSharedPlace(docId: String, input: CustomPlaceInput)

  suspend fun upsertPlaceOverride(placeId: String, input: CustomPlaceInput)

  suspend fun deleteSharedPlace(docId: String)
}

class FirestoreCloudPlacesDataSource(
  private val firestore: FirebaseFirestore,
  private val currentUidProvider: () -> String? = { Firebase.auth.currentUser?.uid },
) : CloudPlacesDataSource {

  private val sharedPlacesRef = firestore.collection(COLLECTION_SHARED_PLACES)
  private val sharedOverridesRef = firestore.collection(COLLECTION_SHARED_PLACE_OVERRIDES)

  override fun observeSharedPlaces(): Flow<List<Place>> =
    sharedPlacesRef
      .whereEqualTo(FIELD_VISIBILITY, VISIBILITY_PUBLIC)
      .snapshots()
      .map { snapshot ->
        snapshot.documents
          .mapNotNull { doc -> doc.toSharedPlaceWithTimestamp() }
          .sortedWith(
            compareByDescending<Pair<Long, Place>> { it.first }
              .thenByDescending { it.second.id }
          )
          .map { it.second }
      }

  override fun observePlaceOverrides(): Flow<Map<String, PlaceOverrideRecord>> =
    sharedOverridesRef
      .whereEqualTo(FIELD_VISIBILITY, VISIBILITY_PUBLIC)
      .snapshots()
      .map { snapshot ->
        snapshot.documents
          .mapNotNull { doc -> doc.toPlaceOverrideRecord() }
          .associateBy { it.placeId }
      }

  override suspend fun createSharedPlace(input: CustomPlaceInput) {
    val uid = requireSignedInUid()
    val docRef = sharedPlacesRef.document()
    val payload = buildCreatePayload(input = input, uid = uid)
    try {
      docRef.set(payload).await()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docRef.path)
    }
  }

  override suspend fun updateSharedPlace(docId: String, input: CustomPlaceInput) {
    val uid = requireSignedInUid()
    val docRef = sharedPlacesRef.document(docId)
    val updates = buildUpdatePayload(input = input, uid = uid)
    try {
      docRef.update(updates).await()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docRef.path)
    }
  }

  override suspend fun upsertPlaceOverride(placeId: String, input: CustomPlaceInput) {
    val uid = requireSignedInUid()
    val docRef = sharedOverridesRef.document(placeId)
    try {
      firestore
        .runTransaction { transaction ->
          val existingSnap = transaction.get(docRef)
          if (!existingSnap.exists()) {
            transaction.set(docRef, buildCreatePayload(input = input, uid = uid))
          } else {
            transaction.update(docRef, buildUpdatePayload(input = input, uid = uid))
          }
          null
        }
        .await()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docRef.path)
    }
  }

  override suspend fun deleteSharedPlace(docId: String) {
    requireSignedInUid()
    val docRef = sharedPlacesRef.document(docId)
    try {
      docRef.delete().await()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docRef.path)
    }
  }

  private fun requireSignedInUid(): String =
    currentUidProvider()?.takeIf { it.isNotBlank() }
      ?: throw IllegalStateException("Google Sign-In is required to sync cloud changes.")

  private fun buildCreatePayload(input: CustomPlaceInput, uid: String): Map<String, Any> {
    val coverUrlField =
      if (input.primaryImageUrl.startsWith("data:", ignoreCase = true)) "" else input.primaryImageUrl
    val base = mutableMapOf<String, Any>(
      "name" to input.name,
      "nameThai" to input.nameThai,
      "category" to input.category,
      "description" to input.description,
      "primaryImageUrl" to coverUrlField,
      "imageUrls" to input.imageUrls,
      "contactNo" to input.contactNo,
      "socialMediaUrl" to input.socialMediaUrl,
      FIELD_VISIBILITY to VISIBILITY_PUBLIC,
      "updatedByUid" to uid,
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
    input.latitude?.let { base["latitude"] = it }
    input.longitude?.let { base["longitude"] = it }
    return base
  }

  private fun buildUpdatePayload(input: CustomPlaceInput, uid: String): Map<String, Any> {
    val coverUrlField =
      if (input.primaryImageUrl.startsWith("data:", ignoreCase = true)) "" else input.primaryImageUrl
    return mapOf(
      "name" to input.name,
      "nameThai" to input.nameThai,
      "category" to input.category,
      "description" to input.description,
      "latitude" to (input.latitude ?: FieldValue.delete()),
      "longitude" to (input.longitude ?: FieldValue.delete()),
      "primaryImageUrl" to coverUrlField,
      "imageUrls" to input.imageUrls,
      "contactNo" to input.contactNo,
      "socialMediaUrl" to input.socialMediaUrl,
      FIELD_VISIBILITY to VISIBILITY_PUBLIC,
      "updatedByUid" to uid,
      "updatedAt" to FieldValue.serverTimestamp(),
    )
  }

  private fun DocumentSnapshot.toSharedPlaceWithTimestamp(): Pair<Long, Place>? {
    val name = getString("name")?.trim().orEmpty()
    val category = getString("category")?.trim().orEmpty()
    if (name.isEmpty() || category.isEmpty()) return null

    val lat = getDouble("latitude")
    val lng = getDouble("longitude")
    val mapsUrl =
      if (lat != null && lng != null) {
        "https://www.google.com/maps/search/?api=1&query=$lat,$lng"
      } else {
        ""
      }

    val images = extractImageUrls()
    val createdMillis =
      getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?.toDate()
        ?.time ?: 0L

    val place =
      Place(
        id = "custom_$id",
        name = name,
        nameThai = getString("nameThai").orEmpty(),
        description = getString("description").orEmpty(),
        latitude = lat,
        longitude = lng,
        shortMapUrl = "",
        googleMapsUrl = mapsUrl,
        primaryImageUrl = images.getOrNull(0).orEmpty(),
        secondaryImageUrl = images.getOrNull(1).orEmpty(),
        category = category,
        contactNo = getString("contactNo").orEmpty(),
        socialMediaUrl = getString("socialMediaUrl").orEmpty(),
        defaultFavorited = false,
        customPlaceDocId = id,
        extraImageUrls = images.drop(2),
      )
    return createdMillis to place
  }

  private fun DocumentSnapshot.toPlaceOverrideRecord(): PlaceOverrideRecord? {
    val name = getString("name")?.trim().orEmpty()
    val category = getString("category")?.trim().orEmpty()
    if (name.isEmpty() || category.isEmpty()) return null

    val updatedMillis =
      getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?.toDate()
        ?.time ?: 0L

    return PlaceOverrideRecord(
      placeId = id,
      name = name,
      nameThai = getString("nameThai").orEmpty(),
      category = category,
      description = getString("description").orEmpty(),
      latitude = getDouble("latitude"),
      longitude = getDouble("longitude"),
      imageUrls = extractImageUrls(),
      contactNo = getString("contactNo").orEmpty(),
      socialMediaUrl = getString("socialMediaUrl").orEmpty(),
      updatedAtMillis = updatedMillis,
    )
  }

  private fun DocumentSnapshot.extractImageUrls(): List<String> {
    val rawList =
      (get("imageUrls") as? List<*>)
        ?.mapNotNull { it as? String }
        ?.map { CsvParser.normalizeImageUrl(it.trim()) }
        ?.filter { it.isNotEmpty() }
        ?.distinct()
        ?.take(Place.MAX_IMAGE_COUNT)
        .orEmpty()
    if (rawList.isNotEmpty()) return rawList

    val fallbackPrimary = CsvParser.normalizeImageUrl(getString("primaryImageUrl").orEmpty().trim())
    return listOf(fallbackPrimary).filter { it.isNotEmpty() }
  }

  companion object {
    const val COLLECTION_SHARED_PLACES = "shared_places"
    const val COLLECTION_SHARED_PLACE_OVERRIDES = "shared_place_overrides"
    const val COLLECTION_ADMINS = "admins"
    const val FIELD_VISIBILITY = "visibility"
    const val VISIBILITY_PUBLIC = "public"
  }
}

class CustomPlacesRepository(
  private val dataSource: CloudPlacesDataSource,
) {
  constructor(context: Context) : this(
    dataSource = FirestoreCloudPlacesDataSource(createFirestore(context)),
  )

  fun observeCustomPlaces(): Flow<List<Place>> = dataSource.observeSharedPlaces()

  fun observePlaceOverrides(): Flow<Map<String, PlaceOverrideRecord>> =
    dataSource.observePlaceOverrides()

  suspend fun addCustomPlace(input: CustomPlaceInput): Result<Unit> {
    return try {
      val validated = validateInput(input)
      dataSource.createSharedPlace(validated)
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun updateCustomPlace(docId: String, input: CustomPlaceInput): Result<Unit> {
    return try {
      val cleanDocId = validateDocId(docId)
      val validated = validateInput(input)
      dataSource.updateSharedPlace(cleanDocId, validated)
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun savePlaceOverride(placeId: String, input: CustomPlaceInput): Result<Unit> {
    return try {
      val cleanPlaceId = validateDocId(placeId)
      val validated = validateInput(input)
      dataSource.upsertPlaceOverride(cleanPlaceId, validated)
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun deleteCustomPlace(docId: String): Result<Unit> {
    return try {
      val cleanDocId = validateDocId(docId)
      dataSource.deleteSharedPlace(cleanDocId)
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  private fun validateDocId(rawId: String): String {
    val trimmed = rawId.trim()
    require(DOC_ID_REGEX.matches(trimmed)) { "Invalid cloud document ID." }
    return trimmed
  }

  private fun validateInput(raw: CustomPlaceInput): CustomPlaceInput {
    val name = raw.name.trim()
    val category = raw.category.trim()
    require(name.length in 1..120) { "Place name must be 1..120 characters." }
    require(category.length in 1..60) { "Category must be 1..60 characters." }

    val cleanedImages =
      raw.imageUrls
        .map { sanitizeImageInput(it) }
        .filter { it.isNotEmpty() }
        .distinct()
    require(cleanedImages.size <= Place.MAX_IMAGE_COUNT) {
      "Maximum ${Place.MAX_IMAGE_COUNT} photos allowed per place."
    }
    cleanedImages.forEach { img ->
      if (img.startsWith("data:", ignoreCase = true)) {
        require(DATA_IMAGE_URI_REGEX.matches(img) && img.length <= MAX_DATA_IMAGE_URI_LENGTH) {
          "Selected image file is too large or unsupported."
        }
      } else {
        require(
          (img.startsWith("http://", ignoreCase = true) ||
            img.startsWith("https://", ignoreCase = true)) &&
            img.length <= MAX_URL_IMAGE_LENGTH
        ) {
          "Image link must be an HTTP/HTTPS URL (max $MAX_URL_IMAGE_LENGTH chars)."
        }
      }
    }

    val nameThai = raw.nameThai.trim().take(120)
    val description = raw.description.trim().take(1000)
    val contactNo = raw.contactNo.trim().take(60)
    val socialUrl = raw.socialMediaUrl.trim().take(500)

    raw.latitude?.let { require(it in -90.0..90.0) { "Latitude must be within -90..90." } }
    raw.longitude?.let { require(it in -180.0..180.0) { "Longitude must be within -180..180." } }

    return CustomPlaceInput(
      name = name,
      nameThai = nameThai,
      category = category,
      description = description,
      latitude = raw.latitude,
      longitude = raw.longitude,
      imageUrls = cleanedImages,
      contactNo = contactNo,
      socialMediaUrl = socialUrl,
    )
  }

  private fun sanitizeImageInput(rawUrl: String): String {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return ""
    return if (trimmed.startsWith("data:image/", ignoreCase = true)) {
      trimmed
    } else {
      CsvParser.normalizeImageUrl(trimmed).take(MAX_URL_IMAGE_LENGTH)
    }
  }

  companion object {
    private val DOC_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]{1,128}$")
    private val DATA_IMAGE_URI_REGEX =
      Regex("^data:image/(jpeg|jpg|png|webp);base64,[A-Za-z0-9+/=]+$")
    private const val MAX_URL_IMAGE_LENGTH = 1_000
    private const val MAX_DATA_IMAGE_URI_LENGTH = 180_000

    fun createFirestore(context: Context): FirebaseFirestore {
      val databaseId = context.getString(R.string.firestore_database_id)
      return FirebaseFirestore.getInstance(databaseId)
    }
  }
}
