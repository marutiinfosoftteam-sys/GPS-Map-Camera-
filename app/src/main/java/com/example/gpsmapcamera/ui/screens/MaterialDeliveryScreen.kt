package com.example.gpsmapcamera.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gpsmapcamera.AppContainer
import com.example.gpsmapcamera.data.model.DELIVERY_QUANTITY_MAX_LENGTH
import com.example.gpsmapcamera.data.model.DeliveryStatus
import com.example.gpsmapcamera.data.model.DeliveryUnits
import com.example.gpsmapcamera.data.model.MATERIAL_DELIVERY_PROOF_TEMPLATE_ID
import com.example.gpsmapcamera.data.model.MaterialDelivery
import com.example.gpsmapcamera.data.model.MaterialTypes
import com.example.gpsmapcamera.ui.components.AppIcon
import com.example.gpsmapcamera.ui.components.AppIcons
import com.example.gpsmapcamera.ui.localization.LocalUiLanguage
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.localization.translateUi
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import com.example.gpsmapcamera.ui.theme.TextSecondary
import kotlinx.coroutines.launch

private val DeliveryGreen = Color(0xFF1E7B34)
private val DeliveryGreenSoft = Color(0xFFE3F4E6)

private fun DeliveryStatus.icon(): ImageVector = when (this) {
    DeliveryStatus.RECEIVED -> WtIcons.CheckCircle
    DeliveryStatus.PARTIALLY_RECEIVED -> WtIcons.Sync
    DeliveryStatus.PENDING -> WtIcons.Clock
    DeliveryStatus.REJECTED -> WtIcons.Cancel
    DeliveryStatus.RETURNED -> WtIcons.Truck
}

/** Darker shades of the status colours, readable on the white form. */
private fun DeliveryStatus.formColor(): Color = when (this) {
    DeliveryStatus.RECEIVED -> Color(0xFF15803D)
    DeliveryStatus.PARTIALLY_RECEIVED -> Color(0xFFB45309)
    DeliveryStatus.PENDING -> Color(0xFF1D4ED8)
    DeliveryStatus.REJECTED -> Color(0xFFDC2626)
    DeliveryStatus.RETURNED -> Color(0xFFC2410C)
}

/** Digits with at most one decimal point. */
private fun cleanQuantity(raw: String): String {
    val kept = StringBuilder()
    var dot = false
    raw.forEach { c ->
        when {
            c.isDigit() -> kept.append(c)
            (c == '.' || c == ',') && !dot -> { kept.append('.'); dot = true }
        }
    }
    return kept.toString().take(DELIVERY_QUANTITY_MAX_LENGTH)
}

/**
 * Details of the Material Delivery Proof template: opened when the template is picked. They are
 * saved with the camera settings and printed on the stamp of photos and videos.
 */
@Composable
fun MaterialDeliveryScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenCamera: () -> Unit,
    onCustomize: () -> Unit
) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    val scope = rememberCoroutineScope()
    val preview = rememberWtPreviewData(container)

    var loaded by rememberSaveable { mutableStateOf(false) }
    var project by rememberSaveable { mutableStateOf("") }
    var material by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("") }
    var unit by rememberSaveable { mutableStateOf("") }
    var supplier by rememberSaveable { mutableStateOf("") }
    var vehicle by rememberSaveable { mutableStateOf("") }
    var invoice by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf<DeliveryStatus?>(null) }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    var picking by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(preview.settings) {
        val saved = preview.settings?.materialDelivery ?: return@LaunchedEffect
        if (!loaded) {
            project = saved.projectName
            material = saved.materialType
            quantity = saved.quantity
            unit = saved.unit
            supplier = saved.supplierName
            vehicle = saved.vehicleNumber
            invoice = saved.invoiceNumber
            status = saved.status
            loaded = true
        }
    }

    val draft = MaterialDelivery(
        project.trim(), material.trim(), quantity.trim(), unit.trim(), supplier.trim(), vehicle.trim(), invoice.trim(), status
    )

    fun saveDraft(then: () -> Unit) {
        scope.launch {
            container.preferences.updateCameraSettings { it.copy(materialDelivery = draft) }
            then()
        }
    }

    fun leave() = if (loaded) saveDraft(onBack) else onBack()

    /** Save Template and Open Camera need the required details. */
    fun saveTemplate(openCamera: Boolean) {
        if (!draft.isComplete) {
            showErrors = true
            val message = when {
                draft.projectName.isBlank() -> "Enter the project / site name"
                draft.materialType.isBlank() -> "Select the material type"
                draft.quantity.isBlank() -> "Enter the quantity"
                draft.unit.isBlank() -> "Select the unit"
                else -> "Select the delivery status"
            }
            Toast.makeText(context, translateUi(language, message), Toast.LENGTH_SHORT).show()
            return
        }
        scope.launch {
            container.preferences.updateCameraSettings { it.copy(materialDelivery = draft) }
            container.preferences.setActiveTemplateId(MATERIAL_DELIVERY_PROOF_TEMPLATE_ID)
            if (openCamera) onOpenCamera()
            else Toast.makeText(context, translateUi(language, "Template saved"), Toast.LENGTH_SHORT).show()
        }
    }

    BackHandler { leave() }

    WtCompactText {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceLight)
                .safeDrawingPadding()
                .imePadding()
        ) {
            WtTopBar(tr("Material Delivery Proof"), onBack = { leave() })

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DeliveryTitleCard()

                WtSectionCard {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        WtSideRow(WtIcons.Building, tr("Project / Site Name"), required = true) {
                            WtTextField(
                                value = project,
                                onValueChange = { project = it.take(WT_TEXT_MAX) },
                                placeholder = tr("e.g. Skyline Construction"),
                                error = showErrors && project.isBlank()
                            )
                        }
                        WtSideRow(AppIcons.Layers, tr("Material Type"), required = true) {
                            WtDropdownField(
                                text = if (material.isBlank()) tr("Select material") else tr(material),
                                isPlaceholder = material.isBlank(),
                                error = showErrors && material.isBlank(),
                                onClick = { picking = "material" }
                            )
                        }
                        QuantityAndUnit(
                            quantity = quantity,
                            onQuantityChange = { quantity = cleanQuantity(it) },
                            quantityError = showErrors && quantity.isBlank(),
                            unit = unit,
                            unitError = showErrors && unit.isBlank(),
                            onPickUnit = { picking = "unit" }
                        )
                        WtStackedRow(WtIcons.Truck, tr("Supplier Name")) {
                            WtTextField(
                                value = supplier,
                                onValueChange = { supplier = it.take(WT_TEXT_MAX) },
                                placeholder = tr("Enter supplier name")
                            )
                        }
                        WtStackedRow(AppIcon.Numbering.vector, tr("Vehicle Number")) {
                            WtTextField(
                                value = vehicle,
                                onValueChange = { vehicle = it.uppercase().take(WT_TEXT_MAX) },
                                placeholder = tr("Enter vehicle number"),
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters)
                            )
                        }
                        WtStackedRow(WtIcons.Receipt, tr("Invoice / Delivery Note Number")) {
                            WtTextField(
                                value = invoice,
                                onValueChange = { invoice = it.take(WT_TEXT_MAX) },
                                placeholder = tr("Enter invoice or delivery note number")
                            )
                        }
                        WtStackedRow(WtIcons.ClipboardCheck, tr("Delivery Status"), required = true) {
                            val chosen = status
                            WtDropdownField(
                                text = chosen?.let { tr(it.label) } ?: tr("Select delivery status"),
                                isPlaceholder = chosen == null,
                                error = showErrors && chosen == null,
                                textColor = chosen?.formColor(),
                                leadingIcon = chosen?.icon(),
                                leadingTint = chosen?.formColor() ?: WtFieldText,
                                onClick = { picking = "status" }
                            )
                        }
                    }
                }

                WtSectionCard(
                    icon = WtIcons.Eye,
                    title = tr("Live Watermark Preview"),
                    trailing = { LivePreviewPill() }
                ) {
                    WtStampPreview(preview, MATERIAL_DELIVERY_PROOF_TEMPLATE_ID, preview.branding().copy(delivery = draft))
                }
                Spacer(Modifier.height(4.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WtButton(
                    tr("Template Settings"),
                    AppIcons.SettingsGear,
                    onClick = { saveDraft(onCustomize) },
                    modifier = Modifier.weight(1f),
                    fontSize = 13
                )
                WtButton(
                    tr("Save Template"),
                    WtIcons.Save,
                    onClick = { saveTemplate(openCamera = false) },
                    modifier = Modifier.weight(1f),
                    fontSize = 13
                )
                WtButton(
                    tr("Open Camera"),
                    WtIcons.Camera,
                    onClick = { saveTemplate(openCamera = true) },
                    color = DeliveryGreen,
                    modifier = Modifier.weight(1f),
                    fontSize = 14
                )
            }
        }

        when (picking) {
            "material" -> WtOptionDialog(
                title = tr("Material Type"),
                options = MaterialTypes.map { WtOption(it) },
                selected = material,
                onSelect = { material = it.take(WT_TEXT_MAX); picking = null },
                onDismiss = { picking = null },
                searchHint = tr("Search material type..."),
                allowOther = true
            )
            "unit" -> WtOptionDialog(
                title = tr("Unit"),
                options = DeliveryUnits.map { WtOption(it) },
                selected = unit,
                onSelect = { unit = it.take(WT_TEXT_MAX); picking = null },
                onDismiss = { picking = null },
                searchHint = tr("Search unit..."),
                allowOther = true
            )
            "status" -> WtOptionDialog(
                title = tr("Delivery Status"),
                options = DeliveryStatus.entries.map { WtOption(it.label, it.icon(), it.formColor()) },
                selected = status?.label,
                onSelect = { label -> status = DeliveryStatus.entries.firstOrNull { it.label == label }; picking = null },
                onDismiss = { picking = null },
                searchHint = tr("Search delivery status...")
            )
        }
    }
}

/** Green truck icon, the template name and what it is for. */
@Composable
private fun DeliveryTitleCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(WtCardBlue)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(DeliveryGreen),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(WtIcons.Truck, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(tr("Material Delivery Proof"), color = BrandNavy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(
                tr("Record construction material delivery with GPS, date, time & map"),
                color = TextSecondary,
                fontSize = 13.sp
            )
        }
    }
}

/** Quantity and Unit side by side; one above the other when the screen is too narrow. */
@Composable
private fun QuantityAndUnit(
    quantity: String,
    onQuantityChange: (String) -> Unit,
    quantityError: Boolean,
    unit: String,
    unitError: Boolean,
    onPickUnit: () -> Unit
) {
    val quantityField: @Composable () -> Unit = {
        WtTextField(
            value = quantity,
            onValueChange = onQuantityChange,
            placeholder = tr("e.g. 200"),
            error = quantityError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )
    }
    val unitField: @Composable () -> Unit = {
        WtDropdownField(
            text = if (unit.isBlank()) tr("Select") else tr(unit),
            isPlaceholder = unit.isBlank(),
            error = unitError,
            onClick = onPickUnit
        )
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val fontScale = LocalDensity.current.fontScale
        if (maxWidth / fontScale < 250.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                WtStackedRow(WtIcons.Inventory, tr("Quantity"), required = true, field = quantityField)
                WtStackedRow(WtIcons.Ruler, tr("Unit"), required = true, field = unitField)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.weight(1f)) {
                    WtStackedRow(WtIcons.Inventory, tr("Quantity"), required = true, field = quantityField)
                }
                Row(Modifier.weight(1f)) {
                    WtStackedRow(WtIcons.Ruler, tr("Unit"), required = true, field = unitField)
                }
            }
        }
    }
}

/** Green "Live Preview" pill in the preview header. */
@Composable
private fun LivePreviewPill() {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(DeliveryGreenSoft)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(DeliveryGreen)
        )
        Spacer(Modifier.width(6.dp))
        Text(tr("Live Preview"), color = DeliveryGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
