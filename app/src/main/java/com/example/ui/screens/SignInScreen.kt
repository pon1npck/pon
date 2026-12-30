package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.auth.GoogleAuthHelper
import com.example.data.auth.GoogleSignInOutcome
import com.example.data.auth.findActivity
import com.example.data.i18n.LocalAppStrings
import com.example.ui.components.LanguageSwitcherButton
import com.example.ui.theme.AndamanTeal
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.FavoriteCoral
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

@Composable
fun AdminGoogleSignInDialog(
  currentEmail: String,
  onDismiss: () -> Unit,
  onSignedIn: (FirebaseUser?) -> Unit,
) {
  val context = LocalContext.current
  val strings = LocalAppStrings.current
  val scope = rememberCoroutineScope()

  var isLoading by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = { if (!isLoading) onDismiss() },
    containerColor = CharcoalSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    icon = {
      Box(
        modifier =
          Modifier.size(52.dp)
            .clip(CircleShape)
            .background(GoldAccent.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.AdminPanelSettings,
          contentDescription = null,
          tint = GoldAccent,
          modifier = Modifier.size(28.dp),
        )
      }
    },
    title = {
      Text(
        text = strings.adminSignInDialogTitle,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = strings.adminSignInDialogMessage,
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
        if (currentEmail.isNotBlank()) {
          Text(
            text = strings.signedInAsFormat(currentEmail),
            style = MaterialTheme.typography.labelMedium,
            color = GoldAccent,
          )
        }
        if (errorText != null) {
          Text(
            text = errorText!!,
            style = MaterialTheme.typography.bodySmall,
            color = FavoriteCoral,
            modifier =
              Modifier.fillMaxWidth()
                .background(FavoriteCoral.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                .border(0.8.dp, FavoriteCoral.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("admin_google_signin_error"),
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (isLoading) return@Button
          val activity = context.findActivity()
          if (activity == null) {
            errorText = strings.signInFailed
            return@Button
          }
          isLoading = true
          errorText = null
          scope.launch {
            if (currentEmail.isNotBlank()) {
              GoogleAuthHelper.signOut(context)
            }
            when (
              val outcome =
                GoogleAuthHelper.signInWithGoogle(
                  activity = activity,
                  noCredentialMessage = strings.signInNoCredential,
                  genericErrorMessage = strings.signInFailed,
                )
            ) {
              is GoogleSignInOutcome.Success -> {
                isLoading = false
                onSignedIn(outcome.user)
              }
              GoogleSignInOutcome.Cancelled -> {
                isLoading = false
              }
              is GoogleSignInOutcome.Failed -> {
                isLoading = false
                errorText = outcome.message
              }
            }
          }
        },
        enabled = !isLoading,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = GoldAccent,
            contentColor = ObsidianBackground,
          ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.height(48.dp).testTag("admin_google_signin_confirm"),
      ) {
        if (isLoading) {
          CircularProgressIndicator(
            color = ObsidianBackground,
            strokeWidth = 2.dp,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = strings.signInLoading,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            softWrap = false,
          )
        } else {
          Icon(
            imageVector = Icons.Rounded.Login,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text =
              if (currentEmail.isNotBlank()) strings.actionSwitchGoogleAccount
              else strings.signInButton,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            softWrap = false,
          )
        }
      }
    },
    dismissButton = {
      TextButton(
        onClick = { if (!isLoading) onDismiss() },
        enabled = !isLoading,
        modifier = Modifier.height(48.dp).testTag("admin_google_signin_cancel"),
      ) {
        Text(strings.actionCancel, color = TextSecondary)
      }
    },
  )
}

@Composable
fun SignInScreen(
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val strings = LocalAppStrings.current
  val scope = rememberCoroutineScope()

  var isLoading by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(ObsidianBackground)
        .navigationBarsPadding(),
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(modifier = Modifier.fillMaxWidth().height(230.dp)) {
        Image(
          painter = painterResource(R.drawable.home_hero_banner),
          contentDescription = strings.heroBannerDesc,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colorStops =
                    arrayOf(
                      0.0f to Color.Black.copy(alpha = 0.45f),
                      0.55f to Color.Transparent,
                      1.0f to ObsidianBackground,
                    )
                )
              )
        )
        Box(
          modifier =
            Modifier.align(Alignment.TopEnd)
              .windowInsetsPadding(WindowInsets.statusBars)
              .padding(top = 8.dp, end = 12.dp)
        ) {
          LanguageSwitcherButton(containerColor = Color.Black.copy(alpha = 0.58f))
        }
      }

      Column(
        modifier =
          Modifier.widthIn(max = 480.dp)
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Image(
          painter = painterResource(R.drawable.logo_koh_yao_noi),
          contentDescription = strings.appEmblemDesc,
          contentScale = ContentScale.Fit,
          modifier = Modifier.size(104.dp),
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = strings.appTitleFull,
          style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
          color = TextPrimary,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = strings.signInSubtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(22.dp))

        Card(
          colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
          shape = RoundedCornerShape(16.dp),
          modifier =
            Modifier.fillMaxWidth()
              .border(0.8.dp, DividerSubtle, RoundedCornerShape(16.dp)),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            SignInFeatureRow(
              icon = Icons.Rounded.CloudSync,
              tint = AndamanTeal,
              text = strings.signInCloudSyncBullet,
            )
            SignInFeatureRow(
              icon = Icons.Rounded.BookmarkAdded,
              tint = GoldAccent,
              text = strings.signInSavedBullet,
            )
          }
        }

        if (errorText != null) {
          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = errorText!!,
            style = MaterialTheme.typography.bodySmall,
            color = FavoriteCoral,
            textAlign = TextAlign.Center,
            modifier =
              Modifier.fillMaxWidth()
                .background(FavoriteCoral.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                .border(0.8.dp, FavoriteCoral.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("google_sign_in_error"),
          )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
          onClick = {
            if (isLoading) return@Button
            val activity = context.findActivity()
            if (activity == null) {
              errorText = strings.signInFailed
              return@Button
            }
            isLoading = true
            errorText = null
            scope.launch {
              when (
                val outcome =
                  GoogleAuthHelper.signInWithGoogle(
                    activity = activity,
                    noCredentialMessage = strings.signInNoCredential,
                    genericErrorMessage = strings.signInFailed,
                  )
              ) {
                is GoogleSignInOutcome.Success -> {
                  isLoading = false
                }
                GoogleSignInOutcome.Cancelled -> {
                  isLoading = false
                }
                is GoogleSignInOutcome.Failed -> {
                  isLoading = false
                  errorText = outcome.message
                }
              }
            }
          },
          enabled = !isLoading,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = GoldAccent,
              contentColor = ObsidianBackground,
            ),
          shape = RoundedCornerShape(14.dp),
          contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
          modifier =
            Modifier.fillMaxWidth()
              .height(54.dp)
              .testTag("google_sign_in_button"),
        ) {
          if (isLoading) {
            CircularProgressIndicator(
              color = ObsidianBackground,
              strokeWidth = 2.dp,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = strings.signInLoading,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            )
          } else {
            Icon(
              imageVector = Icons.Rounded.Login,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = strings.signInButton,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            )
          }
        }

        Spacer(modifier = Modifier.height(32.dp))
      }
    }
  }
}

@Composable
private fun SignInFeatureRow(
  icon: ImageVector,
  tint: Color,
  text: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier =
        Modifier.size(34.dp)
          .clip(CircleShape)
          .background(CharcoalElevated),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(18.dp),
      )
    }
    Text(
      text = text,
      style = MaterialTheme.typography.bodyMedium,
      color = TextPrimary,
      modifier = Modifier.weight(1f),
    )
  }
}
