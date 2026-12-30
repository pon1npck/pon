package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.i18n.LocalAppStrings
import com.example.data.model.Place
import com.example.ui.components.KofiSupportBadge
import com.example.ui.components.PlaceImage
import com.example.ui.components.SlateHeaderBar
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.FavoriteCoral
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AllPlacesScreen(
  places: List<Place>,
  totalCount: Int,
  filteredCount: Int,
  currentPage: Int,
  totalPages: Int,
  favoriteIds: Set<String>,
  searchQuery: String,
  showOnlyFavorites: Boolean,
  isAdminUnlocked: Boolean,
  userEmail: String = "",
  isCloudAdmin: Boolean = false,
  onGoogleSignInClick: () -> Unit = {},
  onSignOut: () -> Unit = {},
  onSearchQueryChange: (String) -> Unit,
  onToggleFavoritesFilter: () -> Unit,
  onPageChange: (Int) -> Unit,
  onAddPlaceClick: () -> Unit,
  onAdminUnlockClick: () -> Unit,
  onAdminLockClick: () -> Unit,
  onPlaceClick: (Place) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val gridState = rememberLazyGridState()
  var menuExpanded by remember { mutableStateOf(false) }

  LaunchedEffect(currentPage, searchQuery, showOnlyFavorites) {
    gridState.scrollToItem(0)
  }

  Column(modifier = modifier.fillMaxSize().background(ObsidianBackground)) {
    SlateHeaderBar(
      title = strings.appTitleFull,
      searchQuery = searchQuery,
      onSearchQueryChange = onSearchQueryChange,
      searchTag = "all_places_search_input",
      trailingContent = {
        Box {
          IconButton(
            onClick = { menuExpanded = true },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("all_places_menu_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.MoreVert,
              contentDescription = strings.cdAllPlacesMenu,
              tint = TextPrimary,
            )
          }

          DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            containerColor = CharcoalSurface,
          ) {
            DropdownMenuItem(
              text = {
                Text(
                  text = strings.menuAddPlace,
                  color = TextPrimary,
                  fontWeight = FontWeight.SemiBold,
                )
              },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Rounded.AddLocationAlt,
                  contentDescription = null,
                  tint = GoldAccent,
                )
              },
              onClick = {
                menuExpanded = false
                onAddPlaceClick()
              },
              modifier = Modifier.testTag("menu_item_add_place"),
            )

            HorizontalDivider(color = DividerSubtle)

            if (!isAdminUnlocked) {
              DropdownMenuItem(
                text = {
                  Text(
                    text = strings.menuAdminUnlock,
                    color = TextPrimary,
                  )
                },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Rounded.AdminPanelSettings,
                    contentDescription = null,
                    tint = GoldAccent,
                  )
                },
                onClick = {
                  menuExpanded = false
                  onAdminUnlockClick()
                },
                modifier = Modifier.testTag("menu_item_admin_unlock"),
              )
            } else {
              DropdownMenuItem(
                text = {
                  Column {
                    Text(
                      text = strings.menuAdminLock,
                      color = FavoriteCoral,
                      fontWeight = FontWeight.Medium,
                    )
                    Text(
                      text = strings.adminUnlockedSubtitle,
                      style = MaterialTheme.typography.labelSmall,
                      color = TextSecondary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = FavoriteCoral,
                  )
                },
                onClick = {
                  menuExpanded = false
                  onAdminLockClick()
                },
                modifier = Modifier.testTag("menu_item_admin_lock"),
              )
            }

            HorizontalDivider(color = DividerSubtle)
            if (userEmail.isNotBlank()) {
              DropdownMenuItem(
                text = {
                  Column {
                    Text(
                      text = strings.signedInAsFormat(userEmail),
                      style = MaterialTheme.typography.labelMedium,
                      color = TextPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = if (isCloudAdmin) strings.cloudAdminRoleBadge else strings.cloudReaderRoleBadge,
                      style = MaterialTheme.typography.labelSmall,
                      color = if (isCloudAdmin) GoldAccent else TextSecondary,
                    )
                  }
                },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Rounded.CloudDone,
                    contentDescription = null,
                    tint = if (isCloudAdmin) GoldAccent else TextSecondary,
                  )
                },
                onClick = { menuExpanded = false },
                enabled = false,
              )
              DropdownMenuItem(
                text = {
                  Text(
                    text = strings.menuSignOut,
                    color = TextSecondary,
                  )
                },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    tint = TextSecondary,
                  )
                },
                onClick = {
                  menuExpanded = false
                  onSignOut()
                },
                modifier = Modifier.testTag("menu_item_sign_out"),
              )
            } else {
              DropdownMenuItem(
                text = {
                  Text(
                    text = strings.guestReadOnlyBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                  )
                },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Rounded.CloudDone,
                    contentDescription = null,
                    tint = TextSecondary,
                  )
                },
                onClick = { menuExpanded = false },
                enabled = false,
              )
              DropdownMenuItem(
                text = {
                  Text(
                    text = strings.signInButton,
                    color = GoldAccent,
                    fontWeight = FontWeight.Medium,
                  )
                },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Rounded.Login,
                    contentDescription = null,
                    tint = GoldAccent,
                  )
                },
                onClick = {
                  menuExpanded = false
                  onGoogleSignInClick()
                },
                modifier = Modifier.testTag("menu_item_google_sign_in"),
              )
            }
          }
        }
      },
    )

    // Filter Pills + Add Place action + Ko-fi badge row
    FlowRow(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      FilterChip(
        selected = !showOnlyFavorites,
        onClick = { if (showOnlyFavorites) onToggleFavoritesFilter() },
        label = {
          Text(
            text = "${strings.filterAll} ($totalCount)",
            style = MaterialTheme.typography.labelMedium,
          )
        },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = GoldAccent,
            selectedLabelColor = ObsidianBackground,
            containerColor = CharcoalElevated,
            labelColor = TextSecondary,
          ),
        modifier = Modifier.align(Alignment.CenterVertically).testTag("filter_all_chip"),
      )

      FilterChip(
        selected = showOnlyFavorites,
        onClick = { if (!showOnlyFavorites) onToggleFavoritesFilter() },
        leadingIcon = {
          Icon(
            imageVector = if (showOnlyFavorites) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = null,
            modifier = Modifier.size(15.dp),
          )
        },
        label = {
          Text(
            text = "${strings.filterFavorites} (${favoriteIds.size})",
            style = MaterialTheme.typography.labelMedium,
          )
        },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = FavoriteCoral,
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = Color.White,
            containerColor = CharcoalElevated,
            labelColor = TextSecondary,
            iconColor = TextSecondary,
          ),
        modifier = Modifier.align(Alignment.CenterVertically).testTag("filter_favorites_chip"),
      )

      FilterChip(
        selected = true,
        onClick = onAddPlaceClick,
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
        },
        label = {
          Text(
            text = strings.menuAddPlace,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          )
        },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = GoldAccent,
            selectedLabelColor = ObsidianBackground,
            selectedLeadingIconColor = ObsidianBackground,
          ),
        modifier = Modifier.align(Alignment.CenterVertically).testTag("add_place_button"),
      )

      KofiSupportBadge(
        badgeHeight = 32.dp,
        testTag = "all_places_kofi_badge",
        modifier = Modifier.align(Alignment.CenterVertically),
      )
    }

    if (places.isEmpty()) {
      Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(
            imageVector = Icons.Rounded.SearchOff,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(48.dp),
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = strings.emptySearchTitle,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = strings.emptySearchSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }
    } else {
      BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
        val columns =
          when {
            maxWidth >= 840.dp -> 5
            maxWidth >= 600.dp -> 4
            else -> 3
          }
        LazyVerticalGrid(
          state = gridState,
          columns = GridCells.Fixed(columns),
          contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
          modifier = Modifier.fillMaxSize().testTag("all_places_grid"),
        ) {
          items(items = places, key = { it.id }) { place ->
            val isFav = favoriteIds.contains(place.id)
            PlaceGridTile(
              place = place,
              isFavorited = isFav,
              onClick = { onPlaceClick(place) },
            )
          }
        }
      }

      if (totalPages > 1) {
        AllPlacesPaginationBar(
          currentPage = currentPage,
          totalPages = totalPages,
          filteredCount = filteredCount,
          onPageChange = onPageChange,
        )
      }
    }
  }
}

@Composable
private fun AllPlacesPaginationBar(
  currentPage: Int,
  totalPages: Int,
  filteredCount: Int,
  onPageChange: (Int) -> Unit,
) {
  val strings = LocalAppStrings.current
  val pageListState = rememberLazyListState()
  val pages = (1..totalPages).toList()

  LaunchedEffect(currentPage) {
    val targetIdx = (currentPage - 2).coerceAtLeast(0)
    pageListState.animateScrollToItem(targetIdx)
  }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .background(CharcoalSurface)
        .testTag("all_places_pagination_bar"),
  ) {
    HorizontalDivider(color = DividerSubtle, thickness = 0.8.dp)

    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = { if (currentPage > 1) onPageChange(currentPage - 1) },
        enabled = currentPage > 1,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("pagination_prev_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
          contentDescription = strings.cdPreviousPage,
          tint = if (currentPage > 1) TextPrimary else TextSecondary.copy(alpha = 0.35f),
        )
      }

      LazyRow(
        state = pageListState,
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        contentPadding = PaddingValues(horizontal = 4.dp),
      ) {
        items(items = pages, key = { it }) { page ->
          val isSelected = page == currentPage
          Box(
            modifier =
              Modifier.defaultMinSize(minWidth = 36.dp, minHeight = 36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (isSelected) GoldAccent else CharcoalElevated)
                .border(
                  width = 0.8.dp,
                  color = if (isSelected) GoldAccent else DividerSubtle,
                  shape = RoundedCornerShape(10.dp),
                )
                .clickable { onPageChange(page) }
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("pagination_page_$page"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = page.toString(),
              style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              ),
              color = if (isSelected) ObsidianBackground else TextSecondary,
            )
          }
        }
      }

      IconButton(
        onClick = { if (currentPage < totalPages) onPageChange(currentPage + 1) },
        enabled = currentPage < totalPages,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("pagination_next_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
          contentDescription = strings.cdNextPage,
          tint = if (currentPage < totalPages) TextPrimary else TextSecondary.copy(alpha = 0.35f),
        )
      }
    }

    Text(
      text = strings.pageSummaryFormat(currentPage, totalPages, filteredCount),
      style = MaterialTheme.typography.labelSmall,
      color = TextSecondary,
      modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 6.dp),
    )
  }
}

@Composable
private fun PlaceGridTile(
  place: Place,
  isFavorited: Boolean,
  onClick: () -> Unit,
) {
  val strings = LocalAppStrings.current

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .clickable(onClick = onClick)
        .testTag("place_tile_${place.id}")
  ) {
    Box(modifier = Modifier.fillMaxWidth().aspectRatio(1.18f)) {
      PlaceImage(
        imageUrl = place.primaryImageUrl,
        contentDescription = place.name,
        category = place.category,
        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)),
      )
      if (place.isUserAdded) {
        Box(
          modifier =
            Modifier.align(Alignment.TopStart)
              .padding(5.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(GoldAccent.copy(alpha = 0.92f))
              .padding(horizontal = 5.dp, vertical = 2.dp),
        ) {
          Text(
            text = strings.badgeMyPlace,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = ObsidianBackground,
          )
        }
      }
      if (isFavorited) {
        Box(
          modifier =
            Modifier.align(Alignment.TopEnd)
              .padding(5.dp)
              .size(22.dp)
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.6f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Favorite,
            contentDescription = null,
            tint = FavoriteCoral,
            modifier = Modifier.size(13.dp),
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = place.name,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
      color = TextPrimary,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
