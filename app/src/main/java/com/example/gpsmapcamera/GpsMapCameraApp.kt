package com.example.gpsmapcamera

import android.app.Application
import android.util.Log
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.VideoFrameDecoder
import com.example.gpsmapcamera.data.local.SavedLocationRepository
import com.example.gpsmapcamera.data.location.LocationAndSensorRepository
import com.example.gpsmapcamera.data.location.StaticMapProvider
import com.example.gpsmapcamera.data.media.MediaStorageManager
import com.example.gpsmapcamera.data.media.PhotoProcessor
import com.example.gpsmapcamera.data.media.ReportStore
import com.example.gpsmapcamera.data.network.InternetMonitor
import com.example.gpsmapcamera.ui.screens.ViewerSession
import com.example.gpsmapcamera.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient

class AppContainer(application: Application) {
    val preferences = UserPreferencesRepository(application)

    // Created when first used, so the app shows its first screen sooner.
    val savedLocations by lazy { SavedLocationRepository(application) }
    val locationAndSensors by lazy { LocationAndSensorRepository(application) }
    val mediaStorage by lazy { MediaStorageManager(application) }
    val photoProcessor by lazy { PhotoProcessor(application, mediaStorage) }
    val staticMaps by lazy { StaticMapProvider(application) }
    val reports by lazy { ReportStore(application) }

    /** For saving photos and videos: keeps running when the user leaves the camera screen. */
    val appScope = CoroutineScope(
        SupervisorJob() + Dispatchers.Main.immediate +
            CoroutineExceptionHandler { _, error -> Log.e("GpsMapCamera", "Background save failed", error) }
    )

    val internet = InternetMonitor(application, appScope)

    /** Files the photo viewer shows next; set right before opening it. */
    var viewerSession: ViewerSession? = null
}

class GpsMapCameraApp : Application(), ImageLoaderFactory {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Firebase Cloud Messaging: notification channel, device token and the "all" topic.
        com.example.gpsmapcamera.data.push.PushNotifications.init(this)
        // The saved addresses are ready by the time the camera needs the selected one.
        container.appScope.launch(Dispatchers.IO) { runCatching { container.savedLocations.refresh() } }
    }

    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        // Lets the gallery show a frame of each video instead of an empty tile.
        .components { add(VideoFrameDecoder.Factory()) }
        // OpenStreetMap answers refused requests with a picture saying so; treat that as a failure.
        .okHttpClient {
            OkHttpClient.Builder().addInterceptor { chain ->
                val response = chain.proceed(chain.request())
                if (response.header("x-blocked") == null) response else response.newBuilder().code(403).build()
            }.build()
        }
        .build()
}
