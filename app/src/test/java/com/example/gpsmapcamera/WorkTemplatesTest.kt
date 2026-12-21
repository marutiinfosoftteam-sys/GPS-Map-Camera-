package com.example.gpsmapcamera

import com.example.gpsmapcamera.data.media.StampRowStyle
import com.example.gpsmapcamera.data.media.buildStampRows
import com.example.gpsmapcamera.data.model.CONSTRUCTION_PROGRESS_TEMPLATE_ID
import com.example.gpsmapcamera.data.model.DefectTypes
import com.example.gpsmapcamera.data.model.FIELD_WORK_JOB_TEMPLATE_ID
import com.example.gpsmapcamera.data.model.FieldWorkJob
import com.example.gpsmapcamera.data.model.InspectionResult
import com.example.gpsmapcamera.data.model.InspectionTypes
import com.example.gpsmapcamera.data.model.JobStatus
import com.example.gpsmapcamera.data.model.LocationData
import com.example.gpsmapcamera.data.model.PresetTemplates
import com.example.gpsmapcamera.data.model.PriorityLevel
import com.example.gpsmapcamera.data.model.SITE_INSPECTION_DEFECT_TEMPLATE_ID
import com.example.gpsmapcamera.data.model.SensorData
import com.example.gpsmapcamera.data.model.ServiceTypes
import com.example.gpsmapcamera.data.model.SiteInspection
import com.example.gpsmapcamera.data.model.StampBranding
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkTemplatesTest {

    private val location = LocationData(
        latitude = 21.214760,
        longitude = 72.887642,
        city = "Surat",
        state = "Gujarat",
        country = "India",
        fullAddress = "Apple Square, Surat, Gujarat 395010, India",
        hasCoordinates = true
    )

    private fun rows(templateId: String, branding: StampBranding) = buildStampRows(
        location = location,
        sensors = SensorData(),
        template = PresetTemplates.first { it.templateId == templateId },
        note = "",
        branding = branding,
        timestampMs = 1_797_000_000_000L
    )

    private val inspection = SiteInspection(
        siteName = "Skyline Construction",
        inspectionType = "Quality Inspection",
        floorArea = "Floor 2 - Room 205",
        result = InspectionResult.FAILED,
        defectType = "Wall Crack",
        priority = PriorityLevel.HIGH,
        inspectorName = "R. Patel"
    )
    private val job = FieldWorkJob(
        customerName = "Metro Electrical",
        serviceType = "Installation",
        jobId = "JOB-001",
        technicianName = "John Smith",
        status = JobStatus.COMPLETED,
        workNotes = "Panel installed and tested"
    )

    @Test
    fun allThreeWorkTemplatesAreListedTogether() {
        val ids = PresetTemplates.map { it.templateId }
        val start = ids.indexOf(CONSTRUCTION_PROGRESS_TEMPLATE_ID)
        assertEquals(start + 1, ids.indexOf(SITE_INSPECTION_DEFECT_TEMPLATE_ID))
        assertEquals(start + 2, ids.indexOf(FIELD_WORK_JOB_TEMPLATE_ID))
        assertEquals(12, InspectionTypes.size)
        assertEquals(11, DefectTypes.size)
        assertEquals(15, ServiceTypes.size)
        assertEquals(6, JobStatus.entries.size)
    }

    @Test
    fun siteInspectionStamp() {
        val result = rows(SITE_INSPECTION_DEFECT_TEMPLATE_ID, StampBranding(inspection = inspection))
        assertEquals("SITE INSPECTION REPORT", result[0].text)
        assertEquals(StampRowStyle.PROJECT, result[0].style)
        assertEquals("Skyline Construction · Floor 2 - Room 205", result[1].text)
        assertEquals("Quality Inspection", result[2].text)
        assertEquals("Result: Failed", result[3].text)
        assertEquals(InspectionResult.FAILED.colorHex, result[3].badgeColor)
        assertEquals("Issue: Wall Crack  |  Priority: High", result[4].text)
        assertEquals("High", result[4].highlight)
        assertEquals(PriorityLevel.HIGH.colorHex, result[4].highlightColor)
        assertEquals("Inspector: R. Patel", result[5].text)
        assertFalse(result.any { it.text.startsWith("Remarks") })
        assertTrue(result[6].text.startsWith("Surat, Gujarat, India"))
    }

    @Test
    fun fieldWorkStamp() {
        val result = rows(FIELD_WORK_JOB_TEMPLATE_ID, StampBranding(fieldWork = job))
        assertEquals("FIELD WORK REPORT", result[0].text)
        assertEquals("Customer: Metro Electrical", result[1].text)
        assertEquals("Service: Installation", result[2].text)
        assertEquals("Job ID: JOB-001 · Technician: John Smith", result[3].text)
        assertEquals("Status: Completed", result[4].text)
        assertEquals("Completed", result[4].highlight)
        assertEquals("Notes: Panel installed and tested", result[5].text)
        assertTrue(result[6].text.startsWith("Surat, Gujarat, India"))
    }

    @Test
    fun emptyFieldsAreLeftOut() {
        val partial = rows(
            SITE_INSPECTION_DEFECT_TEMPLATE_ID,
            StampBranding(inspection = SiteInspection(siteName = "Skyline", inspectionType = "Safety Inspection", result = InspectionResult.PASSED, defectType = "Other work"))
        )
        assertEquals(listOf("SITE INSPECTION REPORT", "Skyline", "Safety Inspection", "Result: Passed", "Issue: Other work"), partial.take(5).map { it.text })
        assertNull(partial[4].highlight)
        val nothing = rows(FIELD_WORK_JOB_TEMPLATE_ID, StampBranding())
        assertFalse(nothing.any { it.text == "FIELD WORK REPORT" })
    }

    @Test
    fun otherTemplatesNeverPrintTheDetails() {
        val branding = StampBranding(inspection = inspection, fieldWork = job)
        listOf("advance_template", "safety_check_template", "field_attendance_template", CONSTRUCTION_PROGRESS_TEMPLATE_ID).forEach { id ->
            val texts = rows(id, branding).map { it.text }
            assertFalse(id, texts.any { it.contains("SITE INSPECTION REPORT") || it.contains("FIELD WORK REPORT") || it.contains("Metro Electrical") })
        }
        // Each work template prints only its own details.
        assertFalse(rows(SITE_INSPECTION_DEFECT_TEMPLATE_ID, branding).any { it.text.contains("Metro Electrical") })
        assertFalse(rows(FIELD_WORK_JOB_TEMPLATE_ID, branding).any { it.text.contains("Wall Crack") })
    }

    @Test
    fun requiredFields() {
        assertFalse(inspection.copy(result = null).isComplete)
        assertFalse(inspection.copy(defectType = "").isComplete)
        assertTrue(inspection.copy(priority = null, inspectorName = "", floorArea = "").isComplete)
        assertFalse(job.copy(status = null).isComplete)
        assertTrue(job.copy(jobId = "", technicianName = "", workNotes = "").isComplete)
    }
}
