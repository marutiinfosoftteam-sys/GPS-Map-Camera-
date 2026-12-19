package com.example.gpsmapcamera.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import com.example.gpsmapcamera.data.model.CapturedMediaItem
import com.example.gpsmapcamera.data.model.LocationData
import com.example.gpsmapcamera.data.model.StampBranding
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PdfReportGenerator {

    suspend fun generateReport(
        context: Context,
        title: String,
        inspectorNotes: String,
        location: LocationData,
        photos: List<CapturedMediaItem>,
        branding: StampBranding = StampBranding()
    ): File = withContext(Dispatchers.IO) {
        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 36f

        val headerBgPaint = Paint().apply { color = Color.parseColor("#0F1A38") }
        val accentPaint = Paint().apply { color = Color.parseColor("#FFD000") }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            textSize = 11f
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 11f
        }
        val boldBodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F1A38")
            textSize = 12f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val itemsToRender = if (photos.isEmpty()) listOf<CapturedMediaItem?>(null) else photos
        var pageNum = 1
        var index = 0
        while (index < itemsToRender.size) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum++).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            // Header bar on page 1
            var y = margin
            if (pageNum == 2) {
                canvas.drawRect(0f, 0f, pageWidth.toFloat(), 110f, headerBgPaint)
                canvas.drawRect(0f, 110f, pageWidth.toFloat(), 114f, accentPaint)
                canvas.drawText(title.ifBlank { "GPS Map Camera Field Report" }, margin, 44f, titlePaint)
                val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
                canvas.drawText("Generated: $dateStr  |  ${location.headerTitle}", margin, 68f, subHeaderPaint)
                canvas.drawText(location.shortLatLong(), margin, 88f, subHeaderPaint)
                y = 134f

                for ((label, value) in listOf(
                    "Company" to branding.companyName,
                    "Project" to branding.projectName,
                    "Site Notes" to branding.siteNotes
                )) {
                    if (value.isBlank()) continue
                    val line = TextUtils.ellipsize("$label: $value", boldBodyPaint, pageWidth - margin * 2, TextUtils.TruncateAt.END)
                    canvas.drawText(line.toString(), margin, y, boldBodyPaint)
                    y += 18f
                }

                if (inspectorNotes.isNotBlank()) {
                    canvas.drawText("Report Summary / Notes:", margin, y, boldBodyPaint)
                    y += 16f
                    val layout = StaticLayout.Builder.obtain(
                        inspectorNotes,
                        0,
                        inspectorNotes.length,
                        bodyPaint,
                        (pageWidth - margin * 2).toInt()
                    ).setMaxLines(24).setEllipsize(TextUtils.TruncateAt.END).build()
                    canvas.save()
                    canvas.translate(margin, y)
                    layout.draw(canvas)
                    canvas.restore()
                    y += layout.height + 16f
                }
            }

            // Up to 2 photos per page
            var perPage = 0
            while (index < itemsToRender.size && perPage < 2 && y < pageHeight - 250f) {
                val item = itemsToRender[index++]
                if (item != null && !item.isVideo && !item.isReportPdf) {
                    val bmp = decodeScaledBitmap(context, Uri.parse(item.uriString), 520, 320)
                    if (bmp != null) {
                        val availableW = pageWidth - margin * 2
                        // Leave room for the caption, and never draw past the page edge.
                        val maxH = minOf(260f, pageHeight - margin - y - 36f)
                        val ratio = minOf(availableW / bmp.width.toFloat(), maxH / bmp.height.toFloat())
                        val drawW = (bmp.width * ratio).toInt()
                        val drawH = (bmp.height * ratio).toInt()
                        canvas.drawBitmap(
                            bmp,
                            null,
                            Rect(margin.toInt(), y.toInt(), margin.toInt() + drawW, y.toInt() + drawH),
                            null
                        )
                        bmp.recycle()
                        y += drawH + 16f
                    }
                    canvas.drawText(item.displayName, margin, y, boldBodyPaint)
                    y += 14f
                    val where = listOfNotNull(
                        item.addressSummary,
                        item.latitude?.let { lat ->
                            item.longitude?.let { lng -> String.format(Locale.US, "Lat %.6f Long %.6f", lat, lng) }
                        }
                    ).joinToString("  |  ")
                    if (where.isNotEmpty()) canvas.drawText(where, margin, y, bodyPaint)
                    y += 22f
                } else if (item == null) {
                    canvas.drawText("Location Proof: ${location.fullAddress}", margin, y, bodyPaint)
                    y += 20f
                }
                perPage++
            }
            doc.finishPage(page)
        }

        val outFile = File(context.cacheDir, "Report_${System.currentTimeMillis()}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        outFile
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri, reqW: Int, reqH: Int): Bitmap? {
        return runCatching {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            var sample = 1
            while ((opts.outWidth / sample) > reqW * 2 || (opts.outHeight / sample) > reqH * 2) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
        }.getOrNull()
    }
}
