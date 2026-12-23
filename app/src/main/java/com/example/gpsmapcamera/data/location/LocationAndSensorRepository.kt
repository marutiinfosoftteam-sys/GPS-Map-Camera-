package com.example.gpsmapcamera.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.IntentSender
import android.content.pm.PackageManager
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.core.location.LocationCompat
import com.example.gpsmapcamera.data.model.LocationData
import com.example.gpsmapcamera.data.model.SensorData
import com.example.gpsmapcamera.ui.localization.AppLanguage
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

data class AreaSearchResult(
    val title: String,
    /** Street and area: the full address without city, state, PIN and country. */
    val line1: String,
    val line2: String,
    val line3: String,
    val latitude: Double,
    val longitude: Double,
    val city: String = "",
    val state: String = "",
    val country: String = "",
    val countryCode: String = "",
    val postalCode: String = ""
)

/**
 * "6v6j+82h, Balmukund Society, Punagam, Varachha, Surat, Gujarat 395011, India" ->
 * "6v6j+82h, Balmukund Society, Punagam, Varachha"
 */
fun streetPartOf(fullAddress: String, city: String, state: String, postalCode: String, country: String): String {
    val parts = fullAddress.split(",").map { it.trim() }.filter { it.isNotBlank() }.toMutableList()
    fun isPlacePart(part: String): Boolean {
        val p = part.lowercase(Locale.ROOT)
        return (country.isNotBlank() && p == country.lowercase(Locale.ROOT)) ||
            (city.isNotBlank() && p == city.lowercase(Locale.ROOT)) ||
            (state.isNotBlank() && p.startsWith(state.lowercase(Locale.ROOT))) ||
            (postalCode.isNotBlank() && p.contains(postalCode.lowercase(Locale.ROOT)))
    }
    while (parts.size > 1 && isPlacePart(parts.last())) parts.removeAt(parts.lastIndex)
    return parts.joinToString(", ")
}

class LocationAndSensorRepository(private val context: Context) {

    private val appContext = context.applicationContext
    private val fusedClient = LocationServices.getFusedLocationProviderClient(appContext)
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val repoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _detectedLocation = MutableStateFlow(LocationData.Unknown)
    val detectedLocation: StateFlow<LocationData> = _detectedLocation.asStateFlow()

    /** [SystemClock.elapsedRealtime] of the newest fix, or 0 before the first one. */
    private val _lastFixElapsedMs = MutableStateFlow(0L)
    val lastFixElapsedMs: StateFlow<Long> = _lastFixElapsedMs.asStateFlow()

    private var activeLocationCallback: LocationCallback? = null
    private var currentFixToken: CancellationTokenSource? = null
    private var fallbackLocationListener: LocationListener? = null
    private var fallbackJob: Job? = null
    private var geocodeJob: Job? = null
    private var lastGeocodeAttemptMs = 0L

    // Coordinates the current address text belongs to; null while there is no address.
    @Volatile
    private var addressResolvedAt: Pair<Double, Double>? = null

    // App language the current address text was looked up in.
    @Volatile
    private var addressLanguage: String = AppLanguage.code

    /** Looks the detected address up again in the newly chosen app language. */
    fun refreshAddressLanguage() {
        if (addressLanguage == AppLanguage.code) return
        val now = _detectedLocation.value
        if (!now.hasCoordinates || addressResolvedAt == null) return
        geocodeJob?.cancel()
        addressResolvedAt = null
        lastGeocodeAttemptMs = 0L
        resolveAddressIfNeeded(now.latitude, now.longitude)
    }

    fun hasFineLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Location counts as allowed only with precise location: with "Approximate" Android reports a
     * position up to a few kilometres off, and the stamp would show somebody else's address.
     */
    fun hasLocationPermission(): Boolean = hasFineLocationPermission()

    /** Without location permission nothing detected earlier may still be shown. */
    private fun forgetDetectedLocation() {
        stopLocationUpdates()
        geocodeJob?.cancel()
        addressResolvedAt = null
        _lastFixElapsedMs.value = 0L
        _detectedLocation.value = LocationData.Unknown
    }

    fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    fun startLocationUpdates() {
        if (!hasLocationPermission()) {
            forgetDetectedLocation()
            return
        }
        if (activeLocationCallback != null) return

        // Coming back after a while: the old position may be far away by now, so it no longer counts
        // as live until a new fix confirms it.
        if (_lastFixElapsedMs.value > 0L &&
            SystemClock.elapsedRealtime() - _lastFixElapsedMs.value > MAX_LAST_LOCATION_AGE_MS
        ) {
            _detectedLocation.value = _detectedLocation.value.copy(isLiveFix = false)
        }

        val priority = if (hasFineLocationPermission()) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }

        fusedClient.lastLocation.addOnSuccessListener { loc ->
            if (loc != null && ageMs(loc) <= MAX_LAST_LOCATION_AGE_MS) handleRawLocation(loc)
        }

        // Request an immediate active current location fix so live GPS appears right after grant.
        currentFixToken?.cancel()
        val tokenSource = CancellationTokenSource()
        currentFixToken = tokenSource
        runCatching {
            fusedClient.getCurrentLocation(priority, tokenSource.token)
                .addOnSuccessListener { loc -> if (loc != null) handleRawLocation(loc) }
        }

        val request = LocationRequest.Builder(priority, 4000L)
            .setMinUpdateIntervalMillis(2000L)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { handleRawLocation(it) }
            }
        }
        activeLocationCallback = callback
        runCatching {
            fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
                .addOnFailureListener {
                    if (activeLocationCallback === callback) activeLocationCallback = null
                    startPlatformLocationFallback()
                }
        }.onFailure {
            activeLocationCallback = null
            startPlatformLocationFallback()
        }

        // Also warm up from LocationManager if FusedLocation hasn't delivered an initial fix quickly.
        fallbackJob?.cancel()
        fallbackJob = repoScope.launch {
            kotlinx.coroutines.delay(2500L)
            if (!_detectedLocation.value.hasCoordinates && hasLocationPermission()) {
                readBestPlatformLastKnown()?.let { handleRawLocation(it) }
                if (!_detectedLocation.value.hasCoordinates) {
                    withContext(Dispatchers.Main) { startPlatformLocationFallback() }
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun readBestPlatformLastKnown(): Location? {
        if (!hasLocationPermission()) return null
        val lm = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = buildList {
            if (hasFineLocationPermission() && lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                add(LocationManager.GPS_PROVIDER)
            }
            if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                add(LocationManager.NETWORK_PROVIDER)
            }
            add(LocationManager.PASSIVE_PROVIDER)
        }
        return providers.mapNotNull { p -> runCatching { lm.getLastKnownLocation(p) }.getOrNull() }
            .filter { ageMs(it) <= MAX_LAST_LOCATION_AGE_MS }
            .maxByOrNull { it.elapsedRealtimeNanos }
    }

    @SuppressLint("MissingPermission")
    private fun startPlatformLocationFallback() {
        if (!hasLocationPermission() || fallbackLocationListener != null) return
        val lm = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return
        readBestPlatformLastKnown()?.let { handleRawLocation(it) }
        val provider = when {
            hasFineLocationPermission() && lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> return
        }
        val listener = LocationListener { loc -> handleRawLocation(loc) }
        fallbackLocationListener = listener
        runCatching {
            lm.requestLocationUpdates(provider, 3000L, 1f, listener, Looper.getMainLooper())
        }.onFailure {
            fallbackLocationListener = null
        }
    }

    /**
     * When the phone’s location is switched off, the system dialog that turns it on with one tap;
     * null when location is already on or Android can’t offer that dialog.
     */
    suspend fun locationSwitchRequest(): IntentSender? {
        val priority = if (hasFineLocationPermission()) Priority.PRIORITY_HIGH_ACCURACY else Priority.PRIORITY_BALANCED_POWER_ACCURACY
        val request = LocationSettingsRequest.Builder()
            .addLocationRequest(LocationRequest.Builder(priority, 4000L).build())
            .setAlwaysShow(true)
            .build()
        return suspendCancellableCoroutine { cont ->
            runCatching {
                LocationServices.getSettingsClient(appContext).checkLocationSettings(request)
                    .addOnSuccessListener { if (cont.isActive) cont.resume(null) }
                    .addOnFailureListener { e ->
                        if (cont.isActive) cont.resume((e as? ResolvableApiException)?.resolution?.intentSender)
                    }
            }.onFailure { if (cont.isActive) cont.resume(null) }
        }
    }

    /** Starts GPS again, e.g. after location was switched on or permission was given. */
    fun restartLocationUpdates() {
        stopLocationUpdates()
        startLocationUpdates()
    }

    /** Called whenever the app leaves the screen, so GPS never drains the battery in the background. */
    fun stopLocationUpdates() {
        currentFixToken?.cancel()
        currentFixToken = null
        fallbackJob?.cancel()
        fallbackJob = null
        activeLocationCallback?.let {
            runCatching { fusedClient.removeLocationUpdates(it) }
        }
        activeLocationCallback = null
        fallbackLocationListener?.let { listener ->
            val lm = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            runCatching { lm?.removeUpdates(listener) }
        }
        fallbackLocationListener = null
    }

    private fun ageMs(location: Location): Long =
        SystemClock.elapsedRealtime() - location.elapsedRealtimeNanos / 1_000_000L

    private fun handleRawLocation(location: Location) {
        val fixElapsedMs = location.elapsedRealtimeNanos / 1_000_000L
        // The cached last location can be delivered after a newer live fix.
        if (fixElapsedMs > 0L && fixElapsedMs < _lastFixElapsedMs.value) return
        _lastFixElapsedMs.value = maxOf(_lastFixElapsedMs.value, fixElapsedMs)

        val addressIsStale = isAddressStale(location.latitude, location.longitude)
        if (addressIsStale) addressResolvedAt = null

        // Plain GPS altitude is measured from the WGS84 ellipsoid (about 60 m off in India), so use
        // height above sea level wherever Android provides it.
        val hasMsl = LocationCompat.hasMslAltitude(location)
        _detectedLocation.update { previous ->
            val current = if (addressIsStale) previous.withoutAddress() else previous
            current.copy(
                latitude = location.latitude,
                longitude = location.longitude,
                altitudeMeters = when {
                    hasMsl -> LocationCompat.getMslAltitudeMeters(location)
                    location.hasAltitude() -> location.altitude
                    else -> current.altitudeMeters
                },
                accuracyMeters = if (location.hasAccuracy()) location.accuracy else current.accuracyMeters,
                isLiveFix = true,
                hasCoordinates = true,
                hasAltitude = hasMsl || location.hasAltitude() || current.hasAltitude
            )
        }
        // A rough fix (e.g. from mobile towers) would name a street far away; wait for a better one.
        if (!location.hasAccuracy() || location.accuracy <= MAX_ADDRESS_ACCURACY_M) {
            resolveAddressIfNeeded(location.latitude, location.longitude)
        }
    }

    private fun resolveAddressIfNeeded(lat: Double, lng: Double) {
        if (geocodeJob?.isActive == true) return
        val resolvedAt = addressResolvedAt
        val moved = resolvedAt == null ||
            abs(resolvedAt.first - lat) > MOVED_DEGREES || abs(resolvedAt.second - lng) > MOVED_DEGREES
        if (!moved) return
        // Also retries while standing still, so the address appears once the network is back.
        val now = SystemClock.elapsedRealtime()
        if (lastGeocodeAttemptMs > 0L && now - lastGeocodeAttemptMs < GEOCODE_RETRY_MS) return
        lastGeocodeAttemptMs = now

        geocodeJob = repoScope.launch {
            val language = AppLanguage.code
            val resolved = withTimeoutOrNull(GEOCODE_TIMEOUT_MS) { reverseGeocode(lat, lng) } ?: return@launch
            // Only the address comes from the geocoder; a newer fix may already have set the position.
            // If the phone moved away meanwhile, the address belongs to another place: drop it and
            // look up the new position with the next fix.
            val now = _detectedLocation.value
            if (abs(now.latitude - lat) > STALE_ADDRESS_DEGREES || abs(now.longitude - lng) > STALE_ADDRESS_DEGREES) {
                lastGeocodeAttemptMs = 0L
                return@launch
            }
            addressResolvedAt = lat to lng
            addressLanguage = language
            _detectedLocation.update {
                it.copy(
                    city = resolved.city,
                    state = resolved.state,
                    country = resolved.country,
                    countryCode = resolved.countryCode,
                    fullAddress = resolved.fullAddress,
                    line1 = resolved.line1,
                    line2 = resolved.line2,
                    line3 = resolved.line3
                )
            }
        }
    }

    private fun LocationData.withoutAddress() = copy(
        city = "", state = "", country = "", countryCode = "",
        fullAddress = "", line1 = "", line2 = "", line3 = ""
    )

    private fun isAddressStale(lat: Double, lng: Double): Boolean {
        val (resolvedLat, resolvedLng) = addressResolvedAt ?: return false
        return abs(resolvedLat - lat) > STALE_ADDRESS_DEGREES ||
            abs(resolvedLng - lng) > STALE_ADDRESS_DEGREES
    }

    companion object {
        /** A fix older than this no longer says where the phone is now. */
        const val MAX_LAST_LOCATION_AGE_MS = 120_000L

        // ~45 m (more than normal GPS jitter): farther away the address no longer names the place
        // the phone is at, so it is cleared at once and looked up again.
        private const val STALE_ADDRESS_DEGREES = 0.0004

        /** Fixes less precise than this get no address until a better one arrives. */
        private const val MAX_ADDRESS_ACCURACY_M = 150f

        // ~11 m
        private const val MOVED_DEGREES = 0.0001
        private const val GEOCODE_RETRY_MS = 2_000L
        private const val GEOCODE_TIMEOUT_MS = 12_000L
    }

    // City, state and country of saved addresses in each app language, keyed by placeKey().
    private val _localizedPlaces = MutableStateFlow<Map<String, LocationData>>(emptyMap())
    val localizedPlaces: StateFlow<Map<String, LocationData>> = _localizedPlaces.asStateFlow()
    private val placeRequests = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    fun placeKey(latitude: Double, longitude: Double, language: String): String =
        String.format(Locale.US, "%.5f,%.5f,%s", latitude, longitude, language)

    /** Looks up the city, state and country of a saved address in [language], once per place. */
    fun requestLocalizedPlace(latitude: Double, longitude: Double, language: String) {
        val key = placeKey(latitude, longitude, language)
        if (key in _localizedPlaces.value || !placeRequests.add(key)) return
        repoScope.launch {
            val found = withTimeoutOrNull(GEOCODE_TIMEOUT_MS) {
                reverseGeocode(latitude, longitude, Locale.forLanguageTag(language))
            }
            if (found == null) placeRequests.remove(key) else _localizedPlaces.update { it + (key to found) }
        }
    }

    suspend fun reverseGeocode(
        latitude: Double,
        longitude: Double,
        locale: Locale = AppLanguage.addressLocale
    ): LocationData? {
        if (!Geocoder.isPresent()) return null
        return withContext(Dispatchers.IO) {
            runCatching {
                val geocoder = Geocoder(appContext, locale)
                val addresses = getFromLocationCompat(geocoder, latitude, longitude, 1)
                val addr = addresses.firstOrNull() ?: return@withContext null
                mapAddressToLocationData(addr, latitude, longitude)
            }.getOrNull()
        }
    }

    /** The address at a map position, split the way Edit Address shows it. */
    suspend fun placeAt(latitude: Double, longitude: Double): AreaSearchResult? {
        if (!Geocoder.isPresent()) return null
        return withContext(Dispatchers.IO) {
            runCatching {
                val geocoder = Geocoder(appContext, AppLanguage.addressLocale)
                getFromLocationCompat(geocoder, latitude, longitude, 1).firstOrNull()
                    ?.toSearchResult(fallbackTitle = "", latitude = latitude, longitude = longitude)
            }.getOrNull()
        }
    }

    suspend fun searchArea(query: String): List<AreaSearchResult> {
        if (query.isBlank() || !Geocoder.isPresent()) return emptyList()
        return withContext(Dispatchers.IO) {
            runCatching {
                val geocoder = Geocoder(appContext, AppLanguage.addressLocale)
                getFromLocationNameCompat(geocoder, query.trim(), 5).map { addr ->
                    addr.toSearchResult(fallbackTitle = query.trim(), latitude = addr.latitude, longitude = addr.longitude)
                }
            }.getOrDefault(emptyList())
        }
    }

    private fun Address.toSearchResult(fallbackTitle: String, latitude: Double, longitude: Double): AreaSearchResult {
        val cityName = locality ?: subAdminArea ?: ""
        val full = getAddressLine(0)
            ?: listOfNotNull(featureName, thoroughfare, subLocality, cityName, adminArea, postalCode, countryName)
                .distinct()
                .joinToString(", ")
        return AreaSearchResult(
            title = featureName?.takeIf { it.isNotBlank() } ?: locality ?: fallbackTitle,
            line1 = streetPartOf(full, cityName, adminArea.orEmpty(), postalCode.orEmpty(), countryName.orEmpty()),
            line2 = listOfNotNull(subLocality, locality).distinct().joinToString(", "),
            line3 = listOfNotNull(adminArea, postalCode, countryName).distinct().joinToString(", "),
            latitude = latitude,
            longitude = longitude,
            city = cityName,
            state = adminArea.orEmpty(),
            country = countryName.orEmpty(),
            countryCode = countryCode?.trim()?.takeIf { it.length == 2 }.orEmpty(),
            postalCode = postalCode.orEmpty()
        )
    }

    @Suppress("DEPRECATION")
    private suspend fun getFromLocationCompat(
        geocoder: Geocoder,
        lat: Double,
        lng: Double,
        maxResults: Int
    ): List<Address> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                geocoder.getFromLocation(lat, lng, maxResults, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) {
                        if (cont.isActive) cont.resume(addresses)
                    }

                    override fun onError(errorMessage: String?) {
                        if (cont.isActive) cont.resume(emptyList())
                    }
                })
            }
        } else {
            geocoder.getFromLocation(lat, lng, maxResults).orEmpty()
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun getFromLocationNameCompat(
        geocoder: Geocoder,
        query: String,
        maxResults: Int
    ): List<Address> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                geocoder.getFromLocationName(query, maxResults, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) {
                        if (cont.isActive) cont.resume(addresses)
                    }

                    override fun onError(errorMessage: String?) {
                        if (cont.isActive) cont.resume(emptyList())
                    }
                })
            }
        } else {
            geocoder.getFromLocationName(query, maxResults).orEmpty()
        }
    }

    private fun mapAddressToLocationData(addr: Address, lat: Double, lng: Double): LocationData {
        val city = addr.locality ?: addr.subAdminArea ?: addr.featureName ?: ""
        val state = addr.adminArea ?: ""
        val country = addr.countryName ?: ""
        val full = addr.getAddressLine(0)
            ?: listOfNotNull(addr.featureName, addr.thoroughfare, addr.subLocality, city, state, addr.postalCode, country)
                .distinct()
                .joinToString(", ")
        val countryCode = addr.countryCode?.trim()?.takeIf { it.length == 2 }
            ?: com.example.gpsmapcamera.data.model.inferCountryCodeFromText(country, full)
        val line1 = listOfNotNull(addr.featureName, addr.thoroughfare)
            .distinct()
            .joinToString(" ")
            .ifBlank { full.substringBefore(",") }
        val line2 = listOfNotNull(addr.subLocality, city).distinct().joinToString(", ")
        val line3 = listOfNotNull(state, addr.postalCode, country).distinct().joinToString(", ")
        return LocationData(
            latitude = lat,
            longitude = lng,
            city = city,
            state = state,
            country = country,
            countryCode = countryCode,
            fullAddress = full,
            line1 = line1,
            line2 = line2,
            line3 = line3,
            isLiveFix = true
        )
    }

    /**
     * Compass direction the back camera points at, in degrees from true north. With the phone lying
     * flat the camera looks at the ground, so the direction of the phone's top edge is used instead.
     */
    private fun cameraHeading(r: FloatArray): Float {
        var east = -r[2]
        var north = -r[5]
        if (sqrt(east * east + north * north) < 0.35f) {
            east = r[1]
            north = r[4]
        }
        val here = _detectedLocation.value
        val declination = if (here.hasCoordinates) {
            GeomagneticField(
                here.latitude.toFloat(), here.longitude.toFloat(), here.altitudeMeters.toFloat(),
                System.currentTimeMillis()
            ).declination
        } else 0f
        return ((Math.toDegrees(atan2(east.toDouble(), north.toDouble())).toFloat() + declination) % 360f + 360f) % 360f
    }

    fun observeSensors(): Flow<SensorData> = callbackFlow {
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val magSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE)

        var current = SensorData(
            hasMagnetometer = magSensor != null || rotationSensor != null,
            hasBarometer = pressureSensor != null
        )
        trySend(current)

        val rotationMatrix = FloatArray(9)
        var lastEmit = 0L

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        current = current.copy(
                            azimuthDegrees = cameraHeading(rotationMatrix),
                            rollDegrees = Math.toDegrees(
                                atan2(rotationMatrix[6].toDouble(), rotationMatrix[7].toDouble())
                            ).toFloat()
                        )
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        val x = event.values[0]
                        val y = event.values[1]
                        val z = event.values[2]
                        val magnitude = sqrt(x * x + y * y + z * z)
                        current = current.copy(magneticFieldMicroTesla = magnitude)
                    }
                    Sensor.TYPE_PRESSURE -> {
                        current = current.copy(pressureHpa = event.values[0])
                    }
                }
                val now = System.currentTimeMillis()
                if (now - lastEmit > 250L) {
                    lastEmit = now
                    trySend(current)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        rotationSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL) }
        magSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL) }
        pressureSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL) }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}
