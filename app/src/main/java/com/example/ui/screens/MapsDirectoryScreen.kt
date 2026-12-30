package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.i18n.LocalAppStrings
import com.example.data.i18n.categoryDisplayName
import com.example.data.i18n.categoryNoteDisplay
import com.example.data.model.Category
import com.example.ui.components.PlaceImage
import com.example.ui.components.SlateHeaderBar
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MapsDirectoryScreen(
  categories: List<Category>,
  onCategoryClick: (Category) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current

  Column(modifier = modifier.fillMaxSize().background(ObsidianBackground)) {
    SlateHeaderBar(title = strings.mapsScreenTitle)

    LazyColumn(
      contentPadding = PaddingValues(vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxSize().testTag("maps_category_list"),
    ) {
      items(items = categories, key = { it.name }) { category ->
        val displayCategoryName = strings.categoryDisplayName(category.name)
        val displayNote = strings.categoryNoteDisplay(category.note)
        Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clickable { onCategoryClick(category) }
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("maps_category_${category.name}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            PlaceImage(
              imageUrl = category.imageUrl,
              contentDescription = displayCategoryName,
              category = category.name,
              modifier = Modifier.size(60.dp).clip(RoundedCornerShape(10.dp)),
            )

            Column(modifier = Modifier.weight(1f)) {
              if (displayNote.isNotBlank()) {
                Text(
                  text = displayNote.uppercase(),
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = TextSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
              }
              Text(
                text = displayCategoryName,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = strings.placeCountFormat(category.actualCount),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
              )
              Text(
                text = strings.mapsClickHint,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
              )
            }

            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = null,
              tint = TextSecondary,
              modifier = Modifier.size(22.dp),
            )
          }

          HorizontalDivider(
            color = DividerSubtle,
            thickness = 0.8.dp,
            modifier = Modifier.padding(horizontal = 16.dp),
          )
        }
      }
    }
  }
}
