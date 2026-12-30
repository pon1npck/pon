package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.i18n.AppLanguage
import com.example.data.i18n.DescriptionTranslationCache
import com.example.data.i18n.PlaceDescriptionCatalog
import com.example.data.i18n.categoryDisplayName
import com.example.data.i18n.stringsForLanguage
import com.example.data.model.Category
import com.example.data.model.Place
import com.example.data.repository.GuideRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

const val ALL_PLACES_PAGE_SIZE = 15

sealed interface GuideUiState {
  data object Loading : GuideUiState

  data class Success(
    val categories: List<Category>,
    val allPlaces: List<Place>,
    val favoriteIds: Set<String>,
    val allPlacesSearchQuery: String,
    val showOnlyFavorites: Boolean,
    val allPlacesPage: Int = 1,
    val selectedLanguage: AppLanguage = AppLanguage.EN,
  ) : GuideUiState {
    val filteredAllPlaces: List<Place>
      get() {
        val query = allPlacesSearchQuery.trim()
        val localizedStrings =
          if (selectedLanguage == AppLanguage.EN) null else stringsForLanguage(selectedLanguage)
        return allPlaces.filter { place ->
          val matchesFav = !showOnlyFavorites || favoriteIds.contains(place.id)
          val matchesQuery =
            query.isEmpty() ||
              place.name.contains(query, ignoreCase = true) ||
              place.nameThai.contains(query, ignoreCase = true) ||
              place.category.contains(query, ignoreCase = true) ||
              (localizedStrings?.categoryDisplayName(place.category)?.contains(query, ignoreCase = true) == true) ||
              place.description.contains(query, ignoreCase = true) ||
              (selectedLanguage != AppLanguage.EN &&
                PlaceDescriptionCatalog.translate(place.description, selectedLanguage)
                  .contains(query, ignoreCase = true))
          matchesFav && matchesQuery
        }
      }

    val allPlacesTotalPages: Int
      get() = ((filteredAllPlaces.size + ALL_PLACES_PAGE_SIZE - 1) / ALL_PLACES_PAGE_SIZE).coerceAtLeast(1)

    val clampedAllPlacesPage: Int
      get() = allPlacesPage.coerceIn(1, allPlacesTotalPages)

    val pagedAllPlaces: List<Place>
      get() {
        val filtered = filteredAllPlaces
        if (filtered.isEmpty()) return emptyList()
        val fromIndex = (clampedAllPlacesPage - 1) * ALL_PLACES_PAGE_SIZE
        val toIndex = (fromIndex + ALL_PLACES_PAGE_SIZE).coerceAtMost(filtered.size)
        return filtered.subList(fromIndex, toIndex)
      }

    fun placesForCategory(categoryName: String, query: String = ""): List<Place> {
      val trimmed = query.trim()
      return allPlaces.filter { place ->
        place.category.equals(categoryName, ignoreCase = true) &&
          (trimmed.isEmpty() ||
            place.name.contains(trimmed, ignoreCase = true) ||
            place.nameThai.contains(trimmed, ignoreCase = true) ||
            place.description.contains(trimmed, ignoreCase = true) ||
            (selectedLanguage != AppLanguage.EN &&
              PlaceDescriptionCatalog.translate(place.description, selectedLanguage)
                .contains(trimmed, ignoreCase = true)))
      }
    }

    fun findPlaceById(placeId: String): Place? = allPlaces.find { it.id == placeId }

    fun findCategoryByName(categoryName: String): Category? =
      categories.find { it.name.equals(categoryName, ignoreCase = true) }
  }

  data class Error(val message: String) : GuideUiState
}

class GuideViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = GuideRepository(application.applicationContext)
  private val descriptionCache = DescriptionTranslationCache(application.applicationContext)

  private val categoriesFlow = MutableStateFlow<List<Category>>(emptyList())
  private val placesFlow = MutableStateFlow<List<Place>>(emptyList())
  private val isLoadedFlow = MutableStateFlow(false)
  private val errorFlow = MutableStateFlow<String?>(null)
  private val searchQueryFlow = MutableStateFlow("")
  private val showOnlyFavoritesFlow = MutableStateFlow(false)
  private val allPlacesPageFlow = MutableStateFlow(1)

  val selectedLanguage: StateFlow<AppLanguage> =
    repository.selectedLanguageFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = AppLanguage.EN,
    )

  val uiState: StateFlow<GuideUiState> =
    combine(
        categoriesFlow,
        placesFlow,
        repository.favoriteIdsFlow,
        searchQueryFlow,
        showOnlyFavoritesFlow,
        allPlacesPageFlow,
        isLoadedFlow,
        errorFlow,
        selectedLanguage,
      ) { values ->
        @Suppress("UNCHECKED_CAST")
        val categories = values[0] as List<Category>
        @Suppress("UNCHECKED_CAST")
        val places = values[1] as List<Place>
        @Suppress("UNCHECKED_CAST")
        val favs = values[2] as Set<String>
        val query = values[3] as String
        val onlyFavs = values[4] as Boolean
        val page = values[5] as Int
        val loaded = values[6] as Boolean
        val error = values[7] as String?
        val language = values[8] as AppLanguage

        when {
          error != null -> GuideUiState.Error(error)
          !loaded -> GuideUiState.Loading
          else ->
            GuideUiState.Success(
              categories = categories,
              allPlaces = places,
              favoriteIds = favs,
              allPlacesSearchQuery = query,
              showOnlyFavorites = onlyFavs,
              allPlacesPage = page,
              selectedLanguage = language,
            )
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GuideUiState.Loading,
      )

  init {
    loadData()
    viewModelScope.launch {
      combine(placesFlow, selectedLanguage) { places, lang -> places to lang }
        .collect { (places, lang) ->
          if (places.isNotEmpty() && lang != AppLanguage.EN) {
            descriptionCache.preloadLanguage(places, lang)
          }
        }
    }
  }

  fun loadData() {
    viewModelScope.launch {
      errorFlow.value = null
      try {
        val (categories, places) = repository.loadGuideData()
        categoriesFlow.value = categories
        placesFlow.value = places
        isLoadedFlow.value = true
      } catch (t: Throwable) {
        errorFlow.value = t.message ?: "Failed to load Koh Yao Noi guide data"
      }
    }
  }

  fun setAppLanguage(language: AppLanguage) {
    descriptionCache.preloadLanguage(placesFlow.value, language)
    viewModelScope.launch { repository.setAppLanguage(language) }
  }

  fun getTranslatedDescription(place: Place, language: AppLanguage = selectedLanguage.value): String =
    descriptionCache.getTranslatedDescription(place, language)

  fun preloadDescriptions(places: List<Place>, language: AppLanguage) {
    if (places.isNotEmpty() && language != AppLanguage.EN) {
      descriptionCache.preloadLanguage(places, language)
    }
  }

  fun setAllPlacesSearchQuery(query: String) {
    searchQueryFlow.value = query
    allPlacesPageFlow.value = 1
  }

  fun toggleFavoritesFilter() {
    showOnlyFavoritesFlow.value = !showOnlyFavoritesFlow.value
    allPlacesPageFlow.value = 1
  }

  fun setAllPlacesPage(page: Int) {
    allPlacesPageFlow.value = page.coerceAtLeast(1)
  }

  fun toggleFavorite(placeId: String) {
    viewModelScope.launch { repository.toggleFavorite(placeId) }
  }

  companion object {
    fun factory(application: Application): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return GuideViewModel(application) as T
        }
      }
  }
}
