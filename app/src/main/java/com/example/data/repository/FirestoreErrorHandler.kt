package com.example.data.repository

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import org.json.JSONObject

enum class OperationType {
  CREATE,
  UPDATE,
  DELETE,
  LIST,
  GET,
  WRITE,
}

class FirestoreCloudException(
  val code: FirebaseFirestoreException.Code?,
  val structuredMessage: String,
  cause: Throwable? = null,
) : Exception(structuredMessage, cause)

fun handleFirestoreError(
  error: Exception,
  operationType: OperationType,
  path: String?,
): Nothing {
  val auth = runCatching { Firebase.auth.currentUser }.getOrNull()
  val json =
    JSONObject().apply {
      put("error", error.message ?: error.toString())
      put("operationType", operationType.name.lowercase())
      put("path", path ?: JSONObject.NULL)
      put(
        "authInfo",
        JSONObject().apply {
          put("userId", auth?.uid ?: JSONObject.NULL)
          put("email", auth?.email ?: JSONObject.NULL)
          put("emailVerified", auth?.isEmailVerified ?: JSONObject.NULL)
          put("isAnonymous", auth?.isAnonymous ?: JSONObject.NULL)
          put("tenantId", auth?.tenantId ?: JSONObject.NULL)
        },
      )
    }
  val jsonString = json.toString()
  Log.e("FirestoreError", "Firestore Error: $jsonString", error)
  val fsCode = (error as? FirebaseFirestoreException)?.code
  throw FirestoreCloudException(
    code = fsCode,
    structuredMessage = error.message ?: jsonString,
    cause = error,
  )
}
