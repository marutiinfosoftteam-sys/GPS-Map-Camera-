package com.example.gpsmapcamera.data.media

import android.content.Context
import android.graphics.Color
import android.graphics.PorterDuff
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.util.Size
import androidx.camera.core.CameraEffect
import androidx.camera.effects.Frame
import androidx.camera.effects.OverlayEffect

/**
 * Burns the GPS stamp into recorded video. The stamp is only redrawn when its content changes; on
 * all other frames the GPU reuses the previous drawing.
 */
class VideoStampEffect(context: Context) {

    private val appContext = context.applicationContext
    private val thread = HandlerThread("video-stamp").apply { start() }

    /** Stamp to show from the next frame on; null records without a stamp. */
    @Volatile
    var content: StampContent? = null

    private var drawn: StampContent? = null
    private var drawnSize: Size? = null

    val effect = OverlayEffect(
        CameraEffect.VIDEO_CAPTURE,
        0,
        Handler(thread.looper)
    ) { error -> Log.w("VideoStampEffect", "Stamp overlay failed", error) }

    init {
        effect.setOnDrawListener { frame ->
            val next = content
            if (next != drawn || frame.size != drawnSize) {
                draw(frame, next)
                drawn = next
                drawnSize = frame.size
            }
            true
        }
    }

    private fun draw(frame: Frame, stamp: StampContent?) {
        val canvas = frame.overlayCanvas
        canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        if (stamp == null) return
        // The buffer is in sensor orientation; rotate so the stamp is upright in the finished video.
        val crop = frame.cropRect
        val sideways = frame.rotationDegrees % 180 != 0
        val width = if (sideways) crop.height() else crop.width()
        val height = if (sideways) crop.width() else crop.height()
        canvas.save()
        canvas.translate(crop.exactCenterX(), crop.exactCenterY())
        canvas.rotate(-frame.rotationDegrees.toFloat())
        if (frame.isMirroring) canvas.scale(-1f, 1f)
        canvas.translate(-width / 2f, -height / 2f)
        StampRenderer.drawStamp(appContext, canvas, width, height, stamp)
        canvas.restore()
    }

    fun release() {
        effect.clearOnDrawListener()
        effect.close()
        thread.quitSafely()
    }
}
