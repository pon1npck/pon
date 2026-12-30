package com.example.data.auth

import com.example.BuildConfig
import java.nio.charset.StandardCharsets
import java.security.MessageDigest

object AdminPasscodeManager {
  fun verify(input: String): Boolean {
    val expected = BuildConfig.ADMIN_PASSCODE.trim()
    val candidate = input.trim()
    if (expected.isEmpty() || candidate.isEmpty()) return false
    return MessageDigest.isEqual(
      candidate.toByteArray(StandardCharsets.UTF_8),
      expected.toByteArray(StandardCharsets.UTF_8),
    )
  }
}
