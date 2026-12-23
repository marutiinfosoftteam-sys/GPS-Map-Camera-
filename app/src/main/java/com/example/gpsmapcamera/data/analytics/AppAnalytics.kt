package com.example.gpsmapcamera.data.analytics

import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics
import com.google.firebase.analytics.logEvent
import com.google.firebase.crashlytics.crashlytics

/**
 * Firebase Analytics events and Crashlytics non-fatal reports. Never throws: tracking must not
 * break a feature (and Firebase is absent in unit tests).
 */
object AppAnalytics {

    fun log(event: String, vararg params: Pair<String, Any?>) {
        runCatching {
            Firebase.analytics.logEvent(event) {
                params.forEach { (key, value) ->
                    when (value) {
                        null -> Unit
                        is Boolean -> param(key, if (value) 1L else 0L)
                        is Int -> param(key, value.toLong())
                        is Long -> param(key, value)
                        is Double -> param(key, value)
                        else -> param(key, value.toString().take(100))
                    }
                }
            }
        }
    }

    /** A caught error worth knowing about, sent to Crashlytics as a non-fatal issue. */
    fun nonFatal(error: Throwable, where: String) {
        runCatching {
            Firebase.crashlytics.log(where)
            Firebase.crashlytics.recordException(error)
        }
    }
}
