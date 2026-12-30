package com.example.data.i18n

import android.content.Context
import com.example.data.model.Place
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject

class DescriptionTranslationCache(context: Context) {

  private val cacheFile = File(context.applicationContext.filesDir, "description_translations_cache.json")
  private val memoryCache = ConcurrentHashMap<String, String>()
  private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val writeLock = Any()

  init {
    loadFromDisk()
  }

  private fun cacheKey(placeId: String, language: AppLanguage, sourceDescription: String): String =
    "${placeId}|${language.code}|${sourceDescription.hashCode()}"

  private fun loadFromDisk() {
    try {
      if (!cacheFile.exists()) return
      val content = cacheFile.readText()
      if (content.isBlank()) return
      val json = JSONObject(content)
      val keys = json.keys()
      while (keys.hasNext()) {
        val key = keys.next()
        val value = json.optString(key, "")
        if (value.isNotEmpty()) {
          memoryCache[key] = value
        }
      }
    } catch (_: Throwable) {
      // Ignore corrupt cache file; it will be regenerated cleanly
    }
  }

  private fun persistSnapshotAsync() {
    ioScope.launch {
      synchronized(writeLock) {
        try {
          val json = JSONObject()
          memoryCache.forEach { (k, v) -> json.put(k, v) }
          cacheFile.writeText(json.toString())
        } catch (_: Throwable) {
          // Non-fatal cache write failure
        }
      }
    }
  }

  fun preloadLanguage(places: List<Place>, language: AppLanguage) {
    if (language == AppLanguage.EN) return
    ioScope.launch {
      var changed = false
      places.forEach { place ->
        if (place.description.isNotBlank()) {
          val key = cacheKey(place.id, language, place.description)
          if (!memoryCache.containsKey(key)) {
            val translated = PlaceDescriptionCatalog.translate(place.description, language)
            if (translated.isNotBlank()) {
              memoryCache[key] = translated
              changed = true
            }
          }
        }
      }
      if (changed) {
        synchronized(writeLock) {
          try {
            val json = JSONObject()
            memoryCache.forEach { (k, v) -> json.put(k, v) }
            cacheFile.writeText(json.toString())
          } catch (_: Throwable) {}
        }
      }
    }
  }

  fun getTranslatedDescription(place: Place, language: AppLanguage): String {
    if (language == AppLanguage.EN || place.description.isBlank()) {
      return place.description
    }
    val key = cacheKey(place.id, language, place.description)
    memoryCache[key]?.let { return it }

    val translated = PlaceDescriptionCatalog.translate(place.description, language)
    if (translated.isNotBlank()) {
      memoryCache[key] = translated
      persistSnapshotAsync()
    }
    return translated
  }
}
