package com.example.ui.components

import android.util.Base64
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Villa
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.csv.CsvParser
import com.example.ui.theme.AndamanTeal
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.GoldAccent

@Composable
fun PlaceImage(
  imageUrl: String,
  contentDescription: String?,
  category: String = "",
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
) {
  var useFallbackUrl by remember(imageUrl) { mutableStateOf(false) }
  val activeUrl =
    remember(imageUrl, useFallbackUrl) {
      if (useFallbackUrl) {
        CsvParser.extractDriveFallbackUrl(imageUrl) ?: imageUrl
      } else {
        imageUrl
      }
    }

  val isDataUri = remember(activeUrl) { activeUrl.startsWith("data:image/", ignoreCase = true) }
  val decodedBytes =
    remember(activeUrl, isDataUri) {
      if (isDataUri) decodeDataUriBytes(activeUrl) else null
    }

  if (activeUrl.isBlank() || (isDataUri && decodedBytes == null)) {
    CategoryPlaceholder(category = category, modifier = modifier)
  } else {
    val context = LocalContext.current
    val request =
      remember(context, activeUrl, decodedBytes, isDataUri) {
        ImageRequest.Builder(context)
          .apply {
            if (isDataUri && decodedBytes != null) {
              data(decodedBytes)
              memoryCacheKey("data_img_${activeUrl.hashCode()}_${activeUrl.length}")
            } else {
              data(activeUrl)
            }
          }
          .crossfade(true)
          .build()
      }

    SubcomposeAsyncImage(
      model = request,
      contentDescription = contentDescription,
      contentScale = contentScale,
      modifier = modifier,
      loading = { CategoryPlaceholder(category = category, modifier = Modifier.fillMaxSize()) },
      error = {
        if (!isDataUri && !useFallbackUrl && CsvParser.extractDriveFallbackUrl(imageUrl) != null) {
          useFallbackUrl = true
        }
        CategoryPlaceholder(category = category, modifier = Modifier.fillMaxSize())
      },
    )
  }
}

private fun decodeDataUriBytes(dataUri: String): ByteArray? {
  val commaIndex = dataUri.indexOf(',')
  if (commaIndex < 0 || commaIndex + 1 >= dataUri.length) return null
  val base64Payload = dataUri.substring(commaIndex + 1)
  return runCatching { Base64.decode(base64Payload, Base64.DEFAULT) }.getOrNull()
}

@Composable
private fun CategoryPlaceholder(category: String, modifier: Modifier = Modifier) {
  val icon = categoryIcon(category)
  val tint = categoryAccent(category)
  Box(
    modifier =
      modifier.background(
        Brush.linearGradient(
          colors = listOf(CharcoalElevated, CharcoalSurface, tint.copy(alpha = 0.22f))
        )
      ),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = tint.copy(alpha = 0.72f),
      modifier = Modifier.size(28.dp),
    )
  }
}

fun categoryIcon(category: String): ImageVector =
  when {
    category.contains("Pier", ignoreCase = true) -> Icons.Rounded.DirectionsBoat
    category.contains("Viewpoint", ignoreCase = true) -> Icons.Rounded.Landscape
    category.contains("Island", ignoreCase = true) -> Icons.Rounded.BeachAccess
    category.contains("Bar", ignoreCase = true) -> Icons.Rounded.LocalCafe
    category.contains("Restaurant", ignoreCase = true) ||
      category.contains("food", ignoreCase = true) -> Icons.Rounded.Restaurant
    category.contains("Luxury", ignoreCase = true) -> Icons.Rounded.Villa
    category.contains("Hotel", ignoreCase = true) -> Icons.Rounded.Hotel
    category.contains("Shop", ignoreCase = true) -> Icons.Rounded.Storefront
    category.contains("Emergency", ignoreCase = true) -> Icons.Rounded.LocalHospital
    else -> Icons.Rounded.Place
  }

fun categoryAccent(category: String): Color =
  when {
    category.contains("Emergency", ignoreCase = true) -> Color(0xFFE57373)
    category.contains("Luxury", ignoreCase = true) -> GoldAccent
    category.contains("Island", ignoreCase = true) ||
      category.contains("Pier", ignoreCase = true) -> AndamanTeal
    else -> GoldAccent.copy(alpha = 0.85f)
  }
