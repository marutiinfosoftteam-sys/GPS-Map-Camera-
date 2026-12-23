package com.example.gpsmapcamera.data.media

import com.example.gpsmapcamera.R
import androidx.core.content.ContextCompat
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.style.StyleSpan
import android.text.style.ForegroundColorSpan
import android.text.Spanned
import android.text.SpannableString
import android.text.TextPaint
import android.text.TextUtils
import com.example.gpsmapcamera.data.location.MapImage
import com.example.gpsmapcamera.data.model.LocationData
import com.example.gpsmapcamera.data.model.MapStyleType
import com.example.gpsmapcamera.data.model.StampFontStyle
import com.example.gpsmapcamera.data.model.StampPositionOption
import java.text.SimpleDateFormat
import java.util.Date
import com.example.gpsmapcamera.ui.localization.AppLanguage
import com.example.gpsmapcamera.ui.localization.stampText
import java.util.Locale
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

object StampRenderer {

    /** A piece of the text column: how high it is and how to draw it at a position. */
    private class TextBlock(val height: Float, val draw: (canvas: Canvas, x: Float, y: Float) -> Unit)

    /**
     * Draws the stamp onto [canvas] for an upright picture of [widthPx] x [heightPx] pixels. Used for
     * saved photos and, frame by frame, for videos. Same layout as the camera preview, see [StampLayout].
     */
    fun drawStamp(context: Context, canvas: Canvas, widthPx: Int, heightPx: Int, content: StampContent) {
        val template = content.template
        val location = content.location
        val sensors = content.sensors
        val width = widthPx.toFloat()
        val height = heightPx.toFloat()
        // Sized by the short edge, so landscape pictures don't get an oversized stamp.
        val shortEdge = min(width, height)
        val margin = shortEdge * 0.03f
        // One dp of the camera preview.
        val dp = shortEdge / StampLayout.DESIGN_WIDTH * template.stampSize.scale
        val plain = when (template.fontStyle) {
            StampFontStyle.MONOSPACE -> Typeface.MONOSPACE
            StampFontStyle.SERIF -> Typeface.SERIF
            else -> Typeface.SANS_SERIF
        }
        val bold = Typeface.create(plain, Typeface.BOLD)
        val medium = if (plain == Typeface.SANS_SERIF) Typeface.create("sans-serif-medium", Typeface.NORMAL) else bold
        val accent = template.accentHex.toInt()
        fun textPaint(size: Float, face: Typeface, textColor: Int) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = size * dp
            typeface = face
        }

        val pictures = stampPictures(template, location)
        val pictureSize = StampLayout.pictureSize(template, pictures.isPair) * dp
        val gap = StampLayout.GAP * dp
        val logo = template.logoUri(content.branding)?.let { loadLogo(context, it) }
        val logoSize = if (logo != null) StampLayout.COMPANY_LOGO * dp else 0f

        // Columns from left to right: picture, text, company logo, picture.
        val stripe = if (template.showAccentStripe) StampLayout.STRIPE * dp else 0f
        val innerLeft = margin + StampLayout.PADDING_H * dp + stripe
        val innerRight = width - margin - StampLayout.PADDING_H * dp
        val textLeft = innerLeft + (if (pictures.left != null) pictureSize + gap else 0f)
        val logoRight = innerRight - (if (pictures.right != null) pictureSize + gap else 0f)
        val textWidth = max(60f * dp, logoRight - textLeft - (if (logo != null) logoSize + gap else 0f))

        val textFactor = StampLayout.textFactor(template, pictures.isPair)
        val yellow = Color.parseColor("#FFD000")
        fun paintFor(style: StampRowStyle): TextPaint = when (style) {
            StampRowStyle.COMPANY -> textPaint(StampLayout.COMPANY_TEXT * textFactor, bold, yellow)
            StampRowStyle.TITLE -> textPaint(StampLayout.TITLE_TEXT * textFactor, medium, Color.WHITE)
            StampRowStyle.BODY -> textPaint(StampLayout.BODY_TEXT * textFactor, plain, Color.parseColor("#E6EAF0"))
            StampRowStyle.NUMBER -> textPaint(StampLayout.BODY_TEXT * textFactor, bold, yellow)
            StampRowStyle.META -> textPaint(StampLayout.BODY_TEXT * textFactor, bold, Color.WHITE)
            StampRowStyle.PROJECT -> textPaint(StampLayout.TITLE_TEXT * textFactor, bold, Color.WHITE)
            StampRowStyle.PROGRESS -> textPaint(StampLayout.BODY_TEXT * textFactor, bold, Color.parseColor(StampLayout.PROGRESS_GREEN))
        }

        val blocks = buildList {
            if (template.showDateTime && template.usesLargeClock) {
                add(clockBlock(content.timestampMs, textFactor, dp, textWidth, bold, medium))
            }
            buildStampRows(location, sensors, template, content.note, content.branding, content.timestampMs).forEach { row ->
                add(rowBlock(row, paintFor(row.style), textWidth.toInt()))
            }
        }
        val textHeight = blocks.sumOf { it.height.toDouble() }.toFloat()

        val tag = template.statusTag
        val hasHeader = tag != null || content.showAppBadge || content.cameraIndicator != null
        val headerHeight = if (hasHeader) StampLayout.HEADER_HEIGHT * dp else 0f
        val headerSpace = if (hasHeader) headerHeight + StampLayout.HEADER_GAP * dp else 0f
        val bodyHeight = maxOf(textHeight, logoSize, if (pictures.left != null || pictures.right != null) pictureSize else 0f)
        val cardHeight = StampLayout.PADDING_V * dp * 2f + headerSpace + bodyHeight
        val cardTop = if (template.stampPosition == StampPositionOption.TOP) margin else height - margin - cardHeight
        val card = RectF(margin, cardTop, width - margin, cardTop + cardHeight)

        // The one box that holds everything.
        val corner = StampLayout.CORNER * dp
        val alpha = (template.overlayOpacity.coerceIn(0.35f, 0.95f) * 255).toInt()
        canvas.drawRoundRect(card, corner, corner, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(alpha, 10, 14, 22) })
        if (stripe > 0f) {
            canvas.save()
            canvas.clipPath(Path().apply { addRoundRect(card, corner, corner, Path.Direction.CW) })
            canvas.drawRect(card.left, card.top, card.left + stripe, card.bottom, Paint().apply { color = accent })
            canvas.restore()
        }

        val headerTop = card.top + StampLayout.PADDING_V * dp
        val headerCenter = headerTop + headerHeight / 2f
        if (tag != null) {
            val paint = textPaint(StampLayout.HEADER_TEXT, medium, Color.WHITE)
            val tagWidth = paint.measureText(tag) + StampLayout.TAG_PADDING * 2f * dp
            val tagCorner = StampLayout.TAG_CORNER * dp
            canvas.drawRoundRect(
                RectF(innerLeft, headerTop, innerLeft + tagWidth, headerTop + headerHeight),
                tagCorner, tagCorner, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
            )
            canvas.drawText(tag, innerLeft + StampLayout.TAG_PADDING * dp, centredBaseline(paint, headerCenter), paint)
        }
        drawAppBadge(
            context, canvas, innerRight, headerCenter, dp, textPaint(StampLayout.HEADER_TEXT, medium, Color.WHITE),
            showName = content.showAppBadge,
            cameraIndicator = content.cameraIndicator
        )

        // Everything below the header is centred on one line, so nothing sits too high or too low.
        val bodyCenter = headerTop + headerSpace + bodyHeight / 2f
        fun drawPicture(picture: StampPicture, left: Float) {
            val rect = RectF(left, bodyCenter - pictureSize / 2f, left + pictureSize, bodyCenter + pictureSize / 2f)
            when (picture) {
                StampPicture.MAP -> drawMiniMapThumbnail(canvas, rect, template.mapType, dp, content.mapImage)
                StampPicture.QR_CODE -> drawQrCode(canvas, rect, mapLink(location), dp)
                StampPicture.COMPASS -> drawCompass(
                    canvas, rect, sensors.azimuthDegrees, sensors.cardinalDirection,
                    stampText(sensors.orientationLabel).takeIf { template.showOrientationLabel }, dp
                )
            }
        }
        pictures.left?.let { drawPicture(it, innerLeft) }
        pictures.right?.let { drawPicture(it, innerRight - pictureSize) }
        if (logo != null) {
            val fit = min(logoSize / logo.width, logoSize / logo.height)
            val halfW = logo.width * fit / 2f
            val halfH = logo.height * fit / 2f
            val centerX = logoRight - logoSize / 2f
            canvas.drawBitmap(
                logo, null, RectF(centerX - halfW, bodyCenter - halfH, centerX + halfW, bodyCenter + halfH), Paint(Paint.FILTER_BITMAP_FLAG)
            )
        }
        var y = bodyCenter - textHeight / 2f
        blocks.forEach { block ->
            block.draw(canvas, textLeft, y)
            y += block.height
        }
    }

    private fun centredBaseline(paint: Paint, centerY: Float): Float = centerY - (paint.ascent() + paint.descent()) / 2f

    /** One text row; a row that is too long gets smaller first and is only then cut off. */
    private fun rowBlock(row: StampRow, paint: TextPaint, maxWidth: Int): TextBlock {
        val full = paint.textSize
        // A badge row is white text on a coloured rounded box; leave room for its padding.
        val badgePadH = if (row.badgeColor != null) full * 0.45f else 0f
        val badgePadV = if (row.badgeColor != null) full * 0.18f else 0f
        if (row.badgeColor != null) paint.color = Color.WHITE
        val text: CharSequence = row.highlight?.takeIf { it.isNotBlank() && row.text.contains(it) }?.let { part ->
            val start = row.text.lastIndexOf(part)
            SpannableString(row.text).apply {
                row.highlightColor?.let { setSpan(ForegroundColorSpan(it.toInt()), start, start + part.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE) }
                setSpan(StyleSpan(Typeface.BOLD), start, start + part.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        } ?: row.text
        val layoutWidth = (maxWidth - 2 * badgePadH).toInt().coerceAtLeast(1)
        fun layout(limited: Boolean) = StaticLayout.Builder.obtain(text, 0, text.length, paint, layoutWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .setLineSpacing(0f, 1.08f)
            .apply { if (limited) setMaxLines(row.maxLines).setEllipsize(TextUtils.TruncateAt.END) }
            .build()
        var layout = layout(limited = false)
        while (layout.lineCount > row.maxLines && paint.textSize > full * 0.62f) {
            paint.textSize -= full * 0.03f
            layout = layout(limited = false)
        }
        if (layout.lineCount > row.maxLines) layout = layout(limited = true)
        val badge = row.badgeColor
        if (badge != null) {
            val width = (0 until layout.lineCount).maxOf { layout.getLineWidth(it) } + 2 * badgePadH
            val height = layout.height + 2 * badgePadV
            val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = badge.toInt() }
            return TextBlock(height + full * 0.25f) { canvas, x, y ->
                val top = y + full * 0.1f
                canvas.drawRoundRect(RectF(x, top, x + width, top + height), full * 0.3f, full * 0.3f, boxPaint)
                canvas.save()
                canvas.translate(x + badgePadH, top + badgePadV)
                layout.draw(canvas)
                canvas.restore()
            }
        }
        return TextBlock(layout.height + full * 0.07f) { canvas, x, y ->
            canvas.save()
            canvas.translate(x, y)
            layout.draw(canvas)
            canvas.restore()
        }
    }

    /** Large time with the date and weekday beside it. */
    private fun clockBlock(timestampMs: Long, textFactor: Float, dp: Float, maxWidth: Float, bold: Typeface, medium: Typeface): TextBlock {
        val (time, date, day) = stampClockTexts(timestampMs)
        fun paint(size: Float, face: Typeface) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = size * textFactor * dp
            typeface = face
        }
        val big = paint(StampLayout.CLOCK_TEXT, bold)
        val small = paint(StampLayout.CLOCK_DATE_TEXT, medium)
        val space = 8f * dp
        val bar = 2f * dp
        val dateWidth = max(small.measureText(date), small.measureText(day))
        val room = maxWidth - big.measureText(time) - space * 2f - bar
        if (dateWidth > room) small.textSize *= (room / dateWidth).coerceAtLeast(0.5f)
        val height = StampLayout.CLOCK_HEIGHT * textFactor * dp
        return TextBlock(height) { canvas, x, y ->
            val center = y + (height - 2f * dp) / 2f
            canvas.drawText(time, x, centredBaseline(big, center), big)
            val barLeft = x + big.measureText(time) + space
            val barHalf = (height - 2f * dp) * 0.425f
            canvas.drawRect(barLeft, center - barHalf, barLeft + bar, center + barHalf, Paint().apply { color = Color.parseColor("#FFD000") })
            val line = small.textSize * 1.15f
            canvas.drawText(date, barLeft + bar + space, centredBaseline(small, center - line / 2f), small)
            canvas.drawText(day, barLeft + bar + space, centredBaseline(small, center + line / 2f), small)
        }
    }

    fun mapLink(location: LocationData): String =
        String.format(Locale.US, "https://maps.google.com/?q=%.6f,%.6f", location.latitude, location.longitude)

    fun formatStampDate(timestampMs: Long, pattern: String, includeTz: Boolean): String {
        val date = Date(timestampMs)
        val formatted = runCatching {
            SimpleDateFormat(pattern, AppLanguage.dateLocale).format(date)
        }.getOrElse {
            SimpleDateFormat("EEEE, dd/MM/yyyy hh:mm a", AppLanguage.dateLocale).format(date)
        }
        if (!includeTz) return formatted
        val tz = TimeZone.getDefault()
        val offsetMinutes = tz.getOffset(timestampMs) / 60000
        val sign = if (offsetMinutes >= 0) "+" else "-"
        val absMin = kotlin.math.abs(offsetMinutes)
        return String.format(Locale.US, "%s GMT %s%02d:%02d", formatted, sign, absMin / 60, absMin % 60)
    }

    /** Ring with degree marks, a yellow marker where the phone points, and the heading in the middle. */
    private fun drawCompass(canvas: Canvas, rect: RectF, azimuth: Float, cardinal: String, label: String?, dp: Float) {
        val diameter = rect.height() - (if (label != null) StampLayout.COMPASS_LABEL_HEIGHT * dp else 0f)
        val r = diameter / 2f
        val cx = rect.centerX()
        val cy = rect.top + r
        fun x(degrees: Double, distance: Float) = cx + (distance * cos(Math.toRadians(degrees - 90.0))).toFloat()
        fun y(degrees: Double, distance: Float) = cy + (distance * sin(Math.toRadians(degrees - 90.0))).toFloat()
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(115, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = dp
        }
        canvas.drawCircle(cx, cy, r - dp / 2f, line)
        for (deg in 0 until 360 step 15) {
            val d = deg.toDouble()
            line.color = if (deg == 0) Color.parseColor("#EF4444") else Color.argb(199, 255, 255, 255)
            line.strokeWidth = (if (deg % 90 == 0) 1.6f else 0.8f) * dp
            val inner = r * (if (deg % 45 == 0) 0.80f else 0.87f)
            canvas.drawLine(x(d, inner), y(d, inner), x(d, r * 0.95f), y(d, r * 0.95f), line)
        }
        val a = azimuth.toDouble()
        canvas.drawPath(Path().apply {
            moveTo(x(a, r * 0.78f), y(a, r * 0.78f))
            lineTo(x(a - 14.0, r * 0.57f), y(a - 14.0, r * 0.57f))
            lineTo(x(a + 14.0, r * 0.57f), y(a + 14.0, r * 0.57f))
            close()
        }, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD000") })

        val text = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = diameter * 0.155f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("${azimuth.toInt()}°", cx, centredBaseline(text, cy - diameter * 0.07f), text)
        text.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        text.textSize = diameter * 0.124f
        canvas.drawText(cardinal, cx, centredBaseline(text, cy + diameter * 0.09f), text)
        if (label != null) {
            text.textSize = StampLayout.COMPASS_LABEL * dp
            val measured = text.measureText(label)
            if (measured > rect.width()) text.textSize *= rect.width() / measured
            canvas.drawText(label, cx, rect.bottom - text.descent(), text)
        }
    }

    private fun drawQrCode(canvas: Canvas, rect: RectF, payload: String, dp: Float) {
        val corner = StampLayout.PICTURE_CORNER * dp
        canvas.drawRoundRect(rect, corner, corner, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        val matrix = QrCodeGenerator.generateMatrix(payload)
        // Scanners need a clear border of a few modules around the code.
        val cell = rect.width() / (matrix.size + 6f)
        val darkPaint = Paint().apply { color = Color.BLACK }
        for (y in matrix.indices) {
            for (x in matrix[y].indices) {
                if (matrix[y][x]) {
                    val left = rect.left + (x + 3) * cell
                    val top = rect.top + (y + 3) * cell
                    canvas.drawRect(left, top, left + cell + 0.5f, top + cell + 0.5f, darkPaint)
                }
            }
        }
    }

    /** App logo and name, and which camera took the picture, ending at [rightX] inside the box. */
    private fun drawAppBadge(
        context: Context,
        canvas: Canvas,
        rightX: Float,
        centerY: Float,
        dp: Float,
        text: TextPaint,
        showName: Boolean,
        cameraIndicator: String?
    ) {
        val gap = 4f * dp
        val baseline = centredBaseline(text, centerY)
        var right = rightX
        if (cameraIndicator != null) {
            val camLabel = "• $cameraIndicator"
            right -= text.measureText(camLabel)
            text.color = Color.parseColor("#FFD000")
            canvas.drawText(camLabel, right, baseline, text)
            right -= gap
        }
        if (showName) {
            right -= text.measureText(APP_NAME)
            text.color = Color.WHITE
            canvas.drawText(APP_NAME, right, baseline, text)
            right -= gap
            val logoSize = StampLayout.BADGE_LOGO * dp
            canvas.drawBitmap(
                appLogo(context), null, RectF(right - logoSize, centerY - logoSize / 2f, right, centerY + logoSize / 2f),
                Paint(Paint.FILTER_BITMAP_FLAG)
            )
        }
    }

    private const val APP_NAME = "GPS Map Camera"

    @Volatile
    private var cachedAppLogo: Bitmap? = null

    /** The launcher icon's visible part as a rounded square. */
    private fun appLogo(context: Context): Bitmap = cachedAppLogo ?: run {
        val size = 192
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.clipPath(Path().apply {
            val corner = size * 0.24f
            addRoundRect(RectF(0f, 0f, size.toFloat(), size.toFloat()), corner, corner, Path.Direction.CW)
        })
        // Only the middle 72 of the icon's 108 units are meant to be seen; zoom in to a little less.
        val full = (size * 108f / 60f).toInt()
        val offset = (size - full) / 2
        listOf(R.drawable.ic_launcher_background, R.drawable.ic_launcher_foreground).forEach { id ->
            ContextCompat.getDrawable(context, id)?.apply {
                setBounds(offset, offset, offset + full, offset + full)
                draw(canvas)
            }
        }
        bitmap.also { cachedAppLogo = it }
    }

    private fun drawMiniMapThumbnail(
        canvas: Canvas,
        rect: RectF,
        mapStyle: MapStyleType,
        dp: Float,
        image: MapImage?
    ) {
        val saveCount = canvas.save()
        val corner = StampLayout.PICTURE_CORNER * dp
        val clipPath = Path().apply { addRoundRect(rect, corner, corner, Path.Direction.CW) }
        canvas.clipPath(clipPath)

        if (image != null) {
            canvas.drawBitmap(image.bitmap, null, rect, Paint(Paint.FILTER_BITMAP_FLAG))
        } else {
            val bgColor = when (mapStyle) {
                MapStyleType.SATELLITE, MapStyleType.HYBRID -> Color.parseColor("#2B4A38")
                MapStyleType.TERRAIN -> Color.parseColor("#DCE8D2")
                MapStyleType.NORMAL -> Color.parseColor("#EAF2E3")
            }
            canvas.drawRect(rect, Paint().apply { color = bgColor })

            val roadColor = when (mapStyle) {
                MapStyleType.SATELLITE -> Color.parseColor("#546E5C")
                MapStyleType.HYBRID -> Color.parseColor("#F5C842")
                else -> Color.WHITE
            }
            val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = roadColor
                strokeWidth = 2.6f * dp
                style = Paint.Style.STROKE
            }
            canvas.drawLine(rect.left, rect.top + rect.height() * 0.35f, rect.right, rect.top + rect.height() * 0.52f, roadPaint)
            canvas.drawLine(rect.left + rect.width() * 0.42f, rect.top, rect.left + rect.width() * 0.62f, rect.bottom, roadPaint)

        }

        val cx = rect.left + rect.width() * (image?.pinX ?: 0.5f)
        val cy = rect.top + rect.height() * (image?.pinY ?: 0.5f)
        val pinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E53935") }
        val pinR = min(rect.width(), rect.height()) * 0.085f
        canvas.drawPath(Path().apply {
            moveTo(cx - pinR * 0.72f, cy + pinR * 0.15f)
            lineTo(cx, cy + pinR * 1.4f)
            lineTo(cx + pinR * 0.72f, cy + pinR * 0.15f)
            close()
        }, pinPaint)
        canvas.drawCircle(cx, cy - pinR * 0.35f, pinR, pinPaint)
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawCircle(cx, cy - pinR * 0.35f, pinR * 0.36f, dotPaint)

        image?.credit?.let { credit ->
            val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 5.5f * dp
            }
            val w = tp.measureText(credit) + 4f * dp
            canvas.drawRect(rect.right - w, rect.bottom - 7.2f * dp, rect.right, rect.bottom, Paint().apply { color = Color.argb(128, 0, 0, 0) })
            canvas.drawText(credit, rect.right - w + 2f * dp, rect.bottom - 2f * dp, tp)
        }

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(140, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 0.8f * dp
        }
        canvas.drawRoundRect(rect, corner, corner, borderPaint)
        canvas.restoreToCount(saveCount)
    }

    // Decoding the logo for every video frame would be far too slow.
    @Volatile
    private var cachedLogo: Pair<String, Bitmap>? = null

    private fun loadLogo(context: Context, uriString: String): Bitmap? {
        cachedLogo?.let { (uri, bitmap) -> if (uri == uriString) return bitmap }
        return runCatching {
            context.contentResolver.openInputStream(Uri.parse(uriString))?.use { BitmapFactory.decodeStream(it) }
        }.getOrNull()?.also { cachedLogo = uriString to it }
    }
}
