package com.example.gpsmapcamera.data.media

import com.example.gpsmapcamera.data.model.MapStyleType
import com.example.gpsmapcamera.data.model.SavedLocation
import java.util.Locale

object LocationImportExportManager {

    fun toJson(locations: List<SavedLocation>): String {
        val sb = StringBuilder()
        sb.append("{\n  \"app\": \"GPS Map Camera\",\n  \"version\": 1,\n  \"locations\": [\n")
        locations.forEachIndexed { idx, loc ->
            sb.append("    {\n")
            sb.append("      \"title\": ").append(quoteJson(loc.title)).append(",\n")
            sb.append("      \"latitude\": ").append(String.format(Locale.US, "%.6f", loc.latitude)).append(",\n")
            sb.append("      \"longitude\": ").append(String.format(Locale.US, "%.6f", loc.longitude)).append(",\n")
            sb.append("      \"radiusMeters\": ").append(loc.radiusMeters).append(",\n")
            sb.append("      \"line1\": ").append(quoteJson(loc.line1)).append(",\n")
            sb.append("      \"line2\": ").append(quoteJson(loc.line2)).append(",\n")
            sb.append("      \"line3\": ").append(quoteJson(loc.line3)).append(",\n")
            sb.append("      \"mapType\": ").append(quoteJson(loc.mapType.name)).append(",\n")
            sb.append("      \"city\": ").append(quoteJson(loc.city)).append(",\n")
            sb.append("      \"state\": ").append(quoteJson(loc.state)).append(",\n")
            sb.append("      \"country\": ").append(quoteJson(loc.country)).append(",\n")
            sb.append("      \"countryCode\": ").append(quoteJson(loc.countryCode)).append(",\n")
            sb.append("      \"postalCode\": ").append(quoteJson(loc.postalCode)).append("\n")
            sb.append("    }")
            if (idx < locations.lastIndex) sb.append(",")
            sb.append("\n")
        }
        sb.append("  ]\n}")
        return sb.toString()
    }

    fun parseLocations(rawContent: String): List<SavedLocation> {
        val trimmed = rawContent.trim()
        if (trimmed.isEmpty()) return emptyList()
        return if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            parseJson(trimmed)
        } else {
            parseCsv(trimmed)
        }
    }

    private fun parseJson(json: String): List<SavedLocation> {
        val parsed = MiniJsonParser(json).parseValue()
        val arrayList: List<*> = when (parsed) {
            is List<*> -> parsed
            is Map<*, *> -> (parsed["locations"] as? List<*>) ?: emptyList<Any>()
            else -> emptyList<Any>()
        }
        return arrayList.mapNotNull { entry ->
            val obj = entry as? Map<*, *> ?: return@mapNotNull null
            val lat = (obj["latitude"] as? Number)?.toDouble() ?: return@mapNotNull null
            val lng = (obj["longitude"] as? Number)?.toDouble() ?: return@mapNotNull null
            if (!isValidCoordinate(lat, lng)) return@mapNotNull null
            SavedLocation(
                title = (obj["title"] as? String).orEmpty().ifBlank { "Saved Location" },
                latitude = lat,
                longitude = lng,
                radiusMeters = (obj["radiusMeters"] as? Number)?.toInt() ?: 100,
                line1 = (obj["line1"] as? String).orEmpty(),
                line2 = (obj["line2"] as? String).orEmpty(),
                line3 = (obj["line3"] as? String).orEmpty(),
                mapType = runCatching {
                    MapStyleType.valueOf((obj["mapType"] as? String).orEmpty().ifBlank { MapStyleType.NORMAL.name })
                }.getOrDefault(MapStyleType.NORMAL),
                city = (obj["city"] as? String).orEmpty(),
                state = (obj["state"] as? String).orEmpty(),
                country = (obj["country"] as? String).orEmpty(),
                countryCode = (obj["countryCode"] as? String).orEmpty(),
                postalCode = (obj["postalCode"] as? String).orEmpty()
            )
        }
    }

    // Skip entries that cannot be real places (out of range, NaN or Infinity).
    private fun isValidCoordinate(lat: Double, lng: Double): Boolean =
        lat in -90.0..90.0 && lng in -180.0..180.0

    private fun parseCsv(csv: String): List<SavedLocation> {
        val lines = csv.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return emptyList()
        val startIndex = if (lines.first().contains("latitude", ignoreCase = true)) 1 else 0
        return lines.drop(startIndex).mapNotNull { line ->
            val cols = line.split(",").map { it.trim().trim('"') }
            if (cols.size < 3) return@mapNotNull null
            val lat = cols.getOrNull(1)?.toDoubleOrNull() ?: return@mapNotNull null
            val lng = cols.getOrNull(2)?.toDoubleOrNull() ?: return@mapNotNull null
            if (!isValidCoordinate(lat, lng)) return@mapNotNull null
            SavedLocation(
                title = cols[0].ifBlank { "Imported Location" },
                latitude = lat,
                longitude = lng,
                radiusMeters = cols.getOrNull(3)?.toIntOrNull() ?: 100,
                line1 = cols.getOrElse(4) { "" },
                line2 = cols.getOrElse(5) { "" },
                line3 = cols.getOrElse(6) { "" }
            )
        }
    }

    private fun quoteJson(value: String): String {
        val sb = StringBuilder("\"")
        for (c in value) {
            when (c) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> sb.append(c)
            }
        }
        sb.append("\"")
        return sb.toString()
    }

    private class MiniJsonParser(private val src: String) {
        private var pos = 0

        fun parseValue(): Any? {
            skipWhitespace()
            if (pos >= src.length) return null
            return when (src[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't', 'f' -> parseBoolean()
                'n' -> parseNull()
                else -> parseNumber()
            }
        }

        private fun parseObject(): Map<String, Any?> {
            val map = linkedMapOf<String, Any?>()
            pos++ // '{'
            skipWhitespace()
            if (pos < src.length && src[pos] == '}') {
                pos++
                return map
            }
            while (pos < src.length) {
                skipWhitespace()
                val key = parseString()
                skipWhitespace()
                if (pos < src.length && src[pos] == ':') pos++
                val value = parseValue()
                map[key] = value
                skipWhitespace()
                if (pos < src.length && src[pos] == ',') {
                    pos++
                } else {
                    if (pos < src.length && src[pos] == '}') pos++
                    break
                }
            }
            return map
        }

        private fun parseArray(): List<Any?> {
            val list = mutableListOf<Any?>()
            pos++ // '['
            skipWhitespace()
            if (pos < src.length && src[pos] == ']') {
                pos++
                return list
            }
            while (pos < src.length) {
                list.add(parseValue())
                skipWhitespace()
                if (pos < src.length && src[pos] == ',') {
                    pos++
                } else {
                    if (pos < src.length && src[pos] == ']') pos++
                    break
                }
            }
            return list
        }

        private fun parseString(): String {
            pos++ // '"'
            val sb = StringBuilder()
            while (pos < src.length) {
                val c = src[pos++]
                if (c == '"') break
                if (c == '\\' && pos < src.length) {
                    val esc = src[pos++]
                    when (esc) {
                        '"', '\\', '/' -> sb.append(esc)
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> if (pos + 4 <= src.length) {
                            val code = src.substring(pos, pos + 4).toIntOrNull(16) ?: 0
                            sb.append(code.toChar())
                            pos += 4
                        }
                        else -> sb.append(esc)
                    }
                } else {
                    sb.append(c)
                }
            }
            return sb.toString()
        }

        private fun parseNumber(): Number? {
            val start = pos
            while (pos < src.length && src[pos] in "0123456789.-+eE") pos++
            val raw = src.substring(start, pos)
            return if (raw.contains('.') || raw.contains('e', true)) raw.toDoubleOrNull() else raw.toLongOrNull()
        }

        private fun parseBoolean(): Boolean {
            return if (src.startsWith("true", pos)) {
                pos += 4; true
            } else {
                pos += 5; false
            }
        }

        private fun parseNull(): Any? {
            pos += 4
            return null
        }

        private fun skipWhitespace() {
            while (pos < src.length && src[pos].isWhitespace()) pos++
        }
    }
}
