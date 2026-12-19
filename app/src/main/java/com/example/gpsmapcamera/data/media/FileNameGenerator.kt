package com.example.gpsmapcamera.data.media

import com.example.gpsmapcamera.data.location.PlusCodeUtil
import com.example.gpsmapcamera.data.model.CoordinateFormat
import com.example.gpsmapcamera.data.model.FileNameComponentType
import com.example.gpsmapcamera.data.model.FileNameConfig
import com.example.gpsmapcamera.data.model.LocationData
import com.example.gpsmapcamera.data.model.toDms
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

object FileNameGenerator {

    private val invalidCharsRegex = Regex("[^A-Za-z0-9._-]")

    fun buildBaseName(
        config: FileNameConfig,
        location: LocationData,
        note: String = "CapturedByGPSMapCamera",
        timestampMs: Long = System.currentTimeMillis(),
        sequenceOverride: Int? = null
    ): String {
        val date = Date(timestampMs)
        if (!config.enabled) {
            return "IMG_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(date)}"
        }
        val parts = mutableListOf<String>()

        config.components.filter { it.enabled }.forEach { item ->
            when (item.type) {
                FileNameComponentType.DATE_TIME -> {
                    val fmt = runCatching {
                        SimpleDateFormat(config.dateTimeFormat, Locale.US).format(date)
                    }.getOrElse {
                        SimpleDateFormat("yyyyMMdd_hhmma", Locale.US).format(date)
                    }
                    parts.add(fmt.uppercase(Locale.US))
                }
                FileNameComponentType.SEQUENCE_NUMBER -> {
                    val seq = sequenceOverride ?: config.nextSequenceNumber
                    parts.add(String.format(Locale.US, "%03d", seq))
                }
                FileNameComponentType.CUSTOM_NAME_1 -> {
                    val clean = sanitizeSegment(config.customName1)
                    if (clean.isNotEmpty()) parts.add(clean)
                }
                FileNameComponentType.CUSTOM_NAME_2 -> {
                    val clean = sanitizeSegment(config.customName2)
                    if (clean.isNotEmpty()) parts.add(clean)
                }
                FileNameComponentType.CUSTOM_NAME_3 -> {
                    val clean = sanitizeSegment(config.customName3)
                    if (clean.isNotEmpty()) parts.add(clean)
                }
                FileNameComponentType.FULL_ADDRESS -> {
                    val clean = sanitizeSegment(location.city.ifBlank { location.headerTitle })
                    if (clean.isNotEmpty()) parts.add(clean.take(24))
                }
                FileNameComponentType.LAT_LONG -> if (location.hasCoordinates) {
                    val segment = when (config.latLongFormat) {
                        CoordinateFormat.DECIMAL ->
                            String.format(Locale.US, "%.4f_%.4f", location.latitude, location.longitude)
                        CoordinateFormat.DMS ->
                            sanitizeSegment("${toDms(location.latitude, isLat = true)}_${toDms(location.longitude, isLat = false)}")
                    }
                    if (segment.isNotEmpty()) parts.add(segment)
                }
                FileNameComponentType.PLUS_CODE -> if (location.hasCoordinates) {
                    parts.add(PlusCodeUtil.encode(location.latitude, location.longitude).replace("+", ""))
                }
                FileNameComponentType.TIME_ZONE -> {
                    val offsetMin = TimeZone.getDefault().getOffset(timestampMs) / 60000
                    val sign = if (offsetMin >= 0) "P" else "M"
                    val hrs = abs(offsetMin) / 60
                    val mins = abs(offsetMin) % 60
                    parts.add(String.format(Locale.US, "GMT%s%02d%02d", sign, hrs, mins))
                }
                FileNameComponentType.NOTE -> {
                    val clean = sanitizeSegment(note)
                    if (clean.isNotEmpty()) parts.add(clean.take(24))
                }
            }
        }

        val sep = config.separator.ifBlank { "_" }
        val joined = parts.joinToString(sep)
        return joined.ifBlank { SimpleDateFormat("yyyyMMdd_hhmma", Locale.US).format(date).uppercase(Locale.US) }
    }

    private fun sanitizeSegment(input: String): String {
        return input.trim()
            .replace(" ", "")
            .replace(invalidCharsRegex, "")
            .trim('_')
    }
}
