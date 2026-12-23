package com.example.gpsmapcamera.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.gpsmapcamera.AppContainer
import com.example.gpsmapcamera.data.location.PlusCodeUtil
import com.example.gpsmapcamera.data.media.CompanyLogoStore
import com.example.gpsmapcamera.data.media.StampRenderer
import com.example.gpsmapcamera.data.media.logoUri
import com.example.gpsmapcamera.data.model.CameraSettingsState
import com.example.gpsmapcamera.data.model.CompassPositionOption
import com.example.gpsmapcamera.data.model.CoordinateFormat
import com.example.gpsmapcamera.data.model.DEFAULT_DATE_TIME_PATTERN
import com.example.gpsmapcamera.data.model.MapStyleType
import com.example.gpsmapcamera.data.model.WORK_TEMPLATE_IDS
import com.example.gpsmapcamera.data.model.PresetTemplates
import com.example.gpsmapcamera.data.model.SensorData
import com.example.gpsmapcamera.data.model.StampFontStyle
import com.example.gpsmapcamera.data.model.StampPositionOption
import com.example.gpsmapcamera.data.model.StampSizeOption
import com.example.gpsmapcamera.data.model.StampTemplateConfig
import com.example.gpsmapcamera.ui.components.AppIcon
import com.example.gpsmapcamera.ui.components.AppIcons
import com.example.gpsmapcamera.ui.components.AppPopup
import com.example.gpsmapcamera.ui.components.GpsAppLogoBadge
import com.example.gpsmapcamera.ui.components.LiveGpsStampOverlay
import com.example.gpsmapcamera.ui.components.OptionPickerDialog
import com.example.gpsmapcamera.ui.components.PopupSlider
import com.example.gpsmapcamera.ui.components.PopupAccentText
import com.example.gpsmapcamera.ui.components.PopupTextField
import com.example.gpsmapcamera.ui.localization.appStrings
import com.example.gpsmapcamera.ui.localization.LocalUiLanguage
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.localization.translateUi
import com.example.gpsmapcamera.ui.theme.BadgeRed
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.BrandYellow
import com.example.gpsmapcamera.ui.theme.OnBrandYellow
import com.example.gpsmapcamera.ui.theme.DestructiveRed
import com.example.gpsmapcamera.ui.theme.DividerLight
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import com.example.gpsmapcamera.ui.theme.SurfaceSubtle
import com.example.gpsmapcamera.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

private val SelectedTemplateOrange = Color(0xFFE67E22)

private const val CUSTOM_DATE_FORMAT = "Custom format"
private val DateTimePatterns = listOf(
    DEFAULT_DATE_TIME_PATTERN,
    "dd MMM yyyy, hh:mm a",
    "yyyy-MM-dd HH:mm:ss"
)

@Composable
fun TemplateScreen(
    container: AppContainer,
    onBackClick: () -> Unit,
    onCustomizeTemplateClick: (String) -> Unit,
    /** The work templates (e.g. Construction Site Progress) ask for their details when picked. */
    onOpenWorkTemplate: (String) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val strings = appStrings()

    val activeTemplateId by container.preferences.activeTemplateId.collectAsState(initial = PresetTemplates.first().templateId)
    val templateMap by container.preferences.templateConfigs.collectAsState(
        initial = PresetTemplates.associateBy { it.templateId }
    )
    val detected by container.locationAndSensors.detectedLocation.collectAsState()
    val sensors by remember(container) { container.locationAndSensors.observeSensors() }.collectAsStateWithLifecycle(initialValue = SensorData())
    val settings by container.preferences.cameraSettings.collectAsState(initial = CameraSettingsState())

    // The Edit button appears only once the user has picked a template here.
    var pickedTemplate by rememberSaveable { mutableStateOf(false) }

    val templates = remember(templateMap) {
        PresetTemplates.map { templateMap[it.templateId] ?: it }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceSubtle)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
        ) {
            Surface(color = SurfaceLight) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(AppIcons.BackArrow, contentDescription = "Back", tint = BrandNavy)
                    }
                    Text(
                        text = strings.templatesTitle,
                        color = BrandNavy,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            HorizontalDivider(color = DividerLight)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(templates, key = { it.templateId }) { cfg ->
                    val isSelected = cfg.templateId == activeTemplateId
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            color = SurfaceLight,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    pickedTemplate = true
                                    scope.launch { container.preferences.setActiveTemplateId(cfg.templateId) }
                                    if (cfg.templateId in WORK_TEMPLATE_IDS) onOpenWorkTemplate(cfg.templateId)
                                }
                        ) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .drawBehind {
                                            if (isSelected) drawRect(SelectedTemplateOrange, size = Size(4.dp.toPx(), size.height))
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = tr(cfg.name),
                                            color = if (isSelected) SelectedTemplateOrange else BrandNavy,
                                            fontSize = 16.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (cfg.isNew) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(BadgeRed)
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = if (cfg.templateId in WORK_TEMPLATE_IDS) tr("New").uppercase() else tr("New"),
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(10.dp))

                                    LiveGpsStampOverlay(
                                        location = detected,
                                        sensors = sensors,
                                        template = cfg.copy(showAppBadge = false),
                                        note = settings.customNote,
                                        branding = settings.branding,
                                        timestampMs = System.currentTimeMillis(),
                                        compact = true
                                    )

                                    if (isSelected && pickedTemplate) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Surface(
                                                color = BrandYellow,
                                                shape = CircleShape,
                                                shadowElevation = 3.dp,
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clickable { onCustomizeTemplateClick(cfg.templateId) }
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = AppIcons.EditPencil,
                                                        contentDescription = "Customize ${cfg.name}",
                                                        tint = OnBrandYellow,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                    }
                }

                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
fun TemplateCustomizerScreen(
    container: AppContainer,
    templateId: String,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    val scope = rememberCoroutineScope()

    val templateMap by container.preferences.templateConfigs.collectAsState(
        initial = PresetTemplates.associateBy { it.templateId }
    )
    val storedCfg = templateMap[templateId] ?: PresetTemplates.first()
    var draft by remember(storedCfg) { mutableStateOf(storedCfg) }

    val detected by container.locationAndSensors.detectedLocation.collectAsState()
    val sensors by remember(container) { container.locationAndSensors.observeSensors() }.collectAsStateWithLifecycle(initialValue = SensorData())
    val settings by container.preferences.cameraSettings.collectAsState(initial = CameraSettingsState())

    var activePickerDialog by remember { mutableStateOf<String?>(null) }

    fun updateDraft(next: StampTemplateConfig) {
        draft = next
        scope.launch { container.preferences.saveTemplateConfig(next) }
    }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val saved = CompanyLogoStore.save(context, uri)
                if (saved == null) {
                    Toast.makeText(context, translateUi(language, "Couldn't open this picture"), Toast.LENGTH_SHORT).show()
                } else {
                    container.preferences.updateCameraSettings { it.copy(companyLogoUri = saved) }
                    updateDraft(draft.copy(customLogoUri = null, showLogo = true))
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
        ) {
            // Top bar matching Screenshots D-G
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(AppIcons.BackArrow, contentDescription = "Back", tint = BrandNavy)
                }
                Text(
                    text = tr(draft.name),
                    color = BrandNavy,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            HorizontalDivider(color = DividerLight)

            // Sticky Live Template Preview Card
            Surface(
                color = SurfaceLight,
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                    LiveGpsStampOverlay(
                        location = detected,
                        sensors = sensors,
                        template = draft.copy(showAppBadge = false),
                        note = settings.customNote,
                        branding = settings.branding,
                        timestampMs = System.currentTimeMillis(),
                        compact = true
                    )
                }
            }

            // Checklist Items matching Screenshots D-G
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                CustomizerCheckRow(
                    title = "Map Type",
                    checked = draft.showMapThumbnail,
                    valueText = draft.mapType.label,
                    hasArrow = true,
                    onToggle = { updateDraft(draft.copy(showMapThumbnail = !draft.showMapThumbnail)) },
                    onRowClick = { activePickerDialog = "map_type" }
                )
                CustomizerCheckRow(
                    title = "Short Address",
                    checked = draft.showShortAddress,
                    valueText = "",
                    hasArrow = false,
                    onToggle = { updateDraft(draft.copy(showShortAddress = !draft.showShortAddress)) },
                    onRowClick = { updateDraft(draft.copy(showShortAddress = !draft.showShortAddress)) }
                )
                CustomizerCheckRow(
                    title = "Full Address",
                    checked = draft.showFullAddress,
                    valueText = "",
                    hasArrow = true,
                    onToggle = { updateDraft(draft.copy(showFullAddress = !draft.showFullAddress)) },
                    onRowClick = { updateDraft(draft.copy(showFullAddress = !draft.showFullAddress)) }
                )
                CustomizerCheckRow(
                    title = "Country Flag",
                    checked = draft.showCountryFlag,
                    valueText = detected.flagEmoji,
                    hasArrow = false,
                    onToggle = { updateDraft(draft.copy(showCountryFlag = !draft.showCountryFlag)) },
                    onRowClick = { updateDraft(draft.copy(showCountryFlag = !draft.showCountryFlag)) }
                )
                CustomizerCheckRow(
                    title = "Lat/Long",
                    checked = draft.showLatLong,
                    valueText = detected.formattedCoordinates(draft.coordinateFormat),
                    hasArrow = true,
                    onToggle = { updateDraft(draft.copy(showLatLong = !draft.showLatLong)) },
                    onRowClick = { activePickerDialog = "coord_format" }
                )
                CustomizerCheckRow(
                    title = "Plus Code",
                    checked = draft.showPlusCode,
                    valueText = if (detected.hasCoordinates) PlusCodeUtil.encode(detected.latitude, detected.longitude) else "-",
                    hasArrow = true,
                    onToggle = { updateDraft(draft.copy(showPlusCode = !draft.showPlusCode)) },
                    onRowClick = { updateDraft(draft.copy(showPlusCode = !draft.showPlusCode)) }
                )
                CustomizerCheckRow(
                    title = "Date & Time",
                    checked = draft.showDateTime,
                    valueText = StampRenderer.formatStampDate(System.currentTimeMillis(), draft.dateTimePattern, false),
                    hasArrow = true,
                    onToggle = { updateDraft(draft.copy(showDateTime = !draft.showDateTime)) },
                    onRowClick = { activePickerDialog = "date_format" }
                )
                CustomizerCheckRow(
                    title = "Time Zone",
                    checked = draft.showTimeZone,
                    valueText = StampRenderer.formatStampDate(System.currentTimeMillis(), "'GMT'", true).removePrefix("GMT "),
                    hasArrow = true,
                    onToggle = { updateDraft(draft.copy(showTimeZone = !draft.showTimeZone)) },
                    onRowClick = { updateDraft(draft.copy(showTimeZone = !draft.showTimeZone)) }
                )
                CustomizerCheckRow(
                    title = "Numbering",
                    checked = draft.showNumbering,
                    valueText = draft.sequenceNumber.toString(),
                    hasArrow = true,
                    onToggle = { updateDraft(draft.copy(showNumbering = !draft.showNumbering)) },
                    onRowClick = { activePickerDialog = "numbering" }
                )
                CustomizerCheckRow(
                    title = "Company Name",
                    checked = draft.showCompanyName,
                    valueText = settings.companyName.ifBlank { "-" },
                    hasArrow = true,
                    onToggle = { updateDraft(draft.copy(showCompanyName = !draft.showCompanyName)) },
                    onRowClick = { activePickerDialog = "company_name" }
                )
                CustomizerLogoRow(
                    checked = draft.showLogo,
                    logoUri = draft.copy(showLogo = true).logoUri(settings.branding),
                    onToggle = { updateDraft(draft.copy(showLogo = !draft.showLogo)) },
                    onPickLogo = {
                        logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                )
                CustomizerCheckRow(
                    title = "Project Name",
                    checked = draft.showProjectName,
                    valueText = settings.projectName.ifBlank { "-" },
                    hasArrow = true,
                    onToggle = { updateDraft(draft.copy(showProjectName = !draft.showProjectName)) },
                    onRowClick = { activePickerDialog = "project_name" }
                )
                CustomizerCheckRow(
                    title = "Site Notes",
                    checked = draft.showSiteNotes,
                    valueText = settings.siteNotes.ifBlank { "-" },
                    hasArrow = true,
                    onToggle = { updateDraft(draft.copy(showSiteNotes = !draft.showSiteNotes)) },
                    onRowClick = { activePickerDialog = "site_notes" }
                )
                CustomizerCheckRow(
                    title = "Note/Hashtag",
                    checked = draft.showNote,
                    valueText = "Note : ${settings.customNote}",
                    hasArrow = true,
                    onToggle = { updateDraft(draft.copy(showNote = !draft.showNote)) },
                    onRowClick = { activePickerDialog = "note" }
                )
                CustomizerCheckRow(
                    title = "Person Name",
                    checked = draft.showPersonName,
                    valueText = "ex. ${draft.personName.ifBlank { "John Doe" }}",
                    hasArrow = true,
                    onToggle = { updateDraft(draft.copy(showPersonName = !draft.showPersonName)) },
                    onRowClick = { activePickerDialog = "person_name" }
                )
                CustomizerCheckRow(
                    title = "Contact Number",
                    checked = draft.showContactNumber,
                    valueText = if (draft.contactNumber.isBlank()) "☎ -" else draft.contactNumber,
                    hasArrow = true,
                    onToggle = { updateDraft(draft.copy(showContactNumber = !draft.showContactNumber)) },
                    onRowClick = { activePickerDialog = "contact_number" }
                )
                CustomizerCheckRow(
                    title = "Temperature",
                    checked = draft.showWeather,
                    valueText = "- ° C",
                    hasArrow = true,
                    onToggle = { updateDraft(draft.copy(showWeather = !draft.showWeather)) },
                    onRowClick = { updateDraft(draft.copy(showWeather = !draft.showWeather)) }
                )
                CustomizerCheckRow(
                    title = "Compass",
                    checked = draft.showCompass,
                    valueText = "${sensors.azimuthDegrees.toInt()}° ${sensors.cardinalDirection}",
                    hasArrow = false,
                    onToggle = { updateDraft(draft.copy(showCompass = !draft.showCompass)) },
                    onRowClick = { updateDraft(draft.copy(showCompass = !draft.showCompass)) }
                )
                CustomizerCheckRow(
                    title = "Magnetic Field",
                    checked = draft.showMagneticField,
                    valueText = String.format(Locale.US, "%.2f µT", sensors.magneticFieldMicroTesla),
                    hasArrow = false,
                    onToggle = { updateDraft(draft.copy(showMagneticField = !draft.showMagneticField)) },
                    onRowClick = { updateDraft(draft.copy(showMagneticField = !draft.showMagneticField)) }
                )
                CustomizerCheckRow(
                    title = "Wind",
                    checked = draft.showWind,
                    valueText = "- km/h",
                    hasArrow = true,
                    onToggle = { updateDraft(draft.copy(showWind = !draft.showWind)) },
                    onRowClick = { updateDraft(draft.copy(showWind = !draft.showWind)) }
                )
                CustomizerCheckRow(
                    title = "Humidity",
                    checked = draft.showHumidity,
                    valueText = "- %",
                    hasArrow = false,
                    onToggle = { updateDraft(draft.copy(showHumidity = !draft.showHumidity)) },
                    onRowClick = { updateDraft(draft.copy(showHumidity = !draft.showHumidity)) }
                )
                CustomizerCheckRow(
                    title = "Pressure",
                    checked = draft.showPressure,
                    valueText = sensors.pressureText,
                    hasArrow = true,
                    onToggle = { updateDraft(draft.copy(showPressure = !draft.showPressure)) },
                    onRowClick = { updateDraft(draft.copy(showPressure = !draft.showPressure)) }
                )
                CustomizerCheckRow(
                    title = "Altitude",
                    checked = draft.showAltitude,
                    valueText = detected.altitudeText,
                    hasArrow = true,
                    onToggle = { updateDraft(draft.copy(showAltitude = !draft.showAltitude)) },
                    onRowClick = { updateDraft(draft.copy(showAltitude = !draft.showAltitude)) }
                )
                CustomizerCheckRow(
                    title = "Accuracy",
                    checked = draft.showAccuracy,
                    valueText = detected.accuracyText,
                    hasArrow = true,
                    onToggle = { updateDraft(draft.copy(showAccuracy = !draft.showAccuracy)) },
                    onRowClick = { updateDraft(draft.copy(showAccuracy = !draft.showAccuracy)) }
                )
                CustomizerCheckRow(
                    title = "Sound Level",
                    checked = draft.showSoundLevel,
                    valueText = "- dB",
                    hasArrow = false,
                    onToggle = { updateDraft(draft.copy(showSoundLevel = !draft.showSoundLevel)) },
                    onRowClick = { updateDraft(draft.copy(showSoundLevel = !draft.showSoundLevel)) }
                )
                CustomizerCheckRow(
                    title = "Orientation Label",
                    checked = draft.showOrientationLabel,
                    valueText = tr(sensors.orientationLabel),
                    hasArrow = false,
                    onToggle = { updateDraft(draft.copy(showOrientationLabel = !draft.showOrientationLabel)) },
                    onRowClick = { updateDraft(draft.copy(showOrientationLabel = !draft.showOrientationLabel)) }
                )
                CustomizerCheckRow(
                    title = "AQI",
                    checked = draft.showAqi,
                    valueText = "-",
                    hasArrow = false,
                    onToggle = { updateDraft(draft.copy(showAqi = !draft.showAqi)) },
                    onRowClick = { updateDraft(draft.copy(showAqi = !draft.showAqi)) }
                )
                CustomizerCheckRow(
                    title = "Azimuth/Bearing",
                    checked = draft.showAzimuthBearing,
                    valueText = String.format(Locale.US, "%.2f°", sensors.azimuthDegrees),
                    hasArrow = false,
                    onToggle = { updateDraft(draft.copy(showAzimuthBearing = !draft.showAzimuthBearing)) },
                    onRowClick = { updateDraft(draft.copy(showAzimuthBearing = !draft.showAzimuthBearing)) }
                )

                // Stamp Settings Yellow Header (Screenshots F & G)
                Text(
                    text = tr("Stamp Settings"),
                    color = Color(0xFFF5B400),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                )

                StampSettingRow("Font Style", draft.fontStyle.label) { activePickerDialog = "font_style" }
                StampSettingRow("Stamp Color", draft.stampColorMode) { activePickerDialog = "stamp_color" }
                StampSettingRow("Stamp Size", draft.stampSize.label) { activePickerDialog = "stamp_size" }
                StampSettingRow("Stamp Position", draft.stampPosition.label) { activePickerDialog = "stamp_pos" }
                StampSettingRow("Compass Position", draft.compassPosition.label) { activePickerDialog = "compass_pos" }
                StampSettingRow("Map Scale", "${draft.mapScalePercent}%") { activePickerDialog = "map_scale" }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // Picker & Input Dialogs for Customizer Rows
    when (activePickerDialog) {
        "map_type" -> OptionPickerDialog(
            icon = AppIcon.MapType,
            title = "Map Type",
            options = MapStyleType.entries.map { it.label },
            selected = draft.mapType.label,
            onSelect = { label ->
                val chosen = MapStyleType.entries.first { it.label == label }
                updateDraft(draft.copy(mapType = chosen))
                activePickerDialog = null
            },
            onDismiss = { activePickerDialog = null }
        )
        "coord_format" -> OptionPickerDialog(
            icon = AppIcon.Coordinates,
            title = "Lat/Long Format",
            options = CoordinateFormat.entries.map { it.label },
            selected = draft.coordinateFormat.label,
            onSelect = { label ->
                val chosen = CoordinateFormat.entries.first { it.label == label }
                updateDraft(draft.copy(coordinateFormat = chosen))
                activePickerDialog = null
            },
            onDismiss = { activePickerDialog = null }
        )
        "date_format" -> OptionPickerDialog(
            icon = AppIcon.DateTime,
            title = "Date & Time Format",
            options = DateTimePatterns + CUSTOM_DATE_FORMAT,
            selected = if (draft.dateTimePattern in DateTimePatterns) draft.dateTimePattern else CUSTOM_DATE_FORMAT,
            onSelect = { choice ->
                if (choice == CUSTOM_DATE_FORMAT) {
                    activePickerDialog = "custom_date_format"
                } else {
                    updateDraft(draft.copy(dateTimePattern = choice))
                    activePickerDialog = null
                }
            },
            onDismiss = { activePickerDialog = null }
        )
        "custom_date_format" -> CustomDateFormatDialog(
            initialPattern = draft.dateTimePattern,
            onDismiss = { activePickerDialog = null },
            onConfirm = { pattern ->
                updateDraft(draft.copy(dateTimePattern = pattern, showDateTime = true))
                activePickerDialog = null
            }
        )
        "company_name" -> SingleTextInputDialog(
            icon = AppIcon.Company,
            title = "Company Name",
            initialValue = settings.companyName,
            onDismiss = { activePickerDialog = null },
            onConfirm = { newVal ->
                scope.launch { container.preferences.updateCameraSettings { it.copy(companyName = newVal) } }
                updateDraft(draft.copy(showCompanyName = true))
                activePickerDialog = null
            }
        )
        "project_name" -> SingleTextInputDialog(
            icon = AppIcon.Project,
            title = "Project Name",
            initialValue = settings.projectName,
            onDismiss = { activePickerDialog = null },
            onConfirm = { newVal ->
                scope.launch { container.preferences.updateCameraSettings { it.copy(projectName = newVal) } }
                updateDraft(draft.copy(showProjectName = true))
                activePickerDialog = null
            }
        )
        "site_notes" -> SingleTextInputDialog(
            icon = AppIcon.Note,
            title = "Site Notes",
            initialValue = settings.siteNotes,
            singleLine = false,
            onDismiss = { activePickerDialog = null },
            onConfirm = { newVal ->
                scope.launch { container.preferences.updateCameraSettings { it.copy(siteNotes = newVal) } }
                updateDraft(draft.copy(showSiteNotes = true))
                activePickerDialog = null
            }
        )
        "font_style" -> OptionPickerDialog(
            icon = AppIcon.FontStyle,
            title = "Font Style",
            options = StampFontStyle.entries.map { it.label },
            selected = draft.fontStyle.label,
            onSelect = { label ->
                updateDraft(draft.copy(fontStyle = StampFontStyle.entries.first { it.label == label }))
                activePickerDialog = null
            },
            onDismiss = { activePickerDialog = null }
        )
        "stamp_color" -> {
            var opacity by remember(draft) { mutableFloatStateOf(draft.overlayOpacity) }
            AppPopup(
                icon = AppIcon.Opacity,
                title = tr("Stamp Background Opacity"),
                onDismiss = { activePickerDialog = null },
                primaryText = tr("Apply"),
                onPrimary = {
                    updateDraft(draft.copy(overlayOpacity = opacity))
                    activePickerDialog = null
                }
            ) {
                PopupSlider(AppIcon.Opacity, opacity, { opacity = it }, 0.35f..0.95f, "${(opacity * 100).toInt()}%")
            }
        }
        "stamp_size" -> OptionPickerDialog(
            icon = AppIcon.Size,
            title = "Stamp Size",
            options = StampSizeOption.entries.map { it.label },
            selected = draft.stampSize.label,
            onSelect = { label ->
                updateDraft(draft.copy(stampSize = StampSizeOption.entries.first { it.label == label }))
                activePickerDialog = null
            },
            onDismiss = { activePickerDialog = null }
        )
        "stamp_pos" -> OptionPickerDialog(
            icon = AppIcon.Position,
            title = "Stamp Position",
            options = StampPositionOption.entries.map { it.label },
            selected = draft.stampPosition.label,
            onSelect = { label ->
                updateDraft(draft.copy(stampPosition = StampPositionOption.entries.first { it.label == label }))
                activePickerDialog = null
            },
            onDismiss = { activePickerDialog = null }
        )
        "compass_pos" -> OptionPickerDialog(
            icon = AppIcon.Compass,
            title = "Compass Position",
            options = CompassPositionOption.entries.map { it.label },
            selected = draft.compassPosition.label,
            onSelect = { label ->
                updateDraft(draft.copy(compassPosition = CompassPositionOption.entries.first { it.label == label }))
                activePickerDialog = null
            },
            onDismiss = { activePickerDialog = null }
        )
        "map_scale" -> {
            var scaleVal by remember(draft) { mutableFloatStateOf(draft.mapScalePercent.toFloat()) }
            AppPopup(
                icon = AppIcon.MapScale,
                title = tr("Map Scale"),
                onDismiss = { activePickerDialog = null },
                primaryText = tr("Apply"),
                onPrimary = {
                    updateDraft(draft.copy(mapScalePercent = scaleVal.toInt()))
                    activePickerDialog = null
                }
            ) {
                PopupSlider(AppIcon.MapScale, scaleVal, { scaleVal = it }, 50f..120f, "${scaleVal.toInt()}%")
            }
        }
        "note" -> SingleTextInputDialog(
            icon = AppIcon.Label,
            title = "Note/Hashtag",
            initialValue = settings.customNote,
            onDismiss = { activePickerDialog = null },
            onConfirm = { newVal ->
                scope.launch { container.preferences.updateCameraSettings { it.copy(customNote = newVal) } }
                updateDraft(draft.copy(showNote = true))
                activePickerDialog = null
            }
        )
        "person_name" -> SingleTextInputDialog(
            icon = AppIcon.Person,
            title = "Person Name",
            initialValue = draft.personName,
            onDismiss = { activePickerDialog = null },
            onConfirm = { newVal ->
                updateDraft(draft.copy(personName = newVal, showPersonName = true))
                activePickerDialog = null
            }
        )
        "contact_number" -> SingleTextInputDialog(
            icon = AppIcon.Phone,
            title = "Contact Number",
            keyboardType = KeyboardType.Phone,
            initialValue = draft.contactNumber,
            onDismiss = { activePickerDialog = null },
            onConfirm = { newVal ->
                updateDraft(draft.copy(contactNumber = newVal, showContactNumber = true))
                activePickerDialog = null
            }
        )
        "numbering" -> SingleTextInputDialog(
            icon = AppIcon.Numbering,
            title = "Sequence Number",
            keyboardType = KeyboardType.Number,
            initialValue = draft.sequenceNumber.toString(),
            onDismiss = { activePickerDialog = null },
            onConfirm = { newVal ->
                val num = newVal.toIntOrNull()?.coerceAtLeast(1) ?: 1
                updateDraft(draft.copy(sequenceNumber = num, showNumbering = true))
                activePickerDialog = null
            }
        )
    }
}

@Composable
private fun CustomizerCheckRow(
    title: String,
    checked: Boolean,
    valueText: String,
    hasArrow: Boolean,
    onToggle: () -> Unit,
    onRowClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onRowClick)
                .padding(horizontal = 16.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clickable(onClick = onToggle),
                contentAlignment = Alignment.Center
            ) {
                if (checked) {
                    SelectedYellowCheckBadge()
                } else {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .border(1.4.dp, Color(0xFFD1D5DB), CircleShape)
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Text(
                text = tr(title),
                color = BrandNavy,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            if (valueText.isNotBlank()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = tr(valueText),
                    color = TextSecondary,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 170.dp)
                )
            }
            if (hasArrow) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = AppIcons.ChevronDown,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp).rotate(-90f)
                )
            }
        }
        HorizontalDivider(color = DividerLight, thickness = 0.7.dp)
    }
}

@Composable
private fun CustomizerLogoRow(
    checked: Boolean,
    logoUri: String?,
    onToggle: () -> Unit,
    onPickLogo: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onPickLogo)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clickable(onClick = onToggle),
                contentAlignment = Alignment.Center
            ) {
                if (checked) {
                    SelectedYellowCheckBadge()
                } else {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .border(1.4.dp, Color(0xFFD1D5DB), CircleShape)
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Text(tr("Logo"), color = BrandNavy, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            if (logoUri != null) {
                AsyncImage(
                    model = logoUri,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(28.dp)
                )
            } else {
                GpsAppLogoBadge(size = 28.dp)
            }
        }
        HorizontalDivider(color = DividerLight, thickness = 0.7.dp)
    }
}

@Composable
private fun StampSettingRow(
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(tr(title), color = BrandNavy, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(tr(value), color = TextSecondary, fontSize = 14.5.sp)
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = AppIcons.ChevronDown,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(16.dp).rotate(-90f)
            )
        }
        HorizontalDivider(color = DividerLight, thickness = 0.7.dp)
    }
}

@Composable
private fun CustomDateFormatDialog(
    initialPattern: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var pattern by remember(initialPattern) { mutableStateOf(initialPattern) }
    val preview = remember(pattern) {
        pattern.trim().takeIf { it.isNotEmpty() }?.let { text ->
            runCatching { SimpleDateFormat(text, Locale.getDefault()).format(Date()) }.getOrNull()
        }
    }
    AppPopup(
        icon = AppIcon.DateTime,
        title = tr("Custom format"),
        onDismiss = onDismiss,
        primaryText = tr("Save"),
        onPrimary = { onConfirm(pattern.trim()) },
        primaryEnabled = preview != null
    ) {
        PopupTextField(AppIcon.DateTime, pattern, { pattern = it }, isError = preview == null)
        Text(
            text = preview ?: tr("This format is not valid"),
            color = if (preview == null) DestructiveRed else PopupAccentText,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text("dd MM yyyy  •  EEE  •  hh:mm a  •  HH:mm:ss", color = TextSecondary, fontSize = 12.5.sp)
    }
}

@Composable
private fun SingleTextInputDialog(
    icon: AppIcon,
    title: String,
    initialValue: String,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var value by remember(initialValue) { mutableStateOf(initialValue) }
    AppPopup(
        icon = icon,
        title = tr(title),
        onDismiss = onDismiss,
        primaryText = tr("Save"),
        onPrimary = { onConfirm(value.trim()) }
    ) {
        PopupTextField(icon, value, { value = it }, singleLine = singleLine, keyboardType = keyboardType)
    }
}
