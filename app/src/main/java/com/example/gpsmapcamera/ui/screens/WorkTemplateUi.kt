package com.example.gpsmapcamera.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.gpsmapcamera.AppContainer
import com.example.gpsmapcamera.data.model.CameraSettingsState
import com.example.gpsmapcamera.data.model.CapturedMediaItem
import com.example.gpsmapcamera.data.model.LocationData
import com.example.gpsmapcamera.data.model.PresetTemplates
import com.example.gpsmapcamera.data.model.SensorData
import com.example.gpsmapcamera.data.model.StampBranding
import com.example.gpsmapcamera.data.model.StampTemplateConfig
import com.example.gpsmapcamera.ui.components.localizedSavedPlace
import com.example.gpsmapcamera.ui.components.AppIcons
import com.example.gpsmapcamera.ui.components.LiveGpsStampOverlay
import com.example.gpsmapcamera.ui.components.PopupAccent
import com.example.gpsmapcamera.ui.components.PopupAccentText
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.DestructiveRed
import com.example.gpsmapcamera.ui.theme.DividerLight
import com.example.gpsmapcamera.ui.theme.OnBrandYellow
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import com.example.gpsmapcamera.ui.theme.TextSecondary

/*
 * Shared pieces of the Project Details screens of the three work templates (Construction Site
 * Progress, Site Inspection & Defect, Field Work & Job Completion). All popups and selection
 * fields use the app's yellow popup colour.
 */

internal val WtCardBlue = Color(0xFFE8F1FC)
internal val WtHeaderBlue = Color(0xFFDCEAFB)
internal val WtFieldBorder = Color(0xFFD5DCE6)
internal val WtFieldText = Color(0xFF1F2937)
internal val WtYellowSoft: Color get() = PopupAccent.copy(alpha = 0.16f)

/** Longest single-line text in these forms. */
internal const val WT_TEXT_MAX = 60

@Composable
internal fun WtTopBar(title: String, onBack: () -> Unit, action: (@Composable () -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(AppIcons.BackArrow, contentDescription = tr("Back"), tint = BrandNavy)
        }
        Text(
            text = title,
            color = BrandNavy,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        action?.invoke()
    }
    HorizontalDivider(color = DividerLight, thickness = 0.8.dp)
}

/** Light blue card with a big icon, the template name and what it is for. */
@Composable
internal fun WtTitleCard(icon: ImageVector, title: String, subtitle: String, background: Brush = SolidColor(WtCardBlue), dark: Boolean = false) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(background)
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (dark) Color.White.copy(alpha = 0.18f) else Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = if (dark) Color.White else BrandNavy, modifier = Modifier.size(38.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = if (dark) Color.White else BrandNavy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = if (dark) Color.White.copy(alpha = 0.9f) else TextSecondary, fontSize = 13.sp)
            }
        }
    }
}

/** White card, optionally with a light blue header line. */
@Composable
internal fun WtSectionCard(
    icon: ImageVector? = null,
    title: String? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        color = SurfaceLight,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, WtHeaderBlue),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            if (title != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().background(WtHeaderBlue).padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (icon != null) {
                        Icon(icon, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(title, color = BrandNavy, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    trailing?.invoke(this)
                }
            }
            content()
        }
    }
}

/** Field label; the red "*" of a required field is part of the text, so it always follows the last word. */
@Composable
internal fun WtLabel(label: String, required: Boolean, modifier: Modifier = Modifier) {
    Text(
        text = buildAnnotatedString {
            append(label)
            if (required) withStyle(SpanStyle(color = DestructiveRed, fontWeight = FontWeight.Bold)) { append("\u00A0*") }
        },
        color = WtFieldText,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 17.sp,
        modifier = modifier
    )
}

/**
 * Icon and label on the left, the field on the right. The label column grows with the screen; on
 * narrow screens or with large text the label goes above the field so neither gets squeezed.
 */
@Composable
internal fun WtSideRow(icon: ImageVector, label: String, required: Boolean = false, field: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val fontScale = LocalDensity.current.fontScale
        if (maxWidth / fontScale < WT_SIDE_BY_SIDE_MIN_WIDTH) {
            WtStackedRow(icon, label, required, field)
        } else {
            val labelWidth = (maxWidth * 0.36f).coerceIn(112.dp, 180.dp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                WtLabel(label, required, Modifier.width(labelWidth - 30.dp).padding(end = 6.dp))
                Box(Modifier.weight(1f)) { field() }
            }
        }
    }
}

/** Narrower than this (at normal text size), side-by-side rows put the label above the field. */
private val WT_SIDE_BY_SIDE_MIN_WIDTH = 330.dp

/** Icon and label on one line, the field below it. */
@Composable
internal fun WtStackedRow(icon: ImageVector, label: String, required: Boolean = false, field: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = BrandNavy, modifier = Modifier.padding(top = 2.dp).size(22.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            WtLabel(label, required)
            Spacer(Modifier.padding(top = 6.dp))
            field()
        }
    }
}

@Composable
internal fun WtTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    error: Boolean = false,
    singleLine: Boolean = true,
    minHeight: Dp = 0.dp,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        maxLines = if (singleLine) 1 else 6,
        textStyle = TextStyle(color = WtFieldText, fontSize = 15.sp),
        cursorBrush = SolidColor(BrandNavy),
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeight)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, if (error) DestructiveRed else WtFieldBorder, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 11.dp)
            ) {
                if (value.isEmpty()) Text(placeholder, color = TextSecondary.copy(alpha = 0.7f), fontSize = 15.sp, maxLines = if (singleLine) 1 else 3)
                inner()
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}

/** A selection field: yellow once something is chosen, red when a required choice is missing. */
@Composable
internal fun WtDropdownField(
    text: String,
    isPlaceholder: Boolean,
    onClick: () -> Unit,
    error: Boolean = false,
    textColor: Color? = null,
    leadingIcon: ImageVector? = null,
    leadingTint: Color = WtFieldText
) {
    val border = when {
        error -> DestructiveRed
        !isPlaceholder -> PopupAccent
        else -> WtFieldBorder
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, border, RoundedCornerShape(8.dp))
            .background(if (!isPlaceholder) WtYellowSoft else SurfaceLight)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null && !isPlaceholder) {
            Icon(leadingIcon, contentDescription = null, tint = leadingTint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            color = if (isPlaceholder) TextSecondary.copy(alpha = 0.7f) else textColor ?: WtFieldText,
            fontSize = 15.sp,
            fontWeight = if (!isPlaceholder && textColor != null) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Icon(AppIcons.ChevronDown, contentDescription = null, tint = WtFieldText, modifier = Modifier.size(20.dp))
    }
}

/** One choice of a selection popup. */
internal data class WtOption(val label: String, val icon: ImageVector? = null, val iconTint: Color? = null)

/**
 * Yellow selection popup with an optional search box. "Other" asks for the user's own text when
 * [allowOther] is set.
 */
@Composable
internal fun WtOptionDialog(
    title: String,
    options: List<WtOption>,
    selected: String?,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
    searchHint: String? = null,
    allowOther: Boolean = false
) {
    var query by remember { mutableStateOf("") }
    val labels = options.map { it.label }
    val isCustom = allowOther && !selected.isNullOrBlank() && selected !in labels
    var typingOther by remember { mutableStateOf(false) }
    var other by remember { mutableStateOf(if (isCustom) selected.orEmpty() else "") }
    Dialog(onDismissRequest = onDismiss) {
        Surface(color = SurfaceLight, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().background(PopupAccent).padding(start = 18.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, color = OnBrandYellow, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(WtIcons.Close, contentDescription = tr("Close"), tint = OnBrandYellow)
                    }
                }
                if (typingOther) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(tr("Enter your own"), color = WtFieldText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        WtTextField(value = other, onValueChange = { other = it.take(WT_TEXT_MAX) }, placeholder = tr("Type here"))
                        Text(
                            text = tr("Save"),
                            color = OnBrandYellow,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.End)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (other.isNotBlank()) PopupAccent else DividerLight)
                                .clickable(enabled = other.isNotBlank()) { onSelect(other.trim()) }
                                .padding(horizontal = 22.dp, vertical = 10.dp)
                        )
                    }
                } else {
                    if (searchHint != null) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, WtFieldBorder, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(WtIcons.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it.take(WT_TEXT_MAX) },
                                singleLine = true,
                                textStyle = TextStyle(color = WtFieldText, fontSize = 15.sp),
                                cursorBrush = SolidColor(BrandNavy),
                                decorationBox = { inner ->
                                    if (query.isEmpty()) Text(searchHint, color = TextSecondary.copy(alpha = 0.7f), fontSize = 15.sp)
                                    inner()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Spacer(Modifier.padding(top = 6.dp))
                    }
                    val shown = options.filter {
                        query.isBlank() || it.label.contains(query.trim(), ignoreCase = true) || (allowOther && it.label == "Other")
                    }
                    LazyColumn(Modifier.heightIn(max = 440.dp)) {
                        items(shown) { option ->
                            val chosen = option.label == selected || (option.label == "Other" && isCustom)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 1.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (chosen) WtYellowSoft else Color.Transparent)
                                    .clickable { if (allowOther && option.label == "Other") typingOther = true else onSelect(option.label) }
                                    .padding(horizontal = 10.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                option.icon?.let {
                                    Icon(it, contentDescription = null, tint = option.iconTint ?: WtFieldText, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(12.dp))
                                }
                                Text(
                                    text = tr(option.label),
                                    color = WtFieldText,
                                    fontSize = 15.sp,
                                    fontWeight = if (chosen) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.weight(1f)
                                )
                                if (chosen) Icon(AppIcons.Check, contentDescription = null, tint = PopupAccentText, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    Spacer(Modifier.padding(bottom = 8.dp))
                }
            }
        }
    }
}

/** Everything the Live Watermark Preview needs, read like the camera reads it. */
internal class WtPreviewData(
    val settings: CameraSettingsState?,
    val location: LocationData,
    val templates: Map<String, StampTemplateConfig>,
    val latestPhoto: CapturedMediaItem?
) {
    fun template(id: String): StampTemplateConfig = templates[id] ?: PresetTemplates.first { it.templateId == id }
    fun branding(): StampBranding = settings?.branding ?: StampBranding()
}

@Composable
internal fun rememberWtPreviewData(container: AppContainer): WtPreviewData {
    val stored by container.preferences.cameraSettings.collectAsState(initial = null)
    val templateMap by container.preferences.templateConfigs.collectAsState(initial = emptyMap())
    val detected by container.locationAndSensors.detectedLocation.collectAsState()
    val savedLocations by container.savedLocations.locations.collectAsState(initial = emptyList())
    val activeSavedId by container.preferences.activeSavedLocationId.collectAsState(initial = null)
    val storageFolder by container.preferences.storageFolderName.collectAsState(initial = "GPS Map Camera")
    // The stamp shows the same place as the camera: the selected saved address, otherwise the GPS one.
    val savedPlace = localizedSavedPlace(
        container,
        remember(savedLocations, activeSavedId) { savedLocations.firstOrNull { it.id == activeSavedId }?.toLocationData() }
    )
    val location = remember(detected, savedPlace) {
        savedPlace?.copy(
            altitudeMeters = detected.altitudeMeters,
            hasAltitude = detected.hasAltitude,
            accuracyMeters = detected.accuracyMeters
        ) ?: detected
    }
    var latestPhoto by remember { mutableStateOf<CapturedMediaItem?>(null) }
    LaunchedEffect(storageFolder) {
        latestPhoto = runCatching {
            container.mediaStorage.queryCapturedMedia(storageFolder).firstOrNull { !it.isVideo && !it.isReportPdf }
        }.getOrNull()
    }
    return WtPreviewData(stored, location, templateMap, latestPhoto)
}

/** The real stamp of a template over the latest photo (or a plain background without one). */
@Composable
internal fun WtStampPreview(data: WtPreviewData, templateId: String, branding: StampBranding, showPhoto: Boolean = true) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .heightIn(min = 190.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF5B6B7F), Color(0xFF2B3440))))
    ) {
        val previewWidth = maxWidth
        val photo = data.latestPhoto
        if (showPhoto && photo != null) {
            AsyncImage(
                model = photo.uriString,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }
        Box(Modifier.align(Alignment.BottomCenter).padding(top = 40.dp)) {
            LiveGpsStampOverlay(
                location = data.location,
                sensors = SensorData(),
                template = data.template(templateId),
                note = data.settings?.customNote.orEmpty(),
                timestampMs = System.currentTimeMillis(),
                showBadgeOverride = data.settings?.showAppLogoOnStamp,
                branding = branding,
                pictureWidth = previewWidth
            )
        }
    }
}

/**
 * Smaller text for the Site Inspection & Defect and Field Work & Job Completion screens.
 * Only the font scale changes; dp sizes (cards, fields, buttons, the stamp preview) stay the same.
 */
@Composable
internal fun WtCompactText(content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale * WT_COMPACT_FONT_SCALE)) {
        content()
    }
}

private const val WT_COMPACT_FONT_SCALE = 0.88f

/** Bottom button: filled in [color], or white with a border. */
@Composable
internal fun WtButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color? = null,
    fontSize: Int = 16
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (color != null) Modifier.background(color)
                else Modifier.border(1.dp, WtFieldBorder, RoundedCornerShape(12.dp)).background(SurfaceLight)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val content = if (color != null) Color.White else BrandNavy
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(8.dp))
        BoxWithConstraints(Modifier.weight(1f, fill = false)) {
            // With large system fonts a long word ("Customize") would break mid-word; shrink until it fits.
            val measurer = rememberTextMeasurer()
            val longestWord = remember(text) { text.split(' ').maxByOrNull { it.length }.orEmpty() }
            val maxWidthPx = constraints.maxWidth
            var size = fontSize.toFloat()
            if (constraints.hasBoundedWidth) {
                while (size > 9f && measurer.measure(
                        longestWord,
                        TextStyle(fontSize = size.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false
                    ).size.width > maxWidthPx
                ) size -= 0.5f
            }
            Text(
                text = text,
                color = content,
                fontSize = size.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                textAlign = TextAlign.Center,
                lineHeight = (size + 2).sp
            )
        }
    }
}

/** "0 / 250" under a notes box. */
@Composable
internal fun WtCounter(length: Int, max: Int) {
    Text(
        text = "$length / $max",
        color = TextSecondary,
        fontSize = 12.sp,
        textAlign = TextAlign.End,
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
    )
}

/** Icons of the work template screens: Google's Material icons (Apache License 2.0) as path data. */
internal object WtIcons {
    private fun icon(name: String, path: String): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            addPath(addPathNodes(path), fill = SolidColor(Color.Black))
        }.build()

    val Building by lazy {
        icon("Building", "M17,11V3H7v4H3v14h8v-4h2v4h8V11H17zM7,19H5v-2h2V19zM7,15H5v-2h2V15zM7,11H5V9h2V11zM11,15H9v-2h2V15zM11,11H9V9h2V11zM11,7H9V5h2V7zM15,15h-2v-2h2V15zM15,11h-2V9h2V11zM15,7h-2V5h2V7zM19,19h-2v-2h2V19zM19,15h-2v-2h2V15z")
    }
    val Clipboard by lazy {
        icon("Clipboard", "M19,3h-4.18C14.4,1.84 13.3,1 12,1c-1.3,0 -2.4,0.84 -2.82,2H5c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2V5c0,-1.1 -0.9,-2 -2,-2zM12,3c0.55,0 1,0.45 1,1s-0.45,1 -1,1 -1,-0.45 -1,-1 0.45,-1 1,-1zM19,19H5V5h2v3h10V5h2v14zM7,10h10v2H7zM7,14h7v2H7z")
    }
    val ClipboardCheck by lazy {
        icon("ClipboardCheck", "M19,3h-4.18C14.4,1.84 13.3,1 12,1c-1.3,0 -2.4,0.84 -2.82,2H5c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2V5c0,-1.1 -0.9,-2 -2,-2zM12,3c0.55,0 1,0.45 1,1s-0.45,1 -1,1 -1,-0.45 -1,-1 0.45,-1 1,-1zM10,17l-4,-4 1.41,-1.41L10,14.17l6.59,-6.59L18,9l-8,8z")
    }
    val Grid by lazy {
        icon("Grid", "M3,3v8h8V3H3zM9,9H5V5h4V9zM3,13v8h8v-8H3zM9,19H5v-4h4V19zM13,3v8h8V3H13zM19,9h-4V5h4V9zM13,13v8h8v-8H13zM19,19h-4v-4h4V19z")
    }
    val Activity by lazy { icon("Activity", "M3.5,18.49l6,-6.01 4,4L22,6.92l-1.41,-1.41 -7.09,7.97 -4,-4L2,16.99z") }
    val Bars by lazy { icon("Bars", "M17,4h3v16h-3zM5,14h3v6H5zM11,9h3v11h-3z") }
    val Shield by lazy {
        icon("Shield", "M12,1L3,5v6c0,5.55 3.84,10.74 9,12 5.16,-1.26 9,-6.45 9,-12V5l-9,-4zM12,11.99h7c-0.53,4.12 -3.28,7.79 -7,8.94V12H5V6.3l7,-3.11v8.8z")
    }
    val Person by lazy {
        icon("Person", "M12,6c1.1,0 2,0.9 2,2s-0.9,2 -2,2 -2,-0.9 -2,-2 0.9,-2 2,-2m0,10c2.7,0 5.8,1.29 6,2H6c0.23,-0.72 3.31,-2 6,-2m0,-12C9.79,4 8,5.79 8,8s1.79,4 4,4 4,-1.79 4,-4 -1.79,-4 -4,-4zM12,14c-2.67,0 -8,1.34 -8,4v2h16v-2c0,-2.66 -5.33,-4 -8,-4z")
    }
    val Notes by lazy {
        icon("Notes", "M14,2H6c-1.1,0 -1.99,0.9 -1.99,2L4,20c0,1.1 0.89,2 1.99,2H18c1.1,0 2,-0.9 2,-2V8l-6,-6zM16,18H8v-2h8v2zM16,14H8v-2h8v2zM13,9V3.5L18.5,9H13z")
    }
    val Briefcase by lazy {
        icon("Briefcase", "M20,6h-4V4c0,-1.11 -0.89,-2 -2,-2h-4c-1.11,0 -2,0.89 -2,2v2H4c-1.11,0 -1.99,0.89 -1.99,2L2,19c0,1.11 0.89,2 2,2h16c1.11,0 2,-0.89 2,-2V8c0,-1.11 -0.89,-2 -2,-2zM14,6h-4V4h4v2z")
    }
    val Info by lazy {
        icon("Info", "M11,7h2v2h-2zM11,11h2v6h-2zM12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM12,20c-4.41,0 -8,-3.59 -8,-8s3.59,-8 8,-8 8,3.59 8,8 -3.59,8 -8,8z")
    }
    val Search by lazy {
        icon("Search", "M15.5,14h-0.79l-0.28,-0.27C15.41,12.59 16,11.11 16,9.5 16,5.91 13.09,3 9.5,3S3,5.91 3,9.5 5.91,16 9.5,16c1.61,0 3.09,-0.59 4.23,-1.57l0.27,0.28v0.79l5,4.99L20.49,19l-4.99,-5zM9.5,14C7.01,14 5,11.99 5,9.5S7.01,5 9.5,5 14,7.01 14,9.5 11.99,14 9.5,14z")
    }
    val Monitor by lazy {
        icon("Monitor", "M21,2H3c-1.1,0 -2,0.9 -2,2v12c0,1.1 0.9,2 2,2h7v2H8v2h8v-2h-2v-2h7c1.1,0 2,-0.9 2,-2V4c0,-1.1 -0.9,-2 -2,-2zM21,16H3V4h18v12z")
    }
    val Eye by lazy {
        icon("Eye", "M12,4.5C7,4.5 2.73,7.61 1,12c1.73,4.39 6,7.5 11,7.5s9.27,-3.11 11,-7.5c-1.73,-4.39 -6,-7.5 -11,-7.5zM12,17c-2.76,0 -5,-2.24 -5,-5s2.24,-5 5,-5 5,2.24 5,5 -2.24,5 -5,5zM12,9c-1.66,0 -3,1.34 -3,3s1.34,3 3,3 3,-1.34 3,-3 -1.34,-3 -3,-3z")
    }
    val Camera by lazy {
        icon("Camera", "M9,2L7.17,4H4c-1.1,0 -2,0.9 -2,2v12c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V6c0,-1.1 -0.9,-2 -2,-2h-3.17L15,2H9zM12,17c-2.76,0 -5,-2.24 -5,-5s2.24,-5 5,-5 5,2.24 5,5 -2.24,5 -5,5zM12,15.2c1.77,0 3.2,-1.43 3.2,-3.2S13.77,8.8 12,8.8 8.8,10.23 8.8,12s1.43,3.2 3.2,3.2z")
    }
    val Save by lazy {
        icon("Save", "M17,3H5c-1.11,0 -2,0.9 -2,2v14c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 2,-2V7l-4,-4zM12,19c-1.66,0 -3,-1.34 -3,-3s1.34,-3 3,-3 3,1.34 3,3 -1.34,3 -3,3zM15,9H5V5h10v4z")
    }
    val Dot by lazy { icon("Dot", "M12,6.5a5.5,5.5 0,1 0,0.01 0z") }
    val Close by lazy {
        icon("Close", "M19,6.41L17.59,5 12,10.59 6.41,5 5,6.41 10.59,12 5,17.59 6.41,19 12,13.41 17.59,19 19,17.59 13.41,12z")
    }

    // Service types
    val Place by lazy {
        icon("Place", "M12,2C8.13,2 5,5.13 5,9c0,5.25 7,13 7,13s7,-7.75 7,-13c0,-3.87 -3.13,-7 -7,-7zM12,11.5c-1.38,0 -2.5,-1.12 -2.5,-2.5s1.12,-2.5 2.5,-2.5 2.5,1.12 2.5,2.5 -1.12,2.5 -2.5,2.5z")
    }
    val Wrench by lazy {
        icon("Wrench", "M22.7,19l-9.1,-9.1c0.9,-2.3 0.4,-5 -1.5,-6.9 -2,-2 -5,-2.4 -7.4,-1.3L9,6 6,9 1.6,4.7C0.4,7.1 0.9,10.1 2.9,12.1c1.9,1.9 4.6,2.4 6.9,1.5l9.1,9.1c0.4,0.4 1,0.4 1.4,0l2.3,-2.3c0.5,-0.4 0.5,-1.1 0.1,-1.4z")
    }
    val Tune by lazy {
        icon("Tune", "M3,17v2h6v-2L3,17zM3,5v2h10L13,5L3,5zM13,21v-2h8v-2h-8v-2h-2v6h2zM7,9v2L3,11v2h4v2h2L9,9L7,9zM21,13v-2L11,11v2h10zM15,9h2L17,7h4L21,5h-4L17,3h-2v6z")
    }
    val Bolt by lazy { icon("Bolt", "M7,2v11h3v9l7,-12h-4l4,-8z") }
    val Drop by lazy {
        icon("Drop", "M12,2c-5.33,4.55 -8,8.48 -8,11.8c0,4.98 3.8,8.2 8,8.2s8,-3.22 8,-8.2C20,10.48 17.33,6.55 12,2z")
    }
    val Snowflake by lazy {
        icon("Snowflake", "M22,11h-4.17l3.24,-3.24 -1.41,-1.42L15,11h-2V9l4.66,-4.66 -1.42,-1.41L13,6.17V2h-2v4.17L7.76,2.93 6.34,4.34 11,9v2H9L4.34,6.34 2.93,7.76 6.17,11H2v2h4.17l-3.24,3.24 1.41,1.42L9,13h2v2l-4.66,4.66 1.42,1.41L11,17.83V22h2v-4.17l3.24,3.24 1.42,-1.41L13,15v-2h2l4.66,4.66 1.41,-1.42L17.83,13H22z")
    }
    val Antenna by lazy {
        icon("Antenna", "M12,5c-3.87,0 -7,3.13 -7,7h2c0,-2.76 2.24,-5 5,-5s5,2.24 5,5h2c0,-3.87 -3.13,-7 -7,-7zM13,14.29c0.88,-0.39 1.5,-1.26 1.5,-2.29 0,-1.38 -1.12,-2.5 -2.5,-2.5S9.5,10.62 9.5,12c0,1.02 0.62,1.9 1.5,2.29v3.3L7.59,21 9,22.41l3,-3 3,3L16.41,21 13,17.59v-3.3zM12,1C5.93,1 1,5.93 1,12h2c0,-4.97 4.03,-9 9,-9s9,4.03 9,9h2c0,-6.07 -4.93,-11 -11,-11z")
    }
    val Wifi by lazy {
        icon("Wifi", "M1,9l2,2c4.97,-4.97 13.03,-4.97 18,0l2,-2C16.93,2.93 7.08,2.93 1,9zM9,17l3,3 3,-3c-1.65,-1.66 -4.34,-1.66 -6,0zM5,13l2,2c2.76,-2.76 7.24,-2.76 10,0l2,-2C15.14,9.14 8.87,9.14 5,13z")
    }
    val Sun by lazy {
        icon("Sun", "M6.76,4.84l-1.8,-1.79 -1.41,1.41 1.79,1.79 1.42,-1.41zM4,10.5H1v2h3v-2zM13,0.55h-2V3.5h2V0.55zM20.45,4.46l-1.41,-1.41 -1.79,1.79 1.41,1.41 1.79,-1.79zM17.24,18.16l1.79,1.8 1.41,-1.41 -1.8,-1.79 -1.4,1.4zM20,10.5v2h3v-2h-3zM12,5.5c-3.31,0 -6,2.69 -6,6s2.69,6 6,6 6,-2.69 6,-6 -2.69,-6 -6,-6zM11,22.45h2V19.5h-2v2.95zM3.55,18.54l1.41,1.41 1.79,-1.8 -1.41,-1.41 -1.79,1.8z")
    }
    val Sparkle by lazy {
        icon("Sparkle", "M19,9l1.25,-2.75L23,5l-2.75,-1.25L19,1l-1.25,2.75L15,5l2.75,1.25L19,9zM11.5,9.5L9,4 6.5,9.5 1,12l5.5,2.5L9,20l2.5,-5.5L17,12l-5.5,-2.5zM19,15l-1.25,2.75L15,19l2.75,1.25L19,23l1.25,-2.75L23,19l-2.75,-1.25L19,15z")
    }
    val Truck by lazy {
        icon("Truck", "M20,8h-3V4H3c-1.1,0 -2,0.9 -2,2v11h2c0,1.66 1.34,3 3,3s3,-1.34 3,-3h6c0,1.66 1.34,3 3,3s3,-1.34 3,-3h2v-5l-3,-4zM6,18.5c-0.83,0 -1.5,-0.67 -1.5,-1.5s0.67,-1.5 1.5,-1.5 1.5,0.67 1.5,1.5 -0.67,1.5 -1.5,1.5zM19.5,9.5l1.96,2.5H17V9.5h2.5zM18,18.5c-0.83,0 -1.5,-0.67 -1.5,-1.5s0.67,-1.5 1.5,-1.5 1.5,0.67 1.5,1.5 -0.67,1.5 -1.5,1.5z")
    }
    val Compass by lazy {
        icon("Compass", "M12,10.9c-0.61,0 -1.1,0.49 -1.1,1.1s0.49,1.1 1.1,1.1c0.61,0 1.1,-0.49 1.1,-1.1s-0.49,-1.1 -1.1,-1.1zM12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM14.19,14.19L6,18l3.81,-8.19L18,6l-3.81,8.19z")
    }
    val More by lazy {
        icon("More", "M6,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM18,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z")
    }

    // Job statuses
    val Clock by lazy {
        icon("Clock", "M11.99,2C6.47,2 2,6.48 2,12s4.47,10 9.99,10C17.52,22 22,17.52 22,12S17.52,2 11.99,2zM12,20c-4.42,0 -8,-3.58 -8,-8s3.58,-8 8,-8 8,3.58 8,8 -3.58,8 -8,8zM12.5,7H11v6l5.25,3.15 0.75,-1.23 -4.5,-2.67z")
    }
    val Sync by lazy {
        icon("Sync", "M12,4V1L8,5l4,4V6c3.31,0 6,2.69 6,6 0,1.01 -0.25,1.97 -0.7,2.8l1.46,1.46C19.54,15.03 20,13.57 20,12c0,-4.42 -3.58,-8 -8,-8zM12,18c-3.31,0 -6,-2.69 -6,-6 0,-1.01 0.25,-1.97 0.7,-2.8L5.24,7.74C4.46,8.97 4,10.43 4,12c0,4.42 3.58,8 8,8v3l4,-4 -4,-4v3z")
    }
    val CheckCircle by lazy {
        icon("CheckCircle", "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM10,17l-5,-5 1.41,-1.41L10,14.17l7.59,-7.59L19,8l-9,9z")
    }
    val Pause by lazy {
        icon("Pause", "M9,16h2V8H9v8zM12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM12,20c-4.41,0 -8,-3.59 -8,-8s3.59,-8 8,-8 8,3.59 8,8 -3.59,8 -8,8zM13,16h2V8h-2v8z")
    }
    val Event by lazy {
        icon("Event", "M17,12h-5v5h5v-5zM16,1v2H8V1H6v2H5c-1.11,0 -1.99,0.9 -1.99,2L3,19c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 2,-2V5c0,-1.1 -0.9,-2 -2,-2h-1V1h-2zM19,19H5V8h14v11z")
    }
    val Inventory by lazy {
        icon("Inventory", "M20,2H4c-1,0 -2,0.9 -2,2v3.01c0,0.72 0.43,1.34 1,1.69V20c0,1.1 1.1,2 2,2h14c0.9,0 2,-0.9 2,-2V8.7c0.57,-0.35 1,-0.97 1,-1.69V4c0,-1.1 -1,-2 -2,-2zM15,14H9v-2h6v2zM20,7H4V4h16v3z")
    }
    val Ruler by lazy {
        icon("Ruler", "M21,6H3c-1.1,0 -2,0.9 -2,2v8c0,1.1 0.9,2 2,2h18c1.1,0 2,-0.9 2,-2V8c0,-1.1 -0.9,-2 -2,-2zM21,16H3V8h2v4h2V8h2v4h2V8h2v4h2V8h2v4h2V8h2v8z")
    }
    val Receipt by lazy {
        icon("Receipt", "M14,2H6c-1.1,0 -1.99,0.9 -1.99,2L4,20c0,1.1 0.89,2 1.99,2H18c1.1,0 2,-0.9 2,-2V8l-6,-6zM16,18H8v-2h8v2zM16,14H8v-2h8v2zM13,9V3.5L18.5,9H13z")
    }
    val Cancel by lazy {
        icon("Cancel", "M12,2C6.47,2 2,6.47 2,12s4.47,10 10,10 10,-4.47 10,-10S17.53,2 12,2zM12,20c-4.41,0 -8,-3.59 -8,-8s3.59,-8 8,-8 8,3.59 8,8 -3.59,8 -8,8zM15.59,7L12,10.59 8.41,7 7,8.41 10.59,12 7,15.59 8.41,17 12,13.41 15.59,17 17,15.59 13.41,12 17,8.41z")
    }
}
