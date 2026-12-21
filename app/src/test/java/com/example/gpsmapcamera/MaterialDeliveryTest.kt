package com.example.gpsmapcamera

import com.example.gpsmapcamera.data.media.StampLayout
import com.example.gpsmapcamera.data.media.StampRowStyle
import com.example.gpsmapcamera.data.media.buildStampRows
import com.example.gpsmapcamera.data.model.DeliveryStatus
import com.example.gpsmapcamera.data.model.DeliveryUnits
import com.example.gpsmapcamera.data.model.FIELD_WORK_JOB_TEMPLATE_ID
import com.example.gpsmapcamera.data.model.LocationData
import com.example.gpsmapcamera.data.model.MATERIAL_DELIVERY_PROOF_TEMPLATE_ID
import com.example.gpsmapcamera.data.model.MaterialDelivery
import com.example.gpsmapcamera.data.model.MaterialTypes
import com.example.gpsmapcamera.data.model.PresetTemplates
import com.example.gpsmapcamera.data.model.SensorData
import com.example.gpsmapcamera.data.model.StampBranding
import com.example.gpsmapcamera.data.model.WORK_TEMPLATE_IDS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MaterialDeliveryTest {

    private val location = LocationData(
        latitude = 21.214760,
        longitude = 72.887642,
        city = "Surat",
        state = "Gujarat",
        country = "India",
        fullAddress = "Apple Square, Surat, Gujarat 395010, India",
        hasCoordinates = true
    )

    private val delivery = MaterialDelivery(
        projectName = "Skyline Construction",
        materialType = "Cement",
        quantity = "200",
        unit = "Bags",
        status = DeliveryStatus.RECEIVED
    )

    private fun rows(templateId: String, branding: StampBranding) = buildStampRows(
        location = location,
        sensors = SensorData(),
        template = PresetTemplates.first { it.templateId == templateId },
        note = "",
        branding = branding,
        timestampMs = 1_797_000_000_000L
    )

    @Test
    fun replacesTheOldDeliveryProofTemplate() {
        val ids = PresetTemplates.map { it.templateId }
        assertFalse("delivery_proof_template" in ids)
        val template = PresetTemplates.first { it.templateId == MATERIAL_DELIVERY_PROOF_TEMPLATE_ID }
        assertEquals("Material Delivery Proof Template", template.name)
        assertTrue(template.isNew)
        assertTrue(MATERIAL_DELIVERY_PROOF_TEMPLATE_ID in WORK_TEMPLATE_IDS)
        assertEquals(16, MaterialTypes.size)
        assertEquals(14, DeliveryUnits.size)
        assertEquals("Other", MaterialTypes.last())
        assertEquals("Other", DeliveryUnits.last())
    }

    @Test
    fun stampShowsTheDeliveryDetails() {
        val result = rows(MATERIAL_DELIVERY_PROOF_TEMPLATE_ID, StampBranding(delivery = delivery))
        assertEquals("MATERIAL DELIVERY PROOF", result[0].text)
        assertEquals(StampRowStyle.PROJECT, result[0].style)
        assertEquals("Project: Skyline Construction", result[1].text)
        assertEquals("Material: Cement", result[2].text)
        assertEquals("Quantity: 200 Bags", result[3].text)
        assertEquals("200 Bags", result[3].highlight)
        assertNull(result[3].highlightColor)
        assertEquals("Status: Received", result[4].text)
        assertEquals("Received", result[4].highlight)
        assertEquals(DeliveryStatus.RECEIVED.colorHex, result[4].highlightColor)
        assertTrue(result[5].text.startsWith("Surat, Gujarat, India"))
        assertFalse(result.any { it.text.startsWith("Remarks") })
    }

    @Test
    fun optionalDetailsArePrintedOnlyWhenFilled() {
        val full = delivery.copy(supplierName = "ABC Traders", vehicleNumber = "GJ05AB1234", invoiceNumber = "INV-77")
        val texts = rows(MATERIAL_DELIVERY_PROOF_TEMPLATE_ID, StampBranding(delivery = full)).map { it.text }
        assertTrue(texts.contains("Supplier: ABC Traders · Vehicle: GJ05AB1234"))
        assertTrue(texts.contains("Invoice / DN: INV-77"))
        val plain = rows(MATERIAL_DELIVERY_PROOF_TEMPLATE_ID, StampBranding(delivery = delivery)).map { it.text }
        assertFalse(plain.any { it.startsWith("Supplier") || it.startsWith("Vehicle") || it.startsWith("Invoice") })
        val nothing = rows(MATERIAL_DELIVERY_PROOF_TEMPLATE_ID, StampBranding()).map { it.text }
        assertFalse(nothing.contains("MATERIAL DELIVERY PROOF"))
    }

    @Test
    fun otherTemplatesNeverPrintTheDetails() {
        listOf("advance_template", "material_delivery_template", FIELD_WORK_JOB_TEMPLATE_ID).forEach { id ->
            val texts = rows(id, StampBranding(delivery = delivery)).map { it.text }
            assertFalse(id, texts.any { it.contains("MATERIAL DELIVERY PROOF") || it.contains("200 Bags") })
        }
    }

    @Test
    fun requiredFieldsAndCompactText() {
        assertTrue(delivery.isComplete)
        assertFalse(delivery.copy(projectName = "").isComplete)
        assertFalse(delivery.copy(materialType = "").isComplete)
        assertFalse(delivery.copy(quantity = "").isComplete)
        assertFalse(delivery.copy(unit = "").isComplete)
        assertFalse(delivery.copy(status = null).isComplete)
        val template = PresetTemplates.first { it.templateId == MATERIAL_DELIVERY_PROOF_TEMPLATE_ID }
        assertEquals(StampLayout.COMPACT_TEXT_FACTOR, StampLayout.textFactor(template, pair = false), 0.0001f)
    }
}
