package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.auth.GoogleAuthHelper
import com.example.data.auth.authStateFlow
import com.example.data.i18n.LocalAppLanguage
import com.example.data.i18n.LocalAppStrings
import com.example.data.i18n.LocalSetAppLanguage
import com.example.data.i18n.stringsForLanguage
import com.example.ui.navigation.KohYaoNoiGuideApp
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.KohYaoNoiTheme
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GuideUiState
import com.example.ui.viewmodel.GuideViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
    )

    setContent {
      KohYaoNoiTheme {
        val viewModel: GuideViewModel =
          viewModel(factory = GuideViewModel.factory(application))
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
        val strings = remember(selectedLanguage) { stringsForLanguage(selectedLanguage) }
        val scope = rememberCoroutineScope()

        val authUser by
          remember { Firebase.auth.authStateFlow() }
            .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

        LaunchedEffect(Unit) {
          if (Firebase.auth.currentUser == null) {
            GoogleAuthHelper.attemptAutoSignIn(this@MainActivity)
          }
        }

        CompositionLocalProvider(
          LocalAppLanguage provides selectedLanguage,
          LocalAppStrings provides strings,
          LocalSetAppLanguage provides viewModel::setAppLanguage,
        ) {
          when (val state = uiState) {
            is GuideUiState.Loading -> {
              Box(
                modifier = Modifier.fillMaxSize().background(ObsidianBackground),
                contentAlignment = Alignment.Center,
              ) {
                CircularProgressIndicator(color = GoldAccent)
              }
            }

            is GuideUiState.Error -> {
              Column(
                modifier = Modifier.fillMaxSize().background(ObsidianBackground).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text(
                  text = strings.errorLoadTitle,
                  style = MaterialTheme.typography.titleMedium,
                  color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = state.message,
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextSecondary,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = viewModel::loadData) {
                  Text(strings.actionRetry)
                }
              }
            }

            is GuideUiState.Success -> {
              KohYaoNoiGuideApp(
                state = state,
                currentUser = authUser,
                onSignOut = {
                  scope.launch { GoogleAuthHelper.signOut(this@MainActivity) }
                },
                getTranslatedDescription = { place ->
                  viewModel.getTranslatedDescription(place, selectedLanguage)
                },
                onPreloadTranslations = { places ->
                  viewModel.preloadDescriptions(places, selectedLanguage)
                },
                onSearchQueryChange = viewModel::setAllPlacesSearchQuery,
                onToggleFavoritesFilter = viewModel::toggleFavoritesFilter,
                onPageChange = viewModel::setAllPlacesPage,
                onToggleFavorite = viewModel::toggleFavorite,
              )
            }
          }
        }
      }
    }
  }
}
