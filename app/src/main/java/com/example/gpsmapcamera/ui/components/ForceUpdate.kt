package com.example.gpsmapcamera.ui.components

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.gpsmapcamera.BuildConfig
import com.example.gpsmapcamera.data.analytics.AppAnalytics
import com.example.gpsmapcamera.ui.localization.tr
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings

/** Remote Config keys of the mandatory update. */
object ForceUpdateConfig {
    /** Versions with a lower versionCode must update before they can be used. */
    const val KEY_MIN_VERSION_CODE = "min_version_code"
    /** Optional store link; empty opens this app's Google Play page. */
    const val KEY_UPDATE_URL = "update_url"
    const val DEFAULT_MIN_VERSION_CODE = 0L
}

/**
 * Covers the app with a popup that can't be dismissed while this version is older than the
 * Remote Config minimum. The last fetched value is used at once (also offline); a new fetch
 * runs on every start.
 */
@Composable
fun ForceUpdateGate() {
    val context = LocalContext.current
    var required by remember { mutableStateOf(false) }
    var updateUrl by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        runCatching {
            val config = Firebase.remoteConfig
            fun read() {
                required = BuildConfig.VERSION_CODE < config.getLong(ForceUpdateConfig.KEY_MIN_VERSION_CODE)
                updateUrl = config.getString(ForceUpdateConfig.KEY_UPDATE_URL)
            }
            config.setConfigSettingsAsync(remoteConfigSettings { minimumFetchIntervalInSeconds = 900 })
            config.setDefaultsAsync(
                mapOf(
                    ForceUpdateConfig.KEY_MIN_VERSION_CODE to ForceUpdateConfig.DEFAULT_MIN_VERSION_CODE,
                    ForceUpdateConfig.KEY_UPDATE_URL to ""
                )
            ).addOnCompleteListener {
                read()
                config.fetchAndActivate().addOnCompleteListener {
                    if (!it.isSuccessful) it.exception?.let { e -> AppAnalytics.nonFatal(e, "remote_config_fetch") }
                    read()
                }
            }
        }
    }
    if (!required) return

    LaunchedEffect(Unit) { AppAnalytics.log("force_update_shown", "version_code" to BuildConfig.VERSION_CODE) }
    val closeApp = { (context as? Activity)?.finishAffinity() ?: Unit }
    BackHandler(onBack = closeApp)
    AppPopup(
        icon = AppIcon.Info,
        title = tr("Update Required"),
        onDismiss = closeApp,
        primaryText = tr("Update Now"),
        onPrimary = {
            AppAnalytics.log("force_update_clicked")
            openStore(context, updateUrl)
        },
        secondaryText = null
    ) {
        PopupText(tr("A new version of GPS Map Camera is available. Please update the app to continue."))
    }
}

private fun openStore(context: Context, updateUrl: String) {
    val pkg = context.packageName
    val intents = buildList {
        if (updateUrl.isNotBlank()) add(Uri.parse(updateUrl))
        add(Uri.parse("market://details?id=$pkg"))
        add(Uri.parse("https://play.google.com/store/apps/details?id=$pkg"))
    }.map { Intent(Intent.ACTION_VIEW, it).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    for (intent in intents) {
        try {
            context.startActivity(intent)
            return
        } catch (_: ActivityNotFoundException) {
        }
    }
}
