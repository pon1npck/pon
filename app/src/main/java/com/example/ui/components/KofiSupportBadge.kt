package com.example.ui.components

import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.i18n.LocalAppStrings

private const val KOFI_URL = "https://ko-fi.com/kohyaonoi_guide/tip"
private const val KOFI_BADGE_ASPECT_RATIO = 638f / 129f

@Composable
fun KofiSupportBadge(
  modifier: Modifier = Modifier,
  badgeHeight: Dp = 32.dp,
  testTag: String = "kofi_support_badge",
) {
  val context = LocalContext.current
  val strings = LocalAppStrings.current

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(50))
        .clickable {
          try {
            context.startActivity(Intent(Intent.ACTION_VIEW, KOFI_URL.toUri()))
          } catch (_: Throwable) {
            Toast.makeText(context, strings.unableToOpenBrowser, Toast.LENGTH_SHORT).show()
          }
        }
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      painter = painterResource(R.drawable.kofi_support_badge),
      contentDescription = strings.kofiBadgeCd,
      contentScale = ContentScale.FillBounds,
      modifier =
        Modifier.height(badgeHeight)
          .aspectRatio(KOFI_BADGE_ASPECT_RATIO)
          .clip(RoundedCornerShape(50)),
    )
  }
}
