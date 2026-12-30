package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.i18n.LocalAppStrings
import com.example.ui.theme.SlateHeader
import com.example.ui.theme.SlateSearchSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SlateHeaderBar(
  title: String,
  modifier: Modifier = Modifier,
  onBackClick: (() -> Unit)? = null,
  centerTitle: Boolean = false,
  searchQuery: String? = null,
  onSearchQueryChange: ((String) -> Unit)? = null,
  searchTag: String = "search_input",
  showLanguageSwitcher: Boolean = true,
  trailingContent: (@Composable () -> Unit)? = null,
) {
  val focusManager = LocalFocusManager.current
  val strings = LocalAppStrings.current

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .background(SlateHeader)
        .windowInsetsPadding(WindowInsets.statusBars)
        .padding(horizontal = 16.dp, vertical = 12.dp)
  ) {
    if (onBackClick != null) {
      Box(modifier = Modifier.fillMaxWidth().height(48.dp)) {
        IconButton(
          onClick = onBackClick,
          modifier =
            Modifier.align(Alignment.CenterStart)
              .minimumInteractiveComponentSize()
              .testTag("back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = strings.cdBack,
            tint = TextPrimary,
          )
        }
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          textAlign = TextAlign.Center,
          modifier =
            Modifier.align(Alignment.Center)
              .padding(
                start = 48.dp,
                end = if (showLanguageSwitcher && trailingContent != null) 118.dp else if (showLanguageSwitcher) 82.dp else 48.dp,
              ),
        )
        Row(
          modifier = Modifier.align(Alignment.CenterEnd),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          if (trailingContent != null) {
            trailingContent()
          }
          if (showLanguageSwitcher) {
            LanguageSwitcherButton()
          }
        }
      }
    } else if (centerTitle) {
      Box(modifier = Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          textAlign = TextAlign.Center,
          modifier =
            Modifier.padding(
              horizontal = if (showLanguageSwitcher || trailingContent != null) 84.dp else 16.dp
            ),
        )
        Row(
          modifier = Modifier.align(Alignment.CenterEnd),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          if (trailingContent != null) {
            trailingContent()
          }
          if (showLanguageSwitcher) {
            LanguageSwitcherButton()
          }
        }
      }
    } else {
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.headlineMedium,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        if (trailingContent != null || showLanguageSwitcher) {
          Spacer(modifier = Modifier.width(6.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            if (showLanguageSwitcher) {
              LanguageSwitcherButton()
            }
            if (trailingContent != null) {
              trailingContent()
            }
          }
        }
      }
    }

    if (searchQuery != null && onSearchQueryChange != null) {
      Spacer(modifier = Modifier.height(12.dp))
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(SlateSearchSurface)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = null,
          tint = TextSecondary,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
          if (searchQuery.isEmpty()) {
            Text(
              text = strings.searchPlaceholder,
              style = MaterialTheme.typography.bodyLarge,
              color = TextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          BasicTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
            cursorBrush = SolidColor(TextPrimary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            modifier = Modifier.fillMaxWidth().testTag(searchTag),
          )
        }
        if (searchQuery.isNotEmpty()) {
          IconButton(
            onClick = { onSearchQueryChange("") },
            modifier = Modifier.size(32.dp).testTag("clear_search_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = strings.searchClear,
              tint = TextPrimary,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}
