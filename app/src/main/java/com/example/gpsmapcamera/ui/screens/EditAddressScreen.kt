package com.example.gpsmapcamera.ui.screens

import androidx.compose.ui.graphics.vector.ImageVector
import com.example.gpsmapcamera.ui.components.MediaIcons
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import com.example.gpsmapcamera.ui.components.PopupText
import com.example.gpsmapcamera.ui.theme.SuccessGreen
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.gpsmapcamera.AppContainer
import com.example.gpsmapcamera.BuildConfig
import com.example.gpsmapcamera.data.media.LocationImportExportManager
import com.example.gpsmapcamera.data.model.LocationData
import com.example.gpsmapcamera.data.model.MapStyleType
import com.example.gpsmapcamera.data.model.SavedLocation
import com.example.gpsmapcamera.ui.components.AppIcon
import com.example.gpsmapcamera.ui.components.AppIcons
import com.example.gpsmapcamera.ui.components.AppPopup
import com.example.gpsmapcamera.ui.components.MenuShape
import com.example.gpsmapcamera.ui.components.MiniMapThumbnail
import com.example.gpsmapcamera.ui.components.TileMapThumbnail
import com.example.gpsmapcamera.ui.components.PopupMenuItem
import com.example.gpsmapcamera.ui.components.PopupPoints
import com.example.gpsmapcamera.ui.localization.appStrings
import com.example.gpsmapcamera.ui.localization.LocalUiLanguage
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.localization.translateUi
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.BrandYellow
import com.example.gpsmapcamera.ui.theme.DestructiveRed
import com.example.gpsmapcamera.ui.theme.DividerLight
import com.example.gpsmapcamera.ui.theme.OnBrandYellow
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import com.example.gpsmapcamera.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun EditAddressScreen(
    container: AppContainer,
    onBackClick: () -> Unit,
    onAddLocationClick: () -> Unit,
    onEditSavedLocationClick: (Long) -> Unit
) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    val scope = rememberCoroutineScope()
    val strings = appStrings()

    val detectedLocation by container.locationAndSensors.detectedLocation.collectAsState()
    val savedLocations by container.savedLocations.locations.collectAsState(initial = emptyList())
    val activeSavedId by container.preferences.activeSavedLocationId.collectAsState(initial = null)

    var showMenu by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<SavedLocation?>(null) }
    val (inRange, outOfRange) = remember(savedLocations, detectedLocation) {
        savedLocations.partition { it.contains(detectedLocation) }
    }

    LaunchedEffect(Unit) {
        container.savedLocations.refresh()
        container.locationAndSensors.startLocationUpdates()
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val importedCount = withContext(Dispatchers.IO) { runCatching {
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: return@withContext 0
                val parsed = LocationImportExportManager.parseLocations(raw)
                if (parsed.isEmpty()) 0 else container.savedLocations.insertAll(parsed)
            }.getOrDefault(0) }
            Toast.makeText(
                context,
                if (importedCount > 0) {
                    translateUi(language, "Imported %d location(s)").replace("%d", "$importedCount")
                } else {
                    translateUi(language, "No valid locations found in file")
                },
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val exported = withContext(Dispatchers.IO) {
                runCatching {
                    val json = LocationImportExportManager.toJson(savedLocations)
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } != null
                }.getOrDefault(false)
            }
            Toast.makeText(
                context,
                translateUi(language, if (exported) "Locations exported" else "Couldn't write the file"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Scaffold(
        containerColor = SurfaceLight,
        contentWindowInsets = WindowInsets.safeDrawing,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddLocationClick,
                containerColor = BrandYellow,
                contentColor = OnBrandYellow,
                shape = CircleShape,
                modifier = Modifier.size(58.dp)
            ) {
                Icon(AppIcons.Plus, contentDescription = "Add Location", tint = OnBrandYellow, modifier = Modifier.size(26.dp))
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
            ) {
                // Top Bar matching Screenshots 14 & 18
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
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
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showHelpDialog = true }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.help, color = BrandNavy, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    }

                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(AppIcons.MoreVert, contentDescription = "More Options", tint = BrandNavy)
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            shape = MenuShape,
                            containerColor = SurfaceLight
                        ) {
                            PopupMenuItem(AppIcon.Import, strings.importLocations) {
                                showMenu = false
                                importLauncher.launch(arrayOf("application/json", "text/csv", "text/plain", "*/*"))
                            }
                            PopupMenuItem(AppIcon.Export, strings.exportLocations) {
                                showMenu = false
                                if (savedLocations.isEmpty()) {
                                    Toast.makeText(context, translateUi(language, "Save at least one location to export"), Toast.LENGTH_SHORT).show()
                                } else {
                                    exportLauncher.launch("gps_map_camera_locations.json")
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = DividerLight, thickness = 0.8.dp)

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Detected address card
                    item {
                        DetectedAddressCard(
                            location = detectedLocation,
                            selected = savedLocations.none { it.id == activeSavedId },
                            titleLabel = strings.detectedAddress,
                            onClick = {
                                scope.launch { container.preferences.setActiveSavedLocationId(null) }
                            }
                        )
                    }

                    item {
                        HorizontalDivider(color = DividerLight, thickness = 0.8.dp)
                        Spacer(Modifier.height(18.dp))
                        Text(
                            text = strings.savedAddresses,
                            color = AddressTitleColor,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (savedLocations.isEmpty()) {
                        item {
                            EmptySavedAddressesHint(
                                part1 = strings.emptySavedAddressesPart1,
                                part2 = strings.emptySavedAddressesPart2
                            )
                        }
                    } else {
                        // Grouped by whether the phone is inside the address's range; any of them can be selected.
                        if (inRange.isNotEmpty()) item { RangeHeading(tr("In Range"), SuccessGreen) }
                        items(inRange, key = { it.id }) { loc ->
                            SavedAddressItemCard(
                                location = loc,
                                selected = activeSavedId == loc.id,
                                enabled = true,
                                onSelect = {
                                    scope.launch { container.preferences.setActiveSavedLocationId(loc.id) }
                                },
                                onEdit = { onEditSavedLocationClick(loc.id) },
                                onDelete = { pendingDelete = loc }
                            )
                        }
                        if (outOfRange.isNotEmpty()) {
                            item { RangeHeading(tr("Out of Range"), DestructiveRed) }
                            items(outOfRange, key = { it.id }) { loc ->
                                SavedAddressItemCard(
                                    location = loc,
                                    selected = activeSavedId == loc.id,
                                    enabled = true,
                                    onSelect = {
                                        scope.launch { container.preferences.setActiveSavedLocationId(loc.id) }
                                    },
                                    onEdit = { onEditSavedLocationClick(loc.id) },
                                    onDelete = { pendingDelete = loc }
                                )
                            }
                        }
                    }

                    item { Spacer(Modifier.height(72.dp)) }
                }
            }
        }
    }

    if (showHelpDialog) {
        AppPopup(
            icon = AppIcon.EditAddress,
            title = tr("How Edit Address Works"),
            onDismiss = { showHelpDialog = false },
            primaryText = tr("Got it"),
            onPrimary = { showHelpDialog = false },
            secondaryText = null
        ) {
            PopupPoints(
                AppIcon.EditAddress,
                "• " + tr("Detected address automatically uses your device GPS.") + "\n" +
                    "• " + tr("Tap (+), move the map to the place, give it a name, set its range and edit the address shown on photos.") + "\n" +
                    "• " + tr("Select a saved address to show it on your photos; select Detected address to use your GPS again.") + "\n" +
                    "• " + tr("City, state and country come from the map and can't be changed.") + "\n" +
                    "• " + tr("Swipe a saved address to the left to edit it, or to the right to delete it.") + "\n" +
                    "• " + tr("Use the top-right menu (⋮) to Import or Export saved locations as JSON/CSV.")
            )
        }
    }

    pendingDelete?.let { loc ->
        AppPopup(
            icon = AppIcon.Warning,
            title = tr("Delete this address?"),
            onDismiss = { pendingDelete = null },
            primaryText = tr("Delete"),
            onPrimary = {
                pendingDelete = null
                scope.launch {
                    if (activeSavedId == loc.id) container.preferences.setActiveSavedLocationId(null)
                    container.savedLocations.delete(loc.id)
                }
            }
        ) {
            PopupText(loc.title.ifBlank { loc.shortAddress })
        }
    }
}

private val AddressTitleColor = Color(0xFF2F2F33)
private val AddressTextColor = Color(0xFF45454B)
private val AddressThumbnailSize = Modifier.size(76.dp)

private fun addressLatLong(latitude: Double, longitude: Double): String =
    String.format(java.util.Locale.US, "Lat %.4f Long %.4f", latitude, longitude)

@Composable
private fun AddressLine(text: String, maxLines: Int) {
    Text(
        text = text,
        color = AddressTextColor,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun RangeHeading(text: String, dot: Color) {
    Row(
        modifier = Modifier.padding(start = 14.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(11.dp).clip(CircleShape).background(dot))
        Spacer(Modifier.width(9.dp))
        Text(text, color = AddressTitleColor, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun DetectedAddressCard(
    location: LocationData,
    selected: Boolean,
    titleLabel: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AddressMapThumbnail(
            location = location,
            mapStyle = MapStyleType.NORMAL,
            modifier = AddressThumbnailSize
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(titleLabel, color = AddressTitleColor, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Spacer(Modifier.height(2.dp))
            AddressLine(tr(location.headerTitle), maxLines = 1)
            if (location.fullAddress.isNotBlank()) AddressLine(location.fullAddress, maxLines = 2)
            AddressLine(
                if (location.hasCoordinates) addressLatLong(location.latitude, location.longitude) else tr(location.shortLatLong()),
                maxLines = 1
            )
        }
        if (selected) {
            Spacer(Modifier.width(8.dp))
            // Next to the title, as in the reference app; the map stays centred on the text.
            Box(Modifier.align(Alignment.Top).padding(top = 2.dp)) { SelectionIndicator(selected = true) }
        }
    }
}

@Composable
private fun AddressMapThumbnail(location: LocationData, mapStyle: MapStyleType, modifier: Modifier, showRange: Boolean = false) {
    // A real map from the map tiles; the Google picture needs the Maps Static API, which the key may not have.
    when {
        location.hasCoordinates -> TileMapThumbnail(location.latitude, location.longitude, mapStyle, modifier, showRangeCircle = showRange)
        BuildConfig.MAPS_API_KEY.isNotBlank() -> MiniMapThumbnail(mapStyle, modifier, showGoogleLabel = true, location = location)
        else -> MiniMapThumbnail(mapStyle, modifier)
    }
}

/**
 * A saved address. Swiping it to the left shows Edit, to the right Delete (as in the reference app);
 * letting go past the button runs it.
 */
@Composable
private fun SavedAddressItemCard(
    location: SavedLocation,
    selected: Boolean,
    enabled: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val actionWidth = with(density) { 96.dp.toPx() }
    val offset = remember { Animatable(0f) }
    val contentAlpha = if (enabled) 1f else 0.45f
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(12.dp))
    ) {
        // Behind the card: Delete on the left, Edit on the right.
        Row(Modifier.matchParentSize()) {
            SwipeAction(MediaIcons.Delete, tr("Delete"), DestructiveRed, visible = offset.value > 0f) {
                scope.launch { offset.animateTo(0f) }
                onDelete()
            }
            Spacer(Modifier.weight(1f))
            SwipeAction(MediaIcons.Edit, tr("Edit"), BrandYellow, visible = offset.value < 0f) {
                scope.launch { offset.animateTo(0f) }
                onEdit()
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = offset.value }
                .background(SurfaceLight)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        scope.launch { offset.snapTo((offset.value + delta).coerceIn(-actionWidth * 1.6f, actionWidth * 1.6f)) }
                    },
                    onDragStopped = {
                        val value = offset.value
                        when {
                            value > actionWidth * 1.3f -> { offset.animateTo(0f); onDelete() }
                            value < -actionWidth * 1.3f -> { offset.animateTo(0f); onEdit() }
                            value > actionWidth * 0.5f -> offset.animateTo(actionWidth)
                            value < -actionWidth * 0.5f -> offset.animateTo(-actionWidth)
                            else -> offset.animateTo(0f)
                        }
                    }
                )
                .clickable {
                    if (offset.value != 0f) scope.launch { offset.animateTo(0f) } else onSelect()
                }
                .padding(vertical = 6.dp, horizontal = 2.dp),
            // Map centred on the text, as in the reference app.
            verticalAlignment = Alignment.CenterVertically
        ) {
            AddressMapThumbnail(
                location = remember(location) { location.toLocationData() },
                mapStyle = MapStyleType.NORMAL,
                modifier = AddressThumbnailSize.graphicsLayer { alpha = contentAlpha },
                showRange = true
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f).graphicsLayer { alpha = contentAlpha }) {
                Text(
                    text = location.title.ifBlank { location.shortAddress.ifBlank { tr("Saved Location") } },
                    color = AddressTitleColor,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                if (location.shortAddress.isNotBlank()) AddressLine(tr(location.shortAddress), maxLines = 1)
                if (location.addressText.isNotBlank()) AddressLine(location.addressText, maxLines = 2)
                AddressLine(addressLatLong(location.latitude, location.longitude), maxLines = 1)
                AddressLine(tr("%d Meter").replace("%d", location.radiusMeters.toString()), maxLines = 1)
            }
            // Only the selected address shows a mark, next to its name, as in the reference app.
            if (enabled && selected) {
                Spacer(Modifier.width(8.dp))
                Box(Modifier.align(Alignment.Top).padding(top = 2.dp)) { SelectionIndicator(selected = true) }
            }
        }
    }
}

@Composable
private fun SwipeAction(icon: ImageVector, label: String, accent: Color, visible: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(96.dp)
            .fillMaxHeight()
            .padding(4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (visible) accent.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(enabled = visible, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (visible) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = if (accent == BrandYellow) OnBrandYellow else Color.White, modifier = Modifier.size(20.dp))
                }
                Text(label, color = if (accent == BrandYellow) BrandNavy else accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SelectionIndicator(selected: Boolean) {
    if (selected) {
        SelectedYellowCheckBadge()
    } else {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .border(1.8.dp, Color(0xFFCBD5E1), CircleShape)
        )
    }
}

@Composable
private fun EmptySavedAddressesHint(part1: String, part2: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(part1, color = TextSecondary, fontSize = 15.5.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(BrandYellow),
                contentAlignment = Alignment.Center
            ) {
                Icon(AppIcons.Plus, contentDescription = null, tint = OnBrandYellow, modifier = Modifier.size(14.dp))
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = part2.substringBefore('\n'),
                color = TextSecondary,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f, fill = false)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = part2.substringAfter('\n', ""),
            color = TextSecondary,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}
