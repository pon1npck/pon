package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.core.net.toUri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.i18n.LocalAppStrings
import com.example.data.i18n.categoryDisplayName
import com.example.data.model.Place
import com.example.ui.components.KohYaoNoiMapCard
import com.example.ui.components.LanguageSwitcherButton
import com.example.ui.components.PlaceImage
import com.example.ui.theme.AndamanTeal
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.FavoriteCoral
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PlaceDetailScreen(
  place: Place,
  translatedDescription: String = place.description,
  isFavorited: Boolean,
  onBack: () -> Unit,
  onToggleFavorite: () -> Unit,
  onCategoryClick: (String) -> Unit,
  onEditClick: (() -> Unit)? = null,
  onDeleteClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val context = LocalContext.current
  val strings = LocalAppStrings.current
  val images = place.imageUrls
  val pagerState = rememberPagerState(pageCount = { maxOf(images.size, 1) })
  var showDeleteConfirm by remember { mutableStateOf(false) }

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .background(ObsidianBackground)
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Full-bleed Photo Gallery Header
    Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
      if (images.isEmpty()) {
        PlaceImage(
          imageUrl = "",
          contentDescription = place.name,
          category = place.category,
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
          PlaceImage(
            imageUrl = images[page],
            contentDescription = "${place.name} photo ${page + 1}",
            category = place.category,
            modifier = Modifier.fillMaxSize(),
          )
        }
      }

      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(
                colorStops =
                  arrayOf(
                    0.0f to Color.Black.copy(alpha = 0.5f),
                    0.35f to Color.Transparent,
                    0.7f to Color.Transparent,
                    1.0f to ObsidianBackground,
                  )
              )
            )
      )

      // Top Floating Controls
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onBack,
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.55f))
              .testTag("detail_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = strings.cdBack,
            tint = Color.White,
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (onEditClick != null) {
            IconButton(
              onClick = onEditClick,
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(CircleShape)
                  .background(Color.Black.copy(alpha = 0.55f))
                  .testTag("detail_edit_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = strings.actionEdit,
                tint = GoldAccent,
              )
            }
          }

          if (place.isUserAdded && onDeleteClick != null) {
            IconButton(
              onClick = { showDeleteConfirm = true },
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(CircleShape)
                  .background(Color.Black.copy(alpha = 0.55f))
                  .testTag("detail_delete_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = strings.actionDelete,
                tint = FavoriteCoral,
              )
            }
          }

          IconButton(
            onClick = { sharePlace(context, place, strings.appTitleFull) },
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.55f))
                .testTag("detail_share_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Share,
              contentDescription = strings.cdShare,
              tint = Color.White,
            )
          }

          IconButton(
            onClick = onToggleFavorite,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.55f))
                .testTag("detail_favorite_button"),
          ) {
            Icon(
              imageVector = if (isFavorited) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
              contentDescription = strings.cdFavorite,
              tint = if (isFavorited) FavoriteCoral else Color.White,
            )
          }

          LanguageSwitcherButton(containerColor = Color.Black.copy(alpha = 0.58f))
        }
      }

      // Pager indicator dots & photo counter when multiple photos exist
      if (images.size > 1) {
        Row(
          modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          repeat(images.size) { idx ->
            Box(
              modifier =
                Modifier.size(if (pagerState.currentPage == idx) 8.dp else 6.dp)
                  .clip(CircleShape)
                  .background(
                    if (pagerState.currentPage == idx) GoldAccent else Color.White.copy(alpha = 0.45f)
                  )
            )
          }
        }

        Surface(
          color = Color.Black.copy(alpha = 0.62f),
          shape = RoundedCornerShape(999.dp),
          modifier =
            Modifier.align(Alignment.BottomEnd)
              .padding(end = 14.dp, bottom = 12.dp)
              .testTag("detail_photo_counter"),
        ) {
          Text(
            text = strings.photoCountBadge(pagerState.currentPage + 1, images.size),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
    }

    // Content Body
    Column(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth().padding(horizontal = 16.dp)
    ) {
      Surface(
        color = CharcoalElevated,
        shape = RoundedCornerShape(8.dp),
        modifier =
          Modifier.clickable { onCategoryClick(place.category) }
            .testTag("detail_category_chip"),
      ) {
        Text(
          text = strings.categoryDisplayName(place.category),
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
          color = GoldAccent,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = place.name,
        style = MaterialTheme.typography.headlineMedium,
        color = TextPrimary,
      )
      if (place.nameThai.isNotBlank()) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = place.nameThai,
          style = MaterialTheme.typography.titleMedium,
          color = AndamanTeal,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Primary Action Row (Directions always enabled identically across all categories)
      val hasCall = place.contactNo.isNotBlank()
      val hasSocial = place.socialMediaUrl.isNotBlank()
      val directionsUrl = place.directionsUrl

      if (hasCall && hasSocial) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = { openExternalUrl(context, directionsUrl, strings.unableToOpenLink) },
            colors =
              ButtonDefaults.buttonColors(
                containerColor = GoldAccent,
                contentColor = ObsidianBackground,
              ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("detail_directions_button"),
          ) {
            Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = strings.actionDirections,
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = { dialPhoneNumber(context, place.contactNo, strings.unableToOpenDialer) },
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).height(48.dp).testTag("detail_call_button"),
            ) {
              Icon(Icons.Rounded.Call, contentDescription = null, tint = AndamanTeal, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = strings.actionCall,
                color = TextPrimary,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
              )
            }

            OutlinedButton(
              onClick = { openExternalUrl(context, place.socialMediaUrl, strings.unableToOpenLink) },
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).height(48.dp).testTag("detail_social_button"),
            ) {
              Icon(Icons.Rounded.Language, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = strings.actionSocial,
                color = TextPrimary,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = { openExternalUrl(context, directionsUrl, strings.unableToOpenLink) },
            colors =
              ButtonDefaults.buttonColors(
                containerColor = GoldAccent,
                contentColor = ObsidianBackground,
              ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            shape = RoundedCornerShape(12.dp),
            modifier =
              Modifier.weight(if (hasCall || hasSocial) 1.25f else 1f)
                .height(48.dp)
                .testTag("detail_directions_button"),
          ) {
            Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = strings.actionDirections,
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          }

          if (hasCall) {
            OutlinedButton(
              onClick = { dialPhoneNumber(context, place.contactNo, strings.unableToOpenDialer) },
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).height(48.dp).testTag("detail_call_button"),
            ) {
              Icon(Icons.Rounded.Call, contentDescription = null, tint = AndamanTeal, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = strings.actionCall,
                color = TextPrimary,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          if (hasSocial) {
            OutlinedButton(
              onClick = { openExternalUrl(context, place.socialMediaUrl, strings.unableToOpenLink) },
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).height(48.dp).testTag("detail_social_button"),
            ) {
              Icon(Icons.Rounded.Language, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = strings.actionSocial,
                color = TextPrimary,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      // About Section
      Card(
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = strings.sectionAbout,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = GoldAccent,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text =
              translatedDescription.ifBlank {
                strings.noDescriptionFallback(place.name)
              },
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary,
          )
        }
      }

      // Location & Mini Map Section
      if (place.hasCoordinates) {
        Spacer(modifier = Modifier.height(14.dp))
        Card(
          colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = AndamanTeal,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = strings.sectionLocation,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "${place.latitude}, ${place.longitude}",
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            KohYaoNoiMapCard(
              places = listOf(place),
              selectedPlace = place,
              onSelectPlace = {},
              onOpenPlaceDetail = {
                openExternalUrl(context, place.directionsUrl, strings.unableToOpenLink)
              },
              modifier = Modifier.height(236.dp),
            )
          }
        }
      }

      // Contact & Social Details Card if available
      if (place.contactNo.isNotBlank() || place.socialMediaUrl.isNotBlank()) {
        Spacer(modifier = Modifier.height(14.dp))
        Card(
          colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = strings.sectionContact,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = GoldAccent,
            )
            if (place.contactNo.isNotBlank()) {
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { dialPhoneNumber(context, place.contactNo, strings.unableToOpenDialer) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(Icons.Rounded.Call, contentDescription = null, tint = AndamanTeal, modifier = Modifier.size(18.dp))
                Text(text = place.contactNo, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
              }
            }
            if (place.socialMediaUrl.isNotBlank()) {
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { openExternalUrl(context, place.socialMediaUrl, strings.unableToOpenLink) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(Icons.Rounded.Language, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                Text(
                  text = place.socialMediaUrl,
                  style = MaterialTheme.typography.bodyMedium,
                  color = AndamanTeal,
                  maxLines = 2,
                )
              }
            }
          }
        }
      }

      if (onEditClick != null) {
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedButton(
          onClick = onEditClick,
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("detail_edit_place_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Edit,
            contentDescription = null,
            tint = GoldAccent,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = strings.editPlaceTitle,
            color = GoldAccent,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            softWrap = false,
          )
        }
      }

      Spacer(modifier = Modifier.height(28.dp))
    }
  }

  if (showDeleteConfirm && onDeleteClick != null) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      containerColor = CharcoalSurface,
      titleContentColor = TextPrimary,
      textContentColor = TextSecondary,
      title = { Text(strings.deletePlaceConfirmTitle) },
      text = { Text(strings.deletePlaceConfirmMsg(place.name)) },
      confirmButton = {
        Button(
          onClick = {
            showDeleteConfirm = false
            onDeleteClick()
          },
          colors = ButtonDefaults.buttonColors(containerColor = FavoriteCoral, contentColor = Color.White),
          modifier = Modifier.testTag("confirm_delete_place_button"),
        ) {
          Text(strings.actionDelete)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirm = false }) {
          Text(strings.actionCancel, color = TextSecondary)
        }
      },
    )
  }
}

private fun openExternalUrl(context: Context, url: String, errorMsg: String) {
  try {
    val intent = Intent(Intent.ACTION_VIEW, url.toUri())
    context.startActivity(intent)
  } catch (_: Throwable) {
    Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
  }
}

private fun dialPhoneNumber(context: Context, phone: String, errorMsg: String) {
  try {
    val intent = Intent(Intent.ACTION_DIAL, "tel:${phone.trim()}".toUri())
    context.startActivity(intent)
  } catch (_: Throwable) {
    Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
  }
}

private fun sharePlace(context: Context, place: Place, appTitle: String) {
  val text =
    buildString {
      append(place.name)
      if (place.nameThai.isNotBlank()) append(" (${place.nameThai})")
      append(" — $appTitle")
      append("\n")
      append(place.directionsUrl)
    }
  val shareIntent =
    Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, text)
    }
  context.startActivity(Intent.createChooser(shareIntent, place.name))
}
