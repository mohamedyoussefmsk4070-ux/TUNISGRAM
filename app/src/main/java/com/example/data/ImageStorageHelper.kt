package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object ImageStorageHelper {
    suspend fun copyPickerPhotoToAppStorage(context: Context, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            try {
                val appContext = context.applicationContext
                val photosDir = File(appContext.filesDir, "tunisgram_photos")
                if (!photosDir.exists()) photosDir.mkdirs()

                val inputStream = appContext.contentResolver.openInputStream(uri) ?: return@withContext null
                val originalBitmap = inputStream.use { BitmapFactory.decodeStream(it) } ?: return@withContext null

                val maxDim = 1440
                val scaledBitmap = if (originalBitmap.width > maxDim || originalBitmap.height > maxDim) {
                    val scale = minOf(
                        maxDim.toFloat() / originalBitmap.width,
                        maxDim.toFloat() / originalBitmap.height
                    )
                    Bitmap.createScaledBitmap(
                        originalBitmap,
                        (originalBitmap.width * scale).toInt().coerceAtLeast(1),
                        (originalBitmap.height * scale).toInt().coerceAtLeast(1),
                        true
                    )
                } else {
                    originalBitmap
                }

                val targetFile = File(photosDir, "tunis_${System.currentTimeMillis()}.jpg")
                FileOutputStream(targetFile).use { out ->
                    scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }
                if (scaledBitmap !== originalBitmap) {
                    originalBitmap.recycle()
                }
                targetFile.absolutePath
            } catch (_: Exception) {
                null
            }
        }

    suspend fun copyPickerVideoToAppStorage(context: Context, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            try {
                val appContext = context.applicationContext
                val reelsDir = File(appContext.filesDir, "tunisgram_reels")
                if (!reelsDir.exists()) reelsDir.mkdirs()

                val targetFile = File(reelsDir, "reel_${System.currentTimeMillis()}.mp4")
                val inputStream = appContext.contentResolver.openInputStream(uri) ?: return@withContext null
                inputStream.use { input ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output, bufferSize = 16 * 1024)
                    }
                }
                if (targetFile.length() > 0L) targetFile.absolutePath else null
            } catch (_: Exception) {
                null
            }
        }
}
