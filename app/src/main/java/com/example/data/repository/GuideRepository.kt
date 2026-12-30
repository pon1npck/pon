package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.csv.CsvParser
import com.example.data.i18n.AppLanguage
import com.example.data.model.Category
import com.example.data.model.Place
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.guideDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "koh_yao_noi_prefs")

class GuideRepository(private val context: Context) {

  private object PrefKeys {
    val FAVORITE_IDS = stringSetPreferencesKey("favorite_place_ids")
    val FAVORITES_INITIALIZED = booleanPreferencesKey("favorites_initialized")
    val APP_LANGUAGE = stringPreferencesKey("app_language")
  }

  val favoriteIdsFlow: Flow<Set<String>> =
    context.guideDataStore.data.map { prefs -> prefs[PrefKeys.FAVORITE_IDS] ?: emptySet() }

  val selectedLanguageFlow: Flow<AppLanguage> =
    context.guideDataStore.data.map { prefs -> AppLanguage.fromCode(prefs[PrefKeys.APP_LANGUAGE]) }

  suspend fun setAppLanguage(language: AppLanguage) {
    context.guideDataStore.edit { prefs -> prefs[PrefKeys.APP_LANGUAGE] = language.code }
  }

  suspend fun loadGuideData(): Pair<List<Category>, List<Place>> =
    withContext(Dispatchers.IO) {
      val categoriesCsv = context.assets.open("categories.csv").bufferedReader().use { it.readText() }
      val itemsCsv = context.assets.open("items.csv").bufferedReader().use { it.readText() }

      val places = CsvParser.parsePlaces(itemsCsv)
      val rawCategories = CsvParser.parseCategories(categoriesCsv)
      val countsByCategory = places.groupingBy { it.category }.eachCount()

      val categories =
        rawCategories.map { cat ->
          val count = countsByCategory[cat.name] ?: cat.declaredCount
          cat.copy(actualCount = count)
        }

      initializeDefaultFavoritesIfNeeded(places)
      categories to places
    }

  private suspend fun initializeDefaultFavoritesIfNeeded(places: List<Place>) {
    context.guideDataStore.edit { prefs ->
      val initialized = prefs[PrefKeys.FAVORITES_INITIALIZED] ?: false
      if (!initialized) {
        val defaultIds = places.filter { it.defaultFavorited }.map { it.id }.toSet()
        prefs[PrefKeys.FAVORITE_IDS] = defaultIds
        prefs[PrefKeys.FAVORITES_INITIALIZED] = true
      }
    }
  }

  suspend fun toggleFavorite(placeId: String) {
    context.guideDataStore.edit { prefs ->
      val current = prefs[PrefKeys.FAVORITE_IDS]?.toMutableSet() ?: mutableSetOf()
      if (current.contains(placeId)) {
        current.remove(placeId)
      } else {
        current.add(placeId)
      }
      prefs[PrefKeys.FAVORITE_IDS] = current
      prefs[PrefKeys.FAVORITES_INITIALIZED] = true
    }
  }
}
