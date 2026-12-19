package com.example.gpsmapcamera

import com.example.gpsmapcamera.data.media.ReportExports
import com.example.gpsmapcamera.data.model.CapturedMediaItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportExportsTest {

    private val first = CapturedMediaItem(1, "content://a", "a & b.jpg", 1_700_000_000, latitude = 21.2110, longitude = 72.8800, addressSummary = "Surat, Gujarat, India")
    private val second = CapturedMediaItem(2, "content://b", "c.jpg", 1_700_000_600, latitude = 21.2150, longitude = 72.8870)

    @Test
    fun kmlHasOnePlacemarkPerPhotoWithLongitudeFirst() {
        val kml = ReportExports.buildKml(listOf(first, second), includeRoute = false, imageNames = emptyMap())
        assertEquals(2, Regex("<Placemark>").findAll(kml).count())
        assertTrue(kml.contains("72.8800000,21.2110000,0"))
        assertTrue(kml.contains("a &amp; b.jpg"))
        assertFalse(kml.contains("LineString"))
    }

    @Test
    fun routeLineAndPhotosInKmz() {
        val kml = ReportExports.buildKml(listOf(first, second), includeRoute = true, imageNames = mapOf("content://a" to "files/photo_1.jpg"))
        assertTrue(kml.contains("<LineString>"))
        assertTrue(kml.contains("<img src=\"files/photo_1.jpg\""))
        assertEquals(3, Regex("<Placemark>").findAll(kml).count())
    }
}
