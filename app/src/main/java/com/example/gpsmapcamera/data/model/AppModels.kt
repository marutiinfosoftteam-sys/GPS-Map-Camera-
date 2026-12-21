package com.example.gpsmapcamera.data.model

import java.util.Locale
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class CameraMode {
    SHARE_PHOTO,
    PHOTO,
    VIDEO,
    REPORTS
}

enum class FlashMode {
    OFF,
    ON,
    AUTO,
    TORCH
}

enum class AspectRatioOption(val label: String) {
    RATIO_4_3("4:3"),
    RATIO_16_9("16:9"),
    RATIO_1_1("1:1"),
    FULL("Full")
}

enum class GridMode(val label: String) {
    OFF("Off"),
    GRID_3X3("3x3"),
    GOLDEN("Phi")
}

enum class MapStyleType(val label: String) {
    NORMAL("Normal"),
    SATELLITE("Satellite"),
    TERRAIN("Terrain"),
    HYBRID("Hybrid")
}

enum class CoordinateFormat(val label: String) {
    DECIMAL("Decimal"),
    DMS("DMS")
}

enum class TemplateStyleType {
    ADVANCE,
    DATETIME,
    SCAN_LOCATION,
    CLASSIC,
    REPORTING,
    NAVIGATION_COMPASS
}

enum class StampFontStyle(val label: String) {
    SF_UI("Sf ui Text"),
    ROBOTO("Roboto"),
    MONOSPACE("Monospace"),
    SERIF("Serif")
}

enum class StampSizeOption(val label: String, val scale: Float) {
    SMALL("Small", 0.88f),
    MEDIUM("Medium", 1.0f),
    LARGE("Large", 1.12f)
}

enum class StampPositionOption(val label: String) {
    BOTTOM("Bottom"),
    TOP("Top")
}

enum class CompassPositionOption(val label: String) {
    LEFT("Left"),
    RIGHT("Right")
}

enum class AppThemeMode(val label: String) {
    LIGHT("Light Mode"),
    DARK("Dark Mode"),
    SYSTEM("System Default")
}

enum class VolumeButtonAction(val label: String) {
    PHOTO_CAPTURE("Photo Capture"),
    ZOOM("Zoom"),
    SYSTEM_VOLUME("System Volume")
}

enum class ScreenTapAction(val label: String) {
    FOCUS("Focus"),
    CAPTURE("Capture Photo"),
    OFF("Off")
}

enum class StampOrientationOption(val label: String) {
    AUTOMATIC("Automatic"),
    PORTRAIT("Portrait"),
    LANDSCAPE("Landscape")
}

enum class FileNameComponentType(val label: String, val hasSubSetting: Boolean = true) {
    DATE_TIME("Date and Time", true),
    SEQUENCE_NUMBER("Sequence Number", true),
    CUSTOM_NAME_1("Custom Name 1", true),
    CUSTOM_NAME_2("Custom Name 2", true),
    CUSTOM_NAME_3("Custom Name 3", true),
    FULL_ADDRESS("Full Address", false),
    LAT_LONG("Latitude/Longitude", true),
    PLUS_CODE("Plus Code", false),
    TIME_ZONE("Time Zone", false),
    NOTE("Note", false)
}

data class FileNameComponentItem(
    val type: FileNameComponentType,
    val enabled: Boolean
)

/**
 * One resolved position. The defaults are deliberately empty: nothing here may look like a real
 * place until GPS (or the user, through a saved address) has supplied it.
 */
data class LocationData(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val altitudeMeters: Double = 0.0,
    val accuracyMeters: Float = 0f,
    val city: String = "",
    val state: String = "",
    val country: String = "",
    val countryCode: String = "",
    val fullAddress: String = "",
    val line1: String = "",
    val line2: String = "",
    val line3: String = "",
    val isLiveFix: Boolean = false,
    val hasCoordinates: Boolean = true,
    val hasAltitude: Boolean = false
) {
    val altitudeText: String
        get() = if (hasAltitude) "${altitudeMeters.roundToInt()} m" else "- m"

    val accuracyText: String
        get() = if (accuracyMeters > 0f) String.format(Locale.US, "±%.1f m", accuracyMeters) else "± - m"

    val headerTitle: String
        get() = listOf(city, state, country)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
            .ifBlank { "Current Location" }

    val shortAddress: String
        get() = listOf(city, state, country)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")

    val flagEmoji: String
        get() {
            val resolvedCode = countryCode.ifBlank { inferCountryCodeFromText(country, fullAddress) }
            return countryCodeToFlagEmoji(resolvedCode)
        }

    fun formattedCoordinates(format: CoordinateFormat): String {
        if (!hasCoordinates) return WAITING_FOR_GPS
        return when (format) {
            CoordinateFormat.DECIMAL ->
                String.format(Locale.US, "Lat %.6f° Long %.6f°", latitude, longitude)
            CoordinateFormat.DMS ->
                "Lat ${toDms(latitude, isLat = true)} Long ${toDms(longitude, isLat = false)}"
        }
    }

    fun shortLatLong(): String =
        if (hasCoordinates) String.format(Locale.US, "Lat %.4f Long %.4f", latitude, longitude) else WAITING_FOR_GPS

    companion object {
        const val WAITING_FOR_GPS = "Waiting for GPS…"

        /** State before the first GPS fix. */
        val Unknown = LocationData(hasCoordinates = false)
    }
}

fun countryCodeToFlagEmoji(code: String): String {
    val clean = code.trim().uppercase(Locale.US)
    if (clean.length != 2 || !clean[0].isLetter() || !clean[1].isLetter()) return "📍"
    val first = Character.codePointAt(clean, 0) - 0x41 + 0x1F1E6
    val second = Character.codePointAt(clean, 1) - 0x41 + 0x1F1E6
    return String(Character.toChars(first)) + String(Character.toChars(second))
}

private val countryNameToIsoCache: Map<String, String> by lazy {
    val map = HashMap<String, String>(512)
    for (iso in Locale.getISOCountries()) {
        val en = Locale("", iso).getDisplayCountry(Locale.ENGLISH).trim().lowercase(Locale.US)
        if (en.isNotBlank()) map[en] = iso
        val def = Locale("", iso).getDisplayCountry(Locale.getDefault()).trim().lowercase(Locale.US)
        if (def.isNotBlank()) map[def] = iso
    }
    map["usa"] = "US"
    map["uk"] = "GB"
    map["uae"] = "AE"
    map
}

fun inferCountryCodeFromText(vararg candidates: String): String {
    for (raw in candidates) {
        if (raw.isBlank()) continue
        val tokens = raw.split(",").map { it.trim().lowercase(Locale.US) }.filter { it.isNotBlank() }
        for (token in tokens.asReversed()) {
            countryNameToIsoCache[token]?.let { return it }
            val stripped = token.replace(Regex("[0-9]"), "").trim()
            if (stripped.isNotBlank()) {
                countryNameToIsoCache[stripped]?.let { return it }
            }
        }
    }
    return ""
}

fun toDms(decimal: Double, isLat: Boolean): String {
    val hemi = if (isLat) {
        if (decimal >= 0) "N" else "S"
    } else {
        if (decimal >= 0) "E" else "W"
    }
    val absVal = abs(decimal)
    val deg = absVal.toInt()
    val minFloat = (absVal - deg) * 60.0
    val min = minFloat.toInt()
    val sec = (minFloat - min) * 60.0
    return String.format(Locale.US, "%d°%02d'%04.1f\"%s", deg, min, sec, hemi)
}

data class SensorData(
    val azimuthDegrees: Float = 0f,
    val rollDegrees: Float = 0f,
    val magneticFieldMicroTesla: Float = 0f,
    val pressureHpa: Float = 0f,
    val windSpeedKmh: Float = 0f,
    val humidityPercent: Int = 0,
    val temperatureCelsius: Float = 0.0f,
    val soundLevelDb: Int = 0,
    val hasMagnetometer: Boolean = false,
    val hasBarometer: Boolean = false
) {
    val pressureText: String
        get() = if (pressureHpa > 0f) "${pressureHpa.roundToInt()} hpa" else "- hpa"

    val cardinalDirection: String
        get() {
            val dirs = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
            val normalized = ((azimuthDegrees % 360f) + 360f) % 360f
            val idx = ((normalized + 22.5f) / 45f).toInt() % 8
            return dirs[idx]
        }

    val orientationLabel: String
        get() = when (cardinalDirection) {
            "N" -> "Facing North"
            "NE" -> "Facing North East"
            "E" -> "Facing East"
            "SE" -> "Facing South East"
            "S" -> "Facing South"
            "SW" -> "Facing South West"
            "W" -> "Facing West"
            else -> "Facing North West"
        }
}

data class SavedLocation(
    val id: Long = 0L,
    /** For the user's own reference only; never printed on photos. */
    val title: String,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Int = DEFAULT_RADIUS_METERS,
    /** The part of the address the user can edit (street, area). */
    val line1: String,
    // Addresses saved by earlier versions kept the rest of the address in these two lines.
    val line2: String = "",
    val line3: String = "",
    val mapType: MapStyleType = MapStyleType.NORMAL,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    // City, state and country always come from the map position and can't be edited.
    val city: String = "",
    val state: String = "",
    val country: String = "",
    val countryCode: String = "",
    val postalCode: String = ""
) {
    private val isLegacy: Boolean get() = city.isBlank() && state.isBlank() && country.isBlank()

    // Earlier versions: line2 = "Area, City", line3 = "State, PIN, Country".
    private val line3Parts: List<String> get() = line3.split(",").map { it.trim() }.filter { it.isNotBlank() }

    val shownCity: String get() = if (isLegacy) line2.substringAfterLast(",").trim() else city
    val shownState: String
        get() = if (isLegacy) line3Parts.dropLast(1).firstOrNull { part -> part.none(Char::isDigit) }.orEmpty() else state
    val shownCountry: String get() = if (isLegacy) line3Parts.lastOrNull().orEmpty() else country

    /** "City, State, Country", like the detected address. */
    val shortAddress: String
        get() = listOf(shownCity, shownState, shownCountry).map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(", ")

    /** The address text as the user can edit it. */
    val addressText: String
        get() = listOf(line1, line2, line3).map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(", ")

    val fullAddress: String
        get() = if (isLegacy) {
            addressText
        } else {
            listOf(
                line1.trim(),
                city.trim(),
                listOf(state.trim(), postalCode.trim()).filter { it.isNotBlank() }.joinToString(" "),
                country.trim()
            ).filter { it.isNotBlank() }.distinct().joinToString(", ")
        }

    /**
     * Address printed on photos: the saved name first (e.g. "Maruti InfoSoft, 423, Apple Square, …"),
     * unless the address text already contains it.
     */
    val stampAddress: String
        get() {
            val name = title.trim()
            val full = fullAddress
            return if (name.isBlank() || full.contains(name, ignoreCase = true)) full
            else listOf(name, full).filter { it.isNotBlank() }.joinToString(", ")
        }

    /** True when [here] is inside this address's radius. An unknown position is never inside. */
    fun contains(here: LocationData): Boolean =
        here.hasCoordinates && distanceMeters(latitude, longitude, here.latitude, here.longitude) <= radiusMeters

    fun toLocationData(): LocationData = LocationData(
        latitude = latitude,
        longitude = longitude,
        city = shownCity,
        state = shownState,
        country = shownCountry,
        countryCode = countryCode.ifBlank { inferCountryCodeFromText(shownCountry, line3, fullAddress) },
        fullAddress = stampAddress,
        line1 = line1,
        line2 = line2,
        line3 = line3,
        isLiveFix = false
    )

    companion object {
        const val DEFAULT_RADIUS_METERS = 25
        const val MIN_RADIUS_METERS = 25
        const val MAX_RADIUS_METERS = 1000
    }
}

/** Great-circle distance in metres. */
fun distanceMeters(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val p1 = Math.toRadians(lat1)
    val p2 = Math.toRadians(lat2)
    val halfDLat = Math.toRadians(lat2 - lat1) / 2
    val halfDLng = Math.toRadians(lng2 - lng1) / 2
    val a = sin(halfDLat) * sin(halfDLat) + cos(p1) * cos(p2) * sin(halfDLng) * sin(halfDLng)
    return 2 * 6_371_008.8 * asin(sqrt(a.coerceIn(0.0, 1.0)))
}

data class StampTemplateConfig(
    val templateId: String = "advance_template",
    val name: String = "Advance Template",
    val styleType: TemplateStyleType = TemplateStyleType.ADVANCE,
    val isNew: Boolean = false,
    val mapType: MapStyleType = MapStyleType.SATELLITE,
    val showMapThumbnail: Boolean = true,
    val showShortAddress: Boolean = true,
    val showFullAddress: Boolean = true,
    val showCountryFlag: Boolean = true,
    val showLatLong: Boolean = true,
    val coordinateFormat: CoordinateFormat = CoordinateFormat.DECIMAL,
    val showPlusCode: Boolean = false,
    val showDateTime: Boolean = true,
    val dateTimePattern: String = DEFAULT_DATE_TIME_PATTERN,
    val showTimeZone: Boolean = true,
    val showNumbering: Boolean = false,
    val sequenceNumber: Int = 1,
    val showLogo: Boolean = false,
    val customLogoUri: String? = null,
    val showNote: Boolean = true,
    val showPersonName: Boolean = false,
    val personName: String = "John Doe",
    val showContactNumber: Boolean = false,
    val contactNumber: String = "",
    val showWeather: Boolean = false,
    val showCompass: Boolean = false,
    val showMagneticField: Boolean = false,
    val showWind: Boolean = false,
    val showHumidity: Boolean = false,
    val showPressure: Boolean = false,
    val showAltitude: Boolean = false,
    val showAccuracy: Boolean = false,
    val showSoundLevel: Boolean = false,
    val showOrientationLabel: Boolean = false,
    val showAqi: Boolean = false,
    val showAzimuthBearing: Boolean = false,
    val showAppBadge: Boolean = true,
    val showCompanyName: Boolean = false,
    val showProjectName: Boolean = false,
    val showSiteNotes: Boolean = false,
    /** Coloured tag above the map thumbnail of reporting-style templates. */
    val statusLabel: String = "Check In",
    /** Draws a stripe in [accentHex] down the left edge of the card. */
    val showAccentStripe: Boolean = false,
    val fontStyle: StampFontStyle = StampFontStyle.SF_UI,
    val stampColorMode: String = "Multiple",
    val stampSize: StampSizeOption = StampSizeOption.MEDIUM,
    val stampPosition: StampPositionOption = StampPositionOption.BOTTOM,
    val compassPosition: CompassPositionOption = CompassPositionOption.LEFT,
    val mapScalePercent: Int = 78,
    val overlayOpacity: Float = 0.68f,
    val accentHex: Long = 0xFFFFD000L
)

/** Company and project details shared by every template that shows them. */
data class StampBranding(
    val companyName: String = "",
    val logoUri: String? = null,
    val projectName: String = "",
    val siteNotes: String = "",
    /** Project Details of the Construction Site Progress template (only that template prints them). */
    val progress: ConstructionProgress = ConstructionProgress(),
    /** Details of the Site Inspection & Defect template (only that template prints them). */
    val inspection: SiteInspection = SiteInspection(),
    /** Details of the Field Work & Job Completion template (only that template prints them). */
    val fieldWork: FieldWorkJob = FieldWorkJob(),
    /** Details of the Material Delivery Proof template (only that template prints them). */
    val delivery: MaterialDelivery = MaterialDelivery()
)

/** Site Inspection & Defect template. */
const val SITE_INSPECTION_DEFECT_TEMPLATE_ID = "site_inspection_defect_template"

val InspectionTypes: List<String> = listOf(
    "General Site Inspection",
    "Quality Inspection",
    "Safety Inspection",
    "Structural Inspection",
    "Electrical Inspection",
    "Plumbing Inspection",
    "Waterproofing Inspection",
    "Fire Safety Inspection",
    "Material Inspection",
    "Defect Inspection",
    "Final Handover Inspection",
    "Other"
)

val DefectTypes: List<String> = listOf(
    "Wall Crack",
    "Water Leakage",
    "Dampness",
    "Surface Damage",
    "Poor Finishing",
    "Electrical Fault",
    "Plumbing Fault",
    "Unsafe Condition",
    "Material Defect",
    "Incomplete Work",
    "Other"
)

enum class InspectionResult(val label: String, val colorHex: Long) {
    PASSED("Passed", 0xFF16A34A),
    FAILED("Failed", 0xFFDC2626),
    PENDING("Pending", 0xFFD97706),
    REINSPECTION("Re-inspection Required", 0xFFEA580C)
}

enum class PriorityLevel(val label: String, val colorHex: Long) {
    LOW("Low", 0xFF4ADE80),
    MEDIUM("Medium", 0xFFFBBF24),
    HIGH("High", 0xFFF87171),
    CRITICAL("Critical", 0xFFFF4D4D)
}

/** Details of the Site Inspection & Defect template, saved with the camera settings. */
data class SiteInspection(
    val siteName: String = "",
    val inspectionType: String = "",
    val floorArea: String = "",
    val result: InspectionResult? = null,
    val defectType: String = "",
    val priority: PriorityLevel? = null,
    val inspectorName: String = ""
) {
    /** Project / Site Name, Inspection Type, Inspection Result and Issue / Defect Type are required. */
    val isComplete: Boolean
        get() = siteName.isNotBlank() && inspectionType.isNotBlank() && result != null && defectType.isNotBlank()
    val hasAnyDetail: Boolean
        get() = siteName.isNotBlank() || inspectionType.isNotBlank() || floorArea.isNotBlank() || result != null ||
            defectType.isNotBlank() || priority != null || inspectorName.isNotBlank()
}

/** Field Work & Job Completion template. */
const val FIELD_WORK_JOB_TEMPLATE_ID = "field_work_job_template"

val ServiceTypes: List<String> = listOf(
    "Site Visit",
    "Installation",
    "Maintenance",
    "Repair",
    "Electrical Service",
    "Plumbing Service",
    "HVAC / AC Service",
    "Telecom Service",
    "Internet / Network Service",
    "Solar Installation",
    "Equipment Service",
    "Cleaning Service",
    "Delivery Service",
    "Survey / Field Visit",
    "Other"
)

enum class JobStatus(val label: String, val colorHex: Long) {
    PENDING("Pending", 0xFFFBBF24),
    IN_PROGRESS("In Progress", 0xFF60A5FA),
    COMPLETED("Completed", 0xFF4ADE80),
    ON_HOLD("On Hold", 0xFFCBD5E1),
    REVISIT("Revisit Required", 0xFFFB923C),
    CANCELLED("Cancelled", 0xFFF87171)
}

/** Details of the Field Work & Job Completion template, saved with the camera settings. */
data class FieldWorkJob(
    val customerName: String = "",
    val serviceType: String = "",
    val jobId: String = "",
    val technicianName: String = "",
    val status: JobStatus? = null,
    val workNotes: String = ""
) {
    /** Customer / Job Name, Service Type and Job Status are required. */
    val isComplete: Boolean get() = customerName.isNotBlank() && serviceType.isNotBlank() && status != null
    val hasAnyDetail: Boolean
        get() = customerName.isNotBlank() || serviceType.isNotBlank() || jobId.isNotBlank() ||
            technicianName.isNotBlank() || status != null || workNotes.isNotBlank()
}

/** Material Delivery Proof template (replaces the old Delivery Proof template). */
const val MATERIAL_DELIVERY_PROOF_TEMPLATE_ID = "material_delivery_proof_template"

val MaterialTypes: List<String> = listOf(
    "Cement",
    "Sand",
    "Aggregate",
    "Bricks",
    "Concrete Blocks",
    "Steel / TMT Bars",
    "Ready Mix Concrete",
    "Tiles",
    "Marble / Granite",
    "Paint",
    "Electrical Materials",
    "Plumbing Materials",
    "Timber / Plywood",
    "Hardware",
    "Construction Equipment",
    "Other"
)

val DeliveryUnits: List<String> = listOf(
    "Bags",
    "Pieces",
    "Kg",
    "Metric Tons",
    "Cubic Meter",
    "Cubic Feet",
    "Square Meter",
    "Square Feet",
    "Meter",
    "Liter",
    "Boxes",
    "Bundles",
    "Truckloads",
    "Other"
)

enum class DeliveryStatus(val label: String, val colorHex: Long) {
    RECEIVED("Received", 0xFF4ADE80),
    PARTIALLY_RECEIVED("Partially Received", 0xFFFBBF24),
    PENDING("Pending", 0xFF60A5FA),
    REJECTED("Rejected", 0xFFF87171),
    RETURNED("Returned", 0xFFFB923C)
}

/** Longest quantity text, e.g. "1250.5". */
const val DELIVERY_QUANTITY_MAX_LENGTH = 10

/** Details of the Material Delivery Proof template, saved with the camera settings. */
data class MaterialDelivery(
    val projectName: String = "",
    val materialType: String = "",
    val quantity: String = "",
    val unit: String = "",
    val supplierName: String = "",
    val vehicleNumber: String = "",
    val invoiceNumber: String = "",
    val status: DeliveryStatus? = null
) {
    /** Project / Site Name, Material Type, Quantity, Unit and Delivery Status are required. */
    val isComplete: Boolean
        get() = projectName.isNotBlank() && materialType.isNotBlank() && quantity.isNotBlank() && unit.isNotBlank() && status != null
    val hasAnyDetail: Boolean
        get() = projectName.isNotBlank() || materialType.isNotBlank() || quantity.isNotBlank() || unit.isNotBlank() ||
            supplierName.isNotBlank() || vehicleNumber.isNotBlank() || invoiceNumber.isNotBlank() || status != null
}

/** Templates that open their own details screen when picked. */
val WORK_TEMPLATE_IDS: Set<String> = setOf(
    CONSTRUCTION_PROGRESS_TEMPLATE_ID,
    SITE_INSPECTION_DEFECT_TEMPLATE_ID,
    FIELD_WORK_JOB_TEMPLATE_ID,
    MATERIAL_DELIVERY_PROOF_TEMPLATE_ID
)

/** Longest Remarks / Work Notes text. */
const val WORK_NOTES_MAX_LENGTH = 250

/** Template that asks for Project Details before use and prints them on the stamp. */
const val CONSTRUCTION_PROGRESS_TEMPLATE_ID = "construction_progress_template"

/** Work types offered by the Construction Site Progress template. */
val ConstructionWorkTypes: List<String> = listOf(
    "Site Preparation",
    "Excavation Work",
    "Foundation Work",
    "Reinforcement Work",
    "Formwork / Shuttering",
    "Concrete Work",
    "Brickwork / Blockwork",
    "Plastering Work",
    "Flooring Work",
    "Waterproofing Work",
    "Electrical Work",
    "Plumbing Work",
    "Painting Work",
    "Roofing Work",
    "Finishing Work",
    "Other"
)

enum class WorkStatus(val label: String, val dotHex: Long) {
    NOT_STARTED("Not Started", 0xFF9CA3AF),
    IN_PROGRESS("In Progress", 0xFFF59E0B),
    ON_HOLD("On Hold", 0xFFEF4444),
    COMPLETED("Completed", 0xFF22C55E)
}

/** Project Details of the Construction Site Progress template, saved with the camera settings. */
data class ConstructionProgress(
    val projectName: String = "",
    val workType: String = "",
    val floorArea: String = "",
    val workStatus: WorkStatus = WorkStatus.NOT_STARTED,
    val progressPercent: Int = 0
) {
    /** Project Name and Work Type are required. */
    val isComplete: Boolean get() = projectName.isNotBlank() && workType.isNotBlank()
    val hasAnyDetail: Boolean get() = projectName.isNotBlank() || workType.isNotBlank() || floorArea.isNotBlank()
}

const val DEFAULT_DATE_TIME_PATTERN = "EEEE, dd/MM/yyyy hh:mm a"

val PresetTemplates: List<StampTemplateConfig> = listOf(
    StampTemplateConfig(
        templateId = "advance_template",
        name = "Advance Template",
        styleType = TemplateStyleType.ADVANCE,
        mapType = MapStyleType.SATELLITE,
        showMapThumbnail = true,
        showShortAddress = true,
        showFullAddress = true,
        showCountryFlag = true,
        showLatLong = true,
        showDateTime = true,
        showTimeZone = true,
        showNote = true
    ),
    StampTemplateConfig(
        templateId = "datetime_template",
        name = "DateTime Template",
        styleType = TemplateStyleType.DATETIME,
        mapType = MapStyleType.NORMAL,
        showMapThumbnail = false,
        showShortAddress = true,
        showFullAddress = true,
        showCountryFlag = true,
        showLatLong = true,
        showDateTime = true,
        showTimeZone = false,
        showNote = true
    ),
    StampTemplateConfig(
        templateId = "scan_location_template",
        name = "Scan Location Template",
        styleType = TemplateStyleType.SCAN_LOCATION,
        isNew = true,
        mapType = MapStyleType.SATELLITE,
        showMapThumbnail = true,
        showShortAddress = true,
        showFullAddress = true,
        showCountryFlag = true,
        showLatLong = true,
        showDateTime = true,
        showTimeZone = false,
        showNote = true
    ),
    StampTemplateConfig(
        templateId = "classic_template",
        name = "Classic Template",
        styleType = TemplateStyleType.CLASSIC,
        mapType = MapStyleType.SATELLITE,
        showMapThumbnail = true,
        showShortAddress = true,
        showFullAddress = true,
        showCountryFlag = true,
        showLatLong = true,
        showDateTime = true,
        showTimeZone = true,
        showNote = true
    ),
    StampTemplateConfig(
        templateId = "reporting_template",
        name = "Reporting Template",
        styleType = TemplateStyleType.REPORTING,
        accentHex = 0xFF22C55EL,
        mapType = MapStyleType.SATELLITE,
        showMapThumbnail = true,
        showShortAddress = true,
        showFullAddress = true,
        showCountryFlag = true,
        showLatLong = true,
        showDateTime = true,
        showTimeZone = true,
        showNote = true
    ),
    StampTemplateConfig(
        templateId = "navigation_compass_template",
        name = "Navigation Compass Template",
        styleType = TemplateStyleType.NAVIGATION_COMPASS,
        mapType = MapStyleType.SATELLITE,
        showMapThumbnail = true,
        showShortAddress = true,
        showFullAddress = true,
        showCountryFlag = true,
        showLatLong = true,
        showDateTime = true,
        showTimeZone = true,
        showNote = true,
        showCompass = true,
        showMagneticField = true,
        showAltitude = true,
        showOrientationLabel = true,
        showAzimuthBearing = true
    ),

    // Construction and field work
    StampTemplateConfig(
        templateId = CONSTRUCTION_PROGRESS_TEMPLATE_ID,
        name = "Construction Site Progress Template",
        isNew = true,
        styleType = TemplateStyleType.ADVANCE,
        mapType = MapStyleType.NORMAL,
        showNote = false
    ),
    StampTemplateConfig(
        templateId = SITE_INSPECTION_DEFECT_TEMPLATE_ID,
        name = "Site Inspection & Defect Template",
        isNew = true,
        styleType = TemplateStyleType.ADVANCE,
        mapType = MapStyleType.NORMAL,
        showNote = false
    ),
    StampTemplateConfig(
        templateId = FIELD_WORK_JOB_TEMPLATE_ID,
        name = "Field Work & Job Completion Template",
        isNew = true,
        styleType = TemplateStyleType.ADVANCE,
        mapType = MapStyleType.NORMAL,
        showNote = false
    ),
    StampTemplateConfig(
        templateId = "safety_check_template",
        name = "Safety Check Template",
        styleType = TemplateStyleType.REPORTING,
        statusLabel = "Safety",
        accentHex = 0xFFDC2626L,
        showAccentStripe = true,
        showProjectName = true,
        showSiteNotes = true,
        showFullAddress = false,
        showNote = false
    ),
    StampTemplateConfig(
        templateId = "field_attendance_template",
        name = "Field Attendance Template",
        styleType = TemplateStyleType.REPORTING,
        statusLabel = "On Duty",
        accentHex = 0xFF0D9488L,
        showAccentStripe = true,
        mapType = MapStyleType.NORMAL,
        showCompanyName = true,
        showPersonName = true,
        personName = "",
        showNote = false
    ),
    StampTemplateConfig(
        templateId = "material_delivery_template",
        name = "Material Delivery Template",
        styleType = TemplateStyleType.REPORTING,
        statusLabel = "Delivery",
        accentHex = 0xFFD97706L,
        showAccentStripe = true,
        mapType = MapStyleType.NORMAL,
        showCompanyName = true,
        showProjectName = true,
        showNumbering = true
    ),
    StampTemplateConfig(
        templateId = "maintenance_template",
        name = "Maintenance Work Template",
        styleType = TemplateStyleType.REPORTING,
        statusLabel = "Maintenance",
        accentHex = 0xFF7C3AEDL,
        showAccentStripe = true,
        showCompanyName = true,
        showSiteNotes = true,
        showPersonName = true,
        personName = "",
        showNote = false
    ),
    StampTemplateConfig(
        templateId = "road_work_template",
        name = "Road Work Template",
        styleType = TemplateStyleType.ADVANCE,
        accentHex = 0xFFEAB308L,
        showAccentStripe = true,
        mapType = MapStyleType.HYBRID,
        showProjectName = true,
        showSiteNotes = true,
        showAltitude = true,
        showAccuracy = true,
        showNote = false
    ),
    StampTemplateConfig(
        templateId = "land_survey_template",
        name = "Land Survey Template",
        styleType = TemplateStyleType.ADVANCE,
        accentHex = 0xFF65A30DL,
        showAccentStripe = true,
        mapType = MapStyleType.TERRAIN,
        coordinateFormat = CoordinateFormat.DMS,
        showPlusCode = true,
        showAltitude = true,
        showAccuracy = true,
        showProjectName = true,
        showNote = false
    ),
    StampTemplateConfig(
        templateId = "agriculture_template",
        name = "Agriculture Field Template",
        styleType = TemplateStyleType.CLASSIC,
        accentHex = 0xFF15803DL,
        showAccentStripe = true,
        showPlusCode = true,
        showAltitude = true,
        showSiteNotes = true
    ),

    // Business
    StampTemplateConfig(
        templateId = "company_branding_template",
        name = "Company Branding Template",
        styleType = TemplateStyleType.CLASSIC,
        accentHex = 0xFF0EA5E9L,
        showAccentStripe = true,
        mapType = MapStyleType.NORMAL,
        showLogo = true,
        showCompanyName = true,
        showContactNumber = true,
        showNote = false
    ),
    StampTemplateConfig(
        templateId = "real_estate_template",
        name = "Real Estate Template",
        styleType = TemplateStyleType.ADVANCE,
        accentHex = 0xFFBE185DL,
        showAccentStripe = true,
        mapType = MapStyleType.HYBRID,
        showCompanyName = true,
        showContactNumber = true,
        showProjectName = true
    ),
    StampTemplateConfig(
        templateId = MATERIAL_DELIVERY_PROOF_TEMPLATE_ID,
        name = "Material Delivery Proof Template",
        isNew = true,
        styleType = TemplateStyleType.ADVANCE,
        mapType = MapStyleType.NORMAL,
        showNote = false
    ),

    // Simple layouts
    StampTemplateConfig(
        templateId = "event_template",
        name = "Event Template",
        styleType = TemplateStyleType.DATETIME,
        accentHex = 0xFFDB2777L,
        showAccentStripe = true,
        showMapThumbnail = false,
        showFullAddress = false,
        showTimeZone = false
    ),
    StampTemplateConfig(
        templateId = "minimal_template",
        name = "Minimal Template",
        styleType = TemplateStyleType.CLASSIC,
        showMapThumbnail = false,
        showFullAddress = false,
        showTimeZone = false,
        showNote = false
    ),
    StampTemplateConfig(
        templateId = "coordinates_template",
        name = "Coordinates Template",
        styleType = TemplateStyleType.CLASSIC,
        accentHex = 0xFF06B6D4L,
        showAccentStripe = true,
        showMapThumbnail = false,
        showShortAddress = false,
        showFullAddress = false,
        coordinateFormat = CoordinateFormat.DMS,
        showPlusCode = true,
        showAltitude = true,
        showAccuracy = true,
        showNote = false,
        fontStyle = StampFontStyle.MONOSPACE
    )
)

data class FileNameConfig(
    val enabled: Boolean = true,
    val components: List<FileNameComponentItem> = listOf(
        FileNameComponentItem(FileNameComponentType.DATE_TIME, true),
        FileNameComponentItem(FileNameComponentType.SEQUENCE_NUMBER, false),
        FileNameComponentItem(FileNameComponentType.CUSTOM_NAME_1, false),
        FileNameComponentItem(FileNameComponentType.CUSTOM_NAME_2, false),
        FileNameComponentItem(FileNameComponentType.CUSTOM_NAME_3, false),
        FileNameComponentItem(FileNameComponentType.FULL_ADDRESS, false),
        FileNameComponentItem(FileNameComponentType.LAT_LONG, false),
        FileNameComponentItem(FileNameComponentType.PLUS_CODE, false),
        FileNameComponentItem(FileNameComponentType.TIME_ZONE, false),
        FileNameComponentItem(FileNameComponentType.NOTE, false)
    ),
    val dateTimeFormat: String = "yyyyMMdd_hhmma",
    val customName1: String = "ByGPSMapCamera",
    val customName2: String = "Site",
    val customName3: String = "Proof",
    val latLongFormat: CoordinateFormat = CoordinateFormat.DECIMAL,
    val separator: String = "_",
    val nextSequenceNumber: Int = 1
)

data class CameraSettingsState(
    val flashMode: FlashMode = FlashMode.OFF,
    val aspectRatio: AspectRatioOption = AspectRatioOption.RATIO_4_3,
    val timerSeconds: Int = 0,
    val gridMode: GridMode = GridMode.OFF,
    val manualFocus: Boolean = false,
    val mirrorFrontCamera: Boolean = false,
    val shutterSoundEnabled: Boolean = false,
    val whiteBalanceAuto: Boolean = true,
    val cameraLevelEnabled: Boolean = false,
    val videoWithVoice: Boolean = true,
    val exposureIndex: Int = 0,
    val showStampOverlay: Boolean = true,
    val lensFacingBack: Boolean = true,
    val saveOriginalCopy: Boolean = false,
    val quickShareAfterCapture: Boolean = false,
    val showReportsTab: Boolean = true,
    val showAppLogoOnStamp: Boolean = true,
    val showCameraIndicatorOnStamp: Boolean = false,
    val saveToPhoneStorage: Boolean = true,
    val googleDriveConnected: Boolean = false,
    val saveToSdCard: Boolean = false,
    val qrCodeDetectionEnabled: Boolean = false,
    val customNote: String = "Captured by GPS Map Camera",
    val photoResolutionLabel: String = "High",
    val videoQualityLabel: String = "HD",
    val appThemeMode: AppThemeMode = AppThemeMode.LIGHT,
    val volumeButtonAction: VolumeButtonAction = VolumeButtonAction.PHOTO_CAPTURE,
    val screenTapAction: ScreenTapAction = ScreenTapAction.FOCUS,
    val stampOrientation: StampOrientationOption = StampOrientationOption.AUTOMATIC,
    val emailPhotoDefault: String = "Off",
    val companyName: String = "",
    val companyLogoUri: String? = null,
    val projectName: String = "",
    val siteNotes: String = "",
    val constructionProgress: ConstructionProgress = ConstructionProgress(),
    val siteInspection: SiteInspection = SiteInspection(),
    val fieldWorkJob: FieldWorkJob = FieldWorkJob(),
    val materialDelivery: MaterialDelivery = MaterialDelivery()
) {
    val branding: StampBranding
        get() = StampBranding(companyName, companyLogoUri, projectName, siteNotes, constructionProgress, siteInspection, fieldWorkJob, materialDelivery)
}

data class CapturedMediaItem(
    val id: Long,
    val uriString: String,
    val displayName: String,
    val dateAddedSeconds: Long,
    val isVideo: Boolean = false,
    val isReportPdf: Boolean = false,
    val sizeBytes: Long = 0L,
    val relativePath: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val addressSummary: String? = null,
    /** Folder inside the storage folder, e.g. "Default" or "Site 1"; empty for reports. */
    val folder: String = ""
) {
    val mimeType: String
        get() = when {
            isReportPdf -> "application/pdf"
            isVideo -> "video/mp4"
            else -> "image/jpeg"
        }
}

const val DEFAULT_SUBFOLDER = "Default"
val DEFAULT_SUBFOLDERS = listOf(DEFAULT_SUBFOLDER, "Site 1", "Site 2")

enum class GallerySortKey(val label: String) {
    FILE_NAME("File Name"),
    FILE_SIZE("File Size"),
    LAST_UPDATED("Last Updated")
}

data class GallerySort(
    val key: GallerySortKey = GallerySortKey.LAST_UPDATED,
    val descending: Boolean = true,
    /** More, smaller tiles per row. */
    val compactGrid: Boolean = false
)

fun List<CapturedMediaItem>.sortedFor(sort: GallerySort): List<CapturedMediaItem> {
    val comparator: Comparator<CapturedMediaItem> = when (sort.key) {
        GallerySortKey.FILE_NAME -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.displayName }
        GallerySortKey.FILE_SIZE -> compareBy { it.sizeBytes }
        GallerySortKey.LAST_UPDATED -> compareBy { it.dateAddedSeconds }
    }
    return sortedWith(if (sort.descending) comparator.reversed() else comparator)
}
