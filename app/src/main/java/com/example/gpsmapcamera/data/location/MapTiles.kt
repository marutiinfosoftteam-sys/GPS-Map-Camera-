package com.example.gpsmapcamera.data.location

import com.example.gpsmapcamera.BuildConfig
import com.example.gpsmapcamera.data.model.MapStyleType
import kotlin.math.PI
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sinh
import kotlin.math.tan

/** The map services require a unique app name; OpenStreetMap refuses "com.example" ids. */
const val MAP_USER_AGENT = "GPSMapCameraGeotagPhoto/${BuildConfig.VERSION_NAME} (Android)"

/** One layer of map pictures. Services have nothing to show beyond [maxZoom]. */
enum class MapLayer(val maxZoom: Int, private val template: String) {
    STREETS(19, "https://tile.openstreetmap.org/{z}/{x}/{y}.png"),
    IMAGERY(18, "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"),
    TERRAIN(17, "https://a.tile.opentopomap.org/{z}/{x}/{y}.png"),
    ROADS(17, "https://server.arcgisonline.com/ArcGIS/rest/services/Reference/World_Transportation/MapServer/tile/{z}/{y}/{x}"),
    PLACES(17, "https://server.arcgisonline.com/ArcGIS/rest/services/Reference/World_Boundaries_and_Places/MapServer/tile/{z}/{y}/{x}");

    fun url(zoom: Int, x: Int, y: Int): String =
        template.replace("{z}", "$zoom").replace("{x}", "$x").replace("{y}", "$y")
}

data class MapTile(val layer: MapLayer, val zoom: Int, val x: Int, val y: Int) {
    /** The tile [levels] zoom steps further out that contains this one. */
    fun ancestor(levels: Int) = MapTile(layer, zoom - levels, x shr levels, y shr levels)
}

/**
 * Web Mercator positions, the projection all these map services use. The world is a square from
 * 0 to 1 in both directions, with 0,0 in the north-west.
 */
object MapProjection {
    const val TILE_SIZE = 256.0
    const val MAX_LATITUDE = 85.0

    fun x(longitude: Double): Double = (longitude + 180.0) / 360.0

    fun y(latitude: Double): Double {
        val radians = Math.toRadians(latitude.coerceIn(-MAX_LATITUDE, MAX_LATITUDE))
        return (1.0 - asinh(tan(radians)) / PI) / 2.0
    }

    /** [x] may lie outside 0..1 after dragging across the date line. */
    fun longitude(x: Double): Double = (x - floor(x)) * 360.0 - 180.0

    fun latitude(y: Double): Double =
        Math.toDegrees(atan(sinh(PI * (1.0 - 2.0 * y)))).coerceIn(-MAX_LATITUDE, MAX_LATITUDE)

    /** Width of the whole world at [zoom], in dp. */
    fun worldSize(zoom: Double): Double = TILE_SIZE * 2.0.pow(zoom)

    fun metersPerDp(latitude: Double, zoom: Double): Double =
        40_075_016.686 * cos(Math.toRadians(latitude)) / worldSize(zoom)
}

/** Bottom to top. */
val MapStyleType.layers: List<MapLayer>
    get() = when (this) {
        MapStyleType.NORMAL -> listOf(MapLayer.STREETS)
        MapStyleType.SATELLITE -> listOf(MapLayer.IMAGERY)
        MapStyleType.TERRAIN -> listOf(MapLayer.TERRAIN)
        MapStyleType.HYBRID -> listOf(MapLayer.IMAGERY, MapLayer.ROADS, MapLayer.PLACES)
    }

/** For small pictures, where the full credit doesn't fit. */
val MapStyleType.shortAttribution: String
    get() = if (this == MapStyleType.SATELLITE || this == MapStyleType.HYBRID) "© Esri" else "© OpenStreetMap"

/** The credit each map service asks for. */
val MapStyleType.attribution: String
    get() = when (this) {
        MapStyleType.NORMAL -> "© OpenStreetMap contributors"
        MapStyleType.TERRAIN -> "© OpenStreetMap contributors, © OpenTopoMap"
        MapStyleType.SATELLITE, MapStyleType.HYBRID -> "© Esri, Maxar, Earthstar Geographics"
    }
