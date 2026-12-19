package com.example.gpsmapcamera.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Keeps the app's own copy of the company logo, so it still works if the picked picture is deleted. */
object CompanyLogoStore {

    private const val MAX_EDGE_PX = 512

    suspend fun save(context: Context, picked: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(picked)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            val longEdge = maxOf(bounds.outWidth, bounds.outHeight)
            if (longEdge <= 0) return@runCatching null
            var sample = 1
            while (longEdge / (sample * 2) >= MAX_EDGE_PX) sample *= 2
            val bitmap = resolver.openInputStream(picked)?.use {
                BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
            } ?: return@runCatching null

            val dir = File(context.filesDir, "branding").apply { mkdirs() }
            // A new name every time, so image caches never show the previous logo.
            val file = File(dir, "logo_${System.currentTimeMillis()}.png")
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            bitmap.recycle()
            dir.listFiles().orEmpty().filter { it != file }.forEach { it.delete() }
            Uri.fromFile(file).toString()
        }.getOrNull()
    }
}
