package com.example.gpsmapcamera.data.location

import kotlin.math.floor
import kotlin.math.min

/**
 * Pure-Kotlin Open Location Code (Plus Code) encoder for live coordinates.
 */
object PlusCodeUtil {
    private const val CODE_ALPHABET = "23456789CFGHJMPQRVWX"
    private const val SEPARATOR = '+'
    private const val SEPARATOR_POSITION = 8
    private const val ENCODING_BASE = 20
    private val PAIR_RESOLUTIONS = doubleArrayOf(20.0, 1.0, 0.05, 0.0025, 0.000125)

    fun encode(latitude: Double, longitude: Double, codeLength: Int = 10): String {
        var lat = latitude.coerceIn(-90.0, 90.0)
        if (lat == 90.0) lat -= 0.000125
        var lng = ((longitude + 180.0) % 360.0 + 360.0) % 360.0 - 180.0

        lat += 90.0
        lng += 180.0

        val sb = StringBuilder()
        var digitCount = 0
        var latPlace = 400.0
        var lngPlace = 400.0
        val targetLen = min(10, codeLength.coerceAtLeast(8))

        while (digitCount < targetLen) {
            latPlace /= ENCODING_BASE
            lngPlace /= ENCODING_BASE

            val latDigit = floor(lat / latPlace).toInt().coerceIn(0, ENCODING_BASE - 1)
            val lngDigit = floor(lng / lngPlace).toInt().coerceIn(0, ENCODING_BASE - 1)

            lat -= latDigit * latPlace
            lng -= lngDigit * lngPlace

            sb.append(CODE_ALPHABET[latDigit])
            sb.append(CODE_ALPHABET[lngDigit])
            digitCount += 2
            if (digitCount == SEPARATOR_POSITION) {
                sb.append(SEPARATOR)
            }
        }
        return sb.toString()
    }
}
