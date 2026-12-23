package com.example.gpsmapcamera.data.media

import com.example.gpsmapcamera.data.analytics.AppAnalytics
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.gpsmapcamera.R
import com.example.gpsmapcamera.data.model.CapturedMediaItem
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** What the Photo Report shows besides the photos; each line can be switched on or off. */
data class PhotoReportSettings(
    val showLogo: Boolean = false,
    val logoUri: String? = null,
    val showCompany: Boolean = false,
    val companyName: String = "",
    val showTitle: Boolean = true,
    val title: String = "Work Report",
    val showDateTime: Boolean = true,
    val showSupervisor: Boolean = false,
    val supervisor: String = "",
    val showReportBy: Boolean = false,
    val reportBy: String = "",
    val showProject: Boolean = false,
    val projectName: String = "",
    val showRemark: Boolean = false,
    val remark: String = "By GPS Map Camera"
)

data class BeforeAfterSettings(
    val showLogo: Boolean = false,
    val logoUri: String? = null,
    val showCompany: Boolean = false,
    val companyName: String = "",
    val showTitle: Boolean = true,
    val title: String = "Before & After Report",
    val showPreparedBy: Boolean = false,
    val preparedBy: String = ""
)

data class Comparison(
    val beforeUri: String? = null,
    val afterUri: String? = null,
    val beforeNote: String = "",
    val afterNote: String = ""
) {
    val hasPhoto: Boolean get() = beforeUri != null || afterUri != null
}

data class PhotoReportDraft(val photoUris: List<String> = emptyList())

data class BeforeAfterDraft(val summary: String = "", val comparisons: List<Comparison> = listOf(Comparison())) {
    val hasContent: Boolean get() = summary.isNotBlank() || comparisons.any { it.hasPhoto || it.beforeNote.isNotBlank() || it.afterNote.isNotBlank() }
}

enum class GeoExportKind(val label: String, val extension: String, val mimeType: String, val folder: String) {
    KMZ("KMZ", "kmz", "application/vnd.google-earth.kmz", "KMZ Reports"),
    KML("KML", "kml", "application/vnd.google-earth.kml+xml", "KML Reports")
}

/** An exported KMZ or KML file. */
data class GeoExportFile(val file: File, val kind: GeoExportKind) {
    val name: String get() = file.name
    val modifiedMs: Long get() = file.lastModified()
    val sizeBytes: Long get() = file.length()
}

/**
 * Report settings and drafts, kept in one small file so an unfinished report survives the app
 * being closed ("Continue previous report?").
 */
class ReportStore(context: Context) {
    private val file = File(context.filesDir, "reports.json")
    private val lock = Any()

    private fun read(): JSONObject = synchronized(lock) {
        runCatching { JSONObject(file.readText()) }.getOrDefault(JSONObject())
    }

    private fun write(update: (JSONObject) -> Unit) = synchronized(lock) {
        val obj = runCatching { JSONObject(file.readText()) }.getOrDefault(JSONObject())
        update(obj)
        val tmp = File(file.parentFile, "reports.json.tmp")
        tmp.writeText(obj.toString())
        if (!tmp.renameTo(file)) {
            file.writeText(obj.toString())
            tmp.delete()
        }
    }

    suspend fun photoSettings(): PhotoReportSettings = withContext(Dispatchers.IO) {
        val o = read().optJSONObject("photoSettings") ?: return@withContext PhotoReportSettings()
        PhotoReportSettings(
            showLogo = o.optBoolean("showLogo", false),
            logoUri = o.optString("logoUri").ifBlank { null },
            showCompany = o.optBoolean("showCompany", false),
            companyName = o.optString("companyName"),
            showTitle = o.optBoolean("showTitle", true),
            title = o.optString("title", "Work Report"),
            showDateTime = o.optBoolean("showDateTime", true),
            showSupervisor = o.optBoolean("showSupervisor", false),
            supervisor = o.optString("supervisor"),
            showReportBy = o.optBoolean("showReportBy", false),
            reportBy = o.optString("reportBy"),
            showProject = o.optBoolean("showProject", false),
            projectName = o.optString("projectName"),
            showRemark = o.optBoolean("showRemark", false),
            remark = o.optString("remark", "By GPS Map Camera")
        )
    }

    suspend fun savePhotoSettings(s: PhotoReportSettings) = withContext(Dispatchers.IO) {
        write {
            it.put("photoSettings", JSONObject().apply {
                put("showLogo", s.showLogo); put("logoUri", s.logoUri.orEmpty())
                put("showCompany", s.showCompany); put("companyName", s.companyName)
                put("showTitle", s.showTitle); put("title", s.title)
                put("showDateTime", s.showDateTime)
                put("showSupervisor", s.showSupervisor); put("supervisor", s.supervisor)
                put("showReportBy", s.showReportBy); put("reportBy", s.reportBy)
                put("showProject", s.showProject); put("projectName", s.projectName)
                put("showRemark", s.showRemark); put("remark", s.remark)
            })
        }
    }

    suspend fun beforeAfterSettings(): BeforeAfterSettings = withContext(Dispatchers.IO) {
        val o = read().optJSONObject("baSettings") ?: return@withContext BeforeAfterSettings()
        BeforeAfterSettings(
            showLogo = o.optBoolean("showLogo", false),
            logoUri = o.optString("logoUri").ifBlank { null },
            showCompany = o.optBoolean("showCompany", false),
            companyName = o.optString("companyName"),
            showTitle = o.optBoolean("showTitle", true),
            title = o.optString("title", "Before & After Report"),
            showPreparedBy = o.optBoolean("showPreparedBy", false),
            preparedBy = o.optString("preparedBy")
        )
    }

    suspend fun saveBeforeAfterSettings(s: BeforeAfterSettings) = withContext(Dispatchers.IO) {
        write {
            it.put("baSettings", JSONObject().apply {
                put("showLogo", s.showLogo); put("logoUri", s.logoUri.orEmpty())
                put("showCompany", s.showCompany); put("companyName", s.companyName)
                put("showTitle", s.showTitle); put("title", s.title)
                put("showPreparedBy", s.showPreparedBy); put("preparedBy", s.preparedBy)
            })
        }
    }

    suspend fun photoDraft(): PhotoReportDraft? = withContext(Dispatchers.IO) {
        val arr = read().optJSONArray("photoDraft") ?: return@withContext null
        PhotoReportDraft((0 until arr.length()).map { arr.getString(it) }).takeIf { it.photoUris.isNotEmpty() }
    }

    suspend fun savePhotoDraft(draft: PhotoReportDraft?) = withContext(Dispatchers.IO) {
        write { if (draft == null || draft.photoUris.isEmpty()) it.remove("photoDraft") else it.put("photoDraft", JSONArray(draft.photoUris)) }
    }

    suspend fun beforeAfterDraft(): BeforeAfterDraft? = withContext(Dispatchers.IO) {
        val o = read().optJSONObject("baDraft") ?: return@withContext null
        val arr = o.optJSONArray("comparisons") ?: JSONArray()
        val comparisons = (0 until arr.length()).map { i ->
            val c = arr.getJSONObject(i)
            Comparison(
                beforeUri = c.optString("before").ifBlank { null },
                afterUri = c.optString("after").ifBlank { null },
                beforeNote = c.optString("beforeNote"),
                afterNote = c.optString("afterNote")
            )
        }.ifEmpty { listOf(Comparison()) }
        BeforeAfterDraft(o.optString("summary"), comparisons).takeIf { it.hasContent }
    }

    suspend fun saveBeforeAfterDraft(draft: BeforeAfterDraft?) = withContext(Dispatchers.IO) {
        write {
            if (draft == null || !draft.hasContent) {
                it.remove("baDraft")
            } else {
                it.put("baDraft", JSONObject().apply {
                    put("summary", draft.summary)
                    put("comparisons", JSONArray().apply {
                        draft.comparisons.forEach { c ->
                            put(JSONObject().apply {
                                put("before", c.beforeUri.orEmpty()); put("after", c.afterUri.orEmpty())
                                put("beforeNote", c.beforeNote); put("afterNote", c.afterNote)
                            })
                        }
                    })
                })
            }
        }
    }
}

/** Builds the report PDFs, their picture versions and the KMZ/KML files. */
object ReportExports {

    const val MAX_REPORT_PHOTOS = 25
    const val MAX_GEO_EXPORT_PHOTOS = 100

    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN = 34f
    private val NAVY: Int get() = Color.parseColor("#0F1A38")
    private val YELLOW: Int get() = Color.parseColor("#FFD000")
    private val GREY: Int get() = Color.parseColor("#5B6478")

    fun reportDate(ms: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("EEEE, dd/MM/yyyy hh:mm a", Locale.getDefault()).format(Date(ms))

    private fun fileStamp(): String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())

    private fun safeName(text: String, fallback: String): String =
        text.trim().replace(Regex("[^A-Za-z0-9 _-]"), "").replace(Regex("\\s+"), "_").take(40).ifBlank { fallback }

    // ---------------------------------------------------------------- PDF

    suspend fun photoReportPdf(
        context: Context,
        settings: PhotoReportSettings,
        photos: List<CapturedMediaItem>,
        defaultLogoUri: String?
    ): File = withContext(Dispatchers.IO) {
        val doc = PdfDocument()
        val logo = if (settings.showLogo) loadLogo(context, settings.logoUri ?: defaultLogoUri) else null
        var pageNo = 0
        var page: PdfDocument.Page? = null
        var canvas: Canvas? = null
        var y = 0f

        fun newPage() {
            page?.let { finishPage(context, doc, it, pageNo) }
            pageNo++
            page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNo).create())
            canvas = page!!.canvas
            drawPageFrame(canvas!!)
            y = MARGIN
        }
        newPage()
        y = drawReportHeader(
            canvas!!, y, logo,
            company = settings.companyName.takeIf { settings.showCompany && it.isNotBlank() },
            date = if (settings.showDateTime) reportDate() else null,
            title = settings.title.takeIf { settings.showTitle && it.isNotBlank() }
        )
        val lines = listOfNotNull(
            settings.supervisor.takeIf { settings.showSupervisor && it.isNotBlank() }?.let { "Supervisor: $it" },
            settings.reportBy.takeIf { settings.showReportBy && it.isNotBlank() }?.let { "Report By: $it" },
            settings.projectName.takeIf { settings.showProject && it.isNotBlank() }?.let { "Project Name: $it" },
            settings.remark.takeIf { settings.showRemark && it.isNotBlank() }?.let { "Remark: $it" }
        )
        val linePaint = textPaint(11f, NAVY, bold = false)
        lines.forEach { line ->
            y = drawWrapped(canvas!!, line, linePaint, MARGIN + 6f, y, PAGE_W - 2 * MARGIN - 12f) + 4f
        }
        if (lines.isNotEmpty()) y += 8f

        val boxH = 260f
        photos.forEachIndexed { index, item ->
            if (y + boxH + 70f > PAGE_H - 46f) newPage()
            y = drawPhotoBlock(context, canvas!!, item, index + 1, y, boxH)
        }
        page?.let { finishPage(context, doc, it, pageNo) }
        val out = File(context.cacheDir, "${safeName(settings.title, "Photo_Report")}_${fileStamp()}.pdf")
        FileOutputStream(out).use { doc.writeTo(it) }
        doc.close()
        out
    }

    suspend fun beforeAfterPdf(
        context: Context,
        settings: BeforeAfterSettings,
        draft: BeforeAfterDraft,
        defaultLogoUri: String?
    ): File = withContext(Dispatchers.IO) {
        val doc = PdfDocument()
        val logo = if (settings.showLogo) loadLogo(context, settings.logoUri ?: defaultLogoUri) else null
        var pageNo = 0
        var page: PdfDocument.Page? = null
        var canvas: Canvas? = null
        var y = 0f

        fun newPage() {
            page?.let { finishPage(context, doc, it, pageNo, settings.preparedBy.takeIf { settings.showPreparedBy && it.isNotBlank() }) }
            pageNo++
            page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNo).create())
            canvas = page!!.canvas
            drawPageFrame(canvas!!)
            y = MARGIN
        }
        newPage()
        y = drawReportHeader(
            canvas!!, y, logo,
            company = settings.companyName.takeIf { settings.showCompany && it.isNotBlank() },
            date = reportDate(),
            title = settings.title.takeIf { settings.showTitle && it.isNotBlank() }
        )
        if (draft.summary.isNotBlank()) {
            y = drawWrapped(canvas!!, draft.summary.trim(), textPaint(11f, NAVY, false), MARGIN + 6f, y, PAGE_W - 2 * MARGIN - 12f) + 12f
        }
        val photoH = 200f
        draft.comparisons.filter { it.hasPhoto }.forEachIndexed { i, c ->
            if (y + photoH + 90f > PAGE_H - 46f) newPage()
            val cv = canvas!!
            cv.drawText("Comparison ${i + 1}", MARGIN + 6f, y + 14f, textPaint(13f, NAVY, true))
            y += 22f
            val gap = 14f
            val w = (PAGE_W - 2 * MARGIN - 12f - gap) / 2f
            val left = MARGIN + 6f
            listOf(Triple(c.beforeUri, c.beforeNote, true), Triple(c.afterUri, c.afterNote, false)).forEachIndexed { k, (uri, note, isBefore) ->
                val x = left + k * (w + gap)
                val rect = RectF(x, y, x + w, y + photoH)
                cv.drawRoundRect(rect, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EEF1F5") })
                uri?.let { decode(context, Uri.parse(it), 900) }?.let { bmp -> drawFitted(cv, bmp, rect); bmp.recycle() }
                val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (isBefore) Color.parseColor("#EF4444") else Color.parseColor("#22C55E") }
                val tagText = if (isBefore) "Before" else "After"
                val tp = textPaint(10f, Color.WHITE, true)
                val tw = tp.measureText(tagText) + 14f
                cv.drawRoundRect(RectF(rect.right - tw - 6f, rect.top + 6f, rect.right - 6f, rect.top + 24f), 5f, 5f, tagPaint)
                cv.drawText(tagText, rect.right - tw + 1f, rect.top + 19f, tp)
                if (note.isNotBlank()) drawWrapped(cv, note.trim(), textPaint(10f, GREY, false), x, rect.bottom + 6f, w, maxLines = 3)
            }
            y += photoH + 52f
        }
        page?.let { finishPage(context, doc, it, pageNo, settings.preparedBy.takeIf { settings.showPreparedBy && it.isNotBlank() }) }
        val out = File(context.cacheDir, "${safeName(settings.title, "Before_After_Report")}_${fileStamp()}.pdf")
        FileOutputStream(out).use { doc.writeTo(it) }
        doc.close()
        out
    }

    private fun drawPageFrame(canvas: Canvas) {
        canvas.drawColor(Color.WHITE)
        val bar = Paint().apply { color = YELLOW }
        canvas.drawRect(0f, 0f, 5f, PAGE_H.toFloat(), bar)
        canvas.drawRect(PAGE_W - 5f, 0f, PAGE_W.toFloat(), PAGE_H.toFloat(), bar)
    }

    private fun finishPage(context: Context, doc: PdfDocument, page: PdfDocument.Page, number: Int, preparedBy: String? = null) {
        val c = page.canvas
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = YELLOW }
        val path = Path().apply {
            moveTo(0f, PAGE_H - 26f); lineTo(118f, PAGE_H - 26f); lineTo(130f, PAGE_H.toFloat()); lineTo(0f, PAGE_H.toFloat()); close()
        }
        c.drawPath(path, badgePaint)
        appLogo(context)?.let { c.drawBitmap(it, null, RectF(8f, PAGE_H - 22f, 26f, PAGE_H - 4f), Paint(Paint.FILTER_BITMAP_FLAG)) }
        c.drawText("GPS Map Camera", 31f, PAGE_H - 9f, textPaint(9f, NAVY, true))
        if (preparedBy != null) {
            c.drawText("Prepared by: $preparedBy", 150f, PAGE_H - 9f, textPaint(10f, NAVY, true))
        }
        val num = textPaint(9f, GREY, false)
        val label = "$number"
        c.drawText(label, PAGE_W - MARGIN - num.measureText(label), PAGE_H - 9f, num)
        doc.finishPage(page)
    }

    /** Logo and company at the left, date at the right, title in a yellow banner. Returns the next y. */
    private fun drawReportHeader(canvas: Canvas, top: Float, logo: Bitmap?, company: String?, date: String?, title: String?): Float {
        var y = top
        val rowH = 38f
        var textLeft = MARGIN + 6f
        if (logo != null) {
            canvas.drawBitmap(logo, null, RectF(textLeft, y, textLeft + rowH, y + rowH), Paint(Paint.FILTER_BITMAP_FLAG))
            textLeft += rowH + 10f
        }
        if (company != null) {
            val p = textPaint(14f, NAVY, true)
            val text = TextUtils.ellipsize(company, p, PAGE_W / 2f - textLeft, TextUtils.TruncateAt.END).toString()
            canvas.drawText(text, textLeft, y + rowH / 2f + 5f, p)
        }
        if (date != null) {
            val p = textPaint(10f, NAVY, true)
            canvas.drawText(date, PAGE_W - MARGIN - 6f - p.measureText(date), y + 14f, p)
        }
        if (logo != null || company != null || date != null) y += rowH + 10f
        if (title != null) {
            val banner = RectF(MARGIN + 6f, y, PAGE_W - MARGIN - 6f, y + 30f)
            canvas.drawRect(banner, Paint().apply {
                shader = LinearGradient(banner.left, 0f, banner.right, 0f,
                    intArrayOf(Color.parseColor("#FFF2B3"), YELLOW, Color.parseColor("#FFF2B3")), null, Shader.TileMode.CLAMP)
            })
            val p = textPaint(15f, NAVY, true).apply { textAlign = Paint.Align.CENTER }
            canvas.drawText(TextUtils.ellipsize(title, p, banner.width() - 20f, TextUtils.TruncateAt.END).toString(), banner.centerX(), banner.centerY() + 5f, p)
            y += 42f
        }
        return y
    }

    private fun drawPhotoBlock(context: Context, canvas: Canvas, item: CapturedMediaItem, number: Int, top: Float, boxH: Float): Float {
        val rect = RectF(MARGIN + 6f, top, PAGE_W - MARGIN - 6f, top + boxH)
        canvas.drawRoundRect(rect, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EEF1F5") })
        decode(context, Uri.parse(item.uriString), 1400)?.let { drawFitted(canvas, it, rect); it.recycle() }
        var y = rect.bottom + 14f
        canvas.drawText("Photo $number", rect.left, y, textPaint(11f, NAVY, true))
        y += 4f
        val info = listOfNotNull(
            item.addressSummary,
            if (item.latitude != null && item.longitude != null) String.format(Locale.US, "Lat %.6f° Long %.6f°", item.latitude, item.longitude) else null,
            reportDate(item.dateAddedSeconds * 1000L)
        ).joinToString("\n")
        y = drawWrapped(canvas, info, textPaint(10f, GREY, false), rect.left, y, rect.width(), maxLines = 4)
        return y + 18f
    }

    private fun drawFitted(canvas: Canvas, bmp: Bitmap, rect: RectF) {
        val scale = minOf(rect.width() / bmp.width, rect.height() / bmp.height)
        val w = bmp.width * scale
        val h = bmp.height * scale
        val l = rect.centerX() - w / 2f
        val t = rect.centerY() - h / 2f
        canvas.drawBitmap(bmp, null, RectF(l, t, l + w, t + h), Paint(Paint.FILTER_BITMAP_FLAG))
    }

    private fun drawWrapped(canvas: Canvas, text: String, paint: TextPaint, x: Float, y: Float, width: Float, maxLines: Int = 6): Float {
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width.toInt())
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setMaxLines(maxLines)
            .setEllipsize(TextUtils.TruncateAt.END)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return y + layout.height
    }

    private fun textPaint(size: Float, color: Int, bold: Boolean) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        textSize = size
        typeface = Typeface.create(Typeface.SANS_SERIF, if (bold) Typeface.BOLD else Typeface.NORMAL)
    }

    private fun decode(context: Context, uri: Uri, maxSide: Int): Bitmap? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) sample *= 2
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) }
    }.getOrNull()

    private fun loadLogo(context: Context, uri: String?): Bitmap? =
        uri?.let { decode(context, Uri.parse(it), 300) } ?: appLogo(context)

    private fun appLogo(context: Context): Bitmap? = runCatching {
        val size = 160
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.clipPath(Path().apply { addRoundRect(RectF(0f, 0f, size.toFloat(), size.toFloat()), size * 0.24f, size * 0.24f, Path.Direction.CW) })
        val full = (size * 108f / 60f).toInt()
        val offset = (size - full) / 2
        listOf(R.drawable.ic_launcher_background, R.drawable.ic_launcher_foreground).forEach { id ->
            ContextCompat.getDrawable(context, id)?.apply { setBounds(offset, offset, offset + full, offset + full); draw(c) }
        }
        bmp
    }.getOrNull()

    /** Saves every page of [pdf] as a JPEG photo in Pictures/<storage folder> Reports. Returns how many were saved. */
    suspend fun savePdfAsImages(context: Context, pdf: File, storageFolder: String): Int = withContext(Dispatchers.IO) {
        AppAnalytics.log("report_image_saved")
        var saved = 0
        ParcelFileDescriptor.open(pdf, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
            PdfRenderer(fd).use { renderer ->
                for (i in 0 until renderer.pageCount) {
                    renderer.openPage(i).use { page ->
                        val bmp = Bitmap.createBitmap(page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        val name = "${pdf.nameWithoutExtension}_${i + 1}.jpg"
                        if (saveJpeg(context, bmp, name, storageFolder)) saved++
                        bmp.recycle()
                    }
                }
            }
        }
        saved
    }

    private fun saveJpeg(context: Context, bmp: Bitmap, name: String, storageFolder: String): Boolean = runCatching {
        val bytes = ByteArrayOutputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 92, it); it.toByteArray() }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/$storageFolder Reports")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
            resolver.openOutputStream(uri)?.use { it.write(bytes) } ?: return false
            values.clear(); values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            true
        } else {
            @Suppress("DEPRECATION")
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "$storageFolder Reports")
            dir.mkdirs()
            val out = File(dir, name)
            out.writeBytes(bytes)
            android.media.MediaScannerConnection.scanFile(context, arrayOf(out.absolutePath), arrayOf("image/jpeg"), null)
            true
        }
    }.getOrDefault(false)

    // ---------------------------------------------------------------- KMZ / KML

    fun geoExportDir(context: Context, kind: GeoExportKind): File =
        File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), kind.folder).apply { mkdirs() }

    fun exportedFiles(context: Context, kind: GeoExportKind): List<GeoExportFile> =
        geoExportDir(context, kind).listFiles { f -> f.extension.equals(kind.extension, true) }.orEmpty()
            .sortedByDescending { it.lastModified() }
            .map { GeoExportFile(it, kind) }

    fun shareUri(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    /**
     * Writes the selected photos as placemarks (KMZ also carries the photos themselves) and keeps a
     * copy in Documents/<storage folder>/<KMZ|KML> Reports. Returns the app's own copy.
     */
    suspend fun exportGeo(
        context: Context,
        kind: GeoExportKind,
        photos: List<CapturedMediaItem>,
        includeRoute: Boolean,
        storageFolder: String
    ): File = withContext(Dispatchers.IO) {
        AppAnalytics.log("report_geo_exported", "format" to kind.extension, "photos" to photos.size)
        val placed = photos.filter { it.latitude != null && it.longitude != null }.sortedBy { it.dateAddedSeconds }
        val imageNames = mutableMapOf<String, String>()
        if (kind == GeoExportKind.KMZ) placed.forEachIndexed { i, p -> imageNames[p.uriString] = "files/photo_${i + 1}.jpg" }
        val kml = buildKml(placed, includeRoute, imageNames)
        val out = File(geoExportDir(context, kind), "${kind.label}_Report_${fileStamp()}.${kind.extension}")
        if (kind == GeoExportKind.KML) {
            out.writeText(kml)
        } else {
            ZipOutputStream(FileOutputStream(out)).use { zip ->
                zip.putNextEntry(ZipEntry("doc.kml")); zip.write(kml.toByteArray()); zip.closeEntry()
                placed.forEach { p ->
                    val bmp = decode(context, Uri.parse(p.uriString), 1600) ?: return@forEach
                    val bytes = ByteArrayOutputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 85, it); it.toByteArray() }
                    bmp.recycle()
                    zip.putNextEntry(ZipEntry(imageNames.getValue(p.uriString))); zip.write(bytes); zip.closeEntry()
                }
            }
        }
        copyToDocuments(context, out, kind, storageFolder)
        out
    }

    private fun escape(text: String) = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    internal fun buildKml(photos: List<CapturedMediaItem>, includeRoute: Boolean, imageNames: Map<String, String>): String = buildString {
        append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<kml xmlns=\"http://www.opengis.net/kml/2.2\">\n<Document>\n")
        append("<name>GPS Map Camera</name>\n")
        append("<Style id=\"route\"><LineStyle><color>ff00d0ff</color><width>4</width></LineStyle></Style>\n")
        photos.forEach { p ->
            val lat = p.latitude ?: return@forEach
            val lng = p.longitude ?: return@forEach
            append("<Placemark>\n<name>").append(escape(p.displayName)).append("</name>\n<description><![CDATA[")
            imageNames[p.uriString]?.let { append("<img src=\"").append(it).append("\" width=\"480\"/><br/>") }
            p.addressSummary?.let { append(escape(it)).append("<br/>") }
            append(reportDate(p.dateAddedSeconds * 1000L)).append("<br/>")
            append(String.format(Locale.US, "Lat %.6f Long %.6f", lat, lng))
            append("]]></description>\n<Point><coordinates>")
            append(String.format(Locale.US, "%.7f,%.7f,0", lng, lat))
            append("</coordinates></Point>\n</Placemark>\n")
        }
        if (includeRoute && photos.size >= 2) {
            append("<Placemark>\n<name>Route</name>\n<styleUrl>#route</styleUrl>\n<LineString><tessellate>1</tessellate><coordinates>\n")
            photos.forEach { p -> append(String.format(Locale.US, "%.7f,%.7f,0\n", p.longitude, p.latitude)) }
            append("</coordinates></LineString>\n</Placemark>\n")
        }
        append("</Document>\n</kml>\n")
    }

    private fun copyToDocuments(context: Context, file: File, kind: GeoExportKind, storageFolder: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        runCatching {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, file.name)
                put(MediaStore.MediaColumns.MIME_TYPE, kind.mimeType)
                put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOCUMENTS}/$storageFolder/${kind.folder}")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Files.getContentUri("external"), values) ?: return
            resolver.openOutputStream(uri)?.use { out -> file.inputStream().use { it.copyTo(out) } }
            values.clear(); values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
    }

    /** Deletes the app's copy and the one in Documents. */
    suspend fun deleteGeoExport(context: Context, export: GeoExportFile, storageFolder: String): Boolean = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                context.contentResolver.delete(
                    MediaStore.Files.getContentUri("external"),
                    "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} = ?",
                    arrayOf(export.name, "${Environment.DIRECTORY_DOCUMENTS}/$storageFolder/${export.kind.folder}/")
                )
            }
        }
        export.file.delete()
    }
}
