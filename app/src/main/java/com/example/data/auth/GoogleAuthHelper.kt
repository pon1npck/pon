package com.example.data.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

val CLOUD_ADMIN_EMAILS =
  setOf(
    "kynlocalguide@gmail.com",
    "pon1npck@gmail.com",
  )

tailrec fun Context.findActivity(): Activity? =
  when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
  }

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
  val listener = FirebaseAuth.AuthStateListener { auth -> trySend(auth.currentUser) }
  addAuthStateListener(listener)
  awaitClose { removeAuthStateListener(listener) }
}

sealed interface GoogleSignInOutcome {
  data class Success(val user: FirebaseUser?) : GoogleSignInOutcome

  data object Cancelled : GoogleSignInOutcome

  data class Failed(val message: String) : GoogleSignInOutcome
}

object GoogleAuthHelper {
  private const val TAG = "GoogleAuthHelper"

  fun isPrimaryAdminEmail(email: String?, isVerified: Boolean = true): Boolean {
    if (!isVerified || email.isNullOrBlank()) return false
    return CLOUD_ADMIN_EMAILS.any { it.equals(email.trim(), ignoreCase = true) }
  }

  fun isPrimaryAdminUser(user: FirebaseUser?): Boolean {
    if (user == null) return false
    return isPrimaryAdminEmail(user.email, user.isEmailVerified)
  }

  suspend fun attemptAutoSignIn(activity: Activity) {
    if (Firebase.auth.currentUser != null) return
    val serverClientId =
      runCatching { activity.getString(R.string.default_web_client_id) }.getOrNull().orEmpty()
    if (serverClientId.isBlank()) return

    val credentialManager = CredentialManager.create(activity)
    val googleIdOption =
      GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setAutoSelectEnabled(true)
        .setServerClientId(serverClientId)
        .build()
    val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()

    try {
      val result = credentialManager.getCredential(activity, request)
      signInWithGoogleCredentialResult(result)
    } catch (_: NoCredentialException) {
      // Guests remain read-only without blocking app startup.
    } catch (_: GetCredentialCancellationException) {
      // User cancelled silent prompt.
    } catch (e: GetCredentialException) {
      Log.d(TAG, "Silent auto sign-in skipped: ${e.type}")
    } catch (e: Exception) {
      Log.w(TAG, "Silent auto sign-in failed cleanly", e)
    }
  }

  suspend fun signInWithGoogle(
    activity: Activity,
    noCredentialMessage: String,
    genericErrorMessage: String,
  ): GoogleSignInOutcome {
    val serverClientId =
      runCatching { activity.getString(R.string.default_web_client_id) }.getOrNull().orEmpty()
    if (serverClientId.isBlank()) {
      return GoogleSignInOutcome.Failed(genericErrorMessage)
    }

    val credentialManager = CredentialManager.create(activity)
    val signInOption =
      GetSignInWithGoogleOption.Builder(serverClientId = serverClientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()

    return try {
      val result = credentialManager.getCredential(activity, request)
      val user = signInWithGoogleCredentialResult(result)
      GoogleSignInOutcome.Success(user)
    } catch (_: GetCredentialCancellationException) {
      GoogleSignInOutcome.Cancelled
    } catch (_: NoCredentialException) {
      GoogleSignInOutcome.Failed(noCredentialMessage)
    } catch (e: GetCredentialException) {
      Log.w(TAG, "Google CredentialManager sign-in failed: ${e.type}", e)
      GoogleSignInOutcome.Failed(e.errorMessage?.toString() ?: genericErrorMessage)
    } catch (e: Exception) {
      Log.w(TAG, "Firebase Google sign-in failed", e)
      GoogleSignInOutcome.Failed(e.localizedMessage ?: genericErrorMessage)
    }
  }

  private suspend fun signInWithGoogleCredentialResult(result: GetCredentialResponse): FirebaseUser? {
    val credential = result.credential
    if (
      credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
      val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
      val firebaseCredential =
        GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
      val authResult = Firebase.auth.signInWithCredential(firebaseCredential).await()
      return authResult.user
    }
    throw IllegalStateException("Unsupported credential type: ${credential.type}")
  }

  suspend fun signOut(context: Context) {
    withContext(NonCancellable) {
      runCatching { Firebase.auth.signOut() }
      runCatching {
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
      }
    }
  }
}
