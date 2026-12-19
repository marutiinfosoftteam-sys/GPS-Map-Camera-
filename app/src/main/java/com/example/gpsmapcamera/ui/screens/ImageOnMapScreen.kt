package com.example.gpsmapcamera.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import coil.compose.AsyncImage
import coil.imageLoader
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.runtime.produceState
import coil.request.ImageRequest
import com.example.gpsmapcamera.AppContainer
import com.example.gpsmapcamera.BuildConfig
import com.example.gpsmapcamera.data.model.CapturedMediaItem
import com.example.gpsmapcamera.data.model.MapStyleType
import com.example.gpsmapcamera.ui.components.AnimatedLogoLoader
import com.example.gpsmapcamera.ui.components.AppIcons
import com.example.gpsmapcamera.ui.components.ClusterTileMap
import com.example.gpsmapcamera.ui.components.MapClusterPin
import com.example.gpsmapcamera.ui.components.MapTypeBottomSheet
import com.example.gpsmapcamera.ui.components.MediaAccessBanner
import com.example.gpsmapcamera.ui.components.MediaIcons
import com.example.gpsmapcamera.ui.components.SheetShape
import com.example.gpsmapcamera.ui.components.clusterItemsForZoom
import com.example.gpsmapcamera.ui.components.hasMediaReadAccess
import com.example.gpsmapcamera.ui.components.rememberMediaAccessRequest
import com.example.gpsmapcamera.ui.localization.LocalUiLanguage
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.localization.translateUi
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.BrandYellow
import com.example.gpsmapcamera.ui.theme.DividerLight
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import com.example.gpsmapcamera.ui.theme.SurfaceSubtle
import com.example.gpsmapcamera.ui.theme.TextSecondary
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

private val ClusterPinGold = Color(0xFFF7BE16)
private val ClusterPinBorder = Color(0xFFD99E00)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageOnMapScreen(
    container: AppContainer,
    onBackClick: () -> Unit,
    onOpenViewer: (List<CapturedMediaItem>, Int) -> Unit
) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    val detected by container.locationAndSensors.detectedLocation.collectAsState()
    val storageFolder by container.preferences.storageFolderName.collectAsState(initial = "GPS Map Camera")

    var hasAccess by remember { mutableStateOf(hasMediaReadAccess(context)) }
    var reloadKey by remember { mutableIntStateOf(0) }
    val requestAccess = rememberMediaAccessRequest { granted ->
        hasAccess = granted
        reloadKey++
    }

    var geotaggedItems by remember { mutableStateOf<List<CapturedMediaItem>?>(null) }
    var mapStyle by rememberSaveable { mutableStateOf(MapStyleType.NORMAL) }
    var showMapTypeSheet by remember { mutableStateOf(false) }
    var selectedCluster by remember { mutableStateOf<MapClusterPin<CapturedMediaItem>?>(null) }

    var focusLat by rememberSaveable { mutableStateOf(detected.latitude) }
    var focusLng by rememberSaveable { mutableStateOf(detected.longitude) }
    var hasCenteredOnce by rememberSaveable { mutableStateOf(detected.hasCoordinates) }
    var recenterKey by remember { mutableIntStateOf(0) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasAccess = hasMediaReadAccess(context)
        container.locationAndSensors.startLocationUpdates()
        reloadKey++
    }

    LaunchedEffect(storageFolder, reloadKey) {
        val raw = container.mediaStorage.queryCapturedMedia(storageFolder)
        val enriched = container.mediaStorage.withLocations(raw)
        val pinned = enriched.filter { !it.isReportPdf && it.latitude != null && it.longitude != null }
        geotaggedItems = pinned
        if (!hasCenteredOnce) {
            if (detected.hasCoordinates) {
                focusLat = detected.latitude
                focusLng = detected.longitude
                hasCenteredOnce = true
                recenterKey++
            } else {
                pinned.firstOrNull()?.let { first ->
                    focusLat = first.latitude!!
                    focusLng = first.longitude!!
                    hasCenteredOnce = true
                    recenterKey++
                }
            }
        }
    }

    LaunchedEffect(detected.hasCoordinates, detected.latitude, detected.longitude) {
        if (!hasCenteredOnce && detected.hasCoordinates) {
            focusLat = detected.latitude
            focusLng = detected.longitude
            hasCenteredOnce = true
            recenterKey++
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .safeDrawingPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(AppIcons.BackArrow, contentDescription = "Back", tint = BrandNavy)
            }
            Text(
                text = tr("Image on Map"),
                color = BrandNavy,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        HorizontalDivider(color = DividerLight)

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val pins = geotaggedItems.orEmpty()

            if (BuildConfig.MAPS_API_KEY.isNotBlank()) {
                GoogleImageMapContent(
                    focusLat = focusLat,
                    focusLng = focusLng,
                    recenterKey = recenterKey,
                    hasMyLocation = container.locationAndSensors.hasLocationPermission(),
                    pins = pins,
                    mapStyle = mapStyle,
                    onClusterClick = { cluster ->
                        if (cluster.items.size == 1) onOpenViewer(cluster.items, 0)
                        else selectedCluster = cluster
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                ClusterTileMap(
                    focusLatitude = focusLat,
                    focusLongitude = focusLng,
                    focusKey = recenterKey,
                    userLatitude = detected.latitude.takeIf { detected.hasCoordinates },
                    userLongitude = detected.longitude.takeIf { detected.hasCoordinates },
                    items = pins,
                    itemLat = { it.latitude!! },
                    itemLng = { it.longitude!! },
                    mapStyle = mapStyle,
                    modifier = Modifier.fillMaxSize()
                ) { cluster ->
                    PhotoClusterPin(
                        item = cluster.items.first(),
                        count = cluster.items.size,
                        onClick = {
                            if (cluster.items.size == 1) onOpenViewer(cluster.items, 0)
                            else selectedCluster = cluster
                        }
                    )
                }
            }

            if (geotaggedItems == null) {
                Surface(
                    color = SurfaceLight.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 28.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AnimatedLogoLoader(size = 46.dp)
                        Spacer(Modifier.height(6.dp))
                        Text(tr("Loading…"), color = BrandNavy, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            } else if (pins.isEmpty()) {
                Surface(
                    color = SurfaceLight.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = tr("Photos taken with GPS Map Camera will appear here."),
                        color = BrandNavy,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            if (!hasAccess) {
                MediaAccessBanner(
                    folderName = storageFolder,
                    onAllow = requestAccess,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .widthIn(max = 300.dp)
                        .padding(start = 12.dp, bottom = 24.dp)
                )
            }

            // Bottom-right Layers & My Location FABs matching reference Image on Map screen
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = SurfaceLight.copy(alpha = 0.96f),
                    shape = CircleShape,
                    shadowElevation = 5.dp,
                    modifier = Modifier
                        .size(46.dp)
                        .clickable { showMapTypeSheet = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(AppIcons.Layers, contentDescription = tr("Map Type"), tint = BrandNavy, modifier = Modifier.size(22.dp))
                    }
                }

                Surface(
                    color = SurfaceLight.copy(alpha = 0.96f),
                    shape = CircleShape,
                    shadowElevation = 5.dp,
                    modifier = Modifier
                        .size(46.dp)
                        .clickable {
                            if (detected.hasCoordinates) {
                                focusLat = detected.latitude
                                focusLng = detected.longitude
                                hasCenteredOnce = true
                                recenterKey++
                            } else {
                                container.locationAndSensors.startLocationUpdates()
                                Toast.makeText(
                                    context,
                                    translateUi(language, "Getting your GPS location…"),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(AppIcons.MyLocation, contentDescription = tr("Current Location"), tint = BrandNavy, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }
    }

    if (showMapTypeSheet) {
        MapTypeBottomSheet(
            latitude = if (focusLat != 0.0 || focusLng != 0.0) focusLat else 21.211,
            longitude = if (focusLat != 0.0 || focusLng != 0.0) focusLng else 72.880,
            selectedStyle = mapStyle,
            onSelect = { style ->
                mapStyle = style
                showMapTypeSheet = false
            },
            onDismiss = { showMapTypeSheet = false }
        )
    }

    selectedCluster?.let { cluster ->
        ModalBottomSheet(
            onDismissRequest = { selectedCluster = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceLight,
            shape = SheetShape
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = cluster.items.firstOrNull()?.addressSummary
                        ?: String.format("%.4f, %.4f", cluster.latitude, cluster.longitude),
                    color = BrandNavy,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (cluster.items.size == 1) tr("1 item") else tr("%d items").replace("%d", "${cluster.items.size}"),
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 86.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                ) {
                    itemsIndexed(cluster.items, key = { _, item -> item.uriString }) { idx, item ->
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceSubtle)
                                .clickable {
                                    selectedCluster = null
                                    onOpenViewer(cluster.items, idx)
                                }
                        ) {
                            AsyncImage(
                                model = item.uriString,
                                contentDescription = item.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (item.isVideo) {
                                Icon(
                                    MediaIcons.Play,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x88000000))
                                        .padding(4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoogleImageMapContent(
    focusLat: Double,
    focusLng: Double,
    recenterKey: Int,
    hasMyLocation: Boolean,
    pins: List<CapturedMediaItem>,
    mapStyle: MapStyleType,
    onClusterClick: (MapClusterPin<CapturedMediaItem>) -> Unit,
    modifier: Modifier = Modifier
) {
    val startTarget = LatLng(focusLat, focusLng)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(startTarget, if (focusLat == 0.0 && focusLng == 0.0) 2f else 16f)
    }
    LaunchedEffect(recenterKey, focusLat, focusLng) {
        if (focusLat != 0.0 || focusLng != 0.0) {
            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(LatLng(focusLat, focusLng), 16f))
        }
    }
    val zoomBucket = (cameraPositionState.position.zoom * 2f).toInt() / 2.0
    val clusters = remember(pins, zoomBucket) {
        clusterItemsForZoom(pins, zoomBucket.coerceAtLeast(2.0), { it.latitude!! }, { it.longitude!! })
    }
    val googleType = when (mapStyle) {
        MapStyleType.NORMAL -> MapType.NORMAL
        MapStyleType.SATELLITE -> MapType.SATELLITE
        MapStyleType.TERRAIN -> MapType.TERRAIN
        MapStyleType.HYBRID -> MapType.HYBRID
    }
    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        properties = MapProperties(mapType = googleType, isMyLocationEnabled = hasMyLocation),
        uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = false)
    ) {
        clusters.forEach { cluster ->
            key(cluster.items.first().uriString, cluster.latitude, cluster.longitude) {
                val markerState = remember(cluster.latitude, cluster.longitude) {
                    MarkerState(position = LatLng(cluster.latitude, cluster.longitude))
                }
                // The map turns the marker into a picture once, so its photo is loaded first and the
                // marker is drawn again when it is ready.
                val context = LocalContext.current
                val firstUri = cluster.items.first().uriString
                val thumbnail by produceState<ImageBitmap?>(null, firstUri) {
                    value = runCatching {
                        val request = ImageRequest.Builder(context)
                            .data(firstUri)
                            .allowHardware(false)
                            .size(MARKER_THUMB_PX)
                            .build()
                        (context.imageLoader.execute(request).drawable as? BitmapDrawable)?.bitmap?.asImageBitmap()
                    }.getOrNull()
                }
                MarkerComposable(
                    keys = arrayOf<Any>(firstUri, cluster.items.size, thumbnail != null),
                    state = markerState,
                    onClick = {
                        onClusterClick(cluster)
                        true
                    }
                ) {
                    PhotoClusterPin(
                        item = cluster.items.first(),
                        count = cluster.items.size,
                        onClick = { onClusterClick(cluster) },
                        thumbnail = thumbnail
                    )
                }
            }
        }
    }
}

private const val MARKER_THUMB_PX = 160

/**
 * Golden teardrop marker framing a circular photo thumbnail with a bottom count badge,
 * matching Image on Map from the reference app.
 */
@Composable
private fun PhotoClusterPin(
    item: CapturedMediaItem,
    count: Int,
    onClick: () -> Unit,
    /** Already loaded photo, for markers the Google map draws as a picture. */
    thumbnail: ImageBitmap? = null
) {
    Box(
        modifier = Modifier
            .size(width = 58.dp, height = 68.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.TopCenter
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val r = w * 0.45f
            val cy = r + 2.dp.toPx()
            val tipY = h - 2.dp.toPx()
            val teardrop = Path().apply {
                moveTo(cx, tipY)
                cubicTo(cx - r * 0.42f, h * 0.78f, cx - r, cy + r * 0.62f, cx - r, cy)
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false
                )
                cubicTo(cx + r, cy + r * 0.62f, cx + r * 0.42f, h * 0.78f, cx, tipY)
                close()
            }
            // Subtle shadow
            drawOval(
                color = Color.Black.copy(alpha = 0.22f),
                topLeft = Offset(cx - r * 0.36f, tipY - 2.dp.toPx()),
                size = androidx.compose.ui.geometry.Size(r * 0.72f, 4.dp.toPx())
            )
            drawPath(teardrop, color = ClusterPinGold)
            drawPath(teardrop, color = Color.White, style = Stroke(width = 1.6.dp.toPx()))
        }

        Box(
            modifier = Modifier
                .padding(top = 5.dp)
                .size(44.dp)
                .clip(CircleShape)
                .background(SurfaceSubtle),
            contentAlignment = Alignment.Center
        ) {
            if (thumbnail != null) {
                Image(
                    bitmap = thumbnail,
                    contentDescription = item.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // The Google map draws markers on a software canvas, which can't draw hardware
                // bitmaps (that crashed the app), so the photo is loaded as a normal bitmap.
                val context = LocalContext.current
                val request = remember(item.uriString) {
                    ImageRequest.Builder(context).data(item.uriString).allowHardware(false).build()
                }
                AsyncImage(
                    model = request,
                    contentDescription = item.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (item.isVideo) {
                Icon(
                    MediaIcons.Play,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color(0x88000000))
                        .padding(2.dp)
                )
            }
        }

        // Count pill at lower rim/tip matching reference marker badge
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 11.dp)
                .clip(CircleShape)
                .background(ClusterPinBorder)
                .padding(horizontal = 5.dp, vertical = 1.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = count.toString(),
                color = Color.White,
                fontSize = if (count >= 100) 8.5.sp else 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 10.sp
            )
        }
    }
}
