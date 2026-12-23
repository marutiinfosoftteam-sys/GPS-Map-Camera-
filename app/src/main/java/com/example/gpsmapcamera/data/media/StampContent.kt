package com.example.gpsmapcamera.data.media

import com.example.gpsmapcamera.data.location.MapImage
import com.example.gpsmapcamera.data.location.PlusCodeUtil
import com.example.gpsmapcamera.data.model.CONSTRUCTION_PROGRESS_TEMPLATE_ID
import com.example.gpsmapcamera.data.model.FIELD_WORK_JOB_TEMPLATE_ID
import com.example.gpsmapcamera.data.model.MATERIAL_DELIVERY_PROOF_TEMPLATE_ID
import com.example.gpsmapcamera.data.model.SITE_INSPECTION_DEFECT_TEMPLATE_ID
import com.example.gpsmapcamera.data.model.CompassPositionOption
import com.example.gpsmapcamera.data.model.DEFAULT_DATE_TIME_PATTERN
import com.example.gpsmapcamera.data.model.LocationData
import com.example.gpsmapcamera.data.model.SensorData
import com.example.gpsmapcamera.data.model.StampBranding
import com.example.gpsmapcamera.data.model.StampTemplateConfig
import com.example.gpsmapcamera.data.model.TemplateStyleType
import java.text.SimpleDateFormat
import java.util.Date
import com.example.gpsmapcamera.ui.localization.AppLanguage
import com.example.gpsmapcamera.ui.localization.stampText
import java.util.Locale

/** Everything needed to draw one stamp, captured at a single moment. */
data class StampContent(
    val location: LocationData,
    val sensors: SensorData,
    val template: StampTemplateConfig,
    val note: String,
    val branding: StampBranding = StampBranding(),
    val timestampMs: Long = System.currentTimeMillis(),
    val showAppBadge: Boolean = template.showAppBadge,
    val cameraIndicator: String? = null,
    val mapImage: MapImage? = null
)

/**
 * One layout for every template, shared by the camera preview and the saved picture. Everything sits
 * inside a single box: a line with the status tag and the app badge, and below it the map (or compass),
 * the text and the QR code side by side. Sizes are in dp for a picture 411 dp wide.
 */
object StampLayout {
    const val DESIGN_WIDTH = 411f
    const val CORNER = 10f
    const val PADDING_H = 9f
    const val PADDING_V = 8f
    const val GAP = 9f
    const val HEADER_HEIGHT = 14f
    const val HEADER_GAP = 5f
    const val HEADER_TEXT = 8f
    const val TAG_PADDING = 6f
    const val TAG_CORNER = 4f
    const val BADGE_LOGO = 11f
    const val STRIPE = 4f
    const val PICTURE_CORNER = 6f
    const val COMPANY_LOGO = 30f
    const val COMPASS_LABEL = 7.5f
    const val COMPASS_LABEL_HEIGHT = 12f
    const val TITLE_TEXT = 14f
    const val COMPANY_TEXT = 12f
    const val BODY_TEXT = 10.75f
    const val CLOCK_TEXT = 22f
    const val CLOCK_DATE_TEXT = 12f
    const val CLOCK_HEIGHT = 32f

    /** Colour of the "Progress: 65% | In Progress" line of the Construction Site Progress template. */
    const val PROGRESS_GREEN = "#9BE15D"

    /** Text next to two pictures gets less room. */
    const val NARROW_TEXT_FACTOR = 1f

    /** Site Inspection & Defect, Field Work & Job Completion and Material Delivery Proof print many lines, so their text is smaller. */
    const val COMPACT_TEXT_FACTOR = 0.85f

    /** Text size factor of a stamp; the box, pictures and padding never change with it. */
    fun textFactor(template: StampTemplateConfig, pair: Boolean): Float {
        val base = if (pair) NARROW_TEXT_FACTOR else 1f
        val compact = template.templateId == SITE_INSPECTION_DEFECT_TEMPLATE_ID || template.templateId == FIELD_WORK_JOB_TEMPLATE_ID ||
            template.templateId == MATERIAL_DELIVERY_PROOF_TEMPLATE_ID
        return if (compact) base * COMPACT_TEXT_FACTOR else base
    }

    private const val PICTURE = 98f
    private const val PICTURE_IN_PAIR_MAX = 76f

    /** Map, QR code and compass always have the same size, so their edges line up. */
    fun pictureSize(template: StampTemplateConfig, pair: Boolean): Float {
        val size = PICTURE * template.mapScalePercent.coerceIn(50, 120) / 100f
        return if (pair) size.coerceAtMost(PICTURE_IN_PAIR_MAX) else size
    }
}

enum class StampPicture { MAP, QR_CODE, COMPASS }

/** Pictures to the left and to the right of the text. */
data class StampPictures(val left: StampPicture?, val right: StampPicture?) {
    val isPair: Boolean get() = left != null && right != null
}

fun stampPictures(template: StampTemplateConfig, location: LocationData): StampPictures {
    val map = StampPicture.MAP.takeIf { template.showMapThumbnail }
    return when (template.styleType) {
        TemplateStyleType.SCAN_LOCATION -> StampPictures(map, StampPicture.QR_CODE.takeIf { location.hasCoordinates })
        TemplateStyleType.NAVIGATION_COMPASS -> {
            val compass = StampPicture.COMPASS.takeIf { template.showCompass }
            if (template.compassPosition == CompassPositionOption.LEFT) StampPictures(compass, map) else StampPictures(map, compass)
        }
        else -> StampPictures(map, null)
    }
}

/** "Lat … Long …" with both words in the app language. */
private fun localizedCoordinates(location: LocationData, template: StampTemplateConfig): String {
    val text = location.formattedCoordinates(template.coordinateFormat)
    if (!location.hasCoordinates) return stampText(text)
    return text.replaceFirst("Lat ", stampText("Lat") + " ").replaceFirst(" Long ", " " + stampText("Long") + " ")
}

/** Coloured tag of reporting-style templates, e.g. "Check In"; null for all others. */
val StampTemplateConfig.statusTag: String?
    get() = statusLabel.takeIf { styleType == TemplateStyleType.REPORTING && it.isNotBlank() }?.let { stampText(it) }

enum class StampRowStyle { COMPANY, TITLE, BODY, NUMBER, META, PROJECT, PROGRESS }

data class StampRow(
    val text: String,
    val style: StampRowStyle,
    val singleLine: Boolean = true,
    /** Part of [text] drawn bold in [highlightColor], e.g. the priority in "Priority: High". */
    val highlight: String? = null,
    val highlightColor: Long? = null,
    /** Draws the row as white text on a rounded badge of this colour, e.g. "Result: Failed". */
    val badgeColor: Long? = null
) {
    /** Many measurements wrap onto a second line, the address onto a third, instead of being cut off. */
    val maxLines: Int get() = when {
        singleLine && style != StampRowStyle.META -> 1
        // The full address may use a third line instead of shrinking.
        style == StampRowStyle.BODY -> 3
        else -> 2
    }
}

/**
 * Text rows of a stamp in display order. The camera preview, saved photos and videos all use this
 * list, so what is shown on screen is exactly what gets saved.
 */
fun buildStampRows(
    location: LocationData,
    sensors: SensorData,
    template: StampTemplateConfig,
    note: String,
    branding: StampBranding,
    timestampMs: Long
): List<StampRow> = buildList {
    fun row(text: String, style: StampRowStyle = StampRowStyle.BODY, singleLine: Boolean = true) =
        add(StampRow(text, style, singleLine))
    fun st(text: String) = stampText(text)

    // Construction Site Progress template: its Project Details come first. Empty fields are left out.
    if (template.templateId == CONSTRUCTION_PROGRESS_TEMPLATE_ID && branding.progress.hasAnyDetail) {
        val progress = branding.progress
        if (progress.projectName.isNotBlank()) row(progress.projectName.trim(), StampRowStyle.PROJECT)
        val work = listOf(progress.workType, progress.floorArea).map { it.trim() }.filter { it.isNotBlank() }
        if (work.isNotEmpty()) row(work.joinToString(" · ") { st(it) })
        row("${st("Progress")}: ${progress.progressPercent}% | ${st(progress.workStatus.label)}", StampRowStyle.PROGRESS)
    }
    // Site Inspection & Defect template.
    if (template.templateId == SITE_INSPECTION_DEFECT_TEMPLATE_ID && branding.inspection.hasAnyDetail) {
        val inspection = branding.inspection
        row(st("SITE INSPECTION REPORT"), StampRowStyle.PROJECT)
        val site = listOf(inspection.siteName, inspection.floorArea).map { it.trim() }.filter { it.isNotBlank() }
        if (site.isNotEmpty()) row(site.joinToString(" · "))
        if (inspection.inspectionType.isNotBlank()) row(st(inspection.inspectionType.trim()))
        inspection.result?.let { add(StampRow("${st("Result")}: ${st(it.label)}", StampRowStyle.META, badgeColor = it.colorHex)) }
        val issue = inspection.defectType.trim().takeIf { it.isNotBlank() }?.let { "${st("Issue")}: ${st(it)}" }
        val priority = inspection.priority
        val issueLine = listOfNotNull(issue, priority?.let { "${st("Priority")}: ${st(it.label)}" }).joinToString("  |  ")
        if (issueLine.isNotBlank()) {
            add(StampRow(issueLine, StampRowStyle.BODY, highlight = priority?.label?.let { st(it) }, highlightColor = priority?.colorHex))
        }
        if (inspection.inspectorName.isNotBlank()) row("${st("Inspector")}: ${inspection.inspectorName.trim()}")
    }
    // Field Work & Job Completion template.
    if (template.templateId == FIELD_WORK_JOB_TEMPLATE_ID && branding.fieldWork.hasAnyDetail) {
        val job = branding.fieldWork
        row(st("FIELD WORK REPORT"), StampRowStyle.PROJECT)
        if (job.customerName.isNotBlank()) row("${st("Customer")}: ${job.customerName.trim()}")
        if (job.serviceType.isNotBlank()) row("${st("Service")}: ${st(job.serviceType.trim())}")
        val reference = listOfNotNull(
            job.jobId.trim().takeIf { it.isNotBlank() }?.let { "${st("Job ID")}: $it" },
            job.technicianName.trim().takeIf { it.isNotBlank() }?.let { "${st("Technician")}: $it" }
        )
        if (reference.isNotEmpty()) row(reference.joinToString(" · "))
        job.status?.let {
            add(StampRow("${st("Status")}: ${st(it.label)}", StampRowStyle.BODY, highlight = st(it.label), highlightColor = it.colorHex))
        }
        if (job.workNotes.isNotBlank()) row("${st("Notes")}: ${job.workNotes.trim()}", singleLine = false)
    }
    // Material Delivery Proof template.
    if (template.templateId == MATERIAL_DELIVERY_PROOF_TEMPLATE_ID && branding.delivery.hasAnyDetail) {
        val delivery = branding.delivery
        row(st("MATERIAL DELIVERY PROOF"), StampRowStyle.PROJECT)
        if (delivery.projectName.isNotBlank()) row("${st("Project")}: ${delivery.projectName.trim()}")
        if (delivery.materialType.isNotBlank()) row("${st("Material")}: ${st(delivery.materialType.trim())}")
        val amount = listOf(delivery.quantity, st(delivery.unit.trim())).map { it.trim() }.filter { it.isNotBlank() }.joinToString(" ")
        if (amount.isNotBlank()) add(StampRow("${st("Quantity")}: $amount", StampRowStyle.BODY, highlight = amount))
        val sources = listOfNotNull(
            delivery.supplierName.trim().takeIf { it.isNotBlank() }?.let { "${st("Supplier")}: $it" },
            delivery.vehicleNumber.trim().takeIf { it.isNotBlank() }?.let { "${st("Vehicle")}: $it" }
        )
        if (sources.isNotEmpty()) row(sources.joinToString(" · "))
        if (delivery.invoiceNumber.isNotBlank()) row("${st("Invoice / DN")}: ${delivery.invoiceNumber.trim()}")
        delivery.status?.let {
            add(StampRow("${st("Status")}: ${st(it.label)}", StampRowStyle.BODY, highlight = st(it.label), highlightColor = it.colorHex))
        }
    }
    if (template.showCompanyName && branding.companyName.isNotBlank()) {
        row(branding.companyName, StampRowStyle.COMPANY)
    }
    if (template.showShortAddress) {
        val flag = if (template.showCountryFlag) " ${location.flagEmoji}" else ""
        row(st(location.headerTitle) + flag, StampRowStyle.TITLE)
    }
    if (template.showFullAddress && location.fullAddress.isNotBlank()) {
        row(location.fullAddress, singleLine = false)
    }
    if (template.showLatLong) row(localizedCoordinates(location, template))
    if (template.showPlusCode && location.hasCoordinates) {
        row("${st("Plus Code")} : ${PlusCodeUtil.encode(location.latitude, location.longitude)}")
    }
    if (template.showDateTime && !template.usesLargeClock) {
        row(StampRenderer.formatStampDate(timestampMs, template.dateTimePattern, template.showTimeZone))
    }
    if (template.showProjectName && branding.projectName.isNotBlank()) row("${st("Project")} : ${branding.projectName}")
    if (template.showSiteNotes && branding.siteNotes.isNotBlank()) row("${st("Site Notes")} : ${branding.siteNotes}")
    if (template.showNote && note.isNotBlank()) row("${st("Note")} : ${st(note)}")
    if (template.showPersonName && template.personName.isNotBlank()) row("${st("Name")} : ${template.personName}")
    if (template.showContactNumber && template.contactNumber.isNotBlank()) row("${st("Contact")} : ${template.contactNumber}")
    if (template.showNumbering) row("${st("No")} : ${template.sequenceNumber}", StampRowStyle.NUMBER)
    if (template.showAzimuthBearing) {
        row(st("Azimuth/Bearing") + String.format(Locale.US, " : %.2f°", sensors.azimuthDegrees))
    }
    val isCompassLayout = template.styleType == TemplateStyleType.NAVIGATION_COMPASS
    if (template.showOrientationLabel && !(isCompassLayout && template.showCompass)) row(st(sensors.orientationLabel))

    // The app has no weather, air quality or microphone level source, so those show "-" instead of
    // printing a made-up zero on a proof photo.
    val telemetry = buildList {
        if (template.showAltitude) add("⛰ ${location.altitudeText}")
        if (template.showMagneticField) add(String.format(Locale.US, "🧲 %.2f µT", sensors.magneticFieldMicroTesla))
        if (template.showWeather) add("- ° C")
        if (template.showWind) add("- km/h")
        if (template.showHumidity) add("- %")
        if (template.showPressure) add(sensors.pressureText)
        if (template.showAccuracy) add(location.accuracyText)
        if (template.showSoundLevel) add("- dB")
        if (template.showAqi) add("AQI -")
        if (template.showCompass && !isCompassLayout) {
            add("${sensors.azimuthDegrees.toInt()}° ${sensors.cardinalDirection}")
        }
    }
    if (telemetry.isNotEmpty()) row(telemetry.joinToString("   "), StampRowStyle.META)
}

/** Time, date and weekday of the large clock. */
fun stampClockTexts(timestampMs: Long): Triple<String, String, String> {
    val locale = AppLanguage.dateLocale
    val moment = Date(timestampMs)
    return Triple(
        SimpleDateFormat("hh:mm a", locale).format(moment).uppercase(locale),
        SimpleDateFormat("dd MMMM yyyy", locale).format(moment),
        SimpleDateFormat("EEEE", locale).format(moment)
    )
}

/** DateTime-style templates show a large clock, unless the user picked their own date format. */
val StampTemplateConfig.usesLargeClock: Boolean
    get() = styleType == TemplateStyleType.DATETIME && dateTimePattern == DEFAULT_DATE_TIME_PATTERN

/** The template's own logo, or the company logo shared by all templates. */
fun StampTemplateConfig.logoUri(branding: StampBranding): String? =
    if (!showLogo) null else customLogoUri?.ifBlank { null } ?: branding.logoUri
