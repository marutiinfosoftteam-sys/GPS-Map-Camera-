package com.example.gpsmapcamera.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.gpsmapcamera.ui.components.AppIcon
import com.example.gpsmapcamera.ui.components.AppIcons
import com.example.gpsmapcamera.ui.components.AppPopup
import com.example.gpsmapcamera.ui.components.GpsAppLogoBadge
import com.example.gpsmapcamera.ui.components.MapBackdropContainer
import com.example.gpsmapcamera.ui.components.PopupText
import com.example.gpsmapcamera.ui.localization.appStrings
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.BrandYellow
import com.example.gpsmapcamera.ui.theme.DividerLight
import com.example.gpsmapcamera.ui.theme.LinkBlue
import com.example.gpsmapcamera.ui.theme.OnBrandYellow
import com.example.gpsmapcamera.ui.theme.SuccessGreen
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import com.example.gpsmapcamera.ui.theme.SurfaceSubtle
import com.example.gpsmapcamera.ui.theme.TextSecondary
import com.example.gpsmapcamera.ui.theme.WarningAmber
import com.example.gpsmapcamera.ui.theme.isDarkPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PermissionScreen(
    onLocationPermissionGranted: () -> Unit = {},
    onPermissionsReady: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val strings = appStrings()
    val density = LocalDensity.current

    fun checkCamera() = ContextCompat.checkSelfPermission(
        context, Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED

    // Precise location only: "Approximate" can be kilometres off, so the stamp would show another
    // address. Asking again then brings up Android's "change to precise location" prompt.
    fun checkLocation() = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    var hasCamera by remember { mutableStateOf(checkCamera()) }
    var hasLocation by remember { mutableStateOf(checkLocation()) }
    var showSettingsHintDialog by remember { mutableStateOf(false) }
    var legalDialogTitle by remember { mutableStateOf<String?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasCamera = checkCamera()
                hasLocation = checkLocation()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        hasCamera = checkCamera()
        hasLocation = checkLocation()
        if (!hasCamera || !hasLocation) {
            showSettingsHintDialog = true
        }
    }

    fun requestMissingPermissions() {
        val toRequest = buildList {
            if (!hasCamera) add(Manifest.permission.CAMERA)
            if (!hasLocation) {
                add(Manifest.permission.ACCESS_FINE_LOCATION)
                add(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
        }
        if (toRequest.isNotEmpty()) {
            permissionLauncher.launch(toRequest.toTypedArray())
        } else {
            onPermissionsReady()
        }
    }

    LaunchedEffect(hasLocation) {
        if (hasLocation) {
            onLocationPermissionGranted()
        }
    }

    val bothGranted = hasCamera && hasLocation
    val dark = isDarkPalette

    // Staggered entrance animations for polished presentation
    val headerProgress = remember { Animatable(0f) }
    val frameProgress = remember { Animatable(0f) }
    val card1Progress = remember { Animatable(0f) }
    val card2Progress = remember { Animatable(0f) }
    val ctaProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { headerProgress.animateTo(1f, tween(380, easing = FastOutSlowInEasing)) }
        launch {
            delay(70L)
            frameProgress.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            delay(130L)
            card1Progress.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            delay(210L)
            card2Progress.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            delay(260L)
            ctaProgress.animateTo(1f, tween(360, easing = FastOutSlowInEasing))
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "permAmbientMotion")
    val radarPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "permRadarPulse"
    )
    val shimmerSweep by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, delayMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ctaShimmer"
    )

    val badgeRingColor by animateColorAsState(
        targetValue = if (bothGranted) SuccessGreen else BrandYellow,
        animationSpec = tween(400),
        label = "badgeRingColor"
    )
    val deviceFrameBorder by animateColorAsState(
        targetValue = if (bothGranted) {
            SuccessGreen.copy(alpha = 0.45f)
        } else if (dark) {
            Color(0xFF33415C)
        } else {
            Color(0xFFDCE5F2)
        },
        animationSpec = tween(350),
        label = "deviceFrameBorder"
    )

    MapBackdropContainer(showYellowSideBars = true) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(8.dp))

                // Animated header crest with pulsing signal halo
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        alpha = headerProgress.value
                        translationY = with(density) { ((1f - headerProgress.value) * 16f).dp.toPx() }
                    }
                ) {
                    Box(
                        modifier = Modifier.size(72.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val rOuter = (size.minDimension * 0.34f) + radarPulse * (size.minDimension * 0.16f)
                            drawCircle(
                                color = badgeRingColor.copy(alpha = (1f - radarPulse) * 0.45f),
                                radius = rOuter,
                                style = Stroke(width = 2.dp.toPx())
                            )
                            drawCircle(
                                color = badgeRingColor.copy(alpha = 0.14f),
                                radius = size.minDimension * 0.40f
                            )
                        }
                        GpsAppLogoBadge(size = 50.dp)
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = strings.enablePermissionsTitle,
                        color = BrandNavy,
                        fontSize = 23.sp,
                        lineHeight = 1.32.em,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.3).sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = strings.enablePermissionsSubtitle,
                        color = TextSecondary,
                        fontSize = 14.5.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                }

                Spacer(Modifier.height(22.dp))

                // Frosted Glass Phone Frame + Staggered Animated Permission Cards
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Surface(
                        color = SurfaceLight.copy(alpha = if (dark) 0.80f else 0.88f),
                        shape = RoundedCornerShape(30.dp),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth(0.78f)
                            .height(258.dp)
                            .graphicsLayer {
                                alpha = frameProgress.value
                                val s = 0.94f + frameProgress.value * 0.06f
                                scaleX = s
                                scaleY = s
                            }
                            .border(1.2.dp, deviceFrameBorder, RoundedCornerShape(30.dp))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(top = 16.dp, start = 18.dp, end = 18.dp)
                        ) {
                            // Modern dynamic island pill & live status indicator dots
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (dark) Color(0xFF1F2A40) else Color(0xFFEEF3FA))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (hasCamera) SuccessGreen else WarningAmber)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(44.dp)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (dark) Color(0xFF33415C) else Color(0xFFD5E0EE))
                                )
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (hasLocation) SuccessGreen else WarningAmber)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 56.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier.graphicsLayer {
                                alpha = card1Progress.value
                                translationY = with(density) { ((1f - card1Progress.value) * 20f).dp.toPx() }
                            }
                        ) {
                            PermissionItemCard(
                                iconType = "camera",
                                title = strings.cameraAccess,
                                description = strings.cameraAccessDesc,
                                isGranted = hasCamera,
                                allowedText = strings.allowed,
                                neededText = strings.needed,
                                radarPulse = radarPulse,
                                onClick = {
                                    if (!hasCamera) permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                                }
                            )
                        }
                        Box(
                            modifier = Modifier.graphicsLayer {
                                alpha = card2Progress.value
                                translationY = with(density) { ((1f - card2Progress.value) * 22f).dp.toPx() }
                            }
                        ) {
                            PermissionItemCard(
                                iconType = "location",
                                title = strings.locationAccess,
                                description = strings.locationAccessDesc,
                                isGranted = hasLocation,
                                allowedText = strings.allowed,
                                neededText = strings.needed,
                                radarPulse = radarPulse,
                                onClick = {
                                    if (!hasLocation) {
                                        permissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = ctaProgress.value
                        translationY = with(density) { ((1f - ctaProgress.value) * 14f).dp.toPx() }
                    }
            ) {
                // Terms & Privacy Policy links
                val legalText = buildAnnotatedString {
                    withStyle(SpanStyle(color = BrandNavy)) {
                        append("${strings.legalAgreementPrefix} ")
                    }
                    pushStringAnnotation(tag = "TOS", annotation = "tos")
                    withStyle(SpanStyle(color = LinkBlue, fontWeight = FontWeight.Medium)) {
                        append(strings.termsOfService)
                    }
                    pop()
                    withStyle(SpanStyle(color = BrandNavy)) {
                        append(" ${strings.legalAnd} ")
                    }
                    pushStringAnnotation(tag = "PRIVACY", annotation = "privacy")
                    withStyle(SpanStyle(color = LinkBlue, fontWeight = FontWeight.Medium)) {
                        append(strings.privacyPolicy)
                    }
                    pop()
                    withStyle(SpanStyle(color = BrandNavy)) { append(".") }
                }

                @Suppress("DEPRECATION")
                ClickableText(
                    text = legalText,
                    style = TextStyle(fontSize = 13.5.sp, textAlign = TextAlign.Center, lineHeight = 19.sp),
                    modifier = Modifier.padding(horizontal = 12.dp),
                    onClick = { offset ->
                        legalText.getStringAnnotations(tag = "TOS", start = offset, end = offset).firstOrNull()?.let {
                            legalDialogTitle = strings.termsOfService
                        }
                        legalText.getStringAnnotations(tag = "PRIVACY", start = offset, end = offset).firstOrNull()?.let {
                            legalDialogTitle = strings.privacyPolicy
                        }
                    }
                )

                Spacer(Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (bothGranted) onPermissionsReady() else requestMissingPermissions()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandYellow,
                        contentColor = OnBrandYellow
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 1.dp),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .drawWithContent {
                            drawContent()
                            val bandW = size.width * 0.28f
                            val startX = shimmerSweep * size.width - bandW
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.34f), Color.Transparent),
                                    startX = startX,
                                    endX = startX + bandW
                                )
                            )
                        }
                ) {
                    AnimatedContent(
                        targetState = bothGranted,
                        transitionSpec = {
                            (fadeIn(tween(240)) + scaleIn(initialScale = 0.94f, animationSpec = tween(240)))
                                .togetherWith(fadeOut(tween(180)) + scaleOut(targetScale = 0.96f, animationSpec = tween(180)))
                        },
                        label = "ctaLabelTransition"
                    ) { granted ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (granted) strings.openCamera else strings.allowPermissions,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (granted) {
                                Spacer(Modifier.width(8.dp))
                                Icon(AppIcons.ForwardArrow, contentDescription = null, tint = OnBrandYellow, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSettingsHintDialog && !bothGranted) {
        AppPopup(
            icon = AppIcon.Permissions,
            title = tr("Permissions Required"),
            onDismiss = { showSettingsHintDialog = false },
            primaryText = tr("Open Settings"),
            onPrimary = {
                showSettingsHintDialog = false
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
                context.startActivity(intent)
            }
        ) {
            PopupText(tr("Camera and Location permissions are needed to capture GPS-stamped photos. If Android blocked the prompt, please enable them in App Settings."))
        }
    }

    legalDialogTitle?.let { title ->
        val isPrivacyPolicy = title == strings.privacyPolicy
        AppPopup(
            icon = if (isPrivacyPolicy) AppIcon.Privacy else AppIcon.Terms,
            title = title,
            onDismiss = { legalDialogTitle = null },
            primaryText = tr("Got it"),
            onPrimary = { legalDialogTitle = null },
            secondaryText = null
        ) {
            PopupText(
                if (isPrivacyPolicy) {
                    "GPS Map Camera accesses your Camera and Location only while the app is open to render live location stamps, embed EXIF coordinates in photos you capture, and display saved locations on the map. All saved photos and custom locations stay on your device unless you choose to share or export them."
                } else {
                    "By using GPS Map Camera, you are responsible for verifying location accuracy when capturing field proof or documentation and complying with local privacy and photography regulations."
                }
            )
        }
    }
}

@Composable
private fun PermissionItemCard(
    iconType: String,
    title: String,
    description: String,
    isGranted: Boolean,
    allowedText: String,
    neededText: String,
    radarPulse: Float,
    onClick: () -> Unit
) {
    val cardBorder by animateColorAsState(
        targetValue = if (isGranted) SuccessGreen.copy(alpha = 0.50f) else DividerLight.copy(alpha = 0.85f),
        animationSpec = tween(320),
        label = "cardBorderColor"
    )
    val iconBg by animateColorAsState(
        targetValue = if (isGranted) {
            SuccessGreen.copy(alpha = 0.14f)
        } else {
            SurfaceSubtle
        },
        animationSpec = tween(320),
        label = "iconBgColor"
    )
    val cardElevation by animateDpAsState(
        targetValue = if (isGranted) 6.dp else 4.dp,
        animationSpec = tween(320),
        label = "cardElevation"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isGranted) 1.06f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "iconScale"
    )

    Surface(
        color = SurfaceLight,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = cardElevation,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.1.dp, cardBorder, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                if (iconType == "camera") {
                    Canvas(modifier = Modifier.size(28.dp)) {
                        val w = size.width
                        val h = size.height
                        if (!isGranted) {
                            drawCircle(
                                color = LinkBlue.copy(alpha = (1f - radarPulse) * 0.24f),
                                radius = (w * 0.48f) + radarPulse * (w * 0.25f),
                                style = Stroke(width = 1.4.dp.toPx())
                            )
                        }
                        // Sleek camera body
                        drawRoundRect(
                            color = Color(0xFF1E293B),
                            topLeft = Offset(w * 0.08f, h * 0.26f),
                            size = Size(w * 0.84f, h * 0.58f),
                            cornerRadius = CornerRadius(7f, 7f)
                        )
                        // Viewfinder bump
                        drawRoundRect(
                            color = Color(0xFF334155),
                            topLeft = Offset(w * 0.33f, h * 0.14f),
                            size = Size(w * 0.34f, h * 0.16f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                        // Brass shutter dot & lens ring
                        drawCircle(BrandYellow, radius = w * 0.045f, center = Offset(w * 0.78f, h * 0.37f))
                        drawCircle(Color.White, radius = w * 0.21f, center = Offset(w * 0.50f, h * 0.55f))
                        drawCircle(LinkBlue, radius = w * 0.145f, center = Offset(w * 0.50f, h * 0.55f))
                        drawCircle(Color(0xFF0F172A), radius = w * 0.07f, center = Offset(w * 0.50f, h * 0.55f))
                        drawCircle(Color.White.copy(alpha = 0.9f), radius = w * 0.03f, center = Offset(w * 0.45f, h * 0.50f))
                    }
                } else {
                    Canvas(modifier = Modifier.size(28.dp)) {
                        val w = size.width
                        val h = size.height
                        if (!isGranted) {
                            drawCircle(
                                color = Color(0xFFEF4444).copy(alpha = (1f - radarPulse) * 0.26f),
                                radius = (w * 0.44f) + radarPulse * (w * 0.28f),
                                style = Stroke(width = 1.4.dp.toPx())
                            )
                        }
                        // Folded map card + green park + glowing route
                        drawRoundRect(
                            color = Color(0xFFBFDBFE),
                            topLeft = Offset(w * 0.08f, h * 0.36f),
                            size = Size(w * 0.84f, h * 0.54f),
                            cornerRadius = CornerRadius(7f, 7f)
                        )
                        drawRoundRect(
                            color = Color(0xFF86EFAC),
                            topLeft = Offset(w * 0.13f, h * 0.44f),
                            size = Size(w * 0.34f, h * 0.36f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                        val routeLine = Path().apply {
                            moveTo(w * 0.14f, h * 0.78f)
                            cubicTo(w * 0.40f, h * 0.68f, w * 0.62f, h * 0.76f, w * 0.84f, h * 0.52f)
                        }
                        drawPath(routeLine, color = Color.White, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
                        // Precision teardrop pin above map
                        val pinPath = Path().apply {
                            moveTo(w * 0.54f, h * 0.54f)
                            cubicTo(w * 0.38f, h * 0.40f, w * 0.36f, h * 0.14f, w * 0.54f, h * 0.14f)
                            cubicTo(w * 0.72f, h * 0.14f, w * 0.70f, h * 0.40f, w * 0.54f, h * 0.54f)
                            close()
                        }
                        drawPath(pinPath, color = Color(0xFFEF4444))
                        drawCircle(Color.White, radius = w * 0.065f, center = Offset(w * 0.54f, h * 0.29f))
                    }
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Long translated titles wrap cleanly while the badge stays single-line
                    Text(
                        text = title,
                        color = BrandNavy,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    AnimatedContent(
                        targetState = isGranted,
                        transitionSpec = {
                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.82f, animationSpec = tween(220)))
                                .togetherWith(fadeOut(tween(160)) + scaleOut(targetScale = 0.85f, animationSpec = tween(160)))
                        },
                        label = "permBadgeTransition"
                    ) { granted ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (granted) SuccessGreen.copy(alpha = 0.12f)
                                    else WarningAmber.copy(alpha = 0.12f)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            if (granted) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(SuccessGreen),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(AppIcons.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                                }
                                Text(allowedText, color = SuccessGreen, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(WarningAmber),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("!", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Text(neededText, color = WarningAmber, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = description,
                    color = TextSecondary,
                    fontSize = 13.5.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
