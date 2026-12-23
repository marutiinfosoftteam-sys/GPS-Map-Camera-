package com.example.gpsmapcamera

import com.example.gpsmapcamera.ui.components.OfflineScreen
import com.example.gpsmapcamera.ui.theme.isDarkPalette
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gpsmapcamera.data.model.CameraSettingsState
import com.example.gpsmapcamera.data.model.VolumeButtonAction
import com.example.gpsmapcamera.ui.components.LocalStaticMaps
import com.example.gpsmapcamera.ui.localization.LocalAppStrings
import com.example.gpsmapcamera.ui.localization.LocalUiLanguage
import com.example.gpsmapcamera.ui.localization.stringsForLanguage
import com.example.gpsmapcamera.ui.localization.AppLanguage
import com.example.gpsmapcamera.ui.navigation.Screen
import com.example.gpsmapcamera.ui.screens.AddEditLocationScreen
import com.example.gpsmapcamera.ui.screens.CameraScreen
import com.example.gpsmapcamera.ui.screens.EditAddressScreen
import com.example.gpsmapcamera.ui.screens.FileNameScreen
import com.example.gpsmapcamera.ui.screens.ImageOnMapScreen
import com.example.gpsmapcamera.ui.screens.LanguageScreen
import com.example.gpsmapcamera.ui.screens.PermissionScreen
import com.example.gpsmapcamera.ui.screens.SettingsScreen
import com.example.gpsmapcamera.ui.screens.ReportsHubScreen
import com.example.gpsmapcamera.ui.screens.ReportKind
import com.example.gpsmapcamera.ui.screens.PhotoReportScreen
import com.example.gpsmapcamera.ui.screens.BeforeAfterReportScreen
import com.example.gpsmapcamera.ui.screens.GeoExportScreen
import com.example.gpsmapcamera.ui.screens.GeoExportHistoryScreen
import com.example.gpsmapcamera.data.media.GeoExportKind
import com.example.gpsmapcamera.ui.screens.SplashScreen
import com.example.gpsmapcamera.ui.screens.StorageScreen
import com.example.gpsmapcamera.ui.screens.PhoneStorageScreen
import com.example.gpsmapcamera.ui.screens.GalleryScreen
import com.example.gpsmapcamera.ui.screens.MediaViewerScreen
import com.example.gpsmapcamera.ui.screens.ViewerSession
import com.example.gpsmapcamera.ui.screens.ConstructionProgressScreen
import com.example.gpsmapcamera.ui.screens.FieldWorkScreen
import com.example.gpsmapcamera.ui.screens.MaterialDeliveryScreen
import com.example.gpsmapcamera.ui.screens.SiteInspectionScreen
import com.example.gpsmapcamera.data.model.FIELD_WORK_JOB_TEMPLATE_ID
import com.example.gpsmapcamera.data.model.MATERIAL_DELIVERY_PROOF_TEMPLATE_ID
import com.example.gpsmapcamera.data.model.SITE_INSPECTION_DEFECT_TEMPLATE_ID
import com.example.gpsmapcamera.ui.screens.TemplateCustomizerScreen
import com.example.gpsmapcamera.ui.screens.TemplateScreen
import com.example.gpsmapcamera.ui.theme.GpsMapCameraTheme
import com.example.gpsmapcamera.ui.components.ForceUpdateGate
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

/** How long the connection must be missing before the "No internet" screen covers the app. */
private const val OFFLINE_SCREEN_DELAY_MS = 1_500L

class MainActivity : ComponentActivity() {

    private val volumeEvents = MutableSharedFlow<Int>(extraBufferCapacity = 4)
    private var currentVolumeAction = VolumeButtonAction.PHOTO_CAPTURE
    private var isCameraScreenActive by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The start window showed the logo; behind the app itself only the plain colour.
        window.setBackgroundDrawableResource(R.color.launch_background)
        enableEdgeToEdge()
        val container = (application as GpsMapCameraApp).container
        // Read before the first frame, so the app never starts in English or in the wrong theme. It's
        // one small local file; after this it is kept in memory.
        val (storedLanguage, storedSettings) = runBlocking {
            runCatching {
                // Bound cold-start blocking read so slow storage never triggers a startup ANR.
                withTimeoutOrNull(800L) {
                    container.preferences.languageCode.first() to container.preferences.cameraSettings.first()
                }
            }.getOrNull() ?: ("en" to CameraSettingsState())
        }
        AppLanguage.code = storedLanguage
        setContent {
            val languageCode by container.preferences.languageCode.collectAsState(initial = storedLanguage)
            val isOnline by container.internet.isOnline.collectAsState()
            val cameraSettings by container.preferences.cameraSettings.collectAsState(initial = storedSettings)
            currentVolumeAction = cameraSettings.volumeButtonAction
            val localizedStrings = remember(languageCode) {
                // The stamp, dates and address lookup follow the chosen language from the next frame on.
                AppLanguage.code = languageCode
                stringsForLanguage(languageCode)
            }
            LaunchedEffect(languageCode) { container.locationAndSensors.refreshAddressLanguage() }

            CompositionLocalProvider(
                LocalAppStrings provides localizedStrings,
                LocalUiLanguage provides languageCode,
                LocalStaticMaps provides container.staticMaps
            ) {
                GpsMapCameraTheme(themeMode = cameraSettings.appThemeMode) {
                    // Status bar icons must contrast with the app, not with the phone's own theme.
                    val darkBackground = isCameraScreenActive || isDarkPalette
                    SideEffect {
                        WindowCompat.getInsetsController(window, window.decorView).apply {
                            isAppearanceLightStatusBars = !darkBackground
                            isAppearanceLightNavigationBars = !darkBackground
                            // The camera uses the whole screen, like the reference app; a swipe shows the bar.
                            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                            if (isCameraScreenActive) hide(WindowInsetsCompat.Type.statusBars())
                            else show(WindowInsetsCompat.Type.statusBars())
                        }
                    }
                    val navController = rememberNavController()
                    GpsMapCameraAppNavigation(
                        navController = navController,
                        container = container,
                        currentLanguageCode = languageCode,
                        volumeEvents = volumeEvents,
                        onCameraScreenActiveChanged = { isCameraScreenActive = it }
                    )
                    // Last, so it also covers popups that are already open.
                    var showOffline by remember { mutableStateOf(false) }
                    LaunchedEffect(isOnline) {
                        if (isOnline) {
                            showOffline = false
                        } else {
                            delay(OFFLINE_SCREEN_DELAY_MS)
                            showOffline = true
                        }
                    }
                    if (showOffline) OfflineScreen()
                    // A mandatory update (Remote Config) covers everything, the offline notice too.
                    ForceUpdateGate()
                }
            }
        }
    }

    // GPS only runs while the app is on screen.
    override fun onStart() {
        super.onStart()
        (application as GpsMapCameraApp).container.locationAndSensors.startLocationUpdates()
    }

    override fun onStop() {
        (application as GpsMapCameraApp).container.locationAndSensors.stopLocationUpdates()
        super.onStop()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (isCameraScreenActive &&
            currentVolumeAction != VolumeButtonAction.SYSTEM_VOLUME &&
            (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)
        ) {
            volumeEvents.tryEmit(keyCode)
            return true
        }
        return super.onKeyDown(keyCode, event)
    }
}

@Composable
fun GpsMapCameraAppNavigation(
    navController: NavHostController,
    container: AppContainer,
    currentLanguageCode: String,
    volumeEvents: MutableSharedFlow<Int>,
    onCameraScreenActiveChanged: (Boolean) -> Unit
) {
    val scope = rememberCoroutineScope()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            onCameraScreenActiveChanged(false)
            SplashScreen(
                onSplashFinished = {
                    scope.launch {
                        val onboardingDone = container.preferences.onboardingCompleted.first()
                        val hasPerms = container.locationAndSensors.hasCameraPermission() &&
                            container.locationAndSensors.hasLocationPermission()
                        val destination = when {
                            !onboardingDone -> Screen.Language.route
                            !hasPerms -> Screen.Permission.route
                            else -> Screen.Camera.route
                        }
                        navController.navigate(destination) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.Language.route) {
            onCameraScreenActiveChanged(false)
            LanguageScreen(
                initialLanguageCode = currentLanguageCode,
                fromSettings = false,
                onContinueWithLanguage = { selectedCode ->
                    scope.launch {
                        container.preferences.setLanguageCode(selectedCode)
                        container.preferences.setOnboardingCompleted(true)
                        val hasPerms = container.locationAndSensors.hasCameraPermission() &&
                            container.locationAndSensors.hasLocationPermission()
                        navController.navigate(if (hasPerms) Screen.Camera.route else Screen.Permission.route) {
                            popUpTo(Screen.Language.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.Language.FROM_SETTINGS_ROUTE) {
            onCameraScreenActiveChanged(false)
            LanguageScreen(
                initialLanguageCode = currentLanguageCode,
                fromSettings = true,
                onBackClick = { navController.popBackStack() },
                onContinueWithLanguage = { selectedCode ->
                    scope.launch {
                        container.preferences.setLanguageCode(selectedCode)
                        navController.popBackStack()
                    }
                }
            )
        }

        composable(Screen.Permission.route) {
            onCameraScreenActiveChanged(false)
            PermissionScreen(
                onLocationPermissionGranted = {
                    container.locationAndSensors.startLocationUpdates()
                },
                onPermissionsReady = {
                    container.locationAndSensors.startLocationUpdates()
                    navController.navigate(Screen.Camera.route) {
                        popUpTo(Screen.Permission.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Camera.route) {
            onCameraScreenActiveChanged(true)
            CameraScreen(
                container = container,
                volumeEvents = volumeEvents,
                onNavigateToEditAddress = { navController.navigate(Screen.EditAddress.route) },
                onNavigateToStorage = { navController.navigate(Screen.Storage.route) },
                onNavigateToFileName = { navController.navigate(Screen.FileName.route) },
                onNavigateToImageOnMap = { navController.navigate(Screen.ImageOnMap.route) },
                onNavigateToViewer = { navController.navigate(Screen.Viewer.route) },
                onNavigateToTemplate = { navController.navigate(Screen.Template.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToReports = { navController.navigate(Screen.Reports.route) },
                onNavigateToPermissions = {
                    navController.navigate(Screen.Permission.route) {
                        popUpTo(Screen.Camera.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.ImageOnMap.route) {
            onCameraScreenActiveChanged(false)
            ImageOnMapScreen(
                container = container,
                onBackClick = { navController.popBackStack() },
                onOpenViewer = { items, index ->
                    container.viewerSession = ViewerSession(items, index)
                    navController.navigate(Screen.Viewer.route)
                }
            )
        }

        composable(Screen.Template.route) {
            onCameraScreenActiveChanged(false)
            TemplateScreen(
                container = container,
                onBackClick = { navController.popBackStack() },
                onCustomizeTemplateClick = { templateId ->
                    navController.navigate(Screen.TemplateCustomizer.createRoute(templateId))
                },
                onOpenWorkTemplate = { templateId ->
                    val route = when (templateId) {
                        SITE_INSPECTION_DEFECT_TEMPLATE_ID -> Screen.SiteInspectionDefect.route
                        FIELD_WORK_JOB_TEMPLATE_ID -> Screen.FieldWorkJob.route
                        MATERIAL_DELIVERY_PROOF_TEMPLATE_ID -> Screen.MaterialDeliveryProof.route
                        else -> Screen.ConstructionProgress.route
                    }
                    navController.navigate(route)
                }
            )
        }

        composable(Screen.ConstructionProgress.route) {
            onCameraScreenActiveChanged(false)
            ConstructionProgressScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOpenCamera = { backToCamera(navController) }
            )
        }

        composable(Screen.SiteInspectionDefect.route) {
            onCameraScreenActiveChanged(false)
            SiteInspectionScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOpenCamera = { backToCamera(navController) }
            )
        }

        composable(Screen.FieldWorkJob.route) {
            onCameraScreenActiveChanged(false)
            FieldWorkScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOpenCamera = { backToCamera(navController) },
                onCustomize = { navController.navigate(Screen.TemplateCustomizer.createRoute(FIELD_WORK_JOB_TEMPLATE_ID)) }
            )
        }

        composable(Screen.MaterialDeliveryProof.route) {
            onCameraScreenActiveChanged(false)
            MaterialDeliveryScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOpenCamera = { backToCamera(navController) },
                onCustomize = { navController.navigate(Screen.TemplateCustomizer.createRoute(MATERIAL_DELIVERY_PROOF_TEMPLATE_ID)) }
            )
        }

        composable(
            route = Screen.TemplateCustomizer.route,
            arguments = listOf(navArgument("templateId") { type = NavType.StringType })
        ) { backStackEntry ->
            onCameraScreenActiveChanged(false)
            val templateId = backStackEntry.arguments?.getString("templateId") ?: "advance_template"
            TemplateCustomizerScreen(
                container = container,
                templateId = templateId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.EditAddress.route) {
            onCameraScreenActiveChanged(false)
            EditAddressScreen(
                container = container,
                onBackClick = { navController.popBackStack() },
                onAddLocationClick = { navController.navigate(Screen.AddEditLocation.route) },
                onEditSavedLocationClick = { locationId ->
                    navController.navigate(Screen.AddEditLocation.createEditRoute(locationId))
                }
            )
        }

        composable(Screen.AddEditLocation.route) {
            onCameraScreenActiveChanged(false)
            AddEditLocationScreen(
                container = container,
                locationId = null,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.AddEditLocation.EDIT_ROUTE,
            arguments = listOf(navArgument("locationId") { type = NavType.LongType })
        ) { backStackEntry ->
            onCameraScreenActiveChanged(false)
            val locId = backStackEntry.arguments?.getLong("locationId")
            AddEditLocationScreen(
                container = container,
                locationId = locId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Storage.route) {
            onCameraScreenActiveChanged(false)
            StorageScreen(
                container = container,
                onBackClick = { navController.popBackStack() },
                onOpenPhoneStorage = { navController.navigate(Screen.PhoneStorage.route) }
            )
        }

        composable(Screen.PhoneStorage.route) {
            onCameraScreenActiveChanged(false)
            PhoneStorageScreen(
                container = container,
                onBackClick = { navController.popBackStack() },
                onOpenFolder = { folder -> navController.navigate(Screen.Gallery.createRoute(folder = folder)) }
            )
        }

        composable(
            route = Screen.Gallery.route,
            arguments = listOf(
                navArgument("folder") { type = NavType.StringType; defaultValue = "" },
                navArgument("place") { type = NavType.StringType; defaultValue = "" }
            )
        ) { entry ->
            onCameraScreenActiveChanged(false)
            GalleryScreen(
                container = container,
                folder = entry.arguments?.getString("folder")?.ifBlank { null },
                place = entry.arguments?.getString("place")?.ifBlank { null },
                onBackClick = { navController.popBackStack() },
                onOpenViewer = { items, index ->
                    container.viewerSession = ViewerSession(items, index)
                    navController.navigate(Screen.Viewer.route)
                },
                onOpenAlbum = { folder, place -> navController.navigate(Screen.Gallery.createRoute(folder, place)) }
            )
        }

        composable(Screen.Viewer.route) {
            onCameraScreenActiveChanged(false)
            MediaViewerScreen(
                container = container,
                session = remember { container.viewerSession },
                onBack = { navController.popBackStack() },
                onOpenGallery = { navController.navigate(Screen.Gallery.createRoute()) }
            )
        }

        composable(Screen.Reports.route) {
            onCameraScreenActiveChanged(false)
            ReportsHubScreen(
                onBack = { navController.popBackStack() },
                onOpen = { kind ->
                    navController.navigate(
                        when (kind) {
                            ReportKind.PHOTO -> Screen.PhotoReport.route
                            ReportKind.BEFORE_AFTER -> Screen.BeforeAfterReport.route
                            ReportKind.KMZ -> Screen.GeoExport.createRoute(GeoExportKind.KMZ.name)
                            ReportKind.KML -> Screen.GeoExport.createRoute(GeoExportKind.KML.name)
                        }
                    )
                }
            )
        }

        composable(Screen.PhotoReport.route) {
            onCameraScreenActiveChanged(false)
            PhotoReportScreen(container = container, onBack = { navController.popBackStack() })
        }

        composable(Screen.BeforeAfterReport.route) {
            onCameraScreenActiveChanged(false)
            BeforeAfterReportScreen(container = container, onBack = { navController.popBackStack() })
        }

        composable(
            route = Screen.GeoExport.route,
            arguments = listOf(navArgument("kind") { type = NavType.StringType })
        ) { entry ->
            onCameraScreenActiveChanged(false)
            val kind = runCatching { GeoExportKind.valueOf(entry.arguments?.getString("kind").orEmpty()) }.getOrDefault(GeoExportKind.KMZ)
            GeoExportScreen(
                container = container,
                kind = kind,
                onBack = { navController.popBackStack() },
                onOpenHistory = { navController.navigate(Screen.GeoExportHistory.createRoute(kind.name)) }
            )
        }

        composable(
            route = Screen.GeoExportHistory.route,
            arguments = listOf(navArgument("kind") { type = NavType.StringType })
        ) { entry ->
            onCameraScreenActiveChanged(false)
            val kind = runCatching { GeoExportKind.valueOf(entry.arguments?.getString("kind").orEmpty()) }.getOrDefault(GeoExportKind.KMZ)
            GeoExportHistoryScreen(container = container, kind = kind, onBack = { navController.popBackStack() })
        }

        composable(Screen.Settings.route) {
            onCameraScreenActiveChanged(false)
            SettingsScreen(
                container = container,
                onBackClick = { navController.popBackStack() },
                onNavigateToTemplate = { navController.navigate(Screen.Template.route) },
                onNavigateToEditAddress = { navController.navigate(Screen.EditAddress.route) },
                onNavigateToFileName = { navController.navigate(Screen.FileName.route) },
                onNavigateToLanguage = { navController.navigate(Screen.Language.FROM_SETTINGS_ROUTE) },
                onNavigateToPermissions = { navController.navigate(Screen.Permission.route) },
                onOpenPhotoReport = { navController.navigate(Screen.PhotoReport.route) }
            )
        }

        composable(Screen.FileName.route) {
            onCameraScreenActiveChanged(false)
            FileNameScreen(
                container = container,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

/** Back to the camera that opened the template list; starts it if it isn't there. */
private fun backToCamera(navController: androidx.navigation.NavHostController) {
    if (!navController.popBackStack(Screen.Camera.route, inclusive = false)) {
        navController.navigate(Screen.Camera.route) { launchSingleTop = true }
    }
}
