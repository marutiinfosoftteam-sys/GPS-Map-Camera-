package com.example.gpsmapcamera.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.BrandYellow
import com.example.gpsmapcamera.ui.theme.DestructiveRed
import com.example.gpsmapcamera.ui.theme.DividerLight
import com.example.gpsmapcamera.ui.theme.OnBrandYellow
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import com.example.gpsmapcamera.ui.theme.SurfaceSubtle
import com.example.gpsmapcamera.ui.theme.TextSecondary
import com.example.gpsmapcamera.ui.theme.isDarkPalette

/*
 * The one look shared by every popup in the app: a header tinted in the colour of the popup's icon,
 * the content, and full-size buttons with the main action in brand yellow.
 */

/** Every popup uses the brand yellow; text in that colour is a darker gold so it stays readable. */
val PopupAccent = BrandYellow
val PopupAccentText: Color get() = if (isDarkPalette) BrandYellow else Color(0xFF8A6200)

val PopupShape = RoundedCornerShape(24.dp)
val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
val MenuShape = RoundedCornerShape(16.dp)
private val FieldShape = RoundedCornerShape(14.dp)

/** Dark icon on a rounded yellow tile. */
@Composable
fun AppIconTile(icon: AppIcon, modifier: Modifier = Modifier, size: Dp = 36.dp) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(PopupAccent),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon.vector, contentDescription = null, tint = OnBrandYellow, modifier = Modifier.size(size * 0.58f))
    }
}

/** Icon, title and optional second line on a soft yellow tint. */
@Composable
fun PopupHeader(
    icon: AppIcon,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(PopupAccent.copy(alpha = if (isDarkPalette) 0.16f else 0.18f))
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIconTile(icon, size = 42.dp)
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = BrandNavy,
                fontSize = 18.sp,
                lineHeight = 23.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() }
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailing?.invoke()
    }
}

/**
 * Popup in the app's style. Without [primaryText] only the secondary button is shown; without
 * [secondaryText] the main button takes the full width.
 */
@Composable
fun AppPopup(
    icon: AppIcon,
    title: String,
    onDismiss: () -> Unit,
    primaryText: String? = null,
    onPrimary: () -> Unit = {},
    primaryEnabled: Boolean = true,
    secondaryText: String? = tr("Cancel"),
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            color = SurfaceLight,
            shape = PopupShape,
            shadowElevation = 12.dp,
            modifier = Modifier.padding(vertical = 16.dp).widthIn(max = 440.dp).fillMaxWidth(0.9f)
        ) {
            Column {
                PopupHeader(icon, title, subtitle = subtitle)
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 20.dp, end = 20.dp, top = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    content = content
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (secondaryText != null) {
                        PopupButton(secondaryText, onDismiss, Modifier.weight(1f), style = PopupButtonStyle.SECONDARY)
                    }
                    if (primaryText != null) {
                        PopupButton(primaryText, onPrimary, Modifier.weight(1f), enabled = primaryEnabled)
                    }
                }
            }
        }
    }
}

enum class PopupButtonStyle { PRIMARY, SECONDARY, DESTRUCTIVE }

@Composable
fun PopupButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: PopupButtonStyle = PopupButtonStyle.PRIMARY,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = FieldShape,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        colors = when (style) {
            PopupButtonStyle.PRIMARY -> ButtonDefaults.buttonColors(
                containerColor = BrandYellow,
                contentColor = OnBrandYellow,
                disabledContainerColor = SurfaceSubtle,
                disabledContentColor = TextSecondary
            )
            PopupButtonStyle.SECONDARY -> ButtonDefaults.buttonColors(
                containerColor = SurfaceSubtle,
                contentColor = BrandNavy
            )
            PopupButtonStyle.DESTRUCTIVE -> ButtonDefaults.buttonColors(
                containerColor = DestructiveRed.copy(alpha = 0.12f),
                contentColor = DestructiveRed
            )
        },
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2)
    }
}

/** Choice between a few options; tapping one selects it and closes the popup. */
@Composable
fun OptionPickerDialog(
    icon: AppIcon,
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AppPopup(icon = icon, title = tr(title), onDismiss = onDismiss, secondaryText = tr("Close")) {
        Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                val isSelected = option == selected
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(FieldShape)
                        .background(if (isSelected) PopupAccent.copy(alpha = 0.14f) else Color.Transparent)
                        .border(
                            width = if (isSelected) 1.6.dp else 1.dp,
                            color = if (isSelected) PopupAccent else DividerLight,
                            shape = FieldShape
                        )
                        .selectable(selected = isSelected, role = Role.RadioButton) { onSelect(option) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(option),
                        color = BrandNavy,
                        fontSize = 15.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(12.dp))
                    RadioMark(isSelected, PopupAccent)
                }
            }
        }
    }
}

@Composable
private fun RadioMark(selected: Boolean, color: Color) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(if (selected) color else Color.Transparent)
            .border(1.6.dp, if (selected) color else TextSecondary.copy(alpha = 0.5f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(AppIcons.Check, contentDescription = null, tint = OnBrandYellow, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
fun PopupText(text: String, modifier: Modifier = Modifier) {
    Text(text, color = TextSecondary, fontSize = 14.5.sp, lineHeight = 21.sp, modifier = modifier)
}

/**
 * Help text as a list. Lines starting with "1." get a numbered marker, lines starting with "•" a dot,
 * and a question ("…?") is set in bold above its answer.
 */
@Composable
fun PopupPoints(icon: AppIcon, text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        text.lines().filter { it.isNotBlank() }.forEach { line ->
            val number = Regex("^(\\d+)\\.\\s*").find(line)
            val isPoint = number != null || line.startsWith("•")
            val body = if (number != null) line.removePrefix(number.value) else line.removePrefix("•").trim()
            if (!isPoint) {
                PopupText(body)
                return@forEach
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (number != null) {
                    Box(
                        modifier = Modifier.size(24.dp).clip(CircleShape).background(PopupAccent.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(number.groupValues[1], color = PopupAccentText, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Box(Modifier.padding(top = 7.dp).size(7.dp).clip(CircleShape).background(PopupAccent))
                }
                Column(modifier = Modifier.weight(1f)) {
                    val question = body.substringBefore('?', missingDelimiterValue = "")
                    if (question.isNotEmpty()) {
                        Text("$question?", color = BrandNavy, fontSize = 14.5.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold)
                    }
                    PopupText(if (question.isNotEmpty()) body.substringAfter('?').trim() else body)
                }
            }
        }
    }
}

@Composable
fun PopupTextField(
    icon: AppIcon,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    isError: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = label?.let { { Text(it) } },
        singleLine = singleLine,
        maxLines = maxLines,
        isError = isError,
        shape = FieldShape,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = BrandNavy,
            unfocusedTextColor = BrandNavy,
            focusedBorderColor = PopupAccent,
            focusedLabelColor = PopupAccentText,
            cursorColor = PopupAccentText,
            unfocusedBorderColor = DividerLight,
            unfocusedLabelColor = TextSecondary
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/** Slider with its current value shown large above it. */
@Composable
fun PopupSlider(
    icon: AppIcon,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    valueText: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(valueText, color = PopupAccentText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = PopupAccent,
                activeTrackColor = PopupAccent,
                inactiveTrackColor = PopupAccent.copy(alpha = 0.22f)
            )
        )
    }
}

@Composable
fun PopupMenuItem(icon: AppIcon, text: String, onClick: () -> Unit) {
    DropdownMenuItem(
        leadingIcon = { AppIconTile(icon, size = 30.dp) },
        text = { Text(text, color = BrandNavy, fontSize = 15.sp, fontWeight = FontWeight.Medium) },
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        onClick = onClick
    )
}
