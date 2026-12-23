package com.example.gpsmapcamera.data.push

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.gpsmapcamera.MainActivity
import com.example.gpsmapcamera.R
import com.example.gpsmapcamera.data.analytics.AppAnalytics
import com.google.firebase.Firebase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.firebase.messaging.messaging

/** Firebase Cloud Messaging: the channel, the device token and showing a message. */
object PushNotifications {
    const val CHANNEL_ID = "general"
    const val TOPIC_ALL = "all"
    private const val PREFS = "push"
    private const val KEY_TOKEN = "token"
    private const val KEY_PERMISSION_ASKED = "permission_asked"

    fun init(context: Context) {
        createChannel(context)
        runCatching {
            Firebase.messaging.token.addOnSuccessListener { saveToken(context, it) }
            // Lets the Firebase Console send to every user of the app.
            Firebase.messaging.subscribeToTopic(TOPIC_ALL)
        }
    }

    fun saveToken(context: Context, token: String) {
        prefs(context).edit().putString(KEY_TOKEN, token).apply()
    }

    fun token(context: Context): String? = prefs(context).getString(KEY_TOKEN, null)

    /** Android 13+ asks for the notification permission once; later the user decides in Settings. */
    fun shouldAskPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !hasPermission(context) &&
            !prefs(context).getBoolean(KEY_PERMISSION_ASKED, false)

    fun markPermissionAsked(context: Context) {
        prefs(context).edit().putBoolean(KEY_PERMISSION_ASKED, true).apply()
    }

    private fun hasPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, context.getString(R.string.app_name), NotificationManager.IMPORTANCE_DEFAULT)
        )
    }

    /** Shows a message; an optional "url" data value opens that link instead of the app. */
    fun show(context: Context, title: String?, body: String?, url: String?) {
        if (!hasPermission(context)) return
        createChannel(context)
        val target = url?.takeIf { it.startsWith("http") }
            ?.let { Intent(Intent.ACTION_VIEW, Uri.parse(it)) }
            ?: Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pending = PendingIntent.getActivity(
            context, 0, target, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(title ?: context.getString(R.string.app_name))
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        val allowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (!allowed) return
        try {
            NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), notification)
        } catch (_: SecurityException) {
            // The permission was taken away in the meantime.
        }
    }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}

/**
 * Receives push messages. While the app is open every message is shown here; in the background
 * the system shows "notification" messages itself, using the channel and icon in the manifest.
 */
class AppMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        PushNotifications.saveToken(this, token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: message.data["title"]
        val body = message.notification?.body ?: message.data["body"]
        if (title.isNullOrBlank() && body.isNullOrBlank()) return
        AppAnalytics.log("push_received", "foreground" to true)
        PushNotifications.show(this, title, body, message.data["url"])
    }
}
