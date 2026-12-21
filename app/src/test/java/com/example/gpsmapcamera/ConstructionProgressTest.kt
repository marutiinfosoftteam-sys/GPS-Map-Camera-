package com.example.gpsmapcamera

import com.example.gpsmapcamera.data.media.StampRowStyle
import com.example.gpsmapcamera.data.media.buildStampRows
import com.example.gpsmapcamera.data.model.CONSTRUCTION_PROGRESS_TEMPLATE_ID
import com.example.gpsmapcamera.data.model.ConstructionProgress
import com.example.gpsmapcamera.data.model.ConstructionWorkTypes
import com.example.gpsmapcamera.data.model.LocationData
import com.example.gpsmapcamera.data.model.PresetTemplates
import com.example.gpsmapcamera.data.model.SensorData
import com.example.gpsmapcamera.data.model.StampBranding
import com.example.gpsmapcamera.data.model.WorkStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConstructionProgressTest {

    private val location = LocationData(
        latitude = 21.214760,
        longitude = 72.887642,
        city = "Surat",
        state = "Gujarat",
        country = "India",
        fullAddress = "Apple Square, Surat, Gujarat 395010, India",
        hasCoordinates = true
    )
    private val template = PresetTemplates.first { it.templateId == CONSTRUCTION_PROGRESS_TEMPLATE_ID }

    private fun rows(progress: ConstructionProgress, templateId: String = CONSTRUCTION_PROGRESS_TEMPLATE_ID) =
        buildStampRows(
            location = location,
            sensors = SensorData(),
            template = PresetTemplates.first { it.templateId == templateId },
            note = "",
            branding = StampBranding(progress = progress),
            timestampMs = 1_797_000_000_000L
        )

    @Test
    fun templateIsListedAndOldTemplatesAreRemoved() {
        val ids = PresetTemplates.map { it.templateId }
        assertTrue(CONSTRUCTION_PROGRESS_TEMPLATE_ID in ids)
        listOf("construction_site_template", "site_inspection_template", "work_progress_template").forEach { assertFalse(it, it in ids) }
        assertEquals("Construction Site Progress Template", template.name)
        assertEquals(16, ConstructionWorkTypes.size)
        assertEquals("Other", ConstructionWorkTypes.last())
    }

    @Test
    fun projectDetailsComeFirstOnTheStamp() {
        val result = rows(
            ConstructionProgress("Skyline Construction", "Concrete Work", "Tower A - Floor 3", WorkStatus.IN_PROGRESS, 65)
        )
        assertEquals("Skyline Construction", result[0].text)
        assertEquals(StampRowStyle.PROJECT, result[0].style)
        assertEquals("Concrete Work · Tower A - Floor 3", result[1].text)
        assertEquals("Progress: 65% | In Progress", result[2].text)
        assertEquals(StampRowStyle.PROGRESS, result[2].style)
        // The usual location rows follow.
        assertTrue(result[3].text.startsWith("Surat, Gujarat, India"))
        assertTrue(result.any { it.text == "Apple Square, Surat, Gujarat 395010, India" })
    }

    @Test
    fun emptyFieldsAreLeftOut() {
        val result = rows(ConstructionProgress("Skyline Construction", "Concrete Work", "", WorkStatus.COMPLETED, 100))
        assertEquals("Concrete Work", result[1].text)
        assertEquals("Progress: 100% | Completed", result[2].text)
    }

    @Test
    fun nothingIsPrintedBeforeDetailsAreEntered() {
        val result = rows(ConstructionProgress())
        assertFalse(result.any { it.style == StampRowStyle.PROJECT || it.style == StampRowStyle.PROGRESS })
    }

    @Test
    fun otherTemplatesNeverPrintTheDetails() {
        val details = ConstructionProgress("Skyline Construction", "Concrete Work", "Tower A", WorkStatus.ON_HOLD, 40)
        listOf("safety_check_template", "advance_template", "reporting_template").forEach { id ->
            val result = rows(details, id)
            assertFalse(id, result.any { it.text.contains("Skyline Construction") || it.text.startsWith("Progress:") })
        }
    }

    @Test
    fun requiredFields() {
        assertFalse(ConstructionProgress(projectName = "Skyline").isComplete)
        assertFalse(ConstructionProgress(workType = "Concrete Work").isComplete)
        assertTrue(ConstructionProgress(projectName = "Skyline", workType = "Concrete Work").isComplete)
    }
}
