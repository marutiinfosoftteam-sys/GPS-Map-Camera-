package com.example.gpsmapcamera.ui.screens

import com.example.gpsmapcamera.data.analytics.AppAnalytics
import com.example.gpsmapcamera.data.push.PushNotifications
import com.example.gpsmapcamera.ui.components.localizedSavedPlace
import com.example.gpsmapcamera.ui.components.AnimatedLogoLoader
import androidx.lifecycle.Observer
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CaptureRequest
import android.location.Location
import android.media.MediaActionSound
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.view.KeyEvent
import android.view.OrientationEventListener
import android.view.Surface
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.camera2.interop.Camera2CameraControl
import androidx.camera.camera2.interop.CaptureRequestOptions
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.UseCaseGroup
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.foundation.Image
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.gpsmapcamera.AppContainer
import com.example.gpsmapcamera.data.media.CapturedJpeg
import com.example.gpsmapcamera.data.media.FileNameGenerator
import com.example.gpsmapcamera.data.media.PhotoSaveRequest
import com.example.gpsmapcamera.data.media.StampContent
import com.example.gpsmapcamera.data.media.VideoStampEffect
import com.example.gpsmapcamera.data.model.AspectRatioOption
import com.example.gpsmapcamera.data.model.CameraMode
import com.example.gpsmapcamera.data.model.CameraSettingsState
import com.example.gpsmapcamera.data.model.CapturedMediaItem
import com.example.gpsmapcamera.data.model.DEFAULT_SUBFOLDER
import com.example.gpsmapcamera.data.model.SavedLocation
import com.example.gpsmapcamera.data.model.FlashMode
import com.example.gpsmapcamera.data.model.GridMode
import com.example.gpsmapcamera.data.model.LocationData
import com.example.gpsmapcamera.data.model.ScreenTapAction
import com.example.gpsmapcamera.data.model.SensorData
import com.example.gpsmapcamera.data.model.StampOrientationOption
import com.example.gpsmapcamera.data.model.StampPositionOption
import com.example.gpsmapcamera.data.model.StampTemplateConfig
import com.example.gpsmapcamera.data.model.VolumeButtonAction
import com.example.gpsmapcamera.ui.components.AppIcon
import com.example.gpsmapcamera.ui.components.AppIcons
import com.example.gpsmapcamera.ui.components.AppPopup
import com.example.gpsmapcamera.ui.components.LiveGpsStampOverlay
import com.example.gpsmapcamera.ui.components.PopupButton
import com.example.gpsmapcamera.ui.components.PopupButtonStyle
import com.example.gpsmapcamera.ui.components.PopupHeader
import com.example.gpsmapcamera.ui.components.PopupTextField
import com.example.gpsmapcamera.ui.components.SheetShape
import com.example.gpsmapcamera.ui.localization.appStrings
import com.example.gpsmapcamera.ui.localization.LocalUiLanguage
import com.example.gpsmapcamera.ui.localization.tr
import com.example.gpsmapcamera.ui.localization.translateUi
import com.example.gpsmapcamera.ui.theme.BadgeRed
import com.example.gpsmapcamera.ui.theme.BrandNavy
import com.example.gpsmapcamera.ui.theme.BrandYellow
import com.example.gpsmapcamera.ui.theme.CameraBg
import com.example.gpsmapcamera.ui.theme.DestructiveRed
import com.example.gpsmapcamera.ui.theme.DividerLight
import com.example.gpsmapcamera.ui.theme.LinkBlue
import com.example.gpsmapcamera.ui.theme.OnBrandYellow
import com.example.gpsmapcamera.ui.theme.SuccessGreen
import com.example.gpsmapcamera.ui.theme.SurfaceLight
import com.example.gpsmapcamera.ui.theme.SurfaceSubtle
import com.example.gpsmapcamera.ui.theme.TextSecondary
import com.example.gpsmapcamera.ui.theme.WarningAmber
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

@Composable
fun CameraScreen(
    container: AppContainer,
    volumeEvents: SharedFlow<Int> = remember { MutableSharedFlow() },
    onNavigateToEditAddress: () -> Unit,
    onNavigateToStorage: () -> Unit,
    onNavigateToFileName: () -> Unit,
    onNavigateToImageOnMap: () -> Unit,
    onNavigateToViewer: () -> Unit,
    onNavigateToTemplate: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToReports: () -> Unit = {},
    onNavigateToPermissions: () -> Unit
) {
    val context = LocalContext.current
    val language = LocalUiLanguage.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val strings = appStrings()

    // Null until the saved settings are read, so the camera is set up once with them instead of
    // first with the defaults and again a moment later.
    val storedCameraSettings by container.preferences.cameraSettings.collectAsState(initial = null)
    val cameraSettings: CameraSettingsState by remember { derivedStateOf { storedCameraSettings ?: CameraSettingsState() } }
    val cameraSettingsLoaded = storedCameraSettings != null
    val activeTemplate by container.preferences.activeTemplate.collectAsState(initial = StampTemplateConfig())
    val templateBadgeVisible by container.preferences.templateBadgeVisible.collectAsState(initial = true)
    val fileNameConfig by container.preferences.fileNameConfig.collectAsState(initial = com.example.gpsmapcamera.data.model.FileNameConfig())
    val storageFolder by container.preferences.storageFolderName.collectAsState(initial = "GPS Map Camera")
    val saveSubfolder by container.preferences.saveSubfolder.collectAsState(initial = DEFAULT_SUBFOLDER)
    // NOT_READ until the setting was read, so a photo can't be taken with the GPS address by mistake.
    val activeSavedIdOrNotRead by container.preferences.activeSavedLocationId.collectAsState(initial = NOT_READ_ID)
    val activeSavedId = activeSavedIdOrNotRead.takeIf { it != NOT_READ_ID }
    val savedLocationsLoaded by container.savedLocations.loaded.collectAsState()
    val savedLocations by container.savedLocations.locations.collectAsState(initial = emptyList())
    val detectedLocation by container.locationAndSensors.detectedLocation.collectAsState()
    val lastFixElapsedMs by container.locationAndSensors.lastFixElapsedMs.collectAsState()
    val needsLiveSensors = activeTemplate.showCompass ||
        activeTemplate.showMagneticField ||
        activeTemplate.showAzimuthBearing ||
        activeTemplate.showOrientationLabel ||
        cameraSettings.cameraLevelEnabled
    // Remember the flow: a new flow on every recomposition re-registered all sensors several
    // times a second and reset the readings to defaults each time.
    val sensorFlow = remember(container) { container.locationAndSensors.observeSensors() }
    val sensorData by if (needsLiveSensors) {
        // Stops with the screen, so sensors don't drain the battery in the background.
        sensorFlow.collectAsStateWithLifecycle(initialValue = SensorData())
    } else {
        remember { mutableStateOf(SensorData()) }
    }

    // The saved address picked in Edit Address is what the stamp shows; without one, the GPS address.
    val selectedSaved: SavedLocation? = remember(activeSavedId, savedLocations) {
        activeSavedId?.let { id -> savedLocations.firstOrNull { it.id == id } }
    }
    val savedPlace = localizedSavedPlace(container, remember(selectedSaved) { selectedSaved?.toLocationData() })
    val activeLocation: LocationData = remember(detectedLocation, savedPlace) {
        savedPlace?.copy(
            altitudeMeters = detectedLocation.altitudeMeters,
            hasAltitude = detectedLocation.hasAltitude,
            accuracyMeters = detectedLocation.accuracyMeters,
            isLiveFix = detectedLocation.isLiveFix
        ) ?: detectedLocation
    }

    var selectedMode by rememberSaveable { mutableStateOf(CameraMode.PHOTO) }
    LaunchedEffect(cameraSettings.showReportsTab) {
        if (!cameraSettings.showReportsTab && selectedMode == CameraMode.REPORTS) selectedMode = CameraMode.PHOTO
    }
    var showCameraMenuPopover by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var latestMedia by remember { mutableStateOf<CapturedMediaItem?>(null) }
    // Once Preview is tapped, a photo that finishes saving must not open anything on top of it.
    var openingPreview by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }
    var countdownRemaining by remember { mutableIntStateOf(0) }
    var currentTimeMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // CameraX handles
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val shutterSound = remember { MediaActionSound() }
    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }

    // QR Code Detection (Settings switch): live scanning in Photo mode only.
    val qrExecutor = remember { Executors.newSingleThreadExecutor() }
    val qrScanner = remember { newQrScanner() }
    var qrHit by remember { mutableStateOf<QrHit?>(null) }
    var qrDismissed by remember { mutableStateOf<String?>(null) }
    var qrLastSeenMs by remember { mutableLongStateOf(0L) }
    DisposableEffect(Unit) { onDispose { qrScanner.close(); qrExecutor.shutdown() } }
    val onQrResult: (QrHit?) -> Unit = { hit ->
        val now = SystemClock.elapsedRealtime()
        if (hit != null) {
            qrLastSeenMs = now
            if (hit.raw != qrDismissed) qrHit = hit
        } else if (now - qrLastSeenMs > 3000) {
            // A closed code shows again once it has been out of view for a few seconds.
            qrDismissed = null
        }
    }
    var activeRecording by remember { mutableStateOf<Recording?>(null) }
    var isRecordingVideo by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    var zoomRatio by remember { mutableFloatStateOf(1f) }
    var minZoomRatio by remember { mutableFloatStateOf(1f) }
    var maxZoomRatio by remember { mutableFloatStateOf(4f) }
    // "High" keeps the sensor's full detail; the other settings save space.
    val captureJpegQuality = if (cameraSettings.photoResolutionLabel == "High") 100 else 95
    val videoStamp = remember { VideoStampEffect(context) }
    var exposureRange by remember { mutableStateOf(-4..4) }
    var focusIndicatorPos by remember { mutableStateOf<Offset?>(null) }

    // Recording starts once the microphone question is answered, so the first video has sound too.
    var startRecordingAfterPermission by remember { mutableStateOf<(() -> Unit)?>(null) }
    val audioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        startRecordingAfterPermission?.invoke()
        startRecordingAfterPermission = null
    }

    // Android 9 and older save into public DCIM/Movies folders directly, which needs
    // WRITE_EXTERNAL_STORAGE at runtime (it is declared with maxSdkVersion 28 in the manifest).
    val legacyStoragePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(context, translateUi(language, "Storage permission is needed to save photos and videos"), Toast.LENGTH_LONG).show()
        }
    }
    // Push notifications (Android 13+): asked once, after the camera is open.
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> AppAnalytics.log("notification_permission", "granted" to granted) }
    LaunchedEffect(Unit) {
        delay(1500)
        if (PushNotifications.shouldAskPermission(context)) {
            PushNotifications.markPermissionAsked(context)
            notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    // The phone’s location is switched off: Android’s one-tap dialog turns it on, as in the reference app.
    val locationSwitchLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) container.locationAndSensors.restartLocationUpdates()
    }
    fun offerLocationSwitch() {
        if (locationSwitchOffered) return
        locationSwitchOffered = true
        scope.launch {
            container.locationAndSensors.locationSwitchRequest()?.let { sender ->
                runCatching { locationSwitchLauncher.launch(IntentSenderRequest.Builder(sender).build()) }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            legacyStoragePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }

    // Refresh initial saved locations & latest captured media + tick clock for live stamp
    LaunchedEffect(storageFolder) {
        container.savedLocations.refresh()
        latestMedia = newestMedia(container, storageFolder)
    }

    LaunchedEffect(isRecordingVideo) {
        container.locationAndSensors.startLocationUpdates()
        while (true) {
            currentTimeMs = System.currentTimeMillis()
            // Videos show a running clock; otherwise every few seconds is enough.
            delay(if (isRecordingVideo) 1_000L else 5_000L)
        }
    }

    LaunchedEffect(isRecordingVideo) {
        if (isRecordingVideo) {
            recordingSeconds = 0
            while (isRecordingVideo) {
                delay(1000L)
                recordingSeconds++
            }
        } else {
            recordingSeconds = 0
        }
    }

    LaunchedEffect(focusIndicatorPos) {
        if (focusIndicatorPos != null) {
            delay(1200L)
            focusIndicatorPos = null
        }
    }

    // Re-check permissions on resume
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // Both are needed: Android may have restarted the app after a permission was
                // taken away in the phone’s settings, straight onto this screen.
                if (!container.locationAndSensors.hasCameraPermission() ||
                    !container.locationAndSensors.hasLocationPermission()
                ) {
                    onNavigateToPermissions()
                } else {
                    container.locationAndSensors.startLocationUpdates()
                    offerLocationSwitch()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            activeRecording?.stop()
            // In video mode CameraX would reuse the released stamp, and crash, when this screen is opened again.
            if (videoCapture != null) runCatching { ProcessCameraProvider.getInstance(context).get().unbindAll() }
            cameraExecutor.shutdown()
            videoStamp.release()
            shutterSound.release()
        }
    }

    val mapImage by produceState(
        initialValue = container.staticMaps.cached(activeLocation, activeTemplate.mapType),
        activeLocation.latitude, activeLocation.longitude, activeTemplate.mapType
    ) {
        value = container.staticMaps.load(activeLocation, activeTemplate.mapType)
    }

    fun currentStamp(timestampMs: Long): StampContent? = if (!cameraSettings.showStampOverlay) null else StampContent(
        location = activeLocation,
        sensors = sensorData,
        template = activeTemplate,
        note = cameraSettings.customNote,
        branding = cameraSettings.branding,
        timestampMs = timestampMs,
        showAppBadge = cameraSettings.showAppLogoOnStamp,
        cameraIndicator = when {
            !cameraSettings.showCameraIndicatorOnStamp -> null
            cameraSettings.lensFacingBack -> "Rear Cam"
            else -> "Front Cam"
        },
        mapImage = mapImage
    )
    SideEffect { videoStamp.content = currentStamp(currentTimeMs) }

    // Keep photos and videos upright however the phone is held, even with screen rotation locked.
    var heldRotation by remember { mutableIntStateOf(Surface.ROTATION_0) }
    DisposableEffect(context) {
        val listener = object : OrientationEventListener(context) {
            override fun onOrientationChanged(degrees: Int) {
                if (degrees == ORIENTATION_UNKNOWN) return
                heldRotation = when (degrees) {
                    in 60..120 -> Surface.ROTATION_270
                    in 150..210 -> Surface.ROTATION_180
                    in 240..300 -> Surface.ROTATION_90
                    in 0..30, in 330..359 -> Surface.ROTATION_0
                    else -> heldRotation
                }
            }
        }
        listener.enable()
        onDispose { listener.disable() }
    }
    val outputRotation = when (cameraSettings.stampOrientation) {
        StampOrientationOption.AUTOMATIC -> heldRotation
        StampOrientationOption.PORTRAIT -> Surface.ROTATION_0
        StampOrientationOption.LANDSCAPE ->
            if (heldRotation == Surface.ROTATION_270) Surface.ROTATION_270 else Surface.ROTATION_90
    }
    LaunchedEffect(outputRotation, imageCapture, videoCapture, isRecordingVideo) {
        imageCapture?.targetRotation = outputRotation
        if (!isRecordingVideo) videoCapture?.targetRotation = outputRotation
    }

    // Last picture of the camera, shown while it switches between photo and video, so the screen
    // doesn't go black in between.
    var frozenFrame by remember { mutableStateOf<ImageBitmap?>(null) }
    var frozenSawRestart by remember { mutableStateOf(false) }
    fun holdLastFrame() {
        frozenFrame = runCatching { previewView?.bitmap?.asImageBitmap() }.getOrNull()
        frozenSawRestart = false
    }
    LaunchedEffect(frozenFrame) {
        if (frozenFrame != null) {
            delay(FROZEN_FRAME_LIMIT_MS)
            frozenFrame = null
        }
    }

    // Raised when the camera did not start, to set it up again.
    var bindAttempt by remember { mutableIntStateOf(0) }
    // True while the preview actually shows camera frames.
    var previewStreaming by remember { mutableStateOf(false) }

    // Bind CameraX whenever previewView, lensFacing, aspectRatio, or video mode changes
    LaunchedEffect(
        cameraSettingsLoaded,
        bindAttempt,
        previewView,
        cameraSettings.lensFacingBack,
        cameraSettings.aspectRatio,
        cameraSettings.videoQualityLabel,
        captureJpegQuality,
        selectedMode == CameraMode.VIDEO,
        cameraSettings.qrCodeDetectionEnabled
    ) {
        val pv = previewView ?: return@LaunchedEffect
        if (!cameraSettingsLoaded) return@LaunchedEffect
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            runCatching {
                val cameraProvider = providerFuture.get()
                cameraProvider.unbindAll()

                val selector = if (cameraSettings.lensFacingBack) {
                    CameraSelector.DEFAULT_BACK_CAMERA
                } else {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                }

                val ratioStrategy = when (cameraSettings.aspectRatio) {
                    AspectRatioOption.RATIO_16_9, AspectRatioOption.FULL -> AspectRatioStrategy.RATIO_16_9_FALLBACK_AUTO_STRATEGY
                    else -> AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY
                }
                val resolutionSelector = ResolutionSelector.Builder()
                    .setAspectRatioStrategy(ratioStrategy)
                    .build()

                val previewUseCase = Preview.Builder()
                    .setResolutionSelector(resolutionSelector)
                    .build()
                    .also { it.surfaceProvider = pv.surfaceProvider }

                if (selectedMode == CameraMode.VIDEO) {
                    val recorder = Recorder.Builder()
                        .setQualitySelector(videoQualitySelectorFor(cameraSettings.videoQualityLabel))
                        .build()
                    val vidUseCase = VideoCapture.withOutput(recorder)
                    val cam = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        selector,
                        UseCaseGroup.Builder()
                            .addUseCase(previewUseCase)
                            .addUseCase(vidUseCase)
                            .addEffect(videoStamp.effect)
                            .build()
                    )
                    boundCamera = cam
                    videoCapture = vidUseCase
                    imageCapture = null
                } else {
                    val imgUseCase = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .setJpegQuality(captureJpegQuality)
                        .setResolutionSelector(resolutionSelector)
                        .setFlashMode(
                            when (cameraSettings.flashMode) {
                                FlashMode.ON -> ImageCapture.FLASH_MODE_ON
                                FlashMode.AUTO -> ImageCapture.FLASH_MODE_AUTO
                                else -> ImageCapture.FLASH_MODE_OFF
                            }
                        )
                        .build()
                    val qrUseCase = if (cameraSettings.qrCodeDetectionEnabled) {
                        qrAnalysisUseCase(qrScanner, qrExecutor, onQrResult)
                    } else {
                        qrHit = null
                        null
                    }
                    val cam = runCatching {
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            selector,
                            *listOfNotNull(previewUseCase, imgUseCase, qrUseCase).toTypedArray()
                        )
                    }.getOrElse { err ->
                        // A camera that can't add frame analysis keeps working without QR scanning.
                        if (qrUseCase == null) throw err
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(lifecycleOwner, selector, previewUseCase, imgUseCase)
                    }
                    boundCamera = cam
                    imageCapture = imgUseCase
                    videoCapture = null
                }

                boundCamera?.cameraInfo?.zoomState?.value?.let { z ->
                    minZoomRatio = z.minZoomRatio
                    maxZoomRatio = z.maxZoomRatio
                    zoomRatio = z.zoomRatio
                }
                boundCamera?.cameraInfo?.exposureState?.let { exp ->
                    if (exp.isExposureCompensationSupported) {
                        exposureRange = exp.exposureCompensationRange.lower..exp.exposureCompensationRange.upper
                        val clampedEv = cameraSettings.exposureIndex.coerceIn(exposureRange)
                        boundCamera?.cameraControl?.setExposureCompensationIndex(clampedEv)
                    }
                }
                cameraError = null
            }.onFailure { err ->
                cameraError = err.localizedMessage ?: translateUi(language, "Camera Unavailable")
            }
        }, ContextCompat.getMainExecutor(context))
    }

    // True until the camera delivers its first picture (no loading screen is shown; it only keeps
    // a video from starting too early). The time limit covers phones that do not report this.
    var cameraStarting by remember { mutableStateOf(true) }
    DisposableEffect(previewView, lifecycleOwner) {
        val state = previewView?.previewStreamState
        val observer = Observer<PreviewView.StreamState> {
            previewStreaming = it == PreviewView.StreamState.STREAMING
            // The held picture stays until the camera shows pictures again after the switch.
            if (!previewStreaming) frozenSawRestart = true else if (frozenSawRestart) frozenFrame = null
            cameraStarting = it != PreviewView.StreamState.STREAMING
        }
        state?.observe(lifecycleOwner, observer)
        onDispose { state?.removeObserver(observer) }
    }
    LaunchedEffect(cameraStarting) {
        if (cameraStarting) {
            delay(CAMERA_START_LIMIT_MS)
            cameraStarting = false
        }
    }
    // A busy phone can miss CameraX's time limit for setting up the camera; the picture then stays
    // black and videos fail. Setting the camera up again fixes that.
    var startRetries by remember { mutableIntStateOf(0) }
    LaunchedEffect(previewStreaming, bindAttempt, previewView, cameraError) {
        if (previewStreaming) {
            startRetries = 0
            return@LaunchedEffect
        }
        if (previewView == null || cameraError != null) return@LaunchedEffect
        delay(CAMERA_RETRY_AFTER_MS)
        val visible = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        if (!previewStreaming && visible && !isRecordingVideo && startRetries < CAMERA_MAX_RETRIES) {
            startRetries++
            bindAttempt++
        }
    }

    // Without internet the app doesn't work: a running video is ended, and what was filmed is saved.
    val isOnline by container.internet.isOnline.collectAsState()
    LaunchedEffect(isOnline) {
        if (!isOnline) activeRecording?.stop()
    }

    // Apply flash / torch changes reactively
    LaunchedEffect(cameraSettings.flashMode, boundCamera, imageCapture) {
        boundCamera?.cameraControl?.enableTorch(cameraSettings.flashMode == FlashMode.TORCH)
        imageCapture?.flashMode = when (cameraSettings.flashMode) {
            FlashMode.ON -> ImageCapture.FLASH_MODE_ON
            FlashMode.AUTO -> ImageCapture.FLASH_MODE_AUTO
            else -> ImageCapture.FLASH_MODE_OFF
        }
    }

    LaunchedEffect(cameraSettings.whiteBalanceAuto, boundCamera) {
        boundCamera?.let { setDaylightWhiteBalance(it, enabled = !cameraSettings.whiteBalanceAuto) }
    }

    fun applyZoom(targetZoom: Float) {
        val clamped = targetZoom.coerceIn(minZoomRatio, maxZoomRatio)
        zoomRatio = clamped
        boundCamera?.cameraControl?.setZoomRatio(clamped)
    }

    /** Never stamp a place the user is not at: wait for a real fix unless a saved address is chosen. */
    fun hasUsableLocation(): Boolean {
        val selectedStillLoading = activeSavedIdOrNotRead == NOT_READ_ID ||
            (activeSavedId != null && selectedSaved == null && !savedLocationsLoaded)
        if (selectedStillLoading) {
            Toast.makeText(context, translateUi(language, "Loading your saved address…"), Toast.LENGTH_SHORT).show()
            return false
        }
        if (detectedLocation.isLiveFix) return true
        container.locationAndSensors.startLocationUpdates()
        Toast.makeText(
            context,
            translateUi(language, "Getting your GPS location… Make sure location is on, or pick a saved address."),
            Toast.LENGTH_LONG
        ).show()
        return false
    }

    fun executePhotoCapture(shareImmediately: Boolean) {
        val cap = imageCapture ?: run {
            Toast.makeText(context, translateUi(language, "Camera not ready"), Toast.LENGTH_SHORT).show()
            return
        }
        if (isCapturing) return

        if (!hasUsableLocation()) return

        // Busy from the first tap, so tapping again during the countdown doesn't take extra photos.
        isCapturing = true
        scope.launch {
            try {
                countdownRemaining = cameraSettings.timerSeconds
                while (countdownRemaining > 0) {
                    delay(1000L)
                    countdownRemaining--
                    if (!container.internet.isOnline.value) throw CancellationException("No internet")
                }
            } catch (e: CancellationException) {
                isCapturing = false
                throw e
            }

            if (cameraSettings.shutterSoundEnabled) {
                runCatching { shutterSound.play(MediaActionSound.SHUTTER_CLICK) }
            }

            // Everything printed on the photo is fixed at this moment.
            val captureTime = System.currentTimeMillis()
            val settings = cameraSettings
            val location = activeLocation
            val stamp = currentStamp(captureTime)
            val nameConfig = fileNameConfig
            val folder = storageFolder
            val saveFolder = "$storageFolder/$saveSubfolder"
            val appContext = context.applicationContext

            cap.takePicture(
                cameraExecutor,
                object : ImageCapture.OnImageCapturedCallback() {
                    override fun onCaptureSuccess(image: ImageProxy) {
                        val jpeg = runCatching {
                            image.use {
                                val buffer = it.planes[0].buffer
                                CapturedJpeg(
                                    bytes = ByteArray(buffer.remaining()).also { bytes -> buffer.get(bytes) },
                                    rotationDegrees = it.imageInfo.rotationDegrees,
                                    mirror = !settings.lensFacingBack && settings.mirrorFrontCamera,
                                    cropSquare = settings.aspectRatio == AspectRatioOption.RATIO_1_1
                                )
                            }
                        }
                        container.appScope.launch {
                            // Stamping and saving continue in the background: the next photo can be
                            // taken right away, and leaving this screen doesn't lose the last one.
                            isCapturing = false
                            try {
                                val seq = container.preferences.incrementFileSequence()
                                val savedUri = container.photoProcessor.save(
                                    PhotoSaveRequest(
                                        jpeg = jpeg.getOrThrow(),
                                        location = location,
                                        timestampMs = captureTime,
                                        baseFileName = FileNameGenerator.buildBaseName(
                                            config = nameConfig,
                                            location = location,
                                            note = settings.customNote,
                                            timestampMs = captureTime,
                                            sequenceOverride = seq
                                        ),
                                        folderName = saveFolder,
                                        jpegQuality = jpegQualityFor(settings.photoResolutionLabel),
                                        stamp = stamp,
                                        saveOriginalCopy = settings.saveOriginalCopy,
                                        preferSdCard = settings.saveToSdCard
                                    )
                                )
                                latestMedia = newestMedia(container, folder)
                                AppAnalytics.log("photo_captured", "saved" to (savedUri != null))
                                val screenVisible = !openingPreview &&
                                    lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
                                when {
                                    savedUri == null -> Toast.makeText(
                                        appContext,
                                        translateUi(language, "Couldn't save the photo. Check storage space and permissions."),
                                        Toast.LENGTH_LONG
                                    ).show()
                                    screenVisible && (shareImmediately || settings.quickShareAfterCapture) ->
                                        shareMediaUri(context, savedUri, "image/jpeg")
                                    else -> Toast.makeText(appContext, translateUi(language, "Photo saved"), Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                AppAnalytics.nonFatal(e, "photo_save")
                                Toast.makeText(appContext, "Capture failed: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }

                    override fun onError(exception: ImageCaptureException) {
                        container.appScope.launch {
                            isCapturing = false
                            Toast.makeText(appContext, "Capture error: ${exception.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            )
        }
    }

    fun startVideoRecording() {
        val vidCap = videoCapture ?: return
        // Recording before the camera delivers pictures only produces an empty, failed video.
        if (cameraStarting) {
            Toast.makeText(context, translateUi(language, "Camera is starting, please wait"), Toast.LENGTH_SHORT).show()
            return
        }
        val appContext = context.applicationContext
        val withAudio = cameraSettings.videoWithVoice && ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        val settings = cameraSettings
        val location = activeLocation
        val nameConfig = fileNameConfig
        val folder = storageFolder
        val saveFolder = "$storageFolder/$saveSubfolder"
        val startTime = System.currentTimeMillis()
        val tempVideo = File(context.cacheDir, "vid_$startTime.mp4")
        val outputOptions = FileOutputOptions.Builder(tempVideo).apply {
            if (location.hasCoordinates) {
                setLocation(Location("gps").apply {
                    latitude = location.latitude
                    longitude = location.longitude
                })
            }
        }.build()

        try {
            currentTimeMs = startTime
            isRecordingVideo = true
            activeRecording = vidCap.output.prepareRecording(context, outputOptions)
                .let { if (withAudio) it.withAudioEnabled() else it }
                .start(ContextCompat.getMainExecutor(context)) { event ->
                    if (event is VideoRecordEvent.Finalize) {
                        isRecordingVideo = false
                        activeRecording = null
                        // Leaving the app ends the recording, but what was filmed so far is complete.
                        val usable = !event.hasError() || event.error == VideoRecordEvent.Finalize.ERROR_SOURCE_INACTIVE
                        container.appScope.launch {
                            try {
                                if (!usable) {
                                    Toast.makeText(appContext, translateUi(language, "Video recording error"), Toast.LENGTH_SHORT).show()
                                    return@launch
                                }
                                val seq = container.preferences.incrementFileSequence()
                                val saved = container.mediaStorage.saveVideoFile(
                                    sourceFile = tempVideo,
                                    baseFileName = "VID_" + FileNameGenerator.buildBaseName(
                                        config = nameConfig,
                                        location = location,
                                        note = settings.customNote,
                                        timestampMs = startTime,
                                        sequenceOverride = seq
                                    ),
                                    folderName = saveFolder,
                                    location = location,
                                    preferSdCard = settings.saveToSdCard
                                )
                                latestMedia = newestMedia(container, folder)
                                AppAnalytics.log("video_captured", "saved" to (saved != null))
                                Toast.makeText(
                                    appContext,
                                    translateUi(
                                        language,
                                        if (saved != null) "Video saved" else "Couldn't save the video. Check storage space and permissions."
                                    ),
                                    Toast.LENGTH_SHORT
                                ).show()
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                AppAnalytics.nonFatal(e, "video_save")
                                Toast.makeText(appContext, "Couldn't save the video: ${e.message}", Toast.LENGTH_LONG).show()
                            } finally {
                                tempVideo.delete()
                            }
                        }
                    }
                }
        } catch (e: Exception) {
            AppAnalytics.nonFatal(e, "camera")
            // e.g. SecurityException if audio permission was revoked, or IllegalStateException
            // if the recorder is busy.
            isRecordingVideo = false
            activeRecording = null
            tempVideo.delete()
            Toast.makeText(context, "Couldn't start recording: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    fun toggleVideoRecording() {
        if (isRecordingVideo) {
            activeRecording?.stop()
            return
        }
        if (!hasUsableLocation()) return
        val needsMicrophone = cameraSettings.videoWithVoice && ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) != PackageManager.PERMISSION_GRANTED
        if (needsMicrophone) {
            startRecordingAfterPermission = ::startVideoRecording
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        } else {
            startVideoRecording()
        }
    }

    /** Preview: the viewer with every photo and video, newest first. */
    fun openPreview() {
        if (openingPreview) return
        openingPreview = true
        scope.launch {
            val media = container.mediaStorage.queryCapturedMedia(storageFolder).filter { !it.isReportPdf }
            if (media.isEmpty()) {
                Toast.makeText(context, translateUi(language, "No Media Captured Yet"), Toast.LENGTH_SHORT).show()
                openingPreview = false
                return@launch
            }
            container.viewerSession = ViewerSession(container.mediaStorage.withLocations(media), 0)
            onNavigateToViewer()
        }
    }

    fun onShutterClicked() {
        if (!container.internet.isOnline.value) return
        when (selectedMode) {
            CameraMode.PHOTO -> executePhotoCapture(shareImmediately = false)
            CameraMode.SHARE_PHOTO -> executePhotoCapture(shareImmediately = true)
            CameraMode.VIDEO -> toggleVideoRecording()
            CameraMode.REPORTS -> onNavigateToReports()
        }
    }

    LaunchedEffect(volumeEvents, cameraSettings.volumeButtonAction, selectedMode) {
        volumeEvents.collect { keyCode ->
            when (cameraSettings.volumeButtonAction) {
                VolumeButtonAction.PHOTO_CAPTURE -> onShutterClicked()
                VolumeButtonAction.ZOOM -> {
                    val step = if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) 0.25f else -0.25f
                    applyZoom(zoomRatio + step)
                }
                VolumeButtonAction.SYSTEM_VOLUME -> Unit
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CameraBg)
            .safeDrawingPadding()
    ) {
        val isLandscape = maxWidth > maxHeight

        val topBarControls: @Composable (Boolean) -> Unit = { vertical ->
            CameraTopControlsBar(
                vertical = vertical,
                flashMode = cameraSettings.flashMode,
                onAspectGridTimerClick = { if (!isRecordingVideo) showCameraMenuPopover = !showCameraMenuPopover },
                onFlashCycleClick = {
                    val nextFlash = when (cameraSettings.flashMode) {
                        FlashMode.OFF -> FlashMode.ON
                        FlashMode.ON -> FlashMode.AUTO
                        FlashMode.AUTO -> FlashMode.TORCH
                        FlashMode.TORCH -> FlashMode.OFF
                    }
                    scope.launch {
                        container.preferences.updateCameraSettings { it.copy(flashMode = nextFlash) }
                    }
                },
                onImageOnMapClick = onNavigateToImageOnMap,
                onFlipCameraClick = {
                    if (!isRecordingVideo) scope.launch {
                        container.preferences.updateCameraSettings { it.copy(lensFacingBack = !it.lensFacingBack) }
                    }
                },
                onStorageClick = onNavigateToStorage,
                onSettingsClick = onNavigateToSettings
            )
        }

        // In video mode the picture fills the screen, as in the reference app; the stamp then sits at
        // the very bottom, under the mode tabs and buttons, and the zoom buttons above it.
        val fullFrameVideo = selectedMode == CameraMode.VIDEO && !isLandscape
        val viewfinderSection: @Composable (Modifier) -> Unit = { mod ->
            BoxWithConstraints(
                modifier = mod.background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                val boxRatio = if (maxHeight > 0.dp) (maxWidth.value / maxHeight.value).coerceAtLeast(0.1f) else 0.75f
                val targetRatio = when (cameraSettings.aspectRatio) {
                    AspectRatioOption.RATIO_1_1 -> 1f
                    AspectRatioOption.RATIO_4_3 -> if (isLandscape) 4f / 3f else 3f / 4f
                    AspectRatioOption.RATIO_16_9 -> if (isLandscape) 16f / 9f else 9f / 16f
                    AspectRatioOption.FULL -> boxRatio
                }
                // Short edge of the visible picture, which the stamp is sized by.
                val pictureEdge = when {
                    fullFrameVideo || cameraSettings.aspectRatio == AspectRatioOption.FULL -> minOf(maxWidth, maxHeight)
                    boxRatio > targetRatio -> minOf(maxHeight * targetRatio, maxHeight)
                    else -> minOf(maxWidth, maxWidth / targetRatio)
                }
                val aspectModifier = when {
                    fullFrameVideo || cameraSettings.aspectRatio == AspectRatioOption.FULL -> Modifier.fillMaxSize()
                    boxRatio > targetRatio -> Modifier.fillMaxHeight().aspectRatio(targetRatio)
                    else -> Modifier.fillMaxWidth().aspectRatio(targetRatio)
                }

                Box(
                    modifier = aspectModifier
                        .clip(RoundedCornerShape(4.dp))
                        .pointerInput(Unit) {
                            detectTransformGestures { _, _, zoom, _ ->
                                if (zoom != 1f) applyZoom(zoomRatio * zoom)
                            }
                        }
                        .pointerInput(previewView, boundCamera, cameraSettings.screenTapAction, cameraSettings.manualFocus, isRecordingVideo) {
                            detectTapGestures(
                                // Double tap switches between the rear and the selfie camera, like the flip button.
                                onDoubleTap = {
                                    if (!isRecordingVideo) scope.launch {
                                        container.preferences.updateCameraSettings { it.copy(lensFacingBack = !it.lensFacingBack) }
                                    }
                                }
                            ) { offset ->
                                when (cameraSettings.screenTapAction) {
                                    ScreenTapAction.FOCUS -> {
                                        focusIndicatorPos = offset
                                        val pv = previewView ?: return@detectTapGestures
                                        val factory = pv.meteringPointFactory
                                        val point = factory.createPoint(offset.x, offset.y)
                                        // Manual focus stays where it was tapped; auto focus resumes by itself.
                                        val action = FocusMeteringAction.Builder(point)
                                            .apply { if (cameraSettings.manualFocus) disableAutoCancel() }
                                            .build()
                                        boundCamera?.cameraControl?.startFocusAndMetering(action)
                                    }
                                    ScreenTapAction.CAPTURE -> onShutterClicked()
                                    ScreenTapAction.OFF -> Unit
                                }
                            }
                        }
                ) {
                    AndroidView(
                        factory = { ctx ->
                            PreviewView(ctx).apply {
                                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                                previewView = this
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                    frozenFrame?.let { frame ->
                        Image(
                            bitmap = frame,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    if (cameraError != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF0E131D)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cameraError ?: tr("Camera Unavailable"),
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                    }

                    // Grid lines
                    if (cameraSettings.gridMode != GridMode.OFF) {
                        CameraGridOverlay(cameraSettings.gridMode)
                    }

                    // Spirit level horizon line when Camera Level is enabled
                    if (cameraSettings.cameraLevelEnabled) {
                        val displayDegrees = (LocalView.current.display?.rotation ?: 0) * 90
                        val tilt = ((sensorData.rollDegrees - displayDegrees + 540f) % 360f) - 180f
                        val levelColor = if (kotlin.math.abs(tilt) < 1f) SuccessGreen else BrandYellow
                        Canvas(modifier = Modifier.fillMaxSize().rotate(tilt)) {
                            val cy = size.height / 2f
                            drawLine(levelColor.copy(alpha = 0.85f), Offset(size.width * 0.30f, cy), Offset(size.width * 0.44f, cy), strokeWidth = 2.dp.toPx())
                            drawLine(levelColor.copy(alpha = 0.85f), Offset(size.width * 0.56f, cy), Offset(size.width * 0.70f, cy), strokeWidth = 2.dp.toPx())
                            drawCircle(levelColor, radius = 4.dp.toPx(), center = Offset(size.width / 2f, cy))
                        }
                    }

                    // Vertical Brightness / Exposure Slider matching Screenshot H without overlapping stamp
                    val isStampTop = cameraSettings.showStampOverlay &&
                        activeTemplate.stampPosition == StampPositionOption.TOP
                    ExposureVerticalSlider(
                        exposureIndex = cameraSettings.exposureIndex,
                        range = exposureRange,
                        onChange = { nextIdx ->
                            boundCamera?.cameraControl?.setExposureCompensationIndex(nextIdx)
                            scope.launch {
                                container.preferences.updateCameraSettings { it.copy(exposureIndex = nextIdx) }
                            }
                        },
                        sliderHeight = if (isLandscape) 96.dp else 140.dp,
                        modifier = Modifier
                            .align(if (isStampTop) Alignment.BottomEnd else Alignment.TopEnd)
                            .padding(
                                end = 10.dp,
                                top = if (isStampTop) 0.dp else if (isLandscape) 10.dp else 52.dp,
                                bottom = if (isStampTop) 68.dp else 0.dp
                            )
                    )

                    GpsAccuracyIndicator(
                        location = detectedLocation,
                        usingSavedAddress = activeLocation !== detectedLocation,
                        hasSignal = detectedLocation.isLiveFix &&
                            SystemClock.elapsedRealtime() - lastFixElapsedMs < GPS_SIGNAL_LOST_MS,
                        clockMs = currentTimeMs,
                        modifier = Modifier
                            .align(if (isStampTop) Alignment.BottomStart else Alignment.TopStart)
                            .padding(start = 10.dp, top = 10.dp, bottom = 12.dp)
                    )

                    // Tap-to-focus ring
                    focusIndicatorPos?.let { pos ->
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = BrandYellow,
                                radius = 34.dp.toPx(),
                                center = pos,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                            )
                        }
                    }

                    // Countdown badge
                    if (countdownRemaining > 0) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = countdownRemaining.toString(),
                                color = BrandYellow,
                                fontSize = 68.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    // Recording indicator
                    if (isRecordingVideo) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 12.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xB8000000))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(DestructiveRed)
                            )
                            val mm = recordingSeconds / 60
                            val ss = recordingSeconds % 60
                            Text(
                                text = String.format(Locale.US, "%02d:%02d", mm, ss),
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Compact camera options box, five options per row
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showCameraMenuPopover,
                        // Above the stamp, which is drawn later.
                        modifier = Modifier.align(Alignment.TopCenter).zIndex(1f)
                    ) {
                        CameraQuickOptionsGrid(
                            settings = cameraSettings,
                            onUpdate = { transform ->
                                scope.launch { container.preferences.updateCameraSettings(transform) }
                            },
                            onAddTextClick = {
                                showCameraMenuPopover = false
                                showNoteDialog = true
                            }
                        )
                    }

                    // Live GPS Stamp Card (Top or Bottom position) + Zoom Pills
                    if (cameraSettings.showStampOverlay && activeTemplate.stampPosition == StampPositionOption.TOP) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(modifier = Modifier.widthIn(max = 640.dp)) {
                                LiveGpsStampOverlay(
                                    location = activeLocation,
                                    sensors = sensorData,
                                    template = activeTemplate,
                                    note = cameraSettings.customNote,
                                    timestampMs = currentTimeMs,
                                    showBadgeOverride = cameraSettings.showAppLogoOnStamp,
                                    showCameraIndicator = cameraSettings.showCameraIndicatorOnStamp,
                                    isFrontCamera = !cameraSettings.lensFacingBack,
                                    branding = cameraSettings.branding,
                                    pictureWidth = pictureEdge,
                                    compact = isLandscape
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (fullFrameVideo) {
                            ZoomSelectorPills(
                                currentZoom = zoomRatio,
                                minZoom = minZoomRatio,
                                maxZoom = maxZoomRatio,
                                onSelectZoom = { applyZoom(it) }
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                        if (cameraSettings.showStampOverlay && activeTemplate.stampPosition != StampPositionOption.TOP) {
                            Box(modifier = Modifier.widthIn(max = 640.dp)) {
                                LiveGpsStampOverlay(
                                    location = activeLocation,
                                    sensors = sensorData,
                                    template = activeTemplate,
                                    note = cameraSettings.customNote,
                                    timestampMs = currentTimeMs,
                                    showBadgeOverride = cameraSettings.showAppLogoOnStamp,
                                    showCameraIndicator = cameraSettings.showCameraIndicatorOnStamp,
                                    isFrontCamera = !cameraSettings.lensFacingBack,
                                    branding = cameraSettings.branding,
                                    pictureWidth = pictureEdge,
                                    compact = isLandscape
                                )
                            }
                            if (!fullFrameVideo) Spacer(Modifier.height(6.dp))
                        }

                        // Zoom Pill Row (1x / 2x matching Camera Screenshot #7)
                        if (!fullFrameVideo) {
                            val shownQr = qrHit?.takeIf { cameraSettings.qrCodeDetectionEnabled && selectedMode == CameraMode.PHOTO }
                            if (shownQr != null) {
                                QrResultPopup(
                                    hit = shownQr,
                                    onOpen = { openQrHit(context, shownQr, language) },
                                    onCopy = { copyQrText(context, shownQr.copyText, language) },
                                    onClose = { qrDismissed = shownQr.raw; qrHit = null }
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                            ZoomSelectorPills(
                                currentZoom = zoomRatio,
                                minZoom = minZoomRatio,
                                maxZoom = maxZoomRatio,
                                onSelectZoom = { applyZoom(it) }
                            )
                        }
                    }
                }
            }
        }

        val modeLabels = buildList {
            add(CameraMode.SHARE_PHOTO to strings.modeSharePhoto)
            add(CameraMode.PHOTO to strings.modePhoto)
            add(CameraMode.VIDEO to strings.modeVideo)
            if (cameraSettings.showReportsTab) add(CameraMode.REPORTS to strings.modeReports)
        }
        if (isLandscape) {
            Row(modifier = Modifier.fillMaxSize()) {
                topBarControls(true)
                viewfinderSection(Modifier.weight(1f).fillMaxHeight())
                CameraBottomControlsColumn(
                    selectedMode = selectedMode,
                    isRecordingVideo = isRecordingVideo,
                    isCapturing = isCapturing,
                    latestMedia = latestMedia,
                    templateBadgeVisible = templateBadgeVisible,
                    modeLabels = modeLabels,
                    previewLabel = strings.actionPreview,
                    addressEditLabel = strings.actionAddressEdit,
                    fileNameLabel = strings.fileNameTitle,
                    templateLabel = strings.actionTemplate,
                    onModeSelected = { mode ->
                        if (!isRecordingVideo) {
                            if (mode == CameraMode.REPORTS) {
                                onNavigateToReports()
                            } else {
                                if ((mode == CameraMode.VIDEO) != (selectedMode == CameraMode.VIDEO)) holdLastFrame()
                                selectedMode = mode
                            }
                        }
                    },
                    onPreviewClick = ::openPreview,
                    onEditAddressClick = onNavigateToEditAddress,
                    onShutterClick = ::onShutterClicked,
                    onFileNameClick = onNavigateToFileName,
                    onTemplateClick = {
                        scope.launch { container.preferences.markTemplateBadgeSeen() }
                        onNavigateToTemplate()
                    }
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                topBarControls(false)
                val bottomBar: @Composable (Modifier) -> Unit = { barModifier ->
                CameraBottomControlsBar(
                    modifier = barModifier,
                    overlay = fullFrameVideo,
                    selectedMode = selectedMode,
                    isRecordingVideo = isRecordingVideo,
                    isCapturing = isCapturing,
                    latestMedia = latestMedia,
                    templateBadgeVisible = templateBadgeVisible,
                    modeLabels = modeLabels,
                    previewLabel = strings.actionPreview,
                    addressEditLabel = strings.actionAddressEdit,
                    fileNameLabel = strings.fileNameTitle,
                    templateLabel = strings.actionTemplate,
                    onModeSelected = { mode ->
                        if (!isRecordingVideo) {
                            if (mode == CameraMode.REPORTS) {
                                onNavigateToReports()
                            } else {
                                if ((mode == CameraMode.VIDEO) != (selectedMode == CameraMode.VIDEO)) holdLastFrame()
                                selectedMode = mode
                            }
                        }
                    },
                    onPreviewClick = ::openPreview,
                    onEditAddressClick = onNavigateToEditAddress,
                    onShutterClick = ::onShutterClicked,
                    onFileNameClick = onNavigateToFileName,
                    onTemplateClick = {
                        scope.launch { container.preferences.markTemplateBadgeSeen() }
                        onNavigateToTemplate()
                    }
                )
                }
                // The picture stays in the same place in both layouts, so switching to or from video
                // reuses the running camera view instead of building a new one.
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    viewfinderSection(Modifier.fillMaxSize())
                    if (fullFrameVideo) bottomBar(Modifier.align(Alignment.BottomCenter))
                }
                if (!fullFrameVideo) bottomBar(Modifier)
            }
        }
    }

    if (showNoteDialog) {
        EditNoteDialog(
            initialNote = cameraSettings.customNote,
            onDismiss = { showNoteDialog = false },
            onSave = { updated ->
                scope.launch {
                    container.preferences.updateCameraSettings { it.copy(customNote = updated) }
                }
                showNoteDialog = false
            }
        )
    }

}

@Composable
private fun CameraTopControlsBar(
    vertical: Boolean,
    flashMode: FlashMode,
    onAspectGridTimerClick: () -> Unit,
    onFlashCycleClick: () -> Unit,
    onImageOnMapClick: () -> Unit,
    onFlipCameraClick: () -> Unit,
    onStorageClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val items: @Composable () -> Unit = {
        IconButton(onClick = onAspectGridTimerClick) {
            Icon(AppIcons.Aperture, contentDescription = "Aspect & Timer", tint = Color.White, modifier = Modifier.size(23.dp))
        }
        IconButton(onClick = onFlashCycleClick) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = if (flashMode == FlashMode.OFF) AppIcons.FlashOff else AppIcons.FlashOn,
                    contentDescription = "Flash",
                    tint = if (flashMode == FlashMode.OFF) Color.White else BrandYellow,
                    modifier = Modifier.size(23.dp)
                )
                if (flashMode == FlashMode.AUTO || flashMode == FlashMode.TORCH) {
                    Text(
                        text = if (flashMode == FlashMode.AUTO) "A" else "T",
                        color = BrandYellow,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
        IconButton(onClick = onImageOnMapClick) {
            Icon(AppIcons.ImageOnMap, contentDescription = tr("Image on Map"), tint = Color.White, modifier = Modifier.size(23.dp))
        }
        IconButton(onClick = onFlipCameraClick) {
            Icon(AppIcons.FlipCamera, contentDescription = "Flip Camera", tint = Color.White, modifier = Modifier.size(23.dp))
        }
        IconButton(onClick = onStorageClick) {
            Icon(AppIcons.CloudStorage, contentDescription = "Storage", tint = Color.White, modifier = Modifier.size(23.dp))
        }
        IconButton(onClick = onSettingsClick) {
            Icon(AppIcons.SlidersSettings, contentDescription = "Settings", tint = Color.White, modifier = Modifier.size(23.dp))
        }
    }

    if (vertical) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .background(CameraBg)
                .padding(vertical = 12.dp, horizontal = 6.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) { items() }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CameraBg)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) { items() }
    }
}

@Composable
private fun ZoomSelectorPills(
    currentZoom: Float,
    minZoom: Float,
    maxZoom: Float,
    onSelectZoom: (Float) -> Unit
) {
    val presets = buildList {
        if (minZoom < 0.85f) add(0.5f to "0.5x")
        add(1f to "1x")
        if (maxZoom >= 2f) add(2f to "2x")
    }
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color(0x88000000))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        presets.forEach { (value, label) ->
            val selected = kotlin.math.abs(currentZoom - value) < 0.35f
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(if (selected) BrandYellow else Color.Transparent)
                    .clickable { onSelectZoom(value) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (selected) OnBrandYellow else Color.White,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CameraBottomControlsBar(
    modifier: Modifier = Modifier,
    /** Drawn over the full-screen video picture on a dark see-through band. */
    overlay: Boolean = false,
    selectedMode: CameraMode,
    isRecordingVideo: Boolean,
    isCapturing: Boolean,
    latestMedia: CapturedMediaItem?,
    templateBadgeVisible: Boolean,
    modeLabels: List<Pair<CameraMode, String>>,
    previewLabel: String,
    addressEditLabel: String,
    fileNameLabel: String,
    templateLabel: String,
    onModeSelected: (CameraMode) -> Unit,
    onPreviewClick: () -> Unit,
    onEditAddressClick: () -> Unit,
    onShutterClick: () -> Unit,
    onFileNameClick: () -> Unit,
    onTemplateClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            // In full-screen video the controls sit on a dark see-through band, so the
            // picture above stays light and the stamp under the controls is dimmed.
            .background(if (overlay) Color.Black.copy(alpha = 0.62f) else CameraBg)
            .padding(top = 8.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Mode Tabs (SHARE PHOTO | PHOTO | VIDEO | REPORTS)
        // Evenly spread when there is room, otherwise scrollable so no mode is cut off.
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .widthIn(min = maxWidth)
                    .padding(horizontal = 10.dp),
                // Close together in the middle, as in the reference app.
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                modeLabels.forEach { (mode, label) ->
                    val active = mode == selectedMode
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) BrandYellow else Color.Transparent)
                            .clickable { onModeSelected(mode) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (active) Color.Black else Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // 5 Bottom Actions matching Camera Screenshot #7
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Preview
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onPreviewClick)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .border(1.2.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                        .background(Color(0xFF1F242D)),
                    contentAlignment = Alignment.Center
                ) {
                    if (latestMedia != null && !latestMedia.isReportPdf) {
                        AsyncImage(
                            model = latestMedia.uriString,
                            contentDescription = previewLabel,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                    } else {
                        Icon(AppIcons.PreviewImage, contentDescription = previewLabel, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = previewLabel,
                    color = Color.White,
                    // Long words in some languages shrink instead of being cut off.
                    autoSize = TextAutoSize.StepBased(minFontSize = 7.sp, maxFontSize = 10.5.sp, stepSize = 0.25.sp),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 3.dp)
                )
            }

            // Address Edit
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onEditAddressClick)
            ) {
                Icon(AppIcons.LocationPinMap, contentDescription = addressEditLabel, tint = Color.White, modifier = Modifier.size(30.dp))
                Spacer(Modifier.height(4.dp))
                Text(
                    text = addressEditLabel,
                    color = Color.White,
                    // Long words in some languages shrink instead of being cut off.
                    autoSize = TextAutoSize.StepBased(minFontSize = 7.sp, maxFontSize = 10.5.sp, stepSize = 0.25.sp),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 3.dp)
                )
            }

            // Center Shutter Button
            Box(
                modifier = Modifier.padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                ShutterButton(
                    mode = selectedMode,
                    isRecording = isRecordingVideo,
                    isBusy = isCapturing,
                    onClick = onShutterClick
                )
            }

            // File Name
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onFileNameClick)
            ) {
                Icon(AppIcons.FileNameDoc, contentDescription = fileNameLabel, tint = Color.White, modifier = Modifier.size(30.dp))
                Spacer(Modifier.height(4.dp))
                Text(
                    text = fileNameLabel,
                    color = Color.White,
                    // Long words in some languages shrink instead of being cut off.
                    autoSize = TextAutoSize.StepBased(minFontSize = 7.sp, maxFontSize = 10.5.sp, stepSize = 0.25.sp),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 3.dp)
                )
            }

            // Template (+ Red badge "1")
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onTemplateClick)
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Icon(AppIcons.TemplateGrid, contentDescription = templateLabel, tint = Color.White, modifier = Modifier.size(28.dp))
                    if (templateBadgeVisible) {
                        Box(
                            modifier = Modifier
                                .offset(x = 5.dp, y = (-3).dp)
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(BadgeRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("1", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = templateLabel,
                    color = Color.White,
                    // Long words in some languages shrink instead of being cut off.
                    autoSize = TextAutoSize.StepBased(minFontSize = 7.sp, maxFontSize = 10.5.sp, stepSize = 0.25.sp),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun CameraBottomControlsColumn(
    selectedMode: CameraMode,
    isRecordingVideo: Boolean,
    isCapturing: Boolean,
    latestMedia: CapturedMediaItem?,
    templateBadgeVisible: Boolean,
    modeLabels: List<Pair<CameraMode, String>>,
    previewLabel: String,
    addressEditLabel: String,
    fileNameLabel: String,
    templateLabel: String,
    onModeSelected: (CameraMode) -> Unit,
    onPreviewClick: () -> Unit,
    onEditAddressClick: () -> Unit,
    onShutterClick: () -> Unit,
    onFileNameClick: () -> Unit,
    onTemplateClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(152.dp)
            .background(CameraBg)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 2x2 wrapped mode grid keeps all mode chips visible without landscape right-edge clipping.
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            modeLabels.chunked(2).forEach { rowModes ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rowModes.forEach { (mode, label) ->
                        val active = mode == selectedMode
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) BrandYellow else Color(0xFF1F242D))
                                .clickable { onModeSelected(mode) }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.Black else Color.White,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        ShutterButton(
            mode = selectedMode,
            isRecording = isRecordingVideo,
            isBusy = isCapturing,
            onClick = onShutterClick
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f).clickable(onClick = onPreviewClick)
            ) {
                // Framed like the portrait button, so it shows while the picture loads.
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                        .background(Color(0xFF1F242D)),
                    contentAlignment = Alignment.Center
                ) {
                    if (latestMedia != null && !latestMedia.isReportPdf) {
                        AsyncImage(
                            model = latestMedia.uriString,
                            contentDescription = previewLabel,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                    } else {
                        Icon(AppIcons.PreviewImage, contentDescription = previewLabel, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = previewLabel,
                    color = Color.White,
                    autoSize = TextAutoSize.StepBased(minFontSize = 6.5.sp, maxFontSize = 8.5.sp, stepSize = 0.25.sp),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f).clickable(onClick = onEditAddressClick)
            ) {
                Icon(AppIcons.LocationPinMap, contentDescription = addressEditLabel, tint = Color.White, modifier = Modifier.size(22.dp))
                Spacer(Modifier.height(2.dp))
                Text(
                    text = addressEditLabel,
                    color = Color.White,
                    autoSize = TextAutoSize.StepBased(minFontSize = 6.5.sp, maxFontSize = 8.5.sp, stepSize = 0.25.sp),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f).clickable(onClick = onFileNameClick)
            ) {
                Icon(AppIcons.FileNameDoc, contentDescription = fileNameLabel, tint = Color.White, modifier = Modifier.size(22.dp))
                Spacer(Modifier.height(2.dp))
                Text(
                    text = fileNameLabel,
                    color = Color.White,
                    autoSize = TextAutoSize.StepBased(minFontSize = 6.5.sp, maxFontSize = 8.5.sp, stepSize = 0.25.sp),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f).clickable(onClick = onTemplateClick)
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Icon(AppIcons.TemplateGrid, contentDescription = templateLabel, tint = Color.White, modifier = Modifier.size(22.dp))
                    if (templateBadgeVisible) {
                        Box(
                            modifier = Modifier
                                .offset(x = 4.dp, y = (-2).dp)
                                .size(13.dp)
                                .clip(CircleShape)
                                .background(BadgeRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("1", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = templateLabel,
                    color = Color.White,
                    autoSize = TextAutoSize.StepBased(minFontSize = 6.5.sp, maxFontSize = 8.5.sp, stepSize = 0.25.sp),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ShutterButton(
    mode: CameraMode,
    isRecording: Boolean,
    isBusy: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(if (isBusy) 0.9f else 1f, label = "shutterScale")
    Box(
        modifier = Modifier
            .size(72.dp)
            .scale(scale)
            .clip(CircleShape)
            .border(3.dp, Color.White, CircleShape)
            .clickable(enabled = !isBusy, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isBusy) {
            AnimatedLogoLoader(size = 50.dp)
        } else if (mode == CameraMode.VIDEO && isRecording) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(DestructiveRed)
            )
        } else if (mode == CameraMode.VIDEO) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(DestructiveRed)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(BrandYellow)
            ) {
                if (mode == CameraMode.REPORTS) {
                    Text(
                        text = "PDF",
                        color = OnBrandYellow,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraGridOverlay(gridMode: GridMode) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val lineColor = Color.White.copy(alpha = 0.42f)
        val ratios = if (gridMode == GridMode.GRID_3X3) {
            0.333f to 0.666f
        } else {
            0.382f to 0.618f
        }
        drawLine(lineColor, Offset(w * ratios.first, 0f), Offset(w * ratios.first, h), strokeWidth = 1.dp.toPx())
        drawLine(lineColor, Offset(w * ratios.second, 0f), Offset(w * ratios.second, h), strokeWidth = 1.dp.toPx())
        drawLine(lineColor, Offset(0f, h * ratios.first), Offset(w, h * ratios.first), strokeWidth = 1.dp.toPx())
        drawLine(lineColor, Offset(0f, h * ratios.second), Offset(w, h * ratios.second), strokeWidth = 1.dp.toPx())
    }
}

@Composable
private fun CameraQuickOptionsGrid(
    settings: CameraSettingsState,
    onUpdate: ((CameraSettingsState) -> CameraSettingsState) -> Unit,
    onAddTextClick: () -> Unit
) {
    Surface(
        color = Color(0xF2151C2B),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                QuickGridCell(
                    icon = AppIcon.Ratio,
                    label = "${tr("Ratio")} ${tr(settings.aspectRatio.label)}",
                    active = true,
                    onClick = {
                        val entries = AspectRatioOption.entries
                        val next = entries[(entries.indexOf(settings.aspectRatio) + 1) % entries.size]
                        onUpdate { it.copy(aspectRatio = next) }
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickGridCell(
                    icon = AppIcon.Grid,
                    label = "${tr("Grid")} ${tr(settings.gridMode.label)}",
                    active = settings.gridMode != GridMode.OFF,
                    onClick = {
                        val entries = GridMode.entries
                        val next = entries[(entries.indexOf(settings.gridMode) + 1) % entries.size]
                        onUpdate { it.copy(gridMode = next) }
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickGridCell(
                    icon = AppIcon.Timer,
                    label = "${tr("Timer")} ${if (settings.timerSeconds == 0) tr("Off") else "${settings.timerSeconds}s"}",
                    active = settings.timerSeconds > 0,
                    onClick = {
                        val next = when (settings.timerSeconds) {
                            0 -> 3
                            3 -> 10
                            else -> 0
                        }
                        onUpdate { it.copy(timerSeconds = next) }
                    },
                    modifier = Modifier.weight(1f)
                )
                QuickGridCell(
                    icon = AppIcon.Focus,
                    label = "${tr("Focus")} ${tr(if (settings.manualFocus) "Manual" else "Auto")}",
                    active = settings.manualFocus,
                    onClick = { onUpdate { it.copy(manualFocus = !it.manualFocus) } },
                    modifier = Modifier.weight(1f)
                )
                QuickGridCell(
                    icon = AppIcon.Mirror,
                    label = "${tr("Mirror")} ${tr(if (settings.mirrorFrontCamera) "On" else "Off")}",
                    active = settings.mirrorFrontCamera,
                    onClick = { onUpdate { it.copy(mirrorFrontCamera = !it.mirrorFrontCamera) } },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                QuickGridCell(
                    icon = if (settings.shutterSoundEnabled) AppIcon.SoundOn else AppIcon.SoundOff,
                    label = "${tr("Sound")} ${tr(if (settings.shutterSoundEnabled) "On" else "Off")}",
                    active = settings.shutterSoundEnabled,
                    onClick = { onUpdate { it.copy(shutterSoundEnabled = !it.shutterSoundEnabled) } },
                    modifier = Modifier.weight(1f)
                )
                QuickGridCell(
                    icon = AppIcon.WhiteBalance,
                    label = tr(if (settings.whiteBalanceAuto) "White Balance" else "WB Daylight"),
                    active = !settings.whiteBalanceAuto,
                    onClick = { onUpdate { it.copy(whiteBalanceAuto = !it.whiteBalanceAuto) } },
                    modifier = Modifier.weight(1f)
                )
                QuickGridCell(
                    icon = AppIcon.Level,
                    label = "${tr("Camera Level")} ${tr(if (settings.cameraLevelEnabled) "On" else "Off")}",
                    active = settings.cameraLevelEnabled,
                    onClick = { onUpdate { it.copy(cameraLevelEnabled = !it.cameraLevelEnabled) } },
                    modifier = Modifier.weight(1f)
                )
                QuickGridCell(
                    icon = AppIcon.Text,
                    label = tr("Add Text"),
                    active = false,
                    onClick = onAddTextClick,
                    modifier = Modifier.weight(1f)
                )
                QuickGridCell(
                    icon = if (settings.videoWithVoice) AppIcon.Mic else AppIcon.MicOff,
                    label = tr(if (settings.videoWithVoice) "Video with Voice" else "Video Muted"),
                    active = settings.videoWithVoice,
                    onClick = { onUpdate { it.copy(videoWithVoice = !it.videoWithVoice) } },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun QuickGridCell(
    icon: AppIcon,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        // Yellow when switched on, quiet grey when off.
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(if (active) BrandYellow else Color(0xFF2E384D)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon.vector, contentDescription = null, tint = if (active) OnBrandYellow else Color.White, modifier = Modifier.size(18.dp))
        }
        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ExposureVerticalSlider(
    exposureIndex: Int,
    range: IntRange,
    onChange: (Int) -> Unit,
    sliderHeight: androidx.compose.ui.unit.Dp = 140.dp,
    modifier: Modifier = Modifier
) {
    val span = (range.last - range.first).coerceAtLeast(1)
    val fraction = ((exposureIndex - range.first).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    Column(
        modifier = modifier.width(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .width(24.dp)
                .height(sliderHeight)
                .pointerInput(range) {
                    detectVerticalDragGestures { change, _ ->
                        change.consume()
                        val yFrac = 1f - (change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                        val idx = (range.first + (yFrac * span)).toInt().coerceIn(range)
                        onChange(idx)
                    }
                }
                .pointerInput(range) {
                    detectTapGestures { offset ->
                        val yFrac = 1f - (offset.y / size.height.toFloat()).coerceIn(0f, 1f)
                        val idx = (range.first + (yFrac * span)).toInt().coerceIn(range)
                        onChange(idx)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val topY = 8.dp.toPx()
                val botY = size.height - 8.dp.toPx()
                val thumbY = botY - (botY - topY) * fraction
                drawLine(Color.White.copy(alpha = 0.8f), Offset(cx, topY), Offset(cx, thumbY), strokeWidth = 2.dp.toPx())
                drawLine(BrandYellow, Offset(cx, thumbY), Offset(cx, botY), strokeWidth = 2.dp.toPx())
                drawCircle(Color(0xAA000000), radius = 10.dp.toPx(), center = Offset(cx, thumbY))
                drawCircle(Color.White, radius = 4.dp.toPx(), center = Offset(cx, thumbY))
            }
        }
        Text(
            text = exposureIndex.toString(),
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun EditNoteDialog(
    initialNote: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var text by rememberSaveable(initialNote) { mutableStateOf(initialNote) }
    AppPopup(
        icon = AppIcon.Note,
        title = tr("Add Stamp Note"),
        onDismiss = onDismiss,
        primaryText = tr("Apply"),
        onPrimary = { onSave(text.trim()) }
    ) {
        PopupTextField(
            AppIcon.Note, text, { text = it },
            label = tr("Note displayed on stamp"),
            singleLine = false,
            maxLines = 3
        )
    }
}

/** Newest photo or video, for the Preview button. */
private suspend fun newestMedia(container: AppContainer, storageFolder: String): CapturedMediaItem? =
    container.mediaStorage.queryCapturedMedia(storageFolder).firstOrNull { !it.isReportPdf }

fun shareMediaUri(context: Context, uri: Uri, mimeType: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share via"))
}

/** JPEG quality for the "Photo Quality" setting (High / Balanced / Compact). */
private fun jpegQualityFor(label: String): Int = when (label) {
    "Compact" -> 70
    "Balanced" -> 85
    else -> 97
}

private const val GPS_SIGNAL_LOST_MS = 30_000L

/** Stands for "the selected saved address is not read yet"; real ids are positive. */
private const val NOT_READ_ID = -2L

/** The "turn on location" dialog is offered once per app run, never again after "No thanks". */
private var locationSwitchOffered = false
private const val CAMERA_START_LIMIT_MS = 6_000L
private const val CAMERA_RETRY_AFTER_MS = 8_000L
private const val FROZEN_FRAME_LIMIT_MS = 5_000L
private const val CAMERA_MAX_RETRIES = 2

/** Shows how exact the current GPS position is, and whether there is a signal at all. */
@Composable
private fun GpsAccuracyIndicator(
    location: LocationData,
    usingSavedAddress: Boolean,
    hasSignal: Boolean,
    // Only passed so the signal state is checked again as time passes.
    @Suppress("UNUSED_PARAMETER") clockMs: Long,
    modifier: Modifier = Modifier
) {
    val (color, text) = when {
        usingSavedAddress -> LinkBlue to tr("Saved address")
        !hasSignal -> DestructiveRed to tr("Searching GPS…")
        location.accuracyMeters <= 10f -> SuccessGreen to "GPS ${location.accuracyText}"
        location.accuracyMeters <= 30f -> WarningAmber to "GPS ${location.accuracyText}"
        else -> DestructiveRed to "GPS ${location.accuracyText}"
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0x99000000))
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(text, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@androidx.annotation.OptIn(ExperimentalCamera2Interop::class)
private fun setDaylightWhiteBalance(camera: Camera, enabled: Boolean) {
    runCatching {
        val options = CaptureRequestOptions.Builder()
        if (enabled) {
            options.setCaptureRequestOption(
                CaptureRequest.CONTROL_AWB_MODE, CaptureRequest.CONTROL_AWB_MODE_DAYLIGHT
            )
        }
        Camera2CameraControl.from(camera.cameraControl).setCaptureRequestOptions(options.build())
    }
}

/**
 * Recorder quality for the "Video Quality" setting (FHD / HD / SD). Falls back to the nearest
 * quality the camera supports, so picking FHD on a camera without 1080p can't break video mode.
 */
private fun videoQualitySelectorFor(label: String): QualitySelector {
    val quality = when (label) {
        "FHD" -> Quality.FHD
        "SD" -> Quality.SD
        else -> Quality.HD
    }
    return QualitySelector.from(quality, FallbackStrategy.lowerQualityOrHigherThan(quality))
}
