package com.example.gpsmapcamera.ui.screens

import com.example.gpsmapcamera.ui.theme.OnBrandYellow
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.gpsmapcamera.ui.components.AppIcons
import com.example.gpsmapcamera.ui.components.CountryFlagIcon
import com.example.gpsmapcamera.ui.localization.EnglishLanguageOption
import com.example.gpsmapcamera.ui.localization.GlobalLanguageOptionsAfterIndian
import com.example.gpsmapcamera.ui.localization.IndianLanguageOptions
import com.example.gpsmapcamera.ui.localization.LanguageOption
import com.example.gpsmapcamera.ui.localization.LocalUiLanguage
import com.example.gpsmapcamera.ui.localization.appStrings
import com.example.gpsmapcamera.ui.localization.findLanguageOption
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.BrandYellow
import com.example.gpsmapcamera.ui.theme.DividerLight
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import com.example.gpsmapcamera.ui.theme.SurfaceSubtle
import com.example.gpsmapcamera.ui.theme.TextSecondary

@Composable
fun LanguageScreen(
    initialLanguageCode: String,
    fromSettings: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    onContinueWithLanguage: (String) -> Unit
) {
    val strings = appStrings()
    var selectedCode by rememberSaveable(initialLanguageCode) { mutableStateOf(initialLanguageCode) }
    var indianExpanded by rememberSaveable { mutableStateOf(true) }
    val selectedOption = remember(selectedCode) { findLanguageOption(selectedCode) }
    val chevronRotation by animateFloatAsState(if (indianExpanded) 180f else 0f, label = "chevron")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                if (fromSettings && onBackClick != null) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        Icon(AppIcons.BackArrow, contentDescription = "Back", tint = BrandNavy)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (fromSettings) 40.dp else 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = strings.chooseLanguageTitle,
                        color = BrandNavy,
                        fontSize = 21.sp,
                        lineHeight = 1.35.em,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = strings.chooseLanguageSubtitle,
                        color = TextSecondary,
                        fontSize = 14.5.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Language List matching Screenshots 05-09
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
            ) {
                item {
                    LanguageRow(
                        option = EnglishLanguageOption,
                        selected = selectedCode == EnglishLanguageOption.code,
                        showEnglishSubLabel = false,
                        onClick = { selectedCode = EnglishLanguageOption.code }
                    )
                    HorizontalDivider(color = DividerLight, thickness = 0.8.dp)
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { indianExpanded = !indianExpanded }
                            .padding(vertical = 16.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CountryFlagIcon("indian")
                        Spacer(Modifier.width(16.dp))
                        Text(
                            text = strings.indianLanguages,
                            color = BrandNavy,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = AppIcons.ChevronDown,
                            contentDescription = "Expand Indian Languages",
                            tint = BrandNavy,
                            modifier = Modifier
                                .size(22.dp)
                                .rotate(chevronRotation)
                        )
                    }
                    HorizontalDivider(color = DividerLight, thickness = 0.8.dp)
                }

                item {
                    AnimatedVisibility(visible = indianExpanded) {
                        Column(modifier = Modifier.padding(start = 26.dp)) {
                            IndianLanguageOptions.forEach { option ->
                                IndianLanguageRow(
                                    option = option,
                                    selected = selectedCode == option.code,
                                    onClick = { selectedCode = option.code }
                                )
                                HorizontalDivider(color = DividerLight, thickness = 0.8.dp)
                            }
                        }
                    }
                }

                items(GlobalLanguageOptionsAfterIndian, key = { it.code }) { option ->
                    LanguageRow(
                        option = option,
                        selected = selectedCode == option.code,
                        showEnglishSubLabel = true,
                        onClick = { selectedCode = option.code }
                    )
                    HorizontalDivider(color = DividerLight, thickness = 0.8.dp)
                }

                item { Spacer(Modifier.height(16.dp)) }
            }

            // Sticky Bottom Primary Button
            Surface(
                color = SurfaceLight,
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = { onContinueWithLanguage(selectedCode) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandYellow,
                            contentColor = OnBrandYellow
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = "${strings.continueInPrefix} ${if (LocalUiLanguage.current == "en") selectedOption.englishName else selectedOption.nativeName}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageRow(
    option: LanguageOption,
    selected: Boolean,
    showEnglishSubLabel: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 15.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CountryFlagIcon(option.code)
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = option.nativeName,
                color = BrandNavy,
                fontSize = 15.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
            if (showEnglishSubLabel) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = option.englishName,
                    color = TextSecondary,
                    fontSize = 13.5.sp
                )
            }
        }
        if (selected) {
            SelectedYellowCheckBadge()
        }
    }
}

@Composable
private fun IndianLanguageRow(
    option: LanguageOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SurfaceSubtle),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = option.monogram ?: "",
                color = TextSecondary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = option.nativeName,
                color = BrandNavy,
                fontSize = 15.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = option.englishName,
                color = TextSecondary,
                fontSize = 13.sp
            )
        }
        if (selected) {
            SelectedYellowCheckBadge()
        }
    }
}

@Composable
fun SelectedYellowCheckBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(BrandYellow),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = AppIcons.Check,
            contentDescription = "Selected",
            tint = Color.White,
            modifier = Modifier.size(14.dp)
        )
    }
}
