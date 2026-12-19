package com.example.gpsmapcamera.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Canvas
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.gpsmapcamera.AppContainer
import com.example.gpsmapcamera.BuildConfig
import com.example.gpsmapcamera.data.location.AreaSearchResult
import com.example.gpsmapcamera.data.model.MapStyleType
import com.example.gpsmapcamera.data.model.SavedLocation
import com.example.gpsmapcamera.ui.components.AppIcon
import com.example.gpsmapcamera.ui.components.AppIcons
import com.example.gpsmapcamera.ui.components.MapTypeBottomSheet
import com.example.gpsmapcamera.ui.components.MenuShape
import com.example.gpsmapcamera.ui.components.PopupButton
import com.example.gpsmapcamera.ui.components.PopupButtonStyle
import com.example.gpsmapcamera.ui.components.PopupHeader
import com.example.gpsmapcamera.ui.components.PopupText
import com.example.gpsmapcamera.ui.components.SheetShape
import com.example.gpsmapcamera.ui.components.TileMap
import com.example.gpsmapcamera.ui.components.TileMapThumbnail
import com.example.gpsmapcamera.ui.localization.appStrings
import com.example.gpsmapcamera.ui.localization.LocalUiLanguage
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.localization.translateUi
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.BrandYellow
import com.example.gpsmapcamera.ui.theme.DividerLight
import com.example.gpsmapcamera.ui.theme.GeofenceFill
import com.example.gpsmapcamera.ui.theme.GeofenceGreen
import com.example.gpsmapcamera.ui.theme.OnBrandYellow
import com.example.gpsmapcamera.ui.theme.LinkBlue
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import com.example.gpsmapcamera.ui.theme.TextSecondary
import com.example.gpsmapcamera.ui.theme.WarningAmber
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import java.util.Locale
import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt
import com.example.gpsmapcamera.data.location.streetPartOf
import com.example.gpsmapcamera.ui.theme.BrandNavySecondary
import com.example.gpsmapcamera.ui.components.MediaIcons
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.material3.Slider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditLocationScreen(
    container: AppContainer,
    locationId: Long?,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    val scope = rememberCoroutineScope()
    val strings = appStrings()
    val detected by container.locationAndSensors.detectedLocation.collectAsState()
    val clipboard = LocalClipboardManager.current

    var loaded by remember { mutableStateOf(false) }
    var initialSnapshot by remember { mutableStateOf("") }

    var title by rememberSaveable { mutableStateOf("") }
    var hasPosition by rememberSaveable { mutableStateOf(false) }
    var latitude by rememberSaveable { mutableDoubleStateOf(detected.latitude) }
    var longitude by rememberSaveable { mutableDoubleStateOf(detected.longitude) }
    var radiusMeters by rememberSaveable { mutableIntStateOf(SavedLocation.DEFAULT_RADIUS_METERS) }
    // The editable address; city, state, country and PIN always follow the map position.
    var address by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("") }
    var state by rememberSaveable { mutableStateOf("") }
    var country by rememberSaveable { mutableStateOf("") }
    var countryCode by rememberSaveable { mutableStateOf("") }
    var postalCode by rememberSaveable { mutableStateOf("") }
    var mapStyle by rememberSaveable { mutableStateOf(MapStyleType.SATELLITE) }

    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<AreaSearchResult>>(emptyList()) }
    var lookupJob by remember { mutableStateOf<Job?>(null) }
    var searchJob by remember { mutableStateOf<Job?>(null) }
    var isMapExpanded by remember { mutableStateOf(false) }
    var showUnsavedSheet by remember { mutableStateOf(false) }
    var showMapTypeSheet by remember { mutableStateOf(false) }

    fun buildSnapshot() = "$title|$latitude|$longitude|$radiusMeters|$address|$city|$state|$country|${mapStyle.name}"

    fun applyPlace(place: AreaSearchResult, keepAddress: Boolean = false) {
        if (!keepAddress) address = place.line1
        city = place.city
        state = place.state
        country = place.country
        countryCode = place.countryCode
        postalCode = place.postalCode
    }

    LaunchedEffect(locationId) {
        if (!loaded) {
            val existing = if (locationId != null && locationId > 0L) {
                container.savedLocations.getById(locationId)
            } else null

            if (existing != null) {
                title = existing.title
                latitude = existing.latitude
                longitude = existing.longitude
                hasPosition = true
                radiusMeters = existing.radiusMeters.coerceIn(SavedLocation.MIN_RADIUS_METERS, SavedLocation.MAX_RADIUS_METERS)
                address = existing.addressText
                city = existing.shownCity
                state = existing.shownState
                country = existing.shownCountry
                countryCode = existing.countryCode
                postalCode = existing.postalCode
                mapStyle = existing.mapType
            } else {
                latitude = detected.latitude
                longitude = detected.longitude
                hasPosition = detected.hasCoordinates
                address = streetPartOf(detected.fullAddress, detected.city, detected.state, "", detected.country)
                city = detected.city
                state = detected.state
                country = detected.country
                countryCode = detected.countryCode
            }
            initialSnapshot = buildSnapshot()
            loaded = true
            // Fill in what the map knows about the spot; an address saved by an earlier version
            // keeps its text but loses the city, state and country it repeated.
            if (hasPosition) {
                container.locationAndSensors.placeAt(latitude, longitude)?.let { place ->
                    if (existing != null && existing.city.isBlank()) {
                        applyPlace(place, keepAddress = true)
                        address = streetPartOf(address, place.city, place.state, place.postalCode, place.country)
                    } else if (existing == null) {
                        applyPlace(place)
                    } else {
                        postalCode = postalCode.ifBlank { place.postalCode }
                    }
                    initialSnapshot = buildSnapshot()
                }
            }
        }
    }

    val hasUnsavedChanges = loaded && buildSnapshot() != initialSnapshot

    fun handleBackAttempt() {
        if (hasUnsavedChanges) {
            showUnsavedSheet = true
        } else {
            onNavigateBack()
        }
    }

    BackHandler(enabled = !showUnsavedSheet) {
        handleBackAttempt()
    }
    // Declared later, so it wins: Back first leaves the full screen map.
    BackHandler(enabled = isMapExpanded && !showUnsavedSheet) { isMapExpanded = false }

    val canSave = title.isNotBlank() && hasPosition

    fun saveAndExit() {
        if (!hasPosition) {
            Toast.makeText(context, translateUi(language, "Getting your GPS location…"), Toast.LENGTH_SHORT).show()
            return
        }
        if (title.isBlank()) {
            Toast.makeText(context, translateUi(language, "Enter an address name"), Toast.LENGTH_SHORT).show()
            return
        }
        scope.launch {
            val savedId = container.savedLocations.upsert(
                SavedLocation(
                    id = locationId?.takeIf { it > 0L } ?: 0L,
                    title = title.trim(),
                    latitude = latitude,
                    longitude = longitude,
                    radiusMeters = radiusMeters,
                    line1 = address.trim(),
                    mapType = mapStyle,
                    city = city,
                    state = state,
                    country = country,
                    countryCode = countryCode,
                    postalCode = postalCode
                )
            )
            if (savedId > 0L) container.preferences.setActiveSavedLocationId(savedId)
            Toast.makeText(context, translateUi(language, "Location saved"), Toast.LENGTH_SHORT).show()
            onNavigateBack()
        }
    }

    fun updateCoordinatesAndGeocode(newLat: Double, newLng: Double) {
        latitude = newLat.coerceIn(-85.0, 85.0)
        longitude = newLng.coerceIn(-180.0, 180.0)
        hasPosition = true
        // Only the newest position counts: while dragging, older lookups can finish later.
        lookupJob?.cancel()
        lookupJob = scope.launch {
            delay(350L)
            container.locationAndSensors.placeAt(latitude, longitude)?.let { applyPlace(it) }
        }
    }

    // A new address opened before the first GPS fix starts at the phone once it knows where it is.
    LaunchedEffect(loaded, detected.hasCoordinates) {
        if (loaded && !hasPosition && detected.hasCoordinates) updateCoordinatesAndGeocode(detected.latitude, detected.longitude)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .safeDrawingPadding()
            .imePadding()
    ) {
        val isWideLandscape = maxWidth > maxHeight && maxWidth >= 680.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar matching Screenshot 15
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = ::handleBackAttempt) {
                    Icon(AppIcons.BackArrow, contentDescription = "Back", tint = BrandNavy)
                }
                Text(
                    text = strings.editAddressTitle,
                    color = BrandNavy,
                    fontSize = 19.sp,
                    lineHeight = 1.35.em,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = DividerLight, thickness = 0.8.dp)

            val mapSection: @Composable (Modifier) -> Unit = { mapMod ->
                Box(modifier = mapMod) {
                    InteractiveLocationMap(
                        latitude = latitude,
                        longitude = longitude,
                        radiusMeters = radiusMeters,
                        mapStyle = mapStyle,
                        onPositionSelected = { newLat, newLng ->
                            updateCoordinatesAndGeocode(newLat, newLng)
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Floating Search Bar
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Surface(
                            color = SurfaceLight.copy(alpha = 0.94f),
                            shape = RoundedCornerShape(12.dp),
                            shadowElevation = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("📍", fontSize = 17.sp)
                                Spacer(Modifier.width(10.dp))
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { q ->
                                        searchQuery = q
                                        searchJob?.cancel()
                                        if (q.length >= 3) {
                                            searchJob = scope.launch {
                                                delay(400L)
                                                searchResults = container.locationAndSensors.searchArea(q)
                                            }
                                        } else {
                                            searchResults = emptyList()
                                        }
                                    },
                                    singleLine = true,
                                    textStyle = TextStyle(color = FormValueColor, fontSize = 15.sp),
                                    decorationBox = { inner ->
                                        if (searchQuery.isEmpty()) {
                                            Text(strings.searchForArea, color = TextSecondary, fontSize = 15.sp)
                                        }
                                        inner()
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                if (searchQuery.isNotBlank()) {
                                    Text(
                                        text = tr("Search"),
                                        color = OnBrandYellow,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(BrandYellow)
                                            .clickable {
                                                searchJob?.cancel()
                                                searchJob = scope.launch {
                                                    searchResults = container.locationAndSensors.searchArea(searchQuery)
                                                    if (searchResults.isEmpty()) {
                                                        Toast.makeText(context, translateUi(language, "No places found. Check your internet connection."), Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        if (searchResults.isEmpty()) {
                            Text(
                                text = "☝ " + tr("Move the map to adjust location"),
                                color = Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(top = 8.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(BrandNavySecondary.copy(alpha = 0.9f))
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                        if (searchResults.isNotEmpty()) {
                            Surface(
                                color = SurfaceLight,
                                shape = RoundedCornerShape(10.dp),
                                shadowElevation = 6.dp,
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                            ) {
                                Column {
                                    searchResults.forEach { res ->
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    searchQuery = res.title
                                                    searchResults = emptyList()
                                                    lookupJob?.cancel()
                                                    latitude = res.latitude
                                                    longitude = res.longitude
                                                    hasPosition = true
                                                    applyPlace(res)
                                                }
                                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                        ) {
                                            Text(res.title, color = BrandNavy, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                            Text(
                                                listOf(res.line1, res.line2, res.line3).filter { it.isNotBlank() }.joinToString(", "),
                                                color = TextSecondary,
                                                fontSize = 12.sp
                                            )
                                        }
                                        HorizontalDivider(color = DividerLight)
                                    }
                                }
                            }
                        }
                    }

                    // Floating Bottom-Left Expand Button
                    Surface(
                        color = SurfaceLight.copy(alpha = 0.92f),
                        shape = CircleShape,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 14.dp, bottom = 18.dp)
                            .size(40.dp)
                            .clickable { isMapExpanded = !isMapExpanded }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(if (isMapExpanded) MediaIcons.FullscreenExit else AppIcons.FullscreenCorners, contentDescription = "Expand Map", tint = BrandNavy, modifier = Modifier.size(20.dp))
                        }
                    }

                    // Floating Bottom-Right Layers + My Location Buttons
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 14.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = SurfaceLight.copy(alpha = 0.92f),
                            shape = CircleShape,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .size(40.dp)
                                .clickable { showMapTypeSheet = true }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(AppIcons.Layers, contentDescription = "Switch Map Type", tint = BrandNavy, modifier = Modifier.size(20.dp))
                            }
                        }

                        Surface(
                            color = SurfaceLight.copy(alpha = 0.92f),
                            shape = CircleShape,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .size(40.dp)
                                .clickable {
                                    if (detected.hasCoordinates) {
                                        updateCoordinatesAndGeocode(detected.latitude, detected.longitude)
                                    } else {
                                        container.locationAndSensors.startLocationUpdates()
                                        Toast.makeText(context, translateUi(language, "Getting your GPS location…"), Toast.LENGTH_SHORT).show()
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(AppIcons.MyLocation, contentDescription = "Current Location", tint = BrandNavy, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }

            val formSection: @Composable (Modifier) -> Unit = { formMod ->
                Column(
                    modifier = formMod
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Column {
                        UnderlineField(
                            label = strings.addressNameLabel,
                            value = title,
                            placeholder = tr("e.g. Client – John Smith"),
                            onValueChange = { title = it }
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(tr("Shown first in the address on your photos."), color = TextSecondary, fontSize = 13.sp)
                    }

                    Text(tr("Address shown on photos"), color = FormHeadingColor, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    UnderlineField(
                        label = tr("Address"),
                        value = address,
                        onValueChange = { address = it },
                        mutedLabel = true,
                        singleLine = false
                    )
                    // Read-only: the short address always matches the map, so a photo can't claim another city.
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        UnderlineField(label = tr("City"), value = city, onValueChange = {}, mutedLabel = true, readOnly = true, modifier = Modifier.weight(1f))
                        UnderlineField(label = tr("State"), value = state, onValueChange = {}, mutedLabel = true, readOnly = true, modifier = Modifier.weight(1f))
                    }
                    UnderlineField(label = tr("Country"), value = country, onValueChange = {}, mutedLabel = true, readOnly = true)

                    Text(tr("Map coordinates"), color = FormHeadingColor, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    val coordinates = if (hasPosition) String.format(Locale.US, "%.6f, %.6f", latitude, longitude) else tr("Waiting for GPS…")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(coordinates, color = TextSecondary, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        IconButton(
                            enabled = hasPosition,
                            onClick = {
                                clipboard.setText(AnnotatedString(String.format(Locale.US, "%.6f, %.6f", latitude, longitude)))
                                Toast.makeText(context, translateUi(language, "Copied"), Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(MediaIcons.Copy, contentDescription = tr("Copy"), tint = BrandNavy, modifier = Modifier.size(22.dp))
                        }
                    }
                    HorizontalDivider(color = DividerLight, thickness = 0.9.dp)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(tr("Address radius"), color = FormHeadingColor, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text("$radiusMeters m", color = FormHeadingColor, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Column {
                        Slider(
                            value = radiusMeters.toFloat(),
                            onValueChange = { radiusMeters = (it / 25f).roundToInt() * 25 },
                            valueRange = SavedLocation.MIN_RADIUS_METERS.toFloat()..SavedLocation.MAX_RADIUS_METERS.toFloat(),
                            // Round yellow knob on a thin track, as in the reference app.
                            thumb = {
                                Box(
                                    Modifier
                                        .size(26.dp)
                                        .shadow(3.dp, CircleShape)
                                        .background(BrandYellow, CircleShape)
                                )
                            },
                            track = { state ->
                                val span = state.valueRange.endInclusive - state.valueRange.start
                                val fraction = if (span > 0f) ((state.value - state.valueRange.start) / span).coerceIn(0f, 1f) else 0f
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color(0xFFE3E6EB))
                                ) {
                                    Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(BrandYellow))
                                }
                            }
                        )
                        RadiusScale(Modifier.fillMaxWidth().padding(horizontal = 10.dp).height(12.dp))
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth()) {
                            Text("${SavedLocation.MIN_RADIUS_METERS} m", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Text("${SavedLocation.MAX_RADIUS_METERS} m", color = TextSecondary, fontSize = 13.sp)
                        }
                    }

                    PopupButton(
                        text = tr("Save Address"),
                        onClick = ::saveAndExit,
                        enabled = canSave,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(10.dp))
                }
            }

            if (isMapExpanded) {
                // Full screen map, as in the reference app; the same button brings the form back.
                mapSection(Modifier.weight(1f).fillMaxWidth())
            } else if (isWideLandscape) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    mapSection(Modifier.weight(1.1f).fillMaxHeight())
                    formSection(Modifier.weight(0.9f).fillMaxHeight())
                }
            } else {
                // Never take more than half of a short screen, so the form stays reachable.
                val mapHeight = minOf(240.dp, this@BoxWithConstraints.maxHeight * 0.45f)
                mapSection(Modifier.fillMaxWidth().height(mapHeight))
                formSection(Modifier.weight(1f).fillMaxWidth().widthIn(max = 600.dp).align(Alignment.CenterHorizontally))
            }
        }
    }

    if (showMapTypeSheet) {
        MapTypeBottomSheet(
            latitude = latitude,
            longitude = longitude,
            selectedStyle = mapStyle,
            onSelect = { style ->
                mapStyle = style
                showMapTypeSheet = false
            },
            onDismiss = { showMapTypeSheet = false }
        )
    }

    // Unsaved Changes Modal Bottom Sheet matching Screenshot 15
    if (showUnsavedSheet) {
        ModalBottomSheet(
            onDismissRequest = { showUnsavedSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceLight,
            shape = SheetShape
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PopupHeader(
                    icon = AppIcon.Warning,
                    title = strings.unsavedChangesTitle,
                    modifier = Modifier.clip(RoundedCornerShape(20.dp))
                )
                PopupText(strings.unsavedChangesBody, Modifier.padding(horizontal = 4.dp, vertical = 4.dp))
                PopupButton(
                    text = strings.saveAndExit,
                    onClick = {
                        showUnsavedSheet = false
                        saveAndExit()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                PopupButton(
                    text = strings.discardChanges,
                    onClick = {
                        showUnsavedSheet = false
                        onNavigateBack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    style = PopupButtonStyle.DESTRUCTIVE
                )
                PopupButton(
                    text = strings.keepEditing,
                    onClick = { showUnsavedSheet = false },
                    modifier = Modifier.fillMaxWidth(),
                    style = PopupButtonStyle.SECONDARY
                )
            }
        }
    }
}

@Composable
private fun InteractiveLocationMap(
    latitude: Double,
    longitude: Double,
    radiusMeters: Int,
    mapStyle: MapStyleType,
    onPositionSelected: (Double, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val hasApiKey = BuildConfig.MAPS_API_KEY.isNotBlank()
    if (hasApiKey) {
        val target = LatLng(latitude, longitude)
        val cameraPositionState = rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(target, 16f)
        }
        val markerState = remember { MarkerState(position = target) }
        LaunchedEffect(latitude, longitude) {
            markerState.position = target
            cameraPositionState.animate(CameraUpdateFactory.newLatLng(target))
        }
        val googleMapType = when (mapStyle) {
            MapStyleType.NORMAL -> MapType.NORMAL
            MapStyleType.SATELLITE -> MapType.SATELLITE
            MapStyleType.TERRAIN -> MapType.TERRAIN
            MapStyleType.HYBRID -> MapType.HYBRID
        }
        GoogleMap(
            modifier = modifier,
            cameraPositionState = cameraPositionState,
            properties = MapProperties(mapType = googleMapType),
            uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = false),
            onMapClick = { latLng -> onPositionSelected(latLng.latitude, latLng.longitude) }
        ) {
            Marker(state = markerState)
            Circle(
                center = target,
                radius = radiusMeters.toDouble(),
                fillColor = GeofenceFill,
                strokeColor = GeofenceGreen,
                strokeWidth = 4f
            )
        }
    } else {
        TileMap(latitude, longitude, radiusMeters, mapStyle, onPositionSelected, modifier)
    }
}

private val FormHeadingColor = Color(0xFF2F2F33)
private val FormValueColor = Color(0xFF26262B)

/** Marks under the radius slider: a bar at both ends and in the middle, dots in between. */
@Composable
private fun RadiusScale(modifier: Modifier) {
    Canvas(modifier) {
        val steps = 20
        val color = Color(0xFFB8BEC8)
        for (i in 0..steps) {
            val x = size.width * i / steps
            if (i % 10 == 0) {
                drawLine(color, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.5.dp.toPx())
            } else {
                drawCircle(color, radius = 1.6.dp.toPx(), center = Offset(x, size.height / 2))
            }
        }
    }
}

@Composable
private fun UnderlineField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    mutedLabel: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    readOnly: Boolean = false,
    singleLine: Boolean = true
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = if (mutedLabel) TextSecondary else FormHeadingColor,
            fontSize = if (mutedLabel) 13.5.sp else 16.sp,
            fontWeight = if (mutedLabel) FontWeight.Normal else FontWeight.SemiBold
        )
        Spacer(Modifier.height(if (mutedLabel) 6.dp else 10.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            maxLines = if (singleLine) 1 else 3,
            readOnly = readOnly,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = TextStyle(
                color = if (readOnly) TextSecondary else FormValueColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal
            ),
            decorationBox = { inner ->
                if (value.isEmpty() && placeholder != null) {
                    Text(placeholder, color = TextSecondary.copy(alpha = 0.8f), fontSize = 15.sp)
                }
                inner()
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = DividerLight, thickness = 0.9.dp)
    }
}
