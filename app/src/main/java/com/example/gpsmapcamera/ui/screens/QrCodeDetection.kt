package com.example.gpsmapcamera.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.util.Size
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.localization.translateUi
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executor

/** A QR code seen by the camera: the text to show and, for links and contact actions, what tapping opens. */
internal data class QrHit(val raw: String, val display: String, val open: Intent?, val copyText: String)

/** On-device QR scanner (ML Kit via Google Play services; frames never leave the phone). */
internal fun newQrScanner(): BarcodeScanner = BarcodeScanning.getClient(
    BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build()
)

/**
 * Frame analysis for Photo mode: low resolution, only the latest frame, at most ~4 scans a second.
 * [onResult] runs on the main thread with the first QR code found, or null when none is in view.
 */
@OptIn(markerClass = [ExperimentalGetImage::class])
internal fun qrAnalysisUseCase(scanner: BarcodeScanner, executor: Executor, onResult: (QrHit?) -> Unit): ImageAnalysis {
    val analysis = ImageAnalysis.Builder()
        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
        .setResolutionSelector(
            ResolutionSelector.Builder()
                .setResolutionStrategy(
                    ResolutionStrategy(Size(1280, 720), ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER)
                )
                .build()
        )
        .build()
    var lastScan = 0L
    analysis.setAnalyzer(executor) { proxy ->
        val image = proxy.image
        val now = SystemClock.elapsedRealtime()
        if (image == null || now - lastScan < 250) {
            proxy.close()
            return@setAnalyzer
        }
        lastScan = now
        scanner.process(InputImage.fromMediaImage(image, proxy.imageInfo.rotationDegrees))
            .addOnSuccessListener { codes -> onResult(codes.firstNotNullOfOrNull { it.toQrHit() }) }
            .addOnCompleteListener { proxy.close() }
    }
    return analysis
}

private fun Barcode.toQrHit(): QrHit? {
    val raw = rawValue?.takeIf { it.isNotBlank() } ?: return null
    return when (valueType) {
        Barcode.TYPE_URL -> {
            val link = url?.url?.takeIf { it.isNotBlank() } ?: raw
            val uri = if (Regex("^[a-zA-Z][a-zA-Z0-9+.-]*:").containsMatchIn(link)) link else "https://$link"
            QrHit(raw, link, Intent(Intent.ACTION_VIEW, Uri.parse(uri)), link)
        }
        Barcode.TYPE_PHONE -> phone?.number?.takeIf { it.isNotBlank() }?.let {
            QrHit(raw, it, Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(it))), it)
        }
        Barcode.TYPE_EMAIL -> email?.address?.takeIf { it.isNotBlank() }?.let {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + Uri.encode(it))).apply {
                email?.subject?.takeIf { s -> s.isNotBlank() }?.let { s -> putExtra(Intent.EXTRA_SUBJECT, s) }
                email?.body?.takeIf { b -> b.isNotBlank() }?.let { b -> putExtra(Intent.EXTRA_TEXT, b) }
            }
            QrHit(raw, it, intent, it)
        }
        Barcode.TYPE_SMS -> sms?.phoneNumber?.takeIf { it.isNotBlank() }?.let {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + Uri.encode(it))).apply {
                sms?.message?.takeIf { m -> m.isNotBlank() }?.let { m -> putExtra("sms_body", m) }
            }
            QrHit(raw, it, intent, it)
        }
        Barcode.TYPE_GEO -> geoPoint?.let {
            val point = "${it.lat},${it.lng}"
            QrHit(raw, point, Intent(Intent.ACTION_VIEW, Uri.parse("geo:$point?q=$point")), point)
        }
        Barcode.TYPE_WIFI -> wifi?.let {
            QrHit(raw, "Wi-Fi: ${it.ssid.orEmpty()}", null, it.password?.takeIf { p -> p.isNotEmpty() } ?: it.ssid.orEmpty())
        }
        else -> null
    } ?: QrHit(raw, displayValue?.takeIf { it.isNotBlank() } ?: raw, null, raw)
}

/** Opens a link or app only on tap; if nothing can open it, the text is copied instead. */
internal fun openQrHit(context: Context, hit: QrHit, language: String) {
    val intent = hit.open ?: return copyQrText(context, hit.copyText, language)
    runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        .onFailure { copyQrText(context, hit.copyText, language) }
}

internal fun copyQrText(context: Context, text: String, language: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText("QR Code", text))
    // Android 13+ shows its own "Copied" confirmation.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        Toast.makeText(context, translateUi(language, "Copied to clipboard"), Toast.LENGTH_SHORT).show()
    }
}

/** Small white popup above the zoom buttons: the scanned content, Copy for plain text, and X. */
@Composable
internal fun QrResultPopup(hit: QrHit, onOpen: () -> Unit, onCopy: () -> Unit, onClose: () -> Unit) {
    Row(
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .widthIn(max = 520.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = hit.display,
            color = if (hit.open != null) Color(0xFF1A73E8) else BrandNavy,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            textDecoration = if (hit.open != null) TextDecoration.Underline else null,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f, fill = false)
                .then(if (hit.open != null) Modifier.clickable(onClick = onOpen) else Modifier)
                .padding(vertical = 8.dp)
        )
        if (hit.open == null) {
            Text(
                text = tr("Copy"),
                color = BrandNavy,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onCopy)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            )
        }
        Icon(
            imageVector = WtIcons.Close,
            contentDescription = tr("Close"),
            tint = BrandNavy,
            modifier = Modifier
                .padding(start = 2.dp)
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onClose)
                .padding(8.dp)
                .size(20.dp)
        )
    }
}
