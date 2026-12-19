package com.example.gpsmapcamera.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import android.content.Context
import android.net.Uri
import com.example.gpsmapcamera.ui.components.SettingsIcons
import com.example.gpsmapcamera.ui.theme.isDarkPalette
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.gpsmapcamera.AppContainer
import com.example.gpsmapcamera.BuildConfig
import com.example.gpsmapcamera.data.media.FileNameGenerator
import com.example.gpsmapcamera.data.model.AppThemeMode
import com.example.gpsmapcamera.data.model.CameraSettingsState
import com.example.gpsmapcamera.data.model.CoordinateFormat
import com.example.gpsmapcamera.data.model.FileNameComponentType
import com.example.gpsmapcamera.data.model.FileNameConfig
import com.example.gpsmapcamera.data.model.ScreenTapAction
import com.example.gpsmapcamera.data.model.StampOrientationOption
import com.example.gpsmapcamera.data.model.VolumeButtonAction
import com.example.gpsmapcamera.ui.components.AppIcon
import com.example.gpsmapcamera.ui.components.AppIcons
import com.example.gpsmapcamera.ui.components.AppPopup
import com.example.gpsmapcamera.ui.components.OptionPickerDialog
import com.example.gpsmapcamera.ui.components.PopupPoints
import com.example.gpsmapcamera.ui.components.PopupTextField
import com.example.gpsmapcamera.ui.localization.appStrings
import com.example.gpsmapcamera.ui.localization.findLanguageOption
import com.example.gpsmapcamera.ui.localization.LocalUiLanguage
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.localization.translateUi
import com.example.gpsmapcamera.ui.theme.BadgeRed
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.BrandYellow
import com.example.gpsmapcamera.ui.theme.DividerLight
import com.example.gpsmapcamera.ui.theme.OnBrandYellow
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import com.example.gpsmapcamera.ui.theme.SurfaceSubtle
import com.example.gpsmapcamera.ui.theme.TextSecondary
import kotlinx.coroutines.launch

/** The pages that open from Settings, instead of popups, like the reference app. */
private enum class SettingsPage {
    THEME, PHOTO_QUALITY, VIDEO_QUALITY, VOLUME_ACTION, TAP_ACTION, STAMP_ORIENTATION, EMAIL_PHOTO,
    HOW_TO_USE, FAQ, TUTORIALS, PRIVACY
}

@Composable
fun SettingsScreen(
    container: AppContainer,
    onBackClick: () -> Unit,
    onNavigateToTemplate: () -> Unit,
    onNavigateToEditAddress: () -> Unit,
    onNavigateToFileName: () -> Unit,
    onNavigateToLanguage: () -> Unit,
    onNavigateToPermissions: () -> Unit,
    onOpenPhotoReport: () -> Unit
) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    val scope = rememberCoroutineScope()

    val settings by container.preferences.cameraSettings.collectAsState(initial = CameraSettingsState())
    val languageCode by container.preferences.languageCode.collectAsState(initial = "en")
    var page by rememberSaveable { mutableStateOf<SettingsPage?>(null) }
    val listScroll = rememberScrollState()

    fun update(transform: (CameraSettingsState) -> CameraSettingsState) {
        scope.launch { container.preferences.updateCameraSettings(transform) }
    }

    BackHandler(enabled = page != null) { page = null }

    when (page) {
        SettingsPage.THEME -> SettingsChoicePage(
            title = "App Theme",
            options = listOf(AppThemeMode.SYSTEM, AppThemeMode.LIGHT, AppThemeMode.DARK).map { it.label },
            selected = settings.appThemeMode.label,
            onSelect = { label -> update { it.copy(appThemeMode = AppThemeMode.entries.first { m -> m.label == label }) } },
            onBack = { page = null }
        )
        SettingsPage.PHOTO_QUALITY -> SettingsChoicePage(
            title = "Photo Quality",
            options = listOf("High", "Balanced", "Compact"),
            selected = settings.photoResolutionLabel,
            onSelect = { label -> update { it.copy(photoResolutionLabel = label) } },
            onBack = { page = null }
        )
        SettingsPage.VIDEO_QUALITY -> SettingsChoicePage(
            title = "Video Quality",
            options = listOf("FHD", "HD", "SD"),
            selected = settings.videoQualityLabel,
            onSelect = { label -> update { it.copy(videoQualityLabel = label) } },
            onBack = { page = null }
        )
        SettingsPage.VOLUME_ACTION -> SettingsChoicePage(
            title = "Volume Button Action",
            options = VolumeButtonAction.entries.map { it.label },
            selected = settings.volumeButtonAction.label,
            onSelect = { label -> update { it.copy(volumeButtonAction = VolumeButtonAction.entries.first { a -> a.label == label }) } },
            onBack = { page = null }
        )
        SettingsPage.TAP_ACTION -> SettingsChoicePage(
            title = "Screen Tap Action",
            options = ScreenTapAction.entries.map { it.label },
            selected = settings.screenTapAction.label,
            onSelect = { label -> update { it.copy(screenTapAction = ScreenTapAction.entries.first { a -> a.label == label }) } },
            onBack = { page = null }
        )
        SettingsPage.STAMP_ORIENTATION -> SettingsChoicePage(
            title = "Stamp Orientation",
            options = StampOrientationOption.entries.map { it.label },
            selected = settings.stampOrientation.label,
            onSelect = { label -> update { it.copy(stampOrientation = StampOrientationOption.entries.first { o -> o.label == label }) } },
            onBack = { page = null }
        )
        SettingsPage.EMAIL_PHOTO -> SettingsChoicePage(
            title = "Email Photo",
            options = listOf("Off", "Prompt After Capture"),
            selected = settings.emailPhotoDefault,
            onSelect = { option -> update { it.copy(emailPhotoDefault = option) } },
            onBack = { page = null }
        )
        SettingsPage.HOW_TO_USE -> SettingsTextPage(
            title = "How to Use",
            blocks = listOf(
                "1" to tr("Grant Camera & Location access."),
                "2" to tr("Wait until the badge at the top left turns green and shows the GPS accuracy. The stamp then shows your address, coordinates, date and time."),
                "3" to tr("Choose a Template.") + " " + tr("Tap Template at the bottom, tap a template, then tap its Edit button to choose what the stamp shows."),
                "4" to tr("To stamp a different address, tap Edit Address, tap +, move the map to the place, give it a name and save it. Select a saved address to use it, or select Detected address to use your GPS again."),
                "5" to tr("Tap the Shutter to save stamped photos with EXIF coordinates, or switch to Video / Reports."),
                "6" to tr("Double-tap the camera picture to switch between the rear and the selfie camera. The icon at the top left opens ratio, grid, timer, focus and other camera options."),
                "7" to tr("Tap Preview to see your photos and videos, and to share, rename, copy, move, print or delete them."),
                "8" to tr("Use Storage to choose the folder for new photos, and File Name to choose how they are named.")
            ),
            onBack = { page = null }
        )
        SettingsPage.FAQ -> SettingsTextPage(
            title = "FAQ",
            blocks = listOf(
                tr("How do I change the stamped address?") to tr("Tap Address Edit on the camera screen to pick or add a custom location."),
                tr("Why does the stamp say \"Waiting for GPS\"?") to tr("Turn on location and give the phone a few seconds to find you; near a window or outdoors it is faster. The badge at the top left shows how exact the position is."),
                tr("Where are photos saved?") to tr("In the phone's DCIM folder, inside the GPS Map Camera folder and the folder chosen under Storage. They also appear in Preview and in your gallery app."),
                tr("Can I keep a copy without the stamp?") to tr("Yes. Turn on Auto Save Original Photos in Settings; every photo is then also saved without the stamp."),
                tr("How do I change what the stamp shows?") to tr("Open Template, tap the template you want, then tap Edit. You can turn the map, address, coordinates, date, notes and more on or off."),
                tr("How do I switch to the selfie camera?") to tr("Tap the flip icon at the top, or double-tap the camera picture."),
                tr("How do I make a PDF report?") to tr("Open the REPORTS tab on the camera screen, or Settings > Photo Report. Choose the photos, enter a title and tap Generate & Share PDF Report."),
                tr("How do I change the file names of new photos?") to tr("Tap File Name on the camera screen and choose the parts of the name, such as date and time, a number or your own text."),
                tr("Why does the app need the internet?") to tr("The address and the map on the stamp are looked up online. Without a connection the app shows a notice until you are back online.")
            ),
            onBack = { page = null }
        )
        SettingsPage.TUTORIALS -> SettingsTextPage(
            title = "Video Tutorials",
            blocks = listOf(
                "" to tr("Use the top-left camera toolbar icon for Aspect Ratio, Grid, Timer, Focus, Mirror, Sound, Camera Level, and Video with Voice controls.")
            ),
            onBack = { page = null }
        )
        SettingsPage.PRIVACY -> SettingsTextPage(
            title = "Privacy Policy",
            blocks = listOf(
                "" to tr("Camera, Microphone, and GPS location data are processed locally on your device solely to capture stamped photos/videos and save EXIF coordinates.")
            ),
            onBack = { page = null }
        )
        null -> SettingsPageScaffold(title = appStrings().settingsTitle, onBack = onBackClick, scroll = listScroll) {
            SettingsSection("GENERAL")
            SettingsRow(SettingsIcons.Language, "Language", value = findLanguageOption(languageCode).nativeName, onClick = onNavigateToLanguage)
            SettingsRow(SettingsIcons.Theme, "App Theme", value = settings.appThemeMode.label) { page = SettingsPage.THEME }

            SettingsSection("CAMERA")
            SettingsRow(SettingsIcons.PhotoQuality, "Photo Quality", value = settings.photoResolutionLabel) { page = SettingsPage.PHOTO_QUALITY }
            SettingsRow(SettingsIcons.VideoQuality, "Video Quality", value = settings.videoQualityLabel) { page = SettingsPage.VIDEO_QUALITY }
            SettingsRow(SettingsIcons.Volume, "Volume Button Action", value = settings.volumeButtonAction.label) { page = SettingsPage.VOLUME_ACTION }
            SettingsRow(SettingsIcons.TapAction, "Screen Tap Action", value = settings.screenTapAction.label) { page = SettingsPage.TAP_ACTION }
            SettingsSwitchRow(SettingsIcons.QrScan, "QR Code Detection", checked = settings.qrCodeDetectionEnabled) { v ->
                update { it.copy(qrCodeDetectionEnabled = v) }
            }

            SettingsSection("STAMP")
            SettingsSwitchRow(SettingsIcons.Map, "Show GPS Stamp", checked = settings.showStampOverlay) { v ->
                update { it.copy(showStampOverlay = v) }
            }
            SettingsRow(SettingsIcons.Orientation, "Stamp Orientation", badge = "New", value = settings.stampOrientation.label) {
                page = SettingsPage.STAMP_ORIENTATION
            }
            SettingsSwitchRow(SettingsIcons.Place, "Show App Logo", subtitle = "GPS Map Camera branding on stamp", checked = settings.showAppLogoOnStamp) { v ->
                update { it.copy(showAppLogoOnStamp = v) }
            }
            SettingsSwitchRow(SettingsIcons.Camera, "Show Camera Indicator", subtitle = "Front/rear camera icon on stamp", checked = settings.showCameraIndicatorOnStamp) { v ->
                update { it.copy(showCameraIndicatorOnStamp = v) }
            }

            SettingsSection("STORAGE")
            SettingsSwitchRow(SettingsIcons.SaveOriginal, "Auto Save Original Photos", subtitle = "Save two photos - stamped and original", checked = settings.saveOriginalCopy) { v ->
                update { it.copy(saveOriginalCopy = v) }
            }
            SettingsSwitchRow(SettingsIcons.SdCard, "Save to SD Card", checked = settings.saveToSdCard) { v ->
                if (v && !container.mediaStorage.hasSdCard()) {
                    Toast.makeText(context, translateUi(language, "No SD card found"), Toast.LENGTH_SHORT).show()
                } else {
                    update { it.copy(saveToSdCard = v) }
                }
            }

            SettingsSection("REPORT AFTER CAPTURE")
            SettingsRow(SettingsIcons.Email, "Email Photo", subtitle = "Open email with photo attached after capture", value = settings.emailPhotoDefault) {
                page = SettingsPage.EMAIL_PHOTO
            }
            SettingsRow(SettingsIcons.Pdf, "Photo Report", subtitle = "Generate PDF from stamped photos", onClick = onOpenPhotoReport)
            SettingsSwitchRow(SettingsIcons.SharePhoto, "Share Photo", subtitle = "Open share options after each capture", checked = settings.quickShareAfterCapture) { v ->
                update { it.copy(quickShareAfterCapture = v) }
            }
            SettingsSwitchRow(SettingsIcons.Reports, "Reports", subtitle = "Show reports option on camera", checked = settings.showReportsTab) { v ->
                update { it.copy(showReportsTab = v) }
            }

            SettingsSection("HELP & SUPPORT")
            SettingsRow(SettingsIcons.HowTo, "How to Use") { page = SettingsPage.HOW_TO_USE }
            SettingsRow(SettingsIcons.Faq, "FAQ") { page = SettingsPage.FAQ }
            SettingsRow(SettingsIcons.Tutorials, "Video Tutorials") { page = SettingsPage.TUTORIALS }

            SettingsSection("ABOUT")
            SettingsRow(SettingsIcons.Rate, "Rate App") { openStorePage(context) }
            SettingsRow(SettingsIcons.ShareApp, "Share App") {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Capture GPS-stamped proof photos with GPS Map Camera!\nhttps://play.google.com/store/apps/details?id=${context.packageName}"
                    )
                }
                runCatching { context.startActivity(Intent.createChooser(shareIntent, translateUi(language, "Share App"))) }
            }
            SettingsRow(SettingsIcons.Privacy, "Privacy Policy") { page = SettingsPage.PRIVACY }
            SettingsRow(SettingsIcons.AppVersion, "App Version", value = BuildConfig.VERSION_NAME, chevron = false, onClick = null)

            SettingsSection("CUSTOMIZATION")
            SettingsRow(SettingsIcons.FileName, "File Name", onClick = onNavigateToFileName)
            SettingsRow(SettingsIcons.Template, "Template", onClick = onNavigateToTemplate)
            SettingsRow(SettingsIcons.Place, "Edit Address", onClick = onNavigateToEditAddress)
            SettingsRow(SettingsIcons.Permissions, "App Permissions", onClick = onNavigateToPermissions)
            Spacer(Modifier.height(24.dp))
        }
    }
}

/** Play Store page of this app, for "Rate App". */
private fun openStorePage(context: Context) {
    val pkg = context.packageName
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        .recoverCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$pkg"))) }
}

private val SettingsInk = Color(0xFF1B2140)
private val SettingsInkSoft: Color get() = if (isDarkPalette) Color(0xFFA9B3C6) else Color(0xFF5E6472)
private val SettingsInk2: Color get() = if (isDarkPalette) Color(0xFFE8ECF5) else SettingsInk

/** Back arrow, title and a soft line under it, then the page's content. */
@Composable
private fun SettingsPageScaffold(
    title: String,
    onBack: () -> Unit,
    scroll: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(SurfaceLight).safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(AppIcons.BackArrow, contentDescription = tr("Back"), tint = SettingsInk2)
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = tr(title),
                    color = SettingsInk2,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            HorizontalDivider(color = DividerLight, thickness = 1.dp)
            Column(modifier = Modifier.weight(1f).verticalScroll(scroll), content = content)
        }
    }
}

@Composable
private fun SettingsSection(title: String) {
    Text(
        text = tr(title),
        color = SettingsInk2,
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.3.sp,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 4.dp)
    )
}

@Composable
private fun SettingsRowFrame(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    badge: String?,
    onClick: (() -> Unit)?,
    trailing: @Composable () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = SettingsInk2, modifier = Modifier.size(25.dp))
            Spacer(Modifier.width(22.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = tr(title),
                        color = SettingsInk2,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (badge != null) {
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = tr(badge),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(BadgeRed)
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
                if (subtitle != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(tr(subtitle), color = SettingsInkSoft, fontSize = 13.5.sp, lineHeight = 18.sp)
                }
            }
            trailing()
        }
        HorizontalDivider(color = DividerLight, thickness = 1.dp)
    }
}

/** Row that opens a page; [value] is the current choice shown small on the right. */
@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    badge: String? = null,
    value: String = "",
    chevron: Boolean = true,
    onClick: (() -> Unit)?
) {
    SettingsRowFrame(icon, title, subtitle, badge, onClick) {
        if (value.isNotBlank()) {
            Spacer(Modifier.width(8.dp))
            Text(tr(value), color = SettingsInkSoft, fontSize = 12.5.sp, maxLines = 1)
        }
        if (chevron) {
            Spacer(Modifier.width(6.dp))
            Icon(
                AppIcons.ChevronDown,
                contentDescription = null,
                tint = SettingsInk2,
                modifier = Modifier.size(15.dp).rotate(-90f)
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    SettingsRowFrame(icon, title, subtitle, badge = null, onClick = { onCheckedChange(!checked) }) {
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = BrandYellow,
                checkedBorderColor = BrandYellow,
                uncheckedThumbColor = Color(0xFFE9ECF2),
                uncheckedTrackColor = Color(0xFF555B69),
                uncheckedBorderColor = Color(0xFF555B69)
            )
        )
    }
}

/** A choice as its own page: one row per option, the current one ticked in yellow. */
@Composable
private fun SettingsChoicePage(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    onBack: () -> Unit
) {
    SettingsPageScaffold(title = title, onBack = onBack) {
        Spacer(Modifier.height(8.dp))
        options.forEach { option ->
            val isSelected = option == selected
            Column(
                Modifier
                    .fillMaxWidth()
                    .selectable(selected = isSelected, role = Role.RadioButton) { onSelect(option) }
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(62.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(option),
                        color = SettingsInk2,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) BrandYellow else Color.Transparent)
                            .border(1.6.dp, if (isSelected) BrandYellow else Color(0xFFB9BEC8), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) Icon(AppIcons.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
                HorizontalDivider(color = DividerLight, thickness = 1.dp)
            }
        }
    }
}

/** Help text as a page: each block is a heading (or step number) with its text. */
@Composable
private fun SettingsTextPage(title: String, blocks: List<Pair<String, String>>, onBack: () -> Unit) {
    SettingsPageScaffold(title = title, onBack = onBack) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            blocks.forEach { (heading, body) ->
                val isStep = heading.isNotEmpty() && heading.all { it.isDigit() }
                if (isStep) {
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier.size(28.dp).clip(CircleShape).background(BrandYellow),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(heading, color = OnBrandYellow, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(14.dp))
                        Text(body, color = SettingsInk2, fontSize = 16.sp, lineHeight = 23.sp, modifier = Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (heading.isNotEmpty()) {
                            Text(heading, color = SettingsInk2, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Text(body, color = SettingsInkSoft, fontSize = 15.5.sp, lineHeight = 23.sp)
                    }
                }
            }
        }
    }
}

/**
 * File Name Customizer screen matching Screenshot I verbatim.
 */
@Composable
fun FileNameScreen(
    container: AppContainer,
    onBackClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val strings = appStrings()
    val density = LocalDensity.current

    val savedConfig by container.preferences.fileNameConfig.collectAsState(initial = FileNameConfig())
    val detected by container.locationAndSensors.detectedLocation.collectAsState()
    val cameraSettings by container.preferences.cameraSettings.collectAsState(initial = CameraSettingsState())
    var draft by remember(savedConfig) { mutableStateOf(savedConfig) }
    var editingType by remember { mutableStateOf<FileNameComponentType?>(null) }
    var showDragHint by remember { mutableStateOf(true) }

    var draggingIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var rowHeightPx by remember { mutableFloatStateOf(with(density) { 56.dp.toPx() }) }

    fun saveDraft(next: FileNameConfig) {
        draft = next
        scope.launch { container.preferences.saveFileNameConfig(next) }
    }

    val previewName = remember(draft, detected, cameraSettings.customNote) {
        "${FileNameGenerator.buildBaseName(draft, detected, cameraSettings.customNote)}.jpg"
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
                    text = strings.fileNameTitle,
                    color = BrandNavy,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            HorizontalDivider(color = DividerLight)

            // Top File Name Switch Card matching Reference Screenshot 2
            androidx.compose.material3.Surface(
                color = SurfaceSubtle,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DividerLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp)
                    .clickable { saveDraft(draft.copy(enabled = !draft.enabled)) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.fileNameTitle,
                        color = BrandNavy,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = draft.enabled,
                        onCheckedChange = { saveDraft(draft.copy(enabled = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = BrandYellow,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFF9CA3AF),
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            // Live Filename Preview Box matching Reference Screenshot 2
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(92.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                contentAlignment = Alignment.TopStart
            ) {
                Text(
                    text = previewName,
                    color = if (draft.enabled) BrandNavy else TextSecondary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (showDragHint && draft.enabled) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 4.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(BrandNavy)
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "⇅ " + tr("To Change order Drag list up/down"),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "✕",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { showDragHint = false }
                                .padding(horizontal = 4.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState(), enabled = draggingIndex == null)
                    .alpha(if (draft.enabled) 1f else 0.48f)
            ) {
                draft.components.forEachIndexed { index, item ->
                    val isDragging = draggingIndex == index
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(if (isDragging) 1f else 0f)
                            .graphicsLayer {
                                translationY = if (isDragging) dragOffsetY else 0f
                            }
                            .background(if (isDragging) SurfaceSubtle else SurfaceLight)
                            .onGloballyPositioned { coords ->
                                if (coords.size.height > 0) rowHeightPx = coords.size.height.toFloat()
                            }
                            .clickable(enabled = draft.enabled) {
                                val updated = draft.components.toMutableList()
                                updated[index] = item.copy(enabled = !item.enabled)
                                saveDraft(draft.copy(components = updated))
                            }
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (item.enabled) {
                            SelectedYellowCheckBadge()
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .border(1.4.dp, Color(0xFFD1D5DB), CircleShape)
                            )
                        }
                        Spacer(Modifier.width(18.dp))
                        Text(
                            text = tr(item.type.label),
                            color = BrandNavy,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        if (item.type.hasSubSetting) {
                            IconButton(
                                onClick = { if (draft.enabled) editingType = item.type },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = AppIcons.ChevronDown,
                                    contentDescription = "Configure ${item.type.label}",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                        }
                        // 3-line reorder handle: supports both vertical drag-and-drop and tap to move
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .pointerInput(draft.enabled, item.type) {
                                    if (!draft.enabled) return@pointerInput
                                    detectVerticalDragGestures(
                                        onDragStart = {
                                            draggingIndex = draft.components.indexOfFirst { it.type == item.type }.takeIf { it >= 0 }
                                            dragOffsetY = 0f
                                            showDragHint = false
                                        },
                                        onVerticalDrag = { change, dragAmount ->
                                            change.consume()
                                            val cur = draggingIndex ?: return@detectVerticalDragGestures
                                            dragOffsetY += dragAmount
                                            val threshold = (rowHeightPx * 0.65f).coerceAtLeast(36f)
                                            if (dragOffsetY > threshold && cur < draft.components.lastIndex) {
                                                val updated = draft.components.toMutableList()
                                                val moved = updated.removeAt(cur)
                                                updated.add(cur + 1, moved)
                                                draft = draft.copy(components = updated)
                                                draggingIndex = cur + 1
                                                dragOffsetY -= rowHeightPx
                                            } else if (dragOffsetY < -threshold && cur > 0) {
                                                val updated = draft.components.toMutableList()
                                                val moved = updated.removeAt(cur)
                                                updated.add(cur - 1, moved)
                                                draft = draft.copy(components = updated)
                                                draggingIndex = cur - 1
                                                dragOffsetY += rowHeightPx
                                            }
                                        },
                                        onDragEnd = {
                                            draggingIndex = null
                                            dragOffsetY = 0f
                                            saveDraft(draft)
                                        },
                                        onDragCancel = {
                                            draggingIndex = null
                                            dragOffsetY = 0f
                                        }
                                    )
                                }
                                .clickable(enabled = draft.enabled) {
                                    val updated = draft.components.toMutableList()
                                    if (index > 0) {
                                        val moved = updated.removeAt(index)
                                        updated.add(index - 1, moved)
                                    } else if (updated.size > 1) {
                                        val moved = updated.removeAt(0)
                                        updated.add(moved)
                                    }
                                    saveDraft(draft.copy(components = updated))
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            DragLinesIcon(modifier = Modifier.size(18.dp))
                        }
                    }
                    HorizontalDivider(color = DividerLight, thickness = 0.7.dp)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // Sub-setting editors for Date format, Custom Names, Sequence Number, Lat/Long format
    when (editingType) {
        FileNameComponentType.DATE_TIME -> OptionPickerDialog(
            icon = AppIcon.DateTime,
            title = "Date and Time Format",
            options = listOf("yyyyMMdd_hhmma", "dd-MM-yyyy_hhmmssa", "yyyy-MM-dd_HHmmss", "ddMMyyyy_HHmm"),
            selected = draft.dateTimeFormat,
            onSelect = { fmt ->
                saveDraft(draft.copy(dateTimeFormat = fmt))
                editingType = null
            },
            onDismiss = { editingType = null }
        )
        FileNameComponentType.LAT_LONG -> OptionPickerDialog(
            icon = AppIcon.Coordinates,
            title = "Lat/Long Format",
            options = CoordinateFormat.entries.map { it.label },
            selected = draft.latLongFormat.label,
            onSelect = { label ->
                val fmt = CoordinateFormat.entries.first { it.label == label }
                saveDraft(draft.copy(latLongFormat = fmt))
                editingType = null
            },
            onDismiss = { editingType = null }
        )
        FileNameComponentType.SEQUENCE_NUMBER -> {
            var seqText by remember(draft) { mutableStateOf(draft.nextSequenceNumber.toString()) }
            AppPopup(
                icon = AppIcon.Numbering,
                title = tr("Next Sequence Number"),
                onDismiss = { editingType = null },
                primaryText = tr("Save"),
                onPrimary = {
                    val num = seqText.toIntOrNull()?.coerceAtLeast(1) ?: 1
                    saveDraft(draft.copy(nextSequenceNumber = num))
                    editingType = null
                }
            ) {
                PopupTextField(AppIcon.Numbering, seqText, { seqText = it }, keyboardType = KeyboardType.Number)
            }
        }
        FileNameComponentType.CUSTOM_NAME_1,
        FileNameComponentType.CUSTOM_NAME_2,
        FileNameComponentType.CUSTOM_NAME_3 -> {
            val currentVal = when (editingType) {
                FileNameComponentType.CUSTOM_NAME_1 -> draft.customName1
                FileNameComponentType.CUSTOM_NAME_2 -> draft.customName2
                else -> draft.customName3
            }
            var input by remember(editingType, currentVal) { mutableStateOf(currentVal) }
            AppPopup(
                icon = AppIcon.FileName,
                title = tr(editingType?.label ?: "Custom Name"),
                onDismiss = { editingType = null },
                primaryText = tr("Save"),
                onPrimary = {
                    val clean = input.trim()
                    val next = when (editingType) {
                        FileNameComponentType.CUSTOM_NAME_1 -> draft.copy(customName1 = clean)
                        FileNameComponentType.CUSTOM_NAME_2 -> draft.copy(customName2 = clean)
                        else -> draft.copy(customName3 = clean)
                    }
                    saveDraft(next)
                    editingType = null
                }
            ) {
                PopupTextField(AppIcon.FileName, input, { input = it })
            }
        }
        else -> if (editingType != null) {
            OptionPickerDialog(
                icon = AppIcon.Separator,
                title = "Separator",
                options = listOf("_", "-"),
                selected = draft.separator,
                onSelect = { sep ->
                    saveDraft(draft.copy(separator = sep))
                    editingType = null
                },
                onDismiss = { editingType = null }
            )
        }
    }
}

@Composable
private fun DragLinesIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val col = Color(0xFF334155)
        drawLine(col, Offset(0f, h * 0.22f), Offset(w, h * 0.22f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        drawLine(col, Offset(0f, h * 0.50f), Offset(w, h * 0.50f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        drawLine(col, Offset(0f, h * 0.78f), Offset(w, h * 0.78f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
    }
}
