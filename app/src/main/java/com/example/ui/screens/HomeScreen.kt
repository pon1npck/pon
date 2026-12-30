package com.example.ui.screens

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.i18n.AppLanguage
import com.example.data.i18n.LocalAppLanguage
import com.example.data.i18n.LocalAppStrings
import com.example.data.i18n.categoryDisplayName
import com.example.data.model.Category
import com.example.ui.components.KofiSupportBadge
import com.example.ui.components.LanguageSwitcherButton
import com.example.ui.components.PlaceImage
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentMuted
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
  categories: List<Category>,
  onCategoryClick: (Category) -> Unit,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(modifier = modifier.fillMaxSize().background(ObsidianBackground)) {
    val columns = if (maxWidth >= 600.dp) 3 else 2

    LazyVerticalGrid(
      columns = GridCells.Fixed(columns),
      contentPadding = PaddingValues(bottom = 24.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      modifier = Modifier.fillMaxSize().testTag("home_category_grid"),
    ) {
      // Hero Banner + Overlapping App Crest + Title
      item(span = { GridItemSpan(columns) }) {
        HomeHeroHeader()
      }

      // Local Auto-Playing Featured Video Showcase Card
      item(span = { GridItemSpan(columns) }) {
        LocalGuideVideoCard(modifier = Modifier.padding(horizontal = 16.dp))
      }

      // 2-Column Categories Grid (3 on tablets)
      itemsIndexed(items = categories, key = { _, category -> category.name }) { index, category ->
        val leftPad = if (index % columns == 0) 16.dp else 0.dp
        val rightPad = if (index % columns == columns - 1) 16.dp else 0.dp
        CategoryGridTile(
          category = category,
          onClick = { onCategoryClick(category) },
          modifier = Modifier.padding(start = leftPad, end = rightPad),
        )
      }
    }
  }
}

@Composable
private fun HomeHeroHeader() {
  val strings = LocalAppStrings.current

  Column(modifier = Modifier.fillMaxWidth()) {
    Box(modifier = Modifier.fillMaxWidth().height(210.dp)) {
      Image(
        painter = painterResource(R.drawable.home_hero_banner),
        contentDescription = strings.heroBannerDesc,
        contentScale = ContentScale.Crop,
        alignment = Alignment.Center,
        modifier = Modifier.fillMaxSize().testTag("home_hero_banner_image"),
      )
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(
                colorStops =
                  arrayOf(
                    0.0f to Color.Black.copy(alpha = 0.42f),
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
        LanguageSwitcherButton(containerColor = Color.Black.copy(alpha = 0.56f))
      }
    }

    Row(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 16.dp)
          .offset(y = (-28).dp),
      verticalAlignment = Alignment.Bottom,
    ) {
      Image(
        painter = painterResource(R.drawable.logo_koh_yao_noi),
        contentDescription = strings.appEmblemDesc,
        contentScale = ContentScale.Fit,
        modifier = Modifier.size(96.dp),
      )
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f).padding(bottom = 2.dp)) {
        Text(
          text = strings.appTitleFull,
          style = MaterialTheme.typography.titleLarge,
          color = TextPrimary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        KofiSupportBadge(
          badgeHeight = 30.dp,
          testTag = "home_kofi_badge",
        )
      }
    }
  }
}

@Composable
private fun LocalGuideVideoCard(modifier: Modifier = Modifier) {
  val context = LocalContext.current
  val strings = LocalAppStrings.current
  val lifecycleOwner = LocalLifecycleOwner.current

  var isPlaying by remember { mutableStateOf(true) }
  var isMuted by remember { mutableStateOf(true) }
  var isPrepared by remember { mutableStateOf(false) }
  var videoWidth by remember { mutableIntStateOf(0) }
  var videoHeight by remember { mutableIntStateOf(0) }

  val latestIsPlaying by rememberUpdatedState(isPlaying)
  val latestIsMuted by rememberUpdatedState(isMuted)

  val mediaPlayerRef = remember { arrayOfNulls<MediaPlayer>(1) }
  val surfaceRef = remember { arrayOfNulls<Surface>(1) }
  val textureViewRef = remember { arrayOfNulls<TextureView>(1) }

  fun releasePlayer() {
    isPrepared = false
    val mp = mediaPlayerRef[0]
    mediaPlayerRef[0] = null
    if (mp != null) {
      try {
        if (mp.isPlaying) mp.stop()
      } catch (_: Throwable) {}
      try {
        mp.release()
      } catch (_: Throwable) {}
    }
    surfaceRef[0]?.release()
    surfaceRef[0] = null
  }

  LaunchedEffect(isPlaying, isPrepared) {
    val mp = mediaPlayerRef[0]
    if (mp != null && isPrepared) {
      try {
        if (isPlaying && !mp.isPlaying) {
          mp.start()
        } else if (!isPlaying && mp.isPlaying) {
          mp.pause()
        }
      } catch (_: IllegalStateException) {}
    }
  }

  LaunchedEffect(isMuted, isPrepared) {
    val mp = mediaPlayerRef[0]
    if (mp != null && isPrepared) {
      val vol = if (isMuted) 0f else 1f
      try {
        mp.setVolume(vol, vol)
      } catch (_: IllegalStateException) {}
    }
  }

  LaunchedEffect(videoWidth, videoHeight) {
    textureViewRef[0]?.let { tv ->
      applyAspectFitTransform(tv, videoWidth, videoHeight)
    }
  }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      val mp = mediaPlayerRef[0] ?: return@LifecycleEventObserver
      if (!isPrepared) return@LifecycleEventObserver
      try {
        when (event) {
          Lifecycle.Event.ON_PAUSE -> if (mp.isPlaying) mp.pause()
          Lifecycle.Event.ON_RESUME -> if (latestIsPlaying && !mp.isPlaying) mp.start()
          else -> Unit
        }
      } catch (_: IllegalStateException) {}
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      releasePlayer()
    }
  }

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .aspectRatio(16f / 9f)
        .clip(RoundedCornerShape(14.dp))
        .background(CharcoalSurface)
        .clickable { isPlaying = !isPlaying }
        .testTag("featured_video_card")
  ) {
    AndroidView(
      factory = { ctx ->
        TextureView(ctx).apply {
          layoutParams =
            ViewGroup.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
          textureViewRef[0] = this
          addOnLayoutChangeListener { view, _, _, _, _, _, _, _, _ ->
            applyAspectFitTransform(view as TextureView, videoWidth, videoHeight)
          }
          surfaceTextureListener =
            object : TextureView.SurfaceTextureListener {
              override fun onSurfaceTextureAvailable(
                surfaceTexture: SurfaceTexture,
                width: Int,
                height: Int,
              ) {
                releasePlayer()
                val surface = Surface(surfaceTexture)
                surfaceRef[0] = surface
                val mp = MediaPlayer()
                mediaPlayerRef[0] = mp
                try {
                  mp.setAudioAttributes(
                    AudioAttributes.Builder()
                      .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                      .setUsage(AudioAttributes.USAGE_MEDIA)
                      .build()
                  )
                  context.resources.openRawResourceFd(R.raw.koh_yao_noi_intro).use { afd ->
                    mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                  }
                  mp.setSurface(surface)
                  mp.isLooping = true
                  mp.setOnVideoSizeChangedListener { _, w, h ->
                    videoWidth = w
                    videoHeight = h
                    applyAspectFitTransform(this@apply, w, h)
                  }
                  mp.setOnPreparedListener { preparedMp ->
                    isPrepared = true
                    val vol = if (latestIsMuted) 0f else 1f
                    preparedMp.setVolume(vol, vol)
                    if (latestIsPlaying) {
                      preparedMp.start()
                    }
                  }
                  mp.prepareAsync()
                } catch (_: Throwable) {
                  releasePlayer()
                }
              }

              override fun onSurfaceTextureSizeChanged(
                surfaceTexture: SurfaceTexture,
                width: Int,
                height: Int,
              ) {
                applyAspectFitTransform(this@apply, videoWidth, videoHeight)
              }

              override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                releasePlayer()
                return true
              }

              override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
            }
        }
      },
      modifier = Modifier.fillMaxSize(),
    )

    if (!isPrepared) {
      Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator(color = GoldAccent, modifier = Modifier.size(36.dp))
      }
    }

    if (isPrepared && !isPlaying) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color.Black.copy(alpha = 0.25f),
                    Color.Black.copy(alpha = 0.45f),
                    Color.Black.copy(alpha = 0.72f),
                  )
              )
            )
      )
      Box(
        modifier =
          Modifier.align(Alignment.Center)
            .size(56.dp)
            .clip(CircleShape)
            .background(GoldAccent.copy(alpha = 0.92f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.PlayArrow,
          contentDescription = strings.videoPlayCd,
          tint = ObsidianBackground,
          modifier = Modifier.size(34.dp),
        )
      }
    }

    // Top-right sound mute/unmute toggle
    IconButton(
      onClick = { isMuted = !isMuted },
      modifier =
        Modifier.align(Alignment.TopEnd)
          .padding(6.dp)
          .minimumInteractiveComponentSize()
          .clip(CircleShape)
          .background(Color.Black.copy(alpha = 0.55f))
          .testTag("video_mute_button"),
    ) {
      Icon(
        imageVector =
          if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff
          else Icons.AutoMirrored.Rounded.VolumeUp,
        contentDescription = if (isMuted) strings.videoUnmuteCd else strings.videoMuteCd,
        tint = Color.White,
        modifier = Modifier.size(20.dp),
      )
    }

    // Bottom-left subtle play/pause button
    IconButton(
      onClick = { isPlaying = !isPlaying },
      modifier =
        Modifier.align(Alignment.BottomStart)
          .padding(6.dp)
          .minimumInteractiveComponentSize()
          .clip(CircleShape)
          .background(Color.Black.copy(alpha = 0.55f))
          .testTag("video_play_pause_button"),
    ) {
      Icon(
        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
        contentDescription = if (isPlaying) strings.videoPauseCd else strings.videoPlayCd,
        tint = Color.White,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

private fun applyAspectFitTransform(
  textureView: TextureView,
  videoWidth: Int,
  videoHeight: Int,
) {
  val viewWidth = textureView.width.toFloat()
  val viewHeight = textureView.height.toFloat()
  if (viewWidth <= 0f || viewHeight <= 0f || videoWidth <= 0 || videoHeight <= 0) return

  val viewRatio = viewWidth / viewHeight
  val videoRatio = videoWidth.toFloat() / videoHeight.toFloat()
  val scaleX: Float
  val scaleY: Float
  if (videoRatio > viewRatio) {
    scaleX = 1f
    scaleY = viewRatio / videoRatio
  } else {
    scaleX = videoRatio / viewRatio
    scaleY = 1f
  }

  val matrix = Matrix()
  matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
  textureView.setTransform(matrix)
}

@Composable
private fun CategoryGridTile(
  category: Category,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val language = LocalAppLanguage.current
  val displayName = strings.categoryDisplayName(category.name)

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .padding(bottom = 4.dp)
        .testTag("home_category_${category.name}")
  ) {
    PlaceImage(
      imageUrl = category.imageUrl,
      contentDescription = displayName,
      category = category.name,
      modifier =
        Modifier.fillMaxWidth()
          .aspectRatio(1.48f)
          .clip(RoundedCornerShape(12.dp))
          .border(0.5.dp, GoldAccentMuted.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = displayName,
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
      color = TextPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    if (language != AppLanguage.TH && category.nameThai.isNotBlank()) {
      Text(
        text = category.nameThai,
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
