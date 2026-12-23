package com.example.gpsmapcamera

import com.example.gpsmapcamera.data.location.PlusCodeUtil
import com.example.gpsmapcamera.data.media.FileNameGenerator
import com.example.gpsmapcamera.data.media.LocationImportExportManager
import com.example.gpsmapcamera.data.media.MediaStorageManager
import com.example.gpsmapcamera.data.media.QrCodeGenerator
import com.example.gpsmapcamera.data.media.StampRenderer
import com.example.gpsmapcamera.data.media.buildStampRows
import com.example.gpsmapcamera.data.model.AdFreeTime
import com.example.gpsmapcamera.data.model.CoordinateFormat
import com.example.gpsmapcamera.data.model.FileNameComponentItem
import com.example.gpsmapcamera.data.model.FileNameComponentType
import com.example.gpsmapcamera.data.model.FileNameConfig
import com.example.gpsmapcamera.data.model.LocationData
import com.example.gpsmapcamera.data.model.MapStyleType
import com.example.gpsmapcamera.data.model.PresetTemplates
import com.example.gpsmapcamera.data.model.SavedLocation
import com.example.gpsmapcamera.data.model.SensorData
import com.example.gpsmapcamera.data.model.StampBranding
import com.example.gpsmapcamera.data.model.TemplateStyleType
import com.example.gpsmapcamera.data.model.countryCodeToFlagEmoji
import com.example.gpsmapcamera.data.model.toDms
import com.example.gpsmapcamera.ui.components.AppIcon
import com.example.gpsmapcamera.ui.localization.AllLanguageOptions
import com.example.gpsmapcamera.ui.localization.AppStrings
import com.example.gpsmapcamera.ui.localization.ExtraUiTranslations
import com.example.gpsmapcamera.ui.localization.MoreUiTranslations
import com.example.gpsmapcamera.data.location.MapLayer
import com.example.gpsmapcamera.data.location.MapProjection
import com.example.gpsmapcamera.data.location.MapTile
import com.example.gpsmapcamera.ui.localization.UiTranslations
import com.example.gpsmapcamera.ui.localization.stringsForLanguage
import com.example.gpsmapcamera.data.location.streetPartOf
import com.example.gpsmapcamera.data.model.CapturedMediaItem
import com.example.gpsmapcamera.data.model.GallerySort
import com.example.gpsmapcamera.data.model.GallerySortKey
import com.example.gpsmapcamera.data.model.sortedFor
import com.example.gpsmapcamera.ui.components.clusterItemsForZoom
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GpsCameraDomainTest {

    @Test
    fun testCoordinateDmsAndDecimalFormatting() {
        val loc = LocationData(latitude = 21.214841, longitude = 72.887708)
        val dec = loc.formattedCoordinates(CoordinateFormat.DECIMAL)
        assertTrue(dec.contains("21.214841"))
        assertTrue(dec.contains("72.887708"))

        val dmsLat = toDms(21.214841, isLat = true)
        val dmsLng = toDms(-80.603999, isLat = false)
        assertTrue(dmsLat.endsWith("N"))
        assertTrue(dmsLng.endsWith("W"))
        assertTrue(dmsLat.startsWith("21°"))
    }

    @Test
    fun testPlusCode() {
        val plus = PlusCodeUtil.encode(21.214841, 72.887708)
        assertEquals(11, plus.length)
        assertTrue(plus.contains("+"))

    }

    @Test
    fun testQrCodeCanBeScanned() {
        val payloads = listOf(
            "https://maps.google.com/?q=0.000000,0.000000",
            "https://maps.google.com/?q=21.214841,72.887708",
            "https://maps.google.com/?q=-21.170200,-172.831100",
            "short",
            "x".repeat(84)
        )
        payloads.forEach { payload ->
            val matrix = QrCodeGenerator.generateMatrix(payload)
            val bits = com.google.zxing.common.BitMatrix(matrix.size)
            for (y in matrix.indices) for (x in matrix.indices) if (matrix[y][x]) bits.set(x, y)
            assertEquals(payload, com.google.zxing.qrcode.decoder.Decoder().decode(bits).text)
        }
    }

    @Test
    fun testCountryCodeFlagEmoji() {
        assertEquals("🇮🇳", countryCodeToFlagEmoji("IN"))
        assertEquals("🇺🇸", countryCodeToFlagEmoji("us"))
        assertEquals("📍", countryCodeToFlagEmoji(""))
        val savedIndia = SavedLocation(
            title = "Surat",
            latitude = 21.1702,
            longitude = 72.8311,
            line1 = "Roopal Industrial Society 1",
            line2 = "Udhana, Surat",
            line3 = "Gujarat, 395002, India"
        ).toLocationData()
        assertEquals("IN", savedIndia.countryCode)
        assertEquals("🇮🇳", savedIndia.flagEmoji)
    }

    @Test
    fun testOrderedFileNameGeneratorMatchesScreenshotPattern() {
        val loc = LocationData(city = "Surat", latitude = 21.2148, longitude = 72.8877)
        val cfg = FileNameConfig(
            components = listOf(
                FileNameComponentItem(FileNameComponentType.DATE_TIME, true),
                FileNameComponentItem(FileNameComponentType.CUSTOM_NAME_1, true),
                FileNameComponentItem(FileNameComponentType.SEQUENCE_NUMBER, true)
            ),
            customName1 = "ByGPSMapCamera",
            separator = "_",
            nextSequenceNumber = 7
        )
        val name = FileNameGenerator.buildBaseName(cfg, loc, timestampMs = 1700000000000L)
        assertTrue(name.contains("_ByGPSMapCamera_007"))
    }

    @Test
    fun testLocationJsonRoundTripAndCsvImport() {
        val original = listOf(
            SavedLocation(
                title = "Summit Dental Health",
                latitude = 41.259941,
                longitude = -95.990837,
                radiusMeters = 100,
                line1 = "5006 Dodge St Omaha",
                line2 = "Northeastern",
                line3 = "United States",
                mapType = MapStyleType.HYBRID
            )
        )
        val json = LocationImportExportManager.toJson(original)
        val decoded = LocationImportExportManager.parseLocations(json)
        assertEquals(1, decoded.size)
        assertEquals("Summit Dental Health", decoded[0].title)
        assertEquals(41.259941, decoded[0].latitude, 0.0001)
        assertEquals(MapStyleType.HYBRID, decoded[0].mapType)

        val csv = "title,latitude,longitude,radius,line1,line2,line3\nSite A,21.2148,72.8877,250,Leonard Sq,Surat,India"
        val csvParsed = LocationImportExportManager.parseLocations(csv)
        assertEquals(1, csvParsed.size)
        assertEquals("Site A", csvParsed[0].title)
        assertEquals(250, csvParsed[0].radiusMeters)
    }

    @Test
    fun testLanguagesAreComplete() {
        assertEquals(27, AllLanguageOptions.size)
        AllLanguageOptions.filter { it.code != "en" }.forEach { opt ->
            val row = UiTranslations.row(opt.code) ?: error("No translations for ${opt.code}")
            assertEquals(opt.code, UiTranslations.keys.size, row.size)
            assertTrue(opt.code, row.none { it.isBlank() })
            val strings = stringsForLanguage(opt.code)
            assertTrue(strings.chooseLanguageTitle != AppStrings().chooseLanguageTitle)
            assertTrue(opt.code, strings.editAddressTitle != AppStrings().editAddressTitle)
        }
        assertEquals("ફોટો", stringsForLanguage("gu").modePhoto)
        // The second table, and no text of the shared string set left in English.
        val english = AppStrings()
        AllLanguageOptions.filter { it.code != "en" }.forEach { opt ->
            val row = MoreUiTranslations.row(opt.code) ?: error("No translations for ${opt.code}")
            assertEquals(opt.code, MoreUiTranslations.keys.size, row.size)
            assertTrue(opt.code, row.none { it.isBlank() })
            MoreUiTranslations.keys.zip(row).forEach { (key, text) ->
                listOf("%d", "%s").forEach { assertEquals("${opt.code}: $key", key.contains(it), text.contains(it)) }
            }
            val strings = stringsForLanguage(opt.code)
            assertTrue(opt.code, strings.unsavedChangesBody != english.unsavedChangesBody)
            assertTrue(opt.code, strings.cameraAccessDesc != english.cameraAccessDesc)
            assertTrue(opt.code, strings.splashHero1 != english.splashHero1)
        }
        // Third table: templates, options, statuses and stamp labels in every language.
        AllLanguageOptions.filter { it.code != "en" }.forEach { opt ->
            val row = ExtraUiTranslations.row(opt.code) ?: error("No extra translations for ${opt.code}")
            assertEquals(opt.code, ExtraUiTranslations.keys.size, row.size)
            assertTrue(opt.code, row.none { it.isBlank() })
            ExtraUiTranslations.keys.zip(row).forEach { (key, text) ->
                listOf("%d", "%s").forEach { assertEquals("${opt.code}: $key", key.contains(it), text.contains(it)) }
            }
        }
        assertEquals("北向き", UiTranslations.translate("ja", "Facing North"))
        assertEquals("PHOTO", stringsForLanguage("en").modePhoto)
    }

    @Test
    fun testLabelsShownFromModelsAreTranslated() {
        val labels = PresetTemplates.map { it.name } +
            MapStyleType.entries.map { it.label } +
            FileNameComponentType.entries.map { it.label }.filter { it != "Plus Code" }
        labels.forEach { label ->
            assertTrue(label, label in MoreUiTranslations.keys || label in UiTranslations.keys)
        }
    }

    @Test
    fun testStampTextMatchesReferenceLayout() {
        val location = LocationData(latitude = 21.214784, longitude = 72.887706)
        assertEquals("Lat 21.214784° Long 72.887706°", location.formattedCoordinates(CoordinateFormat.DECIMAL))
        val stamp = com.example.gpsmapcamera.data.media.StampRenderer.formatStampDate(0L, "yyyy", true)
        assertTrue(stamp, Regex("\\d{4} GMT [+-]\\d{2}:\\d{2}").matches(stamp))
    }

    @Test
    fun testMapProjection() {
        // Known tile of Yogi Chowk, Surat at zoom 16.
        val tiles = 1 shl 16
        assertEquals(46035, (MapProjection.x(72.88) * tiles).toInt())
        assertEquals(28815, (MapProjection.y(21.211) * tiles).toInt())
        listOf(21.211 to 72.88, -33.86 to 151.2, 64.1 to -21.9, 0.0 to 0.0).forEach { (lat, lng) ->
            assertEquals(lat, MapProjection.latitude(MapProjection.y(lat)), 1e-9)
            assertEquals(lng, MapProjection.longitude(MapProjection.x(lng)), 1e-9)
        }
        // Dragging past the date line comes out on the other side.
        assertEquals(-179.0, MapProjection.longitude(MapProjection.x(181.0)), 1e-9)
        assertEquals(MapTile(MapLayer.STREETS, 14, 11508, 7203), MapTile(MapLayer.STREETS, 16, 46035, 28815).ancestor(2))
        assertEquals("https://tile.openstreetmap.org/16/46035/28815.png", MapLayer.STREETS.url(16, 46035, 28815))
        assertTrue(MapLayer.IMAGERY.url(16, 46035, 28815).endsWith("/16/28815/46035"))
    }

    @Test
    fun testAtLeastTwentyDistinctTemplates() {
        assertTrue(PresetTemplates.size >= 20)
        assertEquals(PresetTemplates.size, PresetTemplates.map { it.templateId }.toSet().size)
        assertEquals(PresetTemplates.size, PresetTemplates.map { it.name }.toSet().size)
        assertEquals(TemplateStyleType.entries.toSet(), PresetTemplates.map { it.styleType }.toSet())
    }

    private val site = LocationData(
        latitude = 21.1702, longitude = 72.8311, accuracyMeters = 5f, altitudeMeters = 61.4, hasAltitude = true,
        city = "Surat", state = "Gujarat", country = "India", countryCode = "IN",
        fullAddress = "Udhana, Surat, Gujarat 395002, India", isLiveFix = true
    )

    private fun rows(location: LocationData, templateId: String, branding: StampBranding = StampBranding()) =
        buildStampRows(
            location, SensorData(), PresetTemplates.first { it.templateId == templateId }, "", branding, 1700000000000L
        ).map { it.text }

    @Test
    fun testConstructionStampShowsProjectDetails() {
        val text = rows(site, "safety_check_template", StampBranding("Maruti", null, "Tower A", "Slab 3 done"))
        assertTrue(text.contains("Project : Tower A"))
        assertTrue(text.contains("Site Notes : Slab 3 done"))
        assertTrue(rows(site, "safety_check_template").none { it.startsWith("Project") })
        assertTrue(rows(site, "road_work_template").any { it.contains("±5.0 m") && it.contains("61 m") })
    }

    @Test
    fun testNoPlaceIsInventedBeforeGpsFix() {
        val text = rows(LocationData.Unknown, "advance_template").joinToString("\n")
        assertTrue(text.contains(LocationData.WAITING_FOR_GPS))
        assertTrue(!text.contains("Surat") && !text.contains("0.000000"))
        assertEquals("- m", LocationData.Unknown.altitudeText)
    }

    @Test
    fun testOfflineStampKeepsCoordinates() {
        val offline = LocationData(latitude = 28.6139, longitude = 77.209, isLiveFix = true)
        val text = rows(offline, "advance_template")
        assertTrue(text.first().startsWith("Current Location"))
        assertTrue(text.contains("Lat 28.613900° Long 77.209000°"))
    }

    @Test
    fun testGalleryPlaceFromAddress() {
        assertEquals(
            "Surat, Gujarat, India",
            MediaStorageManager.placeFromAddress("Society 1, Laxmi Nagar, Udhana, Surat, Gujarat 395002, India")
        )
        assertEquals("", MediaStorageManager.placeFromAddress(""))
    }

    @Test
    fun testCustomDateFormat() {
        val text = StampRenderer.formatStampDate(1700000000000L, "yyyy/MM", includeTz = false)
        assertEquals("2023/11", text)
        // A broken pattern falls back to the default instead of crashing.
        assertTrue(StampRenderer.formatStampDate(1700000000000L, "bogus{", includeTz = false).contains("2023"))
    }

    @Test
    fun testAdFreeTimeLastsTenMinutes() {
        val start = 1_700_000_000_000L
        val until = start + AdFreeTime.DURATION_MS
        assertEquals("10:00", AdFreeTime.format(AdFreeTime.remainingMs(until, start)))
        assertEquals("9:59", AdFreeTime.format(AdFreeTime.remainingMs(until, start + 1_000L)))
        assertEquals("0:01", AdFreeTime.format(AdFreeTime.remainingMs(until, until - 1L)))
        assertEquals(0L, AdFreeTime.remainingMs(until, until))
        assertEquals(0L, AdFreeTime.remainingMs(0L, start))
        // Setting the phone's clock back must not give extra time.
        assertEquals(AdFreeTime.DURATION_MS, AdFreeTime.remainingMs(until, start - 3_600_000L))
    }

    @Test
    fun testEveryIconHasAShape() {
        AppIcon.entries.forEach { icon -> assertTrue(icon.name, icon.vector.root.size > 0) }
    }

    @Test
    fun testStreetPartLeavesCityStateAndCountryOut() {
        assertEquals(
            "6v6j+82h, Balmukund Society, Punagam, Varachha",
            streetPartOf("6v6j+82h, Balmukund Society, Punagam, Varachha, Surat, Gujarat 395011, India", "Surat", "Gujarat", "395011", "India")
        )
        // Nothing but the city: kept, so the address is never empty.
        assertEquals("Surat", streetPartOf("Surat", "Surat", "", "", ""))
    }

    @Test
    fun testSavedAddressStampAndRange() {
        val saved = SavedLocation(
            title = "Client – John Smith",
            latitude = 21.211009,
            longitude = 72.880002,
            radiusMeters = 25,
            line1 = "6v6j+82h, Balmukund Society, Gate 2",
            city = "Surat",
            state = "Gujarat",
            country = "India",
            countryCode = "IN",
            postalCode = "395011"
        )
        val stamp = saved.toLocationData()
        // The stamp shows the real city; the saved name comes first in the address (user request).
        assertEquals("Surat, Gujarat, India", stamp.headerTitle)
        assertEquals("Client – John Smith, 6v6j+82h, Balmukund Society, Gate 2, Surat, Gujarat 395011, India", stamp.fullAddress)
        // A name the address already contains is not repeated.
        val named = saved.copy(title = "balmukund society")
        assertEquals("6v6j+82h, Balmukund Society, Gate 2, Surat, Gujarat 395011, India", named.toLocationData().fullAddress)
        assertTrue(saved.contains(LocationData(latitude = 21.21101, longitude = 72.88010)))
        assertFalse(saved.contains(LocationData(latitude = 21.2120, longitude = 72.8800)))
        assertFalse(saved.contains(LocationData.Unknown))
    }

    @Test
    fun testAddressFromEarlierVersionKeepsItsCity() {
        val legacy = SavedLocation(
            title = "My shop",
            latitude = 21.1702,
            longitude = 72.8311,
            line1 = "Roopal Industrial Society 1",
            line2 = "Udhana, Surat",
            line3 = "Gujarat, 395002, India"
        )
        assertEquals("Surat, Gujarat, India", legacy.toLocationData().headerTitle)
        assertEquals("Roopal Industrial Society 1, Udhana, Surat, Gujarat, 395002, India", legacy.fullAddress)
    }

    @Test
    fun testFolderOfAFile() {
        assertEquals("Site 1", MediaStorageManager.folderOf("DCIM/GPS Map Camera/Site 1/", "GPS Map Camera"))
        assertEquals("Default", MediaStorageManager.folderOf("DCIM/GPS Map Camera/", "GPS Map Camera"))
        assertEquals("Default", MediaStorageManager.folderOf("Movies/GPS Map Camera/", "GPS Map Camera"))
    }

    @Test
    fun testGallerySorting() {
        val items = listOf(
            CapturedMediaItem(1, "u1", "b.jpg", dateAddedSeconds = 30, sizeBytes = 5),
            CapturedMediaItem(2, "u2", "A.jpg", dateAddedSeconds = 10, sizeBytes = 9),
            CapturedMediaItem(3, "u3", "c.jpg", dateAddedSeconds = 20, sizeBytes = 1)
        )
        assertEquals(listOf(1L, 3L, 2L), items.sortedFor(GallerySort()).map { it.id })
        assertEquals(listOf(2L, 1L, 3L), items.sortedFor(GallerySort(GallerySortKey.FILE_NAME, descending = false)).map { it.id })
        assertEquals(listOf(2L, 1L, 3L), items.sortedFor(GallerySort(GallerySortKey.FILE_SIZE, descending = true)).map { it.id })
    }

    @Test
    fun testFileNameDisabledAndDmsMode() {
        val loc = LocationData(city = "Surat", latitude = 21.2148, longitude = 72.8877)
        val disabled = FileNameGenerator.buildBaseName(FileNameConfig(enabled = false), loc, timestampMs = 1700000000000L)
        assertTrue(disabled.startsWith("IMG_"))

        val dmsCfg = FileNameConfig(
            enabled = true,
            components = listOf(FileNameComponentItem(FileNameComponentType.LAT_LONG, true)),
            latLongFormat = CoordinateFormat.DMS
        )
        val dmsName = FileNameGenerator.buildBaseName(dmsCfg, loc)
        assertTrue(dmsName.contains("21") && dmsName.contains("N") && dmsName.contains("72") && dmsName.contains("E"))
    }

    @Test
    fun testStampRowsSingleLineFlagsAndClusterGrouping() {
        val stampRows = buildStampRows(
            site,
            SensorData(),
            PresetTemplates.first { it.templateId == "navigation_compass_template" },
            "Note test",
            StampBranding(),
            1700000000000L
        )
        assertTrue(stampRows.first().singleLine)
        assertTrue(stampRows.filter { it.text != site.fullAddress }.all { it.singleLine })
        assertFalse(stampRows.first { it.text == site.fullAddress }.singleLine)

        val media = listOf(
            CapturedMediaItem(1, "u1", "a.jpg", 1, latitude = 21.2110, longitude = 72.8800),
            CapturedMediaItem(2, "u2", "b.jpg", 2, latitude = 21.2111, longitude = 72.8801),
            CapturedMediaItem(3, "u3", "c.jpg", 3, latitude = 22.3000, longitude = 70.8000)
        )
        val clusters = clusterItemsForZoom(media, zoom = 14.0, latOf = { it.latitude!! }, lngOf = { it.longitude!! })
        assertEquals(2, clusters.size)
        assertEquals(2, clusters[0].items.size)
        assertEquals(1, clusters[1].items.size)
    }
}
