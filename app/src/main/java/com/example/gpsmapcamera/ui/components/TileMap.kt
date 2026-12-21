package com.example.gpsmapcamera.ui.components

import com.example.gpsmapcamera.data.location.shortAttribution
import com.example.gpsmapcamera.data.location.MAP_USER_AGENT
import android.content.Context
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.example.gpsmapcamera.data.location.MapLayer
import com.example.gpsmapcamera.data.location.MapProjection
import com.example.gpsmapcamera.data.location.MapTile
import com.example.gpsmapcamera.data.location.attribution
import com.example.gpsmapcamera.data.location.layers
import com.example.gpsmapcamera.data.model.MapStyleType
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.BrandYellow
import com.example.gpsmapcamera.ui.theme.DividerLight
import com.example.gpsmapcamera.ui.theme.GeofenceFill
import com.example.gpsmapcamera.ui.theme.GeofenceGreen
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import com.example.gpsmapcamera.ui.theme.WarningAmber
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val MIN_ZOOM = 2.0
private const val MAX_ZOOM = 19.0
private const val STREET_ZOOM = 15.6

/** One geotagged pin group projected on [ClusterTileMap]. */
data class MapClusterPin<T>(
    val latitude: Double,
    val longitude: Double,
    val items: List<T>
)

/** Groups nearby items when zoomed out so map pins stay spaced cleanly without overlap. */
fun <T> clusterItemsForZoom(
    items: List<T>,
    zoom: Double,
    latOf: (T) -> Double,
    lngOf: (T) -> Double,
    mergeRadiusDp: Double = 58.0
): List<MapClusterPin<T>> {
    if (items.isEmpty()) return emptyList()
    val worldDp = MapProjection.worldSize(zoom)
    val used = BooleanArray(items.size)
    val result = mutableListOf<MapClusterPin<T>>()
    for (i in items.indices) {
        if (used[i]) continue
        used[i] = true
        val seedLat = latOf(items[i])
        val seedLng = lngOf(items[i])
        val sx = MapProjection.x(seedLng) * worldDp
        val sy = MapProjection.y(seedLat) * worldDp
        val members = mutableListOf(items[i])
        for (j in i + 1 until items.size) {
            if (used[j]) continue
            val jx = MapProjection.x(lngOf(items[j])) * worldDp
            val jy = MapProjection.y(latOf(items[j])) * worldDp
            val dx = minOf(abs(sx - jx), worldDp - abs(sx - jx))
            val dy = sy - jy
            if (hypot(dx, dy) <= mergeRadiusDp) {
                used[j] = true
                members += items[j]
            }
        }
        val avgLat = members.map(latOf).average()
        val avgLng = members.map(lngOf).average()
        result += MapClusterPin(avgLat, avgLng, members)
    }
    return result
}

@Composable
private fun InteractiveMapViewport(
    centerX: Double,
    centerY: Double,
    zoom: Double,
    mapStyle: MapStyleType,
    onCenterZoomChange: (newCenterX: Double, newCenterY: Double, newZoom: Double) -> Unit,
    onPanFinished: ((Double, Double) -> Unit)? = null,
    onTapCoordinate: ((Double, Double) -> Unit)? = null,
    onSizeUpdated: (IntSize) -> Unit = {},
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.BoxScope.(size: IntSize) -> Unit
) {
    val density = LocalDensity.current.density
    var size by remember { mutableStateOf(IntSize.Zero) }
    val curX by rememberUpdatedState(centerX)
    val curY by rememberUpdatedState(centerY)
    val curZoom by rememberUpdatedState(zoom)
    val updateViewport by rememberUpdatedState(onCenterZoomChange)
    val panDone by rememberUpdatedState(onPanFinished)
    val tapCoord by rememberUpdatedState(onTapCoordinate)

    Box(
        modifier = modifier
            .clipToBounds()
            .background(mapStyle.placeholder)
            .onSizeChanged {
                size = it
                onSizeUpdated(it)
            }
            .semantics { contentDescription = "Map" }
            .pointerInput(density) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var started = false
                    var panned = false
                    var pendingPan = Offset.Zero
                    var pendingZoom = 1f
                    var activeX = curX
                    var activeY = curY
                    var activeZ = curZoom
                    do {
                        val event = awaitPointerEvent()
                        val taken = event.changes.any { it.isConsumed }
                        if (!taken) {
                            val fingers = event.changes.count { it.pressed }
                            pendingZoom *= event.calculateZoom()
                            if (fingers == 1) pendingPan += event.calculatePan()
                            if (!started && (pendingPan.getDistance() > viewConfiguration.touchSlop || abs(1 - pendingZoom) > 0.05f)) {
                                started = true
                                activeX = curX
                                activeY = curY
                                activeZ = curZoom
                            }
                            if (started) {
                                activeZ = (activeZ + log2(pendingZoom.toDouble())).coerceIn(MIN_ZOOM, MAX_ZOOM)
                                if (pendingPan != Offset.Zero) {
                                    val world = MapProjection.worldSize(activeZ) * density
                                    activeX = (activeX - pendingPan.x / world).let { x -> x - floor(x) }
                                    activeY = (activeY - pendingPan.y / world)
                                        .coerceIn(MapProjection.y(MapProjection.MAX_LATITUDE), MapProjection.y(-MapProjection.MAX_LATITUDE))
                                    panned = true
                                }
                                updateViewport(activeX, activeY, activeZ)
                                pendingPan = Offset.Zero
                                pendingZoom = 1f
                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                            }
                        }
                    } while (!taken && event.changes.any { it.pressed })
                    if (panned) panDone?.invoke(MapProjection.latitude(activeY), MapProjection.longitude(activeX))
                }
            }
            .pointerInput(density) {
                detectTapGestures(
                    onDoubleTap = {
                        updateViewport(curX, curY, (curZoom + 1.0).coerceAtMost(MAX_ZOOM))
                    },
                    onTap = { spot ->
                        val world = MapProjection.worldSize(curZoom) * density
                        tapCoord?.invoke(
                            MapProjection.latitude(curY + (spot.y - size.height / 2f) / world),
                            MapProjection.longitude(curX + (spot.x - size.width / 2f) / world)
                        )
                    }
                )
            }
    ) {
        MapTiles(mapStyle, centerX, centerY, zoom, size, showErrors = true)
        content(size)
        Text(
            text = mapStyle.attribution,
            color = Color(0xFF334155),
            fontSize = 8.sp,
            lineHeight = 10.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 60.dp, vertical = 3.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(alpha = 0.75f))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        )
    }
}

/**
 * Real map for use without a Google Maps key. The chosen position is always the centre: dragging
 * the map or tapping a spot picks a new one, pinching and double-tapping only zoom.
 */
@Composable
fun TileMap(
    latitude: Double,
    longitude: Double,
    radiusMeters: Int,
    mapStyle: MapStyleType,
    onPositionSelected: (Double, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current.density
    var size by remember { mutableStateOf(IntSize.Zero) }
    var centerX by remember { mutableDoubleStateOf(MapProjection.x(longitude)) }
    var centerY by remember { mutableDoubleStateOf(MapProjection.y(latitude)) }
    val unknown = latitude == 0.0 && longitude == 0.0
    var zoom by rememberSaveable { mutableDoubleStateOf(if (unknown) MIN_ZOOM else STREET_ZOOM) }
    var wasUnknown by remember { mutableStateOf(unknown) }
    val select by rememberUpdatedState(onPositionSelected)

    LaunchedEffect(latitude, longitude) {
        if (abs(MapProjection.longitude(centerX) - longitude) > 1e-7 || abs(MapProjection.latitude(centerY) - latitude) > 1e-7) {
            centerX = MapProjection.x(longitude)
            centerY = MapProjection.y(latitude)
        }
        if (wasUnknown && !unknown) zoom = STREET_ZOOM
        wasUnknown = unknown
    }
    LaunchedEffect(radiusMeters, size) {
        if (size != IntSize.Zero && !unknown && radiusMeters > 0) {
            val wanted = minOf(size.width, size.height) / density * 0.3
            val radiusDp = radiusMeters / MapProjection.metersPerDp(latitude, zoom)
            zoom = (zoom + log2(wanted / radiusDp)).coerceIn(MIN_ZOOM, MAX_ZOOM)
        }
    }

    InteractiveMapViewport(
        centerX = centerX,
        centerY = centerY,
        zoom = zoom,
        mapStyle = mapStyle,
        onCenterZoomChange = { x, y, z -> centerX = x; centerY = y; zoom = z },
        onPanFinished = { lat, lng -> select(lat, lng) },
        onTapCoordinate = { lat, lng -> select(lat, lng) },
        onSizeUpdated = { size = it },
        modifier = modifier
    ) {
        Canvas(Modifier.fillMaxSize()) {
            if (radiusMeters > 0) {
                val radius = (radiusMeters / MapProjection.metersPerDp(MapProjection.latitude(centerY), zoom)).dp.toPx()
                drawCircle(GeofenceFill, radius, center)
                drawCircle(GeofenceGreen, radius, center, style = Stroke(2.dp.toPx()))
            }
            drawTargetPin(center, 9.dp.toPx())
        }
    }
}

/** Interactive street/satellite map for Image on Map with dynamically clustered media pins. */
@Composable
fun <T> ClusterTileMap(
    focusLatitude: Double,
    focusLongitude: Double,
    focusKey: Int,
    userLatitude: Double?,
    userLongitude: Double?,
    items: List<T>,
    itemLat: (T) -> Double,
    itemLng: (T) -> Double,
    mapStyle: MapStyleType,
    modifier: Modifier = Modifier,
    pinContent: @Composable (MapClusterPin<T>) -> Unit
) {
    val density = LocalDensity.current.density
    val unknown = focusLatitude == 0.0 && focusLongitude == 0.0
    var centerX by remember { mutableDoubleStateOf(MapProjection.x(focusLongitude)) }
    var centerY by remember { mutableDoubleStateOf(MapProjection.y(focusLatitude)) }
    var zoom by rememberSaveable { mutableDoubleStateOf(if (unknown) MIN_ZOOM else STREET_ZOOM) }

    LaunchedEffect(focusKey, focusLatitude, focusLongitude) {
        if (focusLatitude != 0.0 || focusLongitude != 0.0) {
            centerX = MapProjection.x(focusLongitude)
            centerY = MapProjection.y(focusLatitude)
            if (zoom < 12.0) zoom = STREET_ZOOM
        }
    }

    InteractiveMapViewport(
        centerX = centerX,
        centerY = centerY,
        zoom = zoom,
        mapStyle = mapStyle,
        onCenterZoomChange = { x, y, z -> centerX = x; centerY = y; zoom = z },
        modifier = modifier
    ) { viewportSize ->
        // Current live GPS blue dot indicator
        if (userLatitude != null && userLongitude != null && viewportSize != IntSize.Zero) {
            val worldPx = MapProjection.worldSize(zoom) * density
            val leftPx = centerX * worldPx - viewportSize.width / 2.0
            val topPx = centerY * worldPx - viewportSize.height / 2.0
            val ux = (MapProjection.x(userLongitude) * worldPx - leftPx).toFloat()
            val uy = (MapProjection.y(userLatitude) * worldPx - topPx).toFloat()
            if (ux in -40f..(viewportSize.width + 40f) && uy in -40f..(viewportSize.height + 40f)) {
                Canvas(Modifier.fillMaxSize()) {
                    drawCircle(Color(0x331A73E8), radius = 16.dp.toPx(), center = Offset(ux, uy))
                    drawCircle(Color.White, radius = 8.dp.toPx(), center = Offset(ux, uy))
                    drawCircle(Color(0xFF1A73E8), radius = 5.5.dp.toPx(), center = Offset(ux, uy))
                }
            }
        }

        if (viewportSize != IntSize.Zero && items.isNotEmpty()) {
            val clusterZoomBucket = floor(zoom * 2.0) / 2.0
            val clusters = remember(items, clusterZoomBucket) {
                clusterItemsForZoom(items, clusterZoomBucket, itemLat, itemLng)
            }
            val worldPx = MapProjection.worldSize(zoom) * density
            val leftPx = centerX * worldPx - viewportSize.width / 2.0
            val topPx = centerY * worldPx - viewportSize.height / 2.0
            val pinW = 58.dp
            val pinH = 68.dp
            val pinWPx = with(LocalDensity.current) { pinW.toPx() }
            val pinHPx = with(LocalDensity.current) { pinH.toPx() }

            clusters.forEach { cluster ->
                var px = (MapProjection.x(cluster.longitude) * worldPx - leftPx).toFloat()
                if (px < -worldPx / 2f) px += worldPx.toFloat()
                if (px > worldPx / 2f) px -= worldPx.toFloat()
                val py = (MapProjection.y(cluster.latitude) * worldPx - topPx).toFloat()
                if (px in (-pinWPx)..(viewportSize.width + pinWPx) &&
                    py in (-pinHPx)..(viewportSize.height + pinHPx)
                ) {
                    Box(
                        modifier = Modifier.offset {
                            IntOffset((px - pinWPx / 2f).roundToInt(), (py - pinHPx).roundToInt())
                        }
                    ) {
                        pinContent(cluster)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapTypeBottomSheet(
    latitude: Double,
    longitude: Double,
    selectedStyle: MapStyleType,
    onSelect: (MapStyleType) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceLight,
        shape = SheetShape
    ) {
        Text(
            text = tr("Map Type"),
            color = BrandNavy,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)
        )
        HorizontalDivider(color = DividerLight)
        Row(modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 16.dp, bottom = 24.dp)) {
            MapStyleType.entries.forEach { style ->
                val selected = style == selectedStyle
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .selectable(selected = selected, role = Role.RadioButton) { onSelect(style) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .then(if (selected) Modifier.border(2.5.dp, BrandYellow, RoundedCornerShape(14.dp)) else Modifier)
                            .padding(4.dp)
                    ) {
                        TileMapThumbnail(latitude, longitude, style, Modifier.fillMaxSize(), zoom = 14.0, showPin = false)
                    }
                    Text(
                        text = tr(style.label),
                        color = if (selected) WarningAmber else BrandNavy,
                        autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = 13.sp, stepSize = 0.5.sp),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                }
            }
        }
    }
}

/** Small picture of the map around a place; it doesn't react to touch. */
@Composable
fun TileMapThumbnail(
    latitude: Double,
    longitude: Double,
    mapStyle: MapStyleType,
    modifier: Modifier = Modifier,
    zoom: Double = STREET_ZOOM,
    showPin: Boolean = true,
    /** Green circle around the pin, as saved addresses show their range. */
    showRangeCircle: Boolean = false
) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(mapStyle.placeholder)
            .onSizeChanged { size = it }
    ) {
        MapTiles(mapStyle, MapProjection.x(longitude), MapProjection.y(latitude), zoom, size, showErrors = false)
        if (showPin) {
            Canvas(Modifier.fillMaxSize()) {
                if (showRangeCircle) {
                    val radius = this.size.minDimension * 0.3f
                    drawCircle(GeofenceFill, radius, center)
                    drawCircle(GeofenceGreen, radius, center, style = Stroke(1.5.dp.toPx()))
                }
                drawMapPin(center, 7.dp.toPx())
            }
            Text(
                text = mapStyle.shortAttribution,
                color = Color(0xFF334155),
                fontSize = 6.sp,
                lineHeight = 7.sp,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .background(Color.White.copy(alpha = 0.75f))
                    .padding(horizontal = 2.dp)
            )
        }
    }
}

@Composable
private fun MapTiles(
    mapStyle: MapStyleType,
    centerX: Double,
    centerY: Double,
    zoom: Double,
    size: IntSize,
    showErrors: Boolean
) {
    val context = LocalContext.current
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    val loader = remember { TileLoader(context.applicationContext, scope) }
    val view by rememberUpdatedState(MapView(mapStyle, centerX, centerY, zoom, size, density))
    val needed by remember { derivedStateOf { view.tiles() } }
    LaunchedEffect(needed) { loader.show(needed.mapTo(LinkedHashSet()) { it.tile }) }

    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            view.tiles().forEach { placed ->
                val target = view.rectOf(placed)
                // Until a tile arrives, show the matching part of a coarser one that is already there.
                for (levels in 0..minOf(5, placed.tile.zoom)) {
                    val image = loader.tiles[placed.tile.ancestor(levels)] ?: continue
                    drawTile(image, placed.tile, levels, target)
                    break
                }
            }
        }
        val nothingYet = showErrors && needed.isNotEmpty() && needed.none { loader.hasPictureFor(it.tile) }
        if (nothingYet && !loader.failed) {
            AnimatedLogoLoader(Modifier.align(Alignment.Center).padding(top = 84.dp), size = 46.dp)
        }
        if (nothingYet && loader.failed) {
            Text(
                text = tr("The map could not load. Check your internet connection."),
                color = Color(0xFF334155),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(start = 60.dp, end = 60.dp, top = 80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.9f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

/** A tile with its column before wrapping around the date line. */
private data class PlacedTile(val tile: MapTile, val column: Int)

private data class MapView(
    val style: MapStyleType,
    val centerX: Double,
    val centerY: Double,
    val zoom: Double,
    val size: IntSize,
    val density: Float
) {
    private val world = MapProjection.worldSize(zoom) * density
    private val left = centerX * world - size.width / 2.0
    private val top = centerY * world - size.height / 2.0

    fun tiles(): List<PlacedTile> {
        if (size == IntSize.Zero) return emptyList()
        return style.layers.flatMap { layer ->
            // Slightly finer tiles than the zoom asks for, which look sharper on phone screens.
            val level = floor(zoom + 0.8).toInt().coerceIn(0, layer.maxZoom)
            val count = 1 shl level
            val tileSize = world / count
            val columns = floor(left / tileSize).toInt()..(ceil((left + size.width) / tileSize).toInt() - 1)
            val rows = floor(top / tileSize).toInt().coerceAtLeast(0)..(ceil((top + size.height) / tileSize).toInt() - 1).coerceAtMost(count - 1)
            val middleColumn = centerX * count - 0.5
            val middleRow = centerY * count - 0.5
            rows.flatMap { row -> columns.map { row to it } }
                .sortedBy { (row, column) -> hypot(row - middleRow, column - middleColumn) }
                .map { (row, column) -> PlacedTile(MapTile(layer, level, column.mod(count), row), column) }
        }
    }

    /** Edges are rounded the same way for neighbours, so no gaps show between tiles. */
    fun rectOf(placed: PlacedTile): Rect {
        val tileSize = world / 2.0.pow(placed.tile.zoom)
        fun edge(index: Int, start: Double) = (index * tileSize - start).roundToInt().toFloat()
        return Rect(edge(placed.column, left), edge(placed.tile.y, top), edge(placed.column + 1, left), edge(placed.tile.y + 1, top))
    }
}

private fun DrawScope.drawTile(image: ImageBitmap, tile: MapTile, levels: Int, target: Rect) {
    val parts = 1 shl levels
    val width = image.width / parts
    val height = image.height / parts
    drawImage(
        image = image,
        srcOffset = IntOffset(tile.x % parts * width, tile.y % parts * height),
        srcSize = IntSize(width, height),
        dstOffset = IntOffset(target.left.toInt(), target.top.toInt()),
        dstSize = IntSize(target.width.toInt(), target.height.toInt()),
        filterQuality = FilterQuality.Medium
    )
}

/** Small orange marker of the chosen spot, like the reference app’s; its tip is at [tip]. */
private fun DrawScope.drawTargetPin(tip: Offset, radius: Float) {
    val head = Offset(tip.x, tip.y - radius * 1.9f)
    val orange = Color(0xFFF4511E)
    drawOval(Color.Black.copy(alpha = 0.25f), Offset(tip.x - radius * 0.45f, tip.y - radius * 0.12f), Size(radius * 0.9f, radius * 0.25f))
    drawPath(
        Path().apply {
            moveTo(head.x - radius * 0.9f, head.y + radius * 0.45f)
            lineTo(tip.x, tip.y)
            lineTo(head.x + radius * 0.9f, head.y + radius * 0.45f)
            close()
        },
        orange
    )
    drawCircle(orange, radius, head)
    drawCircle(Color(0xFFFFD54F), radius * 0.62f, head)
    drawCircle(orange, radius * 0.36f, head)
}

/** Red pin whose tip is at [tip]. */
private fun DrawScope.drawMapPin(tip: Offset, radius: Float) {
    val head = Offset(tip.x, tip.y - radius * 2.1f)
    val red = Color(0xFFE53935)
    drawOval(Color.Black.copy(alpha = 0.25f), Offset(tip.x - radius * 0.5f, tip.y - radius * 0.15f), Size(radius, radius * 0.3f))
    drawPath(
        Path().apply {
            moveTo(head.x - radius * 0.93f, head.y + radius * 0.37f)
            lineTo(tip.x, tip.y)
            lineTo(head.x + radius * 0.93f, head.y + radius * 0.37f)
            close()
        },
        red
    )
    drawCircle(red, radius, head)
    drawCircle(Color(0xFF7F1512), radius * 0.4f, head)
}

private val MapStyleType.placeholder: Color
    get() = when (this) {
        MapStyleType.SATELLITE, MapStyleType.HYBRID -> Color(0xFF334232)
        MapStyleType.TERRAIN -> Color(0xFFE4ECD8)
        MapStyleType.NORMAL -> Color(0xFFF2EFE9)
    }

/** Loads the tiles in view through the app's image loader, which also keeps them on the phone. */
private class TileLoader(private val context: Context, private val scope: CoroutineScope) {
    val tiles = mutableStateMapOf<MapTile, ImageBitmap>()
    var failed by mutableStateOf(false)
        private set
    private val jobs = HashMap<MapTile, Job>()

    fun hasPictureFor(tile: MapTile) = (0..minOf(5, tile.zoom)).any { tile.ancestor(it) in tiles }

    fun show(needed: Set<MapTile>) {
        jobs.keys.filter { it !in needed }.forEach { jobs.remove(it)?.cancel() }
        if (tiles.size > MAX_TILES) {
            val keep = needed.flatMapTo(HashSet()) { tile -> (0..minOf(5, tile.zoom)).map(tile::ancestor) }
            tiles.keys.filter { it !in keep }.forEach { tiles.remove(it) }
        }
        needed.filter { it !in tiles && it !in jobs }.forEach { tile ->
            jobs[tile] = scope.launch {
                load(tile)
                jobs.remove(tile)
            }
        }
    }

    private suspend fun load(tile: MapTile) {
        val request = ImageRequest.Builder(context)
            .data(tile.layer.url(tile.zoom, tile.x, tile.y))
            .setHeader("User-Agent", MAP_USER_AGENT)
            .size(coil.size.Size.ORIGINAL)
            .build()
        var wait = 1_000L
        while (true) {
            val result = context.imageLoader.execute(request)
            val bitmap = ((result as? SuccessResult)?.drawable as? BitmapDrawable)?.bitmap
            if (bitmap != null) {
                tiles[tile] = bitmap.asImageBitmap()
                failed = false
                return
            }
            failed = true
            delay(wait)
            wait = (wait * 2).coerceAtMost(60_000L)
        }
    }

    private companion object {
        const val MAX_TILES = 120
    }
}
