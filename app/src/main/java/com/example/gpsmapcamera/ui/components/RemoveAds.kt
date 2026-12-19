package com.example.gpsmapcamera.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gpsmapcamera.data.model.AdFreeTime
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.TextSecondary
import com.example.gpsmapcamera.ui.theme.isDarkPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest

/** Ad-free time left in ms, counting down; 0 means ads may be shown. */
@Composable
fun rememberAdFreeRemaining(adFreeUntil: Flow<Long>): State<Long> = produceState(0L, adFreeUntil) {
    adFreeUntil.collectLatest { until ->
        do {
            value = AdFreeTime.remainingMs(until, System.currentTimeMillis())
            delay(1_000L)
        } while (value > 0L)
    }
}

/** "Remove Ads" entry at the top of Settings. Shows the countdown while ad-free time is running. */
@Composable
fun RemoveAdsCard(remainingMs: Long, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val active = remainingMs > 0L
    val icon = if (active) AppIcon.Timer else AppIcon.RemoveAds
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(icon.color.copy(alpha = if (isDarkPalette) 0.20f else 0.10f))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIconTile(icon, size = 46.dp)
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(tr("Remove Ads"), color = BrandNavy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(
                text = tr(if (active) "Ad-free time is on" else "Use the app without ads for 10 minutes"),
                color = TextSecondary,
                fontSize = 13.sp,
                lineHeight = 17.sp
            )
        }
        Spacer(Modifier.width(10.dp))
        if (active) {
            Text(AdFreeTime.format(remainingMs), color = icon.color, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        } else {
            Icon(
                imageVector = AppIcons.ChevronDown,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(18.dp).rotate(-90f)
            )
        }
    }
}

@Composable
fun RemoveAdsPopup(remainingMs: Long, onStart: () -> Unit, onDismiss: () -> Unit) {
    val active = remainingMs > 0L
    AppPopup(
        icon = if (active) AppIcon.Timer else AppIcon.RemoveAds,
        title = tr("Remove Ads"),
        onDismiss = onDismiss,
        primaryText = if (active) null else tr("Start 10 minutes"),
        onPrimary = onStart,
        secondaryText = if (active) tr("Close") else tr("Cancel")
    ) {
        Text(
            text = AdFreeTime.format(if (active) remainingMs else AdFreeTime.DURATION_MS),
            color = AppIcon.Timer.color,
            fontSize = 44.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        if (active) {
            LinearProgressIndicator(
                progress = { remainingMs / AdFreeTime.DURATION_MS.toFloat() },
                color = AppIcon.Timer.color,
                trackColor = AppIcon.Timer.color.copy(alpha = 0.16f),
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
            )
        }
        Text(
            text = tr(if (active) "Ad-free time is on" else "Use the app without ads for 10 minutes"),
            color = TextSecondary,
            fontSize = 14.5.sp,
            lineHeight = 21.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
