package com.example.gpsmapcamera.ui.components

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.gpsmapcamera.data.media.MediaChange
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.BrandYellowDark
import com.example.gpsmapcamera.ui.theme.SurfaceSubtle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** What the app asks for to see photos it saved before being reinstalled. */
private fun mediaReadPermissions(): Array<String> = when {
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> arrayOf(
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_VIDEO,
        Manifest.permission.ACCESS_MEDIA_LOCATION
    )
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> arrayOf(
        Manifest.permission.READ_EXTERNAL_STORAGE,
        Manifest.permission.ACCESS_MEDIA_LOCATION
    )
    else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
}

/** True when every photo and video in the folder is visible, not only the ones this install saved. */
fun hasMediaReadAccess(context: Context): Boolean {
    val main = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    return ContextCompat.checkSelfPermission(context, main) == PackageManager.PERMISSION_GRANTED
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Asks for access to the whole folder. When Android no longer shows the question (refused twice),
 * the app's settings page opens instead.
 */
@Composable
fun rememberMediaAccessRequest(onResult: (Boolean) -> Unit): () -> Unit {
    val context = LocalContext.current
    val result by rememberUpdatedState(onResult)
    var asked by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        result(hasMediaReadAccess(context))
    }
    return remember(context) {
        {
            val activity = context.findActivity()
            val blocked = asked && activity != null && mediaReadPermissions().none {
                ActivityCompat.shouldShowRequestPermissionRationale(activity, it)
            }
            if (blocked) {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } else {
                asked = true
                launcher.launch(mediaReadPermissions())
            }
        }
    }
}

/** The row shown while the folder can't be read completely: '"GPS Map Camera" folder access required  Allow'. */
@Composable
fun MediaAccessBanner(folderName: String, onAllow: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceSubtle)
            .clickable(onClick = onAllow)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = tr("\"%s\" folder access required").replace("%s", folderName),
            color = BrandNavy,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))
        Text(tr("Allow"), color = BrandYellowDark, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

/**
 * Runs changes to saved files. When Android protects a file, it shows the system's confirmation
 * and then finishes the change.
 */
class MediaChanges internal constructor(
    private val scope: CoroutineScope,
    private val askAccess: (IntentSender, (Boolean) -> Unit) -> Unit
) {
    /**
     * [repeatAfterAccess] is false where the system dialog itself performs the change (deleting
     * on Android 11 and newer).
     */
    fun apply(change: suspend () -> MediaChange, repeatAfterAccess: Boolean = true, onResult: (Boolean) -> Unit) {
        scope.launch {
            when (val first = change()) {
                MediaChange.Done -> onResult(true)
                MediaChange.Failed -> onResult(false)
                is MediaChange.NeedsAccess -> askAccess(first.request) { granted ->
                    when {
                        !granted -> onResult(false)
                        !repeatAfterAccess -> onResult(true)
                        else -> scope.launch { onResult(change() == MediaChange.Done) }
                    }
                }
            }
        }
    }

    fun delete(change: suspend () -> MediaChange, onResult: (Boolean) -> Unit) =
        apply(change, repeatAfterAccess = Build.VERSION.SDK_INT < Build.VERSION_CODES.R, onResult = onResult)
}

@Composable
fun rememberMediaChanges(): MediaChanges {
    val scope = rememberCoroutineScope()
    val pending = remember { mutableStateOf<((Boolean) -> Unit)?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        val callback = pending.value
        pending.value = null
        callback?.invoke(result.resultCode == Activity.RESULT_OK)
    }
    return remember(scope) {
        MediaChanges(scope) { sender, callback ->
            pending.value = callback
            runCatching { launcher.launch(IntentSenderRequest.Builder(sender).build()) }
                .onFailure { pending.value = null; callback(false) }
        }
    }
}
