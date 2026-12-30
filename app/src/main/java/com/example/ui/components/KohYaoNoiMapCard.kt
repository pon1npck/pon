package com.example.ui.components

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.i18n.LocalAppStrings
import com.example.data.i18n.categoryDisplayName
import com.example.data.model.Place
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MapLandSand
import com.example.ui.theme.MapOceanBlue
import com.example.ui.theme.MapPinRed
import com.example.ui.theme.MapPinRedSelected
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.math.tan
import org.json.JSONArray
import org.json.JSONObject

private const val OPENFREEMAP_BRIGHT_STYLE_URL = "https://tiles.openfreemap.org/styles/bright"

// Approximate coastline polygon of Koh Yao Noi for instant offline / non-WebGL vector fallback
private val kohYaoNoiCoastline =
  listOf(
    8.187 to 98.631,
    8.176 to 98.635,
    8.160 to 98.636,
    8.146 to 98.631,
    8.134 to 98.628,
    8.116 to 98.626,
    8.095 to 98.620,
    8.081 to 98.609,
    8.084 to 98.597,
    8.093 to 98.587,
    8.105 to 98.589,
    8.112 to 98.581,
    8.120 to 98.562,
    8.123 to 98.583,
    8.133 to 98.594,
    8.144 to 98.596,
    8.158 to 98.602,
    8.172 to 98.616,
    8.185 to 98.622,
  )

private val nearbyIslands =
  listOf(
    listOf(8.082 to 98.678, 8.075 to 98.678, 8.076 to 98.685, 8.084 to 98.683),
    listOf(8.107 to 98.680, 8.101 to 98.681, 8.103 to 98.685, 8.108 to 98.684),
    listOf(8.121 to 98.675, 8.116 to 98.676, 8.118 to 98.680, 8.122 to 98.679),
    listOf(8.198 to 98.634, 8.192 to 98.635, 8.193 to 98.641, 8.199 to 98.639),
    listOf(8.196 to 98.610, 8.191 to 98.611, 8.192 to 98.616, 8.197 to 98.615),
  )

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun KohYaoNoiMapCard(
  places: List<Place>,
  selectedPlace: Place?,
  onSelectPlace: (Place) -> Unit,
  onOpenPlaceDetail: (Place) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val strings = LocalAppStrings.current
  val mainHandler = remember { Handler(Looper.getMainLooper()) }
  val mappablePlaces = remember(places) { places.filter { it.hasCoordinates } }

  // Default camera center & zoom from current place set
  val (initialLat, initialLon, initialZoom) =
    remember(mappablePlaces) {
      if (mappablePlaces.isEmpty()) {
        Triple(8.132, 98.605, 12.2f)
      } else if (mappablePlaces.size == 1) {
        val single = mappablePlaces.first()
        Triple(single.latitude!!, single.longitude!!, 14.3f)
      } else {
        val minLat = mappablePlaces.minOf { it.latitude!! }
        val maxLat = mappablePlaces.maxOf { it.latitude!! }
        val minLon = mappablePlaces.minOf { it.longitude!! }
        val maxLon = mappablePlaces.maxOf { it.longitude!! }
        val cLat = (minLat + maxLat) / 2.0
        val cLon = (minLon + maxLon) / 2.0
        val span = maxOf(maxLat - minLat, maxLon - minLon)
        val zoom =
          when {
            span > 0.11 -> 11.4f
            span > 0.06 -> 12.1f
            span > 0.025 -> 12.8f
            else -> 13.5f
          }
        Triple(cLat, cLon, zoom)
      }
    }

  var isVectorMapReady by remember { mutableStateOf(false) }
  var hasVectorMapError by remember { mutableStateOf(false) }

  // Fallback camera state when offline or WebGL unavailable
  var centerLat by remember(initialLat) { mutableStateOf(initialLat) }
  var centerLon by remember(initialLon) { mutableStateOf(initialLon) }
  var zoomLevel by remember(initialZoom) { mutableFloatStateOf(initialZoom) }
  var canvasSize by remember { mutableStateOf(IntSize.Zero) }

  val density = LocalDensity.current
  val tileSizePx = remember(density) { with(density) { 256.dp.toPx() } }

  val latestPlaces by rememberUpdatedState(mappablePlaces)
  val latestOnSelectPlace by rememberUpdatedState(onSelectPlace)

  val markersJson = remember(mappablePlaces) { buildMarkersJson(mappablePlaces) }
  val placesSignature = remember(mappablePlaces) { mappablePlaces.joinToString("|") { it.id } }
  var lastFittedSignature by remember { mutableStateOf<String?>(null) }

  val webView =
    remember(context) {
      WebView(context).apply {
        layoutParams =
          ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
          )
        setLayerType(View.LAYER_TYPE_HARDWARE, null)
        setBackgroundColor(android.graphics.Color.TRANSPARENT)

        settings.apply {
          javaScriptEnabled = true
          domStorageEnabled = true
          allowFileAccess = false
          allowContentAccess = false
          mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
          useWideViewPort = true
          loadWithOverviewMode = true
        }

        // Prevent parent LazyVerticalGrid / verticalScroll from hijacking map drag gestures
        setOnTouchListener { v, event ->
          when (event.actionMasked) {
            MotionEvent.ACTION_DOWN,
            MotionEvent.ACTION_POINTER_DOWN,
            MotionEvent.ACTION_MOVE -> v.parent?.requestDisallowInterceptTouchEvent(true)
            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> v.parent?.requestDisallowInterceptTouchEvent(false)
          }
          false
        }

        val bridge =
          object {
            @JavascriptInterface
            fun onMapLoaded() {
              mainHandler.post { isVectorMapReady = true }
            }

            @JavascriptInterface
            fun onMapError() {
              mainHandler.post {
                if (!isVectorMapReady) {
                  hasVectorMapError = true
                }
              }
            }

            @JavascriptInterface
            fun onMarkerClick(placeId: String) {
              mainHandler.post {
                latestPlaces.find { it.id == placeId }?.let(latestOnSelectPlace)
              }
            }
          }
        addJavascriptInterface(bridge, "AndroidMapBridge")

        webViewClient =
          object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
              view: WebView?,
              request: WebResourceRequest?,
            ): Boolean = true

            override fun onReceivedError(
              view: WebView?,
              request: WebResourceRequest?,
              error: WebResourceError?,
            ) {
              if (request?.isForMainFrame == true) {
                mainHandler.post { hasVectorMapError = true }
              }
            }
          }

        val initialHtml =
          buildOpenFreeMapHtml(
            initialStyleUrl = OPENFREEMAP_BRIGHT_STYLE_URL,
            initialLat = initialLat,
            initialLon = initialLon,
            initialZoom = initialZoom,
          )
        loadDataWithBaseURL(
          "https://tiles.openfreemap.org/",
          initialHtml,
          "text/html",
          "UTF-8",
          null,
        )
      }
    }

  DisposableEffect(webView) {
    onDispose {
      webView.stopLoading()
      webView.removeJavascriptInterface("AndroidMapBridge")
      webView.destroy()
    }
  }


  // Sync red markers & camera bounds whenever place list or selected place changes
  LaunchedEffect(isVectorMapReady, markersJson, selectedPlace?.id, placesSignature) {
    if (isVectorMapReady) {
      val shouldFit = lastFittedSignature != placesSignature
      if (shouldFit) {
        lastFittedSignature = placesSignature
      }
      val quotedMarkers = JSONObject.quote(markersJson)
      val quotedSelectedId = JSONObject.quote(selectedPlace?.id ?: "")
      webView.evaluateJavascript(
        "window.updateMarkers($quotedMarkers, $quotedSelectedId, $shouldFit);",
        null,
      )
    }
  }

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(MapOceanBlue)
        .clipToBounds()
        .onSizeChanged { canvasSize = it }
        .testTag("koh_yao_noi_map")
  ) {
    // 1. Offline / Instant Vector Coastline Fallback with Red Pins
    Box(
      modifier =
        Modifier.fillMaxSize().pointerInput(tileSizePx, isVectorMapReady) {
          if (!isVectorMapReady || hasVectorMapError) {
            detectTransformGestures { _, pan, zoom, _ ->
              val newZoom =
                (zoomLevel + (ln(zoom.toDouble()) / ln(2.0)).toFloat()).coerceIn(10.2f, 16.5f)
              zoomLevel = newZoom

              val n = 2.0.pow(newZoom.toDouble())
              val worldPx = n * tileSizePx
              val currentX = ((centerLon + 180.0) / 360.0) * worldPx - pan.x
              val currentY = latToWorldY(centerLat, worldPx) - pan.y

              centerLon = ((currentX / worldPx) * 360.0 - 180.0).coerceIn(98.40, 98.85)
              centerLat = worldYToLat(currentY, worldPx).coerceIn(7.95, 8.32)
            }
          }
        }
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        drawRect(color = MapOceanBlue)
        drawFallbackLandmass(centerLat, centerLon, zoomLevel, tileSizePx)
      }

      if ((!isVectorMapReady || hasVectorMapError) && canvasSize.width > 0 && canvasSize.height > 0) {
        val worldPx = 2.0.pow(zoomLevel.toDouble()) * tileSizePx
        val centerWorldX = ((centerLon + 180.0) / 360.0) * worldPx
        val centerWorldY = latToWorldY(centerLat, worldPx)

        mappablePlaces.forEach { place ->
          val px =
            (canvasSize.width / 2f) +
              (((place.longitude!! + 180.0) / 360.0) * worldPx - centerWorldX).toFloat()
          val py =
            (canvasSize.height / 2f) +
              (latToWorldY(place.latitude!!, worldPx) - centerWorldY).toFloat()
          val isSelected = selectedPlace?.id == place.id

          if (px in -40f..(canvasSize.width + 40f) && py in -40f..(canvasSize.height + 40f)) {
            val pinSizeDp = if (isSelected) 34.dp else 28.dp
            val pinSizePx = with(density) { pinSizeDp.toPx() }
            Box(
              modifier =
                Modifier.offset {
                    IntOffset(
                      x = (px - pinSizePx / 2f).roundToInt(),
                      y = (py - pinSizePx).roundToInt(),
                    )
                  }
                  .size(pinSizeDp)
                  .clickable { onSelectPlace(place) }
                  .testTag("map_pin_${place.id}")
            ) {
              Canvas(modifier = Modifier.fillMaxSize()) {
                drawTeardropPin(
                  fillColor = if (isSelected) MapPinRedSelected else MapPinRed,
                  dotColor = Color.White,
                  strokeColor = if (isSelected) Color(0xFFFEF08A) else Color.White,
                )
              }
            }
          }
        }
      }
    }

    // 2. OpenFreeMap Vector Tiles Layer (MapLibre GL JS)
    if (!hasVectorMapError) {
      AndroidView(
        factory = { webView },
        modifier = Modifier.fillMaxSize().alpha(if (isVectorMapReady) 1f else 0f),
      )
    }

    // 3. Top-Right Zoom (+/-) & Recenter Controls
    Column(
      modifier =
        Modifier.align(Alignment.TopEnd)
          .padding(10.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(CharcoalSurface.copy(alpha = 0.92f))
          .border(1.dp, DividerSubtle, RoundedCornerShape(10.dp)),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      IconButton(
        onClick = {
          if (isVectorMapReady && !hasVectorMapError) {
            webView.evaluateJavascript("window.zoomInMap();", null)
          } else {
            zoomLevel = (zoomLevel + 0.7f).coerceAtMost(16.5f)
          }
        },
        modifier = Modifier.size(48.dp).testTag("map_zoom_in"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = strings.cdZoomIn,
          tint = TextPrimary,
          modifier = Modifier.size(20.dp),
        )
      }
      IconButton(
        onClick = {
          if (isVectorMapReady && !hasVectorMapError) {
            webView.evaluateJavascript("window.zoomOutMap();", null)
          } else {
            zoomLevel = (zoomLevel - 0.7f).coerceAtLeast(10.2f)
          }
        },
        modifier = Modifier.size(48.dp).testTag("map_zoom_out"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Remove,
          contentDescription = strings.cdZoomOut,
          tint = TextPrimary,
          modifier = Modifier.size(20.dp),
        )
      }
      IconButton(
        onClick = {
          centerLat = initialLat
          centerLon = initialLon
          zoomLevel = initialZoom
          if (isVectorMapReady && !hasVectorMapError) {
            webView.evaluateJavascript("window.recenterMap();", null)
          }
        },
        modifier = Modifier.size(48.dp).testTag("map_recenter"),
      ) {
        Icon(
          imageVector = Icons.Rounded.MyLocation,
          contentDescription = strings.recenterMap,
          tint = GoldAccent,
          modifier = Modifier.size(19.dp),
        )
      }
    }

    // 5. Selected Place Floating Preview Card
    AnimatedVisibility(
      visible = selectedPlace != null,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.align(Alignment.BottomCenter).padding(10.dp),
    ) {
      selectedPlace?.let { place ->
        Surface(
          color = CharcoalElevated.copy(alpha = 0.96f),
          shape = RoundedCornerShape(12.dp),
          tonalElevation = 6.dp,
          modifier =
            Modifier.fillMaxWidth()
              .clickable { onOpenPlaceDetail(place) }
              .testTag("map_selected_preview"),
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            PlaceImage(
              imageUrl = place.primaryImageUrl,
              contentDescription = place.name,
              category = place.category,
              modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = place.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (place.nameThai.isNotBlank()) {
                Text(
                  text = place.nameThai,
                  style = MaterialTheme.typography.bodySmall,
                  color = GoldAccent,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              } else {
                Text(
                  text = strings.categoryDisplayName(place.category),
                  style = MaterialTheme.typography.bodySmall,
                  color = TextSecondary,
                  maxLines = 1,
                )
              }
            }
            Box(
              modifier = Modifier.size(32.dp).clip(CircleShape).background(GoldAccent),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = strings.viewDetails,
                tint = ObsidianBackground,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }
    }
  }
}

private fun buildMarkersJson(places: List<Place>): String {
  val array = JSONArray()
  places.forEach { place ->
    val lat = place.latitude
    val lng = place.longitude
    if (lat != null && lng != null) {
      array.put(
        JSONObject().apply {
          put("id", place.id)
          put("name", place.name)
          put("lat", lat)
          put("lng", lng)
        }
      )
    }
  }
  return array.toString()
}

private fun buildOpenFreeMapHtml(
  initialStyleUrl: String,
  initialLat: Double,
  initialLon: Double,
  initialZoom: Float,
): String {
  val safeStyleUrl = JSONObject.quote(initialStyleUrl)
  return """
    <!DOCTYPE html>
    <html lang="en">
    <head>
      <meta charset="utf-8" />
      <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
      <link rel="stylesheet" href="https://unpkg.com/maplibre-gl@4.7.1/dist/maplibre-gl.css" />
      <script src="https://unpkg.com/maplibre-gl@4.7.1/dist/maplibre-gl.js"></script>
      <style>
        html, body, #map {
          margin: 0;
          padding: 0;
          width: 100%;
          height: 100%;
          overflow: hidden;
          background: #88CEEC;
          -webkit-tap-highlight-color: transparent;
        }
        .maplibregl-ctrl-attrib {
          font-size: 10px !important;
          background: rgba(28, 30, 34, 0.72) !important;
          color: #E5E7EB !important;
        }
        .maplibregl-ctrl-attrib a {
          color: #D9AE58 !important;
          pointer-events: none;
        }
      </style>
    </head>
    <body>
      <div id="map"></div>
      <script>
        (function() {
          if (typeof maplibregl === 'undefined') {
            if (window.AndroidMapBridge && window.AndroidMapBridge.onMapError) {
              window.AndroidMapBridge.onMapError();
            }
            return;
          }

          var map = null;
          var mapLoaded = false;
          var markerInstances = [];
          var currentPlaces = [];
          var currentSelectedId = '';

          function createRedPinElement(place, isSelected) {
            var btn = document.createElement('button');
            btn.type = 'button';
            btn.setAttribute('aria-label', place.name || 'Place');
            var pinW = isSelected ? 34 : 28;
            var pinH = isSelected ? 44 : 36;
            var fill = isSelected ? '#DC2626' : '#EF4444';
            var stroke = isSelected ? '#FEF08A' : '#FFFFFF';
            var strokeW = isSelected ? '2.4' : '2';

            btn.style.cssText =
              'background:transparent;border:none;padding:0;margin:0;cursor:pointer;' +
              'width:44px;height:46px;display:flex;align-items:flex-end;justify-content:center;' +
              'outline:none;-webkit-tap-highlight-color:transparent;' +
              (isSelected ? 'z-index:10;' : 'z-index:1;');

            btn.innerHTML =
              '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 32 42" width="' + pinW + '" height="' + pinH + '" ' +
              'style="filter:drop-shadow(0 2px 5px rgba(0,0,0,0.52));display:block;">' +
              '<path d="M16 1C8.27 1 2 7.27 2 15c0 10.5 14 25.5 14 25.5S30 25.5 30 15C30 7.27 23.73 1 16 1z" ' +
              'fill="' + fill + '" stroke="' + stroke + '" stroke-width="' + strokeW + '"/>' +
              '<circle cx="16" cy="15" r="5.2" fill="#FFFFFF"/>' +
              '</svg>';

            btn.addEventListener('click', function(ev) {
              ev.stopPropagation();
              if (window.AndroidMapBridge && window.AndroidMapBridge.onMarkerClick) {
                window.AndroidMapBridge.onMarkerClick(String(place.id));
              }
            });
            return btn;
          }

          function clearMarkers() {
            for (var i = 0; i < markerInstances.length; i++) {
              markerInstances[i].remove();
            }
            markerInstances = [];
          }

          function renderMarkers() {
            if (!map) return;
            clearMarkers();
            for (var i = 0; i < currentPlaces.length; i++) {
              var place = currentPlaces[i];
              var isSelected = String(place.id) === String(currentSelectedId);
              var el = createRedPinElement(place, isSelected);
              var marker = new maplibregl.Marker({ element: el, anchor: 'bottom' })
                .setLngLat([place.lng, place.lat])
                .addTo(map);
              markerInstances.push(marker);
            }
          }

          function fitCameraToPlaces() {
            if (!map) return;
            if (!currentPlaces || currentPlaces.length === 0) {
              map.easeTo({ center: [$initialLon, $initialLat], zoom: $initialZoom, duration: 320 });
              return;
            }
            if (currentPlaces.length === 1) {
              var p = currentPlaces[0];
              map.easeTo({ center: [p.lng, p.lat], zoom: 14.3, duration: 320 });
              return;
            }
            var bounds = new maplibregl.LngLatBounds();
            for (var i = 0; i < currentPlaces.length; i++) {
              bounds.extend([currentPlaces[i].lng, currentPlaces[i].lat]);
            }
            map.fitBounds(bounds, {
              padding: { top: 44, bottom: 92, left: 40, right: 68 },
              maxZoom: 15,
              duration: 350
            });
          }

          window.updateMarkers = function(markersJson, selectedId, shouldFitBounds) {
            try {
              currentPlaces = JSON.parse(markersJson || '[]');
            } catch (e) {
              currentPlaces = [];
            }
            currentSelectedId = selectedId || '';
            renderMarkers();
            if (shouldFitBounds) {
              fitCameraToPlaces();
            }
          };

          window.zoomInMap = function() {
            if (map) map.zoomIn({ duration: 220 });
          };

          window.zoomOutMap = function() {
            if (map) map.zoomOut({ duration: 220 });
          };

          window.recenterMap = function() {
            fitCameraToPlaces();
          };

          try {
            map = new maplibregl.Map({
              container: 'map',
              style: $safeStyleUrl,
              center: [$initialLon, $initialLat],
              zoom: $initialZoom,
              minZoom: 9.5,
              maxZoom: 18,
              attributionControl: false
            });

            map.addControl(new maplibregl.AttributionControl({ compact: true }), 'bottom-left');

            map.on('load', function() {
              mapLoaded = true;
              if (window.AndroidMapBridge && window.AndroidMapBridge.onMapLoaded) {
                window.AndroidMapBridge.onMapLoaded();
              }
            });

            map.on('webglcontextcreationerror', function() {
              if (window.AndroidMapBridge && window.AndroidMapBridge.onMapError) {
                window.AndroidMapBridge.onMapError();
              }
            });

            map.on('error', function() {
              if (!mapLoaded && window.AndroidMapBridge && window.AndroidMapBridge.onMapError) {
                window.AndroidMapBridge.onMapError();
              }
            });
          } catch (err) {
            if (window.AndroidMapBridge && window.AndroidMapBridge.onMapError) {
              window.AndroidMapBridge.onMapError();
            }
          }
        })();
      </script>
    </body>
    </html>
  """.trimIndent()
}

private fun DrawScope.drawFallbackLandmass(
  centerLat: Double,
  centerLon: Double,
  zoomLevel: Float,
  tileSizePx: Float,
) {
  val worldPx = 2.0.pow(zoomLevel.toDouble()) * tileSizePx
  val cx = ((centerLon + 180.0) / 360.0) * worldPx
  val cy = latToWorldY(centerLat, worldPx)

  fun projectPolygon(coords: List<Pair<Double, Double>>) {
    if (coords.isEmpty()) return
    val path = Path()
    coords.forEachIndexed { idx, (lat, lon) ->
      val x = (size.width / 2f) + (((lon + 180.0) / 360.0) * worldPx - cx).toFloat()
      val y = (size.height / 2f) + (latToWorldY(lat, worldPx) - cy).toFloat()
      if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = MapLandSand)
    drawPath(path = path, color = Color(0xFFD7D2C6), style = Stroke(width = 2f))
  }

  projectPolygon(kohYaoNoiCoastline)
  nearbyIslands.forEach { projectPolygon(it) }
}

private fun DrawScope.drawTeardropPin(fillColor: Color, dotColor: Color, strokeColor: Color) {
  val w = size.width
  val h = size.height
  val r = w * 0.36f
  val cx = w / 2f
  val cy = r + h * 0.06f

  val path =
    Path().apply {
      moveTo(cx, h * 0.96f)
      cubicTo(cx - w * 0.14f, h * 0.72f, cx - r, cy + r * 0.55f, cx - r, cy)
      cubicTo(cx - r, cy - r * 0.6f, cx - r * 0.55f, cy - r, cx, cy - r)
      cubicTo(cx + r * 0.55f, cy - r, cx + r, cy - r * 0.6f, cx + r, cy)
      cubicTo(cx + r, cy + r * 0.55f, cx + w * 0.14f, h * 0.72f, cx, h * 0.96f)
      close()
    }
  drawPath(path = path, color = fillColor)
  drawPath(path = path, color = strokeColor, style = Stroke(width = 2f))
  drawCircle(color = dotColor, radius = r * 0.34f, center = Offset(cx, cy))
}

private fun latToWorldY(lat: Double, worldPx: Double): Double {
  val rad = Math.toRadians(lat)
  return (1.0 - ln(tan(rad) + 1.0 / cos(rad)) / PI) / 2.0 * worldPx
}

private fun worldYToLat(worldY: Double, worldPx: Double): Double {
  val n = PI - (2.0 * PI * worldY) / worldPx
  return Math.toDegrees(kotlin.math.atan(sinh(n)))
}
