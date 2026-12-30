package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.i18n.LocalAppLanguage
import com.example.data.i18n.LocalAppStrings
import com.example.data.i18n.categoryDisplayName
import com.example.data.model.Place
import com.example.ui.components.KohYaoNoiMapCard
import com.example.ui.components.PlaceImage
import com.example.ui.components.SlateHeaderBar
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary

@Composable
fun CategoryDetailScreen(
  categoryName: String,
  allCategoryPlaces: List<Place>,
  getTranslatedDescription: (Place) -> String = { it.description },
  onBack: () -> Unit,
  onPlaceClick: (Place) -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val strings = LocalAppStrings.current
  val selectedLanguage = LocalAppLanguage.current
  var searchQuery by rememberSaveable(categoryName) { mutableStateOf("") }
  val filteredPlaces =
    remember(allCategoryPlaces, searchQuery, selectedLanguage) {
      val trimmed = searchQuery.trim()
      if (trimmed.isEmpty()) {
        allCategoryPlaces
      } else {
        allCategoryPlaces.filter { place ->
          place.name.contains(trimmed, ignoreCase = true) ||
            place.nameThai.contains(trimmed, ignoreCase = true) ||
            place.description.contains(trimmed, ignoreCase = true) ||
            getTranslatedDescription(place).contains(trimmed, ignoreCase = true)
        }
      }
    }

  var selectedPlaceId by remember(categoryName) { mutableStateOf<String?>(null) }
  val selectedPlace =
    remember(filteredPlaces, selectedPlaceId) {
      filteredPlaces.find { it.id == selectedPlaceId }
    }

  Column(modifier = modifier.fillMaxSize().background(ObsidianBackground)) {
    SlateHeaderBar(
      title = strings.categoryDisplayName(categoryName),
      onBackClick = onBack,
      searchQuery = searchQuery,
      onSearchQueryChange = { searchQuery = it },
      searchTag = "category_search_input",
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val isExpanded = maxWidth >= 720.dp
      if (isExpanded) {
        // Side-by-side canonical List-Detail / Map-Grid layout on tablets
        Row(
          modifier = Modifier.fillMaxSize().padding(16.dp),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          KohYaoNoiMapCard(
            places = filteredPlaces,
            selectedPlace = selectedPlace,
            onSelectPlace = { selectedPlaceId = it.id },
            onOpenPlaceDetail = onPlaceClick,
            modifier = Modifier.weight(1.1f).fillMaxHeight(),
          )
          LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(0.9f).fillMaxHeight().testTag("category_places_grid"),
          ) {
            items(items = filteredPlaces, key = { it.id }) { place ->
              CategoryPlaceTile(
                place = place,
                isSelected = selectedPlace?.id == place.id,
                onClick = { onPlaceClick(place) },
              )
            }
          }
        }
      } else {
        // Portrait layout matching Screenshot 4: Map card on top, 4-column thumbnail grid below
        val columns = 4
        LazyVerticalGrid(
          columns = GridCells.Fixed(columns),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
          modifier = Modifier.fillMaxSize().testTag("category_places_grid"),
        ) {
          item(span = { GridItemSpan(columns) }) {
            KohYaoNoiMapCard(
              places = filteredPlaces,
              selectedPlace = selectedPlace,
              onSelectPlace = { selectedPlaceId = it.id },
              onOpenPlaceDetail = onPlaceClick,
              modifier = Modifier.height(290.dp),
            )
          }

          items(items = filteredPlaces, key = { it.id }) { place ->
            CategoryPlaceTile(
              place = place,
              isSelected = selectedPlace?.id == place.id,
              onClick = { onPlaceClick(place) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CategoryPlaceTile(
  place: Place,
  isSelected: Boolean,
  onClick: () -> Unit,
) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .clickable(onClick = onClick)
        .testTag("category_place_${place.id}")
  ) {
    PlaceImage(
      imageUrl = place.primaryImageUrl,
      contentDescription = place.name,
      category = place.category,
      modifier =
        Modifier.fillMaxWidth()
          .aspectRatio(1f)
          .clip(RoundedCornerShape(10.dp))
          .border(
            width = if (isSelected) 2.dp else 0.dp,
            color = if (isSelected) GoldAccent else Color.Transparent,
            shape = RoundedCornerShape(10.dp),
          ),
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = place.name,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
      color = if (isSelected) GoldAccent else TextPrimary,
      maxLines = 3,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
