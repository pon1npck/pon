package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val KohYaoNoiColorScheme =
  darkColorScheme(
    primary = GoldAccent,
    onPrimary = ObsidianBackground,
    primaryContainer = GoldAccentMuted,
    onPrimaryContainer = TextPrimary,
    secondary = AndamanTeal,
    onSecondary = ObsidianBackground,
    secondaryContainer = SlateHeader,
    onSecondaryContainer = TextPrimary,
    tertiary = KofiOrange,
    onTertiary = TextPrimary,
    background = ObsidianBackground,
    onBackground = TextPrimary,
    surface = CharcoalSurface,
    onSurface = TextPrimary,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = TextSecondary,
    outline = DividerSubtle,
    outlineVariant = SlateSearchSurface,
  )

val KohYaoNoiShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

@Composable
fun KohYaoNoiTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = KohYaoNoiColorScheme,
    typography = Typography,
    shapes = KohYaoNoiShapes,
    content = content,
  )
}
