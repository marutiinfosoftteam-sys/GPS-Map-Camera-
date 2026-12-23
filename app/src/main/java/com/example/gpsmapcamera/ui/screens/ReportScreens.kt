package com.example.gpsmapcamera.ui.screens

import com.example.gpsmapcamera.data.analytics.AppAnalytics
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.text.format.DateUtils
import android.text.format.Formatter
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.gpsmapcamera.AppContainer
import com.example.gpsmapcamera.data.media.BeforeAfterDraft
import com.example.gpsmapcamera.data.media.BeforeAfterSettings
import com.example.gpsmapcamera.data.media.CompanyLogoStore
import com.example.gpsmapcamera.data.media.Comparison
import com.example.gpsmapcamera.data.media.GeoExportFile
import com.example.gpsmapcamera.data.media.GeoExportKind
import com.example.gpsmapcamera.data.media.PhotoReportDraft
import com.example.gpsmapcamera.data.media.PhotoReportSettings
import com.example.gpsmapcamera.data.media.ReportExports
import com.example.gpsmapcamera.data.model.CameraSettingsState
import com.example.gpsmapcamera.data.model.CapturedMediaItem
import com.example.gpsmapcamera.ui.components.AnimatedLogoLoader
import com.example.gpsmapcamera.ui.components.AppIcon
import com.example.gpsmapcamera.ui.components.AppIcons
import com.example.gpsmapcamera.ui.components.AppPopup
import com.example.gpsmapcamera.ui.components.GpsAppLogoBadge
import com.example.gpsmapcamera.ui.components.MapBackdropContainer
import com.example.gpsmapcamera.ui.components.MediaIcons
import com.example.gpsmapcamera.ui.components.PopupButton
import com.example.gpsmapcamera.ui.components.PopupButtonStyle
import com.example.gpsmapcamera.ui.components.PopupText
import com.example.gpsmapcamera.ui.components.PopupTextField
import com.example.gpsmapcamera.ui.components.SettingsIcons
import com.example.gpsmapcamera.ui.components.SheetShape
import com.example.gpsmapcamera.ui.components.hasMediaReadAccess
import com.example.gpsmapcamera.ui.components.rememberMediaAccessRequest
import com.example.gpsmapcamera.ui.localization.LocalUiLanguage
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
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

/** The four report types offered on the Reports page, as in the reference app. */
enum class ReportKind { PHOTO, BEFORE_AFTER, KMZ, KML }

private val ReportCardBorder = Color(0xFFE1E5EC)
private val TagRed = Color(0xFFEF4444)
private val TagGreen = Color(0xFF22C55E)

// ======================================================================= shared pieces

/** Back arrow, centred title and an optional action at the right. */
@Composable
private fun ReportTopBar(title: String, onBack: () -> Unit, action: (@Composable () -> Unit)? = null) {
    Column(Modifier.fillMaxWidth().background(SurfaceLight)) {
        Box(Modifier.fillMaxWidth().height(58.dp)) {
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart).padding(start = 4.dp)) {
                Icon(AppIcons.BackArrow, contentDescription = tr("Back"), tint = BrandNavy)
            }
            Text(
                text = tr(title),
                color = BrandNavy,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center).widthIn(max = 240.dp)
            )
            if (action != null) Box(Modifier.align(Alignment.CenterEnd).padding(end = 8.dp)) { action() }
        }
        HorizontalDivider(color = DividerLight, thickness = 1.dp)
    }
}

@Composable
private fun ReportScaffold(content: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().background(SurfaceLight).safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) { content() }
    }
}

/** Busy overlay with the app's loading logo and what is happening. */
@Composable
private fun BusyOverlay(text: String) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color(0x99000000)).clickable(enabled = true, onClick = {}),
        contentAlignment = Alignment.Center
    ) {
        Surface(color = SurfaceLight, shape = RoundedCornerShape(20.dp)) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedLogoLoader(size = 56.dp)
                Spacer(Modifier.height(10.dp))
                Text(text, color = BrandNavy, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            }
        }
    }
}

private fun toast(context: Context, language: String, text: String) =
    Toast.makeText(context, translateUi(language, text), Toast.LENGTH_SHORT).show()

private fun shareFile(context: Context, file: File, mimeType: String) {
    val uri = ReportExports.shareUri(context, file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching { context.startActivity(Intent.createChooser(intent, file.name)) }
}

/** Photos of the app's folder with their places, newest first; videos and PDFs left out. */
private suspend fun loadReportPhotos(container: AppContainer): List<CapturedMediaItem> {
    val folder = container.preferences.currentStorageFolder()
    val raw = container.mediaStorage.queryCapturedMedia(folder).filter { !it.isVideo && !it.isReportPdf }
    return container.mediaStorage.withLocations(raw)
}

// ======================================================================= Reports page

@Composable
fun ReportsHubScreen(onBack: () -> Unit, onOpen: (ReportKind) -> Unit) {
    ReportScaffold {
        ReportTopBar("Reports", onBack)
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ReportTypeCard(ReportKind.PHOTO, "Photo Report", "Turn captured photos into branded reports with your company details, project info, and GPS data.") { onOpen(ReportKind.PHOTO) }
            ReportTypeCard(ReportKind.BEFORE_AFTER, "Before / After", "Document changes with side-by-side photos, descriptions, and location.") { onOpen(ReportKind.BEFORE_AFTER) }
            ReportTypeCard(ReportKind.KMZ, "KMZ Report", "Export photos and their locations together in one file to view in Google Earth.") { onOpen(ReportKind.KMZ) }
            ReportTypeCard(ReportKind.KML, "KML Report", "Export photo locations as map pins for Google Earth and compatible mapping apps.") { onOpen(ReportKind.KML) }
        }
    }
}

@Composable
private fun ReportTypeCard(kind: ReportKind, title: String, description: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, ReportCardBorder, RoundedCornerShape(24.dp))
            .background(SurfaceLight)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ReportIllustration(kind, Modifier.size(width = 82.dp, height = 112.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(tr(title), color = BrandNavy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(tr(description), color = TextSecondary, fontSize = 14.sp, lineHeight = 19.sp)
        }
        Spacer(Modifier.width(8.dp))
        Icon(AppIcons.ChevronDown, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(18.dp).rotate(-90f))
    }
}

/** A small paper sheet with a folded corner, drawn for each report type. */
@Composable
private fun ReportIllustration(kind: ReportKind, modifier: Modifier = Modifier) {
    Box(modifier) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val fold = w * 0.2f
            drawRoundRect(Color(0x14000000), Offset(2.dp.toPx(), 3.dp.toPx()), Size(w - 2.dp.toPx(), h - 2.dp.toPx()), CornerRadius(4.dp.toPx()))
            val sheet = Path().apply {
                moveTo(0f, 0f); lineTo(w - fold, 0f); lineTo(w, fold); lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(sheet, Color(0xFFF8F9FB))
            drawPath(Path().apply { moveTo(w - fold, 0f); lineTo(w - fold, fold); lineTo(w, fold); close() }, Color(0xFFDDE1E7))
            val line = Color(0xFFDDE1E8)
            fun lines(x: Float, y: Float, width: Float, count: Int) {
                repeat(count) { i -> drawRoundRect(line, Offset(x, y + i * 6.dp.toPx()), Size(width, 2.dp.toPx()), CornerRadius(1.dp.toPx())) }
            }
            when (kind) {
                ReportKind.PHOTO -> {
                    lines(w * 0.1f, h * 0.2f, w * 0.3f, 8)
                    drawLandscape(Offset(w * 0.47f, h * 0.2f), Size(w * 0.42f, h * 0.3f))
                    drawMapTile(Offset(w * 0.1f, h * 0.64f), Size(w * 0.4f, h * 0.22f), pins = 1)
                    lines(w * 0.56f, h * 0.66f, w * 0.33f, 4)
                }
                ReportKind.BEFORE_AFTER -> {
                    lines(w * 0.1f, h * 0.14f, w * 0.5f, 2)
                    drawLandscape(Offset(w * 0.08f, h * 0.32f), Size(w * 0.37f, h * 0.3f), dark = true)
                    drawLandscape(Offset(w * 0.55f, h * 0.32f), Size(w * 0.37f, h * 0.3f))
                    drawCircle(Color(0xFF2563EB), 4.dp.toPx(), Offset(w * 0.5f, h * 0.47f))
                    lines(w * 0.1f, h * 0.72f, w * 0.32f, 3)
                    lines(w * 0.58f, h * 0.72f, w * 0.3f, 3)
                }
                ReportKind.KMZ, ReportKind.KML -> {
                    drawMapTile(Offset(w * 0.1f, h * 0.42f), Size(w * 0.8f, h * 0.5f), pins = if (kind == ReportKind.KML) 3 else 1)
                    if (kind == ReportKind.KMZ) drawLandscape(Offset(w * 0.18f, h * 0.52f), Size(w * 0.36f, h * 0.2f))
                }
            }
        }
        if (kind == ReportKind.KMZ || kind == ReportKind.KML) {
            Text(
                text = kind.name,
                color = BrandNavy,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.align(Alignment.TopStart).padding(start = 8.dp, top = 12.dp)
            )
        }
    }
}

private fun DrawScope.drawLandscape(topLeft: Offset, size: Size, dark: Boolean = false) {
    val r = CornerRadius(3.dp.toPx())
    drawRoundRect(
        Brush.verticalGradient(
            if (dark) listOf(Color(0xFF8A8F99), Color(0xFF5E636D)) else listOf(Color(0xFF7CC7F2), Color(0xFF2BA39B)),
            startY = topLeft.y, endY = topLeft.y + size.height
        ),
        topLeft, size, r
    )
    val ground = Path().apply {
        moveTo(topLeft.x, topLeft.y + size.height * 0.7f)
        lineTo(topLeft.x + size.width * 0.35f, topLeft.y + size.height * 0.35f)
        lineTo(topLeft.x + size.width * 0.6f, topLeft.y + size.height * 0.6f)
        lineTo(topLeft.x + size.width * 0.78f, topLeft.y + size.height * 0.45f)
        lineTo(topLeft.x + size.width, topLeft.y + size.height * 0.7f)
        lineTo(topLeft.x + size.width, topLeft.y + size.height)
        lineTo(topLeft.x, topLeft.y + size.height)
        close()
    }
    drawPath(ground, if (dark) Color(0xFF474B53) else Color(0xFF2E7D5B))
}

private fun DrawScope.drawMapTile(topLeft: Offset, size: Size, pins: Int) {
    drawRoundRect(Color(0xFFA5D98A), topLeft, size, CornerRadius(4.dp.toPx()))
    val water = Path().apply {
        moveTo(topLeft.x, topLeft.y + size.height * 0.75f)
        quadraticTo(topLeft.x + size.width * 0.3f, topLeft.y + size.height * 0.6f, topLeft.x + size.width * 0.5f, topLeft.y + size.height)
        lineTo(topLeft.x, topLeft.y + size.height)
        close()
    }
    drawPath(water, Color(0xFF52B6F0))
    val road = Color(0xFFFFFFFF)
    drawLine(road, Offset(topLeft.x, topLeft.y + size.height * 0.35f), Offset(topLeft.x + size.width, topLeft.y + size.height * 0.55f), 3.dp.toPx())
    drawLine(road, Offset(topLeft.x + size.width * 0.55f, topLeft.y), Offset(topLeft.x + size.width * 0.7f, topLeft.y + size.height), 3.dp.toPx())
    val spots = listOf(Offset(0.72f, 0.55f), Offset(0.3f, 0.3f), Offset(0.45f, 0.75f)).take(pins)
    spots.forEach { s ->
        val c = Offset(topLeft.x + size.width * s.x, topLeft.y + size.height * s.y)
        val pr = minOf(size.width, size.height) * 0.12f
        drawPath(Path().apply {
            moveTo(c.x - pr * 0.75f, c.y); lineTo(c.x, c.y + pr * 1.4f); lineTo(c.x + pr * 0.75f, c.y); close()
        }, Color(0xFFE53935))
        drawCircle(Color(0xFFE53935), pr, c)
        drawCircle(Color.White, pr * 0.38f, c)
    }
}

// ======================================================================= photo picker

/** Bottom sheet with the app's photos grouped by day; [single] picks one, otherwise up to [maxCount]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportPhotoPicker(
    container: AppContainer,
    maxCount: Int,
    single: Boolean,
    excluded: Set<String>,
    onDone: (List<CapturedMediaItem>) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    var photos by remember { mutableStateOf<List<CapturedMediaItem>?>(null) }
    var hasAccess by remember { mutableStateOf(hasMediaReadAccess(context)) }
    var reload by remember { mutableIntStateOf(0) }
    val requestAccess = rememberMediaAccessRequest { granted -> hasAccess = granted; reload++ }
    val chosen = remember { mutableStateOf(listOf<CapturedMediaItem>()) }
    LaunchedEffect(reload) { photos = loadReportPhotos(container).filter { it.uriString !in excluded } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceLight,
        shape = SheetShape
    ) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.88f).padding(horizontal = 14.dp)) {
            Text(
                text = tr("Add photos to your report"),
                color = BrandNavy,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                textAlign = TextAlign.Center
            )
            if (!hasAccess) {
                Text(
                    text = tr("Please allow access to the “GPS Map Camera” folder so you can choose photos for your report."),
                    color = TextSecondary,
                    fontSize = 13.5.sp,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(SurfaceSubtle).clickable(onClick = requestAccess).padding(12.dp)
                )
                Spacer(Modifier.height(8.dp))
            }
            val list = photos
            when {
                list == null -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { AnimatedLogoLoader() }
                list.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(tr("Capture your first photo, then return here to create your report."), color = TextSecondary, fontSize = 15.sp, textAlign = TextAlign.Center)
                }
                else -> DatedPhotoGrid(
                    photos = list,
                    selected = chosen.value,
                    columns = 3,
                    modifier = Modifier.weight(1f),
                    onToggle = { item ->
                        if (single) {
                            onDone(listOf(item))
                        } else {
                            val now = chosen.value
                            chosen.value = when {
                                now.any { it.uriString == item.uriString } -> now.filterNot { it.uriString == item.uriString }
                                now.size >= maxCount -> { toast(context, language, "Maximum 25 images allowed"); now }
                                else -> now + item
                            }
                        }
                    }
                )
            }
            if (!single) {
                PopupButton(
                    text = tr("Add photos") + if (chosen.value.isNotEmpty()) " (${chosen.value.size})" else "",
                    onClick = { onDone(chosen.value) },
                    enabled = chosen.value.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                )
            } else {
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

private fun dayLabel(seconds: Long): String {
    val ms = seconds * 1000L
    return when {
        DateUtils.isToday(ms) -> "Today"
        DateUtils.isToday(ms + DateUtils.DAY_IN_MILLIS) -> "Yesterday"
        else -> SimpleDateFormat("MMMM d, yy", Locale.getDefault()).format(Date(ms))
    }
}

private fun dayKey(seconds: Long): Long {
    val cal = Calendar.getInstance().apply { timeInMillis = seconds * 1000L }
    return cal.get(Calendar.YEAR) * 1000L + cal.get(Calendar.DAY_OF_YEAR)
}

/** Photos under day headings; selected ones get a yellow frame with their number. */
@Composable
private fun DatedPhotoGrid(
    photos: List<CapturedMediaItem>,
    selected: List<CapturedMediaItem>,
    columns: Int,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    bottomSpace: Dp = 0.dp,
    onToggle: (CapturedMediaItem) -> Unit
) {
    val groups = remember(photos) { photos.groupBy { dayKey(it.dateAddedSeconds) }.values.toList() }
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(bottom = bottomSpace)
    ) {
        if (header != null) item(span = { GridItemSpan(maxLineSpan) }) { header() }
        groups.forEach { group ->
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = tr(dayLabel(group.first().dateAddedSeconds)),
                    color = TextSecondary,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 14.dp, bottom = 2.dp, start = 4.dp)
                )
            }
            items(group, key = { it.uriString }) { item ->
                val index = selected.indexOfFirst { it.uriString == item.uriString }
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceSubtle)
                        .clickable { onToggle(item) }
                ) {
                    AsyncImage(model = item.uriString, contentDescription = item.displayName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    if (index >= 0) {
                        Box(Modifier.fillMaxSize().border(3.dp, BrandYellow, RoundedCornerShape(8.dp)).background(Color(0x33000000)))
                        Box(
                            modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(24.dp).clip(CircleShape).background(BrandYellow),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${index + 1}", color = OnBrandYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ======================================================================= settings pages (gear)

/** One line of a report's settings: a check circle, the label, its value and a chevron. */
private data class ReportSettingRow(
    val label: String,
    val checked: Boolean,
    val value: String = "",
    val chevron: Boolean = true,
    val logo: Boolean = false,
    val onToggle: () -> Unit,
    val onClick: () -> Unit
)

@Composable
private fun ReportSettingsPage(title: String, rows: List<ReportSettingRow>, logoUri: String?, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    ReportScaffold {
        ReportTopBar(title, onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            rows.forEach { row ->
                Column(Modifier.fillMaxWidth().clickable(onClick = row.onClick).padding(horizontal = 18.dp)) {
                    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable(onClick = row.onToggle),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(if (row.checked) BrandYellow.copy(alpha = 0.7f) else Color.Transparent)
                                    .border(1.6.dp, if (row.checked) Color.Transparent else Color(0xFFCBD0D8), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (row.checked) Icon(AppIcons.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                        Text(tr(row.label), color = BrandNavy, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        if (row.logo) {
                            if (logoUri != null) {
                                AsyncImage(model = logoUri, contentDescription = tr("Logo"), contentScale = ContentScale.Crop, modifier = Modifier.size(46.dp).clip(CircleShape))
                            } else {
                                GpsAppLogoBadge(size = 46.dp, modifier = Modifier.clip(CircleShape))
                            }
                        } else {
                            if (row.value.isNotBlank()) {
                                Text(
                                    text = tr(row.value),
                                    color = TextSecondary,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 150.dp)
                                )
                            }
                            if (row.chevron) {
                                Spacer(Modifier.width(8.dp))
                                Icon(AppIcons.ChevronDown, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(16.dp).rotate(-90f))
                            }
                        }
                    }
                    HorizontalDivider(color = DividerLight, thickness = 1.dp)
                }
            }
        }
    }
}

/** Popup to type one value of the report settings. */
@Composable
private fun ReportTextPopup(title: String, initial: String, requiredMessage: String?, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    var value by remember(initial) { mutableStateOf(initial) }
    AppPopup(
        icon = AppIcon.FileName,
        title = tr(title),
        onDismiss = onDismiss,
        primaryText = tr("Save"),
        onPrimary = {
            if (value.isBlank() && requiredMessage != null) toast(context, language, requiredMessage) else onSave(value.trim())
        }
    ) {
        PopupTextField(AppIcon.FileName, value, { if (it.length <= 60) value = it }, label = tr(title))
    }
}

@Composable
private fun rememberLogoPicker(onPicked: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) scope.launch { CompanyLogoStore.save(context, uri)?.let(onPicked) }
    }
    return { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
}

// ======================================================================= drafts

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContinueReportSheet(onContinue: () -> Unit, onStartNew: () -> Unit, onCancel: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onCancel,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceLight,
        shape = SheetShape
    ) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp)) {
            Text(
                text = tr("Continue previous report?"),
                color = BrandNavy,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)
            )
            HorizontalDivider(color = DividerLight)
            ContinueRow(MediaIcons.Edit, "Continue Report", "Continue where you left off", onContinue)
            HorizontalDivider(color = DividerLight, modifier = Modifier.padding(horizontal = 22.dp))
            ContinueRow(AppIcons.Plus, "Start New Report", "Your current draft will be replaced", onStartNew)
            HorizontalDivider(color = DividerLight, modifier = Modifier.padding(horizontal = 22.dp))
            PopupButton(
                text = tr("Cancel"),
                onClick = onCancel,
                style = PopupButtonStyle.SECONDARY,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 18.dp)
            )
        }
    }
}

@Composable
private fun ContinueRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 22.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(SurfaceSubtle), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(tr(title), color = BrandNavy, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text(tr(subtitle), color = TextSecondary, fontSize = 14.sp)
        }
        Icon(AppIcons.ChevronDown, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(16.dp).rotate(-90f))
    }
}

@Composable
private fun DiscardReportPopup(onDiscard: () -> Unit, onDismiss: () -> Unit) {
    AppPopup(
        icon = AppIcon.Warning,
        title = tr("Discard report?"),
        onDismiss = onDismiss,
        primaryText = tr("Discard"),
        onPrimary = onDiscard
    ) {
        PopupText(tr("This report and its photos haven't been saved. You'll lose them if you leave."))
    }
}

/** Save PDF, Save Image and Share, under a report that has photos. */
@Composable
private fun ReportActionBar(onSavePdf: () -> Unit, onSaveImage: () -> Unit, onShare: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(SurfaceLight)) {
        HorizontalDivider(color = DividerLight)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ReportActionButton(SettingsIcons.Pdf, "Save PDF", primary = true, onClick = onSavePdf, modifier = Modifier.weight(1f))
            ReportActionButton(SettingsIcons.PhotoQuality, "Save Image", primary = false, onClick = onSaveImage, modifier = Modifier.weight(1f))
            ReportActionButton(MediaIcons.Share, "Share", primary = false, onClick = onShare, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun ReportActionButton(icon: ImageVector, label: String, primary: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (primary) BrandYellow else SurfaceSubtle)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = if (primary) OnBrandYellow else BrandNavy, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(tr(label), color = if (primary) OnBrandYellow else BrandNavy, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

/** "GPS Map Camera" tag at the bottom-left of a report page. */
@Composable
private fun BoxScope.ReportPageBadge() {
    Row(
        modifier = Modifier
            .align(Alignment.BottomStart)
            .clip(RoundedCornerShape(topEnd = 14.dp))
            .background(BrandYellow)
            .padding(start = 4.dp, end = 12.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GpsAppLogoBadge(size = 13.dp)
        Spacer(Modifier.width(4.dp))
        Text("GPS Map Camera", color = OnBrandYellow, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TitleBanner(title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(BrandYellow.copy(alpha = 0.35f), BrandYellow, BrandYellow.copy(alpha = 0.35f))))
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(title, color = BrandNavy, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// ======================================================================= Photo Report

@Composable
fun PhotoReportScreen(container: AppContainer, onBack: () -> Unit) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    val scope = rememberCoroutineScope()
    val camera by container.preferences.cameraSettings.collectAsState(initial = CameraSettingsState())

    var settings by remember { mutableStateOf<PhotoReportSettings?>(null) }
    var photos by remember { mutableStateOf(listOf<CapturedMediaItem>()) }
    var pendingDraft by remember { mutableStateOf<PhotoReportDraft?>(null) }
    var unsaved by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var picker by remember { mutableStateOf<Int?>(null) } // -1 adds photos, otherwise replaces that index
    var busy by remember { mutableStateOf<String?>(null) }
    var askDiscard by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        settings = container.reports.photoSettings()
        pendingDraft = container.reports.photoDraft()
    }

    fun updatePhotos(next: List<CapturedMediaItem>) {
        photos = next
        unsaved = next.isNotEmpty()
        scope.launch { container.reports.savePhotoDraft(PhotoReportDraft(next.map { it.uriString })) }
    }

    fun updateSettings(next: PhotoReportSettings) {
        settings = next
        scope.launch { container.reports.savePhotoSettings(next) }
    }

    fun leave() {
        if (unsaved && photos.isNotEmpty()) askDiscard = true else onBack()
    }
    BackHandler(enabled = !showSettings) { leave() }

    fun export(action: String) {
        val s = settings ?: return
        scope.launch {
            busy = if (action == "image") "Saving your report as photo…" else "Creating your report as PDF…"
            try {
                val folder = container.preferences.currentStorageFolder()
                val pdf = ReportExports.photoReportPdf(context, s, photos, camera.companyLogoUri)
                when (action) {
                    "pdf" -> {
                        val saved = container.mediaStorage.saveReportPdf(pdf, pdf.name, folder)
                        toast(context, language, if (saved != null) "PDF save successfully" else "PDF saving failed")
                        if (saved != null) unsaved = false
                    }
                    "image" -> {
                        val count = ReportExports.savePdfAsImages(context, pdf, folder)
                        toast(context, language, if (count > 0) "Report saved as photo" else "Couldn't save the report as photo")
                        if (count > 0) unsaved = false
                    }
                    else -> shareFile(context, pdf, "application/pdf")
                }
            } catch (e: Exception) {
                AppAnalytics.nonFatal(e, "photo_report_save")
                toast(context, language, "PDF saving failed")
            } finally {
                busy = null
            }
        }
    }

    val s = settings
    if (showSettings && s != null) {
        PhotoReportSettingsPage(
            settings = s,
            defaultLogo = camera.companyLogoUri,
            onChange = ::updateSettings,
            onEdit = { editing = it },
            onBack = { showSettings = false }
        )
    } else {
        ReportScaffold {
            ReportTopBar("Photo Report", ::leave) {
                IconButton(onClick = { showSettings = true }) {
                    Icon(AppIcons.SettingsGear, contentDescription = tr("PDF Reporting"), tint = BrandNavy)
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                MapBackdropContainer(showYellowSideBars = true) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 14.dp)) {
                        if (s != null) {
                            ReportHeaderBlock(
                                logo = if (s.showLogo) (s.logoUri ?: camera.companyLogoUri ?: "") else null,
                                company = s.companyName.takeIf { s.showCompany && it.isNotBlank() },
                                date = if (s.showDateTime) ReportExports.reportDate() else null
                            )
                            if (s.showTitle && s.title.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                TitleBanner(s.title)
                            }
                            val lines = listOfNotNull(
                                s.supervisor.takeIf { s.showSupervisor && it.isNotBlank() }?.let { "Supervisor: $it" },
                                s.reportBy.takeIf { s.showReportBy && it.isNotBlank() }?.let { "Report By: $it" },
                                s.projectName.takeIf { s.showProject && it.isNotBlank() }?.let { "Project Name: $it" },
                                s.remark.takeIf { s.showRemark && it.isNotBlank() }?.let { "Remark: $it" }
                            )
                            if (lines.isNotEmpty()) Spacer(Modifier.height(8.dp))
                            lines.forEach { Text(it, color = BrandNavy, fontSize = 14.sp, modifier = Modifier.padding(vertical = 2.dp)) }
                        }
                        if (photos.isEmpty()) {
                            Column(
                                // Lower on tall screens; on short (landscape) screens the prompt stays in view.
                                modifier = Modifier.fillMaxWidth().padding(top = (LocalConfiguration.current.screenHeightDp * 0.2f).coerceIn(24f, 160f).dp).clickable { picker = -1 },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(SettingsIcons.PhotoQuality, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(84.dp))
                                Spacer(Modifier.height(6.dp))
                                Text(tr("Add photos"), color = BrandNavy, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            Spacer(Modifier.height(12.dp))
                            // Two small photos per row, as in the reference app.
                            photos.withIndex().chunked(2).forEach { pair ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    pair.forEach { (index, item) ->
                                        ReportPhotoCard(
                                            item = item,
                                            onRemove = { updatePhotos(photos.filterIndexed { i, _ -> i != index }) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                                Spacer(Modifier.height(14.dp))
                            }
                        }
                        Spacer(Modifier.height(96.dp))
                    }
                }
                ReportPageBadge()
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 18.dp, bottom = 26.dp)
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(BrandYellow)
                        .clickable {
                            if (photos.size >= ReportExports.MAX_REPORT_PHOTOS) toast(context, language, "Maximum 25 images allowed") else picker = -1
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(AppIcons.Plus, contentDescription = tr("Add photos"), tint = OnBrandYellow, modifier = Modifier.size(30.dp))
                }
            }
            if (photos.isNotEmpty()) {
                ReportActionBar(onSavePdf = { export("pdf") }, onSaveImage = { export("image") }, onShare = { export("share") })
            }
        }
    }

    picker?.let { target ->
        ReportPhotoPicker(
            container = container,
            maxCount = ReportExports.MAX_REPORT_PHOTOS - photos.size,
            single = target >= 0,
            excluded = photos.map { it.uriString }.toSet(),
            onDone = { picked ->
                picker = null
                if (target >= 0) {
                    picked.firstOrNull()?.let { p -> updatePhotos(photos.mapIndexed { i, old -> if (i == target) p else old }) }
                } else {
                    updatePhotos(photos + picked)
                }
            },
            onDismiss = { picker = null }
        )
    }

    pendingDraft?.let { draft ->
        ContinueReportSheet(
            onContinue = {
                pendingDraft = null
                scope.launch {
                    val all = loadReportPhotos(container).associateBy { it.uriString }
                    photos = draft.photoUris.mapNotNull { all[it] }
                    unsaved = photos.isNotEmpty()
                }
            },
            onStartNew = {
                pendingDraft = null
                scope.launch { container.reports.savePhotoDraft(null) }
            },
            onCancel = { pendingDraft = null; onBack() }
        )
    }

    if (askDiscard) {
        DiscardReportPopup(
            onDiscard = {
                askDiscard = false
                scope.launch { container.reports.savePhotoDraft(null) }
                onBack()
            },
            onDismiss = { askDiscard = false }
        )
    }

    editing?.let { field ->
        val current = settings ?: PhotoReportSettings()
        val (title, value) = when (field) {
            "company" -> "Company / Organization Name" to current.companyName
            "title" -> "Title" to current.title
            "supervisor" -> "Supervisor" to current.supervisor
            "reportBy" -> "Report By" to current.reportBy
            "project" -> "Project Name" to current.projectName
            else -> "Remark" to current.remark
        }
        ReportTextPopup(
            title = title,
            initial = value,
            requiredMessage = if (field == "title") "Enter report title" else null,
            onSave = { v ->
                editing = null
                updateSettings(
                    when (field) {
                        "company" -> current.copy(companyName = v, showCompany = v.isNotBlank())
                        "title" -> current.copy(title = v, showTitle = true)
                        "supervisor" -> current.copy(supervisor = v, showSupervisor = v.isNotBlank())
                        "reportBy" -> current.copy(reportBy = v, showReportBy = v.isNotBlank())
                        "project" -> current.copy(projectName = v, showProject = v.isNotBlank())
                        else -> current.copy(remark = v, showRemark = v.isNotBlank())
                    }
                )
            },
            onDismiss = { editing = null }
        )
    }

    busy?.let { BusyOverlay(tr(it)) }
}

@Composable
private fun PhotoReportSettingsPage(
    settings: PhotoReportSettings,
    defaultLogo: String?,
    onChange: (PhotoReportSettings) -> Unit,
    onEdit: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    val pickLogo = rememberLogoPicker { uri -> onChange(settings.copy(logoUri = uri, showLogo = true)) }
    fun needValue(value: String, message: String, enable: () -> Unit) {
        if (value.isBlank()) toast(context, language, message) else enable()
    }
    ReportSettingsPage(
        title = "PDF Reporting",
        logoUri = settings.logoUri ?: defaultLogo,
        onBack = onBack,
        rows = listOf(
            ReportSettingRow("Logo", settings.showLogo, logo = true, onToggle = { onChange(settings.copy(showLogo = !settings.showLogo)) }, onClick = pickLogo),
            ReportSettingRow("Company / Organization Name", settings.showCompany, settings.companyName,
                onToggle = { if (settings.showCompany) onChange(settings.copy(showCompany = false)) else needValue(settings.companyName, "Add Company name first") { onChange(settings.copy(showCompany = true)) } },
                onClick = { onEdit("company") }),
            ReportSettingRow("Title", settings.showTitle, settings.title,
                onToggle = { onChange(settings.copy(showTitle = !settings.showTitle)) }, onClick = { onEdit("title") }),
            ReportSettingRow("Date & Time", settings.showDateTime, ReportExports.reportDate(), chevron = false,
                onToggle = { onChange(settings.copy(showDateTime = !settings.showDateTime)) },
                onClick = { onChange(settings.copy(showDateTime = !settings.showDateTime)) }),
            ReportSettingRow("Supervisor", settings.showSupervisor, settings.supervisor,
                onToggle = { if (settings.showSupervisor) onChange(settings.copy(showSupervisor = false)) else needValue(settings.supervisor, "Add Supervisor first") { onChange(settings.copy(showSupervisor = true)) } },
                onClick = { onEdit("supervisor") }),
            ReportSettingRow("Report By", settings.showReportBy, settings.reportBy,
                onToggle = { if (settings.showReportBy) onChange(settings.copy(showReportBy = false)) else needValue(settings.reportBy, "Add Report by name first") { onChange(settings.copy(showReportBy = true)) } },
                onClick = { onEdit("reportBy") }),
            ReportSettingRow("Project Name", settings.showProject, settings.projectName,
                onToggle = { if (settings.showProject) onChange(settings.copy(showProject = false)) else needValue(settings.projectName, "Add Project Name first") { onChange(settings.copy(showProject = true)) } },
                onClick = { onEdit("project") }),
            ReportSettingRow("Remark", settings.showRemark, settings.remark,
                onToggle = { if (settings.showRemark) onChange(settings.copy(showRemark = false)) else needValue(settings.remark, "Add Remark first") { onChange(settings.copy(showRemark = true)) } },
                onClick = { onEdit("remark") })
        )
    )
}

@Composable
private fun ReportHeaderBlock(logo: String?, company: String?, date: String?) {
    if (logo == null && company == null && date == null) return
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            if (logo != null) {
                if (logo.isNotBlank()) {
                    AsyncImage(model = logo, contentDescription = tr("Logo"), contentScale = ContentScale.Crop, modifier = Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)))
                } else {
                    GpsAppLogoBadge(size = 42.dp)
                }
                Spacer(Modifier.width(10.dp))
            }
            if (company != null) Text(company, color = BrandNavy, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 2)
        }
        if (date != null) {
            Text(date, color = BrandNavy, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.widthIn(max = 190.dp))
        }
    }
}

@Composable
private fun ReportPhotoCard(item: CapturedMediaItem, onRemove: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    // Width / height of the photo, kept within sensible limits so every thumbnail stays small.
    var ratio by remember(item.uriString) { mutableFloatStateOf(0.75f) }
    Column(modifier) {
        Box(Modifier.fillMaxWidth().aspectRatio(ratio).clip(RoundedCornerShape(4.dp)).background(SurfaceSubtle)) {
            AsyncImage(
                model = item.uriString,
                contentDescription = item.displayName,
                contentScale = ContentScale.Crop,
                onSuccess = { state ->
                    val size = state.painter.intrinsicSize
                    if (size.width > 0f && size.height > 0f) ratio = (size.width / size.height).coerceIn(0.45f, 1.6f)
                },
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC3A3D44))
                    .border(1.5.dp, Color.White, CircleShape)
                    .clickable(onClick = onRemove),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(9.dp)) {
                    val w = 1.6.dp.toPx()
                    drawLine(Color.White, Offset.Zero, Offset(size.width, size.height), w, StrokeCap.Round)
                    drawLine(Color.White, Offset(size.width, 0f), Offset(0f, size.height), w, StrokeCap.Round)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(ReportExports.reportDate(item.dateAddedSeconds * 1000L), color = BrandNavy, fontSize = 9.sp, lineHeight = 13.sp, fontWeight = FontWeight.Medium)
        val lat = item.latitude
        val lng = item.longitude
        if (lat != null && lng != null) {
            Text(String.format(Locale.US, "Lat %.6f, Long %.6f", lat, lng), color = BrandNavy, fontSize = 9.sp, lineHeight = 13.sp, fontWeight = FontWeight.Medium)
        }
        item.addressSummary?.takeIf { it.isNotBlank() }?.let {
            Text(it, color = BrandNavy, fontSize = 9.sp, lineHeight = 13.sp, fontWeight = FontWeight.Medium)
        }
        if (lat != null && lng != null) {
            Text(
                text = tr("Open in Google Maps"),
                color = Color(0xFF1A73E8),
                fontSize = 9.sp, lineHeight = 13.sp,
                fontWeight = FontWeight.Medium,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.padding(top = 2.dp).clickable {
                    val url = String.format(Locale.US, "https://www.google.com/maps/search/?api=1&query=%.6f,%.6f", lat, lng)
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (_: ActivityNotFoundException) {
                    }
                }
            )
        }
    }
}

// ======================================================================= Before / After

@Composable
fun BeforeAfterReportScreen(container: AppContainer, onBack: () -> Unit) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    val scope = rememberCoroutineScope()
    val camera by container.preferences.cameraSettings.collectAsState(initial = CameraSettingsState())

    var settings by remember { mutableStateOf<BeforeAfterSettings?>(null) }
    var draft by remember { mutableStateOf(BeforeAfterDraft()) }
    var pendingDraft by remember { mutableStateOf<BeforeAfterDraft?>(null) }
    var unsaved by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var picker by remember { mutableStateOf<Pair<Int, Boolean>?>(null) } // comparison index, before?
    var deleting by remember { mutableStateOf<Int?>(null) }
    var busy by remember { mutableStateOf<String?>(null) }
    var askDiscard by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        settings = container.reports.beforeAfterSettings()
        pendingDraft = container.reports.beforeAfterDraft()
    }

    fun update(next: BeforeAfterDraft) {
        draft = next
        unsaved = next.hasContent
        scope.launch { container.reports.saveBeforeAfterDraft(next) }
    }

    fun updateSettings(next: BeforeAfterSettings) {
        settings = next
        scope.launch { container.reports.saveBeforeAfterSettings(next) }
    }

    fun leave() {
        if (unsaved && draft.hasContent) askDiscard = true else onBack()
    }
    BackHandler(enabled = !showSettings) { leave() }

    fun export(action: String) {
        val s = settings ?: return
        if (draft.comparisons.none { it.hasPhoto }) {
            toast(context, language, "Add photos to your report")
            return
        }
        scope.launch {
            busy = if (action == "image") "Saving your report as photo…" else "Creating your report as PDF…"
            try {
                val folder = container.preferences.currentStorageFolder()
                val pdf = ReportExports.beforeAfterPdf(context, s, draft, camera.companyLogoUri)
                when (action) {
                    "pdf" -> {
                        val saved = container.mediaStorage.saveReportPdf(pdf, pdf.name, folder)
                        toast(context, language, if (saved != null) "PDF save successfully" else "PDF saving failed")
                        if (saved != null) unsaved = false
                    }
                    "image" -> {
                        val count = ReportExports.savePdfAsImages(context, pdf, folder)
                        toast(context, language, if (count > 0) "Report saved as photo" else "Couldn't save the report as photo")
                        if (count > 0) unsaved = false
                    }
                    else -> shareFile(context, pdf, "application/pdf")
                }
            } catch (e: Exception) {
                AppAnalytics.nonFatal(e, "before_after_report_save")
                toast(context, language, "PDF saving failed")
            } finally {
                busy = null
            }
        }
    }

    val s = settings
    if (showSettings && s != null) {
        val pickLogo = rememberLogoPicker { uri -> updateSettings(s.copy(logoUri = uri, showLogo = true)) }
        ReportSettingsPage(
            title = "Before / After",
            logoUri = s.logoUri ?: camera.companyLogoUri,
            onBack = { showSettings = false },
            rows = listOf(
                ReportSettingRow("Logo", s.showLogo, logo = true, onToggle = { updateSettings(s.copy(showLogo = !s.showLogo)) }, onClick = pickLogo),
                ReportSettingRow("Company / Organization Name", s.showCompany, s.companyName,
                    onToggle = {
                        if (!s.showCompany && s.companyName.isBlank()) toast(context, language, "Add Company name first")
                        else updateSettings(s.copy(showCompany = !s.showCompany))
                    },
                    onClick = { editing = "company" }),
                ReportSettingRow("Report Title", s.showTitle, s.title, onToggle = { updateSettings(s.copy(showTitle = !s.showTitle)) }, onClick = { editing = "title" }),
                ReportSettingRow("Prepared by:", s.showPreparedBy, s.preparedBy,
                    onToggle = {
                        if (!s.showPreparedBy && s.preparedBy.isBlank()) toast(context, language, "Enter prepared by name first")
                        else updateSettings(s.copy(showPreparedBy = !s.showPreparedBy))
                    },
                    onClick = { editing = "prepared" })
            )
        )
    } else {
        ReportScaffold {
            ReportTopBar("Before / After", ::leave) {
                IconButton(onClick = { showSettings = true }) {
                    Icon(AppIcons.SettingsGear, contentDescription = tr("Before / After"), tint = BrandNavy)
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                MapBackdropContainer(showYellowSideBars = true) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 90.dp)
                    ) {
                        item {
                            BeforeAfterHeader(s, camera.companyLogoUri) { showSettings = true }
                            Spacer(Modifier.height(10.dp))
                            BasicTextField(
                                value = draft.summary,
                                onValueChange = { if (it.length <= 500) update(draft.copy(summary = it)) },
                                textStyle = TextStyle(color = BrandNavy, fontSize = 16.sp),
                                decorationBox = { inner ->
                                    if (draft.summary.isEmpty()) Text(tr("Add Summary (Optional)"), color = TextSecondary, fontSize = 16.sp)
                                    inner()
                                },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                            )
                            Spacer(Modifier.height(14.dp))
                        }
                        items(draft.comparisons.size) { index ->
                            val c = draft.comparisons[index]
                            ComparisonBlock(
                                number = index + 1,
                                comparison = c,
                                onPick = { before -> picker = index to before },
                                onClear = { before ->
                                    update(draft.copy(comparisons = draft.comparisons.mapIndexed { i, old ->
                                        if (i != index) old else if (before) old.copy(beforeUri = null) else old.copy(afterUri = null)
                                    }))
                                },
                                onNote = { before, text ->
                                    update(draft.copy(comparisons = draft.comparisons.mapIndexed { i, old ->
                                        if (i != index) old else if (before) old.copy(beforeNote = text) else old.copy(afterNote = text)
                                    }))
                                },
                                onDelete = { deleting = index }
                            )
                        }
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 50.dp, vertical = 20.dp)
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SurfaceSubtle)
                                    .dashedBorder(Color(0xFFC3C8D1), 12.dp)
                                    .clickable { update(draft.copy(comparisons = draft.comparisons + Comparison())) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(tr("+ Add Comparison Group"), color = BrandNavy, fontSize = 15.sp)
                            }
                        }
                    }
                }
                ReportPageBadge()
            }
            if (draft.comparisons.any { it.hasPhoto }) {
                ReportActionBar(onSavePdf = { export("pdf") }, onSaveImage = { export("image") }, onShare = { export("share") })
            }
        }
    }

    picker?.let { (index, before) ->
        ReportPhotoPicker(
            container = container,
            maxCount = 1,
            single = true,
            excluded = emptySet(),
            onDone = { picked ->
                picker = null
                val uri = picked.firstOrNull()?.uriString ?: return@ReportPhotoPicker
                update(draft.copy(comparisons = draft.comparisons.mapIndexed { i, old ->
                    if (i != index) old else if (before) old.copy(beforeUri = uri) else old.copy(afterUri = uri)
                }))
            },
            onDismiss = { picker = null }
        )
    }

    deleting?.let { index ->
        AppPopup(
            icon = AppIcon.Warning,
            title = tr("Delete comparison?"),
            onDismiss = { deleting = null },
            primaryText = tr("Delete"),
            onPrimary = {
                deleting = null
                val rest = draft.comparisons.filterIndexed { i, _ -> i != index }
                update(draft.copy(comparisons = rest.ifEmpty { listOf(Comparison()) }))
            }
        ) {
            PopupText(tr("Are you sure you want to delete this %1\$s comparison?").replace("%1\$s", "${tr("Comparison")} ${index + 1}"))
        }
    }

    pendingDraft?.let { saved ->
        ContinueReportSheet(
            onContinue = { pendingDraft = null; draft = saved; unsaved = saved.hasContent },
            onStartNew = { pendingDraft = null; scope.launch { container.reports.saveBeforeAfterDraft(null) } },
            onCancel = { pendingDraft = null; onBack() }
        )
    }

    if (askDiscard) {
        DiscardReportPopup(
            onDiscard = {
                askDiscard = false
                scope.launch { container.reports.saveBeforeAfterDraft(null) }
                onBack()
            },
            onDismiss = { askDiscard = false }
        )
    }

    editing?.let { field ->
        val current = settings ?: BeforeAfterSettings()
        val (title, value) = when (field) {
            "company" -> "Company / Organization Name" to current.companyName
            "title" -> "Report Title" to current.title
            else -> "Prepared by" to current.preparedBy
        }
        ReportTextPopup(
            title = title,
            initial = value,
            requiredMessage = if (field == "title") "Enter report title" else null,
            onSave = { v ->
                editing = null
                updateSettings(
                    when (field) {
                        "company" -> current.copy(companyName = v, showCompany = v.isNotBlank())
                        "title" -> current.copy(title = v, showTitle = true)
                        else -> current.copy(preparedBy = v, showPreparedBy = v.isNotBlank())
                    }
                )
            },
            onDismiss = { editing = null }
        )
    }

    busy?.let { BusyOverlay(tr(it)) }
}

@Composable
private fun BeforeAfterHeader(settings: BeforeAfterSettings?, defaultLogo: String?, onEditSettings: () -> Unit) {
    val s = settings ?: return
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Row(Modifier.weight(1f).clickable(onClick = onEditSettings), verticalAlignment = Alignment.CenterVertically) {
            val logo = s.logoUri ?: defaultLogo
            if (s.showLogo) {
                if (logo != null) AsyncImage(model = logo, contentDescription = tr("Logo"), contentScale = ContentScale.Crop, modifier = Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)))
                else GpsAppLogoBadge(size = 42.dp)
            } else {
                // Placeholder that leads to the settings, like the reference app.
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)).background(SurfaceSubtle), contentAlignment = Alignment.Center) {
                    Icon(AppIcons.Plus, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = if (s.showCompany && s.companyName.isNotBlank()) s.companyName else tr("Company Name"),
                color = if (s.showCompany && s.companyName.isNotBlank()) BrandNavy else TextSecondary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
        }
        Text(ReportExports.reportDate(), color = BrandNavy, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End, modifier = Modifier.widthIn(max = 170.dp))
    }
    if (s.showTitle && s.title.isNotBlank()) {
        Spacer(Modifier.height(12.dp))
        Text(s.title, color = BrandNavy, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
    Spacer(Modifier.height(10.dp))
    HorizontalDivider(color = BrandYellow, thickness = 1.5.dp)
}

@Composable
private fun ComparisonBlock(
    number: Int,
    comparison: Comparison,
    onPick: (Boolean) -> Unit,
    onClear: (Boolean) -> Unit,
    onNote: (Boolean, String) -> Unit,
    onDelete: () -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(bottom = 18.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Comparison") + " $number", color = BrandNavy, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            IconButton(onClick = onDelete) { Icon(MediaIcons.Delete, contentDescription = tr("Delete"), tint = BrandNavy) }
        }
        HorizontalDivider(color = DividerLight)
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            listOf(true, false).forEach { before ->
                Column(Modifier.weight(1f)) {
                    ComparisonTile(
                        uri = if (before) comparison.beforeUri else comparison.afterUri,
                        before = before,
                        onClick = { onPick(before) },
                        onClear = { onClear(before) }
                    )
                    val note = if (before) comparison.beforeNote else comparison.afterNote
                    BasicTextField(
                        value = note,
                        onValueChange = { if (it.length <= 200) onNote(before, it) },
                        textStyle = TextStyle(color = BrandNavy, fontSize = 14.sp, textAlign = TextAlign.Center),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.Center) {
                                if (note.isEmpty()) Text(tr("Add a description (optional)"), color = TextSecondary, fontSize = 14.sp, textAlign = TextAlign.Center)
                                inner()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ComparisonTile(uri: String?, before: Boolean, onClick: () -> Unit, onClear: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.95f)
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceSubtle)
            .dashedBorder(Color(0xFFC3C8D1), 10.dp)
            .clickable(onClick = onClick)
    ) {
        if (uri != null) {
            AsyncImage(model = uri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            Box(
                modifier = Modifier.align(Alignment.TopStart).padding(6.dp).size(28.dp).clip(CircleShape).background(Color(0xCC0F1A38)).clickable(onClick = onClear),
                contentAlignment = Alignment.Center
            ) {
                Icon(MediaIcons.Delete, contentDescription = tr("Delete"), tint = Color.White, modifier = Modifier.size(16.dp))
            }
        } else {
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(38.dp).clip(CircleShape).background(Color(0xFF6B7280)), contentAlignment = Alignment.Center) {
                    Icon(AppIcons.Plus, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.height(10.dp))
                Text(tr("Tap to add"), color = TextSecondary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Text(
            text = tr(if (before) "Before" else "After"),
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(if (before) TagRed else TagGreen)
                .padding(horizontal = 12.dp, vertical = 3.dp)
        )
    }
}

private fun Modifier.dashedBorder(color: Color, radius: Dp): Modifier = drawBehind {
    drawRoundRect(
        color = color,
        cornerRadius = CornerRadius(radius.toPx()),
        style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())))
    )
}

// ======================================================================= KMZ / KML

@Composable
fun GeoExportScreen(container: AppContainer, kind: GeoExportKind, onBack: () -> Unit, onOpenHistory: () -> Unit) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    val scope = rememberCoroutineScope()
    var photos by remember { mutableStateOf<List<CapturedMediaItem>?>(null) }
    var chosen by remember { mutableStateOf(listOf<CapturedMediaItem>()) }
    var includeRoute by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var exported by remember { mutableStateOf<File?>(null) }
    var hasAccess by remember { mutableStateOf(hasMediaReadAccess(context)) }
    var reload by remember { mutableIntStateOf(0) }
    val requestAccess = rememberMediaAccessRequest { granted -> hasAccess = granted; reload++ }
    val folder by container.preferences.storageFolderName.collectAsState(initial = "GPS Map Camera")

    LaunchedEffect(reload) {
        photos = loadReportPhotos(container).filter { it.latitude != null && it.longitude != null }
    }

    ReportScaffold {
        ReportTopBar("Select Photos", onBack) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, ReportCardBorder, RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenHistory)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(SettingsIcons.Reports, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Reports"), color = BrandNavy, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp)) {
            val list = photos
            val header: @Composable () -> Unit = {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, ReportCardBorder, RoundedCornerShape(16.dp))
                            .background(SurfaceSubtle)
                            .clickable { includeRoute = !includeRoute }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(tr("Include Route Line"), color = BrandNavy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(tr("Connect selected photos with a line in Google Earth"), color = TextSecondary, fontSize = 13.5.sp)
                        }
                        Switch(
                            checked = includeRoute,
                            onCheckedChange = { includeRoute = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White, checkedTrackColor = BrandYellow, checkedBorderColor = BrandYellow,
                                uncheckedThumbColor = Color.White, uncheckedTrackColor = Color(0xFFB9BEC8), uncheckedBorderColor = Color(0xFFB9BEC8)
                            )
                        )
                    }
                    if (!hasAccess) {
                        Text(
                            text = tr("Please allow access to the “GPS Map Camera” folder so you can choose photos for your report."),
                            color = TextSecondary,
                            fontSize = 13.5.sp,
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(12.dp)).background(SurfaceSubtle).clickable(onClick = requestAccess).padding(12.dp)
                        )
                    }
                }
            }
            when {
                list == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { AnimatedLogoLoader() }
                list.isEmpty() -> Column(Modifier.fillMaxSize()) {
                    header()
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(tr("Capture your first photo, then return here to create your report."), color = TextSecondary, fontSize = 15.sp, textAlign = TextAlign.Center)
                    }
                }
                else -> DatedPhotoGrid(
                    photos = list,
                    selected = chosen,
                    columns = 4,
                    modifier = Modifier.fillMaxSize(),
                    header = header,
                    bottomSpace = 90.dp,
                    onToggle = { item ->
                        chosen = when {
                            chosen.any { it.uriString == item.uriString } -> chosen.filterNot { it.uriString == item.uriString }
                            chosen.size >= ReportExports.MAX_GEO_EXPORT_PHOTOS -> { toast(context, language, "Export can include up to 100 photos only."); chosen }
                            else -> chosen + item
                        }
                    }
                )
            }
            if (chosen.isNotEmpty()) {
                PopupButton(
                    text = tr("Export ${kind.label}") + " (${chosen.size})",
                    onClick = {
                        scope.launch {
                            busy = true
                            try {
                                exported = ReportExports.exportGeo(context, kind, chosen, includeRoute, folder)
                                chosen = emptyList()
                            } catch (e: Exception) {
                                AppAnalytics.nonFatal(e, "geo_export")
                                toast(context, language, "Failed to save ${kind.label} Report")
                            } finally {
                                busy = false
                            }
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 8.dp, vertical = 14.dp)
                )
            }
        }
    }

    exported?.let { file ->
        AppPopup(
            icon = AppIcon.MapType,
            title = tr("${kind.label} Report"),
            onDismiss = { exported = null },
            secondaryText = tr("Close")
        ) {
            PopupText(tr("${kind.label} Report saved to Documents/%s/${kind.folder}").replace("%s", folder))
            PopupButton(tr("Open"), onClick = { openGeoFile(context, language, file, kind) }, modifier = Modifier.fillMaxWidth())
            PopupButton(tr("Share"), onClick = { shareFile(context, file, kind.mimeType) }, style = PopupButtonStyle.SECONDARY, modifier = Modifier.fillMaxWidth())
        }
    }

    if (busy) BusyOverlay(tr("Preparing your ${kind.label} report…"))
}

private fun openGeoFile(context: Context, language: String, file: File, kind: GeoExportKind) {
    val intent = Intent(Intent.ACTION_VIEW)
        .setDataAndType(ReportExports.shareUri(context, file), kind.mimeType)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        toast(context, language, "Please install Google Earth to view this report")
    }
}

@Composable
fun GeoExportHistoryScreen(container: AppContainer, kind: GeoExportKind, onBack: () -> Unit) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    val scope = rememberCoroutineScope()
    var files by remember { mutableStateOf<List<GeoExportFile>?>(null) }
    var reload by remember { mutableIntStateOf(0) }
    var deleting by remember { mutableStateOf<GeoExportFile?>(null) }
    val folder by container.preferences.storageFolderName.collectAsState(initial = "GPS Map Camera")
    LaunchedEffect(reload) { files = ReportExports.exportedFiles(context, kind) }

    ReportScaffold {
        ReportTopBar("${kind.label} Report", onBack)
        val list = files
        when {
            list == null -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { AnimatedLogoLoader() }
            list.isEmpty() -> Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                GeoFileBadge(kind, Modifier.size(width = 120.dp, height = 130.dp))
                Spacer(Modifier.height(16.dp))
                Text(tr("No reports exported yet"), color = BrandNavy, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(tr("Export your first report to see it here."), color = TextSecondary, fontSize = 15.sp)
            }
            else -> LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(vertical = 8.dp)) {
                items(list, key = { it.file.absolutePath }) { export ->
                    var menu by remember { mutableStateOf(false) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openGeoFile(context, language, export.file, kind) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GeoFileBadge(kind, Modifier.size(width = 48.dp, height = 54.dp), small = true)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(export.name, color = BrandNavy, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                ReportExports.reportDate(export.modifiedMs) + "  •  " + Formatter.formatShortFileSize(context, export.sizeBytes),
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                        Box {
                            IconButton(onClick = { menu = true }) { Icon(MediaIcons.MoreVert, contentDescription = tr("More"), tint = BrandNavy) }
                            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, containerColor = SurfaceLight) {
                                DropdownMenuItem(text = { Text(tr("Open")) }, onClick = { menu = false; openGeoFile(context, language, export.file, kind) })
                                DropdownMenuItem(text = { Text(tr("Share")) }, onClick = { menu = false; shareFile(context, export.file, kind.mimeType) })
                                DropdownMenuItem(text = { Text(tr("Delete"), color = DestructiveRed) }, onClick = { menu = false; deleting = export })
                            }
                        }
                    }
                    HorizontalDivider(color = DividerLight, modifier = Modifier.padding(start = 78.dp))
                }
            }
        }
    }

    deleting?.let { export ->
        AppPopup(
            icon = AppIcon.Warning,
            title = tr("Delete?"),
            onDismiss = { deleting = null },
            primaryText = tr("Delete"),
            onPrimary = {
                deleting = null
                scope.launch {
                    val ok = ReportExports.deleteGeoExport(context, export, folder)
                    toast(context, language, if (ok) "Report deleted successfully" else "Failed to delete report")
                    reload++
                }
            }
        ) {
            PopupText(export.name)
        }
    }
}

/** Sheet of paper with a coloured KMZ or KML label, for the export history. */
@Composable
private fun GeoFileBadge(kind: GeoExportKind, modifier: Modifier, small: Boolean = false) {
    val color = if (kind == GeoExportKind.KMZ) Color(0xFF22C55E) else Color(0xFFB8501F)
    Box(modifier) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val fold = w * 0.18f
            val left = w * 0.22f
            drawPath(Path().apply {
                moveTo(left, 0f); lineTo(w - fold, 0f); lineTo(w, fold); lineTo(w, h); lineTo(left, h); close()
            }, Color(0xFFFDF0F2))
            drawPath(Path().apply { moveTo(w - fold, 0f); lineTo(w - fold, fold); lineTo(w, fold); close() }, Color(0xFFE9E2F4))
            repeat(3) { i -> drawRoundRect(Color(0xFFD9CCEB), Offset(left + w * 0.14f, h * (0.14f + i * 0.09f)), Size(w * 0.4f, h * 0.035f), CornerRadius(2f)) }
            drawRoundRect(color.copy(alpha = 0.75f), Offset(0f, h * 0.42f), Size(w * 0.3f, h * 0.34f), CornerRadius(6.dp.toPx()))
            drawRoundRect(color, Offset(0f, h * 0.48f), Size(w * 0.86f, h * 0.34f), CornerRadius(6.dp.toPx()))
        }
        Text(
            text = kind.label,
            color = if (kind == GeoExportKind.KMZ) BrandNavy else Color.White,
            fontSize = if (small) 11.sp else 26.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = if (small) 6.dp else 16.dp, bottom = if (small) 12.dp else 28.dp)
        )
    }
}
