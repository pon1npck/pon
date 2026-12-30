package com.example.ui.navigation

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.auth.GoogleAuthHelper
import com.example.data.i18n.AppStrings
import com.example.data.i18n.LocalAppLanguage
import com.example.data.i18n.LocalAppStrings
import com.example.data.model.Place
import com.example.data.repository.CustomPlaceInput
import com.example.data.repository.CustomPlacesRepository
import com.example.data.repository.FirestoreCloudException
import com.example.ui.components.AddEditPlaceSheet
import com.example.ui.components.AdminPasscodeDialog
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import com.example.ui.screens.AdminGoogleSignInDialog
import com.example.ui.screens.AllPlacesScreen
import com.example.ui.screens.CategoryDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MapsDirectoryScreen
import com.example.ui.screens.PlaceDetailScreen
import com.example.ui.screens.SupportUsScreen
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.CustomPlacesUiState
import com.example.ui.viewmodel.CustomPlacesViewModel
import com.example.ui.viewmodel.GuideUiState
import kotlinx.coroutines.launch

object GuideRoutes {
  const val HOME = "home"
  const val ALL_PLACES = "all_places"
  const val MAPS = "maps"
  const val SUPPORT = "support"
  const val CATEGORY_MAP = "category_map/{categoryName}"
  const val PLACE_DETAIL = "place_detail/{placeId}"

  fun categoryMapRoute(categoryName: String): String =
    "category_map/${Uri.encode(categoryName)}"

  fun placeDetailRoute(placeId: String): String =
    "place_detail/${Uri.encode(placeId)}"
}

private sealed interface PendingAdminAction {
  data object AddPlace : PendingAdminAction

  data class EditPlace(val place: Place) : PendingAdminAction

  data class DeletePlace(val place: Place, val onDeleted: () -> Unit) : PendingAdminAction

  data object UnlockOnly : PendingAdminAction
}

private data class BottomTab(
  val route: String,
  val labelSelector: (AppStrings) -> String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val bottomTabs =
  listOf(
    BottomTab(
      route = GuideRoutes.HOME,
      labelSelector = { it.navGuide },
      selectedIcon = Icons.Rounded.Language,
      unselectedIcon = Icons.Outlined.Language,
      testTag = "nav_tab_home",
    ),
    BottomTab(
      route = GuideRoutes.ALL_PLACES,
      labelSelector = { it.navAll },
      selectedIcon = Icons.Rounded.Home,
      unselectedIcon = Icons.Outlined.Home,
      testTag = "nav_tab_all",
    ),
    BottomTab(
      route = GuideRoutes.MAPS,
      labelSelector = { it.navMaps },
      selectedIcon = Icons.Rounded.LocationOn,
      unselectedIcon = Icons.Outlined.LocationOn,
      testTag = "nav_tab_maps",
    ),
    BottomTab(
      route = GuideRoutes.SUPPORT,
      labelSelector = { it.navSupport },
      selectedIcon = Icons.Rounded.ChatBubble,
      unselectedIcon = Icons.Outlined.ChatBubbleOutline,
      testTag = "nav_tab_support",
    ),
  )

@Composable
fun KohYaoNoiGuideApp(
  state: GuideUiState.Success,
  currentUser: FirebaseUser?,
  onSignOut: () -> Unit,
  getTranslatedDescription: (Place) -> String,
  onPreloadTranslations: (List<Place>) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onToggleFavoritesFilter: () -> Unit,
  onPageChange: (Int) -> Unit,
  onToggleFavorite: (String) -> Unit,
) {
  val context = LocalContext.current
  val strings = LocalAppStrings.current
  val selectedLanguage = LocalAppLanguage.current
  val scope = rememberCoroutineScope()
  val isCloudAdmin = remember(currentUser) { GoogleAuthHelper.isPrimaryAdminUser(currentUser) }
  val signedInEmail = currentUser?.email.orEmpty()

  val customPlacesViewModel: CustomPlacesViewModel =
    viewModel(
      factory =
        viewModelFactory {
          initializer {
            val app =
              checkNotNull(this[APPLICATION_KEY]) {
                "APPLICATION_KEY missing from CreationExtras"
              }
            CustomPlacesViewModel(CustomPlacesRepository(app))
          }
        },
    )
  val customPlacesState by customPlacesViewModel.customPlacesState.collectAsStateWithLifecycle()
  val placeOverrides by customPlacesViewModel.placeOverrides.collectAsStateWithLifecycle()
  val isAdminUnlocked by customPlacesViewModel.isAdminUnlocked.collectAsStateWithLifecycle()

  LaunchedEffect(customPlacesState) {
    val errorState = customPlacesState as? CustomPlacesUiState.Error
    if (errorState != null) {
      Toast.makeText(context, errorState.message, Toast.LENGTH_LONG).show()
    }
  }

  val customPlaces =
    (customPlacesState as? CustomPlacesUiState.Success)?.places ?: emptyList()

  val mergedState =
    remember(state, customPlaces, placeOverrides) {
      if (customPlaces.isEmpty() && placeOverrides.isEmpty()) {
        state
      } else {
        val updatedBasePlaces =
          if (placeOverrides.isEmpty()) {
            state.allPlaces
          } else {
            state.allPlaces.map { base -> placeOverrides[base.id]?.applyTo(base) ?: base }
          }
        val combinedPlaces = customPlaces + updatedBasePlaces
        val countsByCategory = combinedPlaces.groupingBy { it.category }.eachCount()
        val updatedCategories =
          state.categories.map { cat ->
            cat.copy(actualCount = countsByCategory[cat.name] ?: cat.actualCount)
          }
        state.copy(categories = updatedCategories, allPlaces = combinedPlaces)
      }
    }

  LaunchedEffect(mergedState.allPlaces, selectedLanguage) {
    onPreloadTranslations(mergedState.allPlaces)
  }

  var pendingAdminAction by remember { mutableStateOf<PendingAdminAction?>(null) }
  var pendingGoogleSignInAction by remember { mutableStateOf<PendingAdminAction?>(null) }
  var showGoogleSignInDialog by remember { mutableStateOf(false) }
  var showAddPlaceSheet by remember { mutableStateOf(false) }
  var editingPlace by remember { mutableStateOf<Place?>(null) }

  var lastSignedInUid by remember { mutableStateOf(currentUser?.uid) }
  LaunchedEffect(currentUser?.uid) {
    val newUid = currentUser?.uid
    if (lastSignedInUid != null && newUid != lastSignedInUid) {
      showAddPlaceSheet = false
      editingPlace = null
      customPlacesViewModel.lockAdminMode()
    }
    lastSignedInUid = newUid
  }

  fun formatCloudError(err: Throwable, fallback: String): String {
    val cloudErr = err as? FirestoreCloudException
    return if (cloudErr?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
      strings.errorCloudAdminRequired
    } else {
      err.localizedMessage ?: fallback
    }
  }

  fun executeDelete(place: Place, onDeleted: () -> Unit) {
    val docId = place.customPlaceDocId ?: return
    val deletedToast = strings.placeDeletedSuccess
    val deleteFailedToast = strings.errorFailedDeletePlace
    scope.launch {
      customPlacesViewModel
        .deleteCustomPlace(docId)
        .onSuccess {
          Toast.makeText(context, deletedToast, Toast.LENGTH_SHORT).show()
          onDeleted()
        }
        .onFailure { err ->
          Toast.makeText(context, formatCloudError(err, deleteFailedToast), Toast.LENGTH_LONG).show()
        }
    }
  }

  fun dispatchAdminAction(action: PendingAdminAction) {
    if (currentUser == null) {
      pendingGoogleSignInAction = action
      showGoogleSignInDialog = true
      return
    }
    when (action) {
      PendingAdminAction.AddPlace -> showAddPlaceSheet = true
      is PendingAdminAction.EditPlace -> editingPlace = action.place
      is PendingAdminAction.DeletePlace -> executeDelete(action.place, action.onDeleted)
      PendingAdminAction.UnlockOnly -> Unit
    }
  }

  KohYaoNoiGuideScaffold(
    state = mergedState,
    getTranslatedDescription = getTranslatedDescription,
    isAdminUnlocked = isAdminUnlocked,
    userEmail = signedInEmail,
    isCloudAdmin = isCloudAdmin,
    onGoogleSignInClick = {
      pendingGoogleSignInAction = null
      showGoogleSignInDialog = true
    },
    onSignOut = {
      showAddPlaceSheet = false
      editingPlace = null
      pendingAdminAction = null
      pendingGoogleSignInAction = null
      customPlacesViewModel.lockAdminMode()
      onSignOut()
    },
    onSearchQueryChange = onSearchQueryChange,
    onToggleFavoritesFilter = onToggleFavoritesFilter,
    onPageChange = onPageChange,
    onToggleFavorite = onToggleFavorite,
    onAddPlaceClick = {
      if (isAdminUnlocked) {
        dispatchAdminAction(PendingAdminAction.AddPlace)
      } else {
        pendingAdminAction = PendingAdminAction.AddPlace
      }
    },
    onAdminUnlockClick = {
      pendingAdminAction = PendingAdminAction.UnlockOnly
    },
    onAdminLockClick = {
      showAddPlaceSheet = false
      editingPlace = null
      pendingAdminAction = null
      pendingGoogleSignInAction = null
      customPlacesViewModel.lockAdminMode()
    },
    onEditPlace = { place ->
      if (isAdminUnlocked) {
        dispatchAdminAction(PendingAdminAction.EditPlace(place))
      } else {
        pendingAdminAction = PendingAdminAction.EditPlace(place)
      }
    },
    onDeletePlace = { place, onDeleted ->
      if (isAdminUnlocked) {
        dispatchAdminAction(PendingAdminAction.DeletePlace(place, onDeleted))
      } else {
        pendingAdminAction = PendingAdminAction.DeletePlace(place, onDeleted)
      }
    },
  )

  if (showAddPlaceSheet || editingPlace != null) {
    val targetPlace = editingPlace
    val updatedToast = strings.placeUpdatedSuccess
    val addedToast = strings.placeAddedSuccess
    AddEditPlaceSheet(
      categories = state.categories,
      initialPlace = targetPlace,
      onDismiss = {
        showAddPlaceSheet = false
        editingPlace = null
      },
      onSubmit = { input: CustomPlaceInput ->
        val rawResult =
          if (targetPlace != null) {
            customPlacesViewModel.savePlaceEdit(targetPlace, input).onSuccess {
              Toast.makeText(context, updatedToast, Toast.LENGTH_SHORT).show()
            }
          } else {
            customPlacesViewModel.addCustomPlace(input).onSuccess {
              onPageChange(1)
              Toast.makeText(context, addedToast, Toast.LENGTH_SHORT).show()
            }
          }
        rawResult.fold(
          onSuccess = { Result.success(Unit) },
          onFailure = { err ->
            Result.failure(
              IllegalStateException(formatCloudError(err, strings.errorFailedSavePlace), err)
            )
          },
        )
      },
    )
  }

  val activeAction = pendingAdminAction
  if (activeAction != null) {
    val unlockedToast = strings.adminUnlockedToast
    AdminPasscodeDialog(
      onDismiss = { pendingAdminAction = null },
      onVerifyPasscode = customPlacesViewModel::verifyAdminPasscode,
      onUnlocked = {
        val actionToRun = pendingAdminAction
        pendingAdminAction = null
        Toast.makeText(context, unlockedToast, Toast.LENGTH_SHORT).show()
        if (actionToRun != null) {
          dispatchAdminAction(actionToRun)
        }
      },
    )
  }

  if (showGoogleSignInDialog) {
    AdminGoogleSignInDialog(
      currentEmail = signedInEmail,
      onDismiss = {
        showGoogleSignInDialog = false
        pendingGoogleSignInAction = null
      },
      onSignedIn = { signedInUser ->
        showGoogleSignInDialog = false
        val actionToRun = pendingGoogleSignInAction
        pendingGoogleSignInAction = null
        if (signedInUser != null && actionToRun != null) {
          when (actionToRun) {
            PendingAdminAction.AddPlace -> showAddPlaceSheet = true
            is PendingAdminAction.EditPlace -> editingPlace = actionToRun.place
            is PendingAdminAction.DeletePlace ->
              executeDelete(actionToRun.place, actionToRun.onDeleted)
            PendingAdminAction.UnlockOnly -> Unit
          }
        }
      },
    )
  }
}

@Composable
private fun KohYaoNoiGuideScaffold(
  state: GuideUiState.Success,
  getTranslatedDescription: (Place) -> String,
  isAdminUnlocked: Boolean,
  userEmail: String,
  isCloudAdmin: Boolean,
  onGoogleSignInClick: () -> Unit,
  onSignOut: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onToggleFavoritesFilter: () -> Unit,
  onPageChange: (Int) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onAddPlaceClick: () -> Unit,
  onAdminUnlockClick: () -> Unit,
  onAdminLockClick: () -> Unit,
  onEditPlace: (Place) -> Unit,
  onDeletePlace: (Place, () -> Unit) -> Unit,
) {
  val strings = LocalAppStrings.current
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route

  val isPlaceDetail = currentRoute?.startsWith("place_detail") == true

  fun navigateToTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianBackground)) {
    val useNavRail = maxWidth >= 840.dp

    if (useNavRail && !isPlaceDetail) {
      Row(modifier = Modifier.fillMaxSize()) {
        NavigationRail(
          containerColor = CharcoalSurface,
          contentColor = TextPrimary,
          modifier = Modifier.fillMaxHeight(),
        ) {
          bottomTabs.forEach { tab ->
            val selected =
              currentRoute == tab.route ||
                (tab.route == GuideRoutes.MAPS && currentRoute?.startsWith("category_map") == true)
            val label = tab.labelSelector(strings)
            NavigationRailItem(
              selected = selected,
              onClick = { navigateToTab(tab.route) },
              icon = {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = label,
                )
              },
              label = {
                Text(
                  text = label,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              },
              colors =
                NavigationRailItemDefaults.colors(
                  selectedIconColor = TextPrimary,
                  selectedTextColor = TextPrimary,
                  indicatorColor = GoldAccent.copy(alpha = 0.2f),
                  unselectedIconColor = TextSecondary,
                  unselectedTextColor = TextSecondary,
                ),
              modifier = Modifier.testTag(tab.testTag),
            )
          }
        }
        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          GuideNavHost(
            navController = navController,
            state = state,
            getTranslatedDescription = getTranslatedDescription,
            isAdminUnlocked = isAdminUnlocked,
            userEmail = userEmail,
            isCloudAdmin = isCloudAdmin,
            onGoogleSignInClick = onGoogleSignInClick,
            onSignOut = onSignOut,
            onSearchQueryChange = onSearchQueryChange,
            onToggleFavoritesFilter = onToggleFavoritesFilter,
            onPageChange = onPageChange,
            onToggleFavorite = onToggleFavorite,
            onAddPlaceClick = onAddPlaceClick,
            onAdminUnlockClick = onAdminUnlockClick,
            onAdminLockClick = onAdminLockClick,
            onEditPlace = onEditPlace,
            onDeletePlace = onDeletePlace,
          )
        }
      }
    } else {
      Scaffold(
        containerColor = ObsidianBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
          if (!isPlaceDetail) {
            Column {
              HorizontalDivider(color = DividerSubtle, thickness = 0.8.dp)
              NavigationBar(
                containerColor = Color(0xFF151619),
                tonalElevation = 0.dp,
              ) {
                bottomTabs.forEach { tab ->
                  val selected =
                    currentRoute == tab.route ||
                      (tab.route == GuideRoutes.MAPS &&
                        currentRoute?.startsWith("category_map") == true)
                  val label = tab.labelSelector(strings)
                  NavigationBarItem(
                    selected = selected,
                    onClick = { navigateToTab(tab.route) },
                    icon = {
                      Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = label,
                        modifier = Modifier.size(22.dp),
                      )
                    },
                    label = {
                      Text(
                        text = label,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    },
                    colors =
                      NavigationBarItemDefaults.colors(
                        selectedIconColor = TextPrimary,
                        selectedTextColor = TextPrimary,
                        indicatorColor = GoldAccent.copy(alpha = 0.18f),
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                      ),
                    modifier = Modifier.testTag(tab.testTag),
                  )
                }
              }
            }
          }
        },
      ) { innerPadding ->
          GuideNavHost(
            navController = navController,
            state = state,
            getTranslatedDescription = getTranslatedDescription,
            isAdminUnlocked = isAdminUnlocked,
            userEmail = userEmail,
            isCloudAdmin = isCloudAdmin,
            onGoogleSignInClick = onGoogleSignInClick,
            onSignOut = onSignOut,
            onSearchQueryChange = onSearchQueryChange,
            onToggleFavoritesFilter = onToggleFavoritesFilter,
            onPageChange = onPageChange,
            onToggleFavorite = onToggleFavorite,
            onAddPlaceClick = onAddPlaceClick,
            onAdminUnlockClick = onAdminUnlockClick,
            onAdminLockClick = onAdminLockClick,
            onEditPlace = onEditPlace,
            onDeletePlace = onDeletePlace,
            modifier = Modifier.padding(innerPadding),
          )
      }
    }
  }
}

@Composable
private fun GuideNavHost(
  navController: androidx.navigation.NavHostController,
  state: GuideUiState.Success,
  getTranslatedDescription: (Place) -> String,
  isAdminUnlocked: Boolean,
  userEmail: String,
  isCloudAdmin: Boolean,
  onGoogleSignInClick: () -> Unit,
  onSignOut: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onToggleFavoritesFilter: () -> Unit,
  onPageChange: (Int) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onAddPlaceClick: () -> Unit,
  onAdminUnlockClick: () -> Unit,
  onAdminLockClick: () -> Unit,
  onEditPlace: (Place) -> Unit,
  onDeletePlace: (Place, () -> Unit) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current

  NavHost(
    navController = navController,
    startDestination = GuideRoutes.HOME,
    modifier = modifier.fillMaxSize(),
  ) {
    composable(GuideRoutes.HOME) {
      HomeScreen(
        categories = state.categories,
        onCategoryClick = { category ->
          navController.navigate(GuideRoutes.categoryMapRoute(category.name))
        },
      )
    }

    composable(GuideRoutes.ALL_PLACES) {
      AllPlacesScreen(
        places = state.pagedAllPlaces,
        totalCount = state.allPlaces.size,
        filteredCount = state.filteredAllPlaces.size,
        currentPage = state.clampedAllPlacesPage,
        totalPages = state.allPlacesTotalPages,
        favoriteIds = state.favoriteIds,
        searchQuery = state.allPlacesSearchQuery,
        showOnlyFavorites = state.showOnlyFavorites,
        isAdminUnlocked = isAdminUnlocked,
        userEmail = userEmail,
        isCloudAdmin = isCloudAdmin,
        onGoogleSignInClick = onGoogleSignInClick,
        onSignOut = onSignOut,
        onSearchQueryChange = onSearchQueryChange,
        onToggleFavoritesFilter = onToggleFavoritesFilter,
        onPageChange = onPageChange,
        onAddPlaceClick = onAddPlaceClick,
        onAdminUnlockClick = onAdminUnlockClick,
        onAdminLockClick = onAdminLockClick,
        onPlaceClick = { place ->
          navController.navigate(GuideRoutes.placeDetailRoute(place.id))
        },
      )
    }

    composable(GuideRoutes.MAPS) {
      MapsDirectoryScreen(
        categories = state.categories,
        onCategoryClick = { category ->
          navController.navigate(GuideRoutes.categoryMapRoute(category.name))
        },
      )
    }

    composable(GuideRoutes.SUPPORT) {
      SupportUsScreen()
    }

    composable(
      route = GuideRoutes.CATEGORY_MAP,
      arguments = listOf(navArgument("categoryName") { type = NavType.StringType }),
    ) { backStackEntry ->
      val encodedName = backStackEntry.arguments?.getString("categoryName").orEmpty()
      val categoryName = Uri.decode(encodedName)
      val categoryPlaces = state.placesForCategory(categoryName)

      CategoryDetailScreen(
        categoryName = categoryName,
        allCategoryPlaces = categoryPlaces,
        getTranslatedDescription = getTranslatedDescription,
        onBack = { navController.popBackStack() },
        onPlaceClick = { place ->
          navController.navigate(GuideRoutes.placeDetailRoute(place.id))
        },
      )
    }

    composable(
      route = GuideRoutes.PLACE_DETAIL,
      arguments = listOf(navArgument("placeId") { type = NavType.StringType }),
    ) { backStackEntry ->
      val encodedId = backStackEntry.arguments?.getString("placeId").orEmpty()
      val placeId = Uri.decode(encodedId)
      val place = state.findPlaceById(placeId)

      if (place != null) {
        PlaceDetailScreen(
          place = place,
          translatedDescription = getTranslatedDescription(place),
          isFavorited = state.favoriteIds.contains(place.id),
          onBack = { navController.popBackStack() },
          onToggleFavorite = { onToggleFavorite(place.id) },
          onCategoryClick = { categoryName ->
            navController.navigate(GuideRoutes.categoryMapRoute(categoryName))
          },
          onEditClick = { onEditPlace(place) },
          onDeleteClick =
            if (place.isUserAdded) {
              {
                onDeletePlace(place) {
                  navController.popBackStack()
                }
              }
            } else null,
        )
      } else {
        Box(modifier = Modifier.fillMaxSize().background(ObsidianBackground)) {
          Text(
            text = strings.placeNotFound,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            modifier = Modifier.padding(24.dp),
          )
        }
      }
    }
  }
}
