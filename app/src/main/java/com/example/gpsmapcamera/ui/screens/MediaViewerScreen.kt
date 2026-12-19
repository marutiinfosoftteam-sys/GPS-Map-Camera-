package com.example.gpsmapcamera.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.RectF
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import android.widget.Toast
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.gpsmapcamera.AppContainer
import com.example.gpsmapcamera.data.media.MediaDetail
import com.example.gpsmapcamera.data.model.CapturedMediaItem
import com.example.gpsmapcamera.ui.components.AppIcon
import com.example.gpsmapcamera.ui.components.AppIcons
import com.example.gpsmapcamera.ui.components.AppPopup
import com.example.gpsmapcamera.ui.components.MediaIcons
import com.example.gpsmapcamera.ui.components.MenuShape
import com.example.gpsmapcamera.ui.components.PopupText
import com.example.gpsmapcamera.ui.components.PopupTextField
import com.example.gpsmapcamera.ui.components.rememberMediaChanges
import com.example.gpsmapcamera.ui.localization.LocalUiLanguage
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.localization.translateUi
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.BrandYellow
import com.example.gpsmapcamera.ui.theme.DividerLight
import com.example.gpsmapcamera.ui.theme.OnBrandYellow
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import com.example.gpsmapcamera.ui.theme.TextSecondary
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

/** What the viewer shows: a list of files and where to start. Set right before opening it. */
class ViewerSession(val items: List<CapturedMediaItem>, val startIndex: Int)

/** Full-screen photo and video viewer with share, delete and the More menu. */
@Composable
fun MediaViewerScreen(
    container: AppContainer,
    session: ViewerSession?,
    onBack: () -> Unit,
    onOpenGallery: () -> Unit
) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    val scope = rememberCoroutineScope()
    val changes = rememberMediaChanges()
    val items = remember(session) { mutableStateListOf<CapturedMediaItem>().apply { addAll(session?.items.orEmpty()) } }
    val pager = rememberPagerState(
        initialPage = (session?.startIndex ?: 0).coerceIn(0, (items.size - 1).coerceAtLeast(0)),
        pageCount = { items.size }
    )
    val current = items.getOrNull(pager.currentPage)
    val locale = remember(language) { Locale.forLanguageTag(language) }

    var showMenu by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var folderAction by remember { mutableStateOf<FolderAction?>(null) }
    var renaming by remember { mutableStateOf(false) }
    var details by remember { mutableStateOf<List<MediaDetail>?>(null) }
    var zoomed by remember { mutableStateOf(false) }

    LaunchedEffect(items.isEmpty()) { if (items.isEmpty()) onBack() }
    LaunchedEffect(pager.currentPage) { zoomed = false }
    BackHandler(onBack = onBack)

    fun toast(text: String) = Toast.makeText(context, translateUi(language, text), Toast.LENGTH_SHORT).show()

    /** Reads the file again after it was renamed or moved. */
    suspend fun reload(item: CapturedMediaItem) {
        val storageFolder = container.preferences.currentStorageFolder()
        val fresh = container.mediaStorage.queryCapturedMedia(storageFolder).firstOrNull { it.uriString == item.uriString }
        val index = items.indexOfFirst { it.uriString == item.uriString }
        if (index >= 0) {
            if (fresh != null) items[index] = fresh.copy(latitude = item.latitude, longitude = item.longitude, addressSummary = item.addressSummary)
            else items.removeAt(index)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .safeDrawingPadding()
    ) {
        Column(Modifier.fillMaxSize()) {
            // Top bar: back, date and time of the file, gallery.
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(AppIcons.BackArrow, contentDescription = tr("Back"), tint = Color.White)
                }
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    if (current != null) {
                        val date = Date(current.dateAddedSeconds * 1000L)
                        Text(
                            SimpleDateFormat("d MMMM, yyyy", locale).format(date),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(SimpleDateFormat("h:mm a", locale).format(date), color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                    }
                }
                IconButton(onClick = onOpenGallery) {
                    Icon(MediaIcons.Gallery, contentDescription = tr("Gallery"), tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }

            HorizontalPager(
                state = pager,
                key = { items.getOrNull(it)?.uriString ?: it },
                userScrollEnabled = !zoomed,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) { page ->
                val item = items.getOrNull(page) ?: return@HorizontalPager
                when {
                    item.isReportPdf -> ReportPage(item)
                    item.isVideo -> VideoPage(item, isCurrent = page == pager.currentPage)
                    else -> ZoomablePhoto(item, onZoomChanged = { if (page == pager.currentPage) zoomed = it })
                }
            }

            // Bottom bar: share, delete, more.
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ViewerAction(MediaIcons.Share, tr("Share")) {
                    current?.let { shareMediaUri(context, Uri.parse(it.uriString), it.mimeType) }
                }
                ViewerAction(MediaIcons.Delete, tr("Delete")) { if (current != null) confirmDelete = true }
                Box {
                    ViewerAction(MediaIcons.MoreVert, tr("More")) { if (current != null) showMenu = true }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        shape = MenuShape,
                        containerColor = SurfaceLight,
                        tonalElevation = 0.dp,
                        shadowElevation = 10.dp,
                        modifier = Modifier.width(212.dp)
                    ) {
                        val item = current
                        if (item != null && !item.isReportPdf) {
                            ViewerMenuItem(MediaIcons.Copy, tr("Copy to")) { showMenu = false; folderAction = FolderAction.COPY }
                            ViewerMenuItem(MediaIcons.Move, tr("Move to")) { showMenu = false; folderAction = FolderAction.MOVE }
                        }
                        if (item != null) {
                            ViewerMenuItem(MediaIcons.Edit, tr("Rename")) { showMenu = false; renaming = true }
                        }
                        if (item != null && !item.isVideo && !item.isReportPdf) {
                            ViewerMenuDivider()
                            ViewerMenuItem(MediaIcons.Wallpaper, tr("Set as…")) {
                                showMenu = false
                                setPhotoAs(context, Uri.parse(item.uriString), translateUi(language, "Set as…"))
                            }
                            ViewerMenuItem(MediaIcons.Print, tr("Print")) {
                                showMenu = false
                                printPhoto(context, Uri.parse(item.uriString), item.displayName) { toast("Couldn't print this photo") }
                            }
                        }
                        if (item != null) {
                            ViewerMenuDivider()
                            ViewerMenuItem(MediaIcons.Info, tr("Info")) {
                                showMenu = false
                                scope.launch { details = container.mediaStorage.readDetails(item) }
                            }
                        }
                    }
                }
            }
        }
    }

    val item = current
    if (confirmDelete && item != null) {
        AppPopup(
            icon = AppIcon.Warning,
            title = tr("Delete 1 item?"),
            onDismiss = { confirmDelete = false },
            primaryText = tr("Delete"),
            onPrimary = {
                confirmDelete = false
                changes.delete({ container.mediaStorage.deleteMediaItem(item) }) { deleted ->
                    if (deleted) {
                        items.remove(item)
                        toast("Deleted")
                    } else {
                        toast("Couldn't delete this file")
                    }
                }
            }
        ) {
            PopupText(tr("Are you sure you want to delete?"))
        }
    }

    folderAction?.let { action ->
        if (item == null) return@let
        FolderPickerPopup(
            container = container,
            title = tr(if (action == FolderAction.COPY) "Copy to" else "Move to"),
            excludeFolder = item.folder.takeIf { action == FolderAction.MOVE },
            onDismiss = { folderAction = null },
            onPick = { folder ->
                folderAction = null
                scope.launch {
                    val storageFolder = container.preferences.currentStorageFolder()
                    if (action == FolderAction.COPY) {
                        val copied = container.mediaStorage.copyToFolder(item, storageFolder, folder)
                        toast(if (copied) "Copied" else "Couldn't copy this file")
                    } else {
                        changes.apply({ container.mediaStorage.moveToFolder(item, storageFolder, folder) }) { moved ->
                            toast(if (moved) "Moved" else "Couldn't move this file")
                            if (moved) scope.launch { reload(item) }
                        }
                    }
                }
            }
        )
    }

    if (renaming && item != null) {
        var name by remember(item) { mutableStateOf(item.displayName.substringBeforeLast('.')) }
        AppPopup(
            icon = AppIcon.FileName,
            title = tr("Rename"),
            onDismiss = { renaming = false },
            primaryText = tr("Rename"),
            primaryEnabled = name.isNotBlank(),
            onPrimary = {
                renaming = false
                changes.apply({ container.mediaStorage.rename(item, name) }) { renamed ->
                    if (renamed) scope.launch { reload(item) } else toast("Couldn't rename this file")
                }
            }
        ) {
            PopupTextField(AppIcon.FileName, name, { name = it }, label = tr("Rename File"))
        }
    }

    details?.let { rows ->
        AppPopup(
            icon = AppIcon.Info,
            title = tr("Info"),
            onDismiss = { details = null },
            secondaryText = tr("Close")
        ) {
            rows.forEach { row ->
                Row(Modifier.fillMaxWidth()) {
                    Text(
                        tr(row.label) + ":",
                        color = TextSecondary,
                        fontSize = 13.5.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(96.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(row.value, color = BrandNavy, fontSize = 13.5.sp, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private enum class FolderAction { COPY, MOVE }

@Composable
private fun ViewerAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(56.dp)) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(26.dp))
    }
}

@Composable
private fun ViewerMenuItem(icon: ImageVector, text: String, onClick: () -> Unit) {
    DropdownMenuItem(
        leadingIcon = { Icon(icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(22.dp)) },
        text = { Text(text, color = BrandNavy, fontSize = 15.sp, fontWeight = FontWeight.Medium) },
        contentPadding = PaddingValues(horizontal = 18.dp),
        onClick = onClick
    )
}

@Composable
private fun ViewerMenuDivider() = HorizontalDivider(color = DividerLight, modifier = Modifier.padding(vertical = 4.dp))

/** Photo that zooms with two fingers or a double tap; with one finger the pager turns pages. */
@Composable
private fun ZoomablePhoto(item: CapturedMediaItem, onZoomChanged: (Boolean) -> Unit) {
    var scale by remember(item.uriString) { mutableFloatStateOf(1f) }
    var offset by remember(item.uriString) { mutableStateOf(Offset.Zero) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    fun clamp(o: Offset): Offset {
        val maxX = (scale - 1f) * size.width / 2f
        val maxY = (scale - 1f) * size.height / 2f
        return Offset(o.x.coerceIn(-maxX, maxX), o.y.coerceIn(-maxY, maxY))
    }
    fun setScale(value: Float) {
        scale = value.coerceIn(1f, 5f)
        offset = if (scale == 1f) Offset.Zero else clamp(offset)
        onZoomChanged(scale > 1f)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { size = it }
            .pointerInput(item.uriString) {
                detectTapGestures(onDoubleTap = { setScale(if (scale > 1f) 1f else 2.5f) })
            }
            .pointerInput(item.uriString) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val fingers = event.changes.count { it.pressed }
                        if (fingers >= 2 || scale > 1f) {
                            setScale(scale * event.calculateZoom())
                            offset = clamp(offset + event.calculatePan())
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        }
                    } while (event.changes.any { it.pressed })
                }
            },
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = item.uriString,
            contentDescription = item.displayName,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(scaleX = scale, scaleY = scale, translationX = offset.x, translationY = offset.y)
        )
    }
}

/** A frame of the video with a play button; it plays right here, tap to pause. */
@Composable
private fun VideoPage(item: CapturedMediaItem, isCurrent: Boolean) {
    var playing by remember(item.uriString) { mutableStateOf(false) }
    var paused by remember(item.uriString) { mutableStateOf(false) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var ratio by remember(item.uriString) { mutableFloatStateOf(0f) }
    LaunchedEffect(isCurrent) { if (!isCurrent) playing = false }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (playing) {
            // A TextureView draws inside the layout; a VideoView's surface would sit behind the black screen.
            AndroidView(
                factory = { ctx ->
                    TextureView(ctx).apply {
                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                            override fun onSurfaceTextureAvailable(texture: SurfaceTexture, width: Int, height: Int) {
                                val mp = MediaPlayer()
                                player = mp
                                runCatching {
                                    mp.setDataSource(ctx, Uri.parse(item.uriString))
                                    mp.setSurface(Surface(texture))
                                    mp.setOnVideoSizeChangedListener { _, w, h -> if (w > 0 && h > 0) ratio = w.toFloat() / h }
                                    mp.setOnPreparedListener { it.start() }
                                    mp.setOnCompletionListener { playing = false }
                                    mp.setOnErrorListener { _, _, _ -> playing = false; true }
                                    mp.prepareAsync()
                                }.onFailure { playing = false }
                            }

                            override fun onSurfaceTextureSizeChanged(texture: SurfaceTexture, width: Int, height: Int) = Unit

                            override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean {
                                player?.release()
                                player = null
                                return true
                            }

                            override fun onSurfaceTextureUpdated(texture: SurfaceTexture) = Unit
                        }
                    }
                },
                modifier = Modifier
                    .then(if (ratio > 0f) Modifier.aspectRatio(ratio) else Modifier.fillMaxSize())
                    .clickable {
                        val mp = player ?: return@clickable
                        runCatching {
                            if (mp.isPlaying) { mp.pause(); paused = true } else { mp.start(); paused = false }
                        }
                    }
            )
            if (paused) PlayButton { runCatching { player?.start() }; paused = false }
        } else {
            AsyncImage(
                model = item.uriString,
                contentDescription = item.displayName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
            PlayButton { paused = false; playing = true }
        }
    }
}

@Composable
private fun PlayButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(68.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(MediaIcons.Play, contentDescription = tr("Play"), tint = Color.White, modifier = Modifier.size(40.dp))
    }
}

@Composable
private fun ReportPage(item: CapturedMediaItem) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(MediaIcons.Pdf, contentDescription = null, tint = Color(0xFFE5534B), modifier = Modifier.size(96.dp))
        Spacer(Modifier.height(16.dp))
        Text(item.displayName, color = Color.White, fontSize = 15.sp, textAlign = TextAlign.Center, maxLines = 3, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(20.dp))
        Text(
            text = tr("Open"),
            color = OnBrandYellow,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(BrandYellow)
                .clickable {
                    val intent = Intent(Intent.ACTION_VIEW)
                        .setDataAndType(Uri.parse(item.uriString), "application/pdf")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    try {
                        context.startActivity(Intent.createChooser(intent, item.displayName))
                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(context, translateUi(language, "No app found to open this file"), Toast.LENGTH_SHORT).show()
                    }
                }
                .padding(horizontal = 28.dp, vertical = 12.dp)
        )
    }
}

/** The app's folders with how many files each holds, to copy or move a file into. */
@Composable
fun FolderPickerPopup(
    container: AppContainer,
    title: String,
    excludeFolder: String?,
    onDismiss: () -> Unit,
    onPick: (String) -> Unit
) {
    val storageFolder by container.preferences.storageFolderName.collectAsState(initial = "GPS Map Camera")
    val folders by container.preferences.subfolders.collectAsState(initial = emptyList())
    var counts by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    LaunchedEffect(storageFolder) {
        counts = container.mediaStorage.queryCapturedMedia(storageFolder)
            .filter { !it.isReportPdf }
            .groupingBy { it.folder }
            .eachCount()
    }
    AppPopup(icon = AppIcon.Folder, title = title, onDismiss = onDismiss) {
        (folders + counts.keys).distinct().filter { it != excludeFolder }.forEach { folder ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onPick(folder) }
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FolderBadge(Modifier.size(40.dp))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(folder, color = BrandNavy, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(itemCountText(counts[folder] ?: 0), color = TextSecondary, fontSize = 12.5.sp)
                }
            }
        }
    }
}

@Composable
fun itemCountText(count: Int): String =
    if (count == 1) tr("1 item") else tr("%d items").replace("%d", count.toString())

/** "Set as": wallpaper, contact photo and so on, offered by the phone's own apps. */
private fun setPhotoAs(context: Context, uri: Uri, title: String) {
    val intent = Intent(Intent.ACTION_ATTACH_DATA)
        .setDataAndType(uri, "image/jpeg")
        .putExtra("mimeType", "image/jpeg")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    runCatching { context.startActivity(Intent.createChooser(intent, title)) }
}

/** Sends the photo to Android's print service, scaled to fit the page. */
private fun printPhoto(context: Context, uri: Uri, name: String, onError: () -> Unit) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return onError()
    val adapter = object : PrintDocumentAdapter() {
        private var attributes: PrintAttributes? = null

        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback,
            extras: Bundle?
        ) {
            attributes = newAttributes
            if (cancellationSignal?.isCanceled == true) return callback.onLayoutCancelled()
            val info = PrintDocumentInfo.Builder(name)
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_PHOTO)
                .setPageCount(1)
                .build()
            callback.onLayoutFinished(info, oldAttributes != newAttributes)
        }

        override fun onWrite(
            pages: Array<out PageRange>?,
            destination: ParcelFileDescriptor,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback
        ) {
            val bitmap = loadForPrint(context, uri) ?: return callback.onWriteFailed("Unreadable photo")
            val document = PrintedPdfDocument(context, attributes ?: PrintAttributes.Builder().build())
            try {
                val page = document.startPage(0)
                val content = page.info.contentRect
                val scale = minOf(content.width().toFloat() / bitmap.width, content.height().toFloat() / bitmap.height)
                val w = bitmap.width * scale
                val h = bitmap.height * scale
                val left = content.left + (content.width() - w) / 2f
                val top = content.top + (content.height() - h) / 2f
                val matrix = Matrix().apply { setRectToRect(RectF(0f, 0f, bitmap.width.toFloat(), bitmap.height.toFloat()), RectF(left, top, left + w, top + h), Matrix.ScaleToFit.CENTER) }
                page.canvas.drawBitmap(bitmap, matrix, null)
                document.finishPage(page)
                FileOutputStream(destination.fileDescriptor).use { document.writeTo(it) }
                callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: Exception) {
                callback.onWriteFailed(e.message)
            } finally {
                document.close()
                bitmap.recycle()
            }
        }
    }
    runCatching { printManager.print(name, adapter, PrintAttributes.Builder().build()) }.onFailure { onError() }
}

/** Photo small enough for printing without running out of memory (about 2400 px on the long side). */
private fun loadForPrint(context: Context, uri: Uri): Bitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 2400) sample *= 2
    context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
    }
}.getOrNull()
