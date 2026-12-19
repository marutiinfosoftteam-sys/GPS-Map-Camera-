package com.example.gpsmapcamera.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import com.example.gpsmapcamera.ui.theme.TextSecondary

/**
 * Covers the whole app, including open popups, until the internet is back; then it goes away by
 * itself and everything underneath is as it was. Back leaves the app instead of closing this.
 */
@Composable
fun OfflineScreen() {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = { context.findActivity()?.moveTaskToBack(true) },
        properties = DialogProperties(
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize().background(SurfaceLight).safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AnimatedLogoLoader(size = 84.dp)
                Spacer(Modifier.height(28.dp))
                Text(
                    text = tr("No internet connection"),
                    color = BrandNavy,
                    fontSize = 22.sp,
                    lineHeight = 1.3.em,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = tr("This app needs an active internet connection. Turn on Wi-Fi or mobile data to continue."),
                    color = TextSecondary,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(28.dp))
                PopupButton(
                    text = tr("Turn on internet"),
                    onClick = { context.openInternetSettings() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun Context.openInternetSettings() {
    val panel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Settings.Panel.ACTION_INTERNET_CONNECTIVITY else Settings.ACTION_WIRELESS_SETTINGS
    runCatching { startActivity(Intent(panel)) }
        .recoverCatching { startActivity(Intent(Settings.ACTION_SETTINGS)) }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
