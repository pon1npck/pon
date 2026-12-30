package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.csv.CsvParser
import com.example.data.i18n.LocalAppStrings
import com.example.data.i18n.categoryDisplayName
import com.example.data.model.Category
import com.example.data.model.Place
import com.example.data.repository.CustomPlaceInput
import com.example.ui.theme.AndamanTeal
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.FavoriteCoral
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AdminPasscodeDialog(
  onDismiss: () -> Unit,
  onVerifyPasscode: (String) -> Boolean,
  onUnlocked: () -> Unit,
) {
  val strings = LocalAppStrings.current
  var passcode by remember { mutableStateOf("") }
  var showPasscode by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  val focusRequester = remember { FocusRequester() }

  val passcodeRequiredMsg = strings.errorPasscodeRequired
  val invalidPasscodeMsg = strings.errorInvalidPasscode

  LaunchedEffect(Unit) {
    focusRequester.requestFocus()
  }

  fun submitPasscode() {
    val trimmed = passcode.trim()
    if (trimmed.isEmpty()) {
      errorMessage = passcodeRequiredMsg
      return
    }
    if (onVerifyPasscode(trimmed)) {
      errorMessage = null
      onUnlocked()
    } else {
      errorMessage = invalidPasscodeMsg
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = CharcoalSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    icon = {
      Box(
        modifier =
          Modifier.size(52.dp)
            .clip(CircleShape)
            .background(GoldAccent.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.AdminPanelSettings,
          contentDescription = null,
          tint = GoldAccent,
          modifier = Modifier.size(28.dp),
        )
      }
    },
    title = {
      Text(
        text = strings.adminDialogTitle,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = strings.adminDialogMessage,
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )

        OutlinedTextField(
          value = passcode,
          onValueChange = {
            passcode = it.take(32)
            errorMessage = null
          },
          label = { Text(strings.fieldAdminPasscode) },
          singleLine = true,
          isError = errorMessage != null,
          visualTransformation =
            if (showPasscode) VisualTransformation.None else PasswordVisualTransformation(),
          trailingIcon = {
            IconButton(
              onClick = { showPasscode = !showPasscode },
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .testTag("admin_passcode_visibility_toggle"),
            ) {
              Icon(
                imageVector =
                  if (showPasscode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                contentDescription = strings.cdTogglePasscodeVisibility,
                tint = TextSecondary,
              )
            }
          },
          keyboardOptions =
            KeyboardOptions(
              keyboardType = KeyboardType.NumberPassword,
              imeAction = ImeAction.Done,
            ),
          keyboardActions = KeyboardActions(onDone = { submitPasscode() }),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = GoldAccent,
              unfocusedBorderColor = DividerSubtle,
              errorBorderColor = FavoriteCoral,
              focusedLabelColor = GoldAccent,
              unfocusedLabelColor = TextSecondary,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary,
              cursorColor = GoldAccent,
            ),
          modifier =
            Modifier.fillMaxWidth()
              .focusRequester(focusRequester)
              .testTag("admin_passcode_input"),
        )

        if (errorMessage != null) {
          Text(
            text = errorMessage!!,
            style = MaterialTheme.typography.bodySmall,
            color = FavoriteCoral,
            modifier =
              Modifier.fillMaxWidth()
                .background(FavoriteCoral.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                .border(0.8.dp, FavoriteCoral.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("admin_passcode_error"),
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = ::submitPasscode,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = GoldAccent,
            contentColor = ObsidianBackground,
          ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.height(48.dp).testTag("admin_dialog_confirm"),
      ) {
        Text(
          text = strings.actionVerifyPasscode,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          maxLines = 1,
          softWrap = false,
        )
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.height(48.dp).testTag("admin_dialog_cancel"),
      ) {
        Text(strings.actionCancel, color = TextSecondary)
      }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditPlaceSheet(
  categories: List<Category>,
  initialPlace: Place? = null,
  onDismiss: () -> Unit,
  onSubmit: suspend (CustomPlaceInput) -> Result<Unit>,
) {
  val context = LocalContext.current
  val strings = LocalAppStrings.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val scope = rememberCoroutineScope()

  val categoryNames =
    remember(categories, initialPlace) {
      val list = categories.map { it.name }.distinct().toMutableList()
      val initialCategory = initialPlace?.category?.trim().orEmpty()
      if (initialCategory.isNotEmpty() && list.none { it.equals(initialCategory, ignoreCase = true) }) {
        list.add(0, initialCategory)
      }
      list.ifEmpty {
        listOf("Restaurant/Drink", "Bar&Cafe", "Viewpoint", "Islands", "Pier", "Shop/Service")
      }
    }

  var name by remember(initialPlace) { mutableStateOf(initialPlace?.name.orEmpty()) }
  var nameThai by remember(initialPlace) { mutableStateOf(initialPlace?.nameThai.orEmpty()) }
  var selectedCategory by
    remember(initialPlace, categoryNames) {
      val initialCategory = initialPlace?.category?.trim().orEmpty()
      val matched = categoryNames.find { it.equals(initialCategory, ignoreCase = true) }
      mutableStateOf(matched ?: categoryNames.first())
    }
  var description by remember(initialPlace) { mutableStateOf(initialPlace?.description.orEmpty()) }
  var latText by remember(initialPlace) { mutableStateOf(initialPlace?.latitude?.toString().orEmpty()) }
  var lngText by remember(initialPlace) { mutableStateOf(initialPlace?.longitude?.toString().orEmpty()) }
  var photoUrls by
    remember(initialPlace) {
      mutableStateOf(initialPlace?.imageUrls.orEmpty().take(Place.MAX_IMAGE_COUNT))
    }
  var pendingImageUrl by remember(initialPlace) { mutableStateOf("") }
  var contactNo by remember(initialPlace) { mutableStateOf(initialPlace?.contactNo.orEmpty()) }
  var socialUrl by remember(initialPlace) { mutableStateOf(initialPlace?.socialMediaUrl.orEmpty()) }

  var isProcessingPhotos by remember { mutableStateOf(false) }
  var isSaving by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  val nameRequiredError = strings.errorNameRequired
  val invalidLatError = strings.errorInvalidLat
  val invalidLngError = strings.errorInvalidLng
  val maxPhotosError = strings.errorMaxPhotos(Place.MAX_IMAGE_COUNT)

  val photoPickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickMultipleVisualMedia(Place.MAX_IMAGE_COUNT)
    ) { selectedUris ->
      if (selectedUris.isEmpty()) return@rememberLauncherForActivityResult
      val remainingSlots = Place.MAX_IMAGE_COUNT - photoUrls.size
      if (remainingSlots <= 0) {
        errorText = maxPhotosError
        return@rememberLauncherForActivityResult
      }
      val urisToImport = selectedUris.take(remainingSlots)
      val truncated = selectedUris.size > remainingSlots
      isProcessingPhotos = true
      scope.launch {
        val encodedImages = compressPickedImagesToDataUris(context, urisToImport)
        if (encodedImages.isNotEmpty()) {
          photoUrls = (photoUrls + encodedImages).distinct().take(Place.MAX_IMAGE_COUNT)
        }
        isProcessingPhotos = false
        errorText = if (truncated) maxPhotosError else null
      }
    }

  fun addPendingUrlToGallery(): Boolean {
    val trimmed = CsvParser.normalizeImageUrl(pendingImageUrl.trim()).take(1000)
    if (trimmed.isEmpty()) return true
    if (photoUrls.size >= Place.MAX_IMAGE_COUNT) {
      errorText = maxPhotosError
      return false
    }
    if (!photoUrls.contains(trimmed)) {
      photoUrls = photoUrls + trimmed
    }
    pendingImageUrl = ""
    errorText = null
    return true
  }

  val fieldColors =
    OutlinedTextFieldDefaults.colors(
      focusedBorderColor = GoldAccent,
      unfocusedBorderColor = DividerSubtle,
      focusedLabelColor = GoldAccent,
      unfocusedLabelColor = TextSecondary,
      focusedTextColor = TextPrimary,
      unfocusedTextColor = TextPrimary,
      cursorColor = GoldAccent,
    )

  ModalBottomSheet(
    onDismissRequest = { if (!isSaving) onDismiss() },
    sheetState = sheetState,
    containerColor = CharcoalSurface,
    contentColor = TextPrimary,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .imePadding()
          .navigationBarsPadding()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = if (initialPlace == null) strings.addPlaceTitle else strings.editPlaceTitle,
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = TextPrimary,
        )
        IconButton(
          onClick = { if (!isSaving) onDismiss() },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("add_place_close_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = strings.actionClose,
            tint = TextSecondary,
          )
        }
      }

      OutlinedTextField(
        value = name,
        onValueChange = {
          name = it.take(120)
          errorText = null
        },
        label = { Text(strings.fieldPlaceName) },
        singleLine = true,
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth().testTag("input_place_name"),
      )

      OutlinedTextField(
        value = nameThai,
        onValueChange = { nameThai = it.take(120) },
        label = { Text(strings.fieldPlaceNameTh) },
        singleLine = true,
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth().testTag("input_place_name_thai"),
      )

      Text(
        text = strings.fieldCategory,
        style = MaterialTheme.typography.labelLarge,
        color = GoldAccent,
      )
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp),
      ) {
        items(items = categoryNames, key = { it }) { cat ->
          val isSelected = selectedCategory == cat
          FilterChip(
            selected = isSelected,
            onClick = { selectedCategory = cat },
            label = { Text(strings.categoryDisplayName(cat), style = MaterialTheme.typography.labelMedium) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = GoldAccent,
                selectedLabelColor = ObsidianBackground,
                containerColor = CharcoalElevated,
                labelColor = TextSecondary,
              ),
            modifier = Modifier.testTag("category_pick_$cat"),
          )
        }
      }

      OutlinedTextField(
        value = description,
        onValueChange = { description = it.take(1000) },
        label = { Text(strings.fieldDescription) },
        minLines = 2,
        maxLines = 4,
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth().testTag("input_place_description"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = latText,
          onValueChange = {
            latText = it
            errorText = null
          },
          label = { Text(strings.fieldLatitude) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          colors = fieldColors,
          modifier = Modifier.weight(1f).testTag("input_place_lat"),
        )
        OutlinedTextField(
          value = lngText,
          onValueChange = {
            lngText = it
            errorText = null
          },
          label = { Text(strings.fieldLongitude) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          colors = fieldColors,
          modifier = Modifier.weight(1f).testTag("input_place_lng"),
        )
      }

      // Photos Section (Up to 5 Photos)
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .background(CharcoalElevated.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .border(0.8.dp, DividerSubtle, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = strings.sectionPhotosMax(Place.MAX_IMAGE_COUNT),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = GoldAccent,
          )
          Surface(
            color =
              if (photoUrls.size >= Place.MAX_IMAGE_COUNT) AndamanTeal.copy(alpha = 0.2f)
              else GoldAccent.copy(alpha = 0.16f),
            shape = RoundedCornerShape(999.dp),
          ) {
            Text(
              text = strings.photoCountBadge(photoUrls.size, Place.MAX_IMAGE_COUNT),
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = if (photoUrls.size >= Place.MAX_IMAGE_COUNT) AndamanTeal else GoldAccent,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }

        Text(
          text = strings.cloudPhotoUrlHint,
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
        )

        if (photoUrls.isNotEmpty()) {
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
            modifier = Modifier.fillMaxWidth().testTag("edit_photos_preview_list"),
          ) {
            itemsIndexed(items = photoUrls, key = { idx, url -> "${idx}_$url" }) { idx, url ->
              Box(
                modifier =
                  Modifier.size(92.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(
                      width = if (idx == 0) 1.5.dp else 0.8.dp,
                      color = if (idx == 0) GoldAccent else DividerSubtle,
                      shape = RoundedCornerShape(10.dp),
                    )
              ) {
                PlaceImage(
                  imageUrl = url,
                  contentDescription = "Place photo ${idx + 1}",
                  category = selectedCategory,
                  modifier = Modifier.fillMaxSize(),
                )
                Box(
                  modifier =
                    Modifier.align(Alignment.BottomStart)
                      .padding(4.dp)
                      .clip(RoundedCornerShape(6.dp))
                      .background(Color.Black.copy(alpha = 0.72f))
                      .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                  Text(
                    text = if (idx == 0) strings.photoCoverBadge else "#${idx + 1}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (idx == 0) GoldAccent else Color.White,
                  )
                }
                IconButton(
                  onClick = {
                    photoUrls = photoUrls.filterIndexed { i, _ -> i != idx }
                    errorText = null
                  },
                  modifier =
                    Modifier.align(Alignment.TopEnd)
                      .minimumInteractiveComponentSize()
                      .testTag("remove_photo_$idx"),
                ) {
                  Box(
                    modifier =
                      Modifier.size(24.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Close,
                      contentDescription = strings.cdRemovePhoto,
                      tint = Color.White,
                      modifier = Modifier.size(14.dp),
                    )
                  }
                }
              }
            }
          }
        }

        if (photoUrls.size < Place.MAX_IMAGE_COUNT) {
          OutlinedButton(
            onClick = {
              if (!isProcessingPhotos) {
                photoPickerLauncher.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
              }
            },
            enabled = !isProcessingPhotos && !isSaving,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_photos_button"),
          ) {
            if (isProcessingPhotos) {
              CircularProgressIndicator(
                color = AndamanTeal,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
              )
            } else {
              Icon(
                imageVector = Icons.Rounded.AddPhotoAlternate,
                contentDescription = null,
                tint = AndamanTeal,
                modifier = Modifier.size(18.dp),
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = strings.actionPickPhotos,
              color = TextPrimary,
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              maxLines = 1,
              softWrap = false,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = pendingImageUrl,
              onValueChange = {
                pendingImageUrl = it.take(1000)
                errorText = null
              },
              label = { Text(strings.fieldImageUrl) },
              singleLine = true,
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
              keyboardActions = KeyboardActions(onDone = { addPendingUrlToGallery() }),
              colors = fieldColors,
              modifier = Modifier.weight(1f).testTag("input_place_image"),
            )
            Button(
              onClick = { addPendingUrlToGallery() },
              enabled = pendingImageUrl.isNotBlank(),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = GoldAccent,
                  contentColor = ObsidianBackground,
                ),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.height(52.dp).testTag("add_photo_url_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = strings.actionAddPhotoUrl,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        } else {
          Text(
            text = strings.photosLimitReached(Place.MAX_IMAGE_COUNT),
            style = MaterialTheme.typography.bodySmall,
            color = AndamanTeal,
            modifier = Modifier.testTag("photos_limit_banner"),
          )
        }
      }

      OutlinedTextField(
        value = contactNo,
        onValueChange = { contactNo = it.take(60) },
        label = { Text(strings.fieldContactNo) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth().testTag("input_place_contact"),
      )

      OutlinedTextField(
        value = socialUrl,
        onValueChange = { socialUrl = it.take(500) },
        label = { Text(strings.fieldSocialUrl) },
        singleLine = true,
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth().testTag("input_place_social"),
      )

      if (errorText != null) {
        Text(
          text = errorText!!,
          style = MaterialTheme.typography.bodySmall,
          color = FavoriteCoral,
          modifier =
            Modifier.fillMaxWidth()
              .background(FavoriteCoral.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
              .border(0.8.dp, FavoriteCoral.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
              .padding(horizontal = 12.dp, vertical = 8.dp),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = { if (!isSaving) onDismiss() },
          enabled = !isSaving,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("cancel_place_button"),
        ) {
          Text(strings.actionCancel, color = TextSecondary)
        }

        Button(
          onClick = {
            val trimmedName = name.trim()
            if (trimmedName.isEmpty() || trimmedName.length > 120) {
              errorText = nameRequiredError
              return@Button
            }
            val parsedLat =
              if (latText.isBlank()) null
              else latText.trim().toDoubleOrNull()?.takeIf { it in -90.0..90.0 } ?: run {
                errorText = invalidLatError
                return@Button
              }
            val parsedLng =
              if (lngText.isBlank()) null
              else lngText.trim().toDoubleOrNull()?.takeIf { it in -180.0..180.0 } ?: run {
                errorText = invalidLngError
                return@Button
              }

            val pendingNormalized = CsvParser.normalizeImageUrl(pendingImageUrl.trim()).take(1000)
            val combinedPhotos =
              if (pendingNormalized.isNotEmpty() && !photoUrls.contains(pendingNormalized)) {
                if (photoUrls.size >= Place.MAX_IMAGE_COUNT) {
                  errorText = maxPhotosError
                  return@Button
                }
                photoUrls + pendingNormalized
              } else {
                photoUrls
              }

            isSaving = true
            errorText = null
            val saveFailedMsg = strings.errorFailedSavePlace
            scope.launch {
              val result =
                onSubmit(
                  CustomPlaceInput(
                    name = trimmedName,
                    nameThai = nameThai.trim(),
                    category = selectedCategory,
                    description = description.trim(),
                    latitude = parsedLat,
                    longitude = parsedLng,
                    imageUrls = combinedPhotos.take(Place.MAX_IMAGE_COUNT),
                    contactNo = contactNo.trim(),
                    socialMediaUrl = socialUrl.trim(),
                  )
                )
              isSaving = false
              result
                .onSuccess { onDismiss() }
                .onFailure { err -> errorText = err.localizedMessage ?: saveFailedMsg }
            }
          },
          enabled = !isSaving && !isProcessingPhotos,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = GoldAccent,
              contentColor = ObsidianBackground,
            ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1.4f).height(48.dp).testTag("save_place_button"),
        ) {
          if (isSaving) {
            CircularProgressIndicator(
              modifier = Modifier.size(20.dp),
              color = ObsidianBackground,
              strokeWidth = 2.dp,
            )
          } else {
            Text(
              text = if (initialPlace == null) strings.actionSavePlace else strings.actionUpdatePlace,
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
          }
        }
      }
    }
  }
}

private suspend fun compressPickedImagesToDataUris(
  context: Context,
  uris: List<Uri>,
): List<String> =
  withContext(Dispatchers.IO) {
    uris.mapNotNull { sourceUri -> encodeImageUriToDataUri(context, sourceUri) }
  }

private fun encodeImageUriToDataUri(context: Context, sourceUri: Uri): String? {
  return try {
    val resolver = context.contentResolver
    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(sourceUri)?.use { input ->
      BitmapFactory.decodeStream(input, null, boundsOpts)
    } ?: return null

    if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null

    val exifRotation =
      resolver.openInputStream(sourceUri)?.use { input ->
        runCatching {
          val exif = ExifInterface(input)
          when (
            exif.getAttributeInt(
              ExifInterface.TAG_ORIENTATION,
              ExifInterface.ORIENTATION_NORMAL,
            )
          ) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
          }
        }.getOrDefault(0f)
      } ?: 0f

    val maxDim = 768
    var sampleSize = 1
    while (
      boundsOpts.outWidth / sampleSize > maxDim * 2 ||
        boundsOpts.outHeight / sampleSize > maxDim * 2
    ) {
      sampleSize *= 2
    }

    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    val decoded =
      resolver.openInputStream(sourceUri)?.use { input ->
        BitmapFactory.decodeStream(input, null, decodeOpts)
      } ?: return null

    val rotated =
      if (exifRotation != 0f) {
        val matrix = Matrix().apply { postRotate(exifRotation) }
        val r =
          Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        if (r !== decoded) decoded.recycle()
        r
      } else {
        decoded
      }

    val longestSide = max(rotated.width, rotated.height)
    var workingBitmap =
      if (longestSide > maxDim) {
        val scale = maxDim.toFloat() / longestSide.toFloat()
        val targetW = (rotated.width * scale).roundToInt().coerceAtLeast(1)
        val targetH = (rotated.height * scale).roundToInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(rotated, targetW, targetH, true)
        if (scaled !== rotated) rotated.recycle()
        scaled
      } else {
        rotated
      }

    val maxBytes = 95_000
    val stream = ByteArrayOutputStream()
    var compressedBytes: ByteArray? = null
    for (quality in intArrayOf(78, 66, 54, 42)) {
      stream.reset()
      workingBitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
      val candidate = stream.toByteArray()
      compressedBytes = candidate
      if (candidate.size <= maxBytes) break
    }

    if (compressedBytes != null && compressedBytes.size > maxBytes) {
      val fallbackW = (workingBitmap.width * 0.72f).roundToInt().coerceAtLeast(1)
      val fallbackH = (workingBitmap.height * 0.72f).roundToInt().coerceAtLeast(1)
      val smaller = Bitmap.createScaledBitmap(workingBitmap, fallbackW, fallbackH, true)
      if (smaller !== workingBitmap) workingBitmap.recycle()
      workingBitmap = smaller
      stream.reset()
      workingBitmap.compress(Bitmap.CompressFormat.JPEG, 55, stream)
      compressedBytes = stream.toByteArray()
    }

    workingBitmap.recycle()
    val finalBytes = compressedBytes ?: return null
    val base64 = Base64.encodeToString(finalBytes, Base64.NO_WRAP)
    "data:image/jpeg;base64,$base64"
  } catch (_: Throwable) {
    null
  }
}
