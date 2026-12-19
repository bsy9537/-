package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.GeoUtils
import com.example.data.ItineraryItem
import com.example.data.PlaceCategory
import com.example.ui.FocusMapRequest
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MintDark
import com.example.ui.theme.MintLight
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.MintSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleDivider
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun ItineraryMapCard(
    dayNumber: Int,
    items: List<ItineraryItem>,
    isCollapsed: Boolean,
    useSchematic: Boolean,
    focusRequest: FocusMapRequest?,
    onToggleCollapse: () -> Unit,
    onToggleMapMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalDistanceKm = remember(items) { GeoUtils.totalDayDistanceKm(items) }
    val hasSegment = remember(items) { GeoUtils.hasAnyRouteSegment(items) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, SubtleDivider.copy(alpha = 0.8f)),
        shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(MintLight),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Map,
                            contentDescription = "동선 지도",
                            tint = MintDark,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = "DAY $dayNumber 동선 지도",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = InkDark,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (hasSegment) {
                        Surface(
                            color = MintPrimary,
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(
                                text = "총 ${GeoUtils.formatDistance(totalDistanceKm)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!isCollapsed) {
                        Surface(
                            color = MintSoft,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onToggleMapMode)
                                .testTag("toggle_map_mode_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (useSchematic) Icons.Rounded.Map else Icons.Rounded.Route,
                                    contentDescription = if (useSchematic) "실제 지도로 보기" else "간략 동선 보기",
                                    tint = MintDark,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = if (useSchematic) "지도" else "도식",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MintDark,
                                        fontSize = 11.sp,
                                    ),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onToggleCollapse)
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                            .testTag("toggle_map_collapse_button"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (isCollapsed) Icons.Rounded.KeyboardArrowDown else Icons.Rounded.KeyboardArrowUp,
                            contentDescription = if (isCollapsed) "지도 펼치기" else "지도 접기",
                            tint = InkSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (isCollapsed) "펼치기" else "접기",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = InkSecondary,
                                fontSize = 11.sp,
                            ),
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = !isCollapsed,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MintSoft),
                    ) {
                        if (useSchematic) {
                            SchematicRouteCanvas(
                                items = items,
                                focusIndex = focusRequest?.index,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            LeafletWebViewMap(
                                items = items,
                                focusRequest = focusRequest,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun LeafletWebViewMap(
    items: List<ItineraryItem>,
    focusRequest: FocusMapRequest?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var pageReady by remember { mutableStateOf(false) }

    val itemsJson = remember(items) {
        JSONArray().apply {
            items.forEachIndexed { idx, item ->
                if (item.hasValidCoords) {
                    val cat = PlaceCategory.fromKey(item.category)
                    put(
                        JSONObject().apply {
                            put("idx", idx)
                            put("num", idx + 1)
                            put("title", item.title)
                            put("time", item.time)
                            put("memo", item.memo)
                            put("catLabel", cat.label)
                            put("catColor", String.format("#%06X", 0xFFFFFF and cat.colorHex.toInt()))
                            put("lat", item.lat)
                            put("lng", item.lng)
                        },
                    )
                }
            }
        }.toString()
    }

    LaunchedEffect(pageReady, itemsJson) {
        if (pageReady) {
            webViewRef?.evaluateJavascript("window.renderMarkers && window.renderMarkers($itemsJson);", null)
        }
    }

    LaunchedEffect(pageReady, focusRequest?.nonce) {
        if (pageReady && focusRequest != null) {
            webViewRef?.evaluateJavascript("window.focusMarker && window.focusMarker(${focusRequest.index});", null)
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                addJavascriptInterface(
                    object {
                        @JavascriptInterface
                        fun openGoogleMaps(lat: Double, lng: Double) {
                            runCatching {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lng"),
                                )
                                ctx.startActivity(intent)
                            }
                        }
                    },
                    "AndroidBridge",
                )
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        pageReady = true
                        view?.evaluateJavascript("window.renderMarkers && window.renderMarkers($itemsJson);", null)
                    }

                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?,
                    ): Boolean {
                        val url = request?.url?.toString() ?: return false
                        if (url.startsWith("https://www.google.com/maps")) {
                            runCatching {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                            return true
                        }
                        return false
                    }
                }
                loadDataWithBaseURL(
                    "https://tripmate.local/",
                    LEAFLET_HTML,
                    "text/html",
                    "UTF-8",
                    null,
                )
                webViewRef = this
            }
        },
        onRelease = { webView ->
            webView.destroy()
            webViewRef = null
        },
    )

    // Subtle overlay hint if zero items have coordinates
    if (items.none { it.hasValidCoords }) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = 0.72f)),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = null,
                    tint = MintDark,
                    modifier = Modifier.size(28.dp),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "좌표가 등록된 장소가 없습니다",
                    style = MaterialTheme.typography.titleSmall.copy(color = InkDark),
                )
                Text(
                    text = "일정 추가 시 위도/경도를 입력하면 동선이 표시돼요",
                    style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
                )
            }
        }
    }
}

@Composable
private fun SchematicRouteCanvas(
    items: List<ItineraryItem>,
    focusIndex: Int?,
    modifier: Modifier = Modifier,
) {
    val validItems = remember(items) {
        items.mapIndexedNotNull { idx, item ->
            if (item.hasValidCoords) idx to item else null
        }
    }

    Box(modifier = modifier.background(MintSoft)) {
        if (validItems.isEmpty()) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Route,
                    contentDescription = null,
                    tint = MintDark,
                    modifier = Modifier.size(30.dp),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "등록된 동선 좌표가 없습니다",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = InkSecondary,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }
            return@Box
        }

        Canvas(modifier = Modifier.fillMaxSize().padding(34.dp)) {
            // Soft subtle coordinate grid background
            val gridStepX = size.width / 5f
            val gridStepY = size.height / 4f
            val gridColor = Color(0xFF36C5B2).copy(alpha = 0.12f)
            for (i in 0..5) {
                drawLine(gridColor, Offset(i * gridStepX, 0f), Offset(i * gridStepX, size.height), strokeWidth = 1f)
            }
            for (i in 0..4) {
                drawLine(gridColor, Offset(0f, i * gridStepY), Offset(size.width, i * gridStepY), strokeWidth = 1f)
            }

            val minLat = validItems.minOf { it.second.lat!! }
            val maxLat = validItems.maxOf { it.second.lat!! }
            val minLng = validItems.minOf { it.second.lng!! }
            val maxLng = validItems.maxOf { it.second.lng!! }
            val latSpan = (maxLat - minLat).takeIf { it > 0.0005 } ?: 0.01
            val lngSpan = (maxLng - minLng).takeIf { it > 0.0005 } ?: 0.01

            val points = validItems.map { (origIdx, item) ->
                val x = if (validItems.size == 1) size.width / 2f
                else ((item.lng!! - minLng) / lngSpan).toFloat() * size.width
                val y = if (validItems.size == 1) size.height / 2f
                else (1f - ((item.lat!! - minLat) / latSpan).toFloat()) * size.height
                Triple(origIdx, item, Offset(x, y))
            }

            if (points.size >= 2) {
                val path = Path().apply {
                    moveTo(points.first().third.x, points.first().third.y)
                    for (k in 1 until points.size) {
                        lineTo(points[k].third.x, points[k].third.y)
                    }
                }
                drawPath(
                    path = path,
                    color = MintPrimary,
                    style = Stroke(
                        width = 6f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f),
                    ),
                )
            }

            points.forEach { (origIdx, item, offset) ->
                val catColor = Color(PlaceCategory.fromKey(item.category).colorHex)
                val isFocused = origIdx == focusIndex
                if (isFocused) {
                    drawCircle(
                        color = catColor.copy(alpha = 0.25f),
                        radius = 34f,
                        center = offset,
                    )
                }
                drawCircle(color = PureWhite, radius = 21f, center = offset)
                drawCircle(color = catColor, radius = 16f, center = offset)
            }
        }

        // Compact bottom legend showing stop order
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(PureWhite.copy(alpha = 0.88f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            validItems.take(4).forEach { (origIdx, item) ->
                val catColor = Color(PlaceCategory.fromKey(item.category).colorHex)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(catColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${origIdx + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = PureWhite,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                        )
                    }
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = item.title.take(6),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = InkDark,
                            fontSize = 10.sp,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

private const val LEAFLET_HTML = """
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="utf-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
<link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
<style>
  html, body, #map { height: 100%; width: 100%; margin: 0; padding: 0; background: #F0FCF9; font-family: sans-serif; }
  .custom-pin {
    color: #fff;
    border: 2.5px solid #fff;
    border-radius: 999px;
    width: 28px;
    height: 28px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: 800;
    font-size: 12px;
    box-shadow: 0 3px 10px rgba(0,0,0,0.22);
  }
  .popup-box { min-width: 140px; }
  .popup-tag { color: #fff; font-size: 10px; font-weight: 700; padding: 2px 6px; border-radius: 4px; display: inline-block; margin-right: 4px; }
  .popup-time { color: #6B7280; font-size: 11px; font-weight: 700; }
  .popup-title { color: #111827; font-size: 13px; font-weight: 700; margin-top: 4px; }
  .popup-memo { color: #6B7280; font-size: 11px; margin-top: 2px; }
  .popup-link { color: #2AA897; font-size: 11px; font-weight: 700; margin-top: 6px; display: inline-block; text-decoration: none; }
</style>
</head>
<body>
<div id="map"></div>
<script>
  var map = null;
  var markers = {};
  var polyline = null;
  var layerGroup = null;

  function ensureMap() {
    if (!map && window.L) {
      map = L.map('map', { zoomControl: true, attributionControl: false }).setView([34.6687, 135.5014], 12);
      L.tileLayer('https://{s}.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}{r}.png', { maxZoom: 19 }).addTo(map);
      layerGroup = L.layerGroup().addTo(map);
    }
  }

  function esc(str) {
    return String(str || '').replace(/[&<>"']/g, function(m) {
      return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[m];
    });
  }

  window.renderMarkers = function(items) {
    try {
      ensureMap();
      if (!map || !layerGroup) return;
      layerGroup.clearLayers();
      markers = {};
      var pts = [];
      (items || []).forEach(function(item) {
        var ll = [item.lat, item.lng];
        pts.push(ll);
        var icon = L.divIcon({
          className: '',
          html: '<div class="custom-pin" style="background:' + item.catColor + '">' + item.num + '</div>',
          iconSize: [28, 28],
          iconAnchor: [14, 14],
          popupAnchor: [0, -14]
        });
        var popup = '<div class="popup-box">' +
          '<div><span class="popup-tag" style="background:' + item.catColor + '">' + esc(item.catLabel) + '</span>' +
          '<span class="popup-time">' + esc(item.time) + '</span></div>' +
          '<div class="popup-title">' + item.num + '. ' + esc(item.title) + '</div>' +
          (item.memo ? '<div class="popup-memo">' + esc(item.memo) + '</div>' : '') +
          '<a class="popup-link" href="https://www.google.com/maps/search/?api=1&query=' + item.lat + ',' + item.lng + '">구글 지도에서 열기 →</a>' +
          '</div>';
        var m = L.marker(ll, { icon: icon }).bindPopup(popup).addTo(layerGroup);
        markers[item.idx] = m;
      });
      if (pts.length >= 2) {
        L.polyline(pts, { color: '#36C5B2', weight: 3.5, opacity: 0.85, dashArray: '7, 8' }).addTo(layerGroup);
      }
      if (pts.length > 0) {
        map.fitBounds(L.latLngBounds(pts), { padding: [32, 32], maxZoom: 15 });
      }
      setTimeout(function() { map && map.invalidateSize(); }, 150);
    } catch (e) {}
  };

  window.focusMarker = function(idx) {
    try {
      var m = markers[idx];
      if (m && map) {
        map.flyTo(m.getLatLng(), 15, { duration: 0.6 });
        m.openPopup();
      }
    } catch (e) {}
  };

  ensureMap();
</script>
</body>
</html>
"""
