package com.example.data.i18n

enum class AppLanguage(
  val code: String,
  val shortCode: String,
  val nativeLabel: String,
) {
  EN(code = "en", shortCode = "EN", nativeLabel = "English"),
  TH(code = "th", shortCode = "TH", nativeLabel = "ไทย"),
  DE(code = "de", shortCode = "DE", nativeLabel = "Deutsch"),
  FR(code = "fr", shortCode = "FR", nativeLabel = "Français"),
  RU(code = "ru", shortCode = "RU", nativeLabel = "Русский"),
  ZH(code = "zh", shortCode = "ZH", nativeLabel = "简体中文");

  companion object {
    fun fromCode(code: String?): AppLanguage =
      entries.find { it.code.equals(code?.trim(), ignoreCase = true) } ?: EN
  }
}
