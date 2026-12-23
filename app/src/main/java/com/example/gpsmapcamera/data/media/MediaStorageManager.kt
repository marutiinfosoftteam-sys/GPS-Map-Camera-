package com.example.gpsmapcamera.data.media

import com.example.gpsmapcamera.data.analytics.AppAnalytics
import android.app.RecoverableSecurityException
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.IntentSender
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import com.example.gpsmapcamera.data.local.MediaLocationIndex
import com.example.gpsmapcamera.data.model.CapturedMediaItem
import com.example.gpsmapcamera.data.model.DEFAULT_SUBFOLDER
import com.example.gpsmapcamera.data.model.LocationData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Outcome of changing a saved file. */
sealed class MediaChange {
    object Done : MediaChange()

    /**
     * Android protects files this installation didn't save (for example after the app was
     * reinstalled); the user has to confirm in a system dialog first.
     */
    class NeedsAccess(val request: IntentSender) : MediaChange()

    object Failed : MediaChange()
}

/** One line of the Info sheet. */
data class MediaDetail(val label: String, val value: String)

class MediaStorageManager(private val context: Context) {

    private val appContext = context.applicationContext
    private val locationIndex = MediaLocationIndex(appContext)

    /** Saves an edited (stamped) photo and carries over the camera's own EXIF data from [sourceJpeg]. */
    suspend fun saveBitmapPhoto(
        bitmap: Bitmap,
        sourceJpeg: ByteArray,
        baseFileName: String,
        folderName: String,
        location: LocationData,
        timestampMs: Long,
        jpegQuality: Int,
        preferSdCard: Boolean
    ): Uri? = savePhotoFile(baseFileName, folderName, location, preferSdCard) { file ->
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, jpegQuality.coerceIn(1, 100), out)
        }
        writeExifMetadata(file, location, timestampMs) { exif ->
            val source = ExifInterface(ByteArrayInputStream(sourceJpeg))
            for (tag in CAMERA_EXIF_TAGS) source.getAttribute(tag)?.let { exif.setAttribute(tag, it) }
            exif.setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL.toString())
        }
    }

    /** Saves the camera's JPEG data as it is; only metadata is added. */
    suspend fun saveJpegBytes(
        bytes: ByteArray,
        rotationDegrees: Int,
        baseFileName: String,
        folderName: String,
        location: LocationData,
        timestampMs: Long,
        preferSdCard: Boolean
    ): Uri? = savePhotoFile(baseFileName, folderName, location, preferSdCard) { file ->
        file.writeBytes(bytes)
        writeExifMetadata(file, location, timestampMs) { exif ->
            val orientation = when (rotationDegrees) {
                90 -> ExifInterface.ORIENTATION_ROTATE_90
                180 -> ExifInterface.ORIENTATION_ROTATE_180
                270 -> ExifInterface.ORIENTATION_ROTATE_270
                else -> ExifInterface.ORIENTATION_NORMAL
            }
            exif.setAttribute(ExifInterface.TAG_ORIENTATION, orientation.toString())
        }
    }

    /** [folderName] is "storage folder/folder", e.g. "GPS Map Camera/Site 1". */
    private suspend fun savePhotoFile(
        baseFileName: String,
        folderName: String,
        location: LocationData,
        preferSdCard: Boolean,
        write: (File) -> Unit
    ): Uri? = withContext(Dispatchers.IO) {
        val fileName = "$baseFileName.jpg"
        val tempFile = File.createTempFile("photo_", ".jpg", appContext.cacheDir)
        try {
            write(tempFile)
            insertFileToMediaStore(
                sourceFile = tempFile,
                displayName = fileName,
                mimeType = "image/jpeg",
                relativeFolder = "${Environment.DIRECTORY_DCIM}/$folderName",
                isVideo = false,
                preferSdCard = preferSdCard
            )?.also { rememberLocation(it, isVideo = false, location = location) }
        } finally {
            tempFile.delete()
        }
    }

    /** Videos go to the same folder as photos: DCIM / storage folder / folder. */
    suspend fun saveVideoFile(
        sourceFile: File,
        baseFileName: String,
        folderName: String,
        location: LocationData,
        preferSdCard: Boolean
    ): Uri? = withContext(Dispatchers.IO) {
        insertFileToMediaStore(
            sourceFile = sourceFile,
            displayName = "$baseFileName.mp4",
            mimeType = "video/mp4",
            relativeFolder = "${Environment.DIRECTORY_DCIM}/$folderName",
            isVideo = true,
            preferSdCard = preferSdCard
        )?.also { rememberLocation(it, isVideo = true, location = location) }
    }

    /** True when a removable card is inserted that photos can be saved to. */
    fun hasSdCard(): Boolean = sdCardVolume() != null

    private fun sdCardVolume(): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        return runCatching {
            MediaStore.getExternalVolumeNames(appContext).firstOrNull { it != MediaStore.VOLUME_EXTERNAL_PRIMARY }
        }.getOrNull()
    }

    private fun mediaKey(id: Long, isVideo: Boolean) = if (isVideo) "video:$id" else "image:$id"

    private fun rememberLocation(uri: Uri, isVideo: Boolean, location: LocationData) {
        runCatching {
            locationIndex.put(
                mediaKey(ContentUris.parseId(uri), isVideo),
                MediaLocationIndex.Entry(
                    location.latitude.takeIf { location.hasCoordinates },
                    location.longitude.takeIf { location.hasCoordinates },
                    location.shortAddress
                )
            )
        }
    }

    /**
     * Adds the place to each photo and video. Files saved by earlier app versions are read once from
     * their own metadata and remembered.
     */
    suspend fun withLocations(items: List<CapturedMediaItem>): List<CapturedMediaItem> = withContext(Dispatchers.IO) {
        val known = runCatching { locationIndex.readAll() }.getOrDefault(emptyMap())
        items.map { item ->
            if (item.isReportPdf) return@map item
            val key = mediaKey(item.id, item.isVideo)
            val entry = known[key] ?: readLocationFromFile(item).also { found ->
                runCatching { locationIndex.put(key, found) }
            }
            item.copy(latitude = entry.latitude, longitude = entry.longitude, addressSummary = entry.place.ifBlank { null })
        }
    }

    private fun readLocationFromFile(item: CapturedMediaItem): MediaLocationIndex.Entry {
        val uri = Uri.parse(item.uriString)
        return runCatching {
            if (item.isVideo) {
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(appContext, uri)
                    // ISO 6709, e.g. "+21.1702+072.8311/"
                    val parts = Regex("[+-][0-9.]+")
                        .findAll(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_LOCATION).orEmpty())
                        .mapNotNull { it.value.toDoubleOrNull() }.toList()
                    MediaLocationIndex.Entry(parts.getOrNull(0), parts.getOrNull(1), "")
                } finally {
                    retriever.release()
                }
            } else {
                openOriginal(uri)?.use { stream ->
                    val exif = ExifInterface(stream)
                    val latLng = exif.latLong
                    val place = placeFromAddress(exif.getAttribute(ExifInterface.TAG_USER_COMMENT).orEmpty())
                    MediaLocationIndex.Entry(latLng?.get(0), latLng?.get(1), place)
                }
            }
        }.getOrNull() ?: MediaLocationIndex.Entry(null, null, "")
    }

    /** Reads a photo with its GPS data; Android removes it from other apps' files without this. */
    private fun openOriginal(uri: Uri) = runCatching {
        val original = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && uri.scheme == "content" &&
            uri.authority == MediaStore.AUTHORITY
        ) {
            runCatching { MediaStore.setRequireOriginal(uri) }.getOrDefault(uri)
        } else {
            uri
        }
        runCatching { appContext.contentResolver.openInputStream(original) }.getOrNull()
            ?: appContext.contentResolver.openInputStream(uri)
    }.getOrNull()

    suspend fun saveReportPdf(
        sourcePdf: File,
        displayName: String,
        folderName: String
    ): Uri? = withContext(Dispatchers.IO) {
        AppAnalytics.log("report_pdf_saved")
        val reportsDir = File(appContext.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "$folderName Reports")
        if (!reportsDir.exists()) reportsDir.mkdirs()
        val destFile = File(reportsDir, displayName)
        sourcePdf.copyTo(destFile, overwrite = true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, displayName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOCUMENTS}/$folderName Reports")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val resolver = appContext.contentResolver
            runCatching {
                val uri = resolver.insert(MediaStore.Files.getContentUri("external"), values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { out ->
                        sourcePdf.inputStream().use { it.copyTo(out) }
                    }
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    return@withContext uri
                }
            }
        }
        FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", destFile)
    }

    /**
     * Photos, videos and reports of the storage folder [folderName], newest first. Each photo and
     * video knows which folder inside it ("Default", "Site 1", …) it is in.
     */
    suspend fun queryCapturedMedia(folderName: String): List<CapturedMediaItem> = withContext(Dispatchers.IO) {
        val items = mutableListOf<CapturedMediaItem>()
        items += queryMediaCollection(
            collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            storageFolder = folderName,
            isVideo = false
        )
        items += queryMediaCollection(
            collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            storageFolder = folderName,
            isVideo = true
        )
        items += queryLocalReports(folderName)
        items.sortedByDescending { it.dateAddedSeconds }
    }

    suspend fun deleteMediaItem(item: CapturedMediaItem): MediaChange = deleteMediaItems(listOf(item))

    /** Deletes the files; asks once for all of them when Android protects some. */
    suspend fun deleteMediaItems(items: List<CapturedMediaItem>): MediaChange = withContext(Dispatchers.IO) {
        val protected = mutableListOf<Uri>()
        var failed = false
        for (item in items) {
            val uri = Uri.parse(item.uriString)
            if (item.isReportPdf && uri.authority?.endsWith(".fileprovider") == true) {
                val reportsDir = File(appContext.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), item.relativePath)
                if (!File(reportsDir, item.displayName).delete()) failed = true
                deletePublicReportCopy(item)
                continue
            }
            try {
                if (appContext.contentResolver.delete(uri, null, null) > 0) {
                    runCatching { locationIndex.remove(mediaKey(item.id, item.isVideo)) }
                } else {
                    failed = true
                }
            } catch (e: SecurityException) {
                protected += uri
                if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q && e is RecoverableSecurityException) {
                    return@withContext MediaChange.NeedsAccess(e.userAction.actionIntent.intentSender)
                }
            } catch (e: Exception) {
                failed = true
            }
        }
        when {
            protected.isNotEmpty() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R ->
                // The system dialog deletes the files itself when the user agrees.
                MediaChange.NeedsAccess(MediaStore.createDeleteRequest(appContext.contentResolver, protected).intentSender)
            protected.isNotEmpty() || failed -> MediaChange.Failed
            else -> MediaChange.Done
        }
    }

    /** Reports are also kept in Documents for other apps; that copy goes too. */
    private fun deletePublicReportCopy(item: CapturedMediaItem) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        runCatching {
            appContext.contentResolver.delete(
                MediaStore.Files.getContentUri("external"),
                "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} = ?",
                arrayOf(item.displayName, "${Environment.DIRECTORY_DOCUMENTS}/${item.relativePath}/")
            )
        }
    }

    /** Moves a photo or video into another folder of the storage folder. */
    suspend fun moveToFolder(item: CapturedMediaItem, storageFolder: String, folder: String): MediaChange =
        withContext(Dispatchers.IO) {
            if (item.isReportPdf) return@withContext MediaChange.Failed
            val uri = Uri.parse(item.uriString)
            val target = "${Environment.DIRECTORY_DCIM}/$storageFolder/$folder/"
            changeFile(uri) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply { put(MediaStore.MediaColumns.RELATIVE_PATH, target) }
                    appContext.contentResolver.update(uri, values, null, null) > 0
                } else {
                    moveLegacyFile(uri, File(dcimDirectory(), "$storageFolder/$folder"), item.displayName)
                }
            }
        }

    /** Puts a copy of a photo or video into another folder. Copies don't need any extra access. */
    suspend fun copyToFolder(item: CapturedMediaItem, storageFolder: String, folder: String): Boolean =
        withContext(Dispatchers.IO) {
            if (item.isReportPdf) return@withContext false
            val source = Uri.parse(item.uriString)
            val temp = File.createTempFile("copy_", if (item.isVideo) ".mp4" else ".jpg", appContext.cacheDir)
            try {
                val input = if (item.isVideo) appContext.contentResolver.openInputStream(source) else openOriginal(source)
                input?.use { stream -> temp.outputStream().use { stream.copyTo(it) } } ?: return@withContext false
                val copy = insertFileToMediaStore(
                    sourceFile = temp,
                    displayName = item.displayName,
                    mimeType = item.mimeType,
                    relativeFolder = "${Environment.DIRECTORY_DCIM}/$storageFolder/$folder",
                    isVideo = item.isVideo,
                    preferSdCard = false
                ) ?: return@withContext false
                runCatching {
                    locationIndex.readAll()[mediaKey(item.id, item.isVideo)]?.let {
                        locationIndex.put(mediaKey(ContentUris.parseId(copy), item.isVideo), it)
                    }
                }
                true
            } catch (e: Exception) {
                false
            } finally {
                temp.delete()
            }
        }

    /** Gives a photo or video a new name; the file type stays. */
    suspend fun rename(item: CapturedMediaItem, newBaseName: String): MediaChange = withContext(Dispatchers.IO) {
        val clean = newBaseName.replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), "_").trim().trim('.')
        if (clean.isBlank()) return@withContext MediaChange.Failed
        val extension = item.displayName.substringAfterLast('.', "")
        val newName = if (extension.isBlank()) clean else "$clean.$extension"
        if (newName == item.displayName) return@withContext MediaChange.Done
        val uri = Uri.parse(item.uriString)
        if (item.isReportPdf) {
            val dir = File(appContext.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), item.relativePath)
            val target = File(dir, newName)
            return@withContext if (!target.exists() && File(dir, item.displayName).renameTo(target)) MediaChange.Done else MediaChange.Failed
        }
        changeFile(uri) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply { put(MediaStore.MediaColumns.DISPLAY_NAME, newName) }
                appContext.contentResolver.update(uri, values, null, null) > 0
            } else {
                val current = legacyPath(uri)?.let(::File) ?: return@changeFile false
                moveLegacyFile(uri, current.parentFile ?: return@changeFile false, newName)
            }
        }
    }

    /**
     * Runs [change]; when Android protects the file, returns the request the user has to confirm
     * before [change] can be run again.
     */
    private fun changeFile(uri: Uri, change: () -> Boolean): MediaChange = try {
        if (change()) MediaChange.Done else MediaChange.Failed
    } catch (e: SecurityException) {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R ->
                MediaChange.NeedsAccess(MediaStore.createWriteRequest(appContext.contentResolver, listOf(uri)).intentSender)
            Build.VERSION.SDK_INT == Build.VERSION_CODES.Q && e is RecoverableSecurityException ->
                MediaChange.NeedsAccess(e.userAction.actionIntent.intentSender)
            else -> MediaChange.Failed
        }
    } catch (e: Exception) {
        // For example a file with that name already exists.
        MediaChange.Failed
    }

    @Suppress("DEPRECATION")
    private fun dcimDirectory(): File = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM)

    @Suppress("DEPRECATION")
    private fun legacyPath(uri: Uri): String? = runCatching {
        appContext.contentResolver.query(uri, arrayOf(MediaStore.MediaColumns.DATA), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull()

    /** Android 9 and older: the file itself is moved, then the media index is told. */
    @Suppress("DEPRECATION")
    private fun moveLegacyFile(uri: Uri, targetDir: File, name: String): Boolean {
        val current = legacyPath(uri)?.let(::File) ?: return false
        if (!targetDir.exists()) targetDir.mkdirs()
        val target = File(targetDir, name)
        if (target.exists() || !current.renameTo(target)) return false
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DATA, target.absolutePath)
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
        }
        appContext.contentResolver.update(uri, values, null, null)
        return true
    }

    /** Name, path, date, size, resolution and camera of a file, for the Info sheet. */
    @Suppress("DEPRECATION")
    suspend fun readDetails(item: CapturedMediaItem): List<MediaDetail> = withContext(Dispatchers.IO) {
        val details = mutableListOf(MediaDetail("Name", item.displayName))
        val uri = Uri.parse(item.uriString)
        val path = if (item.isReportPdf) {
            File(File(appContext.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), item.relativePath), item.displayName).absolutePath
        } else {
            legacyPath(uri) ?: "${Environment.getExternalStorageDirectory()}/${item.relativePath}${item.displayName}"
        }
        details += MediaDetail("Path", path)
        val dateFormat = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault())
        var taken: Date? = null
        var width = 0
        var height = 0
        var camera: String? = null
        runCatching {
            if (item.isVideo) {
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(appContext, uri)
                    width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
                    height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
                    val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
                    if (rotation == 90 || rotation == 270) width = height.also { height = width }
                } finally {
                    retriever.release()
                }
            } else if (!item.isReportPdf) {
                openOriginal(uri)?.use { stream ->
                    val exif = ExifInterface(stream)
                    exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)?.let { raw ->
                        taken = runCatching { SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US).parse(raw) }.getOrNull()
                    }
                    width = exif.getAttributeInt(ExifInterface.TAG_IMAGE_WIDTH, 0)
                    height = exif.getAttributeInt(ExifInterface.TAG_IMAGE_LENGTH, 0)
                    if (exif.rotationDegrees == 90 || exif.rotationDegrees == 270) width = height.also { height = width }
                    camera = listOfNotNull(exif.getAttribute(ExifInterface.TAG_MAKE), exif.getAttribute(ExifInterface.TAG_MODEL))
                        .joinToString(" ").ifBlank { null }
                }
                if (width <= 0 || height <= 0) {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    appContext.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                    width = bounds.outWidth
                    height = bounds.outHeight
                }
            }
        }
        details += MediaDetail("Date taken", dateFormat.format(taken ?: Date(item.dateAddedSeconds * 1000L)))
        details += MediaDetail("Size", formatSize(item.sizeBytes))
        if (width > 0 && height > 0) {
            val megapixels = Math.round(width.toLong() * height / 1_000_000.0).coerceAtLeast(1)
            details += MediaDetail("Resolution", "$width x $height ${megapixels}MP")
        }
        camera?.let { details += MediaDetail("Camera", it) }
        if (item.latitude != null && item.longitude != null) {
            details += MediaDetail("Location", String.format(Locale.US, "%.6f, %.6f", item.latitude, item.longitude))
        }
        details
    }

    fun getShareableUri(uriString: String): Uri {
        return Uri.parse(uriString)
    }

    @Suppress("DEPRECATION")
    private fun queryMediaCollection(
        collection: Uri,
        storageFolder: String,
        isVideo: Boolean
    ): List<CapturedMediaItem> {
        val result = mutableListOf<CapturedMediaItem>()
        val hasRelativePath = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
        val pathColumn = if (hasRelativePath) MediaStore.MediaColumns.RELATIVE_PATH else MediaStore.MediaColumns.DATA
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.DATE_ADDED,
            MediaStore.MediaColumns.SIZE,
            pathColumn
        )
        // Exactly this folder (and the folders in it), not every folder whose name merely contains it.
        val escaped = storageFolder.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
        val selection = "$pathColumn LIKE ? ESCAPE '\\'"
        val args = arrayOf("%/$escaped/%")

        runCatching {
            appContext.contentResolver.query(
                collection,
                projection,
                selection,
                args,
                "${MediaStore.MediaColumns.DATE_ADDED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
                val pathCol = cursor.getColumnIndex(pathColumn)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val contentUri = ContentUris.withAppendedId(collection, id)
                    val rawPath = if (pathCol >= 0) cursor.getString(pathCol).orEmpty() else ""
                    // DATA holds the whole file path; keep only the folders, like RELATIVE_PATH.
                    val folders = if (hasRelativePath) rawPath else rawPath.substringBeforeLast('/') + "/"
                    result.add(
                        CapturedMediaItem(
                            id = id,
                            uriString = contentUri.toString(),
                            displayName = cursor.getString(nameCol) ?: "media",
                            dateAddedSeconds = cursor.getLong(dateCol),
                            isVideo = isVideo,
                            isReportPdf = false,
                            sizeBytes = cursor.getLong(sizeCol),
                            relativePath = folders,
                            folder = folderOf(folders, storageFolder)
                        )
                    )
                }
            }
        }
        return result
    }

    private fun queryLocalReports(folderName: String): List<CapturedMediaItem> {
        val reportsDir = File(appContext.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "$folderName Reports")
        if (!reportsDir.exists()) return emptyList()
        return reportsDir.listFiles { f -> f.extension.equals("pdf", ignoreCase = true) }
            .orEmpty()
            .mapIndexed { idx, file ->
                val uri = FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", file)
                CapturedMediaItem(
                    id = -(idx + 1L),
                    uriString = uri.toString(),
                    displayName = file.name,
                    dateAddedSeconds = file.lastModified() / 1000L,
                    isVideo = false,
                    isReportPdf = true,
                    sizeBytes = file.length(),
                    relativePath = "$folderName Reports"
                )
            }
    }

    private fun insertFileToMediaStore(
        sourceFile: File,
        displayName: String,
        mimeType: String,
        relativeFolder: String,
        isVideo: Boolean,
        preferSdCard: Boolean
    ): Uri? {
        val resolver = appContext.contentResolver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val volume = (if (preferSdCard) sdCardVolume() else null) ?: MediaStore.VOLUME_EXTERNAL_PRIMARY
            val collectionUri = if (isVideo) {
                MediaStore.Video.Media.getContentUri(volume)
            } else {
                MediaStore.Images.Media.getContentUri(volume)
            }
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(MediaStore.MediaColumns.RELATIVE_PATH, relativeFolder)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val uri = resolver.insert(collectionUri, values) ?: return null
            return runCatching {
                resolver.openOutputStream(uri)?.use { out ->
                    sourceFile.inputStream().use { it.copyTo(out) }
                }
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                uri
            }.getOrElse {
                resolver.delete(uri, null, null)
                null
            }
        } else {
            val collectionUri =
                if (isVideo) MediaStore.Video.Media.EXTERNAL_CONTENT_URI else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            val appDir = File(dcimDirectory(), relativeFolder.substringAfter('/'))
            if (!appDir.exists()) appDir.mkdirs()
            var outFile = File(appDir, displayName)
            // Never overwrite an earlier file of the same name: "name (1).jpg" like newer Androids do.
            var n = 1
            while (outFile.exists()) {
                outFile = File(appDir, "${displayName.substringBeforeLast('.')} ($n).${displayName.substringAfterLast('.')}")
                n++
            }
            sourceFile.copyTo(outFile)
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, outFile.name)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                @Suppress("DEPRECATION")
                put(MediaStore.MediaColumns.DATA, outFile.absolutePath)
            }
            return resolver.insert(collectionUri, values) ?: Uri.fromFile(outFile)
        }
    }

    private fun writeExifMetadata(
        file: File,
        location: LocationData,
        timestampMs: Long,
        extra: (ExifInterface) -> Unit
    ) {
        runCatching {
            val exif = ExifInterface(file.absolutePath)
            extra(exif)
            if (location.hasCoordinates) exif.setLatLong(location.latitude, location.longitude)
            if (location.hasAltitude) exif.setAltitude(location.altitudeMeters)
            val date = Date(timestampMs)
            val exifDate = SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US).format(date)
            val offset = SimpleDateFormat("XXX", Locale.US).format(date)
            exif.setAttribute(ExifInterface.TAG_DATETIME, exifDate)
            exif.setAttribute(ExifInterface.TAG_DATETIME_ORIGINAL, exifDate)
            exif.setAttribute(ExifInterface.TAG_OFFSET_TIME_ORIGINAL, if (offset == "Z") "+00:00" else offset)
            exif.setAttribute(ExifInterface.TAG_MAKE, Build.MANUFACTURER)
            exif.setAttribute(ExifInterface.TAG_MODEL, Build.MODEL)
            exif.setAttribute(ExifInterface.TAG_USER_COMMENT, location.fullAddress)
            exif.saveAttributes()
        }
    }

    internal companion object {
        private val CAMERA_EXIF_TAGS = listOf(
            ExifInterface.TAG_F_NUMBER,
            ExifInterface.TAG_EXPOSURE_TIME,
            ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY,
            ExifInterface.TAG_FOCAL_LENGTH,
            ExifInterface.TAG_FOCAL_LENGTH_IN_35MM_FILM,
            ExifInterface.TAG_APERTURE_VALUE,
            ExifInterface.TAG_SHUTTER_SPEED_VALUE,
            ExifInterface.TAG_BRIGHTNESS_VALUE,
            ExifInterface.TAG_EXPOSURE_BIAS_VALUE,
            ExifInterface.TAG_EXPOSURE_PROGRAM,
            ExifInterface.TAG_EXPOSURE_MODE,
            ExifInterface.TAG_METERING_MODE,
            ExifInterface.TAG_WHITE_BALANCE,
            ExifInterface.TAG_FLASH,
            ExifInterface.TAG_DIGITAL_ZOOM_RATIO,
            ExifInterface.TAG_SUBSEC_TIME_ORIGINAL
        )

        /** "…, Udhana, Surat, Gujarat 395002, India" -> "Surat, Gujarat, India" */
        fun placeFromAddress(address: String): String =
            address.split(",")
                .map { part -> part.replace(Regex("[0-9]"), "").trim() }
                .filter { it.isNotBlank() }
                .takeLast(3)
                .joinToString(", ")

        /**
         * "DCIM/GPS Map Camera/Site 1/" -> "Site 1". Files directly in the storage folder (saved by
         * earlier versions, or in Movies) count as "Default".
         */
        fun folderOf(relativePath: String, storageFolder: String): String {
            val marker = "/$storageFolder/"
            val index = relativePath.indexOf(marker)
            if (index < 0) return DEFAULT_SUBFOLDER
            return relativePath.substring(index + marker.length).substringBefore('/').ifBlank { DEFAULT_SUBFOLDER }
        }

        fun formatSize(bytes: Long): String = when {
            bytes >= 1024L * 1024 * 1024 -> String.format(Locale.US, "%.1f GB", bytes / (1024.0 * 1024 * 1024))
            bytes >= 1024L * 1024 -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024))
            else -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
        }
    }
}
