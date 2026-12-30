package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.i18n.LocalAppStrings
import com.example.ui.components.KofiSupportBadge
import com.example.ui.components.SlateHeaderBar
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SupportUsScreen(modifier: Modifier = Modifier) {
  val context = LocalContext.current
  val strings = LocalAppStrings.current

  Column(modifier = modifier.fillMaxSize().background(ObsidianBackground)) {
    SlateHeaderBar(title = strings.navSupport, centerTitle = true)

    Column(
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Koh Yao Noi Local Guide logo emblem
        Image(
          painter = painterResource(R.drawable.logo_koh_yao_noi),
          contentDescription = strings.appEmblemDesc,
          contentScale = ContentScale.Fit,
          modifier = Modifier.size(120.dp),
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
          text = strings.navSupport,
          style = MaterialTheme.typography.headlineLarge,
          color = TextPrimary,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = strings.supportHeadline,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = TextPrimary,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = strings.supportBody,
          style = MaterialTheme.typography.bodyLarge,
          color = TextSecondary,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Foreign Tourists -> Ko-fi Button
        Text(
          text = strings.supportForeignTitle,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = TextPrimary,
          textAlign = TextAlign.Center,
        )
        Text(
          text = strings.supportForeignSubtitle,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = TextPrimary,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(12.dp))

        KofiSupportBadge(
          badgeHeight = 46.dp,
          testTag = "kofi_support_button",
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Thai Tourists -> Scan To Support PromptPay card
        Text(
          text = strings.supportThaiTitle,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = TextPrimary,
          textAlign = TextAlign.Center,
        )
        Text(
          text = strings.supportThaiSubtitle,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = TextPrimary,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
          color = Color.White,
          shape = RoundedCornerShape(16.dp),
          tonalElevation = 4.dp,
          modifier =
            Modifier.widthIn(max = 260.dp)
              .fillMaxWidth()
              .clickable {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Support", "Koh Yao Noi Local Guide"))
                Toast.makeText(context, strings.copiedFeedback, Toast.LENGTH_SHORT).show()
              }
              .testTag("thai_support_card"),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Image(
              painter = painterResource(R.drawable.thai_qr_payment),
              contentDescription = strings.supportPromptpayCd,
              contentScale = ContentScale.Fit,
              modifier =
                Modifier.fillMaxWidth()
                  .aspectRatio(676f / 753f)
                  .clip(RoundedCornerShape(10.dp)),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = strings.supportPromptpayLabel,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = Color(0xFF1A1C20),
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = strings.supportPromptpayHint,
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF5D6470),
              textAlign = TextAlign.Center,
            )
          }
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }
}
