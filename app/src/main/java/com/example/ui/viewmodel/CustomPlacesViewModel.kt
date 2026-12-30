package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.auth.AdminPasscodeManager
import com.example.data.model.Place
import com.example.data.repository.CustomPlaceInput
import com.example.data.repository.CustomPlacesRepository
import com.example.data.repository.PlaceOverrideRecord
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface CustomPlacesUiState {
  data object Loading : CustomPlacesUiState

  data class Success(val places: List<Place>) : CustomPlacesUiState

  data class Error(val message: String) : CustomPlacesUiState
}

class CustomPlacesViewModel(
  private val repository: CustomPlacesRepository,
) : ViewModel() {

  private val _isAdminUnlocked = MutableStateFlow(false)
  val isAdminUnlocked: StateFlow<Boolean> = _isAdminUnlocked.asStateFlow()

  val customPlacesState: StateFlow<CustomPlacesUiState> =
    repository
      .observeCustomPlaces()
      .map<List<Place>, CustomPlacesUiState> { CustomPlacesUiState.Success(it) }
      .catch { error ->
        if (error is CancellationException) throw error
        val cause = error.cause
        if (cause is CancellationException) throw cause
        Log.w(TAG, "Error observing shared places", error)
        emit(CustomPlacesUiState.Error(error.message ?: "Failed to sync shared places"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = CustomPlacesUiState.Loading,
      )

  val placeOverrides: StateFlow<Map<String, PlaceOverrideRecord>> =
    repository
      .observePlaceOverrides()
      .catch { error ->
        if (error is CancellationException) throw error
        val cause = error.cause
        if (cause is CancellationException) throw cause
        Log.w(TAG, "Error observing shared place overrides", error)
        emit(emptyMap())
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyMap(),
      )

  fun verifyAdminPasscode(passcode: String): Boolean {
    val valid = AdminPasscodeManager.verify(passcode)
    if (valid) {
      _isAdminUnlocked.value = true
    }
    return valid
  }

  fun lockAdminMode() {
    _isAdminUnlocked.value = false
  }

  suspend fun addCustomPlace(input: CustomPlaceInput): Result<Unit> {
    if (!_isAdminUnlocked.value) {
      return Result.failure(IllegalStateException("Admin passcode verification required."))
    }
    return repository.addCustomPlace(input)
  }

  suspend fun savePlaceEdit(place: Place, input: CustomPlaceInput): Result<Unit> {
    if (!_isAdminUnlocked.value) {
      return Result.failure(IllegalStateException("Admin passcode verification required."))
    }
    val docId = place.customPlaceDocId
    return if (docId != null) {
      repository.updateSharedPlaceIfDoc(docId, input)
    } else {
      repository.savePlaceOverride(place.id, input)
    }
  }

  private suspend fun CustomPlacesRepository.updateSharedPlaceIfDoc(
    docId: String,
    input: CustomPlaceInput,
  ): Result<Unit> = updateCustomPlace(docId, input)

  suspend fun deleteCustomPlace(docId: String): Result<Unit> {
    if (!_isAdminUnlocked.value) {
      return Result.failure(IllegalStateException("Admin passcode verification required."))
    }
    return repository.deleteCustomPlace(docId)
  }

  private companion object {
    const val TAG = "CustomPlacesVM"
    const val STOP_TIMEOUT_MILLIS = 5_000L
  }
}
