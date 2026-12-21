package com.example.gpsmapcamera.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gpsmapcamera.AppContainer
import com.example.gpsmapcamera.data.model.DefectTypes
import com.example.gpsmapcamera.data.model.InspectionResult
import com.example.gpsmapcamera.data.model.InspectionTypes
import com.example.gpsmapcamera.data.model.PriorityLevel
import com.example.gpsmapcamera.data.model.SITE_INSPECTION_DEFECT_TEMPLATE_ID
import com.example.gpsmapcamera.data.model.SiteInspection
import com.example.gpsmapcamera.ui.components.AppIcon
import com.example.gpsmapcamera.ui.components.AppIcons
import com.example.gpsmapcamera.ui.components.AppPopup
import com.example.gpsmapcamera.ui.components.PopupPoints
import com.example.gpsmapcamera.ui.localization.LocalUiLanguage
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.localization.translateUi
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import com.example.gpsmapcamera.ui.theme.TextSecondary
import kotlinx.coroutines.launch

private val OpenCameraBlue = Color(0xFF1E4FB8)

/** Darker shades of the result and priority colours, readable on the white form. */
private fun InspectionResult.formColor(): Color = Color(colorHex)
private fun PriorityLevel.formColor(): Color = when (this) {
    PriorityLevel.LOW -> Color(0xFF15803D)
    PriorityLevel.MEDIUM -> Color(0xFFB45309)
    PriorityLevel.HIGH -> Color(0xFFDC2626)
    PriorityLevel.CRITICAL -> Color(0xFF991B1B)
}

/**
 * Details of the Site Inspection & Defect template: opened when the template is picked. They are
 * saved with the camera settings and printed on the stamp of photos and videos.
 */
@Composable
fun SiteInspectionScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenCamera: () -> Unit
) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    val scope = rememberCoroutineScope()
    val preview = rememberWtPreviewData(container)

    var loaded by rememberSaveable { mutableStateOf(false) }
    var siteName by rememberSaveable { mutableStateOf("") }
    var inspectionType by rememberSaveable { mutableStateOf("") }
    var floorArea by rememberSaveable { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf<InspectionResult?>(null) }
    var defectType by rememberSaveable { mutableStateOf("") }
    var priority by rememberSaveable { mutableStateOf<PriorityLevel?>(null) }
    var inspector by rememberSaveable { mutableStateOf("") }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    var picking by remember { mutableStateOf<String?>(null) }
    var showInfo by remember { mutableStateOf(false) }

    LaunchedEffect(preview.settings) {
        val saved = preview.settings?.siteInspection ?: return@LaunchedEffect
        if (!loaded) {
            siteName = saved.siteName
            inspectionType = saved.inspectionType
            floorArea = saved.floorArea
            result = saved.result
            defectType = saved.defectType
            priority = saved.priority
            inspector = saved.inspectorName
            loaded = true
        }
    }

    val draft = SiteInspection(
        siteName.trim(), inspectionType.trim(), floorArea.trim(), result, defectType.trim(), priority, inspector.trim()
    )

    fun saveDraft(then: () -> Unit) {
        scope.launch {
            container.preferences.updateCameraSettings { it.copy(siteInspection = draft) }
            then()
        }
    }

    fun leave() = if (loaded) saveDraft(onBack) else onBack()

    /** Save Template and Open Camera need the required details. */
    fun saveTemplate(openCamera: Boolean) {
        if (!draft.isComplete) {
            showErrors = true
            val message = when {
                draft.siteName.isBlank() -> "Enter the project / site name"
                draft.inspectionType.isBlank() -> "Select the inspection type"
                draft.result == null -> "Select the inspection result"
                else -> "Select the issue / defect type"
            }
            Toast.makeText(context, translateUi(language, message), Toast.LENGTH_SHORT).show()
            return
        }
        scope.launch {
            container.preferences.updateCameraSettings { it.copy(siteInspection = draft) }
            container.preferences.setActiveTemplateId(SITE_INSPECTION_DEFECT_TEMPLATE_ID)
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
            WtTopBar(tr("Site Inspection & Defect"), onBack = { leave() }) {
                IconButton(onClick = { showInfo = true }) {
                    Icon(WtIcons.Info, contentDescription = tr("Template Information"), tint = BrandNavy)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                WtTitleCard(WtIcons.ClipboardCheck, tr("Site Inspection & Defect"), tr("Quality, safety, defect & maintenance inspection"))

                WtSectionCard {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WtSideRow(WtIcons.Building, tr("Project / Site Name"), required = true) {
                            WtTextField(
                                value = siteName,
                                onValueChange = { siteName = it.take(WT_TEXT_MAX) },
                                placeholder = tr("e.g. Skyline Construction"),
                                error = showErrors && siteName.isBlank()
                            )
                        }
                        WtSideRow(WtIcons.Clipboard, tr("Inspection Type"), required = true) {
                            WtDropdownField(
                                text = if (inspectionType.isBlank()) tr("Select inspection type") else tr(inspectionType),
                                isPlaceholder = inspectionType.isBlank(),
                                error = showErrors && inspectionType.isBlank(),
                                onClick = { picking = "type" }
                            )
                        }
                        WtSideRow(WtIcons.Grid, tr("Floor / Area")) {
                            WtTextField(
                                value = floorArea,
                                onValueChange = { floorArea = it.take(WT_TEXT_MAX) },
                                placeholder = tr("e.g. Floor 2 - Room 205")
                            )
                        }
                        WtSideRow(WtIcons.Shield, tr("Inspection Result"), required = true) {
                            WtDropdownField(
                                text = result?.let { tr(it.label) } ?: tr("Select result"),
                                isPlaceholder = result == null,
                                error = showErrors && result == null,
                                textColor = result?.formColor(),
                                onClick = { picking = "result" }
                            )
                        }
                        WtSideRow(AppIcon.Warning.vector, tr("Issue / Defect Type"), required = true) {
                            WtDropdownField(
                                text = if (defectType.isBlank()) tr("Select issue / defect") else tr(defectType),
                                isPlaceholder = defectType.isBlank(),
                                error = showErrors && defectType.isBlank(),
                                onClick = { picking = "defect" }
                            )
                        }
                        WtSideRow(AppIcons.Layers, tr("Priority Level")) {
                            WtDropdownField(
                                text = priority?.let { tr(it.label) } ?: tr("Select priority"),
                                isPlaceholder = priority == null,
                                textColor = priority?.formColor(),
                                onClick = { picking = "priority" }
                            )
                        }
                        WtSideRow(WtIcons.Person, tr("Inspector Name")) {
                            WtTextField(
                                value = inspector,
                                onValueChange = { inspector = it.take(WT_TEXT_MAX) },
                                placeholder = tr("Enter inspector name")
                            )
                        }
                    }
                }

                WtSectionCard(
                    icon = WtIcons.Camera,
                    title = tr("Live Watermark Preview"),
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f, fill = false)) {
                            Icon(WtIcons.Eye, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(tr("This will appear on your photo"), color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                ) {
                    WtStampPreview(preview, SITE_INSPECTION_DEFECT_TEMPLATE_ID, preview.branding().copy(inspection = draft))
                }
                Spacer(Modifier.height(4.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WtButton(tr("Save Template"), AppIcons.SettingsGear, onClick = { saveTemplate(openCamera = false) }, modifier = Modifier.weight(1f))
                WtButton(tr("Open Camera"), WtIcons.Camera, onClick = { saveTemplate(openCamera = true) }, color = OpenCameraBlue, modifier = Modifier.weight(1f))
            }
        }

        when (picking) {
            "type" -> WtOptionDialog(
                title = tr("Inspection Type"),
                options = InspectionTypes.map { WtOption(it) },
                selected = inspectionType,
                onSelect = { inspectionType = it.take(WT_TEXT_MAX); picking = null },
                onDismiss = { picking = null },
                allowOther = true
            )
            "result" -> WtOptionDialog(
                title = tr("Inspection Result"),
                options = InspectionResult.entries.map { WtOption(it.label, WtIcons.Dot, it.formColor()) },
                selected = result?.label,
                onSelect = { label -> result = InspectionResult.entries.firstOrNull { it.label == label }; picking = null },
                onDismiss = { picking = null }
            )
            "defect" -> WtOptionDialog(
                title = tr("Issue / Defect Type"),
                options = DefectTypes.map { WtOption(it) },
                selected = defectType,
                onSelect = { defectType = it.take(WT_TEXT_MAX); picking = null },
                onDismiss = { picking = null },
                allowOther = true
            )
            "priority" -> WtOptionDialog(
                title = tr("Priority Level"),
                options = PriorityLevel.entries.map { WtOption(it.label, WtIcons.Dot, it.formColor()) },
                selected = priority?.label,
                onSelect = { label -> priority = PriorityLevel.entries.firstOrNull { it.label == label }; picking = null },
                onDismiss = { picking = null }
            )
        }

        if (showInfo) {
            AppPopup(
                icon = AppIcon.Info,
                title = tr("Template Information"),
                onDismiss = { showInfo = false },
                primaryText = tr("Got it"),
                onPrimary = { showInfo = false },
                secondaryText = null
            ) {
                PopupPoints(
                    AppIcon.Info,
                    "• " + tr("Multiple inspection types (quality, safety, defect, etc.)") + "\n" +
                        "• " + tr("Result: Passed / Failed / Pending / Re-inspection Required") + "\n" +
                        "• " + tr("Issue / defect details & priority level") + "\n" +
                        "• " + tr("Add inspector name") + "\n" +
                        "• " + tr("Auto GPS, date, time & map on photo")
                )
            }
        }
    }
}
