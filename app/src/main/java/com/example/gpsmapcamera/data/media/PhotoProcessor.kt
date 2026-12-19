package com.example.gpsmapcamera.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.net.Uri
import com.example.gpsmapcamera.data.model.LocationData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** A picture exactly as the camera delivered it, plus how to turn it upright. */
class CapturedJpeg(
    val bytes: ByteArray,
    val rotationDegrees: Int,
    val mirror: Boolean,
    val cropSquare: Boolean
)

class PhotoSaveRequest(
    val jpeg: CapturedJpeg,
    val location: LocationData,
    val timestampMs: Long,
    val baseFileName: String,
    val folderName: String,
    val jpegQuality: Int,
    /** Null saves the photo without a stamp. */
    val stamp: StampContent?,
    val saveOriginalCopy: Boolean,
    val preferSdCard: Boolean
)

class PhotoProcessor(private val context: Context, private val storage: MediaStorageManager) {

    // One full-size bitmap at a time, however fast the shutter is pressed.
    private val mutex = Mutex()

    suspend fun save(request: PhotoSaveRequest): Uri? = mutex.withLock {
        withContext(Dispatchers.Default) {
            val jpeg = request.jpeg
            if (request.saveOriginalCopy) {
                saveUntouched(request, "${request.baseFileName}_ORIG")
            }
            if (request.stamp == null && !jpeg.mirror && !jpeg.cropSquare) {
                return@withContext saveUntouched(request, request.baseFileName)
            }
            val bitmap = decodeUpright(jpeg)
            try {
                request.stamp?.let {
                    StampRenderer.drawStamp(context, Canvas(bitmap), bitmap.width, bitmap.height, it)
                }
                storage.saveBitmapPhoto(
                    bitmap = bitmap,
                    sourceJpeg = jpeg.bytes,
                    baseFileName = request.baseFileName,
                    folderName = request.folderName,
                    location = request.location,
                    timestampMs = request.timestampMs,
                    jpegQuality = request.jpegQuality,
                    preferSdCard = request.preferSdCard
                )
            } finally {
                bitmap.recycle()
            }
        }
    }

    /** Writes the camera's own JPEG data, so nothing is re-compressed. */
    private suspend fun saveUntouched(request: PhotoSaveRequest, fileName: String): Uri? =
        storage.saveJpegBytes(
            bytes = request.jpeg.bytes,
            rotationDegrees = request.jpeg.rotationDegrees,
            baseFileName = fileName,
            folderName = request.folderName,
            location = request.location,
            timestampMs = request.timestampMs,
            preferSdCard = request.preferSdCard
        )

    private fun decodeUpright(jpeg: CapturedJpeg): Bitmap {
        var sample = 1
        while (true) {
            try {
                return decodeUpright(jpeg, sample)
            } catch (e: OutOfMemoryError) {
                // Very large sensors on low-memory phones: a smaller photo beats a crash.
                if (sample >= 8) throw IllegalStateException("Not enough memory for this photo", e)
                sample *= 2
            }
        }
    }

    private fun decodeUpright(jpeg: CapturedJpeg, sample: Int): Bitmap {
        val options = BitmapFactory.Options().apply {
            inMutable = true
            inSampleSize = sample
        }
        val decoded = BitmapFactory.decodeByteArray(jpeg.bytes, 0, jpeg.bytes.size, options)
            ?: throw IllegalStateException("The camera returned an unreadable photo")
        val side = minOf(decoded.width, decoded.height)
        val cropW = if (jpeg.cropSquare) side else decoded.width
        val cropH = if (jpeg.cropSquare) side else decoded.height
        if (jpeg.rotationDegrees == 0 && !jpeg.mirror && cropW == decoded.width && cropH == decoded.height) {
            return decoded
        }
        val matrix = Matrix().apply {
            if (jpeg.rotationDegrees != 0) postRotate(jpeg.rotationDegrees.toFloat())
            if (jpeg.mirror) postScale(-1f, 1f)
        }
        try {
            val upright = Bitmap.createBitmap(
                decoded, (decoded.width - cropW) / 2, (decoded.height - cropH) / 2, cropW, cropH, matrix, true
            )
            return if (upright.isMutable) upright else upright.copy(Bitmap.Config.ARGB_8888, true).also { upright.recycle() }
        } finally {
            decoded.recycle()
        }
    }
}
