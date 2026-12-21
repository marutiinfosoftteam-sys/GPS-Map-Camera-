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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.gpsmapcamera.AppContainer
import com.example.gpsmapcamera.data.model.FIELD_WORK_JOB_TEMPLATE_ID
import com.example.gpsmapcamera.data.model.FieldWorkJob
import com.example.gpsmapcamera.data.model.JobStatus
import com.example.gpsmapcamera.data.model.ServiceTypes
import com.example.gpsmapcamera.data.model.WORK_NOTES_MAX_LENGTH
import com.example.gpsmapcamera.ui.components.AppIcon
import com.example.gpsmapcamera.ui.components.AppIcons
import com.example.gpsmapcamera.ui.localization.LocalUiLanguage
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.localization.translateUi
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import kotlinx.coroutines.launch

private val FieldGreen = Color(0xFF1E7B34)
private val FieldGreenDark = Color(0xFF14532D)

private fun serviceIcon(type: String): ImageVector = when (type) {
    "Site Visit" -> WtIcons.Place
    "Installation", "Repair" -> WtIcons.Wrench
    "Maintenance" -> WtIcons.Tune
    "Electrical Service" -> WtIcons.Bolt
    "Plumbing Service" -> WtIcons.Drop
    "HVAC / AC Service" -> WtIcons.Snowflake
    "Telecom Service" -> WtIcons.Antenna
    "Internet / Network Service" -> WtIcons.Wifi
    "Solar Installation" -> WtIcons.Sun
    "Equipment Service" -> AppIcons.SettingsGear
    "Cleaning Service" -> WtIcons.Sparkle
    "Delivery Service" -> WtIcons.Truck
    "Survey / Field Visit" -> WtIcons.Compass
    else -> WtIcons.More
}

private fun JobStatus.icon(): ImageVector = when (this) {
    JobStatus.PENDING -> WtIcons.Clock
    JobStatus.IN_PROGRESS -> WtIcons.Sync
    JobStatus.COMPLETED -> WtIcons.CheckCircle
    JobStatus.ON_HOLD -> WtIcons.Pause
    JobStatus.REVISIT -> WtIcons.Event
    JobStatus.CANCELLED -> WtIcons.Cancel
}

/** Darker shades of the status colours, readable on the white form. */
private fun JobStatus.formColor(): Color = when (this) {
    JobStatus.PENDING -> Color(0xFFB45309)
    JobStatus.IN_PROGRESS -> Color(0xFF1D4ED8)
    JobStatus.COMPLETED -> Color(0xFF15803D)
    JobStatus.ON_HOLD -> Color(0xFF475569)
    JobStatus.REVISIT -> Color(0xFFC2410C)
    JobStatus.CANCELLED -> Color(0xFFDC2626)
}

/**
 * Details of the Field Work & Job Completion template: opened when the template is picked. They
 * are saved with the camera settings and printed on the stamp of photos and videos.
 */
@Composable
fun FieldWorkScreen(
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
    var customer by rememberSaveable { mutableStateOf("") }
    var serviceType by rememberSaveable { mutableStateOf("") }
    var jobId by rememberSaveable { mutableStateOf("") }
    var technician by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf<JobStatus?>(null) }
    var notes by rememberSaveable { mutableStateOf("") }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    var picking by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(preview.settings) {
        val saved = preview.settings?.fieldWorkJob ?: return@LaunchedEffect
        if (!loaded) {
            customer = saved.customerName
            serviceType = saved.serviceType
            jobId = saved.jobId
            technician = saved.technicianName
            status = saved.status
            notes = saved.workNotes
            loaded = true
        }
    }

    val draft = FieldWorkJob(customer.trim(), serviceType.trim(), jobId.trim(), technician.trim(), status, notes.trim())

    fun saveDraft(then: () -> Unit) {
        scope.launch {
            container.preferences.updateCameraSettings { it.copy(fieldWorkJob = draft) }
            then()
        }
    }

    fun leave() = if (loaded) saveDraft(onBack) else onBack()

    /** Save Template and Open Camera need the required details. */
    fun saveTemplate(openCamera: Boolean) {
        if (!draft.isComplete) {
            showErrors = true
            val message = when {
                draft.customerName.isBlank() -> "Enter the customer / job name"
                draft.serviceType.isBlank() -> "Select the service type"
                else -> "Select the job status"
            }
            Toast.makeText(context, translateUi(language, message), Toast.LENGTH_SHORT).show()
            return
        }
        scope.launch {
            container.preferences.updateCameraSettings { it.copy(fieldWorkJob = draft) }
            container.preferences.setActiveTemplateId(FIELD_WORK_JOB_TEMPLATE_ID)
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
            WtTopBar(tr("Field Work & Job Completion"), onBack = { leave() })

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                WtTitleCard(
                    icon = WtIcons.Wrench,
                    title = tr("Field Work & Job Completion"),
                    subtitle = tr("Service, installation & job completion proof"),
                    background = Brush.horizontalGradient(listOf(FieldGreenDark, FieldGreen)),
                    dark = true
                )

                WtSectionCard(WtIcons.Clipboard, tr("Template Details")) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        WtStackedRow(WtIcons.Briefcase, tr("Customer / Job Name"), required = true) {
                            WtTextField(
                                value = customer,
                                onValueChange = { customer = it.take(WT_TEXT_MAX) },
                                placeholder = tr("e.g. Metro Electrical"),
                                error = showErrors && customer.isBlank()
                            )
                        }
                        WtStackedRow(AppIcons.SettingsGear, tr("Service Type"), required = true) {
                            WtDropdownField(
                                text = if (serviceType.isBlank()) tr("Select service type") else tr(serviceType),
                                isPlaceholder = serviceType.isBlank(),
                                error = showErrors && serviceType.isBlank(),
                                onClick = { picking = "service" }
                            )
                        }
                        WtStackedRow(AppIcon.Numbering.vector, tr("Job ID / Reference Number")) {
                            WtTextField(
                                value = jobId,
                                onValueChange = { jobId = it.take(WT_TEXT_MAX) },
                                placeholder = tr("e.g. JOB-001")
                            )
                        }
                        WtStackedRow(WtIcons.Person, tr("Technician Name")) {
                            WtTextField(
                                value = technician,
                                onValueChange = { technician = it.take(WT_TEXT_MAX) },
                                placeholder = tr("e.g. John Smith")
                            )
                        }
                        WtStackedRow(WtIcons.ClipboardCheck, tr("Job Status"), required = true) {
                            val chosen = status
                            WtDropdownField(
                                text = chosen?.let { tr(it.label) } ?: tr("Select job status"),
                                isPlaceholder = chosen == null,
                                error = showErrors && chosen == null,
                                leadingIcon = chosen?.icon(),
                                leadingTint = chosen?.formColor() ?: WtFieldText,
                                onClick = { picking = "status" }
                            )
                        }
                        WtStackedRow(WtIcons.Notes, tr("Work Notes")) {
                            Column {
                                WtTextField(
                                    value = notes,
                                    onValueChange = { notes = it.take(WORK_NOTES_MAX_LENGTH) },
                                    placeholder = tr("e.g. Main electrical panel installation completed and tested successfully."),
                                    singleLine = false,
                                    minHeight = 76.dp
                                )
                                WtCounter(notes.length, WORK_NOTES_MAX_LENGTH)
                            }
                        }
                    }
                }

                WtSectionCard(WtIcons.Eye, tr("Live Watermark Preview")) {
                    WtStampPreview(preview, FIELD_WORK_JOB_TEMPLATE_ID, preview.branding().copy(fieldWork = draft))
                }
                Spacer(Modifier.height(4.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WtButton(
                    tr("Customize Template"),
                    AppIcons.SettingsGear,
                    onClick = { saveDraft(onCustomize) },
                    modifier = Modifier.weight(1f),
                    fontSize = 13
                )
                WtButton(
                    tr("Open Camera"),
                    WtIcons.Camera,
                    onClick = { saveTemplate(openCamera = true) },
                    color = FieldGreen,
                    modifier = Modifier.weight(1f),
                    fontSize = 14
                )
                WtButton(
                    tr("Save Template"),
                    WtIcons.Save,
                    onClick = { saveTemplate(openCamera = false) },
                    modifier = Modifier.weight(1f),
                    fontSize = 13
                )
            }
        }

        when (picking) {
            "service" -> WtOptionDialog(
                title = tr("Service Type"),
                options = ServiceTypes.map { WtOption(it, serviceIcon(it)) },
                selected = serviceType,
                onSelect = { serviceType = it.take(WT_TEXT_MAX); picking = null },
                onDismiss = { picking = null },
                searchHint = tr("Search service type..."),
                allowOther = true
            )
            "status" -> WtOptionDialog(
                title = tr("Job Status"),
                options = JobStatus.entries.map { WtOption(it.label, it.icon(), it.formColor()) },
                selected = status?.label,
                onSelect = { label -> status = JobStatus.entries.firstOrNull { it.label == label }; picking = null },
                onDismiss = { picking = null },
                searchHint = tr("Search job status...")
            )
        }
    }
}
