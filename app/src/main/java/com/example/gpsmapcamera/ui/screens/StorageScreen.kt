package com.example.gpsmapcamera.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import coil.compose.AsyncImage
import com.example.gpsmapcamera.AppContainer
import com.example.gpsmapcamera.data.model.CameraSettingsState
import com.example.gpsmapcamera.data.model.CapturedMediaItem
import com.example.gpsmapcamera.data.model.DEFAULT_SUBFOLDER
import com.example.gpsmapcamera.data.model.GallerySort
import com.example.gpsmapcamera.data.model.GallerySortKey
import com.example.gpsmapcamera.data.model.sortedFor
import com.example.gpsmapcamera.ui.components.AnimatedLogoLoader
import com.example.gpsmapcamera.ui.components.AppIcon
import com.example.gpsmapcamera.ui.components.AppIcons
import com.example.gpsmapcamera.ui.components.AppPopup
import com.example.gpsmapcamera.ui.components.MediaAccessBanner
import com.example.gpsmapcamera.ui.components.MediaIcons
import com.example.gpsmapcamera.ui.components.PopupText
import com.example.gpsmapcamera.ui.components.PopupTextField
import com.example.gpsmapcamera.ui.components.hasMediaReadAccess
import com.example.gpsmapcamera.ui.components.rememberMediaAccessRequest
import com.example.gpsmapcamera.ui.localization.LocalUiLanguage
import com.example.gpsmapcamera.ui.localization.appStrings
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.localization.translateUi
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.BrandYellow
import com.example.gpsmapcamera.ui.theme.DestructiveRed
import com.example.gpsmapcamera.ui.theme.DividerLight
import com.example.gpsmapcamera.ui.theme.OnBrandYellow
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import com.example.gpsmapcamera.ui.theme.SurfaceSubtle
import com.example.gpsmapcamera.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

/** My Files: where photos are saved automatically. */
@Composable
fun StorageScreen(
    container: AppContainer,
    onBackClick: () -> Unit,
    onOpenPhoneStorage: () -> Unit
) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    val strings = appStrings()
    val settings by container.preferences.cameraSettings.collectAsState(initial = CameraSettingsState())
    val storageFolder by container.preferences.storageFolderName.collectAsState(initial = "GPS Map Camera")
    var showDriveDialog by remember { mutableStateOf(false) }

    ScreenColumn {
        TopBar(strings.myFilesTitle, onBackClick)
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(tr("Auto-save photos to"), color = BrandNavy, fontSize = 19.sp, lineHeight = 1.35.em, fontWeight = FontWeight.Bold)
            HorizontalDivider(color = DividerLight)

            StorageCard(
                icon = { FolderBadge(Modifier.size(38.dp)) },
                title = tr("Phone Storage"),
                subtitle = "${tr("Device Storage")} -> DCIM -> $storageFolder",
                // Photos have to be saved somewhere: phone storage stays on while Drive isn't connected.
                checked = true,
                onCheckedChange = {
                    Toast.makeText(
                        context,
                        translateUi(language, "Phone storage stays on while Google Drive isn't connected."),
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onClick = onOpenPhoneStorage
            )
            StorageCard(
                icon = { GoogleDriveTriangleIcon(Modifier.size(38.dp)) },
                title = "Google Drive",
                subtitle = tr("Not Connected"),
                checked = false,
                onCheckedChange = { showDriveDialog = true },
                onClick = { showDriveDialog = true }
            )
        }
    }

    if (showDriveDialog) {
        AppPopup(
            icon = AppIcon.Cloud,
            title = tr("Google Drive Backup"),
            onDismiss = { showDriveDialog = false },
            secondaryText = tr("Close")
        ) {
            PopupText(tr("Google Drive backup isn't available yet. Your photos are saved in phone storage, and you can send any photo to Drive with Share."))
        }
    }

    // Earlier versions could mark Drive as connected without uploading anything.
    LaunchedEffect(settings.googleDriveConnected) {
        if (settings.googleDriveConnected) {
            container.preferences.updateCameraSettings { it.copy(googleDriveConnected = false, saveToPhoneStorage = true) }
        }
    }
}

@Composable
private fun StorageCard(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    Surface(
        color = SurfaceLight,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DividerLight, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = BrandNavy, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, color = TextSecondary, fontSize = 13.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(
                imageVector = AppIcons.ChevronDown,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(18.dp).rotate(-90f)
            )
            Spacer(Modifier.width(10.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = BrandYellow.copy(alpha = 0.55f),
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color(0xFF7B8190)
                )
            )
        }
    }
}

/** The folders in the storage folder; the chosen one gets new photos and videos. */
@Composable
fun PhoneStorageScreen(
    container: AppContainer,
    onBackClick: () -> Unit,
    onOpenFolder: (String) -> Unit
) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    val scope = rememberCoroutineScope()
    val storageFolder by container.preferences.storageFolderName.collectAsState(initial = "GPS Map Camera")
    val folders by container.preferences.subfolders.collectAsState(initial = emptyList())
    val selected by container.preferences.saveSubfolder.collectAsState(initial = DEFAULT_SUBFOLDER)
    var counts by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var hasAccess by remember { mutableStateOf(hasMediaReadAccess(context)) }
    var reload by remember { mutableIntStateOf(0) }
    var showAddFolder by remember { mutableStateOf(false) }
    var showRename by remember { mutableStateOf(false) }
    val requestAccess = rememberMediaAccessRequest { granted -> hasAccess = granted; reload++ }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasAccess = hasMediaReadAccess(context)
        reload++
    }
    LaunchedEffect(storageFolder, reload) {
        counts = container.mediaStorage.queryCapturedMedia(storageFolder)
            .filter { !it.isReportPdf }
            .groupingBy { it.folder }
            .eachCount()
    }

    Box(Modifier.fillMaxSize().background(SurfaceLight).safeDrawingPadding()) {
        Column(Modifier.fillMaxSize()) {
            TopBar(tr("Phone Storage"), onBackClick) {
                TextButton(onClick = { showRename = true }) {
                    Text(tr("Rename"), color = BrandNavy, fontWeight = FontWeight.SemiBold)
                }
            }
            Text(
                text = "${tr("Device Storage")} -> DCIM -> $storageFolder",
                color = BrandNavy,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
            )
            HorizontalDivider(color = DividerLight)
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 96.dp)
            ) {
                items((folders + counts.keys).distinct(), key = { it }) { folder ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .selectable(selected = folder == selected, role = Role.RadioButton) {
                                scope.launch { container.preferences.setSaveSubfolder(folder) }
                            }
                            .padding(horizontal = 6.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioDot(folder == selected)
                        Spacer(Modifier.width(14.dp))
                        FolderBadge(Modifier.size(34.dp))
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(folder, color = BrandNavy, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            Text(itemCountText(counts[folder] ?: 0), color = TextSecondary, fontSize = 12.5.sp)
                        }
                        IconButton(onClick = { onOpenFolder(folder) }) {
                            Icon(
                                AppIcons.ChevronDown,
                                contentDescription = tr("Open"),
                                tint = BrandNavy,
                                modifier = Modifier.size(20.dp).rotate(-90f)
                            )
                        }
                    }
                    HorizontalDivider(color = DividerLight, modifier = Modifier.padding(start = 6.dp))
                }
            }
            if (!hasAccess) {
                MediaAccessBanner(storageFolder, requestAccess, Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
            }
        }
        FloatingActionButton(
            onClick = { showAddFolder = true },
            containerColor = BrandYellow,
            contentColor = OnBrandYellow,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = if (hasAccess) 24.dp else 96.dp)
                .size(58.dp)
        ) {
            Icon(AppIcons.Plus, contentDescription = tr("Add New Folder"), tint = OnBrandYellow, modifier = Modifier.size(26.dp))
        }
    }

    if (showAddFolder) {
        var name by remember { mutableStateOf("") }
        AppPopup(
            icon = AppIcon.Folder,
            title = tr("Add New Folder"),
            onDismiss = { showAddFolder = false },
            primaryText = tr("Create Folder"),
            primaryEnabled = name.isNotBlank(),
            onPrimary = {
                showAddFolder = false
                scope.launch {
                    if (container.preferences.addSubfolder(name) == null) {
                        Toast.makeText(context, translateUi(language, "Enter a folder name"), Toast.LENGTH_SHORT).show()
                    }
                }
            }
        ) {
            PopupTextField(AppIcon.Folder, name, { name = it }, label = tr("Folder Name"))
        }
    }

    if (showRename) {
        var folderInput by rememberSaveable(storageFolder) { mutableStateOf(storageFolder) }
        AppPopup(
            icon = AppIcon.Folder,
            title = tr("Storage Folder Name"),
            onDismiss = { showRename = false },
            primaryText = tr("Save"),
            onPrimary = {
                scope.launch { container.preferences.setStorageFolderName(folderInput.trim()) }
                showRename = false
            }
        ) {
            PopupTextField(AppIcon.Folder, folderInput, { folderInput = it }, label = tr("Folder name inside DCIM / Pictures"))
        }
    }
}

@Composable
private fun RadioDot(selected: Boolean) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .border(1.8.dp, if (selected) BrandYellow else Color(0xFFCBD5E1), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (selected) Box(Modifier.size(12.dp).clip(CircleShape).background(BrandYellow))
    }
}

private enum class GalleryTab(val label: String) { PHOTOS("Photos"), VIDEOS("Videos"), ALBUMS("Albums"), REPORTS("Reports") }

/**
 * The gallery. Without [folder] or [place] it has Photos, Videos and Albums tabs (and Reports when
 * there are any); with one it shows that folder's or place's photos and videos.
 */
@Composable
fun GalleryScreen(
    container: AppContainer,
    folder: String?,
    place: String?,
    onBackClick: () -> Unit,
    onOpenViewer: (List<CapturedMediaItem>, Int) -> Unit,
    onOpenAlbum: (folder: String?, place: String?) -> Unit
) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    val scope = rememberCoroutineScope()
    val storageFolder by container.preferences.storageFolderName.collectAsState(initial = "GPS Map Camera")
    val sort by container.preferences.gallerySort.collectAsState(initial = GallerySort())
    var allItems by remember { mutableStateOf<List<CapturedMediaItem>?>(null) }
    var tab by rememberSaveable { mutableStateOf(GalleryTab.PHOTOS) }
    var showSort by remember { mutableStateOf(false) }
    var hasAccess by remember { mutableStateOf(hasMediaReadAccess(context)) }
    var reload by remember { mutableIntStateOf(0) }
    val requestAccess = rememberMediaAccessRequest { granted -> hasAccess = granted; reload++ }
    val isAlbum = folder != null || place != null

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasAccess = hasMediaReadAccess(context)
        reload++
    }
    LaunchedEffect(storageFolder, reload) {
        val items = container.mediaStorage.queryCapturedMedia(storageFolder)
        if (allItems == null) allItems = items
        allItems = container.mediaStorage.withLocations(items)
    }

    val items = allItems
    val hasReports = items?.any { it.isReportPdf } == true
    val shown: List<CapturedMediaItem> = remember(items, tab, folder, place, sort) {
        val list = items.orEmpty()
        when {
            folder != null -> list.filter { !it.isReportPdf && it.folder == folder }
            place != null -> list.filter { !it.isReportPdf && it.placeLabel() == place }
            tab == GalleryTab.PHOTOS -> list.filter { !it.isVideo && !it.isReportPdf }
            tab == GalleryTab.VIDEOS -> list.filter { it.isVideo }
            tab == GalleryTab.REPORTS -> list.filter { it.isReportPdf }
            else -> emptyList()
        }.sortedFor(sort)
    }

    // The last report was deleted: its tab is gone, so show the photos.
    LaunchedEffect(items != null, hasReports) {
        if (items != null && !hasReports && tab == GalleryTab.REPORTS) tab = GalleryTab.PHOTOS
    }

    Box(Modifier.fillMaxSize().background(SurfaceLight).safeDrawingPadding()) {
        Column(Modifier.fillMaxSize()) {
            TopBar(folder ?: place?.let { tr(it) } ?: storageFolder, onBackClick) {
                IconButton(onClick = { scope.launch { container.preferences.setGallerySort(sort.copy(compactGrid = !sort.compactGrid)) } }) {
                    Icon(
                        if (sort.compactGrid) MediaIcons.GridLarge else MediaIcons.GridSmall,
                        contentDescription = tr("Grid"),
                        tint = BrandNavy
                    )
                }
                IconButton(onClick = { showSort = true }) {
                    Icon(MediaIcons.Sort, contentDescription = tr("Sort By"), tint = BrandNavy)
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when {
                    items == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { AnimatedLogoLoader() }
                    !isAlbum && tab == GalleryTab.ALBUMS -> AlbumsGrid(items, onOpenAlbum)
                    shown.isEmpty() -> EmptyGallery(isVideo = !isAlbum && tab == GalleryTab.VIDEOS, isReports = !isAlbum && tab == GalleryTab.REPORTS)
                    else -> MediaGrid(shown, sort, language) { index -> onOpenViewer(shown, index) }
                }
            }
            if (!hasAccess) {
                MediaAccessBanner(storageFolder, requestAccess, Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            }
            if (!isAlbum) {
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(vertical = 10.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(SurfaceSubtle)
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    GalleryTab.entries.filter { it != GalleryTab.REPORTS || hasReports }.forEach { entry ->
                        val active = entry == tab
                        Text(
                            text = tr(entry.label),
                            color = if (active) OnBrandYellow else TextSecondary,
                            fontSize = 15.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(if (active) BrandYellow else Color.Transparent)
                                .selectable(selected = active, role = Role.Tab) { tab = entry }
                                .padding(horizontal = 20.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }

    if (showSort) {
        var key by remember { mutableStateOf(sort.key) }
        var descending by remember { mutableStateOf(sort.descending) }
        AppPopup(
            icon = AppIcon.Numbering,
            title = tr("Sort By"),
            onDismiss = { showSort = false },
            primaryText = tr("Done"),
            onPrimary = {
                showSort = false
                scope.launch { container.preferences.setGallerySort(sort.copy(key = key, descending = descending)) }
            }
        ) {
            GallerySortKey.entries.forEach { option -> SortOption(tr(option.label), option == key) { key = option } }
            HorizontalDivider(color = DividerLight)
            SortOption(tr("Ascending"), !descending) { descending = false }
            SortOption(tr("Descending"), descending) { descending = true }
        }
    }
}

@Composable
private fun SortOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
            if (selected) {
                Box(Modifier.size(22.dp).clip(CircleShape).background(BrandYellow), contentAlignment = Alignment.Center) {
                    Icon(AppIcons.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
        }
        Spacer(Modifier.width(14.dp))
        Text(label, color = BrandNavy, fontSize = 15.5.sp, fontWeight = FontWeight.Medium)
    }
}

/** Grid of thumbnails; sorted by date it is split into days ("Today", "Yesterday", …). */
@Composable
private fun MediaGrid(items: List<CapturedMediaItem>, sort: GallerySort, language: String, onOpen: (Int) -> Unit) {
    val locale = remember(language) { Locale.forLanguageTag(language) }
    val byDay = sort.key == GallerySortKey.LAST_UPDATED
    val groups: List<Pair<String?, List<IndexedValue<CapturedMediaItem>>>> = remember(items, byDay) {
        val indexed = items.withIndex().toList()
        if (!byDay) listOf(null to indexed) else indexed.groupBy { dayKey(it.value.dateAddedSeconds) }.toList()
            .map { (day, list) -> day to list }
    }
    val today = remember { dayKey(System.currentTimeMillis() / 1000) }
    val yesterday = remember { dayKey(System.currentTimeMillis() / 1000 - 86_400) }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = if (sort.compactGrid) 64.dp else 104.dp),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        groups.forEach { (day, list) ->
            if (day != null) {
                item(key = "day:$day", span = { GridItemSpan(maxLineSpan) }) {
                    val label = when (day) {
                        today -> tr("Today")
                        yesterday -> tr("Yesterday")
                        else -> SimpleDateFormat("d MMMM yyyy", locale).format(Date(list.first().value.dateAddedSeconds * 1000L))
                    }
                    Text(label, color = TextSecondary, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp, bottom = 4.dp))
                }
            }
            items(list, key = { it.value.uriString }) { (index, item) ->
                MediaTile(item, Modifier.clickable { onOpen(index) })
            }
        }
    }
}

private fun dayKey(epochSeconds: Long): String {
    val c = Calendar.getInstance().apply { timeInMillis = epochSeconds * 1000L }
    return "${c.get(Calendar.YEAR)}-${c.get(Calendar.DAY_OF_YEAR)}"
}

@Composable
private fun MediaTile(item: CapturedMediaItem, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceSubtle)
    ) {
        if (item.isReportPdf) {
            Column(
                modifier = Modifier.fillMaxSize().padding(8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(DestructiveRed).padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("PDF", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                Text(item.displayName, color = BrandNavy, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
            }
        } else {
            AsyncImage(
                model = item.uriString,
                contentDescription = item.displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (item.isVideo) {
                Icon(
                    MediaIcons.Play,
                    contentDescription = tr("VIDEO"),
                    tint = Color.White,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(4.dp)
                )
            }
        }
    }
}

/** Folders first, then the places the photos were taken at. */
@Composable
private fun AlbumsGrid(items: List<CapturedMediaItem>, onOpenAlbum: (String?, String?) -> Unit) {
    val media = remember(items) { items.filter { !it.isReportPdf } }
    val folders = remember(media) { media.groupBy { it.folder }.toList() }
    val places = remember(media) { media.groupBy { it.placeLabel() }.toList() }
    if (media.isEmpty()) {
        EmptyGallery(isVideo = false, isReports = false)
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 104.dp),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(folders, key = { "folder:" + it.first }) { (name, list) ->
            AlbumTile(list.first(), name, list.size) { onOpenAlbum(name, null) }
        }
        item(key = "places", span = { GridItemSpan(maxLineSpan) }) {
            Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(AppIcons.LocationPinMap, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Places"), color = BrandNavy, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
        items(places, key = { "place:" + it.first }) { (name, list) ->
            AlbumTile(list.first(), tr(name), list.size) { onOpenAlbum(null, name) }
        }
    }
}

@Composable
private fun AlbumTile(cover: CapturedMediaItem, name: String, count: Int, onClick: () -> Unit) {
    Column(Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick)) {
        MediaTile(cover)
        Text(
            name,
            color = BrandNavy,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp, start = 2.dp)
        )
        Text(count.toString(), color = TextSecondary, fontSize = 12.5.sp, modifier = Modifier.padding(start = 2.dp, bottom = 4.dp))
    }
}

@Composable
private fun EmptyGallery(isVideo: Boolean, isReports: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(96.dp).clip(CircleShape).background(BrandYellow.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                when {
                    isReports -> MediaIcons.Pdf
                    isVideo -> MediaIcons.Videocam
                    else -> MediaIcons.Image
                },
                contentDescription = null,
                tint = BrandNavy,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            tr(if (isVideo) "No Videos Yet" else "No Photos Yet"),
            color = BrandNavy,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            tr(
                if (isVideo) "Videos recorded with GPS Map Camera will appear here."
                else "Photos taken with GPS Map Camera will appear here."
            ),
            color = TextSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 300.dp)
        )
    }
}

@Composable
private fun ScreenColumn(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().background(SurfaceLight).safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(Modifier.widthIn(max = 720.dp).fillMaxSize()) { content() }
    }
}

@Composable
private fun TopBar(title: String, onBackClick: () -> Unit, actions: @Composable () -> Unit = {}) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(AppIcons.BackArrow, contentDescription = tr("Back"), tint = BrandNavy)
            }
            Text(
                text = title,
                color = BrandNavy,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            actions()
        }
        HorizontalDivider(color = DividerLight)
    }
}

/** Groups photos by where they were taken; the "location-wise gallery" of the feature plan. */
private fun CapturedMediaItem.placeLabel(): String {
    val lat = latitude
    val lng = longitude
    return when {
        isReportPdf -> "Reports"
        addressSummary != null -> addressSummary
        // Saved offline: files from the same area still stay together.
        lat != null && lng != null -> String.format(Locale.US, "Lat %.2f Long %.2f", lat, lng)
        else -> "Unknown location"
    }
}

@Composable
fun FolderBadge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val tabPath = Path().apply {
            moveTo(w * 0.08f, h * 0.25f)
            lineTo(w * 0.40f, h * 0.25f)
            lineTo(w * 0.48f, h * 0.36f)
            lineTo(w * 0.92f, h * 0.36f)
            lineTo(w * 0.92f, h * 0.82f)
            lineTo(w * 0.08f, h * 0.82f)
            close()
        }
        drawPath(tabPath, color = Color(0xFFF59E0B))
        drawRoundRect(
            color = Color(0xFFFFD54F),
            topLeft = Offset(w * 0.08f, h * 0.36f),
            size = Size(w * 0.84f, h * 0.46f),
            cornerRadius = CornerRadius(8f, 8f)
        )
    }
}

@Composable
private fun GoogleDriveTriangleIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val green = Path().apply {
            moveTo(w * 0.36f, h * 0.14f)
            lineTo(w * 0.64f, h * 0.14f)
            lineTo(w * 0.32f, h * 0.72f)
            lineTo(w * 0.14f, h * 0.56f)
            close()
        }
        val yellow = Path().apply {
            moveTo(w * 0.36f, h * 0.14f)
            lineTo(w * 0.64f, h * 0.14f)
            lineTo(w * 0.90f, h * 0.62f)
            lineTo(w * 0.64f, h * 0.62f)
            close()
        }
        val blue = Path().apply {
            moveTo(w * 0.24f, h * 0.62f)
            lineTo(w * 0.90f, h * 0.62f)
            lineTo(w * 0.76f, h * 0.84f)
            lineTo(w * 0.14f, h * 0.84f)
            close()
        }
        drawPath(green, Color(0xFF0F9D58))
        drawPath(yellow, Color(0xFFF4B400))
        drawPath(blue, Color(0xFF4285F4))
    }
}
