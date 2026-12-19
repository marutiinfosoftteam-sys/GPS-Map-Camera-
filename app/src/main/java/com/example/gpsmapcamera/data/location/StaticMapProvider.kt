package com.example.gpsmapcamera.data.location

import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.delay
import kotlin.math.floor
import android.graphics.Canvas
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import com.example.gpsmapcamera.BuildConfig
import com.example.gpsmapcamera.data.model.LocationData
import com.example.gpsmapcamera.data.model.MapStyleType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.roundToInt

/**
 * A map picture plus where the marker sits on it, as a fraction of its width and height. [credit]
 * must be shown on the picture; Google's pictures already contain theirs.
 */
class MapImage(val bitmap: Bitmap, val pinX: Float, val pinY: Float, val credit: String? = null)

/**
 * Map pictures (normal, satellite, terrain, hybrid) for stamps. They come from Google when
 * MAPS_API_KEY is set in local.properties ("Maps Static API" enabled), otherwise, or when Google
 * refuses the key, they are put together from the same map tiles as the address map. Pictures are cached; until one is loaded the
 * stamp shows its drawn map.
 */
class StaticMapProvider(context: Context) {

    private val cacheDir = File(context.cacheDir, "stamp_maps")
    private val memory = LruCache<String, Bitmap>(8)
    private val loading = Mutex()
    private val hasKey = BuildConfig.MAPS_API_KEY.isNotBlank()

    /** Google refused the key (e.g. "Maps Static API" not enabled): use the map tiles instead. */
    @Volatile
    private var googleRefused = false
    private val useGoogle: Boolean get() = hasKey && !googleRefused

    fun cached(location: LocationData, style: MapStyleType): MapImage? {
        if (!location.hasCoordinates) return null
        return memory.get(keyFor(location, style))?.let { it.withPin(location, style) }
    }

    suspend fun load(location: LocationData, style: MapStyleType): MapImage? {
        if (!location.hasCoordinates) return null
        cached(location, style)?.let { return it }
        for (retryAfterMs in RETRY_DELAYS_MS) {
            delay(retryAfterMs)
            // Worked out each time: after Google refuses, the next try uses the tiles.
            val key = keyFor(location, style)
            // One at a time: a list of templates asks for the same picture many times at once.
            val bitmap = loading.withLock {
                memory.get(key) ?: withContext(Dispatchers.IO) { runCatching { fetch(location, style, key) }.getOrNull() }
                    ?.also { memory.put(key, it) }
            }
            if (bitmap != null) return bitmap.withPin(location, style)
        }
        return null
    }

    private fun fetch(location: LocationData, style: MapStyleType, key: String): Bitmap? {
        val file = File(cacheDir, "$key.png")
        if (!file.exists()) {
            if (useGoogle) {
                download(location, style, file)
            } else {
                val picture = stitchTiles(location, style) ?: return null
                store(file) { picture.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        }
        return if (file.exists()) BitmapFactory.decodeFile(file.path) else null
    }

    /** Written under another name first: a picture cut short when the app is closed must not be kept. */
    private fun store(target: File, write: (OutputStream) -> Unit) {
        cacheDir.mkdirs()
        cacheDir.listFiles().orEmpty().sortedByDescending { it.lastModified() }.drop(MAX_FILES).forEach { it.delete() }
        val unfinished = File(cacheDir, "${target.name}.part")
        unfinished.outputStream().use(write)
        unfinished.renameTo(target)
    }

    /** The map around [location], cut out of the tiles that cover it. */
    private fun stitchTiles(location: LocationData, style: MapStyleType): Bitmap? {
        val world = MapProjection.worldSize(TILE_ZOOM.toDouble())
        val left = MapProjection.x(tile(location.longitude)) * world - TILE_PICTURE_PX / 2.0
        val top = MapProjection.y(tile(location.latitude)) * world - TILE_PICTURE_PX / 2.0
        val tileSize = MapProjection.TILE_SIZE
        val count = 1 shl TILE_ZOOM
        val picture = Bitmap.createBitmap(TILE_PICTURE_PX, TILE_PICTURE_PX, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(picture)
        for (layer in style.layers) {
            for (row in floor(top / tileSize).toInt()..floor((top + TILE_PICTURE_PX - 1) / tileSize).toInt()) {
                for (column in floor(left / tileSize).toInt()..floor((left + TILE_PICTURE_PX - 1) / tileSize).toInt()) {
                    if (row !in 0 until count) continue
                    val bytes = readUrl(layer.url(TILE_ZOOM, column.mod(count), row)) ?: return null
                    val image = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
                    canvas.drawBitmap(image, (column * tileSize - left).toFloat(), (row * tileSize - top).toFloat(), null)
                }
            }
        }
        return picture
    }

    private fun download(location: LocationData, style: MapStyleType, target: File) {
        val url = String.format(
            Locale.US,
            "https://maps.googleapis.com/maps/api/staticmap?center=%.3f,%.3f&zoom=%d&size=%dx%d&maptype=%s&key=%s",
            tile(location.latitude), tile(location.longitude), ZOOM, SIZE_PX, SIZE_PX,
            when (style) {
                MapStyleType.NORMAL -> "roadmap"
                else -> style.name.lowercase(Locale.US)
            },
            BuildConfig.MAPS_API_KEY
        )
        val bytes = readUrl(url)
        if (bytes == null) {
            googleRefused = true
            return
        }
        store(target) { it.write(bytes) }
    }

    private fun readUrl(url: String): ByteArray? {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 8_000
        connection.readTimeout = 8_000
        connection.setRequestProperty("User-Agent", MAP_USER_AGENT)
        try {
            // OpenStreetMap answers refused requests with a picture saying so.
            if (connection.responseCode != HttpURLConnection.HTTP_OK || connection.getHeaderField("x-blocked") != null) return null
            return connection.inputStream.use { it.readBytes() }
        } finally {
            connection.disconnect()
        }
    }

    private fun Bitmap.withPin(location: LocationData, style: MapStyleType): MapImage {
        val google = useGoogle
        val size = if (google) SIZE_PX else TILE_PICTURE_PX
        val pixelsPerDegree = 256.0 * (1 shl (if (google) ZOOM else TILE_ZOOM)) / 360.0
        val dx = (location.longitude - tile(location.longitude)) * pixelsPerDegree
        val dy = (tile(location.latitude) - location.latitude) * pixelsPerDegree /
            kotlin.math.cos(Math.toRadians(location.latitude)).coerceAtLeast(0.1)
        return MapImage(this, (0.5 + dx / size).toFloat(), (0.5 + dy / size).toFloat(), if (google) null else style.shortAttribution)
    }

    // One picture covers about 100 m, so walking around a site doesn't request a new one every step.
    private fun tile(degrees: Double): Double = (degrees * 1000.0).roundToInt() / 1000.0

    private fun keyFor(location: LocationData, style: MapStyleType): String =
        String.format(Locale.US, "%s%s_%.3f_%.3f", if (useGoogle) "" else "tiles_", style.name, tile(location.latitude), tile(location.longitude))

    private companion object {
        const val ZOOM = 16
        const val SIZE_PX = 320
        const val MAX_FILES = 60

        /** About 280 m of map, close enough to recognise single buildings. */
        const val TILE_ZOOM = 17
        const val TILE_PICTURE_PX = 256
        val RETRY_DELAYS_MS = longArrayOf(0L, 2_000L, 6_000L)
    }
}
