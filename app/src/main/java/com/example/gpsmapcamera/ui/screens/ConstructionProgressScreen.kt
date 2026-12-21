package com.example.gpsmapcamera.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gpsmapcamera.AppContainer
import com.example.gpsmapcamera.data.model.CONSTRUCTION_PROGRESS_TEMPLATE_ID
import com.example.gpsmapcamera.data.model.ConstructionProgress
import com.example.gpsmapcamera.data.model.ConstructionWorkTypes
import com.example.gpsmapcamera.data.model.WorkStatus
import com.example.gpsmapcamera.ui.components.AppIcons
import com.example.gpsmapcamera.ui.localization.LocalUiLanguage
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.localization.translateUi
import com.example.gpsmapcamera.ui.theme.DividerLight
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val ProgressGreen = Color(0xFF2E9E44)
private val ProgressGreenSoft = Color(0xFFE3F5E6)
private val CameraButtonGreen = Color(0xFF1E7B34)

/**
 * Project Details of the Construction Site Progress template: opened when the template is picked.
 * The details are saved with the camera settings and printed on the stamp of photos and videos.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConstructionProgressScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenCamera: () -> Unit
) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    val scope = rememberCoroutineScope()
    val preview = rememberWtPreviewData(container)

    var loaded by rememberSaveable { mutableStateOf(false) }
    var projectName by rememberSaveable { mutableStateOf("") }
    var workType by rememberSaveable { mutableStateOf("") }
    var floorArea by rememberSaveable { mutableStateOf("") }
    var workStatus by rememberSaveable { mutableStateOf(WorkStatus.NOT_STARTED) }
    var progress by rememberSaveable { mutableIntStateOf(0) }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    var pickingWorkType by remember { mutableStateOf(false) }
    var pickingStatus by remember { mutableStateOf(false) }
    var realPhoto by rememberSaveable { mutableStateOf(true) }

    // Fill the form once with what was saved before.
    LaunchedEffect(preview.settings) {
        val saved = preview.settings?.constructionProgress ?: return@LaunchedEffect
        if (!loaded) {
            projectName = saved.projectName
            workType = saved.workType
            floorArea = saved.floorArea
            workStatus = saved.workStatus
            progress = saved.progressPercent
            loaded = true
        }
    }

    val draft = ConstructionProgress(projectName.trim(), workType.trim(), floorArea.trim(), workStatus, progress)

    fun save(then: () -> Unit) {
        scope.launch {
            container.preferences.updateCameraSettings { it.copy(constructionProgress = draft) }
            then()
        }
    }

    fun leave() = if (loaded) save(onBack) else onBack()

    fun openCamera() {
        if (!draft.isComplete) {
            showErrors = true
            val message = if (draft.projectName.isBlank()) "Enter the project name" else "Select the work type"
            Toast.makeText(context, translateUi(language, message), Toast.LENGTH_SHORT).show()
            return
        }
        scope.launch {
            container.preferences.updateCameraSettings { it.copy(constructionProgress = draft) }
            container.preferences.setActiveTemplateId(CONSTRUCTION_PROGRESS_TEMPLATE_ID)
            onOpenCamera()
        }
    }

    BackHandler { leave() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .safeDrawingPadding()
            .imePadding()
    ) {
        WtTopBar(tr("Construction Site Progress"), onBack = { leave() })

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            WtTitleCard(WtIcons.Building, tr("Construction Site Progress"), tr("Daily construction work progress documentation"))

            WtSectionCard(WtIcons.Clipboard, tr("Project Details")) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WtSideRow(WtIcons.Clipboard, tr("Project Name"), required = true) {
                        WtTextField(
                            value = projectName,
                            onValueChange = { projectName = it.take(WT_TEXT_MAX) },
                            placeholder = tr("e.g. Skyline Construction"),
                            error = showErrors && projectName.isBlank()
                        )
                    }
                    WtSideRow(AppIcons.Layers, tr("Work Type"), required = true) {
                        WtDropdownField(
                            text = if (workType.isBlank()) tr("Select work type") else tr(workType),
                            isPlaceholder = workType.isBlank(),
                            error = showErrors && workType.isBlank(),
                            onClick = { pickingWorkType = true }
                        )
                    }
                    WtSideRow(WtIcons.Grid, tr("Floor / Block / Area")) {
                        WtTextField(
                            value = floorArea,
                            onValueChange = { floorArea = it.take(WT_TEXT_MAX) },
                            placeholder = tr("e.g. Tower A - Floor 3")
                        )
                    }
                    WtSideRow(WtIcons.Activity, tr("Work Status")) {
                        WtDropdownField(
                            text = tr(workStatus.label),
                            isPlaceholder = false,
                            onClick = { pickingStatus = true },
                            leadingIcon = WtIcons.Dot,
                            leadingTint = Color(workStatus.dotHex)
                        )
                    }
                    WtSideRow(WtIcons.Bars, tr("Work Progress")) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Slider(
                                value = progress.toFloat(),
                                onValueChange = { progress = ((it / 5f).roundToInt() * 5).coerceIn(0, 100) },
                                valueRange = 0f..100f,
                                colors = SliderDefaults.colors(
                                    thumbColor = ProgressGreen,
                                    activeTrackColor = ProgressGreen,
                                    inactiveTrackColor = DividerLight
                                ),
                                thumb = {
                                    Box(Modifier.size(20.dp).clip(CircleShape).background(ProgressGreen))
                                },
                                track = { state ->
                                    val fraction = ((state.value - state.valueRange.start) /
                                        (state.valueRange.endInclusive - state.valueRange.start)).coerceIn(0f, 1f)
                                    Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(DividerLight)) {
                                        Box(Modifier.fillMaxWidth(fraction).height(6.dp).background(ProgressGreen))
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "$progress%",
                                color = ProgressGreen,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ProgressGreenSoft)
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            WtSectionCard(
                icon = WtIcons.Monitor,
                title = tr("Live Watermark Preview"),
                trailing = {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .border(1.dp, ProgressGreen, RoundedCornerShape(20.dp))
                            .background(if (realPhoto) ProgressGreenSoft else SurfaceLight)
                            .clickable { realPhoto = !realPhoto }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(WtIcons.Eye, contentDescription = null, tint = ProgressGreen, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(tr("Real Photo Preview"), color = WtFieldText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            ) {
                WtStampPreview(preview, CONSTRUCTION_PROGRESS_TEMPLATE_ID, preview.branding().copy(progress = draft), showPhoto = realPhoto)
            }
            Spacer(Modifier.height(4.dp))
        }

        WtButton(
            text = tr("Open Camera (Capture with Template)"),
            icon = WtIcons.Camera,
            onClick = { openCamera() },
            color = CameraButtonGreen,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }

    if (pickingWorkType) {
        WtOptionDialog(
            title = tr("Select Work Type"),
            options = ConstructionWorkTypes.map { WtOption(it) },
            selected = workType,
            onSelect = { workType = it.take(WT_TEXT_MAX); pickingWorkType = false },
            onDismiss = { pickingWorkType = false },
            searchHint = tr("Search work type..."),
            allowOther = true
        )
    }
    if (pickingStatus) {
        WtOptionDialog(
            title = tr("Select Work Status"),
            options = WorkStatus.entries.map { WtOption(it.label, WtIcons.Dot, Color(it.dotHex)) },
            selected = workStatus.label,
            onSelect = { label -> WorkStatus.entries.firstOrNull { it.label == label }?.let { workStatus = it }; pickingStatus = false },
            onDismiss = { pickingStatus = false }
        )
    }
}
